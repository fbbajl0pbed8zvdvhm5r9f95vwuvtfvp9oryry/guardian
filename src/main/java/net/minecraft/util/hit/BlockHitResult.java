package net.minecraft.util.hit;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class BlockHitResult {
    private BlockPos blockPos;
    public HitResultType hitResult;
    public Direction direction;
    public Vec3d pos;
    public Entity entity;

    public BlockHitResult(Vec3d var1, Direction var2, BlockPos var3) {
        this(HitResultType.BLOCK, var1, var2, var3);
    }

    public BlockHitResult(Vec3d var1, Direction var2) {
        this(HitResultType.BLOCK, var1, var2, BlockPos.ORIGIN);
    }

    public BlockHitResult(Entity var1) {
        this(var1, new Vec3d(var1.x, var1.y, var1.z));
    }

    public BlockHitResult(HitResultType var1, Vec3d var2, Direction var3, BlockPos var4) {
        this.hitResult = var1;
        this.blockPos = var4;
        this.direction = var3;
        this.pos = new Vec3d(var2.x, var2.y, var2.z);
    }

    public BlockHitResult(Entity var1, Vec3d var2) {
        this.hitResult = HitResultType.ENTITY;
        this.entity = var1;
        this.pos = var2;
    }

    public BlockPos getBlockPos() {
        return this.blockPos;
    }

    @Override
    public String toString() {
        return "HitResult{type="
            + this.hitResult
            + ", blockpos="
            + this.blockPos
            + ", f="
            + this.direction
            + ", pos="
            + this.pos
            + ", entity="
            + this.entity
            + '}';
    }
}

