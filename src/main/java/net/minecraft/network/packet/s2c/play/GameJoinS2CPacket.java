package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.level.LevelGeneratorType;

public class GameJoinS2CPacket extends Packet {
    private int playerEntityId;
    private boolean hardcore;
    private GameMode gameMode;
    private int viewDistance;
    private Difficulty difficulty;
    private int maxPlayers;
    private LevelGeneratorType levelGeneratorType;

    public GameJoinS2CPacket() {
    }

    public GameJoinS2CPacket(int var1, GameMode var2, boolean var3, int var4, Difficulty var5, int var6, LevelGeneratorType var7) {
        this.playerEntityId = var1;
        this.viewDistance = var4;
        this.difficulty = var5;
        this.gameMode = var2;
        this.maxPlayers = var6;
        this.hardcore = var3;
        this.levelGeneratorType = var7;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.playerEntityId = var1.readInt();
        int var2 = var1.readUnsignedByte();
        this.hardcore = (var2 & 8) == 8;
        var2 &= -9;
        this.gameMode = GameMode.setGameModeWithId(var2);
        this.viewDistance = var1.readByte();
        this.difficulty = Difficulty.byOrdinal(var1.readUnsignedByte());
        this.maxPlayers = var1.readUnsignedByte();
        this.levelGeneratorType = LevelGeneratorType.getTypeFromName(var1.readString(16));
        if (this.levelGeneratorType == null) {
            this.levelGeneratorType = LevelGeneratorType.DEFAULT;
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.playerEntityId);
        int var2 = this.gameMode.getGameModeId();
        if (this.hardcore) {
            var2 |= 8;
        }

        var1.writeByte(var2);
        var1.writeByte(this.viewDistance);
        var1.writeByte(this.difficulty.getId());
        var1.writeByte(this.maxPlayers);
        var1.method_7423(this.levelGeneratorType.getName());
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onGameJoin(this);
    }

    @Override
    public String dataToString() {
        return String.format(
            "eid=%d, gameType=%d, hardcore=%b, dimension=%d, difficulty=%s, maxplayers=%d",
            this.playerEntityId,
            this.gameMode.getGameModeId(),
            this.hardcore,
            this.viewDistance,
            this.difficulty,
            this.maxPlayers
        );
    }

    @Environment(EnvType.CLIENT)
    public int getEntityId() {
        return this.playerEntityId;
    }

    @Environment(EnvType.CLIENT)
    public boolean isHardcore() {
        return this.hardcore;
    }

    @Environment(EnvType.CLIENT)
    public GameMode getGameMode() {
        return this.gameMode;
    }

    @Environment(EnvType.CLIENT)
    public int getChunkLoadDistance() {
        return this.viewDistance;
    }

    @Environment(EnvType.CLIENT)
    public Difficulty getDifficulty() {
        return this.difficulty;
    }

    @Environment(EnvType.CLIENT)
    public int getMaxPlayers() {
        return this.maxPlayers;
    }

    @Environment(EnvType.CLIENT)
    public LevelGeneratorType getGeneratorType() {
        return this.levelGeneratorType;
    }
}

