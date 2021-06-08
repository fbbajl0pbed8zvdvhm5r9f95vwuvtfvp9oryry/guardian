package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public abstract class ColorableHierarchicalModel<E extends Entity> extends HierarchicalModel<E> {
    private float r = 1.0F;
    private float g = 1.0F;
    private float b = 1.0F;

    public void setColor(float f, float g, float h) {
        this.r = f;
        this.g = g;
        this.b = h;
    }

    @Override
    public void renderToBuffer(
        PoseStack matrixStack, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha
    ) {
        super.renderToBuffer(matrixStack, buffer, packedLight, packedOverlay, this.r * red, this.g * green, this.b * blue, alpha);
    }
}

