package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntries;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that sets the contents of a container such as a chest by setting the {@code BlocKEntityTag} of the stacks.
 * The contents are based on a list of loot pools.
 */
public class SetContainerContents extends LootItemConditionalFunction {
    public static final Codec<SetContainerContents> CODEC = RecordCodecBuilder.create(
        instance -> commonFields(instance)
            .and(
                instance.group(
                    BuiltInRegistries.BLOCK_ENTITY_TYPE.holderByNameCodec().fieldOf("type").forGetter(setContainerContents -> setContainerContents.type),
                    LootPoolEntries.CODEC.listOf().fieldOf("entries").forGetter(setContainerContents -> setContainerContents.entries)
                )
            )
            .apply(instance, SetContainerContents::new)
    );
    private final Holder<BlockEntityType<?>> type;
    private final List<LootPoolEntryContainer> entries;

    SetContainerContents(List<LootItemCondition> conditions, Holder<BlockEntityType<?>> type, List<LootPoolEntryContainer> entries) {
        super(conditions);
        this.type = type;
        this.entries = List.copyOf(entries);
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
                lootPoolEntryContainer -> lootPoolEntryContainer.expand(
                    context, lootPoolEntry -> lootPoolEntry.createItemStack(LootTable.createStackSplitter(context.getLevel(), nonNullList::add), context)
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

        BlockItem.setBlockEntityData(stack, this.type.value(), compoundTag2);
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
        private final ImmutableList.Builder<LootPoolEntryContainer> entries = ImmutableList.builder();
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
            return new SetContainerContents(this.getConditions(), this.type.builtInRegistryHolder(), this.entries.build());
        }
    }
}

