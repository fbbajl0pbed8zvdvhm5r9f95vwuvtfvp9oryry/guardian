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

    public TickTimer(float f, long l) {
        this.mspt = 1000.0F / f;
        this.lastTickTime = l;
    }

    public void advance(long l) {
        this.tickDelta = (float)(l - this.lastTickTime) / this.mspt;
        this.lastTickTime = l;
        this.partialTick = this.partialTick + this.tickDelta;
        this.ticksThisFrame = (int)this.partialTick;
        this.partialTick = this.partialTick - this.ticksThisFrame;
    }
}

