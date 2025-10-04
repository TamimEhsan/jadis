import java.util.List;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;

public class CommandLoop {

    public static CommandLoop INSTANT = new CommandLoop();
    private final BlockingQueue<RedisTask> taskQueue = new LinkedBlockingQueue<>();
    private RedisTask task;

    private CommandLoop() {
        Thread redisThread = new Thread(this::run, "command-thread");
        redisThread.start();
    }

    public void init() {}

    private void run() {
        while (true) {
            try {
                task = taskQueue.take();
                if ( task.response.isDone() ) {
                    System.out.println("Task is already done somehow");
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

    public void addTask(RedisTask task) {
        System.out.println("Added New Task");
        taskQueue.add(task);
    }

    public CompletableFuture<String> submit(String command, List<String> args) {
        RedisTask task = new RedisTask(command, args);
        taskQueue.add(task);
        return task.response;
    }

    private Optional<String> execute(String command, List<String> args) {
        // call your controller/storage logic here
        // return result
        return Optional.ofNullable(Controller.executeCommand(command, args));
    }
}
