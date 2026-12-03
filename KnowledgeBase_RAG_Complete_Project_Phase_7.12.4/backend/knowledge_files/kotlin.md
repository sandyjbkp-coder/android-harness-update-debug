# Kotlin Programming Language Reference

**Source**: JetBrains - Official Kotlin Documentation  
**Official URL**: https://kotlinlang.org/docs/home.html  
**Applicable Version**: Kotlin 2.0 (stable), Kotlin 1.9 (LTS)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified - official documentation  
**Status**: verified  
**Knowledge Category**: Programming Languages

## Language Fundamentals and Syntax

Kotlin is a statically-typed, general-purpose programming language developed by JetBrains. It runs on the JVM, compiles to JavaScript via Kotlin/JS, and to native binaries via Kotlin/Native. Kotlin is fully interoperable with Java and is the preferred language for Android development. Kotlin uses indentation-insensitive block structure with curly braces.

## Data Types and Variables

Kotlin distinguishes mutable (`var`) and read-only (`val`) variables:

- `Int`, `Long`, `Short`, `Byte` - signed integers
- `Double`, `Float` - floating point
- `Boolean` - true/false
- `Char` - 16-bit Unicode character
- `String` - immutable text
- `Array<T>` - fixed-size array
- `Nothing` - type with no instances

Null safety is a core feature. Types are non-nullable by default; nullable types use `?` suffix.

```kotlin
val count: Int = 42
var name: String? = "Kotlin"  // nullable
name = null  // allowed due to ?
val length: Int = name?.length ?: 0  // safe call with Elvis operator
```

## Control Flow

- `if`, `else` - expressions (return values)
- `when` - multi-way branching (powerful replacement for switch)
- `for` - iteration over iterables and ranges
- `while`, `do-while` - conditional iteration
- `break`, `continue` - loop control (with labels)
- `return` - function exit (with labels for nested scopes)

## Functions and Modules

Functions are first-class citizens and can be defined at file level (no class required). Extension functions add functionality to existing classes without inheritance. Higher-order functions accept or return functions.

```kotlin
fun add(a: Int, b: Int): Int = a + b

val numbers = listOf(1, 2, 3)
val doubled = numbers.map { it * 2 }

fun String.exclaim(): String = this + "!"  // extension function
```

## OOP and Programming Paradigms

Kotlin supports object-oriented and functional programming. Key features:

- Classes with primary constructors
- Data classes (automatic equals, hashCode, toString, copy)
- Sealed classes and sealed interfaces (restricted hierarchies)
- Object declarations (singletons)
- Companion objects (static-like members)
- Interface default methods
- Delegation (`by` keyword)

```kotlin
data class User(val name: String, val age: Int)

sealed class Result
data class Success(val data: String) : Result()
data class Error(val exception: Throwable) : Result()

object Database {
    fun connect() = /* ... */
}
```

## Collections and Data Structures

Kotlin standard library collections:

- `List<T>` - immutable list; `MutableList<T>` - mutable
- `Set<T>` / `MutableSet<T>`
- `Map<K, V>` / `MutableMap<K, V>`
- `Sequence<T>` - lazy evaluation
- `Array<T>` / specialized primitive arrays (IntArray, etc.)

Collection operations are functional-style: `map`, `filter`, `fold`, `reduce`, `flatMap`, etc.

## Error and Exception Handling

Exceptions extend `Throwable`. Kotlin does not have checked exceptions (all are unstructured). Common exceptions:

- `NullPointerException`
- `IllegalArgumentException`
- `IndexOutOfBoundsException`
- `NoSuchElementException`
- `ClassCastException`

```kotlin
try {
    val result = 10 / 0
} catch (e: ArithmeticException) {
    println("Error: ${e.message}")
} finally {
    // cleanup
}
```

## File and I/O Operations

- `java.io` and `java.nio.file` (via JVM interop)
- `kotlin.io` - basic print/readline
- `kotlin.io.path` - experimental path API

```kotlin
import java.nio.file.*

val path = Paths.get("example.txt")
Files.writeString(path, "Hello, Kotlin!")
val content = Files.readString(path)
```

## Concurrency and Asynchronous Programming

Kotlin coroutines provide structured concurrency:

- `suspend` functions - asynchronous, non-blocking
- `launch`, `async` - coroutine builders
- `CoroutineScope`, `CoroutineContext`, `Dispatcher`
- `Flow` - cold asynchronous streams
- `Channel` - hot stream between coroutines

```kotlin
import kotlinx.coroutines.*

runBlocking {
    val result = async { fetchData() }
    println(result.await())
}
```

## Memory Management and Runtime

On JVM, Kotlin uses JVM garbage collection (G1, ZGC, etc.). On Kotlin/Native, a tracing GC with reference cycles handling is used. Memory is managed by the underlying runtime; Kotlin does not introduce its own memory model.

## Package Management and Build Tools

- Gradle (Kotlin DSL - build.gradle.kts, or Groovy - build.gradle)
- Maven (pom.xml)
- Kotlin compiler: kotlinc
- Package publishing to Maven Central via Gradle

## Testing and Debugging

- KotlinTest - multi-platform testing framework
- JUnit 5 - JVM testing
- MockK - mocking library for Kotlin
- ktlint - code style enforcement
- detekt - static code analysis

## Security and Performance

- `java.security` and `javax.crypto` via JVM interop
- `kotlin.security` - basic security utilities
- Inline functions for performance (avoid lambda allocation)
- `const val` - compile-time constants
- `@JvmInline` value classes - avoid object wrapping overhead

## Common Errors and Troubleshooting

- `NullPointerException` - despite null safety, possible via platform types (Java interop)
- `UninitializedPropertyAccessException` - accessing lateinit before initialization
- `NoSuchElementException` - empty collection access
- `ClassCastException` - invalid type cast
- `IllegalStateException` - invalid operation for current state

## Source References

1. Kotlin Documentation: https://kotlinlang.org/docs/home.html
2. Kotlin Standard Library: https://kotlinlang.org/api/latest/jvm/stdlib/
3. Kotlin Coroutines: https://kotlinlang.org/docs/coroutines-guide.html
4. Kotlin/Native: https://kotlinlang.org/docs/native-overview.html
