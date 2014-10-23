package net.minecraft.client.gui.overlay;

import com.google.common.collect.Ordering;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion__RenderType;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
public class PlayerTabOverlay extends GuiElement {
    private static final Ordering PLAYER_ORDERING = Ordering.from(new PlayerTabOverlay__PlayerInfoComparator(null));
    private final Minecraft minecraft;
    private final GameGui gui;
    private Text footer;
    private Text header;
    private long visibility;
    private boolean visible;

    public PlayerTabOverlay(Minecraft var1, GameGui var2) {
        this.minecraft = var1;
        this.gui = var2;
    }

    public String getDisplayName(PlayerInfo var1) {
        return var1.getDisplayName() != null
            ? var1.getDisplayName().getFormattedString()
            : Team.getMemberDisplayName(var1.getTeam(), var1.getProfile().getName());
    }

    public void setVisible(boolean var1) {
        if (var1 && !this.visible) {
            this.visibility = Minecraft.getTime();
        }

        this.visible = var1;
    }

    public void render(int var1, Scoreboard var2, ScoreboardObjective var3) {
        ClientPlayNetworkHandler var4 = this.minecraft.player.networkHandler;
        List var5 = PLAYER_ORDERING.sortedCopy(var4.getOnlinePlayers());
        int var6 = 0;
        int var7 = 0;

        for (PlayerInfo var9 : var5) {
            int var10 = this.minecraft.textRenderer.getWidth(this.getDisplayName(var9));
            var6 = Math.max(var6, var10);
            if (var3 != null && var3.getRenderType() != ScoreboardCriterion__RenderType.HEARTS) {
                var10 = this.minecraft.textRenderer.getWidth(" " + var2.getScore(var9.getProfile().getName(), var3).get());
                var7 = Math.max(var7, var10);
            }
        }

        var5 = var5.subList(0, Math.min(var5.size(), 80));
        int var29 = var5.size();
        int var30 = var29;

        int var32;
        for (var32 = 1; var30 > 20; var30 = (var29 + var32 - 1) / var32) {
            var32++;
        }

        boolean var11 = this.minecraft.isIntegratedServerRunning() || this.minecraft.getNetworkHandler().getConnection().isEncrypted();
        int var12;
        if (var3 != null) {
            if (var3.getRenderType() == ScoreboardCriterion__RenderType.HEARTS) {
                var12 = 90;
            } else {
                var12 = var7;
            }
        } else {
            var12 = 0;
        }

        int var13 = Math.min(var32 * ((var11 ? 9 : 0) + var6 + var12 + 13), var1 - 50) / var32;
        int var14 = var1 / 2 - (var13 * var32 + (var32 - 1) * 5) / 2;
        int var15 = 10;
        int var16 = var13 * var32 + (var32 - 1) * 5;
        List var17 = null;
        List var18 = null;
        if (this.header != null) {
            var17 = this.minecraft.textRenderer.split(this.header.getFormattedString(), var1 - 50);

            for (String var20 : var17) {
                var16 = Math.max(var16, this.minecraft.textRenderer.getWidth(var20));
            }
        }

        if (this.footer != null) {
            var18 = this.minecraft.textRenderer.split(this.footer.getFormattedString(), var1 - 50);

            for (String var38 : var18) {
                var16 = Math.max(var16, this.minecraft.textRenderer.getWidth(var38));
            }
        }

        if (var17 != null) {
            fill(
                var1 / 2 - var16 / 2 - 1, var15 - 1, var1 / 2 + var16 / 2 + 1, var15 + var17.size() * this.minecraft.textRenderer.fontHeight, Integer.MIN_VALUE
            );

            for (String var39 : var17) {
                int var21 = this.minecraft.textRenderer.getWidth(var39);
                this.minecraft.textRenderer.drawWithShadow(var39, var1 / 2 - var21 / 2, var15, -1);
                var15 += this.minecraft.textRenderer.fontHeight;
            }

            var15++;
        }

        fill(var1 / 2 - var16 / 2 - 1, var15 - 1, var1 / 2 + var16 / 2 + 1, var15 + var30 * 9, Integer.MIN_VALUE);

        for (int var36 = 0; var36 < var29; var36++) {
            int var40 = var36 / var30;
            int var42 = var36 % var30;
            int var22 = var14 + var40 * var13 + var40 * 5;
            int var23 = var15 + var42 * 9;
            fill(var22, var23, var22 + var13, var23 + 8, 553648127);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableAlphaTest();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            if (var36 < var5.size()) {
                PlayerInfo var24 = (PlayerInfo)var5.get(var36);
                String var25 = this.getDisplayName(var24);
                if (var11) {
                    this.minecraft.getTextureManager().bind(var24.getSkinTexture());
                    GuiElement.drawTexture(var22, var23, 8.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
                    PlayerEntity var26 = this.minecraft.world.getPlayer(var24.getProfile().getId());
                    if (var26 != null && var26.isModelPartVisible(PlayerModelPart.HAT)) {
                        GuiElement.drawTexture(var22, var23, 40.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
                    }

                    var22 += 9;
                }

                if (var24.getGameMode() == WorldSettings__GameMode.SPECTATOR) {
                    var25 = Formatting.ITALIC + var25;
                    this.minecraft.textRenderer.drawWithShadow(var25, var22, var23, -1862270977);
                } else {
                    this.minecraft.textRenderer.drawWithShadow(var25, var22, var23, -1);
                }

                if (var3 != null && var24.getGameMode() != WorldSettings__GameMode.SPECTATOR) {
                    int var45 = var22 + var6 + 1;
                    int var27 = var45 + var12;
                    if (var27 - var45 > 5) {
                        this.renderDisplayScore(var3, var23, var24.getProfile().getName(), var45, var27, var24);
                    }
                }

                this.renderPing(var13, var22 - (var11 ? 9 : 0), var23, var24);
            }
        }

        if (var18 != null) {
            var15 += var30 * 9 + 1;
            fill(
                var1 / 2 - var16 / 2 - 1, var15 - 1, var1 / 2 + var16 / 2 + 1, var15 + var18.size() * this.minecraft.textRenderer.fontHeight, Integer.MIN_VALUE
            );

            for (String var41 : var18) {
                int var43 = this.minecraft.textRenderer.getWidth(var41);
                this.minecraft.textRenderer.drawWithShadow(var41, var1 / 2 - var43 / 2, var15, -1);
                var15 += this.minecraft.textRenderer.fontHeight;
            }
        }
    }

    protected void renderPing(int var1, int var2, int var3, PlayerInfo var4) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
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

    private void renderDisplayScore(ScoreboardObjective var1, int var2, String var3, int var4, int var5, PlayerInfo var6) {
        int var7 = var1.getScoreboard().getScore(var3, var1).get();
        if (var1.getRenderType() == ScoreboardCriterion__RenderType.HEARTS) {
            this.minecraft.getTextureManager().bind(ICONS_LOCATION);
            if (this.visibility == var6.getRenderVisibility()) {
                if (var7 < var6.getLastHealth()) {
                    var6.setLastHealthUpdateTime(Minecraft.getTime());
                    var6.setLastHealthAnimationTime(this.gui.getTicks() + 20);
                } else if (var7 > var6.getLastHealth()) {
                    var6.setLastHealthUpdateTime(Minecraft.getTime());
                    var6.setLastHealthAnimationTime(this.gui.getTicks() + 10);
                }
            }

            if (Minecraft.getTime() - var6.getLastHealthUpdateTime() > 1000L || this.visibility != var6.getRenderVisibility()) {
                var6.setLastHealth(var7);
                var6.setHealth(var7);
                var6.setLastHealthUpdateTime(Minecraft.getTime());
            }

            var6.setRenderVisibility(this.visibility);
            var6.setLastHealth(var7);
            int var8 = MathHelper.ceil(Math.max(var7, var6.getHealth()) / 2.0F);
            int var9 = Math.max(MathHelper.ceil(var7 / 2), Math.max(MathHelper.ceil(var6.getHealth() / 2), 10));
            boolean var10 = var6.getLastHealthAnimationTime() > this.gui.getTicks()
                && (var6.getLastHealthAnimationTime() - this.gui.getTicks()) / 3L % 2L == 1L;
            if (var8 > 0) {
                float var11 = Math.min((float)(var5 - var4 - 4) / var9, 9.0F);
                if (var11 > 3.0F) {
                    for (int var12 = var8; var12 < var9; var12++) {
                        this.drawTexture(var4 + var12 * var11, var2, var10 ? 25 : 16, 0, 9, 9);
                    }

                    for (int var16 = 0; var16 < var8; var16++) {
                        this.drawTexture(var4 + var16 * var11, var2, var10 ? 25 : 16, 0, 9, 9);
                        if (var10) {
                            if (var16 * 2 + 1 < var6.getHealth()) {
                                this.drawTexture(var4 + var16 * var11, var2, 70, 0, 9, 9);
                            }

                            if (var16 * 2 + 1 == var6.getHealth()) {
                                this.drawTexture(var4 + var16 * var11, var2, 79, 0, 9, 9);
                            }
                        }

                        if (var16 * 2 + 1 < var7) {
                            this.drawTexture(var4 + var16 * var11, var2, var16 >= 10 ? 160 : 52, 0, 9, 9);
                        }

                        if (var16 * 2 + 1 == var7) {
                            this.drawTexture(var4 + var16 * var11, var2, var16 >= 10 ? 169 : 61, 0, 9, 9);
                        }
                    }
                } else {
                    float var17 = MathHelper.clamp(var7 / 20.0F, 0.0F, 1.0F);
                    int var13 = (int)((1.0F - var17) * 255.0F) << 16 | (int)(var17 * 255.0F) << 8;
                    String var14 = "" + var7 / 2.0F;
                    if (var5 - this.minecraft.textRenderer.getWidth(var14 + "hp") >= var4) {
                        var14 = var14 + "hp";
                    }

                    this.minecraft.textRenderer.drawWithShadow(var14, (var5 + var4) / 2 - this.minecraft.textRenderer.getWidth(var14) / 2, var2, var13);
                }
            }
        } else {
            String var15 = Formatting.YELLOW + "" + var7;
            this.minecraft.textRenderer.drawWithShadow(var15, var5 - this.minecraft.textRenderer.getWidth(var15), var2, 16777215);
        }
    }

    public void setFooter(Text var1) {
        this.footer = var1;
    }

    public void setHeader(Text var1) {
        this.header = var1;
    }

    public void reset() {
        this.header = null;
        this.footer = null;
    }
}

