package assign;

import java.net.ServerSocket;
import java.net.Socket;

public class WorkerNodeServer {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(8889); // Worker node listens on port 8889
            System.out.println("Worker Node Server started on port 8889...");

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Accepted connection from main server.");
                WorkerThread workerThread = new WorkerThread(socket);
                workerThread.start();
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
