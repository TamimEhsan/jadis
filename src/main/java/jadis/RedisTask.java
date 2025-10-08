package jadis;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class  RedisTask {
    final String command;
    final List<String> args;
    final CompletableFuture<String> response;;

    public RedisTask(String command, List<String> args) {
        this.command = command;
        this.args = args;
        response = new CompletableFuture<>();
    }

    public RedisTask(String command, List<String> args, CompletableFuture<String> response) {
        this.command = command;
        this.args = args;
        this.response = response;
    }
}