package net.minecraft.unmapped;

import java.util.Objects;

public class C_98469557 extends C_57468525 {
    public C_98469557(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityTippedArrowFix";
    }

    @Override
    protected C_16692459<String, C_22499196<?>> m_24876418(String string, C_22499196<?> c_22499196) {
        return C_16692459.m_80240729(Objects.equals(string, "TippedArrow") ? "Arrow" : string, c_22499196);
    }
}

