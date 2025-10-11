package jadis;

import java.io.OutputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedTransferQueue;

import jadis.entity.RedisTask;

public class CommandLoop {

    public static CommandLoop INSTANT = new CommandLoop();
    public final Set<OutputStream> clients = new HashSet<>();
    private final BlockingQueue<RedisTask> taskQueue = new LinkedTransferQueue<>();
    private final Queue<RedisTask> priorityQueue = new ArrayDeque<>();
    
    private RedisTask task;

    private CommandLoop() {
        Thread redisThread = new Thread(this::run, "command-thread");
        redisThread.start();
    }

    public void init() {}

    private void run() {
        while (true) {
            try {
                if ( priorityQueue.size() > 0 ) task = priorityQueue.poll();
                else task = taskQueue.take();
                if ( task.response.isDone() ) {
                    System.out.println("Task timedout and has been sent");
                    task = null;
                    continue;
                }
                Optional<String> result = execute(task.command, task.args);
                if ( result.isPresent() )  task.response.complete(result.get());
                task = null;

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public RedisTask getCurrentTask() {
        return task;
    }

    public void addPriorityTask(RedisTask task) {
        priorityQueue.add(task);
    }

    public CompletableFuture<String> submit(String command, List<String> args) {
        RedisTask task = new RedisTask(command, args);
        taskQueue.add(task);
        return task.response;
    }

    public CompletableFuture<String> prioritySubmit(String command, List<String> args) {
        RedisTask task = new RedisTask(command, args);
        priorityQueue.add(task);
        return task.response;
    }

    public CompletableFuture<String> submit(String command, List<String> args, OutputStream os) {
        RedisTask task = new RedisTask(command, args);
        task.setOS(os);
        taskQueue.add(task);
        return task.response;
    }

    private Optional<String> execute(String command, List<String> args) {
        // call your controller/storage logic here
        // return result
        String response = Controller.executeCommand(command, args);
        if ( List.of("SET", "GET", "DEL").contains(command) ) {
            List<String> commands = new ArrayList<>();
            commands.add(command);
            commands.addAll(args);
            String replicaCommand = Parser.generateArray(commands);
            
            List<OutputStream> deadClients = new ArrayList<>();
            for(OutputStream os: clients) {
                try {
                    os.write(replicaCommand.getBytes()); 
                    os.flush();
                } catch(Exception e) {
                    deadClients.add(os);
                }
            }
            
            // Remove dead clients outside the iteration loop
            if (!deadClients.isEmpty()) {
                clients.removeAll(deadClients);
                System.out.println("Removed " + deadClients.size() + " dead replica(s)");
            }
        }
        return Optional.ofNullable(response);
    }
}
