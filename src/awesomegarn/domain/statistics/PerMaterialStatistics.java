package awesomegarn.domain.statistics;

import awesomegarn.domain.Material;

public class PerMaterialStatistics
{
    private final Material material;
    private final int yarnTypes;
    private final int skeins;
    private final double percent;

    public PerMaterialStatistics(Material material, int yarnTypes, int skeins, double percent) {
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
