package net.minecraft.world.level.storage.loot.predicates;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public record LocationCheck(Optional<LocationPredicate> predicate, BlockPos offset) implements LootItemCondition {
    private static final MapCodec<BlockPos> OFFSET_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(ExtraCodecs.strictOptionalField(Codec.INT, "offsetX", 0).forGetter(Vec3i::getX), ExtraCodecs.strictOptionalField(Codec.INT, "offsetY", 0).forGetter(Vec3i::getY), ExtraCodecs.strictOptionalField(Codec.INT, "offsetZ", 0).forGetter(Vec3i::getZ)).apply(instance, (Function3)(BlockPos::new));
    });
    public static final Codec<LocationCheck> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ExtraCodecs.strictOptionalField(LocationPredicate.CODEC, "predicate").forGetter(LocationCheck::predicate), OFFSET_CODEC.forGetter(LocationCheck::offset)).apply(instance, (BiFunction)(LocationCheck::new));
    });

    public LocationCheck(Optional<LocationPredicate> optional, BlockPos blockPos) {
        this.predicate = optional;
        this.offset = blockPos;
    }

    public LootItemConditionType getType() {
        return LootItemConditions.LOCATION_CHECK;
    }

    public boolean test(LootContext lootContext) {
        Vec3 vec3 = (Vec3)lootContext.getParamOrNull(LootContextParams.ORIGIN);
        return vec3 != null && (this.predicate.isEmpty() || ((LocationPredicate)this.predicate.get()).matches(lootContext.getLevel(), vec3.x() + (double)this.offset.getX(), vec3.y() + (double)this.offset.getY(), vec3.z() + (double)this.offset.getZ()));
    }

    public static LootItemCondition.Builder checkLocation(LocationPredicate.Builder builder) {
        return () -> {
            return new LocationCheck(Optional.of(builder.build()), BlockPos.ZERO);
        };
    }

    public static LootItemCondition.Builder checkLocation(LocationPredicate.Builder builder, BlockPos blockPos) {
        return () -> {
            return new LocationCheck(Optional.of(builder.build()), blockPos);
        };
    }

    public Optional<LocationPredicate> predicate() {
        return this.predicate;
    }

    public BlockPos offset() {
        return this.offset;
    }
}

