package com.mojang.blaze3d.audio;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.lwjgl.openal.AL10;

@Environment(EnvType.CLIENT)
public class Listener {
    private float gain = 1.0F;
    private Vec3 position = Vec3.ZERO;

    public void setListenerPosition(Vec3 position) {
        this.position = position;
        AL10.alListener3f(4100, (float)position.x, (float)position.y, (float)position.z);
    }

    public Vec3 getListenerPosition() {
        return this.position;
    }

    public void setListenerOrientation(Vector3f clientViewVector, Vector3f viewVectorRaised) {
        AL10.alListenerfv(
            4111,
            new float[]{clientViewVector.x(), clientViewVector.y(), clientViewVector.z(), viewVectorRaised.x(), viewVectorRaised.y(), viewVectorRaised.z()}
        );
    }

    public void setGain(float gain) {
        AL10.alListenerf(4106, gain);
        this.gain = gain;
    }

    public float getGain() {
        return this.gain;
    }

    public void reset() {
        this.setListenerPosition(Vec3.ZERO);
        this.setListenerOrientation(new Vector3f(0.0F, 0.0F, -1.0F), new Vector3f(0.0F, 1.0F, 0.0F));
    }
}

