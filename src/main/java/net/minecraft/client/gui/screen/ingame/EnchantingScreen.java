package net.minecraft.client.gui.screen.ingame;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.EnchantingPhrases;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.entity.model.BookModel;
import net.minecraft.client.util.Window;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.EnchantingScreenHandler;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class EnchantingScreen extends HandledScreen {
    private static BookModel BOOK_MODEL = new BookModel();
    private Random random = new Random();
    private EnchantingScreenHandler enchantingScreenHandler = (EnchantingScreenHandler)this.screenHandler;
    public int ticks;
    public float nextPageAngle;
    public float pageAngle;
    public float approximatePageAngle;
    public float pageRotationSpeed;
    public float nextPageTurningSpeed;
    public float pageTurningSpeed;
    ItemStack stack;

    public EnchantingScreen(PlayerInventory var1, World var2, int var3, int var4, int var5) {
        super(new EnchantingScreenHandler(var1, var2, var3, var4, var5));
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.textRenderer.method_4247(CommonI18n.translate("container.enchant"), 12, 6, 4210752);
        this.textRenderer.method_4247(CommonI18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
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
            if (var7 >= 0 && var8 >= 0 && var7 < 108 && var8 < 19 && this.enchantingScreenHandler.onButtonClick(this.mc.playerEntity, var6)) {
                this.mc.interactionManager.clickButton(this.enchantingScreenHandler.syncId, var6);
            }
        }
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        int var4 = this.mc.textureManager.getTextureFromPath("/gui/enchant.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.bindTexture(var4);
        int var5 = (this.width - this.backgroundWidth) / 2;
        int var6 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var5, var6, 0, 0, this.backgroundWidth, this.backgroundHeight);
        GL11.glPushMatrix();
        GL11.glMatrixMode(5889);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        Window var7 = new Window(this.mc.options, this.mc.width, this.mc.height);
        GL11.glViewport(
            (var7.getWidth() - 320) / 2 * var7.getScaleFactor(),
            (var7.getHeight() - 240) / 2 * var7.getScaleFactor(),
            320 * var7.getScaleFactor(),
            240 * var7.getScaleFactor()
        );
        GL11.glTranslatef(-0.34F, 0.23F, 0.0F);
        GLU.gluPerspective(90.0F, 1.3333334F, 9.0F, 80.0F);
        float var8 = 1.0F;
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        DiffuseLighting.enableNormally();
        GL11.glTranslatef(0.0F, 3.3F, -16.0F);
        GL11.glScalef(var8, var8, var8);
        float var9 = 5.0F;
        GL11.glScalef(var9, var9, var9);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        this.mc.textureManager.bindTexture(this.mc.textureManager.getTextureFromPath("/item/book.png"));
        GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
        float var10 = this.pageTurningSpeed + (this.nextPageTurningSpeed - this.pageTurningSpeed) * var1;
        GL11.glTranslatef((1.0F - var10) * 0.2F, (1.0F - var10) * 0.1F, (1.0F - var10) * 0.25F);
        GL11.glRotatef(-(1.0F - var10) * 90.0F - 90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
        float var11 = this.pageAngle + (this.nextPageAngle - this.pageAngle) * var1 + 0.25F;
        float var12 = this.pageAngle + (this.nextPageAngle - this.pageAngle) * var1 + 0.75F;
        var11 = (var11 - MathHelper.fastFloor(var11)) * 1.6F - 0.3F;
        var12 = (var12 - MathHelper.fastFloor(var12)) * 1.6F - 0.3F;
        if (var11 < 0.0F) {
            var11 = 0.0F;
        }

        if (var12 < 0.0F) {
            var12 = 0.0F;
        }

        if (var11 > 1.0F) {
            var11 = 1.0F;
        }

        if (var12 > 1.0F) {
            var12 = 1.0F;
        }

        GL11.glEnable(32826);
        BOOK_MODEL.render(null, 0.0F, var11, var12, var10, 0.0F, 0.0625F);
        GL11.glDisable(32826);
        DiffuseLighting.disable();
        GL11.glMatrixMode(5889);
        GL11.glViewport(0, 0, this.mc.width, this.mc.height);
        GL11.glPopMatrix();
        GL11.glMatrixMode(5888);
        GL11.glPopMatrix();
        DiffuseLighting.disable();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.bindTexture(var4);
        EnchantingPhrases.INSTANCE.setSeed(this.enchantingScreenHandler.field_4113);

        for (int var13 = 0; var13 < 3; var13++) {
            String var14 = EnchantingPhrases.INSTANCE.getRandomString();
            this.zOffset = 0.0F;
            this.mc.textureManager.bindTexture(var4);
            int var15 = this.enchantingScreenHandler.enchantmentId[var13];
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (var15 == 0) {
                this.drawTexture(var5 + 60, var6 + 14 + 19 * var13, 0, 185, 108, 19);
            } else {
                String var16 = "" + var15;
                TextRenderer var17 = this.mc.shadowTextRenderer;
                int var18 = 6839882;
                if (this.mc.playerEntity.experienceLevel < var15 && !this.mc.playerEntity.abilities.creativeMode) {
                    this.drawTexture(var5 + 60, var6 + 14 + 19 * var13, 0, 185, 108, 19);
                    var17.drawTrimmed(var14, var5 + 62, var6 + 16 + 19 * var13, 104, (var18 & 16711422) >> 1);
                    var17 = this.mc.textRenderer;
                    var18 = 4226832;
                    var17.method_956(var16, var5 + 62 + 104 - var17.getStringWidth(var16), var6 + 16 + 19 * var13 + 7, var18);
                } else {
                    int var19 = var2 - (var5 + 60);
                    int var20 = var3 - (var6 + 14 + 19 * var13);
                    if (var19 >= 0 && var20 >= 0 && var19 < 108 && var20 < 19) {
                        this.drawTexture(var5 + 60, var6 + 14 + 19 * var13, 0, 204, 108, 19);
                        var18 = 16777088;
                    } else {
                        this.drawTexture(var5 + 60, var6 + 14 + 19 * var13, 0, 166, 108, 19);
                    }

                    var17.drawTrimmed(var14, var5 + 62, var6 + 16 + 19 * var13, 104, var18);
                    var17 = this.mc.textRenderer;
                    var18 = 8453920;
                    var17.method_956(var16, var5 + 62 + 104 - var17.getStringWidth(var16), var6 + 16 + 19 * var13 + 7, var18);
                }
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

        if (this.nextPageTurningSpeed < 0.0F) {
            this.nextPageTurningSpeed = 0.0F;
        }

        if (this.nextPageTurningSpeed > 1.0F) {
            this.nextPageTurningSpeed = 1.0F;
        }

        float var5 = (this.approximatePageAngle - this.nextPageAngle) * 0.4F;
        float var4 = 0.2F;
        if (var5 < -var4) {
            var5 = -var4;
        }

        if (var5 > var4) {
            var5 = var4;
        }

        this.pageRotationSpeed = this.pageRotationSpeed + (var5 - this.pageRotationSpeed) * 0.9F;
        this.nextPageAngle = this.nextPageAngle + this.pageRotationSpeed;
    }
}

