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

                int var65 = var7 - 39;
                int var68 = var65 - 10;
                int var71 = this.mc.playerEntity.method_2601();
                int var24 = -1;
                if (this.mc.playerEntity.hasStatusEffect(StatusEffect.REGENERATION)) {
                    var24 = this.ticks % 25;
                }

                this.mc.profiler.swap("healthArmor");

                for (int var25 = 0; var25 < 10; var25++) {
                    if (var71 > 0) {
                        int var26 = var18 + var25 * 8;
                        if (var25 * 2 + 1 < var71) {
                            this.drawTexture(var26, var68, 34, 9, 9, 9);
                        }

                        if (var25 * 2 + 1 == var71) {
                            this.drawTexture(var26, var68, 25, 9, 9, 9);
                        }

                        if (var25 * 2 + 1 > var71) {
                            this.drawTexture(var26, var68, 16, 9, 9, 9);
                        }
                    }

                    byte var80 = 16;
                    if (this.mc.playerEntity.hasStatusEffect(StatusEffect.POISON)) {
                        var80 += 36;
                    } else if (this.mc.playerEntity.hasStatusEffect(StatusEffect.WITHER)) {
                        var80 += 72;
                    }

                    byte var27 = 0;
                    if (var11) {
                        var27 = 1;
                    }

                    int var28 = var18 + var25 * 8;
                    int var29 = var65;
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
                            this.drawTexture(var28, var29, var80 + 54, 9 * var30, 9, 9);
                        }

                        if (var25 * 2 + 1 == var13) {
                            this.drawTexture(var28, var29, var80 + 63, 9 * var30, 9, 9);
                        }
                    }

                    if (var25 * 2 + 1 < var12) {
                        this.drawTexture(var28, var29, var80 + 36, 9 * var30, 9, 9);
                    }

                    if (var25 * 2 + 1 == var12) {
                        this.drawTexture(var28, var29, var80 + 45, 9 * var30, 9, 9);
                    }
                }

                this.mc.profiler.swap("food");

                for (int var77 = 0; var77 < 10; var77++) {
                    int var81 = var65;
                    byte var83 = 16;
                    byte var85 = 0;
                    if (this.mc.playerEntity.hasStatusEffect(StatusEffect.HUNGER)) {
                        var83 += 36;
                        var85 = 13;
                    }

                    if (this.mc.playerEntity.getHungerManager().getSaturationLevel() <= 0.0F && this.ticks % (var16 * 3 + 1) == 0) {
                        var81 += this.random.nextInt(3) - 1;
                    }

                    if (var14) {
                        var85 = 1;
                    }

                    int var87 = var19 - var77 * 8 - 9;
                    this.drawTexture(var87, var81, 16 + var85 * 9, 27, 9, 9);
                    if (var14) {
                        if (var77 * 2 + 1 < var17) {
                            this.drawTexture(var87, var81, var83 + 54, 27, 9, 9);
                        }

                        if (var77 * 2 + 1 == var17) {
                            this.drawTexture(var87, var81, var83 + 63, 27, 9, 9);
                        }
                    }

                    if (var77 * 2 + 1 < var16) {
                        this.drawTexture(var87, var81, var83 + 36, 27, 9, 9);
                    }

                    if (var77 * 2 + 1 == var16) {
                        this.drawTexture(var87, var81, var83 + 45, 27, 9, 9);
                    }
                }

                this.mc.profiler.swap("air");
                if (this.mc.playerEntity.isSubmergedIn(Material.WATER)) {
                    int var78 = this.mc.playerEntity.getAir();
                    int var82 = MathHelper.ceil((var78 - 2) * 10.0 / 300.0);
                    int var84 = MathHelper.ceil(var78 * 10.0 / 300.0) - var82;

                    for (int var86 = 0; var86 < var82 + var84; var86++) {
                        if (var86 < var82) {
                            this.drawTexture(var19 - var86 * 8 - 9, var68, 16, 18, 9, 9);
                        } else {
                            this.drawTexture(var19 - var86 * 8 - 9, var68, 25, 18, 9, 9);
                        }
                    }
                }

                this.mc.profiler.pop();
            }

            GL11.glDisable(3042);
            this.mc.profiler.push("actionBar");
            GL11.glEnable(32826);
            DiffuseLighting.enable();

            for (int var57 = 0; var57 < 9; var57++) {
                int var59 = var6 / 2 - 90 + var57 * 20 + 2;
                int var63 = var7 - 16 - 3;
                this.renderActionBar(var57, var59, var63, var1);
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

            int var40 = (int)(220.0F * var33) << 24 | 1052704;
            fill(0, 0, var6, var7, var40);
            GL11.glEnable(3008);
            GL11.glEnable(2929);
            this.mc.profiler.pop();
        }

        if (this.mc.interactionManager.hasExperienceBar() && this.mc.playerEntity.experienceLevel > 0) {
            this.mc.profiler.push("expLevel");
            boolean var34 = false;
            int var41 = var34 ? 16777215 : 8453920;
            String var45 = "" + this.mc.playerEntity.experienceLevel;
            int var49 = (var6 - var8.getStringWidth(var45)) / 2;
            int var51 = var7 - 31 - 4;
            var8.method_4247(var45, var49 + 1, var51, 0);
            var8.method_4247(var45, var49 - 1, var51, 0);
            var8.method_4247(var45, var49, var51 + 1, 0);
            var8.method_4247(var45, var49, var51 - 1, 0);
            var8.method_4247(var45, var49, var51, var41);
            this.mc.profiler.pop();
        }

        if (this.mc.isDemo()) {
            this.mc.profiler.push("demo");
            String var35 = "";
            if (this.mc.world.getLastUpdateTime() >= 120500L) {
                var35 = CommonI18n.translate("demo.demoExpired");
            } else {
                var35 = String.format(CommonI18n.translate("demo.remainingTime"), ChatUtil.ticksToString((int)(120500L - this.mc.world.getLastUpdateTime())));
            }

            int var42 = var8.getStringWidth(var35);
            var8.method_956(var35, var6 - var42 - 10, 5, 16777215);
            this.mc.profiler.pop();
        }

        if (this.mc.options.debugEnabled) {
            this.mc.profiler.push("debug");
            GL11.glPushMatrix();
            var8.method_956("Minecraft 1.4.2 (" + this.mc.fpsDebugString + ")", 2, 2, 16777215);
            var8.method_956(this.mc.getChunkDebugString(), 2, 12, 16777215);
            var8.method_956(this.mc.getEntitiesDebugString(), 2, 22, 16777215);
            var8.method_956(this.mc.getParticleDebugString(), 2, 32, 16777215);
            var8.method_956(this.mc.getWorldDebugString(), 2, 42, 16777215);
            long var37 = Runtime.getRuntime().maxMemory();
            long var46 = Runtime.getRuntime().totalMemory();
            long var52 = Runtime.getRuntime().freeMemory();
            long var55 = var46 - var52;
            String var60 = "Used memory: " + var55 * 100L / var37 + "% (" + var55 / 1024L / 1024L + "MB) of " + var37 / 1024L / 1024L + "MB";
            this.drawWithShadow(var8, var60, var6 - var8.getStringWidth(var60) - 2, 2, 14737632);
            var60 = "Allocated memory: " + var46 * 100L / var37 + "% (" + var46 / 1024L / 1024L + "MB)";
            this.drawWithShadow(var8, var60, var6 - var8.getStringWidth(var60) - 2, 12, 14737632);
            int var66 = MathHelper.floor(this.mc.playerEntity.x);
            int var69 = MathHelper.floor(this.mc.playerEntity.y);
            int var72 = MathHelper.floor(this.mc.playerEntity.z);
            this.drawWithShadow(var8, String.format("x: %.5f (%d) // c: %d (%d)", this.mc.playerEntity.x, var66, var66 >> 4, var66 & 15), 2, 64, 14737632);
            this.drawWithShadow(
                var8, String.format("y: %.3f (feet pos, %.3f eyes pos)", this.mc.playerEntity.boundingBox.minY, this.mc.playerEntity.y), 2, 72, 14737632
            );
            this.drawWithShadow(var8, String.format("z: %.5f (%d) // c: %d (%d)", this.mc.playerEntity.z, var72, var72 >> 4, var72 & 15), 2, 80, 14737632);
            int var74 = MathHelper.floor(this.mc.playerEntity.yaw * 4.0F / 360.0F + 0.5) & 3;
            this.drawWithShadow(var8, "f: " + var74 + " (" + Axis.NAMES[var74] + ") / " + MathHelper.wrapDegrees(this.mc.playerEntity.yaw), 2, 88, 14737632);
            if (this.mc.world != null && this.mc.world.isPosLoaded(var66, var69, var72)) {
                Chunk var79 = this.mc.world.getChunkFromPos(var66, var72);
                this.drawWithShadow(
                    var8,
                    "lc: "
                        + (var79.getHighestNonEmptySectionYOffset() + 15)
                        + " b: "
                        + var79.getBiome(var66 & 15, var72 & 15, this.mc.world.getBiomeSource()).name
                        + " bl: "
                        + var79.method_3890(LightType.BLOCK, var66 & 15, var69, var72 & 15)
                        + " sl: "
                        + var79.method_3890(LightType.SKY, var66 & 15, var69, var72 & 15)
                        + " rl: "
                        + var79.method_3905(var66 & 15, var69, var72 & 15, 0),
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
                    this.mc.world.getHighestBlockY(var66, var72)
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
            float var38 = this.overlayRemaining - var1;
            int var43 = (int)(var38 * 256.0F / 20.0F);
            if (var43 > 255) {
                var43 = 255;
            }

            if (var43 > 0) {
                GL11.glPushMatrix();
                GL11.glTranslatef(var6 / 2, var7 - 48, 0.0F);
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                int var47 = 16777215;
                if (this.overlayTinted) {
                    var47 = Color.HSBtoRGB(var38 / 50.0F, 0.7F, 0.6F) & 16777215;
                }

                var8.method_4247(this.overlayMessage, -var8.getStringWidth(this.overlayMessage) / 2, -4, var47 + (var43 << 24));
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
            ClientLoopbackPlayNetworkHandler var39 = this.mc.playerEntity.field_1667;
            List var44 = var39.field_1618;
            int var48 = var39.field_1619;
            int var50 = var48;

            int var53;
            for (var53 = 1; var50 > 20; var50 = (var48 + var53 - 1) / var53) {
                var53++;
            }

            int var54 = 300 / var53;
            if (var54 > 150) {
                var54 = 150;
            }

            int var56 = (var6 - var53 * var54) / 2;
            byte var58 = 10;
            fill(var56 - 1, var58 - 1, var56 + var54 * var53, var58 + 9 * var50, Integer.MIN_VALUE);

            for (int var62 = 0; var62 < var48; var62++) {
                int var64 = var56 + var62 % var53 * var54;
                int var67 = var58 + var62 / var53 * 9;
                fill(var64, var67, var64 + var54 - 1, var67 + 8, 553648127);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glEnable(3008);
                if (var62 < var44.size()) {
                    class_482 var70 = (class_482)var44.get(var62);
                    var8.method_956(var70.field_1679, var64, var67, 16777215);
                    this.mc.textureManager.bindTexture(this.mc.textureManager.getTextureFromPath("/gui/icons.png"));
                    byte var73 = 0;
                    byte var75 = 0;
                    if (var70.field_1680 < 0) {
                        var75 = 5;
                    } else if (var70.field_1680 < 150) {
                        var75 = 0;
                    } else if (var70.field_1680 < 300) {
                        var75 = 1;
                    } else if (var70.field_1680 < 600) {
                        var75 = 2;
                    } else if (var70.field_1680 < 1000) {
                        var75 = 3;
                    } else {
                        var75 = 4;
                    }

                    this.zOffset += 100.0F;
                    this.drawTexture(var64 + var54 - 12, var67, 0 + var73 * 10, 176 + var75 * 8, 10, 8);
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

