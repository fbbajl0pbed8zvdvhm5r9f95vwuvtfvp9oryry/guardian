package net.minecraft.client.gui.components;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Ordering;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.level.GameType;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

@Environment(EnvType.CLIENT)
public class PlayerTabOverlay extends GuiComponent {
    private static final Ordering<PlayerInfo> PLAYER_ORDERING = Ordering.from((Comparator)(new PlayerInfoComparator()));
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
    private long visibilityId;
    private boolean visible;

    public PlayerTabOverlay(Minecraft minecraft, Gui gui) {
        this.minecraft = minecraft;
        this.gui = gui;
    }

    public Component getNameForDisplay(PlayerInfo playerInfo) {
        return playerInfo.getTabListDisplayName() != null ? this.decorateName(playerInfo, playerInfo.getTabListDisplayName().copy()) : this.decorateName(playerInfo, PlayerTeam.formatNameForTeam(playerInfo.getTeam(), new TextComponent(playerInfo.getProfile().getName())));
    }

    private Component decorateName(PlayerInfo playerInfo, MutableComponent mutableComponent) {
        return playerInfo.getGameMode() == GameType.SPECTATOR ? mutableComponent.withStyle(ChatFormatting.ITALIC) : mutableComponent;
    }

    public void setVisible(boolean bl) {
        if (bl && !this.visible) {
            this.visibilityId = Util.getMillis();
        }

        this.visible = bl;
    }

    public void render(PoseStack poseStack, int i, Scoreboard scoreboard, @Nullable Objective objective) {
        ClientPacketListener clientPacketListener = this.minecraft.player.connection;
        List<PlayerInfo> list = PLAYER_ORDERING.sortedCopy(clientPacketListener.getOnlinePlayers());
        int j = 0;
        int k = 0;
        Iterator var9 = list.iterator();

        int o;
        while(var9.hasNext()) {
            PlayerInfo playerInfo = (PlayerInfo)var9.next();
            o = this.minecraft.font.width((FormattedText)this.getNameForDisplay(playerInfo));
            j = Math.max(j, o);
            if (objective != null && objective.getRenderType() != ObjectiveCriteria.RenderType.HEARTS) {
                Font var10000 = this.minecraft.font;
                Score var10001 = scoreboard.getOrCreatePlayerScore(playerInfo.getProfile().getName(), objective);
                o = var10000.width(" " + var10001.getScore());
                k = Math.max(k, o);
            }
        }

        list = list.subList(0, Math.min(list.size(), 80));
        int m = list.size();
        int n = m;

        for(o = 1; n > 20; n = (m + o - 1) / o) {
            ++o;
        }

        boolean bl = this.minecraft.isLocalServer() || this.minecraft.getConnection().getConnection().isEncrypted();
        int r;
        if (objective != null) {
            if (objective.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
                r = 90;
            } else {
                r = k;
            }
        } else {
            r = 0;
        }

        int s = Math.min(o * ((bl ? 9 : 0) + j + r + 13), i - 50) / o;
        int t = i / 2 - (s * o + (o - 1) * 5) / 2;
        int u = 10;
        int v = s * o + (o - 1) * 5;
        List<FormattedCharSequence> list2 = null;
        if (this.header != null) {
            list2 = this.minecraft.font.split(this.header, i - 50);

            FormattedCharSequence formattedCharSequence;
            for(Iterator var19 = list2.iterator(); var19.hasNext(); v = Math.max(v, this.minecraft.font.width(formattedCharSequence))) {
                formattedCharSequence = (FormattedCharSequence)var19.next();
            }
        }

        List<FormattedCharSequence> list3 = null;
        FormattedCharSequence formattedCharSequence3;
        Iterator var38;
        if (this.footer != null) {
            list3 = this.minecraft.font.split(this.footer, i - 50);

            for(var38 = list3.iterator(); var38.hasNext(); v = Math.max(v, this.minecraft.font.width(formattedCharSequence3))) {
                formattedCharSequence3 = (FormattedCharSequence)var38.next();
            }
        }

        int var10002;
        int var10003;
        int var10005;
        int z;
        int var36;
        if (list2 != null) {
            var36 = i / 2 - v / 2 - 1;
            var10002 = u - 1;
            var10003 = i / 2 + v / 2 + 1;
            var10005 = list2.size();
            Objects.requireNonNull(this.minecraft.font);
            fill(poseStack, var36, var10002, var10003, u + var10005 * 9, Integer.MIN_VALUE);

            for(var38 = list2.iterator(); var38.hasNext(); u += 9) {
                formattedCharSequence3 = (FormattedCharSequence)var38.next();
                z = this.minecraft.font.width(formattedCharSequence3);
                this.minecraft.font.drawShadow(poseStack, (FormattedCharSequence)formattedCharSequence3, (float)(i / 2 - z / 2), (float)u, -1);
                Objects.requireNonNull(this.minecraft.font);
            }

            ++u;
        }

        fill(poseStack, i / 2 - v / 2 - 1, u - 1, i / 2 + v / 2 + 1, u + n * 9, Integer.MIN_VALUE);
        int x = this.minecraft.options.getBackgroundColor(553648127);

        int jb;
        for(int y = 0; y < m; ++y) {
            z = y / n;
            jb = y % n;
            int bb = t + z * s + z * 5;
            int cb = u + jb * 9;
            fill(poseStack, bb, cb, bb + s, cb + 8, x);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            if (y < list.size()) {
                PlayerInfo playerInfo2 = (PlayerInfo)list.get(y);
                GameProfile gameProfile = playerInfo2.getProfile();
                if (bl) {
                    Player player = this.minecraft.level.getPlayerByUUID(gameProfile.getId());
                    boolean bl2 = player != null && player.isModelPartShown(PlayerModelPart.CAPE) && ("Dinnerbone".equals(gameProfile.getName()) || "Grumm".equals(gameProfile.getName()));
                    RenderSystem.setShaderTexture(0, playerInfo2.getSkinLocation());
                    int db = 8 + (bl2 ? 8 : 0);
                    int eb = 8 * (bl2 ? -1 : 1);
                    GuiComponent.blit(poseStack, bb, cb, 8, 8, 8.0F, (float)db, 8, eb, 64, 64);
                    if (player != null && player.isModelPartShown(PlayerModelPart.HAT)) {
                        int fb = 8 + (bl2 ? 8 : 0);
                        int gb = 8 * (bl2 ? -1 : 1);
                        GuiComponent.blit(poseStack, bb, cb, 8, 8, 40.0F, (float)fb, 8, gb, 64, 64);
                    }

                    bb += 9;
                }

                this.minecraft.font.drawShadow(poseStack, this.getNameForDisplay(playerInfo2), (float)bb, (float)cb, playerInfo2.getGameMode() == GameType.SPECTATOR ? -1862270977 : -1);
                if (objective != null && playerInfo2.getGameMode() != GameType.SPECTATOR) {
                    int hb = bb + j + 1;
                    int ib = hb + r;
                    if (ib - hb > 5) {
                        this.renderTablistScore(objective, cb, gameProfile.getName(), hb, ib, playerInfo2, poseStack);
                    }
                }

                this.renderPingIcon(poseStack, s, bb - (bl ? 9 : 0), cb, playerInfo2);
            }
        }

        if (list3 != null) {
            u += n * 9 + 1;
            var36 = i / 2 - v / 2 - 1;
            var10002 = u - 1;
            var10003 = i / 2 + v / 2 + 1;
            var10005 = list3.size();
            Objects.requireNonNull(this.minecraft.font);
            fill(poseStack, var36, var10002, var10003, u + var10005 * 9, Integer.MIN_VALUE);

            for(Iterator var41 = list3.iterator(); var41.hasNext(); u += 9) {
                FormattedCharSequence formattedCharSequence4 = (FormattedCharSequence)var41.next();
                jb = this.minecraft.font.width(formattedCharSequence4);
                this.minecraft.font.drawShadow(poseStack, (FormattedCharSequence)formattedCharSequence4, (float)(i / 2 - jb / 2), (float)u, -1);
                Objects.requireNonNull(this.minecraft.font);
            }
        }

    }

    protected void renderPingIcon(PoseStack poseStack, int i, int j, int k, PlayerInfo playerInfo) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, GUI_ICONS_LOCATION);
        int l = false;
        byte r;
        if (playerInfo.getLatency() < 0) {
            r = 5;
        } else if (playerInfo.getLatency() < 150) {
            r = 0;
        } else if (playerInfo.getLatency() < 300) {
            r = 1;
        } else if (playerInfo.getLatency() < 600) {
            r = 2;
        } else if (playerInfo.getLatency() < 1000) {
            r = 3;
        } else {
            r = 4;
        }

        this.setBlitOffset(this.getBlitOffset() + 100);
        this.blit(poseStack, j + i - 11, k, 0, 176 + r * 8, 10, 8);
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
                    playerInfo.setHealthBlinkTime((long)(this.gui.getGuiTicks() + 20));
                } else if (l > playerInfo.getLastHealth()) {
                    playerInfo.setLastHealthTime(m);
                    playerInfo.setHealthBlinkTime((long)(this.gui.getGuiTicks() + 10));
                }
            }

            if (m - playerInfo.getLastHealthTime() > 1000L || this.visibilityId != playerInfo.getRenderVisibilityId()) {
                playerInfo.setLastHealth(l);
                playerInfo.setDisplayHealth(l);
                playerInfo.setLastHealthTime(m);
            }

            playerInfo.setRenderVisibilityId(this.visibilityId);
            playerInfo.setLastHealth(l);
            int n = Mth.ceil((float)Math.max(l, playerInfo.getDisplayHealth()) / 2.0F);
            int o = Math.max(Mth.ceil((float)(l / 2)), Math.max(Mth.ceil((float)(playerInfo.getDisplayHealth() / 2)), 10));
            boolean bl = playerInfo.getHealthBlinkTime() > (long)this.gui.getGuiTicks() && (playerInfo.getHealthBlinkTime() - (long)this.gui.getGuiTicks()) / 3L % 2L == 1L;
            if (n > 0) {
                int p = Mth.floor(Math.min((float)(k - j - 4) / (float)o, 9.0F));
                if (p > 3) {
                    int r;
                    for(r = n; r < o; ++r) {
                        this.blit(poseStack, j + r * p, i, bl ? 25 : 16, 0, 9, 9);
                    }

                    for(r = 0; r < n; ++r) {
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
                    float f = Mth.clamp((float)l / 20.0F, 0.0F, 1.0F);
                    int s = (int)((1.0F - f) * 255.0F) << 16 | (int)(f * 255.0F) << 8;
                    String string2 = "" + (float)l / 2.0F;
                    if (k - this.minecraft.font.width(string2 + "hp") >= j) {
                        string2 = string2 + "hp";
                    }

                    this.minecraft.font.drawShadow(poseStack, string2, (float)((k + j) / 2 - this.minecraft.font.width(string2) / 2), (float)i, s);
                }
            }
        } else {
            String string3 = ChatFormatting.YELLOW + l;
            this.minecraft.font.drawShadow(poseStack, string3, (float)(k - this.minecraft.font.width(string3)), (float)i, 16777215);
        }

    }

    public void setFooter(@Nullable Component component) {
        this.footer = component;
    }

    public void setHeader(@Nullable Component component) {
        this.header = component;
    }

    public void reset() {
        this.header = null;
        this.footer = null;
    }

    @Environment(EnvType.CLIENT)
    private static class PlayerInfoComparator implements Comparator<PlayerInfo> {
        PlayerInfoComparator() {
        }

        public int compare(PlayerInfo playerInfo, PlayerInfo playerInfo2) {
            PlayerTeam playerTeam = playerInfo.getTeam();
            PlayerTeam playerTeam2 = playerInfo2.getTeam();
            return ComparisonChain.start().compareTrueFirst(playerInfo.getGameMode() != GameType.SPECTATOR, playerInfo2.getGameMode() != GameType.SPECTATOR).compare((Comparable)(playerTeam != null ? playerTeam.getName() : ""), (Comparable)(playerTeam2 != null ? playerTeam2.getName() : "")).compare(playerInfo.getProfile().getName(), playerInfo2.getProfile().getName(), String::compareToIgnoreCase).result();
        }
    }
}

