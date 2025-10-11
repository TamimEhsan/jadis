package jadis;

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

        
        Server server = new SocketServer(port);

        if ( Config.INSTANT.getValue("role").equals("slave")) {
            server.startReplication();
        }

        server.start();
        
    }

    
}
