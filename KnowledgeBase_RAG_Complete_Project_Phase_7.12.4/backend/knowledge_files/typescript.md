# TypeScript Programming Language Reference

**Source**: Microsoft - Official TypeScript Documentation  
**Official URL**: https://www.typescriptlang.org/docs/  
**Applicable Version**: TypeScript 5.x (stable)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified - official documentation  
**Status**: verified  
**Knowledge Category**: Programming Languages

## Language Fundamentals and Syntax

TypeScript is a statically-typed superset of JavaScript developed by Microsoft. It adds optional type annotations, interfaces, enums, and other compile-time features. TypeScript compiles (transpiles) to plain JavaScript via the `tsc` compiler. Type checking happens at compile time; emitted JavaScript has no type information at runtime.

## Data Types and Variables

TypeScript supports all JavaScript types plus:

- `string`, `number`, `boolean`, `bigint`, `symbol`, `undefined`, `null`, `object`
- `any` - opt-out of type checking
- `unknown` - type-safe counterpart to `any`
- `void` - return type for functions with no value
- `never` - type that never occurs
- `enum` - named constants
- `tuple` - fixed-length array with known types
- `interface` - object shape contracts
- `type alias` - custom type names

Variable declarations:

```typescript
const PI: number = 3.14159;
let count: number = 42;
const name: string = "TypeScript";
const isReady: boolean = true;
const items: number[] = [1, 2, 3];
const tuple: [string, number] = ["hello", 42];
```

Nullable handling:

```typescript
let value: string | null = null;
value = "hello"; // OK
// value = 42;    // Error: Type 'number' is not assignable to type 'string | null'
```

## Control Flow

TypeScript inherits JavaScript control flow (`if`, `switch`, `for`, `while`) and adds:

- Type narrowing with `typeof`, `instanceof`, `in` operators
- Discriminated unions with `switch` exhaustiveness checking
- `assert` functions for custom type guards

## Functions and Modules

TypeScript functions support typed parameters, optional parameters, default values, rest parameters, and overloads:

```typescript
function add(a: number, b: number): number {
    return a + b;
}

const multiply = (a: number, b: number): number => a * b;

function greet(name: string, greeting?: string = "Hello"): string {
    return `${greeting}, ${name}`;
}

function sum(...numbers: number[]): number {
    return numbers.reduce((acc, n) => acc + n, 0);
}

// Modules (ESM compatible)
import { helper } from './utils';
export const processData = (data: any) => helper(data);
```

## OOP and Programming Paradigms

TypeScript supports object-oriented and functional programming:

- Classes with `class`, `extends`, `implements`
- Access modifiers: `public`, `private`, `protected`, `readonly`
- `abstract` classes and methods
- `static` members
- Interfaces vs types
- Generics for reusable components

```typescript
interface Drawable {
    draw(): void;
}

abstract class Shape {
    constructor(protected color: string) {}
    abstract area(): number;
}

class Circle extends Shape implements Drawable {
    constructor(color: string, private radius: number) {
        super(color);
    }
    area(): number { return Math.PI * this.radius ** 2; }
    draw(): void { /* ... */ }
}

interface Repository<T> {
    findById(id: string): Promise<T | null>;
    save(item: T): Promise<void>;
}

class UserRepository implements Repository<User> {
    async findById(id: string): Promise<User | null> { /* ... */ }
    async save(item: User): Promise<void> { /* ... */ }
}
```

## Collections and Data Structures

TypeScript uses JavaScript's runtime collections with type parameters:

- `Array<T>` / `T[]`
- `ReadonlyArray<T>` / `readonly T[]`
- `Map<K, V>`
- `Set<T>`
- `ReadonlyMap`, `ReadonlySet`
- `Tuple` types

```typescript
const numbers: number[] = [1, 2, 3];
const names: ReadonlyArray<string> = ["Alice", "Bob"];
const map: Map<string, number> = new Map([["a", 1]]);
const pair: [string, number] = ["id", 42];
```

## Error and Exception Handling

TypeScript does not have checked exceptions. All errors are thrown at runtime:

```typescript
try {
    const result = JSON.parse("invalid");
} catch (error: unknown) {
    if (error instanceof SyntaxError) {
        console.error("Invalid JSON");
    }
    throw error;
}
```

Custom error classes:

```typescript
class ValidationError extends Error {
    constructor(public field: string, message: string) {
        super(message);
        this.name = "ValidationError";
    }
}
```

## File and I/O Operations

TypeScript runs in JavaScript environments:

- Browser: Fetch API, File API, IndexedDB
- Node.js: `fs` module, `fs/promises`, `stream`, `buffer`
- Deno: standard library with `Deno.readTextFile`, etc.

```typescript
// Node.js
import fs from 'fs/promises';

await fs.writeFile('example.txt', 'Hello, TypeScript!');
const content = await fs.readFile('example.txt', 'utf8');
```

## Concurrency and Asynchronous Programming

TypeScript inherits JavaScript's event loop and adds type safety:

- `Promise<T>` - async operation result
- `async`/`await` - syntactic sugar for promises
- `Promise.all`, `Promise.race`, `Promise.allSettled`
- AbortController for cancellation
- Web Workers / worker_threads for parallelism

```typescript
async function fetchData(url: string): Promise<any> {
    const response = await fetch(url);
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    return response.json();
}

const [users, posts] = await Promise.all([
    fetchData('/api/users'),
    fetchData('/api/posts')
]);
```

## Memory Management and Runtime

TypeScript compiles to JavaScript and runs on JavaScript engines (V8, SpiderMonkey, JavaScriptCore). Garbage collection is mark-and-sweep. TypeScript itself adds no runtime overhead; type annotations are erased at compile time.

## Package Management and Build Tools

- `tsc` - TypeScript compiler
- `tsconfig.json` - compiler configuration
- `npm`, `yarn`, `pnpm` - package managers
- `ts-node` - run TypeScript directly in Node.js
- `esbuild`, `swc`, `babel` - fast transpilers
- `vite`, `webpack`, `rollup` - module bundlers

## Testing and Debugging

- Jest, Vitest, Mocha - testing frameworks
- ts-jest, @vitest/ts - TypeScript test integrations
- Source maps - map compiled JS back to TS source
- Chrome DevTools, Node.js inspector - debugging

## Security and Performance

- Type inference reduces explicit annotations (better readability, fewer errors)
- `strict` mode in tsconfig enables comprehensive checks
- `noImplicitAny`, `strictNullChecks` prevent common bugs
- TypeScript does not add runtime security features; rely on JS security practices

## Common Errors and Troubleshooting

- `TS2322` - type mismatch in assignment
- `TS2345` - argument type not assignable
- `TS2532` - object possibly undefined (strictNullChecks)
- `TS7034` - implicit return type any
- `TS2339` - property does not exist on type
- `TS2344` - type does not satisfy constraint

## Source References

1. TypeScript Handbook: https://www.typescriptlang.org/docs/handbook/intro.html
2. TypeScript Compiler Options: https://www.typescriptlang.org/docs/handbook/compiler-options.html
3. TypeScript Playground: https://www.typescriptlang.org/play/
4. TypeScript GitHub: https://github.com/microsoft/TypeScript
