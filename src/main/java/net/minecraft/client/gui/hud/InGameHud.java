package net.minecraft.client.gui.hud;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import java.awt.Color;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4735;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.Window;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.border.WorldBorder;

@Environment(EnvType.CLIENT)
public class InGameHud extends DrawableHelper {
    private static final Identifier VIGNETTE = new Identifier("textures/misc/vignette.png");
    private static final Identifier WIDGETS = new Identifier("textures/gui/widgets.png");
    private static final Identifier PUMPKIN_BLUR = new Identifier("textures/misc/pumpkinblur.png");
    private final Random random = new Random();
    private final MinecraftClient client;
    private final ItemRenderer itemRenderer;
    private final ChatHud chatHud;
    private final StreamIndicatorHud streamIndicatorHud;
    private int ticks;
    private String overlayMessage = "";
    private int overlayRemaining;
    private boolean overlayTinted;
    public float vignetteDarkness = 1.0F;
    private int heldItemTooltipFade;
    private ItemStack heldItem;
    private final DebugHud debugHud;
    private final SpectatorHud spectatorHud;
    private final PlayerListHud playerListHud;
    private int titleTotalTicks;
    private String subtitle = "";
    private String title = "";
    private int titleFadeInTicks;
    private int titleRemainTicks;
    private int titleFadeOutTicks;
    private int renderHealthValue = 0;
    private int lastHealthValue = 0;
    private long lastHealthCheckTime = 0L;
    private long heartJumpEndTick = 0L;

    public InGameHud(MinecraftClient var1) {
        this.client = var1;
        this.itemRenderer = var1.getItemRenderer();
        this.debugHud = new DebugHud(var1);
        this.spectatorHud = new SpectatorHud(var1);
        this.chatHud = new ChatHud(var1);
        this.streamIndicatorHud = new StreamIndicatorHud(var1);
        this.playerListHud = new PlayerListHud(var1, this);
        this.setDefaultTitleFade();
    }

    public void setDefaultTitleFade() {
        this.titleFadeInTicks = 10;
        this.titleRemainTicks = 70;
        this.titleFadeOutTicks = 20;
    }

    public void render(float var1) {
        Window var2 = new Window(this.client, this.client.width, this.client.height);
        int var3 = var2.getWidth();
        int var4 = var2.getHeight();
        this.client.gameRenderer.setupHudMatrixMode();
        GlStateManager.enableBlend();
        if (MinecraftClient.isFancyGraphicsEnabled()) {
            this.renderVignetteOverlay(this.client.player.getBrightnessAtEyes(var1), var2);
        } else {
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        }

        ItemStack var5 = this.client.player.inventory.getArmor(3);
        if (this.client.options.perspective == 0 && var5 != null && var5.getItem() == Item.fromBlock(Blocks.PUMPKIN)) {
            this.renderPumpkinBlur(var2);
        }

        if (!this.client.player.hasStatusEffect(StatusEffect.NAUSEA)) {
            float var6 = this.client.player.lastTimeInPortal + (this.client.player.timeInPortal - this.client.player.lastTimeInPortal) * var1;
            if (var6 > 0.0F) {
                this.renderNausea(var6, var2);
            }
        }

        if (this.client.interactionManager.isSpectator()) {
            this.spectatorHud.render(var2, var1);
        } else {
            this.renderHotbar(var2, var1);
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(GUI_ICONS_TEXTURE);
        GlStateManager.enableBlend();
        if (this.showCrosshair()) {
            GlStateManager.blendFuncSeparate(775, 769, 1, 0);
            GlStateManager.enableAlphaTest();
            this.drawTexture(var3 / 2 - 7, var4 / 2 - 7, 0, 0, 16, 16);
        }

        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        this.client.profiler.push("bossHealth");
        this.renderBossBar();
        this.client.profiler.pop();
        if (this.client.interactionManager.hasStatusBars()) {
            this.renderStatusBars(var2);
        }

        GlStateManager.disableBlend();
        if (this.client.player.getSleepTimer() > 0) {
            this.client.profiler.push("sleep");
            GlStateManager.disableDepthTest();
            GlStateManager.disableAlphaTest();
            int var11 = this.client.player.getSleepTimer();
            float var7 = var11 / 100.0F;
            if (var7 > 1.0F) {
                var7 = 1.0F - (var11 - 100) / 10.0F;
            }

            int var8 = (int)(220.0F * var7) << 24 | 1052704;
            fill(0, 0, var3, var4, var8);
            GlStateManager.enableAlphaTest();
            GlStateManager.enableDepthTest();
            this.client.profiler.pop();
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        int var12 = var3 / 2 - 91;
        if (this.client.player.isRidingHorse()) {
            this.renderHorseHealth(var2, var12);
        } else if (this.client.interactionManager.hasExperienceBar()) {
            this.renderExperienceBar(var2, var12);
        }

        if (this.client.options.heldItemTooltips && !this.client.interactionManager.isSpectator()) {
            this.renderHeldItemName(var2);
        } else if (this.client.player.isSpectator()) {
            this.spectatorHud.render(var2);
        }

        if (this.client.isDemo()) {
            this.renderDemoTime(var2);
        }

        if (this.client.options.debugEnabled) {
            this.debugHud.render(var2);
        }

        if (this.overlayRemaining > 0) {
            this.client.profiler.push("overlayMessage");
            float var13 = this.overlayRemaining - var1;
            int var16 = (int)(var13 * 255.0F / 20.0F);
            if (var16 > 255) {
                var16 = 255;
            }

            if (var16 > 8) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(var3 / 2, var4 - 68, 0.0F);
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
                int var9 = 16777215;
                if (this.overlayTinted) {
                    var9 = Color.HSBtoRGB(var13 / 50.0F, 0.7F, 0.6F) & 16777215;
                }

                this.getFontRenderer()
                    .draw(this.overlayMessage, -this.getFontRenderer().getStringWidth(this.overlayMessage) / 2, -4, var9 + (var16 << 24 & 0xFF000000));
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }

            this.client.profiler.pop();
        }

        if (this.titleTotalTicks > 0) {
            this.client.profiler.push("titleAndSubtitle");
            float var14 = this.titleTotalTicks - var1;
            int var17 = 255;
            if (this.titleTotalTicks > this.titleFadeOutTicks + this.titleRemainTicks) {
                float var20 = this.titleFadeInTicks + this.titleRemainTicks + this.titleFadeOutTicks - var14;
                var17 = (int)(var20 * 255.0F / this.titleFadeInTicks);
            }

            if (this.titleTotalTicks <= this.titleFadeOutTicks) {
                float var21 = var14;
                var17 = (int)(var21 * 255.0F / this.titleFadeOutTicks);
            }

            var17 = MathHelper.clamp(var17, 0, 255);
            if (var17 > 8) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(var3 / 2, var4 / 2, 0.0F);
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
                GlStateManager.pushMatrix();
                GlStateManager.scale(4.0F, 4.0F, 4.0F);
                int var22 = var17 << 24 & 0xFF000000;
                this.getFontRenderer().draw(this.subtitle, -this.getFontRenderer().getStringWidth(this.subtitle) / 2, -10.0F, 16777215 | var22, true);
                GlStateManager.popMatrix();
                GlStateManager.pushMatrix();
                GlStateManager.scale(2.0F, 2.0F, 2.0F);
                this.getFontRenderer().draw(this.title, -this.getFontRenderer().getStringWidth(this.title) / 2, 5.0F, 16777215 | var22, true);
                GlStateManager.popMatrix();
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }

            this.client.profiler.pop();
        }

        Scoreboard var15 = this.client.world.getScoreboard();
        ScoreboardObjective var19 = null;
        Team var23 = var15.getPlayerTeam(this.client.player.getTranslationKey());
        if (var23 != null) {
            int var10 = var23.getFormatting().getColorIndex();
            if (var10 >= 0) {
                var19 = var15.getObjectiveForSlot(3 + var10);
            }
        }

        ScoreboardObjective var24 = var19 != null ? var19 : var15.getObjectiveForSlot(1);
        if (var24 != null) {
            this.renderScoreboardObjective(var24, var2);
        }

        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableAlphaTest();
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.0F, var4 - 48, 0.0F);
        this.client.profiler.push("chat");
        this.chatHud.render(this.ticks);
        this.client.profiler.pop();
        GlStateManager.popMatrix();
        var24 = var15.getObjectiveForSlot(0);
        if (!this.client.options.playerListKey.isPressed()
            || this.client.isIntegratedServerRunning() && this.client.player.networkHandler.getPlayerList().size() <= 1 && var24 == null) {
            this.playerListHud.tick(false);
        } else {
            this.playerListHud.tick(true);
            this.playerListHud.render(var3, var15, var24);
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableLighting();
        GlStateManager.enableAlphaTest();
    }

    protected void renderHotbar(Window var1, float var2) {
        if (this.client.getCameraEntity() instanceof PlayerEntity) {
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.client.getTextureManager().bindTexture(WIDGETS);
            PlayerEntity var3 = (PlayerEntity)this.client.getCameraEntity();
            int var4 = var1.getWidth() / 2;
            float var5 = this.zOffset;
            this.zOffset = -90.0F;
            this.drawTexture(var4 - 91, var1.getHeight() - 22, 0, 0, 182, 22);
            this.drawTexture(var4 - 91 - 1 + var3.inventory.selectedSlot * 20, var1.getHeight() - 22 - 1, 0, 22, 24, 22);
            this.zOffset = var5;
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            DiffuseLighting.enable();

            for (int var6 = 0; var6 < 9; var6++) {
                int var7 = var1.getWidth() / 2 - 90 + var6 * 20 + 2;
                int var8 = var1.getHeight() - 16 - 3;
                this.renderHotbarItem(var6, var7, var8, var2, var3);
            }

            DiffuseLighting.disable();
            GlStateManager.disableRescaleNormal();
            GlStateManager.disableBlend();
        }
    }

    public void renderHorseHealth(Window var1, int var2) {
        this.client.profiler.push("jumpBar");
        this.client.getTextureManager().bindTexture(DrawableHelper.GUI_ICONS_TEXTURE);
        float var3 = this.client.player.getMountJumpStrength();
        short var4 = 182;
        int var5 = (int)(var3 * (var4 + 1));
        int var6 = var1.getHeight() - 32 + 3;
        this.drawTexture(var2, var6, 0, 84, var4, 5);
        if (var5 > 0) {
            this.drawTexture(var2, var6, 0, 89, var5, 5);
        }

        this.client.profiler.pop();
    }

    public void renderExperienceBar(Window var1, int var2) {
        this.client.profiler.push("expBar");
        this.client.getTextureManager().bindTexture(DrawableHelper.GUI_ICONS_TEXTURE);
        int var3 = this.client.player.getNextLevelExperience();
        if (var3 > 0) {
            short var4 = 182;
            int var5 = (int)(this.client.player.experienceProgress * (var4 + 1));
            int var6 = var1.getHeight() - 32 + 3;
            this.drawTexture(var2, var6, 0, 64, var4, 5);
            if (var5 > 0) {
                this.drawTexture(var2, var6, 0, 69, var5, 5);
            }
        }

        this.client.profiler.pop();
        if (this.client.player.experienceLevel > 0) {
            this.client.profiler.push("expLevel");
            int var9 = 8453920;
            String var10 = "" + this.client.player.experienceLevel;
            int var11 = (var1.getWidth() - this.getFontRenderer().getStringWidth(var10)) / 2;
            int var7 = var1.getHeight() - 31 - 4;
            boolean var8 = false;
            this.getFontRenderer().draw(var10, var11 + 1, var7, 0);
            this.getFontRenderer().draw(var10, var11 - 1, var7, 0);
            this.getFontRenderer().draw(var10, var11, var7 + 1, 0);
            this.getFontRenderer().draw(var10, var11, var7 - 1, 0);
            this.getFontRenderer().draw(var10, var11, var7, var9);
            this.client.profiler.pop();
        }
    }

    public void renderHeldItemName(Window var1) {
        this.client.profiler.push("toolHighlight");
        if (this.heldItemTooltipFade > 0 && this.heldItem != null) {
            Serializable var2 = this.heldItem.getCustomName();
            if (this.heldItem.hasCustomName()) {
                var2 = Formatting.ITALIC + var2;
            }

            int var3 = (var1.getWidth() - this.getFontRenderer().getStringWidth(var2)) / 2;
            int var4 = var1.getHeight() - 59;
            if (!this.client.interactionManager.hasStatusBars()) {
                var4 += 14;
            }

            int var5 = (int)(this.heldItemTooltipFade * 256.0F / 10.0F);
            if (var5 > 255) {
                var5 = 255;
            }

            if (var5 > 0) {
                GlStateManager.pushMatrix();
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
                this.getFontRenderer().drawWithShadow(var2, var3, var4, 16777215 + (var5 << 24));
                GlStateManager.disableBlend();
                GlStateManager.popMatrix();
            }
        }

        this.client.profiler.pop();
    }

    public void renderDemoTime(Window var1) {
        this.client.profiler.push("demo");
        String var2 = "";
        if (this.client.world.getLastUpdateTime() >= 120500L) {
            var2 = I18n.translate("demo.demoExpired");
        } else {
            var2 = I18n.translate("demo.remainingTime", ChatUtil.ticksToString((int)(120500L - this.client.world.getLastUpdateTime())));
        }

        int var3 = this.getFontRenderer().getStringWidth(var2);
        this.getFontRenderer().drawWithShadow(var2, var1.getWidth() - var3 - 10, 5.0F, 16777215);
        this.client.profiler.pop();
    }

    protected boolean showCrosshair() {
        if (this.client.options.debugEnabled && !this.client.player.getReducedDebugInfo() && !this.client.options.reducedDebugInfo) {
            return false;
        }

        if (this.client.interactionManager.isSpectator()) {
            if (this.client.targetedEntity != null) {
                return true;
            }

            if (this.client.result != null && this.client.result.hitResult == HitResultType.BLOCK) {
                BlockPos var1 = this.client.result.getBlockPos();
                if (this.client.world.getBlockEntity(var1) instanceof Inventory) {
                    return true;
                }
            }

            return false;
        } else {
            return true;
        }
    }

    public void renderStreamIndicator(Window var1) {
        this.streamIndicatorHud.render(var1.getWidth() - 10, 10);
    }

    private void renderScoreboardObjective(ScoreboardObjective var1, Window var2) {
        Scoreboard var3 = var1.getScoreboard();
        ArrayList var4 = var3.getAllPlayerScores(var1);
        ArrayList var5 = Lists.newArrayList(Iterables.filter(var4, new class_4735(this)));
        if (var5.size() > 15) {
            var4 = Lists.newArrayList(Iterables.skip(var5, var4.size() - 15));
        } else {
            var4 = var5;
        }

        int var6 = this.getFontRenderer().getStringWidth(var1.getDisplayName());

        for (ScoreboardPlayerScore var8 : var4) {
            Team var9 = var3.getPlayerTeam(var8.getPlayerName());
            String var10 = Team.decorateName(var9, var8.getPlayerName()) + ": " + Formatting.RED + var8.getScore();
            var6 = Math.max(var6, this.getFontRenderer().getStringWidth(var10));
        }

        int var22 = var4.size() * this.getFontRenderer().fontHeight;
        int var23 = var2.getHeight() / 2 + var22 / 3;
        byte var24 = 3;
        int var25 = var2.getWidth() - var6 - var24;
        int var11 = 0;

        for (ScoreboardPlayerScore var13 : var4) {
            var11++;
            Team var14 = var3.getPlayerTeam(var13.getPlayerName());
            String var15 = Team.decorateName(var14, var13.getPlayerName());
            String var16 = Formatting.RED + "" + var13.getScore();
            int var17 = var25;
            int var18 = var23 - var11 * this.getFontRenderer().fontHeight;
            int var19 = var2.getWidth() - var24 + 2;
            fill(var17 - 2, var18, var19, var18 + this.getFontRenderer().fontHeight, 1342177280);
            this.getFontRenderer().draw(var15, var17, var18, 553648127);
            this.getFontRenderer().draw(var16, var19 - this.getFontRenderer().getStringWidth(var16), var18, 553648127);
            if (var11 == var4.size()) {
                String var20 = var1.getDisplayName();
                fill(var17 - 2, var18 - this.getFontRenderer().fontHeight - 1, var19, var18 - 1, 1610612736);
                fill(var17 - 2, var18 - 1, var19, var18, 1342177280);
                this.getFontRenderer()
                    .draw(var20, var17 + var6 / 2 - this.getFontRenderer().getStringWidth(var20) / 2, var18 - this.getFontRenderer().fontHeight, 553648127);
            }
        }
    }

    private void renderStatusBars(Window var1) {
        if (this.client.getCameraEntity() instanceof PlayerEntity) {
            PlayerEntity var2 = (PlayerEntity)this.client.getCameraEntity();
            int var3 = MathHelper.ceil(var2.getHealth());
            boolean var4 = this.heartJumpEndTick > this.ticks && (this.heartJumpEndTick - this.ticks) / 3L % 2L == 1L;
            if (var3 < this.renderHealthValue && var2.timeUntilRegen > 0) {
                this.lastHealthCheckTime = MinecraftClient.getTime();
                this.heartJumpEndTick = this.ticks + 20;
            } else if (var3 > this.renderHealthValue && var2.timeUntilRegen > 0) {
                this.lastHealthCheckTime = MinecraftClient.getTime();
                this.heartJumpEndTick = this.ticks + 10;
            }

            if (MinecraftClient.getTime() - this.lastHealthCheckTime > 1000L) {
                this.renderHealthValue = var3;
                this.lastHealthValue = var3;
                this.lastHealthCheckTime = MinecraftClient.getTime();
            }

            this.renderHealthValue = var3;
            int var5 = this.lastHealthValue;
            this.random.setSeed(this.ticks * 312871);
            boolean var6 = false;
            HungerManager var7 = var2.getHungerManager();
            int var8 = var7.getFoodLevel();
            int var9 = var7.getPrevFoodLevel();
            EntityAttributeInstance var10 = var2.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH);
            int var11 = var1.getWidth() / 2 - 91;
            int var12 = var1.getWidth() / 2 + 91;
            int var13 = var1.getHeight() - 39;
            float var14 = (float)var10.getValue();
            float var15 = var2.getAbsorption();
            int var16 = MathHelper.ceil((var14 + var15) / 2.0F / 10.0F);
            int var17 = Math.max(10 - (var16 - 2), 3);
            int var18 = var13 - (var16 - 1) * var17 - 10;
            float var19 = var15;
            int var20 = var2.getArmorProtectionValue();
            int var21 = -1;
            if (var2.hasStatusEffect(StatusEffect.REGENERATION)) {
                var21 = this.ticks % MathHelper.ceil(var14 + 5.0F);
            }

            this.client.profiler.push("armor");

            for (int var22 = 0; var22 < 10; var22++) {
                if (var20 > 0) {
                    int var23 = var11 + var22 * 8;
                    if (var22 * 2 + 1 < var20) {
                        this.drawTexture(var23, var18, 34, 9, 9, 9);
                    }

                    if (var22 * 2 + 1 == var20) {
                        this.drawTexture(var23, var18, 25, 9, 9, 9);
                    }

                    if (var22 * 2 + 1 > var20) {
                        this.drawTexture(var23, var18, 16, 9, 9, 9);
                    }
                }
            }

            this.client.profiler.swap("health");

            for (int var34 = MathHelper.ceil((var14 + var15) / 2.0F) - 1; var34 >= 0; var34--) {
                byte var36 = 16;
                if (var2.hasStatusEffect(StatusEffect.POISON)) {
                    var36 += 36;
                } else if (var2.hasStatusEffect(StatusEffect.WITHER)) {
                    var36 += 72;
                }

                byte var24 = 0;
                if (var4) {
                    var24 = 1;
                }

                int var25 = MathHelper.ceil((var34 + 1) / 10.0F) - 1;
                int var26 = var11 + var34 % 10 * 8;
                int var27 = var13 - var25 * var17;
                if (var3 <= 4) {
                    var27 += this.random.nextInt(2);
                }

                if (var34 == var21) {
                    var27 -= 2;
                }

                byte var28 = 0;
                if (var2.world.getLevelProperties().isHardcore()) {
                    var28 = 5;
                }

                this.drawTexture(var26, var27, 16 + var24 * 9, 9 * var28, 9, 9);
                if (var4) {
                    if (var34 * 2 + 1 < var5) {
                        this.drawTexture(var26, var27, var36 + 54, 9 * var28, 9, 9);
                    }

                    if (var34 * 2 + 1 == var5) {
                        this.drawTexture(var26, var27, var36 + 63, 9 * var28, 9, 9);
                    }
                }

                if (var19 > 0.0F) {
                    if (var19 == var15 && var15 % 2.0F == 1.0F) {
                        this.drawTexture(var26, var27, var36 + 153, 9 * var28, 9, 9);
                    } else {
                        this.drawTexture(var26, var27, var36 + 144, 9 * var28, 9, 9);
                    }

                    var19 -= 2.0F;
                } else {
                    if (var34 * 2 + 1 < var3) {
                        this.drawTexture(var26, var27, var36 + 36, 9 * var28, 9, 9);
                    }

                    if (var34 * 2 + 1 == var3) {
                        this.drawTexture(var26, var27, var36 + 45, 9 * var28, 9, 9);
                    }
                }
            }

            Entity var35 = var2.vehicle;
            if (var35 == null) {
                this.client.profiler.swap("food");

                for (int var37 = 0; var37 < 10; var37++) {
                    int var40 = var13;
                    byte var43 = 16;
                    byte var46 = 0;
                    if (var2.hasStatusEffect(StatusEffect.HUNGER)) {
                        var43 += 36;
                        var46 = 13;
                    }

                    if (var2.getHungerManager().getSaturationLevel() <= 0.0F && this.ticks % (var8 * 3 + 1) == 0) {
                        var40 += this.random.nextInt(3) - 1;
                    }

                    if (var6) {
                        var46 = 1;
                    }

                    int var49 = var12 - var37 * 8 - 9;
                    this.drawTexture(var49, var40, 16 + var46 * 9, 27, 9, 9);
                    if (var6) {
                        if (var37 * 2 + 1 < var9) {
                            this.drawTexture(var49, var40, var43 + 54, 27, 9, 9);
                        }

                        if (var37 * 2 + 1 == var9) {
                            this.drawTexture(var49, var40, var43 + 63, 27, 9, 9);
                        }
                    }

                    if (var37 * 2 + 1 < var8) {
                        this.drawTexture(var49, var40, var43 + 36, 27, 9, 9);
                    }

                    if (var37 * 2 + 1 == var8) {
                        this.drawTexture(var49, var40, var43 + 45, 27, 9, 9);
                    }
                }
            } else if (var35 instanceof LivingEntity) {
                this.client.profiler.swap("mountHealth");
                LivingEntity var38 = (LivingEntity)var35;
                int var41 = (int)Math.ceil(var38.getHealth());
                float var44 = var38.getMaxHealth();
                int var47 = (int)(var44 + 0.5F) / 2;
                if (var47 > 30) {
                    var47 = 30;
                }

                int var50 = var13;

                for (byte var51 = 0; var47 > 0; var51 += 20) {
                    int var29 = Math.min(var47, 10);
                    var47 -= var29;

                    for (int var30 = 0; var30 < var29; var30++) {
                        byte var31 = 52;
                        byte var32 = 0;
                        if (var6) {
                            var32 = 1;
                        }

                        int var33 = var12 - var30 * 8 - 9;
                        this.drawTexture(var33, var50, var31 + var32 * 9, 9, 9, 9);
                        if (var30 * 2 + 1 + var51 < var41) {
                            this.drawTexture(var33, var50, var31 + 36, 9, 9, 9);
                        }

                        if (var30 * 2 + 1 + var51 == var41) {
                            this.drawTexture(var33, var50, var31 + 45, 9, 9, 9);
                        }
                    }

                    var50 -= 10;
                }
            }

            this.client.profiler.swap("air");
            if (var2.isSubmergedIn(Material.WATER)) {
                int var39 = this.client.player.getAir();
                int var42 = MathHelper.ceil((var39 - 2) * 10.0 / 300.0);
                int var45 = MathHelper.ceil(var39 * 10.0 / 300.0) - var42;

                for (int var48 = 0; var48 < var42 + var45; var48++) {
                    if (var48 < var42) {
                        this.drawTexture(var12 - var48 * 8 - 9, var18, 16, 18, 9, 9);
                    } else {
                        this.drawTexture(var12 - var48 * 8 - 9, var18, 25, 18, 9, 9);
                    }
                }
            }

            this.client.profiler.pop();
        }
    }

    private void renderBossBar() {
        if (BossBar.name != null && BossBar.framesToLive > 0) {
            BossBar.framesToLive--;
            TextRenderer var1 = this.client.textRenderer;
            Window var2 = new Window(this.client, this.client.width, this.client.height);
            int var3 = var2.getWidth();
            short var4 = 182;
            int var5 = var3 / 2 - var4 / 2;
            int var6 = (int)(BossBar.percent * (var4 + 1));
            byte var7 = 12;
            this.drawTexture(var5, var7, 0, 74, var4, 5);
            this.drawTexture(var5, var7, 0, 74, var4, 5);
            if (var6 > 0) {
                this.drawTexture(var5, var7, 0, 79, var6, 5);
            }

            String var8 = BossBar.name;
            this.getFontRenderer().drawWithShadow(var8, var3 / 2 - this.getFontRenderer().getStringWidth(var8) / 2, var7 - 10, 16777215);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            this.client.getTextureManager().bindTexture(GUI_ICONS_TEXTURE);
        }
    }

    private void renderPumpkinBlur(Window var1) {
        GlStateManager.disableDepthTest();
        GlStateManager.depthMask(false);
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableAlphaTest();
        this.client.getTextureManager().bindTexture(PUMPKIN_BLUR);
        Tessellator var2 = Tessellator.getInstance();
        BufferBuilder var3 = var2.getBuffer();
        var3.method_21806();
        var3.method_9728(0.0, var1.getHeight(), -90.0, 0.0, 1.0);
        var3.method_9728(var1.getWidth(), var1.getHeight(), -90.0, 1.0, 1.0);
        var3.method_9728(var1.getWidth(), 0.0, -90.0, 1.0, 0.0);
        var3.method_9728(0.0, 0.0, -90.0, 0.0, 0.0);
        var2.method_9927();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepthTest();
        GlStateManager.enableAlphaTest();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderVignetteOverlay(float var1, Window var2) {
        var1 = 1.0F - var1;
        var1 = MathHelper.clamp(var1, 0.0F, 1.0F);
        WorldBorder var3 = this.client.world.getWorldBorder();
        float var4 = (float)var3.getDistanceInsideBorder(this.client.player);
        double var5 = Math.min(var3.getShrinkingSpeed() * var3.getWarningTime() * 1000.0, Math.abs(var3.getTargetSize() - var3.getOldSize()));
        double var7 = Math.max(var3.getWarningBlocks(), var5);
        if (var4 < var7) {
            var4 = 1.0F - (float)(var4 / var7);
        } else {
            var4 = 0.0F;
        }

        this.vignetteDarkness = (float)(this.vignetteDarkness + (var1 - this.vignetteDarkness) * 0.01);
        GlStateManager.disableDepthTest();
        GlStateManager.depthMask(false);
        GlStateManager.blendFuncSeparate(0, 769, 1, 0);
        if (var4 > 0.0F) {
            GlStateManager.color(0.0F, var4, var4, 1.0F);
        } else {
            GlStateManager.color(this.vignetteDarkness, this.vignetteDarkness, this.vignetteDarkness, 1.0F);
        }

        this.client.getTextureManager().bindTexture(VIGNETTE);
        Tessellator var9 = Tessellator.getInstance();
        BufferBuilder var10 = var9.getBuffer();
        var10.method_21806();
        var10.method_9728(0.0, var2.getHeight(), -90.0, 0.0, 1.0);
        var10.method_9728(var2.getWidth(), var2.getHeight(), -90.0, 1.0, 1.0);
        var10.method_9728(var2.getWidth(), 0.0, -90.0, 1.0, 0.0);
        var10.method_9728(0.0, 0.0, -90.0, 0.0, 0.0);
        var9.method_9927();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepthTest();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
    }

    private void renderNausea(float var1, Window var2) {
        if (var1 < 1.0F) {
            var1 *= var1;
            var1 *= var1;
            var1 = var1 * 0.8F + 0.2F;
        }

        GlStateManager.disableAlphaTest();
        GlStateManager.disableDepthTest();
        GlStateManager.depthMask(false);
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.color(1.0F, 1.0F, 1.0F, var1);
        this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        Sprite var3 = this.client.getBlockRenderManager().getModels().getParticleSprite(Blocks.NETHER_PORTAL.getDefaultState());
        float var4 = var3.getMinU();
        float var5 = var3.getMinV();
        float var6 = var3.getMaxU();
        float var7 = var3.getMaxV();
        Tessellator var8 = Tessellator.getInstance();
        BufferBuilder var9 = var8.getBuffer();
        var9.method_21806();
        var9.method_9728(0.0, var2.getHeight(), -90.0, var4, var7);
        var9.method_9728(var2.getWidth(), var2.getHeight(), -90.0, var6, var7);
        var9.method_9728(var2.getWidth(), 0.0, -90.0, var6, var5);
        var9.method_9728(0.0, 0.0, -90.0, var4, var5);
        var8.method_9927();
        GlStateManager.depthMask(true);
        GlStateManager.enableDepthTest();
        GlStateManager.enableAlphaTest();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderHotbarItem(int var1, int var2, int var3, float var4, PlayerEntity var5) {
        ItemStack var6 = var5.inventory.main[var1];
        if (var6 != null) {
            float var7 = var6.pickupTick - var4;
            if (var7 > 0.0F) {
                GlStateManager.pushMatrix();
                float var8 = 1.0F + var7 / 5.0F;
                GlStateManager.translate(var2 + 8, var3 + 12, 0.0F);
                GlStateManager.scale(1.0F / var8, (var8 + 1.0F) / 2.0F, 1.0F);
                GlStateManager.translate(-(var2 + 8), -(var3 + 12), 0.0F);
            }

            this.itemRenderer.renderInGuiWithOverrides(var6, var2, var3);
            if (var7 > 0.0F) {
                GlStateManager.popMatrix();
            }

            this.itemRenderer.renderGuiItemOverlay(this.client.textRenderer, var6, var2, var3);
        }
    }

    public void tick() {
        if (this.overlayRemaining > 0) {
            this.overlayRemaining--;
        }

        if (this.titleTotalTicks > 0) {
            this.titleTotalTicks--;
            if (this.titleTotalTicks <= 0) {
                this.subtitle = "";
                this.title = "";
            }
        }

        this.ticks++;
        this.streamIndicatorHud.tick();
        if (this.client.player != null) {
            ItemStack var1 = this.client.player.inventory.getMainHandStack();
            if (var1 == null) {
                this.heldItemTooltipFade = 0;
            } else if (this.heldItem != null
                && var1.getItem() == this.heldItem.getItem()
                && ItemStack.equalsIgnoreDamage(var1, this.heldItem)
                && (var1.isDamageable() || var1.getData() == this.heldItem.getData())) {
                if (this.heldItemTooltipFade > 0) {
                    this.heldItemTooltipFade--;
                }
            } else {
                this.heldItemTooltipFade = 40;
            }

            this.heldItem = var1;
        }
    }

    public void setRecordPlayingOverlay(String var1) {
        this.setOverlayMessage(I18n.translate("record.nowPlaying", var1), true);
    }

    public void setOverlayMessage(String var1, boolean var2) {
        this.overlayMessage = var1;
        this.overlayRemaining = 60;
        this.overlayTinted = var2;
    }

    public void setTitles(String var1, String var2, int var3, int var4, int var5) {
        if (var1 == null && var2 == null && var3 < 0 && var4 < 0 && var5 < 0) {
            this.subtitle = "";
            this.title = "";
            this.titleTotalTicks = 0;
        } else if (var1 != null) {
            this.subtitle = var1;
            this.titleTotalTicks = this.titleFadeInTicks + this.titleRemainTicks + this.titleFadeOutTicks;
        } else if (var2 != null) {
            this.title = var2;
        } else {
            if (var3 >= 0) {
                this.titleFadeInTicks = var3;
            }

            if (var4 >= 0) {
                this.titleRemainTicks = var4;
            }

            if (var5 >= 0) {
                this.titleFadeOutTicks = var5;
            }

            if (this.titleTotalTicks > 0) {
                this.titleTotalTicks = this.titleFadeInTicks + this.titleRemainTicks + this.titleFadeOutTicks;
            }
        }
    }

    public void setOverlayMessage(Text var1, boolean var2) {
        this.setOverlayMessage(var1.asUnformattedString(), var2);
    }

    public ChatHud getChatHud() {
        return this.chatHud;
    }

    public int getTicks() {
        return this.ticks;
    }

    public TextRenderer getFontRenderer() {
        return this.client.textRenderer;
    }

    public SpectatorHud getSpectatorHud() {
        return this.spectatorHud;
    }

    public PlayerListHud getPlayerListWidget() {
        return this.playerListHud;
    }

    public void resetDebugHudChunk() {
        this.playerListHud.clear();
    }
}

