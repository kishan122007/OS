 # Mini Operating System Kernel Simulation

A beginner-friendly Java console project that simulates core Operating System kernel concepts.

## Features

- Process Management
  - Create processes with auto-increment PID
  - Store and display all processes
- CPU Scheduling
  - FCFS (First Come First Serve)
  - Round Robin (user-defined time quantum)
  - Shows execution order, waiting time, turnaround time, and averages
- Memory Management
  - Simulates memory blocks
  - First Fit allocation strategy
  - Displays allocation/free status
- File System Simulation
  - Uses `HashMap<String, String>` to simulate files
  - Create, write, read, delete, and list files
- System Call Interface
  - Menu-driven console interaction with input validation

## Project Structure

- `Main.java` - Main driver and menu system
- `Process.java` - Process model (PID, name, burst time)
- `Scheduler.java` - FCFS and Round Robin scheduling logic
- `MemoryManager.java` - Memory block simulation and First Fit allocation
- `FileSystem.java` - In-memory file operations

## Requirements

- Java JDK 8 or later
- Any terminal (PowerShell/CMD) or IDE (VS Code/IntelliJ)

## How to Run (Terminal)

From the project folder:

```powershell
javac *.java
java Main
```

## Web Version

This project also includes a browser-based interface:

- `index.html`
- `styles.css`
- `app.js`

### Run Web Version

1. Open `index.html` in your browser.
2. Use the on-page sections to:
  - create processes
  - run FCFS or Round Robin scheduling
  - allocate memory with First Fit
  - manage in-memory files

## How to Run in VS Code

1. Open the project folder.
2. Install the Java Extension Pack if needed.
3. Open `Main.java`.
4. Click Run (or use the Run and Debug panel).

## How to Run in IntelliJ IDEA

1. Open IntelliJ IDEA.
2. Open the folder as a project.
3. Mark it as a Java project if prompted.
4. Open `Main.java`.
5. Run the `Main` class.

## Main Menu

1. Create Process
2. Show Processes
3. Run Scheduling
4. Allocate Memory
5. File Operations
6. Exit

## File Operations Submenu

1. Create file
2. Write file
3. Read file
4. Delete file
5. List files
6. Back to Main Menu

## Sample Console Flow

```text
=== Mini Operating System Kernel Simulation ===

--- System Call Interface ---
1. Create Process
2. Show Processes
3. Run Scheduling
4. Allocate Memory
5. File Operations
6. Exit

Process created: PID=1, Name='P1', BurstTime=5
Scheduling started: FCFS
Memory allocated: PID 1 -> Block size 120
File created: notes.txt
```

## Notes

- This simulation is educational and does not implement real OS-level process/memory/file management.
- All file data is in-memory and resets when the program exits.
