package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.Difficulty;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;

public class LoginS2CPacket implements Packet {
    private int gameVersion;
    private boolean hardcore;
    private WorldSettings__GameMode gameMode;
    private int dimension;
    private Difficulty difficulty;
    private int maxPlayerCount;
    private WorldGeneratorType generatorType;
    private boolean reducedDebugInfo;

    public LoginS2CPacket() {
    }

    public LoginS2CPacket(int var1, WorldSettings__GameMode var2, boolean var3, int var4, Difficulty var5, int var6, WorldGeneratorType var7, boolean var8) {
        this.gameVersion = var1;
        this.dimension = var4;
        this.difficulty = var5;
        this.gameMode = var2;
        this.maxPlayerCount = var6;
        this.hardcore = var3;
        this.generatorType = var7;
        this.reducedDebugInfo = var8;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.gameVersion = var1.readInt();
        int var2 = var1.readUnsignedByte();
        this.hardcore = (var2 & 8) == 8;
        var2 &= -9;
        this.gameMode = WorldSettings__GameMode.byId(var2);
        this.dimension = var1.readByte();
        this.difficulty = Difficulty.byId(var1.readUnsignedByte());
        this.maxPlayerCount = var1.readUnsignedByte();
        this.generatorType = WorldGeneratorType.byKey(var1.readString(16));
        if (this.generatorType == null) {
            this.generatorType = WorldGeneratorType.DEFAULT;
        }

        this.reducedDebugInfo = var1.readBoolean();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.gameVersion);
        int var2 = this.gameMode.getId();
        if (this.hardcore) {
            var2 |= 8;
        }

        var1.writeByte(var2);
        var1.writeByte(this.dimension);
        var1.writeByte(this.difficulty.getId());
        var1.writeByte(this.maxPlayerCount);
        var1.writeString(this.generatorType.getKey());
        var1.writeBoolean(this.reducedDebugInfo);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleLogin(this);
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.gameVersion;
    }

    @Environment(EnvType.CLIENT)
    public boolean getHardcore() {
        return this.hardcore;
    }

    @Environment(EnvType.CLIENT)
    public WorldSettings__GameMode getGameMode() {
        return this.gameMode;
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
    public int getMaxPlayerCount() {
        return this.maxPlayerCount;
    }

    @Environment(EnvType.CLIENT)
    public WorldGeneratorType getGeneratorType() {
        return this.generatorType;
    }

    @Environment(EnvType.CLIENT)
    public boolean getReducedDebugInfo() {
        return this.reducedDebugInfo;
    }
}

