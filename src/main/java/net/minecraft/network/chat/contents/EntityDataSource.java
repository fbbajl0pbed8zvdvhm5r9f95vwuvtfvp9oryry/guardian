package net.minecraft.network.chat.contents;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

public record EntityDataSource(String selectorPattern, @Nullable EntitySelector compiledSelector) implements DataSource {
    public static final MapCodec<EntityDataSource> SUB_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(Codec.STRING.fieldOf("entity").forGetter(EntityDataSource::selectorPattern)).apply(instance, (Function)(EntityDataSource::new));
    });
    public static final DataSource.Type<EntityDataSource> TYPE;

    public EntityDataSource(String string) {
        this(string, compileSelector(string));
    }

    public EntityDataSource(String string, @Nullable EntitySelector entitySelector) {
        this.selectorPattern = string;
        this.compiledSelector = entitySelector;
    }

    @Nullable
    private static EntitySelector compileSelector(String string) {
        try {
            EntitySelectorParser entitySelectorParser = new EntitySelectorParser(new StringReader(string));
            return entitySelectorParser.parse();
        } catch (CommandSyntaxException var2) {
            return null;
        }
    }

    public Stream<CompoundTag> getData(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        if (this.compiledSelector != null) {
            List<? extends Entity> list = this.compiledSelector.findEntities(commandSourceStack);
            return list.stream().map(NbtPredicate::getEntityTagToCompare);
        } else {
            return Stream.empty();
        }
    }

    public DataSource.Type<?> type() {
        return TYPE;
    }

    public String toString() {
        return "entity=" + this.selectorPattern;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            boolean var10000;
            if (object instanceof EntityDataSource) {
                EntityDataSource entityDataSource = (EntityDataSource)object;
                if (this.selectorPattern.equals(entityDataSource.selectorPattern)) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
        }
    }

    public int hashCode() {
        return this.selectorPattern.hashCode();
    }

    public String selectorPattern() {
        return this.selectorPattern;
    }

    @Nullable
    public EntitySelector compiledSelector() {
        return this.compiledSelector;
    }

    static {
        TYPE = new DataSource.Type(SUB_CODEC, "entity");
    }
}

