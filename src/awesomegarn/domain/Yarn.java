package awesomegarn.domain;

import java.io.Serializable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Én registreret garnpost. Tænkt som UFORANDERLIG: en redigering opretter et nyt Yarn,
 * som erstatter det gamle via DataManager.updateYarn (ingen setters).
 * Implementerer Serializable, så beholdningen kan gemmes i en .bin-fil.
 */
public class Yarn implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Pattern FIBER_COMPONENT = Pattern.compile("([0-9]+)\\s*%\\s*([^,%]+)");

    private int id;

    // Obligatoriske felter
    private final YarnColor color;
    private final Material material;
    private final double weight;
    private final int numberOfSkeins;

    // Valgfrie felter. null = ikke udfyldt
    private final String fiberComposition;
    private final String manufacturer;
    private final String dyeLotNumber;         // String, så "007" ikke mister nuller
    private final Double recommendedNeedleThickness;
    private final WashingInstruction washingInstruction;

    public Yarn(YarnColor color, Material material, double weight, int numberOfSkeins,
        String fiberComposition, String manufacturer, String dyeLotNumber,
        Double recommendedNeedleThickness, WashingInstruction washingInstruction) {
        this.color = color;
        this.material = material;
        this.weight = weight;
        this.numberOfSkeins = numberOfSkeins;
        this.fiberComposition = fiberComposition;
        this.manufacturer = manufacturer;
        this.dyeLotNumber = dyeLotNumber;
        this.recommendedNeedleThickness = recommendedNeedleThickness;
        this.washingInstruction = washingInstruction;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public YarnColor getColor() { return color; }
    public Material getMaterial() { return material; }
    public double getWeight() { return weight; }
    public int getNumberOfSkeins() { return numberOfSkeins; }
    public String getFiberComposition() { return fiberComposition; }
    public String getManufacturer() { return manufacturer; }
    public String getDyeLotNumber() { return dyeLotNumber; }
    public Double getRecommendedNeedleThickness() { return recommendedNeedleThickness; }
    public WashingInstruction getWashingInstruction() { return washingInstruction; }

    /**
     * Kontrollerer en valgfri fibersammensætning med kommaseparerede heltalsprocenter,
     * fx "70% uld, 30% bomuld". Fibernavnene er fritekst.
     */
    public static boolean isValidFiberComposition(String composition) {
        if (composition == null || composition.isBlank()) return true;

        int total = 0;
        String[] components = composition.split(",", -1);
        for (String component : components) {
            Matcher matcher = FIBER_COMPONENT.matcher(component.trim());
            if (!matcher.matches() || matcher.group(2).isBlank()) return false;

            int percentage;
            try {
                percentage = Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                return false;
            }
            if (percentage <= 0 || percentage > 100) return false;
            total += percentage;
            if (total > 100) return false;
        }
        return true;
    }
}
