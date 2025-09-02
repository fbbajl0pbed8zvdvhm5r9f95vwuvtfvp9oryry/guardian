package net.minecraft;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;

public class class_11978 implements ParticleEffect {
    private final ParticleType<class_11978> field_62761;
    private final float field_62762;

    public static MapCodec<class_11978> method_74409(ParticleType<class_11978> particleType) {
        return Codec.FLOAT
            .xmap(float_ -> new class_11978(particleType, float_), particleEffect -> particleEffect.field_62762)
            .optionalFieldOf("power", method_74410(particleType, 1.0F));
    }

    public static PacketCodec<? super ByteBuf, class_11978> method_74414(ParticleType<class_11978> particleType) {
        return PacketCodecs.FLOAT.xmap(float_ -> new class_11978(particleType, float_), particleEffect -> particleEffect.field_62762);
    }

    private class_11978(ParticleType<class_11978> particleType, float f) {
        this.field_62761 = particleType;
        this.field_62762 = f;
    }

    @Override
    public ParticleType<class_11978> getType() {
        return this.field_62761;
    }

    public float method_74413() {
        return this.field_62762;
    }

    public static class_11978 method_74410(ParticleType<class_11978> particleType, float f) {
        return new class_11978(particleType, f);
    }
}

