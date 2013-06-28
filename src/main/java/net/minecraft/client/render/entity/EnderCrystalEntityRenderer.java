package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EnderCrystalEntityModel;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.EndCrystalEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class EnderCrystalEntityRenderer extends EntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/endercrystal/endercrystal.png");
    private EntityModel model;

    public EnderCrystalEntityRenderer() {
        this.shadowSize = 0.5F;
        this.model = new EnderCrystalEntityModel(0.0F, true);
    }

    public void render(EndCrystalEntity var1, double var2, double var4, double var6, float var8, float var9) {
        float var10 = var1.endCrystalAge + var9;
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        this.bindTexture(TEXTURE);
        float var11 = MathHelper.sin(var10 * 0.2F) / 2.0F + 0.5F;
        var11 = var11 * var11 + var11;
        this.model.render(var1, 0.0F, var10 * 3.0F, var11 * 0.2F, 0.0F, 0.0F, 0.0625F);
        GL11.glPopMatrix();
    }

    protected Identifier getTexture(EndCrystalEntity var1) {
        return TEXTURE;
    }
}

