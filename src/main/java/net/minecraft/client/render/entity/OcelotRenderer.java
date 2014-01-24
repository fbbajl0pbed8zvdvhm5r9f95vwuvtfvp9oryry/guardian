package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class OcelotRenderer extends MobRenderer {
    private static final Identifier BLACK_CAT_LOCATION = new Identifier("textures/entity/cat/black.png");
    private static final Identifier OCELOT_LOCATION = new Identifier("textures/entity/cat/ocelot.png");
    private static final Identifier RED_CAT_LOCATION = new Identifier("textures/entity/cat/red.png");
    private static final Identifier SIAMESE_CAT_LOCATION = new Identifier("textures/entity/cat/siamese.png");

    public OcelotRenderer(Model var1, float var2) {
        super(var1, var2);
    }

    public void render(OcelotEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(OcelotEntity var1) {
        switch (var1.getVariant()) {
            case 0:
            default:
                return OCELOT_LOCATION;
            case 1:
                return BLACK_CAT_LOCATION;
            case 2:
                return RED_CAT_LOCATION;
            case 3:
                return SIAMESE_CAT_LOCATION;
        }
    }

    protected void applyScale(OcelotEntity var1, float var2) {
        super.applyScale(var1, var2);
        if (var1.isTamed()) {
            GL11.glScalef(0.8F, 0.8F, 0.8F);
        }
    }
}

