package net.minecraft.client.render.item.model.special;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Oxidizable;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.model.CopperGolemStatueModel;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.passive.CopperGolemOxidationLevels;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class CopperGolemStatueModelRenderer implements SimpleSpecialModelRenderer {
    private final CopperGolemStatueModel model;
    private final Identifier texture;

    public CopperGolemStatueModelRenderer(CopperGolemStatueModel model, Identifier texture) {
        this.model = model;
        this.texture = texture;
    }

    @Override
    public void render(ItemDisplayContext displayContext, MatrixStack matrices, OrderedRenderCommandQueue queue, int light, int overlay, boolean glint) {
        this.setAngles(matrices);
        queue.submitModel(this.model, Direction.SOUTH, matrices, RenderLayer.getEntityCutoutNoCull(this.texture), light, overlay, -1, null, 0, null);
    }

    @Override
    public void collectVertices(Set<Vector3f> vertices) {
        MatrixStack matrixStack = new MatrixStack();
        this.setAngles(matrixStack);
        this.model.getRootPart().collectVertices(matrixStack, vertices);
    }

    private void setAngles(MatrixStack matrices) {
        matrices.translate(0.5F, 1.5F, 0.5F);
        matrices.scale(-1.0F, -1.0F, 1.0F);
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
            CopperGolemStatueModel copperGolemStatueModel = new CopperGolemStatueModel(context.entityModelSet().getModelPart(EntityModelLayers.COPPER_GOLEM));
            return new CopperGolemStatueModelRenderer(copperGolemStatueModel, this.texture);
        }
    }
}

