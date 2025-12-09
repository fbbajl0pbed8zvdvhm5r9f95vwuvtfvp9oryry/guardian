package net.minecraft.stats;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * A formatter for a {@linkplain Stat statistic}'s corresponding count.
 */
public interface StatFormatter {
    DecimalFormat DECIMAL_FORMAT = new DecimalFormat("########0.00", DecimalFormatSymbols.getInstance(Locale.ROOT));
    StatFormatter DEFAULT = NumberFormat.getIntegerInstance(Locale.US)::format;
    StatFormatter DIVIDE_BY_TEN = i -> DECIMAL_FORMAT.format(i * 0.1);
    StatFormatter DISTANCE = decimal -> {
        double d = decimal / 100.0;
        double e = d / 1000.0;
        if (e > 0.5) {
            return DECIMAL_FORMAT.format(e) + " km";
        } else {
            return d > 0.5 ? DECIMAL_FORMAT.format(d) + " m" : decimal + " cm";
        }
    };
    StatFormatter TIME = distance -> {
        double d = distance / 20.0;
        double e = d / 60.0;
        double f = e / 60.0;
        double g = f / 24.0;
        double h = g / 365.0;
        if (h > 0.5) {
            return DECIMAL_FORMAT.format(h) + " y";
        } else if (g > 0.5) {
            return DECIMAL_FORMAT.format(g) + " d";
        } else if (f > 0.5) {
            return DECIMAL_FORMAT.format(f) + " h";
        } else {
            return e > 0.5 ? DECIMAL_FORMAT.format(e) + " min" : d + " s";
        }
    };

    /**
     * Formats the specified {@code value} of a statistic.
     * 
     * @return the formatted {@code value}
     * 
     * @param value the statistic's associated count to format
     */
    String format(int value);
}

