package awesomegarn.domain;

import java.io.Serializable;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Én registreret garnpost. Garnets oplysninger er uforanderlige efter oprettelsen; en redigering
 * opretter derfor et nyt {@code Yarn}, som erstatter det gamle via {@code DataManager.updateYarn}.
 * ID tildeles særskilt én gang. Implementerer {@link Serializable}, så beholdningen kan gemmes
 * i en .bin-fil.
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

    /**
     * Opretter en garnpost og validerer dens obligatoriske og valgfrie oplysninger.
     *
     * @param color garnets farve
     * @param material garnets primære materiale
     * @param weight garnets samlede vægt i gram
     * @param numberOfSkeins antal nøgler
     * @param fiberComposition fibersammensætning, eller {@code null}, hvis den ikke er angivet
     * @param manufacturer producent, eller {@code null}, hvis den ikke er angivet
     * @param dyeLotNumber farvepartiets nummer, eller {@code null}, hvis det ikke er angivet
     * @param recommendedNeedleThickness anbefalet pindetykkelse, eller {@code null}, hvis den ikke er angivet
     * @param washingInstruction vaskeanvisning, eller {@code null}, hvis den ikke er angivet
     * @throws NullPointerException hvis farve eller primært materiale mangler
     * @throws YarnValidationException hvis vægt, nøgleantal, fibersammensætning eller pindetykkelse er ugyldig
     */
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

    /**
     * Tildeler garnets ID én gang.
     *
     * @param id et positivt, unikt ID
     * @throws IllegalStateException hvis garnet allerede har fået et ID
     * @throws IllegalArgumentException hvis ID'et ikke er større end nul
     */
    public void setId(int id) {
        if (this.id != 0) {
            throw new IllegalStateException("Garnet har allerede et ID.");
        }

        if (id <= 0) {
            throw new IllegalArgumentException("ID skal være større end 0.");
        }

        this.id = id;
    }

    /** Sikrer, at garnets vægt er større end nul. */
    private static void validateWeight(double weight) {
        if (weight <= 0)
        {
            throw new YarnValidationException(YarnValidationException.Field.WEIGHT,
                "Indtast en vægt større end 0 gram, fx 250 eller 125,5."
            );
        }
    }

    /** Sikrer, at garnet indeholder mindst én nøgle. */
    private static void validateNumberOfSkeins(int numberOfSkeins)
    {
        if (numberOfSkeins < 1) {
            throw new YarnValidationException(YarnValidationException.Field.SKEINS,
                "Indtast et helt antal nøgler på mindst 1."
            );
        }
    }

    /** Sikrer, at en angivet pindetykkelse er større end nul. */
    private static void validateNeedleThickness(Double needleThickness)
    {
        if (needleThickness != null && needleThickness <= 0) {
            throw new YarnValidationException(YarnValidationException.Field.NEEDLE,
                "Pindetykkelsen skal være et tal større end 0."
            );
        }
    }

    /**
     * Validerer kommaseparerede fiberdele med hele procenter, som hver er over nul,
     * og hvis samlede procentandel ikke overstiger 100.
     */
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
