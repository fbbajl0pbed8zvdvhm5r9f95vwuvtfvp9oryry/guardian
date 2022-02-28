package net.minecraft.client.gui.components;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Ordering;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

@Environment(EnvType.CLIENT)
public class PlayerTabOverlay extends GuiComponent {
    private static final Ordering<PlayerInfo> PLAYER_ORDERING = Ordering.from(new PlayerTabOverlay.PlayerInfoComparator());
    public static final int MAX_ROWS_PER_COL = 20;
    public static final int HEART_EMPTY_CONTAINER = 16;
    public static final int HEART_EMPTY_CONTAINER_BLINKING = 25;
    public static final int HEART_FULL = 52;
    public static final int HEART_HALF_FULL = 61;
    public static final int HEART_GOLDEN_FULL = 160;
    public static final int HEART_GOLDEN_HALF_FULL = 169;
    public static final int HEART_GHOST_FULL = 70;
    public static final int HEART_GHOST_HALF_FULL = 79;
    private final Minecraft minecraft;
    private final Gui gui;
    @Nullable
    private Component footer;
    @Nullable
    private Component header;
    /**
     * The last time the playerlist was opened (went from not being renderd, to being rendered)
     */
    private long visibilityId;
    /**
     * Weither or not the playerlist is currently being rendered
     */
    private boolean visible;

    public PlayerTabOverlay(Minecraft minecraft, Gui gui) {
        this.minecraft = minecraft;
        this.gui = gui;
    }

    public Component getNameForDisplay(PlayerInfo playerInfo) {
        return playerInfo.getTabListDisplayName() != null
            ? this.decorateName(playerInfo, playerInfo.getTabListDisplayName().copy())
            : this.decorateName(playerInfo, PlayerTeam.formatNameForTeam(playerInfo.getTeam(), new TextComponent(playerInfo.getProfile().getName())));
    }

    private Component decorateName(PlayerInfo playerInfo, MutableComponent name) {
        return playerInfo.getGameMode() == GameType.SPECTATOR ? name.withStyle(ChatFormatting.ITALIC) : name;
    }

    /**
     * Called by GuiIngame to update the information stored in the playerlist, does not actually render the list, however.
     */
    public void setVisible(boolean visible) {
        if (visible && !this.visible) {
            this.visibilityId = Util.getMillis();
        }

        this.visible = visible;
    }

    public void render(PoseStack poseStack, int width, Scoreboard scoreboard, @Nullable Objective objective) {
        ClientPacketListener clientPacketListener = this.minecraft.player.connection;
        List<PlayerInfo> list = PLAYER_ORDERING.sortedCopy(clientPacketListener.getOnlinePlayers());
        int i = 0;
        int j = 0;

        for (PlayerInfo playerInfo : list) {
            int k = this.minecraft.font.width(this.getNameForDisplay(playerInfo));
            i = Math.max(i, k);
            if (objective != null && objective.getRenderType() != ObjectiveCriteria.RenderType.HEARTS) {
                k = this.minecraft.font.width(" " + scoreboard.getOrCreatePlayerScore(playerInfo.getProfile().getName(), objective).getScore());
                j = Math.max(j, k);
            }
        }

        list = list.subList(0, Math.min(list.size(), 80));
        int l = list.size();
        int m = l;

        int n;
        for (n = 1; m > 20; m = (l + n - 1) / n) {
            n++;
        }

        boolean bl = this.minecraft.isLocalServer() || this.minecraft.getConnection().getConnection().isEncrypted();
        int o;
        if (objective != null) {
            if (objective.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
                o = 90;
            } else {
                o = j;
            }
        } else {
            o = 0;
        }

        int r = Math.min(n * ((bl ? 9 : 0) + i + o + 13), width - 50) / n;
        int s = width / 2 - (r * n + (n - 1) * 5) / 2;
        int t = 10;
        int u = r * n + (n - 1) * 5;
        List<FormattedCharSequence> list2 = null;
        if (this.header != null) {
            list2 = this.minecraft.font.split(this.header, width - 50);

            for (FormattedCharSequence formattedCharSequence : list2) {
                u = Math.max(u, this.minecraft.font.width(formattedCharSequence));
            }
        }

        List<FormattedCharSequence> list3 = null;
        if (this.footer != null) {
            list3 = this.minecraft.font.split(this.footer, width - 50);

            for (FormattedCharSequence formattedCharSequence2 : list3) {
                u = Math.max(u, this.minecraft.font.width(formattedCharSequence2));
            }
        }

        if (list2 != null) {
            fill(poseStack, width / 2 - u / 2 - 1, t - 1, width / 2 + u / 2 + 1, t + list2.size() * 9, Integer.MIN_VALUE);

            for (FormattedCharSequence formattedCharSequence3 : list2) {
                int v = this.minecraft.font.width(formattedCharSequence3);
                this.minecraft.font.drawShadow(poseStack, formattedCharSequence3, width / 2 - v / 2, t, -1);
                t += 9;
            }

            t++;
        }

        fill(poseStack, width / 2 - u / 2 - 1, t - 1, width / 2 + u / 2 + 1, t + m * 9, Integer.MIN_VALUE);
        int w = this.minecraft.options.getBackgroundColor(553648127);

        for (int x = 0; x < l; x++) {
            int y = x / m;
            int z = x % m;
            int ab = s + y * r + y * 5;
            int bb = t + z * 9;
            fill(poseStack, ab, bb, ab + r, bb + 8, w);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            if (x < list.size()) {
                PlayerInfo playerInfo2 = list.get(x);
                GameProfile gameProfile = playerInfo2.getProfile();
                if (bl) {
                    Player player = this.minecraft.level.getPlayerByUUID(gameProfile.getId());
                    boolean bl2 = player != null && LivingEntityRenderer.isEntityUpsideDown(player);
                    RenderSystem.setShaderTexture(0, playerInfo2.getSkinLocation());
                    int cb = 8 + (bl2 ? 8 : 0);
                    int db = 8 * (bl2 ? -1 : 1);
                    GuiComponent.blit(poseStack, ab, bb, 8, 8, 8.0F, cb, 8, db, 64, 64);
                    if (player != null && player.isModelPartShown(PlayerModelPart.HAT)) {
                        int eb = 8 + (bl2 ? 8 : 0);
                        int fb = 8 * (bl2 ? -1 : 1);
                        GuiComponent.blit(poseStack, ab, bb, 8, 8, 40.0F, eb, 8, fb, 64, 64);
                    }

                    ab += 9;
                }

                this.minecraft
                    .font
                    .drawShadow(poseStack, this.getNameForDisplay(playerInfo2), ab, bb, playerInfo2.getGameMode() == GameType.SPECTATOR ? -1862270977 : -1);
                if (objective != null && playerInfo2.getGameMode() != GameType.SPECTATOR) {
                    int gb = ab + i + 1;
                    int hb = gb + o;
                    if (hb - gb > 5) {
                        this.renderTablistScore(objective, bb, gameProfile.getName(), gb, hb, playerInfo2, poseStack);
                    }
                }

                this.renderPingIcon(poseStack, r, ab - (bl ? 9 : 0), bb, playerInfo2);
            }
        }

        if (list3 != null) {
            t += m * 9 + 1;
            fill(poseStack, width / 2 - u / 2 - 1, t - 1, width / 2 + u / 2 + 1, t + list3.size() * 9, Integer.MIN_VALUE);

            for (FormattedCharSequence formattedCharSequence4 : list3) {
                int ib = this.minecraft.font.width(formattedCharSequence4);
                this.minecraft.font.drawShadow(poseStack, formattedCharSequence4, width / 2 - ib / 2, t, -1);
                t += 9;
            }
        }
    }

    protected void renderPingIcon(PoseStack poseStack, int i, int j, int y, PlayerInfo playerInfo) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, GUI_ICONS_LOCATION);
        int k = 0;
        int l;
        if (playerInfo.getLatency() < 0) {
            l = 5;
        } else if (playerInfo.getLatency() < 150) {
            l = 0;
        } else if (playerInfo.getLatency() < 300) {
            l = 1;
        } else if (playerInfo.getLatency() < 600) {
            l = 2;
        } else if (playerInfo.getLatency() < 1000) {
            l = 3;
        } else {
            l = 4;
        }

        this.setBlitOffset(this.getBlitOffset() + 100);
        this.blit(poseStack, j + i - 11, y, 0, 176 + l * 8, 10, 8);
        this.setBlitOffset(this.getBlitOffset() - 100);
    }

    private void renderTablistScore(Objective objective, int y, String string, int i, int j, PlayerInfo playerInfo, PoseStack poseStack) {
        int k = objective.getScoreboard().getOrCreatePlayerScore(string, objective).getScore();
        if (objective.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
            RenderSystem.setShaderTexture(0, GUI_ICONS_LOCATION);
            long l = Util.getMillis();
            if (this.visibilityId == playerInfo.getRenderVisibilityId()) {
                if (k < playerInfo.getLastHealth()) {
                    playerInfo.setLastHealthTime(l);
                    playerInfo.setHealthBlinkTime(this.gui.getGuiTicks() + 20);
                } else if (k > playerInfo.getLastHealth()) {
                    playerInfo.setLastHealthTime(l);
                    playerInfo.setHealthBlinkTime(this.gui.getGuiTicks() + 10);
                }
            }

            if (l - playerInfo.getLastHealthTime() > 1000L || this.visibilityId != playerInfo.getRenderVisibilityId()) {
                playerInfo.setLastHealth(k);
                playerInfo.setDisplayHealth(k);
                playerInfo.setLastHealthTime(l);
            }

            playerInfo.setRenderVisibilityId(this.visibilityId);
            playerInfo.setLastHealth(k);
            int m = Mth.ceil(Math.max(k, playerInfo.getDisplayHealth()) / 2.0F);
            int n = Math.max(Mth.ceil(k / 2), Math.max(Mth.ceil(playerInfo.getDisplayHealth() / 2), 10));
            boolean bl = playerInfo.getHealthBlinkTime() > this.gui.getGuiTicks() && (playerInfo.getHealthBlinkTime() - this.gui.getGuiTicks()) / 3L % 2L == 1L;
            if (m > 0) {
                int o = Mth.floor(Math.min((float)(j - i - 4) / n, 9.0F));
                if (o > 3) {
                    for (int p = m; p < n; p++) {
                        this.blit(poseStack, i + p * o, y, bl ? 25 : 16, 0, 9, 9);
                    }

                    for (int q = 0; q < m; q++) {
                        this.blit(poseStack, i + q * o, y, bl ? 25 : 16, 0, 9, 9);
                        if (bl) {
                            if (q * 2 + 1 < playerInfo.getDisplayHealth()) {
                                this.blit(poseStack, i + q * o, y, 70, 0, 9, 9);
                            }

                            if (q * 2 + 1 == playerInfo.getDisplayHealth()) {
                                this.blit(poseStack, i + q * o, y, 79, 0, 9, 9);
                            }
                        }

                        if (q * 2 + 1 < k) {
                            this.blit(poseStack, i + q * o, y, q >= 10 ? 160 : 52, 0, 9, 9);
                        }

                        if (q * 2 + 1 == k) {
                            this.blit(poseStack, i + q * o, y, q >= 10 ? 169 : 61, 0, 9, 9);
                        }
                    }
                } else {
                    float f = Mth.clamp(k / 20.0F, 0.0F, 1.0F);
                    int r = (int)((1.0F - f) * 255.0F) << 16 | (int)(f * 255.0F) << 8;
                    String string2 = k / 2.0F + "";
                    if (j - this.minecraft.font.width(string2 + "hp") >= i) {
                        string2 = string2 + "hp";
                    }

                    this.minecraft.font.drawShadow(poseStack, string2, (j + i) / 2 - this.minecraft.font.width(string2) / 2, y, r);
                }
            }
        } else {
            String string3 = "" + ChatFormatting.YELLOW + k;
            this.minecraft.font.drawShadow(poseStack, string3, j - this.minecraft.font.width(string3), y, 16777215);
        }
    }

    public void setFooter(@Nullable Component footer) {
        this.footer = footer;
    }

    public void setHeader(@Nullable Component header) {
        this.header = header;
    }

    public void reset() {
        this.header = null;
        this.footer = null;
    }

    @Environment(EnvType.CLIENT)
    static class PlayerInfoComparator implements Comparator<PlayerInfo> {
        public int compare(PlayerInfo playerInfo, PlayerInfo playerInfo2) {
            PlayerTeam playerTeam = playerInfo.getTeam();
            PlayerTeam playerTeam2 = playerInfo2.getTeam();
            return ComparisonChain.start()
                .compareTrueFirst(playerInfo.getGameMode() != GameType.SPECTATOR, playerInfo2.getGameMode() != GameType.SPECTATOR)
                .compare(playerTeam != null ? playerTeam.getName() : "", playerTeam2 != null ? playerTeam2.getName() : "")
                .compare(playerInfo.getProfile().getName(), playerInfo2.getProfile().getName(), String::compareToIgnoreCase)
                .result();
        }
    }
}

