package net.minecraft.client.gui.screen;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Achievement;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Texture;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.stat.StatHandler;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class AchievementsScreen extends Screen {
    private static final int MIN_PAN_X = AchievementsAndCriterions.minColumn * 24 - 112;
    private static final int MIN_PAN_Y = AchievementsAndCriterions.minRow * 24 - 112;
    private static final int MAX_PAN_X = AchievementsAndCriterions.maxColumn * 24 - 77;
    private static final int MAX_PAN_Y = AchievementsAndCriterions.maxRow * 24 - 77;
    private static final Identifier ACHIEVEMENT_BACKGROUND = new Identifier("textures/gui/achievement/achievement_background.png");
    protected int originX = 256;
    protected int originY = 202;
    protected int targetMouseX;
    protected int targetMouseY;
    protected double attemptedCenterX;
    protected double attemptedCenterY;
    protected double targetCenterX;
    protected double targetCenterY;
    protected double centeredX;
    protected double centeredY;
    private int isDragging;
    private StatHandler handler;

    public AchievementsScreen(StatHandler var1) {
        this.handler = var1;
        short var2 = 141;
        short var3 = 141;
        this.attemptedCenterX = this.targetCenterX = this.centeredX = AchievementsAndCriterions.TAKING_INVENTORY.column * 24 - var2 / 2 - 12;
        this.attemptedCenterY = this.targetCenterY = this.centeredY = AchievementsAndCriterions.TAKING_INVENTORY.row * 24 - var3 / 2;
    }

    @Override
    public void init() {
        this.buttons.clear();
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 + 24, this.height / 2 + 74, 80, 20, I18n.method_5933("gui.done")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 1) {
            this.client.setScreen(null);
            this.client.closeScreen();
        }

        super.buttonClicked(var1);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == this.client.options.inventoryKey.code) {
            this.client.setScreen(null);
            this.client.closeScreen();
        } else {
            super.keyPressed(var1, var2);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        if (Mouse.isButtonDown(0)) {
            int var4 = (this.width - this.originX) / 2;
            int var5 = (this.height - this.originY) / 2;
            int var6 = var4 + 8;
            int var7 = var5 + 17;
            if ((this.isDragging == 0 || this.isDragging == 1) && var1 >= var6 && var1 < var6 + 224 && var2 >= var7 && var2 < var7 + 155) {
                if (this.isDragging == 0) {
                    this.isDragging = 1;
                } else {
                    this.targetCenterX = this.targetCenterX - (var1 - this.targetMouseX);
                    this.targetCenterY = this.targetCenterY - (var2 - this.targetMouseY);
                    this.centeredX = this.attemptedCenterX = this.targetCenterX;
                    this.centeredY = this.attemptedCenterY = this.targetCenterY;
                }

                this.targetMouseX = var1;
                this.targetMouseY = var2;
            }

            if (this.centeredX < MIN_PAN_X) {
                this.centeredX = MIN_PAN_X;
            }

            if (this.centeredY < MIN_PAN_Y) {
                this.centeredY = MIN_PAN_Y;
            }

            if (this.centeredX >= MAX_PAN_X) {
                this.centeredX = MAX_PAN_X - 1;
            }

            if (this.centeredY >= MAX_PAN_Y) {
                this.centeredY = MAX_PAN_Y - 1;
            }
        } else {
            this.isDragging = 0;
        }

        this.renderBackground();
        this.method_1095(var1, var2, var3);
        GL11.glDisable(2896);
        GL11.glDisable(2929);
        this.method_1096();
        GL11.glEnable(2896);
        GL11.glEnable(2929);
    }

    @Override
    public void tick() {
        this.attemptedCenterX = this.targetCenterX;
        this.attemptedCenterY = this.targetCenterY;
        double var1 = this.centeredX - this.targetCenterX;
        double var3 = this.centeredY - this.targetCenterY;
        if (var1 * var1 + var3 * var3 < 4.0) {
            this.targetCenterX += var1;
            this.targetCenterY += var3;
        } else {
            this.targetCenterX += var1 * 0.85;
            this.targetCenterY += var3 * 0.85;
        }
    }

    protected void method_1096() {
        int var1 = (this.width - this.originX) / 2;
        int var2 = (this.height - this.originY) / 2;
        this.textRenderer.draw("Achievements", var1 + 15, var2 + 5, 4210752);
    }

    protected void method_1095(int var1, int var2, float var3) {
        int var4 = MathHelper.floor(this.attemptedCenterX + (this.targetCenterX - this.attemptedCenterX) * var3);
        int var5 = MathHelper.floor(this.attemptedCenterY + (this.targetCenterY - this.attemptedCenterY) * var3);
        if (var4 < MIN_PAN_X) {
            var4 = MIN_PAN_X;
        }

        if (var5 < MIN_PAN_Y) {
            var5 = MIN_PAN_Y;
        }

        if (var4 >= MAX_PAN_X) {
            var4 = MAX_PAN_X - 1;
        }

        if (var5 >= MAX_PAN_Y) {
            var5 = MAX_PAN_Y - 1;
        }

        int var6 = (this.width - this.originX) / 2;
        int var7 = (this.height - this.originY) / 2;
        int var8 = var6 + 16;
        int var9 = var7 + 17;
        this.zOffset = 0.0F;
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
                Texture var24 = Block.SAND_BLOCK.getTexture(0, 0);
                if (var23 > 37 || var11 + var20 == 35) {
                    var24 = Block.BEDROCK.getTexture(0, 0);
                } else if (var23 == 22) {
                    if (var19.nextInt(2) == 0) {
                        var24 = Block.DIAMOND_ORE.getTexture(0, 0);
                    } else {
                        var24 = Block.REDSTONE_ORE.getTexture(0, 0);
                    }
                } else if (var23 == 10) {
                    var24 = Block.IRON_ORE.getTexture(0, 0);
                } else if (var23 == 8) {
                    var24 = Block.COAL_ORE.getTexture(0, 0);
                } else if (var23 > 4) {
                    var24 = Block.STONE_BLOCK.getTexture(0, 0);
                } else if (var23 > 0) {
                    var24 = Block.DIRT.getTexture(0, 0);
                }

                this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
                this.method_4944(var8 + var22 * 16 - var12, var9 + var20 * 16 - var13, var24, 16, 16);
            }
        }

        GL11.glEnable(2929);
        GL11.glDepthFunc(515);
        GL11.glDisable(3553);

        for (int var30 = 0; var30 < AchievementsAndCriterions.ACHIEVEMENTS.size(); var30++) {
            Achievement var32 = (Achievement)AchievementsAndCriterions.ACHIEVEMENTS.get(var30);
            if (var32.parent != null) {
                int var34 = var32.column * 24 - var4 + 11 + var8;
                int var37 = var32.row * 24 - var5 + 11 + var9;
                int var40 = var32.parent.column * 24 - var4 + 11 + var8;
                int var25 = var32.parent.row * 24 - var5 + 11 + var9;
                boolean var26 = this.handler.method_1728(var32);
                boolean var27 = this.handler.hasParentAchievement(var32);
                int var28 = Math.sin(MinecraftClient.getTime() % 600L / 600.0 * Math.PI * 2.0) > 0.6 ? 255 : 130;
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

        Achievement var31 = null;
        ItemRenderer var33 = new ItemRenderer();
        DiffuseLighting.enable();
        GL11.glDisable(2896);
        GL11.glEnable(32826);
        GL11.glEnable(2903);

        for (int var35 = 0; var35 < AchievementsAndCriterions.ACHIEVEMENTS.size(); var35++) {
            Achievement var38 = (Achievement)AchievementsAndCriterions.ACHIEVEMENTS.get(var35);
            int var41 = var38.column * 24 - var4;
            int var43 = var38.row * 24 - var5;
            if (var41 >= -24 && var43 >= -24 && var41 <= 224 && var43 <= 155) {
                if (this.handler.method_1728(var38)) {
                    float var45 = 1.0F;
                    GL11.glColor4f(var45, var45, var45, 1.0F);
                } else if (this.handler.hasParentAchievement(var38)) {
                    float var46 = Math.sin(MinecraftClient.getTime() % 600L / 600.0 * Math.PI * 2.0) < 0.6 ? 0.6F : 0.8F;
                    GL11.glColor4f(var46, var46, var46, 1.0F);
                } else {
                    float var47 = 0.3F;
                    GL11.glColor4f(var47, var47, var47, 1.0F);
                }

                this.client.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
                int var48 = var8 + var41;
                int var51 = var9 + var43;
                if (var38.isChallenge()) {
                    this.drawTexture(var48 - 2, var51 - 2, 26, 202, 26, 26);
                } else {
                    this.drawTexture(var48 - 2, var51 - 2, 0, 202, 26, 26);
                }

                if (!this.handler.hasParentAchievement(var38)) {
                    float var54 = 0.1F;
                    GL11.glColor4f(var54, var54, var54, 1.0F);
                    var33.field_2123 = false;
                }

                GL11.glEnable(2896);
                GL11.glEnable(2884);
                var33.method_5764(this.client.textRenderer, this.client.getTextureManager(), var38.logo, var48 + 3, var51 + 3);
                GL11.glDisable(2896);
                if (!this.handler.hasParentAchievement(var38)) {
                    var33.field_2123 = true;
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
        this.client.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
        this.drawTexture(var6, var7, 0, 0, this.originX, this.originY);
        GL11.glPopMatrix();
        this.zOffset = 0.0F;
        GL11.glDepthFunc(515);
        GL11.glDisable(2929);
        GL11.glEnable(3553);
        super.render(var1, var2, var3);
        if (var31 != null) {
            String var36 = I18n.method_5933(var31.getStringId());
            String var39 = var31.getDescription();
            int var42 = var1 + 12;
            int var44 = var2 - 4;
            if (this.handler.hasParentAchievement(var31)) {
                int var49 = Math.max(this.textRenderer.getStringWidth(var36), 120);
                int var52 = this.textRenderer.getHeightSplit(var39, var49);
                if (this.handler.method_1728(var31)) {
                    var52 += 12;
                }

                this.fillGradient(var42 - 3, var44 - 3, var42 + var49 + 3, var44 + var52 + 3 + 12, -1073741824, -1073741824);
                this.textRenderer.drawTrimmed(var39, var42, var44 + 12, var49, -6250336);
                if (this.handler.method_1728(var31)) {
                    this.textRenderer.method_956(I18n.method_5933("achievement.taken"), var42, var44 + var52 + 4, -7302913);
                }
            } else {
                int var50 = Math.max(this.textRenderer.getStringWidth(var36), 120);
                String var53 = I18n.translate("achievement.requires", I18n.method_5933(var31.parent.getStringId()));
                int var55 = this.textRenderer.getHeightSplit(var53, var50);
                this.fillGradient(var42 - 3, var44 - 3, var42 + var50 + 3, var44 + var55 + 12 + 3, -1073741824, -1073741824);
                this.textRenderer.drawTrimmed(var53, var42, var44 + 12, var50, -9416624);
            }

            this.textRenderer
                .method_956(
                    var36,
                    var42,
                    var44,
                    this.handler.hasParentAchievement(var31) ? (var31.isChallenge() ? -128 : -1) : (var31.isChallenge() ? -8355776 : -8355712)
                );
        }

        GL11.glEnable(2929);
        GL11.glEnable(2896);
        DiffuseLighting.disable();
    }

    @Override
    public boolean shouldPauseGame() {
        return true;
    }
}

