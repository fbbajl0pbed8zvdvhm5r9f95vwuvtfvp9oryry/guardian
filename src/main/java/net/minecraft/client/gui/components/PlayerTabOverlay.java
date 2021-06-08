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

    private Component decorateName(PlayerInfo playerInfo, MutableComponent mutableComponent) {
        return playerInfo.getGameMode() == GameType.SPECTATOR ? mutableComponent.withStyle(ChatFormatting.ITALIC) : mutableComponent;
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

    public void render(PoseStack poseStack, int i, Scoreboard scoreboard, @Nullable Objective objective) {
        ClientPacketListener clientPacketListener = this.minecraft.player.connection;
        List<PlayerInfo> list = PLAYER_ORDERING.sortedCopy(clientPacketListener.getOnlinePlayers());
        int j = 0;
        int k = 0;

        for (PlayerInfo playerInfo : list) {
            int l = this.minecraft.font.width(this.getNameForDisplay(playerInfo));
            j = Math.max(j, l);
            if (objective != null && objective.getRenderType() != ObjectiveCriteria.RenderType.HEARTS) {
                l = this.minecraft.font.width(" " + scoreboard.getOrCreatePlayerScore(playerInfo.getProfile().getName(), objective).getScore());
                k = Math.max(k, l);
            }
        }

        list = list.subList(0, Math.min(list.size(), 80));
        int m = list.size();
        int n = m;

        int o;
        for (o = 1; n > 20; n = (m + o - 1) / o) {
            o++;
        }

        boolean bl = this.minecraft.isLocalServer() || this.minecraft.getConnection().getConnection().isEncrypted();
        int p;
        if (objective != null) {
            if (objective.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
                p = 90;
            } else {
                p = k;
            }
        } else {
            p = 0;
        }

        int s = Math.min(o * ((bl ? 9 : 0) + j + p + 13), i - 50) / o;
        int t = i / 2 - (s * o + (o - 1) * 5) / 2;
        int u = 10;
        int v = s * o + (o - 1) * 5;
        List<FormattedCharSequence> list2 = null;
        if (this.header != null) {
            list2 = this.minecraft.font.split(this.header, i - 50);

            for (FormattedCharSequence formattedCharSequence : list2) {
                v = Math.max(v, this.minecraft.font.width(formattedCharSequence));
            }
        }

        List<FormattedCharSequence> list3 = null;
        if (this.footer != null) {
            list3 = this.minecraft.font.split(this.footer, i - 50);

            for (FormattedCharSequence formattedCharSequence2 : list3) {
                v = Math.max(v, this.minecraft.font.width(formattedCharSequence2));
            }
        }

        if (list2 != null) {
            fill(poseStack, i / 2 - v / 2 - 1, u - 1, i / 2 + v / 2 + 1, u + list2.size() * 9, Integer.MIN_VALUE);

            for (FormattedCharSequence formattedCharSequence3 : list2) {
                int w = this.minecraft.font.width(formattedCharSequence3);
                this.minecraft.font.drawShadow(poseStack, formattedCharSequence3, i / 2 - w / 2, u, -1);
                u += 9;
            }

            u++;
        }

        fill(poseStack, i / 2 - v / 2 - 1, u - 1, i / 2 + v / 2 + 1, u + n * 9, Integer.MIN_VALUE);
        int x = this.minecraft.options.getBackgroundColor(553648127);

        for (int y = 0; y < m; y++) {
            int z = y / n;
            int ab = y % n;
            int bb = t + z * s + z * 5;
            int cb = u + ab * 9;
            fill(poseStack, bb, cb, bb + s, cb + 8, x);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            if (y < list.size()) {
                PlayerInfo playerInfo2 = list.get(y);
                GameProfile gameProfile = playerInfo2.getProfile();
                if (bl) {
                    Player player = this.minecraft.level.getPlayerByUUID(gameProfile.getId());
                    boolean bl2 = player != null
                        && player.isModelPartShown(PlayerModelPart.CAPE)
                        && ("Dinnerbone".equals(gameProfile.getName()) || "Grumm".equals(gameProfile.getName()));
                    RenderSystem.setShaderTexture(0, playerInfo2.getSkinLocation());
                    int db = 8 + (bl2 ? 8 : 0);
                    int eb = 8 * (bl2 ? -1 : 1);
                    GuiComponent.blit(poseStack, bb, cb, 8, 8, 8.0F, db, 8, eb, 64, 64);
                    if (player != null && player.isModelPartShown(PlayerModelPart.HAT)) {
                        int fb = 8 + (bl2 ? 8 : 0);
                        int gb = 8 * (bl2 ? -1 : 1);
                        GuiComponent.blit(poseStack, bb, cb, 8, 8, 40.0F, fb, 8, gb, 64, 64);
                    }

                    bb += 9;
                }

                this.minecraft
                    .font
                    .drawShadow(poseStack, this.getNameForDisplay(playerInfo2), bb, cb, playerInfo2.getGameMode() == GameType.SPECTATOR ? -1862270977 : -1);
                if (objective != null && playerInfo2.getGameMode() != GameType.SPECTATOR) {
                    int hb = bb + j + 1;
                    int ib = hb + p;
                    if (ib - hb > 5) {
                        this.renderTablistScore(objective, cb, gameProfile.getName(), hb, ib, playerInfo2, poseStack);
                    }
                }

                this.renderPingIcon(poseStack, s, bb - (bl ? 9 : 0), cb, playerInfo2);
            }
        }

        if (list3 != null) {
            u += n * 9 + 1;
            fill(poseStack, i / 2 - v / 2 - 1, u - 1, i / 2 + v / 2 + 1, u + list3.size() * 9, Integer.MIN_VALUE);

            for (FormattedCharSequence formattedCharSequence4 : list3) {
                int jb = this.minecraft.font.width(formattedCharSequence4);
                this.minecraft.font.drawShadow(poseStack, formattedCharSequence4, i / 2 - jb / 2, u, -1);
                u += 9;
            }
        }
    }

    protected void renderPingIcon(PoseStack poseStack, int i, int j, int k, PlayerInfo playerInfo) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, GUI_ICONS_LOCATION);
        int l = 0;
        int m;
        if (playerInfo.getLatency() < 0) {
            m = 5;
        } else if (playerInfo.getLatency() < 150) {
            m = 0;
        } else if (playerInfo.getLatency() < 300) {
            m = 1;
        } else if (playerInfo.getLatency() < 600) {
            m = 2;
        } else if (playerInfo.getLatency() < 1000) {
            m = 3;
        } else {
            m = 4;
        }

        this.setBlitOffset(this.getBlitOffset() + 100);
        this.blit(poseStack, j + i - 11, k, 0, 176 + m * 8, 10, 8);
        this.setBlitOffset(this.getBlitOffset() - 100);
    }

    private void renderTablistScore(Objective objective, int i, String string, int j, int k, PlayerInfo playerInfo, PoseStack poseStack) {
        int l = objective.getScoreboard().getOrCreatePlayerScore(string, objective).getScore();
        if (objective.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
            RenderSystem.setShaderTexture(0, GUI_ICONS_LOCATION);
            long m = Util.getMillis();
            if (this.visibilityId == playerInfo.getRenderVisibilityId()) {
                if (l < playerInfo.getLastHealth()) {
                    playerInfo.setLastHealthTime(m);
                    playerInfo.setHealthBlinkTime(this.gui.getGuiTicks() + 20);
                } else if (l > playerInfo.getLastHealth()) {
                    playerInfo.setLastHealthTime(m);
                    playerInfo.setHealthBlinkTime(this.gui.getGuiTicks() + 10);
                }
            }

            if (m - playerInfo.getLastHealthTime() > 1000L || this.visibilityId != playerInfo.getRenderVisibilityId()) {
                playerInfo.setLastHealth(l);
                playerInfo.setDisplayHealth(l);
                playerInfo.setLastHealthTime(m);
            }

            playerInfo.setRenderVisibilityId(this.visibilityId);
            playerInfo.setLastHealth(l);
            int n = Mth.ceil(Math.max(l, playerInfo.getDisplayHealth()) / 2.0F);
            int o = Math.max(Mth.ceil(l / 2), Math.max(Mth.ceil(playerInfo.getDisplayHealth() / 2), 10));
            boolean bl = playerInfo.getHealthBlinkTime() > this.gui.getGuiTicks() && (playerInfo.getHealthBlinkTime() - this.gui.getGuiTicks()) / 3L % 2L == 1L;
            if (n > 0) {
                int p = Mth.floor(Math.min((float)(k - j - 4) / o, 9.0F));
                if (p > 3) {
                    for (int q = n; q < o; q++) {
                        this.blit(poseStack, j + q * p, i, bl ? 25 : 16, 0, 9, 9);
                    }

                    for (int r = 0; r < n; r++) {
                        this.blit(poseStack, j + r * p, i, bl ? 25 : 16, 0, 9, 9);
                        if (bl) {
                            if (r * 2 + 1 < playerInfo.getDisplayHealth()) {
                                this.blit(poseStack, j + r * p, i, 70, 0, 9, 9);
                            }

                            if (r * 2 + 1 == playerInfo.getDisplayHealth()) {
                                this.blit(poseStack, j + r * p, i, 79, 0, 9, 9);
                            }
                        }

                        if (r * 2 + 1 < l) {
                            this.blit(poseStack, j + r * p, i, r >= 10 ? 160 : 52, 0, 9, 9);
                        }

                        if (r * 2 + 1 == l) {
                            this.blit(poseStack, j + r * p, i, r >= 10 ? 169 : 61, 0, 9, 9);
                        }
                    }
                } else {
                    float f = Mth.clamp(l / 20.0F, 0.0F, 1.0F);
                    int s = (int)((1.0F - f) * 255.0F) << 16 | (int)(f * 255.0F) << 8;
                    String string2 = l / 2.0F + "";
                    if (k - this.minecraft.font.width(string2 + "hp") >= j) {
                        string2 = string2 + "hp";
                    }

                    this.minecraft.font.drawShadow(poseStack, string2, (k + j) / 2 - this.minecraft.font.width(string2) / 2, i, s);
                }
            }
        } else {
            String string3 = "" + ChatFormatting.YELLOW + l;
            this.minecraft.font.drawShadow(poseStack, string3, k - this.minecraft.font.width(string3), i, 16777215);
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

