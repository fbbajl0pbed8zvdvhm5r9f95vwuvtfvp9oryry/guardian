package net.minecraft.client;

import com.mojang.bridge.game.GameSession;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.LocalPlayer;

@Environment(EnvType.CLIENT)
public class Session implements GameSession {
    private final int players;
    private final boolean isRemoteServer;
    private final String difficulty;
    private final String gameMode;
    private final UUID id;

    public Session(ClientLevel level, LocalPlayer player, ClientPacketListener listener) {
        this.players = listener.getOnlinePlayers().size();
        this.isRemoteServer = !listener.getConnection().isMemoryConnection();
        this.difficulty = level.getDifficulty().getKey();
        PlayerInfo playerInfo = listener.getPlayerInfo(player.getUUID());
        if (playerInfo != null) {
            this.gameMode = playerInfo.getGameMode().getName();
        } else {
            this.gameMode = "unknown";
        }

        this.id = listener.getId();
    }

    @Override
    public int getPlayerCount() {
        return this.players;
    }

    @Override
    public boolean isRemoteServer() {
        return this.isRemoteServer;
    }

    @Override
    public String getDifficulty() {
        return this.difficulty;
    }

    @Override
    public String getGameMode() {
        return this.gameMode;
    }

    @Override
    public UUID getSessionId() {
        return this.id;
    }
}

