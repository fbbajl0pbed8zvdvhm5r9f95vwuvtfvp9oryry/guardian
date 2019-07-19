package net.minecraft.client.gui.hud;

import com.google.common.collect.ComparisonChain;
import com.google.common.collect.Ordering;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.entity.PlayerModelPart;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class PlayerListHud extends DrawableHelper {
    private static final Ordering<PlayerListEntry> ENTRY_ORDERING = Ordering.from(new PlayerListHud.EntryOrderComparator());
    private final MinecraftClient client;
    private final InGameHud inGameHud;
    private Text footer;
    private Text header;
    private long showTime;
    private boolean visible;

    public PlayerListHud(MinecraftClient client, InGameHud inGameHud) {
        this.client = client;
        this.inGameHud = inGameHud;
    }

    public Text getPlayerName(PlayerListEntry playerEntry) {
        return playerEntry.getDisplayName() != null
            ? playerEntry.getDisplayName()
            : Team.modifyText(playerEntry.getScoreboardTeam(), new LiteralText(playerEntry.getProfile().getName()));
    }

    public void tick(boolean visible) {
        if (visible && !this.visible) {
            this.showTime = Util.getMeasuringTimeMs();
        }

        this.visible = visible;
    }

    public void render(int width, Scoreboard scoreboard, @Nullable ScoreboardObjective playerListScoreboardObjective) {
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.client.player.networkHandler;
        List<PlayerListEntry> list = ENTRY_ORDERING.sortedCopy(clientPlayNetworkHandler.getPlayerList());
        int i = 0;
        int j = 0;

        for (PlayerListEntry playerListEntry : list) {
            int k = this.client.textRenderer.getStringWidth(this.getPlayerName(playerListEntry).asFormattedString());
            i = Math.max(i, k);
            if (playerListScoreboardObjective != null && playerListScoreboardObjective.getRenderType() != ScoreboardCriterion.RenderType.HEARTS) {
                k = this.client
                    .textRenderer
                    .getStringWidth(" " + scoreboard.getPlayerScore(playerListEntry.getProfile().getName(), playerListScoreboardObjective).getScore());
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

        boolean bl = this.client.isInSingleplayer() || this.client.getNetworkHandler().getConnection().isEncrypted();
        int o;
        if (playerListScoreboardObjective != null) {
            if (playerListScoreboardObjective.getRenderType() == ScoreboardCriterion.RenderType.HEARTS) {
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
        List<String> list2 = null;
        if (this.header != null) {
            list2 = this.client.textRenderer.wrapStringToWidthAsList(this.header.asFormattedString(), width - 50);

            for (String string : list2) {
                u = Math.max(u, this.client.textRenderer.getStringWidth(string));
            }
        }

        List<String> list3 = null;
        if (this.footer != null) {
            list3 = this.client.textRenderer.wrapStringToWidthAsList(this.footer.asFormattedString(), width - 50);

            for (String string2 : list3) {
                u = Math.max(u, this.client.textRenderer.getStringWidth(string2));
            }
        }

        if (list2 != null) {
            fill(width / 2 - u / 2 - 1, t - 1, width / 2 + u / 2 + 1, t + list2.size() * 9, Integer.MIN_VALUE);

            for (String string3 : list2) {
                int v = this.client.textRenderer.getStringWidth(string3);
                this.client.textRenderer.drawWithShadow(string3, width / 2 - v / 2, t, -1);
                t += 9;
            }

            t++;
        }

        fill(width / 2 - u / 2 - 1, t - 1, width / 2 + u / 2 + 1, t + m * 9, Integer.MIN_VALUE);
        int w = this.client.options.getTextBackgroundColor(553648127);

        for (int x = 0; x < l; x++) {
            int y = x / m;
            int z = x % m;
            int ab = s + y * r + y * 5;
            int bb = t + z * 9;
            fill(ab, bb, ab + r, bb + 8, w);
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
                PlayerListEntry playerListEntry2 = list.get(x);
                GameProfile gameProfile = playerListEntry2.getProfile();
                if (bl) {
                    PlayerEntity playerEntity = this.client.world.getPlayerByUuid(gameProfile.getId());
                    boolean bl2 = playerEntity != null
                        && playerEntity.isPartVisible(PlayerModelPart.CAPE)
                        && ("Dinnerbone".equals(gameProfile.getName()) || "Grumm".equals(gameProfile.getName()));
                    this.client.getTextureManager().bindTexture(playerListEntry2.getSkinTexture());
                    int cb = 8 + (bl2 ? 8 : 0);
                    int db = 8 * (bl2 ? -1 : 1);
                    DrawableHelper.blit(ab, bb, 8, 8, 8.0F, cb, 8, db, 64, 64);
                    if (playerEntity != null && playerEntity.isPartVisible(PlayerModelPart.HAT)) {
                        int eb = 8 + (bl2 ? 8 : 0);
                        int fb = 8 * (bl2 ? -1 : 1);
                        DrawableHelper.blit(ab, bb, 8, 8, 40.0F, eb, 8, fb, 64, 64);
                    }

                    ab += 9;
                }

                String string4 = this.getPlayerName(playerListEntry2).asFormattedString();
                if (playerListEntry2.getGameMode() == GameMode.SPECTATOR) {
                    this.client.textRenderer.drawWithShadow(Formatting.ITALIC + string4, ab, bb, -1862270977);
                } else {
                    this.client.textRenderer.drawWithShadow(string4, ab, bb, -1);
                }

                if (playerListScoreboardObjective != null && playerListEntry2.getGameMode() != GameMode.SPECTATOR) {
                    int gb = ab + i + 1;
                    int hb = gb + o;
                    if (hb - gb > 5) {
                        this.renderScoreboardObjective(playerListScoreboardObjective, bb, gameProfile.getName(), gb, hb, playerListEntry2);
                    }
                }

                this.renderLatencyIcon(r, ab - (bl ? 9 : 0), bb, playerListEntry2);
            }
        }

        if (list3 != null) {
            t += m * 9 + 1;
            fill(width / 2 - u / 2 - 1, t - 1, width / 2 + u / 2 + 1, t + list3.size() * 9, Integer.MIN_VALUE);

            for (String string5 : list3) {
                int ib = this.client.textRenderer.getStringWidth(string5);
                this.client.textRenderer.drawWithShadow(string5, width / 2 - ib / 2, t, -1);
                t += 9;
            }
        }
    }

    protected void renderLatencyIcon(int i, int j, int y, PlayerListEntry playerEntry) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(GUI_ICONS_LOCATION);
        int k = 0;
        int l;
        if (playerEntry.getLatency() < 0) {
            l = 5;
        } else if (playerEntry.getLatency() < 150) {
            l = 0;
        } else if (playerEntry.getLatency() < 300) {
            l = 1;
        } else if (playerEntry.getLatency() < 600) {
            l = 2;
        } else if (playerEntry.getLatency() < 1000) {
            l = 3;
        } else {
            l = 4;
        }

        this.blitOffset += 100;
        this.blit(j + i - 11, y, 0, 176 + l * 8, 10, 8);
        this.blitOffset -= 100;
    }

    private void renderScoreboardObjective(ScoreboardObjective scoreboardObjective, int i, String string, int j, int k, PlayerListEntry playerListEntry) {
        int l = scoreboardObjective.getScoreboard().getPlayerScore(string, scoreboardObjective).getScore();
        if (scoreboardObjective.getRenderType() == ScoreboardCriterion.RenderType.HEARTS) {
            this.client.getTextureManager().bindTexture(GUI_ICONS_LOCATION);
            long m = Util.getMeasuringTimeMs();
            if (this.showTime == playerListEntry.method_2976()) {
                if (l < playerListEntry.method_2973()) {
                    playerListEntry.method_2978(m);
                    playerListEntry.method_2975(this.inGameHud.getTicks() + 20);
                } else if (l > playerListEntry.method_2973()) {
                    playerListEntry.method_2978(m);
                    playerListEntry.method_2975(this.inGameHud.getTicks() + 10);
                }
            }

            if (m - playerListEntry.method_2974() > 1000L || this.showTime != playerListEntry.method_2976()) {
                playerListEntry.method_2972(l);
                playerListEntry.method_2965(l);
                playerListEntry.method_2978(m);
            }

            playerListEntry.method_2964(this.showTime);
            playerListEntry.method_2972(l);
            int n = MathHelper.ceil(Math.max(l, playerListEntry.method_2960()) / 2.0F);
            int o = Math.max(MathHelper.ceil(l / 2), Math.max(MathHelper.ceil(playerListEntry.method_2960() / 2), 10));
            boolean bl = playerListEntry.method_2961() > this.inGameHud.getTicks()
                && (playerListEntry.method_2961() - this.inGameHud.getTicks()) / 3L % 2L == 1L;
            if (n > 0) {
                int p = MathHelper.floor(Math.min((float)(k - j - 4) / o, 9.0F));
                if (p > 3) {
                    for (int q = n; q < o; q++) {
                        this.blit(j + q * p, i, bl ? 25 : 16, 0, 9, 9);
                    }

                    for (int r = 0; r < n; r++) {
                        this.blit(j + r * p, i, bl ? 25 : 16, 0, 9, 9);
                        if (bl) {
                            if (r * 2 + 1 < playerListEntry.method_2960()) {
                                this.blit(j + r * p, i, 70, 0, 9, 9);
                            }

                            if (r * 2 + 1 == playerListEntry.method_2960()) {
                                this.blit(j + r * p, i, 79, 0, 9, 9);
                            }
                        }

                        if (r * 2 + 1 < l) {
                            this.blit(j + r * p, i, r >= 10 ? 160 : 52, 0, 9, 9);
                        }

                        if (r * 2 + 1 == l) {
                            this.blit(j + r * p, i, r >= 10 ? 169 : 61, 0, 9, 9);
                        }
                    }
                } else {
                    float f = MathHelper.clamp(l / 20.0F, 0.0F, 1.0F);
                    int s = (int)((1.0F - f) * 255.0F) << 16 | (int)(f * 255.0F) << 8;
                    String string2 = "" + l / 2.0F;
                    if (k - this.client.textRenderer.getStringWidth(string2 + "hp") >= j) {
                        string2 = string2 + "hp";
                    }

                    this.client.textRenderer.drawWithShadow(string2, (k + j) / 2 - this.client.textRenderer.getStringWidth(string2) / 2, i, s);
                }
            }
        } else {
            String string3 = Formatting.YELLOW + "" + l;
            this.client.textRenderer.drawWithShadow(string3, k - this.client.textRenderer.getStringWidth(string3), i, 16777215);
        }
    }

    public void setFooter(@Nullable Text footer) {
        this.footer = footer;
    }

    public void setHeader(@Nullable Text header) {
        this.header = header;
    }

    public void clear() {
        this.header = null;
        this.footer = null;
    }

    @Environment(EnvType.CLIENT)
    static class EntryOrderComparator implements Comparator<PlayerListEntry> {
        private EntryOrderComparator() {
        }

        public int compare(PlayerListEntry playerListEntry, PlayerListEntry playerListEntry2) {
            Team team = playerListEntry.getScoreboardTeam();
            Team team2 = playerListEntry2.getScoreboardTeam();
            return ComparisonChain.start()
                .compareTrueFirst(playerListEntry.getGameMode() != GameMode.SPECTATOR, playerListEntry2.getGameMode() != GameMode.SPECTATOR)
                .compare(team != null ? team.getName() : "", team2 != null ? team2.getName() : "")
                .compare(playerListEntry.getProfile().getName(), playerListEntry2.getProfile().getName(), String::compareToIgnoreCase)
                .result();
        }
    }
}

