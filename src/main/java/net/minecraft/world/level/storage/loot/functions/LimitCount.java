package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.IntRange;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class LimitCount extends LootItemConditionalFunction {
    public static final Codec<LimitCount> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and((App)IntRange.CODEC.fieldOf("limit").forGetter((limitCount) -> {
            return limitCount.limiter;
        })).apply(instance, (BiFunction)(LimitCount::new));
    });
    private final IntRange limiter;

    private LimitCount(List<LootItemCondition> list, IntRange intRange) {
        super(list);
        this.limiter = intRange;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.LIMIT_COUNT;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.limiter.getReferencedContextParams();
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        int i = this.limiter.clamp(lootContext, itemStack.getCount());
        itemStack.setCount(i);
        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> limitCount(IntRange intRange) {
        return simpleBuilder((list) -> {
            return new LimitCount(list, intRange);
        });
    }
}

