package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.AchievementsScreen;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

@Environment(EnvType.CLIENT)
public class SurvivalInventoryScreen extends InventoryScreen {
    private float mouseX;
    private float mouseY;

    public SurvivalInventoryScreen(PlayerEntity var1) {
        super(var1.playerScreenHandler);
        this.passEvents = true;
    }

    @Override
    public void tick() {
        if (this.client.interactionManager.hasCreativeInventory()) {
            this.client.setScreen(new CreativeInventoryScreen(this.client.player));
        }

        this.applyStatusEffectOffset();
    }

    @Override
    public void init() {
        this.buttons.clear();
        if (this.client.interactionManager.hasCreativeInventory()) {
            this.client.setScreen(new CreativeInventoryScreen(this.client.player));
        } else {
            super.init();
        }
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.textRenderer.draw(I18n.translate("container.crafting"), 86, 16, 4210752);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        this.mouseX = var1;
        this.mouseY = var2;
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(INVENTORY_TEXTURE);
        int var4 = this.x;
        int var5 = this.y;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        renderEntity(var4 + 51, var5 + 75, 30, var4 + 51 - this.mouseX, var5 + 75 - 50 - this.mouseY, this.client.player);
    }

    public static void renderEntity(int var0, int var1, int var2, float var3, float var4, LivingEntity var5) {
        GlStateManager.enableColorMaterial();
        GlStateManager.pushMatrix();
        GlStateManager.translate(var0, var1, 50.0F);
        GlStateManager.scale(-var2, var2, var2);
        GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
        float var6 = var5.bodyYaw;
        float var7 = var5.yaw;
        float var8 = var5.pitch;
        float var9 = var5.prevHeadYaw;
        float var10 = var5.headYaw;
        GlStateManager.rotate(135.0F, 0.0F, 1.0F, 0.0F);
        DiffuseLighting.enableNormally();
        GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-((float)Math.atan(var4 / 40.0F)) * 20.0F, 1.0F, 0.0F, 0.0F);
        var5.bodyYaw = (float)Math.atan(var3 / 40.0F) * 20.0F;
        var5.yaw = (float)Math.atan(var3 / 40.0F) * 40.0F;
        var5.pitch = -((float)Math.atan(var4 / 40.0F)) * 20.0F;
        var5.headYaw = var5.yaw;
        var5.prevHeadYaw = var5.yaw;
        GlStateManager.translate(0.0F, 0.0F, 0.0F);
        EntityRenderDispatcher var11 = MinecraftClient.getInstance().getEntityRenderManager();
        var11.setYaw(180.0F);
        var11.setRenderShadows(false);
        var11.render(var5, 0.0, 0.0, 0.0, 0.0F, 1.0F);
        var11.setRenderShadows(true);
        var5.bodyYaw = var6;
        var5.yaw = var7;
        var5.pitch = var8;
        var5.prevHeadYaw = var9;
        var5.headYaw = var10;
        GlStateManager.popMatrix();
        DiffuseLighting.disable();
        GlStateManager.disableRescaleNormal();
        GlStateManager.activeTexture(GLX.lightmapTextureUnit);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.textureUnit);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.client.setScreen(new AchievementsScreen(this, this.client.player.getStatHandler()));
        }

        if (var1.id == 1) {
            this.client.setScreen(new StatsScreen(this, this.client.player.getStatHandler()));
        }
    }
}

