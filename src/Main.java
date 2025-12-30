//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
void main() {
    System.out.println("╔═══════════════════════════════════════════════════════╗");
    System.out.println("║   NAVIGAČNÍ SYSTÉM HVĚZDNÉ LODI - VÝPOČETNÍ MODUL   ║");
    System.out.println("╚═══════════════════════════════════════════════════════╝\n");

    // c) Demonstrace pro 25. sektor, 4. hvězdný systém
    int targetSector = 25;
    int targetPosInSector = 4;

    // Výpočet hranic sektorů
    List<Integer> sectorStarts = new ArrayList<>();
    List<Integer> sectorLengths = new ArrayList<>();
    int currentPos = 0;

    sectorStarts.add(0);
    for (int k = 0; k <= targetSector + 1; k++) {
        int len = StarshipNavigation.sectorLength(k);
        sectorLengths.add(len);
        currentPos += len;
        sectorStarts.add(currentPos);
    }

    // Cílová pozice
    int targetPosition = sectorStarts.get(targetSector) + targetPosInSector;

    System.out.println("┌─────────────────────────────────────────────────────┐");
    System.out.println("│ ANALÝZA SEKTORŮ                                     │");
    System.out.println("└─────────────────────────────────────────────────────┘");

    // Zobrazení prvních několika sektorů a cílového sektoru
    for (int k = 0; k <= Math.min(5, targetSector); k++) {
        System.out.printf("Sektor %2d: délka=%d, rozsah [%d..%d]%n",
                k, sectorLengths.get(k), sectorStarts.get(k),
                sectorStarts.get(k) + sectorLengths.get(k) - 1);
    }
    if (targetSector > 5) {
        System.out.println("...");
        System.out.printf("Sektor %2d: délka=%d, rozsah [%d..%d]%n",
                targetSector, sectorLengths.get(targetSector),
                sectorStarts.get(targetSector),
                sectorStarts.get(targetSector) + sectorLengths.get(targetSector) - 1);
    }

    System.out.printf("%nCÍLOVÁ POZICE: Sektor %d, pozice %d v sektoru = hvězdný systém %d%n%n",
            targetSector, targetPosInSector, targetPosition);

    // Vizualizace pro malý příklad (prvních 15 pozic)
    if (targetPosition > 15) {
        System.out.println("┌─────────────────────────────────────────────────────┐");
        System.out.println("│ VIZUALIZACE GRAFU (prvních 15 pozic jako ukázka)   │");
        System.out.println("└─────────────────────────────────────────────────────┘");
        StarshipNavigation.visualizeGraph(15, sectorStarts, sectorLengths);
    } else {
        StarshipNavigation.visualizeGraph(targetPosition, sectorStarts, sectorLengths);
    }

    System.out.println("\n┌─────────────────────────────────────────────────────┐");
    System.out.println("│ VÝPOČET POČTU CEST                                  │");
    System.out.println("└─────────────────────────────────────────────────────┘");

    // a) Základní řešení
    long startBasic = System.nanoTime();
    BigInteger resultBasic = StarshipNavigation.countPathsBasic(targetPosition, sectorStarts, sectorLengths);
    long timeBasic = System.nanoTime() - startBasic;

    System.out.println("\na) ZÁKLADNÍ ŘEŠENÍ (top-down DP s memoizací):");
    System.out.println("   Počet různých cest: " + resultBasic);
    System.out.printf("   Čas výpočtu: %.3f ms%n", timeBasic / 1_000_000.0);

    // b) Optimalizované řešení
    long startOpt = System.nanoTime();
    BigInteger resultOpt = StarshipNavigation.countPathsOptimized(targetPosition, sectorStarts, sectorLengths);
    long timeOpt = System.nanoTime() - startOpt;

    System.out.println("\nb) OPTIMALIZOVANÉ ŘEŠENÍ (bottom-up DP):");
    System.out.println("   Počet různých cest: " + resultOpt);
    System.out.printf("   Čas výpočtu: %.3f ms%n", timeOpt / 1_000_000.0);
    System.out.printf("   Zrychlení: %.2fx%n", (double)timeBasic / timeOpt);

    System.out.println("\n┌─────────────────────────────────────────────────────┐");
    System.out.println("│ ANALÝZA SLOŽITOSTI                                  │");
    System.out.println("└─────────────────────────────────────────────────────┘");

    System.out.println("\nČasová složitost optimalizovaného řešení:");
    System.out.println("• O(N × k), kde:");
    System.out.println("  - N = cílová pozice = " + targetPosition);
    System.out.println("  - k = průměrný počet skoků z pozice ≈ 2-4");
    System.out.println("• V praxi: O(N) = lineární vzhledem k cílové pozici");

    System.out.println("\nProstorová složitost:");
    System.out.println("• O(N) pro pole dp");
    System.out.println("• O(S) pro informace o sektorech, S << N");
    System.out.println("• Celkem: O(N)");

    System.out.println("\nVýhody bottom-up přístupu:");
    System.out.println("✓ Eliminace rekurzivních volání (žádný call stack overhead)");
    System.out.println("✓ Lepší cache lokalita (sekvenční přístup do paměti)");
    System.out.println("✓ Jednodušší implementace bez rizika stack overflow");
    System.out.println("✓ Konstantní paměťový overhead");

    // Dodatečná analýza pro menší cíle
    if (targetPosition <= 20) {
        System.out.println("\n┌─────────────────────────────────────────────────────┐");
        System.out.println("│ DETAILNÍ ANALÝZA CEST                               │");
        System.out.println("└─────────────────────────────────────────────────────┘");

        BigInteger[] dp = new BigInteger[targetPosition + 1];
        Arrays.fill(dp, BigInteger.ZERO);
        dp[0] = BigInteger.ONE;

        for (int i = 0; i < targetPosition; i++) {
            if (dp[i].equals(BigInteger.ZERO)) continue;
            StarshipNavigation.SectorInfo info = StarshipNavigation.getSectorInfo(i, sectorStarts, sectorLengths);
            List<Integer> jumps = StarshipNavigation.getPossibleJumps(i, info, sectorStarts, targetPosition);
            for (int next : jumps) {
                dp[next] = dp[next].add(dp[i]);
            }
        }

        System.out.println("\nPočet cest do každé pozice:");
        for (int i = 0; i <= targetPosition; i++) {
            StarshipNavigation.SectorInfo info = StarshipNavigation.getSectorInfo(i, sectorStarts, sectorLengths);
            System.out.printf("  Pozice %2d (S%d:P%d): %s cest%n",
                    i, info.sectorIndex, info.positionInSector, dp[i]);
        }
    }

    System.out.println("\n" + "═".repeat(57));
    System.out.println("NAVIGAČNÍ VÝPOČET DOKONČEN");
    System.out.println("═".repeat(57));
}

