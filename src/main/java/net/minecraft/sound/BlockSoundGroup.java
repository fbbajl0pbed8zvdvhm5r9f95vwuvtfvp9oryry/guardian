package net.minecraft.sound;

public class BlockSoundGroup {
    public final String id;
    public final float volume;
    public final float pitch;

    public BlockSoundGroup(String var1, float var2, float var3) {
        this.id = var1;
        this.volume = var2;
        this.pitch = var3;
    }

    public float getVolume() {
        return this.volume;
    }

    public float getPitch() {
        return this.pitch;
    }

    public String getHitId() {
        return "dig." + this.id;
    }

    public String getStepId() {
        return "step." + this.id;
    }

    public String getPlaceId() {
        return this.getHitId();
    }
}

