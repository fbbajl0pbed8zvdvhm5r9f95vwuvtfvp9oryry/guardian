package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextDrawable;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public interface class_11878 extends TextDrawable {
    @Override
    default void render(Matrix4f matrix4f, VertexConsumer consumer, int LIGHT, boolean noDepth) {
        float f = 0.0F;
        if (this.shadowColor() != 0) {
            this.draw(matrix4f, consumer, LIGHT, this.x() + this.shadowOffset(), this.y() + this.shadowOffset(), 0.0F, this.shadowColor());
            if (!noDepth) {
                f += 0.03F;
            }
        }

        this.draw(matrix4f, consumer, LIGHT, this.x(), this.y(), f, this.color());
    }

    void draw(Matrix4f matrix4f, VertexConsumer vertexConsumer, int i, float f, float g, float h, int j);

    float x();

    float y();

    int color();

    int shadowColor();

    float shadowOffset();
}

