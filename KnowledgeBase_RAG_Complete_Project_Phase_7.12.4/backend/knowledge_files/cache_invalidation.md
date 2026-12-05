# Cache Invalidation Strategies

**Source**: *Designing Data-Intensive Applications* (Martin Kleppmann); *System Design Interview* (Alex Xu); Redis Documentation; *Cache Invalidation Patterns* (Facebook Engineering); Memcached Documentation  
**Official URL**: https://redis.io/docs/, https://github.com/memcached/memcached/wiki  
**Applicable Version**: Redis 7.x, Memcached 1.6.x, Varnish 7.x, NGINX Cache  
**Last Verified**: 2026-11-26  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Databases & SQL Fundamentals

## Terminology and Search Aliases

- Cache Invalidation — Cache Eviction, Cache Busting
- Write-Through Cache — Write-Through
- Write-Behind — Write-Back, Write-Behind Cache
- Write-Around — Write-Around Cache
- Read-Through Cache — Read-Through
- Cache Aside — Lazy Loading, Lazy Loading Pattern
- TTL — Time To Live, Expiration
- Cache Stampede — Thundering Herd, Cache Stampede Problem
- Cache Coherence — Cache Consistency
- Invalidation Strategy — Invalidation Policy
- Cache Warming — Cache Preloading, Cache Priming
- Negative Caching — Negative Cache, Negative Results Caching

## Definitions and Core Concepts

### Cache Invalidation Problem

"There are only two hard things in Computer Science: cache invalidation and naming things." — Phil Karlton

**Cache invalidation** is the process of ensuring cached data remains consistent with the source of truth (database). When data changes, cached copies must be updated, invalidated, or evicted.

### Cache Patterns

| Pattern | Write Path | Read Path | Consistency | Latency | Complexity |
|---------|------------|-----------|-------------|---------|------------|
| **Cache Aside** (Lazy Loading) | Write DB only | Check cache → miss → load from DB → cache | Eventual | Low (first read) | Low |
| **Read-Through** | Write DB only | Cache handles miss transparently | Eventual | Low (first read) | Medium |
| **Write-Through** | Write cache + DB | Cache serves | Strong | Higher (2 writes) | Medium |
| **Write-Behind** (Write-Back) | Write cache, async DB | Cache serves | Eventual | Low (async) | High |
| **Write-Around** | Write DB only, bypass cache | Cache serves | Eventual | Low | Low |

---

## Invalidation Strategies

### 1. Time-Based Expiration (TTL)

```redis
-- Redis
SET key value EX 3600  -- 1 hour TTL
SETEX key 3600 value

-- With jitter to prevent thundering herd
local ttl = 3600 + math.random(300)  -- 1hr ± 5min
SETEX key ttl value
```

**Pros**: Simple, automatic cleanup
**Cons**: Stale data during TTL, no immediate consistency

### 2. Explicit Invalidation (Active Invalidation)

```python
# On data update
def update_user(user_id, data):
    db.execute("UPDATE users SET ... WHERE id = %s", (user_id,))
    cache.delete(f"user:{user_id}")           # Direct invalidation
    cache.delete(f"user_profile:{user_id}")   # Related keys
    cache.delete_pattern(f"user:{user_id}:*") # Pattern invalidation
```

**Pros**: Strong consistency
**Cons**: Complexity, must track all cache keys

### 3. Write-Through Invalidation

```python
def update_user(user_id, data):
    with db.transaction():
        db.execute("UPDATE users SET ... WHERE id = %s", (user_id,))
        # Invalidate immediately after commit
        cache.delete(f"user:{user_id}")
        cache.set(f"user:{user_id}", serialize(data))  # Or write-through
```

### 4. Version-Based Invalidation (Cache Versioning)

```python
# Increment version on write
def update_user(user_id, data):
    version = cache.incr(f"user:{user_id}:version")  # Atomic increment
    db.execute("UPDATE users SET ..., version = %s WHERE id = %s", (version, user_id))
    cache.set(f"user:{user_id}", serialize(data), version=version)

# Read with version check
def get_user(user_id):
    cached = cache.get(f"user:{user_id}")
    if cached and cached.version == db.get_version(user_id):
        return cached.data
    # Reload and cache
```

### 5. Event-Driven Invalidation (CDC / Event-Driven)

```python
# Database trigger → message queue → cache invalidation
# PostgreSQL trigger
CREATE TRIGGER invalidate_user_cache
AFTER UPDATE ON users
FOR EACH ROW EXECUTE FUNCTION notify_cache_invalidation();

-- Notify function
CREATE FUNCTION notify_cache_invalidation() RETURNS trigger AS $$
BEGIN
    PERFORM pg_notify('cache_invalidate', json_build_object(
        'table', TG_TABLE_NAME,
        'id', NEW.id,
        'operation', TG_OP
    )::text);
    RETURN NEW;
END;
```

```python
# Cache invalidation listener
import psycopg2
import select

conn = psycopg2.connect(DSN)
conn.set_isolation_level(ISOLATION_LEVEL_AUTOCOMMIT)
cursor = conn.cursor()
cursor.execute("LISTEN cache_invalidate;")

while True:
    if select.select([conn], [], [], 5) == ([], [], []):
        continue
    conn.poll()
    while conn.notifies:
        notify = conn.notifies.pop(0)
        payload = json.loads(notify.payload)
        if payload['table'] == 'users':
            cache.delete(f"user:{payload['id']}")
```

---

## Cache Patterns Implementation

### Cache Aside (Lazy Loading) — Most Common

```python
def get_user(user_id):
    # Try cache first
    user = cache.get(f"user:{user_id}")
    if user:
        return user
    
    # Cache miss: load from DB
    user = db.query("SELECT * FROM users WHERE id = %s", (user_id,))
    if user:
        cache.set(f"user:{user_id}", user, ttl=3600)
    return user

def update_user(user_id, data):
    db.execute("UPDATE users SET ... WHERE id = %s", (user_id,))
    cache.delete(f"user:{user_id}")  # Invalidate
```

### Read-Through (Transparent)

```python
class ReadThroughCache:
    def __init__(self, cache, loader_fn, ttl=3600):
        self.cache = cache
        self.loader = loader_fn
        self.ttl = ttl
    
    def get(self, key):
        value = self.cache.get(key)
        if value is not None:
            return value
        value = self.loader(key)
        if value is not None:
            self.cache.set(key, value, ttl=self.ttl)
        return value

# Usage
user_cache = ReadThroughCache(cache, lambda uid: db.get_user(uid))
user = user_cache.get(user_id)
```

### Write-Through

```python
def update_user(user_id, data):
    # Write to DB and cache atomically (or sequentially)
    db.execute("UPDATE users SET ... WHERE id = %s", (user_id,))
    cache.set(f"user:{user_id}", data, ttl=3600)  # Update cache
```

### Write-Behind (Write-Back)

```python
import asyncio
from collections import deque

class WriteBehindCache:
    def __init__(self, db, cache, flush_interval=5):
        self.db = db
        self.cache = cache
        self.write_queue = deque()
        self.flush_interval = flush_interval
        self._running = True
        asyncio.create_task(self._flush_loop())
    
    async def _flush_loop(self):
        while True:
            await asyncio.sleep(self.flush_interval)
            await self._flush()
    
    async def _flush(self):
        while self.write_queue:
            operation = self.write_queue.popleft()
            await self.db.execute(operation)
    
    async def set(self, key, value):
        self.cache.set(key, value)
        self.write_queue.append(("set", key, value))
```

---

## Cache Stampede Prevention (Thundering Herd)

### Problem

Multiple requests hit cache miss simultaneously → all hit DB simultaneously → DB overload.

### Solutions

#### 1. Probabilistic Early Expiration

```python
import random

def get_with_jitter(key):
    value, expiry = cache.get_with_ttl(key)
    if value is None:
        return None
    
    # Probabilistic early refresh
    ttl_remaining = expiry - time.time()
    if ttl_remaining < 0:
        return None
    
    # Refresh early with probability proportional to expiry
    if random.random() < (1 / (ttl / 60)):  # ~1 refresh per minute of TTL
        return None  # Force cache miss → background refresh
    
    return value
```

#### 2. Mutex / Lock-Based Refresh

```python
import asyncio

async def get_or_compute(key, compute_fn, ttl=3600):
    value = await cache.get(key)
    if value is not None:
        return value
    
    # Try to acquire lock
    lock_key = f"lock:{key}"
    acquired = await redis.set(lock_key, "1", nx=True, ex=30)
    if not acquired:
        # Wait for other request to complete
        await asyncio.sleep(0.1)
        return await cache.get(key)
    
    try:
        value = await compute_fn()
        await cache.set(key, value, ttl=ttl)
        return value
    finally:
        await redis.delete(lock_key)
```

#### 3. Stale-While-Revalidate (SWR)

```python
async def get_stale_while_revalidate(key, compute_fn, ttl=3600, stale_ttl=86400):
    value, metadata = await cache.get_with_meta(key)
    if value is not None:
        age = time.time() - metadata['timestamp']
        if age < ttl:
            return value
        elif age < stale_ttl:
            # Return stale, trigger background refresh
            asyncio.create_task(refresh_in_background(key))
            return value
    
    return await compute_and_cache(key, ttl)

async def refresh_in_background(key):
    # Compute and update cache without blocking
    pass
```

---

## Negative Caching

Cache "not found" results to prevent repeated DB lookups for non-existent keys.

```python
def get_user(user_id):
    # Check negative cache first
    if cache.get(f"neg:user:{user_id}"):
        return None  # Known non-existent
    
    user = db.query("SELECT * FROM users WHERE id = %s", (user_id,))
    if not user:
        # Cache negative result (shorter TTL)
        cache.set(f"neg:user:{user_id}", True, ttl=300)
        return None
    
    cache.set(f"user:{user_id}", user, ttl=3600)
    return user
```

---

## Cache Warming / Priming

```python
def warm_cache():
    """Pre-populate cache on startup or schedule."""
    # Hot users
    hot_users = db.query("SELECT id FROM users WHERE last_active > NOW() - INTERVAL '7 days'")
    for user in hot_users:
        cache.set(f"user:{user.id}", get_user_data(user.id), ttl=3600)
    
    # Popular items
    popular_items = db.query("SELECT id FROM items ORDER BY views DESC LIMIT 1000")
    for item in popular_items:
        cache.set(f"item:{item.id}", get_item_data(item.id), ttl=7200)
```

---

## Monitoring and Metrics

```python
# Key metrics to track
metrics = {
    "cache_hits": cache.hits,
    "cache_misses": cache.misses,
    "hit_rate": cache.hits / (cache.hits + cache.misses),
    "evictions": cache.evictions,
    "memory_usage": cache.memory_usage,
    "latency_p50": cache.latency_p50,
    "latency_p99": cache.latency_p99,
}

# Alert thresholds
alerts = {
    "hit_rate < 0.8": "alert",
    "latency_p99 > 100ms": "alert",
    "memory > 80%": "alert",
    "evictions > 100/min": "alert",
}
```

---

## Common Pitfalls

| Pitfall | Problem | Solution |
|---------|---------|----------|
| **No TTL** | Memory leak, stale data | Always set TTL |
| **No negative caching** | Repeated DB hits for non-existent keys | Cache negative results (short TTL) |
| **No cache warming** | Cold start latency | Warm on deploy/schedule |
| **No monitoring** | Silent degradation | Alert on hit rate < 80% |
| **Cache stampede** | DB overload on expiry | Probabilistic early refresh / mutex |
| **Stale data** | User sees old data | Active invalidation / versioning |
| **Cache stampede on cold start** | All requests miss simultaneously | Pre-warm / staggered TTL |
| **Inconsistent invalidation** | Stale reads | Versioning / event-driven invalidation |

---

## Source References

1. *Designing Data-Intensive Applications* — Martin Kleppmann, 2017
2. Redis Documentation — https://redis.io/docs/
3. Memcached Wiki — https://github.com/memcached/memcached/wiki
4. *System Design Interview* — Alex Xu, 2020
5. Facebook Engineering — "Cache Invalidation" blog
6. *System Design Interview* — Alex Xu, Vol. 1
