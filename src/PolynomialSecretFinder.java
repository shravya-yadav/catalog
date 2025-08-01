package src;
import javax.json.*;
import java.io.*;
import java.math.BigInteger;
import java.util.*;

class Root {
    int x;
    BigInteger y;
    Root(int x, BigInteger y) {
        this.x = x;
        this.y = y;
    }
}

public class PolynomialSecretFinder {

    public static void main(String[] args) {
        try (InputStream fis = new FileInputStream("input.json");
             JsonReader reader = Json.createReader(fis)) {

            JsonObject root = reader.readObject();

            JsonObject keys = root.getJsonObject("keys");
            int n = keys.getInt("n");
            int k = keys.getInt("k");

            List<Root> roots = new ArrayList<>();
            for (String key : root.keySet()) {
                if (key.equals("keys")) continue;

                JsonObject node = root.getJsonObject(key);
                int x = Integer.parseInt(key);
                int base = Integer.parseInt(node.getString("base"));
                String value = node.getString("value");

                BigInteger y = new BigInteger(value, base);
                roots.add(new Root(x, y));
                System.out.println("Decoded: x = " + x + ", y = " + y);
            }

            roots.sort(Comparator.comparingInt(r -> r.x));

            // Find secret using all combinations of size k
            Set<BigInteger> secrets = new HashSet<>();
            generateCombinations(roots, k, 0, new ArrayList<>(), secrets);

            if (secrets.size() == 1) {
                BigInteger secret = secrets.iterator().next();
                System.out.println("\nSecret (c) = " + secret);

                // write result to output.json
                try (FileWriter fw = new FileWriter("output.json")) {
                    fw.write("{\"secret\": \"" + secret + "\"}");
                }
            } else {
                System.out.println("Multiple possible secrets found: " + secrets);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Recursive combination generator
    private static void generateCombinations(List<Root> roots, int k, int start,
                                             List<Root> current, Set<BigInteger> secrets) {
        if (current.size() == k) {
            BigInteger secret = lagrangeAtZero(current);
            secrets.add(secret);
            return;
        }
        for (int i = start; i < roots.size(); i++) {
            current.add(roots.get(i));
            generateCombinations(roots, k, i + 1, current, secrets);
            current.remove(current.size() - 1);
        }
    }

    private static BigInteger lagrangeAtZero(List<Root> roots) {
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < roots.size(); i++) {
            BigInteger numerator = roots.get(i).y;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < roots.size(); j++) {
                if (i != j) {
                    numerator = numerator.multiply(BigInteger.valueOf(-roots.get(j).x));
                    denominator = denominator.multiply(BigInteger.valueOf(roots.get(i).x - roots.get(j).x));
                }
            }

            result = result.add(numerator.divide(denominator));
        }
        return result;
    }
}
