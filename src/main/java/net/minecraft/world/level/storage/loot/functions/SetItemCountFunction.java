package net.minecraft.world.level.storage.loot.functions;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

public class SetItemCountFunction extends LootItemConditionalFunction {
    public static final Codec<SetItemCountFunction> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and(instance.group(NumberProviders.CODEC.fieldOf("count").forGetter((setItemCountFunction) -> {
            return setItemCountFunction.value;
        }), Codec.BOOL.fieldOf("add").orElse(false).forGetter((setItemCountFunction) -> {
            return setItemCountFunction.add;
        }))).apply(instance, (Function3)(SetItemCountFunction::new));
    });
    private final NumberProvider value;
    private final boolean add;

    private SetItemCountFunction(List<LootItemCondition> list, NumberProvider numberProvider, boolean bl) {
        super(list);
        this.value = numberProvider;
        this.add = bl;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_COUNT;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.value.getReferencedContextParams();
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        int i = this.add ? itemStack.getCount() : 0;
        itemStack.setCount(Mth.clamp(i + this.value.getInt(lootContext), 0, itemStack.getMaxStackSize()));
        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> setCount(NumberProvider numberProvider) {
        return simpleBuilder((list) -> {
            return new SetItemCountFunction(list, numberProvider, false);
        });
    }

    public static LootItemConditionalFunction.Builder<?> setCount(NumberProvider numberProvider, boolean bl) {
        return simpleBuilder((list) -> {
            return new SetItemCountFunction(list, numberProvider, bl);
        });
    }
}

