package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetNbtFunction extends LootItemConditionalFunction {
    public static final Codec<SetNbtFunction> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and((App)TagParser.AS_CODEC.fieldOf("tag").forGetter((setNbtFunction) -> {
            return setNbtFunction.tag;
        })).apply(instance, (BiFunction)(SetNbtFunction::new));
    });
    private final CompoundTag tag;

    private SetNbtFunction(List<LootItemCondition> list, CompoundTag compoundTag) {
        super(list);
        this.tag = compoundTag;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_NBT;
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        itemStack.getOrCreateTag().merge(this.tag);
        return itemStack;
    }

    /** @deprecated */
    @Deprecated
    public static LootItemConditionalFunction.Builder<?> setTag(CompoundTag compoundTag) {
        return simpleBuilder((list) -> {
            return new SetNbtFunction(list, compoundTag);
        });
    }
}

