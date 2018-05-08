package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_1743393;

public class SkeletonSplitFix extends C_1743393 {
    public SkeletonSplitFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntitySkeletonSplitFix";
    }

    @Override
    protected String m_1505701(String string, NbtCompound nbtCompound) {
        if (Objects.equals(string, "Skeleton")) {
            int i = nbtCompound.getInt("SkeletonType");
            if (i == 1) {
                return "WitherSkeleton";
            }

            if (i == 2) {
                return "Stray";
            }
        }

        return string;
    }
}

