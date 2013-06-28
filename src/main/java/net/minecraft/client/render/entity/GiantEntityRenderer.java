package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.mob.GiantEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class GiantEntityRenderer extends MobEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/zombie/zombie.png");
    private float scale;

    public GiantEntityRenderer(EntityModel var1, float var2, float var3) {
        super(var1, var2 * var3);
        this.scale = var3;
    }

    protected void scale(GiantEntity var1, float var2) {
        GL11.glScalef(this.scale, this.scale, this.scale);
    }

    protected Identifier getTexture(GiantEntity var1) {
        return TEXTURE;
    }
}

