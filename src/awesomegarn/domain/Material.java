package awesomegarn.domain;

/**
 * Mulige primære materialer for garn. Hvert materiale har en dansk betegnelse og en farve,
 * som bruges i statistikdiagrammer.
 */
public enum Material {
    WOOL("Uld", "#57ADD5"),
    POLYESTER("Polyester", "#8FA179"),
    ACRYLIC("Akryl", "#F48C8A"),
    COTTON("Bomuld", "#BB94D0");

    private final String label;
    private final String chartColor;

    Material(String label, String chartColor) {
        this.label = label;
        this.chartColor = chartColor;
    }

    public String getLabel() { return label; }
    public String getChartColor() { return chartColor; }

    /** @return materialets danske betegnelse */
    @Override
    public String toString() { return label; }
}
