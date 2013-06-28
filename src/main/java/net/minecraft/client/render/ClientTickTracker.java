package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;

@Environment(EnvType.CLIENT)
public class ClientTickTracker {
    float ticksPerSecond;
    private double field_1041;
    public int ticksThisFrame;
    public float tickDelta;
    public float speed = 1.0F;
    public float lastFrameDuration;
    private long field_1042;
    private long field_1043;
    private long field_1044;
    private double field_1045 = 1.0;

    public ClientTickTracker(float var1) {
        this.ticksPerSecond = var1;
        this.field_1042 = MinecraftClient.getTime();
        this.field_1043 = System.nanoTime() / 1000000L;
    }

    public void tick() {
        long var1 = MinecraftClient.getTime();
        long var3 = var1 - this.field_1042;
        long var5 = System.nanoTime() / 1000000L;
        double var7 = var5 / 1000.0;
        if (var3 <= 1000L && var3 >= 0L) {
            this.field_1044 += var3;
            if (this.field_1044 > 1000L) {
                long var9 = var5 - this.field_1043;
                double var11 = (double)this.field_1044 / var9;
                this.field_1045 = this.field_1045 + (var11 - this.field_1045) * 0.2F;
                this.field_1043 = var5;
                this.field_1044 = 0L;
            }

            if (this.field_1044 < 0L) {
                this.field_1043 = var5;
            }
        } else {
            this.field_1041 = var7;
        }

        this.field_1042 = var1;
        double var13 = (var7 - this.field_1041) * this.field_1045;
        this.field_1041 = var7;
        if (var13 < 0.0) {
            var13 = 0.0;
        }

        if (var13 > 1.0) {
            var13 = 1.0;
        }

        this.lastFrameDuration = (float)(this.lastFrameDuration + var13 * this.speed * this.ticksPerSecond);
        this.ticksThisFrame = (int)this.lastFrameDuration;
        this.lastFrameDuration = this.lastFrameDuration - this.ticksThisFrame;
        if (this.ticksThisFrame > 10) {
            this.ticksThisFrame = 10;
        }

        this.tickDelta = this.lastFrameDuration;
    }
}

