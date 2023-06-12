package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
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
    final ResourceLocation name;
    final long seed;
    final BlockEntityType<?> type;

    SetContainerLootTable(LootItemCondition[] conditions, ResourceLocation name, long seed, BlockEntityType<?> type) {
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

        BlockItem.setBlockEntityData(stack, this.type, compoundTag);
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
        return simpleBuilder(conditions -> new SetContainerLootTable(conditions, name, 0L, type));
    }

    public static LootItemConditionalFunction.Builder<?> withLootTable(BlockEntityType<?> type, ResourceLocation name, long seed) {
        return simpleBuilder(conditions -> new SetContainerLootTable(conditions, name, seed, type));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetContainerLootTable> {
        /**
         * Serialize the {@link SetContainerLootTable} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetContainerLootTable setContainerLootTable, JsonSerializationContext serializationContext) {
            super.serialize(json, setContainerLootTable, serializationContext);
            json.addProperty("name", setContainerLootTable.name.toString());
            json.addProperty("type", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(setContainerLootTable.type).toString());
            if (setContainerLootTable.seed != 0L) {
                json.addProperty("seed", setContainerLootTable.seed);
            }
        }

        public SetContainerLootTable deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(object, "name"));
            long l = GsonHelper.getAsLong(object, "seed", 0L);
            ResourceLocation resourceLocation2 = new ResourceLocation(GsonHelper.getAsString(object, "type"));
            BlockEntityType<?> blockEntityType = BuiltInRegistries.BLOCK_ENTITY_TYPE
                .getOptional(resourceLocation2)
                .orElseThrow(() -> new JsonSyntaxException("Unknown block entity type id '" + resourceLocation2 + "'"));
            return new SetContainerLootTable(conditions, resourceLocation, l, blockEntityType);
        }
    }
}

