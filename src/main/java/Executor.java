import java.time.Instant;
import java.util.List;


public class Executor {
    public static void executeSet(List<String> tokens) {
        String key = tokens.get(0);
        String value = tokens.get(1);
        System.out.println("SETTING "+key+" : "+value);
        Instant expiry = null;
        if ( tokens.size() >= 4 ) {
            String command = tokens.get(2);
            Integer duration = Integer.parseInt(tokens.get(3));
            if ( command.equalsIgnoreCase("MX") ){
                expiry = Instant.now().plusSeconds(duration);
            } else if ( command.equalsIgnoreCase("PX") ){
                expiry = Instant.now().plusMillis(duration);
            }
        }
        Storage.set(key, value, expiry);
    }

    public static String executeGet(List<String> tokens) {
        String key = tokens.get(0);
        String value = Storage.get(key);
        System.out.println("GETTING "+key+" : "+value);
        return value;
    }

    public static int executeLpush(List<String> tokens) {
        String key = tokens.get(0);
        List<String> values = tokens.subList(1, tokens.size());
        int size = Storage.lPush(key, values);
        System.out.println("Pushed "+key+" : "+values);
        return size;
    }

    public static int executeRpush(List<String> tokens) {
        String key = tokens.get(0);
        List<String> values = tokens.subList(1, tokens.size());
        int size = Storage.rPush(key, values);
        System.out.println("Pushed "+key+" : "+values);
        return size;
    }

    public static List<String> executeLPop(List<String> tokens) {
        String key = tokens.get(0);
        int count = 1;
        try {
            count = Integer.parseInt(tokens.get(1));
        } catch(Exception e) {

        }
        List<String> values = Storage.lPop(key, count);
        System.out.println("Pushed "+key+" : "+values);
        return values;
    }

    public static List<String> executeRPop(List<String> tokens) {
        String key = tokens.get(0);
        int count = 1;
        try {
            count = Integer.parseInt(tokens.get(1));
        } catch(Exception e) {
            
        }        
        List<String> values = Storage.rPop(key, count);
        System.out.println("Pushed "+key+" : "+values);
        return values;
    }

    public static List<String> executeBlPop(List<String> tokens) {
        String key = tokens.get(0);
        String value = Storage.blPop(key);
        return List.of(key, value);
    }

    public static List<String> executeLRange(List<String> tokens) {
        String key = tokens.get(0);
        int start = Integer.parseInt(tokens.get(1));
        int end = Integer.parseInt(tokens.get(2));

        List<String> values = Storage.lRange(key, start, end);
        System.out.println("Range "+key+" : "+values);
        return values;
    }

    public static int executeLLen(List<String> tokens) {
        String key = tokens.get(0);
   
        int size = Storage.lLen(key);
        return size;
    }
}
