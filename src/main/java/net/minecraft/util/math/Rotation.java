package net.minecraft.util.math;

import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;

public class Rotation {
    protected final float pitch;
    protected final float yaw;
    protected final float roll;

    public Rotation(float var1, float var2, float var3) {
        this.pitch = var1;
        this.yaw = var2;
        this.roll = var3;
    }

    public Rotation(NbtList var1) {
        this.pitch = var1.getFloat(0);
        this.yaw = var1.getFloat(1);
        this.roll = var1.getFloat(2);
    }

    public NbtList toNbt() {
        NbtList var1 = new NbtList();
        var1.addElement(new NbtFloat(this.pitch));
        var1.addElement(new NbtFloat(this.yaw));
        var1.addElement(new NbtFloat(this.roll));
        return var1;
    }

    @Override
    public boolean equals(Object var1) {
        if (!(var1 instanceof Rotation)) {
            return false;
        }

        Rotation var2 = (Rotation)var1;
        return this.pitch == var2.pitch && this.yaw == var2.yaw && this.roll == var2.roll;
    }

    public float getPitch() {
        return this.pitch;
    }

    public float getYaw() {
        return this.yaw;
    }

    public float getRoll() {
        return this.roll;
    }
}

