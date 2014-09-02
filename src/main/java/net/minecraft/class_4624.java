package net.minecraft;

import net.minecraft.sound.BlockSoundGroup;

final class class_4624 extends BlockSoundGroup {
    class_4624(String var1, float var2, float var3) {
        super(var1, var2, var3);
    }

    @Override
    public String getHitId() {
        return "mob.slime.big";
    }

    @Override
    public String getPlaceId() {
        return "mob.slime.big";
    }

    @Override
    public String getStepId() {
        return "mob.slime.small";
    }
}

