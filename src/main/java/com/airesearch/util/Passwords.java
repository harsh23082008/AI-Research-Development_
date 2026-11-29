package com.airesearch.util;

import org.mindrot.jbcrypt.BCrypt;

public final class Passwords {
    private Passwords() { }
    public static String hash(String value) { return BCrypt.hashpw(value, BCrypt.gensalt(12)); }
    public static boolean verify(String value, String hash) {
        try { return hash != null && BCrypt.checkpw(value, hash); }
        catch (IllegalArgumentException ex) { return false; }
    }
}
