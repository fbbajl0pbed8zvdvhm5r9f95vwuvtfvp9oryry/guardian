package net.minecraft;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class class_5089 {
    private static final Logger field_22921 = LogManager.getLogger();
    public static final SimpleDateFormat field_22920 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
    private final String field_22922;
    private Date field_22923 = new Date();
    private String field_22924 = "(Unknown)";
    private Date field_22925;
    private String field_22926 = "Banned by an operator.";

    public class_5089(String var1) {
        this.field_22922 = var1;
    }

    public String method_22375() {
        return this.field_22922;
    }

    public Date method_22378() {
        return this.field_22923;
    }

    @Environment(EnvType.SERVER)
    public void method_22377(Date var1) {
        this.field_22923 = var1 != null ? var1 : new Date();
    }

    public void method_22376(String var1) {
        this.field_22924 = var1;
    }

    public String method_22381() {
        return this.field_22924;
    }

    public boolean method_22384() {
        return this.field_22925 == null ? false : this.field_22925.before(new Date());
    }

    public Date method_22383() {
        return this.field_22925;
    }

    @Environment(EnvType.SERVER)
    public void method_22380(Date var1) {
        this.field_22925 = var1;
    }

    public void method_22379(String var1) {
        this.field_22926 = var1;
    }

    public String method_22385() {
        return this.field_22926;
    }

    public String method_22386() {
        StringBuilder var1 = new StringBuilder();
        var1.append(this.method_22375());
        var1.append("|");
        var1.append(field_22920.format(this.method_22378()));
        var1.append("|");
        var1.append(this.method_22381());
        var1.append("|");
        var1.append(this.method_22383() == null ? "Forever" : field_22920.format(this.method_22383()));
        var1.append("|");
        var1.append(this.method_22385());
        return var1.toString();
    }

    @Environment(EnvType.SERVER)
    public static class_5089 method_22382(String var0) {
        if (var0.trim().length() < 2) {
            return null;
        }

        String[] var1 = var0.trim().split(Pattern.quote("|"), 5);
        class_5089 var2 = new class_5089(var1[0].trim());
        int var3 = 0;
        if (var1.length <= ++var3) {
            return var2;
        }

        try {
            var2.method_22377(field_22920.parse(var1[var3].trim()));
        } catch (ParseException var6) {
            field_22921.warn("Could not read creation date format for ban entry '" + var2.method_22375() + "' (was: '" + var1[var3] + "')", var6);
        }

        if (var1.length <= ++var3) {
            return var2;
        }

        var2.method_22376(var1[var3].trim());
        if (var1.length <= ++var3) {
            return var2;
        }

        try {
            String var4 = var1[var3].trim();
            if (!var4.equalsIgnoreCase("Forever") && var4.length() > 0) {
                var2.method_22380(field_22920.parse(var4));
            }
        } catch (ParseException var5) {
            field_22921.warn("Could not read expiry date format for ban entry '" + var2.method_22375() + "' (was: '" + var1[var3] + "')", var5);
        }

        if (var1.length <= ++var3) {
            return var2;
        }

        var2.method_22379(var1[var3].trim());
        return var2;
    }
}

