<b> ANALÝZA SEKTORŮ  </b>                                

Sektor  0: délka=7, rozsah [0..6] <br>
Sektor  1: délka=6, rozsah [7..12] <br>
Sektor  2: délka=5, rozsah [13..17] <br>
Sektor  3: délka=4, rozsah [18..21] <br>
Sektor  4: délka=7, rozsah [22..28] <br>
Sektor  5: délka=6, rozsah [29..34] <br>
... <br>
Sektor 25: délka=6, rozsah [139..144] <br>

CÍLOVÁ POZICE: Sektor 25, pozice 4 v sektoru = hvězdný systém 143 <br>


<b> VIZUALIZACE GRAFU (prvních 15 pozic jako ukázka)  </b>

 GRAF MOŽNÝCH SKOKŮ <br>
Formát: Pozice (Sektor:PoziceVSektoru) -> [možné skoky] <br>
Typy skoků: +1=standard, +2=násobek3, +3=composite, drift, hyperspace <br>

  0 (S0:P0): [1+1, 2+2(×3), 7+hyper] <br>
  1 (S0:P1): [2+1, 4+3(c), 7+hyper] <br>
  2 (S0:P2): [3+1] <br>
  3 (S0:P3): [4+1, 5+2(×3)] <br>
  4 (S0:P4): [5+1] <br>
  5 (S0:P5): [6+1, 8+3(c)] <br>
  6 (S0:P6): [7+1, 8+2(×3), 9+3(c), 9+3(c)] <br>
  7 (S1:P0): [8+1] <br>
  8 (S1:P1): [9+1] <br>
  9 (S1:P2): [10+1, 11+2(×3), 12+3(c)] <br>
 10 (S1:P3): [11+1, 13+3(c)] <br>
 11 (S1:P4): [12+1, 14+3(c)] <br>
 12 (S1:P5): [13+1, 14+2(×3), 15+3(c)] <br>
 13 (S2:P0): [14+1] <br>
 14 (S2:P1): [15+1] <br>
 15 (S2:P2): [] <br>

<b> VÝPOČET POČTU CEST </b>                                  

a) ZÁKLADNÍ ŘEŠENÍ (top-down DP s memoizací): <br>
   Počet různých cest: 17982253517424276458188800000 <br>
   Čas výpočtu: 1,497 ms <br>

b) OPTIMALIZOVANÉ ŘEŠENÍ (bottom-up DP): <br>
   Počet různých cest: 17982253517424276458188800000 <br>
   Čas výpočtu: 0,901 ms <br>
   Zrychlení: 1,66x <br>

 <b> ANALÝZA SLOŽITOSTI </b>                                  

Časová složitost optimalizovaného řešení: <br>
• O(N × k), kde: <br>
  - N = cílová pozice = 143 <br>
  - k = průměrný počet skoků z pozice ≈ 2-4 <br>
• V praxi: O(N) = lineární vzhledem k cílové pozici <br>

Prostorová složitost: <br>
• O(N) pro pole dp <br>
• O(S) pro informace o sektorech, S << N <br>
• Celkem: O(N) <br>

Výhody bottom-up přístupu: <br>
✓ Eliminace rekurzivních volání (žádný call stack overhead) <br>
✓ Lepší cache lokalita (sekvenční přístup do paměti) <br>
✓ Jednodušší implementace bez rizika stack overflow <br>
✓ Konstantní paměťový overhead <br>
