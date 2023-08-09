package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class CopyNameFunction extends LootItemConditionalFunction {
    public static final Codec<CopyNameFunction> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and((App)CopyNameFunction.NameSource.CODEC.fieldOf("source").forGetter((copyNameFunction) -> {
            return copyNameFunction.source;
        })).apply(instance, (BiFunction)(CopyNameFunction::new));
    });
    private final NameSource source;

    private CopyNameFunction(List<LootItemCondition> list, NameSource nameSource) {
        super(list);
        this.source = nameSource;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.COPY_NAME;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(this.source.param);
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Object object = lootContext.getParamOrNull(this.source.param);
        if (object instanceof Nameable nameable) {
            if (nameable.hasCustomName()) {
                itemStack.setHoverName(nameable.getDisplayName());
            }
        }

        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> copyName(NameSource nameSource) {
        return simpleBuilder((list) -> {
            return new CopyNameFunction(list, nameSource);
        });
    }

    public static enum NameSource implements StringRepresentable {
        THIS("this", LootContextParams.THIS_ENTITY),
        KILLER("killer", LootContextParams.KILLER_ENTITY),
        KILLER_PLAYER("killer_player", LootContextParams.LAST_DAMAGE_PLAYER),
        BLOCK_ENTITY("block_entity", LootContextParams.BLOCK_ENTITY);

        public static final Codec<NameSource> CODEC = StringRepresentable.fromEnum(NameSource::values);
        private final String name;
        final LootContextParam<?> param;

        private NameSource(String string, LootContextParam lootContextParam) {
            this.name = string;
            this.param = lootContextParam;
        }

        public String getSerializedName() {
            return this.name;
        }
    }
}

