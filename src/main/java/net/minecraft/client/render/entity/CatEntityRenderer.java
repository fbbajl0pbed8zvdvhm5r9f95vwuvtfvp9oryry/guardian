package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class CatEntityRenderer extends MobEntityRenderer {
    private static final Identifier BLACK_CAT = new Identifier("textures/entity/cat/black.png");
    private static final Identifier OCELOT = new Identifier("textures/entity/cat/ocelot.png");
    private static final Identifier RED_CAT = new Identifier("textures/entity/cat/red.png");
    private static final Identifier SIAMESE_CAT = new Identifier("textures/entity/cat/siamese.png");

    public CatEntityRenderer(EntityModel var1, float var2) {
        super(var1, var2);
    }

    public void render(OcelotEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(OcelotEntity var1) {
        switch (var1.getCatVariant()) {
            case 0:
            default:
                return OCELOT;
            case 1:
                return BLACK_CAT;
            case 2:
                return RED_CAT;
            case 3:
                return SIAMESE_CAT;
        }
    }

    protected void scale(OcelotEntity var1, float var2) {
        super.scale(var1, var2);
        if (var1.isTamed()) {
            GL11.glScalef(0.8F, 0.8F, 0.8F);
        }
    }
}

