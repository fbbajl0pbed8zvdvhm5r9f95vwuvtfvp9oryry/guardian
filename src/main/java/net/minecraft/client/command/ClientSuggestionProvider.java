package net.minecraft.client.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.network.packet.c2s.play.CommandSuggestionsC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;

@Environment(EnvType.CLIENT)
public class ClientSuggestionProvider implements SuggestionProvider {
    private final ClientPlayNetworkHandler networkHandler;
    private int pendingSuggestionsId = -1;
    private CompletableFuture<Suggestions> pendingSuggestions;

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

    @Override
    public Collection<Identifier> getAvailableSounds() {
        return Minecraft.getInstance().getSoundManager().getLocations();
    }

    @Override
    public Collection<Identifier> getAvailableRecipes() {
        return this.networkHandler.getCraftingManager().getLocations();
    }

    @Override
    public CompletableFuture<Suggestions> suggest(CommandContext<SuggestionProvider> commandContext, SuggestionsBuilder suggestionsBuilder) {
        if (this.pendingSuggestions != null) {
            this.pendingSuggestions.cancel(false);
        }

        this.pendingSuggestions = new CompletableFuture<>();
        int i = ++this.pendingSuggestionsId;
        this.networkHandler.sendPacket(new CommandSuggestionsC2SPacket(i, commandContext.getInput()));
        return this.pendingSuggestions;
    }

    @Override
    public Collection<String> getCoordinates(boolean bl) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.crosshairTarget == null || minecraft.crosshairTarget.type != HitResult.Type.BLOCK) {
            return Collections.singleton("~ ~ ~");
        } else if (bl) {
            Vec3d vec3d = minecraft.crosshairTarget.facePos;
            return Collections.singleton(String.format(Locale.ROOT, "%.2f %.2f %.2f", vec3d.x, vec3d.y, vec3d.z));
        } else {
            BlockPos blockPos = minecraft.crosshairTarget.getPos();
            return Collections.singleton(blockPos.getX() + " " + blockPos.getY() + " " + blockPos.getZ());
        }
    }

    public void completeSuggestions(int i, Suggestions suggestions) {
        if (i == this.pendingSuggestionsId) {
            this.pendingSuggestions.complete(suggestions);
            this.pendingSuggestions = null;
            this.pendingSuggestionsId = -1;
        }
    }
}

