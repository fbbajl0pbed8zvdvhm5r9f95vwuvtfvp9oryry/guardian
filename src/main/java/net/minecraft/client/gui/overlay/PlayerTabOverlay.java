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
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldSettings__GameMode;

@Environment(EnvType.CLIENT)
public class PlayerTabOverlay extends GuiElement {
    private static final Ordering PLAYER_ORDERING = Ordering.from(new PlayerTabOverlay__PlayerInfoComparator(null));
    private final Minecraft minecraft;
    private Text footer;
    private Text header;

    public PlayerTabOverlay(Minecraft var1) {
        this.minecraft = var1;
    }

    public String getDisplayName(PlayerInfo var1) {
        return var1.getDisplayName() != null
            ? var1.getDisplayName().getFormattedString()
            : Team.getMemberDisplayName(var1.getTeam(), var1.getProfile().getName());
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

        int var28 = var5.size();
        int var29 = var28;

        int var31;
        for (var31 = 1; var29 > 20; var29 = (var28 + var31 - 1) / var31) {
            var31++;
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

        int var13 = Math.min(var31 * ((var11 ? 9 : 0) + var6 + var12 + 13), var1 - 50) / var31;
        int var14 = var1 / 2 - (var13 * var31 + (var31 - 1) * 5) / 2;
        int var15 = 10;
        int var16 = var13 * var31 + (var31 - 1) * 5;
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

            for (String var37 : var18) {
                var16 = Math.max(var16, this.minecraft.textRenderer.getWidth(var37));
            }
        }

        if (var17 != null) {
            fill(
                var1 / 2 - var16 / 2 - 1, var15 - 1, var1 / 2 + var16 / 2 + 1, var15 + var17.size() * this.minecraft.textRenderer.fontHeight, Integer.MIN_VALUE
            );

            for (String var38 : var17) {
                int var21 = this.minecraft.textRenderer.getWidth(var38);
                this.minecraft.textRenderer.drawWithShadow(var38, var1 / 2 - var21 / 2, var15, -1);
                var15 += this.minecraft.textRenderer.fontHeight;
            }

            var15++;
        }

        fill(var1 / 2 - var16 / 2 - 1, var15 - 1, var1 / 2 + var16 / 2 + 1, var15 + var29 * 9, Integer.MIN_VALUE);

        for (int var35 = 0; var35 < var28; var35++) {
            int var39 = var35 / var29;
            int var41 = var35 % var29;
            int var22 = var14 + var39 * var13 + var39 * 5;
            int var23 = var15 + var41 * 9;
            fill(var22, var23, var22 + var13, var23 + 8, 553648127);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableAlphaTest();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            if (var35 < var5.size()) {
                PlayerInfo var24 = (PlayerInfo)var5.get(var35);
                String var25 = this.getDisplayName(var24);
                if (var11) {
                    this.minecraft.getTextureManager().bind(var24.getSkinTexture());
                    GuiElement.drawTexture(var22, var23, 8.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
                    GuiElement.drawTexture(var22, var23, 40.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
                    var22 += 9;
                }

                if (var24.getGameMode() == WorldSettings__GameMode.SPECTATOR) {
                    var25 = Formatting.ITALIC + var25;
                    this.minecraft.textRenderer.drawWithShadow(var25, var22, var23, -1862270977);
                } else {
                    this.minecraft.textRenderer.drawWithShadow(var25, var22, var23, -1);
                }

                if (var3 != null && var24.getGameMode() != WorldSettings__GameMode.SPECTATOR) {
                    int var26 = var22 + var6 + 1;
                    int var27 = var26 + var12;
                    if (var27 - var26 > 5) {
                        this.renderDisplayScore(var3, var23, var24.getProfile().getName(), var26, var27);
                    }
                }

                this.renderPing(var13, var22 - (var11 ? 9 : 0), var23, var24);
            }
        }

        if (var18 != null) {
            var15 += var29 * 9 + 1;
            fill(
                var1 / 2 - var16 / 2 - 1, var15 - 1, var1 / 2 + var16 / 2 + 1, var15 + var18.size() * this.minecraft.textRenderer.fontHeight, Integer.MIN_VALUE
            );

            for (String var40 : var18) {
                int var42 = this.minecraft.textRenderer.getWidth(var40);
                this.minecraft.textRenderer.drawWithShadow(var40, var1 / 2 - var42 / 2, var15, -1);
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

    public void setFooter(Text var1) {
        this.footer = var1;
    }

    public void setHeader(Text var1) {
        this.header = var1;
    }
}

