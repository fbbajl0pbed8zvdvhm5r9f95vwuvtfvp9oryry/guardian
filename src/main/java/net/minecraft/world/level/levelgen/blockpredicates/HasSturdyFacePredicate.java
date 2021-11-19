package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.WorldGenLevel;

public class HasSturdyFacePredicate implements BlockPredicate {
    private final Vec3i offset;
    private final Direction direction;
    public static final Codec<HasSturdyFacePredicate> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Vec3i.offsetCodec(16).optionalFieldOf("offset", Vec3i.ZERO).forGetter((hasSturdyFacePredicate) -> {
            return hasSturdyFacePredicate.offset;
        }), Direction.CODEC.fieldOf("direction").forGetter((hasSturdyFacePredicate) -> {
            return hasSturdyFacePredicate.direction;
        })).apply(instance, (BiFunction)(HasSturdyFacePredicate::new));
    });

    public HasSturdyFacePredicate(Vec3i vec3i, Direction direction) {
        this.offset = vec3i;
        this.direction = direction;
    }

    public boolean test(WorldGenLevel worldGenLevel, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.offset(this.offset);
        return worldGenLevel.getBlockState(blockPos2).isFaceSturdy(worldGenLevel, blockPos2, this.direction);
    }

    public BlockPredicateType<?> type() {
        return BlockPredicateType.HAS_STURDY_FACE;
    }
}

