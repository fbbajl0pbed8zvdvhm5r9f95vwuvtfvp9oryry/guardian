package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class PlayerMovementActionC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int id;
    private PlayerMovementActionC2SPacket.Action action;
    private int data;

    public PlayerMovementActionC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerMovementActionC2SPacket(Entity entity, PlayerMovementActionC2SPacket.Action action) {
        this(entity, action, 0);
    }

    @Environment(EnvType.CLIENT)
    public PlayerMovementActionC2SPacket(Entity entity, PlayerMovementActionC2SPacket.Action action, int i) {
        this.id = entity.getNetworkId();
        this.action = action;
        this.data = i;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.action = packetByteBuf.readEnum(PlayerMovementActionC2SPacket.Action.class);
        this.data = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeEnum(this.action);
        packetByteBuf.writeVarInt(this.data);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handlePlayerMovementAction(this);
    }

    public PlayerMovementActionC2SPacket.Action getAction() {
        return this.action;
    }

    public int getData() {
        return this.data;
    }

    public enum Action {
        START_SNEAKING,
        STOP_SNEAKING,
        STOP_SLEEPING,
        START_SPRINTING,
        STOP_SPRINTING,
        START_RIDING_JUMP,
        STOP_RIDING_JUMP,
        OPEN_HORSE_INVENTORY,
        START_FALL_FLYING;
    }
}

