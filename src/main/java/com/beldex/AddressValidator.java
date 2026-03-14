package com.beldex;

import org.fisco.bcos.sdk.crypto.hash.Keccak256;
import java.nio.charset.StandardCharsets;
import java.math.BigInteger;
import java.util.*;

public class AddressValidator {

    private static final String NET_MAIN = "main";
    private static final String NET_DEV = "dev";
    private static final String NET_TEST = "test";

    private static final String[] NETS = { NET_MAIN, NET_TEST, NET_DEV };

    private static final byte[] MASTERADDR_NETBYTES = { (byte)0xd1, 53, 24 };
    private static final byte[] SUBADDR_NETBYTES    = { 42, 63, 36 };
    private static final byte[] INTADDR_NETBYTES    = { 19, 54, 25 };

    private static final String alphabet = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz";
    private static final Map<Character, Integer> alphabetMap = new HashMap<>();

    static {
        for (int i = 0; i < alphabet.length(); i++) {
            alphabetMap.put(alphabet.charAt(i), i);
        }
    }

    private static final int[] ENCODED_BLOCK_SIZES = {0, 2, 3, 5, 6, 7, 9, 10, 11};
    private static final int FULL_BLOCK_SIZE = 8;
    private static final int FULL_ENCODED_BLOCK_SIZE = 11;

    // ------------------- HASH FUNCTION -------------------------
    public static byte[] cnFastHash(byte[] data) {
        Keccak256 keccak = new Keccak256();
        return keccak.hash(data);
    }

    // ------------------- BASE58 DECODE ------------------
    public static byte[] decodeBlock(byte[] data, int size) {
        BigInteger num = BigInteger.ZERO;

        for (int i = 0; i < data.length; i++) {
            final Integer val = alphabetMap.get((char)data[i]);

            if (val == null) {
                throw new IllegalArgumentException("Invalid Base58 char: " + (char) data[i]);
            }
            num = num.multiply(BigInteger.valueOf(58)).add(BigInteger.valueOf(val));
        }

        final byte[] res = new byte[size];
        for (int i = size - 1; i >= 0; i--) {
            res[i] = num.mod(BigInteger.valueOf(256)).byteValue();
            num = num.divide(BigInteger.valueOf(256));
        }
        return res;
    }

    // ------------------- BASE58 ENCODE ------------------
    public static byte[] cnBase58Decode(String input) {
        List<Byte> output = new ArrayList<>();

        for (int i = 0; i < input.length(); i++) {
            final int remain = input.length() - i;

            if (remain >= FULL_ENCODED_BLOCK_SIZE) {
                final String block = input.substring(i, i + FULL_ENCODED_BLOCK_SIZE);
                byte[] decodedBlock = decodeBlock(block.getBytes(), FULL_BLOCK_SIZE);
                for (byte b : decodedBlock) output.add(b);
                i += FULL_ENCODED_BLOCK_SIZE - 1;
            } else {
                int size = -1;
                for (int j = 0; j < ENCODED_BLOCK_SIZES.length; j++) {
                    if (ENCODED_BLOCK_SIZES[j] == remain) {
                        size = j;
                        break;
                    }
                }

                if (size <= 0) throw new RuntimeException("Invalid encoded block size");

                String block = input.substring(i, i + remain);
                byte[] decodedBlock = decodeBlock(block.getBytes(), size);

                for (byte b : decodedBlock) {
                    output.add(b);
                }

                break;
            }
        }
        // Concatenate all byte arrays
        byte[] result = new byte[output.size()];
        for (int i = 0; i < output.size(); i++) {
            result[i] = output.get(i);
        }
        return result;

    }

    // -------------------- ADDRESS VALIDATOR -----------------------
    public static Map<String, String> ValidateBeldexAddress(String address) {
        try {
            byte[] decoded = cnBase58Decode(address);

            byte[] body = Arrays.copyOfRange(decoded, 0, decoded.length - 4);
            byte[] checksum = Arrays.copyOfRange(decoded, decoded.length - 4, decoded.length);

            byte[] hash = cnFastHash(body);

            for (int i = 0; i < 4; i++) {
                if (checksum[i] != hash[i]) {
                    return Map.of("valid", "false", "reason", "Checksum mismatch");
                }
            }

            byte prefix = body[0];

            for (int i = 0; i < MASTERADDR_NETBYTES.length; i++) {
                if (prefix == MASTERADDR_NETBYTES[i]) {
                    return Map.of("valid", "true", "network", NETS[i], "type", "main");
                }
            }
            for (int i = 0; i < SUBADDR_NETBYTES.length; i++) {
                if (prefix == SUBADDR_NETBYTES[i]) {
                    return Map.of("valid", "true", "network", NETS[i], "type", "subaddress");
                }
            }
            for (int i = 0; i < INTADDR_NETBYTES.length; i++) {
                if (prefix == INTADDR_NETBYTES[i]) {
                    return Map.of("valid", "true", "network", NETS[i], "type", "integrated");
                }
            }
            return Map.of("valid", "false", "reason", "Unknown prefix");
        } catch (Exception e) {
            return Map.of("valid", "false", "reason", e.getMessage());
        }
    }

}