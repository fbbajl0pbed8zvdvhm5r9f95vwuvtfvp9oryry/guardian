package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_5079365;

public class ElderGuardianSplitFix extends C_5079365 {
    public ElderGuardianSplitFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl);
    }

    @Override
    protected String m_3451345() {
        return "EntityElderGuardianSplitFix";
    }

    @Override
    protected String m_1505701(String string, NbtCompound nbtCompound) {
        return Objects.equals(string, "Guardian") && nbtCompound.getBoolean("Elder") ? "ElderGuardian" : string;
    }
}

