package net.minecraft.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.TheEndGatewayBlockEntity;

@Environment(EnvType.CLIENT)
public class TheEndGatewayRenderer extends TheEndPortalRenderer<TheEndGatewayBlockEntity> {
    private static final ResourceLocation BEAM_LOCATION = new ResourceLocation("textures/entity/end_gateway_beam.png");

    public TheEndGatewayRenderer(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super(blockEntityRenderDispatcher);
    }

    public void render(
        TheEndGatewayBlockEntity blockEntity, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int combinedLight, int combinedOverlay
    ) {
        if (blockEntity.isSpawning() || blockEntity.isCoolingDown()) {
            float f = blockEntity.isSpawning() ? blockEntity.getSpawnPercent(partialTicks) : blockEntity.getCooldownPercent(partialTicks);
            double d = blockEntity.isSpawning() ? 256.0 : 50.0;
            f = Mth.sin(f * (float) Math.PI);
            int i = Mth.floor(f * d);
            float[] fs = blockEntity.isSpawning() ? DyeColor.MAGENTA.getTextureDiffuseColors() : DyeColor.PURPLE.getTextureDiffuseColors();
            long l = blockEntity.getLevel().getGameTime();
            BeaconRenderer.renderBeaconBeam(matrixStack, buffer, BEAM_LOCATION, partialTicks, f, l, 0, i, fs, 0.15F, 0.175F);
            BeaconRenderer.renderBeaconBeam(matrixStack, buffer, BEAM_LOCATION, partialTicks, f, l, 0, -i, fs, 0.15F, 0.175F);
        }

        super.render(blockEntity, partialTicks, matrixStack, buffer, combinedLight, combinedOverlay);
    }

    @Override
    protected int getPasses(double d) {
        return super.getPasses(d) + 1;
    }

    @Override
    protected float getOffset() {
        return 1.0F;
    }
}

