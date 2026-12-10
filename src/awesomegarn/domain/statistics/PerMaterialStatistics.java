package awesomegarn.domain.statistics;

import awesomegarn.domain.Material;

/** Statistik over garntyper og nøgler for ét materiale i beholdningen. */
public class PerMaterialStatistics
{
    private final Material material;
    private final int yarnTypes;
    private final int skeins;
    private final double percent;

    /**
     * Opretter statistik for et materiale.
     *
     * @param material materialet, statistikken gælder for
     * @param yarnTypes antal garntyper af materialet
     * @param skeins samlet antal nøgler af materialet
     * @param percent materialets andel af alle garntyper, angivet fra 0 til 100
     */
    public PerMaterialStatistics(Material material, int yarnTypes, int skeins, double percent) {
      this.material = material;
      this.yarnTypes = yarnTypes;
      this.skeins = skeins;
      this.percent = percent;
    }

    public Material getMaterial() { return material; }
    public int getYarnTypes() { return yarnTypes; }
    public int getSkeins() { return skeins; }
    /**
     * Henter materialets procentvise andel af beholdningens garntyper.
     *
     * @return andel af alle garntyper, fra 0 til 100
     */
    public double getPercent() { return percent; }
}
