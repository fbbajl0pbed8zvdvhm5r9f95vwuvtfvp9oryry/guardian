package net.minecraft.util.math;

import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtList;

public class Rotation {
    protected final float pitch;
    protected final float yaw;
    protected final float roll;

    public Rotation(float f, float g, float h) {
        this.pitch = f;
        this.yaw = g;
        this.roll = h;
    }

    public Rotation(NbtList nbtList) {
        this.pitch = nbtList.getFloat(0);
        this.yaw = nbtList.getFloat(1);
        this.roll = nbtList.getFloat(2);
    }

    public NbtList toNbt() {
        NbtList nbtList = new NbtList();
        nbtList.addElement(new NbtFloat(this.pitch));
        nbtList.addElement(new NbtFloat(this.yaw));
        nbtList.addElement(new NbtFloat(this.roll));
        return nbtList;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Rotation)) {
            return false;
        }

        Rotation rotation = (Rotation)object;
        return this.pitch == rotation.pitch && this.yaw == rotation.yaw && this.roll == rotation.roll;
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

