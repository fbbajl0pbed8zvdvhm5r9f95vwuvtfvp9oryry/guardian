package net.minecraft.entity.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.command.argument.ItemInput;
import net.minecraft.command.argument.ItemParser;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;

public class ItemParticleOptions implements ParticleOptions<ItemParticleOptions> {
    public static final ParticleOptions.Deserializer<ItemParticleOptions> DESERIALIZER = new ParticleOptions.Deserializer<ItemParticleOptions>() {
        public ItemParticleOptions fromCommand(ParticleType<ItemParticleOptions> particleType, StringReader stringReader) throws CommandSyntaxException {
            stringReader.expect(' ');
            ItemParser itemParser = new ItemParser(stringReader).parse();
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
        return this.getType().getKey() + " " + new ItemInput(this.item.getItem(), this.item.getNbt()).serialize();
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

