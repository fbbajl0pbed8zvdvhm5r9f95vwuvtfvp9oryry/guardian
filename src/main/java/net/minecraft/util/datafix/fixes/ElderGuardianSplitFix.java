package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_5079365;
import net.minecraft.unmapped.C_8215692;

public class ElderGuardianSplitFix extends C_5079365 {
    public ElderGuardianSplitFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntityElderGuardianSplitFix";
    }

    @Override
    protected C_3327223<String, C_8215692<?>> m_1505701(String string, C_8215692<?> c_8215692) {
        return C_3327223.m_4516495(Objects.equals(string, "Guardian") && c_8215692.m_1542783("Elder") ? "ElderGuardian" : string, c_8215692);
    }
}

