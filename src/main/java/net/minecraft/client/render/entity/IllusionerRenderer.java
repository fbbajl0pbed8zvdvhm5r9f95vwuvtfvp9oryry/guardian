package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.EntityRenderLayerParent;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.entity.IllagerModel;
import net.minecraft.entity.living.mob.monster.illager.IllusionerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_39814277;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class IllusionerRenderer extends C_39814277<IllusionerEntity> {
    private static final Identifier ILLUSIONER_LOCATION = new Identifier("textures/entity/illager/illusioner.png");

    public IllusionerRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new IllagerModel<>(0.0F, 0.0F, 64, 64), 0.5F);
        this.addLayer(new ItemInHandLayer<IllusionerEntity, IllagerModel<IllusionerEntity>>(this) {
            public void render(IllusionerEntity illusionerEntity, float f, float g, float h, float i, float j, float k, float l) {
                if (illusionerEntity.isCastingSpell() || illusionerEntity.isAggressive()) {
                    super.render(illusionerEntity, f, g, h, i, j, k, l);
                }
            }
        });
        this.model.getHat().visible = true;
    }

    protected Identifier getTextureLocation(IllusionerEntity illusionerEntity) {
        return ILLUSIONER_LOCATION;
    }

    public void render(IllusionerEntity illusionerEntity, double d, double e, double f, float g, float h) {
        if (illusionerEntity.isInvisible()) {
            Vec3d[] vec3ds = illusionerEntity.getMirrorCopyOffsets(h);
            float i = this.getBob(illusionerEntity, h);

            for (int j = 0; j < vec3ds.length; j++) {
                super.render(
                    illusionerEntity,
                    d + vec3ds[j].x + MathHelper.cos(j + i * 0.5F) * 0.025,
                    e + vec3ds[j].y + MathHelper.cos(j + i * 0.75F) * 0.0125,
                    f + vec3ds[j].z + MathHelper.cos(j + i * 0.7F) * 0.025,
                    g,
                    h
                );
            }
        } else {
            super.render(illusionerEntity, d, e, f, g, h);
        }
    }

    protected boolean shouldRender(IllusionerEntity illusionerEntity) {
        return true;
    }
}

