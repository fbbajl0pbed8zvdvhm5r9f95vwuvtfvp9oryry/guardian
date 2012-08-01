package net.minecraft.util.math;

public class Vec3i {
    public final int x;
    public final int y;
    public final int z;

    public Vec3i(int var1, int var2, int var3) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
    }

    public Vec3i(Vec3d var1) {
        this(MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z));
    }

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof Vec3i)) {
            return false;
        }

        Vec3i var2 = (Vec3i)var1;
        return var2.x == this.x && var2.y == this.y && var2.z == this.z;
    }

    @Override
    public int hashCode() {
        return this.x * 8976890 + this.y * 981131 + this.z;
    }
}

