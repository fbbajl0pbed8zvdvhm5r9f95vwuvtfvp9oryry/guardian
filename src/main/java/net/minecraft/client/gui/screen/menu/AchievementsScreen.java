package net.minecraft.client.gui.screen.menu;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.locale.I18n;
import net.minecraft.stat.PlayerStats;
import net.minecraft.stat.achievement.AchievementStat;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class AchievementsScreen extends Screen {
    private static final int MIN_COLUMN = Achievements.minColumn * 24 - 112;
    private static final int MIN_ROW = Achievements.minRow * 24 - 112;
    private static final int MAX_COLUMN = Achievements.maxColumn * 24 - 77;
    private static final int MAX_ROW = Achievements.maxRow * 24 - 77;
    protected int iconWidth = 256;
    protected int iconHeight = 202;
    protected int prevMouseX = 0;
    protected int prevMouseY = 0;
    protected double mouseX;
    protected double mouseY;
    protected double scaledMouseDx;
    protected double scaledMouseDy;
    protected double scrollX;
    protected double scrollY;
    private int scroll = 0;
    private PlayerStats stats;

    public AchievementsScreen(PlayerStats var1) {
        this.stats = var1;
        short var2 = 141;
        short var3 = 141;
        this.mouseX = this.scaledMouseDx = this.scrollX = Achievements.OPEN_INVENTORY.column * 24 - var2 / 2 - 12;
        this.mouseY = this.scaledMouseDy = this.scrollY = Achievements.OPEN_INVENTORY.row * 24 - var3 / 2;
    }

    @Override
    public void init() {
        this.buttons.clear();
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 + 24, this.height / 2 + 74, 80, 20, I18n.translate("gui.done")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 1) {
            this.minecraft.openScreen(null);
            this.minecraft.lockMouse();
        }

        super.buttonClicked(var1);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == this.minecraft.options.inventoryKey.keyCode) {
            this.minecraft.openScreen(null);
            this.minecraft.lockMouse();
        } else {
            super.keyPressed(var1, var2);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        if (Mouse.isButtonDown(0)) {
            int var4 = (this.width - this.iconWidth) / 2;
            int var5 = (this.height - this.iconHeight) / 2;
            int var6 = var4 + 8;
            int var7 = var5 + 17;
            if ((this.scroll == 0 || this.scroll == 1) && var1 >= var6 && var1 < var6 + 224 && var2 >= var7 && var2 < var7 + 155) {
                if (this.scroll == 0) {
                    this.scroll = 1;
                } else {
                    this.scaledMouseDx = this.scaledMouseDx - (var1 - this.prevMouseX);
                    this.scaledMouseDy = this.scaledMouseDy - (var2 - this.prevMouseY);
                    this.scrollX = this.mouseX = this.scaledMouseDx;
                    this.scrollY = this.mouseY = this.scaledMouseDy;
                }

                this.prevMouseX = var1;
                this.prevMouseY = var2;
            }

            if (this.scrollX < MIN_COLUMN) {
                this.scrollX = MIN_COLUMN;
            }

            if (this.scrollY < MIN_ROW) {
                this.scrollY = MIN_ROW;
            }

            if (this.scrollX >= MAX_COLUMN) {
                this.scrollX = MAX_COLUMN - 1;
            }

            if (this.scrollY >= MAX_ROW) {
                this.scrollY = MAX_ROW - 1;
            }
        } else {
            this.scroll = 0;
        }

        this.renderBackground();
        this.renderIcons(var1, var2, var3);
        GL11.glDisable(2896);
        GL11.glDisable(2929);
        this.setTitle();
        GL11.glEnable(2896);
        GL11.glEnable(2929);
    }

    @Override
    public void tick() {
        this.mouseX = this.scaledMouseDx;
        this.mouseY = this.scaledMouseDy;
        double var1 = this.scrollX - this.scaledMouseDx;
        double var3 = this.scrollY - this.scaledMouseDy;
        if (var1 * var1 + var3 * var3 < 4.0) {
            this.scaledMouseDx += var1;
            this.scaledMouseDy += var3;
        } else {
            this.scaledMouseDx += var1 * 0.85;
            this.scaledMouseDy += var3 * 0.85;
        }
    }

    protected void setTitle() {
        int var1 = (this.width - this.iconWidth) / 2;
        int var2 = (this.height - this.iconHeight) / 2;
        this.textRenderer.draw("Achievements", var1 + 15, var2 + 5, 4210752);
    }

    protected void renderIcons(int var1, int var2, float var3) {
        int var4 = MathHelper.floor(this.mouseX + (this.scaledMouseDx - this.mouseX) * var3);
        int var5 = MathHelper.floor(this.mouseY + (this.scaledMouseDy - this.mouseY) * var3);
        if (var4 < MIN_COLUMN) {
            var4 = MIN_COLUMN;
        }

        if (var5 < MIN_ROW) {
            var5 = MIN_ROW;
        }

        if (var4 >= MAX_COLUMN) {
            var4 = MAX_COLUMN - 1;
        }

        if (var5 >= MAX_ROW) {
            var5 = MAX_ROW - 1;
        }

        int var6 = this.minecraft.textureManager.load("/terrain.png");
        int var7 = this.minecraft.textureManager.load("/achievement/bg.png");
        int var8 = (this.width - this.iconWidth) / 2;
        int var9 = (this.height - this.iconHeight) / 2;
        int var10 = var8 + 16;
        int var11 = var9 + 17;
        this.drawOffset = 0.0F;
        GL11.glDepthFunc(518);
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, -200.0F);
        GL11.glEnable(3553);
        GL11.glDisable(2896);
        GL11.glEnable(32826);
        GL11.glEnable(2903);
        this.minecraft.textureManager.bind(var6);
        int var12 = var4 + 288 >> 4;
        int var13 = var5 + 288 >> 4;
        int var14 = (var4 + 288) % 16;
        int var15 = (var5 + 288) % 16;
        Random var21 = new Random();

        for (int var22 = 0; var22 * 16 - var15 < 155; var22++) {
            float var23 = 0.6F - (var13 + var22) / 25.0F * 0.3F;
            GL11.glColor4f(var23, var23, var23, 1.0F);

            for (int var24 = 0; var24 * 16 - var14 < 224; var24++) {
                var21.setSeed(1234 + var12 + var24);
                var21.nextInt();
                int var25 = var21.nextInt(1 + var13 + var22) + (var13 + var22) / 2;
                Sprite var26 = Block.SAND.getSprite(0, 0);
                if (var25 > 37 || var13 + var22 == 35) {
                    var26 = Block.BEDROCK.getSprite(0, 0);
                } else if (var25 == 22) {
                    if (var21.nextInt(2) == 0) {
                        var26 = Block.DIAMOND_ORE.getSprite(0, 0);
                    } else {
                        var26 = Block.REDSTONE_ORE.getSprite(0, 0);
                    }
                } else if (var25 == 10) {
                    var26 = Block.IRON_ORE.getSprite(0, 0);
                } else if (var25 == 8) {
                    var26 = Block.COAL_ORE.getSprite(0, 0);
                } else if (var25 > 4) {
                    var26 = Block.STONE.getSprite(0, 0);
                } else if (var25 > 0) {
                    var26 = Block.DIRT.getSprite(0, 0);
                }

                this.drawSprite(var10 + var24 * 16 - var14, var11 + var22 * 16 - var15, var26, 16, 16);
            }
        }

        GL11.glEnable(2929);
        GL11.glDepthFunc(515);
        GL11.glDisable(3553);

        for (int var32 = 0; var32 < Achievements.ALL.size(); var32++) {
            AchievementStat var34 = (AchievementStat)Achievements.ALL.get(var32);
            if (var34.parent != null) {
                int var36 = var34.column * 24 - var4 + 11 + var10;
                int var39 = var34.row * 24 - var5 + 11 + var11;
                int var42 = var34.parent.column * 24 - var4 + 11 + var10;
                int var27 = var34.parent.row * 24 - var5 + 11 + var11;
                boolean var28 = this.stats.hasAchievement(var34);
                boolean var29 = this.stats.hasParentAchievement(var34);
                int var30 = Math.sin(Minecraft.getTime() % 600L / 600.0 * Math.PI * 2.0) > 0.6 ? 255 : 130;
                int var31 = -16777216;
                if (var28) {
                    var31 = -9408400;
                } else if (var29) {
                    var31 = 65280 + (var30 << 24);
                }

                this.drawHorizontalLine(var36, var42, var39, var31);
                this.drawVerticalLine(var42, var39, var27, var31);
            }
        }

        AchievementStat var33 = null;
        ItemRenderer var35 = new ItemRenderer();
        Lighting.turnOnGui();
        GL11.glDisable(2896);
        GL11.glEnable(32826);
        GL11.glEnable(2903);

        for (int var37 = 0; var37 < Achievements.ALL.size(); var37++) {
            AchievementStat var40 = (AchievementStat)Achievements.ALL.get(var37);
            int var43 = var40.column * 24 - var4;
            int var45 = var40.row * 24 - var5;
            if (var43 >= -24 && var45 >= -24 && var43 <= 224 && var45 <= 155) {
                if (this.stats.hasAchievement(var40)) {
                    float var47 = 1.0F;
                    GL11.glColor4f(var47, var47, var47, 1.0F);
                } else if (this.stats.hasParentAchievement(var40)) {
                    float var48 = Math.sin(Minecraft.getTime() % 600L / 600.0 * Math.PI * 2.0) < 0.6 ? 0.6F : 0.8F;
                    GL11.glColor4f(var48, var48, var48, 1.0F);
                } else {
                    float var49 = 0.3F;
                    GL11.glColor4f(var49, var49, var49, 1.0F);
                }

                this.minecraft.textureManager.bind(var7);
                int var50 = var10 + var43;
                int var53 = var11 + var45;
                if (var40.isChallenge()) {
                    this.drawTexture(var50 - 2, var53 - 2, 26, 202, 26, 26);
                } else {
                    this.drawTexture(var50 - 2, var53 - 2, 0, 202, 26, 26);
                }

                if (!this.stats.hasParentAchievement(var40)) {
                    float var56 = 0.1F;
                    GL11.glColor4f(var56, var56, var56, 1.0F);
                    var35.useCustomDisplayColor = false;
                }

                GL11.glEnable(2896);
                GL11.glEnable(2884);
                var35.renderGuiItemWithEnchantmentGlint(this.minecraft.textRenderer, this.minecraft.textureManager, var40.icon, var50 + 3, var53 + 3);
                GL11.glDisable(2896);
                if (!this.stats.hasParentAchievement(var40)) {
                    var35.useCustomDisplayColor = true;
                }

                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                if (var1 >= var10
                    && var2 >= var11
                    && var1 < var10 + 224
                    && var2 < var11 + 155
                    && var1 >= var50
                    && var1 <= var50 + 22
                    && var2 >= var53
                    && var2 <= var53 + 22) {
                    var33 = var40;
                }
            }
        }

        GL11.glDisable(2929);
        GL11.glEnable(3042);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.textureManager.bind(var7);
        this.drawTexture(var8, var9, 0, 0, this.iconWidth, this.iconHeight);
        GL11.glPopMatrix();
        this.drawOffset = 0.0F;
        GL11.glDepthFunc(515);
        GL11.glDisable(2929);
        GL11.glEnable(3553);
        super.render(var1, var2, var3);
        if (var33 != null) {
            String var38 = I18n.translate(var33.getKey());
            String var41 = var33.getDescription();
            int var44 = var1 + 12;
            int var46 = var2 - 4;
            if (this.stats.hasParentAchievement(var33)) {
                int var51 = Math.max(this.textRenderer.getWidth(var38), 120);
                int var54 = this.textRenderer.splitAndGetHeight(var41, var51);
                if (this.stats.hasAchievement(var33)) {
                    var54 += 12;
                }

                this.fillGradient(var44 - 3, var46 - 3, var44 + var51 + 3, var46 + var54 + 3 + 12, -1073741824, -1073741824);
                this.textRenderer.splitAndDraw(var41, var44, var46 + 12, var51, -6250336);
                if (this.stats.hasAchievement(var33)) {
                    this.textRenderer.drawWithShadow(I18n.translate("achievement.taken"), var44, var46 + var54 + 4, -7302913);
                }
            } else {
                int var52 = Math.max(this.textRenderer.getWidth(var38), 120);
                String var55 = I18n.translate("achievement.requires", I18n.translate(var33.parent.getKey()));
                int var57 = this.textRenderer.splitAndGetHeight(var55, var52);
                this.fillGradient(var44 - 3, var46 - 3, var44 + var52 + 3, var46 + var57 + 12 + 3, -1073741824, -1073741824);
                this.textRenderer.splitAndDraw(var55, var44, var46 + 12, var52, -9416624);
            }

            this.textRenderer
                .drawWithShadow(
                    var38,
                    var44,
                    var46,
                    this.stats.hasParentAchievement(var33) ? (var33.isChallenge() ? -128 : -1) : (var33.isChallenge() ? -8355776 : -8355712)
                );
        }

        GL11.glEnable(2929);
        GL11.glEnable(2896);
        Lighting.turnOff();
    }

    @Override
    public boolean shouldPauseGame() {
        return true;
    }
}

