package net.minecraft.world;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class HitResult {
    private BlockPos pos;
    public HitResult.Type type;
    public Direction face;
    public Vec3d facePos;
    public Entity entity;

    public HitResult(Vec3d vec3d, Direction direction, BlockPos blockPos) {
        this(HitResult.Type.BLOCK, vec3d, direction, blockPos);
    }

    public HitResult(Vec3d vec3d, Direction direction) {
        this(HitResult.Type.BLOCK, vec3d, direction, BlockPos.ORIGIN);
    }

    public HitResult(Entity entity) {
        this(entity, new Vec3d(entity.x, entity.y, entity.z));
    }

    public HitResult(HitResult.Type type, Vec3d vec3d, Direction direction, BlockPos blockPos) {
        this.type = type;
        this.pos = blockPos;
        this.face = direction;
        this.facePos = new Vec3d(vec3d.x, vec3d.y, vec3d.z);
    }

    public HitResult(Entity entity, Vec3d vec3d) {
        this.type = HitResult.Type.ENTITY;
        this.entity = entity;
        this.facePos = vec3d;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    @Override
    public String toString() {
        return "HitResult{type=" + this.type + ", blockpos=" + this.pos + ", f=" + this.face + ", pos=" + this.facePos + ", entity=" + this.entity + '}';
    }

    public enum Type {
        MISS,
        BLOCK,
        ENTITY;
    }
}

