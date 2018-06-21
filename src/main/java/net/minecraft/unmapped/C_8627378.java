package net.minecraft.unmapped;

import java.util.Objects;

public class C_8627378 extends C_5079365 {
    public C_8627378(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntityTippedArrowFix";
    }

    @Override
    protected C_3327223<String, C_8215692<?>> m_1505701(String string, C_8215692<?> c_8215692) {
        return C_3327223.m_4516495(Objects.equals(string, "TippedArrow") ? "Arrow" : string, c_8215692);
    }
}

