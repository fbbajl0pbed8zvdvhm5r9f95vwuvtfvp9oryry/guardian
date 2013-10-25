package net.minecraft.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Achievement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.util.Window;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class AchievementNotification extends DrawableHelper {
    private static final Identifier ACHIEVEMENT_BACKGROUND = new Identifier("textures/gui/achievement/achievement_background.png");
    private MinecraftClient client;
    private int width;
    private int height;
    private String title;
    private String name;
    private Achievement achievement;
    private long time;
    private ItemRenderer itemRenderer;
    private boolean permanent;

    public AchievementNotification(MinecraftClient var1) {
        this.client = var1;
        this.itemRenderer = new ItemRenderer();
    }

    public void display(Achievement var1) {
        this.title = I18n.translate("achievement.get");
        this.name = var1.getText().asUnformattedString();
        this.time = MinecraftClient.getTime();
        this.achievement = var1;
        this.permanent = false;
    }

    public void displayRaw(Achievement var1) {
        this.title = var1.getText().asUnformattedString();
        this.name = var1.getDescription();
        this.time = MinecraftClient.getTime() + 2500L;
        this.achievement = var1;
        this.permanent = true;
    }

    private void render() {
        GL11.glViewport(0, 0, this.client.width, this.client.height);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        this.width = this.client.width;
        this.height = this.client.height;
        Window var1 = new Window(this.client.options, this.client.width, this.client.height);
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

    public void tick() {
        if (this.achievement != null && this.time != 0L && MinecraftClient.getInstance().field_3805 != null) {
            double var1 = (MinecraftClient.getTime() - this.time) / 3000.0;
            if (!this.permanent) {
                if (var1 < 0.0 || var1 > 1.0) {
                    this.time = 0L;
                    return;
                }
            } else if (var1 > 0.5) {
                var1 = 0.5;
            }

            this.render();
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
            this.client.getTextureManager().bindTexture(ACHIEVEMENT_BACKGROUND);
            GL11.glDisable(2896);
            this.method_21883(var5, var6, 96, 202, 160, 32);
            if (this.permanent) {
                this.client.textRenderer.drawTrimmed(this.name, var5 + 30, var6 + 7, 120, -1);
            } else {
                this.client.textRenderer.draw(this.title, var5 + 30, var6 + 7, -256);
                this.client.textRenderer.draw(this.name, var5 + 30, var6 + 18, -1);
            }

            DiffuseLighting.enable();
            GL11.glDisable(2896);
            GL11.glEnable(32826);
            GL11.glEnable(2903);
            GL11.glEnable(2896);
            this.itemRenderer.method_6920(this.client.textRenderer, this.client.getTextureManager(), this.achievement.logo, var5 + 8, var6 + 8);
            GL11.glDisable(2896);
            GL11.glDepthMask(true);
            GL11.glEnable(2929);
        }
    }

    public void reset() {
        this.achievement = null;
        this.time = 0L;
    }
}

