import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Storage {

    public static record ValueClass(String value, Instant expiry) {
    }
    public static Map<String, ValueClass> inMemoryMap = new HashMap<>();

    public static Map<String, List<String>> inMemoryList = new HashMap<>();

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

    public static int push(String key, String value) {
        List<String> values = inMemoryList.getOrDefault(key, new ArrayList<>());
        values.add(value);
        inMemoryList.put(key, values);
        return values.size();
    }

    public static int push(String key, List<String> newValues) {
        List<String> values = inMemoryList.getOrDefault(key, new ArrayList<>());
        values.addAll(newValues);
        inMemoryList.put(key, values);
        return values.size();
    }
}
