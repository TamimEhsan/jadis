import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

public class Main {

    public static CommandLoop commandLoop;
    public static void main(String[] args) {
        // You can use print statements as follows for debugging, they'll be visible
        // when running tests.
        System.out.println("Logs from your program will appear here!");
        CommandLoop.INSTANT.init();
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
                String input = new String(buffer, 0, bytesRead);
                List<String> tokens = Parser.parseRESP(input);
                String command = tokens.get(0).toUpperCase();
                List<String> params = tokens.subList(1, tokens.size());
                String response = CommandLoop.INSTANT.submit(command, params).join();
                System.out.println("sending response for command: "+command);
                clientSocket.getOutputStream().write(response.getBytes());
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
            System.out.println("Error: Client closed the connection");
        } finally {
            try {
                if (clientSocket != null) {
                    clientSocket.close();
                }
            } catch (IOException e) {
                System.out.println("Error: Client closed the connection");
            }
            System.out.println("Client Gone!");
        }
    }
}
