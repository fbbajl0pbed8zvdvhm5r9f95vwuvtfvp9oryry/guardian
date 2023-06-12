package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSyntaxException;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that sets the contents of a container such as a chest by setting the {@code BlocKEntityTag} of the stacks.
 * The contents are based on a list of loot pools.
 */
public class SetContainerContents extends LootItemConditionalFunction {
    final List<LootPoolEntryContainer> entries;
    final BlockEntityType<?> type;

    SetContainerContents(LootItemCondition[] conditions, BlockEntityType<?> type, List<LootPoolEntryContainer> entries) {
        super(conditions);
        this.type = type;
        this.entries = ImmutableList.copyOf(entries);
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_CONTENTS;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        if (stack.isEmpty()) {
            return stack;
        }

        NonNullList<ItemStack> nonNullList = NonNullList.create();
        this.entries
            .forEach(
                entryContainer -> entryContainer.expand(
                    context, entry -> entry.createItemStack(LootTable.createStackSplitter(context.getLevel(), nonNullList::add), context)
                )
            );
        CompoundTag compoundTag = new CompoundTag();
        ContainerHelper.saveAllItems(compoundTag, nonNullList);
        CompoundTag compoundTag2 = BlockItem.getBlockEntityData(stack);
        if (compoundTag2 == null) {
            compoundTag2 = compoundTag;
        } else {
            compoundTag2.merge(compoundTag);
        }

        BlockItem.setBlockEntityData(stack, this.type, compoundTag2);
        return stack;
    }

    /**
     * Validate that this object is used correctly according to the given ValidationContext.
     */
    @Override
    public void validate(ValidationContext context) {
        super.validate(context);

        for (int i = 0; i < this.entries.size(); i++) {
            this.entries.get(i).validate(context.forChild(".entry[" + i + "]"));
        }
    }

    public static SetContainerContents.Builder setContents(BlockEntityType<?> type) {
        return new SetContainerContents.Builder(type);
    }

    public static class Builder extends LootItemConditionalFunction.Builder<SetContainerContents.Builder> {
        private final List<LootPoolEntryContainer> entries = Lists.newArrayList();
        private final BlockEntityType<?> type;

        public Builder(BlockEntityType<?> type) {
            this.type = type;
        }

        protected SetContainerContents.Builder getThis() {
            return this;
        }

        public SetContainerContents.Builder withEntry(LootPoolEntryContainer.Builder<?> lootEntryBuilder) {
            this.entries.add(lootEntryBuilder.build());
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new SetContainerContents(this.getConditions(), this.type, this.entries);
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetContainerContents> {
        /**
         * Serialize the {@link SetContainerContents} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetContainerContents setContainerContents, JsonSerializationContext serializationContext) {
            super.serialize(json, setContainerContents, serializationContext);
            json.addProperty("type", BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(setContainerContents.type).toString());
            json.add("entries", serializationContext.serialize(setContainerContents.entries));
        }

        public SetContainerContents deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            LootPoolEntryContainer[] lootPoolEntryContainers = GsonHelper.getAsObject(object, "entries", deserializationContext, LootPoolEntryContainer[].class);
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(object, "type"));
            BlockEntityType<?> blockEntityType = BuiltInRegistries.BLOCK_ENTITY_TYPE
                .getOptional(resourceLocation)
                .orElseThrow(() -> new JsonSyntaxException("Unknown block entity type id '" + resourceLocation + "'"));
            return new SetContainerContents(conditions, blockEntityType, Arrays.asList(lootPoolEntryContainers));
        }
    }
}

