package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class ArmSwingC2SPacket extends Packet {
    private int entityId;
    private int type;

    public ArmSwingC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ArmSwingC2SPacket(Entity var1, int var2) {
        this.entityId = var1.getNetworkId();
        this.type = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.entityId = var1.readInt();
        this.type = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.entityId);
        var1.writeByte(this.type);
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleArmSwing(this);
    }

    @Override
    public String asString() {
        return String.format("id=%d, type=%d", this.entityId, this.type);
    }

    public int getType() {
        return this.type;
    }
}

