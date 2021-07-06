package net.minecraft.client.gui.screens.social;

import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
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

    public SocialInteractionsPlayerList(
        SocialInteractionsScreen socialInteractionsScreen, Minecraft minecraft, int width, int height, int y0, int y1, int itemHeight
    ) {
        super(minecraft, width, height, y0, y1, itemHeight);
        this.socialInteractionsScreen = socialInteractionsScreen;
        this.setRenderBackground(false);
        this.setRenderTopAndBottom(false);
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        double d = this.minecraft.getWindow().getGuiScale();
        RenderSystem.enableScissor(
            (int)(this.getRowLeft() * d),
            (int)((this.height - this.y1) * d),
            (int)((this.getScrollbarPosition() + 6) * d),
            (int)((this.height - (this.height - this.y1) - this.y0 - 4) * d)
        );
        super.render(poseStack, mouseX, mouseY, partialTick);
        RenderSystem.disableScissor();
    }

    public void updatePlayerList(Collection<UUID> ids, double scrollAmount) {
        this.players.clear();

        for (UUID uUID : ids) {
            PlayerInfo playerInfo = this.minecraft.player.connection.getPlayerInfo(uUID);
            if (playerInfo != null) {
                this.players
                    .add(
                        new PlayerEntry(
                            this.minecraft,
                            this.socialInteractionsScreen,
                            playerInfo.getProfile().getId(),
                            playerInfo.getProfile().getName(),
                            playerInfo::getSkinLocation
                        )
                    );
            }
        }

        this.updateFilteredPlayers();
        this.players.sort((playerEntry, playerEntry2) -> playerEntry.getPlayerName().compareToIgnoreCase(playerEntry2.getPlayerName()));
        this.replaceEntries(this.players);
        this.setScrollAmount(scrollAmount);
    }

    private void updateFilteredPlayers() {
        if (this.filter != null) {
            this.players.removeIf(playerEntry -> !playerEntry.getPlayerName().toLowerCase(Locale.ROOT).contains(this.filter));
            this.replaceEntries(this.players);
        }
    }

    public void setFilter(String filter) {
        this.filter = filter;
    }

    public boolean isEmpty() {
        return this.players.isEmpty();
    }

    public void addPlayer(PlayerInfo playerInfo, SocialInteractionsScreen.Page page) {
        UUID uUID = playerInfo.getProfile().getId();

        for (PlayerEntry playerEntry : this.players) {
            if (playerEntry.getPlayerId().equals(uUID)) {
                playerEntry.setRemoved(false);
                return;
            }
        }

        if ((page == SocialInteractionsScreen.Page.ALL || this.minecraft.getPlayerSocialManager().shouldHideMessageFrom(uUID))
            && (Strings.isNullOrEmpty(this.filter) || playerInfo.getProfile().getName().toLowerCase(Locale.ROOT).contains(this.filter))) {
            PlayerEntry playerEntry2 = new PlayerEntry(
                this.minecraft, this.socialInteractionsScreen, playerInfo.getProfile().getId(), playerInfo.getProfile().getName(), playerInfo::getSkinLocation
            );
            this.addEntry(playerEntry2);
            this.players.add(playerEntry2);
        }
    }

    public void removePlayer(UUID id) {
        for (PlayerEntry playerEntry : this.players) {
            if (playerEntry.getPlayerId().equals(id)) {
                playerEntry.setRemoved(true);
                return;
            }
        }
    }
}

