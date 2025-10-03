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

    public static int executeRpush(List<String> tokens) {
        String key = tokens.get(0);
        List<String> values = tokens.subList(1, tokens.size());
        int size = Storage.push(key, values);
        System.out.println("Pushed "+key+" : "+values);
        return size;
    }
}
