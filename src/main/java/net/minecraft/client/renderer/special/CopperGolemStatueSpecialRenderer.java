package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.CopperGolemStatueModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.coppergolem.CopperGolemOxidationLevels;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class CopperGolemStatueSpecialRenderer implements NoDataSpecialModelRenderer {
    private final CopperGolemStatueModel model;
    private final ResourceLocation texture;
    static final Map<CopperGolemStatueBlock.Pose, ModelLayerLocation> MODELS = Map.of(
        CopperGolemStatueBlock.Pose.STANDING,
        ModelLayers.COPPER_GOLEM,
        CopperGolemStatueBlock.Pose.SITTING,
        ModelLayers.COPPER_GOLEM_SITTING,
        CopperGolemStatueBlock.Pose.STAR,
        ModelLayers.COPPER_GOLEM_STAR,
        CopperGolemStatueBlock.Pose.RUNNING,
        ModelLayers.COPPER_GOLEM_RUNNING
    );

    public CopperGolemStatueSpecialRenderer(CopperGolemStatueModel model, ResourceLocation texture) {
        this.model = model;
        this.texture = texture;
    }

    @Override
    public void submit(
        ItemDisplayContext displayContext,
        PoseStack poseStack,
        SubmitNodeCollector nodeCollector,
        int packedLight,
        int packedOverlay,
        boolean hasFoil,
        int outlineColor
    ) {
        this.positionModel(poseStack);
        nodeCollector.submitModel(
            this.model, Direction.SOUTH, poseStack, RenderType.entityCutoutNoCull(this.texture), packedLight, packedOverlay, -1, null, outlineColor, null
        );
    }

    @Override
    public void getExtents(Set<Vector3f> output) {
        PoseStack poseStack = new PoseStack();
        this.positionModel(poseStack);
        this.model.root().getExtentsForGui(poseStack, output);
    }

    private void positionModel(PoseStack poseStack) {
        poseStack.translate(0.5F, 1.5F, 0.5F);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked(ResourceLocation texture, CopperGolemStatueBlock.Pose pose) implements SpecialModelRenderer.Unbaked {
        public static final MapCodec<CopperGolemStatueSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    ResourceLocation.CODEC.fieldOf("texture").forGetter(CopperGolemStatueSpecialRenderer.Unbaked::texture),
                    CopperGolemStatueBlock.Pose.CODEC.fieldOf("pose").forGetter(CopperGolemStatueSpecialRenderer.Unbaked::pose)
                )
                .apply(instance, CopperGolemStatueSpecialRenderer.Unbaked::new)
        );

        public Unbaked(WeatheringCopper.WeatherState weatherState, CopperGolemStatueBlock.Pose pose) {
            this(CopperGolemOxidationLevels.getOxidationLevel(weatherState).texture(), pose);
        }

        @Override
        public MapCodec<CopperGolemStatueSpecialRenderer.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext context) {
            CopperGolemStatueModel copperGolemStatueModel = new CopperGolemStatueModel(
                context.entityModelSet().bakeLayer(CopperGolemStatueSpecialRenderer.MODELS.get(this.pose))
            );
            return new CopperGolemStatueSpecialRenderer(copperGolemStatueModel, this.texture);
        }
    }
}

