package net.minecraft.client.render.debug;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.NameGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.DebugSubscriptionTypes;
import net.minecraft.world.debug.data.PoiDebugData;

@Environment(EnvType.CLIENT)
public class PoiDebugRenderer implements DebugRenderer.Renderer {
    private static final int field_62976 = 30;
    private static final float field_62977 = 0.02F;
    private static final int ORANGE_COLOR = -23296;
    private final BrainDebugRenderer brainDebugRenderer;

    public PoiDebugRenderer(BrainDebugRenderer brainDebugRenderer) {
        this.brainDebugRenderer = brainDebugRenderer;
    }

    @Override
    public void render(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store, Frustum frustum
    ) {
        BlockPos blockPos = BlockPos.ofFloored(cameraX, cameraY, cameraZ);
        store.forEachBlockData(DebugSubscriptionTypes.POIS, (pos, poiInfo) -> {
            if (blockPos.isWithinDistance(pos, 30.0)) {
                accentuatePoi(matrices, vertexConsumers, pos);
                this.drawPoiInfo(matrices, vertexConsumers, poiInfo, store);
            }
        });
        this.brainDebugRenderer.getGhostPointsOfInterest(store).forEach((pos, pois) -> {
            if (store.getBlockData(DebugSubscriptionTypes.POIS, pos) == null) {
                if (blockPos.isWithinDistance(pos, 30.0)) {
                    this.drawGhostPoi(matrices, vertexConsumers, pos, (List<String>)pois);
                }
            }
        });
    }

    private static void accentuatePoi(MatrixStack matrices, VertexConsumerProvider vertexConsumers, BlockPos pos) {
        float f = 0.05F;
        DebugRenderer.drawBox(matrices, vertexConsumers, pos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
    }

    private void drawGhostPoi(MatrixStack matrices, VertexConsumerProvider vertexConsumers, BlockPos pos, List<String> ticketHolders) {
        float f = 0.05F;
        DebugRenderer.drawBox(matrices, vertexConsumers, pos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
        DebugRenderer.drawFloatingText(matrices, vertexConsumers, ticketHolders.toString(), pos, 0, -256, 0.02F);
        DebugRenderer.drawFloatingText(matrices, vertexConsumers, "Ghost POI", pos, 1, -65536, 0.02F);
    }

    private void drawPoiInfo(MatrixStack matrices, VertexConsumerProvider vertexConsumers, PoiDebugData poiData, DebugDataStore store) {
        int i = 0;
        if (SharedConstants.BRAIN) {
            List<String> list = this.getTicketHolders(poiData, false, store);
            if (list.size() < 4) {
                drawTextOverPoi(matrices, vertexConsumers, "Owners: " + list, poiData, i, -256);
            } else {
                drawTextOverPoi(matrices, vertexConsumers, list.size() + " ticket holders", poiData, i, -256);
            }

            i++;
            List<String> list2 = this.getTicketHolders(poiData, true, store);
            if (list2.size() < 4) {
                drawTextOverPoi(matrices, vertexConsumers, "Candidates: " + list2, poiData, i, -23296);
            } else {
                drawTextOverPoi(matrices, vertexConsumers, list2.size() + " potential owners", poiData, i, -23296);
            }

            i++;
        }

        drawTextOverPoi(matrices, vertexConsumers, "Free tickets: " + poiData.freeTicketCount(), poiData, i, -256);
        drawTextOverPoi(matrices, vertexConsumers, poiData.poiType().getIdAsString(), poiData, ++i, -1);
    }

    private static void drawTextOverPoi(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, String ticketHolder, PoiDebugData poiData, int lineNumber, int color
    ) {
        DebugRenderer.drawFloatingText(matrices, vertexConsumers, ticketHolder, poiData.pos(), lineNumber, color, 0.02F);
    }

    private List<String> getTicketHolders(PoiDebugData poiData, boolean potential, DebugDataStore store) {
        List<String> list = new ArrayList<>();
        store.forEachEntityData(DebugSubscriptionTypes.BRAINS, (entity, grainData) -> {
            boolean bl2 = potential ? grainData.potentialPoiContains(poiData.pos()) : grainData.poiContains(poiData.pos());
            if (bl2) {
                list.add(NameGenerator.name(entity.getUuid()));
            }
        });
        return list;
    }
}

