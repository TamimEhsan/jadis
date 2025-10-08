package jadis;

import java.security.SecureRandom;
import java.util.Random;

public class Util {
    private static final String ALPHANUMERIC_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

        public static String generateRandomAlphaNumericId(int length) {
        StringBuilder sb = new StringBuilder(length);
        Random random = new SecureRandom(); // Use SecureRandom for better randomness
        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(ALPHANUMERIC_CHARS.length());
            sb.append(ALPHANUMERIC_CHARS.charAt(randomIndex));
        }
        return sb.toString();
    }

}
