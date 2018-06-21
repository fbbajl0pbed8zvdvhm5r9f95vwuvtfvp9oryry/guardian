package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5079365;
import net.minecraft.unmapped.C_8215692;

public class SkeletonSplitFix extends C_5079365 {
    public SkeletonSplitFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntitySkeletonSplitFix";
    }

    @Override
    protected C_3327223<String, C_8215692<?>> m_1505701(String string, C_8215692<?> c_8215692) {
        if (Objects.equals(string, "Skeleton")) {
            int i = c_8215692.m_5130177("SkeletonType");
            if (i == 1) {
                string = "WitherSkeleton";
            } else if (i == 2) {
                string = "Stray";
            }
        }

        return C_3327223.m_4516495(string, c_8215692);
    }
}

