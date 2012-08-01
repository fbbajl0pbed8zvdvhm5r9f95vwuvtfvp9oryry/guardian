package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.world.GameMode;
import net.minecraft.world.level.LevelGeneratorType;

public class PlayerRespawnS2CPacket extends Packet {
    public int dimension;
    public int difficulty;
    public int worldHeight;
    public GameMode gameMode;
    public LevelGeneratorType generatorType;

    public PlayerRespawnS2CPacket() {
    }

    public PlayerRespawnS2CPacket(int var1, byte var2, LevelGeneratorType var3, int var4, GameMode var5) {
        this.dimension = var1;
        this.difficulty = var2;
        this.worldHeight = var4;
        this.gameMode = var5;
        this.generatorType = var3;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onPlayerRespawn(this);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.dimension = var1.readInt();
        this.difficulty = var1.readByte();
        this.gameMode = GameMode.setGameModeWithId(var1.readByte());
        this.worldHeight = var1.readShort();
        String var2 = getString(var1, 16);
        this.generatorType = LevelGeneratorType.getTypeFromName(var2);
        if (this.generatorType == null) {
            this.generatorType = LevelGeneratorType.DEFAULT;
        }
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.dimension);
        var1.writeByte(this.difficulty);
        var1.writeByte(this.gameMode.getGameModeId());
        var1.writeShort(this.worldHeight);
        putString(this.generatorType.getName(), var1);
    }

    @Override
    public int getSize() {
        return 8 + (this.generatorType == null ? 0 : this.generatorType.getName().length());
    }
}

