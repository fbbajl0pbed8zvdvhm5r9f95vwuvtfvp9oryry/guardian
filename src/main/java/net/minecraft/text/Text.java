package net.minecraft.text;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.locale.I18n;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;

public class Text {
    private static final Gson GSON = new GsonBuilder().registerTypeAdapter(Text.class, new Text__Serializer()).create();
    private Formatting color;
    private Boolean bold;
    private Boolean italic;
    private Boolean underlined;
    private Boolean obfuscated;
    private String text;
    private String translated;
    private List siblings;

    public Text() {
    }

    public Text(Text var1) {
        this.color = var1.color;
        this.bold = var1.bold;
        this.italic = var1.italic;
        this.underlined = var1.underlined;
        this.obfuscated = var1.obfuscated;
        this.text = var1.text;
        this.translated = var1.translated;
        this.siblings = var1.siblings == null ? null : Lists.newArrayList(var1.siblings);
    }

    public Text setColor(Formatting var1) {
        if (var1 != null && !var1.isColor()) {
            throw new IllegalArgumentException("Argument is not a valid color!");
        }

        this.color = var1;
        return this;
    }

    public Formatting getColor() {
        return this.color;
    }

    public Text setBold(Boolean var1) {
        this.bold = var1;
        return this;
    }

    public Boolean isBold() {
        return this.bold;
    }

    public Text setItalic(Boolean var1) {
        this.italic = var1;
        return this;
    }

    public Boolean isItalic() {
        return this.italic;
    }

    public Text setUnderlined(Boolean var1) {
        this.underlined = var1;
        return this;
    }

    public Boolean isUnderlined() {
        return this.underlined;
    }

    public Text setObfuscated(Boolean var1) {
        this.obfuscated = var1;
        return this;
    }

    public Boolean isObfuscated() {
        return this.obfuscated;
    }

    protected String getText() {
        return this.text;
    }

    protected String getTranslated() {
        return this.translated;
    }

    protected List getSiblings() {
        return this.siblings;
    }

    public Text append(Text var1) {
        if (this.text != null || this.translated != null) {
            this.siblings = Lists.newArrayList(new Text(this), var1);
            this.text = null;
            this.translated = null;
        } else if (this.siblings != null) {
            this.siblings.add(var1);
        } else {
            this.siblings = Lists.newArrayList(var1);
        }

        return this;
    }

    public Text appendLiteral(String var1) {
        if (this.text != null || this.translated != null) {
            this.siblings = Lists.newArrayList(new Text(this), literal(var1));
            this.text = null;
            this.translated = null;
        } else if (this.siblings != null) {
            this.siblings.add(literal(var1));
        } else {
            this.text = var1;
        }

        return this;
    }

    public Text appendTranslatable(String var1) {
        if (this.text != null || this.translated != null) {
            this.siblings = Lists.newArrayList(new Text(this), translatable(var1));
            this.text = null;
            this.translated = null;
        } else if (this.siblings != null) {
            this.siblings.add(translatable(var1));
        } else {
            this.translated = var1;
        }

        return this;
    }

    public Text appendTranslatable(String var1, Object... var2) {
        if (this.text != null || this.translated != null) {
            this.siblings = Lists.newArrayList(new Text(this), translatable(var1, var2));
            this.text = null;
            this.translated = null;
        } else if (this.siblings != null) {
            this.siblings.add(translatable(var1, var2));
        } else {
            this.translated = var1;
            this.siblings = Lists.newArrayList();

            for (Object var6 : var2) {
                if (var6 instanceof Text) {
                    this.siblings.add((Text)var6);
                } else {
                    this.siblings.add(literal(var6.toString()));
                }
            }
        }

        return this;
    }

    @Override
    public String toString() {
        return this.buildString(false);
    }

    public String buildString(boolean var1) {
        return this.buildString(var1, null, false, false, false, false);
    }

    public String buildString(boolean var1, Formatting var2, boolean var3, boolean var4, boolean var5, boolean var6) {
        StringBuilder var7 = new StringBuilder();
        Formatting var8 = this.color == null ? var2 : this.color;
        boolean var9 = this.bold == null ? var3 : this.bold;
        boolean var10 = this.italic == null ? var4 : this.italic;
        boolean var11 = this.underlined == null ? var5 : this.underlined;
        boolean var12 = this.obfuscated == null ? var6 : this.obfuscated;
        if (this.translated != null) {
            if (var1) {
                buildString(var7, var8, var9, var10, var11, var12);
            }

            if (this.siblings != null) {
                String[] var13 = new String[this.siblings.size()];

                for (int var14 = 0; var14 < this.siblings.size(); var14++) {
                    var13[var14] = ((Text)this.siblings.get(var14)).buildString(var1, var8, var9, var10, var11, var12);
                }

                var7.append(I18n.translate(this.translated, var13));
            } else {
                var7.append(I18n.translate(this.translated));
            }
        } else if (this.text != null) {
            if (var1) {
                buildString(var7, var8, var9, var10, var11, var12);
            }

            var7.append(this.text);
        } else if (this.siblings != null) {
            for (Text var16 : this.siblings) {
                if (var1) {
                    buildString(var7, var8, var9, var10, var11, var12);
                }

                var7.append(var16.buildString(var1, var8, var9, var10, var11, var12));
            }
        }

        return var7.toString();
    }

    private static void buildString(StringBuilder var0, Formatting var1, boolean var2, boolean var3, boolean var4, boolean var5) {
        if (var1 != null) {
            var0.append(var1);
        } else if (var2 || var3 || var4 || var5) {
            var0.append(Formatting.RESET);
        }

        if (var2) {
            var0.append(Formatting.BOLD);
        }

        if (var3) {
            var0.append(Formatting.ITALIC);
        }

        if (var4) {
            var0.append(Formatting.UNDERLINE);
        }

        if (var5) {
            var0.append(Formatting.OBFUSCATED);
        }
    }

    @Environment(EnvType.CLIENT)
    public static Text deserialize(String var0) {
        try {
            return GSON.fromJson(var0, Text.class);
        } catch (Throwable var4) {
            CrashReport var2 = CrashReport.of(var4, "Deserializing Message");
            CrashReportCategory var3 = var2.addCategory("Serialized Message");
            var3.add("JSON string", var0);
            throw new CrashException(var2);
        }
    }

    public static Text literal(String var0) {
        Text var1 = new Text();
        var1.appendLiteral(var0);
        return var1;
    }

    public static Text translatable(String var0) {
        Text var1 = new Text();
        var1.appendTranslatable(var0);
        return var1;
    }

    public static Text translatable(String var0, Object... var1) {
        Text var2 = new Text();
        var2.appendTranslatable(var0, var1);
        return var2;
    }

    public String serialize() {
        return GSON.toJson(this);
    }
}

