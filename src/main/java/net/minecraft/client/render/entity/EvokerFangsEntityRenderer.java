package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.client.render.entity.model.EvokerFangsEntityModel;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.mob.EvokerFangsEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class EvokerFangsEntityRenderer extends EntityRenderer<EvokerFangsEntity> {
    private static final Identifier SKIN = new Identifier("textures/entity/illager/evoker_fangs.png");
    private final EvokerFangsEntityModel<EvokerFangsEntity> model = new EvokerFangsEntityModel<>();

    public EvokerFangsEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void method_3962(EvokerFangsEntity evokerFangsEntity, double d, double e, double f, float g, float h, class_4587 lvt10, class_4597 lvt11) {
        float i = evokerFangsEntity.getAnimationProgress(h);
        if (i != 0.0F) {
            float j = 2.0F;
            if (i > 0.9F) {
                j = (float)(j * ((1.0 - i) / 0.1F));
            }

            lvt10.method_22903();
            lvt10.method_22907(Vector3f.field_20705.method_23214(90.0F - evokerFangsEntity.yaw, true));
            lvt10.method_22905(-j, -j, j);
            float k = 0.03125F;
            lvt10.method_22904(0.0, -0.626F, 0.0);
            int l = evokerFangsEntity.getLightmapCoordinates();
            class_4588 lvt16 = lvt11.getBuffer(BlockRenderLayer.method_23017(SKIN));
            class_4608.method_23211(lvt16);
            this.model.setAngles(evokerFangsEntity, i, 0.0F, 0.0F, evokerFangsEntity.yaw, evokerFangsEntity.pitch, 0.03125F);
            this.model.method_22957(lvt10, lvt16, l);
            lvt16.method_22923();
            lvt10.method_22909();
            super.render(evokerFangsEntity, d, e, f, g, h, lvt10, lvt11);
        }
    }

    public Identifier method_3963(EvokerFangsEntity evokerFangsEntity) {
        return SKIN;
    }
}

