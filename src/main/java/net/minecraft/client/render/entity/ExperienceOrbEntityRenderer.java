package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.client.util.math.Matrix4f;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class ExperienceOrbEntityRenderer extends EntityRenderer<ExperienceOrbEntity> {
    private static final Identifier SKIN = new Identifier("textures/entity/experience_orb.png");

    public ExperienceOrbEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
        this.field_4673 = 0.15F;
        this.field_4672 = 0.75F;
    }

    public void method_3966(ExperienceOrbEntity experienceOrbEntity, double d, double e, double f, float g, float h, class_4587 lvt10, class_4597 lvt11) {
        lvt10.method_22903();
        int i = experienceOrbEntity.getOrbSize();
        float j = (i % 4 * 16 + 0) / 64.0F;
        float k = (i % 4 * 16 + 16) / 64.0F;
        float l = (i / 4 * 16 + 0) / 64.0F;
        float m = (i / 4 * 16 + 16) / 64.0F;
        float n = 1.0F;
        float o = 0.5F;
        float p = 0.25F;
        float q = 255.0F;
        float r = (experienceOrbEntity.renderTicks + h) / 2.0F;
        int s = (int)((MathHelper.sin(r + 0.0F) + 1.0F) * 0.5F * 255.0F);
        int t = 255;
        int u = (int)((MathHelper.sin(r + (float) (Math.PI * 4.0 / 3.0)) + 1.0F) * 0.1F * 255.0F);
        lvt10.method_22904(0.0, 0.1F, 0.0);
        lvt10.method_22907(Vector3f.field_20705.method_23214(180.0F - this.renderManager.cameraYaw, true));
        lvt10.method_22907(
            Vector3f.field_20703.method_23214((this.renderManager.gameOptions.perspective == 2 ? -1 : 1) * -this.renderManager.cameraPitch, true)
        );
        float v = 0.3F;
        lvt10.method_22905(0.3F, 0.3F, 0.3F);
        int w = experienceOrbEntity.getLightmapCoordinates();
        class_4588 lvt27 = lvt11.getBuffer(BlockRenderLayer.method_23017(SKIN));
        class_4608.method_23211(lvt27);
        Matrix4f matrix4f = lvt10.method_22910();
        method_23171(lvt27, matrix4f, -0.5F, -0.25F, s, 255, u, j, m, w);
        method_23171(lvt27, matrix4f, 0.5F, -0.25F, s, 255, u, k, m, w);
        method_23171(lvt27, matrix4f, 0.5F, 0.75F, s, 255, u, k, l, w);
        method_23171(lvt27, matrix4f, -0.5F, 0.75F, s, 255, u, j, l, w);
        lvt27.method_22923();
        lvt10.method_22909();
        super.render(experienceOrbEntity, d, e, f, g, h, lvt10, lvt11);
    }

    private static void method_23171(class_4588 lvt0, Matrix4f matrix4f, float f, float g, int i, int j, int k, float h, float l, int m) {
        lvt0.method_22918(matrix4f, f, g, 0.0F).color(i, j, k, 128).texture(h, l).method_22916(m).method_22914(0.0F, 1.0F, 0.0F).next();
    }

    public Identifier method_3967(ExperienceOrbEntity experienceOrbEntity) {
        return SKIN;
    }
}

