package net.minecraft.advancements.critereon;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function8;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.levelgen.structure.Structure;

public record LocationPredicate(Optional<PositionPredicate> position, Optional<ResourceKey<Biome>> biome, Optional<ResourceKey<Structure>> structure, Optional<ResourceKey<Level>> dimension, Optional<Boolean> smokey, Optional<LightPredicate> light, Optional<BlockPredicate> block, Optional<FluidPredicate> fluid) {
    public static final Codec<LocationPredicate> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ExtraCodecs.strictOptionalField(LocationPredicate.PositionPredicate.CODEC, "position").forGetter(LocationPredicate::position), ExtraCodecs.strictOptionalField(ResourceKey.codec(Registries.BIOME), "biome").forGetter(LocationPredicate::biome), ExtraCodecs.strictOptionalField(ResourceKey.codec(Registries.STRUCTURE), "structure").forGetter(LocationPredicate::structure), ExtraCodecs.strictOptionalField(ResourceKey.codec(Registries.DIMENSION), "dimension").forGetter(LocationPredicate::dimension), ExtraCodecs.strictOptionalField(Codec.BOOL, "smokey").forGetter(LocationPredicate::smokey), ExtraCodecs.strictOptionalField(LightPredicate.CODEC, "light").forGetter(LocationPredicate::light), ExtraCodecs.strictOptionalField(BlockPredicate.CODEC, "block").forGetter(LocationPredicate::block), ExtraCodecs.strictOptionalField(FluidPredicate.CODEC, "fluid").forGetter(LocationPredicate::fluid)).apply(instance, (Function8)(LocationPredicate::new));
    });

    public LocationPredicate(Optional<PositionPredicate> optional, Optional<ResourceKey<Biome>> optional2, Optional<ResourceKey<Structure>> optional3, Optional<ResourceKey<Level>> optional4, Optional<Boolean> optional5, Optional<LightPredicate> optional6, Optional<BlockPredicate> optional7, Optional<FluidPredicate> optional8) {
        this.position = optional;
        this.biome = optional2;
        this.structure = optional3;
        this.dimension = optional4;
        this.smokey = optional5;
        this.light = optional6;
        this.block = optional7;
        this.fluid = optional8;
    }

    private static Optional<LocationPredicate> of(Optional<PositionPredicate> optional, Optional<ResourceKey<Biome>> optional2, Optional<ResourceKey<Structure>> optional3, Optional<ResourceKey<Level>> optional4, Optional<Boolean> optional5, Optional<LightPredicate> optional6, Optional<BlockPredicate> optional7, Optional<FluidPredicate> optional8) {
        return optional.isEmpty() && optional2.isEmpty() && optional3.isEmpty() && optional4.isEmpty() && optional5.isEmpty() && optional6.isEmpty() && optional7.isEmpty() && optional8.isEmpty() ? Optional.empty() : Optional.of(new LocationPredicate(optional, optional2, optional3, optional4, optional5, optional6, optional7, optional8));
    }

    public boolean matches(ServerLevel serverLevel, double d, double e, double f) {
        if (this.position.isPresent() && !((PositionPredicate)this.position.get()).matches(d, e, f)) {
            return false;
        } else if (this.dimension.isPresent() && this.dimension.get() != serverLevel.dimension()) {
            return false;
        } else {
            BlockPos blockPos = BlockPos.containing(d, e, f);
            boolean bl = serverLevel.isLoaded(blockPos);
            if (!this.biome.isPresent() || bl && serverLevel.getBiome(blockPos).is((ResourceKey)this.biome.get())) {
                if (this.structure.isPresent() && (!bl || !serverLevel.structureManager().getStructureWithPieceAt(blockPos, (ResourceKey)this.structure.get()).isValid())) {
                    return false;
                } else if (!this.smokey.isPresent() || bl && (Boolean)this.smokey.get() == CampfireBlock.isSmokeyPos(serverLevel, blockPos)) {
                    if (this.light.isPresent() && !((LightPredicate)this.light.get()).matches(serverLevel, blockPos)) {
                        return false;
                    } else if (this.block.isPresent() && !((BlockPredicate)this.block.get()).matches(serverLevel, blockPos)) {
                        return false;
                    } else {
                        return !this.fluid.isPresent() || ((FluidPredicate)this.fluid.get()).matches(serverLevel, blockPos);
                    }
                } else {
                    return false;
                }
            } else {
                return false;
            }
        }
    }

    public JsonElement serializeToJson() {
        return (JsonElement)Util.getOrThrow(CODEC.encodeStart(JsonOps.INSTANCE, this), IllegalStateException::new);
    }

    public static Optional<LocationPredicate> fromJson(@Nullable JsonElement jsonElement) {
        return jsonElement != null && !jsonElement.isJsonNull() ? Optional.of((LocationPredicate)Util.getOrThrow(CODEC.parse(JsonOps.INSTANCE, jsonElement), JsonParseException::new)) : Optional.empty();
    }

    public Optional<PositionPredicate> position() {
        return this.position;
    }

    public Optional<ResourceKey<Biome>> biome() {
        return this.biome;
    }

    public Optional<ResourceKey<Structure>> structure() {
        return this.structure;
    }

    public Optional<ResourceKey<Level>> dimension() {
        return this.dimension;
    }

    public Optional<Boolean> smokey() {
        return this.smokey;
    }

    public Optional<LightPredicate> light() {
        return this.light;
    }

    public Optional<BlockPredicate> block() {
        return this.block;
    }

    public Optional<FluidPredicate> fluid() {
        return this.fluid;
    }

    private static record PositionPredicate(MinMaxBounds.Doubles x, MinMaxBounds.Doubles y, MinMaxBounds.Doubles z) {
        public static final Codec<PositionPredicate> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.strictOptionalField(MinMaxBounds.Doubles.CODEC, "x", MinMaxBounds.Doubles.ANY).forGetter(PositionPredicate::x), ExtraCodecs.strictOptionalField(MinMaxBounds.Doubles.CODEC, "y", MinMaxBounds.Doubles.ANY).forGetter(PositionPredicate::y), ExtraCodecs.strictOptionalField(MinMaxBounds.Doubles.CODEC, "z", MinMaxBounds.Doubles.ANY).forGetter(PositionPredicate::z)).apply(instance, (Function3)(PositionPredicate::new));
        });

        private PositionPredicate(MinMaxBounds.Doubles doubles, MinMaxBounds.Doubles doubles2, MinMaxBounds.Doubles doubles3) {
            this.x = doubles;
            this.y = doubles2;
            this.z = doubles3;
        }

        static Optional<PositionPredicate> of(MinMaxBounds.Doubles doubles, MinMaxBounds.Doubles doubles2, MinMaxBounds.Doubles doubles3) {
            return doubles.isAny() && doubles2.isAny() && doubles3.isAny() ? Optional.empty() : Optional.of(new PositionPredicate(doubles, doubles2, doubles3));
        }

        public boolean matches(double d, double e, double f) {
            return this.x.matches(d) && this.y.matches(e) && this.z.matches(f);
        }

        public MinMaxBounds.Doubles x() {
            return this.x;
        }

        public MinMaxBounds.Doubles y() {
            return this.y;
        }

        public MinMaxBounds.Doubles z() {
            return this.z;
        }
    }

    public static class Builder {
        private MinMaxBounds.Doubles x;
        private MinMaxBounds.Doubles y;
        private MinMaxBounds.Doubles z;
        private Optional<ResourceKey<Biome>> biome;
        private Optional<ResourceKey<Structure>> structure;
        private Optional<ResourceKey<Level>> dimension;
        private Optional<Boolean> smokey;
        private Optional<LightPredicate> light;
        private Optional<BlockPredicate> block;
        private Optional<FluidPredicate> fluid;

        public Builder() {
            this.x = MinMaxBounds.Doubles.ANY;
            this.y = MinMaxBounds.Doubles.ANY;
            this.z = MinMaxBounds.Doubles.ANY;
            this.biome = Optional.empty();
            this.structure = Optional.empty();
            this.dimension = Optional.empty();
            this.smokey = Optional.empty();
            this.light = Optional.empty();
            this.block = Optional.empty();
            this.fluid = Optional.empty();
        }

        public static Builder location() {
            return new Builder();
        }

        public static Builder inBiome(ResourceKey<Biome> resourceKey) {
            return location().setBiome(resourceKey);
        }

        public static Builder inDimension(ResourceKey<Level> resourceKey) {
            return location().setDimension(resourceKey);
        }

        public static Builder inStructure(ResourceKey<Structure> resourceKey) {
            return location().setStructure(resourceKey);
        }

        public static Builder atYLocation(MinMaxBounds.Doubles doubles) {
            return location().setY(doubles);
        }

        public Builder setX(MinMaxBounds.Doubles doubles) {
            this.x = doubles;
            return this;
        }

        public Builder setY(MinMaxBounds.Doubles doubles) {
            this.y = doubles;
            return this;
        }

        public Builder setZ(MinMaxBounds.Doubles doubles) {
            this.z = doubles;
            return this;
        }

        public Builder setBiome(ResourceKey<Biome> resourceKey) {
            this.biome = Optional.of(resourceKey);
            return this;
        }

        public Builder setStructure(ResourceKey<Structure> resourceKey) {
            this.structure = Optional.of(resourceKey);
            return this;
        }

        public Builder setDimension(ResourceKey<Level> resourceKey) {
            this.dimension = Optional.of(resourceKey);
            return this;
        }

        public Builder setLight(LightPredicate.Builder builder) {
            this.light = Optional.of(builder.build());
            return this;
        }

        public Builder setBlock(BlockPredicate.Builder builder) {
            this.block = Optional.of(builder.build());
            return this;
        }

        public Builder setFluid(FluidPredicate.Builder builder) {
            this.fluid = Optional.of(builder.build());
            return this;
        }

        public Builder setSmokey(boolean bl) {
            this.smokey = Optional.of(bl);
            return this;
        }

        public LocationPredicate build() {
            Optional<PositionPredicate> optional = LocationPredicate.PositionPredicate.of(this.x, this.y, this.z);
            return new LocationPredicate(optional, this.biome, this.structure, this.dimension, this.smokey, this.light, this.block, this.fluid);
        }
    }
}

