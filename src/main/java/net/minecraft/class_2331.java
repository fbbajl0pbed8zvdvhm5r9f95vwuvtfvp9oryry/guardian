package net.minecraft;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.gui.hud.spectator.SpectatorMenu;
import net.minecraft.client.gui.hud.spectator.SpectatorMenuCommand;
import net.minecraft.client.gui.hud.spectator.TeamTeleportSpectatorMenu;
import net.minecraft.client.gui.hud.spectator.TeleportSpectatorMenu;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
class class_2331 implements SpectatorMenuCommand {
    private final Team field_10516;
    private final Identifier field_10517;
    private final List field_10518;

    public class_2331(TeamTeleportSpectatorMenu var1, Team var2) {
        this.field_10515 = var1;
        this.field_10516 = var2;
        this.field_10518 = Lists.newArrayList();

        for (String var4 : var2.getPlayerList()) {
            PlayerListEntry var5 = MinecraftClient.getInstance().getNetworkHandler().getPlayerListEntry(var4);
            if (var5 != null) {
                this.field_10518.add(var5);
            }
        }

        if (!this.field_10518.isEmpty()) {
            String var6 = ((PlayerListEntry)this.field_10518.get(new Random().nextInt(this.field_10518.size()))).getProfile().getName();
            this.field_10517 = AbstractClientPlayerEntity.getSkinId(var6);
            AbstractClientPlayerEntity.loadSkin(this.field_10517, var6);
        } else {
            this.field_10517 = DefaultSkinHelper.getTexture();
        }
    }

    @Override
    public void use(SpectatorMenu var1) {
        var1.selectElement(new TeleportSpectatorMenu(this.field_10518));
    }

    @Override
    public Text getName() {
        return new LiteralText(this.field_10516.getDisplayName());
    }

    @Override
    public void renderIcon(float var1, int var2) {
        int var3 = -1;
        String var4 = TextRenderer.getFormattingOnly(this.field_10516.getPrefix());
        if (var4.length() >= 2) {
            var3 = MinecraftClient.getInstance().textRenderer.getColor(var4.charAt(1));
        }

        if (var3 >= 0) {
            float var5 = (var3 >> 16 & 0xFF) / 255.0F;
            float var6 = (var3 >> 8 & 0xFF) / 255.0F;
            float var7 = (var3 & 0xFF) / 255.0F;
            DrawableHelper.fill(1, 1, 15, 15, MathHelper.packRgb(var5 * var1, var6 * var1, var7 * var1) | var2 << 24);
        }

        MinecraftClient.getInstance().getTextureManager().bindTexture(this.field_10517);
        GlStateManager.color(var1, var1, var1, var2 / 255.0F);
        DrawableHelper.drawTexture(2, 2, 8.0F, 8.0F, 8, 8, 12, 12, 64.0F, 64.0F);
        DrawableHelper.drawTexture(2, 2, 40.0F, 8.0F, 8, 8, 12, 12, 64.0F, 64.0F);
    }

    @Override
    public boolean isEnabled() {
        return !this.field_10518.isEmpty();
    }
}

