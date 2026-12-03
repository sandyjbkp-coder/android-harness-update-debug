# Go Programming Language Reference

**Source**: The Go Programming Language - Official Documentation  
**Official URL**: https://go.dev/doc/  
**Applicable Version**: Go 1.23 (stable)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified - official documentation  
**Status**: verified  
**Knowledge Category**: Programming Languages

## Language Fundamentals and Syntax

Go is a statically-typed, compiled programming language designed at Google. It emphasizes simplicity, fast compilation, and built-in concurrency. Go uses curly braces for blocks, semicolons are inserted automatically by the lexer, and it compiles to native binaries via the `go` toolchain.

## Data Types and Variables

Numeric types:

- `int`, `int8`, `int16`, `int32`, `int64` - signed integers
- `uint`, `uint8`, `uint16`, `uint32`, `uint64`, `uintptr` - unsigned integers
- `float32`, `float64` - floating point
- `complex64`, `complex128` - complex numbers

Other types:

- `bool` - true/false
- `string` - immutable byte sequence (UTF-8 text)
- `byte` - alias for `uint8`
- `rune` - alias for `int32` (Unicode code point)
- `error` - built-in interface for error values

Variable declarations:

```go
var count int = 42
var price float64 = 19.99
name := "Go"                    // short declaration (type inferred)
const Pi = 3.14159              // untyped constant
var flag bool = true
```

## Control Flow

- `if`, `else if`, `else` - conditional branching
- `switch` - multi-way branching (no fall-through by default; `fallthrough` keyword)
- `for` - the only loop construct (can be used as while, infinite, or C-style)
- `break`, `continue` - loop control (with labels)
- `return` - function exit
- `defer` - execute function call after surrounding function returns

```go
for i := 0; i < 10; i++ {
    fmt.Println(i)
}

for condition {
    // while-style loop
}

for {
    // infinite loop
}

defer file.Close()  // runs when function returns
```

## Functions and Modules

Functions are first-class values. Functions can return multiple values. Packages organize code (directory-based). `import` brings packages into scope.

```go
package main

import "fmt"

func add(a int, b int) int {
    return a + b
}

func divide(a, b float64) (float64, error) {
    if b == 0 {
        return 0, fmt.Errorf("division by zero")
    }
    return a / b, nil
}

func main() {
    result, err := divide(10, 2)
    if err != nil {
        fmt.Println(err)
        return
    }
    fmt.Println(result)
}
```

## OOP and Programming Paradigms

Go is not object-oriented in the classical sense. There are no classes or inheritance. Instead:

- `struct` - composite data types
- Methods can be defined on any type in the same package
- Interfaces are satisfied implicitly (no `implements` keyword)
- Composition via embedding

```go
type Shape interface {
    Area() float64
}

type Circle struct {
    Radius float64
}

func (c Circle) Area() float64 {
    return 3.14159 * c.Radius * c.Radius
}

func PrintArea(s Shape) {
    fmt.Println(s.Area())
}
```

## Collections and Data Structures

Built-in:

- Arrays - fixed-size, value semantics
- Slices - dynamic, flexible views into arrays (most commonly used)
- Maps - hash tables with arbitrary comparable key types

Standard library `container` package:

- `list` - doubly-linked list
- `ring` - circular ring
- `heap` - heap operations

```go
numbers := []int{1, 2, 3, 4, 5}
numbers = append(numbers, 6)

m := map[string]int{"a": 1, "b": 2}
m["c"] = 3
```

## Error and Exception Handling

Go has no exceptions. Errors are values:

- `error` interface - `Error() string` method
- Functions return `(value, error)` pairs
- Callers check `err != nil`
- `panic` - unrecoverable errors (crashes program)
- `recover` - catch panic (rarely used outside main/package initialization)

```go
result, err := someFunction()
if err != nil {
    return fmt.Errorf("operation failed: %w", err)
}
```

## File and I/O Operations

- `os` - file operations (Open, Create, Read, Write, Close, Stat)
- `io` - reader/writer interfaces
- `bufio` - buffered I/O
- `path/filepath` - path manipulation
- `encoding/json`, `encoding/csv` - serialization

```go
file, err := os.Open("data.txt")
if err != nil {
    return err
}
defer file.Close()

content, err := io.ReadAll(file)
```

## Concurrency and Asynchronous Programming

Go's concurrency model is based on CSP (Communicating Sequential Processes):

- `goroutine` - lightweight user-space threads (`go function()`)
- `channel` - typed communication between goroutines (`chan T`)
- `select` - wait on multiple channel operations
- `sync` package - `Mutex`, `RWMutex`, `WaitGroup`, `Once`, `Pool`
- `sync/atomic` - atomic operations

```go
ch := make(chan int)

go func() {
    ch <- 42
}()

value := <-ch
fmt.Println(value)

// Select
select {
case msg := <-ch1:
    fmt.Println(msg)
case ch2 <- value:
    fmt.Println("sent")
default:
    fmt.Println("no activity")
}
```

## Memory Management and Runtime

Go uses garbage collection (concurrent, tri-color mark-and-sweep). Escape analysis determines stack vs heap allocation. No manual memory management. GC runs concurrently with program execution, minimizing pause times.

## Package Management and Build Tools

- `go` command - build, test, run, format, vet
- `go.mod` - module definition (Go modules, since Go 1.11)
- `go.sum` - dependency checksums
- `go get`, `go build`, `go test`, `go fmt`, `go vet`
- `go doc` - documentation
- Proxy: proxy.golang.org (default module proxy)

## Testing and Debugging

- `testing` package - built-in test framework
- `go test` - test runner
- `go test -cover` - coverage analysis
- `go test -race` - race detector
- `go benchmark` - performance testing
- `pprof` - profiling (CPU, memory, block, mutex)
- `dlv` - Delve debugger

## Security and Performance

- `crypto` package - cryptographic primitives (hash, cipher, TLS)
- `net/http` - HTTP client/server
- `context` package - cancellation, timeouts, request-scoped values
- Build tags for conditional compilation
- `go build -ldflags` - linker flags

## Common Errors and Troubleshooting

- `nil pointer dereference` - calling method on nil pointer/interface
- `index out of range` - slice/array index error
- `invalid memory address` - nil pointer access
- `data race` - concurrent unsynchronized access (caught by `-race`)
- `deadlock` - goroutine waiting forever
- `send on closed channel` - panic

## Source References

1. Go Documentation: https://go.dev/doc/
2. Go Tour: https://tour.golang.org/
3. Go Specification: https://go.dev/ref/spec
4. Go Blog: https://go.dev/blog/
