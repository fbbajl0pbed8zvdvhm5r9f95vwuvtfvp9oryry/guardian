package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4608;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.MinecartEntityModel;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class MinecartEntityRenderer<T extends AbstractMinecartEntity> extends EntityRenderer<T> {
    private static final Identifier SKIN = new Identifier("textures/entity/minecart.png");
    protected final EntityModel<T> model = new MinecartEntityModel<>();

    public MinecartEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
        this.field_4673 = 0.7F;
    }

    public void method_4063(T abstractMinecartEntity, double d, double e, double f, float g, float h, class_4587 lvt10, class_4597 lvt11) {
        super.render(abstractMinecartEntity, d, e, f, g, h, lvt10, lvt11);
        lvt10.method_22903();
        long l = abstractMinecartEntity.getEntityId() * 493286711L;
        l = l * l * 4392167121L + l * 98761L;
        float i = (((float)(l >> 16 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        float j = (((float)(l >> 20 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        float k = (((float)(l >> 24 & 7L) + 0.5F) / 8.0F - 0.5F) * 0.004F;
        lvt10.method_22904(i, j, k);
        double m = MathHelper.lerp(h, abstractMinecartEntity.prevRenderX, abstractMinecartEntity.x);
        double n = MathHelper.lerp(h, abstractMinecartEntity.prevRenderY, abstractMinecartEntity.y);
        double o = MathHelper.lerp(h, abstractMinecartEntity.prevRenderZ, abstractMinecartEntity.z);
        double p = 0.3F;
        Vec3d vec3d = abstractMinecartEntity.method_7508(m, n, o);
        float q = MathHelper.lerp(h, abstractMinecartEntity.prevPitch, abstractMinecartEntity.pitch);
        if (vec3d != null) {
            Vec3d vec3d2 = abstractMinecartEntity.method_7505(m, n, o, 0.3F);
            Vec3d vec3d3 = abstractMinecartEntity.method_7505(m, n, o, -0.3F);
            if (vec3d2 == null) {
                vec3d2 = vec3d;
            }

            if (vec3d3 == null) {
                vec3d3 = vec3d;
            }

            lvt10.method_22904(vec3d.x - m, (vec3d2.y + vec3d3.y) / 2.0 - n, vec3d.z - o);
            Vec3d vec3d4 = vec3d3.add(-vec3d2.x, -vec3d2.y, -vec3d2.z);
            if (vec3d4.length() != 0.0) {
                vec3d4 = vec3d4.normalize();
                g = (float)(Math.atan2(vec3d4.z, vec3d4.x) * 180.0 / Math.PI);
                q = (float)(Math.atan(vec3d4.y) * 73.0);
            }
        }

        lvt10.method_22904(0.0, 0.375, 0.0);
        lvt10.method_22907(Vector3f.field_20705.method_23214(180.0F - g, true));
        lvt10.method_22907(Vector3f.field_20707.method_23214(-q, true));
        float r = abstractMinecartEntity.getDamageWobbleTicks() - h;
        float s = abstractMinecartEntity.getDamageWobbleStrength() - h;
        if (s < 0.0F) {
            s = 0.0F;
        }

        if (r > 0.0F) {
            lvt10.method_22907(Vector3f.field_20703.method_23214(MathHelper.sin(r) * r * s / 10.0F * abstractMinecartEntity.getDamageWobbleSide(), true));
        }

        int t = abstractMinecartEntity.getBlockOffset();
        int u = abstractMinecartEntity.getLightmapCoordinates();
        BlockState blockState = abstractMinecartEntity.getContainedBlock();
        if (blockState.getRenderType() != BlockRenderType.INVISIBLE) {
            lvt10.method_22903();
            float v = 0.75F;
            lvt10.method_22905(0.75F, 0.75F, 0.75F);
            lvt10.method_22904(-0.5, (t - 8) / 16.0F, 0.5);
            this.renderBlock(abstractMinecartEntity, h, blockState, lvt10, lvt11, u);
            lvt10.method_22909();
        }

        lvt10.method_22905(-1.0F, -1.0F, 1.0F);
        this.model.setAngles(abstractMinecartEntity, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);
        class_4588 lvt32 = lvt11.getBuffer(BlockRenderLayer.method_23017(this.method_4065(abstractMinecartEntity)));
        class_4608.method_23211(lvt32);
        this.model.method_22957(lvt10, lvt32, u);
        lvt32.method_22923();
        lvt10.method_22909();
    }

    public Identifier method_4065(T abstractMinecartEntity) {
        return SKIN;
    }

    protected void renderBlock(T abstractMinecartEntity, float f, BlockState blockState, class_4587 lvt4, class_4597 lvt5, int i) {
        MinecraftClient.getInstance().getBlockRenderManager().renderDynamic(blockState, lvt4, lvt5, i, 0, 10);
    }
}

