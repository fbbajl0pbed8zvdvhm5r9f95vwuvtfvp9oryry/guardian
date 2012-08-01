package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;

public class PlayerRespawnPacket extends Packet {
    public int dimension;
    public int difficulty;
    public int worldHeight;
    public WorldSettings__GameMode gameMode;
    public WorldGeneratorType generatorType;

    public PlayerRespawnPacket() {
    }

    public PlayerRespawnPacket(int var1, byte var2, WorldGeneratorType var3, int var4, WorldSettings__GameMode var5) {
        this.dimension = var1;
        this.difficulty = var2;
        this.worldHeight = var4;
        this.gameMode = var5;
        this.generatorType = var3;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handlePlayerRespawn(this);
    }

    @Override
    public void read(DataInputStream var1) {
        this.dimension = var1.readInt();
        this.difficulty = var1.readByte();
        this.gameMode = WorldSettings__GameMode.byId(var1.readByte());
        this.worldHeight = var1.readShort();
        String var2 = readString(var1, 16);
        this.generatorType = WorldGeneratorType.byKey(var2);
        if (this.generatorType == null) {
            this.generatorType = WorldGeneratorType.DEFAULT;
        }
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.dimension);
        var1.writeByte(this.difficulty);
        var1.writeByte(this.gameMode.getId());
        var1.writeShort(this.worldHeight);
        writeString(this.generatorType.getKey(), var1);
    }

    @Override
    public int getSize() {
        return 8 + (this.generatorType == null ? 0 : this.generatorType.getKey().length());
    }
}

