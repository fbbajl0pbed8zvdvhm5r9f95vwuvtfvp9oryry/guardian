package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.Difficulty;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;

public class PlayerRespawnS2CPacket implements Packet {
    private int dimension;
    private Difficulty difficulty;
    private WorldSettings__GameMode gameMode;
    private WorldGeneratorType generatorType;

    public PlayerRespawnS2CPacket() {
    }

    public PlayerRespawnS2CPacket(int var1, Difficulty var2, WorldGeneratorType var3, WorldSettings__GameMode var4) {
        this.dimension = var1;
        this.difficulty = var2;
        this.gameMode = var4;
        this.generatorType = var3;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerRespawn(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.dimension = var1.readInt();
        this.difficulty = Difficulty.byId(var1.readUnsignedByte());
        this.gameMode = WorldSettings__GameMode.byId(var1.readUnsignedByte());
        this.generatorType = WorldGeneratorType.byKey(var1.readString(16));
        if (this.generatorType == null) {
            this.generatorType = WorldGeneratorType.DEFAULT;
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.dimension);
        var1.writeByte(this.difficulty.getId());
        var1.writeByte(this.gameMode.getId());
        var1.writeString(this.generatorType.getKey());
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

    @Environment(EnvType.CLIENT)
    public WorldGeneratorType getGeneratorType() {
        return this.generatorType;
    }
}

