package jadis.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import jadis.CommandLoop;
import jadis.Config;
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
            while (true) {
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
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            OutputStream outputStream = clientSocket.getOutputStream();
            while (true) {
                List<String> tokens = Parser.parseRESP(reader);
                System.out.println("Received from client: (" + tokens + ")");
                if (tokens == null) break;
                if (tokens.isEmpty()) continue;

                String command = tokens.get(0).toUpperCase();
                List<String> params = tokens.subList(1, tokens.size());
                String response = CommandLoop.INSTANT.submit(command, params, outputStream).join();
                // System.out.println("sending response for command: "+command);
                if (response != null && !response.isEmpty()) {
                    System.out.println("Sending: (" + response + ")");
                    outputStream.write(response.getBytes()); outputStream.flush();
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

    public void startReplication() {
        String host = Config.INSTANT.getValue("master_host");
        String port = Config.INSTANT.getValue("master_port");

        Thread.startVirtualThread(() -> {
            try {
                Socket clientSocket = new Socket(host, Integer.parseInt(port));
                handShake(clientSocket);
                startMasterReplication(clientSocket);
            } catch (IOException e) {
                System.out.println("Fail to connect to master: " + e.getMessage());
            }
        });
    }

    public void handShake(Socket clientSocket) throws IOException {
        InputStream inputStream = clientSocket.getInputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        OutputStream outputStream = clientSocket.getOutputStream();

        // handshake step 1: send PING
        String ping = Parser.generateArray(List.of("PING"));
        outputStream.write(ping.getBytes()); outputStream.flush();

        
        String input = reader.readLine();
        
        System.out.println("received: "+input);
        

        // handshake step 2: send REPLCONF listening-port 6379
        String replConf = Parser.generateArray(List.of("REPLCONF", "listening-port", Config.INSTANT.getValue("tcp_port")));
        outputStream.write(replConf.getBytes()); outputStream.flush();
        input = reader.readLine();
        System.out.println("received: "+input);

        replConf = Parser.generateArray(List.of("REPLCONF", "capa", "psync2"));
        outputStream.write(replConf.getBytes()); outputStream.flush();
        input = reader.readLine();
        System.out.println("received: "+input);

        // handshake step 3: send PSYNC ? -1
        String psync = Parser.generateArray(List.of("PSYNC", "?", "-1"));
        outputStream.write(psync.getBytes()); outputStream.flush();

        input = reader.readLine();
        System.out.println("Received from master: "+input);

        String[] tokens = input.split(" ");
        if (tokens.length > 0 && tokens[0].equals("+FULLRESYNC")) {
            String replId = tokens[1];
            String offSet = tokens[2];
            Config.INSTANT.setValue("master_replid", replId);
            Config.INSTANT.setValue("master_repl_offset", offSet);
        }

        input = reader.readLine();
        System.out.println("Received from master 1: ("+input+")"); 
        input = reader.readLine();
        System.out.println("Received from master 1: ("+input+")"); 

    }

    public void startMasterReplication(Socket clientSocket) throws IOException {

        InputStream inputStream = clientSocket.getInputStream();
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        while (true) {
            List<String> tokens_ = Parser.parseRESP(reader);
            System.out.println("Received from master: (" + tokens_ + ")");

            if ( tokens_ == null ) continue;
            if ( tokens_.size() == 0 ) continue;

            String command = tokens_.get(0).toUpperCase();
            List<String> params = tokens_.subList(1, tokens_.size());
            CommandLoop.INSTANT.submit(command, params).join();
        }

    }
}
