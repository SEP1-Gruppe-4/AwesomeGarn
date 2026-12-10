package awesomegarn.domain.statistics;

import awesomegarn.domain.Material;
import awesomegarn.domain.Yarn;

import java.util.*;

/**
 * Samlet statistik for en garnbeholdning, herunder totaler og fordeling på materialer.
 * Materialestatistikken er sorteret efter flest garntyper først.
 */
public class InventoryStatistics
{
  private final int totalYarnTypes;
  private final int totalSkeins;
  private final double totalWeight;
  private final List<PerMaterialStatistics> materialStats;

  private InventoryStatistics(int totalYarnTypes, int totalSkeins, double totalWeight, List<PerMaterialStatistics> materialStats) {
    this.totalYarnTypes = totalYarnTypes;
    this.totalSkeins = totalSkeins;
    this.totalWeight = totalWeight;
    this.materialStats = List.copyOf(materialStats);
  }

  public int getTotalYarnTypes() { return totalYarnTypes; }
  public int getTotalSkeins() { return totalSkeins; }
  public double getTotalWeight() { return totalWeight; }

  /**
   * Henter den beregnede statistik for hvert materiale.
   *
   * @return statistik pr. materiale, sorteret med flest garntyper først
   */
  public List<PerMaterialStatistics> getMaterialStats() { return materialStats; }

  /**
   * Henter materialet, der forekommer i flest garntyper.
   *
   * @return materialet med flest garntyper, eller {@code null}, hvis beholdningen er tom
   */
  public PerMaterialStatistics getMostCommon() {
    return materialStats.isEmpty() ? null : materialStats.get(0);
  }

  /**
   * Beregner beholdningens totaler og en statistik pr. materiale. Null-liste behandles som tom,
   * og null-elementer ignoreres. Materialer uden garnposter udelades, og procenterne beregnes ud
   * fra det samlede antal garnposter. Resultaterne sorteres efter garntyper i faldende rækkefølge
   * og derefter efter materialets betegnelse.
   *
   * @param yarns garnposter, der skal indgå i beregningen
   * @return beregnet statistik for beholdningen
   */
  public static InventoryStatistics calculate(List<Yarn> yarns) {
    List<Yarn> data = yarns == null ? List.of() : yarns;
    int totalSkeins = 0;
    double totalWeight = 0;
    Map<Material, int[]> totals = new EnumMap<>(Material.class);
    int actualYarnTypes = 0;

    for (Yarn yarn : data) {
      if (yarn == null) continue;
      actualYarnTypes++;
      totalSkeins += yarn.getNumberOfSkeins();
      totalWeight += yarn.getWeight();

      Material material = yarn.getMaterial();
      if (material != null) {
        int[] counts = totals.computeIfAbsent(material, key -> new int[2]);
        counts[0]++;
        counts[1] += yarn.getNumberOfSkeins();
      }
    }

    List<PerMaterialStatistics> materialStats = new ArrayList<>();
    for (Map.Entry<Material, int[]> entry : totals.entrySet()) {
      int[] counts = entry.getValue();
      double percent = actualYarnTypes == 0
          ? 0
          : counts[0] * 100.0 / actualYarnTypes;
      materialStats.add(new PerMaterialStatistics(
          entry.getKey(), counts[0], counts[1], percent));
    }
    materialStats.sort(Comparator
        .comparingInt(PerMaterialStatistics::getYarnTypes).reversed()
        .thenComparing(stat -> stat.getMaterial().getLabel()));

    return new InventoryStatistics(actualYarnTypes, totalSkeins, totalWeight, materialStats);
  }
}
