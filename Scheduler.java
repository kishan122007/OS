import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class Scheduler {

    public void runFCFS(List<Process> processes) {
        runFCFS(processes, 0);
    }

    public void runFCFS(List<Process> processes, int quantum) {
        if (processes.isEmpty()) {
            System.out.println("No processes available for scheduling.");
            return;
        }

        if (quantum != 0) {
            System.out.println("For FCFS, time quantum must be 0.");
            return;
        }

        System.out.println("\nScheduling started: FCFS (q=0)");

        int currentTime = 0;
        List<Integer> executionOrder = new ArrayList<>();

        System.out.printf("%-6s %-15s %-12s %-12s\n", "PID", "Name", "Waiting", "Turnaround");

        int totalWaiting = 0;
        int totalTurnaround = 0;

        for (Process process : processes) {
            int waitingTime = currentTime;
            int turnaroundTime = waitingTime + process.getBurstTime();

            totalWaiting += waitingTime;
            totalTurnaround += turnaroundTime;
            executionOrder.add(process.getPid());

            System.out.printf("%-6d %-15s %-12d %-12d\n",
                    process.getPid(),
                    process.getName(),
                    waitingTime,
                    turnaroundTime);

            currentTime += process.getBurstTime();
        }

        System.out.println("Execution order: " + formatExecutionOrder(executionOrder));
        printAverages(totalWaiting, totalTurnaround, processes.size());
    }

    public void runRoundRobin(List<Process> processes, int quantum) {
        if (processes.isEmpty()) {
            System.out.println("No processes available for scheduling.");
            return;
        }

        if (quantum < 0) {
            System.out.println("Time quantum must be greater than or equal to 0.");
            return;
        }

        System.out.println("\nScheduling started: Round Robin (q=" + quantum + ")");

        Map<Integer, Integer> remainingTime = new HashMap<>();
        Map<Integer, Integer> completionTime = new HashMap<>();
        Queue<Process> readyQueue = new LinkedList<>();
        List<String> executionSlices = new ArrayList<>();

        for (Process process : processes) {
            remainingTime.put(process.getPid(), process.getBurstTime());
            readyQueue.offer(process);
        }

        int currentTime = 0;
        int effectiveQuantum = (quantum == 0) ? Integer.MAX_VALUE : quantum;

        while (!readyQueue.isEmpty()) {
            Process current = readyQueue.poll();
            int pid = current.getPid();
            int remaining = remainingTime.get(pid);

            int runTime = Math.min(remaining, effectiveQuantum);
            currentTime += runTime;
            remaining -= runTime;
            executionSlices.add("P" + pid + "[" + runTime + "]");

            if (remaining == 0) {
                completionTime.put(pid, currentTime);
            } else {
                remainingTime.put(pid, remaining);
                readyQueue.offer(current);
            }
        }

        System.out.printf("%-6s %-15s %-12s %-12s\n", "PID", "Name", "Waiting", "Turnaround");

        int totalWaiting = 0;
        int totalTurnaround = 0;

        for (Process process : processes) {
            int turnaroundTime = completionTime.get(process.getPid());
            int waitingTime = turnaroundTime - process.getBurstTime();

            totalWaiting += waitingTime;
            totalTurnaround += turnaroundTime;

            System.out.printf("%-6d %-15s %-12d %-12d\n",
                    process.getPid(),
                    process.getName(),
                    waitingTime,
                    turnaroundTime);
        }

        System.out.println("Execution order: " + String.join(" -> ", executionSlices));
        printAverages(totalWaiting, totalTurnaround, processes.size());
    }

    private String formatExecutionOrder(List<Integer> pids) {
        List<String> labels = new ArrayList<>();
        for (int pid : pids) {
            labels.add("P" + pid);
        }
        return String.join(" -> ", labels);
    }

    private void printAverages(int totalWaiting, int totalTurnaround, int count) {
        double avgWaiting = (double) totalWaiting / count;
        double avgTurnaround = (double) totalTurnaround / count;

        System.out.printf("Average waiting time: %.2f\n", avgWaiting);
        System.out.printf("Average turnaround time: %.2f\n", avgTurnaround);
    }
}
