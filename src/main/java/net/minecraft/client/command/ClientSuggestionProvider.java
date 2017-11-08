package net.minecraft.client.command;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.command.SuggestionProvider;

@Environment(EnvType.CLIENT)
public class ClientSuggestionProvider implements SuggestionProvider {
    private final ClientPlayNetworkHandler networkHandler;

    public ClientSuggestionProvider(ClientPlayNetworkHandler clientPlayNetworkHandler) {
        this.networkHandler = clientPlayNetworkHandler;
    }

    @Override
    public Collection<String> getPlayerNames() {
        List<String> list = Lists.newArrayList();

        for (PlayerInfo playerInfo : this.networkHandler.getOnlinePlayers()) {
            list.add(playerInfo.getProfile().getName());
        }

        return list;
    }

    @Override
    public Collection<String> getTeams() {
        return this.networkHandler.getWorld().getScoreboard().getTeamNames();
    }
}

