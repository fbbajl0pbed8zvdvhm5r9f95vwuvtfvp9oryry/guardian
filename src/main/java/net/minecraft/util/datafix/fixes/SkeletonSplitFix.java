package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_5079365;

public class SkeletonSplitFix extends C_5079365 {
    public SkeletonSplitFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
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

