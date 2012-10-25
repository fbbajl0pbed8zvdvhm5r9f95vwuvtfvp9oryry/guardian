package net.minecraft.sound;

final class LadderSoundGroup extends BlockSoundGroup {
    LadderSoundGroup(String var1, float var2, float var3) {
        super(var1, var2, var3);
    }

    @Override
    public String getHitId() {
        return "dig.wood";
    }
}

