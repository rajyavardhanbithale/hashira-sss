import java.io.*;
import java.util.*;
import java.util.regex.*;

public class Main {


    private static long decode(String value, int base) {
        return Long.parseLong(value, base);
    }

    private static double lagrangeInterpolation(List<long[]> shares, int k) {
        double secret = 0.0;
        for (int i = 0; i < k; i++) {
            double xi = shares.get(i)[0];
            double yi = shares.get(i)[1];

            double term = yi;
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    double xj = shares.get(j)[0];
                    term *= (0 - xj) / (xi - xj);
                }
            }
            secret += term;
        }
        return secret;
    }

    public static void main(String[] args) throws Exception {

        String filePath = "input.json"; 
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
        }
        String jsonString = sb.toString().replaceAll("\\s+", "");


        int n = extractIntValue(jsonString, "\"n\":(\\d+)");
        int k = extractIntValue(jsonString, "\"k\":(\\d+)");


        List<long[]> shares = new ArrayList<>();
        Pattern sharePattern = Pattern.compile("\"(\\d+)\":\\{\"base\":\"(\\d+)\",\"value\":\"([^\"]+)\"\\}");
        Matcher matcher = sharePattern.matcher(jsonString);

        while (matcher.find()) {
            int x = Integer.parseInt(matcher.group(1));
            int base = Integer.parseInt(matcher.group(2));
            String value = matcher.group(3);
            long y = decode(value, base);
            shares.add(new long[]{x, y});
        }


        shares.sort(Comparator.comparingLong(a -> a[0]));


        double secret = lagrangeInterpolation(shares, k);

        System.out.println("n = " + n);
        System.out.println("k = " + k);
        System.out.print("Decoded Shares (x,y): ");
        for (long[] s : shares) {
            System.out.print("(" + s[0] + "," + s[1] + ") ");
        }
        System.out.println();
        System.out.println("Secret (f(0)) = " + Math.round(secret));
    }

    private static int extractIntValue(String json, String pattern) {
        Pattern p = Pattern.compile(pattern);
        Matcher m = p.matcher(json);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        return 0;
    }
}
