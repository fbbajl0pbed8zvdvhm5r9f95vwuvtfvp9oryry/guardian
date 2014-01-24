package net.minecraft.client.gui;

import java.awt.Color;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.client.gui.overlay.StreamOverlay;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.player.HungerManager;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.WorldChunk;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class GameGui extends GuiElement {
    private static final Identifier VIGNETTE_LOCATION = new Identifier("textures/misc/vignette.png");
    private static final Identifier WIDGETS_LOCATION = new Identifier("textures/gui/widgets.png");
    private static final Identifier PUMPKIN_BLUR_LOCATION = new Identifier("textures/misc/pumpkinblur.png");
    private static final ItemRenderer ITEM_RENDERER = new ItemRenderer();
    private final Random random = new Random();
    private final Minecraft minecraft;
    private final ChatGui chat;
    private final StreamOverlay streamOverlay;
    private int ticks;
    private String overlayMessage = "";
    private int overlayMessageCooldown;
    private boolean overlayMessageTinted;
    public float vignetteBrightness = 1.0F;
    private int mainHandMessageTimer;
    private ItemStack itemInMainHand;

    public GameGui(Minecraft var1) {
        this.minecraft = var1;
        this.chat = new ChatGui(var1);
        this.streamOverlay = new StreamOverlay(this.minecraft);
    }

    public void render(float var1, boolean var2, int var3, int var4) {
        Window var5 = new Window(this.minecraft, this.minecraft.width, this.minecraft.height);
        int var6 = var5.getWidth();
        int var7 = var5.getHeight();
        TextRenderer var8 = this.minecraft.textRenderer;
        this.minecraft.gameRenderer.setupGuiState();
        GL11.glEnable(3042);
        if (Minecraft.isFancyGraphicsEnabled()) {
            this.renderVignette(this.minecraft.player.getBrightness(var1), var6, var7);
        } else {
            GLX.blendFuncSeparate(770, 771, 1, 0);
        }

        ItemStack var9 = this.minecraft.player.inventory.getArmor(3);
        if (this.minecraft.options.perspective == 0 && var9 != null && var9.getItem() == Item.byBlock(Blocks.PUMPKIN)) {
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
            this.minecraft.getTextureManager().bind(WIDGETS_LOCATION);
            PlayerInventory var31 = this.minecraft.player.inventory;
            this.drawOffset = -90.0F;
            this.drawTexture(var6 / 2 - 91, var7 - 22, 0, 0, 182, 22);
            this.drawTexture(var6 / 2 - 91 - 1 + var31.selectedSlot * 20, var7 - 22 - 1, 0, 22, 24, 22);
            this.minecraft.getTextureManager().bind(ICONS_LOCATION);
            GL11.glEnable(3042);
            if (!this.minecraft.options.debugEnabled) {
                GLX.blendFuncSeparate(775, 769, 1, 0);
                this.drawTexture(var6 / 2 - 7, var7 / 2 - 7, 0, 0, 16, 16);
            }

            GLX.blendFuncSeparate(770, 771, 1, 0);
            this.minecraft.profiler.push("bossHealth");
            this.renderBossBars();
            this.minecraft.profiler.pop();
            if (this.minecraft.interactionManager.hasStatusBars()) {
                this.renderStatusBars(var6, var7);
            }

            this.minecraft.profiler.push("actionBar");
            GL11.glEnable(32826);
            Lighting.turnOnGui();

            for (int var11 = 0; var11 < 9; var11++) {
                int var12 = var6 / 2 - 90 + var11 * 20 + 2;
                int var13 = var7 - 16 - 3;
                this.renderInventorySlot(var11, var12, var13, var1);
            }

            Lighting.turnOff();
            GL11.glDisable(32826);
            this.minecraft.profiler.pop();
            GL11.glDisable(3042);
        }

        if (this.minecraft.player.getSleepingTime() > 0) {
            this.minecraft.profiler.push("sleep");
            GL11.glDisable(2929);
            GL11.glDisable(3008);
            int var32 = this.minecraft.player.getSleepingTime();
            float var34 = var32 / 100.0F;
            if (var34 > 1.0F) {
                var34 = 1.0F - (var32 - 100) / 10.0F;
            }

            int var36 = (int)(220.0F * var34) << 24 | 1052704;
            fill(0, 0, var6, var7, var36);
            GL11.glEnable(3008);
            GL11.glEnable(2929);
            this.minecraft.profiler.pop();
        }

        int var33 = 16777215;
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        int var35 = var6 / 2 - 91;
        if (this.minecraft.player.isRidingRideableMob()) {
            this.minecraft.profiler.push("jumpBar");
            this.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
            float var37 = this.minecraft.player.getRidingJumpProgress();
            short var46 = 182;
            int var14 = (int)(var37 * (var46 + 1));
            int var15 = var7 - 32 + 3;
            this.drawTexture(var35, var15, 0, 84, var46, 5);
            if (var14 > 0) {
                this.drawTexture(var35, var15, 0, 89, var14, 5);
            }

            this.minecraft.profiler.pop();
        } else if (this.minecraft.interactionManager.hasXpBar()) {
            this.minecraft.profiler.push("expBar");
            this.minecraft.getTextureManager().bind(GuiElement.ICONS_LOCATION);
            int var38 = this.minecraft.player.getNextLevelExperience();
            if (var38 > 0) {
                short var47 = 182;
                int var53 = (int)(this.minecraft.player.xpProgress * (var47 + 1));
                int var59 = var7 - 32 + 3;
                this.drawTexture(var35, var59, 0, 64, var47, 5);
                if (var53 > 0) {
                    this.drawTexture(var35, var59, 0, 69, var53, 5);
                }
            }

            this.minecraft.profiler.pop();
            if (this.minecraft.player.xpLevel > 0) {
                this.minecraft.profiler.push("expLevel");
                boolean var48 = false;
                int var54 = var48 ? 16777215 : 8453920;
                String var60 = "" + this.minecraft.player.xpLevel;
                int var16 = (var6 - var8.getWidth(var60)) / 2;
                int var17 = var7 - 31 - 4;
                boolean var18 = false;
                var8.draw(var60, var16 + 1, var17, 0);
                var8.draw(var60, var16 - 1, var17, 0);
                var8.draw(var60, var16, var17 + 1, 0);
                var8.draw(var60, var16, var17 - 1, 0);
                var8.draw(var60, var16, var17, var54);
                this.minecraft.profiler.pop();
            }
        }

        if (this.minecraft.options.itemInHandTooltips) {
            this.minecraft.profiler.push("toolHighlight");
            if (this.mainHandMessageTimer > 0 && this.itemInMainHand != null) {
                String var39 = this.itemInMainHand.getHoverName();
                int var49 = (var6 - var8.getWidth(var39)) / 2;
                int var55 = var7 - 59;
                if (!this.minecraft.interactionManager.hasStatusBars()) {
                    var55 += 14;
                }

                int var61 = (int)(this.mainHandMessageTimer * 256.0F / 10.0F);
                if (var61 > 255) {
                    var61 = 255;
                }

                if (var61 > 0) {
                    GL11.glPushMatrix();
                    GL11.glEnable(3042);
                    GLX.blendFuncSeparate(770, 771, 1, 0);
                    var8.drawWithShadow(var39, var49, var55, 16777215 + (var61 << 24));
                    GL11.glDisable(3042);
                    GL11.glPopMatrix();
                }
            }

            this.minecraft.profiler.pop();
        }

        if (this.minecraft.isDemo()) {
            this.minecraft.profiler.push("demo");
            String var40 = "";
            if (this.minecraft.world.getTime() >= 120500L) {
                var40 = I18n.translate("demo.demoExpired");
            } else {
                var40 = I18n.translate("demo.remainingTime", StringUtils.getDurationString((int)(120500L - this.minecraft.world.getTime())));
            }

            int var50 = var8.getWidth(var40);
            var8.drawWithShadow(var40, var6 - var50 - 10, 5, 16777215);
            this.minecraft.profiler.pop();
        }

        if (this.minecraft.options.debugEnabled) {
            this.minecraft.profiler.push("debug");
            GL11.glPushMatrix();
            var8.drawWithShadow("Minecraft 14w04b (" + this.minecraft.fpsDebugInfo + ")", 2, 2, 16777215);
            var8.drawWithShadow(this.minecraft.getRenderChunkDebugInfo(), 2, 12, 16777215);
            var8.drawWithShadow(this.minecraft.getRenderEntityDebugInfo(), 2, 22, 16777215);
            var8.drawWithShadow(this.minecraft.getWorldDebugInfo(), 2, 32, 16777215);
            var8.drawWithShadow(this.minecraft.getChunkSourceDebugInfo(), 2, 42, 16777215);
            long var42 = Runtime.getRuntime().maxMemory();
            long var56 = Runtime.getRuntime().totalMemory();
            long var63 = Runtime.getRuntime().freeMemory();
            long var66 = var56 - var63;
            String var20 = "Used memory: " + var66 * 100L / var42 + "% (" + var66 / 1024L / 1024L + "MB) of " + var42 / 1024L / 1024L + "MB";
            int var21 = 14737632;
            this.drawString(var8, var20, var6 - var8.getWidth(var20) - 2, 2, 14737632);
            var20 = "Allocated memory: " + var56 * 100L / var42 + "% (" + var56 / 1024L / 1024L + "MB)";
            this.drawString(var8, var20, var6 - var8.getWidth(var20) - 2, 12, 14737632);
            BlockPos var22 = new BlockPos(this.minecraft.player);
            int var23 = var22.getX();
            int var24 = var22.getZ();
            Direction var25 = this.minecraft.player.getHorizontalFacing();
            this.drawString(
                var8,
                String.format(
                    "%sx: %.5f (%d) // c: %d (%d)",
                    var25.getAxis() == Direction__Axis.X ? Formatting.BOLD : "",
                    this.minecraft.player.x,
                    var23,
                    var23 >> 4,
                    var23 & 15
                ),
                2,
                64,
                14737632
            );
            this.drawString(
                var8, String.format("y: %.3f (feet pos, %.3f eyes pos)", this.minecraft.player.shape.minY, this.minecraft.player.y), 2, 72, 14737632
            );
            this.drawString(
                var8,
                String.format(
                    "%sz: %.5f (%d) // c: %d (%d)",
                    var25.getAxis() == Direction__Axis.Z ? Formatting.BOLD : "",
                    this.minecraft.player.z,
                    var24,
                    var24 >> 4,
                    var24 & 15
                ),
                2,
                80,
                14737632
            );
            this.drawString(var8, "f: " + var25 + " / " + MathHelper.wrapDegrees(this.minecraft.player.yaw), 2, 88, 14737632);
            if (this.minecraft.world != null && this.minecraft.world.isChunkLoaded(var22)) {
                WorldChunk var26 = this.minecraft.world.getChunk(var22);
                this.drawString(
                    var8,
                    "lc: "
                        + (var26.getHighestSectionOffset() + 15)
                        + " b: "
                        + var26.getBiome(var22, this.minecraft.world.getBiomeSource()).name
                        + " bl: "
                        + var26.getLight(LightType.BLOCK, var22)
                        + " sl: "
                        + var26.getLight(LightType.SKY, var22)
                        + " rl: "
                        + var26.getLight(var22, 0),
                    2,
                    96,
                    14737632
                );
            }

            this.drawString(
                var8,
                String.format(
                    "ws: %.3f, fs: %.3f, g: %b, fl: %d",
                    this.minecraft.player.abilities.getWalkSpeed(),
                    this.minecraft.player.abilities.getFlySpeed(),
                    this.minecraft.player.onGround,
                    this.minecraft.world.getHeight(var22).getY()
                ),
                2,
                104,
                14737632
            );
            if (this.minecraft.gameRenderer != null && this.minecraft.gameRenderer.hasShader()) {
                this.drawString(var8, String.format("shader: %s", this.minecraft.gameRenderer.getShader().getName()), 2, 112, 14737632);
            }

            GL11.glPopMatrix();
            this.minecraft.profiler.pop();
        }

        if (this.overlayMessageCooldown > 0) {
            this.minecraft.profiler.push("overlayMessage");
            float var43 = this.overlayMessageCooldown - var1;
            int var51 = (int)(var43 * 255.0F / 20.0F);
            if (var51 > 255) {
                var51 = 255;
            }

            if (var51 > 8) {
                GL11.glPushMatrix();
                GL11.glTranslatef(var6 / 2, var7 - 68, 0.0F);
                GL11.glEnable(3042);
                GLX.blendFuncSeparate(770, 771, 1, 0);
                int var57 = 16777215;
                if (this.overlayMessageTinted) {
                    var57 = Color.HSBtoRGB(var43 / 50.0F, 0.7F, 0.6F) & 16777215;
                }

                var8.draw(this.overlayMessage, -var8.getWidth(this.overlayMessage) / 2, -4, var57 + (var51 << 24 & 0xFF000000));
                GL11.glDisable(3042);
                GL11.glPopMatrix();
            }

            this.minecraft.profiler.pop();
        }

        ScoreboardObjective var44 = this.minecraft.world.getScoreboard().getDisplayObjective(1);
        if (var44 != null) {
            this.renderSidebarObjective(var44, var7, var6, var8);
        }

        GL11.glEnable(3042);
        GLX.blendFuncSeparate(770, 771, 1, 0);
        GL11.glDisable(3008);
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, var7 - 48, 0.0F);
        this.minecraft.profiler.push("chat");
        this.chat.render(this.ticks);
        this.minecraft.profiler.pop();
        GL11.glPopMatrix();
        var44 = this.minecraft.world.getScoreboard().getDisplayObjective(0);
        if (this.minecraft.options.playerListKey.isPressed()
            && (!this.minecraft.isIntegratedServerRunning() || this.minecraft.player.networkHandler.onlinePlayers.size() > 1 || var44 != null)) {
            this.minecraft.profiler.push("playerList");
            ClientPlayNetworkHandler var52 = this.minecraft.player.networkHandler;
            List var58 = var52.onlinePlayers;
            int var62 = var52.maxPlayerCount;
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
            fill(var19 - 1, var69 - 1, var19 + var67 * var65, var69 + 9 * var64, Integer.MIN_VALUE);

            for (int var70 = 0; var70 < var62; var70++) {
                int var71 = var19 + var70 % var65 * var67;
                int var72 = var69 + var70 / var65 * 9;
                fill(var71, var72, var71 + var67 - 1, var72 + 8, 553648127);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glEnable(3008);
                if (var70 < var58.size()) {
                    PlayerInfo var73 = (PlayerInfo)var58.get(var70);
                    Team var74 = this.minecraft.world.getScoreboard().getTeamOfMember(var73.name);
                    String var75 = Team.getMemberDisplayName(var74, var73.name);
                    var8.drawWithShadow(var75, var71, var72, 16777215);
                    if (var44 != null) {
                        int var27 = var71 + var8.getWidth(var75) + 5;
                        int var28 = var71 + var67 - 12 - 5;
                        if (var28 - var27 > 5) {
                            ScoreboardScore var29 = var44.getScoreboard().getScore(var73.name, var44);
                            String var30 = Formatting.YELLOW + "" + var29.get();
                            var8.drawWithShadow(var30, var28 - var8.getWidth(var30), var72, 16777215);
                        }
                    }

                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    this.minecraft.getTextureManager().bind(ICONS_LOCATION);
                    byte var76 = 0;
                    byte var77 = 0;
                    if (var73.ping < 0) {
                        var77 = 5;
                    } else if (var73.ping < 150) {
                        var77 = 0;
                    } else if (var73.ping < 300) {
                        var77 = 1;
                    } else if (var73.ping < 600) {
                        var77 = 2;
                    } else if (var73.ping < 1000) {
                        var77 = 3;
                    } else {
                        var77 = 4;
                    }

                    this.drawOffset += 100.0F;
                    this.drawTexture(var71 + var67 - 12, var72, 0 + var76 * 10, 176 + var77 * 8, 10, 8);
                    this.drawOffset -= 100.0F;
                }
            }
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(2896);
        GL11.glEnable(3008);
    }

    public void renderStreamOverlay(float var1, float var2) {
        this.streamOverlay.render((int)(var1 - 10.0F), 10);
    }

    private void renderSidebarObjective(ScoreboardObjective var1, int var2, int var3, TextRenderer var4) {
        Scoreboard var5 = var1.getScoreboard();
        Collection var6 = var5.getScores(var1);
        if (var6.size() <= 15) {
            int var7 = var4.getWidth(var1.getDisplayName());

            for (ScoreboardScore var9 : var6) {
                Team var10 = var5.getTeamOfMember(var9.getOwner());
                String var11 = Team.getMemberDisplayName(var10, var9.getOwner()) + ": " + Formatting.RED + var9.get();
                var7 = Math.max(var7, var4.getWidth(var11));
            }

            int var22 = var6.size() * var4.fontHeight;
            int var23 = var2 / 2 + var22 / 3;
            byte var24 = 3;
            int var25 = var3 - var7 - var24;
            int var12 = 0;

            for (ScoreboardScore var14 : var6) {
                var12++;
                Team var15 = var5.getTeamOfMember(var14.getOwner());
                String var16 = Team.getMemberDisplayName(var15, var14.getOwner());
                String var17 = Formatting.RED + "" + var14.get();
                int var18 = var25;
                int var19 = var23 - var12 * var4.fontHeight;
                int var20 = var3 - var24 + 2;
                fill(var18 - 2, var19, var20, var19 + var4.fontHeight, 1342177280);
                var4.draw(var16, var18, var19, 553648127);
                var4.draw(var17, var20 - var4.getWidth(var17), var19, 553648127);
                if (var12 == var6.size()) {
                    String var21 = var1.getDisplayName();
                    fill(var18 - 2, var19 - var4.fontHeight - 1, var20, var19 - 1, 1610612736);
                    fill(var18 - 2, var19 - 1, var20, var19, 1342177280);
                    var4.draw(var21, var18 + var7 / 2 - var4.getWidth(var21) / 2, var19 - var4.fontHeight, 553648127);
                }
            }
        }
    }

    private void renderStatusBars(int var1, int var2) {
        boolean var3 = this.minecraft.player.invulnerableTimer / 3 % 2 == 1;
        if (this.minecraft.player.invulnerableTimer < 10) {
            var3 = false;
        }

        int var4 = MathHelper.ceil(this.minecraft.player.getHealth());
        int var5 = MathHelper.ceil(this.minecraft.player.prevHealth);
        this.random.setSeed(this.ticks * 312871);
        boolean var6 = false;
        HungerManager var7 = this.minecraft.player.getHungerManager();
        int var8 = var7.getFoodLevel();
        int var9 = var7.getLastFoodLevel();
        EntityAttributeInstance var10 = this.minecraft.player.getAttribute(EntityAttributes.MAX_HEALTH);
        int var11 = var1 / 2 - 91;
        int var12 = var1 / 2 + 91;
        int var13 = var2 - 39;
        float var14 = (float)var10.get();
        float var15 = this.minecraft.player.getAbsorption();
        int var16 = MathHelper.ceil((var14 + var15) / 2.0F / 10.0F);
        int var17 = Math.max(10 - (var16 - 2), 3);
        int var18 = var13 - (var16 - 1) * var17 - 10;
        float var19 = var15;
        int var20 = this.minecraft.player.getArmorProtection();
        int var21 = -1;
        if (this.minecraft.player.hasStatusEffect(StatusEffect.REGENERATION)) {
            var21 = this.ticks % MathHelper.ceil(var14 + 5.0F);
        }

        this.minecraft.profiler.push("armor");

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

        this.minecraft.profiler.swap("health");

        for (int var34 = MathHelper.ceil((var14 + var15) / 2.0F) - 1; var34 >= 0; var34--) {
            byte var36 = 16;
            if (this.minecraft.player.hasStatusEffect(StatusEffect.POISON)) {
                var36 += 36;
            } else if (this.minecraft.player.hasStatusEffect(StatusEffect.WITHER)) {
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
            if (this.minecraft.world.getData().isHardcore()) {
                var28 = 5;
            }

            this.drawTexture(var26, var27, 16 + var24 * 9, 9 * var28, 9, 9);
            if (var3) {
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
                if (var34 * 2 + 1 < var4) {
                    this.drawTexture(var26, var27, var36 + 36, 9 * var28, 9, 9);
                }

                if (var34 * 2 + 1 == var4) {
                    this.drawTexture(var26, var27, var36 + 45, 9 * var28, 9, 9);
                }
            }
        }

        Entity var35 = this.minecraft.player.vehicle;
        if (var35 == null) {
            this.minecraft.profiler.swap("food");

            for (int var37 = 0; var37 < 10; var37++) {
                int var40 = var13;
                byte var43 = 16;
                byte var46 = 0;
                if (this.minecraft.player.hasStatusEffect(StatusEffect.HUNGER)) {
                    var43 += 36;
                    var46 = 13;
                }

                if (this.minecraft.player.getHungerManager().getSaturationLevel() <= 0.0F && this.ticks % (var8 * 3 + 1) == 0) {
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
            this.minecraft.profiler.swap("mountHealth");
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

        this.minecraft.profiler.swap("air");
        if (this.minecraft.player.isSubmergedIn(Material.WATER)) {
            int var39 = this.minecraft.player.getBreath();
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

        this.minecraft.profiler.pop();
    }

    private void renderBossBars() {
        if (BossBar.name != null && BossBar.timer > 0) {
            BossBar.timer--;
            TextRenderer var1 = this.minecraft.textRenderer;
            Window var2 = new Window(this.minecraft, this.minecraft.width, this.minecraft.height);
            int var3 = var2.getWidth();
            short var4 = 182;
            int var5 = var3 / 2 - var4 / 2;
            int var6 = (int)(BossBar.health * (var4 + 1));
            byte var7 = 12;
            this.drawTexture(var5, var7, 0, 74, var4, 5);
            this.drawTexture(var5, var7, 0, 74, var4, 5);
            if (var6 > 0) {
                this.drawTexture(var5, var7, 0, 79, var6, 5);
            }

            String var8 = BossBar.name;
            var1.drawWithShadow(var8, var3 / 2 - var1.getWidth(var8) / 2, var7 - 10, 16777215);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.minecraft.getTextureManager().bind(ICONS_LOCATION);
        }
    }

    private void renderPumpkinOverlay(int var1, int var2) {
        GL11.glDisable(2929);
        GL11.glDepthMask(false);
        GLX.blendFuncSeparate(770, 771, 1, 0);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3008);
        this.minecraft.getTextureManager().bind(PUMPKIN_BLUR_LOCATION);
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
        GLX.blendFuncSeparate(0, 769, 1, 0);
        GL11.glColor4f(this.vignetteBrightness, this.vignetteBrightness, this.vignetteBrightness, 1.0F);
        this.minecraft.getTextureManager().bind(VIGNETTE_LOCATION);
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
        GLX.blendFuncSeparate(770, 771, 1, 0);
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
        GLX.blendFuncSeparate(770, 771, 1, 0);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, var1);
        Sprite var4 = Blocks.NETHER_PORTAL.getSprite(Direction.UP);
        this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
        float var5 = var4.getUMin();
        float var6 = var4.getVMin();
        float var7 = var4.getUMax();
        float var8 = var4.getVMax();
        Tesselator var9 = Tesselator.INSTANCE;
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

            ITEM_RENDERER.renderGuiItemWithEnchantmentGlint(this.minecraft.textRenderer, this.minecraft.getTextureManager(), var5, var2, var3);
            if (var6 > 0.0F) {
                GL11.glPopMatrix();
            }

            ITEM_RENDERER.renderGuiItemDecoration(this.minecraft.textRenderer, this.minecraft.getTextureManager(), var5, var2, var3);
        }
    }

    public void tick() {
        if (this.overlayMessageCooldown > 0) {
            this.overlayMessageCooldown--;
        }

        this.ticks++;
        this.streamOverlay.m_61253298();
        if (this.minecraft.player != null) {
            ItemStack var1 = this.minecraft.player.inventory.getSelectedItem();
            if (var1 == null) {
                this.mainHandMessageTimer = 0;
            } else if (this.itemInMainHand != null
                && var1.getItem() == this.itemInMainHand.getItem()
                && ItemStack.matchesNbt(var1, this.itemInMainHand)
                && (var1.isDamageable() || var1.getMetadata() == this.itemInMainHand.getMetadata())) {
                if (this.mainHandMessageTimer > 0) {
                    this.mainHandMessageTimer--;
                }
            } else {
                this.mainHandMessageTimer = 40;
            }

            this.itemInMainHand = var1;
        }
    }

    public void setRecordPlayingOverlay(String var1) {
        this.setOverlayMessage(I18n.translate("record.nowPlaying", var1), true);
    }

    public void setOverlayMessage(String var1, boolean var2) {
        this.overlayMessage = var1;
        this.overlayMessageCooldown = 60;
        this.overlayMessageTinted = var2;
    }

    public void setOverlayMessage(Text var1, boolean var2) {
        this.setOverlayMessage(var1.getString(), var2);
    }

    public ChatGui getChat() {
        return this.chat;
    }

    public int getTicks() {
        return this.ticks;
    }
}

