package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class EntityEquipmentS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private int slot;
    private ItemStack item;

    public EntityEquipmentS2CPacket() {
    }

    public EntityEquipmentS2CPacket(int i, int j, ItemStack itemStack) {
        this.id = i;
        this.slot = j;
        this.item = itemStack == null ? null : itemStack.copy();
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.slot = packetByteBuf.readShort();
        this.item = packetByteBuf.readItem();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeShort(this.slot);
        packetByteBuf.writeItem(this.item);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleEntityEquipment(this);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getItem() {
        return this.item;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getEquipmentSlot() {
        return this.slot;
    }
}

