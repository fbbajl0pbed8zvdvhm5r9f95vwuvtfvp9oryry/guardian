package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Formatting;

public enum C_3995554 {
    f_4782797(Formatting.BLUE),
    f_4490500(Formatting.RED),
    f_8715642(Formatting.BLUE);

    private final Formatting f_5597385;

    C_3995554(Formatting formatting) {
        this.f_5597385 = formatting;
    }

    @Environment(EnvType.CLIENT)
    public Formatting m_6499093() {
        return this.f_5597385;
    }
}

