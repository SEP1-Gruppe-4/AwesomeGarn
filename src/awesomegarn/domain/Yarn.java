package awesomegarn.domain;

import java.io.Serializable;
import java.util.Objects;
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

    public Yarn(YarnColor color,
        Material material,
        double weight,
        int numberOfSkeins,
        String fiberComposition,
        String manufacturer,
        String dyeLotNumber,
        Double recommendedNeedleThickness,
        WashingInstruction washingInstruction)
    {
        this.color = Objects.requireNonNull(color, "Vælg en farve.");
        this.material = Objects.requireNonNull(material, "Vælg et primært materiale.");

        validateWeight(weight);
        validateNumberOfSkeins(numberOfSkeins);
        validateFiberComposition(fiberComposition);
        validateNeedleThickness(recommendedNeedleThickness);

        this.weight = weight;
        this.numberOfSkeins = numberOfSkeins;
        this.fiberComposition = fiberComposition;
        this.manufacturer = manufacturer;
        this.dyeLotNumber = dyeLotNumber;
        this.recommendedNeedleThickness = recommendedNeedleThickness;
        this.washingInstruction = washingInstruction;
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

    public int getId() {return id; }

    public void setId(int id) {
        if (this.id != 0) {
            throw new IllegalStateException("Garnet har allerede et ID.");
        }

        if (id <= 0) {
            throw new IllegalArgumentException("ID skal være større end 0.");
        }

        this.id = id;
    }

    private static void validateWeight(double weight) {
        if (weight <= 0)
        {
            throw new YarnValidationException(YarnValidationException.Field.WEIGHT,
                "Indtast en vægt større end 0 gram, fx 250 eller 125,5."
            );
        }
    }

    private static void validateNumberOfSkeins(int numberOfSkeins)
    {
        if (numberOfSkeins < 1) {
            throw new YarnValidationException(YarnValidationException.Field.SKEINS,
                "Indtast et helt antal nøgler på mindst 1."
            );
        }
    }

    private static void validateNeedleThickness(Double needleThickness)
    {
        if (needleThickness != null && needleThickness <= 0) {
            throw new YarnValidationException(YarnValidationException.Field.NEEDLE,
                "Pindetykkelsen skal være et tal større end 0."
            );
        }
    }

    private static void validateFiberComposition(String composition) {
        if (composition == null || composition.isBlank()) return;

        String errorMessage =
            "Indtast fibersammensætningen som fx \"70% uld, 30% bomuld\". "
                + "Procenterne skal være hele tal over 0 og må højst være 100 tilsammen.";

        int total = 0;
        String[] components = composition.split(",", -1);

        for (String component : components) {
            Matcher matcher = FIBER_COMPONENT.matcher(component.trim());
            if (!matcher.matches() || matcher.group(2).isBlank())
            {
                throw new YarnValidationException(YarnValidationException.Field.FIBER_COMPOSITION,
                    errorMessage
                );
            }

            int percentage;
            try
            {
                percentage = Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                throw new YarnValidationException(YarnValidationException.Field.FIBER_COMPOSITION,
                    errorMessage
                );
            }

            if (percentage <= 0 || percentage > 100)
            {
                throw new YarnValidationException(YarnValidationException.Field.FIBER_COMPOSITION,
                    errorMessage
                );
            }

            total += percentage;
            if (total > 100)
            {
                throw new YarnValidationException(
                    YarnValidationException.Field.FIBER_COMPOSITION,
                    errorMessage
                );
            }
        }
    }
}
