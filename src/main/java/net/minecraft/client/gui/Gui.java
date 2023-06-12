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
import java.util.List;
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
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;

@Environment(EnvType.CLIENT)
public class Gui {
    private static final ResourceLocation VIGNETTE_LOCATION = new ResourceLocation("textures/misc/vignette.png");
    private static final ResourceLocation WIDGETS_LOCATION = new ResourceLocation("textures/gui/widgets.png");
    private static final ResourceLocation PUMPKIN_BLUR_LOCATION = new ResourceLocation("textures/misc/pumpkinblur.png");
    private static final ResourceLocation SPYGLASS_SCOPE_LOCATION = new ResourceLocation("textures/misc/spyglass_scope.png");
    private static final ResourceLocation POWDER_SNOW_OUTLINE_LOCATION = new ResourceLocation("textures/misc/powder_snow_outline.png");
    private static final ResourceLocation GUI_ICONS_LOCATION = new ResourceLocation("textures/gui/icons.png");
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
    private ItemStack lastToolHighlight = ItemStack.EMPTY;
    private final DebugScreenOverlay debugScreen;
    private final SubtitleOverlay subtitleOverlay;
    /**
     * The spectator GUI for this in-game GUI instance
     */
    private final SpectatorGui spectatorGui;
    private final PlayerTabOverlay tabList;
    private final BossHealthOverlay bossOverlay;
    /**
     * A timer for the current title and subtitle displayed
     */
    private int titleTime;
    /**
     * The current title displayed
     */
    @Nullable
    private Component title;
    /**
     * The current sub-title displayed
     */
    @Nullable
    private Component subtitle;
    /**
     * The time that the title take to fade in
     */
    private int titleFadeInTime;
    /**
     * The time that the title is display
     */
    private int titleStayTime;
    /**
     * The time that the title take to fade out
     */
    private int titleFadeOutTime;
    private int lastHealth;
    private int displayHealth;
    /**
     * The last recorded system time
     */
    private long lastHealthTime;
    /**
     * Used with updateCounter to make the heart bar flash
     */
    private long healthBlinkTime;
    private int screenWidth;
    private int screenHeight;
    private float autosaveIndicatorValue;
    private float lastAutosaveIndicatorValue;
    private float scopeScale;

    public Gui(Minecraft minecraft, ItemRenderer itemRenderer) {
        this.minecraft = minecraft;
        this.itemRenderer = itemRenderer;
        this.debugScreen = new DebugScreenOverlay(minecraft);
        this.spectatorGui = new SpectatorGui(minecraft);
        this.chat = new ChatComponent(minecraft);
        this.tabList = new PlayerTabOverlay(minecraft, this);
        this.bossOverlay = new BossHealthOverlay(minecraft);
        this.subtitleOverlay = new SubtitleOverlay(minecraft);
        this.resetTitleTimes();
    }

    /**
     * Set the different times for the titles to their default values
     */
    public void resetTitleTimes() {
        this.titleFadeInTime = 10;
        this.titleStayTime = 70;
        this.titleFadeOutTime = 20;
    }

    /**
     * Renders the GUI using the provided GuiGraphics object and partial tick value.
     * 
     * @param guiGraphics the GuiGraphics object used for rendering.
     * @param partialTick the partial tick value for smooth animations.
     */
    public void render(GuiGraphics guiGraphics, float partialTick) {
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

        float f = this.minecraft.getDeltaFrameTime();
        this.scopeScale = Mth.lerp(0.5F * f, this.scopeScale, 1.125F);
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

        float g = Mth.lerp(partialTick, this.minecraft.player.oSpinningEffectIntensity, this.minecraft.player.spinningEffectIntensity);
        if (g > 0.0F && !this.minecraft.player.hasEffect(MobEffects.CONFUSION)) {
            this.renderPortalOverlay(guiGraphics, g);
        }

        if (this.minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) {
            this.spectatorGui.renderHotbar(guiGraphics);
        } else if (!this.minecraft.options.hideGui) {
            this.renderHotbar(partialTick, guiGraphics);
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

        if (this.minecraft.player.getSleepTimer() > 0) {
            this.minecraft.getProfiler().push("sleep");
            float h = this.minecraft.player.getSleepTimer();
            float j = h / 100.0F;
            if (j > 1.0F) {
                j = 1.0F - (h - 100.0F) / 10.0F;
            }

            int k = (int)(220.0F * j) << 24 | 1052704;
            guiGraphics.fill(RenderType.guiOverlay(), 0, 0, this.screenWidth, this.screenHeight, k);
            this.minecraft.getProfiler().pop();
        }

        if (this.minecraft.isDemo()) {
            this.renderDemoOverlay(guiGraphics);
        }

        this.renderEffects(guiGraphics);
        if (this.minecraft.options.renderDebug) {
            this.debugScreen.render(guiGraphics);
        }

        if (!this.minecraft.options.hideGui) {
            if (this.overlayMessageString != null && this.overlayMessageTime > 0) {
                this.minecraft.getProfiler().push("overlayMessage");
                float l = this.overlayMessageTime - partialTick;
                int m = (int)(l * 255.0F / 20.0F);
                if (m > 255) {
                    m = 255;
                }

                if (m > 8) {
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate(this.screenWidth / 2, this.screenHeight - 68, 0.0F);
                    int n = 16777215;
                    if (this.animateOverlayMessageColor) {
                        n = Mth.hsvToRgb(l / 50.0F, 0.7F, 0.6F) & 16777215;
                    }

                    int o = m << 24 & 0xFF000000;
                    int p = font.width(this.overlayMessageString);
                    this.drawBackdrop(guiGraphics, font, -4, p, 16777215 | o);
                    guiGraphics.drawString(font, this.overlayMessageString, -p / 2, -4, n | o);
                    guiGraphics.pose().popPose();
                }

                this.minecraft.getProfiler().pop();
            }

            if (this.title != null && this.titleTime > 0) {
                this.minecraft.getProfiler().push("titleAndSubtitle");
                float q = this.titleTime - partialTick;
                int r = 255;
                if (this.titleTime > this.titleFadeOutTime + this.titleStayTime) {
                    float s = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime - q;
                    r = (int)(s * 255.0F / this.titleFadeInTime);
                }

                if (this.titleTime <= this.titleFadeOutTime) {
                    r = (int)(q * 255.0F / this.titleFadeOutTime);
                }

                r = Mth.clamp(r, 0, 255);
                if (r > 8) {
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().translate(this.screenWidth / 2, this.screenHeight / 2, 0.0F);
                    RenderSystem.enableBlend();
                    guiGraphics.pose().pushPose();
                    guiGraphics.pose().scale(4.0F, 4.0F, 4.0F);
                    int t = r << 24 & 0xFF000000;
                    int u = font.width(this.title);
                    this.drawBackdrop(guiGraphics, font, -10, u, 16777215 | t);
                    guiGraphics.drawString(font, this.title, -u / 2, -10, 16777215 | t);
                    guiGraphics.pose().popPose();
                    if (this.subtitle != null) {
                        guiGraphics.pose().pushPose();
                        guiGraphics.pose().scale(2.0F, 2.0F, 2.0F);
                        int v = font.width(this.subtitle);
                        this.drawBackdrop(guiGraphics, font, 5, v, 16777215 | t);
                        guiGraphics.drawString(font, this.subtitle, -v / 2, 5, 16777215 | t);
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
                int w = playerTeam.getColor().getId();
                if (w >= 0) {
                    objective = scoreboard.getDisplayObjective(3 + w);
                }
            }

            Objective objective2 = objective != null ? objective : scoreboard.getDisplayObjective(1);
            if (objective2 != null) {
                this.displayScoreboardSidebar(guiGraphics, objective2);
            }

            RenderSystem.enableBlend();
            int x = Mth.floor(this.minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth());
            int y = Mth.floor(this.minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight());
            this.minecraft.getProfiler().push("chat");
            this.chat.render(guiGraphics, this.tickCount, x, y);
            this.minecraft.getProfiler().pop();
            objective2 = scoreboard.getDisplayObjective(0);
            if (!this.minecraft.options.keyPlayerList.isDown()
                || this.minecraft.isLocalServer() && this.minecraft.player.connection.getListedOnlinePlayers().size() <= 1 && objective2 == null) {
                this.tabList.setVisible(false);
            } else {
                this.tabList.setVisible(true);
                this.tabList.render(guiGraphics, this.screenWidth, scoreboard, objective2);
            }

            this.renderSavingIndicator(guiGraphics);
        }
    }

    /**
     * Draws a backdrop for text with the provided GuiGraphics object, font, and dimensions, at the specified y-coordinate.
     * 
     * @param guiGraphics the GuiGraphics object used for rendering.
     * @param font the Font used for calculating the height of the backdrop.
     * @param yPosition the vertical position (Y-coordinate) of the backdrop.
     * @param width the width of the backdrop.
     * @param height the height of the backdrop.
     */
    private void drawBackdrop(GuiGraphics guiGraphics, Font font, int yPosition, int width, int height) {
        int i = this.minecraft.options.getBackgroundColor(0.0F);
        if (i != 0) {
            int j = -width / 2;
            guiGraphics.fill(j - 2, yPosition - 2, j + width + 2, yPosition + 9 + 2, FastColor.ARGB32.multiply(i, height));
        }
    }

    /**
     * Renders the Crosshair element of the base gui.
     * 
     * @param guiGraphics the GuiGraphics object used for rendering.
     */
    private void renderCrosshair(GuiGraphics guiGraphics) {
        Options options = this.minecraft.options;
        if (options.getCameraType().isFirstPerson()) {
            if (this.minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR || this.canRenderCrosshairForSpectator(this.minecraft.hitResult)) {
                if (options.renderDebug && !options.hideGui && !this.minecraft.player.isReducedDebugInfo() && !options.reducedDebugInfo().get()) {
                    Camera camera = this.minecraft.gameRenderer.getMainCamera();
                    PoseStack poseStack = RenderSystem.getModelViewStack();
                    poseStack.pushPose();
                    poseStack.mulPoseMatrix(guiGraphics.pose().last().pose());
                    poseStack.translate(this.screenWidth / 2, this.screenHeight / 2, 0.0F);
                    poseStack.mulPose(Axis.XN.rotationDegrees(camera.getXRot()));
                    poseStack.mulPose(Axis.YP.rotationDegrees(camera.getYRot()));
                    poseStack.scale(-1.0F, -1.0F, -1.0F);
                    RenderSystem.applyModelViewMatrix();
                    RenderSystem.renderCrosshair(10);
                    poseStack.popPose();
                    RenderSystem.applyModelViewMatrix();
                } else {
                    RenderSystem.blendFuncSeparate(
                        GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR,
                        GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                        GlStateManager.SourceFactor.ONE,
                        GlStateManager.DestFactor.ZERO
                    );
                    int i = 15;
                    guiGraphics.blit(GUI_ICONS_LOCATION, (this.screenWidth - 15) / 2, (this.screenHeight - 15) / 2, 0, 0, 15, 15);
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
                            guiGraphics.blit(GUI_ICONS_LOCATION, k, j, 68, 94, 16, 16);
                        } else if (f < 1.0F) {
                            int l = (int)(f * 17.0F);
                            guiGraphics.blit(GUI_ICONS_LOCATION, k, j, 36, 94, 16, 4);
                            guiGraphics.blit(GUI_ICONS_LOCATION, k, j, 52, 94, l, 4);
                        }
                    }

                    RenderSystem.defaultBlendFunc();
                }
            }
        }
    }

    /**
     * Checks if the crosshair can be rendered for a spectator based on the provided {@link HitResult}.
     * <p>
     * @return {@code true} if the crosshair can be rendered for a spectator, {@code false} otherwise.
     * 
     * @param rayTrace the result of a ray trace operation.
     */
    private boolean canRenderCrosshairForSpectator(HitResult rayTrace) {
        if (rayTrace == null) {
            return false;
        } else if (rayTrace.getType() == HitResult.Type.ENTITY) {
            return ((EntityHitResult)rayTrace).getEntity() instanceof MenuProvider;
        } else if (rayTrace.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)rayTrace).getBlockPos();
            Level level = this.minecraft.level;
            return level.getBlockState(blockPos).getMenuProvider(level, blockPos) != null;
        } else {
            return false;
        }
    }

    /**
     * Renders the active effects on the screen using the provided GuiGraphics object.
     * 
     * @param guiGraphics the GuiGraphics object used for rendering.
     */
    protected void renderEffects(GuiGraphics guiGraphics) {
        Collection<MobEffectInstance> collection = this.minecraft.player.getActiveEffects();
        if (!collection.isEmpty()
            && !(
                this.minecraft.screen instanceof EffectRenderingInventoryScreen effectRenderingInventoryScreen
                    && effectRenderingInventoryScreen.canSeeEffects()
            )) {
            RenderSystem.enableBlend();
            int i = 0;
            int j = 0;
            MobEffectTextureManager mobEffectTextureManager = this.minecraft.getMobEffectTextures();
            List<Runnable> list = Lists.newArrayListWithExpectedSize(collection.size());

            for (MobEffectInstance mobEffectInstance : Ordering.natural().reverse().sortedCopy(collection)) {
                MobEffect mobEffect = mobEffectInstance.getEffect();
                if (mobEffectInstance.showIcon()) {
                    int k = this.screenWidth;
                    int l = 1;
                    if (this.minecraft.isDemo()) {
                        l += 15;
                    }

                    if (mobEffect.isBeneficial()) {
                        i++;
                        k -= 25 * i;
                    } else {
                        j++;
                        k -= 25 * j;
                        l += 26;
                    }

                    float f = 1.0F;
                    if (mobEffectInstance.isAmbient()) {
                        guiGraphics.blit(AbstractContainerScreen.INVENTORY_LOCATION, k, l, 165, 166, 24, 24);
                    } else {
                        guiGraphics.blit(AbstractContainerScreen.INVENTORY_LOCATION, k, l, 141, 166, 24, 24);
                        if (mobEffectInstance.endsWithin(200)) {
                            int m = mobEffectInstance.getDuration();
                            int n = 10 - m / 20;
                            f = Mth.clamp(m / 10.0F / 5.0F * 0.5F, 0.0F, 0.5F)
                                + Mth.cos(m * (float) Math.PI / 5.0F) * Mth.clamp(n / 10.0F * 0.25F, 0.0F, 0.25F);
                        }
                    }

                    TextureAtlasSprite textureAtlasSprite = mobEffectTextureManager.get(mobEffect);
                    int o = k;
                    int p = l;
                    float g = f;
                    list.add(() -> {
                        guiGraphics.setColor(1.0F, 1.0F, 1.0F, g);
                        guiGraphics.blit(o + 3, p + 3, 0, 18, 18, textureAtlasSprite);
                        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                    });
                }
            }

            list.forEach(Runnable::run);
        }
    }

    /**
     * Renders the hotbar on the screen using the provided partial tick value and GuiGraphics object.
     * 
     * @param partialTick the partial tick value for smooth animations.
     * @param guiGraphics the GuiGraphics object used for rendering.
     */
    private void renderHotbar(float partialTick, GuiGraphics guiGraphics) {
        Player player = this.getCameraPlayer();
        if (player != null) {
            ItemStack itemStack = player.getOffhandItem();
            HumanoidArm humanoidArm = player.getMainArm().getOpposite();
            int i = this.screenWidth / 2;
            int j = 182;
            int k = 91;
            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0.0F, 0.0F, -90.0F);
            guiGraphics.blit(WIDGETS_LOCATION, i - 91, this.screenHeight - 22, 0, 0, 182, 22);
            guiGraphics.blit(WIDGETS_LOCATION, i - 91 - 1 + player.getInventory().selected * 20, this.screenHeight - 22 - 1, 0, 22, 24, 22);
            if (!itemStack.isEmpty()) {
                if (humanoidArm == HumanoidArm.LEFT) {
                    guiGraphics.blit(WIDGETS_LOCATION, i - 91 - 29, this.screenHeight - 23, 24, 22, 29, 24);
                } else {
                    guiGraphics.blit(WIDGETS_LOCATION, i + 91, this.screenHeight - 23, 53, 22, 29, 24);
                }
            }

            guiGraphics.pose().popPose();
            int l = 1;

            for (int m = 0; m < 9; m++) {
                int n = i - 90 + m * 20 + 2;
                int o = this.screenHeight - 16 - 3;
                this.renderSlot(guiGraphics, n, o, partialTick, player, player.getInventory().items.get(m), l++);
            }

            if (!itemStack.isEmpty()) {
                int p = this.screenHeight - 16 - 3;
                if (humanoidArm == HumanoidArm.LEFT) {
                    this.renderSlot(guiGraphics, i - 91 - 26, p, partialTick, player, itemStack, l++);
                } else {
                    this.renderSlot(guiGraphics, i + 91 + 10, p, partialTick, player, itemStack, l++);
                }
            }

            RenderSystem.enableBlend();
            if (this.minecraft.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR) {
                float f = this.minecraft.player.getAttackStrengthScale(0.0F);
                if (f < 1.0F) {
                    int q = this.screenHeight - 20;
                    int r = i + 91 + 6;
                    if (humanoidArm == HumanoidArm.RIGHT) {
                        r = i - 91 - 22;
                    }

                    int s = (int)(f * 19.0F);
                    guiGraphics.blit(GUI_ICONS_LOCATION, r, q, 0, 94, 18, 18);
                    guiGraphics.blit(GUI_ICONS_LOCATION, r, q + 18 - s, 18, 112 - s, 18, s);
                }
            }

            RenderSystem.disableBlend();
        }
    }

    /**
     * Renders the jump meter for a rideable entity on the screen using the provided rideable object, GuiGraphics object, and x-coordinate.
     * 
     * @param rideable the PlayerRideableJumping object representing the rideable entity.
     * @param guiGraphics the GuiGraphics object used for rendering.
     * @param x the x-coordinate for rendering the jump meter.
     */
    public void renderJumpMeter(PlayerRideableJumping rideable, GuiGraphics guiGraphics, int x) {
        this.minecraft.getProfiler().push("jumpBar");
        float f = this.minecraft.player.getJumpRidingScale();
        int i = 182;
        int j = (int)(f * 183.0F);
        int k = this.screenHeight - 32 + 3;
        guiGraphics.blit(GUI_ICONS_LOCATION, x, k, 0, 84, 182, 5);
        if (rideable.getJumpCooldown() > 0) {
            guiGraphics.blit(GUI_ICONS_LOCATION, x, k, 0, 74, 182, 5);
        } else if (j > 0) {
            guiGraphics.blit(GUI_ICONS_LOCATION, x, k, 0, 89, j, 5);
        }

        this.minecraft.getProfiler().pop();
    }

    /**
     * Renders the experience bar on the screen using the provided GuiGraphics object and x-coordinate.
     * 
     * @param guiGraphics the GuiGraphics object used for rendering.
     * @param x the x-coordinate for rendering the experience bar.
     */
    public void renderExperienceBar(GuiGraphics guiGraphics, int x) {
        this.minecraft.getProfiler().push("expBar");
        int i = this.minecraft.player.getXpNeededForNextLevel();
        if (i > 0) {
            int j = 182;
            int k = (int)(this.minecraft.player.experienceProgress * 183.0F);
            int l = this.screenHeight - 32 + 3;
            guiGraphics.blit(GUI_ICONS_LOCATION, x, l, 0, 64, 182, 5);
            if (k > 0) {
                guiGraphics.blit(GUI_ICONS_LOCATION, x, l, 0, 69, k, 5);
            }
        }

        this.minecraft.getProfiler().pop();
        if (this.minecraft.player.experienceLevel > 0) {
            this.minecraft.getProfiler().push("expLevel");
            String string = this.minecraft.player.experienceLevel + "";
            int m = (this.screenWidth - this.getFont().width(string)) / 2;
            int n = this.screenHeight - 31 - 4;
            guiGraphics.drawString(this.getFont(), string, m + 1, n, 0, false);
            guiGraphics.drawString(this.getFont(), string, m - 1, n, 0, false);
            guiGraphics.drawString(this.getFont(), string, m, n + 1, 0, false);
            guiGraphics.drawString(this.getFont(), string, m, n - 1, 0, false);
            guiGraphics.drawString(this.getFont(), string, m, n, 8453920, false);
            this.minecraft.getProfiler().pop();
        }
    }

    /**
     * Renders the name of the selected item on the screen using the provided GuiGraphics object.
     * 
     * @param guiGraphics the GuiGraphics object used for rendering.
     */
    public void renderSelectedItemName(GuiGraphics guiGraphics) {
        this.minecraft.getProfiler().push("selectedItemName");
        if (this.toolHighlightTimer > 0 && !this.lastToolHighlight.isEmpty()) {
            MutableComponent mutableComponent = Component.empty()
                .append(this.lastToolHighlight.getHoverName())
                .withStyle(this.lastToolHighlight.getRarity().color);
            if (this.lastToolHighlight.hasCustomHoverName()) {
                mutableComponent.withStyle(ChatFormatting.ITALIC);
            }

            int i = this.getFont().width(mutableComponent);
            int j = (this.screenWidth - i) / 2;
            int k = this.screenHeight - 59;
            if (!this.minecraft.gameMode.canHurtPlayer()) {
                k += 14;
            }

            int l = (int)(this.toolHighlightTimer * 256.0F / 10.0F);
            if (l > 255) {
                l = 255;
            }

            if (l > 0) {
                guiGraphics.fill(j - 2, k - 2, j + i + 2, k + 9 + 2, this.minecraft.options.getBackgroundColor(0));
                guiGraphics.drawString(this.getFont(), mutableComponent, j, k, 16777215 + (l << 24));
            }
        }

        this.minecraft.getProfiler().pop();
    }

    /**
     * Renders the demo overlay on the screen using the provided GuiGraphics object.
     * 
     * @param guiGraphics the GuiGraphics object used for rendering.
     */
    public void renderDemoOverlay(GuiGraphics guiGraphics) {
        this.minecraft.getProfiler().push("demo");
        Component component;
        if (this.minecraft.level.getGameTime() >= 120500L) {
            component = DEMO_EXPIRED_TEXT;
        } else {
            component = Component.translatable("demo.remainingTime", StringUtil.formatTickDuration((int)(120500L - this.minecraft.level.getGameTime())));
        }

        int i = this.getFont().width(component);
        guiGraphics.drawString(this.getFont(), component, this.screenWidth - i - 10, 5, 16777215);
        this.minecraft.getProfiler().pop();
    }

    /**
     * Displays the scoreboard sidebar on the screen using the provided GuiGraphics object and objective.
     * 
     * @param guiGraphics the GuiGraphics object used for rendering.
     * @param objective the objective representing the scoreboard sidebar.
     */
    private void displayScoreboardSidebar(GuiGraphics guiGraphics, Objective objective) {
        Scoreboard scoreboard = objective.getScoreboard();
        Collection<Score> collection = scoreboard.getPlayerScores(objective);
        List<Score> list = collection.stream().filter(score -> score.getOwner() != null && !score.getOwner().startsWith("#")).collect(Collectors.toList());
        if (list.size() > 15) {
            collection = Lists.newArrayList(Iterables.skip(list, collection.size() - 15));
        } else {
            collection = list;
        }

        List<Pair<Score, Component>> list2 = Lists.newArrayListWithCapacity(collection.size());
        Component component = objective.getDisplayName();
        int i = this.getFont().width(component);
        int j = i;
        int k = this.getFont().width(": ");

        for (Score score : collection) {
            PlayerTeam playerTeam = scoreboard.getPlayersTeam(score.getOwner());
            Component component2 = PlayerTeam.formatNameForTeam(playerTeam, Component.literal(score.getOwner()));
            list2.add(Pair.of(score, component2));
            j = Math.max(j, this.getFont().width(component2) + k + this.getFont().width(Integer.toString(score.getScore())));
        }

        int l = collection.size() * 9;
        int m = this.screenHeight / 2 + l / 3;
        int n = 3;
        int o = this.screenWidth - j - 3;
        int p = 0;
        int q = this.minecraft.options.getBackgroundColor(0.3F);
        int r = this.minecraft.options.getBackgroundColor(0.4F);

        for (Pair<Score, Component> pair : list2) {
            p++;
            Score score2 = pair.getFirst();
            Component component3 = pair.getSecond();
            String string = "" + ChatFormatting.RED + score2.getScore();
            int s = o;
            int t = m - p * 9;
            int u = this.screenWidth - 3 + 2;
            guiGraphics.fill(s - 2, t, u, t + 9, q);
            guiGraphics.drawString(this.getFont(), component3, s, t, -1, false);
            guiGraphics.drawString(this.getFont(), string, u - this.getFont().width(string), t, -1, false);
            if (p == collection.size()) {
                guiGraphics.fill(s - 2, t - 9 - 1, u, t - 1, r);
                guiGraphics.fill(s - 2, t - 1, u, t, q);
                guiGraphics.drawString(this.getFont(), component, s + j / 2 - i / 2, t - 9, -1, false);
            }
        }
    }

    /**
     * Retrieves the player entity that the camera is currently focused on.
     * <p>
     * @return the player entity that the camera is focused on, or null if the camera is not focused on a player.
     */
    private Player getCameraPlayer() {
        return !(this.minecraft.getCameraEntity() instanceof Player) ? null : (Player)this.minecraft.getCameraEntity();
    }

    /**
     * Retrieves the living entity representing the player's vehicle with health, if any.
     * <p>
     * @return the living entity representing the player's vehicle with health, or null if the player is not in a vehicle or the vehicle does not have health.
     */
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

    /**
     * Retrieves the maximum number of hearts representing the vehicle's health for the given mount entity.
     * <p>
     * @return the maximum number of hearts representing the vehicle's health, or 0 if the mount entity is null or does not show vehicle health.
     * 
     * @param vehicle the living entity representing the vehicle.
     */
    private int getVehicleMaxHearts(LivingEntity vehicle) {
        if (vehicle != null && vehicle.showVehicleHealth()) {
            float f = vehicle.getMaxHealth();
            int i = (int)(f + 0.5F) / 2;
            if (i > 30) {
                i = 30;
            }

            return i;
        } else {
            return 0;
        }
    }

    /**
     * Retrieves the number of rows of visible hearts needed to represent the given mount health.
     * <p>
     * @return the number of rows of visible hearts needed to represent the mount health.
     * 
     * @param vehicleHealth the health of the mount entity.
     */
    private int getVisibleVehicleHeartRows(int vehicleHealth) {
        return (int)Math.ceil(vehicleHealth / 10.0);
    }

    /**
     * Renders the player's health, armor, food, and air bars on the screen.
     * 
     * @param guiGraphics the graphics object used for rendering.
     */
    private void renderPlayerHealth(GuiGraphics guiGraphics) {
        Player player = this.getCameraPlayer();
        if (player != null) {
            int i = Mth.ceil(player.getHealth());
            boolean bl = this.healthBlinkTime > this.tickCount && (this.healthBlinkTime - this.tickCount) / 3L % 2L == 1L;
            long l = Util.getMillis();
            if (i < this.lastHealth && player.invulnerableTime > 0) {
                this.lastHealthTime = l;
                this.healthBlinkTime = this.tickCount + 20;
            } else if (i > this.lastHealth && player.invulnerableTime > 0) {
                this.lastHealthTime = l;
                this.healthBlinkTime = this.tickCount + 10;
            }

            if (l - this.lastHealthTime > 1000L) {
                this.lastHealth = i;
                this.displayHealth = i;
                this.lastHealthTime = l;
            }

            this.lastHealth = i;
            int j = this.displayHealth;
            this.random.setSeed(this.tickCount * 312871);
            FoodData foodData = player.getFoodData();
            int k = foodData.getFoodLevel();
            int m = this.screenWidth / 2 - 91;
            int n = this.screenWidth / 2 + 91;
            int o = this.screenHeight - 39;
            float f = Math.max((float)player.getAttributeValue(Attributes.MAX_HEALTH), Math.max(j, i));
            int p = Mth.ceil(player.getAbsorptionAmount());
            int q = Mth.ceil((f + p) / 2.0F / 10.0F);
            int r = Math.max(10 - (q - 2), 3);
            int s = o - (q - 1) * r - 10;
            int t = o - 10;
            int u = player.getArmorValue();
            int v = -1;
            if (player.hasEffect(MobEffects.REGENERATION)) {
                v = this.tickCount % Mth.ceil(f + 5.0F);
            }

            this.minecraft.getProfiler().push("armor");

            for (int w = 0; w < 10; w++) {
                if (u > 0) {
                    int x = m + w * 8;
                    if (w * 2 + 1 < u) {
                        guiGraphics.blit(GUI_ICONS_LOCATION, x, s, 34, 9, 9, 9);
                    }

                    if (w * 2 + 1 == u) {
                        guiGraphics.blit(GUI_ICONS_LOCATION, x, s, 25, 9, 9, 9);
                    }

                    if (w * 2 + 1 > u) {
                        guiGraphics.blit(GUI_ICONS_LOCATION, x, s, 16, 9, 9, 9);
                    }
                }
            }

            this.minecraft.getProfiler().popPush("health");
            this.renderHearts(guiGraphics, player, m, o, r, v, f, i, j, p, bl);
            LivingEntity livingEntity = this.getPlayerVehicleWithHealth();
            int y = this.getVehicleMaxHearts(livingEntity);
            if (y == 0) {
                this.minecraft.getProfiler().popPush("food");

                for (int z = 0; z < 10; z++) {
                    int ab = o;
                    int bb = 16;
                    int cb = 0;
                    if (player.hasEffect(MobEffects.HUNGER)) {
                        bb += 36;
                        cb = 13;
                    }

                    if (player.getFoodData().getSaturationLevel() <= 0.0F && this.tickCount % (k * 3 + 1) == 0) {
                        ab += this.random.nextInt(3) - 1;
                    }

                    int db = n - z * 8 - 9;
                    guiGraphics.blit(GUI_ICONS_LOCATION, db, ab, 16 + cb * 9, 27, 9, 9);
                    if (z * 2 + 1 < k) {
                        guiGraphics.blit(GUI_ICONS_LOCATION, db, ab, bb + 36, 27, 9, 9);
                    }

                    if (z * 2 + 1 == k) {
                        guiGraphics.blit(GUI_ICONS_LOCATION, db, ab, bb + 45, 27, 9, 9);
                    }
                }

                t -= 10;
            }

            this.minecraft.getProfiler().popPush("air");
            int eb = player.getMaxAirSupply();
            int fb = Math.min(player.getAirSupply(), eb);
            if (player.isEyeInFluid(FluidTags.WATER) || fb < eb) {
                int gb = this.getVisibleVehicleHeartRows(y) - 1;
                t -= gb * 10;
                int hb = Mth.ceil((fb - 2) * 10.0 / eb);
                int ib = Mth.ceil(fb * 10.0 / eb) - hb;

                for (int jb = 0; jb < hb + ib; jb++) {
                    if (jb < hb) {
                        guiGraphics.blit(GUI_ICONS_LOCATION, n - jb * 8 - 9, t, 16, 18, 9, 9);
                    } else {
                        guiGraphics.blit(GUI_ICONS_LOCATION, n - jb * 8 - 9, t, 25, 18, 9, 9);
                    }
                }
            }

            this.minecraft.getProfiler().pop();
        }
    }

    /**
     * Renders the player's hearts, including health, absorption, and highlight hearts, on the screen.
     * 
     * @param guiGraphics the graphics object used for rendering.
     * @param player the player entity.
     * @param x the x-coordinate of the hearts' position.
     * @param y the y-coordinate of the hearts' position.
     * @param height the height of each heart.
     * @param offsetHeartIndex the index of the offset heart.
     * @param maxHealth the maximum health of the player.
     * @param currentHealth the current health of the player.
     * @param displayHealth the displayed health of the player.
     * @param absorptionAmount the absorption amount of the player.
     * @param renderHighlight determines whether to render the highlight hearts.
     */
    private void renderHearts(
        GuiGraphics guiGraphics,
        Player player,
        int x,
        int y,
        int height,
        int offsetHeartIndex,
        float maxHealth,
        int currentHealth,
        int displayHealth,
        int absorptionAmount,
        boolean renderHighlight
    ) {
        Gui.HeartType heartType = Gui.HeartType.forPlayer(player);
        int i = 9 * (player.level().getLevelData().isHardcore() ? 5 : 0);
        int j = Mth.ceil(maxHealth / 2.0);
        int k = Mth.ceil(absorptionAmount / 2.0);
        int l = j * 2;

        for (int m = j + k - 1; m >= 0; m--) {
            int n = m / 10;
            int o = m % 10;
            int p = x + o * 8;
            int q = y - n * height;
            if (currentHealth + absorptionAmount <= 4) {
                q += this.random.nextInt(2);
            }

            if (m < j && m == offsetHeartIndex) {
                q -= 2;
            }

            this.renderHeart(guiGraphics, Gui.HeartType.CONTAINER, p, q, i, renderHighlight, false);
            int r = m * 2;
            boolean bl = m >= j;
            if (bl) {
                int s = r - l;
                if (s < absorptionAmount) {
                    boolean bl2 = s + 1 == absorptionAmount;
                    this.renderHeart(guiGraphics, heartType == Gui.HeartType.WITHERED ? heartType : Gui.HeartType.ABSORBING, p, q, i, false, bl2);
                }
            }

            if (renderHighlight && r < displayHealth) {
                boolean bl3 = r + 1 == displayHealth;
                this.renderHeart(guiGraphics, heartType, p, q, i, true, bl3);
            }

            if (r < currentHealth) {
                boolean bl4 = r + 1 == currentHealth;
                this.renderHeart(guiGraphics, heartType, p, q, i, false, bl4);
            }
        }
    }

    /**
     * Renders a single heart icon on the screen.
     * 
     * @param guiGraphics the graphics object used for rendering.
     * @param heartType the type of heart icon to render.
     * @param x the x-coordinate of the heart's position.
     * @param y the y-coordinate of the heart's position.
     * @param yOffset the y-offset of the heart.
     * @param renderHighlight determines whether to render the heart as highlighted.
     * @param halfHeart determines whether to render the heart as a half-heart.
     */
    private void renderHeart(GuiGraphics guiGraphics, Gui.HeartType heartType, int x, int y, int yOffset, boolean renderHighlight, boolean halfHeart) {
        guiGraphics.blit(GUI_ICONS_LOCATION, x, y, heartType.getX(halfHeart, renderHighlight), yOffset, 9, 9);
    }

    /**
     * Renders the health of the player's vehicle on the screen.
     * 
     * @param guiGraphics the graphics object used for rendering.
     */
    private void renderVehicleHealth(GuiGraphics guiGraphics) {
        LivingEntity livingEntity = this.getPlayerVehicleWithHealth();
        if (livingEntity != null) {
            int i = this.getVehicleMaxHearts(livingEntity);
            if (i != 0) {
                int j = (int)Math.ceil(livingEntity.getHealth());
                this.minecraft.getProfiler().popPush("mountHealth");
                int k = this.screenHeight - 39;
                int l = this.screenWidth / 2 + 91;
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
                        guiGraphics.blit(GUI_ICONS_LOCATION, s, m, 52 + r * 9, 9, 9, 9);
                        if (p * 2 + 1 + n < j) {
                            guiGraphics.blit(GUI_ICONS_LOCATION, s, m, 88, 9, 9, 9);
                        }

                        if (p * 2 + 1 + n == j) {
                            guiGraphics.blit(GUI_ICONS_LOCATION, s, m, 97, 9, 9, 9);
                        }
                    }

                    m -= 10;
                    n += 20;
                }
            }
        }
    }

    /**
     * Renders a texture overlay on the screen with the specified shader location and alpha value.
     * 
     * @param guiGraphics the graphics object used for rendering.
     * @param shaderLocation the location of the shader texture.
     * @param alpha the alpha value to apply to the overlay.
     */
    private void renderTextureOverlay(GuiGraphics guiGraphics, ResourceLocation shaderLocation, float alpha) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        guiGraphics.blit(shaderLocation, 0, 0, -90, 0.0F, 0.0F, this.screenWidth, this.screenHeight, this.screenWidth, this.screenHeight);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /**
     * Renders the overlay for the spyglass effect.
     * 
     * @param guiGraphics the graphics object used for rendering.
     * @param scopeScale the scale factor for the spyglass scope.
     */
    private void renderSpyglassOverlay(GuiGraphics guiGraphics, float scopeScale) {
        float f = Math.min(this.screenWidth, this.screenHeight);
        float g = f;
        float h = Math.min(this.screenWidth / f, this.screenHeight / g) * scopeScale;
        int i = Mth.floor(f * h);
        int j = Mth.floor(g * h);
        int k = (this.screenWidth - i) / 2;
        int l = (this.screenHeight - j) / 2;
        int m = k + i;
        int n = l + j;
        guiGraphics.blit(SPYGLASS_SCOPE_LOCATION, k, l, -90, 0.0F, 0.0F, i, j, i, j);
        guiGraphics.fill(RenderType.guiOverlay(), 0, n, this.screenWidth, this.screenHeight, -90, -16777216);
        guiGraphics.fill(RenderType.guiOverlay(), 0, 0, this.screenWidth, l, -90, -16777216);
        guiGraphics.fill(RenderType.guiOverlay(), 0, l, k, n, -90, -16777216);
        guiGraphics.fill(RenderType.guiOverlay(), m, l, this.screenWidth, n, -90, -16777216);
    }

    /**
     * Updates the brightness of the vignette effect based on the brightness of the given entity's position.
     * 
     * @param entity the entity used to determine the brightness.
     */
    private void updateVignetteBrightness(Entity entity) {
        if (entity != null) {
            BlockPos blockPos = BlockPos.containing(entity.getX(), entity.getEyeY(), entity.getZ());
            float f = LightTexture.getBrightness(entity.level().dimensionType(), entity.level().getMaxLocalRawBrightness(blockPos));
            float g = Mth.clamp(1.0F - f, 0.0F, 1.0F);
            this.vignetteBrightness = this.vignetteBrightness + (g - this.vignetteBrightness) * 0.01F;
        }
    }

    /**
     * Renders the vignette effect on the screen based on the distance to the world border and the entity's position.
     * 
     * @param guiGraphics the graphics object used for rendering.
     * @param entity the entity used to determine the distance to the world border.
     */
    private void renderVignette(GuiGraphics guiGraphics, Entity entity) {
        WorldBorder worldBorder = this.minecraft.level.getWorldBorder();
        float f = (float)worldBorder.getDistanceToBorder(entity);
        double d = Math.min(worldBorder.getLerpSpeed() * worldBorder.getWarningTime() * 1000.0, Math.abs(worldBorder.getLerpTarget() - worldBorder.getSize()));
        double e = Math.max(worldBorder.getWarningBlocks(), d);
        if (f < e) {
            f = 1.0F - (float)(f / e);
        } else {
            f = 0.0F;
        }

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
        );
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

    /**
     * Renders the portal overlay effect on the screen with the specified alpha value.
     * 
     * @param guiGraphics the graphics object used for rendering.
     * @param alpha the alpha value of the overlay.
     */
    private void renderPortalOverlay(GuiGraphics guiGraphics, float alpha) {
        if (alpha < 1.0F) {
            alpha *= alpha;
            alpha *= alpha;
            alpha = alpha * 0.8F + 0.2F;
        }

        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        TextureAtlasSprite textureAtlasSprite = this.minecraft
            .getBlockRenderer()
            .getBlockModelShaper()
            .getParticleIcon(Blocks.NETHER_PORTAL.defaultBlockState());
        guiGraphics.blit(0, 0, -90, this.screenWidth, this.screenHeight, textureAtlasSprite);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /**
     * Renders a slot with the specified item stack at the given position on the screen.
     * 
     * @param guiGraphics the graphics object used for rendering.
     * @param x the x-coordinate of the slot.
     * @param y the y-coordinate of the slot.
     * @param partialTick the partial tick value for smooth animation.
     * @param player the player associated with the slot.
     * @param stack the item stack to render in the slot.
     * @param seed the seed value used for random rendering variations.
     */
    private void renderSlot(GuiGraphics guiGraphics, int x, int y, float partialTick, Player player, ItemStack stack, int seed) {
        if (!stack.isEmpty()) {
            float f = stack.getPopTime() - partialTick;
            if (f > 0.0F) {
                float g = 1.0F + f / 5.0F;
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(x + 8, y + 12, 0.0F);
                guiGraphics.pose().scale(1.0F / g, (g + 1.0F) / 2.0F, 1.0F);
                guiGraphics.pose().translate(-(x + 8), -(y + 12), 0.0F);
            }

            guiGraphics.renderItem(player, stack, x, y, seed);
            if (f > 0.0F) {
                guiGraphics.pose().popPose();
            }

            guiGraphics.renderItemDecorations(this.minecraft.font, stack, x, y);
        }
    }

    /**
     * Advances the tick for the autosave indicator and optionally ticks the object if not paused.
     */
    public void tick(boolean pause) {
        this.tickAutosaveIndicator();
        if (!pause) {
            this.tick();
        }
    }

    /**
     * Advances the tick for various elements and updates their state.
     */
    private void tick() {
        if (this.overlayMessageTime > 0) {
            this.overlayMessageTime--;
        }

        if (this.titleTime > 0) {
            this.titleTime--;
            if (this.titleTime <= 0) {
                this.title = null;
                this.subtitle = null;
            }
        }

        this.tickCount++;
        Entity entity = this.minecraft.getCameraEntity();
        if (entity != null) {
            this.updateVignetteBrightness(entity);
        }

        if (this.minecraft.player != null) {
            ItemStack itemStack = this.minecraft.player.getInventory().getSelected();
            if (itemStack.isEmpty()) {
                this.toolHighlightTimer = 0;
            } else if (this.lastToolHighlight.isEmpty()
                || !itemStack.is(this.lastToolHighlight.getItem())
                || !itemStack.getHoverName().equals(this.lastToolHighlight.getHoverName())) {
                this.toolHighlightTimer = (int)(40.0 * this.minecraft.options.notificationDisplayTime().get());
            } else if (this.toolHighlightTimer > 0) {
                this.toolHighlightTimer--;
            }

            this.lastToolHighlight = itemStack;
        }

        this.chat.tick();
    }

    /**
     * Updates the autosave indicator state.
     */
    private void tickAutosaveIndicator() {
        MinecraftServer minecraftServer = this.minecraft.getSingleplayerServer();
        boolean bl = minecraftServer != null && minecraftServer.isCurrentlySaving();
        this.lastAutosaveIndicatorValue = this.autosaveIndicatorValue;
        this.autosaveIndicatorValue = Mth.lerp(0.2F, this.autosaveIndicatorValue, bl ? 1.0F : 0.0F);
    }

    /**
     * Sets the currently playing record display name and updates the overlay message.
     * 
     * @param displayName the display name of the currently playing record.
     */
    public void setNowPlaying(Component displayName) {
        Component component = Component.translatable("record.nowPlaying", displayName);
        this.setOverlayMessage(component, true);
        this.minecraft.getNarrator().sayNow(component);
    }

    /**
     * Sets the overlay message to be displayed on the screen.
     * 
     * @param component the {@link Component} representing the overlay message.
     * @param animateColor a boolean indicating whether to animate the color of the overlay message.
     */
    public void setOverlayMessage(Component component, boolean animateColor) {
        this.setChatDisabledByPlayerShown(false);
        this.overlayMessageString = component;
        this.overlayMessageTime = 60;
        this.animateOverlayMessageColor = animateColor;
    }

    /**
     * {@return {@code true} if the chat is disabled, {@code false} if chat is enabled}
     */
    public void setChatDisabledByPlayerShown(boolean chatDisabledByPlayerShown) {
        this.chatDisabledByPlayerShown = chatDisabledByPlayerShown;
    }

    /**
     * {@return {@code true} if the chat disabled message is being shown, {@code false} otherwise}
     */
    public boolean isShowingChatDisabledByPlayer() {
        return this.chatDisabledByPlayerShown && this.overlayMessageTime > 0;
    }

    /**
     * Sets the fade-in, stay, and fade-out times for the title display.
     * 
     * @param titleFadeInTime the fade-in time for the title message in ticks.
     * @param titleStayTime the stay time for the title message in ticks.
     * @param titleFadeOutTime the fade-out time for the title message in ticks.
     */
    public void setTimes(int titleFadeInTime, int titleStayTime, int titleFadeOutTime) {
        if (titleFadeInTime >= 0) {
            this.titleFadeInTime = titleFadeInTime;
        }

        if (titleStayTime >= 0) {
            this.titleStayTime = titleStayTime;
        }

        if (titleFadeOutTime >= 0) {
            this.titleFadeOutTime = titleFadeOutTime;
        }

        if (this.titleTime > 0) {
            this.titleTime = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime;
        }
    }

    /**
     * Sets the subtitle to be displayed in the title screen.
     * 
     * @param subtitle the subtitle {@link Component} to be displayed.
     */
    public void setSubtitle(Component subtitle) {
        this.subtitle = subtitle;
    }

    /**
     * Sets the title to be displayed in the title screen.
     * 
     * @param title the title {@link Component} to be displayed.
     */
    public void setTitle(Component title) {
        this.title = title;
        this.titleTime = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime;
    }

    /**
     * Clears the title and subtitle, resetting the title display time.
     */
    public void clear() {
        this.title = null;
        this.subtitle = null;
        this.titleTime = 0;
    }

    /**
     * {@return a pointer to the persistent Chat GUI, containing all previous chat messages and such}
     */
    public ChatComponent getChat() {
        return this.chat;
    }

    /**
     * {@return the number of GUI ticks elapsed}
     */
    public int getGuiTicks() {
        return this.tickCount;
    }

    /**
     * {@return the {@link Font} used for rendering text in the GUI}
     */
    public Font getFont() {
        return this.minecraft.font;
    }

    /**
     * {@return the {@link SpectatorGui} instance}
     */
    public SpectatorGui getSpectatorGui() {
        return this.spectatorGui;
    }

    /**
     * {@return the {@link PlayerTabOverlay} overlay}
     */
    public PlayerTabOverlay getTabList() {
        return this.tabList;
    }

    /**
     * Called when the player is disconnected from the server.
     * Resets various UI elements and clears messages.
     */
    public void onDisconnected() {
        this.tabList.reset();
        this.bossOverlay.reset();
        this.minecraft.getToasts().clear();
        this.minecraft.options.renderDebug = false;
        this.chat.clearMessages(true);
    }

    /**
     * {@return the {@link BossHealthOverlay} instance associated with the client}
     */
    public BossHealthOverlay getBossOverlay() {
        return this.bossOverlay;
    }

    /**
     * Clears the chunk cache in the debug screen.
     */
    public void clearCache() {
        this.debugScreen.clearChunkCache();
    }

    /**
     * Renders the autosave indicator on the screen.
     * 
     * @param guiGraphics the {@link GuiGraphics} instance used for rendering.
     */
    private void renderSavingIndicator(GuiGraphics guiGraphics) {
        if (this.minecraft.options.showAutosaveIndicator().get() && (this.autosaveIndicatorValue > 0.0F || this.lastAutosaveIndicatorValue > 0.0F)) {
            int i = Mth.floor(
                255.0F * Mth.clamp(Mth.lerp(this.minecraft.getFrameTime(), this.lastAutosaveIndicatorValue, this.autosaveIndicatorValue), 0.0F, 1.0F)
            );
            if (i > 8) {
                Font font = this.getFont();
                int j = font.width(SAVING_TEXT);
                int k = 16777215 | i << 24 & 0xFF000000;
                guiGraphics.drawString(font, SAVING_TEXT, this.screenWidth - j - 10, this.screenHeight - 15, k);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    enum HeartType {
        CONTAINER(0, false),
        NORMAL(2, true),
        POISIONED(4, true),
        WITHERED(6, true),
        ABSORBING(8, false),
        FROZEN(9, false);

        private final int index;
        private final boolean canBlink;

        HeartType(int index, boolean canBlink) {
            this.index = index;
            this.canBlink = canBlink;
        }

        /**
         * Returns the x-coordinate for rendering a heart icon.
         * <p>
         * @return the x-coordinate for rendering the heart icon.
         * 
         * @param halfHeart specifies whether it's a half-heart or a full-heart.
         * @param renderHighlight specifies whether to render the heart with a highlight.
         */
        public int getX(boolean halfHeart, boolean renderHighlight) {
            int i;
            if (this == CONTAINER) {
                i = renderHighlight ? 1 : 0;
            } else {
                int j = halfHeart ? 1 : 0;
                int k = this.canBlink && renderHighlight ? 2 : 0;
                i = j + k;
            }

            return 16 + (this.index * 2 + i) * 9;
        }

        /**
         * Returns the {@link HeartType} based on the player's status effects.
         * <p>
         * @return the {@link HeartType} based on the player's status effects.
         * 
         * @param player the player for which to determine the HeartType.
         */
        static Gui.HeartType forPlayer(Player player) {
            Gui.HeartType heartType;
            if (player.hasEffect(MobEffects.POISON)) {
                heartType = POISIONED;
            } else if (player.hasEffect(MobEffects.WITHER)) {
                heartType = WITHERED;
            } else if (player.isFullyFrozen()) {
                heartType = FROZEN;
            } else {
                heartType = NORMAL;
            }

            return heartType;
        }
    }
}

