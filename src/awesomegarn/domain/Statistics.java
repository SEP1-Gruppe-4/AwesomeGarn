package awesomegarn.domain;

import java.util.List;

/**
 * Udregnede tal til statistik-visningen (FK-12). Rene data: selve beregningen ligger i
 * presentation.core.StatisticsCalculator. En "garntype" = én Yarn-post. "Primær fiber" = primært materiale.
 */
public class Statistics {

    /** Tal for ét materiale. */
    public static class MaterialStat {
        private final Material material;
        private final int yarnTypes;
        private final int skeins;
        private final double percent;

        public MaterialStat(Material material, int yarnTypes, int skeins, double percent) {
            this.material = material;
            this.yarnTypes = yarnTypes;
            this.skeins = skeins;
            this.percent = percent;
        }

        public Material getMaterial() { return material; }
        public int getYarnTypes() { return yarnTypes; }
        public int getSkeins() { return skeins; }
        /** Andel af alle garntyper, 0-100. */
        public double getPercent() { return percent; }
    }

    private final int totalYarnTypes;
    private final int totalSkeins;
    private final double totalWeight;
    private final List<MaterialStat> materialStats;

    public Statistics(int totalYarnTypes, int totalSkeins, double totalWeight, List<MaterialStat> materialStats) {
        this.totalYarnTypes = totalYarnTypes;
        this.totalSkeins = totalSkeins;
        this.totalWeight = totalWeight;
        this.materialStats = List.copyOf(materialStats);
    }

    public int getTotalYarnTypes() { return totalYarnTypes; }
    public int getTotalSkeins() { return totalSkeins; }
    public double getTotalWeight() { return totalWeight; }

    /** Sorteret med flest garntyper først. */
    public List<MaterialStat> getMaterialStats() { return materialStats; }

    /** Materialet med flest garntyper, eller null hvis beholdningen er tom. */
    public MaterialStat getMostCommon() {
        return materialStats.isEmpty() ? null : materialStats.get(0);
    }
}
