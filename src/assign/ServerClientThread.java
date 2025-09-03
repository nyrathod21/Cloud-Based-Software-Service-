package assign;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class ServerClientThread extends Thread {
    Socket serverClient;
    int clientNo;
    BufferedReader in;
    DataOutputStream out;
    static Map<String, String> userDatabase = new HashMap<>();
    static Map<String, String> requestStatus = new HashMap<>();
    static Map<String, String> requestResults = new HashMap<>();
    static int requestIdCounter = 0;

    ServerClientThread(Socket inSocket, int counter) {
        serverClient = inSocket;
        clientNo = counter;
    }

    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(serverClient.getInputStream()));
            out = new DataOutputStream(serverClient.getOutputStream());

            while (true) {
                String choice = in.readLine();
                System.out.println("Choice: " + choice);

                switch (choice) {
                    case "1":
                        handleRegister();
                        break;
                    case "2":
                        handleSubmitRequest();
                        break;
                    case "3":
                        handleCheckStatus();
                        break;
                    case "4":
                        handleGetResult();
                        break;
                    case "5":
                        out.writeBytes("Connection closed\n");
                        serverClient.close();
                        return;
                    default:
                        out.writeBytes("Invalid choice. Please try again.\n");
                }
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void handleRegister() throws Exception {
        String userId = in.readLine();
        String password = in.readLine();
        if (userDatabase.containsKey(userId)) {
            out.writeBytes("User already exists\n");
        } else {
            userDatabase.put(userId, password);
            out.writeBytes("User " + userId + " registered successfully.\n");
        }
    }

    private void handleSubmitRequest() throws Exception {
        String userId = in.readLine();
        String filePath = in.readLine();
        String queryType = in.readLine();
        String queryWord = in.readLine();

        if (!userDatabase.containsKey(userId)) {
            out.writeBytes("User not registered\n");
            return;
        }

        requestIdCounter++;
        String requestId = "REQ" + requestIdCounter;
        requestStatus.put(requestId, "processing");

        // Delegate task to worker node
        new Thread(() -> delegateToWorkerNode(requestId, queryType, filePath, queryWord)).start();

        out.writeBytes(requestId + "\n");
    }

    private void handleCheckStatus() throws Exception {
        String requestId = in.readLine();
        String status = requestStatus.getOrDefault(requestId, "Request ID not found");
        out.writeBytes("Status of Request ID " + requestId + ": " + status + "\n");
    }

    private void handleGetResult() throws Exception {
        String requestId = in.readLine();
        String result = requestResults.getOrDefault(requestId, "Result not available");
        out.writeBytes("Result of Request ID " + requestId + ": " + result + "\n");
    }

    private void delegateToWorkerNode(String requestId, String queryType, String filePath, String queryWord) {
        try {
            Socket workerSocket = new Socket("127.0.0.1", 8889);
            DataOutputStream workerOut = new DataOutputStream(workerSocket.getOutputStream());
            BufferedReader workerIn = new BufferedReader(new InputStreamReader(workerSocket.getInputStream()));

            workerOut.writeBytes(requestId + "\n");
            workerOut.writeBytes(queryType + "\n");
            workerOut.writeBytes(filePath + "\n");
            workerOut.writeBytes(queryWord + "\n");

            String workerResponseId = workerIn.readLine();
            String workerResponseResult = workerIn.readLine();

            requestResults.put(workerResponseId, workerResponseResult);
            requestStatus.put(workerResponseId, "completed");

            workerOut.close();
            workerIn.close();
            workerSocket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
