package net.minecraft.client.gui.components;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.systems.RenderSystem;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Optionull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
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
public class PlayerTabOverlay {
    private static final ResourceLocation PING_UNKNOWN_SPRITE = new ResourceLocation("icon/ping_unknown");
    private static final ResourceLocation PING_1_SPRITE = new ResourceLocation("icon/ping_1");
    private static final ResourceLocation PING_2_SPRITE = new ResourceLocation("icon/ping_2");
    private static final ResourceLocation PING_3_SPRITE = new ResourceLocation("icon/ping_3");
    private static final ResourceLocation PING_4_SPRITE = new ResourceLocation("icon/ping_4");
    private static final ResourceLocation PING_5_SPRITE = new ResourceLocation("icon/ping_5");
    private static final ResourceLocation HEART_CONTAINER_BLINKING_SPRITE = new ResourceLocation("hud/heart/container_blinking");
    private static final ResourceLocation HEART_CONTAINER_SPRITE = new ResourceLocation("hud/heart/container");
    private static final ResourceLocation HEART_FULL_BLINKING_SPRITE = new ResourceLocation("hud/heart/full_blinking");
    private static final ResourceLocation HEART_HALF_BLINKING_SPRITE = new ResourceLocation("hud/heart/half_blinking");
    private static final ResourceLocation HEART_ABSORBING_FULL_BLINKING_SPRITE = new ResourceLocation("hud/heart/absorbing_full_blinking");
    private static final ResourceLocation HEART_FULL_SPRITE = new ResourceLocation("hud/heart/full");
    private static final ResourceLocation HEART_ABSORBING_HALF_BLINKING_SPRITE = new ResourceLocation("hud/heart/absorbing_half_blinking");
    private static final ResourceLocation HEART_HALF_SPRITE = new ResourceLocation("hud/heart/half");
    private static final Comparator<PlayerInfo> PLAYER_COMPARATOR = Comparator.comparingInt((playerInfo) -> {
        return playerInfo.getGameMode() == GameType.SPECTATOR ? 1 : 0;
    }).thenComparing((playerInfo) -> {
        return (String)Optionull.mapOrDefault(playerInfo.getTeam(), PlayerTeam::getName, "");
    }).thenComparing((playerInfo) -> {
        return playerInfo.getProfile().getName();
    }, String::compareToIgnoreCase);
    public static final int MAX_ROWS_PER_COL = 20;
    private final Minecraft minecraft;
    private final Gui gui;
    @Nullable
    private Component footer;
    @Nullable
    private Component header;
    private boolean visible;
    private final Map<UUID, HealthState> healthStates = new Object2ObjectOpenHashMap();

    public PlayerTabOverlay(Minecraft minecraft, Gui gui) {
        this.minecraft = minecraft;
        this.gui = gui;
    }

    public Component getNameForDisplay(PlayerInfo playerInfo) {
        return playerInfo.getTabListDisplayName() != null ? this.decorateName(playerInfo, playerInfo.getTabListDisplayName().copy()) : this.decorateName(playerInfo, PlayerTeam.formatNameForTeam(playerInfo.getTeam(), Component.literal(playerInfo.getProfile().getName())));
    }

    private Component decorateName(PlayerInfo playerInfo, MutableComponent mutableComponent) {
        return playerInfo.getGameMode() == GameType.SPECTATOR ? mutableComponent.withStyle(ChatFormatting.ITALIC) : mutableComponent;
    }

    public void setVisible(boolean bl) {
        if (this.visible != bl) {
            this.healthStates.clear();
            this.visible = bl;
            if (bl) {
                Component component = ComponentUtils.formatList(this.getPlayerInfos(), (Component)Component.literal(", "), this::getNameForDisplay);
                this.minecraft.getNarrator().sayNow((Component)Component.translatable("multiplayer.player.list.narration", component));
            }
        }

    }

    private List<PlayerInfo> getPlayerInfos() {
        return this.minecraft.player.connection.getListedOnlinePlayers().stream().sorted(PLAYER_COMPARATOR).limit(80L).toList();
    }

    public void render(GuiGraphics guiGraphics, int i, Scoreboard scoreboard, @Nullable Objective objective) {
        List<PlayerInfo> list = this.getPlayerInfos();
        int j = 0;
        int k = 0;
        Iterator var8 = list.iterator();

        int o;
        while(var8.hasNext()) {
            PlayerInfo playerInfo = (PlayerInfo)var8.next();
            o = this.minecraft.font.width((FormattedText)this.getNameForDisplay(playerInfo));
            j = Math.max(j, o);
            if (objective != null && objective.getRenderType() != ObjectiveCriteria.RenderType.HEARTS) {
                Font var10000 = this.minecraft.font;
                Score var10001 = scoreboard.getOrCreatePlayerScore(playerInfo.getProfile().getName(), objective);
                o = var10000.width(" " + var10001.getScore());
                k = Math.max(k, o);
            }
        }

        if (!this.healthStates.isEmpty()) {
            Set<UUID> set = (Set)list.stream().map((playerInfox) -> {
                return playerInfox.getProfile().getId();
            }).collect(Collectors.toSet());
            this.healthStates.keySet().removeIf((uUID) -> {
                return !set.contains(uUID);
            });
        }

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
            for(Iterator var18 = list2.iterator(); var18.hasNext(); v = Math.max(v, this.minecraft.font.width(formattedCharSequence))) {
                formattedCharSequence = (FormattedCharSequence)var18.next();
            }
        }

        List<FormattedCharSequence> list3 = null;
        FormattedCharSequence formattedCharSequence3;
        Iterator var35;
        if (this.footer != null) {
            list3 = this.minecraft.font.split(this.footer, i - 50);

            for(var35 = list3.iterator(); var35.hasNext(); v = Math.max(v, this.minecraft.font.width(formattedCharSequence3))) {
                formattedCharSequence3 = (FormattedCharSequence)var35.next();
            }
        }

        int var10002;
        int var10003;
        int var10005;
        int z;
        int var33;
        if (list2 != null) {
            var33 = i / 2 - v / 2 - 1;
            var10002 = u - 1;
            var10003 = i / 2 + v / 2 + 1;
            var10005 = list2.size();
            Objects.requireNonNull(this.minecraft.font);
            guiGraphics.fill(var33, var10002, var10003, u + var10005 * 9, Integer.MIN_VALUE);

            for(var35 = list2.iterator(); var35.hasNext(); u += 9) {
                formattedCharSequence3 = (FormattedCharSequence)var35.next();
                z = this.minecraft.font.width(formattedCharSequence3);
                guiGraphics.drawString(this.minecraft.font, (FormattedCharSequence)formattedCharSequence3, i / 2 - z / 2, u, -1);
                Objects.requireNonNull(this.minecraft.font);
            }

            ++u;
        }

        guiGraphics.fill(i / 2 - v / 2 - 1, u - 1, i / 2 + v / 2 + 1, u + n * 9, Integer.MIN_VALUE);
        int x = this.minecraft.options.getBackgroundColor(553648127);

        int fb;
        for(int y = 0; y < m; ++y) {
            z = y / n;
            fb = y % n;
            int bb = t + z * s + z * 5;
            int cb = u + fb * 9;
            guiGraphics.fill(bb, cb, bb + s, cb + 8, x);
            RenderSystem.enableBlend();
            if (y < list.size()) {
                PlayerInfo playerInfo2 = (PlayerInfo)list.get(y);
                GameProfile gameProfile = playerInfo2.getProfile();
                if (bl) {
                    Player player = this.minecraft.level.getPlayerByUUID(gameProfile.getId());
                    boolean bl2 = player != null && LivingEntityRenderer.isEntityUpsideDown(player);
                    boolean bl3 = player != null && player.isModelPartShown(PlayerModelPart.HAT);
                    PlayerFaceRenderer.draw(guiGraphics, playerInfo2.getSkin().texture(), bb, cb, 8, bl3, bl2);
                    bb += 9;
                }

                guiGraphics.drawString(this.minecraft.font, this.getNameForDisplay(playerInfo2), bb, cb, playerInfo2.getGameMode() == GameType.SPECTATOR ? -1862270977 : -1);
                if (objective != null && playerInfo2.getGameMode() != GameType.SPECTATOR) {
                    int db = bb + j + 1;
                    int eb = db + r;
                    if (eb - db > 5) {
                        this.renderTablistScore(objective, cb, gameProfile.getName(), db, eb, gameProfile.getId(), guiGraphics);
                    }
                }

                this.renderPingIcon(guiGraphics, s, bb - (bl ? 9 : 0), cb, playerInfo2);
            }
        }

        if (list3 != null) {
            u += n * 9 + 1;
            var33 = i / 2 - v / 2 - 1;
            var10002 = u - 1;
            var10003 = i / 2 + v / 2 + 1;
            var10005 = list3.size();
            Objects.requireNonNull(this.minecraft.font);
            guiGraphics.fill(var33, var10002, var10003, u + var10005 * 9, Integer.MIN_VALUE);

            for(Iterator var38 = list3.iterator(); var38.hasNext(); u += 9) {
                FormattedCharSequence formattedCharSequence4 = (FormattedCharSequence)var38.next();
                fb = this.minecraft.font.width(formattedCharSequence4);
                guiGraphics.drawString(this.minecraft.font, (FormattedCharSequence)formattedCharSequence4, i / 2 - fb / 2, u, -1);
                Objects.requireNonNull(this.minecraft.font);
            }
        }

    }

    protected void renderPingIcon(GuiGraphics guiGraphics, int i, int j, int k, PlayerInfo playerInfo) {
        ResourceLocation resourceLocation6;
        if (playerInfo.getLatency() < 0) {
            resourceLocation6 = PING_UNKNOWN_SPRITE;
        } else if (playerInfo.getLatency() < 150) {
            resourceLocation6 = PING_5_SPRITE;
        } else if (playerInfo.getLatency() < 300) {
            resourceLocation6 = PING_4_SPRITE;
        } else if (playerInfo.getLatency() < 600) {
            resourceLocation6 = PING_3_SPRITE;
        } else if (playerInfo.getLatency() < 1000) {
            resourceLocation6 = PING_2_SPRITE;
        } else {
            resourceLocation6 = PING_1_SPRITE;
        }

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, 0.0F, 100.0F);
        guiGraphics.blitSprite(resourceLocation6, j + i - 11, k, 10, 8);
        guiGraphics.pose().popPose();
    }

    private void renderTablistScore(Objective objective, int i, String string, int j, int k, UUID uUID, GuiGraphics guiGraphics) {
        int l = objective.getScoreboard().getOrCreatePlayerScore(string, objective).getScore();
        if (objective.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
            this.renderTablistHearts(i, j, k, uUID, guiGraphics, l);
        } else {
            String string2 = ChatFormatting.YELLOW + l;
            guiGraphics.drawString(this.minecraft.font, string2, k - this.minecraft.font.width(string2), i, 16777215);
        }
    }

    private void renderTablistHearts(int i, int j, int k, UUID uUID, GuiGraphics guiGraphics, int l) {
        HealthState healthState = (HealthState)this.healthStates.computeIfAbsent(uUID, (uUIDx) -> {
            return new HealthState(l);
        });
        healthState.update(l, (long)this.gui.getGuiTicks());
        int m = Mth.positiveCeilDiv(Math.max(l, healthState.displayedValue()), 2);
        int n = Math.max(l, Math.max(healthState.displayedValue(), 20)) / 2;
        boolean bl = healthState.isBlinking((long)this.gui.getGuiTicks());
        if (m > 0) {
            int o = Mth.floor(Math.min((float)(k - j - 4) / (float)n, 9.0F));
            int r;
            if (o <= 3) {
                float f = Mth.clamp((float)l / 20.0F, 0.0F, 1.0F);
                r = (int)((1.0F - f) * 255.0F) << 16 | (int)(f * 255.0F) << 8;
                float g = (float)l / 2.0F;
                Component component = Component.translatable("multiplayer.player.list.hp", g);
                MutableComponent component3;
                if (k - this.minecraft.font.width((FormattedText)component) >= j) {
                    component3 = component;
                } else {
                    component3 = Component.literal("" + g);
                }

                guiGraphics.drawString(this.minecraft.font, (Component)component3, (k + j - this.minecraft.font.width((FormattedText)component3)) / 2, i, r);
            } else {
                ResourceLocation resourceLocation = bl ? HEART_CONTAINER_BLINKING_SPRITE : HEART_CONTAINER_SPRITE;

                for(r = m; r < n; ++r) {
                    guiGraphics.blitSprite(resourceLocation, j + r * o, i, 9, 9);
                }

                for(r = 0; r < m; ++r) {
                    guiGraphics.blitSprite(resourceLocation, j + r * o, i, 9, 9);
                    if (bl) {
                        if (r * 2 + 1 < healthState.displayedValue()) {
                            guiGraphics.blitSprite(HEART_FULL_BLINKING_SPRITE, j + r * o, i, 9, 9);
                        }

                        if (r * 2 + 1 == healthState.displayedValue()) {
                            guiGraphics.blitSprite(HEART_HALF_BLINKING_SPRITE, j + r * o, i, 9, 9);
                        }
                    }

                    if (r * 2 + 1 < l) {
                        guiGraphics.blitSprite(r >= 10 ? HEART_ABSORBING_FULL_BLINKING_SPRITE : HEART_FULL_SPRITE, j + r * o, i, 9, 9);
                    }

                    if (r * 2 + 1 == l) {
                        guiGraphics.blitSprite(r >= 10 ? HEART_ABSORBING_HALF_BLINKING_SPRITE : HEART_HALF_SPRITE, j + r * o, i, 9, 9);
                    }
                }

            }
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
    static class HealthState {
        private static final long DISPLAY_UPDATE_DELAY = 20L;
        private static final long DECREASE_BLINK_DURATION = 20L;
        private static final long INCREASE_BLINK_DURATION = 10L;
        private int lastValue;
        private int displayedValue;
        private long lastUpdateTick;
        private long blinkUntilTick;

        public HealthState(int i) {
            this.displayedValue = i;
            this.lastValue = i;
        }

        public void update(int i, long l) {
            if (i != this.lastValue) {
                long m = i < this.lastValue ? 20L : 10L;
                this.blinkUntilTick = l + m;
                this.lastValue = i;
                this.lastUpdateTick = l;
            }

            if (l - this.lastUpdateTick > 20L) {
                this.displayedValue = i;
            }

        }

        public int displayedValue() {
            return this.displayedValue;
        }

        public boolean isBlinking(long l) {
            return this.blinkUntilTick > l && (this.blinkUntilTick - l) % 6L >= 3L;
        }
    }
}

