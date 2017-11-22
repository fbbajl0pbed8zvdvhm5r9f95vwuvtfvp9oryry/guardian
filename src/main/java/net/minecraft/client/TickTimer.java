package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TickTimer {
    public int ticksThisFrame;
    public float partialTick;
    public float tickDelta;
    private long lastTickTime;
    private final float mspt;

    public TickTimer(float f) {
        this.mspt = 1000.0F / f;
        this.lastTickTime = Minecraft.getTime();
    }

    public void advance() {
        long l = Minecraft.getTime();
        this.tickDelta = (float)(l - this.lastTickTime) / this.mspt;
        this.lastTickTime = l;
        this.partialTick = this.partialTick + this.tickDelta;
        this.ticksThisFrame = (int)this.partialTick;
        this.partialTick = this.partialTick - this.ticksThisFrame;
    }
}

