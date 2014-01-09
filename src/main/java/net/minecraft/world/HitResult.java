package net.minecraft.world;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class HitResult {
    private BlockPos pos;
    public HitResult__Type type;
    public Direction face;
    public Vec3d facePos;
    public Entity entity;

    public HitResult(Vec3d var1, Direction var2, BlockPos var3) {
        this(HitResult__Type.BLOCK, var1, var2, var3);
    }

    public HitResult(Vec3d var1, Direction var2) {
        this(HitResult__Type.BLOCK, var1, var2, BlockPos.ORIGIN);
    }

    public HitResult(Entity var1) {
        this(var1, new Vec3d(var1.x, var1.y, var1.z));
    }

    public HitResult(HitResult__Type var1, Vec3d var2, Direction var3, BlockPos var4) {
        this.type = var1;
        this.pos = var4;
        this.face = var3;
        this.facePos = new Vec3d(var2.x, var2.y, var2.z);
    }

    public HitResult(Entity var1, Vec3d var2) {
        this.type = HitResult__Type.ENTITY;
        this.entity = var1;
        this.facePos = var2;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    @Override
    public String toString() {
        return "HitResult{type=" + this.type + ", blockpos=" + this.pos + ", f=" + this.face + ", pos=" + this.facePos + ", entity=" + this.entity + '}';
    }
}

