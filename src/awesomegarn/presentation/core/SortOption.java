package awesomegarn.presentation.core;

import awesomegarn.domain.Yarn;

import java.util.Comparator;
import java.text.Collator;
import java.util.Locale;

/**
 * Hvilket felt der sorteres på, og i hvilken retning (FK-06). field == null betyder ingen sortering
 * (så vises garn i indtastningsrækkefølge).
 * Navnene i SortField bruges som id på kolonneoverskrifterne i YarnOverview.fxml.
 */
public class SortOption {

    public enum SortField {
        COLOR, WEIGHT, SKEINS, MATERIAL, MANUFACTURER, NEEDLE, WASHING, DYE_LOT, FIBER
    }

    public static final SortOption NONE = new SortOption(null, true);

    public SortOption(SortField field, boolean ascending) {
        this.field = field;
        this.ascending = ascending;
    }
    private final SortField field;
    private final boolean ascending;

    public SortField getField() { return field; }

    public boolean isAscending() { return ascending; }

    /**
     * Comparator for det valgte felt. Tekst sorteres alfabetisk (dansk, Collator), tal efter talværdi.
     * Tomme (null) værdier havner altid til sidst, uanset retning.
     */
    public Comparator<Yarn> comparator() {
        if (field == null) return (a, b) -> 0;
        Collator collator = Collator.getInstance(Locale.forLanguageTag("da-DK"));
        Comparator<Yarn> base = switch (field) {
            case COLOR -> Comparator.comparing(y -> y.getColor() == null ? null : y.getColor().getLabel(),
                    Comparator.nullsLast(collator));
            case WEIGHT -> Comparator.comparingDouble(Yarn::getWeight);
            case SKEINS -> Comparator.comparingInt(Yarn::getNumberOfSkeins);
            case MATERIAL -> Comparator.comparing(y -> y.getMaterial() == null ? null : y.getMaterial().getLabel(),
                    Comparator.nullsLast(collator));
            case MANUFACTURER -> Comparator.comparing(Yarn::getManufacturer,
                    Comparator.nullsLast(collator));
            case NEEDLE -> Comparator.comparing(Yarn::getRecommendedNeedleThickness,
                    Comparator.nullsLast(Comparator.naturalOrder()));
            case WASHING -> Comparator.comparing(y -> y.getWashingInstruction() == null ? null : y.getWashingInstruction().getLabel(),
                    Comparator.nullsLast(collator));
            case DYE_LOT -> Comparator.comparing(Yarn::getDyeLotNumber,
                    Comparator.nullsLast(collator));
            case FIBER -> Comparator.comparing(Yarn::getFiberComposition,
                    Comparator.nullsLast(collator));
        };
        Comparator<Yarn> nullSafe = (a, b) -> {
            boolean aNull = switch (field) {
                case WEIGHT, SKEINS -> false;
                case COLOR -> a.getColor() == null;
                case MATERIAL -> a.getMaterial() == null;
                case MANUFACTURER -> a.getManufacturer() == null;
                case NEEDLE -> a.getRecommendedNeedleThickness() == null;
                case WASHING -> a.getWashingInstruction() == null;
                case DYE_LOT -> a.getDyeLotNumber() == null;
                case FIBER -> a.getFiberComposition() == null;
            };
            boolean bNull = switch (field) {
                case WEIGHT, SKEINS -> false;
                case COLOR -> b.getColor() == null;
                case MATERIAL -> b.getMaterial() == null;
                case MANUFACTURER -> b.getManufacturer() == null;
                case NEEDLE -> b.getRecommendedNeedleThickness() == null;
                case WASHING -> b.getWashingInstruction() == null;
                case DYE_LOT -> b.getDyeLotNumber() == null;
                case FIBER -> b.getFiberComposition() == null;
            };
            if (aNull && bNull) return 0;
            if (aNull) return 1;
            if (bNull) return -1;
            int result = base.compare(a, b);
            return ascending ? result : -result;
        };
        return nullSafe;
    }
}
