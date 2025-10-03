import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class Storage {

    public static record ValueClass(String value, Instant expiry) {
    }
    public static Map<String, ValueClass> inMemoryMap = new HashMap<>();

    public static Map<String, LinkedList<String>> inMemoryList = new HashMap<>();

    public static void set(String key, String value) {
        inMemoryMap.put(key, new ValueClass(value, null));
    }

    public static void set(String key, String value, Instant expiry) {
        inMemoryMap.put(key, new ValueClass(value, expiry));
    }

    public static String get(String key) {
        Storage.ValueClass valueClass = inMemoryMap.get(key);
        String value = valueClass.value;
        if ( valueClass.expiry != null && Instant.now().isAfter(valueClass.expiry) ) {
            inMemoryMap.remove(key);
            value = null;
        }
        return value;
    }

    public static int lPush(String key, List<String> newValues) {
        LinkedList<String> values = inMemoryList.getOrDefault(key, new LinkedList<>());
        newValues.forEach(value -> values.addFirst(value));
        inMemoryList.put(key, values);
        return values.size();
    }

    public static int rPush(String key, List<String> newValues) {
        LinkedList<String> values = inMemoryList.getOrDefault(key, new LinkedList<>());
        newValues.forEach(value -> values.addLast(value));
        inMemoryList.put(key, values);
        return values.size();
    }

    public static List<String> lPop(String key, int count) {
        LinkedList<String> values = inMemoryList.getOrDefault(key, new LinkedList<>());
        List<String> popped = new ArrayList<>();
        while( values.size() > 0 && count-- > 0 ) {
            popped.add(values.getFirst());
            values.removeFirst();
        }
        inMemoryList.put(key, values);
        return popped;
    }

    public static List<String> rPop(String key, int count) {
        LinkedList<String> values = inMemoryList.getOrDefault(key, new LinkedList<>());
        List<String> popped = new ArrayList<>();
        while( values.size() > 0 && count-- > 0 ) {
            popped.add(values.getLast());
            values.removeLast();
        }
        inMemoryList.put(key, values);
        return popped;
    }

    public static List<String> lRange(String key, int start, int end) {
                System.out.println("> start "+start+" end "+end);

        LinkedList<String> values = inMemoryList.getOrDefault(key, new LinkedList<>());
        if ( start < 0 ) start = values.size() + start;
        if ( end < 0 ) end = values.size() + end;

        start = Math.max(0, start);
        end = Math.min(values.size()-1, end);
        end++;
        System.out.println("start "+start+" end "+end);
        if ( start > end ) return List.of();
        return values.subList(start, end);
    }

    public static int lLen(String key) {
        LinkedList<String> values = inMemoryList.getOrDefault(key, new LinkedList<>());
        return values.size();
    }
}
