package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class EntityEventS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private byte event;

    public EntityEventS2CPacket() {
    }

    public EntityEventS2CPacket(Entity entity, byte b) {
        this.id = entity.getNetworkId();
        this.event = b;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readInt();
        this.event = packetByteBuf.readByte();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeInt(this.id);
        packetByteBuf.writeByte(this.event);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleEntityEvent(this);
    }

    @Environment(EnvType.CLIENT)
    public Entity getEntity(World world) {
        return world.getEntity(this.id);
    }

    @Environment(EnvType.CLIENT)
    public byte getEvent() {
        return this.event;
    }
}

