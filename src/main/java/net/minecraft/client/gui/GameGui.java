package net.minecraft.client.gui;

import com.google.common.base.Predicate;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Ordering;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.client.gui.overlay.BossEventOverlay;
import net.minecraft.client.gui.overlay.DebugOverlay;
import net.minecraft.client.gui.overlay.PlayerTabOverlay;
import net.minecraft.client.gui.overlay.SubtitleOverlay;
import net.minecraft.client.gui.screen.inventory.menu.InventoryMenuScreen;
import net.minecraft.client.gui.spectator.SpectatorGui;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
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
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.HitResult;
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
    private ItemStack itemInMainHand;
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
    private int lastHealth = 0;
    private int displayHealth = 0;
    private long lastHealthTime = 0L;
    private long lastHealthAnimationTime = 0L;

    public GameGui(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.itemRenderer = minecraft.getItemRenderer();
        this.debugOverlay = new DebugOverlay(minecraft);
        this.spectatorGui = new SpectatorGui(minecraft);
        this.chat = new ChatGui(minecraft);
        this.playerTabOverlay = new PlayerTabOverlay(minecraft, this);
        this.bossEventOverlay = new BossEventOverlay(minecraft);
        this.subtitleOverlay = new SubtitleOverlay(minecraft);
        this.resetTitleTimes();
    }

    public void resetTitleTimes() {
        this.titleFadeInTime = 10;
        this.titleDuration = 70;
        this.titleFadeOutTime = 20;
    }

    public void render(float f) {
        Window window = new Window(this.minecraft);
        int i = window.getWidth();
        int j = window.getHeight();
        TextRenderer textRenderer = this.getTextRenderer();
        this.minecraft.gameRenderer.setupGuiState();
        GlStateManager.enableBlend();
        if (Minecraft.isFancyGraphicsEnabled()) {
            this.renderVignette(this.minecraft.player.getBrightness(f), window);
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
        if (this.minecraft.options.perspective == 0 && itemStack != null && itemStack.getItem() == Item.byBlock(Blocks.PUMPKIN)) {
            this.renderPumpkinOverlay(window);
        }

        if (!this.minecraft.player.hasStatusEffect(StatusEffects.NAUSEA)) {
            float g = this.minecraft.player.lastPortalTime + (this.minecraft.player.portalTime - this.minecraft.player.lastPortalTime) * f;
            if (g > 0.0F) {
                this.renderNauseaOverlay(g, window);
            }
        }

        if (this.minecraft.interactionManager.hidesGui()) {
            this.spectatorGui.renderHotbar(window, f);
        } else {
            this.renderHotbar(window, f);
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(ICONS_LOCATION);
        GlStateManager.enableBlend();
        this.renderCrosshair(f, window);
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        this.minecraft.profiler.push("bossHealth");
        this.bossEventOverlay.render();
        this.minecraft.profiler.pop();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(ICONS_LOCATION);
        if (this.minecraft.interactionManager.hasStatusBars()) {
            this.renderStatusBars(window);
        }

        this.renderVehicleHealth(window);
        GlStateManager.disableBlend();
        if (this.minecraft.player.getSleepingTime() > 0) {
            this.minecraft.profiler.push("sleep");
            GlStateManager.disableDepthTest();
            GlStateManager.disableAlphaTest();
            int k = this.minecraft.player.getSleepingTime();
            float h = k / 100.0F;
            if (h > 1.0F) {
                h = 1.0F - (k - 100) / 10.0F;
            }

            int l = (int)(220.0F * h) << 24 | 1052704;
            fill(0, 0, i, j, l);
            GlStateManager.enableAlphaTest();
            GlStateManager.enableDepthTest();
            this.minecraft.profiler.pop();
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        int m = i / 2 - 91;
        if (this.minecraft.player.isRidingRideableMob()) {
            this.renderJumpBar(window, m);
        } else if (this.minecraft.interactionManager.hasXpBar()) {
            this.renderXpBar(window, m);
        }

        if (this.minecraft.options.itemInHandTooltips && !this.minecraft.interactionManager.hidesGui()) {
            this.renderMainHandMessage(window);
        } else if (this.minecraft.player.isSpectator()) {
            this.spectatorGui.renderTooltip(window);
        }

        if (this.minecraft.isDemo()) {
            this.renderDemoMessage(window);
        }

        this.renderStatusEffects(window);
        if (this.minecraft.options.debugEnabled) {
            this.debugOverlay.render(window);
        }

        if (this.overlayMessageCooldown > 0) {
            this.minecraft.profiler.push("overlayMessage");
            float n = this.overlayMessageCooldown - f;
            int o = (int)(n * 255.0F / 20.0F);
            if (o > 255) {
                o = 255;
            }

            if (o > 8) {
                GlStateManager.pushMatrix();
                GlStateManager.translatef(i / 2, j - 68, 0.0F);
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(
                    GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ZERO
                );
                int p = 16777215;
                if (this.overlayMessageTinted) {
                    p = MathHelper.toRgb(n / 50.0F, 0.7F, 0.6F) & 16777215;
                }

                textRenderer.draw(this.overlayMessage, -textRenderer.getWidth(this.overlayMessage) / 2, -4, p + (o << 24 & 0xFF000000));
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }

            this.minecraft.profiler.pop();
        }

        this.subtitleOverlay.render(window);
        if (this.titleTime > 0) {
            this.minecraft.profiler.push("titleAndSubtitle");
            float q = this.titleTime - f;
            int r = 255;
            if (this.titleTime > this.titleFadeOutTime + this.titleDuration) {
                float s = this.titleFadeInTime + this.titleDuration + this.titleFadeOutTime - q;
                r = (int)(s * 255.0F / this.titleFadeInTime);
            }

            if (this.titleTime <= this.titleFadeOutTime) {
                float t = q;
                r = (int)(t * 255.0F / this.titleFadeOutTime);
            }

            r = MathHelper.clamp(r, 0, 255);
            if (r > 8) {
                GlStateManager.pushMatrix();
                GlStateManager.translatef(i / 2, j / 2, 0.0F);
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(
                    GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ZERO
                );
                GlStateManager.pushMatrix();
                GlStateManager.scalef(4.0F, 4.0F, 4.0F);
                int u = r << 24 & 0xFF000000;
                textRenderer.draw(this.title, -textRenderer.getWidth(this.title) / 2, -10.0F, 16777215 | u, true);
                GlStateManager.popMatrix();
                GlStateManager.pushMatrix();
                GlStateManager.scalef(2.0F, 2.0F, 2.0F);
                textRenderer.draw(this.subtitle, -textRenderer.getWidth(this.subtitle) / 2, 5.0F, 16777215 | u, true);
                GlStateManager.popMatrix();
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }

            this.minecraft.profiler.pop();
        }

        Scoreboard scoreboard = this.minecraft.world.getScoreboard();
        ScoreboardObjective scoreboardObjective = null;
        Team team = scoreboard.getTeamOfMember(this.minecraft.player.getName());
        if (team != null) {
            int v = team.getColor().getId();
            if (v >= 0) {
                scoreboardObjective = scoreboard.getDisplayObjective(3 + v);
            }
        }

        ScoreboardObjective scoreboardObjective2 = scoreboardObjective != null ? scoreboardObjective : scoreboard.getDisplayObjective(1);
        if (scoreboardObjective2 != null) {
            this.renderScoreboardObjective(scoreboardObjective2, window);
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
        GlStateManager.translatef(0.0F, j - 48, 0.0F);
        this.minecraft.profiler.push("chat");
        this.chat.render(this.ticks);
        this.minecraft.profiler.pop();
        GlStateManager.popMatrix();
        scoreboardObjective2 = scoreboard.getDisplayObjective(0);
        if (!this.minecraft.options.playerListKey.isPressed()
            || this.minecraft.isIntegratedServerRunning()
                && this.minecraft.player.networkHandler.getOnlinePlayers().size() <= 1
                && scoreboardObjective2 == null) {
            this.playerTabOverlay.setVisible(false);
        } else {
            this.playerTabOverlay.setVisible(true);
            this.playerTabOverlay.render(i, scoreboard, scoreboardObjective2);
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableLighting();
        GlStateManager.enableAlphaTest();
        String string = this.minecraft.getVersionType();
    }

    private void renderCrosshair(float f, Window window) {
        GameOptions gameOptions = this.minecraft.options;
        if (gameOptions.perspective == 0) {
            if (this.minecraft.interactionManager.hidesGui() && this.minecraft.targetEntity == null) {
                HitResult hitResult = this.minecraft.crosshairTarget;
                if (hitResult == null || hitResult.type != HitResult.Type.BLOCK) {
                    return;
                }

                BlockPos blockPos = hitResult.getPos();
                if (!this.minecraft.world.getBlockState(blockPos).getBlock().hasBlockEntity()
                    || !(this.minecraft.world.getBlockEntity(blockPos) instanceof Inventory)) {
                    return;
                }
            }

            int i = window.getWidth();
            int j = window.getHeight();
            if (gameOptions.debugEnabled && !gameOptions.hideGui && !this.minecraft.player.hasReducedDebugInfo() && !gameOptions.reducedDebugInfo) {
                GlStateManager.pushMatrix();
                GlStateManager.translatef(i / 2, j / 2, this.drawOffset);
                Entity entity = this.minecraft.getCamera();
                GlStateManager.rotatef(entity.lastPitch + (entity.pitch - entity.lastPitch) * f, -1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(entity.lastYaw + (entity.yaw - entity.lastYaw) * f, 0.0F, 1.0F, 0.0F);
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
                GlStateManager.enableAlphaTest();
                this.drawTexture(i / 2 - 7, j / 2 - 7, 0, 0, 16, 16);
                if (this.minecraft.options.attackIndicator == 1) {
                    float g = this.minecraft.player.setAttackSpeed(0.0F);
                    if (g < 1.0F) {
                        int k = j / 2 - 7 + 16;
                        int l = i / 2 - 7;
                        int m = (int)(g * 17.0F);
                        this.drawTexture(l, k, 36, 94, 16, 4);
                        this.drawTexture(l, k, 52, 94, m, 4);
                    }
                }
            }
        }
    }

    protected void renderStatusEffects(Window window) {
        Collection<StatusEffectInstance> collection = this.minecraft.player.getStatusEffects();
        if (!collection.isEmpty()) {
            this.minecraft.getTextureManager().bind(InventoryMenuScreen.MENU_LOCATION);
            GlStateManager.enableBlend();
            int i = 0;
            int j = 0;

            for (StatusEffectInstance statusEffectInstance : Ordering.natural().reverse().sortedCopy(collection)) {
                StatusEffect statusEffect = statusEffectInstance.getEffect();
                if (statusEffect.hasIcon() && statusEffectInstance.hasParticles()) {
                    int k = window.getWidth();
                    int l = 1;
                    int m = statusEffect.getIconIndex();
                    float f = 1.0F;
                    if (statusEffect.isUsable()) {
                        i++;
                        k -= 25 * i;
                    } else {
                        j++;
                        k -= 25 * j;
                        l += 26;
                    }

                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    if (statusEffectInstance.isAmbient()) {
                        this.drawTexture(k, l, 165, 166, 24, 24);
                    } else {
                        this.drawTexture(k, l, 141, 166, 24, 24);
                        if (statusEffectInstance.getDuration() <= 200) {
                            int n = 10 - statusEffectInstance.getDuration() / 20;
                            f = MathHelper.clamp(statusEffectInstance.getDuration() / 10.0F / 5.0F * 0.5F, 0.0F, 0.5F)
                                + MathHelper.cos(statusEffectInstance.getDuration() * (float) Math.PI / 5.0F)
                                    * MathHelper.clamp(n / 10.0F * 0.25F, 0.0F, 0.25F);
                        }
                    }

                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, f);
                    this.drawTexture(k + 3, l + 3, m % 8 * 18, 198 + m / 8 * 18, 18, 18);
                }
            }
        }
    }

    protected void renderHotbar(Window window, float f) {
        if (this.minecraft.getCamera() instanceof PlayerEntity) {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            PlayerEntity playerEntity = (PlayerEntity)this.minecraft.getCamera();
            ItemStack itemStack = playerEntity.getItemInOffHand();
            Arm arm = playerEntity.getMainArm().opposite();
            int i = window.getWidth() / 2;
            float g = this.drawOffset;
            int j = 182;
            int k = 91;
            this.drawOffset = -90.0F;
            this.drawTexture(i - 91, window.getHeight() - 22, 0, 0, 182, 22);
            this.drawTexture(i - 91 - 1 + playerEntity.inventory.selectedSlot * 20, window.getHeight() - 22 - 1, 0, 22, 24, 22);
            if (itemStack != null) {
                if (arm == Arm.LEFT) {
                    this.drawTexture(i - 91 - 29, window.getHeight() - 23, 24, 22, 29, 24);
                } else {
                    this.drawTexture(i + 91, window.getHeight() - 23, 53, 22, 29, 24);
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
                int n = window.getHeight() - 16 - 3;
                this.renderItemSlot(m, n, f, playerEntity, playerEntity.inventory.items[l]);
            }

            if (itemStack != null) {
                int o = window.getHeight() - 16 - 3;
                if (arm == Arm.LEFT) {
                    this.renderItemSlot(i - 91 - 26, o, f, playerEntity, itemStack);
                } else {
                    this.renderItemSlot(i + 91 + 10, o, f, playerEntity, itemStack);
                }
            }

            if (this.minecraft.options.attackIndicator == 2) {
                float h = this.minecraft.player.setAttackSpeed(0.0F);
                if (h < 1.0F) {
                    int p = window.getHeight() - 20;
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

    public void renderJumpBar(Window window, int i) {
        this.minecraft.profiler.push("jumpBar");
        this.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
        float f = this.minecraft.player.getRidingJumpProgress();
        int j = 182;
        int k = (int)(f * (j + 1));
        int l = window.getHeight() - 32 + 3;
        this.drawTexture(i, l, 0, 84, j, 5);
        if (k > 0) {
            this.drawTexture(i, l, 0, 89, k, 5);
        }

        this.minecraft.profiler.pop();
    }

    public void renderXpBar(Window window, int i) {
        this.minecraft.profiler.push("expBar");
        this.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
        int j = this.minecraft.player.getNextLevelExperience();
        if (j > 0) {
            int k = 182;
            int l = (int)(this.minecraft.player.xpProgress * (k + 1));
            int m = window.getHeight() - 32 + 3;
            this.drawTexture(i, m, 0, 64, k, 5);
            if (l > 0) {
                this.drawTexture(i, m, 0, 69, l, 5);
            }
        }

        this.minecraft.profiler.pop();
        if (this.minecraft.player.xpLevel > 0) {
            this.minecraft.profiler.push("expLevel");
            int n = 8453920;
            String string = "" + this.minecraft.player.xpLevel;
            int o = (window.getWidth() - this.getTextRenderer().getWidth(string)) / 2;
            int p = window.getHeight() - 31 - 4;
            int q = 0;
            this.getTextRenderer().draw(string, o + 1, p, 0);
            this.getTextRenderer().draw(string, o - 1, p, 0);
            this.getTextRenderer().draw(string, o, p + 1, 0);
            this.getTextRenderer().draw(string, o, p - 1, 0);
            this.getTextRenderer().draw(string, o, p, n);
            this.minecraft.profiler.pop();
        }
    }

    public void renderMainHandMessage(Window window) {
        this.minecraft.profiler.push("selectedItemName");
        if (this.mainHandMessageTimer > 0 && this.itemInMainHand != null) {
            String string = this.itemInMainHand.getHoverName();
            if (this.itemInMainHand.hasCustomHoverName()) {
                string = Formatting.ITALIC + string;
            }

            int i = (window.getWidth() - this.getTextRenderer().getWidth(string)) / 2;
            int j = window.getHeight() - 59;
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
                this.getTextRenderer().drawWithShadow(string, i, j, 16777215 + (k << 24));
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }
        }

        this.minecraft.profiler.pop();
    }

    public void renderDemoMessage(Window window) {
        this.minecraft.profiler.push("demo");
        String string = "";
        if (this.minecraft.world.getTime() >= 120500L) {
            string = I18n.translate("demo.demoExpired");
        } else {
            string = I18n.translate("demo.remainingTime", StringUtils.getDurationString((int)(120500L - this.minecraft.world.getTime())));
        }

        int i = this.getTextRenderer().getWidth(string);
        this.getTextRenderer().drawWithShadow(string, window.getWidth() - i - 10, 5.0F, 16777215);
        this.minecraft.profiler.pop();
    }

    private void renderScoreboardObjective(ScoreboardObjective scoreboardObjective, Window window) {
        Scoreboard scoreboard = scoreboardObjective.getScoreboard();
        Collection<ScoreboardScore> collection = scoreboard.getScores(scoreboardObjective);
        List<ScoreboardScore> list = Lists.newArrayList(Iterables.filter(collection, new Predicate<ScoreboardScore>() {
            public boolean apply(@Nullable ScoreboardScore scoreboardScore) {
                return scoreboardScore.getOwner() != null && !scoreboardScore.getOwner().startsWith("#");
            }
        }));
        if (list.size() > 15) {
            collection = Lists.newArrayList(Iterables.skip(list, collection.size() - 15));
        } else {
            collection = list;
        }

        int i = this.getTextRenderer().getWidth(scoreboardObjective.getDisplayName());

        for (ScoreboardScore scoreboardScore : collection) {
            Team team = scoreboard.getTeamOfMember(scoreboardScore.getOwner());
            String string = Team.getMemberDisplayName(team, scoreboardScore.getOwner()) + ": " + Formatting.RED + scoreboardScore.get();
            i = Math.max(i, this.getTextRenderer().getWidth(string));
        }

        int j = collection.size() * this.getTextRenderer().fontHeight;
        int k = window.getHeight() / 2 + j / 3;
        int l = 3;
        int m = window.getWidth() - i - l;
        int n = 0;

        for (ScoreboardScore scoreboardScore2 : collection) {
            n++;
            Team team2 = scoreboard.getTeamOfMember(scoreboardScore2.getOwner());
            String string2 = Team.getMemberDisplayName(team2, scoreboardScore2.getOwner());
            String string3 = Formatting.RED + "" + scoreboardScore2.get();
            int o = m;
            int p = k - n * this.getTextRenderer().fontHeight;
            int q = window.getWidth() - l + 2;
            fill(o - 2, p, q, p + this.getTextRenderer().fontHeight, 1342177280);
            this.getTextRenderer().draw(string2, o, p, 553648127);
            this.getTextRenderer().draw(string3, q - this.getTextRenderer().getWidth(string3), p, 553648127);
            if (n == collection.size()) {
                String string4 = scoreboardObjective.getDisplayName();
                fill(o - 2, p - this.getTextRenderer().fontHeight - 1, q, p - 1, 1610612736);
                fill(o - 2, p - 1, q, p, 1342177280);
                this.getTextRenderer()
                    .draw(string4, o + i / 2 - this.getTextRenderer().getWidth(string4) / 2, p - this.getTextRenderer().fontHeight, 553648127);
            }
        }
    }

    private void renderStatusBars(Window window) {
        if (this.minecraft.getCamera() instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)this.minecraft.getCamera();
            int i = MathHelper.ceil(playerEntity.getHealth());
            boolean bl = this.lastHealthAnimationTime > this.ticks && (this.lastHealthAnimationTime - this.ticks) / 3L % 2L == 1L;
            if (i < this.lastHealth && playerEntity.invulnerableTimer > 0) {
                this.lastHealthTime = Minecraft.getTime();
                this.lastHealthAnimationTime = this.ticks + 20;
            } else if (i > this.lastHealth && playerEntity.invulnerableTimer > 0) {
                this.lastHealthTime = Minecraft.getTime();
                this.lastHealthAnimationTime = this.ticks + 10;
            }

            if (Minecraft.getTime() - this.lastHealthTime > 1000L) {
                this.lastHealth = i;
                this.displayHealth = i;
                this.lastHealthTime = Minecraft.getTime();
            }

            this.lastHealth = i;
            int j = this.displayHealth;
            this.random.setSeed(this.ticks * 312871);
            boolean bl2 = false;
            HungerManager hungerManager = playerEntity.getHungerManager();
            int k = hungerManager.getFoodLevel();
            int l = hungerManager.getLastFoodLevel();
            EntityAttributeInstance entityAttributeInstance = playerEntity.getAttribute(EntityAttributes.MAX_HEALTH);
            int m = window.getWidth() / 2 - 91;
            int n = window.getWidth() / 2 + 91;
            int o = window.getHeight() - 39;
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

            this.minecraft.profiler.push("armor");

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

            this.minecraft.profiler.swap("health");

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

            Entity entity = playerEntity.getMount();
            if (entity == null) {
                this.minecraft.profiler.swap("food");

                for (int gb = 0; gb < 10; gb++) {
                    int hb = o;
                    int ib = 16;
                    int jb = 0;
                    if (playerEntity.hasStatusEffect(StatusEffects.HUNGER)) {
                        ib += 36;
                        jb = 13;
                    }

                    if (playerEntity.getHungerManager().getSaturationLevel() <= 0.0F && this.ticks % (k * 3 + 1) == 0) {
                        hb += this.random.nextInt(3) - 1;
                    }

                    if (bl2) {
                        jb = 1;
                    }

                    int kb = n - gb * 8 - 9;
                    this.drawTexture(kb, hb, 16 + jb * 9, 27, 9, 9);
                    if (bl2) {
                        if (gb * 2 + 1 < l) {
                            this.drawTexture(kb, hb, ib + 54, 27, 9, 9);
                        }

                        if (gb * 2 + 1 == l) {
                            this.drawTexture(kb, hb, ib + 63, 27, 9, 9);
                        }
                    }

                    if (gb * 2 + 1 < k) {
                        this.drawTexture(kb, hb, ib + 36, 27, 9, 9);
                    }

                    if (gb * 2 + 1 == k) {
                        this.drawTexture(kb, hb, ib + 45, 27, 9, 9);
                    }
                }
            }

            this.minecraft.profiler.swap("air");
            if (playerEntity.isSubmergedIn(Material.WATER)) {
                int lb = this.minecraft.player.getBreath();
                int mb = MathHelper.ceil((lb - 2) * 10.0 / 300.0);
                int nb = MathHelper.ceil(lb * 10.0 / 300.0) - mb;

                for (int ob = 0; ob < mb + nb; ob++) {
                    if (ob < mb) {
                        this.drawTexture(n - ob * 8 - 9, t, 16, 18, 9, 9);
                    } else {
                        this.drawTexture(n - ob * 8 - 9, t, 25, 18, 9, 9);
                    }
                }
            }

            this.minecraft.profiler.pop();
        }
    }

    private void renderVehicleHealth(Window window) {
        if (this.minecraft.getCamera() instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)this.minecraft.getCamera();
            Entity entity = playerEntity.getMount();
            if (entity instanceof LivingEntity) {
                this.minecraft.profiler.swap("mountHealth");
                LivingEntity livingEntity = (LivingEntity)entity;
                int i = (int)Math.ceil(livingEntity.getHealth());
                float f = livingEntity.getMaxHealth();
                int j = (int)(f + 0.5F) / 2;
                if (j > 30) {
                    j = 30;
                }

                int k = window.getHeight() - 39;
                int l = window.getWidth() / 2 + 91;
                int m = k;
                int n = 0;
                boolean bl = false;

                while (j > 0) {
                    int o = Math.min(j, 10);
                    j -= o;

                    for (int p = 0; p < o; p++) {
                        int q = 52;
                        int r = 0;
                        if (bl) {
                            r = 1;
                        }

                        int s = l - p * 8 - 9;
                        this.drawTexture(s, m, q + r * 9, 9, 9, 9);
                        if (p * 2 + 1 + n < i) {
                            this.drawTexture(s, m, q + 36, 9, 9, 9);
                        }

                        if (p * 2 + 1 + n == i) {
                            this.drawTexture(s, m, q + 45, 9, 9, 9);
                        }
                    }

                    m -= 10;
                    n += 20;
                }
            }
        }
    }

    private void renderPumpkinOverlay(Window window) {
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
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(0.0, window.getHeight(), -90.0).texture(0.0, 1.0).nextVertex();
        bufferBuilder.vertex(window.getWidth(), window.getHeight(), -90.0).texture(1.0, 1.0).nextVertex();
        bufferBuilder.vertex(window.getWidth(), 0.0, -90.0).texture(1.0, 0.0).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, -90.0).texture(0.0, 0.0).nextVertex();
        tesselator.end();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepthTest();
        GlStateManager.enableAlphaTest();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderVignette(float f, Window window) {
        f = 1.0F - f;
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        WorldBorder worldBorder = this.minecraft.world.getWorldBorder();
        float g = (float)worldBorder.getDistanceFrom(this.minecraft.player);
        double d = Math.min(
            worldBorder.getSizeChangeSpeed() * worldBorder.getWarningTime() * 1000.0, Math.abs(worldBorder.getSizeLerpTarget() - worldBorder.getLerpSize())
        );
        double e = Math.max(worldBorder.getWarningDistance(), d);
        if (g < e) {
            g = 1.0F - (float)(g / e);
        } else {
            g = 0.0F;
        }

        this.vignetteBrightness = (float)(this.vignetteBrightness + (f - this.vignetteBrightness) * 0.01);
        GlStateManager.disableDepthTest();
        GlStateManager.depthMask(false);
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
        );
        if (g > 0.0F) {
            GlStateManager.color4f(0.0F, g, g, 1.0F);
        } else {
            GlStateManager.color4f(this.vignetteBrightness, this.vignetteBrightness, this.vignetteBrightness, 1.0F);
        }

        this.minecraft.getTextureManager().bind(VIGNETTE_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(0.0, window.getHeight(), -90.0).texture(0.0, 1.0).nextVertex();
        bufferBuilder.vertex(window.getWidth(), window.getHeight(), -90.0).texture(1.0, 1.0).nextVertex();
        bufferBuilder.vertex(window.getWidth(), 0.0, -90.0).texture(1.0, 0.0).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, -90.0).texture(0.0, 0.0).nextVertex();
        tesselator.end();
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

    private void renderNauseaOverlay(float f, Window window) {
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
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
        bufferBuilder.vertex(0.0, window.getHeight(), -90.0).texture(g, j).nextVertex();
        bufferBuilder.vertex(window.getWidth(), window.getHeight(), -90.0).texture(i, j).nextVertex();
        bufferBuilder.vertex(window.getWidth(), 0.0, -90.0).texture(i, h).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, -90.0).texture(g, h).nextVertex();
        tesselator.end();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepthTest();
        GlStateManager.enableAlphaTest();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderItemSlot(int i, int j, float f, PlayerEntity playerEntity, @Nullable ItemStack itemStack) {
        if (itemStack != null) {
            float g = itemStack.popAnimationTime - f;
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
        if (this.minecraft.player != null) {
            ItemStack itemStack = this.minecraft.player.inventory.getSelectedItem();
            if (itemStack == null) {
                this.mainHandMessageTimer = 0;
            } else if (this.itemInMainHand != null
                && itemStack.getItem() == this.itemInMainHand.getItem()
                && ItemStack.matchesNbt(itemStack, this.itemInMainHand)
                && (itemStack.isDamageable() || itemStack.getMetadata() == this.itemInMainHand.getMetadata())) {
                if (this.mainHandMessageTimer > 0) {
                    this.mainHandMessageTimer--;
                }
            } else {
                this.mainHandMessageTimer = 40;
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
    }

    public BossEventOverlay getBossEventOverlay() {
        return this.bossEventOverlay;
    }
}

