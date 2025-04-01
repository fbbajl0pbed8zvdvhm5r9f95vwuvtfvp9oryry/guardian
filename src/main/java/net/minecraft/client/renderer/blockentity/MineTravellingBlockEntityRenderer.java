package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.MineTravellingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class MineTravellingBlockEntityRenderer implements BlockEntityRenderer<MineTravellingBlockEntity> {
    private static final ResourceLocation BEAM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/end_gateway_beam.png");
    private final BlockRenderDispatcher dispatcher;

    public MineTravellingBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.dispatcher = context.getBlockRenderDispatcher();
    }

    public void render(
        MineTravellingBlockEntity mineTravellingBlockEntity, float f, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j, Vec3 vec3
    ) {
        double d = mineTravellingBlockEntity.isSpawning() ? mineTravellingBlockEntity.getLevel().getMaxY() : 50.0;
        float g = mineTravellingBlockEntity.periodicallyBeam(f);
        g = Mth.sin(g * (float) Math.PI);
        int k = Mth.floor(g * d);
        int l = mineTravellingBlockEntity.isSpawning() ? DyeColor.LIGHT_BLUE.getTextureDiffuseColor() : DyeColor.BLUE.getTextureDiffuseColor();
        long m = mineTravellingBlockEntity.getLevel().getGameTime();
        BeaconRenderer.renderBeaconBeam(poseStack, multiBufferSource, BEAM_LOCATION, f, g, m, -k, k * 2, l, 0.15F, 0.175F);
        poseStack.pushPose();
        double e = ((float)mineTravellingBlockEntity.age() + f) * 0.1;
        poseStack.rotateAround(Axis.YP.rotation((float)(e % (Math.PI * 2))), 0.5F, 0.0F, 0.5F);
        BlockState blockState = Blocks.MINE_TRAVELLING_BLOCK.defaultBlockState();
        List<BlockModelPart> list = this.dispatcher
            .getBlockModel(blockState)
            .collectParts(RandomSource.create(blockState.getSeed(mineTravellingBlockEntity.getBlockPos())));
        this.dispatcher
            .getModelRenderer()
            .tesselateBlock(
                mineTravellingBlockEntity.getLevel(),
                list,
                blockState,
                mineTravellingBlockEntity.getBlockPos(),
                poseStack,
                multiBufferSource.getBuffer(ItemBlockRenderTypes.getMovingBlockRenderType(blockState)),
                false,
                OverlayTexture.NO_OVERLAY
            );
        poseStack.popPose();
    }

    protected RenderType renderType() {
        return RenderType.beaconBeam(BEAM_LOCATION, false);
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}

