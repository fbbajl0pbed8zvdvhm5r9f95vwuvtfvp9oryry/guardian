package net.minecraft.network.packet.c2s.play;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.server.world.ServerWorld;

public class PlayerSpectateC2SPacket implements Packet {
    private UUID targetUuid;

    public PlayerSpectateC2SPacket() {
    }

    public PlayerSpectateC2SPacket(UUID var1) {
        this.targetUuid = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.targetUuid = var1.readUuid();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeUuid(this.targetUuid);
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handlePlayerSpectate(this);
    }

    public Entity getSpectateTarget(ServerWorld var1) {
        return var1.getEntity(this.targetUuid);
    }
}

