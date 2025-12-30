import java.util.*;
import java.math.BigInteger;

public class StarshipNavigation {

    // Struktura pro informace o sektoru
    static class SectorInfo {
        int sectorIndex;
        int positionInSector;
        int sectorStart;
        int sectorLength;

        SectorInfo(int idx, int pos, int start, int len) {
            this.sectorIndex = idx;
            this.positionInSector = pos;
            this.sectorStart = start;
            this.sectorLength = len;
        }

        @Override
        public String toString() {
            return String.format("S%d:P%d", sectorIndex, positionInSector);
        }
    }

    // Výpočet délky k-tého sektoru: D_k = 4 + ((3k + 7) mod 4)
    static int sectorLength(int k) {
        return 4 + ((3 * k + 7) % 4);
    }

    // Mapování hvězdného systému na sektor
    static SectorInfo getSectorInfo(int position, List<Integer> sectorStarts, List<Integer> sectorLengths) {
        for (int k = 0; k < sectorStarts.size() - 1; k++) {
            if (position >= sectorStarts.get(k) && position < sectorStarts.get(k + 1)) {
                int posInSector = position - sectorStarts.get(k);
                return new SectorInfo(k, posInSector, sectorStarts.get(k), sectorLengths.get(k));
            }
        }
        return null;
    }

    // Kontrola, zda je číslo prvočíslo
    static boolean isPrime(int n) {
        if (n <= 1) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;
        for (int i = 3; i * i <= n; i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }

    // Získání všech možných skoků z pozice i
    static List<Integer> getPossibleJumps(int i, SectorInfo info,
                                          List<Integer> sectorStarts, int maxPosition) {
        List<Integer> jumps = new ArrayList<>();

        // 1) Standardní skoky
        // +1 vždy povoleno
        if (i + 1 <= maxPosition) {
            jumps.add(i + 1);
        }

        // +2 pokud i je násobek 3
        if (i % 3 == 0 && i + 2 <= maxPosition) {
            jumps.add(i + 2);
        }

        // +3 pokud i není prvočíslo a i mod 4 != 0
        if (!isPrime(i) && i % 4 != 0 && i + 3 <= maxPosition) {
            jumps.add(i + 3);
        }

        // 2) Sektorový drift
        // Pokud jsme v posledních dvou pozicích sektoru
        int sectorEnd = info.sectorStart + info.sectorLength - 1;
        boolean inLastTwo = (i == sectorEnd || i == sectorEnd - 1);

        if (inLastTwo) {
            int drift = info.sectorLength / 2;
            if (drift > 0 && i + drift <= maxPosition) {
                jumps.add(i + drift);
            }
        }

        // 3) Hyperprostorový skok
        // Pokud jsme v první třetině sektoru
        int firstThird = info.sectorLength / 3;
        if (info.positionInSector < firstThird) {
            // Kontrola podmínky (i^2 + 17i + 13) mod 9 = 4
            long value = (long)i * i + 17L * i + 13;
            if (value % 9 == 4) {
                // Skok na začátek dalšího sektoru
                int nextSectorIdx = info.sectorIndex + 1;
                if (nextSectorIdx < sectorStarts.size() - 1) {
                    int nextSectorStart = sectorStarts.get(nextSectorIdx);
                    if (nextSectorStart <= maxPosition) {
                        jumps.add(nextSectorStart);
                    }
                }
            }
        }

        Collections.sort(jumps);
        return jumps;
    }

    // a) Základní řešení s memoizací (top-down DP)
    static BigInteger countPathsBasic(int target, List<Integer> sectorStarts,
                                      List<Integer> sectorLengths) {
        Map<Integer, BigInteger> memo = new HashMap<>();
        return countPathsRecursive(0, target, sectorStarts, sectorLengths, memo);
    }

    static BigInteger countPathsRecursive(int current, int target,
                                          List<Integer> sectorStarts,
                                          List<Integer> sectorLengths,
                                          Map<Integer, BigInteger> memo) {
        if (current == target) return BigInteger.ONE;
        if (current > target) return BigInteger.ZERO;

        if (memo.containsKey(current)) return memo.get(current);

        SectorInfo info = getSectorInfo(current, sectorStarts, sectorLengths);
        if (info == null) return BigInteger.ZERO;

        List<Integer> jumps = getPossibleJumps(current, info, sectorStarts, target);

        BigInteger total = BigInteger.ZERO;
        for (int next : jumps) {
            total = total.add(countPathsRecursive(next, target, sectorStarts, sectorLengths, memo));
        }

        memo.put(current, total);
        return total;
    }

    // b) Optimalizované řešení (bottom-up DP)
    static BigInteger countPathsOptimized(int target, List<Integer> sectorStarts,
                                          List<Integer> sectorLengths) {
        BigInteger[] dp = new BigInteger[target + 1];
        Arrays.fill(dp, BigInteger.ZERO);
        dp[0] = BigInteger.ONE;

        for (int i = 0; i < target; i++) {
            if (dp[i].equals(BigInteger.ZERO)) continue;

            SectorInfo info = getSectorInfo(i, sectorStarts, sectorLengths);
            if (info == null) continue;

            List<Integer> jumps = getPossibleJumps(i, info, sectorStarts, target);

            for (int next : jumps) {
                dp[next] = dp[next].add(dp[i]);
            }
        }

        return dp[target];
    }

    // Vizualizace grafu možností
    static void visualizeGraph(int maxPos, List<Integer> sectorStarts,
                               List<Integer> sectorLengths) {
        System.out.println("\n=== GRAF MOŽNÝCH SKOKŮ ===");
        System.out.println("Formát: Pozice (Sektor:PoziceVSektoru) -> [možné skoky]");
        System.out.println("Typy skoků: +1=standard, +2=násobek3, +3=composite, drift, hyperspace\n");

        for (int i = 0; i <= maxPos; i++) {
            SectorInfo info = getSectorInfo(i, sectorStarts, sectorLengths);
            if (info == null) continue;

            List<Integer> jumps = getPossibleJumps(i, info, sectorStarts, maxPos);

            // Anotace skoků
            List<String> annotations = new ArrayList<>();
            for (int j : jumps) {
                int diff = j - i;
                String label = "";
                if (diff == 1) label = "+1";
                else if (diff == 2) label = "+2(×3)";
                else if (diff == 3) label = "+3(c)";
                else if (diff == info.sectorLength / 2) label = "+drift";
                else label = "+hyper";
                annotations.add(j + label);
            }

            System.out.printf("%3d (%s): %s%n", i, info, annotations);
        }
    }}
