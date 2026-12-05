# Java Programming Language Reference

**Source**: Oracle - Official Java Platform Documentation  
**Official URL**: https://docs.oracle.com/en/java/  
**Applicable Version**: Java 21 (LTS), Java 17 (LTS)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified - official documentation  
**Status**: verified  
**Knowledge Category**: Programming Languages

## Language Fundamentals and Syntax

Java is a class-based, object-oriented, statically-typed programming language. Source code compiles to bytecode executed by the Java Virtual Machine (JVM). Java uses curly braces for block structure and semicolons to terminate statements.

## Data Types and Variables

Java has 8 primitive types:

- `byte` (8-bit), `short` (16-bit), `int` (32-bit), `long` (64-bit) - signed integers
- `float` (32-bit), `double` (64-bit) - IEEE 754 floating point
- `boolean` - true/false
- `char` (16-bit) - UTF-16 code unit

Reference types include classes, interfaces, arrays, and enums. Variables must be declared with a type before use.

```java
int count = 42;
double price = 19.99;
boolean flag = true;
String message = "Hello, Java";
```

## Control Flow

- `if`, `else if`, `else` - conditional branching
- `switch` - multi-way branching (Java 14+ switch expressions)
- `for`, `for-each`, `while`, `do-while` - iteration
- `break`, `continue` - loop control
- `return` - method exit

## Functions and Modules

Methods are defined within classes. Java does not support standalone functions outside classes (static methods serve this role). Packages organize classes into namespaces using `package` declarations. `import` statements bring classes into scope.

```java
public class Calculator {
    public static int add(int a, int b) {
        return a + b;
    }
}
```

## OOP and Programming Paradigms

Java is primarily object-oriented. Everything (except primitives) is an object. Key OOP features:

- Classes and objects
- Single inheritance (`extends`), multiple interface implementation (`implements`)
- Encapsulation (private fields, public methods)
- Polymorphism (method overriding, overloading)
- Abstraction (abstract classes, interfaces)
- `static` members, `final` constants/classes/methods

```java
public interface Drawable {
    void draw();
}

public class Circle implements Drawable {
    private double radius;
    public void draw() { /* implementation */ }
}
```

## Collections and Data Structures

Java Collections Framework in `java.util`:

- `List` - `ArrayList`, `LinkedList`
- `Set` - `HashSet`, `TreeSet`, `LinkedHashSet`
- `Map` - `HashMap`, `TreeMap`, `LinkedHashMap`
- `Queue` - `PriorityQueue`, `ArrayDeque`
- `Collections` utility class for sorting, searching, etc.

## Error and Exception Handling

Exceptions extend `Throwable`. Two categories:

- `Error` - serious JVM problems (OutOfMemoryError, StackOverflowError)
- `Exception` - recoverable conditions
  - `RuntimeException` - unchecked (NullPointerException, ArrayIndexOutOfBoundsException)
  - Checked exceptions (IOException, SQLException) - must be declared or caught

```java
try {
    int result = 10 / 0;
} catch (ArithmeticException e) {
    System.err.println("Error: " + e.getMessage());
} finally {
    // cleanup
}
```

## File and I/O Operations

- `java.io` - byte/character streams (FileInputStream, BufferedReader, etc.)
- `java.nio.file` - modern file API (Paths, Files, WatchService)
- `java.nio.channels` - channel-based I/O

```java
import java.nio.file.*;

Path path = Paths.get("example.txt");
Files.writeString(path, "Hello, Java!");
String content = Files.readString(path);
```

## Concurrency and Asynchronous Programming

- `java.lang.Thread` - OS threads
- `java.util.concurrent` - ExecutorService, ThreadPoolExecutor, CompletableFuture
- `synchronized` keyword - intrinsic locks
- `volatile` - visibility guarantee
- `java.util.concurrent.locks` - ReentrantLock, ReadWriteLock
- `java.util.concurrent.atomic` - atomic variables

```java
ExecutorService executor = Executors.newFixedThreadPool(4);
CompletableFuture.supplyAsync(() -> compute())
    .thenAccept(System.out::println);
```

## Memory Management and Runtime

JVM uses garbage collection (GC) for automatic memory management. GC algorithms include G1 (default), ZGC, Shenandoah, Parallel, Serial. Memory areas: heap, stack, metaclass, code cache. JIT compiler optimizes hot code at runtime.

## Package Management and Build Tools

- Maven - project management and build (pom.xml)
- Gradle - flexible build automation (build.gradle)
- Ant - legacy build tool
- JDK tools: javac, java, jar, javadoc

## Testing and Debugging

- JUnit 5 - standard testing framework
- Mockito - mocking framework
- jdb - command-line debugger
- java.util.logging - built-in logging
- jvisualvm, jconsole - monitoring tools

## Security and Performance

- `java.security` - cryptography, authentication, access control
- `javax.crypto` - encryption/decryption
- `java.security.cert` - certificate management
- JIT compilation, escape elimination, GC tuning for performance

## Common Errors and Troubleshooting

- `NullPointerException` - calling method on null reference
- `ArrayIndexOutOfBoundsException` - invalid array index
- `ClassNotFoundException` - class not on classpath
- `NoClassDefFoundError` - class definition missing at runtime
- `OutOfMemoryError` - heap exhausted
- `StackOverflowError` - excessive recursion

## Source References

1. Java Platform, Standard Edition API Specification: https://docs.oracle.com/en/java/javase/21/docs/api/
2. Java Language Specification: https://docs.oracle.com/javase/specs/
3. Oracle Java Tutorials: https://docs.oracle.com/javase/tutorial/
4. JVM Specification: https://docs.oracle.com/javase/specs/jvms/
