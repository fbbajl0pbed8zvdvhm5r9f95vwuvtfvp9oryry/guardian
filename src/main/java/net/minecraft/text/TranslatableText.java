package net.minecraft.text;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.IllegalFormatException;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.locale.Language;

public class TranslatableText extends BaseText {
    private static final Language DEFAULT_LANGUAGE = new Language();
    private static final Language LANGUAGE = Language.getInstance();
    private final String key;
    private final Object[] args;
    private final Object lock = new Object();
    private long languageReloadTimestamp = -1L;
    @VisibleForTesting
    List<Text> translations = Lists.newArrayList();
    public static final Pattern ARG_FORMAT = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

    public TranslatableText(String string, Object... objects) {
        this.key = string;
        this.args = objects;

        for (int i = 0; i < objects.length; i++) {
            Object object = objects[i];
            if (object instanceof Text) {
                Text text = ((Text)object).copy();
                this.args[i] = text;
                text.getStyle().setParent(this.getStyle());
            } else if (object == null) {
                this.args[i] = "null";
            }
        }
    }

    @VisibleForTesting
    synchronized void updateTranslations() {
        synchronized (this.lock) {
            long l = LANGUAGE.getLoadTime();
            if (l == this.languageReloadTimestamp) {
                return;
            }

            this.languageReloadTimestamp = l;
            this.translations.clear();
        }

        try {
            this.setTranslation(LANGUAGE.translate(this.key));
        } catch (TranslationException translationException) {
            this.translations.clear();

            try {
                this.setTranslation(DEFAULT_LANGUAGE.translate(this.key));
            } catch (TranslationException translationException2) {
                throw translationException;
            }
        }
    }

    protected void setTranslation(String string) {
        boolean bl = false;
        Matcher matcher = ARG_FORMAT.matcher(string);
        int i = 0;
        int j = 0;

        try {
            while (matcher.find(j)) {
                int k = matcher.start();
                int l = matcher.end();
                if (k > j) {
                    LiteralText literalText = new LiteralText(String.format(string.substring(j, k)));
                    literalText.getStyle().setParent(this.getStyle());
                    this.translations.add(literalText);
                }

                String string2 = matcher.group(2);
                String string3 = string.substring(k, l);
                if ("%".equals(string2) && "%%".equals(string3)) {
                    LiteralText literalText2 = new LiteralText("%");
                    literalText2.getStyle().setParent(this.getStyle());
                    this.translations.add(literalText2);
                } else {
                    if (!"s".equals(string2)) {
                        throw new TranslationException(this, "Unsupported format: '" + string3 + "'");
                    }

                    String string4 = matcher.group(1);
                    int m = string4 != null ? Integer.parseInt(string4) - 1 : i++;
                    if (m < this.args.length) {
                        this.translations.add(this.getArg(m));
                    }
                }

                j = l;
            }

            if (j < string.length()) {
                LiteralText literalText3 = new LiteralText(String.format(string.substring(j)));
                literalText3.getStyle().setParent(this.getStyle());
                this.translations.add(literalText3);
            }
        } catch (IllegalFormatException illegalFormatException) {
            throw new TranslationException(this, illegalFormatException);
        }
    }

    private Text getArg(int i) {
        if (i >= this.args.length) {
            throw new TranslationException(this, i);
        }

        Object object = this.args[i];
        Text text;
        if (object instanceof Text) {
            text = (Text)object;
        } else {
            text = new LiteralText(object == null ? "null" : object.toString());
            text.getStyle().setParent(this.getStyle());
        }

        return text;
    }

    @Override
    public Text setStyle(Style style) {
        super.setStyle(style);

        for (Object object : this.args) {
            if (object instanceof Text) {
                ((Text)object).getStyle().setParent(this.getStyle());
            }
        }

        if (this.languageReloadTimestamp > -1L) {
            for (Text text : this.translations) {
                text.getStyle().setParent(style);
            }
        }

        return this;
    }

    @Override
    public Iterator<Text> iterator() {
        this.updateTranslations();
        return Iterators.concat(concatenate(this.translations), concatenate(this.siblings));
    }

    @Override
    public String getContent() {
        this.updateTranslations();
        StringBuilder stringBuilder = new StringBuilder();

        for (Text text : this.translations) {
            stringBuilder.append(text.getContent());
        }

        return stringBuilder.toString();
    }

    public TranslatableText copy() {
        Object[] objects = new Object[this.args.length];

        for (int i = 0; i < this.args.length; i++) {
            if (this.args[i] instanceof Text) {
                objects[i] = ((Text)this.args[i]).copy();
            } else {
                objects[i] = this.args[i];
            }
        }

        TranslatableText translatableText = new TranslatableText(this.key, objects);
        translatableText.setStyle(this.getStyle().deepCopy());

        for (Text text : this.getSiblings()) {
            translatableText.append(text.copy());
        }

        return translatableText;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof TranslatableText)) {
            return false;
        }

        TranslatableText translatableText = (TranslatableText)object;
        return Arrays.equals(this.args, translatableText.args) && this.key.equals(translatableText.key) && super.equals(object);
    }

    @Override
    public int hashCode() {
        int i = super.hashCode();
        i = 31 * i + this.key.hashCode();
        return 31 * i + Arrays.hashCode(this.args);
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

