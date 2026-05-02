package com.ciphercesar.cipher;

public final class CaesarCipher {

    private static final int ALPHABET_SIZE = 26;

    private CaesarCipher() {
    }

    public static String encrypt(String text, int shift) {
        int normalizedShift = ((shift % ALPHABET_SIZE) + ALPHABET_SIZE) % ALPHABET_SIZE;
        return process(text, normalizedShift);
    }

    public static String decrypt(String text, int shift) {
        int normalizedShift = ((shift % ALPHABET_SIZE) + ALPHABET_SIZE) % ALPHABET_SIZE;
        return process(text, ALPHABET_SIZE - normalizedShift);
    }

    private static String process(String text, int shift) {
        if (text == null || text.isEmpty()) {
            return "";
        }

        StringBuilder result = new StringBuilder(text.length());

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            result.append(shiftChar(c, shift));
        }

        return result.toString();
    }

    private static char shiftChar(char c, int shift) {
        if (c >= 'A' && c <= 'Z') {
            return (char) ('A' + (c - 'A' + shift) % ALPHABET_SIZE);
        }
        if (c >= 'a' && c <= 'z') {
            return (char) ('a' + (c - 'a' + shift) % ALPHABET_SIZE);
        }
        if (c >= '0' && c <= '9') {
            return (char) ('0' + (c - '0' + shift) % 10);
        }
        return c;
    }
}
