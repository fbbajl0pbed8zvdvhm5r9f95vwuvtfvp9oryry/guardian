package net.minecraft.network.packet.c2s.play;

import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.PacketByteBuf;

public class SpectatorTeleportC2SPacket implements Packet {
    private UUID targetUuid;

    public SpectatorTeleportC2SPacket() {
    }

    public SpectatorTeleportC2SPacket(UUID var1) {
        this.targetUuid = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.targetUuid = var1.readUuid();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeUUID(this.targetUuid);
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onSpectatorTeleport(this);
    }

    public Entity getTarget(ServerWorld var1) {
        return var1.getEntity(this.targetUuid);
    }
}

