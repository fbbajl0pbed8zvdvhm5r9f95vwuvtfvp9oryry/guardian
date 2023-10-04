package net.minecraft.network.chat.contents;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.util.Function4;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import org.slf4j.Logger;

public class NbtContents implements ComponentContents {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final MapCodec<NbtContents> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(Codec.STRING.fieldOf("nbt").forGetter(NbtContents::getNbtPath), Codec.BOOL.optionalFieldOf("interpret", false).forGetter(NbtContents::isInterpreting), ComponentSerialization.CODEC.optionalFieldOf("separator").forGetter(NbtContents::getSeparator), DataSource.CODEC.forGetter(NbtContents::getDataSource)).apply(instance, (Function4)(NbtContents::new));
    });
    public static final ComponentContents.Type<NbtContents> TYPE;
    private final boolean interpreting;
    private final Optional<Component> separator;
    private final String nbtPathPattern;
    private final DataSource dataSource;
    @Nullable
    protected final NbtPathArgument.NbtPath compiledNbtPath;

    public NbtContents(String string, boolean bl, Optional<Component> optional, DataSource dataSource) {
        this(string, compileNbtPath(string), bl, optional, dataSource);
    }

    private NbtContents(String string, @Nullable NbtPathArgument.NbtPath nbtPath, boolean bl, Optional<Component> optional, DataSource dataSource) {
        this.nbtPathPattern = string;
        this.compiledNbtPath = nbtPath;
        this.interpreting = bl;
        this.separator = optional;
        this.dataSource = dataSource;
    }

    @Nullable
    private static NbtPathArgument.NbtPath compileNbtPath(String string) {
        try {
            return (new NbtPathArgument()).parse(new StringReader(string));
        } catch (CommandSyntaxException var2) {
            return null;
        }
    }

    public String getNbtPath() {
        return this.nbtPathPattern;
    }

    public boolean isInterpreting() {
        return this.interpreting;
    }

    public Optional<Component> getSeparator() {
        return this.separator;
    }

    public DataSource getDataSource() {
        return this.dataSource;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            boolean var10000;
            if (object instanceof NbtContents) {
                NbtContents nbtContents = (NbtContents)object;
                if (this.dataSource.equals(nbtContents.dataSource) && this.separator.equals(nbtContents.separator) && this.interpreting == nbtContents.interpreting && this.nbtPathPattern.equals(nbtContents.nbtPathPattern)) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
        }
    }

    public int hashCode() {
        int i = this.interpreting ? 1 : 0;
        i = 31 * i + this.separator.hashCode();
        i = 31 * i + this.nbtPathPattern.hashCode();
        i = 31 * i + this.dataSource.hashCode();
        return i;
    }

    public String toString() {
        return "nbt{" + this.dataSource + ", interpreting=" + this.interpreting + ", separator=" + this.separator + "}";
    }

    public MutableComponent resolve(@Nullable CommandSourceStack commandSourceStack, @Nullable Entity entity, int i) throws CommandSyntaxException {
        if (commandSourceStack != null && this.compiledNbtPath != null) {
            Stream<String> stream = this.dataSource.getData(commandSourceStack).flatMap((compoundTag) -> {
                try {
                    return this.compiledNbtPath.get(compoundTag).stream();
                } catch (CommandSyntaxException var3) {
                    return Stream.empty();
                }
            }).map(Tag::getAsString);
            if (this.interpreting) {
                Component component = (Component)DataFixUtils.orElse(ComponentUtils.updateForEntity(commandSourceStack, this.separator, entity, i), ComponentUtils.DEFAULT_NO_STYLE_SEPARATOR);
                return (MutableComponent)stream.flatMap((string) -> {
                    try {
                        MutableComponent mutableComponent = Component.Serializer.fromJson(string);
                        return Stream.of(ComponentUtils.updateForEntity(commandSourceStack, (Component)mutableComponent, entity, i));
                    } catch (Exception var5) {
                        LOGGER.warn((String)"Failed to parse component: {}", (Object)string, (Object)var5);
                        return Stream.of();
                    }
                }).reduce((mutableComponent, mutableComponent2) -> {
                    return mutableComponent.append(component).append((Component)mutableComponent2);
                }).orElseGet(Component::empty);
            } else {
                return (MutableComponent)ComponentUtils.updateForEntity(commandSourceStack, this.separator, entity, i).map((mutableComponent) -> {
                    return (MutableComponent)stream.map(Component::literal).reduce((mutableComponent2, mutableComponent3) -> {
                        return mutableComponent2.append((Component)mutableComponent).append((Component)mutableComponent3);
                    }).orElseGet(Component::empty);
                }).orElseGet(() -> {
                    return Component.literal((String)stream.collect(Collectors.joining(", ")));
                });
            }
        } else {
            return Component.empty();
        }
    }

    public ComponentContents.Type<?> type() {
        return TYPE;
    }

    static {
        TYPE = new ComponentContents.Type(CODEC, "nbt");
    }
}

