Mini Operating System Simulator — Detailed Explanation

Overview

This repository contains a small educational simulator that demonstrates several core operating system concepts:

- Process management and metadata (PID, name, burst time)
- CPU scheduling: FCFS and Round Robin
- Simple memory management: First-fit allocation
- In-memory file system (create/write/read/delete/list)
- Two user interfaces: a console Java driver and a browser-based UI

This document explains the design, implementation, and how each component works in detail.

Process lifecycle and kernel role

In an operating system, the kernel is the core component that controls how processes use the CPU and other resources. A process usually moves through these stages:

- Process creation - the process is made, given a PID, and initialized.
- Process execution - the process starts running on the CPU.
- CPU scheduling - the kernel decides which process runs next.
- Process termination - the process finishes or is stopped and removed.
- Resource allocation - memory, CPU time, and other resources are assigned while the process is active.

In simple terms, the kernel decides:

- which process runs,
- when it runs, and
- for how long it runs.

That decision is exactly what the scheduling part of this project demonstrates. FCFS runs processes in arrival order, while Round Robin gives each process a small time slice so that all processes get CPU time fairly.

Project structure

- `Main.java` — Console UI and program entry point. Menu-driven CLI to create processes, run scheduling, allocate memory, and do file operations.
- `Process.java` — Process model with `pid`, `name`, and `burstTime` and corresponding getters.
- `Scheduler.java` — Implements `runFCFS(List<Process>)` and `runRoundRobin(List<Process>, int quantum)`.
- `MemoryManager.java` — Simulates memory blocks and provides a first-fit allocation method and a status display.
- `FileSystem.java` — Simple in-memory HashMap-based file store with basic operations.
- `index.html`, `styles.css`, `app.js` — Browser UI that replicates the simulator in client-side JavaScript.
- `Project_Explanation.md` — (this file) Detailed explanation and how to produce a PDF.

Design and data models

Process model (`Process.java`)

- Fields:
  - `int pid` — unique process id assigned when creating processes.
  - `String name` — human-readable name.
  - `int burstTime` — CPU burst time (units are abstract; integer ticks).

- Methods:
  - `getPid()`, `getName()`, `getBurstTime()` — simple accessors used by scheduler and UI.

Scheduler (`Scheduler.java`)
- FCFS (First Come First Serve):
  - Iterates the `List<Process>` in order.
  - For each process, `waitingTime = currentTime` and `turnaroundTime = waitingTime + burstTime`.
  - `currentTime` increases by the process's burst time after each execution.
  - The scheduler prints a table of PID, Name, Waiting, Turnaround and averages.

- Round Robin:
  - Maintains a `remainingTime` map (pid -> remaining burst) and a `readyQueue` of `Process` objects.
  - Repeatedly dequeues, runs the process for `min(remaining, quantum)`, increments `currentTime`, records completion time when remaining reaches zero, otherwise re-enqueues the process.
  - After the simulation, computes waiting and turnaround times using completion times.

MemoryManager (`MemoryManager.java`)

- Internal `MemoryBlock` structure with fields: `size`, `allocated` (boolean), `processPid` (owner pid or -1).
- Constructor accepts a list of block sizes to populate memory.
- `allocateMemory(int processPid, int requestedSize)` implements First Fit:
  - Finds the first free block whose size >= requestedSize, marks it allocated, stores `processPid` and returns `true`.
  - If none found, returns `false`.
- `showMemoryStatus()` prints a table of block#, size, status, and PID.

FileSystem (`FileSystem.java`)

- Uses `HashMap<String,String>` to map filenames to their contents.
- Methods: `createFile`, `writeFile`, `readFile`, `deleteFile`, `listFiles` with defensive checks.

Console UI (`Main.java`)

- Menu-driven loop with options:
  1. Create Process — prompt for name and burst time, assign incremental PID
  2. Show Processes — display tabular list
  3. Run Scheduling — choose FCFS or Round Robin (enter quantum)
  4. Allocate Memory — choose PID and requested size; calls `MemoryManager`
  5. File Operations — submenu for create/write/read/delete/list
  6. Exit

- Input helpers validate integers and non-empty strings.

Web UI (`index.html`, `app.js`, `styles.css`)

- Client-side replica of the simulator (no server required).
- `app.js` maintains an in-memory `state` object with:
  - `processes: []` — array of `{ pid, name, burstTime }`
  - `nextPid` auto-increment integer
  - `memoryBlocks` array with block descriptors `{size, allocated, pid}`
  - `files` object mapping names to content

- Features implemented in the web UI:
  - Create process form and process list rendering
  - Scheduling form with algorithm selector; results table and execution summary
  - Memory allocation form (PID selector populated from processes) and memory table
  - File operations (create, write, read, delete, list) and a system log pane

How scheduling calculations work (examples)

1. FCFS example

Given processes (PID, Burst): P1(5), P2(3), P3(7)
- P1 waiting=0 turnaround=5 currentTime=5
- P2 waiting=5 turnaround=8 currentTime=8
- P3 waiting=8 turnaround=15 currentTime=15
Averages: waiting=(0+5+8)/3, turnaround=(5+8+15)/3

2. Round Robin example (quantum=3)

Given same processes: P1(5), P2(3), P3(7)
- Timeline slices: P1[3], P2[3] (completes), P3[3], P1[2] (completes), P3[4] (completes)
- Completion times: P2=6, P1=8, P3=15
- Waiting times = completion - burst

Extending the simulator

Ideas you can implement next:
- A Gantt chart visualization for the schedule (front-end canvas or SVG in `app.js`).
- Persisting web state with `localStorage` so the browser remembers processes/files/allocations.
- Add memory deallocation and compaction strategies.
- Add prioritized scheduling (SJF, Priority, etc.) and preemption.

How to run and produce a PDF of this explanation

Option A — Quick (recommended): open the provided HTML explanation (created alongside this Markdown) and print to PDF from the browser.

Option B — Use `pandoc` (if installed):

```powershell
# from project folder
pandoc Project_Explanation.md -o Project_Explanation.pdf
```

Option C — Use a headless Chrome to print HTML to PDF (if Chrome is installed):

```powershell
# Windows example; adjust chrome path as needed
"C:\Program Files\Google\Chrome\Application\chrome.exe" --headless --disable-gpu --print-to-pdf=Project_Explanation.pdf explanation.html
```

Files I created

- `Project_Explanation.md` — this full explanation (text)
- `explanation.html` — printable HTML version (next to this README)

If you want, I can attempt an automatic conversion to PDF here using an available tool on your machine (pandoc or Chrome). Allow me to try converting now or tell me which option you'd prefer.
