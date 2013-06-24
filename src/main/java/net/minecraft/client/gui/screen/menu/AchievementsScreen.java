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
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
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
    private static final Identifier BACKGROUND_LOCATION = new Identifier("textures/gui/achievement/achievement_background.png");
    protected int iconWidth = 256;
    protected int iconHeight = 202;
    protected int prevMouseX;
    protected int prevMouseY;
    protected double mouseX;
    protected double mouseY;
    protected double scaledMouseDx;
    protected double scaledMouseDy;
    protected double scrollX;
    protected double scrollY;
    private int scroll;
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

        int var6 = (this.width - this.iconWidth) / 2;
        int var7 = (this.height - this.iconHeight) / 2;
        int var8 = var6 + 16;
        int var9 = var7 + 17;
        this.drawOffset = 0.0F;
        GL11.glDepthFunc(518);
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, -200.0F);
        GL11.glEnable(3553);
        GL11.glDisable(2896);
        GL11.glEnable(32826);
        GL11.glEnable(2903);
        int var10 = var4 + 288 >> 4;
        int var11 = var5 + 288 >> 4;
        int var12 = (var4 + 288) % 16;
        int var13 = (var5 + 288) % 16;
        byte var14 = 4;
        byte var15 = 8;
        byte var16 = 10;
        byte var17 = 22;
        byte var18 = 37;
        Random var19 = new Random();

        for (int var20 = 0; var20 * 16 - var13 < 155; var20++) {
            float var21 = 0.6F - (var11 + var20) / 25.0F * 0.3F;
            GL11.glColor4f(var21, var21, var21, 1.0F);

            for (int var22 = 0; var22 * 16 - var12 < 224; var22++) {
                var19.setSeed(1234 + var10 + var22);
                var19.nextInt();
                int var23 = var19.nextInt(1 + var11 + var20) + (var11 + var20) / 2;
                Sprite var24 = Block.SAND.getSprite(0, 0);
                if (var23 > 37 || var11 + var20 == 35) {
                    var24 = Block.BEDROCK.getSprite(0, 0);
                } else if (var23 == 22) {
                    if (var19.nextInt(2) == 0) {
                        var24 = Block.DIAMOND_ORE.getSprite(0, 0);
                    } else {
                        var24 = Block.REDSTONE_ORE.getSprite(0, 0);
                    }
                } else if (var23 == 10) {
                    var24 = Block.IRON_ORE.getSprite(0, 0);
                } else if (var23 == 8) {
                    var24 = Block.COAL_ORE.getSprite(0, 0);
                } else if (var23 > 4) {
                    var24 = Block.STONE.getSprite(0, 0);
                } else if (var23 > 0) {
                    var24 = Block.DIRT.getSprite(0, 0);
                }

                this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
                this.drawSprite(var8 + var22 * 16 - var12, var9 + var20 * 16 - var13, var24, 16, 16);
            }
        }

        GL11.glEnable(2929);
        GL11.glDepthFunc(515);
        GL11.glDisable(3553);

        for (int var30 = 0; var30 < Achievements.ALL.size(); var30++) {
            AchievementStat var32 = (AchievementStat)Achievements.ALL.get(var30);
            if (var32.parent != null) {
                int var34 = var32.column * 24 - var4 + 11 + var8;
                int var37 = var32.row * 24 - var5 + 11 + var9;
                int var40 = var32.parent.column * 24 - var4 + 11 + var8;
                int var25 = var32.parent.row * 24 - var5 + 11 + var9;
                boolean var26 = this.stats.hasAchievement(var32);
                boolean var27 = this.stats.hasParentAchievement(var32);
                int var28 = Math.sin(Minecraft.getTime() % 600L / 600.0 * Math.PI * 2.0) > 0.6 ? 255 : 130;
                int var29 = -16777216;
                if (var26) {
                    var29 = -9408400;
                } else if (var27) {
                    var29 = 65280 + (var28 << 24);
                }

                this.drawHorizontalLine(var34, var40, var37, var29);
                this.drawVerticalLine(var40, var37, var25, var29);
            }
        }

        AchievementStat var31 = null;
        ItemRenderer var33 = new ItemRenderer();
        Lighting.turnOnGui();
        GL11.glDisable(2896);
        GL11.glEnable(32826);
        GL11.glEnable(2903);

        for (int var35 = 0; var35 < Achievements.ALL.size(); var35++) {
            AchievementStat var38 = (AchievementStat)Achievements.ALL.get(var35);
            int var41 = var38.column * 24 - var4;
            int var43 = var38.row * 24 - var5;
            if (var41 >= -24 && var43 >= -24 && var41 <= 224 && var43 <= 155) {
                if (this.stats.hasAchievement(var38)) {
                    float var45 = 1.0F;
                    GL11.glColor4f(var45, var45, var45, 1.0F);
                } else if (this.stats.hasParentAchievement(var38)) {
                    float var46 = Math.sin(Minecraft.getTime() % 600L / 600.0 * Math.PI * 2.0) < 0.6 ? 0.6F : 0.8F;
                    GL11.glColor4f(var46, var46, var46, 1.0F);
                } else {
                    float var47 = 0.3F;
                    GL11.glColor4f(var47, var47, var47, 1.0F);
                }

                this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
                int var48 = var8 + var41;
                int var51 = var9 + var43;
                if (var38.isChallenge()) {
                    this.drawTexture(var48 - 2, var51 - 2, 26, 202, 26, 26);
                } else {
                    this.drawTexture(var48 - 2, var51 - 2, 0, 202, 26, 26);
                }

                if (!this.stats.hasParentAchievement(var38)) {
                    float var54 = 0.1F;
                    GL11.glColor4f(var54, var54, var54, 1.0F);
                    var33.useCustomDisplayColor = false;
                }

                GL11.glEnable(2896);
                GL11.glEnable(2884);
                var33.renderGuiItemWithEnchantmentGlint(this.minecraft.textRenderer, this.minecraft.getTextureManager(), var38.icon, var48 + 3, var51 + 3);
                GL11.glDisable(2896);
                if (!this.stats.hasParentAchievement(var38)) {
                    var33.useCustomDisplayColor = true;
                }

                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                if (var1 >= var8
                    && var2 >= var9
                    && var1 < var8 + 224
                    && var2 < var9 + 155
                    && var1 >= var48
                    && var1 <= var48 + 22
                    && var2 >= var51
                    && var2 <= var51 + 22) {
                    var31 = var38;
                }
            }
        }

        GL11.glDisable(2929);
        GL11.glEnable(3042);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
        this.drawTexture(var6, var7, 0, 0, this.iconWidth, this.iconHeight);
        GL11.glPopMatrix();
        this.drawOffset = 0.0F;
        GL11.glDepthFunc(515);
        GL11.glDisable(2929);
        GL11.glEnable(3553);
        super.render(var1, var2, var3);
        if (var31 != null) {
            String var36 = I18n.translate(var31.getKey());
            String var39 = var31.getDescription();
            int var42 = var1 + 12;
            int var44 = var2 - 4;
            if (this.stats.hasParentAchievement(var31)) {
                int var49 = Math.max(this.textRenderer.getWidth(var36), 120);
                int var52 = this.textRenderer.splitAndGetHeight(var39, var49);
                if (this.stats.hasAchievement(var31)) {
                    var52 += 12;
                }

                this.fillGradient(var42 - 3, var44 - 3, var42 + var49 + 3, var44 + var52 + 3 + 12, -1073741824, -1073741824);
                this.textRenderer.splitAndDraw(var39, var42, var44 + 12, var49, -6250336);
                if (this.stats.hasAchievement(var31)) {
                    this.textRenderer.drawWithShadow(I18n.translate("achievement.taken"), var42, var44 + var52 + 4, -7302913);
                }
            } else {
                int var50 = Math.max(this.textRenderer.getWidth(var36), 120);
                String var53 = I18n.translate("achievement.requires", I18n.translate(var31.parent.getKey()));
                int var55 = this.textRenderer.splitAndGetHeight(var53, var50);
                this.fillGradient(var42 - 3, var44 - 3, var42 + var50 + 3, var44 + var55 + 12 + 3, -1073741824, -1073741824);
                this.textRenderer.splitAndDraw(var53, var42, var44 + 12, var50, -9416624);
            }

            this.textRenderer
                .drawWithShadow(
                    var36,
                    var42,
                    var44,
                    this.stats.hasParentAchievement(var31) ? (var31.isChallenge() ? -128 : -1) : (var31.isChallenge() ? -8355776 : -8355712)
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

