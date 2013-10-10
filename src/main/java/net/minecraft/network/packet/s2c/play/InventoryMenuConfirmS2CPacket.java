package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class InventoryMenuConfirmS2CPacket extends Packet {
    public int menuId;
    public short interactionId;
    public boolean accepted;

    public InventoryMenuConfirmS2CPacket() {
    }

    public InventoryMenuConfirmS2CPacket(int var1, short var2, boolean var3) {
        this.menuId = var1;
        this.interactionId = var2;
        this.accepted = var3;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleInventoryMenuConfirm(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.menuId = var1.readByte();
        this.interactionId = var1.readShort();
        this.accepted = var1.readByte() != 0;
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.menuId);
        var1.writeShort(this.interactionId);
        var1.writeByte(this.accepted ? 1 : 0);
    }

    @Override
    public String asString() {
        return String.format("id=%d, uid=%d, accepted=%b", this.menuId, this.interactionId, this.accepted);
    }
}

