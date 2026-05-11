public class Process {
	private final int pid;
	private final String name;
	private final int burstTime;

	public Process(int pid, String name, int burstTime) {
		this.pid = pid;
		this.name = name;
		this.burstTime = burstTime;
	}

	public int getPid() {
		return pid;
	}

	public String getName() {
		return name;
	}

	public int getBurstTime() {
		return burstTime;
	}
}
