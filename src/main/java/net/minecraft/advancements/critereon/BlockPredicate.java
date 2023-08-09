package net.minecraft.advancements.critereon;

import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public record BlockPredicate(Optional<TagKey<Block>> tag, Optional<HolderSet<Block>> blocks, Optional<StatePropertiesPredicate> properties, Optional<NbtPredicate> nbt) {
    private static final Codec<HolderSet<Block>> BLOCKS_CODEC;
    public static final Codec<BlockPredicate> CODEC;

    public BlockPredicate(Optional<TagKey<Block>> optional, Optional<HolderSet<Block>> optional2, Optional<StatePropertiesPredicate> optional3, Optional<NbtPredicate> optional4) {
        this.tag = optional;
        this.blocks = optional2;
        this.properties = optional3;
        this.nbt = optional4;
    }

    static Optional<BlockPredicate> of(Optional<TagKey<Block>> optional, Optional<HolderSet<Block>> optional2, Optional<StatePropertiesPredicate> optional3, Optional<NbtPredicate> optional4) {
        return optional.isEmpty() && optional2.isEmpty() && optional3.isEmpty() && optional4.isEmpty() ? Optional.empty() : Optional.of(new BlockPredicate(optional, optional2, optional3, optional4));
    }

    public boolean matches(ServerLevel serverLevel, BlockPos blockPos) {
        if (!serverLevel.isLoaded(blockPos)) {
            return false;
        } else {
            BlockState blockState = serverLevel.getBlockState(blockPos);
            if (this.tag.isPresent() && !blockState.is((TagKey)this.tag.get())) {
                return false;
            } else if (this.blocks.isPresent() && !blockState.is((HolderSet)this.blocks.get())) {
                return false;
            } else if (this.properties.isPresent() && !((StatePropertiesPredicate)this.properties.get()).matches(blockState)) {
                return false;
            } else {
                if (this.nbt.isPresent()) {
                    BlockEntity blockEntity = serverLevel.getBlockEntity(blockPos);
                    if (blockEntity == null || !((NbtPredicate)this.nbt.get()).matches((Tag)blockEntity.saveWithFullMetadata())) {
                        return false;
                    }
                }

                return true;
            }
        }
    }

    public Optional<TagKey<Block>> tag() {
        return this.tag;
    }

    public Optional<HolderSet<Block>> blocks() {
        return this.blocks;
    }

    public Optional<StatePropertiesPredicate> properties() {
        return this.properties;
    }

    public Optional<NbtPredicate> nbt() {
        return this.nbt;
    }

    static {
        BLOCKS_CODEC = BuiltInRegistries.BLOCK.holderByNameCodec().listOf().xmap(HolderSet::direct, (holderSet) -> {
            return holderSet.stream().toList();
        });
        CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.strictOptionalField(TagKey.codec(Registries.BLOCK), "tag").forGetter(BlockPredicate::tag), ExtraCodecs.strictOptionalField(BLOCKS_CODEC, "blocks").forGetter(BlockPredicate::blocks), ExtraCodecs.strictOptionalField(StatePropertiesPredicate.CODEC, "state").forGetter(BlockPredicate::properties), ExtraCodecs.strictOptionalField(NbtPredicate.CODEC, "nbt").forGetter(BlockPredicate::nbt)).apply(instance, (Function4)(BlockPredicate::new));
        });
    }

    public static class Builder {
        private Optional<HolderSet<Block>> blocks = Optional.empty();
        private Optional<TagKey<Block>> tag = Optional.empty();
        private Optional<StatePropertiesPredicate> properties = Optional.empty();
        private Optional<NbtPredicate> nbt = Optional.empty();

        private Builder() {
        }

        public static Builder block() {
            return new Builder();
        }

        public Builder of(Block... blocks) {
            this.blocks = Optional.of(HolderSet.direct(Block::builtInRegistryHolder, (Object[])blocks));
            return this;
        }

        public Builder of(Collection<Block> collection) {
            this.blocks = Optional.of(HolderSet.direct(Block::builtInRegistryHolder, collection));
            return this;
        }

        public Builder of(TagKey<Block> tagKey) {
            this.tag = Optional.of(tagKey);
            return this;
        }

        public Builder hasNbt(CompoundTag compoundTag) {
            this.nbt = Optional.of(new NbtPredicate(compoundTag));
            return this;
        }

        public Builder setProperties(StatePropertiesPredicate.Builder builder) {
            this.properties = builder.build();
            return this;
        }

        public Optional<BlockPredicate> build() {
            return BlockPredicate.of(this.tag, this.blocks, this.properties, this.nbt);
        }
    }
}

