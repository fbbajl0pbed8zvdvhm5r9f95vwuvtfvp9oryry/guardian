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
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.network.packet.c2s.play.CommandSuggestionsC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.HitResult;

@Environment(EnvType.CLIENT)
public class ClientSuggestionProvider implements SuggestionProvider {
    private final ClientPlayNetworkHandler networkHandler;
    private final Minecraft minecraft;
    private int pendingSuggestionsId = -1;
    private CompletableFuture<Suggestions> pendingSuggestions;

    public ClientSuggestionProvider(ClientPlayNetworkHandler clientPlayNetworkHandler, Minecraft minecraft) {
        this.networkHandler = clientPlayNetworkHandler;
        this.minecraft = minecraft;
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
    public Collection<String> getSelectedEntities() {
        return this.minecraft.crosshairTarget != null && this.minecraft.crosshairTarget.getType() == HitResult.Type.ENTITY
            ? Collections.singleton(((EntityHitResult)this.minecraft.crosshairTarget).getEntity().getUuidString())
            : Collections.emptyList();
    }

    @Override
    public Collection<String> getTeams() {
        return this.networkHandler.getWorld().getScoreboard().getTeamNames();
    }

    @Override
    public Collection<Identifier> getAvailableSounds() {
        return this.minecraft.getSoundManager().getLocations();
    }

    @Override
    public Stream<Identifier> getAvailableRecipes() {
        return this.networkHandler.getCraftingManager().getLocations();
    }

    @Override
    public boolean hasPermissions(int i) {
        LocalClientPlayerEntity localClientPlayerEntity = this.minecraft.player;
        return localClientPlayerEntity != null ? localClientPlayerEntity.hasPermissions(i) : i == 0;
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

    private static String formatDouble(double d) {
        return String.format(Locale.ROOT, "%.2f", d);
    }

    private static String formatInt(int i) {
        return Integer.toString(i);
    }

    @Override
    public Collection<SuggestionProvider.Coordinate> m_68062080() {
        HitResult hitResult = this.minecraft.crosshairTarget;
        if (hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)hitResult).getPos();
            return Collections.singleton(new SuggestionProvider.Coordinate(formatInt(blockPos.getX()), formatInt(blockPos.getY()), formatInt(blockPos.getZ())));
        } else {
            return SuggestionProvider.super.m_68062080();
        }
    }

    @Override
    public Collection<SuggestionProvider.Coordinate> m_32533891() {
        HitResult hitResult = this.minecraft.crosshairTarget;
        if (hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
            Vec3d vec3d = hitResult.getFacePos();
            return Collections.singleton(new SuggestionProvider.Coordinate(formatDouble(vec3d.x), formatDouble(vec3d.y), formatDouble(vec3d.z)));
        } else {
            return SuggestionProvider.super.m_32533891();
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

