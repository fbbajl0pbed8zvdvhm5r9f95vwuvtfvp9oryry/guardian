package net.minecraft.text;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.IllegalFormatException;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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

        for (Object var6 : var2) {
            if (var6 instanceof Text) {
                ((Text)var6).getStyle().setParent(this.getStyle());
            }
        }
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
                    LiteralText var7 = new LiteralText(String.format(var13.substring(var4, var5)));
                    var7.getStyle().setParent(this.getStyle());
                    this.translations.add(var7);
                }

                String var16 = var14.group(2);
                String var8 = var13.substring(var5, var6);
                if ("%".equals(var16) && "%%".equals(var8)) {
                    LiteralText var17 = new LiteralText("%");
                    var17.getStyle().setParent(this.getStyle());
                    this.translations.add(var17);
                } else {
                    if (!"s".equals(var16)) {
                        throw new TranslationException(this, "Unsupported format: '" + var8 + "'");
                    }

                    String var9 = var14.group(1);
                    int var10 = var9 != null ? Integer.parseInt(var9) - 1 : var3++;
                    this.translations.add(this.getArg(var10));
                }

                var4 = var6;
            }

            if (var4 < var13.length()) {
                LiteralText var15 = new LiteralText(String.format(var13.substring(var4)));
                var15.getStyle().setParent(this.getStyle());
                this.translations.add(var15);
            }
        } catch (IllegalFormatException var11) {
            throw new TranslationException(this, var11);
        }
    }

    private Text getArg(int var1) {
        if (var1 >= this.args.length) {
            throw new TranslationException(this, var1);
        }

        Object var2 = this.args[var1];
        Text var3;
        if (var2 instanceof Text) {
            var3 = (Text)var2;
        } else {
            var3 = new LiteralText(var2.toString());
            var3.getStyle().setParent(this.getStyle());
        }

        return var3;
    }

    @Override
    public Text setStyle(Style var1) {
        super.setStyle(var1);

        for (Object var5 : this.args) {
            if (var5 instanceof Text) {
                ((Text)var5).getStyle().setParent(this.getStyle());
            }
        }

        if (this.languageReloadTimestamp > -1L) {
            for (Text var7 : this.translations) {
                var7.getStyle().setParent(var1);
            }
        }

        return this;
    }

    @Override
    public Iterator iterator() {
        this.updateTranslations();
        return Iterators.concat(concatenate(this.translations), concatenate(this.siblings));
    }

    @Override
    public String getContent() {
        this.updateTranslations();
        StringBuilder var1 = new StringBuilder();

        for (Text var3 : this.translations) {
            var1.append(var3.getContent());
        }

        return var1.toString();
    }

    public TranslatableText copy() {
        Object[] var1 = new Object[this.args.length];

        for (int var2 = 0; var2 < this.args.length; var2++) {
            if (this.args[var2] instanceof Text) {
                var1[var2] = ((Text)this.args[var2]).copy();
            } else {
                var1[var2] = this.args[var2];
            }
        }

        TranslatableText var5 = new TranslatableText(this.key, var1);
        var5.setStyle(this.getStyle().deepCopy());

        for (Text var4 : this.getSiblings()) {
            var5.append(var4.copy());
        }

        return var5;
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

