# Kotlin Turing Machine Emulator

A console-based **Turing Machine emulator** written in Kotlin.  
The project implements a potentially infinite tape, transition-based machine execution, step-by-step simulation, and a small CLI utility for running custom machine descriptions from files.

The original implementation was created as a university assignment, but the project is structured as a standalone educational tool for experimenting with formal computation models.

## Overview

A Turing Machine is a simple abstract computational model consisting of:

- an infinite tape divided into cells;
- a head that reads and writes symbols on the tape;
- a finite set of states;
- transition rules that define how the machine moves from one configuration to another.

This project allows you to describe such a machine in a text file, provide an input word, and observe how the machine processes it step by step.

## Features

- **Custom Turing Machine definitions** loaded from text files.
- **Finite-memory representation of an infinite tape**.
- **Step-by-step execution mode** for debugging and learning.
- **Automatic execution mode** with configurable delay.
- **Accepted / Rejected final result** after simulation finishes.
- **Readable machine snapshots** showing the current state, tape content, and head position.
- **Lazy simulation via Kotlin `Sequence`**, which supports potentially infinite execution.
- **Efficient transition lookup** designed for constant-time simulation steps.

## Tech Stack

- **Kotlin**
- **Gradle**
- **Clikt** for command-line argument parsing
- **JUnit / Kotlin test tooling**
- **ktlint** for code style checks

## Project Structure

```text
.
├── src/
│   ├── main/
│   │   └── kotlin/
│   │       ├── Main.kt
│   │       ├── TuringMachine.kt
│   │       └── Definitions.kt
│   └── test/
│       └── kotlin/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Core Components

### `TuringMachine`

The main class responsible for machine execution. It stores:

- starting state;
- accepting state;
- rejecting state;
- transition functions.

It exposes methods for creating the initial snapshot, simulating one step, and producing a full simulation sequence.

### `Tape`

Represents a finite segment of a potentially infinite tape.

The tape stores only the meaningful part of the content while still behaving as if blank cells exist infinitely in both directions. This keeps memory usage proportional to the actually visited or non-blank area of the tape.

### `Snapshot`

Represents the current configuration of the machine:

- current state;
- current tape content;
- current head position.

Snapshots make it easy to print, debug, and inspect the execution process.

## Machine Definition Format

A machine can be described in a plain text file:

```text
start: state_0
accept: state_ac
reject: state_rj
blank: _

state_0 0 -> state_0 1 >
state_0 1 -> state_0 0 >
state_0 _ -> state_ac _ ^
```

Where:

- `start` is the initial state;
- `accept` is the accepting state;
- `reject` is the rejecting state;
- `blank` is the visual representation of the blank tape symbol;
- each transition has the following format:

```text
current_state current_symbol -> next_state new_symbol move
```

Supported moves:

| Symbol | Meaning |
|---|---|
| `<` | Move head left |
| `>` | Move head right |
| `^` | Stay in place |

## Example

The following machine inverts a binary string by replacing `0` with `1` and `1` with `0`:

```text
start: state_0
accept: state_ac
reject: state_rj
blank: _

state_0 0 -> state_0 1 >
state_0 1 -> state_0 0 >
state_0 _ -> state_ac _ ^
```

Input:

```text
001101
```

Expected final tape:

```text
110010
```

## Running the Project

Run tests:

```bash
./gradlew test
```

Check code style:

```bash
./gradlew ktlintCheck
```

Automatically fix formatting issues:

```bash
./gradlew ktlintFormat
```

Run the CLI application:

```bash
./gradlew run --args="machine.txt input.txt"
```

Run in automatic mode:

```bash
./gradlew run --args="machine.txt input.txt --auto"
```

Run in automatic mode with custom delay:

```bash
./gradlew run --args="machine.txt input.txt --auto --delay 0.2"
```

If the input file is not provided, the program can read the input word from the console.

## Console Output

During execution, the program prints the current machine state and tape content. Example:

```text
State: state_0
_ _ 0 0 1 1 0 1 _ _
    ^
```

After reaching the accepting or rejecting state, the program prints the final tape and execution result.

## Why This Project Is Useful

This project is a compact implementation of several important programming concepts:

- modeling formal systems with code;
- designing mutable and copyable state objects;
- working with lazy sequences;
- parsing custom text formats;
- building a CLI application;
- reasoning about asymptotic complexity;
- representing infinite structures with finite memory.

It is especially useful as a small educational project for understanding how theoretical computation models can be translated into practical software abstractions.

## Possible Improvements

- Add colored terminal output.
- Add execution step limits to safely stop infinite simulations.
- Support comments and better validation in machine definition files.
- Add more example machines.
- Export execution history to a file.
- Add a small web UI or visualizer.

## License

This project is intended for educational purposes. Add a license file if you plan to reuse or distribute it publicly.
