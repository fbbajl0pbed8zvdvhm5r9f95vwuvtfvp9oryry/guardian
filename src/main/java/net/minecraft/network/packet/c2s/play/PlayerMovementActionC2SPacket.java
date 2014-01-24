package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class PlayerMovementActionC2SPacket extends Packet {
    private int id;
    private PlayerMovementActionC2SPacket__Action action;
    private int data;

    public PlayerMovementActionC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerMovementActionC2SPacket(Entity var1, PlayerMovementActionC2SPacket__Action var2) {
        this(var1, var2, 0);
    }

    @Environment(EnvType.CLIENT)
    public PlayerMovementActionC2SPacket(Entity var1, PlayerMovementActionC2SPacket__Action var2, int var3) {
        this.id = var1.getNetworkId();
        this.action = var2;
        this.data = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.action = PlayerMovementActionC2SPacket__Action.byId(var1.readUnsignedByte());
        this.data = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeByte(PlayerMovementActionC2SPacket__Action.m_14341613(this.action));
        var1.writeVarInt(this.data);
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handlePlayerMovementAction(this);
    }

    public PlayerMovementActionC2SPacket__Action getAction() {
        return this.action;
    }

    public int getData() {
        return this.data;
    }
}

