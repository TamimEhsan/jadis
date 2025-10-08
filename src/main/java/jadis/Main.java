package jadis;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.Socket;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import jadis.server.Server;
import jadis.server.SocketServer;

public class Main {

    public static CommandLoop commandLoop;

    public static Map<String, String> parseConfigs(String[] args) {
        Map<String, String> configMap = new HashMap<>();
        for ( int i = 0; i < args.length; i++) {
            try {
                if ( Objects.equals(args[i], "--port") ) {
                    String port = args[i+1];
                    configMap.put("port", port);
                }
            } catch(Exception e) {
                // do nothing
            }
        }
        return configMap;
    }

    public static void main(String[] args) {
        var configMap = parseConfigs(args);
        int port = Integer.parseInt(configMap.getOrDefault("port", "6379"));
        // You can use print statements as follows for debugging, they'll be visible
        // when running tests.
        System.out.println("Logs from your program will appear here!");
        CommandLoop.INSTANT.init();
        Server server = new SocketServer(port);
        server.start();
        
    }
}
