package net.minecraft.network.chat.contents;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;

public class TranslatableContents implements ComponentContents {
    public static final Object[] NO_ARGS = new Object[0];
    private static final Codec<Object> PRIMITIVE_ARG_CODEC;
    private static final Codec<Object> ARG_CODEC;
    public static final MapCodec<TranslatableContents> CODEC;
    public static final ComponentContents.Type<TranslatableContents> TYPE;
    private static final FormattedText TEXT_PERCENT;
    private static final FormattedText TEXT_NULL;
    private final String key;
    @Nullable
    private final String fallback;
    private final Object[] args;
    @Nullable
    private Language decomposedWith;
    private List<FormattedText> decomposedParts = ImmutableList.of();
    private static final Pattern FORMAT_PATTERN;

    private static DataResult<Object> filterAllowedArguments(@Nullable Object object) {
        return !isAllowedPrimitiveArgument(object) ? DataResult.error(() -> {
            return "This value needs to be parsed as component";
        }) : DataResult.success(object);
    }

    public static boolean isAllowedPrimitiveArgument(@Nullable Object object) {
        return object instanceof Number || object instanceof Boolean || object instanceof String;
    }

    private static Optional<List<Object>> adjustArgs(Object[] objects) {
        return objects.length == 0 ? Optional.empty() : Optional.of(Arrays.asList(objects));
    }

    private static Object[] adjustArgs(Optional<List<Object>> optional) {
        return (Object[])optional.map((list) -> {
            return list.isEmpty() ? NO_ARGS : list.toArray();
        }).orElse(NO_ARGS);
    }

    private static TranslatableContents create(String string, Optional<String> optional, Optional<List<Object>> optional2) {
        return new TranslatableContents(string, (String)optional.orElse((Object)null), adjustArgs(optional2));
    }

    public TranslatableContents(String string, @Nullable String string2, Object[] objects) {
        this.key = string;
        this.fallback = string2;
        this.args = objects;
    }

    public ComponentContents.Type<?> type() {
        return TYPE;
    }

    private void decompose() {
        Language language = Language.getInstance();
        if (language != this.decomposedWith) {
            this.decomposedWith = language;
            String string = this.fallback != null ? language.getOrDefault(this.key, this.fallback) : language.getOrDefault(this.key);

            try {
                ImmutableList.Builder<FormattedText> builder = ImmutableList.builder();
                Objects.requireNonNull(builder);
                this.decomposeTemplate(string, builder::add);
                this.decomposedParts = builder.build();
            } catch (TranslatableFormatException var4) {
                this.decomposedParts = ImmutableList.of(FormattedText.of(string));
            }

        }
    }

    private void decomposeTemplate(String string, Consumer<FormattedText> consumer) {
        Matcher matcher = FORMAT_PATTERN.matcher(string);

        try {
            int i = 0;

            int j;
            int l;
            for(j = 0; matcher.find(j); j = l) {
                int k = matcher.start();
                l = matcher.end();
                String string3;
                if (k > j) {
                    string3 = string.substring(j, k);
                    if (string3.indexOf(37) != -1) {
                        throw new IllegalArgumentException();
                    }

                    consumer.accept(FormattedText.of(string3));
                }

                string3 = matcher.group(2);
                String string4 = string.substring(k, l);
                if ("%".equals(string3) && "%%".equals(string4)) {
                    consumer.accept(TEXT_PERCENT);
                } else {
                    if (!"s".equals(string3)) {
                        throw new TranslatableFormatException(this, "Unsupported format: '" + string4 + "'");
                    }

                    String string5 = matcher.group(1);
                    int m = string5 != null ? Integer.parseInt(string5) - 1 : i++;
                    consumer.accept(this.getArgument(m));
                }
            }

            if (j < string.length()) {
                String string6 = string.substring(j);
                if (string6.indexOf(37) != -1) {
                    throw new IllegalArgumentException();
                }

                consumer.accept(FormattedText.of(string6));
            }

        } catch (IllegalArgumentException var12) {
            throw new TranslatableFormatException(this, var12);
        }
    }

    private FormattedText getArgument(int i) {
        if (i >= 0 && i < this.args.length) {
            Object object = this.args[i];
            if (object instanceof Component) {
                Component component = (Component)object;
                return component;
            } else {
                return object == null ? TEXT_NULL : FormattedText.of(object.toString());
            }
        } else {
            throw new TranslatableFormatException(this, i);
        }
    }

    public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> styledContentConsumer, Style style) {
        this.decompose();
        Iterator var3 = this.decomposedParts.iterator();

        Optional optional;
        do {
            if (!var3.hasNext()) {
                return Optional.empty();
            }

            FormattedText formattedText = (FormattedText)var3.next();
            optional = formattedText.visit(styledContentConsumer, style);
        } while(!optional.isPresent());

        return optional;
    }

    public <T> Optional<T> visit(FormattedText.ContentConsumer<T> contentConsumer) {
        this.decompose();
        Iterator var2 = this.decomposedParts.iterator();

        Optional optional;
        do {
            if (!var2.hasNext()) {
                return Optional.empty();
            }

            FormattedText formattedText = (FormattedText)var2.next();
            optional = formattedText.visit(contentConsumer);
        } while(!optional.isPresent());

        return optional;
    }

    public MutableComponent resolve(@Nullable CommandSourceStack commandSourceStack, @Nullable Entity entity, int i) throws CommandSyntaxException {
        Object[] objects = new Object[this.args.length];

        for(int j = 0; j < objects.length; ++j) {
            Object object = this.args[j];
            if (object instanceof Component component) {
                objects[j] = ComponentUtils.updateForEntity(commandSourceStack, component, entity, i);
            } else {
                objects[j] = object;
            }
        }

        return MutableComponent.create(new TranslatableContents(this.key, this.fallback, objects));
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            boolean var10000;
            if (object instanceof TranslatableContents) {
                TranslatableContents translatableContents = (TranslatableContents)object;
                if (Objects.equals(this.key, translatableContents.key) && Objects.equals(this.fallback, translatableContents.fallback) && Arrays.equals(this.args, translatableContents.args)) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
        }
    }

    public int hashCode() {
        int i = Objects.hashCode(this.key);
        i = 31 * i + Objects.hashCode(this.fallback);
        i = 31 * i + Arrays.hashCode(this.args);
        return i;
    }

    public String toString() {
        String var10000 = this.key;
        return "translation{key='" + var10000 + "'" + (this.fallback != null ? ", fallback='" + this.fallback + "'" : "") + ", args=" + Arrays.toString(this.args) + "}";
    }

    public String getKey() {
        return this.key;
    }

    @Nullable
    public String getFallback() {
        return this.fallback;
    }

    public Object[] getArgs() {
        return this.args;
    }

    static {
        PRIMITIVE_ARG_CODEC = ExtraCodecs.validate(ExtraCodecs.JAVA, TranslatableContents::filterAllowedArguments);
        ARG_CODEC = Codec.either(PRIMITIVE_ARG_CODEC, ComponentSerialization.CODEC).xmap((either) -> {
            return either.map((object) -> {
                return object;
            }, (component) -> {
                return Objects.requireNonNullElse(component.tryCollapseToString(), component);
            });
        }, (object) -> {
            Either var10000;
            if (object instanceof Component component) {
                var10000 = Either.right(component);
            } else {
                var10000 = Either.left(object);
            }

            return var10000;
        });
        CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(Codec.STRING.fieldOf("translate").forGetter((translatableContents) -> {
                return translatableContents.key;
            }), Codec.STRING.optionalFieldOf("fallback").forGetter((translatableContents) -> {
                return Optional.ofNullable(translatableContents.fallback);
            }), ExtraCodecs.strictOptionalField(ARG_CODEC.listOf(), "with").forGetter((translatableContents) -> {
                return adjustArgs(translatableContents.args);
            })).apply(instance, (Function3)(TranslatableContents::create));
        });
        TYPE = new ComponentContents.Type(CODEC, "translatable");
        TEXT_PERCENT = FormattedText.of("%");
        TEXT_NULL = FormattedText.of("null");
        FORMAT_PATTERN = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");
    }
}

