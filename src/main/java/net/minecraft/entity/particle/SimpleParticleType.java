package net.minecraft.entity.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.Identifier;

public class SimpleParticleType extends ParticleType<SimpleParticleType> implements ParticleOptions<SimpleParticleType> {
    private static final ParticleOptions.Deserializer<SimpleParticleType> DESERIALIZER = new ParticleOptions.Deserializer<SimpleParticleType>() {
        public SimpleParticleType fromCommand(ParticleType<SimpleParticleType> particleType, StringReader stringReader) throws CommandSyntaxException {
            return (SimpleParticleType)particleType;
        }

        public SimpleParticleType fromPacket(ParticleType<SimpleParticleType> particleType, PacketByteBuf packetByteBuf) {
            return (SimpleParticleType)particleType;
        }
    };

    protected SimpleParticleType(Identifier identifier, int i, boolean bl) {
        super(identifier, i, bl, DESERIALIZER);
    }

    @Override
    public ParticleType<SimpleParticleType> getType() {
        return this;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) {
    }

    @Override
    public String writeToString() {
        return this.getKey().toString();
    }
}

