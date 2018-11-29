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
public class C_79467582 implements GameSession {
    private final int f_01679764;
    private final boolean f_52182285;
    private final String f_87526149;
    private final String f_12369396;
    private final UUID f_86484924;

    public C_79467582(ClientWorld clientWorld, LocalClientPlayerEntity localClientPlayerEntity, ClientPlayNetworkHandler clientPlayNetworkHandler) {
        this.f_01679764 = clientPlayNetworkHandler.getOnlinePlayers().size();
        this.f_52182285 = !clientPlayNetworkHandler.getConnection().isLocal();
        this.f_87526149 = clientWorld.getDifficulty().getKey();
        PlayerInfo playerInfo = clientPlayNetworkHandler.getOnlinePlayer(localClientPlayerEntity.getUuid());
        if (playerInfo != null) {
            this.f_12369396 = playerInfo.getGameMode().getKey();
        } else {
            this.f_12369396 = "unknown";
        }

        this.f_86484924 = clientPlayNetworkHandler.m_15838109();
    }

    @Override
    public int getPlayerCount() {
        return this.f_01679764;
    }

    @Override
    public boolean isRemoteServer() {
        return this.f_52182285;
    }

    @Override
    public String getDifficulty() {
        return this.f_87526149;
    }

    @Override
    public String getGameMode() {
        return this.f_12369396;
    }

    @Override
    public UUID getSessionId() {
        return this.f_86484924;
    }
}

