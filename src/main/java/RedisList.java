import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.CompletableFuture;

public class RedisList {
    LinkedList<String> values = new LinkedList<>();
    
    private final Queue<WaitingClient> waiters = new ArrayDeque<>();

    static class WaitingClient {
        final CompletableFuture<String> future = new CompletableFuture<>();
    }

    public int lPush(List<String> newValues) {
        int size = values.size() + newValues.size();
        newValues.forEach(value -> {
            WaitingClient waiter = null;
            if (!waiters.isEmpty()) {
                waiter = waiters.poll(); // pick the first waiting client
                waiter.future.complete(value); // deliver directly to the waiting client
            } else {
                values.addFirst(value);
            }
        });

        return size;
    }

    public int rPush(List<String> newValues) {
        int size = values.size() + newValues.size();
        newValues.forEach(value -> {
            WaitingClient waiter = null;
            if (!waiters.isEmpty()) {
                waiter = waiters.poll(); // pick the first waiting client
                waiter.future.complete(value); // deliver directly to the waiting client
            } else {
                values.addLast(value);
            }
        });

        return size;
    }

    public List<String> lPop(int count) {
        List<String> popped = new ArrayList<>();
        while( values.size() > 0 && count-- > 0 ) {
            popped.add(values.getFirst());
            values.removeFirst();
        }

        return popped;
    }

    public List<String> rPop(int count) {
        List<String> popped = new ArrayList<>();
        while( values.size() > 0 && count-- > 0 ) {
            popped.add(values.getLast());
            values.removeLast();
        }
        return popped;
    }

    public String blPop() {
        if ( values.size() > 0 ) {
            String value = values.getFirst();
            values.removeFirst();
            return value;
        }
        WaitingClient wc = new WaitingClient();
        waiters.add(wc);

        try {
            return wc.future.get();
        } catch(Exception e) {
            waiters.remove(wc);
            return null;
        }
    }

    public List<String> lRange(int start, int end) {
                System.out.println("> start "+start+" end "+end);

        if ( start < 0 ) start = values.size() + start;
        if ( end < 0 ) end = values.size() + end;

        start = Math.max(0, start);
        end = Math.min(values.size()-1, end);
        end++;
        System.out.println("start "+start+" end "+end);
        if ( start > end ) return List.of();
        return values.subList(start, end);
    }

    public int size() {
        return values.size();
    }
}
