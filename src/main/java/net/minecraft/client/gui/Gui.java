package net.minecraft.client.gui;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.gui.components.SubtitleOverlay;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;

@Environment(EnvType.CLIENT)
public class Gui {
    private static final ResourceLocation CROSSHAIR_SPRITE = new ResourceLocation("hud/crosshair");
    private static final ResourceLocation CROSSHAIR_ATTACK_INDICATOR_FULL_SPRITE = new ResourceLocation("hud/crosshair_attack_indicator_full");
    private static final ResourceLocation CROSSHAIR_ATTACK_INDICATOR_BACKGROUND_SPRITE = new ResourceLocation("hud/crosshair_attack_indicator_background");
    private static final ResourceLocation CROSSHAIR_ATTACK_INDICATOR_PROGRESS_SPRITE = new ResourceLocation("hud/crosshair_attack_indicator_progress");
    private static final ResourceLocation EFFECT_BACKGROUND_AMBIENT_SPRITE = new ResourceLocation("hud/effect_background_ambient");
    private static final ResourceLocation EFFECT_BACKGROUND_SPRITE = new ResourceLocation("hud/effect_background");
    private static final ResourceLocation HOTBAR_SPRITE = new ResourceLocation("hud/hotbar");
    private static final ResourceLocation HOTBAR_SELECTION_SPRITE = new ResourceLocation("hud/hotbar_selection");
    private static final ResourceLocation HOTBAR_OFFHAND_LEFT_SPRITE = new ResourceLocation("hud/hotbar_offhand_left");
    private static final ResourceLocation HOTBAR_OFFHAND_RIGHT_SPRITE = new ResourceLocation("hud/hotbar_offhand_right");
    private static final ResourceLocation HOTBAR_ATTACK_INDICATOR_BACKGROUND_SPRITE = new ResourceLocation("hud/hotbar_attack_indicator_background");
    private static final ResourceLocation HOTBAR_ATTACK_INDICATOR_PROGRESS_SPRITE = new ResourceLocation("hud/hotbar_attack_indicator_progress");
    private static final ResourceLocation JUMP_BAR_BACKGROUND_SPRITE = new ResourceLocation("hud/jump_bar_background");
    private static final ResourceLocation JUMP_BAR_COOLDOWN_SPRITE = new ResourceLocation("hud/jump_bar_cooldown");
    private static final ResourceLocation JUMP_BAR_PROGRESS_SPRITE = new ResourceLocation("hud/jump_bar_progress");
    private static final ResourceLocation EXPERIENCE_BAR_BACKGROUND_SPRITE = new ResourceLocation("hud/experience_bar_background");
    private static final ResourceLocation EXPERIENCE_BAR_PROGRESS_SPRITE = new ResourceLocation("hud/experience_bar_progress");
    private static final ResourceLocation ARMOR_EMPTY_SPRITE = new ResourceLocation("hud/armor_empty");
    private static final ResourceLocation ARMOR_HALF_SPRITE = new ResourceLocation("hud/armor_half");
    private static final ResourceLocation ARMOR_FULL_SPRITE = new ResourceLocation("hud/armor_full");
    private static final ResourceLocation FOOD_EMPTY_HUNGER_SPRITE = new ResourceLocation("hud/food_empty_hunger");
    private static final ResourceLocation FOOD_HALF_HUNGER_SPRITE = new ResourceLocation("hud/food_half_hunger");
    private static final ResourceLocation FOOD_FULL_HUNGER_SPRITE = new ResourceLocation("hud/food_full_hunger");
    private static final ResourceLocation FOOD_EMPTY_SPRITE = new ResourceLocation("hud/food_empty");
    private static final ResourceLocation FOOD_HALF_SPRITE = new ResourceLocation("hud/food_half");
    private static final ResourceLocation FOOD_FULL_SPRITE = new ResourceLocation("hud/food_full");
    private static final ResourceLocation AIR_SPRITE = new ResourceLocation("hud/air");
    private static final ResourceLocation AIR_BURSTING_SPRITE = new ResourceLocation("hud/air_bursting");
    private static final ResourceLocation HEART_VEHICLE_CONTAINER_SPRITE = new ResourceLocation("hud/heart/vehicle_container");
    private static final ResourceLocation HEART_VEHICLE_FULL_SPRITE = new ResourceLocation("hud/heart/vehicle_full");
    private static final ResourceLocation HEART_VEHICLE_HALF_SPRITE = new ResourceLocation("hud/heart/vehicle_half");
    private static final ResourceLocation VIGNETTE_LOCATION = new ResourceLocation("textures/misc/vignette.png");
    private static final ResourceLocation PUMPKIN_BLUR_LOCATION = new ResourceLocation("textures/misc/pumpkinblur.png");
    private static final ResourceLocation SPYGLASS_SCOPE_LOCATION = new ResourceLocation("textures/misc/spyglass_scope.png");
    private static final ResourceLocation POWDER_SNOW_OUTLINE_LOCATION = new ResourceLocation("textures/misc/powder_snow_outline.png");
    private static final Component DEMO_EXPIRED_TEXT = Component.translatable("demo.demoExpired");
    private static final Component SAVING_TEXT = Component.translatable("menu.savingLevel");
    private static final int COLOR_WHITE = 16777215;
    private static final float MIN_CROSSHAIR_ATTACK_SPEED = 5.0F;
    private static final int NUM_HEARTS_PER_ROW = 10;
    private static final int LINE_HEIGHT = 10;
    private static final String SPACER = ": ";
    private static final float PORTAL_OVERLAY_ALPHA_MIN = 0.2F;
    private static final int HEART_SIZE = 9;
    private static final int HEART_SEPARATION = 8;
    private static final float AUTOSAVE_FADE_SPEED_FACTOR = 0.2F;
    private final RandomSource random = RandomSource.create();
    private final Minecraft minecraft;
    private final ItemRenderer itemRenderer;
    private final ChatComponent chat;
    private int tickCount;
    @Nullable
    private Component overlayMessageString;
    private int overlayMessageTime;
    private boolean animateOverlayMessageColor;
    private boolean chatDisabledByPlayerShown;
    public float vignetteBrightness = 1.0F;
    private int toolHighlightTimer;
    private ItemStack lastToolHighlight;
    private final DebugScreenOverlay debugOverlay;
    private final SubtitleOverlay subtitleOverlay;
    private final SpectatorGui spectatorGui;
    private final PlayerTabOverlay tabList;
    private final BossHealthOverlay bossOverlay;
    private int titleTime;
    @Nullable
    private Component title;
    @Nullable
    private Component subtitle;
    private int titleFadeInTime;
    private int titleStayTime;
    private int titleFadeOutTime;
    private int lastHealth;
    private int displayHealth;
    private long lastHealthTime;
    private long healthBlinkTime;
    private int screenWidth;
    private int screenHeight;
    private float autosaveIndicatorValue;
    private float lastAutosaveIndicatorValue;
    private float scopeScale;

    public Gui(Minecraft minecraft, ItemRenderer itemRenderer) {
        this.lastToolHighlight = ItemStack.EMPTY;
        this.minecraft = minecraft;
        this.itemRenderer = itemRenderer;
        this.debugOverlay = new DebugScreenOverlay(minecraft);
        this.spectatorGui = new SpectatorGui(minecraft);
        this.chat = new ChatComponent(minecraft);
        this.tabList = new PlayerTabOverlay(minecraft, this);
        this.bossOverlay = new BossHealthOverlay(minecraft);
        this.subtitleOverlay = new SubtitleOverlay(minecraft);
        this.resetTitleTimes();
    }

    public void resetTitleTimes() {
        this.titleFadeInTime = 10;
        this.titleStayTime = 70;
        this.titleFadeOutTime = 20;
    }

    public void render(GuiGraphics guiGraphics, float f) {
        Window window = this.minecraft.getWindow();
        this.screenWidth = guiGraphics.guiWidth();
        this.screenHeight = guiGraphics.guiHeight();
        Font font = this.getFont();
        RenderSystem.enableBlend();
        if (Minecraft.useFancyGraphics()) {
            this.renderVignette(guiGraphics, this.minecraft.getCameraEntity());
        } else {
            RenderSystem.enableDepthTest();
        }

        float g = this.minecraft.getDeltaFrameTime();
        this.scopeScale = Mth.lerp(0.5F * g, this.scopeScale, 1.125F);
        if (this.minecraft.options.getCameraType().isFirstPerson()) {
            if (this.minecraft.player.isScoping()) {
                this.renderSpyglassOverlay(guiGraphics, this.scopeScale);
            } else {
                this.scopeScale = 0.5F;
                ItemStack itemStack = this.minecraft.player.getInventory().getArmor(3);
                if (itemStack.is(Blocks.CARVED_PUMPKIN.asItem())) {
                    this.renderTextureOverlay(guiGraphics, PUMPKIN_BLUR_LOCATION, 1.0F);
                }
            }
        }

        if (this.minecraft.player.getTicksFrozen() > 0) {
            this.renderTextureOverlay(guiGraphics, POWDER_SNOW_OUTLINE_LOCATION, this.minecraft.player.getPercentFrozen());
        }

        float h = Mth.lerp(f, this.minecraft.player.oSpinningEffectIntensity, this.minecraft.player.spinningEffectIntensity);
        if (h > 0.0F && !this.minecraft.player.hasEffect(MobEffects.CONFUSION)) {
            this.renderPortalOverlay(guiGraphics, h);
        }

        if (this.minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) {
            this.spectatorGui.renderHotbar(guiGraphics);
        } else if (!this.minecraft.options.hideGui) {
            this.renderHotbar(f, guiGraphics);
        }

        if (!this.minecraft.options.hideGui) {
            RenderSystem.enableBlend();
            this.renderCrosshair(guiGraphics);
            this.minecraft.getProfiler().push("bossHealth");
            this.bossOverlay.render(guiGraphics);
            this.minecraft.getProfiler().pop();
            if (this.minecraft.gameMode.canHurtPlayer()) {
                this.renderPlayerHealth(guiGraphics);
            }

            this.renderVehicleHealth(guiGraphics);
            RenderSystem.disableBlend();
            int i = this.screenWidth / 2 - 91;
            PlayerRideableJumping playerRideableJumping = this.minecraft.player.jumpableVehicle();
            if (playerRideableJumping != null) {
                this.renderJumpMeter(playerRideableJumping, guiGraphics, i);
            } else if (this.minecraft.gameMode.hasExperience()) {
                this.renderExperienceBar(guiGraphics, i);
            }

            if (this.minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR) {
                this.renderSelectedItemName(guiGraphics);
            } else if (this.minecraft.player.isSpectator()) {
                this.spectatorGui.renderTooltip(guiGraphics);
            }
        }

        int u;
        float r;
        if (this.minecraft.player.getSleepTimer() > 0) {
            this.minecraft.getProfiler().push("sleep");
            r = (float)this.minecraft.player.getSleepTimer();
            float k = r / 100.0F;
            if (k > 1.0F) {
                k = 1.0F - (r - 100.0F) / 10.0F;
            }

            u = (int)(220.0F * k) << 24 | 1052704;
            guiGraphics.fill(RenderType.guiOverlay(), 0, 0, this.screenWidth, this.screenHeight, u);
            this.minecraft.getProfiler().pop();
        }

        if (this.minecraft.isDemo()) {
            this.renderDemoOverlay(guiGraphics);
        }

        this.renderEffects(guiGraphics);
        if (this.debugOverlay.showDebugScreen()) {
            this.debugOverlay.render(guiGraphics);
        }

        if (!this.minecraft.options.hideGui) {
            int v;
            int w;
            int s;
            if (this.overlayMessageString != null && this.overlayMessageTime > 0) {
                this.minecraft.getProfiler().push("overlayMessage");
                r = (float)this.overlayMessageTime - f;
                s = (int)(r * 255.0F / 20.0F);
                if (s > 255) {
                    s = 255;
                }

                if (s > 8) {
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate((float)(this.screenWidth / 2), (float)(this.screenHeight - 68), 0.0F);
                    u = 16777215;
                    if (this.animateOverlayMessageColor) {
                        u = Mth.hsvToRgb(r / 50.0F, 0.7F, 0.6F) & 16777215;
                    }

                    v = s << 24 & -16777216;
                    w = font.width((FormattedText)this.overlayMessageString);
                    this.drawBackdrop(guiGraphics, font, -4, w, 16777215 | v);
                    guiGraphics.drawString(font, (Component)this.overlayMessageString, -w / 2, -4, u | v);
                    guiGraphics.pose().popPose();
                }

                this.minecraft.getProfiler().pop();
            }

            if (this.title != null && this.titleTime > 0) {
                this.minecraft.getProfiler().push("titleAndSubtitle");
                r = (float)this.titleTime - f;
                s = 255;
                if (this.titleTime > this.titleFadeOutTime + this.titleStayTime) {
                    float t = (float)(this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime) - r;
                    s = (int)(t * 255.0F / (float)this.titleFadeInTime);
                }

                if (this.titleTime <= this.titleFadeOutTime) {
                    s = (int)(r * 255.0F / (float)this.titleFadeOutTime);
                }

                s = Mth.clamp(s, 0, 255);
                if (s > 8) {
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate((float)(this.screenWidth / 2), (float)(this.screenHeight / 2), 0.0F);
                    RenderSystem.enableBlend();
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().scale(4.0F, 4.0F, 4.0F);
                    u = s << 24 & -16777216;
                    v = font.width((FormattedText)this.title);
                    this.drawBackdrop(guiGraphics, font, -10, v, 16777215 | u);
                    guiGraphics.drawString(font, (Component)this.title, -v / 2, -10, 16777215 | u);
                    guiGraphics.pose().popPose();
                    if (this.subtitle != null) {
                        guiGraphics.pose().pushPose();
                        guiGraphics.pose().scale(2.0F, 2.0F, 2.0F);
                        w = font.width((FormattedText)this.subtitle);
                        this.drawBackdrop(guiGraphics, font, 5, w, 16777215 | u);
                        guiGraphics.drawString(font, (Component)this.subtitle, -w / 2, 5, 16777215 | u);
                        guiGraphics.pose().popPose();
                    }

                    RenderSystem.disableBlend();
                    guiGraphics.pose().popPose();
                }

                this.minecraft.getProfiler().pop();
            }

            this.subtitleOverlay.render(guiGraphics);
            Scoreboard scoreboard = this.minecraft.level.getScoreboard();
            Objective objective = null;
            PlayerTeam playerTeam = scoreboard.getPlayersTeam(this.minecraft.player.getScoreboardName());
            if (playerTeam != null) {
                DisplaySlot displaySlot = DisplaySlot.teamColorToSlot(playerTeam.getColor());
                if (displaySlot != null) {
                    objective = scoreboard.getDisplayObjective(displaySlot);
                }
            }

            Objective objective2 = objective != null ? objective : scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR);
            if (objective2 != null) {
                this.displayScoreboardSidebar(guiGraphics, objective2);
            }

            RenderSystem.enableBlend();
            w = Mth.floor(this.minecraft.mouseHandler.xpos() * (double)window.getGuiScaledWidth() / (double)window.getScreenWidth());
            int y = Mth.floor(this.minecraft.mouseHandler.ypos() * (double)window.getGuiScaledHeight() / (double)window.getScreenHeight());
            this.minecraft.getProfiler().push("chat");
            this.chat.render(guiGraphics, this.tickCount, w, y);
            this.minecraft.getProfiler().pop();
            objective2 = scoreboard.getDisplayObjective(DisplaySlot.LIST);
            if (!this.minecraft.options.keyPlayerList.isDown() || this.minecraft.isLocalServer() && this.minecraft.player.connection.getListedOnlinePlayers().size() <= 1 && objective2 == null) {
                this.tabList.setVisible(false);
            } else {
                this.tabList.setVisible(true);
                this.tabList.render(guiGraphics, this.screenWidth, scoreboard, objective2);
            }

            this.renderSavingIndicator(guiGraphics);
        }

    }

    private void drawBackdrop(GuiGraphics guiGraphics, Font font, int i, int j, int k) {
        int l = this.minecraft.options.getBackgroundColor(0.0F);
        if (l != 0) {
            int m = -j / 2;
            int var10001 = m - 2;
            int var10002 = i - 2;
            int var10003 = m + j + 2;
            Objects.requireNonNull(font);
            guiGraphics.fill(var10001, var10002, var10003, i + 9 + 2, FastColor.ARGB32.multiply(l, k));
        }

    }

    private void renderCrosshair(GuiGraphics guiGraphics) {
        Options options = this.minecraft.options;
        if (options.getCameraType().isFirstPerson()) {
            if (this.minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR || this.canRenderCrosshairForSpectator(this.minecraft.hitResult)) {
                if (this.debugOverlay.showDebugScreen() && !this.minecraft.player.isReducedDebugInfo() && !(Boolean)options.reducedDebugInfo().get()) {
                    Camera camera = this.minecraft.gameRenderer.getMainCamera();
                    PoseStack poseStack = RenderSystem.getModelViewStack();
                    poseStack.pushPose();
                    poseStack.mulPoseMatrix(guiGraphics.pose().last().pose());
                    poseStack.translate((float)(this.screenWidth / 2), (float)(this.screenHeight / 2), 0.0F);
                    poseStack.mulPose(Axis.XN.rotationDegrees(camera.getXRot()));
                    poseStack.mulPose(Axis.YP.rotationDegrees(camera.getYRot()));
                    poseStack.scale(-1.0F, -1.0F, -1.0F);
                    RenderSystem.applyModelViewMatrix();
                    RenderSystem.renderCrosshair(10);
                    poseStack.popPose();
                    RenderSystem.applyModelViewMatrix();
                } else {
                    RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
                    int i = true;
                    guiGraphics.blitSprite(CROSSHAIR_SPRITE, (this.screenWidth - 15) / 2, (this.screenHeight - 15) / 2, 15, 15);
                    if (this.minecraft.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR) {
                        float f = this.minecraft.player.getAttackStrengthScale(0.0F);
                        boolean bl = false;
                        if (this.minecraft.crosshairPickEntity != null && this.minecraft.crosshairPickEntity instanceof LivingEntity && f >= 1.0F) {
                            bl = this.minecraft.player.getCurrentItemAttackStrengthDelay() > 5.0F;
                            bl &= this.minecraft.crosshairPickEntity.isAlive();
                        }

                        int j = this.screenHeight / 2 - 7 + 16;
                        int k = this.screenWidth / 2 - 8;
                        if (bl) {
                            guiGraphics.blitSprite(CROSSHAIR_ATTACK_INDICATOR_FULL_SPRITE, k, j, 16, 16);
                        } else if (f < 1.0F) {
                            int l = (int)(f * 17.0F);
                            guiGraphics.blitSprite(CROSSHAIR_ATTACK_INDICATOR_BACKGROUND_SPRITE, k, j, 16, 4);
                            guiGraphics.blitSprite(CROSSHAIR_ATTACK_INDICATOR_PROGRESS_SPRITE, 16, 4, 0, 0, k, j, l, 4);
                        }
                    }

                    RenderSystem.defaultBlendFunc();
                }

            }
        }
    }

    private boolean canRenderCrosshairForSpectator(HitResult hitResult) {
        if (hitResult == null) {
            return false;
        } else if (hitResult.getType() == HitResult.Type.ENTITY) {
            return ((EntityHitResult)hitResult).getEntity() instanceof MenuProvider;
        } else if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
            Level level = this.minecraft.level;
            return level.getBlockState(blockPos).getMenuProvider(level, blockPos) != null;
        } else {
            return false;
        }
    }

    protected void renderEffects(GuiGraphics guiGraphics) {
        Collection collection;
        label40: {
            collection = this.minecraft.player.getActiveEffects();
            if (!collection.isEmpty()) {
                Screen var4 = this.minecraft.screen;
                if (!(var4 instanceof EffectRenderingInventoryScreen)) {
                    break label40;
                }

                EffectRenderingInventoryScreen effectRenderingInventoryScreen = (EffectRenderingInventoryScreen)var4;
                if (!effectRenderingInventoryScreen.canSeeEffects()) {
                    break label40;
                }
            }

            return;
        }

        RenderSystem.enableBlend();
        int i = 0;
        int j = 0;
        MobEffectTextureManager mobEffectTextureManager = this.minecraft.getMobEffectTextures();
        List<Runnable> list = Lists.newArrayListWithExpectedSize(collection.size());
        Iterator var7 = Ordering.natural().reverse().sortedCopy(collection).iterator();

        while(var7.hasNext()) {
            MobEffectInstance mobEffectInstance = (MobEffectInstance)var7.next();
            MobEffect mobEffect = mobEffectInstance.getEffect();
            if (mobEffectInstance.showIcon()) {
                int k = this.screenWidth;
                int l = 1;
                if (this.minecraft.isDemo()) {
                    l += 15;
                }

                if (mobEffect.isBeneficial()) {
                    ++i;
                    k -= 25 * i;
                } else {
                    ++j;
                    k -= 25 * j;
                    l += 26;
                }

                float f = 1.0F;
                if (mobEffectInstance.isAmbient()) {
                    guiGraphics.blitSprite(EFFECT_BACKGROUND_AMBIENT_SPRITE, k, l, 24, 24);
                } else {
                    guiGraphics.blitSprite(EFFECT_BACKGROUND_SPRITE, k, l, 24, 24);
                    if (mobEffectInstance.endsWithin(200)) {
                        int m = mobEffectInstance.getDuration();
                        int n = 10 - m / 20;
                        f = Mth.clamp((float)m / 10.0F / 5.0F * 0.5F, 0.0F, 0.5F) + Mth.cos((float)m * 3.1415927F / 5.0F) * Mth.clamp((float)n / 10.0F * 0.25F, 0.0F, 0.25F);
                    }
                }

                TextureAtlasSprite textureAtlasSprite = mobEffectTextureManager.get(mobEffect);
                list.add(() -> {
                    guiGraphics.setColor(1.0F, 1.0F, 1.0F, f);
                    guiGraphics.blit(k + 3, l + 3, 0, 18, 18, textureAtlasSprite);
                    guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                });
            }
        }

        list.forEach(Runnable::run);
    }

    private void renderHotbar(float f, GuiGraphics guiGraphics) {
        Player player = this.getCameraPlayer();
        if (player != null) {
            ItemStack itemStack = player.getOffhandItem();
            HumanoidArm humanoidArm = player.getMainArm().getOpposite();
            int i = this.screenWidth / 2;
            int j = true;
            int k = true;
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, -90.0F);
            guiGraphics.blitSprite(HOTBAR_SPRITE, i - 91, this.screenHeight - 22, 182, 22);
            guiGraphics.blitSprite(HOTBAR_SELECTION_SPRITE, i - 91 - 1 + player.getInventory().selected * 20, this.screenHeight - 22 - 1, 24, 23);
            if (!itemStack.isEmpty()) {
                if (humanoidArm == HumanoidArm.LEFT) {
                    guiGraphics.blitSprite(HOTBAR_OFFHAND_LEFT_SPRITE, i - 91 - 29, this.screenHeight - 23, 29, 24);
                } else {
                    guiGraphics.blitSprite(HOTBAR_OFFHAND_RIGHT_SPRITE, i + 91, this.screenHeight - 23, 29, 24);
                }
            }

            guiGraphics.pose().popPose();
            int l = 1;

            int p;
            int q;
            int r;
            for(p = 0; p < 9; ++p) {
                q = i - 90 + p * 20 + 2;
                r = this.screenHeight - 16 - 3;
                this.renderSlot(guiGraphics, q, r, f, player, (ItemStack)player.getInventory().items.get(p), l++);
            }

            if (!itemStack.isEmpty()) {
                p = this.screenHeight - 16 - 3;
                if (humanoidArm == HumanoidArm.LEFT) {
                    this.renderSlot(guiGraphics, i - 91 - 26, p, f, player, itemStack, l++);
                } else {
                    this.renderSlot(guiGraphics, i + 91 + 10, p, f, player, itemStack, l++);
                }
            }

            RenderSystem.enableBlend();
            if (this.minecraft.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR) {
                float g = this.minecraft.player.getAttackStrengthScale(0.0F);
                if (g < 1.0F) {
                    q = this.screenHeight - 20;
                    r = i + 91 + 6;
                    if (humanoidArm == HumanoidArm.RIGHT) {
                        r = i - 91 - 22;
                    }

                    int s = (int)(g * 19.0F);
                    guiGraphics.blitSprite(HOTBAR_ATTACK_INDICATOR_BACKGROUND_SPRITE, r, q, 18, 18);
                    guiGraphics.blitSprite(HOTBAR_ATTACK_INDICATOR_PROGRESS_SPRITE, 18, 18, 0, 18 - s, r, q + 18 - s, 18, s);
                }
            }

            RenderSystem.disableBlend();
        }
    }

    public void renderJumpMeter(PlayerRideableJumping playerRideableJumping, GuiGraphics guiGraphics, int i) {
        this.minecraft.getProfiler().push("jumpBar");
        float f = this.minecraft.player.getJumpRidingScale();
        int j = true;
        int k = (int)(f * 183.0F);
        int l = this.screenHeight - 32 + 3;
        guiGraphics.blitSprite(JUMP_BAR_BACKGROUND_SPRITE, i, l, 182, 5);
        if (playerRideableJumping.getJumpCooldown() > 0) {
            guiGraphics.blitSprite(JUMP_BAR_COOLDOWN_SPRITE, i, l, 182, 5);
        } else if (k > 0) {
            guiGraphics.blitSprite(JUMP_BAR_PROGRESS_SPRITE, 182, 5, 0, 0, i, l, k, 5);
        }

        this.minecraft.getProfiler().pop();
    }

    public void renderExperienceBar(GuiGraphics guiGraphics, int i) {
        this.minecraft.getProfiler().push("expBar");
        int j = this.minecraft.player.getXpNeededForNextLevel();
        int n;
        int o;
        if (j > 0) {
            int k = true;
            n = (int)(this.minecraft.player.experienceProgress * 183.0F);
            o = this.screenHeight - 32 + 3;
            guiGraphics.blitSprite(EXPERIENCE_BAR_BACKGROUND_SPRITE, i, o, 182, 5);
            if (n > 0) {
                guiGraphics.blitSprite(EXPERIENCE_BAR_PROGRESS_SPRITE, 182, 5, 0, 0, i, o, n, 5);
            }
        }

        this.minecraft.getProfiler().pop();
        if (this.minecraft.player.experienceLevel > 0) {
            this.minecraft.getProfiler().push("expLevel");
            String string = "" + this.minecraft.player.experienceLevel;
            n = (this.screenWidth - this.getFont().width(string)) / 2;
            o = this.screenHeight - 31 - 4;
            guiGraphics.drawString(this.getFont(), (String)string, n + 1, o, 0, false);
            guiGraphics.drawString(this.getFont(), (String)string, n - 1, o, 0, false);
            guiGraphics.drawString(this.getFont(), (String)string, n, o + 1, 0, false);
            guiGraphics.drawString(this.getFont(), (String)string, n, o - 1, 0, false);
            guiGraphics.drawString(this.getFont(), string, n, o, 8453920, false);
            this.minecraft.getProfiler().pop();
        }

    }

    public void renderSelectedItemName(GuiGraphics guiGraphics) {
        this.minecraft.getProfiler().push("selectedItemName");
        if (this.toolHighlightTimer > 0 && !this.lastToolHighlight.isEmpty()) {
            MutableComponent mutableComponent = Component.empty().append(this.lastToolHighlight.getHoverName()).withStyle(this.lastToolHighlight.getRarity().color);
            if (this.lastToolHighlight.hasCustomHoverName()) {
                mutableComponent.withStyle(ChatFormatting.ITALIC);
            }

            int i = this.getFont().width((FormattedText)mutableComponent);
            int j = (this.screenWidth - i) / 2;
            int k = this.screenHeight - 59;
            if (!this.minecraft.gameMode.canHurtPlayer()) {
                k += 14;
            }

            int l = (int)((float)this.toolHighlightTimer * 256.0F / 10.0F);
            if (l > 255) {
                l = 255;
            }

            if (l > 0) {
                int var10001 = j - 2;
                int var10002 = k - 2;
                int var10003 = j + i + 2;
                Objects.requireNonNull(this.getFont());
                guiGraphics.fill(var10001, var10002, var10003, k + 9 + 2, this.minecraft.options.getBackgroundColor(0));
                guiGraphics.drawString(this.getFont(), (Component)mutableComponent, j, k, 16777215 + (l << 24));
            }
        }

        this.minecraft.getProfiler().pop();
    }

    public void renderDemoOverlay(GuiGraphics guiGraphics) {
        this.minecraft.getProfiler().push("demo");
        Object component2;
        if (this.minecraft.level.getGameTime() >= 120500L) {
            component2 = DEMO_EXPIRED_TEXT;
        } else {
            component2 = Component.translatable("demo.remainingTime", StringUtil.formatTickDuration((int)(120500L - this.minecraft.level.getGameTime())));
        }

        int i = this.getFont().width((FormattedText)component2);
        guiGraphics.drawString(this.getFont(), (Component)component2, this.screenWidth - i - 10, 5, 16777215);
        this.minecraft.getProfiler().pop();
    }

    private void displayScoreboardSidebar(GuiGraphics guiGraphics, Objective objective) {
        Scoreboard scoreboard = objective.getScoreboard();
        Collection<Score> collection = scoreboard.getPlayerScores(objective);
        List<Score> list = (List)collection.stream().filter((scorex) -> {
            return scorex.getOwner() != null && !scorex.getOwner().startsWith("#");
        }).collect(Collectors.toList());
        Object collection;
        if (list.size() > 15) {
            collection = Lists.newArrayList(Iterables.skip(list, collection.size() - 15));
        } else {
            collection = list;
        }

        List<Pair<Score, Component>> list2 = Lists.newArrayListWithCapacity(((Collection)collection).size());
        Component component = objective.getDisplayName();
        int i = this.getFont().width((FormattedText)component);
        int j = i;
        int k = this.getFont().width(": ");

        Score score;
        MutableComponent component2;
        for(Iterator var11 = ((Collection)collection).iterator(); var11.hasNext(); j = Math.max(j, this.getFont().width((FormattedText)component2) + k + this.getFont().width(Integer.toString(score.getScore())))) {
            score = (Score)var11.next();
            PlayerTeam playerTeam = scoreboard.getPlayersTeam(score.getOwner());
            component2 = PlayerTeam.formatNameForTeam(playerTeam, Component.literal(score.getOwner()));
            list2.add(Pair.of(score, component2));
        }

        int var10000 = ((Collection)collection).size();
        Objects.requireNonNull(this.getFont());
        int l = var10000 * 9;
        int m = this.screenHeight / 2 + l / 3;
        int n = true;
        int o = this.screenWidth - j - 3;
        int p = 0;
        int q = this.minecraft.options.getBackgroundColor(0.3F);
        int r = this.minecraft.options.getBackgroundColor(0.4F);
        Iterator var18 = list2.iterator();

        while(var18.hasNext()) {
            Pair<Score, Component> pair = (Pair)var18.next();
            ++p;
            Score score2 = (Score)pair.getFirst();
            Component component3 = (Component)pair.getSecond();
            ChatFormatting var31 = ChatFormatting.RED;
            String string = "" + var31 + score2.getScore();
            Objects.requireNonNull(this.getFont());
            int t = m - p * 9;
            int u = this.screenWidth - 3 + 2;
            int var10001 = o - 2;
            Objects.requireNonNull(this.getFont());
            guiGraphics.fill(var10001, t, u, t + 9, q);
            guiGraphics.drawString(this.getFont(), (Component)component3, o, t, -1, false);
            guiGraphics.drawString(this.getFont(), (String)string, u - this.getFont().width(string), t, -1, false);
            if (p == ((Collection)collection).size()) {
                var10001 = o - 2;
                Objects.requireNonNull(this.getFont());
                guiGraphics.fill(var10001, t - 9 - 1, u, t - 1, r);
                guiGraphics.fill(o - 2, t - 1, u, t, q);
                Font var32 = this.getFont();
                int var10003 = o + j / 2 - i / 2;
                Objects.requireNonNull(this.getFont());
                guiGraphics.drawString(var32, (Component)component, var10003, t - 9, -1, false);
            }
        }

    }

    private Player getCameraPlayer() {
        return !(this.minecraft.getCameraEntity() instanceof Player) ? null : (Player)this.minecraft.getCameraEntity();
    }

    private LivingEntity getPlayerVehicleWithHealth() {
        Player player = this.getCameraPlayer();
        if (player != null) {
            Entity entity = player.getVehicle();
            if (entity == null) {
                return null;
            }

            if (entity instanceof LivingEntity) {
                return (LivingEntity)entity;
            }
        }

        return null;
    }

    private int getVehicleMaxHearts(LivingEntity livingEntity) {
        if (livingEntity != null && livingEntity.showVehicleHealth()) {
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

    private int getVisibleVehicleHeartRows(int i) {
        return (int)Math.ceil((double)i / 10.0);
    }

    private void renderPlayerHealth(GuiGraphics guiGraphics) {
        Player player = this.getCameraPlayer();
        if (player != null) {
            int i = Mth.ceil(player.getHealth());
            boolean bl = this.healthBlinkTime > (long)this.tickCount && (this.healthBlinkTime - (long)this.tickCount) / 3L % 2L == 1L;
            long l = Util.getMillis();
            if (i < this.lastHealth && player.invulnerableTime > 0) {
                this.lastHealthTime = l;
                this.healthBlinkTime = (long)(this.tickCount + 20);
            } else if (i > this.lastHealth && player.invulnerableTime > 0) {
                this.lastHealthTime = l;
                this.healthBlinkTime = (long)(this.tickCount + 10);
            }

            if (l - this.lastHealthTime > 1000L) {
                this.lastHealth = i;
                this.displayHealth = i;
                this.lastHealthTime = l;
            }

            this.lastHealth = i;
            int j = this.displayHealth;
            this.random.setSeed((long)(this.tickCount * 312871));
            FoodData foodData = player.getFoodData();
            int k = foodData.getFoodLevel();
            int m = this.screenWidth / 2 - 91;
            int n = this.screenWidth / 2 + 91;
            int o = this.screenHeight - 39;
            float f = Math.max((float)player.getAttributeValue(Attributes.MAX_HEALTH), (float)Math.max(j, i));
            int p = Mth.ceil(player.getAbsorptionAmount());
            int q = Mth.ceil((f + (float)p) / 2.0F / 10.0F);
            int r = Math.max(10 - (q - 2), 3);
            int s = o - (q - 1) * r - 10;
            int t = o - 10;
            int u = player.getArmorValue();
            int v = -1;
            if (player.hasEffect(MobEffects.REGENERATION)) {
                v = this.tickCount % Mth.ceil(f + 5.0F);
            }

            this.minecraft.getProfiler().push("armor");

            int x;
            for(int w = 0; w < 10; ++w) {
                if (u > 0) {
                    x = m + w * 8;
                    if (w * 2 + 1 < u) {
                        guiGraphics.blitSprite(ARMOR_FULL_SPRITE, x, s, 9, 9);
                    }

                    if (w * 2 + 1 == u) {
                        guiGraphics.blitSprite(ARMOR_HALF_SPRITE, x, s, 9, 9);
                    }

                    if (w * 2 + 1 > u) {
                        guiGraphics.blitSprite(ARMOR_EMPTY_SPRITE, x, s, 9, 9);
                    }
                }
            }

            this.minecraft.getProfiler().popPush("health");
            this.renderHearts(guiGraphics, player, m, o, r, v, f, i, j, p, bl);
            LivingEntity livingEntity = this.getPlayerVehicleWithHealth();
            x = this.getVehicleMaxHearts(livingEntity);
            int z;
            int ab;
            int bb;
            if (x == 0) {
                this.minecraft.getProfiler().popPush("food");

                for(z = 0; z < 10; ++z) {
                    ab = o;
                    ResourceLocation resourceLocation4;
                    ResourceLocation resourceLocation5;
                    ResourceLocation resourceLocation6;
                    if (player.hasEffect(MobEffects.HUNGER)) {
                        resourceLocation4 = FOOD_EMPTY_HUNGER_SPRITE;
                        resourceLocation5 = FOOD_HALF_HUNGER_SPRITE;
                        resourceLocation6 = FOOD_FULL_HUNGER_SPRITE;
                    } else {
                        resourceLocation4 = FOOD_EMPTY_SPRITE;
                        resourceLocation5 = FOOD_HALF_SPRITE;
                        resourceLocation6 = FOOD_FULL_SPRITE;
                    }

                    if (player.getFoodData().getSaturationLevel() <= 0.0F && this.tickCount % (k * 3 + 1) == 0) {
                        ab = o + (this.random.nextInt(3) - 1);
                    }

                    bb = n - z * 8 - 9;
                    guiGraphics.blitSprite(resourceLocation4, bb, ab, 9, 9);
                    if (z * 2 + 1 < k) {
                        guiGraphics.blitSprite(resourceLocation6, bb, ab, 9, 9);
                    }

                    if (z * 2 + 1 == k) {
                        guiGraphics.blitSprite(resourceLocation5, bb, ab, 9, 9);
                    }
                }

                t -= 10;
            }

            this.minecraft.getProfiler().popPush("air");
            z = player.getMaxAirSupply();
            ab = Math.min(player.getAirSupply(), z);
            if (player.isEyeInFluid(FluidTags.WATER) || ab < z) {
                int eb = this.getVisibleVehicleHeartRows(x) - 1;
                t -= eb * 10;
                int fb = Mth.ceil((double)(ab - 2) * 10.0 / (double)z);
                int gb = Mth.ceil((double)ab * 10.0 / (double)z) - fb;

                for(bb = 0; bb < fb + gb; ++bb) {
                    if (bb < fb) {
                        guiGraphics.blitSprite(AIR_SPRITE, n - bb * 8 - 9, t, 9, 9);
                    } else {
                        guiGraphics.blitSprite(AIR_BURSTING_SPRITE, n - bb * 8 - 9, t, 9, 9);
                    }
                }
            }

            this.minecraft.getProfiler().pop();
        }
    }

    private void renderHearts(GuiGraphics guiGraphics, Player player, int i, int j, int k, int l, float f, int m, int n, int o, boolean bl) {
        HeartType heartType = Gui.HeartType.forPlayer(player);
        boolean bl2 = player.level().getLevelData().isHardcore();
        int p = Mth.ceil((double)f / 2.0);
        int q = Mth.ceil((double)o / 2.0);
        int r = p * 2;

        for(int s = p + q - 1; s >= 0; --s) {
            int t = s / 10;
            int u = s % 10;
            int v = i + u * 8;
            int w = j - t * k;
            if (m + o <= 4) {
                w += this.random.nextInt(2);
            }

            if (s < p && s == l) {
                w -= 2;
            }

            this.renderHeart(guiGraphics, Gui.HeartType.CONTAINER, v, w, bl2, bl, false);
            int x = s * 2;
            boolean bl3 = s >= p;
            if (bl3) {
                int y = x - r;
                if (y < o) {
                    boolean bl4 = y + 1 == o;
                    this.renderHeart(guiGraphics, heartType == Gui.HeartType.WITHERED ? heartType : Gui.HeartType.ABSORBING, v, w, bl2, false, bl4);
                }
            }

            boolean bl6;
            if (bl && x < n) {
                bl6 = x + 1 == n;
                this.renderHeart(guiGraphics, heartType, v, w, bl2, true, bl6);
            }

            if (x < m) {
                bl6 = x + 1 == m;
                this.renderHeart(guiGraphics, heartType, v, w, bl2, false, bl6);
            }
        }

    }

    private void renderHeart(GuiGraphics guiGraphics, HeartType heartType, int i, int j, boolean bl, boolean bl2, boolean bl3) {
        guiGraphics.blitSprite(heartType.getSprite(bl, bl3, bl2), i, j, 9, 9);
    }

    private void renderVehicleHealth(GuiGraphics guiGraphics) {
        LivingEntity livingEntity = this.getPlayerVehicleWithHealth();
        if (livingEntity != null) {
            int i = this.getVehicleMaxHearts(livingEntity);
            if (i != 0) {
                int j = (int)Math.ceil((double)livingEntity.getHealth());
                this.minecraft.getProfiler().popPush("mountHealth");
                int k = this.screenHeight - 39;
                int l = this.screenWidth / 2 + 91;
                int m = k;

                for(int n = 0; i > 0; n += 20) {
                    int o = Math.min(i, 10);
                    i -= o;

                    for(int p = 0; p < o; ++p) {
                        int q = l - p * 8 - 9;
                        guiGraphics.blitSprite(HEART_VEHICLE_CONTAINER_SPRITE, q, m, 9, 9);
                        if (p * 2 + 1 + n < j) {
                            guiGraphics.blitSprite(HEART_VEHICLE_FULL_SPRITE, q, m, 9, 9);
                        }

                        if (p * 2 + 1 + n == j) {
                            guiGraphics.blitSprite(HEART_VEHICLE_HALF_SPRITE, q, m, 9, 9);
                        }
                    }

                    m -= 10;
                }

            }
        }
    }

    private void renderTextureOverlay(GuiGraphics guiGraphics, ResourceLocation resourceLocation, float f) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, f);
        guiGraphics.blit(resourceLocation, 0, 0, -90, 0.0F, 0.0F, this.screenWidth, this.screenHeight, this.screenWidth, this.screenHeight);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderSpyglassOverlay(GuiGraphics guiGraphics, float f) {
        float g = (float)Math.min(this.screenWidth, this.screenHeight);
        float i = Math.min((float)this.screenWidth / g, (float)this.screenHeight / g) * f;
        int j = Mth.floor(g * i);
        int k = Mth.floor(g * i);
        int l = (this.screenWidth - j) / 2;
        int m = (this.screenHeight - k) / 2;
        int n = l + j;
        int o = m + k;
        guiGraphics.blit(SPYGLASS_SCOPE_LOCATION, l, m, -90, 0.0F, 0.0F, j, k, j, k);
        guiGraphics.fill(RenderType.guiOverlay(), 0, o, this.screenWidth, this.screenHeight, -90, -16777216);
        guiGraphics.fill(RenderType.guiOverlay(), 0, 0, this.screenWidth, m, -90, -16777216);
        guiGraphics.fill(RenderType.guiOverlay(), 0, m, l, o, -90, -16777216);
        guiGraphics.fill(RenderType.guiOverlay(), n, m, this.screenWidth, o, -90, -16777216);
    }

    private void updateVignetteBrightness(Entity entity) {
        if (entity != null) {
            BlockPos blockPos = BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ());
            float f = LightTexture.getBrightness(entity.level().dimensionType(), entity.level().getMaxLocalRawBrightness(blockPos));
            float g = Mth.clamp(1.0F - f, 0.0F, 1.0F);
            this.vignetteBrightness += (g - this.vignetteBrightness) * 0.01F;
        }
    }

    private void renderVignette(GuiGraphics guiGraphics, Entity entity) {
        WorldBorder worldBorder = this.minecraft.level.getWorldBorder();
        float f = (float)worldBorder.getDistanceToBorder(entity);
        double d = Math.min(worldBorder.getLerpSpeed() * (double)worldBorder.getWarningTime() * 1000.0, Math.abs(worldBorder.getLerpTarget() - worldBorder.getSize()));
        double e = Math.max((double)worldBorder.getWarningBlocks(), d);
        if ((double)f < e) {
            f = 1.0F - (float)((double)f / e);
        } else {
            f = 0.0F;
        }

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        if (f > 0.0F) {
            f = Mth.clamp(f, 0.0F, 1.0F);
            guiGraphics.setColor(0.0F, f, f, 1.0F);
        } else {
            float g = this.vignetteBrightness;
            g = Mth.clamp(g, 0.0F, 1.0F);
            guiGraphics.setColor(g, g, g, 1.0F);
        }

        guiGraphics.blit(VIGNETTE_LOCATION, 0, 0, -90, 0.0F, 0.0F, this.screenWidth, this.screenHeight, this.screenWidth, this.screenHeight);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
    }

    private void renderPortalOverlay(GuiGraphics guiGraphics, float f) {
        if (f < 1.0F) {
            f *= f;
            f *= f;
            f = f * 0.8F + 0.2F;
        }

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, f);
        TextureAtlasSprite textureAtlasSprite = this.minecraft.getBlockRenderer().getBlockModelShaper().getParticleIcon(Blocks.NETHER_PORTAL.defaultBlockState());
        guiGraphics.blit(0, 0, -90, this.screenWidth, this.screenHeight, textureAtlasSprite);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderSlot(GuiGraphics guiGraphics, int i, int j, float f, Player player, ItemStack itemStack, int k) {
        if (!itemStack.isEmpty()) {
            float g = (float)itemStack.getPopTime() - f;
            if (g > 0.0F) {
                float h = 1.0F + g / 5.0F;
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate((float)(i + 8), (float)(j + 12), 0.0F);
                guiGraphics.pose().scale(1.0F / h, (h + 1.0F) / 2.0F, 1.0F);
                guiGraphics.pose().translate((float)(-(i + 8)), (float)(-(j + 12)), 0.0F);
            }

            guiGraphics.renderItem(player, itemStack, i, j, k);
            if (g > 0.0F) {
                guiGraphics.pose().popPose();
            }

            guiGraphics.renderItemDecorations(this.minecraft.font, itemStack, i, j);
        }
    }

    public void tick(boolean bl) {
        this.tickAutosaveIndicator();
        if (!bl) {
            this.tick();
        }

    }

    private void tick() {
        if (this.overlayMessageTime > 0) {
            --this.overlayMessageTime;
        }

        if (this.titleTime > 0) {
            --this.titleTime;
            if (this.titleTime <= 0) {
                this.title = null;
                this.subtitle = null;
            }
        }

        ++this.tickCount;
        Entity entity = this.minecraft.getCameraEntity();
        if (entity != null) {
            this.updateVignetteBrightness(entity);
        }

        if (this.minecraft.player != null) {
            ItemStack itemStack = this.minecraft.player.getInventory().getSelected();
            if (itemStack.isEmpty()) {
                this.toolHighlightTimer = 0;
            } else if (!this.lastToolHighlight.isEmpty() && itemStack.is(this.lastToolHighlight.getItem()) && itemStack.getHoverName().equals(this.lastToolHighlight.getHoverName())) {
                if (this.toolHighlightTimer > 0) {
                    --this.toolHighlightTimer;
                }
            } else {
                this.toolHighlightTimer = (int)(40.0 * (Double)this.minecraft.options.notificationDisplayTime().get());
            }

            this.lastToolHighlight = itemStack;
        }

        this.chat.tick();
    }

    private void tickAutosaveIndicator() {
        MinecraftServer minecraftServer = this.minecraft.getSingleplayerServer();
        boolean bl = minecraftServer != null && minecraftServer.isCurrentlySaving();
        this.lastAutosaveIndicatorValue = this.autosaveIndicatorValue;
        this.autosaveIndicatorValue = Mth.lerp(0.2F, this.autosaveIndicatorValue, bl ? 1.0F : 0.0F);
    }

    public void setNowPlaying(Component component) {
        Component component2 = Component.translatable("record.nowPlaying", component);
        this.setOverlayMessage(component2, true);
        this.minecraft.getNarrator().sayNow((Component)component2);
    }

    public void setOverlayMessage(Component component, boolean bl) {
        this.setChatDisabledByPlayerShown(false);
        this.overlayMessageString = component;
        this.overlayMessageTime = 60;
        this.animateOverlayMessageColor = bl;
    }

    public void setChatDisabledByPlayerShown(boolean bl) {
        this.chatDisabledByPlayerShown = bl;
    }

    public boolean isShowingChatDisabledByPlayer() {
        return this.chatDisabledByPlayerShown && this.overlayMessageTime > 0;
    }

    public void setTimes(int i, int j, int k) {
        if (i >= 0) {
            this.titleFadeInTime = i;
        }

        if (j >= 0) {
            this.titleStayTime = j;
        }

        if (k >= 0) {
            this.titleFadeOutTime = k;
        }

        if (this.titleTime > 0) {
            this.titleTime = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime;
        }

    }

    public void setSubtitle(Component component) {
        this.subtitle = component;
    }

    public void setTitle(Component component) {
        this.title = component;
        this.titleTime = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime;
    }

    public void clear() {
        this.title = null;
        this.subtitle = null;
        this.titleTime = 0;
    }

    public ChatComponent getChat() {
        return this.chat;
    }

    public int getGuiTicks() {
        return this.tickCount;
    }

    public Font getFont() {
        return this.minecraft.font;
    }

    public SpectatorGui getSpectatorGui() {
        return this.spectatorGui;
    }

    public PlayerTabOverlay getTabList() {
        return this.tabList;
    }

    public void onDisconnected() {
        this.tabList.reset();
        this.bossOverlay.reset();
        this.minecraft.getToasts().clear();
        this.debugOverlay.reset();
        this.chat.clearMessages(true);
    }

    public BossHealthOverlay getBossOverlay() {
        return this.bossOverlay;
    }

    public DebugScreenOverlay getDebugOverlay() {
        return this.debugOverlay;
    }

    public void clearCache() {
        this.debugOverlay.clearChunkCache();
    }

    private void renderSavingIndicator(GuiGraphics guiGraphics) {
        if ((Boolean)this.minecraft.options.showAutosaveIndicator().get() && (this.autosaveIndicatorValue > 0.0F || this.lastAutosaveIndicatorValue > 0.0F)) {
            int i = Mth.floor(255.0F * Mth.clamp(Mth.lerp(this.minecraft.getFrameTime(), this.lastAutosaveIndicatorValue, this.autosaveIndicatorValue), 0.0F, 1.0F));
            if (i > 8) {
                Font font = this.getFont();
                int j = font.width((FormattedText)SAVING_TEXT);
                int k = 16777215 | i << 24 & -16777216;
                guiGraphics.drawString(font, SAVING_TEXT, this.screenWidth - j - 10, this.screenHeight - 15, k);
            }
        }

    }

    @Environment(EnvType.CLIENT)
    static enum HeartType {
        CONTAINER(new ResourceLocation("hud/heart/container"), new ResourceLocation("hud/heart/container_blinking"), new ResourceLocation("hud/heart/container"), new ResourceLocation("hud/heart/container_blinking"), new ResourceLocation("hud/heart/container_hardcore"), new ResourceLocation("hud/heart/container_hardcore_blinking"), new ResourceLocation("hud/heart/container_hardcore"), new ResourceLocation("hud/heart/container_hardcore_blinking")),
        NORMAL(new ResourceLocation("hud/heart/full"), new ResourceLocation("hud/heart/full_blinking"), new ResourceLocation("hud/heart/half"), new ResourceLocation("hud/heart/half_blinking"), new ResourceLocation("hud/heart/hardcore_full"), new ResourceLocation("hud/heart/hardcore_full_blinking"), new ResourceLocation("hud/heart/hardcore_half"), new ResourceLocation("hud/heart/hardcore_half_blinking")),
        POISIONED(new ResourceLocation("hud/heart/poisoned_full"), new ResourceLocation("hud/heart/poisoned_full_blinking"), new ResourceLocation("hud/heart/poisoned_half"), new ResourceLocation("hud/heart/poisoned_half_blinking"), new ResourceLocation("hud/heart/poisoned_hardcore_full"), new ResourceLocation("hud/heart/poisoned_hardcore_full_blinking"), new ResourceLocation("hud/heart/poisoned_hardcore_half"), new ResourceLocation("hud/heart/poisoned_hardcore_half_blinking")),
        WITHERED(new ResourceLocation("hud/heart/withered_full"), new ResourceLocation("hud/heart/withered_full_blinking"), new ResourceLocation("hud/heart/withered_half"), new ResourceLocation("hud/heart/withered_half_blinking"), new ResourceLocation("hud/heart/withered_hardcore_full"), new ResourceLocation("hud/heart/withered_hardcore_full_blinking"), new ResourceLocation("hud/heart/withered_hardcore_half"), new ResourceLocation("hud/heart/withered_hardcore_half_blinking")),
        ABSORBING(new ResourceLocation("hud/heart/absorbing_full"), new ResourceLocation("hud/heart/absorbing_full_blinking"), new ResourceLocation("hud/heart/absorbing_half"), new ResourceLocation("hud/heart/absorbing_half_blinking"), new ResourceLocation("hud/heart/absorbing_hardcore_full"), new ResourceLocation("hud/heart/absorbing_hardcore_full_blinking"), new ResourceLocation("hud/heart/absorbing_hardcore_half"), new ResourceLocation("hud/heart/absorbing_hardcore_half_blinking")),
        FROZEN(new ResourceLocation("hud/heart/frozen_full"), new ResourceLocation("hud/heart/frozen_full_blinking"), new ResourceLocation("hud/heart/frozen_half"), new ResourceLocation("hud/heart/frozen_half_blinking"), new ResourceLocation("hud/heart/frozen_hardcore_full"), new ResourceLocation("hud/heart/frozen_hardcore_full_blinking"), new ResourceLocation("hud/heart/frozen_hardcore_half"), new ResourceLocation("hud/heart/frozen_hardcore_half_blinking"));

        private final ResourceLocation full;
        private final ResourceLocation fullBlinking;
        private final ResourceLocation half;
        private final ResourceLocation halfBlinking;
        private final ResourceLocation hardcoreFull;
        private final ResourceLocation hardcoreFullBlinking;
        private final ResourceLocation hardcoreHalf;
        private final ResourceLocation hardcoreHalfBlinking;

        private HeartType(ResourceLocation resourceLocation, ResourceLocation resourceLocation2, ResourceLocation resourceLocation3, ResourceLocation resourceLocation4, ResourceLocation resourceLocation5, ResourceLocation resourceLocation6, ResourceLocation resourceLocation7, ResourceLocation resourceLocation8) {
            this.full = resourceLocation;
            this.fullBlinking = resourceLocation2;
            this.half = resourceLocation3;
            this.halfBlinking = resourceLocation4;
            this.hardcoreFull = resourceLocation5;
            this.hardcoreFullBlinking = resourceLocation6;
            this.hardcoreHalf = resourceLocation7;
            this.hardcoreHalfBlinking = resourceLocation8;
        }

        public ResourceLocation getSprite(boolean bl, boolean bl2, boolean bl3) {
            if (!bl) {
                if (bl2) {
                    return bl3 ? this.halfBlinking : this.half;
                } else {
                    return bl3 ? this.fullBlinking : this.full;
                }
            } else if (bl2) {
                return bl3 ? this.hardcoreHalfBlinking : this.hardcoreHalf;
            } else {
                return bl3 ? this.hardcoreFullBlinking : this.hardcoreFull;
            }
        }

        static HeartType forPlayer(Player player) {
            HeartType heartType4;
            if (player.hasEffect(MobEffects.POISON)) {
                heartType4 = POISIONED;
            } else if (player.hasEffect(MobEffects.WITHER)) {
                heartType4 = WITHERED;
            } else if (player.isFullyFrozen()) {
                heartType4 = FROZEN;
            } else {
                heartType4 = NORMAL;
            }

            return heartType4;
        }
    }
}

