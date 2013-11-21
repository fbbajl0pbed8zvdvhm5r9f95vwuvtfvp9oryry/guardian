package net.minecraft.client.gui.screen;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2055;
import net.minecraft.advancement.Achievement;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Texture;
import net.minecraft.client.gui.StatsListener;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.stat.StatHandler;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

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
    public void method_21947() {
        this.field_22534.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(class_2055.REQUEST_STATS));
        this.field_22537.clear();
        this.field_22537.add(new OptionButtonWidget(1, this.field_22535 / 2 + 24, this.field_22536 / 2 + 74, 80, 20, I18n.translate("gui.done")));
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (!this.downloadingStats) {
            if (var1.id == 1) {
                this.field_22534.setScreen(this.parent);
            }
        }
    }

    @Override
    protected void method_21924(char var1, int var2) {
        if (var2 == this.field_22534.options.inventoryKey.getCode()) {
            this.field_22534.setScreen(null);
            this.field_22534.closeScreen();
        } else {
            super.method_21924(var1, var2);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        if (this.downloadingStats) {
            this.method_21946();
            this.method_21881(this.field_22540, I18n.translate("multiplayer.downloadingStats"), this.field_22535 / 2, this.field_22536 / 2, 16777215);
            this.method_21881(
                this.field_22540,
                PROGRESS_BAR_STAGES[(int)(MinecraftClient.getTime() / 150L % PROGRESS_BAR_STAGES.length)],
                this.field_22535 / 2,
                this.field_22536 / 2 + this.field_22540.fontHeight * 2,
                16777215
            );
        } else {
            if (Mouse.isButtonDown(0)) {
                int var4 = (this.field_22535 - this.originX) / 2;
                int var5 = (this.field_22536 - this.originY) / 2;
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

            this.method_21946();
            this.renderIcons(var1, var2, var3);
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            this.renderTitle();
            GL11.glEnable(2896);
            GL11.glEnable(2929);
        }
    }

    @Override
    public void onStatsReady() {
        if (this.downloadingStats) {
            this.downloadingStats = false;
        }
    }

    @Override
    public void method_21936() {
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
        int var1 = (this.field_22535 - this.originX) / 2;
        int var2 = (this.field_22536 - this.originY) / 2;
        this.field_22540.draw(I18n.translate("gui.achievements"), var1 + 15, var2 + 5, 4210752);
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

        int var6 = (this.field_22535 - this.originX) / 2;
        int var7 = (this.field_22536 - this.originY) / 2;
        int var8 = var6 + 16;
        int var9 = var7 + 17;
        this.field_22506 = 0.0F;
        GL11.glDepthFunc(518);
        GL11.glPushMatrix();
        GL11.glTranslatef(var8, var9, -200.0F);
        GL11.glScalef(1.0F / this.fov, 1.0F / this.fov, 0.0F);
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
        float var20 = 16.0F / this.fov;
        float var21 = 16.0F / this.fov;

        for (int var22 = 0; var22 * var20 - var13 < 155.0F; var22++) {
            float var23 = 0.6F - (var11 + var22) / 25.0F * 0.3F;
            GL11.glColor4f(var23, var23, var23, 1.0F);

            for (int var24 = 0; var24 * var21 - var12 < 224.0F; var24++) {
                var19.setSeed(this.field_22534.getSession().getUuid().hashCode() + var10 + var24 + (var11 + var22) * 16);
                int var25 = var19.nextInt(1 + var11 + var22) + (var11 + var22) / 2;
                Texture var26 = Blocks.SAND.getTexture(0, 0);
                if (var25 > 37 || var11 + var22 == 35) {
                    var26 = Blocks.BEDROCK.getTexture(0, 0);
                } else if (var25 == 22) {
                    if (var19.nextInt(2) == 0) {
                        var26 = Blocks.DIAMOND_ORE.getTexture(0, 0);
                    } else {
                        var26 = Blocks.REDSTONE_ORE.getTexture(0, 0);
                    }
                } else if (var25 == 10) {
                    var26 = Blocks.IRON_ORE.getTexture(0, 0);
                } else if (var25 == 8) {
                    var26 = Blocks.COAL_ORE.getTexture(0, 0);
                } else if (var25 > 4) {
                    var26 = Blocks.STONE.getTexture(0, 0);
                } else if (var25 > 0) {
                    var26 = Blocks.DIRT.getTexture(0, 0);
                }

                this.field_22534.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
                this.method_21880(var24 * 16 - var12, var22 * 16 - var13, var26, 16, 16);
            }
        }

        GL11.glEnable(2929);
        GL11.glDepthFunc(515);
        this.field_22534.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);

        for (int var34 = 0; var34 < AchievementsAndCriterions.ACHIEVEMENTS.size(); var34++) {
            Achievement var36 = (Achievement)AchievementsAndCriterions.ACHIEVEMENTS.get(var34);
            if (var36.parent != null) {
                int var38 = var36.column * 24 - var4 + 11;
                int var40 = var36.row * 24 - var5 + 11;
                int var42 = var36.parent.column * 24 - var4 + 11;
                int var27 = var36.parent.row * 24 - var5 + 11;
                boolean var28 = this.handler.hasAchievement(var36);
                boolean var29 = this.handler.hasParentAchievement(var36);
                int var30 = this.handler.getAchievementDepth(var36);
                if (var30 <= 4) {
                    int var31 = -16777216;
                    if (var28) {
                        var31 = -6250336;
                    } else if (var29) {
                        var31 = -16711936;
                    }

                    this.method_21877(var38, var42, var40, var31);
                    this.method_21882(var42, var40, var27, var31);
                    if (var38 > var42) {
                        this.method_21883(var38 - 11 - 7, var40 - 5, 114, 234, 7, 11);
                    } else if (var38 < var42) {
                        this.method_21883(var38 + 11, var40 - 5, 107, 234, 7, 11);
                    } else if (var40 > var27) {
                        this.method_21883(var38 - 5, var40 - 11 - 7, 96, 234, 11, 7);
                    } else if (var40 < var27) {
                        this.method_21883(var38 - 5, var40 + 11, 96, 241, 11, 7);
                    }
                }
            }
        }

        Achievement var35 = null;
        ItemRenderer var37 = new ItemRenderer();
        float var39 = (var1 - var8) * this.fov;
        float var41 = (var2 - var9) * this.fov;
        DiffuseLighting.enable();
        GL11.glDisable(2896);
        GL11.glEnable(32826);
        GL11.glEnable(2903);

        for (int var43 = 0; var43 < AchievementsAndCriterions.ACHIEVEMENTS.size(); var43++) {
            Achievement var45 = (Achievement)AchievementsAndCriterions.ACHIEVEMENTS.get(var43);
            int var47 = var45.column * 24 - var4;
            int var49 = var45.row * 24 - var5;
            if (var47 >= -24 && var49 >= -24 && var47 <= 224.0F * this.fov && var49 <= 155.0F * this.fov) {
                int var51 = this.handler.getAchievementDepth(var45);
                if (this.handler.hasAchievement(var45)) {
                    float var53 = 0.75F;
                    GL11.glColor4f(var53, var53, var53, 1.0F);
                } else if (this.handler.hasParentAchievement(var45)) {
                    float var54 = 1.0F;
                    GL11.glColor4f(var54, var54, var54, 1.0F);
                } else if (var51 < 3) {
                    float var55 = 0.3F;
                    GL11.glColor4f(var55, var55, var55, 1.0F);
                } else if (var51 == 3) {
                    float var56 = 0.2F;
                    GL11.glColor4f(var56, var56, var56, 1.0F);
                } else {
                    if (var51 != 4) {
                        continue;
                    }

                    float var57 = 0.1F;
                    GL11.glColor4f(var57, var57, var57, 1.0F);
                }

                this.field_22534.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
                if (var45.isChallenge()) {
                    this.method_21883(var47 - 2, var49 - 2, 26, 202, 26, 26);
                } else {
                    this.method_21883(var47 - 2, var49 - 2, 0, 202, 26, 26);
                }

                if (!this.handler.hasParentAchievement(var45)) {
                    float var58 = 0.1F;
                    GL11.glColor4f(var58, var58, var58, 1.0F);
                    var37.field_2123 = false;
                }

                GL11.glEnable(2896);
                GL11.glEnable(2884);
                var37.method_6920(this.field_22534.textRenderer, this.field_22534.getTextureManager(), var45.logo, var47 + 3, var49 + 3);
                GL11.glBlendFunc(770, 771);
                GL11.glDisable(2896);
                if (!this.handler.hasParentAchievement(var45)) {
                    var37.field_2123 = true;
                }

                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                if (var39 >= var47 && var39 <= var47 + 22 && var41 >= var49 && var41 <= var49 + 22) {
                    var35 = var45;
                }
            }
        }

        GL11.glDisable(2929);
        GL11.glEnable(3042);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_22534.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
        this.method_21883(var6, var7, 0, 0, this.originX, this.originY);
        this.field_22506 = 0.0F;
        GL11.glDepthFunc(515);
        GL11.glDisable(2929);
        GL11.glEnable(3553);
        super.method_21925(var1, var2, var3);
        if (var35 != null) {
            String var44 = var35.getText().asUnformattedString();
            String var46 = var35.getDescription();
            int var48 = var1 + 12;
            int var50 = var2 - 4;
            int var52 = this.handler.getAchievementDepth(var35);
            if (!this.handler.hasParentAchievement(var35)) {
                if (var52 == 3) {
                    var44 = I18n.translate("achievement.unknown");
                    int var59 = Math.max(this.field_22540.getStringWidth(var44), 120);
                    String var32 = new TranslatableText("achievement.requires", var35.parent.getText()).asUnformattedString();
                    int var33 = this.field_22540.getHeightSplit(var32, var59);
                    this.method_21879(var48 - 3, var50 - 3, var48 + var59 + 3, var50 + var33 + 12 + 3, -1073741824, -1073741824);
                    this.field_22540.drawTrimmed(var32, var48, var50 + 12, var59, -9416624);
                } else if (var52 < 3) {
                    int var60 = Math.max(this.field_22540.getStringWidth(var44), 120);
                    String var62 = new TranslatableText("achievement.requires", var35.parent.getText()).asUnformattedString();
                    int var64 = this.field_22540.getHeightSplit(var62, var60);
                    this.method_21879(var48 - 3, var50 - 3, var48 + var60 + 3, var50 + var64 + 12 + 3, -1073741824, -1073741824);
                    this.field_22540.drawTrimmed(var62, var48, var50 + 12, var60, -9416624);
                } else {
                    var44 = null;
                }
            } else {
                int var61 = Math.max(this.field_22540.getStringWidth(var44), 120);
                int var63 = this.field_22540.getHeightSplit(var46, var61);
                if (this.handler.hasAchievement(var35)) {
                    var63 += 12;
                }

                this.method_21879(var48 - 3, var50 - 3, var48 + var61 + 3, var50 + var63 + 3 + 12, -1073741824, -1073741824);
                this.field_22540.drawTrimmed(var46, var48, var50 + 12, var61, -6250336);
                if (this.handler.hasAchievement(var35)) {
                    this.field_22540.method_956(I18n.translate("achievement.taken"), var48, var50 + var63 + 4, -7302913);
                }
            }

            if (var44 != null) {
                this.field_22540
                    .method_956(
                        var44,
                        var48,
                        var50,
                        this.handler.hasParentAchievement(var35) ? (var35.isChallenge() ? -128 : -1) : (var35.isChallenge() ? -8355776 : -8355712)
                    );
            }
        }

        GL11.glEnable(2929);
        GL11.glEnable(2896);
        DiffuseLighting.disable();
    }

    @Override
    public boolean method_21940() {
        return !this.downloadingStats;
    }
}

