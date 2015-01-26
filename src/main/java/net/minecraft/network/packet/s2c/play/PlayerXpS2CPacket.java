package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlayerXpS2CPacket implements Packet<ClientPlayPacketHandler> {
    private float levelProgress;
    private int xp;
    private int level;

    public PlayerXpS2CPacket() {
    }

    public PlayerXpS2CPacket(float f, int i, int j) {
        this.levelProgress = f;
        this.xp = i;
        this.level = j;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.levelProgress = packetByteBuf.readFloat();
        this.level = packetByteBuf.readVarInt();
        this.xp = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeFloat(this.levelProgress);
        packetByteBuf.writeVarInt(this.level);
        packetByteBuf.writeVarInt(this.xp);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handlePlayerXp(this);
    }

    @Environment(EnvType.CLIENT)
    public float getLevelProgress() {
        return this.levelProgress;
    }

    @Environment(EnvType.CLIENT)
    public int getXp() {
        return this.xp;
    }

    @Environment(EnvType.CLIENT)
    public int getLevel() {
        return this.level;
    }
}

