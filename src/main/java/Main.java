import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;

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
                String input = new String(buffer, 0, bytesRead);
                System.out.println("Received: " + input);
                List<String> tokens = Parser.parseRESP(input);
                String command = tokens.get(0).toUpperCase();
                List<String> params = tokens.subList(1, tokens.size());
                if ( command.equals("PING") ) {
                    clientSocket.getOutputStream().write(Parser.generateSimpleString("PONG").getBytes());
                } else if ( command.equals("ECHO") ) {
                    String echoString = tokens.get(1);
                    clientSocket.getOutputStream().write(Parser.generateBulkString(echoString).getBytes());
                } else if ( command.equals("SET") ) {
                    Executor.executeSet(params);
                    clientSocket.getOutputStream().write(Parser.generateSimpleString("OK").getBytes());
                } else if ( command.equals("GET") ) {
                    String value = Executor.executeGet(params);
                    clientSocket.getOutputStream().write(Parser.generateBulkString(value).getBytes());
                } else if ( command.equals("LPUSH") ) {
                    int size = Executor.executeLpush(params);
                    clientSocket.getOutputStream().write(Parser.generateInteger(size).getBytes());
                } else if ( command.equals("RPUSH") ) {
                    int size = Executor.executeRpush(params);
                    clientSocket.getOutputStream().write(Parser.generateInteger(size).getBytes());
                } else if ( command.equals("LPOP") ) {
                    List<String> values = Executor.executeLPop(params);
                    String returnValue = switch(values.size()) {
                        case 0 -> Parser.generateBulkString(null);
                        case 1 -> Parser.generateBulkString(values.get(0));
                        default -> Parser.generateArray(values);
                    };
                    clientSocket.getOutputStream().write(returnValue.getBytes());
                } else if ( command.equals("RPOP") ) {
                    List<String> values = Executor.executeRPop(params);
                    String returnValue = switch(values.size()) {
                        case 0 -> Parser.generateBulkString(null);
                        case 1 -> Parser.generateBulkString(values.get(0));
                        default -> Parser.generateArray(values);
                    };
                    clientSocket.getOutputStream().write(returnValue.getBytes());
                } else if ( command.equals("BLPOP") ) {
                    List<String> values = Executor.executeBlPop(params);
                    clientSocket.getOutputStream().write(Parser.generateArray(values).getBytes());
                } else if ( command.equals("LRANGE") ) {
                    List<String> values = Executor.executeLRange(params);
                    clientSocket.getOutputStream().write(Parser.generateArray(values).getBytes());
                } else if ( command.equals("LLEN") ) {
                    int size = Executor.executeLLen(params);
                    clientSocket.getOutputStream().write(Parser.generateInteger(size).getBytes());
                } else {
                    clientSocket.getOutputStream().write(Parser.generateSimpleString("OK").getBytes());
                }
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
