package net.minecraft.entity.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.argument.BlockStateParser;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.registry.Registry;

public class BlockParticleOptions implements ParticleOptions {
    public static final ParticleOptions.Deserializer<BlockParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<BlockParticleOptions>() {
        public BlockParticleOptions fromCommand(ParticleType<BlockParticleOptions> particleType, StringReader stringReader) throws CommandSyntaxException {
            stringReader.expect(' ');
            return new BlockParticleOptions(particleType, new BlockStateParser(stringReader, false).parse(false).getState());
        }

        public BlockParticleOptions fromPacket(ParticleType<BlockParticleOptions> particleType, PacketByteBuf packetByteBuf) {
            return new BlockParticleOptions(particleType, Block.STATE_REGISTRY.get(packetByteBuf.readVarInt()));
        }
    };
    private final ParticleType<BlockParticleOptions> type;
    private final BlockState state;

    public BlockParticleOptions(ParticleType<BlockParticleOptions> particleType, BlockState blockState) {
        this.type = particleType;
        this.state = blockState;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeVarInt(Block.STATE_REGISTRY.getId(this.state));
    }

    @Override
    public String writeToString() {
        return Registry.PARTICLE_TYPE.getKey(this.getType()) + " " + BlockStateParser.serialize(this.state, null);
    }

    @Override
    public ParticleType<BlockParticleOptions> getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public BlockState getBlockState() {
        return this.state;
    }
}

