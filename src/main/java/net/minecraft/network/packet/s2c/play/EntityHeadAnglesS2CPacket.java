package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class EntityHeadAnglesS2CPacket extends Packet {
    private int id;
    private byte headYaw;

    public EntityHeadAnglesS2CPacket() {
    }

    public EntityHeadAnglesS2CPacket(Entity var1, byte var2) {
        this.id = var1.getNetworkId();
        this.headYaw = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.headYaw = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeByte(this.headYaw);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityHeadAngles(this);
    }

    @Override
    public String asString() {
        return String.format("id=%d, rot=%d", this.id, this.headYaw);
    }

    @Environment(EnvType.CLIENT)
    public Entity getEntity(World var1) {
        return var1.getEntity(this.id);
    }

    @Environment(EnvType.CLIENT)
    public byte getHeadYaw() {
        return this.headYaw;
    }
}

