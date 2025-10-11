package jadis.entity;

import java.io.OutputStream;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class  RedisTask {
    public final String command;
    public final List<String> args;
    public final CompletableFuture<String> response;
    public OutputStream os;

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

    public void setOS(OutputStream os) {
        this.os = os;
    }
}