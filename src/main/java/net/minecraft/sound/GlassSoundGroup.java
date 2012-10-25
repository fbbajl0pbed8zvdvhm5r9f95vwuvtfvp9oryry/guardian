package net.minecraft.sound;

final class GlassSoundGroup extends BlockSoundGroup {
    GlassSoundGroup(String var1, float var2, float var3) {
        super(var1, var2, var3);
    }

    @Override
    public String getHitId() {
        return "random.glass";
    }

    @Override
    public String getPlaceId() {
        return "step.stone";
    }
}

