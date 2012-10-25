package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GLX;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.AchievementsScreen;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.CommonI18n;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SurvivalInventoryScreen extends InventoryScreen {
    private float mouseX;
    private float mouseY;

    public SurvivalInventoryScreen(PlayerEntity var1) {
        super(var1.playerScreenHandler);
        this.passEvents = true;
        var1.incrementStat(AchievementsAndCriterions.TAKING_INVENTORY, 1);
    }

    @Override
    public void tick() {
        if (this.mc.interactionManager.hasCreativeInventory()) {
            this.mc.openScreen(new CreativeInventoryScreen(this.mc.playerEntity));
        }
    }

    @Override
    public void init() {
        this.buttons.clear();
        if (this.mc.interactionManager.hasCreativeInventory()) {
            this.mc.openScreen(new CreativeInventoryScreen(this.mc.playerEntity));
        } else {
            super.init();
        }
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.textRenderer.method_4247(CommonI18n.translate("container.crafting"), 86, 16, 4210752);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        this.mouseX = var1;
        this.mouseY = var2;
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        int var4 = this.mc.textureManager.getTextureFromPath("/gui/inventory.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.bindTexture(var4);
        int var5 = this.x;
        int var6 = this.y;
        this.drawTexture(var5, var6, 0, 0, this.backgroundWidth, this.backgroundHeight);
        method_1159(this.mc, var5 + 51, var6 + 75, 30, var5 + 51 - this.mouseX, var6 + 75 - 50 - this.mouseY);
    }

    public static void method_1159(Minecraft var0, int var1, int var2, int var3, float var4, float var5) {
        GL11.glEnable(2903);
        GL11.glPushMatrix();
        GL11.glTranslatef(var1, var2, 50.0F);
        GL11.glScalef(-var3, var3, var3);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        float var6 = var0.playerEntity.field_3313;
        float var7 = var0.playerEntity.yaw;
        float var8 = var0.playerEntity.pitch;
        GL11.glRotatef(135.0F, 0.0F, 1.0F, 0.0F);
        DiffuseLighting.enableNormally();
        GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-((float)Math.atan(var5 / 40.0F)) * 20.0F, 1.0F, 0.0F, 0.0F);
        var0.playerEntity.field_3313 = (float)Math.atan(var4 / 40.0F) * 20.0F;
        var0.playerEntity.yaw = (float)Math.atan(var4 / 40.0F) * 40.0F;
        var0.playerEntity.pitch = -((float)Math.atan(var5 / 40.0F)) * 20.0F;
        var0.playerEntity.field_3315 = var0.playerEntity.yaw;
        GL11.glTranslatef(0.0F, var0.playerEntity.heightOffset, 0.0F);
        EntityRenderDispatcher.INSTANCE.yaw = 180.0F;
        EntityRenderDispatcher.INSTANCE.render(var0.playerEntity, 0.0, 0.0, 0.0, 0.0F, 1.0F);
        var0.playerEntity.field_3313 = var6;
        var0.playerEntity.yaw = var7;
        var0.playerEntity.pitch = var8;
        GL11.glPopMatrix();
        DiffuseLighting.disable();
        GL11.glDisable(32826);
        GLX.gl13ActiveTexture(GLX.lightmapTextureUnit);
        GL11.glDisable(3553);
        GLX.gl13ActiveTexture(GLX.textureUnit);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.mc.openScreen(new AchievementsScreen(this.mc.statHandler));
        }

        if (var1.id == 1) {
            this.mc.openScreen(new StatsScreen(this, this.mc.statHandler));
        }
    }
}

