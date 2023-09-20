package net.minecraft.world.level.storage.loot.functions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootDataId;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that sets the LootTable and optionally the loot table seed on the stack's {@code BlockEntityTag}. The effect of this is that containers such as chests will receive the given LootTable when placed.
 */
public class SetContainerLootTable extends LootItemConditionalFunction {
    public static final Codec<SetContainerLootTable> CODEC = RecordCodecBuilder.create(
        instance -> commonFields(instance)
            .and(
                instance.group(
                    ResourceLocation.CODEC.fieldOf("name").forGetter(setContainerLootTable -> setContainerLootTable.name),
                    ExtraCodecs.strictOptionalField(Codec.LONG, "seed", 0L).forGetter(setContainerLootTable -> setContainerLootTable.seed),
                    BuiltInRegistries.BLOCK_ENTITY_TYPE.holderByNameCodec().fieldOf("type").forGetter(setContainerLootTable -> setContainerLootTable.type)
                )
            )
            .apply(instance, SetContainerLootTable::new)
    );
    private final ResourceLocation name;
    private final long seed;
    private final Holder<BlockEntityType<?>> type;

    private SetContainerLootTable(List<LootItemCondition> conditions, ResourceLocation name, long seed, Holder<BlockEntityType<?>> type) {
        super(conditions);
        this.name = name;
        this.seed = seed;
        this.type = type;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_LOOT_TABLE;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (stack.isEmpty()) {
            return stack;
        }

        CompoundTag compoundTag = BlockItem.getBlockEntityData(stack);
        if (compoundTag == null) {
            compoundTag = new CompoundTag();
        }

        compoundTag.putString("LootTable", this.name.toString());
        if (this.seed != 0L) {
            compoundTag.putLong("LootTableSeed", this.seed);
        }

        BlockItem.setBlockEntityData(stack, this.type.value(), compoundTag);
        return stack;
    }

    /**
     * Validate that this object is used correctly according to the given ValidationContext.
     */
    @Override
    public void validate(ValidationContext context) {
        super.validate(context);
        LootDataId<LootTable> lootDataId = new LootDataId<>(LootDataType.TABLE, this.name);
        if (context.resolver().getElementOptional(lootDataId).isEmpty()) {
            context.reportProblem("Missing loot table used for container: " + this.name);
        }
    }

    public static LootItemConditionalFunction.Builder<?> withLootTable(BlockEntityType<?> type, ResourceLocation name) {
        return simpleBuilder(list -> new SetContainerLootTable(list, name, 0L, type.builtInRegistryHolder()));
    }

    public static LootItemConditionalFunction.Builder<?> withLootTable(BlockEntityType<?> type, ResourceLocation name, long seed) {
        return simpleBuilder(list -> new SetContainerLootTable(list, name, seed, type.builtInRegistryHolder()));
    }
}

