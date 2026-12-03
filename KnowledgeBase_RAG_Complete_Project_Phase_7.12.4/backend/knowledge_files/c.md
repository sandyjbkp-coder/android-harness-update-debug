# C Programming Language Reference

**Source**: ISO/IEC - C Standards Committee  
**Official URL**: https://www.open-std.org/jtc1/sc22/wg14/  
**Applicable Version**: ISO/IEC 9899:2024 (C23), C17 (C18)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified - official standards documentation  
**Status**: verified  
**Knowledge Category**: Programming Languages

## Language Fundamentals and Syntax

C is a general-purpose, procedural, statically-typed programming language developed in the early 1970s. It provides low-level memory access, a simple keyword set, and a clean style. C source compiles to machine code via compilers such as GCC, Clang, or MSVC. C uses curly braces for block structure and semicolons as statement terminators.

## Data Types and Variables

C fundamental types:

- `char` - character (typically 8-bit)
- `short`, `int`, `long`, `long long` - signed integers
- `unsigned` variants - unsigned integers
- `float`, `double`, `long double` - floating point
- `_Bool` (C99) - boolean (0 or 1)
- `void` - no type

Variables must be declared before use. C does not initialize local variables automatically.

```c
int count = 42;
double price = 19.99;
char grade = 'A';
int *ptr = &count;  // pointer
```

## Control Flow

- `if`, `else if`, `else` - conditional branching
- `switch` - multi-way branching on integer types
- `for`, `while`, `do...while` - iteration
- `break`, `continue`, `goto` - control transfer
- `return` - function exit

## Functions and Modules

Functions are the basic unit of code organization. C does not support nested functions (GCC extension), function overloading, or default parameters. Header files (`.h`) declare interfaces; source files (`.c`) contain implementations. The preprocessor handles `#include`, `#define`, `#ifdef`, etc.

```c
#include <stdio.h>

int add(int a, int b) {
    return a + b;
}

int main(void) {
    printf("%d\n", add(3, 4));
    return 0;
}
```

## OOP and Programming Paradigms

C is procedural, not object-oriented. OOP patterns can be simulated using structs with function pointers, but there is no built-in inheritance, polymorphism, or encapsulation. C supports procedural and modular programming.

## Collections and Data Structures

C has no built-in collection library. Programmers implement arrays, linked lists, hash tables, trees manually or use third-party libraries (glib, uthash). Standard library provides `qsort` and `bsearch` for arrays.

## Error and Exception Handling

C has no exceptions. Errors are signaled via return values and `errno` (from `<errno.h>`). Common patterns:

- Return -1 or NULL on failure, set `errno`
- Use `perror()` or `strerror(errno)` for messages
- Check pointer return values against NULL

```c
FILE *f = fopen("data.txt", "r");
if (f == NULL) {
    perror("fopen failed");
    return 1;
}
```

## File and I/O Operations

- `<stdio.h>` - formatted and unformatted I/O (fopen, fread, fprintf, etc.)
- `<fcntl.h>`, `<unistd.h>` - POSIX file descriptors (open, read, write, close)
- `<stdarg.h>` - variable argument lists

```c
FILE *fp = fopen("output.txt", "w");
if (fp) {
    fprintf(fp, "Hello, C\n");
    fclose(fp);
}
```

## Concurrency and Asynchronous Programming

- C11 `<threads.h>` - thread creation, mutexes, condition variables
- `<stdatomic.h>` - atomic operations
- POSIX threads (pthreads) - widely used on Unix-like systems
- Platform-specific async I/O (epoll, kqueue, IOCP)

```c
#include <threads.h>

int thread_func(void *arg) {
    printf("Thread running\n");
    return 0;
}

thrd_t t;
thrd_create(&t, thread_func, NULL);
thrd_join(&t, NULL);
```

## Memory Management and Runtime

C uses manual memory management:

- Stack: automatic variables (declared inside functions)
- Heap: `malloc`, `calloc`, `realloc`, `free` from `<stdlib.h>`
- No garbage collector; programmer must free all allocated memory
- Common bugs: memory leaks, use-after-free, double-free, buffer overflows

```c
int *arr = malloc(10 * sizeof(int));
if (arr == NULL) { /* handle allocation failure */ }
free(arr);
```

## Package Management and Build Tools

- Make - build automation (Makefile)
- CMake - cross-platform build configuration
- Meson - modern build system
- Autotools (autoconf/automake) - legacy Unix build
- Package managers: apt, yum, brew, vcpkg, conan

## Testing and Debugging

- CUnit, Check, Unity - unit testing frameworks
- GDB - GNU debugger
- Valgrind - memory error detector (Linux)
- AddressSanitizer (ASan) - compiler-instrumented memory checking
- `assert.h` - runtime assertions

## Security and Performance

- `strncpy`, `snprintf` - bounded string operations (safer than `strcpy`, `sprintf`)
- `fgets` - bounded line reading
- Stack canaries, ASLR, DEP - exploit mitigations
- `-O2`, `-O3` - optimization levels
- Profile-guided optimization (PGO)

## Common Errors and Troubleshooting

- Segmentation fault - invalid memory access
- Buffer overflow - writing past array bounds
- Memory leak - allocated memory not freed
- Use-after-free - accessing freed memory
- Dangling pointer - pointer to deallocated memory
- Uninitialized variable - reading garbage value

## Source References

1. ISO/IEC 9899:2024 (C23): https://www.open-std.org/jtc1/sc22/wg14/
2. C17 Standard: https://www.open-std.org/jtc1/sc22/wg14/www/docs/n2176.pdf
3. GNU C Library Reference: https://www.gnu.org/software/libc/manual/
4. cppreference C: https://en.cppreference.com/w/c
