package net.minecraft.util.hit;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class BlockHitResult {
    public HitResultType hitResult;
    public int x;
    public int y;
    public int z;
    public int side;
    public Vec3d pos;
    public Entity entity;

    public BlockHitResult(int var1, int var2, int var3, int var4, Vec3d var5) {
        this(var1, var2, var3, var4, var5, true);
    }

    public BlockHitResult(int var1, int var2, int var3, int var4, Vec3d var5, boolean var6) {
        this.hitResult = var6 ? HitResultType.BLOCK : HitResultType.MISS;
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.side = var4;
        this.pos = var5.field_22943.method_22408(var5.x, var5.y, var5.z);
    }

    public BlockHitResult(Entity var1) {
        this(var1, var1.world.method_22399().method_22408(var1.x, var1.y, var1.z));
    }

    public BlockHitResult(Entity var1, Vec3d var2) {
        this.hitResult = HitResultType.ENTITY;
        this.entity = var1;
        this.pos = var2;
    }

    @Override
    public String toString() {
        return "HitResult{type="
            + this.hitResult
            + ", x="
            + this.x
            + ", y="
            + this.y
            + ", z="
            + this.z
            + ", f="
            + this.side
            + ", pos="
            + this.pos
            + ", entity="
            + this.entity
            + '}';
    }
}

