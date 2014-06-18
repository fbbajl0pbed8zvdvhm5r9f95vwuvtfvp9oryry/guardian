package net.minecraft.client.gui.overlay;

import com.google.common.collect.Ordering;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion__RenderType;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldSettings__GameMode;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class PlayerTabOverlay extends GuiElement {
    private static final Ordering PLAYER_ORDERING = Ordering.from(new PlayerTabOverlay__PlayerInfoComparator(null));
    private final Minecraft minecraft;

    public PlayerTabOverlay(Minecraft var1) {
        this.minecraft = var1;
    }

    public void render(int var1, Scoreboard var2, ScoreboardObjective var3) {
        ClientPlayNetworkHandler var4 = this.minecraft.player.networkHandler;
        List var5 = PLAYER_ORDERING.sortedCopy(var4.getOnlinePlayers());
        int var6 = 0;

        for (PlayerInfo var8 : var5) {
            String var9 = var8.getProfile().getName();
            Team var10 = var8.getTeam();
            int var11 = this.minecraft.textRenderer.getWidth(Team.getMemberDisplayName(var10, var9));
            var6 = Math.max(var6, var11);
        }

        int var24 = var5.size();
        int var25 = var24;

        int var26;
        for (var26 = 1; var25 > 20; var25 = (var24 + var26 - 1) / var26) {
            var26++;
        }

        int var27 = var3 != null && var3.getRenderType() == ScoreboardCriterion__RenderType.HEARTS ? 90 : 0;
        int var28 = Math.min(var26 * (9 + var6 + var27 + 13), var1 - 50) / var26;
        int var12 = var1 / 2 - (var28 * var26 + (var26 - 1) * 5) / 2;
        byte var13 = 10;
        fill(var12 - 1, var13 - 1, var12 + var28 * var26 + (var26 - 1) * 5, var13 + 9 * var25, Integer.MIN_VALUE);

        for (int var14 = 0; var14 < var24; var14++) {
            int var15 = var14 / var25;
            int var16 = var14 % var25;
            int var17 = var12 + var15 * var28 + var15 * 5;
            int var18 = var13 + var16 * 9;
            fill(var17, var18, var17 + var28 - 1, var18 + 8, 553648127);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3008);
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(770, 771, 1, 0);
            if (var14 < var5.size()) {
                PlayerInfo var19 = (PlayerInfo)var5.get(var14);
                Team var20 = var19.getTeam();
                String var21 = var19.getProfile().getName();
                this.minecraft.getTextureManager().bind(var19.getSkinTexture());
                GuiElement.drawTexture(var17, var18, 8.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
                GuiElement.drawTexture(var17, var18, 40.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
                if (var19.getGameMode() == WorldSettings__GameMode.SPECTATOR) {
                    var21 = Formatting.ITALIC + var21;
                    this.minecraft.textRenderer.drawWithShadow(var21, var17 + 9, var18, -1862270977);
                } else {
                    var21 = Team.getMemberDisplayName(var20, var21);
                    this.minecraft.textRenderer.drawWithShadow(var21, var17 + 9, var18, -1);
                }

                if (var3 != null && var19.getGameMode() != WorldSettings__GameMode.SPECTATOR) {
                    int var22 = 9 + var17 + var6 + 1;
                    int var23 = var17 + var28 - 12 - 1;
                    if (var23 - var22 > 5) {
                        this.renderDisplayScore(var3, var18, var19.getProfile().getName(), var22, var23);
                    }
                }

                this.renderPing(var28, var17, var18, var19);
            }
        }
    }

    protected void renderPing(int var1, int var2, int var3, PlayerInfo var4) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(ICONS_LOCATION);
        byte var5 = 0;
        byte var6 = 0;
        if (var4.getPing() < 0) {
            var6 = 5;
        } else if (var4.getPing() < 150) {
            var6 = 0;
        } else if (var4.getPing() < 300) {
            var6 = 1;
        } else if (var4.getPing() < 600) {
            var6 = 2;
        } else if (var4.getPing() < 1000) {
            var6 = 3;
        } else {
            var6 = 4;
        }

        this.drawOffset += 100.0F;
        this.drawTexture(var2 + var1 - 11, var3, 0 + var5 * 10, 176 + var6 * 8, 10, 8);
        this.drawOffset -= 100.0F;
    }

    private void renderDisplayScore(ScoreboardObjective var1, int var2, String var3, int var4, int var5) {
        int var6 = var1.getScoreboard().getScore(var3, var1).get();
        if (var1.getRenderType() == ScoreboardCriterion__RenderType.HEARTS) {
            this.minecraft.getTextureManager().bind(ICONS_LOCATION);
            int var7 = var6 / 2;
            int var8 = Math.max(MathHelper.ceil(var6 / 2), 10);
            boolean var9 = var6 % 2 != 0;
            if (var7 > 0 || var9) {
                float var10 = Math.min((float)(var5 - var4 - 4) / var8, 9.0F);
                if (var10 > 3.0F) {
                    for (int var11 = var7; var11 < var8; var11++) {
                        this.drawTexture(var4 + var11 * var10, var2, 16, 0, 9, 9);
                    }

                    for (int var15 = 0; var15 < var7; var15++) {
                        this.drawTexture(var4 + var15 * var10, var2, 16, 0, 9, 9);
                        this.drawTexture(var4 + var15 * var10, var2, 52, 0, 9, 9);
                    }

                    if (var9) {
                        this.drawTexture(var4 + var7 * var10, var2, 16, 0, 9, 9);
                        this.drawTexture(var4 + var7 * var10, var2, 61, 0, 9, 9);
                    }
                } else {
                    float var16 = MathHelper.clamp(var6 / 20.0F, 0.0F, 1.0F);
                    int var12 = (int)((1.0F - var16) * 255.0F) << 16 | (int)(var16 * 255.0F) << 8;
                    String var13 = "" + var6 / 2.0F;
                    if (var5 - this.minecraft.textRenderer.getWidth(var13 + "hp") >= var4) {
                        var13 = var13 + "hp";
                    }

                    this.minecraft.textRenderer.drawWithShadow(var13, (var5 + var4) / 2 - this.minecraft.textRenderer.getWidth(var13) / 2, var2, var12);
                }
            }
        } else {
            String var14 = Formatting.YELLOW + "" + var6;
            this.minecraft.textRenderer.drawWithShadow(var14, var5 - this.minecraft.textRenderer.getWidth(var14), var2, 16777215);
        }
    }
}

