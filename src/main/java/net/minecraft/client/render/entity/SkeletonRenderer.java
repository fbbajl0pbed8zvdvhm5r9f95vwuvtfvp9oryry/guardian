package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.entity.SkeletonModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SkeletonRenderer extends UndeadMobRenderer {
    private static final Identifier SKELETON_LOCATION = new Identifier("textures/entity/skeleton/skeleton.png");
    private static final Identifier WITHER_SKELETON_LOCATION = new Identifier("textures/entity/skeleton/wither_skeleton.png");

    public SkeletonRenderer(EntityRenderDispatcher var1) {
        super(var1, new SkeletonModel(), 0.5F);
        this.addLayer(new ItemInHandLayer(this));
        this.addLayer(new SkeletonRenderer__40964868(this, this));
    }

    protected void applyScale(SkeletonEntity var1, float var2) {
        if (var1.getType() == 1) {
            GL11.glScalef(1.2F, 1.2F, 1.2F);
        }
    }

    @Override
    public void glTranslate() {
        GL11.glTranslatef(0.09375F, 0.1875F, 0.0F);
    }

    protected Identifier getTextureLocation(SkeletonEntity var1) {
        return var1.getType() == 1 ? WITHER_SKELETON_LOCATION : SKELETON_LOCATION;
    }
}

