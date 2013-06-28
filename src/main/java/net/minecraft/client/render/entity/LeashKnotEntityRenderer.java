package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.LeashEntityModel;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class LeashKnotEntityRenderer extends EntityRenderer {
    private static final Identifier field_6500 = new Identifier("textures/entity/lead_knot.png");
    private LeashEntityModel field_6501 = new LeashEntityModel();

    public void render(LeashKnotEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glDisable(2884);
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        float var10 = 0.0625F;
        GL11.glEnable(32826);
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        GL11.glEnable(3008);
        this.method_5746(var1);
        this.field_6501.render(var1, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, var10);
        GL11.glPopMatrix();
    }

    protected Identifier getTexture(LeashKnotEntity var1) {
        return field_6500;
    }
}

