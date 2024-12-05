package com.coralpay.octoplus.util;


import org.mindrot.jbcrypt.BCrypt;

public class PasswordEncryptor {
    public static String encryptPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public static boolean checkPassword(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }


}