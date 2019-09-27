package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_4604;
import net.minecraft.class_4608;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.decoration.EnderCrystalEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Quaternion;

@Environment(EnvType.CLIENT)
public class EnderCrystalEntityRenderer extends EntityRenderer<EnderCrystalEntity> {
    private static final Identifier SKIN = new Identifier("textures/entity/end_crystal/end_crystal.png");
    public static final float field_21002 = (float)Math.sin(Math.PI / 4);
    private final ModelPart field_21003;
    private final ModelPart field_21004;
    private final ModelPart field_21005;

    public EnderCrystalEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
        this.field_4673 = 0.5F;
        this.field_21004 = new ModelPart(64, 32, 0, 0);
        this.field_21004.addCuboid(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F);
        this.field_21003 = new ModelPart(64, 32, 32, 0);
        this.field_21003.addCuboid(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F);
        this.field_21005 = new ModelPart(64, 32, 0, 16);
        this.field_21005.addCuboid(-6.0F, 0.0F, -6.0F, 12.0F, 4.0F, 12.0F);
    }

    public void method_3908(EnderCrystalEntity enderCrystalEntity, double d, double e, double f, float g, float h, class_4587 lvt10, class_4597 lvt11) {
        lvt10.method_22903();
        float i = method_23155(enderCrystalEntity, h);
        float j = 0.0625F;
        float k = (enderCrystalEntity.field_7034 + h) * 3.0F;
        int l = enderCrystalEntity.getLightmapCoordinates();
        class_4588 lvt16 = lvt11.getBuffer(BlockRenderLayer.method_23017(this.method_3909(enderCrystalEntity)));
        class_4608.method_23211(lvt16);
        lvt10.method_22903();
        lvt10.method_22905(2.0F, 2.0F, 2.0F);
        lvt10.method_22904(0.0, -0.5, 0.0);
        if (enderCrystalEntity.getShowBottom()) {
            this.field_21005.method_22698(lvt10, lvt16, 0.0625F, l, null);
        }

        lvt10.method_22907(Vector3f.field_20705.method_23214(k, true));
        lvt10.method_22904(0.0, 1.5F + i / 2.0F, 0.0);
        lvt10.method_22907(new Quaternion(new Vector3f(field_21002, 0.0F, field_21002), 60.0F, true));
        this.field_21004.method_22698(lvt10, lvt16, 0.0625F, l, null);
        float m = 0.875F;
        lvt10.method_22905(0.875F, 0.875F, 0.875F);
        lvt10.method_22907(new Quaternion(new Vector3f(field_21002, 0.0F, field_21002), 60.0F, true));
        lvt10.method_22907(Vector3f.field_20705.method_23214(k, true));
        this.field_21004.method_22698(lvt10, lvt16, 0.0625F, l, null);
        lvt10.method_22905(0.875F, 0.875F, 0.875F);
        lvt10.method_22907(new Quaternion(new Vector3f(field_21002, 0.0F, field_21002), 60.0F, true));
        lvt10.method_22907(Vector3f.field_20705.method_23214(k, true));
        this.field_21003.method_22698(lvt10, lvt16, 0.0625F, l, null);
        lvt10.method_22909();
        lvt10.method_22909();
        lvt16.method_22923();
        BlockPos blockPos = enderCrystalEntity.getBeamTarget();
        if (blockPos != null) {
            float n = blockPos.getX() + 0.5F;
            float o = blockPos.getY() + 0.5F;
            float p = blockPos.getZ() + 0.5F;
            float q = (float)(n - enderCrystalEntity.x);
            float r = (float)(o - enderCrystalEntity.y);
            float s = (float)(p - enderCrystalEntity.z);
            lvt10.method_22904(q, r, s);
            EnderDragonEntityRenderer.renderCrystalBeam(-q, -r + i, -s, h, enderCrystalEntity.field_7034, lvt10, lvt11, l);
        }

        super.render(enderCrystalEntity, d, e, f, g, h, lvt10, lvt11);
    }

    public static float method_23155(EnderCrystalEntity enderCrystalEntity, float f) {
        float g = enderCrystalEntity.field_7034 + f;
        float h = MathHelper.sin(g * 0.2F) / 2.0F + 0.5F;
        h = (h * h + h) * 0.4F;
        return h - 1.4F;
    }

    public Identifier method_3909(EnderCrystalEntity enderCrystalEntity) {
        return SKIN;
    }

    public boolean method_3907(EnderCrystalEntity enderCrystalEntity, class_4604 lvt2, double d, double e, double f) {
        return super.isVisible(enderCrystalEntity, lvt2, d, e, f) || enderCrystalEntity.getBeamTarget() != null;
    }
}

