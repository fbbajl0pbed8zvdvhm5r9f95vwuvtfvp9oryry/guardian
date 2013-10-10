package net.minecraft.world;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class HitResult {
    public HitResult__Type type;
    public int x;
    public int y;
    public int z;
    public int face;
    public Vec3d facePos;
    public Entity entity;

    public HitResult(int var1, int var2, int var3, int var4, Vec3d var5) {
        this(var1, var2, var3, var4, var5, true);
    }

    public HitResult(int var1, int var2, int var3, int var4, Vec3d var5, boolean var6) {
        this.type = var6 ? HitResult__Type.BLOCK : HitResult__Type.MISS;
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.face = var4;
        this.facePos = var5.pool.create(var5.x, var5.y, var5.z);
    }

    public HitResult(Entity var1) {
        this(var1, var1.world.getVec3dPool().create(var1.x, var1.y, var1.z));
    }

    public HitResult(Entity var1, Vec3d var2) {
        this.type = HitResult__Type.ENTITY;
        this.entity = var1;
        this.facePos = var2;
    }

    @Override
    public String toString() {
        return "HitResult{type="
            + this.type
            + ", x="
            + this.x
            + ", y="
            + this.y
            + ", z="
            + this.z
            + ", f="
            + this.face
            + ", pos="
            + this.facePos
            + ", entity="
            + this.entity
            + '}';
    }
}

