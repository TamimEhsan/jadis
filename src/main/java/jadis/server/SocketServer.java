package jadis.server;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

import jadis.CommandLoop;
import jadis.Parser;

public class SocketServer implements Server {
    
    private int port;

    public SocketServer(int port) {
        this.port = port;
    }

    public void start() {
        ServerSocket serverSocket = null;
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

    public void handleClient(Socket clientSocket) {
        try {
            InputStream inputStream = clientSocket.getInputStream();
            OutputStream outputStream = clientSocket.getOutputStream();
            byte[] buffer = new byte[16384]; // Or a suitable buffer size
            while (true) {
                int bytesRead = inputStream.read(buffer);
                // Process the 'bytesRead' number of bytes from the 'buffer'
                // For example, print them or store them
                String input = new String(buffer, 0, bytesRead);
                System.out.println("Received from client: " + input);
                List<String> tokens = Parser.parseRESP(input);
                String command = tokens.get(0).toUpperCase();
                List<String> params = tokens.subList(1, tokens.size());
                String response = CommandLoop.INSTANT.submit(command, params).join();
                // System.out.println("sending response for command: "+command);
                outputStream.write(response.getBytes());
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
