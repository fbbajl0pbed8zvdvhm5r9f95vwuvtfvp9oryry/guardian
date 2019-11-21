package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public final class class_837$class_4702 extends Model {
    public final ModelPart field_21530 = new ModelPart(64, 32, 0, 0);
    public final ModelPart field_21531;

    public class_837$class_4702() {
        super(RenderLayer::getEntityCutoutNoCull);
        this.field_21530.addCuboid(-12.0F, -14.0F, -1.0F, 24.0F, 12.0F, 2.0F, 0.0F);
        this.field_21531 = new ModelPart(64, 32, 0, 14);
        this.field_21531.addCuboid(-1.0F, -2.0F, -1.0F, 2.0F, 14.0F, 2.0F, 0.0F);
    }

    @Override
    public void render(MatrixStack matrixStack, VertexConsumer vertexConsumer, int i, int j, float r, float g, float b, float f) {
        this.field_21530.render(matrixStack, vertexConsumer, i, j, r, g, b, f);
        this.field_21531.render(matrixStack, vertexConsumer, i, j, r, g, b, f);
    }
}

