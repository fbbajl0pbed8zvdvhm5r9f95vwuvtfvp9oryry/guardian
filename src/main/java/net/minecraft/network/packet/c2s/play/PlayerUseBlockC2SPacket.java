package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;

public class PlayerUseBlockC2SPacket implements Packet<ServerPlayPacketHandler> {
    private BlockPos pos;
    private Direction face;
    private InteractionHand hand;
    private float faceX;
    private float faceY;
    private float faceZ;

    public PlayerUseBlockC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerUseBlockC2SPacket(BlockPos blockPos, Direction direction, InteractionHand interactionHand, float f, float g, float h) {
        this.pos = blockPos;
        this.face = direction;
        this.hand = interactionHand;
        this.faceX = f;
        this.faceY = g;
        this.faceZ = h;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.pos = packetByteBuf.readBlockPos();
        this.face = packetByteBuf.readEnum(Direction.class);
        this.hand = packetByteBuf.readEnum(InteractionHand.class);
        this.faceX = packetByteBuf.readUnsignedByte() / 16.0F;
        this.faceY = packetByteBuf.readUnsignedByte() / 16.0F;
        this.faceZ = packetByteBuf.readUnsignedByte() / 16.0F;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBlockPos(this.pos);
        packetByteBuf.writeEnum(this.face);
        packetByteBuf.writeEnum(this.hand);
        packetByteBuf.writeByte((int)(this.faceX * 16.0F));
        packetByteBuf.writeByte((int)(this.faceY * 16.0F));
        packetByteBuf.writeByte((int)(this.faceZ * 16.0F));
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handlePlayerUseBlock(this);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Direction getFace() {
        return this.face;
    }

    public InteractionHand getHand() {
        return this.hand;
    }

    public float getFaceX() {
        return this.faceX;
    }

    public float getFaceY() {
        return this.faceY;
    }

    public float getFaceZ() {
        return this.faceZ;
    }
}

