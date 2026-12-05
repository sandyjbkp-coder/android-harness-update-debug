# Rust Programming Language Reference

**Source**: The Rust Programming Language - Official Documentation  
**Official URL**: https://doc.rust-lang.org/  
**Applicable Version**: Rust 1.82 (stable, 2026 edition)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified - official documentation  
**Status**: verified  
**Knowledge Category**: Programming Languages

## Language Fundamentals and Syntax

Rust is a multi-paradigm, statically-typed systems programming language focused on safety, speed, and concurrency. Rust guarantees memory safety without garbage collection through its ownership and borrowing system. Rust uses curly braces for block structure and compiles to native code via LLVM.

## Data Types and Variables

Scalar types:

- `i8`, `i16`, `i32`, `i64`, `i128` - signed integers
- `u8`, `u16`, `u32`, `u64`, `u128` - unsigned integers
- `f32`, `f64` - floating point
- `bool` - true/false
- `char` - Unicode scalar value

Compound types:

- `Tuple` - fixed-size heterogeneous group
- `Array` - fixed-size homogeneous group
- `Slice` - view into data (`&[T]`)
- `str` - string slice (`&str`)
- `String` - heap-allocated growable string

Variable bindings:

```rust
let count: i32 = 42;          // immutable by default
let mut price: f64 = 19.99;   // mutable
const MAX: u32 = 100;         // compile-time constant
let name: &str = "Rust";      // string slice
```

## Control Flow

- `if`, `else if`, `else` - expressions (return values)
- `loop` - infinite loop
- `while`, `while let` - conditional iteration
- `for` - iteration over iterables
- `match` - exhaustive pattern matching
- `break`, `continue` - loop control (with labels)
- `return` - function exit

## Functions and Modules

Functions use `fn`. Modules use `mod`. Crates are compilation units. `use` imports items. Privacy is module-based (items are private by default, `pub` makes public).

```rust
fn add(a: i32, b: i32) -> i32 {
    a + b  // last expression is return value (no semicolon)
}

fn greet(name: &str, greeting: &str = "Hello") -> String {
    format!("{}, {}", greeting, name)
}
```

Rust does not support default parameters in functions (use builder pattern or multiple functions).

## OOP and Programming Paradigms

Rust supports procedural, functional, and object-oriented patterns but without classical inheritance:

- `struct` - data structures
- `enum` - sum types with data variants
- `trait` - shared behavior (like interfaces)
- `impl` - implement traits or methods on types
- Trait bounds for generics

```rust
trait Drawable {
    fn draw(&self);
}

struct Circle {
    radius: f64,
}

impl Drawable for Circle {
    fn draw(&self) {
        println!("Drawing circle with radius {}", self.radius);
    }
}
```

## Collections and Data Structures

Standard library collections (`std::collections`):

- `Vec<T>` - growable array
- `VecDeque<T>` - double-ended queue
- `String` - UTF-8 encoded, growable string
- `HashMap<K, V>` - hash table
- `HashSet<T>` - hash set
- `BTreeMap<K, V>` - ordered map
- `BTreeSet<T>` - ordered set
- `BinaryHeap<T>` - priority queue
- `LinkedList<T>` - doubly-linked list

Iterators are lazy and chainable: `map`, `filter`, `fold`, `collect`.

## Error and Exception Handling

Rust has no exceptions. Error handling uses:

- `Result<T, E>` - success or failure
- `Option<T>` - some value or none
- `?` operator - propagate errors
- `panic!` - unrecoverable errors (thread crashes)
- `unwrap()`, `expect()` - extract value or panic

```rust
use std::fs::File;
use std::io::Read;

fn read_file(path: &str) -> Result<String, std::io::Error> {
    let mut file = File::open(path)?;
    let mut contents = String::new();
    file.read_to_string(&mut contents)?;
    Ok(contents)
}
```

## File and I/O Operations

- `std::fs` - file system operations
- `std::io` - input/output traits (`Read`, `Write`, `BufReader`, `BufWriter`)
- `std::path` - path manipulation (`Path`, `PathBuf`)

```rust
use std::fs;

fs::write("output.txt", "Hello, Rust!")?;
let contents = fs::read_to_string("input.txt")?;
```

## Concurrency and Asynchronous Programming

- `std::thread` - OS threads (1:1 mapping)
- `std::sync::Mutex`, `RwLock` - synchronization
- `std::sync::Arc` - atomic reference counting
- `std::sync::mpsc` - message passing channels
- `std::pin` - pin values in memory
- Async/await (stable) - requires executor (tokio, async-std, smol)

```rust
use std::thread;

let handle = thread::spawn(|| {
    println!("Hello from thread");
});
handle.join().unwrap();

// Async (requires runtime like tokio)
async fn fetch_data() -> Result<String, reqwest::Error> {
    let response = reqwest::get("https://example.com").await?;
    response.text().await
}
```

## Memory Management and Runtime

Rust's ownership system:

- Each value has a single owner
- Ownership can be moved or borrowed (`&T` shared, `&mut T` exclusive)
- Borrow checker enforces rules at compile time
- Lifetimes ensure references don't outlive data
- Drop trait runs cleanup when values go out of scope
- No garbage collector; deterministic destruction

```rust
let s1 = String::from("hello");
let s2 = s1;  // ownership moved, s1 invalidated
let len = &s1; // ERROR: s1 no longer valid
```

## Package Management and Build Tools

- Cargo - build system and package manager (builds, tests, docs)
- `Cargo.toml` - manifest with dependencies
- `Cargo.lock` - locked dependency versions
- crates.io - public package registry
- `rustc` - compiler
- `rustup` - toolchain installer and manager

## Testing and Debugging

- Built-in `#[test]` attribute and `assert!` macros
- `cargo test` - test runner
- `cargo doc` - documentation generation
- `rustfmt` - code formatter
- `clippy` - linting tool
- GDB, LLDB - debuggers
- `RUST_BACKTRACE=1` - panic backtraces

## Security and Performance

- Memory safety without GC (ownership + borrow checker)
- Zero-cost abstractions (no runtime cost for abstractions)
- `unsafe` block - opt out of safety checks (FFI, raw pointers)
- `const fn` - compile-time function execution
- Link-time optimization (LTO)

## Common Errors and Troubleshooting

- `borrow checker errors` - invalid references or conflicting borrows
- `use of moved value` - accessing after move
- `lifetime elision errors` - missing lifetime annotations
- `index out of bounds` - panic on invalid slice access
- `unwrap panic` - calling unwrap on None/Err

## Source References

1. The Rust Programming Language (Book): https://doc.rust-lang.org/book/
2. Rust Reference: https://doc.rust-lang.org/reference/
3. Rust Standard Library: https://doc.rust-lang.org/std/
4. Rust by Example: https://doc.rust-lang.org/rust-by-example/
