package net.minecraft;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.util.dynamic.Codecs;
import net.minecraft.util.math.ColorHelper;

public class class_11979 implements ParticleEffect {
    private final ParticleType<class_11979> field_62763;
    private final int field_62764;
    private final float field_62765;

    public static MapCodec<class_11979> method_74417(ParticleType<class_11979> particleType) {
        return RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    Codecs.RGB.optionalFieldOf("color", -1).forGetter(particleEffect -> particleEffect.field_62764),
                    Codec.FLOAT.optionalFieldOf("power", 1.0F).forGetter(particleEffect -> particleEffect.field_62765)
                )
                .apply(instance, (integer, float_) -> new class_11979(particleType, integer, float_))
        );
    }

    public static PacketCodec<? super ByteBuf, class_11979> method_74424(ParticleType<class_11979> particleType) {
        return PacketCodec.tuple(
            PacketCodecs.INTEGER,
            particleEffect -> particleEffect.field_62764,
            PacketCodecs.FLOAT,
            particleEffect -> particleEffect.field_62765,
            (integer, float_) -> new class_11979(particleType, integer, float_)
        );
    }

    private class_11979(ParticleType<class_11979> particleType, int i, float f) {
        this.field_62763 = particleType;
        this.field_62764 = i;
        this.field_62765 = f;
    }

    @Override
    public ParticleType<class_11979> getType() {
        return this.field_62763;
    }

    public float method_74423() {
        return ColorHelper.getRed(this.field_62764) / 255.0F;
    }

    public float method_74427() {
        return ColorHelper.getGreen(this.field_62764) / 255.0F;
    }

    public float method_74429() {
        return ColorHelper.getBlue(this.field_62764) / 255.0F;
    }

    public float method_74431() {
        return this.field_62765;
    }

    public static class_11979 method_74419(ParticleType<class_11979> particleType, int i, float f) {
        return new class_11979(particleType, i, f);
    }

    public static class_11979 method_74418(ParticleType<class_11979> particleType, float f, float g, float h, float i) {
        return method_74419(particleType, ColorHelper.fromFloats(1.0F, f, g, h), i);
    }
}

