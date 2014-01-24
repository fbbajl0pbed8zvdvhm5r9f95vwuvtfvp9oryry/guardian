package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.world.World;

public class PlayerInteractEntityC2SPacket extends Packet {
    private int targetId;
    private PlayerInteractEntityC2SPacket__Action action;

    public PlayerInteractEntityC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerInteractEntityC2SPacket(Entity var1, PlayerInteractEntityC2SPacket__Action var2) {
        this.targetId = var1.getNetworkId();
        this.action = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.targetId = var1.readVarInt();
        this.action = PlayerInteractEntityC2SPacket__Action.m_78668713()[var1.readUnsignedByte() % PlayerInteractEntityC2SPacket__Action.m_78668713().length];
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.targetId);
        var1.writeByte(PlayerInteractEntityC2SPacket__Action.m_56232023(this.action));
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleInteractEntity(this);
    }

    public Entity getInteractTarget(World var1) {
        return var1.getEntity(this.targetId);
    }

    public PlayerInteractEntityC2SPacket__Action getAction() {
        return this.action;
    }
}

