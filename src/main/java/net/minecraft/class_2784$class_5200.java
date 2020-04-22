package net.minecraft;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.border.WorldBorder;

public class class_2784$class_5200 {
    private final double field_24123;
    private final double field_24124;
    private final double field_24125;
    private final double field_24126;
    private final int field_24127;
    private final int field_24128;
    private final double field_24129;
    private final long field_24130;
    private final double field_24131;

    private class_2784$class_5200(double d, double e, double f, double g, int i, int j, double h, long l, double k) {
        this.field_24123 = d;
        this.field_24124 = e;
        this.field_24125 = f;
        this.field_24126 = g;
        this.field_24127 = i;
        this.field_24128 = j;
        this.field_24129 = h;
        this.field_24130 = l;
        this.field_24131 = k;
    }

    private class_2784$class_5200(WorldBorder worldBorder) {
        this.field_24123 = worldBorder.getCenterX();
        this.field_24124 = worldBorder.getCenterZ();
        this.field_24125 = worldBorder.getDamagePerBlock();
        this.field_24126 = worldBorder.getBuffer();
        this.field_24127 = worldBorder.getWarningBlocks();
        this.field_24128 = worldBorder.getWarningTime();
        this.field_24129 = worldBorder.getSize();
        this.field_24130 = worldBorder.getTargetRemainingTime();
        this.field_24131 = worldBorder.getTargetSize();
    }

    public double method_27356() {
        return this.field_24123;
    }

    public double method_27359() {
        return this.field_24124;
    }

    public double method_27360() {
        return this.field_24125;
    }

    public double method_27361() {
        return this.field_24126;
    }

    public int method_27362() {
        return this.field_24127;
    }

    public int method_27363() {
        return this.field_24128;
    }

    public double method_27364() {
        return this.field_24129;
    }

    public long method_27365() {
        return this.field_24130;
    }

    public double method_27366() {
        return this.field_24131;
    }

    public static class_2784$class_5200 method_27358(CompoundTag compoundTag, class_2784$class_5200 lvt1) {
        double d = lvt1.field_24123;
        double e = lvt1.field_24124;
        double f = lvt1.field_24129;
        long l = lvt1.field_24130;
        double g = lvt1.field_24131;
        double h = lvt1.field_24126;
        double i = lvt1.field_24125;
        int j = lvt1.field_24127;
        int k = lvt1.field_24128;
        if (compoundTag.contains("BorderCenterX", 99)) {
            d = compoundTag.getDouble("BorderCenterX");
        }

        if (compoundTag.contains("BorderCenterZ", 99)) {
            e = compoundTag.getDouble("BorderCenterZ");
        }

        if (compoundTag.contains("BorderSize", 99)) {
            f = compoundTag.getDouble("BorderSize");
        }

        if (compoundTag.contains("BorderSizeLerpTime", 99)) {
            l = compoundTag.getLong("BorderSizeLerpTime");
        }

        if (compoundTag.contains("BorderSizeLerpTarget", 99)) {
            g = compoundTag.getDouble("BorderSizeLerpTarget");
        }

        if (compoundTag.contains("BorderSafeZone", 99)) {
            h = compoundTag.getDouble("BorderSafeZone");
        }

        if (compoundTag.contains("BorderDamagePerBlock", 99)) {
            i = compoundTag.getDouble("BorderDamagePerBlock");
        }

        if (compoundTag.contains("BorderWarningBlocks", 99)) {
            j = compoundTag.getInt("BorderWarningBlocks");
        }

        if (compoundTag.contains("BorderWarningTime", 99)) {
            k = compoundTag.getInt("BorderWarningTime");
        }

        return new class_2784$class_5200(d, e, i, h, j, k, f, l, g);
    }

    public void method_27357(CompoundTag compoundTag) {
        compoundTag.putDouble("BorderCenterX", this.field_24123);
        compoundTag.putDouble("BorderCenterZ", this.field_24124);
        compoundTag.putDouble("BorderSize", this.field_24129);
        compoundTag.putLong("BorderSizeLerpTime", this.field_24130);
        compoundTag.putDouble("BorderSafeZone", this.field_24126);
        compoundTag.putDouble("BorderDamagePerBlock", this.field_24125);
        compoundTag.putDouble("BorderSizeLerpTarget", this.field_24131);
        compoundTag.putDouble("BorderWarningBlocks", this.field_24127);
        compoundTag.putDouble("BorderWarningTime", this.field_24128);
    }
}

