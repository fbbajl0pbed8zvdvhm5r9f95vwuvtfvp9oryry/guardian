package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class EntityHeadAnglesS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private byte headYaw;

    public EntityHeadAnglesS2CPacket() {
    }

    public EntityHeadAnglesS2CPacket(Entity entity, byte b) {
        this.id = entity.getNetworkId();
        this.headYaw = b;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.headYaw = packetByteBuf.readByte();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeByte(this.headYaw);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleEntityHeadAngles(this);
    }

    @Environment(EnvType.CLIENT)
    public Entity getEntity(World world) {
        return world.getEntity(this.id);
    }

    @Environment(EnvType.CLIENT)
    public byte getHeadYaw() {
        return this.headYaw;
    }
}

