package assign;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.Socket;

public class MainEchoClient {
    public static void main(String[] args) {
        try {
            // Directly connecting to the server at 127.0.0.1 and port 8888
            Socket clientSocket = new Socket("131.217.172.135", 8888);
            DataOutputStream out = new DataOutputStream(clientSocket.getOutputStream());
            BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in));

            System.out.println("Connected to the server.");

            while (true) {
                System.out.println("1. Register");
                System.out.println("2. Submit Request");
                System.out.println("3. Check Status");
                System.out.println("4. Get Result");
                System.out.println("5. Quit");

                String choice = consoleReader.readLine();
                out.writeBytes(choice + "\n");

                if (choice.equals("5")) {
                    break;
                }

                switch (choice) {
                    case "1":
                        registerUser(out, in, consoleReader);
                        break;
                    case "2":
                        submitRequest(out, in, consoleReader);
                        break;
                    case "3":
                        checkStatus(out, in, consoleReader);
                        break;
                    case "4":
                        getResult(out, in, consoleReader);
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }

            out.close();
            clientSocket.close();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void registerUser(DataOutputStream out, BufferedReader in, BufferedReader consoleReader) throws Exception {
        System.out.println("Enter UserID: ");
        String userId = consoleReader.readLine();      
        System.out.println("Enter Password: ");
        String password = consoleReader.readLine();
        //out.writeBytes("register\n");
        out.writeBytes(userId + "\n");
        out.writeBytes(password + "\n");

        String response = in.readLine();
        System.out.println("SERVER: " + response);
    }

    private static void submitRequest(DataOutputStream out, BufferedReader in, BufferedReader consoleReader) throws Exception {
        System.out.print("Enter UserID: ");
        String userId = consoleReader.readLine();
        System.out.print("Enter File Path: ");
        String filePath = consoleReader.readLine();
        System.out.print("Enter Query Type (uniqueWords/documentSearch): ");
        String queryType = consoleReader.readLine();
        String queryWord = "";
        if (queryType.equals("documentSearch")) {
            System.out.print("Enter Query Word: ");
            queryWord = consoleReader.readLine();
        }

        //out.writeBytes("submit\n");
        out.writeBytes(userId + "\n");
        out.writeBytes(filePath + "\n");
        out.writeBytes(queryType + "\n");
        out.writeBytes(queryWord + "\n");

        String response = in.readLine();
        System.out.println("SERVER: " + response);
    }

    private static void checkStatus(DataOutputStream out, BufferedReader in, BufferedReader consoleReader) throws Exception {
        System.out.print("Enter Request ID: ");
        String requestId = consoleReader.readLine();

       // out.writeBytes("status\n");
        out.writeBytes(requestId + "\n");

        String response = in.readLine();
        System.out.println("SERVER: " + response);
    }

    private static void getResult(DataOutputStream out, BufferedReader in, BufferedReader consoleReader) throws Exception {
        System.out.print("Enter Request ID: ");
        String requestId = consoleReader.readLine();

        //out.writeBytes("result\n");
        out.writeBytes(requestId + "\n");

        String response = in.readLine();
        System.out.println("SERVER: " + response);
    }
}