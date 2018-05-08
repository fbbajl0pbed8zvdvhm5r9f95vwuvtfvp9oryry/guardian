package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_1743393;

public class ElderGuardianSplitFix extends C_1743393 {
    public ElderGuardianSplitFix(int i, boolean bl) {
        super(i, bl);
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

