package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_41040413;

public class SkeletonSplitFix extends C_41040413 {
    public SkeletonSplitFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntitySkeletonSplitFix";
    }

    @Override
    protected String m_24876418(String string, NbtCompound nbtCompound) {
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

