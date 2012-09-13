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
        this.type = HitResult__Type.BLOCK;
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.face = var4;
        this.facePos = var5.pool.create(var5.x, var5.y, var5.z);
    }

    public HitResult(Entity var1) {
        this.type = HitResult__Type.ENTITY;
        this.entity = var1;
        this.facePos = var1.world.getVec3dPool().create(var1.x, var1.y, var1.z);
    }
}

