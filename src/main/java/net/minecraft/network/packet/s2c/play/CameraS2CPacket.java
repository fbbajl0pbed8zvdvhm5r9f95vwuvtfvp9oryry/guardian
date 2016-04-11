package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.World;

public class CameraS2CPacket implements Packet<ClientPlayPacketHandler> {
    public int id;

    public CameraS2CPacket() {
    }

    public CameraS2CPacket(Entity entity) {
        this.id = entity.getNetworkId();
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleCamera(this);
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public Entity getCamera(World world) {
        return world.getEntity(this.id);
    }
}

