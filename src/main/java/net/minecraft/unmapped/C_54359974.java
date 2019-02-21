package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Formatting;

public enum C_54359974 {
    BENEFICIAL(Formatting.BLUE),
    HARMFUL(Formatting.RED),
    NEUTRAL(Formatting.BLUE);

    private final Formatting f_54680848;

    C_54359974(Formatting formatting) {
        this.f_54680848 = formatting;
    }

    @Environment(EnvType.CLIENT)
    public Formatting m_63984902() {
        return this.f_54680848;
    }
}

