package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class EntityEventS2CPacket implements Packet {
    private int id;
    private byte event;

    public EntityEventS2CPacket() {
    }

    public EntityEventS2CPacket(Entity var1, byte var2) {
        this.id = var1.getNetworkId();
        this.event = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.event = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.event);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityEvent(this);
    }

    @Environment(EnvType.CLIENT)
    public Entity getEntity(World var1) {
        return var1.getEntity(this.id);
    }

    @Environment(EnvType.CLIENT)
    public byte getEvent() {
        return this.event;
    }
}

