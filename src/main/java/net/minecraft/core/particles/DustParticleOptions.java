package net.minecraft.core.particles;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class DustParticleOptions extends DustParticleOptionsBase {
    public static final Vector3f REDSTONE_PARTICLE_COLOR = Vec3.fromRGB24(16711680).toVector3f();
    public static final DustParticleOptions REDSTONE;
    public static final Codec<DustParticleOptions> CODEC;
    public static final ParticleOptions.Deserializer<DustParticleOptions> DESERIALIZER;

    public DustParticleOptions(Vector3f vector3f, float f) {
        super(vector3f, f);
    }

    public ParticleType<DustParticleOptions> getType() {
        return ParticleTypes.DUST;
    }

    static {
        REDSTONE = new DustParticleOptions(REDSTONE_PARTICLE_COLOR, 1.0F);
        CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(ExtraCodecs.VECTOR3F.fieldOf("color").forGetter((dustParticleOptions) -> {
                return dustParticleOptions.color;
            }), Codec.FLOAT.fieldOf("scale").forGetter((dustParticleOptions) -> {
                return dustParticleOptions.scale;
            })).apply(instance, (BiFunction)(DustParticleOptions::new));
        });
        DESERIALIZER = new ParticleOptions.Deserializer<DustParticleOptions>() {
            public DustParticleOptions fromCommand(ParticleType<DustParticleOptions> particleType, StringReader stringReader) throws CommandSyntaxException {
                Vector3f vector3f = DustParticleOptionsBase.readVector3f(stringReader);
                stringReader.expect(' ');
                float f = stringReader.readFloat();
                return new DustParticleOptions(vector3f, f);
            }

            public DustParticleOptions fromNetwork(ParticleType<DustParticleOptions> particleType, FriendlyByteBuf friendlyByteBuf) {
                return new DustParticleOptions(DustParticleOptionsBase.readVector3f(friendlyByteBuf), friendlyByteBuf.readFloat());
            }
        };
    }
}

