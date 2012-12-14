package net.minecraft.client.gui;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ParticlesGui extends GuiElement {
    private List particles = new ArrayList();
    private Minecraft minecraft;

    public ParticlesGui(Minecraft var1) {
        this.minecraft = var1;
    }

    public void tick() {
        for (int var1 = 0; var1 < this.particles.size(); var1++) {
            GuiParticle var2 = (GuiParticle)this.particles.get(var1);
            var2.tickColor();
            var2.tickPosition(this);
            if (var2.removed) {
                this.particles.remove(var1--);
            }
        }
    }

    public void render(float var1) {
        this.minecraft.textureManager.bind(this.minecraft.textureManager.load("/gui/particles.png"));

        for (int var2 = 0; var2 < this.particles.size(); var2++) {
            GuiParticle var3 = (GuiParticle)this.particles.get(var2);
            int var4 = (int)(var3.lastX + (var3.x - var3.lastX) * var1 - 4.0);
            int var5 = (int)(var3.lastY + (var3.y - var3.lastY) * var1 - 4.0);
            float var6 = (float)(var3.lastA + (var3.a - var3.lastA) * var1);
            float var7 = (float)(var3.lastR + (var3.r - var3.lastR) * var1);
            float var8 = (float)(var3.lastG + (var3.g - var3.lastG) * var1);
            float var9 = (float)(var3.lastB + (var3.b - var3.lastB) * var1);
            GL11.glColor4f(var7, var8, var9, var6);
            this.drawTexture(var4, var5, 40, 0, 8, 8);
        }
    }
}

