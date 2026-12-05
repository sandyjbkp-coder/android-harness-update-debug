# Bash and Shell Scripting Reference

**Source**: GNU Project - Official Bash Documentation  
**Official URL**: https://www.gnu.org/software/bash/manual/  
**Applicable Version**: Bash 5.2 (stable), POSIX.1-2017 (shell standard)  
**Last Verified**: 2026-11-25  
**Confidence/Provenance**: verified - official documentation  
**Status**: verified  
**Knowledge Category**: Programming Languages

## Language Fundamentals and Syntax

Bash (Bourne Again SHell) is a command language and Unix shell. It is the default login shell on most Linux distributions and macOS. Bash scripts are interpreted line-by-line. Bash uses POSIX shell syntax with extensions. Scripts use `#!/bin/bash` or `#!/usr/bin/env bash` shebangs.

## Data Types and Variables

Bash has no formal data types. All variables are strings. Numeric operations are performed by arithmetic expansion.

```bash
name="AndroidHarness"     # string assignment (no spaces around =)
count=42                  # integer as string
readonly PI=3.14          # read-only variable
unset name                # remove variable
```

Special variables:

- `$0` - script name
- `$1`..`$9` - positional parameters
- `$@` - all arguments (preserves word boundaries)
- `$*` - all arguments (single string)
- `$#` - number of arguments
- `$?` - exit code of last command
- `$$` - PID of current shell
- `$!` - PID of last background process

## Control Flow

- `if`, `elif`, `else`, `fi` - conditional branching
- `case`, `esac` - pattern matching
- `for`, `while`, `until` - iteration
- `break`, `continue` - loop control
- `return` - function exit
- `exit` - script exit with code

```bash
if [ -f "script.sh" ]; then
    echo "File exists"
elif [ -d "scripts" ]; then
    echo "Directory exists"
else
    echo "Nothing found"
fi

case "$1" in
    start)  echo "Starting..." ;;
    stop)   echo "Stopping..." ;;
    *)      echo "Usage: $0 {start|stop}" ;;
esac
```

## Functions and Modules

Functions are defined with `function name()` or `name()`. Functions can return exit codes (0-255) and output via stdout. Variables are global by default; `local` makes them function-scoped.

```bash
greet() {
    local name="$1"
    echo "Hello, $name"
    return 0
}

greet "World"
```

## OOP and Programming Paradigms

Bash is procedural and imperative. It does not support object-oriented programming, classes, or inheritance. Bash is designed for command orchestration, text processing, and system administration.

## Collections and Data Structures

Bash supports indexed and associative arrays:

```bash
fruits=("apple" "banana" "cherry")
echo "${fruits[0]}"      # apple
echo "${fruits[@]}"      # all elements
echo "${#fruits[@]}"     # count

declare -A capitals       # associative array
capitals[France]=Paris
capitals[Japan]=Tokyo
echo "${capitals[France]}"  # Paris
```

## Error and Exception Handling

Bash has no exceptions. Error handling uses:

- Exit codes: 0 = success, 1-255 = failure
- `set -e` - exit on error (errexit)
- `set -u` - exit on undefined variable (nounset)
- `set -o pipefail` - pipeline fails if any command fails
- `||` and `&&` - conditional execution
- `trap` - signal handling

```bash
set -euo pipefail

command_that_might_fail || {
    echo "Command failed" >&2
    exit 1
}

trap 'echo "Interrupted"; exit 130' INT TERM
```

## File and I/O Operations

- `cat`, `less`, `head`, `tail` - file viewing
- `cp`, `mv`, `rm`, `mkdir`, `rmdir` - file management
- `find`, `locate` - file searching
- `grep`, `sed`, `awk` - text processing
- `redirection`: `>`, `>>`, `<`, `2>`, `2>&1`, `|` (pipe)

```bash
# Redirect stdout and stderr
command > output.log 2>&1

# Pipe
cat file.txt | grep "error" | wc -l

# Here document
cat <<EOF > config.txt
setting1=value1
setting2=value2
EOF
```

## Concurrency and Asynchronous Programming

- `&` - run command in background
- `wait` - wait for background jobs
- `jobs` - list background jobs
- `nohup` - run command immune to hangups
- `xargs -P` - parallel execution
- GNU Parallel - advanced parallel execution

```bash
command1 &
command2 &
wait
echo "Both commands completed"
```

## Memory Management and Runtime

Bash is an interpreter, not a compiled language. Memory is managed by the OS. Bash does not expose manual memory management. Variables and arrays consume memory as needed. Large scripts may benefit from `unset` to free variables.

## Package Management and Build Tools

Bash itself is distributed via system package managers (apt, yum, dnf, pacman, brew). Shell packages:

- `shellcheck` - static analysis tool for shell scripts
- `shfmt` - shell formatter
- `bats` - Bash Automated Testing System

Build tools used with shell: Make, CMake, shell-based build scripts.

## Testing and Debugging

- `bash -x script.sh` - execution tracing
- `bash -n script.sh` - syntax check (no execution)
- `shellcheck script.sh` - static analysis
- `bats` - testing framework
- `set -x` / `set +x` - toggle tracing within script

## Security and Performance

- Quote variables: `"$var"` prevents word splitting and globbing
- Avoid `eval` - code injection risk
- Use `mktemp` for temporary files
- Check `$?` after critical commands
- Validate input before use in commands
- `set -euo pipefail` for robust scripts

## Common Errors and Troubleshooting

- `command not found` - command not in PATH or not installed
- `Permission denied` - insufficient file/execute permissions
- `No such file or directory` - missing path
- `bad interpreter` - wrong shebang (e.g., `#!/bin/bash` when bash is elsewhere)
- `Syntax error: unexpected end of file` - missing `fi`, `done`, `esac`
- `unbound variable` - with `set -u`, referencing unset variable

## Source References

1. GNU Bash Manual: https://www.gnu.org/software/bash/manual/
2. POSIX Shell Specification: https://pubs.opengroup.org/onlinepubs/9699919799/utilities/
3. ShellCheck: https://github.com/koalaman/shellcheck
4. Bash Hackers Wiki: https://wiki.bash-hackers.org/
