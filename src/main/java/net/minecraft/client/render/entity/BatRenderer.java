package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.BatModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BatRenderer extends MobRenderer {
    private static final Identifier BAT_LOCATION = new Identifier("textures/entity/bat.png");
    private int handModel = ((BatModel)this.model).maxHands();

    public BatRenderer() {
        super(new BatModel(), 0.25F);
    }

    public void render(BatEntity var1, double var2, double var4, double var6, float var8, float var9) {
        int var10 = ((BatModel)this.model).maxHands();
        if (var10 != this.handModel) {
            this.handModel = var10;
            this.model = new BatModel();
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(BatEntity var1) {
        return BAT_LOCATION;
    }

    protected void applyScale(BatEntity var1, float var2) {
        GL11.glScalef(0.35F, 0.35F, 0.35F);
    }

    protected void applyTranslation(BatEntity var1, double var2, double var4, double var6) {
        super.applyTranslation(var1, var2, var4, var6);
    }

    protected void applyRotation(BatEntity var1, float var2, float var3, float var4) {
        if (!var1.isRoosting()) {
            GL11.glTranslatef(0.0F, MathHelper.cos(var2 * 0.3F) * 0.1F, 0.0F);
        } else {
            GL11.glTranslatef(0.0F, -0.1F, 0.0F);
        }

        super.applyRotation(var1, var2, var3, var4);
    }
}

