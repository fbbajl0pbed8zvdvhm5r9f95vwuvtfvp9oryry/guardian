package net.minecraft.client.renderer.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;
import net.minecraft.util.debug.DebugPoiInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;

@Environment(EnvType.CLIENT)
public class PoiDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final int MAX_RENDER_DIST_FOR_POI_INFO = 30;
    private static final float TEXT_SCALE = 0.02F;
    private static final int ORANGE = -23296;
    private final BrainDebugRenderer brainRenderer;

    public PoiDebugRenderer(BrainDebugRenderer brainRenderer) {
        this.brainRenderer = brainRenderer;
    }

    @Override
    public void render(
        PoseStack poseStack, MultiBufferSource bufferSource, double camX, double camY, double camZ, DebugValueAccess debugValueAccess, Frustum frustum
    ) {
        BlockPos blockPos = BlockPos.containing(camX, camY, camZ);
        debugValueAccess.forEachBlock(DebugSubscriptions.POIS, (blockPos2, debugPoiInfo) -> {
            if (blockPos.closerThan(blockPos2, 30.0)) {
                highlightPoi(poseStack, bufferSource, blockPos2);
                this.renderPoiInfo(poseStack, bufferSource, debugPoiInfo, debugValueAccess);
            }
        });
        this.brainRenderer.getGhostPois(debugValueAccess).forEach((blockPos2, list) -> {
            if (debugValueAccess.getBlockValue(DebugSubscriptions.POIS, blockPos2) == null) {
                if (blockPos.closerThan(blockPos2, 30.0)) {
                    this.renderGhostPoi(poseStack, bufferSource, blockPos2, (List<String>)list);
                }
            }
        });
    }

    private static void highlightPoi(PoseStack poseStack, MultiBufferSource bufferSource, BlockPos pos) {
        float f = 0.05F;
        DebugRenderer.renderFilledBox(poseStack, bufferSource, pos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
    }

    private void renderGhostPoi(PoseStack poseStack, MultiBufferSource bufferSource, BlockPos pos, List<String> entities) {
        float f = 0.05F;
        DebugRenderer.renderFilledBox(poseStack, bufferSource, pos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
        DebugRenderer.renderTextOverBlock(poseStack, bufferSource, entities.toString(), pos, 0, -256, 0.02F);
        DebugRenderer.renderTextOverBlock(poseStack, bufferSource, "Ghost POI", pos, 1, -65536, 0.02F);
    }

    private void renderPoiInfo(PoseStack poseStack, MultiBufferSource bufferSource, DebugPoiInfo poiInfo, DebugValueAccess debugValueAccess) {
        int i = 0;
        if (SharedConstants.DEBUG_BRAIN) {
            List<String> list = this.getTicketHolderNames(poiInfo, false, debugValueAccess);
            if (list.size() < 4) {
                renderTextOverPoi(poseStack, bufferSource, "Owners: " + list, poiInfo, i, -256);
            } else {
                renderTextOverPoi(poseStack, bufferSource, list.size() + " ticket holders", poiInfo, i, -256);
            }

            i++;
            List<String> list2 = this.getTicketHolderNames(poiInfo, true, debugValueAccess);
            if (list2.size() < 4) {
                renderTextOverPoi(poseStack, bufferSource, "Candidates: " + list2, poiInfo, i, -23296);
            } else {
                renderTextOverPoi(poseStack, bufferSource, list2.size() + " potential owners", poiInfo, i, -23296);
            }

            i++;
        }

        renderTextOverPoi(poseStack, bufferSource, "Free tickets: " + poiInfo.freeTicketCount(), poiInfo, i, -256);
        renderTextOverPoi(poseStack, bufferSource, poiInfo.poiType().getRegisteredName(), poiInfo, ++i, -1);
    }

    private static void renderTextOverPoi(PoseStack poseStack, MultiBufferSource bufferSource, String text, DebugPoiInfo poiInfo, int line, int color) {
        DebugRenderer.renderTextOverBlock(poseStack, bufferSource, text, poiInfo.pos(), line, color, 0.02F);
    }

    private List<String> getTicketHolderNames(DebugPoiInfo poiInfo, boolean potential, DebugValueAccess debugValueAccess) {
        List<String> list = new ArrayList<>();
        debugValueAccess.forEachEntity(DebugSubscriptions.BRAINS, (entity, debugBrainDump) -> {
            boolean bl2 = potential ? debugBrainDump.hasPotentialPoi(poiInfo.pos()) : debugBrainDump.hasPoi(poiInfo.pos());
            if (bl2) {
                list.add(DebugEntityNameGenerator.getEntityName(entity.getUUID()));
            }
        });
        return list;
    }
}

