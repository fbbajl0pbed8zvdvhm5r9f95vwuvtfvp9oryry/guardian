package net.minecraft.client.render.item.model.special;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.SkullBlock;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.SkullBlockEntityModel;
import net.minecraft.client.render.block.entity.SkullBlockEntityRenderer;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.util.Identifier;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class HeadModelRenderer implements SimpleSpecialModelRenderer {
    private final SkullBlockEntityModel model;
    private final float animation;
    private final RenderLayer renderLayer;

    public HeadModelRenderer(SkullBlockEntityModel model, float animation, RenderLayer renderLayer) {
        this.model = model;
        this.animation = animation;
        this.renderLayer = renderLayer;
    }

    @Override
    public void render(ItemDisplayContext displayContext, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay, boolean glint) {
        SkullBlockEntityRenderer.renderSkull(null, 180.0F, this.animation, matrices, vertexConsumers, light, this.model, this.renderLayer);
    }

    @Override
    public void collectVertices(Set<Vector3f> vertices) {
        MatrixStack matrixStack = new MatrixStack();
        matrixStack.translate(0.5F, 0.0F, 0.5F);
        matrixStack.scale(-1.0F, -1.0F, 1.0F);
        this.model.setHeadRotation(this.animation, 180.0F, 0.0F);
        this.model.getRootPart().collectVertices(matrixStack, vertices);
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked(SkullBlock.SkullType kind, Optional<Identifier> textureOverride, float animation) implements SpecialModelRenderer.Unbaked {
        public static final MapCodec<HeadModelRenderer.Unbaked> CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    SkullBlock.SkullType.CODEC.fieldOf("kind").forGetter(HeadModelRenderer.Unbaked::kind),
                    Identifier.CODEC.optionalFieldOf("texture").forGetter(HeadModelRenderer.Unbaked::textureOverride),
                    Codec.FLOAT.optionalFieldOf("animation", 0.0F).forGetter(HeadModelRenderer.Unbaked::animation)
                )
                .apply(instance, HeadModelRenderer.Unbaked::new)
        );

        public Unbaked(SkullBlock.SkullType kind) {
            this(kind, Optional.empty(), 0.0F);
        }

        @Override
        public MapCodec<HeadModelRenderer.Unbaked> getCodec() {
            return CODEC;
        }

        @Nullable
        @Override
        public SpecialModelRenderer<?> bake(LoadedEntityModels entityModels) {
            SkullBlockEntityModel skullBlockEntityModel = SkullBlockEntityRenderer.getModels(entityModels, this.kind);
            Identifier identifier = this.textureOverride.<Identifier>map(id -> id.withPath(texture -> "textures/entity/" + texture + ".png")).orElse(null);
            if (skullBlockEntityModel == null) {
                return null;
            }

            RenderLayer renderLayer = SkullBlockEntityRenderer.getCutoutRenderLayer(this.kind, identifier);
            return new HeadModelRenderer(skullBlockEntityModel, this.animation, renderLayer);
        }
    }
}

