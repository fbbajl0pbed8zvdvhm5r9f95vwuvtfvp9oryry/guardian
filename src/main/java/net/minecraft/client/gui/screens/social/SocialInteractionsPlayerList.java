package net.minecraft.client.gui.screens.social;

import com.google.common.base.Strings;
import com.google.common.base.Suppliers;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.multiplayer.PlayerInfo;

@Environment(EnvType.CLIENT)
public class SocialInteractionsPlayerList extends ContainerObjectSelectionList<PlayerEntry> {
    private final SocialInteractionsScreen socialInteractionsScreen;
    private final List<PlayerEntry> players = Lists.newArrayList();
    @Nullable
    private String filter;

    public SocialInteractionsPlayerList(SocialInteractionsScreen socialInteractionsScreen, Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
        this.socialInteractionsScreen = socialInteractionsScreen;
        this.setRenderBackground(false);
        this.setRenderTopAndBottom(false);
    }

    public void render(PoseStack poseStack, int i, int j, float f) {
        double d = this.minecraft.getWindow().getGuiScale();
        RenderSystem.enableScissor((int)((double)this.getRowLeft() * d), (int)((double)(this.height - this.y1) * d), (int)((double)(this.getScrollbarPosition() + 6) * d), (int)((double)(this.height - (this.height - this.y1) - this.y0 - 4) * d));
        super.render(poseStack, i, j, f);
        RenderSystem.disableScissor();
    }

    public void updatePlayerList(Collection<UUID> collection, double d) {
        this.addOnlinePlayers(collection);
        this.updateFiltersAndScroll(d);
    }

    public void updatePlayerListWithLog(Collection<UUID> collection, double d) {
        this.addOnlinePlayers(collection);
        this.addPlayersFromLog(collection);
        this.updateFiltersAndScroll(d);
    }

    private void addOnlinePlayers(Collection<UUID> collection) {
        this.players.clear();
        Iterator var2 = collection.iterator();

        while(var2.hasNext()) {
            UUID uUID = (UUID)var2.next();
            PlayerInfo playerInfo = this.minecraft.player.connection.getPlayerInfo(uUID);
            if (playerInfo != null) {
                List var10000 = this.players;
                Minecraft var10003 = this.minecraft;
                SocialInteractionsScreen var10004 = this.socialInteractionsScreen;
                UUID var10005 = playerInfo.getProfile().getId();
                String var10006 = playerInfo.getProfile().getName();
                Objects.requireNonNull(playerInfo);
                var10000.add(new PlayerEntry(var10003, var10004, var10005, var10006, playerInfo::getSkinLocation));
            }
        }

        this.players.sort((playerEntry, playerEntry2) -> {
            return playerEntry.getPlayerName().compareToIgnoreCase(playerEntry2.getPlayerName());
        });
    }

    private void addPlayersFromLog(Collection<UUID> collection) {
        Collection<GameProfile> collection2 = this.minecraft.getReportingContext().chatLog().selectAllDescending().distinctGameProfiles();
        Iterator var3 = collection2.iterator();

        while(var3.hasNext()) {
            GameProfile gameProfile = (GameProfile)var3.next();
            if (!collection.contains(gameProfile.getId())) {
                PlayerEntry playerEntry = new PlayerEntry(this.minecraft, this.socialInteractionsScreen, gameProfile.getId(), gameProfile.getName(), Suppliers.memoize(() -> {
                    return this.minecraft.getSkinManager().getInsecureSkinLocation(gameProfile);
                }));
                playerEntry.setRemoved(true);
                this.players.add(playerEntry);
            }
        }

    }

    private void updateFiltersAndScroll(double d) {
        this.updateFilteredPlayers();
        this.replaceEntries(this.players);
        this.setScrollAmount(d);
    }

    private void updateFilteredPlayers() {
        if (this.filter != null) {
            this.players.removeIf((playerEntry) -> {
                return !playerEntry.getPlayerName().toLowerCase(Locale.ROOT).contains(this.filter);
            });
            this.replaceEntries(this.players);
        }

    }

    public void setFilter(String string) {
        this.filter = string;
    }

    public boolean isEmpty() {
        return this.players.isEmpty();
    }

    public void addPlayer(PlayerInfo playerInfo, SocialInteractionsScreen.Page page) {
        UUID uUID = playerInfo.getProfile().getId();
        Iterator var4 = this.players.iterator();

        while(var4.hasNext()) {
            PlayerEntry playerEntry = (PlayerEntry)var4.next();
            if (playerEntry.getPlayerId().equals(uUID)) {
                playerEntry.setRemoved(false);
                return;
            }
        }

        if ((page == SocialInteractionsScreen.Page.ALL || this.minecraft.getPlayerSocialManager().shouldHideMessageFrom(uUID)) && (Strings.isNullOrEmpty(this.filter) || playerInfo.getProfile().getName().toLowerCase(Locale.ROOT).contains(this.filter))) {
            Minecraft var10002 = this.minecraft;
            SocialInteractionsScreen var10003 = this.socialInteractionsScreen;
            UUID var10004 = playerInfo.getProfile().getId();
            String var10005 = playerInfo.getProfile().getName();
            Objects.requireNonNull(playerInfo);
            PlayerEntry playerEntry2 = new PlayerEntry(var10002, var10003, var10004, var10005, playerInfo::getSkinLocation);
            this.addEntry(playerEntry2);
            this.players.add(playerEntry2);
        }

    }

    public void removePlayer(UUID uUID) {
        Iterator var2 = this.players.iterator();

        PlayerEntry playerEntry;
        do {
            if (!var2.hasNext()) {
                return;
            }

            playerEntry = (PlayerEntry)var2.next();
        } while(!playerEntry.getPlayerId().equals(uUID));

        playerEntry.setRemoved(true);
    }
}

