package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.server.world.ServerWorld;

public class PlayerSpectateC2SPacket implements Packet<ServerPlayPacketHandler> {
    private UUID targetUuid;

    public PlayerSpectateC2SPacket() {
    }

    public PlayerSpectateC2SPacket(UUID uUID) {
        this.targetUuid = uUID;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.targetUuid = packetByteBuf.readUuid();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeUuid(this.targetUuid);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handlePlayerSpectate(this);
    }

    @Nullable
    public Entity getSpectateTarget(ServerWorld serverWorld) {
        return serverWorld.getEntity(this.targetUuid);
    }
}

