package net.minecraft.client.gui.spectator;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TeleportToTeamCategory implements SpectatorMenuCategory, SpectatorMenuItem {
    private final List<SpectatorMenuItem> items = Lists.newArrayList();

    public TeleportToTeamCategory() {
        Minecraft minecraft = Minecraft.getInstance();

        for (Team team : minecraft.world.getScoreboard().getTeams()) {
            this.items.add(new TeleportToTeamCategory.TeamMenuItem(team));
        }
    }

    @Override
    public List<SpectatorMenuItem> getItems() {
        return this.items;
    }

    @Override
    public Text getPrompt() {
        return new TranslatableText("spectatorMenu.team_teleport.prompt");
    }

    @Override
    public void select(SpectatorMenu spectatorMenu) {
        spectatorMenu.setCategory(this);
    }

    @Override
    public Text getDisplayName() {
        return new TranslatableText("spectatorMenu.team_teleport");
    }

    @Override
    public void render(float f, int i) {
        Minecraft.getInstance().getTextureManager().bind(SpectatorGui.SPECTATOR_WIDGETS_LOCATION);
        GuiElement.drawTexture(0, 0, 16.0F, 0.0F, 16, 16, 256.0F, 256.0F);
    }

    @Override
    public boolean isEnabled() {
        for (SpectatorMenuItem spectatorMenuItem : this.items) {
            if (spectatorMenuItem.isEnabled()) {
                return true;
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    class TeamMenuItem implements SpectatorMenuItem {
        private final Team team;
        private final Identifier textures;
        private final List<PlayerInfo> players;

        public TeamMenuItem(Team team) {
            this.team = team;
            this.players = Lists.newArrayList();

            for (String string : team.getMembers()) {
                PlayerInfo playerInfo = Minecraft.getInstance().getNetworkHandler().getOnlinePlayer(string);
                if (playerInfo != null) {
                    this.players.add(playerInfo);
                }
            }

            if (this.players.isEmpty()) {
                this.textures = DefaultSkinUtils.getDefaultSkin();
            } else {
                String string2 = this.players.get(new Random().nextInt(this.players.size())).getProfile().getName();
                this.textures = ClientPlayerEntity.getSkinTextureLocation(string2);
                ClientPlayerEntity.loadSkinTexture(this.textures, string2);
            }
        }

        @Override
        public void select(SpectatorMenu spectatorMenu) {
            spectatorMenu.setCategory(new TeleportToPlayerCategory(this.players));
        }

        @Override
        public Text getDisplayName() {
            return new LiteralText(this.team.getDisplayName());
        }

        @Override
        public void render(float f, int i) {
            int j = -1;
            String string = TextRenderer.isolateFormatting(this.team.getPrefix());
            if (string.length() >= 2) {
                j = Minecraft.getInstance().textRenderer.getColor(string.charAt(1));
            }

            if (j >= 0) {
                float g = (j >> 16 & 0xFF) / 255.0F;
                float h = (j >> 8 & 0xFF) / 255.0F;
                float k = (j & 0xFF) / 255.0F;
                GuiElement.fill(1, 1, 15, 15, MathHelper.packRGB(g * f, h * f, k * f) | i << 24);
            }

            Minecraft.getInstance().getTextureManager().bind(this.textures);
            GlStateManager.color4f(f, f, f, i / 255.0F);
            GuiElement.drawTexture(2, 2, 8.0F, 8.0F, 8, 8, 12, 12, 64.0F, 64.0F);
            GuiElement.drawTexture(2, 2, 40.0F, 8.0F, 8, 8, 12, 12, 64.0F, 64.0F);
        }

        @Override
        public boolean isEnabled() {
            return !this.players.isEmpty();
        }
    }
}

