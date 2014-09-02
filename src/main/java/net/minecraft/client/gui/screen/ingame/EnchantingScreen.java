package net.minecraft.client.gui.screen.ingame;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.ArrayList;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.EnchantingPhrases;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.entity.model.BookModel;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Window;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.EnchantingScreenHandler;
import net.minecraft.text.Nameable;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.util.glu.Project;

@Environment(EnvType.CLIENT)
public class EnchantingScreen extends HandledScreen {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/enchanting_table.png");
    private static final Identifier BOOK_TEXTURE = new Identifier("textures/entity/enchanting_table_book.png");
    private static final BookModel BOOK_MODEL = new BookModel();
    private final PlayerInventory playerInventory;
    private Random random = new Random();
    private EnchantingScreenHandler enchantingScreenHandler;
    public int ticks;
    public float nextPageAngle;
    public float pageAngle;
    public float approximatePageAngle;
    public float pageRotationSpeed;
    public float nextPageTurningSpeed;
    public float pageTurningSpeed;
    ItemStack stack;
    private final Nameable nameable;

    public EnchantingScreen(PlayerInventory var1, World var2, Nameable var3) {
        super(new EnchantingScreenHandler(var1, var2));
        this.playerInventory = var1;
        this.enchantingScreenHandler = (EnchantingScreenHandler)this.screenHandler;
        this.nameable = var3;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.textRenderer.draw(this.nameable.getName().asUnformattedString(), 12, 5, 4210752);
        this.textRenderer.draw(this.playerInventory.getName().asUnformattedString(), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    public void tick() {
        super.tick();
        this.doTick();
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;

        for (int var6 = 0; var6 < 3; var6++) {
            int var7 = var1 - (var4 + 60);
            int var8 = var2 - (var5 + 14 + 19 * var6);
            if (var7 >= 0 && var8 >= 0 && var7 < 108 && var8 < 19 && this.enchantingScreenHandler.onButtonClick(this.client.player, var6)) {
                this.client.interactionManager.clickButton(this.enchantingScreenHandler.syncId, var6);
            }
        }
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        GlStateManager.pushMatrix();
        GlStateManager.matrixMode(5889);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        Window var6 = new Window(this.client, this.client.width, this.client.height);
        GlStateManager.viewport(
            (var6.getWidth() - 320) / 2 * var6.getScaleFactor(),
            (var6.getHeight() - 240) / 2 * var6.getScaleFactor(),
            320 * var6.getScaleFactor(),
            240 * var6.getScaleFactor()
        );
        GlStateManager.translate(-0.34F, 0.23F, 0.0F);
        Project.gluPerspective(90.0F, 1.3333334F, 9.0F, 80.0F);
        float var7 = 1.0F;
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        DiffuseLighting.enableNormally();
        GlStateManager.translate(0.0F, 3.3F, -16.0F);
        GlStateManager.scale(var7, var7, var7);
        float var8 = 5.0F;
        GlStateManager.scale(var8, var8, var8);
        GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
        this.client.getTextureManager().bindTexture(BOOK_TEXTURE);
        GlStateManager.rotate(20.0F, 1.0F, 0.0F, 0.0F);
        float var9 = this.pageTurningSpeed + (this.nextPageTurningSpeed - this.pageTurningSpeed) * var1;
        GlStateManager.translate((1.0F - var9) * 0.2F, (1.0F - var9) * 0.1F, (1.0F - var9) * 0.25F);
        GlStateManager.rotate(-(1.0F - var9) * 90.0F - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
        float var10 = this.pageAngle + (this.nextPageAngle - this.pageAngle) * var1 + 0.25F;
        float var11 = this.pageAngle + (this.nextPageAngle - this.pageAngle) * var1 + 0.75F;
        var10 = (var10 - MathHelper.fastFloor(var10)) * 1.6F - 0.3F;
        var11 = (var11 - MathHelper.fastFloor(var11)) * 1.6F - 0.3F;
        if (var10 < 0.0F) {
            var10 = 0.0F;
        }

        if (var11 < 0.0F) {
            var11 = 0.0F;
        }

        if (var10 > 1.0F) {
            var10 = 1.0F;
        }

        if (var11 > 1.0F) {
            var11 = 1.0F;
        }

        GlStateManager.enableRescaleNormal();
        BOOK_MODEL.render(null, 0.0F, var10, var11, var9, 0.0F, 0.0625F);
        GlStateManager.disableRescaleNormal();
        DiffuseLighting.disable();
        GlStateManager.matrixMode(5889);
        GlStateManager.viewport(0, 0, this.client.width, this.client.height);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(5888);
        GlStateManager.popMatrix();
        DiffuseLighting.disable();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        EnchantingPhrases.getInstance().setSeed(this.enchantingScreenHandler.enchantmentPower);
        int var12 = this.enchantingScreenHandler.getLapisCount();

        for (int var13 = 0; var13 < 3; var13++) {
            int var14 = var4 + 60;
            int var15 = var14 + 20;
            byte var16 = 86;
            String var17 = EnchantingPhrases.getInstance().getRandomString();
            this.zOffset = 0.0F;
            this.client.getTextureManager().bindTexture(TEXTURE);
            int var18 = this.enchantingScreenHandler.enchantmentId[var13];
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            if (var18 == 0) {
                this.drawTexture(var14, var5 + 14 + 19 * var13, 0, 185, 108, 19);
            } else {
                String var19 = "" + var18;
                TextRenderer var20 = this.client.shadowTextRenderer;
                int var21 = 6839882;
                if ((var12 < var13 + 1 || this.client.player.experienceLevel < var18) && !this.client.player.abilities.creativeMode) {
                    this.drawTexture(var14, var5 + 14 + 19 * var13, 0, 185, 108, 19);
                    this.drawTexture(var14 + 1, var5 + 15 + 19 * var13, 16 * var13, 239, 16, 16);
                    var20.drawTrimmed(var17, var15, var5 + 16 + 19 * var13, var16, (var21 & 16711422) >> 1);
                    var21 = 4226832;
                } else {
                    int var22 = var2 - (var4 + 60);
                    int var23 = var3 - (var5 + 14 + 19 * var13);
                    if (var22 >= 0 && var23 >= 0 && var22 < 108 && var23 < 19) {
                        this.drawTexture(var14, var5 + 14 + 19 * var13, 0, 204, 108, 19);
                        var21 = 16777088;
                    } else {
                        this.drawTexture(var14, var5 + 14 + 19 * var13, 0, 166, 108, 19);
                    }

                    this.drawTexture(var14 + 1, var5 + 15 + 19 * var13, 16 * var13, 223, 16, 16);
                    var20.drawTrimmed(var17, var15, var5 + 16 + 19 * var13, var16, var21);
                    var21 = 8453920;
                }

                var20 = this.client.textRenderer;
                var20.drawWithShadow(var19, var15 + 86 - var20.getStringWidth(var19), var5 + 16 + 19 * var13 + 7, var21);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        boolean var4 = this.client.player.abilities.creativeMode;
        int var5 = this.enchantingScreenHandler.getLapisCount();

        for (int var6 = 0; var6 < 3; var6++) {
            int var7 = this.enchantingScreenHandler.enchantmentId[var6];
            int var8 = this.enchantingScreenHandler.enchantmentLevel[var6];
            int var9 = var6 + 1;
            if (this.isPointWithinBounds(60, 14 + 19 * var6, 108, 17, var1, var2) && var7 > 0 && var8 >= 0) {
                ArrayList var10 = Lists.newArrayList();
                if (var8 >= 0 && Enchantment.byRawId(var8 & 0xFF) != null) {
                    String var11 = Enchantment.byRawId(var8 & 0xFF).getTranslatedName((var8 & 0xFF00) >> 8);
                    var10.add(Formatting.WHITE.toString() + Formatting.ITALIC.toString() + I18n.translate("container.enchant.clue", var11));
                }

                if (!var4) {
                    if (var8 >= 0) {
                        var10.add("");
                    }

                    if (this.client.player.experienceLevel < var7) {
                        var10.add(Formatting.RED.toString() + "Level Requirement: " + this.enchantingScreenHandler.enchantmentId[var6]);
                    } else {
                        String var12 = "";
                        if (var9 == 1) {
                            var12 = I18n.translate("container.enchant.lapis.one");
                        } else {
                            var12 = I18n.translate("container.enchant.lapis.many", var9);
                        }

                        if (var5 >= var9) {
                            var10.add(Formatting.GRAY.toString() + "" + var12);
                        } else {
                            var10.add(Formatting.RED.toString() + "" + var12);
                        }

                        if (var9 == 1) {
                            var12 = I18n.translate("container.enchant.level.one");
                        } else {
                            var12 = I18n.translate("container.enchant.level.many", var9);
                        }

                        var10.add(Formatting.GRAY.toString() + "" + var12);
                    }
                }

                this.renderTooltip(var10, var1, var2);
                break;
            }
        }
    }

    public void doTick() {
        ItemStack var1 = this.screenHandler.getSlot(0).getStack();
        if (!ItemStack.equalsAll(var1, this.stack)) {
            this.stack = var1;

            do {
                this.approximatePageAngle = this.approximatePageAngle + (this.random.nextInt(4) - this.random.nextInt(4));
            } while (this.nextPageAngle <= this.approximatePageAngle + 1.0F && this.nextPageAngle >= this.approximatePageAngle - 1.0F);
        }

        this.ticks++;
        this.pageAngle = this.nextPageAngle;
        this.pageTurningSpeed = this.nextPageTurningSpeed;
        boolean var2 = false;

        for (int var3 = 0; var3 < 3; var3++) {
            if (this.enchantingScreenHandler.enchantmentId[var3] != 0) {
                var2 = true;
            }
        }

        if (var2) {
            this.nextPageTurningSpeed += 0.2F;
        } else {
            this.nextPageTurningSpeed -= 0.2F;
        }

        this.nextPageTurningSpeed = MathHelper.clamp(this.nextPageTurningSpeed, 0.0F, 1.0F);
        float var5 = (this.approximatePageAngle - this.nextPageAngle) * 0.4F;
        float var4 = 0.2F;
        var5 = MathHelper.clamp(var5, -var4, var4);
        this.pageRotationSpeed = this.pageRotationSpeed + (var5 - this.pageRotationSpeed) * 0.9F;
        this.nextPageAngle = this.nextPageAngle + this.pageRotationSpeed;
    }
}

