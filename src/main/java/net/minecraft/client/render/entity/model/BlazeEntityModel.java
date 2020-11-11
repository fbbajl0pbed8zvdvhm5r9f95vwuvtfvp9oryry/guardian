package net.minecraft.client.render.entity.model;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BlazeEntityModel<T extends Entity> extends SinglePartEntityModel<T> {
    private final ModelPart field_27394;
    private final ModelPart[] rods;
    private final ModelPart field_27395;

    public BlazeEntityModel(ModelPart modelPart) {
        this.field_27394 = modelPart;
        this.field_27395 = modelPart.getChild("head");
        this.rods = new ModelPart[12];
        Arrays.setAll(this.rods, i -> modelPart.getChild(method_31983(i)));
    }

    private static String method_31983(int i) {
        return "part" + i;
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        modelPartData.addChild("head", ModelPartBuilder.create().uv(0, 0).cuboid(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F), ModelTransform.NONE);
        float f = 0.0F;
        ModelPartBuilder modelPartBuilder = ModelPartBuilder.create().uv(0, 16).cuboid(0.0F, 0.0F, 0.0F, 2.0F, 8.0F, 2.0F);

        for (int i = 0; i < 4; i++) {
            float g = MathHelper.cos(f) * 9.0F;
            float h = -2.0F + MathHelper.cos(i * 2 * 0.25F);
            float j = MathHelper.sin(f) * 9.0F;
            modelPartData.addChild(method_31983(i), modelPartBuilder, ModelTransform.pivot(g, h, j));
            f += (float) (Math.PI / 2);
        }

        f = (float) (Math.PI / 4);

        for (int k = 4; k < 8; k++) {
            float l = MathHelper.cos(f) * 7.0F;
            float m = 2.0F + MathHelper.cos(k * 2 * 0.25F);
            float n = MathHelper.sin(f) * 7.0F;
            modelPartData.addChild(method_31983(k), modelPartBuilder, ModelTransform.pivot(l, m, n));
            f += (float) (Math.PI / 2);
        }

        f = 0.47123894F;

        for (int o = 8; o < 12; o++) {
            float p = MathHelper.cos(f) * 5.0F;
            float q = 11.0F + MathHelper.cos(o * 1.5F * 0.5F);
            float r = MathHelper.sin(f) * 5.0F;
            modelPartData.addChild(method_31983(o), modelPartBuilder, ModelTransform.pivot(p, q, r));
            f += (float) (Math.PI / 2);
        }

        return TexturedModelData.of(modelData, 64, 32);
    }

    @Override
    public ModelPart getPart() {
        return this.field_27394;
    }

    @Override
    public void setAngles(T entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float f = animationProgress * (float) Math.PI * -0.1F;

        for (int i = 0; i < 4; i++) {
            this.rods[i].pivotY = -2.0F + MathHelper.cos((i * 2 + animationProgress) * 0.25F);
            this.rods[i].pivotX = MathHelper.cos(f) * 9.0F;
            this.rods[i].pivotZ = MathHelper.sin(f) * 9.0F;
            f += (float) (Math.PI / 2);
        }

        f = (float) (Math.PI / 4) + animationProgress * (float) Math.PI * 0.03F;

        for (int j = 4; j < 8; j++) {
            this.rods[j].pivotY = 2.0F + MathHelper.cos((j * 2 + animationProgress) * 0.25F);
            this.rods[j].pivotX = MathHelper.cos(f) * 7.0F;
            this.rods[j].pivotZ = MathHelper.sin(f) * 7.0F;
            f += (float) (Math.PI / 2);
        }

        f = 0.47123894F + animationProgress * (float) Math.PI * -0.05F;

        for (int k = 8; k < 12; k++) {
            this.rods[k].pivotY = 11.0F + MathHelper.cos((k * 1.5F + animationProgress) * 0.5F);
            this.rods[k].pivotX = MathHelper.cos(f) * 5.0F;
            this.rods[k].pivotZ = MathHelper.sin(f) * 5.0F;
            f += (float) (Math.PI / 2);
        }

        this.field_27395.yaw = headYaw * (float) (Math.PI / 180.0);
        this.field_27395.pitch = headPitch * (float) (Math.PI / 180.0);
    }
}

