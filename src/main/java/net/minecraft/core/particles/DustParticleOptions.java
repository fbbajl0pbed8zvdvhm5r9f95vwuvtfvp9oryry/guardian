package net.minecraft.core.particles;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;

public class DustParticleOptions implements ParticleOptions {
    public static final DustParticleOptions REDSTONE = new DustParticleOptions(1.0F, 0.0F, 0.0F, 1.0F);
    public static final Codec<DustParticleOptions> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Codec.FLOAT.fieldOf("r").forGetter(dustParticleOptions -> dustParticleOptions.r),
                Codec.FLOAT.fieldOf("g").forGetter(dustParticleOptions -> dustParticleOptions.g),
                Codec.FLOAT.fieldOf("b").forGetter(dustParticleOptions -> dustParticleOptions.b),
                Codec.FLOAT.fieldOf("scale").forGetter(dustParticleOptions -> dustParticleOptions.scale)
            )
            .apply(instance, DustParticleOptions::new)
    );
    public static final ParticleOptions.Deserializer<DustParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<DustParticleOptions>() {
        public DustParticleOptions fromCommand(ParticleType<DustParticleOptions> particleType, StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            float f = (float)reader.readDouble();
            reader.expect(' ');
            float g = (float)reader.readDouble();
            reader.expect(' ');
            float h = (float)reader.readDouble();
            reader.expect(' ');
            float i = (float)reader.readDouble();
            return new DustParticleOptions(f, g, h, i);
        }

        public DustParticleOptions fromNetwork(ParticleType<DustParticleOptions> particleType, FriendlyByteBuf buffer) {
            return new DustParticleOptions(buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
        }
    };
    private final float r;
    private final float g;
    private final float b;
    private final float scale;

    public DustParticleOptions(float f, float g, float h, float i) {
        this.r = f;
        this.g = g;
        this.b = h;
        this.scale = Mth.clamp(i, 0.01F, 4.0F);
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeFloat(this.r);
        buffer.writeFloat(this.g);
        buffer.writeFloat(this.b);
        buffer.writeFloat(this.scale);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %.2f %.2f %.2f %.2f", Registry.PARTICLE_TYPE.getKey(this.getType()), this.r, this.g, this.b, this.scale);
    }

    @Override
    public ParticleType<DustParticleOptions> getType() {
        return ParticleTypes.DUST;
    }

    @Environment(EnvType.CLIENT)
    public float getR() {
        return this.r;
    }

    @Environment(EnvType.CLIENT)
    public float getG() {
        return this.g;
    }

    @Environment(EnvType.CLIENT)
    public float getB() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public float getScale() {
        return this.scale;
    }
}

