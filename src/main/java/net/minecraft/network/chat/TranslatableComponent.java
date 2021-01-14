package net.minecraft.network.chat;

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
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.locale.Language;
import net.minecraft.world.entity.Entity;

public class TranslatableComponent extends BaseComponent implements ContextAwareComponent {
    private static final Object[] NO_ARGS = new Object[0];
    private static final FormattedText TEXT_PERCENT = FormattedText.of("%");
    private static final FormattedText TEXT_NULL = FormattedText.of("null");
    private final String key;
    private final Object[] args;
    @Nullable
    private Language decomposedWith;
    /**
     * The discrete elements that make up this component. For example, this would be ["Prefix, ", "FirstArg", "SecondArg", " again ", "SecondArg", " and ", "FirstArg", " lastly ", "ThirdArg", " and also ", "FirstArg", " again!"] for "translation.test.complex" (see en_us.json)
     */
    private final List<FormattedText> decomposedParts = Lists.newArrayList();
    private static final Pattern FORMAT_PATTERN = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

    public TranslatableComponent(String key) {
        this.key = key;
        this.args = NO_ARGS;
    }

    public TranslatableComponent(String key, Object... args) {
        this.key = key;
        this.args = args;
    }

    /**
     * Ensures that all of the children are up to date with the most recent translation mapping.
     */
    private void decompose() {
        Language language = Language.getInstance();
        if (language != this.decomposedWith) {
            this.decomposedWith = language;
            this.decomposedParts.clear();
            String string = language.getOrDefault(this.key);

            try {
                this.decomposeTemplate(string);
            } catch (TranslatableFormatException translatableFormatException) {
                this.decomposedParts.clear();
                this.decomposedParts.add(FormattedText.of(string));
            }
        }
    }

    private void decomposeTemplate(String formatTemplate) {
        Matcher matcher = FORMAT_PATTERN.matcher(formatTemplate);

        try {
            int i = 0;
            int j = 0;

            while (matcher.find(j)) {
                int k = matcher.start();
                int l = matcher.end();
                if (k > j) {
                    String string = formatTemplate.substring(j, k);
                    if (string.indexOf(37) != -1) {
                        throw new IllegalArgumentException();
                    }

                    this.decomposedParts.add(FormattedText.of(string));
                }

                String string2 = matcher.group(2);
                String string3 = formatTemplate.substring(k, l);
                if ("%".equals(string2) && "%%".equals(string3)) {
                    this.decomposedParts.add(TEXT_PERCENT);
                } else {
                    if (!"s".equals(string2)) {
                        throw new TranslatableFormatException(this, "Unsupported format: '" + string3 + "'");
                    }

                    String string4 = matcher.group(1);
                    int m = string4 != null ? Integer.parseInt(string4) - 1 : i++;
                    if (m < this.args.length) {
                        this.decomposedParts.add(this.getArgument(m));
                    }
                }

                j = l;
            }

            if (j < formatTemplate.length()) {
                String string5 = formatTemplate.substring(j);
                if (string5.indexOf(37) != -1) {
                    throw new IllegalArgumentException();
                }

                this.decomposedParts.add(FormattedText.of(string5));
            }
        } catch (IllegalArgumentException illegalArgumentException) {
            throw new TranslatableFormatException(this, illegalArgumentException);
        }
    }

    private FormattedText getArgument(int index) {
        if (index >= this.args.length) {
            throw new TranslatableFormatException(this, index);
        } else {
            Object object = this.args[index];
            if (object instanceof Component) {
                return (Component)object;
            } else {
                return object == null ? TEXT_NULL : FormattedText.of(object.toString());
            }
        }
    }

    /**
     * Creates a copy of this component, losing any style or siblings.
     */
    public TranslatableComponent plainCopy() {
        return new TranslatableComponent(this.key, this.args);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public <T> Optional<T> visitSelf(FormattedText.StyledContentConsumer<T> consumer, Style style) {
        this.decompose();

        for (FormattedText formattedText : this.decomposedParts) {
            Optional<T> optional = formattedText.visit(consumer, style);
            if (optional.isPresent()) {
                return optional;
            }
        }

        return Optional.empty();
    }

    @Override
    public <T> Optional<T> visitSelf(FormattedText.ContentConsumer<T> consumer) {
        this.decompose();

        for (FormattedText formattedText : this.decomposedParts) {
            Optional<T> optional = formattedText.visit(consumer);
            if (optional.isPresent()) {
                return optional;
            }
        }

        return Optional.empty();
    }

    @Override
    public MutableComponent resolve(@Nullable CommandSourceStack commandSourceStack, @Nullable Entity entity, int recursionDepth) throws CommandSyntaxException {
        Object[] objects = new Object[this.args.length];

        for (int i = 0; i < objects.length; i++) {
            Object object = this.args[i];
            if (object instanceof Component) {
                objects[i] = ComponentUtils.updateForEntity(commandSourceStack, (Component)object, entity, recursionDepth);
            } else {
                objects[i] = object;
            }
        }

        return new TranslatableComponent(this.key, objects);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof TranslatableComponent)) {
            return false;
        }

        TranslatableComponent translatableComponent = (TranslatableComponent)object;
        return Arrays.equals(this.args, translatableComponent.args) && this.key.equals(translatableComponent.key) && super.equals(object);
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

    /**
     * Gets the key used to translate this component.
     */
    public String getKey() {
        return this.key;
    }

    /**
     * Gets the object array that is used to translate the key.
     */
    public Object[] getArgs() {
        return this.args;
    }
}

