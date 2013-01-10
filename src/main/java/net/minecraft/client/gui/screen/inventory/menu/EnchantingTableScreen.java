package net.minecraft.client.gui.screen.inventory.menu;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.model.block.entity.EnchantingTableBookModel;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.entity.mob.player.PlayerInventory;
import net.minecraft.inventory.menu.EnchantingTableMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class EnchantingTableScreen extends InventoryMenuScreen {
    private static EnchantingTableBookModel BOOK_MODEL = new EnchantingTableBookModel();
    private Random random = new Random();
    private EnchantingTableMenu menu = (EnchantingTableMenu)this.menu;
    public int ticksOpen;
    public float nextPageAngle;
    public float pageAngle;
    public float approximatePageAngle;
    public float pageRotationSpeed;
    public float nextTurningSpeed;
    public float turningSpeed;
    ItemStack itemToEnchant;
    private String name;

    public EnchantingTableScreen(PlayerInventory var1, World var2, int var3, int var4, int var5, String var6) {
        super(new EnchantingTableMenu(var1, var2, var3, var4, var5));
        this.name = var6;
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        this.textRenderer.draw(this.name == null ? I18n.translate("container.enchant") : this.name, 12, 5, 4210752);
        this.textRenderer.draw(I18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    public void tick() {
        super.tick();
        this.tickEnchantingScreen();
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;

        for (int var6 = 0; var6 < 3; var6++) {
            int var7 = var1 - (var4 + 60);
            int var8 = var2 - (var5 + 14 + 19 * var6);
            if (var7 >= 0 && var8 >= 0 && var7 < 108 && var8 < 19 && this.menu.onButtonClick(this.minecraft.player, var6)) {
                this.minecraft.interactionManager.clickMenuButton(this.menu.networkId, var6);
            }
        }
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        int var4 = this.minecraft.textureManager.load("/gui/enchant.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.textureManager.bind(var4);
        int var5 = (this.width - this.backgroundWidth) / 2;
        int var6 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var5, var6, 0, 0, this.backgroundWidth, this.backgroundHeight);
        GL11.glPushMatrix();
        GL11.glMatrixMode(5889);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        Window var7 = new Window(this.minecraft.options, this.minecraft.width, this.minecraft.height);
        GL11.glViewport(
            (var7.getWidth() - 320) / 2 * var7.getScale(), (var7.getHeight() - 240) / 2 * var7.getScale(), 320 * var7.getScale(), 240 * var7.getScale()
        );
        GL11.glTranslatef(-0.34F, 0.23F, 0.0F);
        GLU.gluPerspective(90.0F, 1.3333334F, 9.0F, 80.0F);
        float var8 = 1.0F;
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        Lighting.turnOn();
        GL11.glTranslatef(0.0F, 3.3F, -16.0F);
        GL11.glScalef(var8, var8, var8);
        float var9 = 5.0F;
        GL11.glScalef(var9, var9, var9);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        this.minecraft.textureManager.bind(this.minecraft.textureManager.load("/item/book.png"));
        GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
        float var10 = this.turningSpeed + (this.nextTurningSpeed - this.turningSpeed) * var1;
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
        Lighting.turnOff();
        GL11.glMatrixMode(5889);
        GL11.glViewport(0, 0, this.minecraft.width, this.minecraft.height);
        GL11.glPopMatrix();
        GL11.glMatrixMode(5888);
        GL11.glPopMatrix();
        Lighting.turnOff();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.textureManager.bind(var4);
        EnchantingPhrases.INSTANCE.setSeed(this.menu.seed);

        for (int var13 = 0; var13 < 3; var13++) {
            String var14 = EnchantingPhrases.INSTANCE.getRandomPhrase();
            this.drawOffset = 0.0F;
            this.minecraft.textureManager.bind(var4);
            int var15 = this.menu.enchantingCosts[var13];
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (var15 == 0) {
                this.drawTexture(var5 + 60, var6 + 14 + 19 * var13, 0, 185, 108, 19);
            } else {
                String var16 = "" + var15;
                TextRenderer var17 = this.minecraft.enchantingPhraseRenderer;
                int var18 = 6839882;
                if (this.minecraft.player.xpLevel < var15 && !this.minecraft.player.abilities.creativeMode) {
                    this.drawTexture(var5 + 60, var6 + 14 + 19 * var13, 0, 185, 108, 19);
                    var17.splitAndDraw(var14, var5 + 62, var6 + 16 + 19 * var13, 104, (var18 & 16711422) >> 1);
                    var17 = this.minecraft.textRenderer;
                    var18 = 4226832;
                    var17.drawWithShadow(var16, var5 + 62 + 104 - var17.getWidth(var16), var6 + 16 + 19 * var13 + 7, var18);
                } else {
                    int var19 = var2 - (var5 + 60);
                    int var20 = var3 - (var6 + 14 + 19 * var13);
                    if (var19 >= 0 && var20 >= 0 && var19 < 108 && var20 < 19) {
                        this.drawTexture(var5 + 60, var6 + 14 + 19 * var13, 0, 204, 108, 19);
                        var18 = 16777088;
                    } else {
                        this.drawTexture(var5 + 60, var6 + 14 + 19 * var13, 0, 166, 108, 19);
                    }

                    var17.splitAndDraw(var14, var5 + 62, var6 + 16 + 19 * var13, 104, var18);
                    var17 = this.minecraft.textRenderer;
                    var18 = 8453920;
                    var17.drawWithShadow(var16, var5 + 62 + 104 - var17.getWidth(var16), var6 + 16 + 19 * var13 + 7, var18);
                }
            }
        }
    }

    public void tickEnchantingScreen() {
        ItemStack var1 = this.menu.getSlot(0).getItem();
        if (!ItemStack.matches(var1, this.itemToEnchant)) {
            this.itemToEnchant = var1;

            do {
                this.approximatePageAngle = this.approximatePageAngle + (this.random.nextInt(4) - this.random.nextInt(4));
            } while (this.nextPageAngle <= this.approximatePageAngle + 1.0F && this.nextPageAngle >= this.approximatePageAngle - 1.0F);
        }

        this.ticksOpen++;
        this.pageAngle = this.nextPageAngle;
        this.turningSpeed = this.nextTurningSpeed;
        boolean var2 = false;

        for (int var3 = 0; var3 < 3; var3++) {
            if (this.menu.enchantingCosts[var3] != 0) {
                var2 = true;
            }
        }

        if (var2) {
            this.nextTurningSpeed += 0.2F;
        } else {
            this.nextTurningSpeed -= 0.2F;
        }

        if (this.nextTurningSpeed < 0.0F) {
            this.nextTurningSpeed = 0.0F;
        }

        if (this.nextTurningSpeed > 1.0F) {
            this.nextTurningSpeed = 1.0F;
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

