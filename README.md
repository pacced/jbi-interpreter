# JBI Task Language Interpreter

An interpreter for a small artificial programming language, written in Java.

## Building and Running

### Requirements
- Java 25
- Maven

### Building
From the project root:

```
mvn package
```

### Running

```
java -jar target/interpreter.jar
```

Once running, enter your program line by line.

Type `exit` to exit the interpreter.

Type `dump` to print all variable values.

Type `clrvars` to delete all variable values.

## Language Reference

### Types
- **Integers** — `42`, `-7`
- **Booleans** — `true`, `false`

### Operators
- Arithmetic: `+`, `-`, `*`, `/`
- Comparison: `==`, `!=`, `<`, `<=`, `>`, `>=`
- Boolean: `&&`, `||`, `!`
- Assignment: `=`

### Operator Precedence (lowest to highest)
1. `||`
2. `&&`
3. `==`, `!=`, `<`, `<=`, `>`, `>=`
4. `+`, `-`
5. `*`, `/`
6. Unary `-`, `!`

### If / Else
```
if x > 10 then y = 100 else y = 0
```
Both `then` and `else` branches are single statements. Use `{}` for multiple statements:
```
if x > 10 then { y = 100, z = 200 } else y = 0
```
`else` is optional:
```
if x > 10 then y = 100
```

### While Loop
```
while x < 3 do x = x + 1
```
Multiple statements in the body separated by commas:
```
while x < 3 do x = x + 1, y = y + 1
```
Or use braces:
```
while x < 3 do { x = x + 1, y = y + 1 }
```

### Functions
Functions are defined with `fun`, take a parameter list, and have a brace-delimited body:
```
fun add(a, b) { return a + b }
result = add(2, 3)
```
Functions are first-class values, and they can be assigned to variables and passed as arguments:
```
fun double(x) { return x * 2 }
fun apply(f, x) { return f(x) }
result = apply(double, 10)
```

### Return
Return a value:
```
fun sign(x) { if x > 0 then return 1 else if x < 0 then return -1 else return 0 }
```
Void return:
```
fun foo() { x = 1, return }
```

### Closures
Functions capture the environment at definition time:
```
fun make_adder(n) { fun adder(x) { return x + n }, return adder }
add5 = make_adder(5)
result = add5(10)
```

### Statement Separators
Statements are separated by newlines or commas. Inside `{}`, commas separate multiple statements freely.

### dump
`dump` is a special REPL command that prints all current variable values (excluding functions):
```
x = 5
y = 10
dump
```
Output:
```
x: 5
y: 10
```

### clrvars

`clrvars` is a special REPL command that deletes all variable values (including functions):
```
x = 5
y = x + 3
clrvars
dump
```

Output:
```
```

## Design Decisions

### Operator Dispatch via Type System
Operators are implemented as functions owned by types rather than hardcoded in the interpreter.
Types can define their own operator behavior by registering functions on themselves.
Operators can be marked symmetric: `a + b` and `b + a` automatically work if defined in either direction.

### Static Scoping
Functions capture a snapshot of the environment at definition time. Changes to the outer environment after a function is defined do not affect the function's captured values:
```
x = 10
fun foo(a) { return a + x }
x = 90
result = foo(1)
dump
```

Output:
```
x: 90
result: 11
```

### Supported Types
The language currently only supports integers and booleans. No floats, strings, or collections.

### Error Messages
Syntax errors include line numbers.

Runtime errors print a description without a line number.

## Known Limitations

### Comma Ambiguity in While Bodies
When a `while` loop without braces appears inside a `{}` block, commas after the while body statements are consumed by the while, not the enclosing block:

```
# n = n - 1 and return r end up inside the while body
fun sum(n) { r = 0, while n > 0 do r = r + n, n = n - 1, return r }

# Use braces around the while body to disambiguate
fun sum(n) { r = 0, while n > 0 do { r = r + n, n = n - 1 }, return r }
```