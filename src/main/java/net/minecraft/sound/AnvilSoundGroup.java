package net.minecraft.sound;

final class AnvilSoundGroup extends BlockSoundGroup {
    AnvilSoundGroup(String var1, float var2, float var3) {
        super(var1, var2, var3);
    }

    @Override
    public String getHitId() {
        return "dig.stone";
    }

    @Override
    public String getPlaceId() {
        return "random.anvil_land";
    }
}

