import java.util.HashMap;
import java.util.Map;

public class FileSystem {
    private final Map<String, String> files = new HashMap<>();

    public void createFile(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            System.out.println("Invalid file name.");
            return;
        }

        if (files.containsKey(fileName)) {
            System.out.println("File already exists: " + fileName);
            return;
        }

        files.put(fileName, "");
        System.out.println("File created: " + fileName);
    }

    public void writeFile(String fileName, String content) {
        if (!files.containsKey(fileName)) {
            System.out.println("File not found: " + fileName);
            return;
        }

        files.put(fileName, content);
        System.out.println("Write successful: " + fileName);
    }

    public void readFile(String fileName) {
        if (!files.containsKey(fileName)) {
            System.out.println("File not found: " + fileName);
            return;
        }

        System.out.println("Content of '" + fileName + "':");
        System.out.println(files.get(fileName));
    }

    public void deleteFile(String fileName) {
        if (!files.containsKey(fileName)) {
            System.out.println("File not found: " + fileName);
            return;
        }

        files.remove(fileName);
        System.out.println("File deleted: " + fileName);
    }

    public void listFiles() {
        if (files.isEmpty()) {
            System.out.println("No files available.");
            return;
        }

        System.out.println("Files:");
        for (String fileName : files.keySet()) {
            System.out.println("- " + fileName);
        }
    }
}
