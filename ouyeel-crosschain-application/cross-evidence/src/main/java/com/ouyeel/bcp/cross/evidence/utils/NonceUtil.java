package com.ouyeel.bcp.cross.evidence.utils;

import java.util.Random;

public class NonceUtil {
    private static final Random random = new Random();
    public static long generateNonce() {
        return random.nextLong();
    }
}
