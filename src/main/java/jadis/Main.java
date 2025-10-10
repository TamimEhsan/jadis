package jadis;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.List;

import jadis.server.Server;
import jadis.server.SocketServer;

public class Main {

    public static CommandLoop commandLoop;

    public static void parseConfigs(String[] args) {
        for ( int i = 0; i < args.length; i++) {
            try {
                if ( List.of("--port", "-p").contains(args[i])) {
                    String port = args[i+1];
                    Config.INSTANT.setValue("tcp_port", port);
                    i++;
                } else if ( "--replicaof".equals(args[i])) {
                    String[] master = args[i+1].split(" ");
                    Config.INSTANT.setValue("role", "slave");
                    Config.INSTANT.setValue("master_host", master[0]);
                    Config.INSTANT.setValue("master_port", master[1]);
                    i++;
                }
            } catch(Exception e) {
                // do nothing
            }
        }
    }

    public static void main(String[] args) {

        Config.INSTANT.init();
        parseConfigs(args);
        int port = Integer.parseInt(Config.INSTANT.getValue("tcp_port"));
        // You can use print statements as follows for debugging, they'll be visible
        // when running tests.
        System.out.println("Starting server on port " + port);
        CommandLoop.INSTANT.init();

        if ( Config.INSTANT.getValue("role").equals("slave")) {
            replicationHello();
        }
        Server server = new SocketServer(port);
        server.start();
        
    }

    public static void replicationHello() {
        String host = Config.INSTANT.getValue("master_host");
        String port = Config.INSTANT.getValue("master_port");
            byte[] buffer = new byte[16384]; // Or a suitable buffer size

        try {
            Socket clientSocket = new Socket(host, Integer.parseInt(port));

            InputStream inputStream = clientSocket.getInputStream();
            OutputStream outputStream = clientSocket.getOutputStream();

            // handshake step 1: send PING
            String ping = Parser.generateArray(List.of("PING"));
            outputStream.write(ping.getBytes()); outputStream.flush();

            int bytesRead = inputStream.read(buffer);
            // Process the 'bytesRead' number of bytes from the 'buffer'
            // For example, print them or store them
            String input = new String(buffer, 0, bytesRead);
            
            System.out.println("received: "+input);
            

            // handshake step 2: send REPLCONF listening-port 6379
            String replConf = Parser.generateArray(List.of("REPLCONF", "listening-port", Config.INSTANT.getValue("tcp_port")));
            outputStream.write(replConf.getBytes()); outputStream.flush();
            bytesRead = inputStream.read(buffer);
            input = new String(buffer, 0, bytesRead);
                System.out.println("received: "+input);

            replConf = Parser.generateArray(List.of("REPLCONF", "capa", "psync2"));
            outputStream.write(replConf.getBytes()); outputStream.flush();
            bytesRead = inputStream.read(buffer);
            input = new String(buffer, 0, bytesRead);
            System.out.println("received: "+input);

            System.out.println("Handshake with master done");
            // handshake step 3: send PSYNC ? -1
            String psync = Parser.generateArray(List.of("PSYNC", "?", "-1"));
            outputStream.write(psync.getBytes()); outputStream.flush();
            bytesRead = inputStream.read(buffer);
            input = new String(buffer, 0, bytesRead);
            
            System.out.println("Received from master: "+input);
            String[] tokens = input.split(" ");
            if (tokens.length > 0 && tokens[0].equals("+FULLRESYNC")) {
                String replId = tokens[1];
                String offSet = tokens[2];
                System.out.println("Received FULLRESYNC: " + replId + " " + offSet);
                Config.INSTANT.setValue("master_replid", replId);
                Config.INSTANT.setValue("master_repl_offset", offSet);
            }
            clientSocket.close();
        } catch (Exception e) {
            System.out.println("Fail to connect to master"+e.getMessage());
        } 
    }
}
