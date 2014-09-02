package net.minecraft.client.gui.screen;

import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2055;
import net.minecraft.advancement.Achievement;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.StatsListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.stat.StatHandler;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;

@Environment(EnvType.CLIENT)
public class AchievementsScreen extends Screen implements StatsListener {
    private static final int MIN_PAN_X = AchievementsAndCriterions.minColumn * 24 - 112;
    private static final int MIN_PAN_Y = AchievementsAndCriterions.minRow * 24 - 112;
    private static final int MAX_PAN_X = AchievementsAndCriterions.maxColumn * 24 - 77;
    private static final int MAX_PAN_Y = AchievementsAndCriterions.maxRow * 24 - 77;
    private static final Identifier ACHIEVEMENT_BACKGROUND = new Identifier("textures/gui/achievement/achievement_background.png");
    protected Screen parent;
    protected int originX = 256;
    protected int originY = 202;
    protected int targetMouseX;
    protected int targetMouseY;
    protected float fov = 1.0F;
    protected double attemptedCenterX;
    protected double attemptedCenterY;
    protected double targetCenterX;
    protected double targetCenterY;
    protected double centeredX;
    protected double centeredY;
    private int isDragging;
    private StatHandler handler;
    private boolean downloadingStats = true;

    public AchievementsScreen(Screen var1, StatHandler var2) {
        this.parent = var1;
        this.handler = var2;
        short var3 = 141;
        short var4 = 141;
        this.attemptedCenterX = this.targetCenterX = this.centeredX = AchievementsAndCriterions.TAKING_INVENTORY.column * 24 - var3 / 2 - 12;
        this.attemptedCenterY = this.targetCenterY = this.centeredY = AchievementsAndCriterions.TAKING_INVENTORY.row * 24 - var4 / 2;
    }

    @Override
    public void init() {
        this.client.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(class_2055.REQUEST_STATS));
        this.buttons.clear();
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 + 24, this.height / 2 + 74, 80, 20, I18n.translate("gui.done")));
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (!this.downloadingStats) {
            if (var1.id == 1) {
                this.client.setScreen(this.parent);
            }
        }
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        if (var2 == this.client.options.inventoryKey.getCode()) {
            this.client.setScreen(null);
            this.client.closeScreen();
        } else {
            super.keyPressed(var1, var2);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        if (this.downloadingStats) {
            this.renderBackground();
            this.drawCenteredString(this.textRenderer, I18n.translate("multiplayer.downloadingStats"), this.width / 2, this.height / 2, 16777215);
            this.drawCenteredString(
                this.textRenderer,
                PROGRESS_BAR_STAGES[(int)(MinecraftClient.getTime() / 150L % PROGRESS_BAR_STAGES.length)],
                this.width / 2,
                this.height / 2 + this.textRenderer.fontHeight * 2,
                16777215
            );
        } else {
            if (Mouse.isButtonDown(0)) {
                int var4 = (this.width - this.originX) / 2;
                int var5 = (this.height - this.originY) / 2;
                int var6 = var4 + 8;
                int var7 = var5 + 17;
                if ((this.isDragging == 0 || this.isDragging == 1) && var1 >= var6 && var1 < var6 + 224 && var2 >= var7 && var2 < var7 + 155) {
                    if (this.isDragging == 0) {
                        this.isDragging = 1;
                    } else {
                        this.targetCenterX = this.targetCenterX - (var1 - this.targetMouseX) * this.fov;
                        this.targetCenterY = this.targetCenterY - (var2 - this.targetMouseY) * this.fov;
                        this.centeredX = this.attemptedCenterX = this.targetCenterX;
                        this.centeredY = this.attemptedCenterY = this.targetCenterY;
                    }

                    this.targetMouseX = var1;
                    this.targetMouseY = var2;
                }
            } else {
                this.isDragging = 0;
            }

            int var11 = Mouse.getDWheel();
            float var12 = this.fov;
            if (var11 < 0) {
                this.fov += 0.25F;
            } else if (var11 > 0) {
                this.fov -= 0.25F;
            }

            this.fov = MathHelper.clamp(this.fov, 1.0F, 2.0F);
            if (this.fov != var12) {
                float var13 = var12 - this.fov;
                float var14 = var12 * this.originX;
                float var8 = var12 * this.originY;
                float var9 = this.fov * this.originX;
                float var10 = this.fov * this.originY;
                this.targetCenterX -= (var9 - var14) * 0.5F;
                this.targetCenterY -= (var10 - var8) * 0.5F;
                this.centeredX = this.attemptedCenterX = this.targetCenterX;
                this.centeredY = this.attemptedCenterY = this.targetCenterY;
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

            this.renderBackground();
            this.renderIcons(var1, var2, var3);
            GlStateManager.disableLighting();
            GlStateManager.disableDepthTest();
            this.renderTitle();
            GlStateManager.enableLighting();
            GlStateManager.enableDepthTest();
        }
    }

    @Override
    public void onStatsReady() {
        if (this.downloadingStats) {
            this.downloadingStats = false;
        }
    }

    @Override
    public void tick() {
        if (!this.downloadingStats) {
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
    }

    protected void renderTitle() {
        int var1 = (this.width - this.originX) / 2;
        int var2 = (this.height - this.originY) / 2;
        this.textRenderer.draw(I18n.translate("gui.achievements"), var1 + 15, var2 + 5, 4210752);
    }

    protected void renderIcons(int var1, int var2, float var3) {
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
        GlStateManager.depthFunc(518);
        GlStateManager.pushMatrix();
        GlStateManager.translate(var8, var9, -200.0F);
        GlStateManager.scale(1.0F / this.fov, 1.0F / this.fov, 0.0F);
        GlStateManager.enableTexture();
        GlStateManager.disableLighting();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableColorMaterial();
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
        float var20 = 16.0F / this.fov;
        float var21 = 16.0F / this.fov;

        for (int var22 = 0; var22 * var20 - var13 < 155.0F; var22++) {
            float var23 = 0.6F - (var11 + var22) / 25.0F * 0.3F;
            GlStateManager.color(var23, var23, var23, 1.0F);

            for (int var24 = 0; var24 * var21 - var12 < 224.0F; var24++) {
                var19.setSeed(this.client.getSession().getUuid().hashCode() + var10 + var24 + (var11 + var22) * 16);
                int var25 = var19.nextInt(1 + var11 + var22) + (var11 + var22) / 2;
                Sprite var26 = this.getSprite(Blocks.SAND);
                if (var25 > 37 || var11 + var22 == 35) {
                    Block var27 = Blocks.BEDROCK;
                    var26 = this.getSprite(var27);
                } else if (var25 == 22) {
                    if (var19.nextInt(2) == 0) {
                        var26 = this.getSprite(Blocks.DIAMOND_ORE);
                    } else {
                        var26 = this.getSprite(Blocks.REDSTONE_ORE);
                    }
                } else if (var25 == 10) {
                    var26 = this.getSprite(Blocks.IRON_ORE);
                } else if (var25 == 8) {
                    var26 = this.getSprite(Blocks.COAL_ORE);
                } else if (var25 > 4) {
                    var26 = this.getSprite(Blocks.STONE);
                } else if (var25 > 0) {
                    var26 = this.getSprite(Blocks.DIRT);
                }

                this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
                this.drawSprite(var24 * 16 - var12, var22 * 16 - var13, var26, 16, 16);
            }
        }

        GlStateManager.enableDepthTest();
        GlStateManager.depthFunc(515);
        this.client.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);

        for (int var33 = 0; var33 < AchievementsAndCriterions.ACHIEVEMENTS.size(); var33++) {
            Achievement var35 = (Achievement)AchievementsAndCriterions.ACHIEVEMENTS.get(var33);
            if (var35.parent != null) {
                int var37 = var35.column * 24 - var4 + 11;
                int var39 = var35.row * 24 - var5 + 11;
                int var42 = var35.parent.column * 24 - var4 + 11;
                int var45 = var35.parent.row * 24 - var5 + 11;
                boolean var28 = this.handler.hasAchievement(var35);
                boolean var29 = this.handler.hasParentAchievement(var35);
                int var30 = this.handler.getAchievementDepth(var35);
                if (var30 <= 4) {
                    int var31 = -16777216;
                    if (var28) {
                        var31 = -6250336;
                    } else if (var29) {
                        var31 = -16711936;
                    }

                    this.drawHorizontalLine(var37, var42, var39, var31);
                    this.drawVerticalLine(var42, var39, var45, var31);
                    if (var37 > var42) {
                        this.drawTexture(var37 - 11 - 7, var39 - 5, 114, 234, 7, 11);
                    } else if (var37 < var42) {
                        this.drawTexture(var37 + 11, var39 - 5, 107, 234, 7, 11);
                    } else if (var39 > var45) {
                        this.drawTexture(var37 - 5, var39 - 11 - 7, 96, 234, 11, 7);
                    } else if (var39 < var45) {
                        this.drawTexture(var37 - 5, var39 + 11, 96, 241, 11, 7);
                    }
                }
            }
        }

        Achievement var34 = null;
        float var36 = (var1 - var8) * this.fov;
        float var38 = (var2 - var9) * this.fov;
        DiffuseLighting.enable();
        GlStateManager.disableLighting();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableColorMaterial();

        for (int var40 = 0; var40 < AchievementsAndCriterions.ACHIEVEMENTS.size(); var40++) {
            Achievement var43 = (Achievement)AchievementsAndCriterions.ACHIEVEMENTS.get(var40);
            int var46 = var43.column * 24 - var4;
            int var48 = var43.row * 24 - var5;
            if (var46 >= -24 && var48 >= -24 && var46 <= 224.0F * this.fov && var48 <= 155.0F * this.fov) {
                int var50 = this.handler.getAchievementDepth(var43);
                if (this.handler.hasAchievement(var43)) {
                    float var52 = 0.75F;
                    GlStateManager.color(var52, var52, var52, 1.0F);
                } else if (this.handler.hasParentAchievement(var43)) {
                    float var53 = 1.0F;
                    GlStateManager.color(var53, var53, var53, 1.0F);
                } else if (var50 < 3) {
                    float var54 = 0.3F;
                    GlStateManager.color(var54, var54, var54, 1.0F);
                } else if (var50 == 3) {
                    float var55 = 0.2F;
                    GlStateManager.color(var55, var55, var55, 1.0F);
                } else {
                    if (var50 != 4) {
                        continue;
                    }

                    float var56 = 0.1F;
                    GlStateManager.color(var56, var56, var56, 1.0F);
                }

                this.client.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
                if (var43.isChallenge()) {
                    this.drawTexture(var46 - 2, var48 - 2, 26, 202, 26, 26);
                } else {
                    this.drawTexture(var46 - 2, var48 - 2, 0, 202, 26, 26);
                }

                if (!this.handler.hasParentAchievement(var43)) {
                    float var57 = 0.1F;
                    GlStateManager.color(var57, var57, var57, 1.0F);
                    this.itemRenderer.setRenderingAchievement(false);
                }

                GlStateManager.enableLighting();
                GlStateManager.enableCull();
                this.itemRenderer.renderInGuiWithOverrides(var43.logo, var46 + 3, var48 + 3);
                GlStateManager.blendFunc(770, 771);
                GlStateManager.disableLighting();
                if (!this.handler.hasParentAchievement(var43)) {
                    this.itemRenderer.setRenderingAchievement(true);
                }

                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                if (var36 >= var46 && var36 <= var46 + 22 && var38 >= var48 && var38 <= var48 + 22) {
                    var34 = var43;
                }
            }
        }

        GlStateManager.disableDepthTest();
        GlStateManager.enableBlend();
        GlStateManager.popMatrix();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
        this.drawTexture(var6, var7, 0, 0, this.originX, this.originY);
        this.zOffset = 0.0F;
        GlStateManager.depthFunc(515);
        GlStateManager.disableDepthTest();
        GlStateManager.enableTexture();
        super.render(var1, var2, var3);
        if (var34 != null) {
            String var41 = var34.getText().asUnformattedString();
            String var44 = var34.getDescription();
            int var47 = var1 + 12;
            int var49 = var2 - 4;
            int var51 = this.handler.getAchievementDepth(var34);
            if (this.handler.hasParentAchievement(var34)) {
                int var58 = Math.max(this.textRenderer.getStringWidth(var41), 120);
                int var61 = this.textRenderer.getHeightSplit(var44, var58);
                if (this.handler.hasAchievement(var34)) {
                    var61 += 12;
                }

                this.fillGradient(var47 - 3, var49 - 3, var47 + var58 + 3, var49 + var61 + 3 + 12, -1073741824, -1073741824);
                this.textRenderer.drawTrimmed(var44, var47, var49 + 12, var58, -6250336);
                if (this.handler.hasAchievement(var34)) {
                    this.textRenderer.drawWithShadow(I18n.translate("achievement.taken"), var47, var49 + var61 + 4, -7302913);
                }
            } else if (var51 == 3) {
                var41 = I18n.translate("achievement.unknown");
                int var59 = Math.max(this.textRenderer.getStringWidth(var41), 120);
                String var62 = new TranslatableText("achievement.requires", var34.parent.getText()).asUnformattedString();
                int var32 = this.textRenderer.getHeightSplit(var62, var59);
                this.fillGradient(var47 - 3, var49 - 3, var47 + var59 + 3, var49 + var32 + 12 + 3, -1073741824, -1073741824);
                this.textRenderer.drawTrimmed(var62, var47, var49 + 12, var59, -9416624);
            } else if (var51 < 3) {
                int var60 = Math.max(this.textRenderer.getStringWidth(var41), 120);
                String var63 = new TranslatableText("achievement.requires", var34.parent.getText()).asUnformattedString();
                int var64 = this.textRenderer.getHeightSplit(var63, var60);
                this.fillGradient(var47 - 3, var49 - 3, var47 + var60 + 3, var49 + var64 + 12 + 3, -1073741824, -1073741824);
                this.textRenderer.drawTrimmed(var63, var47, var49 + 12, var60, -9416624);
            } else {
                var41 = null;
            }

            if (var41 != null) {
                this.textRenderer
                    .drawWithShadow(
                        var41,
                        var47,
                        var49,
                        this.handler.hasParentAchievement(var34) ? (var34.isChallenge() ? -128 : -1) : (var34.isChallenge() ? -8355776 : -8355712)
                    );
            }
        }

        GlStateManager.enableDepthTest();
        GlStateManager.enableLighting();
        DiffuseLighting.disable();
    }

    private Sprite getSprite(Block var1) {
        return MinecraftClient.getInstance().getBlockRenderManager().getModels().getParticleSprite(var1.getDefaultState());
    }

    @Override
    public boolean shouldPauseGame() {
        return !this.downloadingStats;
    }
}

