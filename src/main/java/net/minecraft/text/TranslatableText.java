package net.minecraft.text;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.IllegalFormatException;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.locale.I18n;

public class TranslatableText extends BaseText {
    private final String key;
    private final Object[] args;
    private final Object lock = new Object();
    private long languageReloadTimestamp = -1L;
    List translations = Lists.newArrayList();
    public static final Pattern ARG_FORMAT = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

    public TranslatableText(String var1, Object... var2) {
        this.key = var1;
        this.args = var2;
    }

    synchronized void updateTranslations() {
        synchronized (this.lock) {
            long var2 = I18n.getLoadTime();
            if (var2 == this.languageReloadTimestamp) {
                return;
            }

            this.languageReloadTimestamp = var2;
            this.translations.clear();
        }

        String var13 = I18n.translate(this.key);
        Matcher var14 = ARG_FORMAT.matcher(var13);
        int var3 = 0;
        int var4 = 0;

        try {
            while (var14.find(var4)) {
                int var5 = var14.start();
                int var6 = var14.end();
                if (var5 > var4) {
                    this.translations.add(new LiteralText(String.format(var13.substring(var4, var5))));
                }

                String var7 = var14.group(2);
                String var8 = var13.substring(var5, var6);
                if ("%".equals(var7) && "%%".equals(var8)) {
                    this.translations.add(new LiteralText("%"));
                } else {
                    if (!"s".equals(var7)) {
                        throw new TranslationException(this, "Unsupported format: '" + var8 + "'");
                    }

                    String var9 = var14.group(1);
                    int var10 = var9 != null ? Integer.parseInt(var9) - 1 : var3++;
                    this.translations.add(this.getArg(var10));
                }

                var4 = var6;
            }

            if (var4 < var13.length()) {
                this.translations.add(new LiteralText(String.format(var13.substring(var4))));
            }
        } catch (IllegalFormatException var11) {
            throw new TranslationException(this, var11);
        }

        Style var15 = this.getStyle();

        for (Text var17 : this.translations) {
            var17.setStyle(var15);
        }
    }

    private Text getArg(int var1) {
        if (var1 >= this.args.length) {
            throw new TranslationException(this, var1);
        }

        Object var2 = this.args[var1];
        return var2 instanceof Text ? (Text)var2 : new LiteralText(var2.toString());
    }

    @Override
    public Text setStyle(Style var1) {
        super.setStyle(var1);
        if (this.languageReloadTimestamp > -1L) {
            for (Text var3 : this.translations) {
                var3.setStyle(var1);
            }
        }

        return this;
    }

    @Override
    public Iterator iterator() {
        this.updateTranslations();
        return Iterators.concat(concatenate(this.translations), concatenate(this.siblings));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getString() {
        this.updateTranslations();
        StringBuilder var1 = new StringBuilder();

        for (Text var3 : this.translations) {
            var1.append(var3.getString());
        }

        var1.append(super.getString());
        return var1.toString();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getFormattedString() {
        this.updateTranslations();
        StringBuilder var1 = new StringBuilder();

        for (Text var3 : this.translations) {
            var1.append(this.getStyle().asString());
            var1.append(var3.getFormattedString());
        }

        var1.append(super.getFormattedString());
        return var1.toString();
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof TranslatableText)) {
            return false;
        }

        TranslatableText var2 = (TranslatableText)var1;
        return Arrays.equals(this.args, var2.args) && this.key.equals(var2.key) && super.equals(var1);
    }

    @Override
    public int hashCode() {
        int var1 = super.hashCode();
        var1 = 31 * var1 + this.key.hashCode();
        return 31 * var1 + Arrays.hashCode(this.args);
    }

    @Override
    public String toString() {
        return "TranslatableComponent{key='"
            + this.key
            + '\''
            + ", args="
            + Arrays.toString(this.args)
            + ", siblings="
            + this.siblings
            + ", style="
            + this.getStyle()
            + '}';
    }

    public String getKey() {
        return this.key;
    }

    public Object[] getArgs() {
        return this.args;
    }
}

