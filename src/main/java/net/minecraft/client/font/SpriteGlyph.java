package net.minecraft.client.font;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public interface SpriteGlyph extends TextDrawable {
    @Override
    default void render(Matrix4f matrix4f, VertexConsumer consumer, int light, boolean noDepth) {
        float f = 0.0F;
        if (this.shadowColor() != 0) {
            this.draw(matrix4f, consumer, light, this.x() + this.shadowOffset(), this.y() + this.shadowOffset(), 0.0F, this.shadowColor());
            if (!noDepth) {
                f += 0.03F;
            }
        }

        this.draw(matrix4f, consumer, light, this.x(), this.y(), f, this.color());
    }

    void draw(Matrix4f matrix, VertexConsumer vertexConsumer, int light, float x, float y, float z, int color);

    float x();

    float y();

    int color();

    int shadowColor();

    float shadowOffset();
}

