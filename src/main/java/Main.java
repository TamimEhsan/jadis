
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collector;
import java.util.stream.Collectors;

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

    public static Map<String, String> inMemoryMap = new HashMap<>();

    public static void handleClient(Socket clientSocket) {
        try {
            while (true) {
                InputStream inputStream = clientSocket.getInputStream();
                byte[] buffer = new byte[1024]; // Or a suitable buffer size
                int bytesRead = inputStream.read(buffer);
                // Process the 'bytesRead' number of bytes from the 'buffer'
                // For example, print them or store them
                String input = new String(buffer, 0, bytesRead);
                System.out.println("Received: " + input);
                List<String> tokens = parseRESP(input);
                if ( tokens.get(0).equalsIgnoreCase("PING") ) {
                    clientSocket.getOutputStream().write(generateSimpleString("PONG").getBytes());
                } else if ( tokens.get(0).equalsIgnoreCase("ECHO") ) {
                    String echoString = tokens.subList(1, tokens.size()).stream().collect(Collectors.joining(" "));
                    clientSocket.getOutputStream().write(generateBulkString(echoString).getBytes());
                } else if ( tokens.get(0).equalsIgnoreCase("SET") ) {
                    String key = tokens.get(1);
                    String value = tokens.subList(2, tokens.size()).stream().collect(Collectors.joining(" "));
                    System.out.println("SETTING "+key+" : "+value);
                    inMemoryMap.put(key, value);
                    clientSocket.getOutputStream().write(generateSimpleString("OK").getBytes());
                } else if ( tokens.get(0).equalsIgnoreCase("GET") ) {
                    String key = tokens.get(1);
                    String value = inMemoryMap.get(key);
                    System.out.println("GETTING "+key+" : "+value);
                    clientSocket.getOutputStream().write(generateBulkString(value).getBytes());
                }
            }
        } catch (Exception e) {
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

    public static List<String> parseRESP(String input) {
        String[] inputString = input.split("\r\n");
        List<String> returnString = new ArrayList<>();
        for(int i=2;i<inputString.length;i+=2) System.out.print(inputString[i]+"<>");
        for ( int i = 2; i < inputString.length; i+=2) returnString.add(inputString[i]);

        return returnString;
    }
    public static String generateSimpleString(String s) {
        StringBuilder builder = new StringBuilder();
        builder.append("+");
        builder.append(s);
        builder.append("\r\n");
        return builder.toString();
    }

    public static String generateBulkString(String s) {
        if( s == null ) return "$-1\r\n";
        StringBuilder builder = new StringBuilder();
        builder.append("$"+s.length());
        builder.append("\r\n");
        builder.append(s);
        builder.append("\r\n");
        return builder.toString();
    }
}
