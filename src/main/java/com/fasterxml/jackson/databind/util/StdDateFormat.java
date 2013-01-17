package com.fasterxml.jackson.databind.util;

import com.fasterxml.jackson.core.io.NumberInput;
import java.text.DateFormat;
import java.text.FieldPosition;
import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StdDateFormat extends DateFormat {
    protected static final String DATE_FORMAT_STR_ISO8601 = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
    protected static final String DATE_FORMAT_STR_ISO8601_Z = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    protected static final String DATE_FORMAT_STR_PLAIN = "yyyy-MM-dd";
    protected static final String DATE_FORMAT_STR_RFC1123 = "EEE, dd MMM yyyy HH:mm:ss zzz";
    protected static final String[] ALL_FORMATS = new String[]{
        "yyyy-MM-dd'T'HH:mm:ss.SSSZ", "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "EEE, dd MMM yyyy HH:mm:ss zzz", "yyyy-MM-dd"
    };
    private static final TimeZone DEFAULT_TIMEZONE = TimeZone.getTimeZone("GMT");
    protected static final DateFormat DATE_FORMAT_RFC1123 = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.US);
    protected static final DateFormat DATE_FORMAT_ISO8601 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
    protected static final DateFormat DATE_FORMAT_ISO8601_Z = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
    protected static final DateFormat DATE_FORMAT_PLAIN = new SimpleDateFormat("yyyy-MM-dd");
    public static final StdDateFormat instance = new StdDateFormat();
    protected transient TimeZone _timezone;
    protected transient DateFormat _formatRFC1123;
    protected transient DateFormat _formatISO8601;
    protected transient DateFormat _formatISO8601_z;
    protected transient DateFormat _formatPlain;

    public StdDateFormat() {
    }

    public StdDateFormat(TimeZone var1) {
        this._timezone = var1;
    }

    public static TimeZone getDefaultTimeZone() {
        return DEFAULT_TIMEZONE;
    }

    public StdDateFormat withTimeZone(TimeZone var1) {
        if (var1 == null) {
            var1 = DEFAULT_TIMEZONE;
        }

        return new StdDateFormat(var1);
    }

    public StdDateFormat clone() {
        return new StdDateFormat();
    }

    public static DateFormat getBlueprintISO8601Format() {
        return DATE_FORMAT_ISO8601;
    }

    public static DateFormat getISO8601Format(TimeZone var0) {
        return _cloneFormat(DATE_FORMAT_ISO8601, var0);
    }

    public static DateFormat getBlueprintRFC1123Format() {
        return DATE_FORMAT_RFC1123;
    }

    public static DateFormat getRFC1123Format(TimeZone var0) {
        return _cloneFormat(DATE_FORMAT_RFC1123, var0);
    }

    @Override
    public void setTimeZone(TimeZone var1) {
        if (var1 != this._timezone) {
            this._formatRFC1123 = null;
            this._formatISO8601 = null;
            this._formatISO8601_z = null;
            this._formatPlain = null;
            this._timezone = var1;
        }
    }

    @Override
    public Date parse(String var1) {
        var1 = var1.trim();
        ParsePosition var2 = new ParsePosition(0);
        Date var3 = this.parse(var1, var2);
        if (var3 != null) {
            return var3;
        }

        StringBuilder var4 = new StringBuilder();

        for (String var8 : ALL_FORMATS) {
            if (var4.length() > 0) {
                var4.append("\", \"");
            } else {
                var4.append('"');
            }

            var4.append(var8);
        }

        var4.append('"');
        throw new ParseException(
            String.format("Can not parse date \"%s\": not compatible with any of standard forms (%s)", var1, var4.toString()), var2.getErrorIndex()
        );
    }

    @Override
    public Date parse(String var1, ParsePosition var2) {
        if (this.looksLikeISO8601(var1)) {
            return this.parseAsISO8601(var1, var2);
        }

        int var3 = var1.length();

        while (--var3 >= 0) {
            char var4 = var1.charAt(var3);
            if (var4 < '0' || var4 > '9') {
                break;
            }
        }

        return var3 < 0 && NumberInput.inLongRange(var1, false) ? new Date(Long.parseLong(var1)) : this.parseAsRFC1123(var1, var2);
    }

    @Override
    public StringBuffer format(Date var1, StringBuffer var2, FieldPosition var3) {
        if (this._formatISO8601 == null) {
            this._formatISO8601 = this._cloneFormat(DATE_FORMAT_ISO8601);
        }

        return this._formatISO8601.format(var1, var2, var3);
    }

    protected boolean looksLikeISO8601(String var1) {
        return var1.length() >= 5 && Character.isDigit(var1.charAt(0)) && Character.isDigit(var1.charAt(3)) && var1.charAt(4) == '-';
    }

    protected Date parseAsISO8601(String var1, ParsePosition var2) {
        int var3 = var1.length();
        char var4 = var1.charAt(var3 - 1);
        DateFormat var5;
        if (var3 <= 10 && Character.isDigit(var4)) {
            var5 = this._formatPlain;
            if (var5 == null) {
                var5 = this._formatPlain = this._cloneFormat(DATE_FORMAT_PLAIN);
            }
        } else if (var4 == 'Z') {
            var5 = this._formatISO8601_z;
            if (var5 == null) {
                var5 = this._formatISO8601_z = this._cloneFormat(DATE_FORMAT_ISO8601_Z);
            }

            if (var1.charAt(var3 - 4) == ':') {
                StringBuilder var6 = new StringBuilder(var1);
                var6.insert(var3 - 1, ".000");
                var1 = var6.toString();
            }
        } else if (hasTimeZone(var1)) {
            var4 = var1.charAt(var3 - 3);
            if (var4 == ':') {
                StringBuilder var11 = new StringBuilder(var1);
                var11.delete(var3 - 3, var3 - 2);
                var1 = var11.toString();
            } else if (var4 == '+' || var4 == '-') {
                var1 = var1 + "00";
            }

            var3 = var1.length();
            var4 = var1.charAt(var3 - 9);
            if (Character.isDigit(var4)) {
                StringBuilder var12 = new StringBuilder(var1);
                var12.insert(var3 - 5, ".000");
                var1 = var12.toString();
            }

            var5 = this._formatISO8601;
            if (this._formatISO8601 == null) {
                var5 = this._formatISO8601 = this._cloneFormat(DATE_FORMAT_ISO8601);
            }
        } else {
            StringBuilder var13 = new StringBuilder(var1);
            int var7 = var3 - var1.lastIndexOf(84) - 1;
            if (var7 <= 8) {
                var13.append(".000");
            }

            var13.append('Z');
            var1 = var13.toString();
            var5 = this._formatISO8601_z;
            if (var5 == null) {
                var5 = this._formatISO8601_z = this._cloneFormat(DATE_FORMAT_ISO8601_Z);
            }
        }

        return var5.parse(var1, var2);
    }

    protected Date parseAsRFC1123(String var1, ParsePosition var2) {
        if (this._formatRFC1123 == null) {
            this._formatRFC1123 = this._cloneFormat(DATE_FORMAT_RFC1123);
        }

        return this._formatRFC1123.parse(var1, var2);
    }

    private static final boolean hasTimeZone(String var0) {
        int var1 = var0.length();
        if (var1 >= 6) {
            char var2 = var0.charAt(var1 - 6);
            if (var2 == '+' || var2 == '-') {
                return true;
            }

            var2 = var0.charAt(var1 - 5);
            if (var2 == '+' || var2 == '-') {
                return true;
            }

            var2 = var0.charAt(var1 - 3);
            if (var2 == '+' || var2 == '-') {
                return true;
            }
        }

        return false;
    }

    private final DateFormat _cloneFormat(DateFormat var1) {
        return _cloneFormat(var1, this._timezone);
    }

    private static final DateFormat _cloneFormat(DateFormat var0, TimeZone var1) {
        var0 = (DateFormat)var0.clone();
        if (var1 != null) {
            var0.setTimeZone(var1);
        }

        return var0;
    }

    static {
        DATE_FORMAT_RFC1123.setTimeZone(DEFAULT_TIMEZONE);
        DATE_FORMAT_ISO8601.setTimeZone(DEFAULT_TIMEZONE);
        DATE_FORMAT_ISO8601_Z.setTimeZone(DEFAULT_TIMEZONE);
        DATE_FORMAT_PLAIN.setTimeZone(DEFAULT_TIMEZONE);
    }
}

