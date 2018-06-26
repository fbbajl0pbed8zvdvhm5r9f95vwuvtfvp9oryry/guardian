package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class EditBookC2SPacket implements Packet<ServerPlayPacketHandler> {
    private ItemStack book;
    private boolean sign;

    public EditBookC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public EditBookC2SPacket(ItemStack itemStack, boolean bl) {
        this.book = itemStack.copy();
        this.sign = bl;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.book = packetByteBuf.readItem();
        this.sign = packetByteBuf.readBoolean();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeItem(this.book);
        packetByteBuf.writeBoolean(this.sign);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleEditBook(this);
    }

    public ItemStack getBook() {
        return this.book;
    }

    public boolean getSign() {
        return this.sign;
    }
}

