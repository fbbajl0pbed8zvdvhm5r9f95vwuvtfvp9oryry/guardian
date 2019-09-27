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
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public abstract class ProjectileEntityRenderer<T extends ProjectileEntity> extends EntityRenderer<T> {
    public ProjectileEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void method_3875(T projectileEntity, double d, double e, double f, float g, float h, class_4587 lvt10, class_4597 lvt11) {
        lvt10.method_22903();
        lvt10.method_22907(Vector3f.field_20705.method_23214(MathHelper.lerp(h, projectileEntity.prevYaw, projectileEntity.yaw) - 90.0F, true));
        lvt10.method_22907(Vector3f.field_20707.method_23214(MathHelper.lerp(h, projectileEntity.prevPitch, projectileEntity.pitch), true));
        int i = 0;
        float j = 0.0F;
        float k = 0.5F;
        float l = 0.0F;
        float m = 0.15625F;
        float n = 0.0F;
        float o = 0.15625F;
        float p = 0.15625F;
        float q = 0.3125F;
        float r = 0.05625F;
        float s = projectileEntity.shake - h;
        if (s > 0.0F) {
            float t = -MathHelper.sin(s * 3.0F) * s;
            lvt10.method_22907(Vector3f.field_20707.method_23214(t, true));
        }

        lvt10.method_22907(Vector3f.field_20703.method_23214(45.0F, true));
        lvt10.method_22905(0.05625F, 0.05625F, 0.05625F);
        lvt10.method_22904(-4.0, 0.0, 0.0);
        int u = projectileEntity.getLightmapCoordinates();
        class_4588 lvt24 = lvt11.getBuffer(BlockRenderLayer.method_23017(this.getTexture(projectileEntity)));
        class_4608.method_23211(lvt24);
        Matrix4f matrix4f = lvt10.method_22910();
        this.method_23153(matrix4f, lvt24, -7, -2, -2, 0.0F, 0.15625F, 1, 0, 0, u);
        this.method_23153(matrix4f, lvt24, -7, -2, 2, 0.15625F, 0.15625F, 1, 0, 0, u);
        this.method_23153(matrix4f, lvt24, -7, 2, 2, 0.15625F, 0.3125F, 1, 0, 0, u);
        this.method_23153(matrix4f, lvt24, -7, 2, -2, 0.0F, 0.3125F, 1, 0, 0, u);
        this.method_23153(matrix4f, lvt24, -7, 2, -2, 0.0F, 0.15625F, -1, 0, 0, u);
        this.method_23153(matrix4f, lvt24, -7, 2, 2, 0.15625F, 0.15625F, -1, 0, 0, u);
        this.method_23153(matrix4f, lvt24, -7, -2, 2, 0.15625F, 0.3125F, -1, 0, 0, u);
        this.method_23153(matrix4f, lvt24, -7, -2, -2, 0.0F, 0.3125F, -1, 0, 0, u);

        for (int v = 0; v < 4; v++) {
            lvt10.method_22907(Vector3f.field_20703.method_23214(90.0F, true));
            this.method_23153(matrix4f, lvt24, -8, -2, 0, 0.0F, 0.0F, 0, 1, 0, u);
            this.method_23153(matrix4f, lvt24, 8, -2, 0, 0.5F, 0.0F, 0, 1, 0, u);
            this.method_23153(matrix4f, lvt24, 8, 2, 0, 0.5F, 0.15625F, 0, 1, 0, u);
            this.method_23153(matrix4f, lvt24, -8, 2, 0, 0.0F, 0.15625F, 0, 1, 0, u);
        }

        lvt24.method_22923();
        lvt10.method_22909();
        super.render(projectileEntity, d, e, f, g, h, lvt10, lvt11);
    }

    public void method_23153(Matrix4f matrix4f, class_4588 lvt2, int i, int j, int k, float f, float g, int l, int m, int n, int o) {
        lvt2.method_22918(matrix4f, i, j, k).color(255, 255, 255, 255).texture(f, g).method_22916(o).method_22914(l, n, m).next();
    }
}

