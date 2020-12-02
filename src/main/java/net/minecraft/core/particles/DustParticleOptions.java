package net.minecraft.core.particles;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

public class DustParticleOptions extends DustParticleOptionsBase {
    public static final Vec3 REDSTONE_PARTICLE_COLOR = Vec3.fromRGB24(16711680);
    public static final DustParticleOptions REDSTONE;
    public static final Codec<DustParticleOptions> CODEC;
    public static final ParticleOptions.Deserializer<DustParticleOptions> DESERIALIZER;

    public DustParticleOptions(Vec3 vec3, float f) {
        super(vec3, f);
    }

    public ParticleType<DustParticleOptions> getType() {
        return ParticleTypes.DUST;
    }

    static {
        REDSTONE = new DustParticleOptions(REDSTONE_PARTICLE_COLOR, 1.0F);
        CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Vec3.CODEC.fieldOf("color").forGetter((dustParticleOptions) -> {
                return dustParticleOptions.color;
            }), Codec.FLOAT.fieldOf("scale").forGetter((dustParticleOptions) -> {
                return dustParticleOptions.scale;
            })).apply(instance, (BiFunction)(DustParticleOptions::new));
        });
        DESERIALIZER = new ParticleOptions.Deserializer<DustParticleOptions>() {
            public DustParticleOptions fromCommand(ParticleType<DustParticleOptions> particleType, StringReader stringReader) throws CommandSyntaxException {
                Vec3 vec3 = DustParticleOptionsBase.readVec3(stringReader);
                stringReader.expect(' ');
                float f = (float)stringReader.readDouble();
                return new DustParticleOptions(vec3, f);
            }

            public DustParticleOptions fromNetwork(ParticleType<DustParticleOptions> particleType, FriendlyByteBuf friendlyByteBuf) {
                return new DustParticleOptions(new Vec3((double)friendlyByteBuf.readFloat(), (double)friendlyByteBuf.readFloat(), (double)friendlyByteBuf.readFloat()), friendlyByteBuf.readFloat());
            }
        };
    }
}

