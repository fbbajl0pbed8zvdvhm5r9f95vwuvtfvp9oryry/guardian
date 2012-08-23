package net.minecraft.client.gui;

import java.awt.Color;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.network.handler.ClientNetworkHandler;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.entity.EnderDragonRenderer;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.mob.effect.StatusEffect;
import net.minecraft.entity.mob.monster.boss.Boss;
import net.minecraft.entity.mob.player.HungerManager;
import net.minecraft.entity.mob.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.text.StringUtils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.WorldChunk;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class GameGui extends GuiElement {
    private static final ItemRenderer ITEM_RENDERER = new ItemRenderer();
    private final Random random = new Random();
    private final Minecraft minecraft;
    private final ChatGui chat;
    private int ticks = 0;
    private String overlayMessage = "";
    private int overlayMessageCooldown = 0;
    private boolean overlayMessageTinted = false;
    public float vignetteBrightness = 1.0F;

    public GameGui(Minecraft var1) {
        this.minecraft = var1;
        this.chat = new ChatGui(var1);
    }

    public void render(float var1, boolean var2, int var3, int var4) {
        Window var5 = new Window(this.minecraft.options, this.minecraft.width, this.minecraft.height);
        int var6 = var5.getWidth();
        int var7 = var5.getHeight();
        TextRenderer var8 = this.minecraft.textRenderer;
        this.minecraft.gameRenderer.setupGuiState();
        GL11.glEnable(3042);
        if (Minecraft.isFancyGraphicsEnabled()) {
            this.renderVignette(this.minecraft.player.getBrightness(var1), var6, var7);
        } else {
            GL11.glBlendFunc(770, 771);
        }

        ItemStack var9 = this.minecraft.player.inventory.getArmor(3);
        if (this.minecraft.options.perspective == 0 && var9 != null && var9.id == Block.PUMPKIN.id) {
            this.renderPumpkinOverlay(var6, var7);
        }

        if (!this.minecraft.player.hasStatusEffect(StatusEffect.NAUSEA)) {
            float var10 = this.minecraft.player.lastPortalTime + (this.minecraft.player.portalTime - this.minecraft.player.lastPortalTime) * var1;
            if (var10 > 0.0F) {
                this.renderPortalOverlay(var10, var6, var7);
            }
        }

        if (!this.minecraft.interactionManager.hidesGui()) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glBindTexture(3553, this.minecraft.textureManager.load("/gui/gui.png"));
            PlayerInventory var31 = this.minecraft.player.inventory;
            this.drawOffset = -90.0F;
            this.drawTexture(var6 / 2 - 91, var7 - 22, 0, 0, 182, 22);
            this.drawTexture(var6 / 2 - 91 - 1 + var31.selectedSlot * 20, var7 - 22 - 1, 0, 22, 24, 22);
            GL11.glBindTexture(3553, this.minecraft.textureManager.load("/gui/icons.png"));
            GL11.glEnable(3042);
            GL11.glBlendFunc(775, 769);
            this.drawTexture(var6 / 2 - 7, var7 / 2 - 7, 0, 0, 16, 16);
            GL11.glDisable(3042);
            boolean var11 = this.minecraft.player.invulnerableTimer / 3 % 2 == 1;
            if (this.minecraft.player.invulnerableTimer < 10) {
                var11 = false;
            }

            int var12 = this.minecraft.player.getHealth();
            int var13 = this.minecraft.player.prevHealth;
            this.random.setSeed(this.ticks * 312871);
            boolean var14 = false;
            HungerManager var15 = this.minecraft.player.getHungerManager();
            int var16 = var15.getFoodLevel();
            int var17 = var15.getLastFoodLevel();
            this.minecraft.profiler.push("bossHealth");
            this.renderBossBars();
            this.minecraft.profiler.pop();
            if (this.minecraft.interactionManager.hasStatusBars()) {
                int var18 = var6 / 2 - 91;
                int var19 = var6 / 2 + 91;
                this.minecraft.profiler.push("expBar");
                int var20 = this.minecraft.player.getNextLevelExperience();
                if (var20 > 0) {
                    short var21 = 182;
                    int var22 = (int)(this.minecraft.player.xpProgress * (var21 + 1));
                    int var23 = var7 - 32 + 3;
                    this.drawTexture(var18, var23, 0, 64, var21, 5);
                    if (var22 > 0) {
                        this.drawTexture(var18, var23, 0, 69, var22, 5);
                    }
                }

                int var65 = var7 - 39;
                int var68 = var65 - 10;
                int var71 = this.minecraft.player.getArmorProtection();
                int var24 = -1;
                if (this.minecraft.player.hasStatusEffect(StatusEffect.REGENERATION)) {
                    var24 = this.ticks % 25;
                }

                this.minecraft.profiler.swap("healthArmor");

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

                    byte var79 = 16;
                    if (this.minecraft.player.hasStatusEffect(StatusEffect.POISON)) {
                        var79 += 36;
                    } else if (this.minecraft.player.hasStatusEffect(StatusEffect.WITHER)) {
                        var79 += 72;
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
                    if (this.minecraft.world.getData().isHardcore()) {
                        var30 = 5;
                    }

                    this.drawTexture(var28, var29, 16 + var27 * 9, 9 * var30, 9, 9);
                    if (var11) {
                        if (var25 * 2 + 1 < var13) {
                            this.drawTexture(var28, var29, var79 + 54, 9 * var30, 9, 9);
                        }

                        if (var25 * 2 + 1 == var13) {
                            this.drawTexture(var28, var29, var79 + 63, 9 * var30, 9, 9);
                        }
                    }

                    if (var25 * 2 + 1 < var12) {
                        this.drawTexture(var28, var29, var79 + 36, 9 * var30, 9, 9);
                    }

                    if (var25 * 2 + 1 == var12) {
                        this.drawTexture(var28, var29, var79 + 45, 9 * var30, 9, 9);
                    }
                }

                this.minecraft.profiler.swap("food");

                for (int var77 = 0; var77 < 10; var77++) {
                    int var80 = var65;
                    byte var82 = 16;
                    byte var84 = 0;
                    if (this.minecraft.player.hasStatusEffect(StatusEffect.HUNGER)) {
                        var82 += 36;
                        var84 = 13;
                    }

                    if (this.minecraft.player.getHungerManager().getSaturationLevel() <= 0.0F && this.ticks % (var16 * 3 + 1) == 0) {
                        var80 += this.random.nextInt(3) - 1;
                    }

                    if (var14) {
                        var84 = 1;
                    }

                    int var86 = var19 - var77 * 8 - 9;
                    this.drawTexture(var86, var80, 16 + var84 * 9, 27, 9, 9);
                    if (var14) {
                        if (var77 * 2 + 1 < var17) {
                            this.drawTexture(var86, var80, var82 + 54, 27, 9, 9);
                        }

                        if (var77 * 2 + 1 == var17) {
                            this.drawTexture(var86, var80, var82 + 63, 27, 9, 9);
                        }
                    }

                    if (var77 * 2 + 1 < var16) {
                        this.drawTexture(var86, var80, var82 + 36, 27, 9, 9);
                    }

                    if (var77 * 2 + 1 == var16) {
                        this.drawTexture(var86, var80, var82 + 45, 27, 9, 9);
                    }
                }

                this.minecraft.profiler.swap("air");
                if (this.minecraft.player.isSubmergedIn(Material.WATER)) {
                    int var78 = this.minecraft.player.getBreath();
                    int var81 = MathHelper.ceil((var78 - 2) * 10.0 / 300.0);
                    int var83 = MathHelper.ceil(var78 * 10.0 / 300.0) - var81;

                    for (int var85 = 0; var85 < var81 + var83; var85++) {
                        if (var85 < var81) {
                            this.drawTexture(var19 - var85 * 8 - 9, var68, 16, 18, 9, 9);
                        } else {
                            this.drawTexture(var19 - var85 * 8 - 9, var68, 25, 18, 9, 9);
                        }
                    }
                }

                this.minecraft.profiler.pop();
            }

            GL11.glDisable(3042);
            this.minecraft.profiler.push("actionBar");
            GL11.glEnable(32826);
            Lighting.turnOnGui();

            for (int var57 = 0; var57 < 9; var57++) {
                int var59 = var6 / 2 - 90 + var57 * 20 + 2;
                int var63 = var7 - 16 - 3;
                this.renderInventorySlot(var57, var59, var63, var1);
            }

            Lighting.turnOff();
            GL11.glDisable(32826);
            this.minecraft.profiler.pop();
        }

        if (this.minecraft.player.getSleepingTime() > 0) {
            this.minecraft.profiler.push("sleep");
            GL11.glDisable(2929);
            GL11.glDisable(3008);
            int var32 = this.minecraft.player.getSleepingTime();
            float var33 = var32 / 100.0F;
            if (var33 > 1.0F) {
                var33 = 1.0F - (var32 - 100) / 10.0F;
            }

            int var40 = (int)(220.0F * var33) << 24 | 1052704;
            fill(0, 0, var6, var7, var40);
            GL11.glEnable(3008);
            GL11.glEnable(2929);
            this.minecraft.profiler.pop();
        }

        if (this.minecraft.interactionManager.hasXpBar() && this.minecraft.player.xpLevel > 0) {
            this.minecraft.profiler.push("expLevel");
            boolean var34 = false;
            int var41 = var34 ? 16777215 : 8453920;
            String var45 = "" + this.minecraft.player.xpLevel;
            int var49 = (var6 - var8.getWidth(var45)) / 2;
            int var51 = var7 - 31 - 4;
            var8.draw(var45, var49 + 1, var51, 0);
            var8.draw(var45, var49 - 1, var51, 0);
            var8.draw(var45, var49, var51 + 1, 0);
            var8.draw(var45, var49, var51 - 1, 0);
            var8.draw(var45, var49, var51, var41);
            this.minecraft.profiler.pop();
        }

        if (this.minecraft.isDemo()) {
            this.minecraft.profiler.push("demo");
            String var35 = "";
            if (this.minecraft.world.getTime() >= 120500L) {
                var35 = I18n.translate("demo.demoExpired");
            } else {
                var35 = String.format(I18n.translate("demo.remainingTime"), StringUtils.getDurationString((int)(120500L - this.minecraft.world.getTime())));
            }

            int var42 = var8.getWidth(var35);
            var8.drawWithShadow(var35, var6 - var42 - 10, 5, 16777215);
            this.minecraft.profiler.pop();
        }

        if (this.minecraft.options.debugEnabled) {
            this.minecraft.profiler.push("debug");
            GL11.glPushMatrix();
            var8.drawWithShadow("Minecraft 12w34a (" + this.minecraft.fpsDebugInfo + ")", 2, 2, 16777215);
            var8.drawWithShadow(this.minecraft.getRenderChunkDebugInfo(), 2, 12, 16777215);
            var8.drawWithShadow(this.minecraft.getRenderEntityDebugInfo(), 2, 22, 16777215);
            var8.drawWithShadow(this.minecraft.getWorldDebugInfo(), 2, 32, 16777215);
            var8.drawWithShadow(this.minecraft.getChunkSourceDebugInfo(), 2, 42, 16777215);
            long var37 = Runtime.getRuntime().maxMemory();
            long var46 = Runtime.getRuntime().totalMemory();
            long var52 = Runtime.getRuntime().freeMemory();
            long var55 = var46 - var52;
            String var60 = "Used memory: " + var55 * 100L / var37 + "% (" + var55 / 1024L / 1024L + "MB) of " + var37 / 1024L / 1024L + "MB";
            this.drawString(var8, var60, var6 - var8.getWidth(var60) - 2, 2, 14737632);
            var60 = "Allocated memory: " + var46 * 100L / var37 + "% (" + var46 / 1024L / 1024L + "MB)";
            this.drawString(var8, var60, var6 - var8.getWidth(var60) - 2, 12, 14737632);
            this.drawString(var8, String.format("x: %.5f", this.minecraft.player.x), 2, 64, 14737632);
            this.drawString(
                var8, String.format("y: %.3f (feet pos, %.3f eyes pos)", this.minecraft.player.shape.minY, this.minecraft.player.y), 2, 72, 14737632
            );
            this.drawString(var8, String.format("z: %.5f", this.minecraft.player.z), 2, 80, 14737632);
            this.drawString(
                var8,
                "f: " + (MathHelper.floor(this.minecraft.player.yaw * 4.0F / 360.0F + 0.5) & 3) + " / " + MathHelper.wrapDegrees(this.minecraft.player.yaw),
                2,
                88,
                14737632
            );
            int var66 = MathHelper.floor(this.minecraft.player.x);
            int var69 = MathHelper.floor(this.minecraft.player.y);
            int var72 = MathHelper.floor(this.minecraft.player.z);
            if (this.minecraft.world != null && this.minecraft.world.isChunkLoaded(var66, var69, var72)) {
                WorldChunk var74 = this.minecraft.world.getChunk(var66, var72);
                this.drawString(
                    var8,
                    "lc: "
                        + (var74.getHighestSectionOffset() + 15)
                        + " b: "
                        + var74.getBiomeAt(var66 & 15, var72 & 15, this.minecraft.world.getBiomeSource()).name
                        + " bl: "
                        + var74.getLightAt(LightType.BLOCK, var66 & 15, var69, var72 & 15)
                        + " sl: "
                        + var74.getLightAt(LightType.SKY, var66 & 15, var69, var72 & 15)
                        + " rl: "
                        + var74.getActualLightAt(var66 & 15, var69, var72 & 15, 0),
                    2,
                    96,
                    14737632
                );
            }

            this.drawString(
                var8,
                String.format(
                    "ws: %.3f, fs: %.3f, g: %b",
                    this.minecraft.player.abilities.getWalkSpeed(),
                    this.minecraft.player.abilities.getFlySpeed(),
                    this.minecraft.player.onGround
                ),
                2,
                104,
                14737632
            );
            GL11.glPopMatrix();
            this.minecraft.profiler.pop();
        }

        if (this.overlayMessageCooldown > 0) {
            this.minecraft.profiler.push("overlayMessage");
            float var38 = this.overlayMessageCooldown - var1;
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
                if (this.overlayMessageTinted) {
                    var47 = Color.HSBtoRGB(var38 / 50.0F, 0.7F, 0.6F) & 16777215;
                }

                var8.draw(this.overlayMessage, -var8.getWidth(this.overlayMessage) / 2, -4, var47 + (var43 << 24));
                GL11.glDisable(3042);
                GL11.glPopMatrix();
            }

            this.minecraft.profiler.pop();
        }

        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glDisable(3008);
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, var7 - 48, 0.0F);
        this.minecraft.profiler.push("chat");
        this.chat.render(this.ticks);
        this.minecraft.profiler.pop();
        GL11.glPopMatrix();
        if (this.minecraft.options.playerListKey.pressed
            && (!this.minecraft.isIntegratedServerRunning() || this.minecraft.player.networkHandler.onlinePlayers.size() > 1)) {
            this.minecraft.profiler.push("playerList");
            ClientNetworkHandler var39 = this.minecraft.player.networkHandler;
            List var44 = var39.onlinePlayers;
            int var48 = var39.maxPlayerCount;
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
                    PlayerInfo var70 = (PlayerInfo)var44.get(var62);
                    var8.drawWithShadow(var70.name, var64, var67, 16777215);
                    this.minecraft.textureManager.bind(this.minecraft.textureManager.load("/gui/icons.png"));
                    byte var73 = 0;
                    byte var75 = 0;
                    if (var70.ping < 0) {
                        var75 = 5;
                    } else if (var70.ping < 150) {
                        var75 = 0;
                    } else if (var70.ping < 300) {
                        var75 = 1;
                    } else if (var70.ping < 600) {
                        var75 = 2;
                    } else if (var70.ping < 1000) {
                        var75 = 3;
                    } else {
                        var75 = 4;
                    }

                    this.drawOffset += 100.0F;
                    this.drawTexture(var64 + var54 - 12, var67, 0 + var73 * 10, 176 + var75 * 8, 10, 8);
                    this.drawOffset -= 100.0F;
                }
            }
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(2896);
        GL11.glEnable(3008);
    }

    private void renderBossBars() {
        if (EnderDragonRenderer.dragon != null) {
            Boss var1 = EnderDragonRenderer.dragon;
            EnderDragonRenderer.dragon = null;
            TextRenderer var2 = this.minecraft.textRenderer;
            Window var3 = new Window(this.minecraft.options, this.minecraft.width, this.minecraft.height);
            int var4 = var3.getWidth();
            short var5 = 182;
            int var6 = var4 / 2 - var5 / 2;
            int var7 = (int)((float)var1.getDisplayHealth() / var1.getMaxHealth() * (var5 + 1));
            byte var8 = 12;
            this.drawTexture(var6, var8, 0, 74, var5, 5);
            this.drawTexture(var6, var8, 0, 74, var5, 5);
            if (var7 > 0) {
                this.drawTexture(var6, var8, 0, 79, var7, 5);
            }

            String var9 = "Boss health";
            var2.drawWithShadow(var9, var4 / 2 - var2.getWidth(var9) / 2, var8 - 10, 16711935);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glBindTexture(3553, this.minecraft.textureManager.load("/gui/icons.png"));
        }
    }

    private void renderPumpkinOverlay(int var1, int var2) {
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GL11.glBlendFunc(770, 771);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3008);
        GL11.glBindTexture(3553, this.minecraft.textureManager.load("%blur%/misc/pumpkinblur.png"));
        Tesselator var3 = Tesselator.INSTANCE;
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

        this.vignetteBrightness = (float)(this.vignetteBrightness + (var1 - this.vignetteBrightness) * 0.01);
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GL11.glBlendFunc(0, 769);
        GL11.glColor4f(this.vignetteBrightness, this.vignetteBrightness, this.vignetteBrightness, 1.0F);
        GL11.glBindTexture(3553, this.minecraft.textureManager.load("%blur%/misc/vignette.png"));
        Tesselator var4 = Tesselator.INSTANCE;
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

    private void renderPortalOverlay(float var1, int var2, int var3) {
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
        GL11.glBindTexture(3553, this.minecraft.textureManager.load("/terrain.png"));
        float var4 = Block.NETHER_PORTAL.sprite % 16 / 16.0F;
        float var5 = Block.NETHER_PORTAL.sprite / 16 / 16.0F;
        float var6 = (Block.NETHER_PORTAL.sprite % 16 + 1) / 16.0F;
        float var7 = (Block.NETHER_PORTAL.sprite / 16 + 1) / 16.0F;
        Tesselator var8 = Tesselator.INSTANCE;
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

    private void renderInventorySlot(int var1, int var2, int var3, float var4) {
        ItemStack var5 = this.minecraft.player.inventory.items[var1];
        if (var5 != null) {
            float var6 = var5.popAnimationTime - var4;
            if (var6 > 0.0F) {
                GL11.glPushMatrix();
                float var7 = 1.0F + var6 / 5.0F;
                GL11.glTranslatef(var2 + 8, var3 + 12, 0.0F);
                GL11.glScalef(1.0F / var7, (var7 + 1.0F) / 2.0F, 1.0F);
                GL11.glTranslatef(-(var2 + 8), -(var3 + 12), 0.0F);
            }

            ITEM_RENDERER.renderGuiItemWithEnchantmentGlint(this.minecraft.textRenderer, this.minecraft.textureManager, var5, var2, var3);
            if (var6 > 0.0F) {
                GL11.glPopMatrix();
            }

            ITEM_RENDERER.renderGuiItemDecoration(this.minecraft.textRenderer, this.minecraft.textureManager, var5, var2, var3);
        }
    }

    public void tick() {
        if (this.overlayMessageCooldown > 0) {
            this.overlayMessageCooldown--;
        }

        this.ticks++;
    }

    public void setRecordPlayingOverlay(String var1) {
        this.overlayMessage = "Now playing: " + var1;
        this.overlayMessageCooldown = 60;
        this.overlayMessageTinted = true;
    }

    public ChatGui getChat() {
        return this.chat;
    }

    public int getTicks() {
        return this.ticks;
    }
}

