package net.minecraft.text;

import com.google.common.collect.Lists;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.util.Language;

public class TranslatableText extends BaseText implements ParsableText {
    private static final Language EMPTY_LANGUAGE = new Language();
    private static final Object[] EMPTY_ARGUMENTS = new Object[0];
    private static final Language LANGUAGE = Language.getInstance();
    private static final LiteralText LITERAL_PERCENT_SIGN = new LiteralText("%");
    private static final LiteralText NULL_ARGUMENT = new LiteralText("null");
    private final String key;
    private final Object[] args;
    private long languageReloadTimestamp = -1L;
    private final List<Text> translations = Lists.newArrayList();
    private static final Pattern ARG_FORMAT = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

    public TranslatableText(String key) {
        this.key = key;
        this.args = EMPTY_ARGUMENTS;
    }

    public TranslatableText(String key, Object... args) {
        this.key = key;
        this.args = args;
    }

    private synchronized void updateTranslations() {
        long l = LANGUAGE.getTimeLoaded();
        if (l != this.languageReloadTimestamp) {
            this.languageReloadTimestamp = l;
            this.translations.clear();
            String string = LANGUAGE.translate(this.key);

            try {
                this.setTranslation(string);
            } catch (TranslationException translationException) {
                this.translations.clear();
                this.translations.add(new LiteralText(string));
            }
        }
    }

    private void setTranslation(String translation) {
        Matcher matcher = ARG_FORMAT.matcher(translation);

        try {
            int i = 0;
            int j = 0;

            while (matcher.find(j)) {
                int k = matcher.start();
                int l = matcher.end();
                if (k > j) {
                    String string = translation.substring(j, k);
                    if (string.indexOf(37) != -1) {
                        throw new IllegalArgumentException();
                    }

                    this.translations.add(new LiteralText(string));
                }

                String string2 = matcher.group(2);
                String string3 = translation.substring(k, l);
                if ("%".equals(string2) && "%%".equals(string3)) {
                    this.translations.add(LITERAL_PERCENT_SIGN);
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

            if (j < translation.length()) {
                String string5 = translation.substring(j);
                if (string5.indexOf(37) != -1) {
                    throw new IllegalArgumentException();
                }

                this.translations.add(new LiteralText(string5));
            }
        } catch (IllegalArgumentException illegalArgumentException) {
            throw new TranslationException(this, illegalArgumentException);
        }
    }

    private Text getArg(int index) {
        if (index >= this.args.length) {
            throw new TranslationException(this, index);
        }

        Object object = this.args[index];
        Text text;
        if (object instanceof Text) {
            text = (Text)object;
        } else {
            text = object == null ? NULL_ARGUMENT : new LiteralText(object.toString());
        }

        return text;
    }

    public TranslatableText copy() {
        return new TranslatableText(this.key, this.args);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public <T> Optional<T> visitSelf(Text.StyledVisitor<T> visitor, Style style) {
        this.updateTranslations();

        for (Text text : this.translations) {
            Optional<T> optional = text.visit(visitor, style);
            if (optional.isPresent()) {
                return optional;
            }
        }

        return Optional.empty();
    }

    @Override
    public <T> Optional<T> visitSelf(Text.Visitor<T> visitor) {
        this.updateTranslations();

        for (Text text : this.translations) {
            Optional<T> optional = text.visit(visitor);
            if (optional.isPresent()) {
                return optional;
            }
        }

        return Optional.empty();
    }

    @Override
    public MutableText parse(@Nullable ServerCommandSource source, @Nullable Entity sender, int depth) throws CommandSyntaxException {
        Object[] objects = new Object[this.args.length];

        for (int i = 0; i < objects.length; i++) {
            Object object = this.args[i];
            if (object instanceof Text) {
                objects[i] = Texts.parse(source, (Text)object, sender, depth);
            } else {
                objects[i] = object;
            }
        }

        return new TranslatableText(this.key, objects);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof TranslatableText)) {
            return false;
        }

        TranslatableText translatableText = (TranslatableText)obj;
        return Arrays.equals(this.args, translatableText.args) && this.key.equals(translatableText.key) && super.equals(obj);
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

