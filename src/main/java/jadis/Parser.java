package jadis;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;

public class Parser {
    public static List<String> parseRESP(String input) {
        String[] inputString = input.split("\r\n");
        List<String> returnString = new ArrayList<>();
        for ( int i = 2; i < inputString.length; i+=2) returnString.add(inputString[i]);

        return returnString;
    }

    public static List<String> parseRESP(BufferedReader reader) {
        try {
            String len_ = reader.readLine();
            if ( len_ == null ||  len_.isEmpty() || !len_.startsWith("*") ) return List.of();
            int len = Integer.parseInt(len_.substring(1));

            List<String> tokens_ = new ArrayList<>();

            for(int i=0; i<len; i++) {
                String strLen_ = reader.readLine();
                if ( strLen_ == null ||  strLen_.isEmpty() || !strLen_.startsWith("$") ) break;
                int strLen = Integer.parseInt(strLen_.substring(1));
                char[] strChars = new char[strLen];
                int readSoFar = 0;
                while ( readSoFar < strLen ) {
                    int r = reader.read(strChars, readSoFar, strLen - readSoFar);
                    if ( r == -1 ) break;
                    readSoFar += r;
                }
                reader.readLine(); // read the trailing \r\n
                tokens_.add( new String(strChars) );
            }
            return tokens_;
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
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
        if ( ss == null ) return "*-1\r\n";
        StringBuilder builder = new StringBuilder();
        builder.append("*"+ss.size()+"\r\n");
        ss.forEach(s -> builder.append(generateBulkString(s)));
        return builder.toString();
    }
}
