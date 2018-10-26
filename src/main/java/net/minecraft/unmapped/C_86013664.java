package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.MobRenderer;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class C_86013664 extends MobRenderer<MonsterEntity> {
    private static final Identifier f_97727819 = new Identifier("textures/entity/illager/pillager.png");

    public C_86013664(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new C_93874797(0.0F, 0.0F, 64, 64), 0.5F);
        this.addLayer(new ItemInHandLayer(this) {
            @Override
            protected void translateArm(Arm arm) {
                ((C_93874797)this.parent.getModel()).getArmModel(arm).transform(0.0625F);
            }
        });
    }

    protected Identifier getTextureLocation(MonsterEntity monsterEntity) {
        return f_97727819;
    }

    protected void applyScale(MonsterEntity monsterEntity, float f) {
        float g = 0.9375F;
        GlStateManager.m_77345436(0.9375F, 0.9375F, 0.9375F);
    }
}

