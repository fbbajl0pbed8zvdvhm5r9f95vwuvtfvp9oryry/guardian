package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class Block__48198598 extends Block__Sounds {
    Block__48198598(String var1, float var2, float var3) {
        super(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getBreaking() {
        return "step.gravel";
    }
}

