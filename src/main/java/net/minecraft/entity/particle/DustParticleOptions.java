package net.minecraft.entity.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;

public class DustParticleOptions implements ParticleOptions {
    public static final DustParticleOptions REDSTONE = new DustParticleOptions(1.0F, 0.0F, 0.0F, 1.0F);
    public static final ParticleOptions.Deserializer<DustParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<DustParticleOptions>() {
        public DustParticleOptions fromCommand(ParticleType<DustParticleOptions> particleType, StringReader stringReader) throws CommandSyntaxException {
            stringReader.expect(' ');
            float f = (float)stringReader.readDouble();
            stringReader.expect(' ');
            float g = (float)stringReader.readDouble();
            stringReader.expect(' ');
            float h = (float)stringReader.readDouble();
            stringReader.expect(' ');
            float i = (float)stringReader.readDouble();
            return new DustParticleOptions(f, g, h, i);
        }

        public DustParticleOptions fromPacket(ParticleType<DustParticleOptions> particleType, PacketByteBuf packetByteBuf) {
            return new DustParticleOptions(packetByteBuf.readFloat(), packetByteBuf.readFloat(), packetByteBuf.readFloat(), packetByteBuf.readFloat());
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
        this.scale = MathHelper.clamp(i, 0.01F, 4.0F);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeFloat(this.r);
        packetByteBuf.writeFloat(this.g);
        packetByteBuf.writeFloat(this.b);
        packetByteBuf.writeFloat(this.scale);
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
    public float getRed() {
        return this.r;
    }

    @Environment(EnvType.CLIENT)
    public float getGreen() {
        return this.g;
    }

    @Environment(EnvType.CLIENT)
    public float getBlue() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    public float getScale() {
        return this.scale;
    }
}

