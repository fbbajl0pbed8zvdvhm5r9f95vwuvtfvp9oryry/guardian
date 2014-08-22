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
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
class TeleportToTeamCategory__TeamMenuItem implements SpectatorMenuItem {
    private final Team team;
    private final Identifier textures;
    private final List players;

    public TeleportToTeamCategory__TeamMenuItem(TeleportToTeamCategory var1, Team var2) {
        this.f_09676988 = var1;
        this.team = var2;
        this.players = Lists.newArrayList();

        for (String var4 : var2.getMembers()) {
            PlayerInfo var5 = Minecraft.getInstance().getNetworkHandler().getOnlinePlayer(var4);
            if (var5 != null) {
                this.players.add(var5);
            }
        }

        if (!this.players.isEmpty()) {
            String var6 = ((PlayerInfo)this.players.get(new Random().nextInt(this.players.size()))).getProfile().getName();
            this.textures = ClientPlayerEntity.getSkinTextureLocation(var6);
            ClientPlayerEntity.loadSkinTexture(this.textures, var6);
        } else {
            this.textures = DefaultSkinUtils.getDefaultSkin();
        }
    }

    @Override
    public void select(SpectatorMenu var1) {
        var1.setCategory(new TeleportToPlayerCategory(this.players));
    }

    @Override
    public Text getDisplayName() {
        return new LiteralText(this.team.getDisplayName());
    }

    @Override
    public void render(float var1, int var2) {
        int var3 = -1;
        String var4 = TextRenderer.isolateFormatting(this.team.getPrefix());
        if (var4.length() >= 2) {
            var3 = Minecraft.getInstance().textRenderer.getColor(var4.charAt(1));
        }

        if (var3 >= 0) {
            float var5 = (var3 >> 16 & 0xFF) / 255.0F;
            float var6 = (var3 >> 8 & 0xFF) / 255.0F;
            float var7 = (var3 & 0xFF) / 255.0F;
            GuiElement.fill(1, 1, 15, 15, MathHelper.packRGB(var5 * var1, var6 * var1, var7 * var1) | var2 << 24);
        }

        Minecraft.getInstance().getTextureManager().bind(this.textures);
        GlStateManager.color4f(var1, var1, var1, var2 / 255.0F);
        GuiElement.drawTexture(2, 2, 8.0F, 8.0F, 8, 8, 12, 12, 64.0F, 64.0F);
        GuiElement.drawTexture(2, 2, 40.0F, 8.0F, 8, 8, 12, 12, 64.0F, 64.0F);
    }

    @Override
    public boolean isEnabled() {
        return !this.players.isEmpty();
    }
}

