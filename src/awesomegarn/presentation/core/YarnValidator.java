package awesomegarn.presentation.core;

import awesomegarn.domain.Yarn;

import java.util.regex.Pattern;

/**
 * Validerer formularinput efter FK-01 og FK-02. Fejlbeskeder skal sige, hvad der er galt og hvordan det rettes (IFK-2).
 *
 * Regler (kun fra materialet):
 *  - Farve og materiale skal være valgt.
 *  - Vægt: tal større end 0 (komma eller punktum som decimaltegn).
 *  - Antal nøgler: helt tal på mindst 1.
 *  - Pindetykkelse: hvis udfyldt, et tal større end 0.
 *  - Fibersammensætning: hvis udfyldt, heltalsprocenter over 0 med en samlet sum på højst 100.
 */
public class YarnValidator {
    private static final Pattern DECIMAL = Pattern.compile("[+-]?(?:[0-9]+(?:[.,][0-9]*)?|[.,][0-9]+)");
    private static final Pattern INTEGER = Pattern.compile("[+]?[0-9]+");

    public ValidationResult validate(YarnData data) {
        ValidationResult result = new ValidationResult();
        if (data.color() == null) {
            result.add(ValidationResult.Field.COLOR, "Vælg en farve.");
        }
        if (data.material() == null) {
            result.add(ValidationResult.Field.MATERIAL, "Vælg et primært materiale.");
        }
        Double weight = parseNumber(data.weight());
        if (weight == null || weight <= 0) {
            result.add(ValidationResult.Field.WEIGHT, "Indtast en vægt større end 0 gram, fx 250 eller 125,5.");
        }
        Integer skeins = parseSkeins(data.skeins());
        if (skeins == null || skeins < 1) {
            result.add(ValidationResult.Field.SKEINS, "Indtast et helt antal nøgler på mindst 1.");
        }
        String needleText = data.needleThickness();
        if (needleText != null && !needleText.isBlank()) {
            Double needle = parseNumber(needleText);
            if (needle == null || needle <= 0) {
                result.add(ValidationResult.Field.NEEDLE, "Pindetykkelsen skal være et tal større end 0.");
            }
        }
        if (!Yarn.isValidFiberComposition(data.fiberComposition())) {
            result.add(ValidationResult.Field.FIBER_COMPOSITION,
                "Indtast fibersammensætningen som fx \"70% uld, 30% bomuld\". Procenterne skal være hele tal over 0 og må højst være 100 tilsammen.");
        }
        return result;
    }

    /** Læser et tal med komma eller punktum. Returnerer null, hvis teksten ikke er et tal (afvis fx "abc", "NaN", "5d"). */
    public static Double parseNumber(String text) {
        if (text == null) return null;
        String normalized = text.trim();
        if (!DECIMAL.matcher(normalized).matches()) return null;
        try {
            double value = Double.parseDouble(normalized.replace(',', '.'));
            return Double.isFinite(value) ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Læser et helt tal. Returnerer null, hvis teksten ikke er et helt tal. */
    public static Integer parseSkeins(String text) {
        if (text == null) return null;
        String normalized = text.trim();
        if (!INTEGER.matcher(normalized).matches()) return null;
        try {
            return Integer.valueOf(normalized);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
