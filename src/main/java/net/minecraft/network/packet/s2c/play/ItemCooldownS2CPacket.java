package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.item.Item;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class ItemCooldownS2CPacket implements Packet<ClientPlayPacketHandler> {
    private Item item;
    private int cooldown;

    public ItemCooldownS2CPacket() {
    }

    public ItemCooldownS2CPacket(Item item, int i) {
        this.item = item;
        this.cooldown = i;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.item = Item.byId(packetByteBuf.readVarInt());
        this.cooldown = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(Item.m_73541582(this.item));
        packetByteBuf.writeVarInt(this.cooldown);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleItemCooldown(this);
    }

    @Environment(EnvType.CLIENT)
    public Item getItem() {
        return this.item;
    }

    @Environment(EnvType.CLIENT)
    public int getCooldown() {
        return this.cooldown;
    }
}

