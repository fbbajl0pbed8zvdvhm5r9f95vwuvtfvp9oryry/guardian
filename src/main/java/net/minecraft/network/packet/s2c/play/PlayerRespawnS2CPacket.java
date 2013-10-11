package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.Difficulty;
import net.minecraft.world.WorldSettings__GameMode;

public class PlayerRespawnS2CPacket extends Packet {
    private int dimension;
    private Difficulty difficulty;
    private WorldSettings__GameMode gameMode;

    public PlayerRespawnS2CPacket() {
    }

    public PlayerRespawnS2CPacket(int var1, Difficulty var2, WorldSettings__GameMode var3) {
        this.dimension = var1;
        this.difficulty = var2;
        this.gameMode = var3;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerRespawn(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.dimension = var1.readInt();
        this.difficulty = Difficulty.byId(var1.readUnsignedByte());
        this.gameMode = WorldSettings__GameMode.byId(var1.readUnsignedByte());
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.dimension);
        var1.writeByte(this.difficulty.getId());
        var1.writeByte(this.gameMode.getId());
    }

    @Environment(EnvType.CLIENT)
    public int getDimension() {
        return this.dimension;
    }

    @Environment(EnvType.CLIENT)
    public Difficulty getDifficulty() {
        return this.difficulty;
    }

    @Environment(EnvType.CLIENT)
    public WorldSettings__GameMode getGameMode() {
        return this.gameMode;
    }
}

