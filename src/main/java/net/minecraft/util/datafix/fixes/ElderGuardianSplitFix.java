package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_41040413;

public class ElderGuardianSplitFix extends C_41040413 {
    public ElderGuardianSplitFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    protected String m_97614322() {
        return "EntityElderGuardianSplitFix";
    }

    @Override
    protected String m_24876418(String string, NbtCompound nbtCompound) {
        return Objects.equals(string, "Guardian") && nbtCompound.getBoolean("Elder") ? "ElderGuardian" : string;
    }
}

