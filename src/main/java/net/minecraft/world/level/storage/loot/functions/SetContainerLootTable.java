package net.minecraft.world.level.storage.loot.functions;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that sets the LootTable and optionally the loot table seed on the stack's {@code BlockEntityTag}. The effect of this is that containers such as chests will receive the given LootTable when placed.
 */
public class SetContainerLootTable extends LootItemConditionalFunction {
    final ResourceLocation name;
    final long seed;

    SetContainerLootTable(LootItemCondition[] conditions, ResourceLocation lootTableId, long lootTableSeed) {
        super(conditions);
        this.name = lootTableId;
        this.seed = lootTableSeed;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_LOOT_TABLE;
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (stack.isEmpty()) {
            return stack;
        }

        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("LootTable", this.name.toString());
        if (this.seed != 0L) {
            compoundTag.putLong("LootTableSeed", this.seed);
        }

        stack.getOrCreateTag().put("BlockEntityTag", compoundTag);
        return stack;
    }

    @Override
    public void validate(ValidationContext context) {
        if (context.hasVisitedTable(this.name)) {
            context.reportProblem("Table " + this.name + " is recursively called");
        } else {
            super.validate(context);
            LootTable lootTable = context.resolveLootTable(this.name);
            if (lootTable == null) {
                context.reportProblem("Unknown loot table called " + this.name);
            } else {
                lootTable.validate(context.enterTable("->{" + this.name + "}", this.name));
            }
        }
    }

    public static LootItemConditionalFunction.Builder<?> withLootTable(ResourceLocation lootTableId) {
        return simpleBuilder(lootItemConditions -> new SetContainerLootTable(lootItemConditions, lootTableId, 0L));
    }

    public static LootItemConditionalFunction.Builder<?> withLootTable(ResourceLocation lootTableId, long lootTableSeed) {
        return simpleBuilder(lootItemConditions -> new SetContainerLootTable(lootItemConditions, lootTableId, lootTableSeed));
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetContainerLootTable> {
        public void serialize(JsonObject jsonObject, SetContainerLootTable setContainerLootTable, JsonSerializationContext jsonSerializationContext) {
            super.serialize(jsonObject, setContainerLootTable, jsonSerializationContext);
            jsonObject.addProperty("name", setContainerLootTable.name.toString());
            if (setContainerLootTable.seed != 0L) {
                jsonObject.addProperty("seed", setContainerLootTable.seed);
            }
        }

        public SetContainerLootTable deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(object, "name"));
            long l = GsonHelper.getAsLong(object, "seed", 0L);
            return new SetContainerLootTable(conditions, resourceLocation, l);
        }
    }
}

