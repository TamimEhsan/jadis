package jadis;

import java.io.OutputStream;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import jadis.entity.RedisTask;

public class Controller {

    private static final Map<String, Queue<WaitingClient>> waitersMap = new HashMap<>();

    static record WaitingClient(CompletableFuture<String> future) {
    }

    public static String executeCommand(String command, List<String> params) {
        if (command.equals("PING")) {
            return Parser.generateSimpleString("PONG");
        } else if (command.equals("ECHO")) {
            String echoString = params.get(0);
            return Parser.generateBulkString(echoString);
        } else if (command.equals("INFO")) {
            return executeInfo(params);
        } else if (command.equals("SET")) {
            executeSet(params);
            return Parser.generateBulkString("OK");
        } else if (command.equals("GET")) {
            return executeGet(params);
        } else if (command.equals("LPUSH")) {
            return executeLpush(params);
        } else if (command.equals("RPUSH")) {
            return executeRpush(params);
        } else if (command.equals("LPOP")) {
            return executeLPop(params);
        } else if (command.equals("RPOP")) {
            return executeRPop(params);
        } else if (command.equals("BLPOP")) {
            return executeBlPop(params);
        } else if (command.equals("LRANGE")) {
            return executeLRange(params);
        } else if (command.equals("LLEN")) {
            return executeLLen(params);
        } else if (command.equals("PSYNC")) {
            return executePSync(params);
        } else if (command.equals("REPLCONF")) {
            return executeReplConf(params);
        } else {
            return Parser.generateSimpleString("OK");
        }
    }

    public static String executeInfo(List<String> tokens) {
        if (tokens.size() > 0) {
            String domain = tokens.get(0);
            String configs = Config.INSTANT.getValues(domain);
            return Parser.generateBulkString("# " + domain + "\r\n" + configs);
        }

        String configs = Config.INSTANT.getDomains().stream()
                .map(domain -> "# " + domain + "\r\n" + Config.INSTANT.getValues(domain))
                .collect(Collectors.joining("\r\n"));
        return Parser.generateBulkString(configs);

    }

    public static void executeSet(List<String> tokens) {
        String key = tokens.get(0);
        String value = tokens.get(1);
        Instant expiry = null;
        if (tokens.size() >= 4) {
            String command = tokens.get(2);
            Integer duration = Integer.parseInt(tokens.get(3));
            if (command.equalsIgnoreCase("MX")) {
                expiry = Instant.now().plusSeconds(duration);
            } else if (command.equalsIgnoreCase("PX")) {
                expiry = Instant.now().plusMillis(duration);
            }
        }
        Storage.set(key, value, expiry);
    }

    public static String executeGet(List<String> tokens) {
        String key = tokens.get(0);
        String value = Storage.get(key);
        return Parser.generateBulkString(value);
    }

    public static String executeLpush(List<String> tokens) {
        String key = tokens.get(0);
        List<String> values = tokens.subList(1, tokens.size());
        int size = Storage.lPush(key, values);
        int tempSize = size;
        if (!waitersMap.containsKey(key))
            return Parser.generateInteger(size);
        Queue<WaitingClient> waiters = waitersMap.get(key);
        while (tempSize-- > 0 && !waiters.isEmpty()) {
            WaitingClient client = waiters.poll();
            System.out.println("Current status of task is: " + client.future.isDone());
            RedisTask task = new RedisTask("BLPOP", List.of(key, "0"), client.future);
            CommandLoop.INSTANT.addPriorityTask(task);
        }
        return Parser.generateInteger(size);
    }

    public static String executeRpush(List<String> tokens) {
        String key = tokens.get(0);
        List<String> values = tokens.subList(1, tokens.size());
        int size = Storage.rPush(key, values);
        int tempSize = size;
        if (!waitersMap.containsKey(key))
            return Parser.generateInteger(size);
        Queue<WaitingClient> waiters = waitersMap.get(key);
        while (tempSize-- > 0 && !waiters.isEmpty()) {
            WaitingClient client = waiters.poll();
            System.out.println("Current status of task is: " + client.future.isDone());
            RedisTask task = new RedisTask("BLPOP", List.of(key, "0"), client.future);
            CommandLoop.INSTANT.addPriorityTask(task);
        }
        return Parser.generateInteger(size);
    }

    public static String executeLPop(List<String> tokens) {
        String key = tokens.get(0);
        int count = 1;
        try {
            count = Integer.parseInt(tokens.get(1));
        } catch (Exception e) {

        }
        List<String> values = Storage.lPop(key, count);
        String returnValue = switch (values.size()) {
            case 0 -> Parser.generateBulkString(null);
            case 1 -> Parser.generateBulkString(values.get(0));
            default -> Parser.generateArray(values);
        };
        return returnValue;
    }

    public static String executeRPop(List<String> tokens) {
        String key = tokens.get(0);
        int count = 1;
        try {
            count = Integer.parseInt(tokens.get(1));
        } catch (Exception e) {

        }
        List<String> values = Storage.rPop(key, count);
        String returnValue = switch (values.size()) {
            case 0 -> Parser.generateBulkString(null);
            case 1 -> Parser.generateBulkString(values.get(0));
            default -> Parser.generateArray(values);
        };
        return returnValue;
    }

    public static String executeBlPop(List<String> tokens) {
        String key = tokens.get(0);
        if (Storage.lLen(key) == 0) {
            Double duration = Double.parseDouble(tokens.get(1));
            long durationMS = (long) (duration * 1000);
            CompletableFuture<String> future = CommandLoop.INSTANT.getCurrentTask().response;
            if (!"0".equals(tokens.get(1)))
                future.completeOnTimeout(Parser.generateArray(null), durationMS + 100, TimeUnit.MILLISECONDS);

            Queue<WaitingClient> waiters = waitersMap.computeIfAbsent(key, _ -> new ArrayDeque<>());
            waiters.add(new WaitingClient(future));
            return null;
        }
        List<String> values = Storage.lPop(key, 1);
        return Parser.generateArray(List.of(key, values.get(0)));

    }

    public static String executeLRange(List<String> tokens) {
        String key = tokens.get(0);
        int start = Integer.parseInt(tokens.get(1));
        int end = Integer.parseInt(tokens.get(2));

        List<String> values = Storage.lRange(key, start, end);
        return Parser.generateArray(values);
    }

    public static String executeLLen(List<String> tokens) {
        String key = tokens.get(0);

        int size = Storage.lLen(key);
        return Parser.generateInteger(size);
    }

    public static String executePSync(List<String> tokens) {

        RedisTask task = CommandLoop.INSTANT.getCurrentTask();
        OutputStream os = task.os;
        byte[] contents = HexFormat.of().parseHex(
                "524544495330303131fa0972656469732d76657205372e322e30fa0a72656469732d62697473c040fa056374696d65c26d08bc65fa08757365642d6d656dc2b0c41000fa08616f662d62617365c000fff06e3bfec0ff5aa2");
        if (tokens.get(0).equals("?") && tokens.get(1).equals("-1")) {

            try {
                os.write(Parser.generateSimpleString("FULLRESYNC " + Config.INSTANT.getValue("master_replid") + " 0")
                        .getBytes());

                os.write(("$" + contents.length + "\r\n").getBytes());
                os.write(contents);
                CommandLoop.INSTANT.clients.add(os);
                System.out.println("Added new replica, total replicas: " + CommandLoop.INSTANT.clients.size());
            } catch (Exception e) {

            }
            return "";
        }
        try {
            os.write(Parser.generateSimpleString("FULLRESYNC " + Config.INSTANT.getValue("master_replid") + " 0").getBytes());

            os.write(("$" + contents.length + "\r\n").getBytes());
            os.write(contents);
        } catch (Exception e) {

        }
        return "";
    }

    public static String executeReplConf(List<String> tokens) {
        // Just acknowledge the REPLCONF command
        if ("listening-port".equalsIgnoreCase(tokens.get(0))) {
            return Parser.generateSimpleString("OK");
        } else if ("capa".equalsIgnoreCase(tokens.get(0))) {
            return Parser.generateSimpleString("OK");
        } else if ("getack".equalsIgnoreCase(tokens.get(0))) {
            // We can log the offset if needed: tokens.get(1)
            return Parser.generateArray(List.of("REPLCONF", "ACK", Config.INSTANT.getValue("slave_repl_offset")));
        }
        return Parser.generateSimpleString("OK");
    }
}
