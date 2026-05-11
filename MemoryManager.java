import java.util.ArrayList;
import java.util.List;

public class MemoryManager {

    private static class MemoryBlock {
        private final int size;
        private boolean allocated;
        private int processPid;

        MemoryBlock(int size) {
            this.size = size;
            this.allocated = false;
            this.processPid = -1;
        }
    }

    private final List<MemoryBlock> blocks;

    public MemoryManager(List<Integer> blockSizes) {
        this.blocks = new ArrayList<>();
        for (int size : blockSizes) {
            blocks.add(new MemoryBlock(size));
        }
    }

    public boolean allocateMemory(int processPid, int requestedSize) {
        if (requestedSize <= 0) {
            System.out.println("Requested memory size must be greater than 0.");
            return false;
        }

        // First Fit: allocate the first free block that can hold the requested size.
        for (MemoryBlock block : blocks) {
            if (!block.allocated && block.size >= requestedSize) {
                block.allocated = true;
                block.processPid = processPid;
                System.out.println("Memory allocated: PID " + processPid + " -> Block size " + block.size);
                return true;
            }
        }

        // Determine why allocation failed to provide a clearer message:
        int totalFree = 0;
        int maxFreeBlock = 0;
        int freeBlocks = 0;
        for (MemoryBlock b : blocks) {
            if (!b.allocated) {
                totalFree += b.size;
                freeBlocks += 1;
                if (b.size > maxFreeBlock) maxFreeBlock = b.size;
            }
        }

        if (freeBlocks == 0) {
            System.out.println("Memory allocation failed: no free blocks available (memory full).");
        } else if (maxFreeBlock < requestedSize) {
            System.out.println("Memory allocation failed: no single free block large enough. Largest free block=" + maxFreeBlock + ", requested=" + requestedSize + ".");
        } else if (totalFree < requestedSize) {
            System.out.println("Memory allocation failed: insufficient total free memory. Total free=" + totalFree + ", requested=" + requestedSize + ".");
        } else {
            System.out.println("Memory allocation failed: no suitable free block found.");
        }

        return false;
    }

    public boolean deallocateMemory(int processPid) {
        boolean found = false;

        for (MemoryBlock block : blocks) {
            if (block.allocated && block.processPid == processPid) {
                block.allocated = false;
                block.processPid = -1;
                found = true;
            }
        }

        if (found) {
            System.out.println("Memory deallocated for PID " + processPid + ".");
            return true;
        }

        System.out.println("Memory deallocation failed: no allocated block found for PID " + processPid + ".");
        return false;
    }

    public void showMemoryStatus() {
        System.out.println("\nMemory Blocks Status:");
        System.out.printf("%-8s %-8s %-12s %-10s\n", "Block#", "Size", "Status", "PID");

        for (int i = 0; i < blocks.size(); i++) {
            MemoryBlock block = blocks.get(i);
            String status = block.allocated ? "Allocated" : "Free";
            String pidText = block.allocated ? String.valueOf(block.processPid) : "-";

            System.out.printf("%-8d %-8d %-12s %-10s\n", i + 1, block.size, status, pidText);
        }
    }
}
