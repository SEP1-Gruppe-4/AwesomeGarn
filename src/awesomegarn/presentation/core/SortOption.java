package awesomegarn.presentation.core;

import awesomegarn.domain.Yarn;

import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import java.util.function.BiFunction;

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

    private final SortField field;
    private final boolean ascending;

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

            int result;
            switch (field) {
                case COLOR:
                    result = compareNullable(first.getColor(), second.getColor(),
                        (a, b) -> danish.compare(a.getLabel(), b.getLabel()));
                    break;
                case WEIGHT:
                    result = Double.compare(first.getWeight(), second.getWeight());
                    break;
                case SKEINS:
                    result = Integer.compare(first.getNumberOfSkeins(), second.getNumberOfSkeins());
                    break;
                case MATERIAL:
                    result = compareNullable(first.getMaterial(), second.getMaterial(),
                        (a, b) -> danish.compare(a.getLabel(), b.getLabel()));
                    break;
                case MANUFACTURER:
                    result = compareText(first.getManufacturer(), second.getManufacturer(), danish);
                    break;
                case NEEDLE:
                    result = compareNullable(first.getRecommendedNeedleThickness(),
                        second.getRecommendedNeedleThickness(),
                        Double::compare);
                    break;
                case WASHING:
                    result = compareNullable(first.getWashingInstruction(), second.getWashingInstruction(),
                        (a, b) -> danish.compare(a.getLabel(), b.getLabel()));
                    break;
                case DYE_LOT:
                    result = compareText(first.getDyeLotNumber(), second.getDyeLotNumber(), danish);
                    break;
                case FIBER:
                    result = compareText(first.getFiberComposition(), second.getFiberComposition(), danish);
                    break;
                default:
                    result = 0;
            }

            return ascending ? result : -result;
        };
    }

    private boolean isNullSortValue(Yarn yarn) {
        switch (field) {
            case COLOR:
                return yarn.getColor() == null;
            case MATERIAL:
                return yarn.getMaterial() == null;
            case MANUFACTURER:
                return yarn.getManufacturer() == null || yarn.getManufacturer().trim().isEmpty();
            case NEEDLE:
                return yarn.getRecommendedNeedleThickness() == null;
            case WASHING:
                return yarn.getWashingInstruction() == null;
            case DYE_LOT:
                return yarn.getDyeLotNumber() == null || yarn.getDyeLotNumber().trim().isEmpty();
            case FIBER:
                return yarn.getFiberComposition() == null || yarn.getFiberComposition().trim().isEmpty();
            default:
                return false;
        }
    }

    private static <T> int compareNullable(T first, T second,
                                           BiFunction<T, T, Integer> comparator) {
        if (first == null && second == null) return 0;
        if (first == null) return 1;
        if (second == null) return -1;
        return comparator.apply(first, second);
    }

    private static int compareText(String first, String second, Collator collator) {
        if (first == null && second == null) return 0;
        if (first == null) return 1;
        if (second == null) return -1;
        String a = first.trim();
        String b = second.trim();
        if (a.isEmpty() && b.isEmpty()) return 0;
        if (a.isEmpty()) return 1;
        if (b.isEmpty()) return -1;
        return collator.compare(a, b);
    }
}
