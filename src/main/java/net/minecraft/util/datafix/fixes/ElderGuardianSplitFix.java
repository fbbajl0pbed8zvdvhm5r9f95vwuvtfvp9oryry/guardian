package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.unmapped.C_16692459;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_57468525;

public class ElderGuardianSplitFix extends C_57468525 {
    public ElderGuardianSplitFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityElderGuardianSplitFix";
    }

    @Override
    protected C_16692459<String, C_22499196<?>> m_24876418(String string, C_22499196<?> c_22499196) {
        return C_16692459.m_80240729(Objects.equals(string, "Guardian") && c_22499196.m_01521526("Elder") ? "ElderGuardian" : string, c_22499196);
    }
}

