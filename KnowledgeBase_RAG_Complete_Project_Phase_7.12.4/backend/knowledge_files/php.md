# PHP Programming Language Reference

**Source**: The PHP Group - Official PHP Documentation  
**Official URL**: https://www.php.net/docs.php  
**Applicable Version**: PHP 8.4 (stable), PHP 8.3 (previous stable)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified - official documentation  
**Status**: verified  
**Knowledge Category**: Programming Languages

## Language Fundamentals and Syntax

PHP is a server-side, general-purpose scripting language originally designed for web development. PHP code is embedded in HTML or executed standalone via the CLI. PHP is interpreted by the Zend Engine. PHP uses C-style syntax with curly braces for blocks and semicolons as statement terminators. PHP is dynamically typed with optional type declarations.

## Data Types and Variables

Scalar types:

- `string` - text
- `int` - integers (platform-dependent size, typically 64-bit)
- `float` (or `double`) - floating point
- `bool` - true/false

Compound types:

- `array` - ordered map (can act as list, dictionary, stack, queue)
- `object` - class instances
- `callable` - functions/closures

Special types:

- `null` - NULL value
- `resource` - external resource handles
- `mixed` - any type (PHP 8.0+)
- `void` - no return value

Variables start with `$` and are dynamically typed:

```php
$count = 42;           // int
$price = 19.99;        // float
$name = "PHP";         // string
$flag = true;          // bool
$items = [1, 2, 3];    // array
$nothing = null;       // NULL
```

Type declarations (PHP 7.0+):

```php
function add(int $a, int $b): int {
    return $a + $b;
}

function greet(string $name): string {
    return "Hello, $name";
}
```

## Control Flow

- `if`, `elseif`, `else` - conditional branching
- `switch` - multi-way branching
- `for`, `foreach`, `while`, `do...while` - iteration
- `break`, `continue` - loop control
- `return` - function exit
- `match` (PHP 8.0+) - expression-based multi-way branching

```php
foreach ($items as $key => $value) {
    echo "$key: $value\n";
}

$result = match ($status) {
    200 => "OK",
    404 => "Not Found",
    default => "Unknown",
};
```

## Functions and Modules

Functions can be defined globally or within classes. PHP supports variadic functions, default parameter values, named arguments (PHP 8.0+), and arrow functions (closures, PHP 7.4+).

```php
function add(int $a, int $b): int {
    return $a + $b;
}

function greet(string $name, string $greeting = "Hello"): string {
    return "$greeting, $name";
}

$multiply = fn(int $a, int $b) => $a * $b;

// Named arguments (PHP 8.0+)
$result = add(b: 5, a: 3);
```

Files are organized into namespaces (`namespace` keyword) and autoloaded via PSR-4 or Composer's autoloader.

## OOP and Programming Paradigms

PHP supports object-oriented programming:

- Classes, objects, properties, methods
- Inheritance (`extends`)
- Interfaces (`implements`)
- Abstract classes and methods
- Traits (horizontal code reuse)
- Visibility: `public`, `protected`, `private`
- `static` members
- `final` classes and methods
- `readonly` classes and properties (PHP 8.1+)

```php
interface PaymentMethod {
    public function process(float $amount): bool;
}

abstract class AbstractPayment implements PaymentMethod {
    protected string $currency;
    
    public function __construct(string $currency) {
        $this->currency = $currency;
    }
    
    abstract public function validate(): bool;
}

final class CreditCardPayment extends AbstractPayment {
    public function validate(): bool {
        return true;
    }
    
    public function process(float $amount): bool {
        return $this->validate();
    }
}
```

## Collections and Data Structures

PHP's `array` type serves as both ordered list and hash map. SPL (Standard PHP Library) provides:

- `SplFixedArray` - fixed-size array
- `SplDoublyLinkedList` - doubly-linked list
- `SplStack`, `SplQueue` - stack and queue
- `SplHeap`, `SplMinHeap`, `SplMaxHeap` - heap
- `SplObjectStorage` - object map

```php
$list = [1, 2, 3];
$map = ["key" => "value"];
$stack = new SplStack();
$stack->push("first");
```

## Error and Exception Handling

PHP uses exceptions (`try`, `catch`, `finally`, `throw`) and error levels:

- `ErrorException` - convertible errors
- `Error` - internal PHP errors (TypeError, ArgumentCountError, etc.)
- `Exception` - application-level exceptions
- `Throwable` - base interface for both `Error` and `Exception`

```php
try {
    $result = 10 / 0;
} catch (DivisionByZeroError $e) {
    error_log("Error: " . $e->getMessage());
} catch (Throwable $e) {
    error_log("Throwable: " . $e->getMessage());
} finally {
    echo "Cleanup\n";
}
```

PHP 8.0 throws `TypeError` for invalid type arguments, `ValueError` for invalid values, and `UnhandledMatchError` for non-exhaustive `match`.

## File and I/O Operations

- `fopen`, `fread`, `fwrite`, `fclose` - file handles
- `file_get_contents`, `file_put_contents` - simple read/write
- `file_exists`, `is_readable`, `is_writable` - checks
- `glob` - pattern matching
- `SplFileObject` - object-oriented file access

```php
$content = file_get_contents("input.txt");
file_put_contents("output.txt", "Hello, PHP!");

$file = new SplFileObject("data.txt");
while (!$file->eof()) {
    echo $file->fgets();
}
```

## Concurrency and Asynchronous Programming

PHP is primarily single-threaded and synchronous:

- `pcntl` - process control (fork, signals) - CLI only
- `posix` - POSIX functions - CLI only
- `pthreads` - multi-threading extension (not in main PHP)
- `ext-async` / ReactPHP - event-driven async (third-party)
- `Swoole` - high-performance async framework (third-party)
- `amqp` - message queues

PHP-FPM handles concurrent requests via separate processes, not threads.

## Memory Management and Runtime

PHP uses reference counting with cycle detection for memory management. The Zend Engine manages memory via `emalloc`, `efree`, etc. There is no manual memory management. Memory limits are configurable via `memory_limit` ini setting.

OPcache caches compiled opcodes for performance. JIT compiler (PHP 8.0+) compiles hot code to machine code at runtime.

## Package Management and Build Tools

- Composer - dependency manager and autoloader (standard for PHP)
- `composer.json` - project manifest
- `composer.lock` - locked dependencies
- Packagist - default package repository
- PEAR - legacy package system (mostly obsolete)
- PHPUnit - testing (not build tool, but standard)

## Testing and Debugging

- PHPUnit - standard unit testing framework
- Xdebug - debugger and profiler
- `var_dump()`, `print_r()` - debugging output
- `error_log()` - logging
- `assert()` - runtime assertions
- PHPSpec - behavior-driven development

## Security and Performance

- `password_hash()`, `password_verify()` - secure password hashing
- `hash()` - cryptographic hashing
- `openssl_*` functions - encryption/decryption
- `htmlspecialchars()` - XSS prevention
- `filter_var()` - input validation/sanitization
- Prepared statements (PDO) - SQL injection prevention
- OPcache - opcode caching
- Preloading (PHP 7.4+) - performance optimization

## Common Errors and Troubleshooting

- `Fatal error: Uncaught TypeError` - type mismatch
- `Fatal error: Uncaught Error` - internal PHP error
- `Warning` - non-fatal issues
- `Notice` - minor issues (undefined variable, etc.)
- `Deprecated` - functionality removed in future versions
- `Maximum execution time exceeded` - script timeout

## Source References

1. PHP Manual: https://www.php.net/manual/
2. PHP Language Reference: https://www.php.net/manual/en/langref.php
3. PHP RFCs: https://wiki.php.net/rfc
4. Composer Documentation: https://getcomposer.org/doc/
5. PHP-FIG Standards: https://www.php-fig.org/
