package net.minecraft.client.render.item.model.special;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Oxidizable;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.CopperGolemEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.CopperGolemOxidationLevels;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class CopperGolemStatueModelRenderer implements SimpleSpecialModelRenderer {
    private final CopperGolemEntityModel model;
    private final Identifier texture;

    public CopperGolemStatueModelRenderer(CopperGolemEntityModel model, Identifier texture) {
        this.model = model;
        this.texture = texture;
    }

    @Override
    public void render(ItemDisplayContext displayContext, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay, boolean glint) {
        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(this.texture));
        this.setAngles(matrices);
        this.model.render(matrices, vertexConsumer, light, OverlayTexture.DEFAULT_UV);
    }

    @Override
    public void collectVertices(Set<Vector3f> vertices) {
        MatrixStack matrixStack = new MatrixStack();
        this.setAngles(matrixStack);
        this.model.getRootPart().collectVertices(matrixStack, vertices);
    }

    private void setAngles(MatrixStack matrices) {
        matrices.translate(0.5F, 0.0F, 0.5F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F));
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked(Identifier texture) implements SpecialModelRenderer.Unbaked {
        public static final MapCodec<CopperGolemStatueModelRenderer.Unbaked> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(Identifier.CODEC.fieldOf("texture").forGetter(CopperGolemStatueModelRenderer.Unbaked::texture))
                .apply(instance, CopperGolemStatueModelRenderer.Unbaked::new)
        );

        public Unbaked(Oxidizable.OxidationLevel oxidationLevel) {
            this(CopperGolemOxidationLevels.get(oxidationLevel).texture());
        }

        @Override
        public MapCodec<CopperGolemStatueModelRenderer.Unbaked> getCodec() {
            return CODEC;
        }

        @Override
        public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakeContext context) {
            CopperGolemEntityModel copperGolemEntityModel = new CopperGolemEntityModel(context.entityModelSet().getModelPart(EntityModelLayers.COPPER_GOLEM));
            return new CopperGolemStatueModelRenderer(copperGolemEntityModel, this.texture);
        }
    }
}

