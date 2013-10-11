package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class InventoryMenuConfirmS2CPacket extends Packet {
    private int menuId;
    private short interactionId;
    private boolean accepted;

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
        this.menuId = var1.readUnsignedByte();
        this.interactionId = var1.readShort();
        this.accepted = var1.readBoolean();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.menuId);
        var1.writeShort(this.interactionId);
        var1.writeBoolean(this.accepted);
    }

    @Override
    public String asString() {
        return String.format("id=%d, uid=%d, accepted=%b", this.menuId, this.interactionId, this.accepted);
    }

    @Environment(EnvType.CLIENT)
    public int getMenuId() {
        return this.menuId;
    }

    @Environment(EnvType.CLIENT)
    public short getActionId() {
        return this.interactionId;
    }

    @Environment(EnvType.CLIENT)
    public boolean getAccepted() {
        return this.accepted;
    }
}

