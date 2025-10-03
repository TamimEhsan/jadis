
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.Instant;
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

    public static record ValueClass(String value, Instant expiry) {
    }
    public static Map<String, ValueClass> inMemoryMap = new HashMap<>();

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
                String command = tokens.get(0);
                List<String> params = tokens.subList(1, tokens.size());
                if ( command.equalsIgnoreCase("PING") ) {
                    clientSocket.getOutputStream().write(generateSimpleString("PONG").getBytes());
                } else if ( command.equalsIgnoreCase("ECHO") ) {
                    String echoString = tokens.get(1);
                    clientSocket.getOutputStream().write(generateBulkString(echoString).getBytes());
                } else if ( command.equalsIgnoreCase("SET") ) {
                    executeSet(params);
                    clientSocket.getOutputStream().write(generateSimpleString("OK").getBytes());
                } else if ( command.equalsIgnoreCase("GET") ) {
                    String value = executeGet(params);
                    clientSocket.getOutputStream().write(generateBulkString(value).getBytes());
                } else {
                    clientSocket.getOutputStream().write(generateSimpleString("OK").getBytes());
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

    public static void executeSet(List<String> tokens) {
        String key = tokens.get(0);
        String value = tokens.get(1);
        System.out.println("SETTING "+key+" : "+value);
        Instant expiry = null;
        if ( tokens.size() >= 4 ) {
            String command = tokens.get(2);
            Integer duration = Integer.parseInt(tokens.get(3));
            if ( command.equalsIgnoreCase("MX") ){
                expiry = Instant.now().plusSeconds(duration);
            } else if ( command.equalsIgnoreCase("PX") ){
                expiry = Instant.now().plusMillis(duration);
            }
        }
        inMemoryMap.put(key, new ValueClass(value, expiry));
    }

    public static String executeGet(List<String> tokens) {
        String key = tokens.get(0);
        ValueClass valueClass = inMemoryMap.get(key);
        String value = valueClass.value;
        if ( valueClass.expiry != null && Instant.now().isAfter(valueClass.expiry) ) value = null;
        System.out.println("GETTING "+key+" : "+value);
        return value;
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
