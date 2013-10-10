package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.Difficulty;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;

public class PlayerRespawnS2CPacket extends Packet {
    public int dimension;
    public Difficulty difficulty;
    public int worldHeight;
    public WorldSettings__GameMode gameMode;
    public WorldGeneratorType generatorType;

    public PlayerRespawnS2CPacket() {
    }

    public PlayerRespawnS2CPacket(int var1, Difficulty var2, WorldGeneratorType var3, int var4, WorldSettings__GameMode var5) {
        this.dimension = var1;
        this.difficulty = var2;
        this.worldHeight = var4;
        this.gameMode = var5;
        this.generatorType = var3;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerRespawn(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.dimension = var1.readInt();
        this.difficulty = Difficulty.byId(var1.readByte());
        this.gameMode = WorldSettings__GameMode.byId(var1.readByte());
        this.worldHeight = var1.readShort();
        String var2 = var1.readString(16);
        this.generatorType = WorldGeneratorType.byKey(var2);
        if (this.generatorType == null) {
            this.generatorType = WorldGeneratorType.DEFAULT;
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.dimension);
        var1.writeByte(this.difficulty.getId());
        var1.writeByte(this.gameMode.getId());
        var1.writeShort(this.worldHeight);
        var1.writeString(this.generatorType.getKey());
    }
}

