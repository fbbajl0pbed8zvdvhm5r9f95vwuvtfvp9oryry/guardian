package net.minecraft.client.gui.hud;

import com.google.common.collect.Ordering;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2292;
import net.minecraft.class_2309;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.entity.PlayerModelPart;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class PlayerListHud extends DrawableHelper {
    private static final Ordering ENTRY_ORDERING = Ordering.from(new class_2309(null));
    private final MinecraftClient client;
    private final InGameHud inGameHud;
    private Text footer;
    private Text header;
    private long showTime;
    private boolean visible;

    public PlayerListHud(MinecraftClient var1, InGameHud var2) {
        this.client = var1;
        this.inGameHud = var2;
    }

    public String getPlayerName(PlayerListEntry var1) {
        return var1.getDisplayName() != null
            ? var1.getDisplayName().asFormattedString()
            : Team.decorateName(var1.getScoreboardTeam(), var1.getProfile().getName());
    }

    public void tick(boolean var1) {
        if (var1 && !this.visible) {
            this.showTime = MinecraftClient.getTime();
        }

        this.visible = var1;
    }

    public void render(int var1, Scoreboard var2, ScoreboardObjective var3) {
        ClientPlayNetworkHandler var4 = this.client.player.networkHandler;
        List var5 = ENTRY_ORDERING.sortedCopy(var4.getPlayerList());
        int var6 = 0;
        int var7 = 0;

        for (PlayerListEntry var9 : var5) {
            int var10 = this.client.textRenderer.getStringWidth(this.getPlayerName(var9));
            var6 = Math.max(var6, var10);
            if (var3 != null && var3.method_9351() != class_2292.HEARTS) {
                var10 = this.client.textRenderer.getStringWidth(" " + var2.getPlayerScore(var9.getProfile().getName(), var3).getScore());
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

        boolean var11 = this.client.isIntegratedServerRunning() || this.client.getNetworkHandler().getClientConnection().isEncrypted();
        int var12;
        if (var3 != null) {
            if (var3.method_9351() == class_2292.HEARTS) {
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
            var17 = this.client.textRenderer.wrapLines(this.header.asFormattedString(), var1 - 50);

            for (String var20 : var17) {
                var16 = Math.max(var16, this.client.textRenderer.getStringWidth(var20));
            }
        }

        if (this.footer != null) {
            var18 = this.client.textRenderer.wrapLines(this.footer.asFormattedString(), var1 - 50);

            for (String var38 : var18) {
                var16 = Math.max(var16, this.client.textRenderer.getStringWidth(var38));
            }
        }

        if (var17 != null) {
            fill(var1 / 2 - var16 / 2 - 1, var15 - 1, var1 / 2 + var16 / 2 + 1, var15 + var17.size() * this.client.textRenderer.fontHeight, Integer.MIN_VALUE);

            for (String var39 : var17) {
                int var21 = this.client.textRenderer.getStringWidth(var39);
                this.client.textRenderer.drawWithShadow(var39, var1 / 2 - var21 / 2, var15, -1);
                var15 += this.client.textRenderer.fontHeight;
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
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableAlphaTest();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            if (var36 < var5.size()) {
                PlayerListEntry var24 = (PlayerListEntry)var5.get(var36);
                String var25 = this.getPlayerName(var24);
                if (var11) {
                    this.client.getTextureManager().bindTexture(var24.getSkinTexture());
                    DrawableHelper.drawTexture(var22, var23, 8.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
                    PlayerEntity var26 = this.client.world.getPlayerByUuid(var24.getProfile().getId());
                    if (var26 != null && var26.isPartVisible(PlayerModelPart.HAT)) {
                        DrawableHelper.drawTexture(var22, var23, 40.0F, 8.0F, 8, 8, 8, 8, 64.0F, 64.0F);
                    }

                    var22 += 9;
                }

                if (var24.getGameMode() == GameMode.SPECTATOR) {
                    var25 = Formatting.ITALIC + var25;
                    this.client.textRenderer.drawWithShadow(var25, var22, var23, -1862270977);
                } else {
                    this.client.textRenderer.drawWithShadow(var25, var22, var23, -1);
                }

                if (var3 != null && var24.getGameMode() != GameMode.SPECTATOR) {
                    int var45 = var22 + var6 + 1;
                    int var27 = var45 + var12;
                    if (var27 - var45 > 5) {
                        this.renderScoreboardObjective(var3, var23, var24.getProfile().getName(), var45, var27, var24);
                    }
                }

                this.renderLatencyIcon(var13, var22 - (var11 ? 9 : 0), var23, var24);
            }
        }

        if (var18 != null) {
            var15 += var30 * 9 + 1;
            fill(var1 / 2 - var16 / 2 - 1, var15 - 1, var1 / 2 + var16 / 2 + 1, var15 + var18.size() * this.client.textRenderer.fontHeight, Integer.MIN_VALUE);

            for (String var41 : var18) {
                int var43 = this.client.textRenderer.getStringWidth(var41);
                this.client.textRenderer.drawWithShadow(var41, var1 / 2 - var43 / 2, var15, -1);
                var15 += this.client.textRenderer.fontHeight;
            }
        }
    }

    protected void renderLatencyIcon(int var1, int var2, int var3, PlayerListEntry var4) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(GUI_ICONS_TEXTURE);
        byte var5 = 0;
        byte var6 = 0;
        if (var4.getLatency() < 0) {
            var6 = 5;
        } else if (var4.getLatency() < 150) {
            var6 = 0;
        } else if (var4.getLatency() < 300) {
            var6 = 1;
        } else if (var4.getLatency() < 600) {
            var6 = 2;
        } else if (var4.getLatency() < 1000) {
            var6 = 3;
        } else {
            var6 = 4;
        }

        this.zOffset += 100.0F;
        this.drawTexture(var2 + var1 - 11, var3, 0 + var5 * 10, 176 + var6 * 8, 10, 8);
        this.zOffset -= 100.0F;
    }

    private void renderScoreboardObjective(ScoreboardObjective var1, int var2, String var3, int var4, int var5, PlayerListEntry var6) {
        int var7 = var1.getScoreboard().getPlayerScore(var3, var1).getScore();
        if (var1.method_9351() == class_2292.HEARTS) {
            this.client.getTextureManager().bindTexture(GUI_ICONS_TEXTURE);
            if (this.showTime == var6.getShowTime()) {
                if (var7 < var6.getLastHealth()) {
                    var6.setLastHealthTime(MinecraftClient.getTime());
                    var6.setBlinkingHeartTime(this.inGameHud.getTicks() + 20);
                } else if (var7 > var6.getLastHealth()) {
                    var6.setLastHealthTime(MinecraftClient.getTime());
                    var6.setBlinkingHeartTime(this.inGameHud.getTicks() + 10);
                }
            }

            if (MinecraftClient.getTime() - var6.getLastHealthTime() > 1000L || this.showTime != var6.getShowTime()) {
                var6.setLastHealth(var7);
                var6.setHealth(var7);
                var6.setLastHealthTime(MinecraftClient.getTime());
            }

            var6.setShowTime(this.showTime);
            var6.setLastHealth(var7);
            int var8 = MathHelper.ceil(Math.max(var7, var6.getHealth()) / 2.0F);
            int var9 = Math.max(MathHelper.ceil(var7 / 2), Math.max(MathHelper.ceil(var6.getHealth() / 2), 10));
            boolean var10 = var6.getBlinkingHeartTime() > this.inGameHud.getTicks()
                && (var6.getBlinkingHeartTime() - this.inGameHud.getTicks()) / 3L % 2L == 1L;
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
                    if (var5 - this.client.textRenderer.getStringWidth(var14 + "hp") >= var4) {
                        var14 = var14 + "hp";
                    }

                    this.client.textRenderer.drawWithShadow(var14, (var5 + var4) / 2 - this.client.textRenderer.getStringWidth(var14) / 2, var2, var13);
                }
            }
        } else {
            String var15 = Formatting.YELLOW + "" + var7;
            this.client.textRenderer.drawWithShadow(var15, var5 - this.client.textRenderer.getStringWidth(var15), var2, 16777215);
        }
    }

    public void setFooter(Text var1) {
        this.footer = var1;
    }

    public void setHeader(Text var1) {
        this.header = var1;
    }

    public void clear() {
        this.header = null;
        this.footer = null;
    }
}

