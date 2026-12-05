# C++ Programming Language Reference

**Source**: ISO/IEC - C++ Standards Committee  
**Official URL**: https://www.open-std.org/jtc1/sc22/wg21/  
**Applicable Version**: ISO/IEC 14882:2020 (C++20), C++23  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified - official standards documentation  
**Status**: verified  
**Knowledge Category**: Programming Languages

## Language Fundamentals and Syntax

C++ is a general-purpose, statically-typed, multi-paradigm programming language. It extends C with object-oriented features, templates, exceptions, and the Standard Template Library (STL). C++ compiles to native machine code via compilers such as GCC, Clang, MSVC, or ICC.

## Data Types and Variables

C++ fundamental types mirror C plus:

- `bool` - true/false
- `wchar_t`, `char16_t`, `char32_t` - wide characters
- `auto` - type deduction (C++11)
- `decltype` - query expression type (C++11)
- `nullptr` - null pointer constant (C++11)

Variable initialization:

```cpp
int count = 42;          // copy initialization
int count{42};           // brace initialization (C++11, prevents narrowing)
auto pi = 3.14;          // type deduction
constexpr int max = 100; // compile-time constant
```

## Control Flow

C++ inherits C control flow and adds:

- Range-based `for` (C++11): `for (auto& x : container)`
- `if constexpr` (C++17) - compile-time conditional
- `switch` with initializer (C++17)

## Functions and Modules

Functions support overloading, default arguments, inline, constexpr, and templates:

```cpp
template<typename T>
T add(T a, T b) {
    return a + b;
}

void print(int value = 42) { /* default argument */ }

constexpr int square(int x) {
    return x * x;
}
```

C++20 introduces modules (`import`, `module`) to replace `#include` headers.

## OOP and Programming Paradigms

C++ supports multiple paradigms:

- Procedural (inherited from C)
- Object-oriented (classes, inheritance, polymorphism, encapsulation)
- Generic (templates)
- Functional (lambda expressions, `std::function`)

Key OOP features:

```cpp
class Shape {
public:
    virtual ~Shape() = default;
    virtual double area() const = 0; // pure virtual
protected:
    std::string color;
};

class Circle : public Shape {
public:
    Circle(double r) : radius(r) {}
    double area() const override { return 3.14159 * radius * radius; }
private:
    double radius;
};
```

## Collections and Data Structures

C++ Standard Template Library (STL):

- Sequence containers: `vector`, `deque`, `list`, `forward_list`, `array`
- Associative containers: `set`, `map`, `multiset`, `multimap`
- Unordered containers: `unordered_set`, `unordered_map`
- Container adaptors: `stack`, `queue`, `priority_queue`
- Algorithms: `sort`, `find`, `accumulate`, `transform` in `<algorithm>`

```cpp
std::vector<int> numbers = {1, 2, 3, 4, 5};
std::sort(numbers.begin(), numbers.end());
```

## Error and Exception Handling

C++ uses exceptions (`try`, `catch`, `throw`) and `std::exception` hierarchy:

- `std::logic_error` - `std::invalid_argument`, `std::out_of_range`
- `std::runtime_error` - `std::overflow_error`, `std::underflow_error`
- `std::bad_alloc` - memory allocation failure

```cpp
try {
    if (value < 0) throw std::invalid_argument("negative value");
} catch (const std::exception& e) {
    std::cerr << e.what() << std::endl;
}
```

## File and I/O Operations

- `<iostream>` - console I/O (`cin`, `cout`, `cerr`, `clog`)
- `<fstream>` - file I/O (`ifstream`, `ofstream`, `fstream`)
- `<sstream>` - string streams
- `<iomanip>` - formatted output

```cpp
std::ofstream out("output.txt");
out << "Hello, C++" << std::endl;
out.close();

std::ifstream in("input.txt");
std::string line;
std::getline(in, line);
```

## Concurrency and Asynchronous Programming

C++11 and later provide:

- `std::thread` - OS threads
- `std::mutex`, `std::lock_guard`, `std::unique_lock` - synchronization
- `std::condition_variable` - thread signaling
- `std::atomic` - lock-free atomic operations
- `std::future`, `std::promise`, `std::async` - asynchronous results
- `std::jthread` (C++20) - thread with automatic join on destruction

```cpp
std::thread t([] {
    std::cout << "Hello from thread\n";
});
t.join();

auto result = std::async(std::launch::async, [] {
    return 42;
});
```

## Memory Management and Runtime

C++ offers multiple memory management approaches:

- Stack: automatic variables
- Heap: `new`/`delete`, `new[]`/`delete[]`
- Smart pointers (C++11): `std::unique_ptr`, `std::shared_ptr`, `std::weak_ptr`
- RAII (Resource Acquisition Is Initialization) - tie resource lifetime to object lifetime
- No garbage collector by default

```cpp
std::unique_ptr<int> ptr = std::make_unique<int>(42);
std::shared_ptr<std::vector<int>> shared = std::make_shared<std::vector<int>>();
```

## Package Management and Build Tools

- CMake - cross-platform build configuration
- Meson - modern build system
- Bazel - Google's build tool
- Make - traditional build automation
- Conan, vcpkg - C++ package managers
- Compiler tools: g++, clang++, MSVC

## Testing and Debugging

- Google Test (gtest), Catch2, Boost.Test - unit testing
- GDB, LLDB - debuggers
- Valgrind, AddressSanitizer - memory checking
- `assert.h` / `<cassert>` - assertions

## Security and Performance

- RAII prevents resource leaks
- `constexpr` - compile-time evaluation
- `std::move`, `std::forward` - move semantics and perfect forwarding
- `noexcept` - exception specification for optimization
- `-O2`, `-O3`, LTO - optimization

## Common Errors and Troubleshooting

- Segmentation fault - invalid memory access
- Memory leak - allocated memory not freed
- Undefined behavior - signed overflow, null dereference, etc.
- Slicing - assigning derived to base by value
- Dangling reference - reference to destroyed object

## Source References

1. ISO/IEC 14882:2020 (C++20): https://www.open-std.org/jtc1/sc22/wg21/
2. C++ Standard Library Reference: https://en.cppreference.com/w/cpp
3. The C++ Programming Language (Stroustrup): https://www.stroustrup.com/
4. isocpp.org: https://isocpp.org/
