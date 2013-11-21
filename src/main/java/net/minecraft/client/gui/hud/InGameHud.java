package net.minecraft.client.gui.hud;

import com.mojang.blaze3d.platform.GLX;
import java.awt.Color;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Texture;
import net.minecraft.client.class_482;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.Window;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.Chunk;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class InGameHud extends DrawableHelper {
    private static final Identifier VIGNETTE = new Identifier("textures/misc/vignette.png");
    private static final Identifier WIDGETS = new Identifier("textures/gui/widgets.png");
    private static final Identifier PUMPKIN_BLUR = new Identifier("textures/misc/pumpkinblur.png");
    private static final ItemRenderer itemRenderer = new ItemRenderer();
    private final Random random = new Random();
    private final MinecraftClient client;
    private final ChatHud chatHud;
    private final StreamIndicatorHud streamIndicatorHud;
    private int ticks;
    private String overlayMessage = "";
    private int overlayRemaining;
    private boolean overlayTinted;
    public float vignetteDarkness = 1.0F;
    private int heldItemTooltipFade;
    private ItemStack heldItem;

    public InGameHud(MinecraftClient var1) {
        this.client = var1;
        this.chatHud = new ChatHud(var1);
        this.streamIndicatorHud = new StreamIndicatorHud(this.client);
    }

    /**
     * Renders the in-game HUD (vignette, health, status bars, etc.),
     * called in {@link net.minecraft.client.render.GameRenderer#renderGui}.
     * 
     * @param inScreen false if {@link net.minecraft.client.Minecraft#currentScreen} is null
     * @param mouseX the X position, relative to the window
     * @param mouseY the Y position, relative to the window
     */
    public void render(float var1, boolean var2, int var3, int var4) {
        Window var5 = new Window(this.client.options, this.client.width, this.client.height);
        int var6 = var5.getWidth();
        int var7 = var5.getHeight();
        TextRenderer var8 = this.client.textRenderer;
        this.client.gameRenderer.setupHudMatrixMode();
        GL11.glEnable(3042);
        if (MinecraftClient.isFancyGraphicsEnabled()) {
            this.renderVignette(this.client.field_3805.getBrightnessAtEyes(var1), var6, var7);
        } else {
            GLX.glBlendFuncSeparate(770, 771, 1, 0);
        }

        ItemStack var9 = this.client.field_3805.inventory.getArmor(3);
        if (this.client.options.perspective == 0 && var9 != null && var9.getItem() == Item.fromBlock(Blocks.PUMPKIN)) {
            this.renderPumpkinBlur(var6, var7);
        }

        if (!this.client.field_3805.hasStatusEffect(StatusEffect.NAUSEA)) {
            float var10 = this.client.field_3805.lastTimeInPortal + (this.client.field_3805.timeInPortal - this.client.field_3805.lastTimeInPortal) * var1;
            if (var10 > 0.0F) {
                this.method_5589(var10, var6, var7);
            }
        }

        if (!this.client.interactionManager.isSpectator()) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.client.getTextureManager().bindTexture(WIDGETS);
            PlayerInventory var31 = this.client.field_3805.inventory;
            this.field_22506 = -90.0F;
            this.method_21883(var6 / 2 - 91, var7 - 22, 0, 0, 182, 22);
            this.method_21883(var6 / 2 - 91 - 1 + var31.selectedSlot * 20, var7 - 22 - 1, 0, 22, 24, 22);
            this.client.getTextureManager().bindTexture(field_22505);
            GL11.glEnable(3042);
            GLX.glBlendFuncSeparate(775, 769, 1, 0);
            this.method_21883(var6 / 2 - 7, var7 / 2 - 7, 0, 0, 16, 16);
            GLX.glBlendFuncSeparate(770, 771, 1, 0);
            this.client.profiler.push("bossHealth");
            this.renderBossBar();
            this.client.profiler.pop();
            if (this.client.interactionManager.hasStatusBars()) {
                this.method_5587(var6, var7);
            }

            this.client.profiler.push("actionBar");
            GL11.glEnable(32826);
            DiffuseLighting.enable();

            for (int var11 = 0; var11 < 9; var11++) {
                int var12 = var6 / 2 - 90 + var11 * 20 + 2;
                int var13 = var7 - 16 - 3;
                this.renderActionBar(var11, var12, var13, var1);
            }

            DiffuseLighting.disable();
            GL11.glDisable(32826);
            this.client.profiler.pop();
            GL11.glDisable(3042);
        }

        if (this.client.field_3805.getSleepTimer() > 0) {
            this.client.profiler.push("sleep");
            GL11.glDisable(2929);
            GL11.glDisable(3008);
            int var32 = this.client.field_3805.getSleepTimer();
            float var34 = var32 / 100.0F;
            if (var34 > 1.0F) {
                var34 = 1.0F - (var32 - 100) / 10.0F;
            }

            int var36 = (int)(220.0F * var34) << 24 | 1052704;
            method_21878(0, 0, var6, var7, var36);
            GL11.glEnable(3008);
            GL11.glEnable(2929);
            this.client.profiler.pop();
        }

        int var33 = 16777215;
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        int var35 = var6 / 2 - 91;
        if (this.client.field_3805.isRidingHorse()) {
            this.client.profiler.push("jumpBar");
            this.client.getTextureManager().bindTexture(DrawableHelper.field_22505);
            float var37 = this.client.field_3805.getMountJumpStrength();
            short var46 = 182;
            int var14 = (int)(var37 * (var46 + 1));
            int var15 = var7 - 32 + 3;
            this.method_21883(var35, var15, 0, 84, var46, 5);
            if (var14 > 0) {
                this.method_21883(var35, var15, 0, 89, var14, 5);
            }

            this.client.profiler.pop();
        } else if (this.client.interactionManager.hasExperienceBar()) {
            this.client.profiler.push("expBar");
            this.client.getTextureManager().bindTexture(DrawableHelper.field_22505);
            int var38 = this.client.field_3805.getNextLevelExperience();
            if (var38 > 0) {
                short var47 = 182;
                int var53 = (int)(this.client.field_3805.experienceProgress * (var47 + 1));
                int var59 = var7 - 32 + 3;
                this.method_21883(var35, var59, 0, 64, var47, 5);
                if (var53 > 0) {
                    this.method_21883(var35, var59, 0, 69, var53, 5);
                }
            }

            this.client.profiler.pop();
            if (this.client.field_3805.experienceLevel > 0) {
                this.client.profiler.push("expLevel");
                boolean var48 = false;
                int var54 = var48 ? 16777215 : 8453920;
                String var60 = "" + this.client.field_3805.experienceLevel;
                int var16 = (var6 - var8.getStringWidth(var60)) / 2;
                int var17 = var7 - 31 - 4;
                boolean var18 = false;
                var8.draw(var60, var16 + 1, var17, 0);
                var8.draw(var60, var16 - 1, var17, 0);
                var8.draw(var60, var16, var17 + 1, 0);
                var8.draw(var60, var16, var17 - 1, 0);
                var8.draw(var60, var16, var17, var54);
                this.client.profiler.pop();
            }
        }

        if (this.client.options.heldItemTooltips) {
            this.client.profiler.push("toolHighlight");
            if (this.heldItemTooltipFade > 0 && this.heldItem != null) {
                String var39 = this.heldItem.getCustomName();
                int var49 = (var6 - var8.getStringWidth(var39)) / 2;
                int var55 = var7 - 59;
                if (!this.client.interactionManager.hasStatusBars()) {
                    var55 += 14;
                }

                int var61 = (int)(this.heldItemTooltipFade * 256.0F / 10.0F);
                if (var61 > 255) {
                    var61 = 255;
                }

                if (var61 > 0) {
                    GL11.glPushMatrix();
                    GL11.glEnable(3042);
                    GLX.glBlendFuncSeparate(770, 771, 1, 0);
                    var8.method_956(var39, var49, var55, 16777215 + (var61 << 24));
                    GL11.glDisable(3042);
                    GL11.glPopMatrix();
                }
            }

            this.client.profiler.pop();
        }

        if (this.client.isDemo()) {
            this.client.profiler.push("demo");
            String var40 = "";
            if (this.client.world.getLastUpdateTime() >= 120500L) {
                var40 = I18n.translate("demo.demoExpired");
            } else {
                var40 = I18n.translate("demo.remainingTime", ChatUtil.ticksToString((int)(120500L - this.client.world.getLastUpdateTime())));
            }

            int var50 = var8.getStringWidth(var40);
            var8.method_956(var40, var6 - var50 - 10, 5, 16777215);
            this.client.profiler.pop();
        }

        if (this.client.options.debugEnabled) {
            this.client.profiler.push("debug");
            GL11.glPushMatrix();
            var8.method_956("Minecraft 13w47c (" + this.client.fpsDebugString + ")", 2, 2, 16777215);
            var8.method_956(this.client.method_2955(), 2, 12, 16777215);
            var8.method_956(this.client.method_2956(), 2, 22, 16777215);
            var8.method_956(this.client.method_2958(), 2, 32, 16777215);
            var8.method_956(this.client.method_2957(), 2, 42, 16777215);
            long var42 = Runtime.getRuntime().maxMemory();
            long var56 = Runtime.getRuntime().totalMemory();
            long var63 = Runtime.getRuntime().freeMemory();
            long var66 = var56 - var63;
            String var20 = "Used memory: " + var66 * 100L / var42 + "% (" + var66 / 1024L / 1024L + "MB) of " + var42 / 1024L / 1024L + "MB";
            int var21 = 14737632;
            this.method_21884(var8, var20, var6 - var8.getStringWidth(var20) - 2, 2, 14737632);
            var20 = "Allocated memory: " + var56 * 100L / var42 + "% (" + var56 / 1024L / 1024L + "MB)";
            this.method_21884(var8, var20, var6 - var8.getStringWidth(var20) - 2, 12, 14737632);
            int var22 = MathHelper.floor(this.client.field_3805.x);
            int var23 = MathHelper.floor(this.client.field_3805.y);
            int var24 = MathHelper.floor(this.client.field_3805.z);
            this.method_21884(var8, String.format("x: %.5f (%d) // c: %d (%d)", this.client.field_3805.x, var22, var22 >> 4, var22 & 15), 2, 64, 14737632);
            this.method_21884(
                var8, String.format("y: %.3f (feet pos, %.3f eyes pos)", this.client.field_3805.boundingBox.minY, this.client.field_3805.y), 2, 72, 14737632
            );
            this.method_21884(var8, String.format("z: %.5f (%d) // c: %d (%d)", this.client.field_3805.z, var24, var24 >> 4, var24 & 15), 2, 80, 14737632);
            int var25 = MathHelper.floor(this.client.field_3805.yaw * 4.0F / 360.0F + 0.5) & 3;
            this.method_21884(var8, "f: " + var25 + " (" + Axis.NAMES[var25] + ") / " + MathHelper.wrapDegrees(this.client.field_3805.yaw), 2, 88, 14737632);
            if (this.client.world != null && this.client.world.isPosLoaded(var22, var23, var24)) {
                Chunk var26 = this.client.world.getChunkFromPos(var22, var24);
                this.method_21884(
                    var8,
                    "lc: "
                        + (var26.getHighestNonEmptySectionYOffset() + 15)
                        + " b: "
                        + var26.getBiome(var22 & 15, var24 & 15, this.client.world.getBiomeSource()).name
                        + " bl: "
                        + var26.method_3890(LightType.BLOCK, var22 & 15, var23, var24 & 15)
                        + " sl: "
                        + var26.method_3890(LightType.SKY, var22 & 15, var23, var24 & 15)
                        + " rl: "
                        + var26.method_3905(var22 & 15, var23, var24 & 15, 0),
                    2,
                    96,
                    14737632
                );
            }

            this.method_21884(
                var8,
                String.format(
                    "ws: %.3f, fs: %.3f, g: %b, fl: %d",
                    this.client.field_3805.abilities.getWalkSpeed(),
                    this.client.field_3805.abilities.getFlySpeed(),
                    this.client.field_3805.onGround,
                    this.client.world.getHighestBlockY(var22, var24)
                ),
                2,
                104,
                14737632
            );
            if (this.client.gameRenderer != null && this.client.gameRenderer.areShadersSupported()) {
                this.method_21884(var8, String.format("shader: %s", this.client.gameRenderer.getShader().getName()), 2, 112, 14737632);
            }

            GL11.glPopMatrix();
            this.client.profiler.pop();
        }

        if (this.overlayRemaining > 0) {
            this.client.profiler.push("overlayMessage");
            float var43 = this.overlayRemaining - var1;
            int var51 = (int)(var43 * 255.0F / 20.0F);
            if (var51 > 255) {
                var51 = 255;
            }

            if (var51 > 8) {
                GL11.glPushMatrix();
                GL11.glTranslatef(var6 / 2, var7 - 68, 0.0F);
                GL11.glEnable(3042);
                GLX.glBlendFuncSeparate(770, 771, 1, 0);
                int var57 = 16777215;
                if (this.overlayTinted) {
                    var57 = Color.HSBtoRGB(var43 / 50.0F, 0.7F, 0.6F) & 16777215;
                }

                var8.draw(this.overlayMessage, -var8.getStringWidth(this.overlayMessage) / 2, -4, var57 + (var51 << 24 & 0xFF000000));
                GL11.glDisable(3042);
                GL11.glPopMatrix();
            }

            this.client.profiler.pop();
        }

        ScoreboardObjective var44 = this.client.world.getScoreboard().getObjectiveForSlot(1);
        if (var44 != null) {
            this.method_4943(var44, var7, var6, var8);
        }

        GL11.glEnable(3042);
        GLX.glBlendFuncSeparate(770, 771, 1, 0);
        GL11.glDisable(3008);
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, var7 - 48, 0.0F);
        this.client.profiler.push("chat");
        this.chatHud.render(this.ticks);
        this.client.profiler.pop();
        GL11.glPopMatrix();
        var44 = this.client.world.getScoreboard().getObjectiveForSlot(0);
        if (this.client.options.playerListKey.isPressed()
            && (!this.client.isIntegratedServerRunning() || this.client.field_3805.field_1667.field_7911.size() > 1 || var44 != null)) {
            this.client.profiler.push("playerList");
            ClientPlayNetworkHandler var52 = this.client.field_3805.field_1667;
            List var58 = var52.field_7911;
            int var62 = var52.maxPlayers;
            int var64 = var62;

            int var65;
            for (var65 = 1; var64 > 20; var64 = (var62 + var65 - 1) / var65) {
                var65++;
            }

            int var67 = 300 / var65;
            if (var67 > 150) {
                var67 = 150;
            }

            int var19 = (var6 - var65 * var67) / 2;
            byte var69 = 10;
            method_21878(var19 - 1, var69 - 1, var19 + var67 * var65, var69 + 9 * var64, Integer.MIN_VALUE);

            for (int var70 = 0; var70 < var62; var70++) {
                int var71 = var19 + var70 % var65 * var67;
                int var72 = var69 + var70 / var65 * 9;
                method_21878(var71, var72, var71 + var67 - 1, var72 + 8, 553648127);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glEnable(3008);
                if (var70 < var58.size()) {
                    class_482 var73 = (class_482)var58.get(var70);
                    Team var74 = this.client.world.getScoreboard().getPlayerTeam(var73.field_1679);
                    String var75 = Team.decorateName(var74, var73.field_1679);
                    var8.method_956(var75, var71, var72, 16777215);
                    if (var44 != null) {
                        int var27 = var71 + var8.getStringWidth(var75) + 5;
                        int var28 = var71 + var67 - 12 - 5;
                        if (var28 - var27 > 5) {
                            ScoreboardPlayerScore var29 = var44.getScoreboard().getPlayerScore(var73.field_1679, var44);
                            String var30 = Formatting.YELLOW + "" + var29.getScore();
                            var8.method_956(var30, var28 - var8.getStringWidth(var30), var72, 16777215);
                        }
                    }

                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    this.client.getTextureManager().bindTexture(field_22505);
                    byte var76 = 0;
                    byte var77 = 0;
                    if (var73.field_1680 < 0) {
                        var77 = 5;
                    } else if (var73.field_1680 < 150) {
                        var77 = 0;
                    } else if (var73.field_1680 < 300) {
                        var77 = 1;
                    } else if (var73.field_1680 < 600) {
                        var77 = 2;
                    } else if (var73.field_1680 < 1000) {
                        var77 = 3;
                    } else {
                        var77 = 4;
                    }

                    this.field_22506 += 100.0F;
                    this.method_21883(var71 + var67 - 12, var72, 0 + var76 * 10, 176 + var77 * 8, 10, 8);
                    this.field_22506 -= 100.0F;
                }
            }
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(2896);
        GL11.glEnable(3008);
    }

    public void method_6673(float var1, float var2) {
        this.streamIndicatorHud.render(var1 - 10.0F - 16.0F, 10.0F);
    }

    private void method_4943(ScoreboardObjective var1, int var2, int var3, TextRenderer var4) {
        Scoreboard var5 = var1.getScoreboard();
        Collection var6 = var5.getAllPlayerScores(var1);
        if (var6.size() <= 15) {
            int var7 = var4.getStringWidth(var1.getDisplayName());

            for (ScoreboardPlayerScore var9 : var6) {
                Team var10 = var5.getPlayerTeam(var9.getPlayerName());
                String var11 = Team.decorateName(var10, var9.getPlayerName()) + ": " + Formatting.RED + var9.getScore();
                var7 = Math.max(var7, var4.getStringWidth(var11));
            }

            int var22 = var6.size() * var4.fontHeight;
            int var23 = var2 / 2 + var22 / 3;
            byte var24 = 3;
            int var25 = var3 - var7 - var24;
            int var12 = 0;

            for (ScoreboardPlayerScore var14 : var6) {
                var12++;
                Team var15 = var5.getPlayerTeam(var14.getPlayerName());
                String var16 = Team.decorateName(var15, var14.getPlayerName());
                String var17 = Formatting.RED + "" + var14.getScore();
                int var18 = var25;
                int var19 = var23 - var12 * var4.fontHeight;
                int var20 = var3 - var24 + 2;
                method_21878(var18 - 2, var19, var20, var19 + var4.fontHeight, 1342177280);
                var4.draw(var16, var18, var19, 553648127);
                var4.draw(var17, var20 - var4.getStringWidth(var17), var19, 553648127);
                if (var12 == var6.size()) {
                    String var21 = var1.getDisplayName();
                    method_21878(var18 - 2, var19 - var4.fontHeight - 1, var20, var19 - 1, 1610612736);
                    method_21878(var18 - 2, var19 - 1, var20, var19, 1342177280);
                    var4.draw(var21, var18 + var7 / 2 - var4.getStringWidth(var21) / 2, var19 - var4.fontHeight, 553648127);
                }
            }
        }
    }

    private void method_5587(int var1, int var2) {
        boolean var3 = this.client.field_3805.timeUntilRegen / 3 % 2 == 1;
        if (this.client.field_3805.timeUntilRegen < 10) {
            var3 = false;
        }

        int var4 = MathHelper.ceil(this.client.field_3805.getHealth());
        int var5 = MathHelper.ceil(this.client.field_3805.field_6772);
        this.random.setSeed(this.ticks * 312871);
        boolean var6 = false;
        HungerManager var7 = this.client.field_3805.getHungerManager();
        int var8 = var7.getFoodLevel();
        int var9 = var7.getPrevFoodLevel();
        EntityAttributeInstance var10 = this.client.field_3805.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH);
        int var11 = var1 / 2 - 91;
        int var12 = var1 / 2 + 91;
        int var13 = var2 - 39;
        float var14 = (float)var10.getValue();
        float var15 = this.client.field_3805.getAbsorption();
        int var16 = MathHelper.ceil((var14 + var15) / 2.0F / 10.0F);
        int var17 = Math.max(10 - (var16 - 2), 3);
        int var18 = var13 - (var16 - 1) * var17 - 10;
        float var19 = var15;
        int var20 = this.client.field_3805.getArmorProtectionValue();
        int var21 = -1;
        if (this.client.field_3805.hasStatusEffect(StatusEffect.REGENERATION)) {
            var21 = this.ticks % MathHelper.ceil(var14 + 5.0F);
        }

        this.client.profiler.push("armor");

        for (int var22 = 0; var22 < 10; var22++) {
            if (var20 > 0) {
                int var23 = var11 + var22 * 8;
                if (var22 * 2 + 1 < var20) {
                    this.method_21883(var23, var18, 34, 9, 9, 9);
                }

                if (var22 * 2 + 1 == var20) {
                    this.method_21883(var23, var18, 25, 9, 9, 9);
                }

                if (var22 * 2 + 1 > var20) {
                    this.method_21883(var23, var18, 16, 9, 9, 9);
                }
            }
        }

        this.client.profiler.swap("health");

        for (int var34 = MathHelper.ceil((var14 + var15) / 2.0F) - 1; var34 >= 0; var34--) {
            byte var36 = 16;
            if (this.client.field_3805.hasStatusEffect(StatusEffect.POISON)) {
                var36 += 36;
            } else if (this.client.field_3805.hasStatusEffect(StatusEffect.WITHER)) {
                var36 += 72;
            }

            byte var24 = 0;
            if (var3) {
                var24 = 1;
            }

            int var25 = MathHelper.ceil((var34 + 1) / 10.0F) - 1;
            int var26 = var11 + var34 % 10 * 8;
            int var27 = var13 - var25 * var17;
            if (var4 <= 4) {
                var27 += this.random.nextInt(2);
            }

            if (var34 == var21) {
                var27 -= 2;
            }

            byte var28 = 0;
            if (this.client.world.getLevelProperties().isHardcore()) {
                var28 = 5;
            }

            this.method_21883(var26, var27, 16 + var24 * 9, 9 * var28, 9, 9);
            if (var3) {
                if (var34 * 2 + 1 < var5) {
                    this.method_21883(var26, var27, var36 + 54, 9 * var28, 9, 9);
                }

                if (var34 * 2 + 1 == var5) {
                    this.method_21883(var26, var27, var36 + 63, 9 * var28, 9, 9);
                }
            }

            if (var19 > 0.0F) {
                if (var19 == var15 && var15 % 2.0F == 1.0F) {
                    this.method_21883(var26, var27, var36 + 153, 9 * var28, 9, 9);
                } else {
                    this.method_21883(var26, var27, var36 + 144, 9 * var28, 9, 9);
                }

                var19 -= 2.0F;
            } else {
                if (var34 * 2 + 1 < var4) {
                    this.method_21883(var26, var27, var36 + 36, 9 * var28, 9, 9);
                }

                if (var34 * 2 + 1 == var4) {
                    this.method_21883(var26, var27, var36 + 45, 9 * var28, 9, 9);
                }
            }
        }

        Entity var35 = this.client.field_3805.vehicle;
        if (var35 == null) {
            this.client.profiler.swap("food");

            for (int var37 = 0; var37 < 10; var37++) {
                int var40 = var13;
                byte var43 = 16;
                byte var46 = 0;
                if (this.client.field_3805.hasStatusEffect(StatusEffect.HUNGER)) {
                    var43 += 36;
                    var46 = 13;
                }

                if (this.client.field_3805.getHungerManager().getSaturationLevel() <= 0.0F && this.ticks % (var8 * 3 + 1) == 0) {
                    var40 += this.random.nextInt(3) - 1;
                }

                if (var6) {
                    var46 = 1;
                }

                int var49 = var12 - var37 * 8 - 9;
                this.method_21883(var49, var40, 16 + var46 * 9, 27, 9, 9);
                if (var6) {
                    if (var37 * 2 + 1 < var9) {
                        this.method_21883(var49, var40, var43 + 54, 27, 9, 9);
                    }

                    if (var37 * 2 + 1 == var9) {
                        this.method_21883(var49, var40, var43 + 63, 27, 9, 9);
                    }
                }

                if (var37 * 2 + 1 < var8) {
                    this.method_21883(var49, var40, var43 + 36, 27, 9, 9);
                }

                if (var37 * 2 + 1 == var8) {
                    this.method_21883(var49, var40, var43 + 45, 27, 9, 9);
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
                    this.method_21883(var33, var50, var31 + var32 * 9, 9, 9, 9);
                    if (var30 * 2 + 1 + var51 < var41) {
                        this.method_21883(var33, var50, var31 + 36, 9, 9, 9);
                    }

                    if (var30 * 2 + 1 + var51 == var41) {
                        this.method_21883(var33, var50, var31 + 45, 9, 9, 9);
                    }
                }

                var50 -= 10;
            }
        }

        this.client.profiler.swap("air");
        if (this.client.field_3805.isSubmergedIn(Material.WATER)) {
            int var39 = this.client.field_3805.getAir();
            int var42 = MathHelper.ceil((var39 - 2) * 10.0 / 300.0);
            int var45 = MathHelper.ceil(var39 * 10.0 / 300.0) - var42;

            for (int var48 = 0; var48 < var42 + var45; var48++) {
                if (var48 < var42) {
                    this.method_21883(var12 - var48 * 8 - 9, var18, 16, 18, 9, 9);
                } else {
                    this.method_21883(var12 - var48 * 8 - 9, var18, 25, 18, 9, 9);
                }
            }
        }

        this.client.profiler.pop();
    }

    private void renderBossBar() {
        if (BossBar.name != null && BossBar.framesToLive > 0) {
            BossBar.framesToLive--;
            TextRenderer var1 = this.client.textRenderer;
            Window var2 = new Window(this.client.options, this.client.width, this.client.height);
            int var3 = var2.getWidth();
            short var4 = 182;
            int var5 = var3 / 2 - var4 / 2;
            int var6 = (int)(BossBar.percent * (var4 + 1));
            byte var7 = 12;
            this.method_21883(var5, var7, 0, 74, var4, 5);
            this.method_21883(var5, var7, 0, 74, var4, 5);
            if (var6 > 0) {
                this.method_21883(var5, var7, 0, 79, var6, 5);
            }

            String var8 = BossBar.name;
            var1.method_956(var8, var3 / 2 - var1.getStringWidth(var8) / 2, var7 - 10, 16777215);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.client.getTextureManager().bindTexture(field_22505);
        }
    }

    private void renderPumpkinBlur(int var1, int var2) {
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GLX.glBlendFuncSeparate(770, 771, 1, 0);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3008);
        this.client.getTextureManager().bindTexture(PUMPKIN_BLUR);
        Tessellator var3 = Tessellator.INSTANCE;
        var3.begin();
        var3.vertex(0.0, var2, -90.0, 0.0, 1.0);
        var3.vertex(var1, var2, -90.0, 1.0, 1.0);
        var3.vertex(var1, 0.0, -90.0, 1.0, 0.0);
        var3.vertex(0.0, 0.0, -90.0, 0.0, 0.0);
        var3.end();
        GL11.glDepthMask(true);
        GL11.glEnable(2929);
        GL11.glEnable(3008);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private void renderVignette(float var1, int var2, int var3) {
        var1 = 1.0F - var1;
        if (var1 < 0.0F) {
            var1 = 0.0F;
        }

        if (var1 > 1.0F) {
            var1 = 1.0F;
        }

        this.vignetteDarkness = (float)(this.vignetteDarkness + (var1 - this.vignetteDarkness) * 0.01);
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GLX.glBlendFuncSeparate(0, 769, 1, 0);
        GL11.glColor4f(this.vignetteDarkness, this.vignetteDarkness, this.vignetteDarkness, 1.0F);
        this.client.getTextureManager().bindTexture(VIGNETTE);
        Tessellator var4 = Tessellator.INSTANCE;
        var4.begin();
        var4.vertex(0.0, var3, -90.0, 0.0, 1.0);
        var4.vertex(var2, var3, -90.0, 1.0, 1.0);
        var4.vertex(var2, 0.0, -90.0, 1.0, 0.0);
        var4.vertex(0.0, 0.0, -90.0, 0.0, 0.0);
        var4.end();
        GL11.glDepthMask(true);
        GL11.glEnable(2929);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GLX.glBlendFuncSeparate(770, 771, 1, 0);
    }

    private void method_5589(float var1, int var2, int var3) {
        if (var1 < 1.0F) {
            var1 *= var1;
            var1 *= var1;
            var1 = var1 * 0.8F + 0.2F;
        }

        GL11.glDisable(3008);
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GLX.glBlendFuncSeparate(770, 771, 1, 0);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, var1);
        Texture var4 = Blocks.NETHER_PORTAL.getSideTexture(1);
        this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        float var5 = var4.getMinU();
        float var6 = var4.getMinV();
        float var7 = var4.getMaxU();
        float var8 = var4.getMaxV();
        Tessellator var9 = Tessellator.INSTANCE;
        var9.begin();
        var9.vertex(0.0, var3, -90.0, var5, var8);
        var9.vertex(var2, var3, -90.0, var7, var8);
        var9.vertex(var2, 0.0, -90.0, var7, var6);
        var9.vertex(0.0, 0.0, -90.0, var5, var6);
        var9.end();
        GL11.glDepthMask(true);
        GL11.glEnable(2929);
        GL11.glEnable(3008);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /**
     * Renders the "action bar" (actually, the hot bar).
     * 
     * @param itemIndex the index of the item selected in the hotbar (in range 0-9)
     */
    private void renderActionBar(int var1, int var2, int var3, float var4) {
        ItemStack var5 = this.client.field_3805.inventory.main[var1];
        if (var5 != null) {
            float var6 = var5.pickupTick - var4;
            if (var6 > 0.0F) {
                GL11.glPushMatrix();
                float var7 = 1.0F + var6 / 5.0F;
                GL11.glTranslatef(var2 + 8, var3 + 12, 0.0F);
                GL11.glScalef(1.0F / var7, (var7 + 1.0F) / 2.0F, 1.0F);
                GL11.glTranslatef(-(var2 + 8), -(var3 + 12), 0.0F);
            }

            itemRenderer.method_6920(this.client.textRenderer, this.client.getTextureManager(), var5, var2, var3);
            if (var6 > 0.0F) {
                GL11.glPopMatrix();
            }

            itemRenderer.method_1549(this.client.textRenderer, this.client.getTextureManager(), var5, var2, var3);
        }
    }

    public void tick() {
        if (this.overlayRemaining > 0) {
            this.overlayRemaining--;
        }

        this.ticks++;
        this.streamIndicatorHud.tick();
        if (this.client.field_3805 != null) {
            ItemStack var1 = this.client.field_3805.inventory.getMainHandStack();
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

    public ChatHud getChatHud() {
        return this.chatHud;
    }

    public int getTicks() {
        return this.ticks;
    }
}

