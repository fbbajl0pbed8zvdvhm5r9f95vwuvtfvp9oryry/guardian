package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_57468525;

public class SkeletonSplitFix extends C_57468525 {
    public SkeletonSplitFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntitySkeletonSplitFix";
    }

    @Override
    protected C_16692459<String, C_22499196<?>> m_24876418(String string, C_22499196<?> c_22499196) {
        if (Objects.equals(string, "Skeleton")) {
            int i = c_22499196.m_62446335("SkeletonType");
            if (i == 1) {
                string = "WitherSkeleton";
            } else if (i == 2) {
                string = "Stray";
            }
        }

        return C_16692459.m_80240729(string, c_22499196);
    }
}

