package net.minecraft.loot.function;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Set;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.context.LootContext;
import net.minecraft.util.Nameable;
import net.minecraft.util.context.ContextParameter;
import net.minecraft.util.dynamic.Codecs;

public class CopyNameLootFunction extends ConditionalLootFunction {
    private static final Codecs.IdMapper<String, CopyNameLootFunction.NameSource> SOURCES = new Codecs.IdMapper<>();
    public static final MapCodec<CopyNameLootFunction> CODEC;
    private final CopyNameLootFunction.NameSource source;

    private CopyNameLootFunction(List<LootCondition> conditions, CopyNameLootFunction.NameSource source) {
        super(conditions);
        this.source = source;
    }

    @Override
    public LootFunctionType<CopyNameLootFunction> getType() {
        return LootFunctionTypes.COPY_NAME;
    }

    @Override
    public Set<ContextParameter<?>> getAllowedParameters() {
        return Set.of(this.source.param);
    }

    @Override
    public ItemStack process(ItemStack stack, LootContext context) {
        if (context.get(this.source.param) instanceof Nameable nameable) {
            stack.set(DataComponentTypes.CUSTOM_NAME, nameable.getCustomName());
        }

        return stack;
    }

    public static ConditionalLootFunction.Builder<?> builder(CopyNameLootFunction.NameSource source) {
        return builder(conditions -> new CopyNameLootFunction(conditions, source));
    }

    static {
        for (LootContext.EntityReference entityReference : LootContext.EntityReference.values()) {
            SOURCES.put(entityReference.asString(), new CopyNameLootFunction.NameSource(entityReference.getParameter()));
        }

        for (LootContext.BlockEntityReference blockEntityReference : LootContext.BlockEntityReference.values()) {
            SOURCES.put(blockEntityReference.asString(), new CopyNameLootFunction.NameSource(blockEntityReference.getParameter()));
        }

        CODEC = RecordCodecBuilder.mapCodec(
            instance -> addConditionsField(instance)
                .and(SOURCES.getCodec(Codec.STRING).fieldOf("source").forGetter(function -> function.source))
                .apply(instance, CopyNameLootFunction::new)
        );
    }

    public record NameSource(ContextParameter<?> param) {
    }
}

