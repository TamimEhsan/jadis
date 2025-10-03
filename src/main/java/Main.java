
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {

    public static void main(String[] args) {
        // You can use print statements as follows for debugging, they'll be visible
        // when running tests.
        System.out.println("Logs from your program will appear here!");

        // Uncomment this block to pass the first stage
        ServerSocket serverSocket = null;
        int port = 6379;
        try {
            serverSocket = new ServerSocket(port);
            // Since the tester restarts your program quite often, setting SO_REUSEADDR
            // ensures that we don't run into 'Address already in use' errors
            serverSocket.setReuseAddress(true);
            // Wait for connection from client.
            while(true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New Client joined");
                Thread.startVirtualThread(() -> handleClient(clientSocket));
            }

        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        }
    }

    public static void handleClient(Socket clientSocket) {
        try {
            while (true) {
                InputStream inputStream = clientSocket.getInputStream();
                byte[] buffer = new byte[1024]; // Or a suitable buffer size
                int bytesRead = inputStream.read(buffer);
                // Process the 'bytesRead' number of bytes from the 'buffer'
                // For example, print them or store them
                System.out.println("Received: " + new String(buffer, 0, bytesRead));

                OutputStream outputStream = clientSocket.getOutputStream();
                outputStream.write("+PONG\r\n".getBytes());
            }
        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        } finally {
            try {
                if (clientSocket != null) {
                    clientSocket.close();
                }
            } catch (IOException e) {
                System.out.println("IOException: " + e.getLocalizedMessage());
            }
            System.out.println("Client Gone!");
        }
    }
}
