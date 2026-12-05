# JavaScript Programming Language Reference

**Source**: Mozilla Developer Network (MDN) Web Docs  
**Official URL**: https://developer.mozilla.org/en-US/docs/Web/JavaScript  
**Applicable Version**: ECMAScript 2023 (ES14), ECMAScript 2022 (ES13)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified - official documentation  
**Status**: verified  
**Knowledge Category**: Programming Languages

## Language Fundamentals and Syntax

JavaScript is a high-level, just-in-time compiled, multi-paradigm programming language conforming to the ECMAScript specification. It features dynamic typing, prototype-based object orientation, and first-class functions. Originally designed for web browsers, it now runs in Node.js, Deno, and other runtime environments.

## Data Types and Variables

JavaScript has 8 data types:

- `String` - text
- `Number` - IEEE 754 double-precision floating point
- `BigInt` - arbitrary precision integers
- `Boolean` - true/false
- `Undefined` - uninitialized value
- `Null` - intentional absence of value
- `Symbol` - unique and immutable identifier
- `Object` - key-value collections

Variable declarations:

```javascript
const PI = 3.14159;          // block-scoped, read-only
let count = 42;              // block-scoped, mutable
var legacy = "old";          // function-scoped (avoid in modern code)
```

## Control Flow

- `if`, `else if`, `else` - conditional branching
- `switch` - multi-way branching
- `for`, `for...of`, `for...in`, `forEach` - iteration
- `while`, `do...while` - conditional iteration
- `break`, `continue` - loop control
- `return` - function exit

## Functions and Modules

Functions are first-class objects:

```javascript
function add(a, b) {
    return a + b;
}

const multiply = (a, b) => a * b;  // arrow function

// Modules (ESM)
import { exportFunction } from './module.js';
export const myFunction = () => {};
```

## OOP and Programming Paradigms

JavaScript uses prototype-based inheritance. Classes (ES6+) are syntactic sugar over prototypes:

```javascript
class Person {
    constructor(name) {
        this.name = name;
    }
    greet() {
        return `Hello, ${this.name}`;
    }
}

class Employee extends Person {
    constructor(name, title) {
        super(name);
        this.title = title;
    }
}
```

Supports object-oriented, functional, and imperative programming styles.

## Collections and Data Structures

- `Array` - ordered list with methods (push, pop, map, filter, reduce)
- `Map` - key-value map with any key type
- `Set` - unique values
- `WeakMap`, `WeakSet` - weakly-held references
- `TypedArray` - binary data views (Int8Array, Float64Array, etc.)

## Error and Exception Handling

- `Error` - base error type
- `TypeError`, `ReferenceError`, `SyntaxError`, `RangeError`, `URIError`
- `try...catch...finally` - exception handling
- `throw` - raise exceptions

```javascript
try {
    JSON.parse("invalid");
} catch (e) {
    console.error(e.message);
} finally {
    console.log("cleanup");
}
```

## File and I/O Operations

- Browser: File API, Fetch API, XMLHttpRequest
- Node.js: `fs` module, `fs/promises`, `stream`, `buffer`

```javascript
// Node.js
import fs from 'fs/promises';

await fs.writeFile('example.txt', 'Hello, JavaScript!');
const content = await fs.readFile('example.txt', 'utf8');
```

## Concurrency and Asynchronous Programming

JavaScript is single-threaded with an event loop:

- Callbacks (legacy)
- Promises (`Promise`, `async`/`await`)
- `setTimeout`, `setInterval` - timers
- Web Workers - background threads (browser)
- `worker_threads` - Node.js

```javascript
async function fetchData() {
    const response = await fetch('/api/data');
    const data = await response.json();
    return data;
}
```

## Memory Management and Runtime

JavaScript uses garbage collection (mark-and-sweep). V8 (Chrome/Node.js), SpiderMonkey (Firefox), JavaScriptCore (Safari) are major engines. Memory leaks can occur via closures, event listeners, and detached DOM nodes.

## Package Management and Build Tools

- npm - Node.js package manager
- yarn - alternative package manager
- pnpm - disk-efficient package manager
- bundlers: webpack, Rollup, esbuild, Vite
- transpilers: Babel, TypeScript compiler

## Testing and Debugging

- Jest, Vitest, Mocha - testing frameworks
- Playwright, Cypress - E2E testing
- Chrome DevTools - browser debugging
- Node.js inspector - Node debugging

## Security and Performance

- Content Security Policy (CSP)
- Same-Origin Policy
- XSS prevention (input sanitization)
- CSRF tokens
- `PerformanceObserver` - performance measurement
- `requestIdleCallback` - background work scheduling

## Common Errors and Troubleshooting

- `TypeError` - operation on wrong type
- `ReferenceError` - undefined variable
- `SyntaxError` - invalid code syntax
- `RangeError` - value outside valid range
- `NaN` - not-a-number result
- `undefined` - uninitialized variable/property

## Source References

1. MDN JavaScript Guide: https://developer.mozilla.org/en-US/docs/Web/JavaScript/Guide
2. ECMAScript Specification: https://262.ecma-international.org/
3. Node.js Documentation: https://nodejs.org/docs/
4. V8 Documentation: https://v8.dev/docs
