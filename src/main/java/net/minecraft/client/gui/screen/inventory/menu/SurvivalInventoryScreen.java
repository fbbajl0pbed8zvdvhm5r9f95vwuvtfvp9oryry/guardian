package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.screen.menu.AchievementsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;

@Environment(EnvType.CLIENT)
public class SurvivalInventoryScreen extends PlayerInventoryScreen {
    private float mouseX;
    private float mouseY;

    public SurvivalInventoryScreen(PlayerEntity var1) {
        super(var1.playerMenu);
        this.passEvents = true;
    }

    @Override
    public void tick() {
        if (this.minecraft.interactionManager.hasCreativeInventory()) {
            this.minecraft.openScreen(new CreativeInventoryScreen(this.minecraft.player));
        }

        this.checkStatusEffects();
    }

    @Override
    public void init() {
        this.buttons.clear();
        if (this.minecraft.interactionManager.hasCreativeInventory()) {
            this.minecraft.openScreen(new CreativeInventoryScreen(this.minecraft.player));
        } else {
            super.init();
        }
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        this.textRenderer.draw(I18n.translate("container.crafting"), 86, 16, 4210752);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        this.mouseX = var1;
        this.mouseY = var2;
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int var4 = this.x;
        int var5 = this.y;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        renderEntity(var4 + 51, var5 + 75, 30, var4 + 51 - this.mouseX, var5 + 75 - 50 - this.mouseY, this.minecraft.player);
    }

    public static void renderEntity(int var0, int var1, int var2, float var3, float var4, LivingEntity var5) {
        GlStateManager.enableColorMaterial();
        GlStateManager.pushMatrix();
        GlStateManager.translatef(var0, var1, 50.0F);
        GlStateManager.scalef(-var2, var2, var2);
        GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
        float var6 = var5.bodyYaw;
        float var7 = var5.yaw;
        float var8 = var5.pitch;
        float var9 = var5.lastHeadYaw;
        float var10 = var5.headYaw;
        GlStateManager.rotatef(135.0F, 0.0F, 1.0F, 0.0F);
        Lighting.turnOn();
        GlStateManager.rotatef(-135.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(-((float)Math.atan(var4 / 40.0F)) * 20.0F, 1.0F, 0.0F, 0.0F);
        var5.bodyYaw = (float)Math.atan(var3 / 40.0F) * 20.0F;
        var5.yaw = (float)Math.atan(var3 / 40.0F) * 40.0F;
        var5.pitch = -((float)Math.atan(var4 / 40.0F)) * 20.0F;
        var5.headYaw = var5.yaw;
        var5.lastHeadYaw = var5.yaw;
        GlStateManager.translatef(0.0F, 0.0F, 0.0F);
        EntityRenderDispatcher var11 = Minecraft.getInstance().getEntityRenderDispatcher();
        var11.setCameraYaw(180.0F);
        var11.setRenderShadow(false);
        var11.render(var5, 0.0, 0.0, 0.0, 0.0F, 1.0F);
        var11.setRenderShadow(true);
        var5.bodyYaw = var6;
        var5.yaw = var7;
        var5.pitch = var8;
        var5.lastHeadYaw = var9;
        var5.headYaw = var10;
        GlStateManager.popMatrix();
        Lighting.turnOff();
        GlStateManager.disableRescaleNormal();
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.minecraft.openScreen(new AchievementsScreen(this, this.minecraft.player.getStats()));
        }

        if (var1.id == 1) {
            this.minecraft.openScreen(new StatsScreen(this, this.minecraft.player.getStats()));
        }
    }
}

