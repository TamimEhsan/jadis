import java.util.ArrayList;
import java.util.List;

public class Parser {
    public static List<String> parseRESP(String input) {
        String[] inputString = input.split("\r\n");
        List<String> returnString = new ArrayList<>();
        for(int i=2;i<inputString.length;i+=2) System.out.print(inputString[i]+"<>");
        for ( int i = 2; i < inputString.length; i+=2) returnString.add(inputString[i]);

        return returnString;
    }
    public static String generateSimpleString(String s) {
        StringBuilder builder = new StringBuilder();
        builder.append("+");
        builder.append(s);
        builder.append("\r\n");
        return builder.toString();
    }

    public static String generateBulkString(String s) {
        if( s == null ) return "$-1\r\n";
        StringBuilder builder = new StringBuilder();
        builder.append("$"+s.length());
        builder.append("\r\n");
        builder.append(s);
        builder.append("\r\n");
        return builder.toString();
    }

    public static String generateInteger(Integer i) {
        return ":"+i.toString()+"\r\n";
    }

    public static String generateArray(List<String> ss) {
        StringBuilder builder = new StringBuilder();
        builder.append("*"+ss.size()+"\r\n");
        ss.forEach(s -> builder.append(generateBulkString(s)));
        return builder.toString();
    }
}
