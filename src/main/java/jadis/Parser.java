package jadis;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Parser {
    public static List<String> parseRESP(String input) {
        String[] inputString = input.split("\r\n");
        List<String> returnString = new ArrayList<>();
        for ( int i = 2; i < inputString.length; i+=2) returnString.add(inputString[i]);

        return returnString;
    }

    public static int parseRESP(BufferedReader reader, List<String> tokens) throws IOException {
        int bytesRead = 0;
        String len_ = reader.readLine();
        if ( len_ == null ||  len_.isEmpty() ) return -1;
        System.out.println("Array Length expectation: " + len_);

        if (!len_.startsWith("*")) return 0;
        bytesRead += len_.length() + 2;
        int len = Integer.parseInt(len_.substring(1));

        for(int i=0; i<len; i++) {
            String strLen_ = reader.readLine();
            if ( strLen_ == null ||  strLen_.isEmpty() || !strLen_.startsWith("$") ) break;
            bytesRead += strLen_.length() + 2;
            int strLen = Integer.parseInt(strLen_.substring(1));
            String input = readChar(reader, strLen);
            reader.readLine(); // read the trailing \r\n
            bytesRead += strLen + 2;
            tokens.add(input);
        }
        return bytesRead;
    }

    public static String readChar(BufferedReader reader, int len) throws IOException {
        char[] strChars = new char[len];
        int readSoFar = 0;
        while ( readSoFar < len ) {
            int r = reader.read(strChars, readSoFar, len - readSoFar);
            System.out.println("Read " + r + " chars");
            // write the hex representation of the read chars
            for (int i = 0; i < r; i++) {
                System.out.printf("%02x", (int) strChars[readSoFar + i]);
            }
            System.out.println();
            if ( r == -1 ) break;
            readSoFar += r;
        }
        return new String(strChars);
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
/*
REDIS0011�      redis-ver7.2.0�
redis-bits�@�ctime��eused-mem°�aof-base���n;���Z�
 */