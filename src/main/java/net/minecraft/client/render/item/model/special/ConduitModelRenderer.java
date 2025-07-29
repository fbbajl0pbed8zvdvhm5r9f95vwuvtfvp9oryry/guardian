package net.minecraft.client.render.item.model.special;

import com.mojang.serialization.MapCodec;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.ConduitBlockEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class ConduitModelRenderer implements SimpleSpecialModelRenderer {
    private final SpriteHolder field_61853;
    private final ModelPart shell;

    public ConduitModelRenderer(SpriteHolder spriteHolder, ModelPart modelPart) {
        this.field_61853 = spriteHolder;
        this.shell = modelPart;
    }

    @Override
    public void render(ItemDisplayContext displayContext, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay, boolean glint) {
        VertexConsumer vertexConsumer = ConduitBlockEntityRenderer.BASE_TEXTURE
            .getVertexConsumer(this.field_61853, vertexConsumers, RenderLayer::getEntitySolid);
        matrices.push();
        matrices.translate(0.5F, 0.5F, 0.5F);
        this.shell.render(matrices, vertexConsumer, light, overlay);
        matrices.pop();
    }

    @Override
    public void collectVertices(Set<Vector3f> vertices) {
        MatrixStack matrixStack = new MatrixStack();
        matrixStack.translate(0.5F, 0.5F, 0.5F);
        this.shell.collectVertices(matrixStack, vertices);
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked() implements SpecialModelRenderer.Unbaked {
        public static final MapCodec<ConduitModelRenderer.Unbaked> CODEC = MapCodec.unit(new ConduitModelRenderer.Unbaked());

        @Override
        public MapCodec<ConduitModelRenderer.Unbaked> getCodec() {
            return CODEC;
        }

        @Override
        public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakeContext context) {
            return new ConduitModelRenderer(context.materials(), context.entityModelSet().getModelPart(EntityModelLayers.CONDUIT_SHELL));
        }
    }
}

