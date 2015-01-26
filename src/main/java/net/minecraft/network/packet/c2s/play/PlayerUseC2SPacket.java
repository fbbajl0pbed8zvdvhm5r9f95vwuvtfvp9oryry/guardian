package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.BlockPos;

public class PlayerUseC2SPacket implements Packet<ServerPlayPacketHandler> {
    private static final BlockPos INVALID_POS = new BlockPos(-1, -1, -1);
    private BlockPos pos;
    private int face;
    private ItemStack itemInHand;
    private float faceX;
    private float faceY;
    private float faceZ;

    public PlayerUseC2SPacket() {
    }

    public PlayerUseC2SPacket(ItemStack itemStack) {
        this(INVALID_POS, 255, itemStack, 0.0F, 0.0F, 0.0F);
    }

    public PlayerUseC2SPacket(BlockPos blockPos, int i, ItemStack itemStack, float f, float g, float h) {
        this.pos = blockPos;
        this.face = i;
        this.itemInHand = itemStack != null ? itemStack.copy() : null;
        this.faceX = f;
        this.faceY = g;
        this.faceZ = h;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.pos = packetByteBuf.readBlockPos();
        this.face = packetByteBuf.readUnsignedByte();
        this.itemInHand = packetByteBuf.readItem();
        this.faceX = packetByteBuf.readUnsignedByte() / 16.0F;
        this.faceY = packetByteBuf.readUnsignedByte() / 16.0F;
        this.faceZ = packetByteBuf.readUnsignedByte() / 16.0F;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBlockPos(this.pos);
        packetByteBuf.writeByte(this.face);
        packetByteBuf.writeItem(this.itemInHand);
        packetByteBuf.writeByte((int)(this.faceX * 16.0F));
        packetByteBuf.writeByte((int)(this.faceY * 16.0F));
        packetByteBuf.writeByte((int)(this.faceZ * 16.0F));
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handlePlayerUse(this);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public int getFace() {
        return this.face;
    }

    public ItemStack getItemInHand() {
        return this.itemInHand;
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

