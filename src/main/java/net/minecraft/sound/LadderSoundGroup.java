package net.minecraft.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

final class LadderSoundGroup extends BlockSoundGroup {
    LadderSoundGroup(String var1, float var2, float var3) {
        super(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getHitId() {
        return "step.gravel";
    }
}

