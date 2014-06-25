package net.minecraft.client.gui.overlay;

import com.google.common.collect.Ordering;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.render.platform.GlStateManager;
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
        int var7 = 0;

        for (PlayerInfo var9 : var5) {
            String var10 = var9.getProfile().getName();
            Team var11 = var9.getTeam();
            int var12 = this.minecraft.textRenderer.getWidth(Team.getMemberDisplayName(var11, var10));
            var6 = Math.max(var6, var12);
            if (var3 != null && var3.getRenderType() != ScoreboardCriterion__RenderType.HEARTS) {
                var12 = this.minecraft.textRenderer.getWidth(" " + var2.getScore(var10, var3).get());
                var7 = Math.max(var7, var12);
            }
        }

        int var25 = var5.size();
        int var26 = var25;

        int var27;
        for (var27 = 1; var26 > 20; var26 = (var25 + var27 - 1) / var27) {
            var27++;
        }

        int var28;
        if (var3 != null) {
            if (var3.getRenderType() == ScoreboardCriterion__RenderType.HEARTS) {
                var28 = 90;
            } else {
                var28 = var7;
            }
        } else {
            var28 = 0;
        }

        int var30 = Math.min(var27 * (9 + var6 + var28 + 13), var1 - 50) / var27;
        int var13 = var1 / 2 - (var30 * var27 + (var27 - 1) * 5) / 2;
        byte var14 = 10;
        fill(var13 - 1, var14 - 1, var13 + var30 * var27 + (var27 - 1) * 5, var14 + 9 * var26, Integer.MIN_VALUE);

        for (int var15 = 0; var15 < var25; var15++) {
            int var16 = var15 / var26;
            int var17 = var15 % var26;
            int var18 = var13 + var16 * var30 + var16 * 5;
            int var19 = var14 + var17 * 9;
            fill(var18, var19, var18 + var30 - 1, var19 + 8, 553648127);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableAlphaTest();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            if (var15 < var5.size()) {
                PlayerInfo var20 = (PlayerInfo)var5.get(var15);
                Team var21 = var20.getTeam();
                String var22 = var20.getProfile().getName();
                this.minecraft.getTextureManager().bind(var20.getSkinTexture());
                GuiElement.drawTexture(var18, var19, 8.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
                GuiElement.drawTexture(var18, var19, 40.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
                if (var20.getGameMode() == WorldSettings__GameMode.SPECTATOR) {
                    var22 = Formatting.ITALIC + var22;
                    this.minecraft.textRenderer.drawWithShadow(var22, var18 + 9, var19, -1862270977);
                } else {
                    var22 = Team.getMemberDisplayName(var21, var22);
                    this.minecraft.textRenderer.drawWithShadow(var22, var18 + 9, var19, -1);
                }

                if (var3 != null && var20.getGameMode() != WorldSettings__GameMode.SPECTATOR) {
                    int var23 = 9 + var18 + var6 + 1;
                    int var24 = var18 + var30 - 12 - 1;
                    if (var24 - var23 > 5) {
                        this.renderDisplayScore(var3, var19, var20.getProfile().getName(), var23, var24);
                    }
                }

                this.renderPing(var30, var18, var19, var20);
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

