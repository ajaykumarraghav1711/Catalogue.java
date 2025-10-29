import com.google.gson.*;
import java.io.*;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

public class FindConstantTerm {
    static class Share {
        BigInteger x;
        BigInteger y;
        Share(BigInteger x, BigInteger y) { this.x = x; this.y = y; }
    }

    static class Fraction {
        final BigInteger num; // normalized, gcd(num, den)=1, den>0 unless num==0
        final BigInteger den;

        Fraction(BigInteger num, BigInteger den) {
            if (den.signum() == 0) throw new ArithmeticException("Zero denominator");
            if (num.signum() == 0) { this.num = BigInteger.ZERO; this.den = BigInteger.ONE; return; }
            if (den.signum() < 0) { num = num.negate(); den = den.negate(); }
            BigInteger g = num.gcd(den);
            this.num = g.equals(BigInteger.ONE) ? num : num.divide(g);
            this.den = g.equals(BigInteger.ONE) ? den : den.divide(g);
        }

        Fraction add(Fraction other) {
            BigInteger n = this.num.multiply(other.den).add(other.num.multiply(this.den));
            BigInteger d = this.den.multiply(other.den);
            return new Fraction(n, d);
        }

        Fraction multiply(Fraction other) {
            BigInteger n = this.num.multiply(other.num);
            BigInteger d = this.den.multiply(other.den);
            return new Fraction(n, d);
        }

        BigInteger toIntegerExact() {
            if (!num.mod(den).equals(BigInteger.ZERO))
                throw new ArithmeticException("Result not integral: " + num + "/" + den);
            return num.divide(den);
        }
    }

    public static void main(String[] args) throws Exception {
        String json;
        if (args.length > 0) {
            json = Files.readString(Paths.get(args[0]), StandardCharsets.UTF_8);
        } else {
            try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
                json = br.lines().collect(Collectors.joining("\n"));
            }
        }

        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonObject keys = root.getAsJsonObject("keys");
        int k = keys.get("k").getAsInt();

        List<Share> shares = new ArrayList<>();
        for (Map.Entry<String, JsonElement> e : root.entrySet()) {
            if (e.getKey().equals("keys")) continue;
            String xKey = e.getKey();
            JsonObject obj = e.getValue().getAsJsonObject();
            int base = Integer.parseInt(obj.get("base").getAsString().trim());
            String valueStr = obj.get("value").getAsString().trim();
            BigInteger x = new BigInteger(xKey);
            BigInteger y = new BigInteger(valueStr, base);
            shares.add(new Share(x, y));
        }

        // Sort by x and use the first k shares
        shares.sort(Comparator.comparing(s -> s.x));
        if (shares.size() < k) {
            throw new IllegalArgumentException("Not enough shares. Have " + shares.size() + ", need " + k);
        }
        List<Share> pts = shares.subList(0, k);

        BigInteger c = interpolateAtZero(pts);
        System.out.println(c.toString()); // Print constant term only
    }

    // f(0) = Σ y_i * Π_{j≠i} (-x_j)/(x_i - x_j)
    static BigInteger interpolateAtZero(List<Share> pts) {
        Fraction sum = new Fraction(BigInteger.ZERO, BigInteger.ONE);
        for (int i = 0; i < pts.size(); i++) {
            Share si = pts.get(i);
            Fraction term = new Fraction(si.y, BigInteger.ONE);
            for (int j = 0; j < pts.size(); j++) {
                if (i == j) continue;
                Share sj = pts.get(j);
                BigInteger num = sj.x.negate();                // -x_j
                BigInteger den = si.x.subtract(sj.x);          // x_i - x_j
                term = term.multiply(new Fraction(num, den));
            }
            sum = sum.add(term);
        }
        return sum.toIntegerExact();
    }
}
