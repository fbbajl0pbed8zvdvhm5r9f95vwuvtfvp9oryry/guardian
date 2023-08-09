package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class CopyBlockState extends LootItemConditionalFunction {
    public static final Codec<CopyBlockState> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and(instance.group(BuiltInRegistries.BLOCK.holderByNameCodec().fieldOf("block").forGetter((copyBlockState) -> {
            return copyBlockState.block;
        }), Codec.STRING.listOf().fieldOf("properties").forGetter((copyBlockState) -> {
            return copyBlockState.properties.stream().map(Property::getName).toList();
        }))).apply(instance, (Function3)(CopyBlockState::new));
    });
    private final Holder<Block> block;
    private final Set<Property<?>> properties;

    CopyBlockState(List<LootItemCondition> list, Holder<Block> holder, Set<Property<?>> set) {
        super(list);
        this.block = holder;
        this.properties = set;
    }

    private CopyBlockState(List<LootItemCondition> list, Holder<Block> holder, List<String> list2) {
        Stream var10003 = list2.stream();
        StateDefinition var10004 = ((Block)holder.value()).getStateDefinition();
        Objects.requireNonNull(var10004);
        this(list, holder, (Set)var10003.map(var10004::getProperty).filter(Objects::nonNull).collect(Collectors.toSet()));
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.COPY_STATE;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return ImmutableSet.of(LootContextParams.BLOCK_STATE);
    }

    protected ItemStack run(ItemStack itemStack, LootContext lootContext) {
        BlockState blockState = (BlockState)lootContext.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (blockState != null) {
            CompoundTag compoundTag = itemStack.getOrCreateTag();
            CompoundTag compoundTag3;
            if (compoundTag.contains("BlockStateTag", 10)) {
                compoundTag3 = compoundTag.getCompound("BlockStateTag");
            } else {
                compoundTag3 = new CompoundTag();
                compoundTag.put("BlockStateTag", compoundTag3);
            }

            Iterator var6 = this.properties.iterator();

            while(var6.hasNext()) {
                Property<?> property = (Property)var6.next();
                if (blockState.hasProperty(property)) {
                    compoundTag3.putString(property.getName(), serialize(blockState, property));
                }
            }
        }

        return itemStack;
    }

    public static Builder copyState(Block block) {
        return new Builder(block);
    }

    private static <T extends Comparable<T>> String serialize(BlockState blockState, Property<T> property) {
        T comparable = blockState.getValue(property);
        return property.getName(comparable);
    }

    public static class Builder extends LootItemConditionalFunction.Builder<Builder> {
        private final Holder<Block> block;
        private final ImmutableSet.Builder<Property<?>> properties = ImmutableSet.builder();

        Builder(Block block) {
            this.block = block.builtInRegistryHolder();
        }

        public Builder copy(Property<?> property) {
            if (!((Block)this.block.value()).getStateDefinition().getProperties().contains(property)) {
                throw new IllegalStateException("Property " + property + " is not present on block " + this.block);
            } else {
                this.properties.add((Object)property);
                return this;
            }
        }

        protected Builder getThis() {
            return this;
        }

        public LootItemFunction build() {
            return new CopyBlockState(this.getConditions(), this.block, this.properties.build());
        }
    }
}

