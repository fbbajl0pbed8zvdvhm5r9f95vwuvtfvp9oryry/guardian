package net.minecraft.unmapped;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;

public class C_98469557 extends C_41040413 {
    public C_98469557(int i, boolean bl) {
        super(i, bl);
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

