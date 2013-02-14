package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.block.entity.EnderCrystalModel;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class EnderCrystalRenderer extends EntityRenderer<EnderCrystalEntity> {
    private int version = -1;
    private Model model;

    public EnderCrystalRenderer() {
        this.shadowSize = 0.5F;
    }

    public void render(EnderCrystalEntity var1, double var2, double var4, double var6, float var8, float var9) {
        if (this.version != 1) {
            this.model = new EnderCrystalModel(0.0F, true);
            this.version = 1;
        }

        float var10 = var1.renderTicks + var9;
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        this.bindTexture("/mob/enderdragon/crystal.png");
        float var11 = MathHelper.sin(var10 * 0.2F) / 2.0F + 0.5F;
        var11 = var11 * var11 + var11;
        this.model.render(var1, 0.0F, var10 * 3.0F, var11 * 0.2F, 0.0F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
    }
}

