package net.minecraft.unmapped;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;

public class C_98469557 extends C_41040413 {
    public C_98469557(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityTippedArrowFix";
    }

    @Override
    protected String m_24876418(String string, NbtCompound nbtCompound) {
        return Objects.equals(string, "TippedArrow") ? "Arrow" : string;
    }
}

