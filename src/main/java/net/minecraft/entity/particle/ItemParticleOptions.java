package net.minecraft.entity.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.command.argument.ItemInput;
import net.minecraft.command.argument.ItemParser;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.registry.Registry;

public class ItemParticleOptions implements ParticleOptions {
    public static final ParticleOptions.Deserializer<ItemParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<ItemParticleOptions>() {
        public ItemParticleOptions fromCommand(ParticleType<ItemParticleOptions> particleType, StringReader stringReader) throws CommandSyntaxException {
            stringReader.expect(' ');
            ItemParser itemParser = new ItemParser(stringReader, false).parse();
            ItemStack itemStack = new ItemInput(itemParser.getItem(), itemParser.getNbt()).createItem(1, false);
            return new ItemParticleOptions(particleType, itemStack);
        }

        public ItemParticleOptions fromPacket(ParticleType<ItemParticleOptions> particleType, PacketByteBuf packetByteBuf) {
            return new ItemParticleOptions(particleType, packetByteBuf.readItem());
        }
    };
    private final ParticleType<ItemParticleOptions> type;
    private final ItemStack item;

    public ItemParticleOptions(ParticleType<ItemParticleOptions> particleType, ItemStack itemStack) {
        this.type = particleType;
        this.item = itemStack;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeItem(this.item);
    }

    @Override
    public String writeToString() {
        return Registry.PARTICLE_TYPE.getKey(this.getType()) + " " + new ItemInput(this.item.getItem(), this.item.getNbt()).serialize();
    }

    @Override
    public ParticleType<ItemParticleOptions> getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getItem() {
        return this.item;
    }
}

