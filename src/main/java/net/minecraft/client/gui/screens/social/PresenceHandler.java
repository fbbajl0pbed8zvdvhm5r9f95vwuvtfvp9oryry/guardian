package net.minecraft.client.gui.screens.social;

import com.mojang.authlib.yggdrasil.FriendsService;
import com.mojang.authlib.yggdrasil.response.PresenceResponse;
import com.mojang.authlib.yggdrasil.response.PresenceStatus;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.PresenceSharing;
import net.minecraft.client.gui.screens.friends.FriendsOverlayScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.util.Util;

@Environment(EnvType.CLIENT)
public class PresenceHandler {
    private static final Duration PRESENCE_UPDATE_INTERVAL = Duration.ofSeconds(10L);
    private static final Duration MAX_PRESENCE_UPDATE_INTERVAL = Duration.ofSeconds(60L);
    private final Minecraft minecraft;
    private final FriendsService friendsService;
    private PresenceResponse latestPresence = new PresenceResponse(new ArrayList<>());
    private Instant lastPresencePost = Instant.now();
    private boolean updatePresence;

    public PresenceHandler(final Minecraft minecraft, final FriendsService friendsService) {
        this.minecraft = minecraft;
        this.friendsService = friendsService;
        this.updatePresence = true;
    }

    private void updatePresence() {
        this.updatePresence = false;
        this.lastPresencePost = Instant.now();
        PresenceStatus publicPresenceStatus = this.getPublicPresenceStatus();
        CompletableFuture.runAsync(() -> {
            PresenceResponse newPresence = this.friendsService.presence(publicPresenceStatus.name());
            this.minecraft.execute(() -> {
                boolean refreshList = this.latestPresence != newPresence;
                this.latestPresence = newPresence;
                if (refreshList && this.minecraft.gui.screen() instanceof FriendsOverlayScreen friendsOverlayScreen) {
                    friendsOverlayScreen.refreshLists();
                }
            });
        }, Util.backgroundExecutor());
    }

    private boolean shouldRefreshPresence() {
        if (this.minecraft.getPlayerSocialManager().isFriendListEnabled() && !this.minecraft.getPlayerSocialManager().getFriends().isEmpty()) {
            Duration sinceLastPresence = Duration.between(this.lastPresencePost, Instant.now());
            return this.updatePresence && sinceLastPresence.compareTo(PRESENCE_UPDATE_INTERVAL) >= 0
                || sinceLastPresence.compareTo(MAX_PRESENCE_UPDATE_INTERVAL) >= 0;
        } else {
            return false;
        }
    }

    public void tick() {
        if (this.shouldRefreshPresence()) {
            this.updatePresence();
        }
    }

    public void tryUpdatePresence() {
        this.updatePresence = true;
    }

    public PresenceResponse getLatestPresence() {
        return this.latestPresence;
    }

    private PresenceStatus getPublicPresenceStatus() {
        return switch ((PresenceSharing)this.minecraft.options.sharePresence().get()) {
            case NONE -> PresenceStatus.OFFLINE;
            case LIMITED -> PresenceStatus.ONLINE;
            case ALL -> this.getPresenceStatus();
        };
    }

    private PresenceStatus getPresenceStatus() {
        IntegratedServer singleplayerServer = this.minecraft.getSingleplayerServer();
        return singleplayerServer != null ? PresenceStatus.PLAYING_OFFLINE : PresenceStatus.ONLINE;
    }
}

