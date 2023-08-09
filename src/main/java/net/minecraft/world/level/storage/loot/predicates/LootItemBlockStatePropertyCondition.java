package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

public record LootItemBlockStatePropertyCondition(Holder<Block> block, Optional<StatePropertiesPredicate> properties) implements LootItemCondition {
    public static final Codec<LootItemBlockStatePropertyCondition> CODEC = ExtraCodecs.validate(RecordCodecBuilder.create((instance) -> {
        return instance.group(BuiltInRegistries.BLOCK.holderByNameCodec().fieldOf("block").forGetter(LootItemBlockStatePropertyCondition::block), ExtraCodecs.strictOptionalField(StatePropertiesPredicate.CODEC, "properties").forGetter(LootItemBlockStatePropertyCondition::properties)).apply(instance, (BiFunction)(LootItemBlockStatePropertyCondition::new));
    }), LootItemBlockStatePropertyCondition::validate);

    public LootItemBlockStatePropertyCondition(Holder<Block> holder, Optional<StatePropertiesPredicate> optional) {
        this.block = holder;
        this.properties = optional;
    }

    private static DataResult<LootItemBlockStatePropertyCondition> validate(LootItemBlockStatePropertyCondition lootItemBlockStatePropertyCondition) {
        return (DataResult)lootItemBlockStatePropertyCondition.properties().flatMap((statePropertiesPredicate) -> {
            return statePropertiesPredicate.checkState(((Block)lootItemBlockStatePropertyCondition.block().value()).getStateDefinition());
        }).map((string) -> {
            return DataResult.error(() -> {
                Holder var10000 = lootItemBlockStatePropertyCondition.block();
                return "Block " + var10000 + " has no property" + string;
            });
        }).orElse(DataResult.success(lootItemBlockStatePropertyCondition));
    }

    public LootItemConditionType getType() {
        return LootItemConditions.BLOCK_STATE_PROPERTY;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Set.of(LootContextParams.BLOCK_STATE);
    }

    public boolean test(LootContext lootContext) {
        BlockState blockState = (BlockState)lootContext.getParamOrNull(LootContextParams.BLOCK_STATE);
        return blockState != null && blockState.is(this.block) && (this.properties.isEmpty() || ((StatePropertiesPredicate)this.properties.get()).matches(blockState));
    }

    public static Builder hasBlockStateProperties(Block block) {
        return new Builder(block);
    }

    public Holder<Block> block() {
        return this.block;
    }

    public Optional<StatePropertiesPredicate> properties() {
        return this.properties;
    }

    public static class Builder implements LootItemCondition.Builder {
        private final Holder<Block> block;
        private Optional<StatePropertiesPredicate> properties = Optional.empty();

        public Builder(Block block) {
            this.block = block.builtInRegistryHolder();
        }

        public Builder setProperties(StatePropertiesPredicate.Builder builder) {
            this.properties = builder.build();
            return this;
        }

        public LootItemCondition build() {
            return new LootItemBlockStatePropertyCondition(this.block, this.properties);
        }
    }
}

