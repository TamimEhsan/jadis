package jadis;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jadis.entity.RedisList;

public class Storage {

    public static record ValueClass(String value, Instant expiry) {
    }
    public static Map<String, ValueClass> inMemoryMap = new HashMap<>();

    public static Map<String, RedisList> inMemoryList = new HashMap<>();

    public static void set(String key, String value) {
        inMemoryMap.put(key, new ValueClass(value, null));
    }

    public static void set(String key, String value, Instant expiry) {
        inMemoryMap.put(key, new ValueClass(value, expiry));
    }

    public static String get(String key) {
        Storage.ValueClass valueClass = inMemoryMap.get(key);
        if ( valueClass == null ) return null;
        String value = valueClass.value;
        if ( valueClass.expiry != null && Instant.now().isAfter(valueClass.expiry) ) {
            inMemoryMap.remove(key);
            value = null;
        }
        return value;
    }

    public static int lPush(String key, List<String> newValues) {
        RedisList list = inMemoryList.getOrDefault(key, new RedisList());
        inMemoryList.putIfAbsent(key, list);
        list.lPush(newValues);
        return list.size();
    }

    public static int rPush(String key, List<String> newValues) {
        RedisList list = inMemoryList.getOrDefault(key, new RedisList());
        inMemoryList.putIfAbsent(key, list);
        list.rPush(newValues);
        return list.size();
    }

    public static List<String> lPop(String key, int count) {
        RedisList list = inMemoryList.getOrDefault(key, new RedisList());
        List<String> popped = list.lPop(count);
        // if ( list.size() == 0 ) inMemoryList.remove(key);
        return popped;
    }

    public static List<String> rPop(String key, int count) {
        RedisList list = inMemoryList.getOrDefault(key, new RedisList());
        List<String> popped = list.rPop(count);
        // if ( list.size() == 0 ) inMemoryList.remove(key);
        return popped;
    }

    // public static String blPop(String key) {
    //     RedisList list = inMemoryList.getOrDefault(key, new RedisList());
    //     inMemoryList.putIfAbsent(key, list);
    //     String popped = list.blPop();
    //     // if ( list.size() == 0 ) inMemoryList.remove(key);
    //     return popped;
    // }

    public static List<String> lRange(String key, int start, int end) {
        RedisList list = inMemoryList.getOrDefault(key, new RedisList());
        return list.lRange(start, end);
    }

    public static int lLen(String key) {
        RedisList list = inMemoryList.getOrDefault(key, new RedisList());
        return list.size();
    }
}
