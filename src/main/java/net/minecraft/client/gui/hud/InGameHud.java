package net.minecraft.client.gui.hud;

import java.awt.Color;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Texture;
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
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Formatting;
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
            this.mc.textureManager.method_5146("/gui/gui.png");
            PlayerInventory var31 = this.mc.playerEntity.inventory;
            this.zOffset = -90.0F;
            this.drawTexture(var6 / 2 - 91, var7 - 22, 0, 0, 182, 22);
            this.drawTexture(var6 / 2 - 91 - 1 + var31.selectedSlot * 20, var7 - 22 - 1, 0, 22, 24, 22);
            this.mc.textureManager.method_5146("/gui/icons.png");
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

                int var70 = var7 - 39;
                int var73 = var70 - 10;
                int var76 = this.mc.playerEntity.method_2601();
                int var24 = -1;
                if (this.mc.playerEntity.hasStatusEffect(StatusEffect.REGENERATION)) {
                    var24 = this.ticks % 25;
                }

                this.mc.profiler.swap("healthArmor");

                for (int var25 = 0; var25 < 10; var25++) {
                    if (var76 > 0) {
                        int var26 = var18 + var25 * 8;
                        if (var25 * 2 + 1 < var76) {
                            this.drawTexture(var26, var73, 34, 9, 9, 9);
                        }

                        if (var25 * 2 + 1 == var76) {
                            this.drawTexture(var26, var73, 25, 9, 9, 9);
                        }

                        if (var25 * 2 + 1 > var76) {
                            this.drawTexture(var26, var73, 16, 9, 9, 9);
                        }
                    }

                    byte var85 = 16;
                    if (this.mc.playerEntity.hasStatusEffect(StatusEffect.POISON)) {
                        var85 += 36;
                    } else if (this.mc.playerEntity.hasStatusEffect(StatusEffect.WITHER)) {
                        var85 += 72;
                    }

                    byte var27 = 0;
                    if (var11) {
                        var27 = 1;
                    }

                    int var28 = var18 + var25 * 8;
                    int var29 = var70;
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
                            this.drawTexture(var28, var29, var85 + 54, 9 * var30, 9, 9);
                        }

                        if (var25 * 2 + 1 == var13) {
                            this.drawTexture(var28, var29, var85 + 63, 9 * var30, 9, 9);
                        }
                    }

                    if (var25 * 2 + 1 < var12) {
                        this.drawTexture(var28, var29, var85 + 36, 9 * var30, 9, 9);
                    }

                    if (var25 * 2 + 1 == var12) {
                        this.drawTexture(var28, var29, var85 + 45, 9 * var30, 9, 9);
                    }
                }

                this.mc.profiler.swap("food");

                for (int var81 = 0; var81 < 10; var81++) {
                    int var86 = var70;
                    byte var90 = 16;
                    byte var95 = 0;
                    if (this.mc.playerEntity.hasStatusEffect(StatusEffect.HUNGER)) {
                        var90 += 36;
                        var95 = 13;
                    }

                    if (this.mc.playerEntity.getHungerManager().getSaturationLevel() <= 0.0F && this.ticks % (var16 * 3 + 1) == 0) {
                        var86 += this.random.nextInt(3) - 1;
                    }

                    if (var14) {
                        var95 = 1;
                    }

                    int var98 = var19 - var81 * 8 - 9;
                    this.drawTexture(var98, var86, 16 + var95 * 9, 27, 9, 9);
                    if (var14) {
                        if (var81 * 2 + 1 < var17) {
                            this.drawTexture(var98, var86, var90 + 54, 27, 9, 9);
                        }

                        if (var81 * 2 + 1 == var17) {
                            this.drawTexture(var98, var86, var90 + 63, 27, 9, 9);
                        }
                    }

                    if (var81 * 2 + 1 < var16) {
                        this.drawTexture(var98, var86, var90 + 36, 27, 9, 9);
                    }

                    if (var81 * 2 + 1 == var16) {
                        this.drawTexture(var98, var86, var90 + 45, 27, 9, 9);
                    }
                }

                this.mc.profiler.swap("air");
                if (this.mc.playerEntity.isSubmergedIn(Material.WATER)) {
                    int var82 = this.mc.playerEntity.getAir();
                    int var87 = MathHelper.ceil((var82 - 2) * 10.0 / 300.0);
                    int var91 = MathHelper.ceil(var82 * 10.0 / 300.0) - var87;

                    for (int var96 = 0; var96 < var87 + var91; var96++) {
                        if (var96 < var87) {
                            this.drawTexture(var19 - var96 * 8 - 9, var73, 16, 18, 9, 9);
                        } else {
                            this.drawTexture(var19 - var96 * 8 - 9, var73, 25, 18, 9, 9);
                        }
                    }
                }

                this.mc.profiler.pop();
            }

            GL11.glDisable(3042);
            this.mc.profiler.push("actionBar");
            GL11.glEnable(32826);
            DiffuseLighting.enable();

            for (int var62 = 0; var62 < 9; var62++) {
                int var64 = var6 / 2 - 90 + var62 * 20 + 2;
                int var68 = var7 - 16 - 3;
                this.renderActionBar(var62, var64, var68, var1);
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

            int var42 = (int)(220.0F * var33) << 24 | 1052704;
            fill(0, 0, var6, var7, var42);
            GL11.glEnable(3008);
            GL11.glEnable(2929);
            this.mc.profiler.pop();
        }

        if (this.mc.interactionManager.hasExperienceBar() && this.mc.playerEntity.experienceLevel > 0) {
            this.mc.profiler.push("expLevel");
            boolean var34 = false;
            int var43 = var34 ? 16777215 : 8453920;
            String var48 = "" + this.mc.playerEntity.experienceLevel;
            int var53 = (var6 - var8.getStringWidth(var48)) / 2;
            int var56 = var7 - 31 - 4;
            var8.draw(var48, var53 + 1, var56, 0);
            var8.draw(var48, var53 - 1, var56, 0);
            var8.draw(var48, var53, var56 + 1, 0);
            var8.draw(var48, var53, var56 - 1, 0);
            var8.draw(var48, var53, var56, var43);
            this.mc.profiler.pop();
        }

        if (this.mc.options.heldItemTooltips) {
            this.mc.profiler.push("toolHighlight");
            if (this.heldItemTooltipFade > 0 && this.heldItem != null) {
                String var35 = this.heldItem.getCustomName();
                int var44 = (var6 - var8.getStringWidth(var35)) / 2;
                int var49 = var7 - 59;
                if (!this.mc.interactionManager.hasStatusBars()) {
                    var49 += 14;
                }

                int var54 = (int)(this.heldItemTooltipFade * 256.0F / 10.0F);
                if (var54 > 255) {
                    var54 = 255;
                }

                if (var54 > 0) {
                    GL11.glPushMatrix();
                    GL11.glEnable(3042);
                    GL11.glBlendFunc(770, 771);
                    var8.method_956(var35, var44, var49, 16777215 + (var54 << 24));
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

            int var45 = var8.getStringWidth(var36);
            var8.method_956(var36, var6 - var45 - 10, 5, 16777215);
            this.mc.profiler.pop();
        }

        if (this.mc.options.debugEnabled) {
            this.mc.profiler.push("debug");
            GL11.glPushMatrix();
            var8.method_956("Minecraft 1.5.1 (" + this.mc.fpsDebugString + ")", 2, 2, 16777215);
            var8.method_956(this.mc.getChunkDebugString(), 2, 12, 16777215);
            var8.method_956(this.mc.getEntitiesDebugString(), 2, 22, 16777215);
            var8.method_956(this.mc.getParticleDebugString(), 2, 32, 16777215);
            var8.method_956(this.mc.getWorldDebugString(), 2, 42, 16777215);
            long var38 = Runtime.getRuntime().maxMemory();
            long var50 = Runtime.getRuntime().totalMemory();
            long var57 = Runtime.getRuntime().freeMemory();
            long var60 = var50 - var57;
            String var65 = "Used memory: " + var60 * 100L / var38 + "% (" + var60 / 1024L / 1024L + "MB) of " + var38 / 1024L / 1024L + "MB";
            this.drawWithShadow(var8, var65, var6 - var8.getStringWidth(var65) - 2, 2, 14737632);
            var65 = "Allocated memory: " + var50 * 100L / var38 + "% (" + var50 / 1024L / 1024L + "MB)";
            this.drawWithShadow(var8, var65, var6 - var8.getStringWidth(var65) - 2, 12, 14737632);
            int var71 = MathHelper.floor(this.mc.playerEntity.x);
            int var74 = MathHelper.floor(this.mc.playerEntity.y);
            int var77 = MathHelper.floor(this.mc.playerEntity.z);
            this.drawWithShadow(var8, String.format("x: %.5f (%d) // c: %d (%d)", this.mc.playerEntity.x, var71, var71 >> 4, var71 & 15), 2, 64, 14737632);
            this.drawWithShadow(
                var8, String.format("y: %.3f (feet pos, %.3f eyes pos)", this.mc.playerEntity.boundingBox.minY, this.mc.playerEntity.y), 2, 72, 14737632
            );
            this.drawWithShadow(var8, String.format("z: %.5f (%d) // c: %d (%d)", this.mc.playerEntity.z, var77, var77 >> 4, var77 & 15), 2, 80, 14737632);
            int var79 = MathHelper.floor(this.mc.playerEntity.yaw * 4.0F / 360.0F + 0.5) & 3;
            this.drawWithShadow(var8, "f: " + var79 + " (" + Axis.NAMES[var79] + ") / " + MathHelper.wrapDegrees(this.mc.playerEntity.yaw), 2, 88, 14737632);
            if (this.mc.world != null && this.mc.world.isPosLoaded(var71, var74, var77)) {
                Chunk var83 = this.mc.world.getChunkFromPos(var71, var77);
                this.drawWithShadow(
                    var8,
                    "lc: "
                        + (var83.getHighestNonEmptySectionYOffset() + 15)
                        + " b: "
                        + var83.getBiome(var71 & 15, var77 & 15, this.mc.world.getBiomeSource()).name
                        + " bl: "
                        + var83.method_3890(LightType.BLOCK, var71 & 15, var74, var77 & 15)
                        + " sl: "
                        + var83.method_3890(LightType.SKY, var71 & 15, var74, var77 & 15)
                        + " rl: "
                        + var83.method_3905(var71 & 15, var74, var77 & 15, 0),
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
                    this.mc.world.getHighestBlockY(var71, var77)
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
            int var46 = (int)(var39 * 256.0F / 20.0F);
            if (var46 > 255) {
                var46 = 255;
            }

            if (var46 > 0) {
                GL11.glPushMatrix();
                GL11.glTranslatef(var6 / 2, var7 - 48, 0.0F);
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                int var51 = 16777215;
                if (this.overlayTinted) {
                    var51 = Color.HSBtoRGB(var39 / 50.0F, 0.7F, 0.6F) & 16777215;
                }

                var8.draw(this.overlayMessage, -var8.getStringWidth(this.overlayMessage) / 2, -4, var51 + (var46 << 24));
                GL11.glDisable(3042);
                GL11.glPopMatrix();
            }

            this.mc.profiler.pop();
        }

        ScoreboardObjective var40 = this.mc.world.getScoreboard().getObjectiveForSlot(1);
        if (var40 != null) {
            this.method_4943(var40, var7, var6, var8);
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
        var40 = this.mc.world.getScoreboard().getObjectiveForSlot(0);
        if (this.mc.options.playerListKey.pressed
            && (!this.mc.isIntegratedServerRunning() || this.mc.playerEntity.field_1667.field_1618.size() > 1 || var40 != null)) {
            this.mc.profiler.push("playerList");
            ClientLoopbackPlayNetworkHandler var47 = this.mc.playerEntity.field_1667;
            List var52 = var47.field_1618;
            int var55 = var47.field_1619;
            int var58 = var55;

            int var59;
            for (var59 = 1; var58 > 20; var58 = (var55 + var59 - 1) / var59) {
                var59++;
            }

            int var61 = 300 / var59;
            if (var61 > 150) {
                var61 = 150;
            }

            int var63 = (var6 - var59 * var61) / 2;
            byte var67 = 10;
            fill(var63 - 1, var67 - 1, var63 + var61 * var59, var67 + 9 * var58, Integer.MIN_VALUE);

            for (int var69 = 0; var69 < var55; var69++) {
                int var72 = var63 + var69 % var59 * var61;
                int var75 = var67 + var69 / var59 * 9;
                fill(var72, var75, var72 + var61 - 1, var75 + 8, 553648127);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glEnable(3008);
                if (var69 < var52.size()) {
                    class_482 var78 = (class_482)var52.get(var69);
                    Team var80 = this.mc.world.getScoreboard().getPlayerTeam(var78.field_1679);
                    String var84 = Team.method_4851(var80, var78.field_1679);
                    var8.method_956(var84, var72, var75, 16777215);
                    if (var40 != null) {
                        int var88 = var72 + var8.getStringWidth(var84) + 5;
                        int var92 = var72 + var61 - 12 - 5;
                        if (var92 - var88 > 5) {
                            ScoreboardPlayerScore var97 = var40.getScoreboard().getPlayerScore(var78.field_1679, var40);
                            String var99 = Formatting.YELLOW + "" + var97.getScore();
                            var8.method_956(var99, var92 - var8.getStringWidth(var99), var75, 16777215);
                        }
                    }

                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    this.mc.textureManager.method_5146("/gui/icons.png");
                    byte var89 = 0;
                    byte var93 = 0;
                    if (var78.field_1680 < 0) {
                        var93 = 5;
                    } else if (var78.field_1680 < 150) {
                        var93 = 0;
                    } else if (var78.field_1680 < 300) {
                        var93 = 1;
                    } else if (var78.field_1680 < 600) {
                        var93 = 2;
                    } else if (var78.field_1680 < 1000) {
                        var93 = 3;
                    } else {
                        var93 = 4;
                    }

                    this.zOffset += 100.0F;
                    this.drawTexture(var72 + var61 - 12, var75, 0 + var89 * 10, 176 + var93 * 8, 10, 8);
                    this.zOffset -= 100.0F;
                }
            }
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(2896);
        GL11.glEnable(3008);
    }

    private void method_4943(ScoreboardObjective var1, int var2, int var3, TextRenderer var4) {
        Scoreboard var5 = var1.getScoreboard();
        Collection var6 = var5.getAllPlayerScores(var1);
        if (var6.size() <= 15) {
            int var7 = var4.getStringWidth(var1.getDisplayName());

            for (ScoreboardPlayerScore var9 : var6) {
                Team var10 = var5.getPlayerTeam(var9.getPlayerName());
                String var11 = Team.method_4851(var10, var9.getPlayerName()) + ": " + Formatting.RED + var9.getScore();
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
                String var16 = Team.method_4851(var15, var14.getPlayerName());
                String var17 = Formatting.RED + "" + var14.getScore();
                int var18 = var25;
                int var19 = var23 - var12 * var4.fontHeight;
                int var20 = var3 - var24 + 2;
                fill(var18 - 2, var19, var20, var19 + var4.fontHeight, 1342177280);
                var4.draw(var16, var18, var19, 553648127);
                var4.draw(var17, var20 - var4.getStringWidth(var17), var19, 553648127);
                if (var12 == var6.size()) {
                    String var21 = var1.getDisplayName();
                    fill(var18 - 2, var19 - var4.fontHeight - 1, var20, var19 - 1, 1610612736);
                    fill(var18 - 2, var19 - 1, var20, var19, 1342177280);
                    var4.draw(var21, var18 + var7 / 2 - var4.getStringWidth(var21) / 2, var19 - var4.fontHeight, 553648127);
                }
            }
        }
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
            this.mc.textureManager.method_5146("/gui/icons.png");
        }
    }

    private void renderPumpkinBlur(int var1, int var2) {
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GL11.glBlendFunc(770, 771);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3008);
        this.mc.textureManager.method_5146("%blur%/misc/pumpkinblur.png");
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
        this.mc.textureManager.method_5146("%blur%/misc/vignette.png");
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
        this.mc.textureManager.method_5146("/terrain.png");
        Texture var4 = Block.NETHER_PORTAL.getSideTexture(1);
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

