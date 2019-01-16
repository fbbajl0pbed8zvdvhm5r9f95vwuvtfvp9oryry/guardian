package net.minecraft.world;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class BlockHitResult extends HitResult {
    private final Direction face;
    private final BlockPos pos;
    private final boolean miss;
    private final boolean inside;

    public static BlockHitResult miss(Vec3d vec3d, Direction direction, BlockPos blockPos) {
        return new BlockHitResult(true, vec3d, direction, blockPos, false);
    }

    public BlockHitResult(Vec3d vec3d, Direction direction, BlockPos blockPos, boolean bl) {
        this(false, vec3d, direction, blockPos, bl);
    }

    private BlockHitResult(boolean bl, Vec3d vec3d, Direction direction, BlockPos blockPos, boolean bl2) {
        super(vec3d);
        this.miss = bl;
        this.face = direction;
        this.pos = blockPos;
        this.inside = bl2;
    }

    public BlockHitResult withFace(Direction direction) {
        return new BlockHitResult(this.miss, this.facePos, direction, this.pos, this.inside);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Direction getFace() {
        return this.face;
    }

    @Override
    public HitResult.Type getType() {
        return this.miss ? HitResult.Type.MISS : HitResult.Type.BLOCK;
    }

    public boolean isInside() {
        return this.inside;
    }
}

