package net.minecraft.client.gui.hud;

import java.awt.Color;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.class_482;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.Window;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.Chunk;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class InGameHud extends DrawableHelper {
    private static final ItemRenderer itemRenderer = new ItemRenderer();
    private final Random random = new Random();
    private final Minecraft mc;
    private final ChatHud chatHud;
    private int ticks = 0;
    private String overlayMessage = "";
    private int overlayRemaining = 0;
    private boolean overlayTinted = false;
    public float vignetteDarkness = 1.0F;
    private int heldItemTooltipFade;
    private ItemStack heldItem;

    public InGameHud(Minecraft var1) {
        this.mc = var1;
        this.chatHud = new ChatHud(var1);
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
        Window var5 = new Window(this.mc.options, this.mc.width, this.mc.height);
        int var6 = var5.getWidth();
        int var7 = var5.getHeight();
        TextRenderer var8 = this.mc.textRenderer;
        this.mc.gameRenderer.setupHudMatrixMode();
        GL11.glEnable(3042);
        if (Minecraft.isFancyGraphicsEnabled()) {
            this.renderVignette(this.mc.playerEntity.getBrightnessAtEyes(var1), var6, var7);
        } else {
            GL11.glBlendFunc(770, 771);
        }

        ItemStack var9 = this.mc.playerEntity.inventory.getArmor(3);
        if (this.mc.options.perspective == 0 && var9 != null && var9.id == Block.PUMPKIN.id) {
            this.renderPumpkinBlur(var6, var7);
        }

        if (!this.mc.playerEntity.hasStatusEffect(StatusEffect.NAUSEA)) {
            float var10 = this.mc.playerEntity.lastTimeInPortal + (this.mc.playerEntity.timeInPortal - this.mc.playerEntity.lastTimeInPortal) * var1;
            if (var10 > 0.0F) {
                this.renderNausea(var10, var6, var7);
            }
        }

        if (!this.mc.interactionManager.isSpectator()) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glBindTexture(3553, this.mc.textureManager.getTextureFromPath("/gui/gui.png"));
            PlayerInventory var31 = this.mc.playerEntity.inventory;
            this.zOffset = -90.0F;
            this.drawTexture(var6 / 2 - 91, var7 - 22, 0, 0, 182, 22);
            this.drawTexture(var6 / 2 - 91 - 1 + var31.selectedSlot * 20, var7 - 22 - 1, 0, 22, 24, 22);
            GL11.glBindTexture(3553, this.mc.textureManager.getTextureFromPath("/gui/icons.png"));
            GL11.glEnable(3042);
            GL11.glBlendFunc(775, 769);
            this.drawTexture(var6 / 2 - 7, var7 / 2 - 7, 0, 0, 16, 16);
            GL11.glDisable(3042);
            boolean var11 = this.mc.playerEntity.timeUntilRegen / 3 % 2 == 1;
            if (this.mc.playerEntity.timeUntilRegen < 10) {
                var11 = false;
            }

            int var12 = this.mc.playerEntity.method_2600();
            int var13 = this.mc.playerEntity.field_3295;
            this.random.setSeed(this.ticks * 312871);
            boolean var14 = false;
            HungerManager var15 = this.mc.playerEntity.getHungerManager();
            int var16 = var15.getFoodLevel();
            int var17 = var15.getPrevFoodLevel();
            this.mc.profiler.push("bossHealth");
            this.renderBossBar();
            this.mc.profiler.pop();
            if (this.mc.interactionManager.hasStatusBars()) {
                int var18 = var6 / 2 - 91;
                int var19 = var6 / 2 + 91;
                this.mc.profiler.push("expBar");
                int var20 = this.mc.playerEntity.getNextLevelExperience();
                if (var20 > 0) {
                    short var21 = 182;
                    int var22 = (int)(this.mc.playerEntity.experienceProgress * (var21 + 1));
                    int var23 = var7 - 32 + 3;
                    this.drawTexture(var18, var23, 0, 64, var21, 5);
                    if (var22 > 0) {
                        this.drawTexture(var18, var23, 0, 69, var22, 5);
                    }
                }

                int var69 = var7 - 39;
                int var72 = var69 - 10;
                int var75 = this.mc.playerEntity.method_2601();
                int var24 = -1;
                if (this.mc.playerEntity.hasStatusEffect(StatusEffect.REGENERATION)) {
                    var24 = this.ticks % 25;
                }

                this.mc.profiler.swap("healthArmor");

                for (int var25 = 0; var25 < 10; var25++) {
                    if (var75 > 0) {
                        int var26 = var18 + var25 * 8;
                        if (var25 * 2 + 1 < var75) {
                            this.drawTexture(var26, var72, 34, 9, 9, 9);
                        }

                        if (var25 * 2 + 1 == var75) {
                            this.drawTexture(var26, var72, 25, 9, 9, 9);
                        }

                        if (var25 * 2 + 1 > var75) {
                            this.drawTexture(var26, var72, 16, 9, 9, 9);
                        }
                    }

                    byte var84 = 16;
                    if (this.mc.playerEntity.hasStatusEffect(StatusEffect.POISON)) {
                        var84 += 36;
                    } else if (this.mc.playerEntity.hasStatusEffect(StatusEffect.WITHER)) {
                        var84 += 72;
                    }

                    byte var27 = 0;
                    if (var11) {
                        var27 = 1;
                    }

                    int var28 = var18 + var25 * 8;
                    int var29 = var69;
                    if (var12 <= 4) {
                        var29 += this.random.nextInt(2);
                    }

                    if (var25 == var24) {
                        var29 -= 2;
                    }

                    byte var30 = 0;
                    if (this.mc.world.getLevelProperties().isHardcore()) {
                        var30 = 5;
                    }

                    this.drawTexture(var28, var29, 16 + var27 * 9, 9 * var30, 9, 9);
                    if (var11) {
                        if (var25 * 2 + 1 < var13) {
                            this.drawTexture(var28, var29, var84 + 54, 9 * var30, 9, 9);
                        }

                        if (var25 * 2 + 1 == var13) {
                            this.drawTexture(var28, var29, var84 + 63, 9 * var30, 9, 9);
                        }
                    }

                    if (var25 * 2 + 1 < var12) {
                        this.drawTexture(var28, var29, var84 + 36, 9 * var30, 9, 9);
                    }

                    if (var25 * 2 + 1 == var12) {
                        this.drawTexture(var28, var29, var84 + 45, 9 * var30, 9, 9);
                    }
                }

                this.mc.profiler.swap("food");

                for (int var81 = 0; var81 < 10; var81++) {
                    int var85 = var69;
                    byte var87 = 16;
                    byte var89 = 0;
                    if (this.mc.playerEntity.hasStatusEffect(StatusEffect.HUNGER)) {
                        var87 += 36;
                        var89 = 13;
                    }

                    if (this.mc.playerEntity.getHungerManager().getSaturationLevel() <= 0.0F && this.ticks % (var16 * 3 + 1) == 0) {
                        var85 += this.random.nextInt(3) - 1;
                    }

                    if (var14) {
                        var89 = 1;
                    }

                    int var91 = var19 - var81 * 8 - 9;
                    this.drawTexture(var91, var85, 16 + var89 * 9, 27, 9, 9);
                    if (var14) {
                        if (var81 * 2 + 1 < var17) {
                            this.drawTexture(var91, var85, var87 + 54, 27, 9, 9);
                        }

                        if (var81 * 2 + 1 == var17) {
                            this.drawTexture(var91, var85, var87 + 63, 27, 9, 9);
                        }
                    }

                    if (var81 * 2 + 1 < var16) {
                        this.drawTexture(var91, var85, var87 + 36, 27, 9, 9);
                    }

                    if (var81 * 2 + 1 == var16) {
                        this.drawTexture(var91, var85, var87 + 45, 27, 9, 9);
                    }
                }

                this.mc.profiler.swap("air");
                if (this.mc.playerEntity.isSubmergedIn(Material.WATER)) {
                    int var82 = this.mc.playerEntity.getAir();
                    int var86 = MathHelper.ceil((var82 - 2) * 10.0 / 300.0);
                    int var88 = MathHelper.ceil(var82 * 10.0 / 300.0) - var86;

                    for (int var90 = 0; var90 < var86 + var88; var90++) {
                        if (var90 < var86) {
                            this.drawTexture(var19 - var90 * 8 - 9, var72, 16, 18, 9, 9);
                        } else {
                            this.drawTexture(var19 - var90 * 8 - 9, var72, 25, 18, 9, 9);
                        }
                    }
                }

                this.mc.profiler.pop();
            }

            GL11.glDisable(3042);
            this.mc.profiler.push("actionBar");
            GL11.glEnable(32826);
            DiffuseLighting.enable();

            for (int var61 = 0; var61 < 9; var61++) {
                int var63 = var6 / 2 - 90 + var61 * 20 + 2;
                int var67 = var7 - 16 - 3;
                this.renderActionBar(var61, var63, var67, var1);
            }

            DiffuseLighting.disable();
            GL11.glDisable(32826);
            this.mc.profiler.pop();
        }

        if (this.mc.playerEntity.getSleepTimer() > 0) {
            this.mc.profiler.push("sleep");
            GL11.glDisable(2929);
            GL11.glDisable(3008);
            int var32 = this.mc.playerEntity.getSleepTimer();
            float var33 = var32 / 100.0F;
            if (var33 > 1.0F) {
                var33 = 1.0F - (var32 - 100) / 10.0F;
            }

            int var41 = (int)(220.0F * var33) << 24 | 1052704;
            fill(0, 0, var6, var7, var41);
            GL11.glEnable(3008);
            GL11.glEnable(2929);
            this.mc.profiler.pop();
        }

        if (this.mc.interactionManager.hasExperienceBar() && this.mc.playerEntity.experienceLevel > 0) {
            this.mc.profiler.push("expLevel");
            boolean var34 = false;
            int var42 = var34 ? 16777215 : 8453920;
            String var47 = "" + this.mc.playerEntity.experienceLevel;
            int var52 = (var6 - var8.getStringWidth(var47)) / 2;
            int var55 = var7 - 31 - 4;
            var8.draw(var47, var52 + 1, var55, 0);
            var8.draw(var47, var52 - 1, var55, 0);
            var8.draw(var47, var52, var55 + 1, 0);
            var8.draw(var47, var52, var55 - 1, 0);
            var8.draw(var47, var52, var55, var42);
            this.mc.profiler.pop();
        }

        if (this.mc.options.heldItemTooltips) {
            this.mc.profiler.push("toolHighlight");
            if (this.heldItemTooltipFade > 0 && this.heldItem != null) {
                String var35 = this.heldItem.getCustomName();
                int var43 = (var6 - var8.getStringWidth(var35)) / 2;
                int var48 = var7 - 59;
                if (!this.mc.interactionManager.hasStatusBars()) {
                    var48 += 14;
                }

                int var53 = (int)(this.heldItemTooltipFade * 256.0F / 10.0F);
                if (var53 > 255) {
                    var53 = 255;
                }

                if (var53 > 0) {
                    GL11.glPushMatrix();
                    GL11.glEnable(3042);
                    GL11.glBlendFunc(770, 771);
                    var8.method_956(var35, var43, var48, 16777215 + (var53 << 24));
                    GL11.glDisable(3042);
                    GL11.glPopMatrix();
                }
            }

            this.mc.profiler.pop();
        }

        if (this.mc.isDemo()) {
            this.mc.profiler.push("demo");
            String var36 = "";
            if (this.mc.world.getLastUpdateTime() >= 120500L) {
                var36 = CommonI18n.translate("demo.demoExpired");
            } else {
                var36 = String.format(CommonI18n.translate("demo.remainingTime"), ChatUtil.ticksToString((int)(120500L - this.mc.world.getLastUpdateTime())));
            }

            int var44 = var8.getStringWidth(var36);
            var8.method_956(var36, var6 - var44 - 10, 5, 16777215);
            this.mc.profiler.pop();
        }

        if (this.mc.options.debugEnabled) {
            this.mc.profiler.push("debug");
            GL11.glPushMatrix();
            var8.method_956("Minecraft 1.4.6 (" + this.mc.fpsDebugString + ")", 2, 2, 16777215);
            var8.method_956(this.mc.getChunkDebugString(), 2, 12, 16777215);
            var8.method_956(this.mc.getEntitiesDebugString(), 2, 22, 16777215);
            var8.method_956(this.mc.getParticleDebugString(), 2, 32, 16777215);
            var8.method_956(this.mc.getWorldDebugString(), 2, 42, 16777215);
            long var38 = Runtime.getRuntime().maxMemory();
            long var49 = Runtime.getRuntime().totalMemory();
            long var56 = Runtime.getRuntime().freeMemory();
            long var59 = var49 - var56;
            String var64 = "Used memory: " + var59 * 100L / var38 + "% (" + var59 / 1024L / 1024L + "MB) of " + var38 / 1024L / 1024L + "MB";
            this.drawWithShadow(var8, var64, var6 - var8.getStringWidth(var64) - 2, 2, 14737632);
            var64 = "Allocated memory: " + var49 * 100L / var38 + "% (" + var49 / 1024L / 1024L + "MB)";
            this.drawWithShadow(var8, var64, var6 - var8.getStringWidth(var64) - 2, 12, 14737632);
            int var70 = MathHelper.floor(this.mc.playerEntity.x);
            int var73 = MathHelper.floor(this.mc.playerEntity.y);
            int var76 = MathHelper.floor(this.mc.playerEntity.z);
            this.drawWithShadow(var8, String.format("x: %.5f (%d) // c: %d (%d)", this.mc.playerEntity.x, var70, var70 >> 4, var70 & 15), 2, 64, 14737632);
            this.drawWithShadow(
                var8, String.format("y: %.3f (feet pos, %.3f eyes pos)", this.mc.playerEntity.boundingBox.minY, this.mc.playerEntity.y), 2, 72, 14737632
            );
            this.drawWithShadow(var8, String.format("z: %.5f (%d) // c: %d (%d)", this.mc.playerEntity.z, var76, var76 >> 4, var76 & 15), 2, 80, 14737632);
            int var78 = MathHelper.floor(this.mc.playerEntity.yaw * 4.0F / 360.0F + 0.5) & 3;
            this.drawWithShadow(var8, "f: " + var78 + " (" + Axis.NAMES[var78] + ") / " + MathHelper.wrapDegrees(this.mc.playerEntity.yaw), 2, 88, 14737632);
            if (this.mc.world != null && this.mc.world.isPosLoaded(var70, var73, var76)) {
                Chunk var83 = this.mc.world.getChunkFromPos(var70, var76);
                this.drawWithShadow(
                    var8,
                    "lc: "
                        + (var83.getHighestNonEmptySectionYOffset() + 15)
                        + " b: "
                        + var83.getBiome(var70 & 15, var76 & 15, this.mc.world.getBiomeSource()).name
                        + " bl: "
                        + var83.method_3890(LightType.BLOCK, var70 & 15, var73, var76 & 15)
                        + " sl: "
                        + var83.method_3890(LightType.SKY, var70 & 15, var73, var76 & 15)
                        + " rl: "
                        + var83.method_3905(var70 & 15, var73, var76 & 15, 0),
                    2,
                    96,
                    14737632
                );
            }

            this.drawWithShadow(
                var8,
                String.format(
                    "ws: %.3f, fs: %.3f, g: %b, fl: %d",
                    this.mc.playerEntity.abilities.getWalkSpeed(),
                    this.mc.playerEntity.abilities.getFlySpeed(),
                    this.mc.playerEntity.onGround,
                    this.mc.world.getHighestBlockY(var70, var76)
                ),
                2,
                104,
                14737632
            );
            GL11.glPopMatrix();
            this.mc.profiler.pop();
        }

        if (this.overlayRemaining > 0) {
            this.mc.profiler.push("overlayMessage");
            float var39 = this.overlayRemaining - var1;
            int var45 = (int)(var39 * 256.0F / 20.0F);
            if (var45 > 255) {
                var45 = 255;
            }

            if (var45 > 0) {
                GL11.glPushMatrix();
                GL11.glTranslatef(var6 / 2, var7 - 48, 0.0F);
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                int var50 = 16777215;
                if (this.overlayTinted) {
                    var50 = Color.HSBtoRGB(var39 / 50.0F, 0.7F, 0.6F) & 16777215;
                }

                var8.draw(this.overlayMessage, -var8.getStringWidth(this.overlayMessage) / 2, -4, var50 + (var45 << 24));
                GL11.glDisable(3042);
                GL11.glPopMatrix();
            }

            this.mc.profiler.pop();
        }

        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3008);
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, var7 - 48, 0.0F);
        this.mc.profiler.push("chat");
        this.chatHud.render(this.ticks);
        this.mc.profiler.pop();
        GL11.glPopMatrix();
        if (this.mc.options.playerListKey.pressed && (!this.mc.isIntegratedServerRunning() || this.mc.playerEntity.field_1667.field_1618.size() > 1)) {
            this.mc.profiler.push("playerList");
            ClientLoopbackPlayNetworkHandler var40 = this.mc.playerEntity.field_1667;
            List var46 = var40.field_1618;
            int var51 = var40.field_1619;
            int var54 = var51;

            int var57;
            for (var57 = 1; var54 > 20; var54 = (var51 + var57 - 1) / var57) {
                var57++;
            }

            int var58 = 300 / var57;
            if (var58 > 150) {
                var58 = 150;
            }

            int var60 = (var6 - var57 * var58) / 2;
            byte var62 = 10;
            fill(var60 - 1, var62 - 1, var60 + var58 * var57, var62 + 9 * var54, Integer.MIN_VALUE);

            for (int var66 = 0; var66 < var51; var66++) {
                int var68 = var60 + var66 % var57 * var58;
                int var71 = var62 + var66 / var57 * 9;
                fill(var68, var71, var68 + var58 - 1, var71 + 8, 553648127);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glEnable(3008);
                if (var66 < var46.size()) {
                    class_482 var74 = (class_482)var46.get(var66);
                    var8.method_956(var74.field_1679, var68, var71, 16777215);
                    this.mc.textureManager.bindTexture(this.mc.textureManager.getTextureFromPath("/gui/icons.png"));
                    byte var77 = 0;
                    byte var79 = 0;
                    if (var74.field_1680 < 0) {
                        var79 = 5;
                    } else if (var74.field_1680 < 150) {
                        var79 = 0;
                    } else if (var74.field_1680 < 300) {
                        var79 = 1;
                    } else if (var74.field_1680 < 600) {
                        var79 = 2;
                    } else if (var74.field_1680 < 1000) {
                        var79 = 3;
                    } else {
                        var79 = 4;
                    }

                    this.zOffset += 100.0F;
                    this.drawTexture(var68 + var58 - 12, var71, 0 + var77 * 10, 176 + var79 * 8, 10, 8);
                    this.zOffset -= 100.0F;
                }
            }
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(2896);
        GL11.glEnable(3008);
    }

    private void renderBossBar() {
        if (BossBar.name != null && BossBar.framesToLive > 0) {
            BossBar.framesToLive--;
            TextRenderer var1 = this.mc.textRenderer;
            Window var2 = new Window(this.mc.options, this.mc.width, this.mc.height);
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
            var1.method_956(var8, var3 / 2 - var1.getStringWidth(var8) / 2, var7 - 10, 16777215);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glBindTexture(3553, this.mc.textureManager.getTextureFromPath("/gui/icons.png"));
        }
    }

    private void renderPumpkinBlur(int var1, int var2) {
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GL11.glBlendFunc(770, 771);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3008);
        GL11.glBindTexture(3553, this.mc.textureManager.getTextureFromPath("%blur%/misc/pumpkinblur.png"));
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
        GL11.glBlendFunc(0, 769);
        GL11.glColor4f(this.vignetteDarkness, this.vignetteDarkness, this.vignetteDarkness, 1.0F);
        GL11.glBindTexture(3553, this.mc.textureManager.getTextureFromPath("%blur%/misc/vignette.png"));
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
        GL11.glBlendFunc(770, 771);
    }

    private void renderNausea(float var1, int var2, int var3) {
        if (var1 < 1.0F) {
            var1 *= var1;
            var1 *= var1;
            var1 = var1 * 0.8F + 0.2F;
        }

        GL11.glDisable(3008);
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GL11.glBlendFunc(770, 771);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, var1);
        GL11.glBindTexture(3553, this.mc.textureManager.getTextureFromPath("/terrain.png"));
        float var4 = Block.NETHER_PORTAL.field_439 % 16 / 16.0F;
        float var5 = Block.NETHER_PORTAL.field_439 / 16 / 16.0F;
        float var6 = (Block.NETHER_PORTAL.field_439 % 16 + 1) / 16.0F;
        float var7 = (Block.NETHER_PORTAL.field_439 / 16 + 1) / 16.0F;
        Tessellator var8 = Tessellator.INSTANCE;
        var8.begin();
        var8.vertex(0.0, var3, -90.0, var4, var7);
        var8.vertex(var2, var3, -90.0, var6, var7);
        var8.vertex(var2, 0.0, -90.0, var6, var5);
        var8.vertex(0.0, 0.0, -90.0, var4, var5);
        var8.end();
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
        ItemStack var5 = this.mc.playerEntity.inventory.main[var1];
        if (var5 != null) {
            float var6 = var5.pickupTick - var4;
            if (var6 > 0.0F) {
                GL11.glPushMatrix();
                float var7 = 1.0F + var6 / 5.0F;
                GL11.glTranslatef(var2 + 8, var3 + 12, 0.0F);
                GL11.glScalef(1.0F / var7, (var7 + 1.0F) / 2.0F, 1.0F);
                GL11.glTranslatef(-(var2 + 8), -(var3 + 12), 0.0F);
            }

            itemRenderer.method_4336(this.mc.textRenderer, this.mc.textureManager, var5, var2, var3);
            if (var6 > 0.0F) {
                GL11.glPopMatrix();
            }

            itemRenderer.renderItem(this.mc.textRenderer, this.mc.textureManager, var5, var2, var3);
        }
    }

    public void tick() {
        if (this.overlayRemaining > 0) {
            this.overlayRemaining--;
        }

        this.ticks++;
        if (this.mc.playerEntity != null) {
            ItemStack var1 = this.mc.playerEntity.inventory.getMainHandStack();
            if (var1 == null) {
                this.heldItemTooltipFade = 0;
            } else if (this.heldItem != null
                && var1.id == this.heldItem.id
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
        this.overlayMessage = "Now playing: " + var1;
        this.overlayRemaining = 60;
        this.overlayTinted = true;
    }

    public ChatHud getChatHud() {
        return this.chatHud;
    }

    public int getTicks() {
        return this.ticks;
    }
}

