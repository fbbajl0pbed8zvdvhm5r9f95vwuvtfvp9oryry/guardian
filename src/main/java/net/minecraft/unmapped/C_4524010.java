package net.minecraft.unmapped;

import com.mojang.bridge.game.GameSession;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;

@Environment(EnvType.CLIENT)
public class C_4524010 implements GameSession {
    private final int f_2744909;
    private final boolean f_3176279;
    private final String f_2705760;
    private final String f_8238021;
    private final UUID f_9847981;

    public C_4524010(ClientWorld clientWorld, LocalClientPlayerEntity localClientPlayerEntity, ClientPlayNetworkHandler clientPlayNetworkHandler) {
        this.f_2744909 = clientPlayNetworkHandler.getOnlinePlayers().size();
        this.f_3176279 = !clientPlayNetworkHandler.getConnection().isLocal();
        this.f_2705760 = clientWorld.getDifficulty().getKey();
        PlayerInfo playerInfo = clientPlayNetworkHandler.getOnlinePlayer(localClientPlayerEntity.getUuid());
        if (playerInfo != null) {
            this.f_8238021 = playerInfo.getGameMode().getKey();
        } else {
            this.f_8238021 = "unknown";
        }

        this.f_9847981 = clientPlayNetworkHandler.m_3595819();
    }

    @Override
    public int getPlayerCount() {
        return this.f_2744909;
    }

    @Override
    public boolean isRemoteServer() {
        return this.f_3176279;
    }

    @Override
    public String getDifficulty() {
        return this.f_2705760;
    }

    @Override
    public String getGameMode() {
        return this.f_8238021;
    }

    @Override
    public UUID getSessionId() {
        return this.f_9847981;
    }
}

