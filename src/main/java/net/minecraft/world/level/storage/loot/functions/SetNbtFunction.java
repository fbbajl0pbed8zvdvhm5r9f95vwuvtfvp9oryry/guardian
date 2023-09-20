package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that merges a given CompoundTag into the stack's NBT tag.
 */
public class SetNbtFunction extends LootItemConditionalFunction {
    public static final Codec<SetNbtFunction> CODEC = RecordCodecBuilder.create(
        instance -> commonFields(instance)
            .and(TagParser.AS_CODEC.fieldOf("tag").forGetter(setNbtFunction -> setNbtFunction.tag))
            .apply(instance, SetNbtFunction::new)
    );
    private final CompoundTag tag;

    private SetNbtFunction(List<LootItemCondition> conditions, CompoundTag tag) {
        super(conditions);
        this.tag = tag;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_NBT;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        stack.getOrCreateTag().merge(this.tag);
        return stack;
    }

    @Deprecated
    public static LootItemConditionalFunction.Builder<?> setTag(CompoundTag tag) {
        return simpleBuilder(list -> new SetNbtFunction(list, tag));
    }
}

