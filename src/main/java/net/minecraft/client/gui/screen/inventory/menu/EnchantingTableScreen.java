package net.minecraft.client.gui.screen.inventory.menu;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.model.block.entity.EnchantingTableBookModel;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.EnchantingTableMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Project;

@Environment(EnvType.CLIENT)
public class EnchantingTableScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/enchanting_table.png");
    private static final Identifier BOOK_LOCATION = new Identifier("textures/entity/enchanting_table_book.png");
    private static final EnchantingTableBookModel BOOK_MODEL = new EnchantingTableBookModel();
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
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        GL11.glPushMatrix();
        GL11.glMatrixMode(5889);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        Window var6 = new Window(this.minecraft.options, this.minecraft.width, this.minecraft.height);
        GL11.glViewport(
            (var6.getWidth() - 320) / 2 * var6.getScale(), (var6.getHeight() - 240) / 2 * var6.getScale(), 320 * var6.getScale(), 240 * var6.getScale()
        );
        GL11.glTranslatef(-0.34F, 0.23F, 0.0F);
        Project.gluPerspective(90.0F, 1.3333334F, 9.0F, 80.0F);
        float var7 = 1.0F;
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        Lighting.turnOn();
        GL11.glTranslatef(0.0F, 3.3F, -16.0F);
        GL11.glScalef(var7, var7, var7);
        float var8 = 5.0F;
        GL11.glScalef(var8, var8, var8);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        this.minecraft.getTextureManager().bind(BOOK_LOCATION);
        GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
        float var9 = this.turningSpeed + (this.nextTurningSpeed - this.turningSpeed) * var1;
        GL11.glTranslatef((1.0F - var9) * 0.2F, (1.0F - var9) * 0.1F, (1.0F - var9) * 0.25F);
        GL11.glRotatef(-(1.0F - var9) * 90.0F - 90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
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

        GL11.glEnable(32826);
        BOOK_MODEL.render(null, 0.0F, var10, var11, var9, 0.0F, 0.0625F);
        GL11.glDisable(32826);
        Lighting.turnOff();
        GL11.glMatrixMode(5889);
        GL11.glViewport(0, 0, this.minecraft.width, this.minecraft.height);
        GL11.glPopMatrix();
        GL11.glMatrixMode(5888);
        GL11.glPopMatrix();
        Lighting.turnOff();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        EnchantingPhrases.INSTANCE.setSeed(this.menu.seed);

        for (int var12 = 0; var12 < 3; var12++) {
            String var13 = EnchantingPhrases.INSTANCE.getRandomPhrase();
            this.drawOffset = 0.0F;
            this.minecraft.getTextureManager().bind(MENU_LOCATION);
            int var14 = this.menu.enchantingCosts[var12];
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (var14 == 0) {
                this.drawTexture(var4 + 60, var5 + 14 + 19 * var12, 0, 185, 108, 19);
            } else {
                String var15 = "" + var14;
                TextRenderer var16 = this.minecraft.enchantingPhraseRenderer;
                int var17 = 6839882;
                if (this.minecraft.player.xpLevel < var14 && !this.minecraft.player.abilities.creativeMode) {
                    this.drawTexture(var4 + 60, var5 + 14 + 19 * var12, 0, 185, 108, 19);
                    var16.splitAndDraw(var13, var4 + 62, var5 + 16 + 19 * var12, 104, (var17 & 16711422) >> 1);
                    var16 = this.minecraft.textRenderer;
                    var17 = 4226832;
                    var16.drawWithShadow(var15, var4 + 62 + 104 - var16.getWidth(var15), var5 + 16 + 19 * var12 + 7, var17);
                } else {
                    int var18 = var2 - (var4 + 60);
                    int var19 = var3 - (var5 + 14 + 19 * var12);
                    if (var18 >= 0 && var19 >= 0 && var18 < 108 && var19 < 19) {
                        this.drawTexture(var4 + 60, var5 + 14 + 19 * var12, 0, 204, 108, 19);
                        var17 = 16777088;
                    } else {
                        this.drawTexture(var4 + 60, var5 + 14 + 19 * var12, 0, 166, 108, 19);
                    }

                    var16.splitAndDraw(var13, var4 + 62, var5 + 16 + 19 * var12, 104, var17);
                    var16 = this.minecraft.textRenderer;
                    var17 = 8453920;
                    var16.drawWithShadow(var15, var4 + 62 + 104 - var16.getWidth(var15), var5 + 16 + 19 * var12 + 7, var17);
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

