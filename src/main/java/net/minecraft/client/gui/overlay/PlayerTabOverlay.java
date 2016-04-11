package net.minecraft.client.gui.overlay;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Ordering;
import com.mojang.authlib.GameProfile;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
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
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldSettings;

@Environment(EnvType.CLIENT)
public class PlayerTabOverlay extends GuiElement {
    private static final Ordering<PlayerInfo> PLAYER_ORDERING = Ordering.from(new PlayerTabOverlay.PlayerInfoComparator());
    private final Minecraft minecraft;
    private final GameGui gui;
    private Text footer;
    private Text header;
    private long visibility;
    private boolean visible;

    public PlayerTabOverlay(Minecraft minecraft, GameGui gameGui) {
        this.minecraft = minecraft;
        this.gui = gameGui;
    }

    public String getDisplayName(PlayerInfo playerInfo) {
        return playerInfo.getDisplayName() != null
            ? playerInfo.getDisplayName().getFormattedString()
            : Team.getMemberDisplayName(playerInfo.getTeam(), playerInfo.getProfile().getName());
    }

    public void setVisible(boolean bl) {
        if (bl && !this.visible) {
            this.visibility = Minecraft.getTime();
        }

        this.visible = bl;
    }

    public void render(int i, Scoreboard scoreboard, @Nullable ScoreboardObjective scoreboardObjective) {
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.minecraft.player.networkHandler;
        List<PlayerInfo> list = PLAYER_ORDERING.sortedCopy(clientPlayNetworkHandler.getOnlinePlayers());
        int j = 0;
        int k = 0;

        for (PlayerInfo playerInfo : list) {
            int l = this.minecraft.textRenderer.getWidth(this.getDisplayName(playerInfo));
            j = Math.max(j, l);
            if (scoreboardObjective != null && scoreboardObjective.getRenderType() != ScoreboardCriterion.RenderType.HEARTS) {
                l = this.minecraft.textRenderer.getWidth(" " + scoreboard.getScore(playerInfo.getProfile().getName(), scoreboardObjective).get());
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

        boolean bl = this.minecraft.isIntegratedServerRunning() || this.minecraft.getNetworkHandler().getConnection().isEncrypted();
        int p;
        if (scoreboardObjective != null) {
            if (scoreboardObjective.getRenderType() == ScoreboardCriterion.RenderType.HEARTS) {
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
        List<String> list2 = null;
        List<String> list3 = null;
        if (this.header != null) {
            list2 = this.minecraft.textRenderer.split(this.header.getFormattedString(), i - 50);

            for (String string : list2) {
                v = Math.max(v, this.minecraft.textRenderer.getWidth(string));
            }
        }

        if (this.footer != null) {
            list3 = this.minecraft.textRenderer.split(this.footer.getFormattedString(), i - 50);

            for (String string2 : list3) {
                v = Math.max(v, this.minecraft.textRenderer.getWidth(string2));
            }
        }

        if (list2 != null) {
            fill(i / 2 - v / 2 - 1, u - 1, i / 2 + v / 2 + 1, u + list2.size() * this.minecraft.textRenderer.fontHeight, Integer.MIN_VALUE);

            for (String string3 : list2) {
                int w = this.minecraft.textRenderer.getWidth(string3);
                this.minecraft.textRenderer.drawWithShadow(string3, i / 2 - w / 2, u, -1);
                u += this.minecraft.textRenderer.fontHeight;
            }

            u++;
        }

        fill(i / 2 - v / 2 - 1, u - 1, i / 2 + v / 2 + 1, u + n * 9, Integer.MIN_VALUE);

        for (int x = 0; x < m; x++) {
            int y = x / n;
            int z = x % n;
            int ab = t + y * s + y * 5;
            int bb = u + z * 9;
            fill(ab, bb, ab + s, bb + 8, 553648127);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.enableAlphaTest();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            if (x < list.size()) {
                PlayerInfo playerInfo2 = list.get(x);
                String string4 = this.getDisplayName(playerInfo2);
                GameProfile gameProfile = playerInfo2.getProfile();
                if (bl) {
                    PlayerEntity playerEntity = this.minecraft.world.getPlayer(gameProfile.getId());
                    boolean bl2 = playerEntity != null
                        && playerEntity.isModelPartVisible(PlayerModelPart.CAPE)
                        && (gameProfile.getName().equals("Dinnerbone") || gameProfile.getName().equals("Grumm"));
                    this.minecraft.getTextureManager().bind(playerInfo2.getSkinTexture());
                    int cb = 8 + (bl2 ? 8 : 0);
                    int db = 8 * (bl2 ? -1 : 1);
                    GuiElement.drawTexture(ab, bb, 8.0F, cb, 8, db, 8, 8, 64.0F, 64.0F);
                    if (playerEntity != null && playerEntity.isModelPartVisible(PlayerModelPart.HAT)) {
                        int eb = 8 + (bl2 ? 8 : 0);
                        int fb = 8 * (bl2 ? -1 : 1);
                        GuiElement.drawTexture(ab, bb, 40.0F, eb, 8, fb, 8, 8, 64.0F, 64.0F);
                    }

                    ab += 9;
                }

                if (playerInfo2.getGameMode() == WorldSettings.GameMode.SPECTATOR) {
                    string4 = Formatting.ITALIC + string4;
                    this.minecraft.textRenderer.drawWithShadow(string4, ab, bb, -1862270977);
                } else {
                    this.minecraft.textRenderer.drawWithShadow(string4, ab, bb, -1);
                }

                if (scoreboardObjective != null && playerInfo2.getGameMode() != WorldSettings.GameMode.SPECTATOR) {
                    int gb = ab + j + 1;
                    int hb = gb + p;
                    if (hb - gb > 5) {
                        this.renderDisplayScore(scoreboardObjective, bb, gameProfile.getName(), gb, hb, playerInfo2);
                    }
                }

                this.renderPing(s, ab - (bl ? 9 : 0), bb, playerInfo2);
            }
        }

        if (list3 != null) {
            u += n * 9 + 1;
            fill(i / 2 - v / 2 - 1, u - 1, i / 2 + v / 2 + 1, u + list3.size() * this.minecraft.textRenderer.fontHeight, Integer.MIN_VALUE);

            for (String string5 : list3) {
                int ib = this.minecraft.textRenderer.getWidth(string5);
                this.minecraft.textRenderer.drawWithShadow(string5, i / 2 - ib / 2, u, -1);
                u += this.minecraft.textRenderer.fontHeight;
            }
        }
    }

    protected void renderPing(int i, int j, int k, PlayerInfo playerInfo) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(ICONS_LOCATION);
        int l = 0;
        int m = 0;
        byte var7;
        if (playerInfo.getPing() < 0) {
            var7 = 5;
        } else if (playerInfo.getPing() < 150) {
            var7 = 0;
        } else if (playerInfo.getPing() < 300) {
            var7 = 1;
        } else if (playerInfo.getPing() < 600) {
            var7 = 2;
        } else if (playerInfo.getPing() < 1000) {
            var7 = 3;
        } else {
            var7 = 4;
        }

        this.drawOffset += 100.0F;
        this.drawTexture(j + i - 11, k, 0 + l * 10, 176 + var7 * 8, 10, 8);
        this.drawOffset -= 100.0F;
    }

    private void renderDisplayScore(ScoreboardObjective scoreboardObjective, int i, String string, int j, int k, PlayerInfo playerInfo) {
        int l = scoreboardObjective.getScoreboard().getScore(string, scoreboardObjective).get();
        if (scoreboardObjective.getRenderType() == ScoreboardCriterion.RenderType.HEARTS) {
            this.minecraft.getTextureManager().bind(ICONS_LOCATION);
            if (this.visibility == playerInfo.getRenderVisibility()) {
                if (l < playerInfo.getLastHealth()) {
                    playerInfo.setLastHealthUpdateTime(Minecraft.getTime());
                    playerInfo.setLastHealthAnimationTime(this.gui.getTicks() + 20);
                } else if (l > playerInfo.getLastHealth()) {
                    playerInfo.setLastHealthUpdateTime(Minecraft.getTime());
                    playerInfo.setLastHealthAnimationTime(this.gui.getTicks() + 10);
                }
            }

            if (Minecraft.getTime() - playerInfo.getLastHealthUpdateTime() > 1000L || this.visibility != playerInfo.getRenderVisibility()) {
                playerInfo.setLastHealth(l);
                playerInfo.setHealth(l);
                playerInfo.setLastHealthUpdateTime(Minecraft.getTime());
            }

            playerInfo.setRenderVisibility(this.visibility);
            playerInfo.setLastHealth(l);
            int m = MathHelper.ceil(Math.max(l, playerInfo.getHealth()) / 2.0F);
            int n = Math.max(MathHelper.ceil(l / 2), Math.max(MathHelper.ceil(playerInfo.getHealth() / 2), 10));
            boolean bl = playerInfo.getLastHealthAnimationTime() > this.gui.getTicks()
                && (playerInfo.getLastHealthAnimationTime() - this.gui.getTicks()) / 3L % 2L == 1L;
            if (m > 0) {
                float f = Math.min((float)(k - j - 4) / n, 9.0F);
                if (f > 3.0F) {
                    for (int o = m; o < n; o++) {
                        this.drawTexture(j + o * f, i, bl ? 25 : 16, 0, 9, 9);
                    }

                    for (int p = 0; p < m; p++) {
                        this.drawTexture(j + p * f, i, bl ? 25 : 16, 0, 9, 9);
                        if (bl) {
                            if (p * 2 + 1 < playerInfo.getHealth()) {
                                this.drawTexture(j + p * f, i, 70, 0, 9, 9);
                            }

                            if (p * 2 + 1 == playerInfo.getHealth()) {
                                this.drawTexture(j + p * f, i, 79, 0, 9, 9);
                            }
                        }

                        if (p * 2 + 1 < l) {
                            this.drawTexture(j + p * f, i, p >= 10 ? 160 : 52, 0, 9, 9);
                        }

                        if (p * 2 + 1 == l) {
                            this.drawTexture(j + p * f, i, p >= 10 ? 169 : 61, 0, 9, 9);
                        }
                    }
                } else {
                    float g = MathHelper.clamp(l / 20.0F, 0.0F, 1.0F);
                    int q = (int)((1.0F - g) * 255.0F) << 16 | (int)(g * 255.0F) << 8;
                    String string2 = "" + l / 2.0F;
                    if (k - this.minecraft.textRenderer.getWidth(string2 + "hp") >= j) {
                        string2 = string2 + "hp";
                    }

                    this.minecraft.textRenderer.drawWithShadow(string2, (k + j) / 2 - this.minecraft.textRenderer.getWidth(string2) / 2, i, q);
                }
            }
        } else {
            String string3 = Formatting.YELLOW + "" + l;
            this.minecraft.textRenderer.drawWithShadow(string3, k - this.minecraft.textRenderer.getWidth(string3), i, 16777215);
        }
    }

    public void setFooter(@Nullable Text text) {
        this.footer = text;
    }

    public void setHeader(@Nullable Text text) {
        this.header = text;
    }

    public void reset() {
        this.header = null;
        this.footer = null;
    }

    @Environment(EnvType.CLIENT)
    static class PlayerInfoComparator implements Comparator<PlayerInfo> {
        private PlayerInfoComparator() {
        }

        public int compare(PlayerInfo playerInfo, PlayerInfo playerInfo2) {
            Team team = playerInfo.getTeam();
            Team team2 = playerInfo2.getTeam();
            return ComparisonChain.start()
                .compareTrueFirst(playerInfo.getGameMode() != WorldSettings.GameMode.SPECTATOR, playerInfo2.getGameMode() != WorldSettings.GameMode.SPECTATOR)
                .compare(team != null ? team.getName() : "", team2 != null ? team2.getName() : "")
                .compare(playerInfo.getProfile().getName(), playerInfo2.getProfile().getName())
                .result();
        }
    }
}

