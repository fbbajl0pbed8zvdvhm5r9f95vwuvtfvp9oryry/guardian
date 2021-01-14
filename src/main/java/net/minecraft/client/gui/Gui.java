package net.minecraft.client.gui;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Ordering;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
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
import net.minecraft.client.gui.chat.ChatListener;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.chat.OverlayChatListener;
import net.minecraft.client.gui.chat.StandardChatListener;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.gui.components.SubtitleOverlay;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.StringDecomposer;
import net.minecraft.util.StringUtil;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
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
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class Gui extends GuiComponent {
    private static final ResourceLocation VIGNETTE_LOCATION = new ResourceLocation("textures/misc/vignette.png");
    private static final ResourceLocation WIDGETS_LOCATION = new ResourceLocation("textures/gui/widgets.png");
    private static final ResourceLocation PUMPKIN_BLUR_LOCATION = new ResourceLocation("textures/misc/pumpkinblur.png");
    private static final Component DEMO_EXPIRED_TEXT = new TranslatableComponent("demo.demoExpired");
    private final Random random = new Random();
    private final Minecraft minecraft;
    private final ItemRenderer itemRenderer;
    private final ChatComponent chat;
    private int tickCount;
    @Nullable
    private Component overlayMessageString;
    private int overlayMessageTime;
    private boolean animateOverlayMessageColor;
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
    private final Map<ChatType, List<ChatListener>> chatListeners = Maps.newHashMap();

    public Gui(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.itemRenderer = minecraft.getItemRenderer();
        this.debugScreen = new DebugScreenOverlay(minecraft);
        this.spectatorGui = new SpectatorGui(minecraft);
        this.chat = new ChatComponent(minecraft);
        this.tabList = new PlayerTabOverlay(minecraft, this);
        this.bossOverlay = new BossHealthOverlay(minecraft);
        this.subtitleOverlay = new SubtitleOverlay(minecraft);

        for (ChatType chatType : ChatType.values()) {
            this.chatListeners.put(chatType, Lists.newArrayList());
        }

        ChatListener chatListener = NarratorChatListener.INSTANCE;
        this.chatListeners.get(ChatType.CHAT).add(new StandardChatListener(minecraft));
        this.chatListeners.get(ChatType.CHAT).add(chatListener);
        this.chatListeners.get(ChatType.SYSTEM).add(new StandardChatListener(minecraft));
        this.chatListeners.get(ChatType.SYSTEM).add(chatListener);
        this.chatListeners.get(ChatType.GAME_INFO).add(new OverlayChatListener(minecraft));
        this.resetTitleTimes();
    }

    /**
     * Set the differents times for the titles to their default values
     */
    public void resetTitleTimes() {
        this.titleFadeInTime = 10;
        this.titleStayTime = 70;
        this.titleFadeOutTime = 20;
    }

    public void render(PoseStack matrixStack, float partialTicks) {
        this.screenWidth = this.minecraft.getWindow().getGuiScaledWidth();
        this.screenHeight = this.minecraft.getWindow().getGuiScaledHeight();
        Font font = this.getFont();
        RenderSystem.enableBlend();
        if (Minecraft.useFancyGraphics()) {
            this.renderVignette(this.minecraft.getCameraEntity());
        } else {
            RenderSystem.enableDepthTest();
            RenderSystem.defaultBlendFunc();
        }

        ItemStack itemStack = this.minecraft.player.inventory.getArmor(3);
        if (this.minecraft.options.getCameraType().isFirstPerson() && itemStack.getItem() == Blocks.CARVED_PUMPKIN.asItem()) {
            this.renderPumpkin();
        }

        float f = Mth.lerp(partialTicks, this.minecraft.player.oPortalTime, this.minecraft.player.portalTime);
        if (f > 0.0F && !this.minecraft.player.hasEffect(MobEffects.CONFUSION)) {
            this.renderPortalOverlay(f);
        }

        if (this.minecraft.gameMode.getPlayerMode() == GameType.SPECTATOR) {
            this.spectatorGui.renderHotbar(matrixStack, partialTicks);
        } else if (!this.minecraft.options.hideGui) {
            this.renderHotbar(partialTicks, matrixStack);
        }

        if (!this.minecraft.options.hideGui) {
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(GUI_ICONS_LOCATION);
            RenderSystem.enableBlend();
            RenderSystem.enableAlphaTest();
            this.renderCrosshair(matrixStack);
            RenderSystem.defaultBlendFunc();
            this.minecraft.getProfiler().push("bossHealth");
            this.bossOverlay.render(matrixStack);
            this.minecraft.getProfiler().pop();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(GUI_ICONS_LOCATION);
            if (this.minecraft.gameMode.canHurtPlayer()) {
                this.renderPlayerHealth(matrixStack);
            }

            this.renderVehicleHealth(matrixStack);
            RenderSystem.disableBlend();
            int i = this.screenWidth / 2 - 91;
            if (this.minecraft.player.isRidingJumpable()) {
                this.renderJumpMeter(matrixStack, i);
            } else if (this.minecraft.gameMode.hasExperience()) {
                this.renderExperienceBar(matrixStack, i);
            }

            if (this.minecraft.options.heldItemTooltips && this.minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR) {
                this.renderSelectedItemName(matrixStack);
            } else if (this.minecraft.player.isSpectator()) {
                this.spectatorGui.renderTooltip(matrixStack);
            }
        }

        if (this.minecraft.player.getSleepTimer() > 0) {
            this.minecraft.getProfiler().push("sleep");
            RenderSystem.disableDepthTest();
            RenderSystem.disableAlphaTest();
            float g = this.minecraft.player.getSleepTimer();
            float h = g / 100.0F;
            if (h > 1.0F) {
                h = 1.0F - (g - 100.0F) / 10.0F;
            }

            int j = (int)(220.0F * h) << 24 | 1052704;
            fill(matrixStack, 0, 0, this.screenWidth, this.screenHeight, j);
            RenderSystem.enableAlphaTest();
            RenderSystem.enableDepthTest();
            this.minecraft.getProfiler().pop();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        }

        if (this.minecraft.isDemo()) {
            this.renderDemoOverlay(matrixStack);
        }

        this.renderEffects(matrixStack);
        if (this.minecraft.options.renderDebug) {
            this.debugScreen.render(matrixStack);
        }

        if (!this.minecraft.options.hideGui) {
            if (this.overlayMessageString != null && this.overlayMessageTime > 0) {
                this.minecraft.getProfiler().push("overlayMessage");
                float k = this.overlayMessageTime - partialTicks;
                int l = (int)(k * 255.0F / 20.0F);
                if (l > 255) {
                    l = 255;
                }

                if (l > 8) {
                    RenderSystem.pushMatrix();
                    RenderSystem.translatef(this.screenWidth / 2, this.screenHeight - 68, 0.0F);
                    RenderSystem.enableBlend();
                    RenderSystem.defaultBlendFunc();
                    int m = 16777215;
                    if (this.animateOverlayMessageColor) {
                        m = Mth.hsvToRgb(k / 50.0F, 0.7F, 0.6F) & 16777215;
                    }

                    int n = l << 24 & 0xFF000000;
                    int o = font.width(this.overlayMessageString);
                    this.drawBackdrop(matrixStack, font, -4, o, 16777215 | n);
                    font.draw(matrixStack, this.overlayMessageString, -o / 2, -4.0F, m | n);
                    RenderSystem.disableBlend();
                    RenderSystem.popMatrix();
                }

                this.minecraft.getProfiler().pop();
            }

            if (this.title != null && this.titleTime > 0) {
                this.minecraft.getProfiler().push("titleAndSubtitle");
                float p = this.titleTime - partialTicks;
                int q = 255;
                if (this.titleTime > this.titleFadeOutTime + this.titleStayTime) {
                    float r = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime - p;
                    q = (int)(r * 255.0F / this.titleFadeInTime);
                }

                if (this.titleTime <= this.titleFadeOutTime) {
                    q = (int)(p * 255.0F / this.titleFadeOutTime);
                }

                q = Mth.clamp(q, 0, 255);
                if (q > 8) {
                    RenderSystem.pushMatrix();
                    RenderSystem.translatef(this.screenWidth / 2, this.screenHeight / 2, 0.0F);
                    RenderSystem.enableBlend();
                    RenderSystem.defaultBlendFunc();
                    RenderSystem.pushMatrix();
                    RenderSystem.scalef(4.0F, 4.0F, 4.0F);
                    int s = q << 24 & 0xFF000000;
                    int t = font.width(this.title);
                    this.drawBackdrop(matrixStack, font, -10, t, 16777215 | s);
                    font.drawShadow(matrixStack, this.title, -t / 2, -10.0F, 16777215 | s);
                    RenderSystem.popMatrix();
                    if (this.subtitle != null) {
                        RenderSystem.pushMatrix();
                        RenderSystem.scalef(2.0F, 2.0F, 2.0F);
                        int u = font.width(this.subtitle);
                        this.drawBackdrop(matrixStack, font, 5, u, 16777215 | s);
                        font.drawShadow(matrixStack, this.subtitle, -u / 2, 5.0F, 16777215 | s);
                        RenderSystem.popMatrix();
                    }

                    RenderSystem.disableBlend();
                    RenderSystem.popMatrix();
                }

                this.minecraft.getProfiler().pop();
            }

            this.subtitleOverlay.render(matrixStack);
            Scoreboard scoreboard = this.minecraft.level.getScoreboard();
            Objective objective = null;
            PlayerTeam playerTeam = scoreboard.getPlayersTeam(this.minecraft.player.getScoreboardName());
            if (playerTeam != null) {
                int v = playerTeam.getColor().getId();
                if (v >= 0) {
                    objective = scoreboard.getDisplayObjective(3 + v);
                }
            }

            Objective objective2 = objective != null ? objective : scoreboard.getDisplayObjective(1);
            if (objective2 != null) {
                this.displayScoreboardSidebar(matrixStack, objective2);
            }

            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableAlphaTest();
            RenderSystem.pushMatrix();
            RenderSystem.translatef(0.0F, this.screenHeight - 48, 0.0F);
            this.minecraft.getProfiler().push("chat");
            this.chat.render(matrixStack, this.tickCount);
            this.minecraft.getProfiler().pop();
            RenderSystem.popMatrix();
            objective2 = scoreboard.getDisplayObjective(0);
            if (!this.minecraft.options.keyPlayerList.isDown()
                || this.minecraft.isLocalServer() && this.minecraft.player.connection.getOnlinePlayers().size() <= 1 && objective2 == null) {
                this.tabList.setVisible(false);
            } else {
                this.tabList.setVisible(true);
                this.tabList.render(matrixStack, this.screenWidth, scoreboard, objective2);
            }
        }

        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableAlphaTest();
    }

    private void drawBackdrop(PoseStack matrixStack, Font renderer, int i, int j, int k) {
        int l = this.minecraft.options.getBackgroundColor(0.0F);
        if (l != 0) {
            int m = -j / 2;
            fill(matrixStack, m - 2, i - 2, m + j + 2, i + 9 + 2, FastColor.ARGB32.multiply(l, k));
        }
    }

    private void renderCrosshair(PoseStack matrixStack) {
        Options options = this.minecraft.options;
        if (options.getCameraType().isFirstPerson()) {
            if (this.minecraft.gameMode.getPlayerMode() != GameType.SPECTATOR || this.canRenderCrosshairForSpectator(this.minecraft.hitResult)) {
                if (options.renderDebug && !options.hideGui && !this.minecraft.player.isReducedDebugInfo() && !options.reducedDebugInfo) {
                    RenderSystem.pushMatrix();
                    RenderSystem.translatef(this.screenWidth / 2, this.screenHeight / 2, this.getBlitOffset());
                    Camera camera = this.minecraft.gameRenderer.getMainCamera();
                    RenderSystem.rotatef(camera.getXRot(), -1.0F, 0.0F, 0.0F);
                    RenderSystem.rotatef(camera.getYRot(), 0.0F, 1.0F, 0.0F);
                    RenderSystem.scalef(-1.0F, -1.0F, -1.0F);
                    RenderSystem.renderCrosshair(10);
                    RenderSystem.popMatrix();
                } else {
                    RenderSystem.blendFuncSeparate(
                        GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR,
                        GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                        GlStateManager.SourceFactor.ONE,
                        GlStateManager.DestFactor.ZERO
                    );
                    int i = 15;
                    this.blit(matrixStack, (this.screenWidth - 15) / 2, (this.screenHeight - 15) / 2, 0, 0, 15, 15);
                    if (this.minecraft.options.attackIndicator == AttackIndicatorStatus.CROSSHAIR) {
                        float f = this.minecraft.player.getAttackStrengthScale(0.0F);
                        boolean bl = false;
                        if (this.minecraft.crosshairPickEntity != null && this.minecraft.crosshairPickEntity instanceof LivingEntity && f >= 1.0F) {
                            bl = this.minecraft.player.getCurrentItemAttackStrengthDelay() > 5.0F;
                            bl &= this.minecraft.crosshairPickEntity.isAlive();
                        }

                        int j = this.screenHeight / 2 - 7 + 16;
                        int k = this.screenWidth / 2 - 8;
                        if (bl) {
                            this.blit(matrixStack, k, j, 68, 94, 16, 16);
                        } else if (f < 1.0F) {
                            int l = (int)(f * 17.0F);
                            this.blit(matrixStack, k, j, 36, 94, 16, 4);
                            this.blit(matrixStack, k, j, 52, 94, l, 4);
                        }
                    }
                }
            }
        }
    }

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

    protected void renderEffects(PoseStack matrixStack) {
        Collection<MobEffectInstance> collection = this.minecraft.player.getActiveEffects();
        if (!collection.isEmpty()) {
            RenderSystem.enableBlend();
            int i = 0;
            int j = 0;
            MobEffectTextureManager mobEffectTextureManager = this.minecraft.getMobEffectTextures();
            List<Runnable> list = Lists.newArrayListWithExpectedSize(collection.size());
            this.minecraft.getTextureManager().bind(AbstractContainerScreen.INVENTORY_LOCATION);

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

                    RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    float f = 1.0F;
                    if (mobEffectInstance.isAmbient()) {
                        this.blit(matrixStack, k, l, 165, 166, 24, 24);
                    } else {
                        this.blit(matrixStack, k, l, 141, 166, 24, 24);
                        if (mobEffectInstance.getDuration() <= 200) {
                            int m = 10 - mobEffectInstance.getDuration() / 20;
                            f = Mth.clamp(mobEffectInstance.getDuration() / 10.0F / 5.0F * 0.5F, 0.0F, 0.5F)
                                + Mth.cos(mobEffectInstance.getDuration() * (float) Math.PI / 5.0F) * Mth.clamp(m / 10.0F * 0.25F, 0.0F, 0.25F);
                        }
                    }

                    TextureAtlasSprite textureAtlasSprite = mobEffectTextureManager.get(mobEffect);
                    int n = k;
                    int o = l;
                    float g = f;
                    list.add(() -> {
                        this.minecraft.getTextureManager().bind(textureAtlasSprite.atlas().location());
                        RenderSystem.color4f(1.0F, 1.0F, 1.0F, g);
                        blit(matrixStack, n + 3, o + 3, this.getBlitOffset(), 18, 18, textureAtlasSprite);
                    });
                }
            }

            list.forEach(Runnable::run);
        }
    }

    protected void renderHotbar(float partialTicks, PoseStack matrixStack) {
        Player player = this.getCameraPlayer();
        if (player != null) {
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            ItemStack itemStack = player.getOffhandItem();
            HumanoidArm humanoidArm = player.getMainArm().getOpposite();
            int i = this.screenWidth / 2;
            int j = this.getBlitOffset();
            int k = 182;
            int l = 91;
            this.setBlitOffset(-90);
            this.blit(matrixStack, i - 91, this.screenHeight - 22, 0, 0, 182, 22);
            this.blit(matrixStack, i - 91 - 1 + player.inventory.selected * 20, this.screenHeight - 22 - 1, 0, 22, 24, 22);
            if (!itemStack.isEmpty()) {
                if (humanoidArm == HumanoidArm.LEFT) {
                    this.blit(matrixStack, i - 91 - 29, this.screenHeight - 23, 24, 22, 29, 24);
                } else {
                    this.blit(matrixStack, i + 91, this.screenHeight - 23, 53, 22, 29, 24);
                }
            }

            this.setBlitOffset(j);
            RenderSystem.enableRescaleNormal();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            for (int m = 0; m < 9; m++) {
                int n = i - 90 + m * 20 + 2;
                int o = this.screenHeight - 16 - 3;
                this.renderSlot(n, o, partialTicks, player, player.inventory.items.get(m));
            }

            if (!itemStack.isEmpty()) {
                int p = this.screenHeight - 16 - 3;
                if (humanoidArm == HumanoidArm.LEFT) {
                    this.renderSlot(i - 91 - 26, p, partialTicks, player, itemStack);
                } else {
                    this.renderSlot(i + 91 + 10, p, partialTicks, player, itemStack);
                }
            }

            if (this.minecraft.options.attackIndicator == AttackIndicatorStatus.HOTBAR) {
                float f = this.minecraft.player.getAttackStrengthScale(0.0F);
                if (f < 1.0F) {
                    int q = this.screenHeight - 20;
                    int r = i + 91 + 6;
                    if (humanoidArm == HumanoidArm.RIGHT) {
                        r = i - 91 - 22;
                    }

                    this.minecraft.getTextureManager().bind(GuiComponent.GUI_ICONS_LOCATION);
                    int s = (int)(f * 19.0F);
                    RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    this.blit(matrixStack, r, q, 0, 94, 18, 18);
                    this.blit(matrixStack, r, q + 18 - s, 18, 112 - s, 18, s);
                }
            }

            RenderSystem.disableRescaleNormal();
            RenderSystem.disableBlend();
        }
    }

    public void renderJumpMeter(PoseStack matrixStack, int xPosition) {
        this.minecraft.getProfiler().push("jumpBar");
        this.minecraft.getTextureManager().bind(GuiComponent.GUI_ICONS_LOCATION);
        float f = this.minecraft.player.getJumpRidingScale();
        int i = 182;
        int j = (int)(f * 183.0F);
        int k = this.screenHeight - 32 + 3;
        this.blit(matrixStack, xPosition, k, 0, 84, 182, 5);
        if (j > 0) {
            this.blit(matrixStack, xPosition, k, 0, 89, j, 5);
        }

        this.minecraft.getProfiler().pop();
    }

    public void renderExperienceBar(PoseStack matrixStack, int xPos) {
        this.minecraft.getProfiler().push("expBar");
        this.minecraft.getTextureManager().bind(GuiComponent.GUI_ICONS_LOCATION);
        int i = this.minecraft.player.getXpNeededForNextLevel();
        if (i > 0) {
            int j = 182;
            int k = (int)(this.minecraft.player.experienceProgress * 183.0F);
            int l = this.screenHeight - 32 + 3;
            this.blit(matrixStack, xPos, l, 0, 64, 182, 5);
            if (k > 0) {
                this.blit(matrixStack, xPos, l, 0, 69, k, 5);
            }
        }

        this.minecraft.getProfiler().pop();
        if (this.minecraft.player.experienceLevel > 0) {
            this.minecraft.getProfiler().push("expLevel");
            String string = "" + this.minecraft.player.experienceLevel;
            int m = (this.screenWidth - this.getFont().width(string)) / 2;
            int n = this.screenHeight - 31 - 4;
            this.getFont().draw(matrixStack, string, m + 1, n, 0);
            this.getFont().draw(matrixStack, string, m - 1, n, 0);
            this.getFont().draw(matrixStack, string, m, n + 1, 0);
            this.getFont().draw(matrixStack, string, m, n - 1, 0);
            this.getFont().draw(matrixStack, string, m, n, 8453920);
            this.minecraft.getProfiler().pop();
        }
    }

    public void renderSelectedItemName(PoseStack matrixStack) {
        this.minecraft.getProfiler().push("selectedItemName");
        if (this.toolHighlightTimer > 0 && !this.lastToolHighlight.isEmpty()) {
            MutableComponent mutableComponent = new TextComponent("")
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
                RenderSystem.pushMatrix();
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                fill(matrixStack, j - 2, k - 2, j + i + 2, k + 9 + 2, this.minecraft.options.getBackgroundColor(0));
                this.getFont().drawShadow(matrixStack, mutableComponent, j, k, 16777215 + (l << 24));
                RenderSystem.disableBlend();
                RenderSystem.popMatrix();
            }
        }

        this.minecraft.getProfiler().pop();
    }

    public void renderDemoOverlay(PoseStack matrixStack) {
        this.minecraft.getProfiler().push("demo");
        Component component;
        if (this.minecraft.level.getGameTime() >= 120500L) {
            component = DEMO_EXPIRED_TEXT;
        } else {
            component = new TranslatableComponent("demo.remainingTime", StringUtil.formatTickDuration((int)(120500L - this.minecraft.level.getGameTime())));
        }

        int i = this.getFont().width(component);
        this.getFont().drawShadow(matrixStack, component, this.screenWidth - i - 10, 5.0F, 16777215);
        this.minecraft.getProfiler().pop();
    }

    private void displayScoreboardSidebar(PoseStack poseStack, Objective objective) {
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
            Component component2 = PlayerTeam.formatNameForTeam(playerTeam, new TextComponent(score.getOwner()));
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
            String string = ChatFormatting.RED + "" + score2.getScore();
            int s = o;
            int t = m - p * 9;
            int u = this.screenWidth - 3 + 2;
            fill(poseStack, s - 2, t, u, t + 9, q);
            this.getFont().draw(poseStack, component3, s, t, -1);
            this.getFont().draw(poseStack, string, u - this.getFont().width(string), t, -1);
            if (p == collection.size()) {
                fill(poseStack, s - 2, t - 9 - 1, u, t - 1, r);
                fill(poseStack, s - 2, t - 1, u, t, q);
                this.getFont().draw(poseStack, component, s + j / 2 - i / 2, t - 9, -1);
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

    private int getVehicleMaxHearts(LivingEntity mountEntity) {
        if (mountEntity != null && mountEntity.showVehicleHealth()) {
            float f = mountEntity.getMaxHealth();
            int i = (int)(f + 0.5F) / 2;
            if (i > 30) {
                i = 30;
            }

            return i;
        } else {
            return 0;
        }
    }

    private int getVisibleVehicleHeartRows(int mountHealth) {
        return (int)Math.ceil(mountHealth / 10.0);
    }

    private void renderPlayerHealth(PoseStack matrixStack) {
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
            float f = (float)player.getAttributeValue(Attributes.MAX_HEALTH);
            int p = Mth.ceil(player.getAbsorptionAmount());
            int q = Mth.ceil((f + p) / 2.0F / 10.0F);
            int r = Math.max(10 - (q - 2), 3);
            int s = o - (q - 1) * r - 10;
            int t = o - 10;
            int u = p;
            int v = player.getArmorValue();
            int w = -1;
            if (player.hasEffect(MobEffects.REGENERATION)) {
                w = this.tickCount % Mth.ceil(f + 5.0F);
            }

            this.minecraft.getProfiler().push("armor");

            for (int x = 0; x < 10; x++) {
                if (v > 0) {
                    int y = m + x * 8;
                    if (x * 2 + 1 < v) {
                        this.blit(matrixStack, y, s, 34, 9, 9, 9);
                    }

                    if (x * 2 + 1 == v) {
                        this.blit(matrixStack, y, s, 25, 9, 9, 9);
                    }

                    if (x * 2 + 1 > v) {
                        this.blit(matrixStack, y, s, 16, 9, 9, 9);
                    }
                }
            }

            this.minecraft.getProfiler().popPush("health");

            for (int z = Mth.ceil((f + p) / 2.0F) - 1; z >= 0; z--) {
                int ab = 16;
                if (player.hasEffect(MobEffects.POISON)) {
                    ab += 36;
                } else if (player.hasEffect(MobEffects.WITHER)) {
                    ab += 72;
                }

                int bb = 0;
                if (bl) {
                    bb = 1;
                }

                int cb = Mth.ceil((z + 1) / 10.0F) - 1;
                int db = m + z % 10 * 8;
                int eb = o - cb * r;
                if (i <= 4) {
                    eb += this.random.nextInt(2);
                }

                if (u <= 0 && z == w) {
                    eb -= 2;
                }

                int fb = 0;
                if (player.level.getLevelData().isHardcore()) {
                    fb = 5;
                }

                this.blit(matrixStack, db, eb, 16 + bb * 9, 9 * fb, 9, 9);
                if (bl) {
                    if (z * 2 + 1 < j) {
                        this.blit(matrixStack, db, eb, ab + 54, 9 * fb, 9, 9);
                    }

                    if (z * 2 + 1 == j) {
                        this.blit(matrixStack, db, eb, ab + 63, 9 * fb, 9, 9);
                    }
                }

                if (u > 0) {
                    if (u == p && p % 2 == 1) {
                        this.blit(matrixStack, db, eb, ab + 153, 9 * fb, 9, 9);
                        u--;
                    } else {
                        this.blit(matrixStack, db, eb, ab + 144, 9 * fb, 9, 9);
                        u -= 2;
                    }
                } else {
                    if (z * 2 + 1 < i) {
                        this.blit(matrixStack, db, eb, ab + 36, 9 * fb, 9, 9);
                    }

                    if (z * 2 + 1 == i) {
                        this.blit(matrixStack, db, eb, ab + 45, 9 * fb, 9, 9);
                    }
                }
            }

            LivingEntity livingEntity = this.getPlayerVehicleWithHealth();
            int gb = this.getVehicleMaxHearts(livingEntity);
            if (gb == 0) {
                this.minecraft.getProfiler().popPush("food");

                for (int hb = 0; hb < 10; hb++) {
                    int ib = o;
                    int jb = 16;
                    int kb = 0;
                    if (player.hasEffect(MobEffects.HUNGER)) {
                        jb += 36;
                        kb = 13;
                    }

                    if (player.getFoodData().getSaturationLevel() <= 0.0F && this.tickCount % (k * 3 + 1) == 0) {
                        ib += this.random.nextInt(3) - 1;
                    }

                    int lb = n - hb * 8 - 9;
                    this.blit(matrixStack, lb, ib, 16 + kb * 9, 27, 9, 9);
                    if (hb * 2 + 1 < k) {
                        this.blit(matrixStack, lb, ib, jb + 36, 27, 9, 9);
                    }

                    if (hb * 2 + 1 == k) {
                        this.blit(matrixStack, lb, ib, jb + 45, 27, 9, 9);
                    }
                }

                t -= 10;
            }

            this.minecraft.getProfiler().popPush("air");
            int mb = player.getMaxAirSupply();
            int nb = Math.min(player.getAirSupply(), mb);
            if (player.isEyeInFluid(FluidTags.WATER) || nb < mb) {
                int ob = this.getVisibleVehicleHeartRows(gb) - 1;
                t -= ob * 10;
                int pb = Mth.ceil((nb - 2) * 10.0 / mb);
                int qb = Mth.ceil(nb * 10.0 / mb) - pb;

                for (int rb = 0; rb < pb + qb; rb++) {
                    if (rb < pb) {
                        this.blit(matrixStack, n - rb * 8 - 9, t, 16, 18, 9, 9);
                    } else {
                        this.blit(matrixStack, n - rb * 8 - 9, t, 25, 18, 9, 9);
                    }
                }
            }

            this.minecraft.getProfiler().pop();
        }
    }

    private void renderVehicleHealth(PoseStack matrixStack) {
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
                        this.blit(matrixStack, s, m, 52 + r * 9, 9, 9, 9);
                        if (p * 2 + 1 + n < j) {
                            this.blit(matrixStack, s, m, 88, 9, 9, 9);
                        }

                        if (p * 2 + 1 + n == j) {
                            this.blit(matrixStack, s, m, 97, 9, 9, 9);
                        }
                    }

                    m -= 10;
                    n += 20;
                }
            }
        }
    }

    private void renderPumpkin() {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableAlphaTest();
        this.minecraft.getTextureManager().bind(PUMPKIN_BLUR_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(0.0, this.screenHeight, -90.0).uv(0.0F, 1.0F).endVertex();
        bufferBuilder.vertex(this.screenWidth, this.screenHeight, -90.0).uv(1.0F, 1.0F).endVertex();
        bufferBuilder.vertex(this.screenWidth, 0.0, -90.0).uv(1.0F, 0.0F).endVertex();
        bufferBuilder.vertex(0.0, 0.0, -90.0).uv(0.0F, 0.0F).endVertex();
        tesselator.end();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableAlphaTest();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void updateVignetteBrightness(Entity entity) {
        if (entity != null) {
            float f = Mth.clamp(1.0F - entity.getBrightness(), 0.0F, 1.0F);
            this.vignetteBrightness = (float)(this.vignetteBrightness + (f - this.vignetteBrightness) * 0.01);
        }
    }

    private void renderVignette(Entity entity) {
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
            RenderSystem.color4f(0.0F, f, f, 1.0F);
        } else {
            RenderSystem.color4f(this.vignetteBrightness, this.vignetteBrightness, this.vignetteBrightness, 1.0F);
        }

        this.minecraft.getTextureManager().bind(VIGNETTE_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(0.0, this.screenHeight, -90.0).uv(0.0F, 1.0F).endVertex();
        bufferBuilder.vertex(this.screenWidth, this.screenHeight, -90.0).uv(1.0F, 1.0F).endVertex();
        bufferBuilder.vertex(this.screenWidth, 0.0, -90.0).uv(1.0F, 0.0F).endVertex();
        bufferBuilder.vertex(0.0, 0.0, -90.0).uv(0.0F, 0.0F).endVertex();
        tesselator.end();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.defaultBlendFunc();
    }

    private void renderPortalOverlay(float timeInPortal) {
        if (timeInPortal < 1.0F) {
            timeInPortal *= timeInPortal;
            timeInPortal *= timeInPortal;
            timeInPortal = timeInPortal * 0.8F + 0.2F;
        }

        RenderSystem.disableAlphaTest();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.defaultBlendFunc();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, timeInPortal);
        this.minecraft.getTextureManager().bind(TextureAtlas.LOCATION_BLOCKS);
        TextureAtlasSprite textureAtlasSprite = this.minecraft
            .getBlockRenderer()
            .getBlockModelShaper()
            .getParticleIcon(Blocks.NETHER_PORTAL.defaultBlockState());
        float f = textureAtlasSprite.getU0();
        float g = textureAtlasSprite.getV0();
        float h = textureAtlasSprite.getU1();
        float i = textureAtlasSprite.getV1();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(0.0, this.screenHeight, -90.0).uv(f, i).endVertex();
        bufferBuilder.vertex(this.screenWidth, this.screenHeight, -90.0).uv(h, i).endVertex();
        bufferBuilder.vertex(this.screenWidth, 0.0, -90.0).uv(h, g).endVertex();
        bufferBuilder.vertex(0.0, 0.0, -90.0).uv(f, g).endVertex();
        tesselator.end();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.enableAlphaTest();
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderSlot(int i, int j, float f, Player player, ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            float g = itemStack.getPopTime() - f;
            if (g > 0.0F) {
                RenderSystem.pushMatrix();
                float h = 1.0F + g / 5.0F;
                RenderSystem.translatef(i + 8, j + 12, 0.0F);
                RenderSystem.scalef(1.0F / h, (h + 1.0F) / 2.0F, 1.0F);
                RenderSystem.translatef(-(i + 8), -(j + 12), 0.0F);
            }

            this.itemRenderer.renderAndDecorateItem(player, itemStack, i, j);
            if (g > 0.0F) {
                RenderSystem.popMatrix();
            }

            this.itemRenderer.renderGuiItemDecorations(this.minecraft.font, itemStack, i, j);
        }
    }

    /**
     * The update tick for the ingame UI
     */
    public void tick() {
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
            ItemStack itemStack = this.minecraft.player.inventory.getSelected();
            if (itemStack.isEmpty()) {
                this.toolHighlightTimer = 0;
            } else if (this.lastToolHighlight.isEmpty()
                || itemStack.getItem() != this.lastToolHighlight.getItem()
                || !itemStack.getHoverName().equals(this.lastToolHighlight.getHoverName())) {
                this.toolHighlightTimer = 40;
            } else if (this.toolHighlightTimer > 0) {
                this.toolHighlightTimer--;
            }

            this.lastToolHighlight = itemStack;
        }
    }

    public void setNowPlaying(Component component) {
        this.setOverlayMessage(new TranslatableComponent("record.nowPlaying", component), true);
    }

    public void setOverlayMessage(Component component, boolean animateColor) {
        this.overlayMessageString = component;
        this.overlayMessageTime = 60;
        this.animateOverlayMessageColor = animateColor;
    }

    public void setTitles(@Nullable Component component, @Nullable Component component2, int i, int j, int k) {
        if (component == null && component2 == null && i < 0 && j < 0 && k < 0) {
            this.title = null;
            this.subtitle = null;
            this.titleTime = 0;
        } else if (component != null) {
            this.title = component;
            this.titleTime = this.titleFadeInTime + this.titleStayTime + this.titleFadeOutTime;
        } else if (component2 != null) {
            this.subtitle = component2;
        } else {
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
    }

    public UUID guessChatUUID(Component component) {
        String string = StringDecomposer.getPlainText(component);
        String string2 = StringUtils.substringBetween(string, "<", ">");
        return string2 == null ? Util.NIL_UUID : this.minecraft.getPlayerSocialManager().getDiscoveredUUID(string2);
    }

    public void handleChat(ChatType chatType, Component component, UUID uUID) {
        if (!this.minecraft.isBlocked(uUID)) {
            if (!this.minecraft.options.hideMatchedNames || !this.minecraft.isBlocked(this.guessChatUUID(component))) {
                for (ChatListener chatListener : this.chatListeners.get(chatType)) {
                    chatListener.handle(chatType, component, uUID);
                }
            }
        }
    }

    /**
     * returns a pointer to the persistant Chat GUI, containing all previous chat messages and such
     */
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

    /**
     * Reset the GuiPlayerTabOverlay's message header and footer
     */
    public void onDisconnected() {
        this.tabList.reset();
        this.bossOverlay.reset();
        this.minecraft.getToasts().clear();
    }

    /**
     * Accessor for the GuiBossOverlay
     */
    public BossHealthOverlay getBossOverlay() {
        return this.bossOverlay;
    }

    public void clearCache() {
        this.debugScreen.clearChunkCache();
    }
}

