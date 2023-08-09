package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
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

public class SetContainerContents extends LootItemConditionalFunction {
    public static final Codec<SetContainerContents> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and(instance.group(BuiltInRegistries.BLOCK_ENTITY_TYPE.holderByNameCodec().fieldOf("type").forGetter((setContainerContents) -> {
            return setContainerContents.type;
        }), LootPoolEntries.CODEC.listOf().fieldOf("entries").forGetter((setContainerContents) -> {
            return setContainerContents.entries;
        }))).apply(instance, (Function3)(SetContainerContents::new));
    });
    private final Holder<BlockEntityType<?>> type;
    private final List<LootPoolEntryContainer> entries;

    SetContainerContents(List<LootItemCondition> list, Holder<BlockEntityType<?>> holder, List<LootPoolEntryContainer> list2) {
        super(list);
        this.type = holder;
        this.entries = List.copyOf(list2);
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_CONTENTS;
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.isEmpty()) {
            return itemStack;
        } else {
            NonNullList<ItemStack> nonNullList = NonNullList.create();
            this.entries.forEach((lootPoolEntryContainer) -> {
                lootPoolEntryContainer.expand(lootContext, (lootPoolEntry) -> {
                    ServerLevel var10001 = lootContext.getLevel();
                    Objects.requireNonNull(nonNullList);
                    lootPoolEntry.createItemStack(LootTable.createStackSplitter(var10001, nonNullList::add), lootContext);
                });
            });
            CompoundTag compoundTag = new CompoundTag();
            ContainerHelper.saveAllItems(compoundTag, nonNullList);
            CompoundTag compoundTag2 = BlockItem.getBlockEntityData(itemStack);
            if (compoundTag2 == null) {
                compoundTag2 = compoundTag;
            } else {
                compoundTag2.merge(compoundTag);
            }

            BlockItem.setBlockEntityData(itemStack, (BlockEntityType)this.type.value(), compoundTag2);
            return itemStack;
        }
    }

    public void validate(ValidationContext validationContext) {
        super.validate(validationContext);

        for(int i = 0; i < this.entries.size(); ++i) {
            ((LootPoolEntryContainer)this.entries.get(i)).validate(validationContext.forChild(".entry[" + i + "]"));
        }

    }

    public static Builder setContents(BlockEntityType<?> blockEntityType) {
        return new Builder(blockEntityType);
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final ImmutableList.Builder<LootPoolEntryContainer> entries = ImmutableList.builder();
        private final BlockEntityType<?> type;

        public Builder(BlockEntityType<?> blockEntityType) {
            this.type = blockEntityType;
        }

        protected Builder getThis() {
            return this;
        }

        public Builder withEntry(LootPoolEntryContainer.Builder<?> builder) {
            this.entries.add((Object)builder.build());
            return this;
        }

        public LootItemFunction build() {
            return new SetContainerContents(this.getConditions(), this.type.builtInRegistryHolder(), this.entries.build());
        }
    }
}

