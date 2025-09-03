/*package assign;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.Socket;

public class WorkerThread extends Thread {
    private Socket socket;

    public WorkerThread(Socket socket) {
        this.socket = socket;
    }

    public void run() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            DataOutputStream out = new DataOutputStream(socket.getOutputStream());

            while (true) {
                String requestId = in.readLine();
                if (requestId == null) break;
                String queryType = in.readLine();
                String filePath = in.readLine();
                String queryWord = in.readLine();

                System.out.println("Processing request: " + requestId);
                System.out.println("Query Type: " + queryType);
                System.out.println("File Path: " + filePath);
                System.out.println("Query Word: " + queryWord);

                // Simulate processing the request
                Thread.sleep(2000);

                String result;
                if (queryType.equals("uniqueWords")) {
                    result = "[Unique Words Result for " + filePath + "]";
                } else if (queryType.equals("documentSearch")) {
                    result = "[Documents containing the word " + queryWord + " in " + filePath + "]";
                } else {
                    result = "Invalid query type";
                }

                out.writeBytes(requestId + "\n");
                out.writeBytes(result + "\n");
                System.out.println("Processed request: " + requestId);
            }

            in.close();
            out.close();
            socket.close();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
*/
package assign;

import java.io.*;
import java.net.Socket;
import java.nio.file.*;
import java.util.*;

public class WorkerThread extends Thread {
    private Socket socket;

    public WorkerThread(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            while (true) {
                // Get request
                String requestId = in.readLine();
                if (requestId == null) break;
                String queryType = in.readLine();
                String filePath = in.readLine();
                String queryWord = in.readLine();

                // Set up an input directory
                Path inputDir = Paths.get(requestId + "input");
                if (!Files.exists(inputDir)) {
                    Files.createDirectories(inputDir);
                }
                
                // Check and print the filePath
                System.out.println("Checking files in directory: " + filePath);
                
                // Copy files from the server to the input directory
                File folder = new File(filePath);
                if (folder.exists() && folder.isDirectory()) {
                    File[] files = folder.listFiles();
                    if (files != null) {
                        for (File file : files) {
                            Files.copy(file.toPath(), inputDir.resolve(file.getName()), StandardCopyOption.REPLACE_EXISTING);
                        }
                    } else {
                        System.err.println("No files found in directory: " + filePath);
                    }
                } else {
                    System.err.println("The path is not a directory or does not exist: " + filePath);
                }

                String result;

                // Process the request based on query type
                if ("uniqueWords".equals(queryType)) {
                    result = processUniqueWords(requestId, inputDir, filePath);
                } else if ("documentSearch".equals(queryType)) {
                    result = processDocumentSearch(requestId, inputDir, filePath, queryWord);
                } else {
                    result = "Invalid query type";
                }

                out.writeBytes(requestId + "\n");
                out.writeBytes(result + "\n");
                System.out.println("Processed request: " + requestId);
            }

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String processUniqueWords(String requestId, Path inputDir, String filePath) throws IOException {
        long startTime = System.nanoTime(); // 开始计时
        File[] files = inputDir.toFile().listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    continue; // Skip directories
                }
                File outputDir = new File(filePath + File.separator + requestId + "output");
                if (!outputDir.exists()) {
                    outputDir.mkdirs();
                }
                File outputFile = new File(outputDir, file.getName());
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputFile))) {
                    List<String> uniqueWords = wordsList(file);
                    Collections.sort(uniqueWords);
                    for (String word : uniqueWords) {
                        bw.write(word + "\n");
                    }
                }
            }
        }
        long elapsedTime = System.nanoTime() - startTime; // 计算经过的时间
        double seconds = elapsedTime / 1.0E9; // 转换为秒
        double bill = seconds * 5;
        return String.format("[Unique Words Result for %s] Processed in %.2f seconds. Bill: %.2f$", filePath, seconds, bill);
    }

    private String processDocumentSearch(String requestId, Path inputDir, String filePath, String queryWord) throws IOException {
        long startTime = System.nanoTime(); // 开始计时
        File outputDir = new File(filePath + File.separator + requestId + "output");
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }
        File outputFile = new File(outputDir, "FilesContaining" + queryWord);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(outputFile))) {
            File[] files = inputDir.toFile().listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        continue; // Skip directories
                    }
                    if (wordSearch(file, queryWord)) {
                        bw.write(file.getName() + "\n");
                    }
                }
            }
        }
        long elapsedTime = System.nanoTime() - startTime; // 计算经过的时间
        double seconds = elapsedTime / 1.0E9; // 转换为秒
        double bill = seconds * 5;
        return String.format("[Documents containing the word %s in %s] Processed in %.2f seconds. Bill: %.2f$", queryWord, filePath, seconds, bill);
    }

    private List<String> wordsList(File file) throws IOException {
        List<String> uniqueWords = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.replaceAll("[,!.?\"]", "");
                String[] splitLine = line.split(" ");
                for (String word : splitLine) {
                    if (!uniqueWords.contains(word) && word.matches("[a-zA-Z0-9]+")) {
                        uniqueWords.add(word);
                    }
                }
            }
        }
        return uniqueWords;
    }

    private boolean wordSearch(File file, String queryWord) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.replaceAll("[,!.?\"]", "");
                String[] splitLine = line.split(" ");
                for (String word : splitLine) {
                    if (word.equals(queryWord)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}


