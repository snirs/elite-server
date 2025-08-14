package com.spear.avipoker.service.util;


import com.spear.avipoker.domain.enumeration.Card;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

public class HashUtil {

    public static String getSHAHash(String input){
        try {
            // Static getInstance method is called with hashing SHA
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            // digest() method called
            // to calculate message digest of an input
            // and return array of byte
            byte[] messageDigest = md.digest(input.getBytes());

            // Convert byte array into signum representation
            BigInteger no = new BigInteger(1, messageDigest);

            // Convert message digest into hex value
            String hashtext = no.toString(16);

            while (hashtext.length() < 32) {
                hashtext = "0" + hashtext;
            }

            return hashtext;
        }
        catch (Exception ex){
            System.out.println("Hash exception: " + ex);
            return null;
        }
    }

    public static final String HMAC_SHA256 = "HmacSHA256";

    public static byte[] generateHMAC_SHA256(final String key, final String data) throws NoSuchAlgorithmException, InvalidKeyException {
        if (key == null || data == null) throw new NullPointerException();
        final Mac hMacSHA256 = Mac.getInstance(HMAC_SHA256);
        byte[] hmacKeyBytes = key.getBytes(StandardCharsets.UTF_8);
        final SecretKeySpec secretKey = new SecretKeySpec(hmacKeyBytes, HMAC_SHA256);
        hMacSHA256.init(secretKey);
        byte[] dataBytes = data.getBytes(StandardCharsets.UTF_8);
        byte[] res = hMacSHA256.doFinal(dataBytes);

       // byte[] res = hMacSHA256.doFinal(dataBytes);

        //return Base64.encodeBase64String(res);

       // String s = Base64.encodeBase64String(res);

        return res;
    }

    //pomocna funkcija koja pretvara bajtove u unsigned int izmedju 0 i 255. Java nema unsigned tip pa originalno vraca izmedju -128 i 127
    private static int[] bytes_to_0_255(byte[] bytes){
        int[] integers = new int[bytes.length];

        for (int i=0; i < bytes.length; i++) {
            integers[i] = unsignedByteToInt(bytes[i]);
        }

        return integers;
    }


    private static int unsignedByteToInt(byte b) {
        return (int) b & 0xFF;
    }

    public static int[] bytes_to_numbers(int max, byte[] bytes ) {
        int[] numbers = new int[bytes.length/4];

        int[] unsigned = bytes_to_0_255(bytes);
        for (int i = 0; i < (bytes.length/4); i++){
            float a = unsigned[i*4 + 0]/(256f);
            float b = unsigned[i*4 + 1]/(65536f);
            float c = unsigned[i*4 + 2]/(16777216f);
            float d = unsigned[i*4 + 3]/(4294967296f);

            numbers[i] = (int) Math.floor ((a+b+c+d) * (max+1));
        }

        return numbers;
    }

//    public static int[] get_HMAC_SHA256_numbers_0_51(final String serverSeed, final String message) throws InvalidKeyException, NoSuchAlgorithmException {
//        byte[] bytes = HashUtil.generateHMAC_SHA256(serverSeed, message);
//        int[] numbers = HashUtil.bytes_to_numbers(51, bytes);
//        return numbers;
//    }

    public static int[] get_HMAC_SHA256_numbers(int maxNumber, final String serverSeed, final String message) throws InvalidKeyException, NoSuchAlgorithmException {
        byte[] bytes = HashUtil.generateHMAC_SHA256(serverSeed, message);
        int[] numbers = HashUtil.bytes_to_numbers(maxNumber, bytes);
        return numbers;
    }

    public static Card[] get_HMAC_SHA256_cards(final String serverSeed, final String message) throws InvalidKeyException, NoSuchAlgorithmException {

        int[] numbers = get_HMAC_SHA256_numbers(51, serverSeed,message);
        Card[] cards = new Card[numbers.length];
        for (int i=0; i < numbers.length; i++) {
            cards[i] = Card.getById(numbers[i]);
        }
        return cards;
    }

    private static final char[] HEX_ARRAY = "0123456789ABCDEF".toCharArray();
    public static String bytesToHex(byte[] bytes) {
        char[] hexChars = new char[bytes.length * 2];
        for (int j = 0; j < bytes.length; j++) {
            int v = bytes[j] & 0xFF;
            hexChars[j * 2] = HEX_ARRAY[v >>> 4];
            hexChars[j * 2 + 1] = HEX_ARRAY[v & 0x0F];
        }
        return new String(hexChars);
    }

    /* This is used to verify web request. The same procedure is performed in javascript on http request  */
    public static String getHmac_int255_Base64(String data, String key) throws InvalidKeyException, NoSuchAlgorithmException {

        byte[] hmacBytes = HashUtil.generateHMAC_SHA256(key,data);
        //String hex = HashUtil.bytesToHex(hmacBytes);
        int[] hmacNumbers = HashUtil.bytes_to_numbers(255, hmacBytes);
        String jsonString = Arrays.toString(hmacNumbers).replace(" ","");
        String hmacBase64 =  java.util.Base64.getEncoder().encodeToString (jsonString.getBytes());
        return hmacBase64;

    }




}
