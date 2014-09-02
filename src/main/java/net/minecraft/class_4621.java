package net.minecraft;

import net.minecraft.sound.BlockSoundGroup;

final class class_4621 extends BlockSoundGroup {
    class_4621(String var1, float var2, float var3) {
        super(var1, var2, var3);
    }

    @Override
    public String getHitId() {
        return "dig.glass";
    }

    @Override
    public String getPlaceId() {
        return "step.stone";
    }
}

