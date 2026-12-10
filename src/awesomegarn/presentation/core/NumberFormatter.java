package awesomegarn.presentation.core;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Dansk talformatering (komma som decimaltegn, punktum som tusindtalsseparator). */
public final class NumberFormatter
{

    /** Forhindrer oprettelse af hjælpeklassens instanser. */
    private NumberFormatter() { }

    /** Fx 4,5 eller 100 (højst to decimaler, ingen tusindtalsseparator). Bruges i formularer og søgning. */
    public static String plain(double value) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.forLanguageTag("da-DK"));
        DecimalFormat format = new DecimalFormat("0.##", symbols);
        format.setGroupingUsed(false);
        return format.format(value);
    }

    /** Fx 18.250 eller 1.175,5. Bruges til visning af vægt. */
    public static String grouped(double value) {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.forLanguageTag("da-DK"));
        DecimalFormat format = new DecimalFormat("#,##0.##", symbols);
        format.setGroupingUsed(true);
        return format.format(value);
    }
}
