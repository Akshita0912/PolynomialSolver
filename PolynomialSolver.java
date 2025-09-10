import org.json.JSONObject;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

public class PolynomialSolver {

    public static BigInteger[] parseRootsBigInteger(JSONObject obj, int kMinus1) {
        List<BigInteger> roots = new ArrayList<>();
        int idx = 1;
        while (roots.size() < kMinus1) {
            String key = String.valueOf(idx);
            if (obj.has(key)) {
                JSONObject rootNode = obj.getJSONObject(key);
                int base = Integer.parseInt(rootNode.getString("base"));
                String value = rootNode.getString("value");
                BigInteger root = new BigInteger(value, base);
                roots.add(root);
            }
            idx++;
        }
        return roots.toArray(new BigInteger[0]);
    }
    public static BigInteger[] coefficientsFromRootsBigInteger(BigInteger[] roots) {
        int n = roots.length;
        BigInteger[] coeffs = new BigInteger[n + 1];
        coeffs[0] = BigInteger.ONE; // Polynomial is monic
        for (int i = 1; i <= n; i++) {
            coeffs[i] = BigInteger.ZERO;
        }

        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j > 0; j--) {
                coeffs[j] = coeffs[j].subtract(roots[i].multiply(coeffs[j - 1]));
            }
        }
        return coeffs;
    }

    public static void solveFromFileBigInteger(String filePath) {
        try {
            String jsonString = new String(Files.readAllBytes(Paths.get(filePath)));
            JSONObject obj = new JSONObject(jsonString);
            JSONObject keys = obj.getJSONObject("keys");
            int k = keys.getInt("k");

            BigInteger[] roots = parseRootsBigInteger(obj, k - 1);

            System.out.println("Parsed roots:");
            for (BigInteger r : roots) System.out.print(r + " ");
            System.out.println();

            BigInteger[] coeffs = coefficientsFromRootsBigInteger(roots);

            System.out.println("Polynomial coefficients (highest degree first):");
            for (BigInteger c : coeffs) System.out.print(c + " ");
            System.out.println("\n");
        } catch (Exception e) {
            System.err.println("Error processing file " + filePath);
            e.printStackTrace();
        }
    }

 public static void main(String[] args) {
        System.out.println("=== Test case 1 ===");
        solveFromFileBigInteger("test1.json");

        System.out.println("=== Test case 2 ===");
        solveFromFileBigInteger("test2.json");
    }
}
