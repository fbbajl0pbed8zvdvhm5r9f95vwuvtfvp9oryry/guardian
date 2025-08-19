package net.minecraft.client.render.item.model.special;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_5598$class_11652;
import net.minecraft.block.SkullBlock;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.SkullBlockEntityModel;
import net.minecraft.client.render.block.entity.SkullBlockEntityRenderer;
import net.minecraft.client.render.entity.command.EntityRenderCommandQueue;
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
    public void render(
        ItemDisplayContext displayContext, MatrixStack matrices, EntityRenderCommandQueue entityRenderCommandQueue, int light, int overlay, boolean glint
    ) {
        SkullBlockEntityRenderer.method_72958(null, 180.0F, this.animation, matrices, entityRenderCommandQueue, light, this.model, this.renderLayer, 0);
    }

    @Override
    public void collectVertices(Set<Vector3f> vertices) {
        MatrixStack matrixStack = new MatrixStack();
        matrixStack.translate(0.5F, 0.0F, 0.5F);
        matrixStack.scale(-1.0F, -1.0F, 1.0F);
        class_5598$class_11652 lvt3 = new class_5598$class_11652();
        lvt3.field_61681 = this.animation;
        lvt3.field_61682 = 180.0F;
        this.model.setAngles(lvt3);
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
        public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakeContext context) {
            SkullBlockEntityModel skullBlockEntityModel = SkullBlockEntityRenderer.getModels(context.entityModelSet(), this.kind);
            Identifier identifier = this.textureOverride.<Identifier>map(id -> id.withPath(texture -> "textures/entity/" + texture + ".png")).orElse(null);
            if (skullBlockEntityModel == null) {
                return null;
            }

            RenderLayer renderLayer = SkullBlockEntityRenderer.getCutoutRenderLayer(this.kind, identifier);
            return new HeadModelRenderer(skullBlockEntityModel, this.animation, renderLayer);
        }
    }
}

