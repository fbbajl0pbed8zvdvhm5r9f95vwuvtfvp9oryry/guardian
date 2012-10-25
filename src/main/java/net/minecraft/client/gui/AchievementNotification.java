package net.minecraft.client.gui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.Achievement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.util.Window;
import net.minecraft.util.CommonI18n;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class AchievementNotification extends DrawableHelper {
    private Minecraft field_1299;
    private int width;
    private int height;
    private String title;
    private String name;
    private Achievement achievement;
    private long time;
    private ItemRenderer itemRenderer;
    private boolean permanent;

    public AchievementNotification(Minecraft var1) {
        this.field_1299 = var1;
        this.itemRenderer = new ItemRenderer();
    }

    public void method_1092(Achievement var1) {
        this.title = CommonI18n.translate("achievement.get");
        this.name = CommonI18n.translate(var1.getStringId());
        this.time = Minecraft.getTime();
        this.achievement = var1;
        this.permanent = false;
    }

    public void method_1094(Achievement var1) {
        this.title = CommonI18n.translate(var1.getStringId());
        this.name = var1.getDescription();
        this.time = Minecraft.getTime() - 2500L;
        this.achievement = var1;
        this.permanent = true;
    }

    private void render() {
        GL11.glViewport(0, 0, this.field_1299.width, this.field_1299.height);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        this.width = this.field_1299.width;
        this.height = this.field_1299.height;
        Window var1 = new Window(this.field_1299.options, this.field_1299.width, this.field_1299.height);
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
        if (this.achievement != null && this.time != 0L) {
            double var1 = (Minecraft.getTime() - this.time) / 3000.0;
            if (this.permanent || !(var1 < 0.0) && !(var1 > 1.0)) {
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
                int var7 = this.field_1299.textureManager.getTextureFromPath("/achievement/bg.png");
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glEnable(3553);
                GL11.glBindTexture(3553, var7);
                GL11.glDisable(2896);
                this.drawTexture(var5, var6, 96, 202, 160, 32);
                if (this.permanent) {
                    this.field_1299.textRenderer.drawTrimmed(this.name, var5 + 30, var6 + 7, 120, -1);
                } else {
                    this.field_1299.textRenderer.method_4247(this.title, var5 + 30, var6 + 7, -256);
                    this.field_1299.textRenderer.method_4247(this.name, var5 + 30, var6 + 18, -1);
                }

                DiffuseLighting.enable();
                GL11.glDisable(2896);
                GL11.glEnable(32826);
                GL11.glEnable(2903);
                GL11.glEnable(2896);
                this.itemRenderer.method_4336(this.field_1299.textRenderer, this.field_1299.textureManager, this.achievement.logo, var5 + 8, var6 + 8);
                GL11.glDisable(2896);
                GL11.glDepthMask(true);
                GL11.glEnable(2929);
            } else {
                this.time = 0L;
            }
        }
    }
}

