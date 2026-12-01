package awesomegarn.presentation.core;

import awesomegarn.domain.Material;
import awesomegarn.domain.Yarn;
import awesomegarn.domain.YarnColor;

/**
 * De fire filtre fra mockuppen (farve, materiale, producent, pind) plus søgetekst (FK-09, FK-10).
 * Alle aktive betingelser skal være opfyldt (AND). null = "Alle".
 */
public class YarnFilter {
    private YarnColor color;
    private Material material;
    private String manufacturer;
    private Double needleThickness;
    private String searchText = "";

    public YarnColor getColor() { return color; }
    public void setColor(YarnColor color) { this.color = color; }
    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public Double getNeedleThickness() { return needleThickness; }
    public void setNeedleThickness(Double needleThickness) { this.needleThickness = needleThickness; }
    public String getSearchText() { return searchText; }
    public void setSearchText(String searchText) { this.searchText = searchText == null ? "" : searchText; }

    /** Nulstiller de fire filtre. Søgeteksten røres IKKE. */
    public void reset() {
        color = null;
        material = null;
        manufacturer = null;
        needleThickness = null;
    }

    /** True, hvis mindst ét af de fire filtre er aktivt. */
    public boolean hasActiveFilters() {
        return color != null || material != null || manufacturer != null || needleThickness != null;
    }

    /** True, hvis et filter eller en søgning er aktiv (bruges til "Viser X af Y garn"). */
    public boolean isNarrowing() {
        return hasActiveFilters() || !searchText.isBlank();
    }

    /**
     * True, hvis garnet opfylder alle filtre og søgningen.
     * Søgning: ikke case-sensitiv, delstreng i alle tekstfelter (farve, materiale, vægt, nøgler,
     * fibersammensætning, producent, indfarvningsnr., pindetykkelse, vaskeanvisning).
     */
    public boolean matches(Yarn yarn) {
        if (yarn == null) return false;
        if (color != null && yarn.getColor() != color) return false;
        if (material != null && yarn.getMaterial() != material) return false;
        if (manufacturer != null && !manufacturer.equals(yarn.getManufacturer())) return false;
        if (needleThickness != null
                && (yarn.getRecommendedNeedleThickness() == null
                || !needleThickness.equals(yarn.getRecommendedNeedleThickness()))) return false;
        if (!searchText.isBlank()) {
            String needle = yarn.getRecommendedNeedleThickness() == null
                    ? "" : NumberText.plainExact(yarn.getRecommendedNeedleThickness());
            String[] values = {
                yarn.getColor() == null ? "" : yarn.getColor().getLabel(),
                yarn.getMaterial() == null ? "" : yarn.getMaterial().getLabel(),
                NumberText.plain(yarn.getWeight()),
                Integer.toString(yarn.getNumberOfSkeins()),
                yarn.getFiberComposition(),
                yarn.getManufacturer(),
                yarn.getDyeLotNumber(),
                needle,
                yarn.getWashingInstruction() == null ? "" : yarn.getWashingInstruction().getLabel()
            };
            String query = searchText.toLowerCase(java.util.Locale.forLanguageTag("da-DK"));
            for (String value : values) {
                if (value != null && value.toLowerCase(java.util.Locale.forLanguageTag("da-DK")).contains(query)) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
}
