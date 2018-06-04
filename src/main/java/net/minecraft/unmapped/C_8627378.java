package net.minecraft.unmapped;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;

public class C_8627378 extends C_5079365 {
    public C_8627378(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntityTippedArrowFix";
    }

    @Override
    protected String m_1505701(String string, NbtCompound nbtCompound) {
        return Objects.equals(string, "TippedArrow") ? "Arrow" : string;
    }
}

