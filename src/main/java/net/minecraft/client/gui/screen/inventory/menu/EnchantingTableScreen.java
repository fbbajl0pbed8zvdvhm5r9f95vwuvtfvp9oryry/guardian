package net.minecraft.client.gui.screen.inventory.menu;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.model.block.entity.EnchantingTableBookModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.EnchantingTableMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Nameable;
import net.minecraft.world.World;
import org.lwjgl.util.glu.Project;

@Environment(EnvType.CLIENT)
public class EnchantingTableScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/enchanting_table.png");
    private static final Identifier BOOK_LOCATION = new Identifier("textures/entity/enchanting_table_book.png");
    private static final EnchantingTableBookModel BOOK_MODEL = new EnchantingTableBookModel();
    private final PlayerInventory playerInventory;
    private Random random = new Random();
    private EnchantingTableMenu menu;
    public int ticksOpen;
    public float nextPageAngle;
    public float pageAngle;
    public float approximatePageAngle;
    public float pageRotationSpeed;
    public float nextTurningSpeed;
    public float turningSpeed;
    ItemStack itemToEnchant;
    private final Nameable inventory;

    public EnchantingTableScreen(PlayerInventory var1, World var2, Nameable var3) {
        super(new EnchantingTableMenu(var1, var2));
        this.playerInventory = var1;
        this.menu = (EnchantingTableMenu)this.menu;
        this.inventory = var3;
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        this.textRenderer.draw(this.inventory.getDisplayName().getString(), 12, 5, 4210752);
        this.textRenderer.draw(this.playerInventory.getDisplayName().getString(), 8, this.backgroundHeight - 96 + 2, 4210752);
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
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        GlStateManager.pushMatrix();
        GlStateManager.matrixMode(5889);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        Window var6 = new Window(this.minecraft, this.minecraft.width, this.minecraft.height);
        GlStateManager.viewport(
            (var6.getWidth() - 320) / 2 * var6.getScale(), (var6.getHeight() - 240) / 2 * var6.getScale(), 320 * var6.getScale(), 240 * var6.getScale()
        );
        GlStateManager.translatef(-0.34F, 0.23F, 0.0F);
        Project.gluPerspective(90.0F, 1.3333334F, 9.0F, 80.0F);
        float var7 = 1.0F;
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        Lighting.turnOn();
        GlStateManager.translatef(0.0F, 3.3F, -16.0F);
        GlStateManager.scalef(var7, var7, var7);
        float var8 = 5.0F;
        GlStateManager.scalef(var8, var8, var8);
        GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
        this.minecraft.getTextureManager().bind(BOOK_LOCATION);
        GlStateManager.rotatef(20.0F, 1.0F, 0.0F, 0.0F);
        float var9 = this.turningSpeed + (this.nextTurningSpeed - this.turningSpeed) * var1;
        GlStateManager.translatef((1.0F - var9) * 0.2F, (1.0F - var9) * 0.1F, (1.0F - var9) * 0.25F);
        GlStateManager.rotatef(-(1.0F - var9) * 90.0F - 90.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(180.0F, 1.0F, 0.0F, 0.0F);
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
        Lighting.turnOff();
        GlStateManager.matrixMode(5889);
        GlStateManager.viewport(0, 0, this.minecraft.width, this.minecraft.height);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(5888);
        GlStateManager.popMatrix();
        Lighting.turnOff();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        EnchantingPhrases.getInstance().setSeed(this.menu.seed);
        int var12 = this.menu.getLapisCount();

        for (int var13 = 0; var13 < 3; var13++) {
            int var14 = var4 + 60;
            int var15 = var14 + 20;
            byte var16 = 86;
            String var17 = EnchantingPhrases.getInstance().getRandomPhrase();
            this.drawOffset = 0.0F;
            this.minecraft.getTextureManager().bind(MENU_LOCATION);
            int var18 = this.menu.enchantingCosts[var13];
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (var18 == 0) {
                this.drawTexture(var14, var5 + 14 + 19 * var13, 0, 185, 108, 19);
            } else {
                String var19 = "" + var18;
                TextRenderer var20 = this.minecraft.enchantingPhraseRenderer;
                int var21 = 6839882;
                if ((var12 < var13 + 1 || this.minecraft.player.xpLevel < var18) && !this.minecraft.player.abilities.creativeMode) {
                    this.drawTexture(var14, var5 + 14 + 19 * var13, 0, 185, 108, 19);
                    this.drawTexture(var14 + 1, var5 + 15 + 19 * var13, 16 * var13, 239, 16, 16);
                    var20.splitAndDraw(var17, var15, var5 + 16 + 19 * var13, var16, (var21 & 16711422) >> 1);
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
                    var20.splitAndDraw(var17, var15, var5 + 16 + 19 * var13, var16, var21);
                    var21 = 8453920;
                }

                var20 = this.minecraft.textRenderer;
                var20.drawWithShadow(var19, var15 + 86 - var20.getWidth(var19), var5 + 16 + 19 * var13 + 7, var21);
            }
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        boolean var4 = this.minecraft.player.abilities.creativeMode;
        int var5 = this.menu.getLapisCount();

        for (int var6 = 0; var6 < 3; var6++) {
            int var7 = this.menu.enchantingCosts[var6];
            int var8 = this.menu.enchantmentClues[var6];
            int var9 = var6 + 1;
            if (this.isMouseInRegion(60, 14 + 19 * var6, 108, 17, var1, var2) && var7 > 0 && var8 >= 0) {
                ArrayList var10 = Lists.newArrayList();
                if (var8 >= 0 && Enchantment.byId(var8 & 0xFF) != null) {
                    String var11 = Enchantment.byId(var8 & 0xFF).getName((var8 & 0xFF00) >> 8);
                    var10.add(Formatting.WHITE.toString() + Formatting.ITALIC.toString() + I18n.translate("container.enchant.clue", var11));
                }

                if (!var4) {
                    if (var8 >= 0) {
                        var10.add("");
                    }

                    if (this.minecraft.player.xpLevel < var7) {
                        var10.add(Formatting.RED.toString() + "Level Requirement: " + this.menu.enchantingCosts[var6]);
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

        this.nextTurningSpeed = MathHelper.clamp(this.nextTurningSpeed, 0.0F, 1.0F);
        float var5 = (this.approximatePageAngle - this.nextPageAngle) * 0.4F;
        float var4 = 0.2F;
        var5 = MathHelper.clamp(var5, -var4, var4);
        this.pageRotationSpeed = this.pageRotationSpeed + (var5 - this.pageRotationSpeed) * 0.9F;
        this.nextPageAngle = this.nextPageAngle + this.pageRotationSpeed;
    }
}

