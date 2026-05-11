import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {

	private static final Scanner SCANNER = new Scanner(System.in);

	public static void main(String[] args) {
		List<Process> processes = new ArrayList<>();
		Scheduler scheduler = new Scheduler();
		MemoryManager memoryManager = new MemoryManager(Arrays.asList(64, 128, 256, 512));
		FileSystem fileSystem = new FileSystem();
		int nextPid = 1;

		boolean running = true;

		while (running) {
			printMainMenu();
			int choice = readInt("Choose an option: ");

			switch (choice) {
				case 1:
					nextPid = createProcess(processes, nextPid);
					break;
				case 2:
					showProcesses(processes);
					break;
				case 3:
					runScheduling(processes, scheduler);
					break;
				case 4:
						runMemoryMenu(memoryManager, processes);
					break;
				case 5:
					runFileMenu(fileSystem);
					break;
				case 6:
					running = false;
					System.out.println("Exiting simulation. Goodbye!");
					break;
				default:
					System.out.println("Invalid option. Please choose 1-6.");
					break;
			}
		}
	}

	private static void printMainMenu() {
		System.out.println("\n=== Mini Operating System Kernel Simulation ===");
		System.out.println("1. Create Process");
		System.out.println("2. Show Processes");
		System.out.println("3. Run Scheduling");
		System.out.println("4. Memory Operations");
		System.out.println("5. File Operations");
		System.out.println("6. Exit");
	}

	private static int createProcess(List<Process> processes, int nextPid) {
		String name = readNonEmptyLine("Enter process name: ");
		int burstTime = readPositiveInt("Enter burst time: ");

		Process process = new Process(nextPid, name, burstTime);
		processes.add(process);

		System.out.println("Process created: PID=" + process.getPid()
				+ ", Name='" + process.getName()
				+ "', BurstTime=" + process.getBurstTime());

		return nextPid + 1;
	}

	private static void showProcesses(List<Process> processes) {
		if (processes.isEmpty()) {
			System.out.println("No processes available.");
			return;
		}

		System.out.printf("%-6s %-15s %-10s\n", "PID", "Name", "Burst");
		for (Process process : processes) {
			System.out.printf("%-6d %-15s %-10d\n",
					process.getPid(),
					process.getName(),
					process.getBurstTime());
		}
	}

	private static void runScheduling(List<Process> processes, Scheduler scheduler) {
		if (processes.isEmpty()) {
			System.out.println("No processes available for scheduling.");
			return;
		}

		System.out.println("\nScheduling options:");
		System.out.println("1. FCFS (q=0)");
		System.out.println("2. Round Robin");

		int algorithmChoice = readInt("Choose scheduling algorithm: ");
		if (algorithmChoice == 1) {
			scheduler.runFCFS(processes);
		} else if (algorithmChoice == 2) {
			int quantum = readNonNegativeInt("Enter time quantum: ");
			scheduler.runRoundRobin(processes, quantum);
		} else {
			System.out.println("Invalid scheduling option.");
		}
	}

	private static void allocateMemory(MemoryManager memoryManager, List<Process> processes) {
		if (processes.isEmpty()) {
			System.out.println("Create a process before allocating memory.");
			return;
		}

		showProcesses(processes);
		int pid = readInt("Enter PID to allocate memory for: ");
		if (!processExists(processes, pid)) {
			System.out.println("PID not found.");
			return;
		}

		int requestedSize = readPositiveInt("Enter requested memory size: ");
		memoryManager.allocateMemory(pid, requestedSize);
		memoryManager.showMemoryStatus();
	}

	private static void deallocateMemory(MemoryManager memoryManager, List<Process> processes) {
		if (processes.isEmpty()) {
			System.out.println("No processes available.");
			return;
		}

		showProcesses(processes);
		int pid = readInt("Enter PID to deallocate memory for: ");
		if (!processExists(processes, pid)) {
			System.out.println("PID not found.");
			return;
		}

		memoryManager.deallocateMemory(pid);
		memoryManager.showMemoryStatus();
	}

	private static void runMemoryMenu(MemoryManager memoryManager, List<Process> processes) {
		boolean inMemoryMenu = true;

		while (inMemoryMenu) {
			System.out.println("\n--- Memory Operations ---");
			System.out.println("1. Allocate Memory");
			System.out.println("2. Deallocate Memory");
			System.out.println("3. Show Memory Status");
			System.out.println("4. Back to Main Menu");

			int choice = readInt("Choose an option: ");

			switch (choice) {
				case 1:
					allocateMemory(memoryManager, processes);
					break;
				case 2:
					deallocateMemory(memoryManager, processes);
					break;
				case 3:
					memoryManager.showMemoryStatus();
					break;
				case 4:
					inMemoryMenu = false;
					break;
				default:
					System.out.println("Invalid option. Please choose 1-4.");
					break;
			}
		}
	}

	private static void runFileMenu(FileSystem fileSystem) {
		boolean inFileMenu = true;

		while (inFileMenu) {
			printFileMenu();
			int choice = readInt("Choose an option: ");

			switch (choice) {
				case 1:
					fileSystem.createFile(readNonEmptyLine("Enter file name: "));
					break;
				case 2:
					String writeFileName = readNonEmptyLine("Enter file name: ");
					String content = readLine("Enter content: ");
					fileSystem.writeFile(writeFileName, content);
					break;
				case 3:
					fileSystem.readFile(readNonEmptyLine("Enter file name: "));
					break;
				case 4:
					fileSystem.deleteFile(readNonEmptyLine("Enter file name: "));
					break;
				case 5:
					fileSystem.listFiles();
					break;
				case 6:
					inFileMenu = false;
					break;
				default:
					System.out.println("Invalid option. Please choose 1-6.");
					break;
			}
		}
	}

	private static void printFileMenu() {
		System.out.println("\n--- File Operations ---");
		System.out.println("1. Create file");
		System.out.println("2. Write file");
		System.out.println("3. Read file");
		System.out.println("4. Delete file");
		System.out.println("5. List files");
		System.out.println("6. Back to Main Menu");
	}

	private static boolean processExists(List<Process> processes, int pid) {
		for (Process process : processes) {
			if (process.getPid() == pid) {
				return true;
			}
		}
		return false;
	}

	private static int readInt(String prompt) {
		while (true) {
			System.out.print(prompt);
			String line = SCANNER.nextLine().trim();
			try {
				return Integer.parseInt(line);
			} catch (NumberFormatException ex) {
				System.out.println("Invalid number. Try again.");
			}
		}
	}

	private static int readPositiveInt(String prompt) {
		while (true) {
			int value = readInt(prompt);
			if (value > 0) {
				return value;
			}
			System.out.println("Value must be greater than 0.");
		}
	}

	private static int readNonNegativeInt(String prompt) {
		while (true) {
			int value = readInt(prompt);
			if (value >= 0) {
				return value;
			}
			System.out.println("Value must be greater than or equal to 0.");
		}
	}

	private static String readNonEmptyLine(String prompt) {
		while (true) {
			String value = readLine(prompt).trim();
			if (!value.isEmpty()) {
				return value;
			}
			System.out.println("Input cannot be empty.");
		}
	}

	private static String readLine(String prompt) {
		System.out.print(prompt);
		return SCANNER.nextLine();
	}
}
