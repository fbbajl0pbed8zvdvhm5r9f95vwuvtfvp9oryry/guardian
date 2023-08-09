package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;

public class SequenceFunction implements LootItemFunction {
    public static final Codec<SequenceFunction> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(LootItemFunctions.CODEC.listOf().fieldOf("functions").forGetter((sequenceFunction) -> {
            return sequenceFunction.functions;
        })).apply(instance, (Function)(SequenceFunction::new));
    });
    public static final Codec<SequenceFunction> INLINE_CODEC;
    private final List<LootItemFunction> functions;
    private final BiFunction<ItemStack, LootContext, ItemStack> compositeFunction;

    private SequenceFunction(List<LootItemFunction> list) {
        this.functions = list;
        this.compositeFunction = LootItemFunctions.compose(list);
    }

    public static SequenceFunction of(List<LootItemFunction> list) {
        return new SequenceFunction(List.copyOf(list));
    }

    public ItemStack apply(ItemStack itemStack, LootContext lootContext) {
        return (ItemStack)this.compositeFunction.apply(itemStack, lootContext);
    }

    public void validate(ValidationContext validationContext) {
        LootItemFunction.super.validate(validationContext);

        for(int i = 0; i < this.functions.size(); ++i) {
            ((LootItemFunction)this.functions.get(i)).validate(validationContext.forChild(".function[" + i + "]"));
        }

    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.SEQUENCE;
    }

    static {
        INLINE_CODEC = LootItemFunctions.CODEC.listOf().xmap(SequenceFunction::new, (sequenceFunction) -> {
            return sequenceFunction.functions;
        });
    }
}

