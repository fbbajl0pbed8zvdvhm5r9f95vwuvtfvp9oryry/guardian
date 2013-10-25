package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.AchievementsScreen;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SurvivalInventoryScreen extends InventoryScreen {
    private float mouseX;
    private float mouseY;

    public SurvivalInventoryScreen(PlayerEntity var1) {
        super(var1.playerScreenHandler);
        this.field_22539 = true;
    }

    @Override
    public void method_21936() {
        if (this.field_22534.interactionManager.hasCreativeInventory()) {
            this.field_22534.setScreen(new CreativeInventoryScreen(this.field_22534.field_3805));
        }
    }

    @Override
    public void method_21947() {
        this.field_22537.clear();
        if (this.field_22534.interactionManager.hasCreativeInventory()) {
            this.field_22534.setScreen(new CreativeInventoryScreen(this.field_22534.field_3805));
        } else {
            super.method_21947();
        }
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.field_22540.draw(I18n.translate("container.crafting"), 86, 16, 4210752);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        super.method_21925(var1, var2, var3);
        this.mouseX = var1;
        this.mouseY = var2;
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_22534.getTextureManager().bindTexture(INVENTORY_TEXTURE);
        int var4 = this.x;
        int var5 = this.y;
        this.method_21883(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        renderEntity(var4 + 51, var5 + 75, 30, var4 + 51 - this.mouseX, var5 + 75 - 50 - this.mouseY, this.field_22534.field_3805);
    }

    public static void renderEntity(int var0, int var1, int var2, float var3, float var4, LivingEntity var5) {
        GL11.glEnable(2903);
        GL11.glPushMatrix();
        GL11.glTranslatef(var0, var1, 50.0F);
        GL11.glScalef(-var2, var2, var2);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        float var6 = var5.bodyYaw;
        float var7 = var5.yaw;
        float var8 = var5.pitch;
        float var9 = var5.prevHeadYaw;
        float var10 = var5.headYaw;
        GL11.glRotatef(135.0F, 0.0F, 1.0F, 0.0F);
        DiffuseLighting.enableNormally();
        GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-((float)Math.atan(var4 / 40.0F)) * 20.0F, 1.0F, 0.0F, 0.0F);
        var5.bodyYaw = (float)Math.atan(var3 / 40.0F) * 20.0F;
        var5.yaw = (float)Math.atan(var3 / 40.0F) * 40.0F;
        var5.pitch = -((float)Math.atan(var4 / 40.0F)) * 20.0F;
        var5.headYaw = var5.yaw;
        var5.prevHeadYaw = var5.yaw;
        GL11.glTranslatef(0.0F, var5.heightOffset, 0.0F);
        EntityRenderDispatcher.INSTANCE.yaw = 180.0F;
        EntityRenderDispatcher.INSTANCE.render(var5, 0.0, 0.0, 0.0, 0.0F, 1.0F);
        var5.bodyYaw = var6;
        var5.yaw = var7;
        var5.pitch = var8;
        var5.prevHeadYaw = var9;
        var5.headYaw = var10;
        GL11.glPopMatrix();
        DiffuseLighting.disable();
        GL11.glDisable(32826);
        GLX.gl13ActiveTexture(GLX.lightmapTextureUnit);
        GL11.glDisable(3553);
        GLX.gl13ActiveTexture(GLX.textureUnit);
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == 0) {
            this.field_22534.setScreen(new AchievementsScreen(this, this.field_22534.field_3805.method_6844()));
        }

        if (var1.id == 1) {
            this.field_22534.setScreen(new StatsScreen(this, this.field_22534.field_3805.method_6844()));
        }
    }
}

