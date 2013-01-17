package com.fasterxml.jackson.databind.util;

import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Locale;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ISO8601Utils {
    private static final String GMT_ID = "GMT";
    private static final TimeZone TIMEZONE_GMT = TimeZone.getTimeZone("GMT");

    public static TimeZone timeZoneGMT() {
        return TIMEZONE_GMT;
    }

    public static String format(Date var0) {
        return format(var0, false, TIMEZONE_GMT);
    }

    public static String format(Date var0, boolean var1) {
        return format(var0, var1, TIMEZONE_GMT);
    }

    public static String format(Date var0, boolean var1, TimeZone var2) {
        GregorianCalendar var3 = new GregorianCalendar(var2, Locale.US);
        var3.setTime(var0);
        int var4 = "yyyy-MM-ddThh:mm:ss".length();
        var4 += var1 ? ".sss".length() : 0;
        var4 += var2.getRawOffset() == 0 ? "Z".length() : "+hh:mm".length();
        StringBuilder var5 = new StringBuilder(var4);
        padInt(var5, var3.get(1), "yyyy".length());
        var5.append('-');
        padInt(var5, var3.get(2) + 1, "MM".length());
        var5.append('-');
        padInt(var5, var3.get(5), "dd".length());
        var5.append('T');
        padInt(var5, var3.get(11), "hh".length());
        var5.append(':');
        padInt(var5, var3.get(12), "mm".length());
        var5.append(':');
        padInt(var5, var3.get(13), "ss".length());
        if (var1) {
            var5.append('.');
            padInt(var5, var3.get(14), "sss".length());
        }

        int var6 = var2.getOffset(var3.getTimeInMillis());
        if (var6 != 0) {
            int var7 = Math.abs(var6 / 60000 / 60);
            int var8 = Math.abs(var6 / 60000 % 60);
            var5.append((char)(var6 < 0 ? '-' : '+'));
            padInt(var5, var7, "hh".length());
            var5.append(':');
            padInt(var5, var8, "mm".length());
        } else {
            var5.append('Z');
        }

        return var5.toString();
    }

    public static Date parse(String var0) {
        try {
            int var1 = 0;
            int var16 = var1 + 4;
            int var2 = parseInt(var0, var1, var16);
            checkOffset(var0, var16, '-');
            int var28 = ++var16;
            var1 = var16 + 2;
            int var3 = parseInt(var0, var28, var1);
            checkOffset(var0, var1, '-');
            var28 = ++var1;
            var1 += 2;
            int var4 = parseInt(var0, var28, var1);
            checkOffset(var0, var1, 'T');
            var28 = ++var1;
            var1 += 2;
            int var5 = parseInt(var0, var28, var1);
            checkOffset(var0, var1, ':');
            var28 = ++var1;
            var1 += 2;
            int var6 = parseInt(var0, var28, var1);
            checkOffset(var0, var1, ':');
            var28 = ++var1;
            var1 += 2;
            int var7 = parseInt(var0, var28, var1);
            int var8 = 0;
            if (var0.charAt(var1) == '.') {
                checkOffset(var0, var1, '.');
                var28 = ++var1;
                var1 += 3;
                var8 = parseInt(var0, var28, var1);
            }

            char var10 = var0.charAt(var1);
            String var9;
            if (var10 != '+' && var10 != '-') {
                if (var10 != 'Z') {
                    throw new IndexOutOfBoundsException("Invalid time zone indicator " + var10);
                }

                var9 = "GMT";
            } else {
                var9 = "GMT" + var0.substring(var1);
            }

            TimeZone var11 = TimeZone.getTimeZone(var9);
            if (!var11.getID().equals(var9)) {
                throw new IndexOutOfBoundsException();
            }

            GregorianCalendar var12 = new GregorianCalendar(var11);
            var12.setLenient(false);
            var12.set(1, var2);
            var12.set(2, var3 - 1);
            var12.set(5, var4);
            var12.set(11, var5);
            var12.set(12, var6);
            var12.set(13, var7);
            var12.set(14, var8);
            return var12.getTime();
        } catch (IndexOutOfBoundsException var13) {
            throw new IllegalArgumentException("Failed to parse date " + var0, var13);
        } catch (NumberFormatException var14) {
            throw new IllegalArgumentException("Failed to parse date " + var0, var14);
        } catch (IllegalArgumentException var15) {
            throw new IllegalArgumentException("Failed to parse date " + var0, var15);
        }
    }

    private static void checkOffset(String var0, int var1, char var2) {
        char var3 = var0.charAt(var1);
        if (var3 != var2) {
            throw new IndexOutOfBoundsException("Expected '" + var2 + "' character but found '" + var3 + "'");
        }
    }

    private static int parseInt(String var0, int var1, int var2) {
        if (var1 >= 0 && var2 <= var0.length() && var1 <= var2) {
            int var3 = var1;
            int var4 = 0;
            if (var3 < var2) {
                int var5 = Character.digit(var0.charAt(var3++), 10);
                if (var5 < 0) {
                    throw new NumberFormatException("Invalid number: " + var0);
                }

                var4 = -var5;
            }

            while (var3 < var2) {
                int var7 = Character.digit(var0.charAt(var3++), 10);
                if (var7 < 0) {
                    throw new NumberFormatException("Invalid number: " + var0);
                }

                var4 *= 10;
                var4 -= var7;
            }

            return -var4;
        } else {
            throw new NumberFormatException(var0);
        }
    }

    private static void padInt(StringBuilder var0, int var1, int var2) {
        String var3 = Integer.toString(var1);

        for (int var4 = var2 - var3.length(); var4 > 0; var4--) {
            var0.append('0');
        }

        var0.append(var3);
    }
}

