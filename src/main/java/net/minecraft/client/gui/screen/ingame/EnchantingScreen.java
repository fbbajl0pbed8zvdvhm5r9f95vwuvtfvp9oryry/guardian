package net.minecraft.client.gui.screen.ingame;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.EnchantingPhrases;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.entity.model.BookModel;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Window;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.EnchantingScreenHandler;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Project;

@Environment(EnvType.CLIENT)
public class EnchantingScreen extends HandledScreen {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/enchanting_table.png");
    private static final Identifier BOOK_TEXTURE = new Identifier("textures/entity/enchanting_table_book.png");
    private static final BookModel BOOK_MODEL = new BookModel();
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
    private String field_5728;

    public EnchantingScreen(PlayerInventory var1, World var2, int var3, int var4, int var5, String var6) {
        super(new EnchantingScreenHandler(var1, var2, var3, var4, var5));
        this.field_5728 = var6;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.field_22540.draw(this.field_5728 == null ? I18n.translate("container.enchant") : this.field_5728, 12, 5, 4210752);
        this.field_22540.draw(I18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    public void method_21936() {
        super.method_21936();
        this.doTick();
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        int var4 = (this.field_22535 - this.backgroundWidth) / 2;
        int var5 = (this.field_22536 - this.backgroundHeight) / 2;

        for (int var6 = 0; var6 < 3; var6++) {
            int var7 = var1 - (var4 + 60);
            int var8 = var2 - (var5 + 14 + 19 * var6);
            if (var7 >= 0 && var8 >= 0 && var7 < 108 && var8 < 19 && this.enchantingScreenHandler.onButtonClick(this.field_22534.field_3805, var6)) {
                this.field_22534.interactionManager.clickButton(this.enchantingScreenHandler.syncId, var6);
            }
        }
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_22534.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.field_22535 - this.backgroundWidth) / 2;
        int var5 = (this.field_22536 - this.backgroundHeight) / 2;
        this.method_21883(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        GL11.glPushMatrix();
        GL11.glMatrixMode(5889);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        Window var6 = new Window(this.field_22534.options, this.field_22534.width, this.field_22534.height);
        GL11.glViewport(
            (var6.getWidth() - 320) / 2 * var6.getScaleFactor(),
            (var6.getHeight() - 240) / 2 * var6.getScaleFactor(),
            320 * var6.getScaleFactor(),
            240 * var6.getScaleFactor()
        );
        GL11.glTranslatef(-0.34F, 0.23F, 0.0F);
        Project.gluPerspective(90.0F, 1.3333334F, 9.0F, 80.0F);
        float var7 = 1.0F;
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        DiffuseLighting.enableNormally();
        GL11.glTranslatef(0.0F, 3.3F, -16.0F);
        GL11.glScalef(var7, var7, var7);
        float var8 = 5.0F;
        GL11.glScalef(var8, var8, var8);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        this.field_22534.getTextureManager().bindTexture(BOOK_TEXTURE);
        GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
        float var9 = this.pageTurningSpeed + (this.nextPageTurningSpeed - this.pageTurningSpeed) * var1;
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
        DiffuseLighting.disable();
        GL11.glMatrixMode(5889);
        GL11.glViewport(0, 0, this.field_22534.width, this.field_22534.height);
        GL11.glPopMatrix();
        GL11.glMatrixMode(5888);
        GL11.glPopMatrix();
        DiffuseLighting.disable();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        EnchantingPhrases.INSTANCE.setSeed(this.enchantingScreenHandler.field_4113);

        for (int var12 = 0; var12 < 3; var12++) {
            String var13 = EnchantingPhrases.INSTANCE.getRandomString();
            this.field_22506 = 0.0F;
            this.field_22534.getTextureManager().bindTexture(TEXTURE);
            int var14 = this.enchantingScreenHandler.enchantmentId[var12];
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (var14 == 0) {
                this.method_21883(var4 + 60, var5 + 14 + 19 * var12, 0, 185, 108, 19);
            } else {
                String var15 = "" + var14;
                TextRenderer var16 = this.field_22534.shadowTextRenderer;
                int var17 = 6839882;
                if (this.field_22534.field_3805.experienceLevel < var14 && !this.field_22534.field_3805.abilities.creativeMode) {
                    this.method_21883(var4 + 60, var5 + 14 + 19 * var12, 0, 185, 108, 19);
                    var16.drawTrimmed(var13, var4 + 62, var5 + 16 + 19 * var12, 104, (var17 & 16711422) >> 1);
                    var16 = this.field_22534.textRenderer;
                    var17 = 4226832;
                    var16.method_956(var15, var4 + 62 + 104 - var16.getStringWidth(var15), var5 + 16 + 19 * var12 + 7, var17);
                } else {
                    int var18 = var2 - (var4 + 60);
                    int var19 = var3 - (var5 + 14 + 19 * var12);
                    if (var18 >= 0 && var19 >= 0 && var18 < 108 && var19 < 19) {
                        this.method_21883(var4 + 60, var5 + 14 + 19 * var12, 0, 204, 108, 19);
                        var17 = 16777088;
                    } else {
                        this.method_21883(var4 + 60, var5 + 14 + 19 * var12, 0, 166, 108, 19);
                    }

                    var16.drawTrimmed(var13, var4 + 62, var5 + 16 + 19 * var12, 104, var17);
                    var16 = this.field_22534.textRenderer;
                    var17 = 8453920;
                    var16.method_956(var15, var4 + 62 + 104 - var16.getStringWidth(var15), var5 + 16 + 19 * var12 + 7, var17);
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

