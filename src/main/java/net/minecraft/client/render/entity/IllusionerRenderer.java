package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.entity.IllagerModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.illager.IllusionerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class IllusionerRenderer extends MobRenderer<MonsterEntity> {
    private static final Identifier ILLUSIONER_LOCATION = new Identifier("textures/entity/illager/illusionist.png");

    public IllusionerRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new IllagerModel(0.0F, 0.0F, 64, 64), 0.5F);
        this.addLayer(new ItemInHandLayer(this) {
            @Override
            public void render(LivingEntity livingEntity, float f, float g, float h, float i, float j, float k, float l) {
                if (((IllusionerEntity)livingEntity).isCastingSpell() || ((IllusionerEntity)livingEntity).isAggressive()) {
                    super.render(livingEntity, f, g, h, i, j, k, l);
                }
            }

            @Override
            protected void translateArm(Arm arm) {
                ((IllagerModel)this.parent.getModel()).getArmModel(arm).transform(0.0625F);
            }
        });
        ((IllagerModel)this.getModel()).getHat().visible = true;
    }

    protected Identifier getTextureLocation(MonsterEntity monsterEntity) {
        return ILLUSIONER_LOCATION;
    }

    protected void applyScale(MonsterEntity monsterEntity, float f) {
        float g = 0.9375F;
        GlStateManager.scalef(0.9375F, 0.9375F, 0.9375F);
    }

    public void render(MonsterEntity monsterEntity, double d, double e, double f, float g, float h) {
        if (monsterEntity.isInvisible()) {
            Vec3d[] vec3ds = ((IllusionerEntity)monsterEntity).getMirrorCopyOffsets(h);
            float i = this.getBob(monsterEntity, h);

            for (int j = 0; j < vec3ds.length; j++) {
                super.render(
                    monsterEntity,
                    d + vec3ds[j].x + MathHelper.cos(j + i * 0.5F) * 0.025,
                    e + vec3ds[j].y + MathHelper.cos(j + i * 0.75F) * 0.0125,
                    f + vec3ds[j].z + MathHelper.cos(j + i * 0.7F) * 0.025,
                    g,
                    h
                );
            }
        } else {
            super.render(monsterEntity, d, e, f, g, h);
        }
    }

    public void renderNameTag(MonsterEntity monsterEntity, double d, double e, double f) {
        super.renderNameTag(monsterEntity, d, e, f);
    }

    protected boolean shouldRender(MonsterEntity monsterEntity) {
        return true;
    }
}

