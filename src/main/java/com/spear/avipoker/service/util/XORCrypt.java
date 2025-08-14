package com.spear.avipoker.service.util;

public class XORCrypt {

    public static String encrypt(String str, String key) {
        char[] output = new char[str.length()];
        for(int i = 0; i < str.length(); i++) {

            int o = (Integer.valueOf(str.charAt(i)) ^ Integer.valueOf(key.charAt(i % (key.length() - 1)))) + '0';  //'0' is 48 in integer value
            output[i] = (char)o;
        }
        return new String(output);
    }

    public static String decrypt(String input, String key) {
        String output = "";
        for(int i = 0; i < input.length(); i++) {
            int temp = Integer.valueOf(input.charAt(i));

            int resultInt = (temp - 48) ^ (int) key.charAt(i % (key.length() - 1));
            char resultChar = (char) resultInt;
            output += (char) ((temp - 48) ^ (int) key.charAt(i % (key.length() - 1)));
          //  System.out.println("i: " + i + ", value: " + temp  + ", resultInt: " + resultInt + ", resultChar: " + resultChar );
        }
        return output;
    }

}
