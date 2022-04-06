package net.minecraft.client.gui.spectator.categories;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.gui.spectator.SpectatorMenuCategory;
import net.minecraft.client.gui.spectator.SpectatorMenuItem;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.scores.PlayerTeam;

@Environment(EnvType.CLIENT)
public class TeleportToTeamMenuCategory implements SpectatorMenuCategory, SpectatorMenuItem {
    private static final Component TELEPORT_TEXT = new TranslatableComponent("spectatorMenu.team_teleport");
    private static final Component TELEPORT_PROMPT = new TranslatableComponent("spectatorMenu.team_teleport.prompt");
    private final List<SpectatorMenuItem> items = Lists.newArrayList();

    public TeleportToTeamMenuCategory() {
        Minecraft minecraft = Minecraft.getInstance();
        Iterator var2 = minecraft.level.getScoreboard().getPlayerTeams().iterator();

        while(var2.hasNext()) {
            PlayerTeam playerTeam = (PlayerTeam)var2.next();
            this.items.add(new TeamSelectionItem(playerTeam));
        }

    }

    public List<SpectatorMenuItem> getItems() {
        return this.items;
    }

    public Component getPrompt() {
        return TELEPORT_PROMPT;
    }

    public void selectItem(SpectatorMenu spectatorMenu) {
        spectatorMenu.selectCategory(this);
    }

    public Component getName() {
        return TELEPORT_TEXT;
    }

    public void renderIcon(PoseStack poseStack, float f, int i) {
        RenderSystem.setShaderTexture(0, SpectatorGui.SPECTATOR_LOCATION);
        GuiComponent.blit(poseStack, 0, 0, 16.0F, 0.0F, 16, 16, 256, 256);
    }

    public boolean isEnabled() {
        Iterator var1 = this.items.iterator();

        SpectatorMenuItem spectatorMenuItem;
        do {
            if (!var1.hasNext()) {
                return false;
            }

            spectatorMenuItem = (SpectatorMenuItem)var1.next();
        } while(!spectatorMenuItem.isEnabled());

        return true;
    }

    @Environment(EnvType.CLIENT)
    static class TeamSelectionItem implements SpectatorMenuItem {
        private final PlayerTeam team;
        private final ResourceLocation location;
        private final List<PlayerInfo> players;

        public TeamSelectionItem(PlayerTeam playerTeam) {
            this.team = playerTeam;
            this.players = Lists.newArrayList();
            Iterator var2 = playerTeam.getPlayers().iterator();

            while(var2.hasNext()) {
                String string = (String)var2.next();
                PlayerInfo playerInfo = Minecraft.getInstance().getConnection().getPlayerInfo(string);
                if (playerInfo != null) {
                    this.players.add(playerInfo);
                }
            }

            if (this.players.isEmpty()) {
                this.location = DefaultPlayerSkin.getDefaultSkin();
            } else {
                String string2 = ((PlayerInfo)this.players.get(RandomSource.create().nextInt(this.players.size()))).getProfile().getName();
                this.location = AbstractClientPlayer.getSkinLocation(string2);
                AbstractClientPlayer.registerSkinTexture(this.location, string2);
            }

        }

        public void selectItem(SpectatorMenu spectatorMenu) {
            spectatorMenu.selectCategory(new TeleportToPlayerMenuCategory(this.players));
        }

        public Component getName() {
            return this.team.getDisplayName();
        }

        public void renderIcon(PoseStack poseStack, float f, int i) {
            Integer integer = this.team.getColor().getColor();
            if (integer != null) {
                float g = (float)(integer >> 16 & 255) / 255.0F;
                float h = (float)(integer >> 8 & 255) / 255.0F;
                float j = (float)(integer & 255) / 255.0F;
                GuiComponent.fill(poseStack, 1, 1, 15, 15, Mth.color(g * f, h * f, j * f) | i << 24);
            }

            RenderSystem.setShaderTexture(0, this.location);
            RenderSystem.setShaderColor(f, f, f, (float)i / 255.0F);
            GuiComponent.blit(poseStack, 2, 2, 12, 12, 8.0F, 8.0F, 8, 8, 64, 64);
            GuiComponent.blit(poseStack, 2, 2, 12, 12, 40.0F, 8.0F, 8, 8, 64, 64);
        }

        public boolean isEnabled() {
            return !this.players.isEmpty();
        }
    }
}

