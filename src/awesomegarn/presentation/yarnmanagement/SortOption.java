package awesomegarn.presentation.yarnmanagement;

import awesomegarn.domain.Yarn;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;

/**
 * Hvilket felt der sorteres på, og i hvilken retning (FK-06). field == null betyder ingen sortering
 * (så vises garn i indtastningsrækkefølge).
 * Navnene i SortField bruges som id på kolonneoverskrifterne i YarnOverview.fxml.
 */
public class SortOption {

    /** De kolonner, som garnoversigten kan sorteres efter. */
    public enum SortField {
        COLOR, WEIGHT, SKEINS, MATERIAL, MANUFACTURER, NEEDLE, WASHING, DYE_LOT, FIBER
    }

    /** Repræsenterer ingen aktiv sortering. */
    public static final SortOption NONE = new SortOption(null, true);

    private final SortField field;
    private final boolean ascending;

    /** Opretter en sorteringsindstilling; retningen ignoreres, når feltet er null. */
    public SortOption(SortField field, boolean ascending) {
        this.field = field;
        this.ascending = field == null ? true : ascending;
    }

    public SortField getField() { return field; }

    public boolean isAscending() { return ascending; }

    /**
     * Comparator for det valgte felt. Tekst sorteres alfabetisk (dansk, Collator), tal efter talværdi.
     * Tomme (null) værdier havner altid til sidst, uanset retning.
     */
    /** Bygger en comparator, der sorterer efter det valgte felt og holder tomme værdier sidst. */
    public Comparator<Yarn> comparator() {
        if (field == null) {
            return (first, second) -> 0;
        }

        Collator danish = Collator.getInstance(Locale.forLanguageTag("da-DK"));
        return (first, second) -> {
            boolean firstIsNull = isNullSortValue(first);
            boolean secondIsNull = isNullSortValue(second);
            if (firstIsNull && secondIsNull) return 0;
            if (firstIsNull) return 1;
            if (secondIsNull) return -1;

            int result = switch (field) {
                case COLOR -> danish.compare(first.getColor().getLabel(), second.getColor().getLabel());
                case WEIGHT -> Double.compare(first.getWeight(), second.getWeight());
                case SKEINS -> Integer.compare(first.getNumberOfSkeins(), second.getNumberOfSkeins());
                case MATERIAL -> danish.compare(first.getMaterial().getLabel(), second.getMaterial().getLabel());
                case MANUFACTURER -> danish.compare(first.getManufacturer().trim(), second.getManufacturer().trim());
                case NEEDLE -> Double.compare(first.getRecommendedNeedleThickness(),
                        second.getRecommendedNeedleThickness());
                case WASHING -> danish.compare(first.getWashingInstruction().getLabel(),
                        second.getWashingInstruction().getLabel());
                case DYE_LOT -> danish.compare(first.getDyeLotNumber().trim(), second.getDyeLotNumber().trim());
                case FIBER -> danish.compare(first.getFiberComposition().trim(), second.getFiberComposition().trim());
            };

            return ascending ? result : -result;
        };
    }

    /** Afgør, om garnet mangler en værdi for det valgte sorteringsfelt. */
    private boolean isNullSortValue(Yarn yarn) {
        return switch (field) {
            case COLOR -> yarn.getColor() == null;
            case MATERIAL -> yarn.getMaterial() == null;
            case MANUFACTURER -> yarn.getManufacturer() == null
                || yarn.getManufacturer().trim().isEmpty();
            case NEEDLE -> yarn.getRecommendedNeedleThickness() == null;
            case WASHING -> yarn.getWashingInstruction() == null;
            case DYE_LOT -> yarn.getDyeLotNumber() == null
                || yarn.getDyeLotNumber().trim().isEmpty();
            case FIBER -> yarn.getFiberComposition() == null
                || yarn.getFiberComposition().trim().isEmpty();
            case WEIGHT, SKEINS -> false;
        };
    }
}
