package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.StatsScreen;
import net.minecraft.client.gui.screen.menu.AchievementsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.stat.achievement.Achievements;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SurvivalInventoryScreen extends PlayerInventoryScreen {
    private float mouseX;
    private float mouseY;

    public SurvivalInventoryScreen(PlayerEntity var1) {
        super(var1.playerMenu);
        this.passEvents = true;
        var1.incrementStat(Achievements.OPEN_INVENTORY, 1);
    }

    @Override
    public void tick() {
        if (this.minecraft.interactionManager.hasCreativeInventory()) {
            this.minecraft.openScreen(new CreativeInventoryScreen(this.minecraft.player));
        }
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
        int var4 = this.minecraft.textureManager.load("/gui/inventory.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.textureManager.bind(var4);
        int var5 = this.x;
        int var6 = this.y;
        this.drawTexture(var5, var6, 0, 0, this.backgroundWidth, this.backgroundHeight);
        renderEntity(this.minecraft, var5 + 51, var6 + 75, 30, var5 + 51 - this.mouseX, var6 + 75 - 50 - this.mouseY);
    }

    public static void renderEntity(Minecraft var0, int var1, int var2, int var3, float var4, float var5) {
        GL11.glEnable(2903);
        GL11.glPushMatrix();
        GL11.glTranslatef(var1, var2, 50.0F);
        GL11.glScalef(-var3, var3, var3);
        GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        float var6 = var0.player.bodyYaw;
        float var7 = var0.player.yaw;
        float var8 = var0.player.pitch;
        GL11.glRotatef(135.0F, 0.0F, 1.0F, 0.0F);
        Lighting.turnOn();
        GL11.glRotatef(-135.0F, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-((float)Math.atan(var5 / 40.0F)) * 20.0F, 1.0F, 0.0F, 0.0F);
        var0.player.bodyYaw = (float)Math.atan(var4 / 40.0F) * 20.0F;
        var0.player.yaw = (float)Math.atan(var4 / 40.0F) * 40.0F;
        var0.player.pitch = -((float)Math.atan(var5 / 40.0F)) * 20.0F;
        var0.player.headYaw = var0.player.yaw;
        GL11.glTranslatef(0.0F, var0.player.eyeHeight, 0.0F);
        EntityRenderDispatcher.INSTANCE.cameraYaw = 180.0F;
        EntityRenderDispatcher.INSTANCE.render(var0.player, 0.0, 0.0, 0.0, 0.0F, 1.0F);
        var0.player.bodyYaw = var6;
        var0.player.yaw = var7;
        var0.player.pitch = var8;
        GL11.glPopMatrix();
        Lighting.turnOff();
        GL11.glDisable(32826);
        GLX.activeTexture(GLX.GL_TEXTURE1);
        GL11.glDisable(3553);
        GLX.activeTexture(GLX.GL_TEXTURE0);
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.minecraft.openScreen(new AchievementsScreen(this.minecraft.stats));
        }

        if (var1.id == 1) {
            this.minecraft.openScreen(new StatsScreen(this, this.minecraft.stats));
        }
    }
}

