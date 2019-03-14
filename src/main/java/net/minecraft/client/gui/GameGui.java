package net.minecraft.client.gui;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Ordering;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.client.gui.chat.ChatListener;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.chat.OverlayChatListener;
import net.minecraft.client.gui.chat.StandardChatListener;
import net.minecraft.client.gui.overlay.BossEventOverlay;
import net.minecraft.client.gui.overlay.DebugOverlay;
import net.minecraft.client.gui.overlay.PlayerTabOverlay;
import net.minecraft.client.gui.overlay.SubtitleOverlay;
import net.minecraft.client.gui.screen.inventory.menu.InventoryMenuScreen;
import net.minecraft.client.gui.spectator.SpectatorGui;
import net.minecraft.client.options.AttackIndicatorMode;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.player.HungerManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.tag.FluidTags;
import net.minecraft.text.Formatting;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MessageType;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_9771115;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.GameMode;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.border.WorldBorder;

@Environment(EnvType.CLIENT)
public class GameGui extends GuiElement {
    private static final Identifier VIGNETTE_LOCATION = new Identifier("textures/misc/vignette.png");
    private static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    private static final Identifier PUMPKIN_BLUR_LOCATION = new Identifier("textures/misc/pumpkinblur.png");
    private final Random random = new Random();
    private final Minecraft minecraft;
    private final ItemRenderer itemRenderer;
    private final ChatGui chat;
    private int ticks;
    private String overlayMessage = "";
    private int overlayMessageCooldown;
    private boolean overlayMessageTinted;
    public float vignetteBrightness = 1.0F;
    private int mainHandMessageTimer;
    private ItemStack itemInMainHand = ItemStack.EMPTY;
    private final DebugOverlay debugOverlay;
    private final SubtitleOverlay subtitleOverlay;
    private final SpectatorGui spectatorGui;
    private final PlayerTabOverlay playerTabOverlay;
    private final BossEventOverlay bossEventOverlay;
    private int titleTime;
    private String title = "";
    private String subtitle = "";
    private int titleFadeInTime;
    private int titleDuration;
    private int titleFadeOutTime;
    private int displayHealth;
    private int lastHealth;
    private long lastHealthTime;
    private long lastHealthAnimationTime;
    private int f_2748637;
    private int f_0390887;
    private final Map<MessageType, List<ChatListener>> chatListeners = Maps.newHashMap();

    public GameGui(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.itemRenderer = minecraft.getItemRenderer();
        this.debugOverlay = new DebugOverlay(minecraft);
        this.spectatorGui = new SpectatorGui(minecraft);
        this.chat = new ChatGui(minecraft);
        this.playerTabOverlay = new PlayerTabOverlay(minecraft, this);
        this.bossEventOverlay = new BossEventOverlay(minecraft);
        this.subtitleOverlay = new SubtitleOverlay(minecraft);

        for (MessageType messageType : MessageType.values()) {
            this.chatListeners.put(messageType, Lists.newArrayList());
        }

        ChatListener chatListener = NarratorChatListener.INSTANCE;
        this.chatListeners.get(MessageType.CHAT).add(new StandardChatListener(minecraft));
        this.chatListeners.get(MessageType.CHAT).add(chatListener);
        this.chatListeners.get(MessageType.SYSTEM).add(new StandardChatListener(minecraft));
        this.chatListeners.get(MessageType.SYSTEM).add(chatListener);
        this.chatListeners.get(MessageType.GAME_INFO).add(new OverlayChatListener(minecraft));
        this.resetTitleTimes();
    }

    public void resetTitleTimes() {
        this.titleFadeInTime = 10;
        this.titleDuration = 70;
        this.titleFadeOutTime = 20;
    }

    public void render(float f) {
        this.f_2748637 = this.minecraft.window.getGuiScaledWidth();
        this.f_0390887 = this.minecraft.window.getGuiScaledHeight();
        TextRenderer textRenderer = this.getTextRenderer();
        GlStateManager.enableBlend();
        if (Minecraft.isFancyGraphicsEnabled()) {
            this.renderVignette(this.minecraft.getCamera());
        } else {
            GlStateManager.enableDepthTest();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
        }

        ItemStack itemStack = this.minecraft.player.inventory.getArmor(3);
        if (this.minecraft.options.perspective == 0 && itemStack.getItem() == Blocks.CARVED_PUMPKIN.asItem()) {
            this.renderPumpkinOverlay();
        }

        if (!this.minecraft.player.hasStatusEffect(StatusEffects.NAUSEA)) {
            float g = MathHelper.m_0266501(f, this.minecraft.player.lastPortalTime, this.minecraft.player.portalTime);
            if (g > 0.0F) {
                this.renderNauseaOverlay(g);
            }
        }

        if (this.minecraft.interactionManager.getGameMode() == GameMode.SPECTATOR) {
            this.spectatorGui.renderHotbar(f);
        } else if (!this.minecraft.options.hideGui) {
            this.renderHotbar(f);
        }

        if (!this.minecraft.options.hideGui) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(ICONS_LOCATION);
            GlStateManager.enableBlend();
            GlStateManager.enableAlphaTest();
            this.renderCrosshair();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            this.minecraft.m_2080361().push("bossHealth");
            this.bossEventOverlay.render();
            this.minecraft.m_2080361().pop();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(ICONS_LOCATION);
            if (this.minecraft.interactionManager.hasStatusBars()) {
                this.renderStatusBars();
            }

            this.renderVehicleHealth();
            GlStateManager.disableBlend();
            int i = this.f_2748637 / 2 - 91;
            if (this.minecraft.player.isRidingRideableMob()) {
                this.renderJumpBar(i);
            } else if (this.minecraft.interactionManager.hasXpBar()) {
                this.renderXpBar(i);
            }

            if (this.minecraft.options.itemInHandTooltips && this.minecraft.interactionManager.getGameMode() != GameMode.SPECTATOR) {
                this.renderMainHandMessage();
            } else if (this.minecraft.player.isSpectator()) {
                this.spectatorGui.renderTooltip();
            }
        }

        if (this.minecraft.player.getSleepingTime() > 0) {
            this.minecraft.m_2080361().push("sleep");
            GlStateManager.disableDepthTest();
            GlStateManager.disableAlphaTest();
            float h = this.minecraft.player.getSleepingTime();
            float j = h / 100.0F;
            if (j > 1.0F) {
                j = 1.0F - (h - 100.0F) / 10.0F;
            }

            int k = (int)(220.0F * j) << 24 | 1052704;
            fill(0, 0, this.f_2748637, this.f_0390887, k);
            GlStateManager.enableAlphaTest();
            GlStateManager.enableDepthTest();
            this.minecraft.m_2080361().pop();
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        }

        if (this.minecraft.isDemo()) {
            this.renderDemoMessage();
        }

        this.renderStatusEffects();
        if (this.minecraft.options.debugEnabled) {
            this.debugOverlay.render();
        }

        if (!this.minecraft.options.hideGui) {
            if (this.overlayMessageCooldown > 0) {
                this.minecraft.m_2080361().push("overlayMessage");
                float l = this.overlayMessageCooldown - f;
                int m = (int)(l * 255.0F / 20.0F);
                if (m > 255) {
                    m = 255;
                }

                if (m > 8) {
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef(this.f_2748637 / 2, this.f_0390887 - 68, 0.0F);
                    GlStateManager.enableBlend();
                    GlStateManager.blendFuncSeparate(
                        GlStateManager.SourceFactor.SRC_ALPHA,
                        GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                        GlStateManager.SourceFactor.ONE,
                        GlStateManager.DestFactor.ZERO
                    );
                    int n = 16777215;
                    if (this.overlayMessageTinted) {
                        n = MathHelper.toRgb(l / 50.0F, 0.7F, 0.6F) & 16777215;
                    }

                    int o = m << 24 & 0xFF000000;
                    this.m_9574560(textRenderer, -4, textRenderer.getWidth(this.overlayMessage));
                    textRenderer.draw(this.overlayMessage, -textRenderer.getWidth(this.overlayMessage) / 2, -4.0F, n | o);
                    GlStateManager.disableBlend();
                    GlStateManager.popMatrix();
                }

                this.minecraft.m_2080361().pop();
            }

            if (this.titleTime > 0) {
                this.minecraft.m_2080361().push("titleAndSubtitle");
                float p = this.titleTime - f;
                int q = 255;
                if (this.titleTime > this.titleFadeOutTime + this.titleDuration) {
                    float r = this.titleFadeInTime + this.titleDuration + this.titleFadeOutTime - p;
                    q = (int)(r * 255.0F / this.titleFadeInTime);
                }

                if (this.titleTime <= this.titleFadeOutTime) {
                    q = (int)(p * 255.0F / this.titleFadeOutTime);
                }

                q = MathHelper.clamp(q, 0, 255);
                if (q > 8) {
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef(this.f_2748637 / 2, this.f_0390887 / 2, 0.0F);
                    GlStateManager.enableBlend();
                    GlStateManager.blendFuncSeparate(
                        GlStateManager.SourceFactor.SRC_ALPHA,
                        GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                        GlStateManager.SourceFactor.ONE,
                        GlStateManager.DestFactor.ZERO
                    );
                    GlStateManager.pushMatrix();
                    GlStateManager.scalef(4.0F, 4.0F, 4.0F);
                    int s = q << 24 & 0xFF000000;
                    int t = textRenderer.getWidth(this.title);
                    this.m_9574560(textRenderer, -10, t);
                    textRenderer.drawWithShadow(this.title, -t / 2, -10.0F, 16777215 | s);
                    GlStateManager.popMatrix();
                    if (!this.subtitle.isEmpty()) {
                        GlStateManager.pushMatrix();
                        GlStateManager.scalef(2.0F, 2.0F, 2.0F);
                        int u = textRenderer.getWidth(this.subtitle);
                        this.m_9574560(textRenderer, 5, u);
                        textRenderer.drawWithShadow(this.subtitle, -u / 2, 5.0F, 16777215 | s);
                        GlStateManager.popMatrix();
                    }

                    GlStateManager.disableBlend();
                    GlStateManager.popMatrix();
                }

                this.minecraft.m_2080361().pop();
            }

            this.subtitleOverlay.render();
            Scoreboard scoreboard = this.minecraft.world.getScoreboard();
            ScoreboardObjective scoreboardObjective = null;
            Team team = scoreboard.getTeamOfMember(this.minecraft.player.getScoreboardName());
            if (team != null) {
                int v = team.getColor().getId();
                if (v >= 0) {
                    scoreboardObjective = scoreboard.getDisplayObjective(3 + v);
                }
            }

            ScoreboardObjective scoreboardObjective2 = scoreboardObjective != null ? scoreboardObjective : scoreboard.getDisplayObjective(1);
            if (scoreboardObjective2 != null) {
                this.renderScoreboardObjective(scoreboardObjective2);
            }

            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            GlStateManager.disableAlphaTest();
            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, this.f_0390887 - 48, 0.0F);
            this.minecraft.m_2080361().push("chat");
            this.chat.render(this.ticks);
            this.minecraft.m_2080361().pop();
            GlStateManager.popMatrix();
            scoreboardObjective2 = scoreboard.getDisplayObjective(0);
            if (!this.minecraft.options.playerListKey.isPressed()
                || this.minecraft.isIntegratedServerRunning()
                    && this.minecraft.player.networkHandler.getOnlinePlayers().size() <= 1
                    && scoreboardObjective2 == null) {
                this.playerTabOverlay.setVisible(false);
            } else {
                this.playerTabOverlay.setVisible(true);
                this.playerTabOverlay.render(this.f_2748637, scoreboard, scoreboardObjective2);
            }
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableLighting();
        GlStateManager.enableAlphaTest();
    }

    private void m_9574560(TextRenderer textRenderer, int i, int j) {
        int k = this.minecraft.options.m_5092120(0.0F);
        if (k != 0) {
            int l = -j / 2;
            fill(l - 2, i - 2, l + j + 2, i + 9 + 2, k);
        }
    }

    private void renderCrosshair() {
        GameOptions gameOptions = this.minecraft.options;
        if (gameOptions.perspective == 0) {
            if (this.minecraft.interactionManager.getGameMode() != GameMode.SPECTATOR || this.m_8629469(this.minecraft.crosshairTarget)) {
                if (gameOptions.debugEnabled && !gameOptions.hideGui && !this.minecraft.player.hasReducedDebugInfo() && !gameOptions.reducedDebugInfo) {
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef(this.f_2748637 / 2, this.f_0390887 / 2, this.drawOffset);
                    Camera camera = this.minecraft.gameRenderer.m_8594964();
                    GlStateManager.rotatef(camera.m_8023207(), -1.0F, 0.0F, 0.0F);
                    GlStateManager.rotatef(camera.m_9688554(), 0.0F, 1.0F, 0.0F);
                    GlStateManager.scalef(-1.0F, -1.0F, -1.0F);
                    GLX.renderCrosshair(10);
                    GlStateManager.popMatrix();
                } else {
                    GlStateManager.blendFuncSeparate(
                        GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR,
                        GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                        GlStateManager.SourceFactor.ONE,
                        GlStateManager.DestFactor.ZERO
                    );
                    int i = 15;
                    this.drawTexture((float)(this.f_2748637 / 2.0F - 7.5F), (float)(this.f_0390887 / 2.0F - 7.5F), 0, 0, 15, 15);
                    if (this.minecraft.options.attackIndicator == AttackIndicatorMode.CROSSHAIR) {
                        float f = this.minecraft.player.setAttackSpeed(0.0F);
                        boolean bl = false;
                        if (this.minecraft.targetEntity != null && this.minecraft.targetEntity instanceof LivingEntity && f >= 1.0F) {
                            bl = this.minecraft.player.getAttackSpeed() > 5.0F;
                            bl &= this.minecraft.targetEntity.isAlive();
                        }

                        int j = this.f_0390887 / 2 - 7 + 16;
                        int k = this.f_2748637 / 2 - 8;
                        if (bl) {
                            this.drawTexture(k, j, 68, 94, 16, 16);
                        } else if (f < 1.0F) {
                            int l = (int)(f * 17.0F);
                            this.drawTexture(k, j, 36, 94, 16, 4);
                            this.drawTexture(k, j, 52, 94, l, 4);
                        }
                    }
                }
            }
        }
    }

    private boolean m_8629469(HitResult hitResult) {
        if (hitResult == null) {
            return false;
        } else if (hitResult.getType() == HitResult.Type.ENTITY) {
            return ((EntityHitResult)hitResult).getEntity() instanceof NamedMenuProvider;
        } else if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)hitResult).getPos();
            World world = this.minecraft.world;
            return world.getBlockState(blockPos).m_6834596(world, blockPos) != null;
        } else {
            return false;
        }
    }

    protected void renderStatusEffects() {
        Collection<StatusEffectInstance> collection = this.minecraft.player.getStatusEffects();
        if (!collection.isEmpty()) {
            GlStateManager.enableBlend();
            int i = 0;
            int j = 0;
            C_9771115 c_9771115 = this.minecraft.m_0678455();
            List<Runnable> list = Lists.newArrayListWithExpectedSize(collection.size());
            this.minecraft.getTextureManager().bind(InventoryMenuScreen.MENU_LOCATION);

            for (StatusEffectInstance statusEffectInstance : Ordering.natural().reverse().sortedCopy(collection)) {
                StatusEffect statusEffect = statusEffectInstance.getEffect();
                if (statusEffectInstance.hasIcon()) {
                    int k = this.f_2748637;
                    int l = 1;
                    if (this.minecraft.isDemo()) {
                        l += 15;
                    }

                    if (statusEffect.isUsable()) {
                        i++;
                        k -= 25 * i;
                    } else {
                        j++;
                        k -= 25 * j;
                        l += 26;
                    }

                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    float f = 1.0F;
                    if (statusEffectInstance.isAmbient()) {
                        this.drawTexture(k, l, 165, 166, 24, 24);
                    } else {
                        this.drawTexture(k, l, 141, 166, 24, 24);
                        if (statusEffectInstance.getDuration() <= 200) {
                            int m = 10 - statusEffectInstance.getDuration() / 20;
                            f = MathHelper.clamp(statusEffectInstance.getDuration() / 10.0F / 5.0F * 0.5F, 0.0F, 0.5F)
                                + MathHelper.cos(statusEffectInstance.getDuration() * (float) Math.PI / 5.0F)
                                    * MathHelper.clamp(m / 10.0F * 0.25F, 0.0F, 0.25F);
                        }
                    }

                    TextureAtlasSprite textureAtlasSprite = c_9771115.m_4135379(statusEffect);
                    int n = k;
                    int o = l;
                    float g = f;
                    list.add(() -> {
                        GlStateManager.color4f(1.0F, 1.0F, 1.0F, g);
                        this.drawSprite(n + 3, o + 3, textureAtlasSprite, 18, 18);
                    });
                }
            }

            this.minecraft.getTextureManager().bind(TextureAtlas.f_5891195);
            list.forEach(Runnable::run);
        }
    }

    protected void renderHotbar(float f) {
        PlayerEntity playerEntity = this.m_8164791();
        if (playerEntity != null) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            ItemStack itemStack = playerEntity.getItemInOffHand();
            Arm arm = playerEntity.getMainArm().opposite();
            int i = this.f_2748637 / 2;
            float g = this.drawOffset;
            int j = 182;
            int k = 91;
            this.drawOffset = -90.0F;
            this.drawTexture(i - 91, this.f_0390887 - 22, 0, 0, 182, 22);
            this.drawTexture(i - 91 - 1 + playerEntity.inventory.selectedSlot * 20, this.f_0390887 - 22 - 1, 0, 22, 24, 22);
            if (!itemStack.isEmpty()) {
                if (arm == Arm.LEFT) {
                    this.drawTexture(i - 91 - 29, this.f_0390887 - 23, 24, 22, 29, 24);
                } else {
                    this.drawTexture(i + 91, this.f_0390887 - 23, 53, 22, 29, 24);
                }
            }

            this.drawOffset = g;
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            Lighting.turnOnGui();

            for (int l = 0; l < 9; l++) {
                int m = i - 90 + l * 20 + 2;
                int n = this.f_0390887 - 16 - 3;
                this.renderItemSlot(m, n, f, playerEntity, playerEntity.inventory.items.get(l));
            }

            if (!itemStack.isEmpty()) {
                int o = this.f_0390887 - 16 - 3;
                if (arm == Arm.LEFT) {
                    this.renderItemSlot(i - 91 - 26, o, f, playerEntity, itemStack);
                } else {
                    this.renderItemSlot(i + 91 + 10, o, f, playerEntity, itemStack);
                }
            }

            if (this.minecraft.options.attackIndicator == AttackIndicatorMode.HOTBAR) {
                float h = this.minecraft.player.setAttackSpeed(0.0F);
                if (h < 1.0F) {
                    int p = this.f_0390887 - 20;
                    int q = i + 91 + 6;
                    if (arm == Arm.RIGHT) {
                        q = i - 91 - 22;
                    }

                    this.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
                    int r = (int)(h * 19.0F);
                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    this.drawTexture(q, p, 0, 94, 18, 18);
                    this.drawTexture(q, p + 18 - r, 18, 112 - r, 18, r);
                }
            }

            Lighting.turnOff();
            GlStateManager.disableRescaleNormal();
            GlStateManager.disableBlend();
        }
    }

    public void renderJumpBar(int i) {
        this.minecraft.m_2080361().push("jumpBar");
        this.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
        float f = this.minecraft.player.getRidingJumpProgress();
        int j = 182;
        int k = (int)(f * 183.0F);
        int l = this.f_0390887 - 32 + 3;
        this.drawTexture(i, l, 0, 84, 182, 5);
        if (k > 0) {
            this.drawTexture(i, l, 0, 89, k, 5);
        }

        this.minecraft.m_2080361().pop();
    }

    public void renderXpBar(int i) {
        this.minecraft.m_2080361().push("expBar");
        this.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
        int j = this.minecraft.player.getNextLevelExperience();
        if (j > 0) {
            int k = 182;
            int l = (int)(this.minecraft.player.xpProgress * 183.0F);
            int m = this.f_0390887 - 32 + 3;
            this.drawTexture(i, m, 0, 64, 182, 5);
            if (l > 0) {
                this.drawTexture(i, m, 0, 69, l, 5);
            }
        }

        this.minecraft.m_2080361().pop();
        if (this.minecraft.player.xpLevel > 0) {
            this.minecraft.m_2080361().push("expLevel");
            String string = "" + this.minecraft.player.xpLevel;
            int n = (this.f_2748637 - this.getTextRenderer().getWidth(string)) / 2;
            int o = this.f_0390887 - 31 - 4;
            this.getTextRenderer().draw(string, n + 1, o, 0);
            this.getTextRenderer().draw(string, n - 1, o, 0);
            this.getTextRenderer().draw(string, n, o + 1, 0);
            this.getTextRenderer().draw(string, n, o - 1, 0);
            this.getTextRenderer().draw(string, n, o, 8453920);
            this.minecraft.m_2080361().pop();
        }
    }

    public void renderMainHandMessage() {
        this.minecraft.m_2080361().push("selectedItemName");
        if (this.mainHandMessageTimer > 0 && !this.itemInMainHand.isEmpty()) {
            Text text = new LiteralText("").append(this.itemInMainHand.getHoverName()).setFormatting(this.itemInMainHand.getRarity().formatting);
            if (this.itemInMainHand.hasCustomHoverName()) {
                text.setFormatting(Formatting.ITALIC);
            }

            String string = text.getFormattedString();
            int i = (this.f_2748637 - this.getTextRenderer().getWidth(string)) / 2;
            int j = this.f_0390887 - 59;
            if (!this.minecraft.interactionManager.hasStatusBars()) {
                j += 14;
            }

            int k = (int)(this.mainHandMessageTimer * 256.0F / 10.0F);
            if (k > 255) {
                k = 255;
            }

            if (k > 0) {
                GlStateManager.pushMatrix();
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(
                    GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ZERO
                );
                fill(i - 2, j - 2, i + this.getTextRenderer().getWidth(string) + 2, j + 9 + 2, this.minecraft.options.m_0462786(0));
                this.getTextRenderer().drawWithShadow(string, i, j, 16777215 + (k << 24));
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }
        }

        this.minecraft.m_2080361().pop();
    }

    public void renderDemoMessage() {
        this.minecraft.m_2080361().push("demo");
        String string;
        if (this.minecraft.world.getTime() >= 120500L) {
            string = I18n.translate("demo.demoExpired");
        } else {
            string = I18n.translate("demo.remainingTime", StringUtils.getDurationString((int)(120500L - this.minecraft.world.getTime())));
        }

        int i = this.getTextRenderer().getWidth(string);
        this.getTextRenderer().drawWithShadow(string, this.f_2748637 - i - 10, 5.0F, 16777215);
        this.minecraft.m_2080361().pop();
    }

    private void renderScoreboardObjective(ScoreboardObjective scoreboardObjective) {
        Scoreboard scoreboard = scoreboardObjective.getScoreboard();
        Collection<ScoreboardScore> collection = scoreboard.getScores(scoreboardObjective);
        List<ScoreboardScore> list = collection.stream()
            .filter(scoreboardScore -> scoreboardScore.getOwner() != null && !scoreboardScore.getOwner().startsWith("#"))
            .collect(Collectors.toList());
        if (list.size() > 15) {
            collection = Lists.newArrayList(Iterables.skip(list, collection.size() - 15));
        } else {
            collection = list;
        }

        String string = scoreboardObjective.getDisplayName().getFormattedString();
        int i = this.getTextRenderer().getWidth(string);
        int j = i;

        for (ScoreboardScore scoreboardScore : collection) {
            Team team = scoreboard.getTeamOfMember(scoreboardScore.getOwner());
            String string2 = Team.getMemberDisplayName(team, new LiteralText(scoreboardScore.getOwner())).getFormattedString()
                + ": "
                + Formatting.RED
                + scoreboardScore.get();
            j = Math.max(j, this.getTextRenderer().getWidth(string2));
        }

        int k = collection.size() * 9;
        int l = this.f_0390887 / 2 + k / 3;
        int m = 3;
        int n = this.f_2748637 - j - 3;
        int o = 0;
        int p = this.minecraft.options.m_5092120(0.3F);
        int q = this.minecraft.options.m_5092120(0.4F);

        for (ScoreboardScore scoreboardScore2 : collection) {
            o++;
            Team team2 = scoreboard.getTeamOfMember(scoreboardScore2.getOwner());
            String string3 = Team.getMemberDisplayName(team2, new LiteralText(scoreboardScore2.getOwner())).getFormattedString();
            String string4 = Formatting.RED + "" + scoreboardScore2.get();
            int r = n;
            int s = l - o * 9;
            int t = this.f_2748637 - 3 + 2;
            fill(r - 2, s, t, s + 9, p);
            this.getTextRenderer().draw(string3, r, s, 553648127);
            this.getTextRenderer().draw(string4, t - this.getTextRenderer().getWidth(string4), s, 553648127);
            if (o == collection.size()) {
                fill(r - 2, s - 9 - 1, t, s - 1, q);
                fill(r - 2, s - 1, t, s, p);
                this.getTextRenderer().draw(string, r + j / 2 - i / 2, s - 9, 553648127);
            }
        }
    }

    private PlayerEntity m_8164791() {
        return !(this.minecraft.getCamera() instanceof PlayerEntity) ? null : (PlayerEntity)this.minecraft.getCamera();
    }

    private LivingEntity m_9010480() {
        PlayerEntity playerEntity = this.m_8164791();
        if (playerEntity != null) {
            Entity entity = playerEntity.getMount();
            if (entity == null) {
                return null;
            }

            if (entity instanceof LivingEntity) {
                return (LivingEntity)entity;
            }
        }

        return null;
    }

    private int m_1909000(LivingEntity livingEntity) {
        if (livingEntity != null && livingEntity.isLiving()) {
            float f = livingEntity.getMaxHealth();
            int i = (int)(f + 0.5F) / 2;
            if (i > 30) {
                i = 30;
            }

            return i;
        } else {
            return 0;
        }
    }

    private int m_0766981(int i) {
        return (int)Math.ceil(i / 10.0);
    }

    private void renderStatusBars() {
        PlayerEntity playerEntity = this.m_8164791();
        if (playerEntity != null) {
            int i = MathHelper.ceil(playerEntity.getHealth());
            boolean bl = this.lastHealthAnimationTime > this.ticks && (this.lastHealthAnimationTime - this.ticks) / 3L % 2L == 1L;
            long l = Utils.getTimeMillis();
            if (i < this.displayHealth && playerEntity.invulnerableTimer > 0) {
                this.lastHealthTime = l;
                this.lastHealthAnimationTime = this.ticks + 20;
            } else if (i > this.displayHealth && playerEntity.invulnerableTimer > 0) {
                this.lastHealthTime = l;
                this.lastHealthAnimationTime = this.ticks + 10;
            }

            if (l - this.lastHealthTime > 1000L) {
                this.displayHealth = i;
                this.lastHealth = i;
                this.lastHealthTime = l;
            }

            this.displayHealth = i;
            int j = this.lastHealth;
            this.random.setSeed(this.ticks * 312871);
            HungerManager hungerManager = playerEntity.getHungerManager();
            int k = hungerManager.getFoodLevel();
            EntityAttributeInstance entityAttributeInstance = playerEntity.getAttribute(EntityAttributes.MAX_HEALTH);
            int m = this.f_2748637 / 2 - 91;
            int n = this.f_2748637 / 2 + 91;
            int o = this.f_0390887 - 39;
            float f = (float)entityAttributeInstance.get();
            int p = MathHelper.ceil(playerEntity.getAbsorption());
            int q = MathHelper.ceil((f + p) / 2.0F / 10.0F);
            int r = Math.max(10 - (q - 2), 3);
            int s = o - (q - 1) * r - 10;
            int t = o - 10;
            int u = p;
            int v = playerEntity.getArmorProtection();
            int w = -1;
            if (playerEntity.hasStatusEffect(StatusEffects.REGENERATION)) {
                w = this.ticks % MathHelper.ceil(f + 5.0F);
            }

            this.minecraft.m_2080361().push("armor");

            for (int x = 0; x < 10; x++) {
                if (v > 0) {
                    int y = m + x * 8;
                    if (x * 2 + 1 < v) {
                        this.drawTexture(y, s, 34, 9, 9, 9);
                    }

                    if (x * 2 + 1 == v) {
                        this.drawTexture(y, s, 25, 9, 9, 9);
                    }

                    if (x * 2 + 1 > v) {
                        this.drawTexture(y, s, 16, 9, 9, 9);
                    }
                }
            }

            this.minecraft.m_2080361().swap("health");

            for (int z = MathHelper.ceil((f + p) / 2.0F) - 1; z >= 0; z--) {
                int ab = 16;
                if (playerEntity.hasStatusEffect(StatusEffects.POISON)) {
                    ab += 36;
                } else if (playerEntity.hasStatusEffect(StatusEffects.WITHER)) {
                    ab += 72;
                }

                int bb = 0;
                if (bl) {
                    bb = 1;
                }

                int cb = MathHelper.ceil((z + 1) / 10.0F) - 1;
                int db = m + z % 10 * 8;
                int eb = o - cb * r;
                if (i <= 4) {
                    eb += this.random.nextInt(2);
                }

                if (u <= 0 && z == w) {
                    eb -= 2;
                }

                int fb = 0;
                if (playerEntity.world.getData().isHardcore()) {
                    fb = 5;
                }

                this.drawTexture(db, eb, 16 + bb * 9, 9 * fb, 9, 9);
                if (bl) {
                    if (z * 2 + 1 < j) {
                        this.drawTexture(db, eb, ab + 54, 9 * fb, 9, 9);
                    }

                    if (z * 2 + 1 == j) {
                        this.drawTexture(db, eb, ab + 63, 9 * fb, 9, 9);
                    }
                }

                if (u > 0) {
                    if (u == p && p % 2 == 1) {
                        this.drawTexture(db, eb, ab + 153, 9 * fb, 9, 9);
                        u--;
                    } else {
                        this.drawTexture(db, eb, ab + 144, 9 * fb, 9, 9);
                        u -= 2;
                    }
                } else {
                    if (z * 2 + 1 < i) {
                        this.drawTexture(db, eb, ab + 36, 9 * fb, 9, 9);
                    }

                    if (z * 2 + 1 == i) {
                        this.drawTexture(db, eb, ab + 45, 9 * fb, 9, 9);
                    }
                }
            }

            LivingEntity livingEntity = this.m_9010480();
            int gb = this.m_1909000(livingEntity);
            if (gb == 0) {
                this.minecraft.m_2080361().swap("food");

                for (int hb = 0; hb < 10; hb++) {
                    int ib = o;
                    int jb = 16;
                    int kb = 0;
                    if (playerEntity.hasStatusEffect(StatusEffects.HUNGER)) {
                        jb += 36;
                        kb = 13;
                    }

                    if (playerEntity.getHungerManager().getSaturationLevel() <= 0.0F && this.ticks % (k * 3 + 1) == 0) {
                        ib += this.random.nextInt(3) - 1;
                    }

                    int lb = n - hb * 8 - 9;
                    this.drawTexture(lb, ib, 16 + kb * 9, 27, 9, 9);
                    if (hb * 2 + 1 < k) {
                        this.drawTexture(lb, ib, jb + 36, 27, 9, 9);
                    }

                    if (hb * 2 + 1 == k) {
                        this.drawTexture(lb, ib, jb + 45, 27, 9, 9);
                    }
                }

                t -= 10;
            }

            this.minecraft.m_2080361().swap("air");
            int mb = playerEntity.getBreath();
            int nb = playerEntity.getMaxBreath();
            if (playerEntity.isSubmergedIn(FluidTags.WATER) || mb < nb) {
                int ob = this.m_0766981(gb) - 1;
                t -= ob * 10;
                int pb = MathHelper.ceil((mb - 2) * 10.0 / nb);
                int qb = MathHelper.ceil(mb * 10.0 / nb) - pb;

                for (int rb = 0; rb < pb + qb; rb++) {
                    if (rb < pb) {
                        this.drawTexture(n - rb * 8 - 9, t, 16, 18, 9, 9);
                    } else {
                        this.drawTexture(n - rb * 8 - 9, t, 25, 18, 9, 9);
                    }
                }
            }

            this.minecraft.m_2080361().pop();
        }
    }

    private void renderVehicleHealth() {
        LivingEntity livingEntity = this.m_9010480();
        if (livingEntity != null) {
            int i = this.m_1909000(livingEntity);
            if (i != 0) {
                int j = (int)Math.ceil(livingEntity.getHealth());
                this.minecraft.m_2080361().swap("mountHealth");
                int k = this.f_0390887 - 39;
                int l = this.f_2748637 / 2 + 91;
                int m = k;
                int n = 0;
                boolean bl = false;

                while (i > 0) {
                    int o = Math.min(i, 10);
                    i -= o;

                    for (int p = 0; p < o; p++) {
                        int q = 52;
                        int r = 0;
                        int s = l - p * 8 - 9;
                        this.drawTexture(s, m, 52 + r * 9, 9, 9, 9);
                        if (p * 2 + 1 + n < j) {
                            this.drawTexture(s, m, 88, 9, 9, 9);
                        }

                        if (p * 2 + 1 + n == j) {
                            this.drawTexture(s, m, 97, 9, 9, 9);
                        }
                    }

                    m -= 10;
                    n += 20;
                }
            }
        }
    }

    private void renderPumpkinOverlay() {
        GlStateManager.disableDepthTest();
        GlStateManager.depthMask(false);
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableAlphaTest();
        this.minecraft.getTextureManager().bind(PUMPKIN_BLUR_LOCATION);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(0.0, this.f_0390887, -90.0).texture(0.0, 1.0).nextVertex();
        bufferBuilder.vertex(this.f_2748637, this.f_0390887, -90.0).texture(1.0, 1.0).nextVertex();
        bufferBuilder.vertex(this.f_2748637, 0.0, -90.0).texture(1.0, 0.0).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, -90.0).texture(0.0, 0.0).nextVertex();
        tessellator.end();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepthTest();
        GlStateManager.enableAlphaTest();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void m_9585496(Entity entity) {
        if (entity != null) {
            float f = MathHelper.clamp(1.0F - entity.getBrightness(), 0.0F, 1.0F);
            this.vignetteBrightness = (float)(this.vignetteBrightness + (f - this.vignetteBrightness) * 0.01);
        }
    }

    private void renderVignette(Entity entity) {
        WorldBorder worldBorder = this.minecraft.world.getWorldBorder();
        float f = (float)worldBorder.getDistanceFrom(entity);
        double d = Math.min(
            worldBorder.getSizeChangeSpeed() * worldBorder.getWarningTime() * 1000.0, Math.abs(worldBorder.getSizeLerpTarget() - worldBorder.getLerpSize())
        );
        double e = Math.max(worldBorder.getWarningDistance(), d);
        if (f < e) {
            f = 1.0F - (float)(f / e);
        } else {
            f = 0.0F;
        }

        GlStateManager.disableDepthTest();
        GlStateManager.depthMask(false);
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
        );
        if (f > 0.0F) {
            GlStateManager.color4f(0.0F, f, f, 1.0F);
        } else {
            GlStateManager.color4f(this.vignetteBrightness, this.vignetteBrightness, this.vignetteBrightness, 1.0F);
        }

        this.minecraft.getTextureManager().bind(VIGNETTE_LOCATION);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(0.0, this.f_0390887, -90.0).texture(0.0, 1.0).nextVertex();
        bufferBuilder.vertex(this.f_2748637, this.f_0390887, -90.0).texture(1.0, 1.0).nextVertex();
        bufferBuilder.vertex(this.f_2748637, 0.0, -90.0).texture(1.0, 0.0).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, -90.0).texture(0.0, 0.0).nextVertex();
        tessellator.end();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepthTest();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
    }

    private void renderNauseaOverlay(float f) {
        if (f < 1.0F) {
            f *= f;
            f *= f;
            f = f * 0.8F + 0.2F;
        }

        GlStateManager.disableAlphaTest();
        GlStateManager.disableDepthTest();
        GlStateManager.depthMask(false);
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, f);
        this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
        TextureAtlasSprite textureAtlasSprite = this.minecraft.getBlockRenderDispatcher().getModelShaper().getParticleIcon(Blocks.NETHER_PORTAL.defaultState());
        float g = textureAtlasSprite.getUMin();
        float h = textureAtlasSprite.getVMin();
        float i = textureAtlasSprite.getUMax();
        float j = textureAtlasSprite.getVMax();
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(0.0, this.f_0390887, -90.0).texture(g, j).nextVertex();
        bufferBuilder.vertex(this.f_2748637, this.f_0390887, -90.0).texture(i, j).nextVertex();
        bufferBuilder.vertex(this.f_2748637, 0.0, -90.0).texture(i, h).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, -90.0).texture(g, h).nextVertex();
        tessellator.end();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepthTest();
        GlStateManager.enableAlphaTest();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderItemSlot(int i, int j, float f, PlayerEntity playerEntity, ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            float g = itemStack.getPopAnimationTime() - f;
            if (g > 0.0F) {
                GlStateManager.pushMatrix();
                float h = 1.0F + g / 5.0F;
                GlStateManager.translatef(i + 8, j + 12, 0.0F);
                GlStateManager.scalef(1.0F / h, (h + 1.0F) / 2.0F, 1.0F);
                GlStateManager.translatef(-(i + 8), -(j + 12), 0.0F);
            }

            this.itemRenderer.renderGuiItem(playerEntity, itemStack, i, j);
            if (g > 0.0F) {
                GlStateManager.popMatrix();
            }

            this.itemRenderer.renderGuiItemDecoration(this.minecraft.textRenderer, itemStack, i, j);
        }
    }

    public void tick() {
        if (this.overlayMessageCooldown > 0) {
            this.overlayMessageCooldown--;
        }

        if (this.titleTime > 0) {
            this.titleTime--;
            if (this.titleTime <= 0) {
                this.title = "";
                this.subtitle = "";
            }
        }

        this.ticks++;
        Entity entity = this.minecraft.getCamera();
        if (entity != null) {
            this.m_9585496(entity);
        }

        if (this.minecraft.player != null) {
            ItemStack itemStack = this.minecraft.player.inventory.getSelectedItem();
            if (itemStack.isEmpty()) {
                this.mainHandMessageTimer = 0;
            } else if (this.itemInMainHand.isEmpty()
                || itemStack.getItem() != this.itemInMainHand.getItem()
                || !itemStack.getHoverName().equals(this.itemInMainHand.getHoverName())) {
                this.mainHandMessageTimer = 40;
            } else if (this.mainHandMessageTimer > 0) {
                this.mainHandMessageTimer--;
            }

            this.itemInMainHand = itemStack;
        }
    }

    public void setRecordPlayingOverlay(String string) {
        this.setOverlayMessage(I18n.translate("record.nowPlaying", string), true);
    }

    public void setOverlayMessage(String string, boolean bl) {
        this.overlayMessage = string;
        this.overlayMessageCooldown = 60;
        this.overlayMessageTinted = bl;
    }

    public void setTitles(String string, String string2, int i, int j, int k) {
        if (string == null && string2 == null && i < 0 && j < 0 && k < 0) {
            this.title = "";
            this.subtitle = "";
            this.titleTime = 0;
        } else if (string != null) {
            this.title = string;
            this.titleTime = this.titleFadeInTime + this.titleDuration + this.titleFadeOutTime;
        } else if (string2 != null) {
            this.subtitle = string2;
        } else {
            if (i >= 0) {
                this.titleFadeInTime = i;
            }

            if (j >= 0) {
                this.titleDuration = j;
            }

            if (k >= 0) {
                this.titleFadeOutTime = k;
            }

            if (this.titleTime > 0) {
                this.titleTime = this.titleFadeInTime + this.titleDuration + this.titleFadeOutTime;
            }
        }
    }

    public void setOverlayMessage(Text text, boolean bl) {
        this.setOverlayMessage(text.getString(), bl);
    }

    public void handleChat(MessageType messageType, Text text) {
        for (ChatListener chatListener : this.chatListeners.get(messageType)) {
            chatListener.handle(messageType, text);
        }
    }

    public ChatGui getChat() {
        return this.chat;
    }

    public int getTicks() {
        return this.ticks;
    }

    public TextRenderer getTextRenderer() {
        return this.minecraft.textRenderer;
    }

    public SpectatorGui getSpectatorGui() {
        return this.spectatorGui;
    }

    public PlayerTabOverlay getPlayerTabOverlay() {
        return this.playerTabOverlay;
    }

    public void resetPlayerTabOverlay() {
        this.playerTabOverlay.reset();
        this.bossEventOverlay.reset();
        this.minecraft.getToasts().clear();
    }

    public BossEventOverlay getBossEventOverlay() {
        return this.bossEventOverlay;
    }

    public void m_1485949() {
        this.debugOverlay.m_2424771();
    }
}

