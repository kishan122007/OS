const state = {
  processes: [],
  nextPid: 1,
  memoryBlocks: [64, 128, 256, 512].map((size) => ({ size, allocated: false, pid: null })),
  files: {}
};

const elements = {
  processForm: document.getElementById("process-form"),
  processName: document.getElementById("process-name"),
  processBurst: document.getElementById("process-burst"),
  processTable: document.getElementById("process-table"),
  schedulerForm: document.getElementById("scheduler-form"),
  algorithm: document.getElementById("algorithm"),
  quantum: document.getElementById("quantum"),
  scheduleTable: document.getElementById("schedule-table"),
  scheduleSummary: document.getElementById("schedule-summary"),
  memoryForm: document.getElementById("memory-form"),
  memoryPid: document.getElementById("memory-pid"),
  memorySize: document.getElementById("memory-size"),
  memoryTable: document.getElementById("memory-table"),
  deallocateMemoryBtn: document.getElementById("deallocate-memory"),
  fileName: document.getElementById("file-name"),
  fileContent: document.getElementById("file-content"),
  fileOutput: document.getElementById("file-output"),
  fileList: document.getElementById("file-list"),
  createFileBtn: document.getElementById("create-file"),
  writeFileBtn: document.getElementById("write-file"),
  readFileBtn: document.getElementById("read-file"),
  deleteFileBtn: document.getElementById("delete-file"),
  logList: document.getElementById("log-list")
};

function log(message, isError = false) {
  const li = document.createElement("li");
  const now = new Date();
  const time = now.toTimeString().slice(0, 8);
  li.textContent = `[${time}] ${message}`;
  if (isError) {
    li.classList.add("log-error");
  }
  elements.logList.prepend(li);
}

function renderProcesses() {
  elements.processTable.innerHTML = "";
  if (state.processes.length === 0) {
    elements.processTable.innerHTML = "<tr><td colspan='3'>No processes available.</td></tr>";
  } else {
    state.processes.forEach((process) => {
      const row = document.createElement("tr");
      row.innerHTML = `<td>${process.pid}</td><td>${process.name}</td><td>${process.burstTime}</td>`;
      elements.processTable.appendChild(row);
    });
  }

  elements.memoryPid.innerHTML = "";
  state.processes.forEach((process) => {
    const option = document.createElement("option");
    option.value = String(process.pid);
    option.textContent = `P${process.pid} - ${process.name}`;
    elements.memoryPid.appendChild(option);
  });
}

function renderMemory() {
  elements.memoryTable.innerHTML = "";
  state.memoryBlocks.forEach((block, index) => {
    const row = document.createElement("tr");
    row.innerHTML = `<td>${index + 1}</td><td>${block.size}</td><td>${block.allocated ? "Allocated" : "Free"}</td><td>${block.pid ?? "-"}</td>`;
    elements.memoryTable.appendChild(row);
  });
}

function renderFiles() {
  elements.fileList.innerHTML = "";
  const names = Object.keys(state.files);
  if (names.length === 0) {
    elements.fileList.innerHTML = "<li>No files available.</li>";
    return;
  }

  names.sort().forEach((name) => {
    const li = document.createElement("li");
    li.textContent = name;
    elements.fileList.appendChild(li);
  });
}

function syncQuantumField() {
  if (elements.algorithm.value === "fcfs") {
    elements.quantum.value = "0";
    elements.quantum.disabled = true;
  } else {
    elements.quantum.disabled = false;
    if (!elements.quantum.value || Number(elements.quantum.value) === 0) {
      elements.quantum.value = "2";
    }
  }
}

function runFcfs(processes) {
  let currentTime = 0;
  const rows = [];
  const order = [];
  let totalWaiting = 0;
  let totalTurnaround = 0;

  processes.forEach((process) => {
    const waitingTime = currentTime;
    const turnaroundTime = waitingTime + process.burstTime;

    totalWaiting += waitingTime;
    totalTurnaround += turnaroundTime;
    order.push(`P${process.pid}`);
    rows.push({ ...process, waitingTime, turnaroundTime });

    currentTime += process.burstTime;
  });

  return { rows, order: order.join(" -> "), totalWaiting, totalTurnaround };
}

function runRoundRobin(processes, quantum) {
  const remaining = {};
  const completion = {};
  const queue = [...processes];
  const order = [];
  let currentTime = 0;

  processes.forEach((p) => {
    remaining[p.pid] = p.burstTime;
  });

  while (queue.length > 0) {
    const current = queue.shift();
    const left = remaining[current.pid];
    const slice = Math.min(left, quantum);

    currentTime += slice;
    remaining[current.pid] -= slice;
    order.push(`P${current.pid}[${slice}]`);

    if (remaining[current.pid] === 0) {
      completion[current.pid] = currentTime;
    } else {
      queue.push(current);
    }
  }

  const rows = [];
  let totalWaiting = 0;
  let totalTurnaround = 0;

  processes.forEach((process) => {
    const turnaroundTime = completion[process.pid];
    const waitingTime = turnaroundTime - process.burstTime;

    totalWaiting += waitingTime;
    totalTurnaround += turnaroundTime;
    rows.push({ ...process, waitingTime, turnaroundTime });
  });

  return { rows, order: order.join(" -> "), totalWaiting, totalTurnaround };
}

function showSchedule(result) {
  elements.scheduleTable.innerHTML = "";

  result.rows.forEach((row) => {
    const tr = document.createElement("tr");
    tr.innerHTML = `<td>${row.pid}</td><td>${row.name}</td><td>${row.waitingTime}</td><td>${row.turnaroundTime}</td>`;
    elements.scheduleTable.appendChild(tr);
  });

  const count = result.rows.length;
  const avgWaiting = (result.totalWaiting / count).toFixed(2);
  const avgTurnaround = (result.totalTurnaround / count).toFixed(2);
  elements.scheduleSummary.textContent = `Execution: ${result.order} | Avg waiting: ${avgWaiting} | Avg turnaround: ${avgTurnaround}`;
}

elements.processForm.addEventListener("submit", (event) => {
  event.preventDefault();

  const name = elements.processName.value.trim();
  const burstTime = Number(elements.processBurst.value);

  if (!name || !Number.isFinite(burstTime) || burstTime <= 0) {
    log("Invalid process input.", true);
    return;
  }

  const process = { pid: state.nextPid, name, burstTime };
  state.nextPid += 1;
  state.processes.push(process);
  renderProcesses();
  elements.processForm.reset();
  log(`Process created: PID=${process.pid}, Name='${process.name}', Burst=${process.burstTime}`);
});

elements.schedulerForm.addEventListener("submit", (event) => {
  event.preventDefault();

  if (state.processes.length === 0) {
    log("No processes available for scheduling.", true);
    return;
  }

  const algorithm = elements.algorithm.value;
  const quantum = Number(elements.quantum.value);

  let result;
  if (algorithm === "fcfs") {
    result = runFcfs(state.processes);
    log("Scheduling completed using FCFS.");
  } else {
    if (!Number.isFinite(quantum) || quantum <= 0) {
      log("Time quantum must be greater than 0.", true);
      return;
    }
    result = runRoundRobin(state.processes, quantum);
    log(`Scheduling completed using Round Robin (q=${quantum}).`);
  }

  showSchedule(result);
});

elements.algorithm.addEventListener("change", syncQuantumField);
syncQuantumField();

elements.memoryForm.addEventListener("submit", (event) => {
  event.preventDefault();

  if (state.processes.length === 0) {
    log("Create a process before allocating memory.", true);
    return;
  }

  const pid = Number(elements.memoryPid.value);
  const requested = Number(elements.memorySize.value);

  if (!Number.isFinite(pid) || !Number.isFinite(requested) || requested <= 0) {
    log("Invalid memory allocation input.", true);
    return;
  }

  const block = state.memoryBlocks.find((b) => !b.allocated && b.size >= requested);
  if (!block) {
    log("Memory allocation failed: no suitable free block.", true);
    return;
  }

  block.allocated = true;
  block.pid = pid;
  renderMemory();
  elements.memoryForm.reset();
  log(`Memory allocated: PID ${pid} -> Block size ${block.size}`);
});

function deallocateMemory(pid) {
  let deallocatedCount = 0;

  state.memoryBlocks.forEach((block) => {
    if (block.allocated && block.pid === pid) {
      block.allocated = false;
      block.pid = null;
      deallocatedCount += 1;
    }
  });

  return deallocatedCount;
}

elements.deallocateMemoryBtn.addEventListener("click", () => {
  if (state.processes.length === 0) {
    log("Create a process before deallocating memory.", true);
    return;
  }

  const pid = Number(elements.memoryPid.value);
  if (!Number.isFinite(pid)) {
    log("Invalid PID for memory deallocation.", true);
    return;
  }

  const deallocatedCount = deallocateMemory(pid);
  if (deallocatedCount === 0) {
    log(`Memory deallocation failed: no allocated block found for PID ${pid}.`, true);
    return;
  }

  renderMemory();
  log(`Memory deallocated for PID ${pid}. Freed ${deallocatedCount} block(s).`);
});

function getFileName() {
  return elements.fileName.value.trim();
}

elements.createFileBtn.addEventListener("click", () => {
  const fileName = getFileName();
  if (!fileName) {
    log("File name is required.", true);
    return;
  }

  if (Object.prototype.hasOwnProperty.call(state.files, fileName)) {
    log(`File already exists: ${fileName}`, true);
    return;
  }

  state.files[fileName] = "";
  renderFiles();
  log(`File created: ${fileName}`);
});

elements.writeFileBtn.addEventListener("click", () => {
  const fileName = getFileName();
  if (!Object.prototype.hasOwnProperty.call(state.files, fileName)) {
    log(`File not found: ${fileName}`, true);
    return;
  }

  state.files[fileName] = elements.fileContent.value;
  log(`Write successful: ${fileName}`);
});

elements.readFileBtn.addEventListener("click", () => {
  const fileName = getFileName();
  if (!Object.prototype.hasOwnProperty.call(state.files, fileName)) {
    log(`File not found: ${fileName}`, true);
    return;
  }

  elements.fileOutput.textContent = state.files[fileName] || "(empty file)";
  log(`Read file: ${fileName}`);
});

elements.deleteFileBtn.addEventListener("click", () => {
  const fileName = getFileName();
  if (!Object.prototype.hasOwnProperty.call(state.files, fileName)) {
    log(`File not found: ${fileName}`, true);
    return;
  }

  delete state.files[fileName];
  elements.fileOutput.textContent = "No file selected.";
  renderFiles();
  log(`File deleted: ${fileName}`);
});

renderProcesses();
renderMemory();
renderFiles();
log("Web simulator ready.");
