package net.minecraft.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.stat.achievement.AchievementStat;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ToastGui extends GuiElement {
    private static final Identifier BACKGROUND_LOCATION = new Identifier("textures/gui/achievement/achievement_background.png");
    private Minecraft minecraft;
    private int width;
    private int height;
    private String title;
    private String description;
    private AchievementStat achievement;
    private long startTime;
    private ItemRenderer itemRenderer;
    private boolean tutorial;

    public ToastGui(Minecraft var1) {
        this.minecraft = var1;
        this.itemRenderer = new ItemRenderer();
    }

    public void set(AchievementStat var1) {
        this.title = I18n.translate("achievement.get");
        this.description = var1.getDecoratedName().getString();
        this.startTime = Minecraft.getTime();
        this.achievement = var1;
        this.tutorial = false;
    }

    public void setTutorial(AchievementStat var1) {
        this.title = var1.getDecoratedName().getString();
        this.description = var1.getDescription();
        this.startTime = Minecraft.getTime() + 2500L;
        this.achievement = var1;
        this.tutorial = true;
    }

    private void setupToastsState() {
        GL11.glViewport(0, 0, this.minecraft.width, this.minecraft.height);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        this.width = this.minecraft.width;
        this.height = this.minecraft.height;
        Window var1 = new Window(this.minecraft.options, this.minecraft.width, this.minecraft.height);
        this.width = var1.getWidth();
        this.height = var1.getHeight();
        GL11.glClear(256);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, this.width, this.height, 0.0, 1000.0, 3000.0);
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
    }

    public void render() {
        if (this.achievement != null && this.startTime != 0L && Minecraft.getInstance().player != null) {
            double var1 = (Minecraft.getTime() - this.startTime) / 3000.0;
            if (!this.tutorial) {
                if (var1 < 0.0 || var1 > 1.0) {
                    this.startTime = 0L;
                    return;
                }
            } else if (var1 > 0.5) {
                var1 = 0.5;
            }

            this.setupToastsState();
            GL11.glDisable(2929);
            GL11.glDepthMask(false);
            double var3 = var1 * 2.0;
            if (var3 > 1.0) {
                var3 = 2.0 - var3;
            }

            var3 *= 4.0;
            var3 = 1.0 - var3;
            if (var3 < 0.0) {
                var3 = 0.0;
            }

            var3 *= var3;
            var3 *= var3;
            int var5 = this.width - 160;
            int var6 = 0 - (int)(var3 * 36.0);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3553);
            this.minecraft.getTextureManager().bind(BACKGROUND_LOCATION);
            GL11.glDisable(2896);
            this.drawTexture(var5, var6, 96, 202, 160, 32);
            if (this.tutorial) {
                this.minecraft.textRenderer.splitAndDraw(this.description, var5 + 30, var6 + 7, 120, -1);
            } else {
                this.minecraft.textRenderer.draw(this.title, var5 + 30, var6 + 7, -256);
                this.minecraft.textRenderer.draw(this.description, var5 + 30, var6 + 18, -1);
            }

            Lighting.turnOnGui();
            GL11.glDisable(2896);
            GL11.glEnable(32826);
            GL11.glEnable(2903);
            GL11.glEnable(2896);
            this.itemRenderer
                .renderGuiItemWithEnchantmentGlint(this.minecraft.textRenderer, this.minecraft.getTextureManager(), this.achievement.icon, var5 + 8, var6 + 8);
            GL11.glDisable(2896);
            GL11.glDepthMask(true);
            GL11.glEnable(2929);
        }
    }

    public void clear() {
        this.achievement = null;
        this.startTime = 0L;
    }
}

