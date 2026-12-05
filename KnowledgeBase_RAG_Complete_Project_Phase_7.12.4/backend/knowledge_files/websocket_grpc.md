# WebSocket and gRPC

**Source**: IETF RFC 6455 (WebSocket), RFC 7692 (WebSocket Compression), RFC 8441 (HTTP/3 QUIC); gRPC Official Documentation — https://grpc.io/docs/; Protocol Buffers Documentation — https://protobuf.dev/; HTTP/2 RFC 7540/9113; HTTP/3 RFC 9114  
**Official URL**: https://www.rfc-editor.org/rfc/rfc6455, https://grpc.io/docs/, https://protobuf.dev/  
**Applicable Version**: WebSocket Protocol (RFC 6455), gRPC 1.x, Protocol Buffers 3.x  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified  
**Status**: verified  
**Knowledge Category**: Computer Networks

## Terminology and Search Aliases

- WebSocket — WebSockets, WS, WSS
- WebSocket Protocol — RFC 6455
- gRPC — gRPC Remote Procedure Calls, Google RPC
- Protocol Buffers — Protobuf, proto3, .proto
- RPC — Remote Procedure Call
- HTTP/2 — h2, HTTP/2
- HTTP/3 — h3, HTTP/3
- QUIC — Quick UDP Internet Connections
- Protocol Buffers — protobuf, proto3
- Serialization — Serialization, Marshaling
- Unary RPC — Unary Call
- Server Streaming RPC — Server Streaming
- Client Streaming RPC — Client Streaming
- Bidirectional Streaming RPC — Bidi Streaming
- Deadline — Timeout, Cancellation
- Metadata — Headers, Metadata
- Status Codes — gRPC Status Codes
- Interceptor — Middleware, Interceptor
- Load Balancing — Client-side, Server-side, Proxy
- Health Checking — Health Check
- Reflection — Server Reflection
- Code Generation — protoc, protoc-gen-go, protoc-gen-grpc

## WebSocket Protocol (RFC 6455)

### Overview

**WebSocket** provides full-duplex communication over a single TCP connection. Unlike HTTP's request-response model, WebSocket enables real-time, bidirectional communication with minimal overhead.

### Handshake (HTTP Upgrade)

**Client Request**:
```
GET /ws HTTP/1.1
Host: example.com
Upgrade: websocket
Connection: Upgrade
Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==
Sec-WebSocket-Version: 13
Origin: https://example.com
```

**Server Response**:
```
HTTP/1.1 101 Switching Protocols
Upgrade: websocket
Connection: Upgrade
Sec-WebSocket-Accept: s3pPLMBiTxaQ9kYGzzhZRbK+xOo=
```

**Key Points**:
- `Sec-WebSocket-Key`: Base64-encoded 16-byte random nonce
- `Sec-WebSocket-Accept`: `base64(sha1(key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11"))`
- `Sec-WebSocket-Version`: Must be 13
- `Origin`: CSRF protection (same-origin policy)

### Frame Format

```
 0                   1                   2                   3
 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
|F|R|R|R| Opcode |M| Payload len | Extended payload length     |
|I|S|S|S| (4)    |A| (7) / (16/64)| (if len==126/127)          |
|N|V|V|V|        |S|             | (if len==126/127)          |
| |1|2|3|        |K|             |                              |
+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+-+
| Extended payload length continued (if payload len == 127)     |
+ - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - +
| Masking-key (if MASK=1)                                       |
+ - - - - - - - - - - - - - - - - - - - - - - - - - - - - - - +
| Payload Data                                                  |
+---------------------------------------------------------------+
```

**Fields**:
- **FIN** (1 bit): Final fragment
- **RSV1-3** (3 bits): Reserved for extensions
- **Opcode** (4 bits): Frame type
- **MASK** (1 bit): Client-to-server frames must be masked
- **Payload Length** (7/16/64 bits): Payload length
- **Masking Key** (32 bits): If MASK=1, 4-byte key
- **Payload Data**: Application data

### Opcodes

| Opcode | Name | Purpose |
|--------|------|---------|
| 0x0 | Continuation | Continuation frame |
| 0x1 | Text | UTF-8 text data |
| 0x2 | Binary | Binary data |
| 0x8 | Connection Close | Close connection |
| 0x9 | Ping | Keepalive/ping |
| 0xA | Pong | Response to ping |

### Masking

- **Client → Server**: Must be masked (MASK=1)
- **Server → Client**: Must NOT be masked (MASK=0)
- **Algorithm**: `transformed[i] = payload[i] XOR mask[i % 4]`

### Connection Lifecycle

1. **Handshake**: HTTP Upgrade
2. **Open**: Bidirectional frames
3. **Ping/Pong**: Keepalive (opcode 0x9/0xA)
4. **Close**: Close frame (opcode 0x8) with status code

### Close Status Codes

| Code | Name | Meaning |
|------|------|---------|
| 1000 | Normal Closure | Normal |
| 1001 | Going Away | Endpoint leaving |
| 1002 | Protocol Error | Protocol violation |
| 1003 | Unsupported Data | Unsupported data type |
| 1007 | Invalid Payload | Invalid UTF-8 in text frame |
| 1008 | Policy Violation | Policy violation |
| 1009 | Too Large | Frame too large |
| 1011 | Server Error | Unexpected server error |

### WebSocket Extensions

- **Per-Message Deflate** (RFC 7692): Compression
- **Custom**: Subprotocols (Sec-WebSocket-Protocol)

### WebSocket Security

- **Origin Validation**: Verify `Origin` header
- **Same-Origin Policy**: Browser enforces
- **WSS**: WebSocket over TLS (wss://)
- **Subprotocol Negotiation**: Sec-WebSocket-Protocol

### WebSocket API (JavaScript)

```javascript
const ws = new WebSocket('wss://example.com/ws');

ws.onopen = () => { ws.send('Hello'); };
ws.onmessage = (event) => { console.log(event.data); };
ws.onerror = (error) => { console.error(error); };
ws.onclose = (event) => { console.log(event.code, event.reason); };

// Binary data
ws.binaryType = 'arraybuffer';
ws.send(new ArrayBuffer(16));
```

---

## gRPC (gRPC Remote Procedure Calls)

### Overview

**gRPC** is a high-performance, open-source RPC framework developed by Google. It uses HTTP/2 for transport, Protocol Buffers for serialization, and supports multiple languages.

### Core Concepts

| Concept | Description |
|---------|-------------|
| **Service** | Collection of RPC methods |
| **Method** | Single RPC endpoint (unary/streaming) |
| **Message** | Protocol Buffer message (request/response) |
| **Stub** | Client-side proxy (generated) |
| **Channel** | Connection to server |
| **Interceptor** | Middleware for cross-cutting concerns |

### Service Definition (Protocol Buffers)

```protobuf
// greet.proto
syntax = "proto3";

package greet;

service Greeter {
  // Unary RPC
  rpc SayHello (HelloRequest) returns (HelloReply);

  // Server streaming
  rpc SayHelloStream (HelloRequest) returns (stream HelloReply);

  // Client streaming
  rpc SayHelloClientStream (stream HelloRequest) returns (HelloReply);

  // Bidirectional streaming
  rpc SayHelloBidi (stream HelloRequest) returns (stream HelloReply);
}

message HelloRequest {
  string name = 1;
  int32 count = 2;
}

message HelloReply {
  string message = 1;
  int32 count = 2;
}
```

### Four RPC Types

| Type | Client | Server | Use Case |
|--------|--------|--------|----------|
| **Unary** | 1 request | 1 response | Simple request-response |
| **Server Streaming** | 1 request | Stream of responses | Large responses, streaming data |
| **Client Streaming** | Stream of requests | 1 response | Upload, batch processing |
| **Bidirectional** | Stream of requests | Stream of responses | Chat, real-time sync |

### Protocol Buffers (proto3)

**Field Types**:
| Type | Proto | C++ | Java | Go | Python |
|------|-------|-----|------|----|--------|
| int32 | int32 | int32 | int | int32 | int |
| int64 | int64 | int64 | long | int64 | int |
| uint32 | uint32 | uint32 | int | uint32 | int |
| bool | bool | bool | boolean | bool | bool |
| string | string | string | String | string | str |
| bytes | bytes | string | ByteString | []byte | bytes |
| repeated | repeated | vector<> | List<> | [] | list |
| map | map<K,V> | map<> | Map<> | map | dict |

**Field Rules**:
- `singular`: Exactly 0 or 1 (default)
- `repeated`: 0 or more (list/array)
- `map<key, value>`: Associative map

**Well-Known Types**: `google.protobuf.Timestamp`, `Duration`, `Any`, `Empty`, `FieldMask`, `Struct`, `Value`, `ListValue`

### gRPC over HTTP/2

**Mapping**:
- Each RPC = HTTP/2 stream
- Headers = Metadata (key-value pairs)
- Trailers = Status + Trailing Metadata
- Unary = HEADERS + DATA + HEADERS
- Streaming = Multiple DATA frames

**Headers (Metadata)**:
```
:method = POST
:scheme = http/https
:path = /package.Service/Method
:authority = host:port
content-type = application/grpc
grpc-timeout = 10S
custom-metadata = value
```

**Trailers**:
```
grpc-status = 0 (OK)
grpc-message = ""
custom-trailer = value
```

### gRPC Status Codes

| Code | Name | HTTP | Description |
|------|------|------|-------------|
| 0 | OK | 200 | Success |
| 1 | CANCELLED | 499 | Client cancelled |
| 2 | UNKNOWN | 500 | Unknown error |
| 3 | INVALID_ARGUMENT | 400 | Bad request |
| 4 | DEADLINE_EXCEEDED | 504 | Timeout |
| 5 | NOT_FOUND | 404 | Not found |
| 6 | ALREADY_EXISTS | 409 | Conflict |
| 7 | PERMISSION_DENIED | 403 | No permission |
| 7 | RESOURCE_EXHAUSTED | 429 | Rate limited |
| 9 | FAILED_PRECONDITION | 400 | Precondition failed |
| 10 | ABORTED | 409 | Aborted |
| 11 | OUT_OF_RANGE | 400 | Out of range |
| 12 | UNIMPLEMENTED | 501 | Not implemented |
| 13 | INTERNAL | 500 | Internal error |
| 14 | UNAVAILABLE | 503 | Service unavailable |
| 15 | DATA_LOSS | 500 | Data corruption |
| 16 | UNAUTHENTICATED | 401 | Auth required |

### Deadlines and Cancellation

```go
// Client sets deadline
ctx, cancel := context.WithTimeout(context.Background(), 5*time.Second)
defer cancel()
resp, err := client.SayHello(ctx, &pb.HelloRequest{Name: "World"})

// Server checks deadline
func (s *Server) SayHello(ctx context.Context, req *pb.HelloRequest) (*pb.HelloReply, error) {
    select {
    case <-ctx.Done():
        return nil, status.Error(codes.DeadlineExceeded, "deadline exceeded")
    default:
        // process
    }
}
```

### Metadata (Headers)

```go
// Client sends metadata
md := metadata.Pairs("authorization", "Bearer token", "x-request-id", "123")
ctx = metadata.NewOutgoingContext(context.Background(), md)

// Server reads metadata
md, ok := metadata.FromIncomingContext(ctx)
auth := md.Get("authorization")
```

### Interceptors

```go
// Unary interceptor
func loggingInterceptor(ctx context.Context, req interface{}, info *grpc.UnaryServerInfo, handler grpc.UnaryHandler) (interface{}, error) {
    log.Printf("Method: %s", info.FullMethod)
    return handler(ctx, req)
}

// Stream interceptor
func streamInterceptor(srv interface{}, ss grpc.ServerStream, info *grpc.StreamServerInfo, handler grpc.StreamHandler) error {
    return handler(srv, ss)
}

// Register
grpc.NewServer(grpc.UnaryInterceptor(loggingInterceptor), grpc.StreamInterceptor(streamInterceptor))
```

### Load Balancing

| Strategy | Description |
|----------|-------------|
| **Round Robin** | Distribute evenly |
| **Least Request** | Least active requests |
| **Consistent Hash** | Session affinity |
| **Custom** | Custom balancer |

### Health Checking

```protobuf
service Health {
  rpc Check (HealthCheckRequest) returns (HealthCheckResponse);
  rpc Watch (HealthCheckRequest) returns (stream HealthCheckResponse);
}

message HealthCheckRequest {
  string service = 1;
}

message HealthCheckResponse {
  enum ServingStatus {
    UNKNOWN = 0;
    SERVING = 1;
    NOT_SERVING = 2;
  }
  ServingStatus status = 1;
}
```

### Reflection (Service Discovery)

```go
import "google.golang.org/grpc/reflection"

// Enable reflection
reflection.Register(server)
```

### gRPC vs REST vs WebSocket

| Aspect | gRPC | REST | WebSocket |
|--------|------|------|-----------|
| Protocol | HTTP/2 | HTTP/1.1/2 | WS/WSS |
| Serialization | Protobuf (binary) | JSON | Text/Binary |
| Contract | .proto (strict) | OpenAPI/Swagger | None |
| Streaming | Native (4 types) | SSE/Chunked | Native (full-duplex) |
| Browser Support | gRPC-Web | Native | Native |
| Code Gen | Yes (multi-lang) | Optional | Manual |
| Performance | High (binary, multiplexing) | Medium | High |

### gRPC-Web (Browser Support)

- Proxy: Envoy, gRPC-Web proxy
- Translates gRPC → HTTP/1.1 + JSON/Protobuf
- Limited streaming support

## Source References

1. RFC 6455 — The WebSocket Protocol
2. RFC 7692 — Compression Extensions for WebSocket
3. gRPC Documentation — https://grpc.io/docs/
3. Protocol Buffers Documentation — https://protobuf.dev/
4. HTTP/2 RFC 7540 / RFC 9113
5. HTTP/3 RFC 9114
6. Protocol Buffers Language Guide — https://protobuf.dev/programming-guides/
