package net.minecraft.client.renderer.debug;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

@Environment(EnvType.CLIENT)
public class StructureRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private final Map<DimensionType, Map<String, BoundingBox>> postMainBoxes = Maps.newIdentityHashMap();
    private final Map<DimensionType, Map<String, BoundingBox>> postPiecesBoxes = Maps.newIdentityHashMap();
    private final Map<DimensionType, Map<String, Boolean>> startPiecesMap = Maps.newIdentityHashMap();
    private static final int MAX_RENDER_DIST = 500;

    public StructureRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, double camX, double camY, double camZ) {
        Camera camera = this.minecraft.gameRenderer.getMainCamera();
        LevelAccessor levelAccessor = this.minecraft.level;
        DimensionType dimensionType = levelAccessor.dimensionType();
        BlockPos blockPos = new BlockPos(camera.getPosition().x, 0.0, camera.getPosition().z);
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.lines());
        if (this.postMainBoxes.containsKey(dimensionType)) {
            for (BoundingBox boundingBox : this.postMainBoxes.get(dimensionType).values()) {
                if (blockPos.closerThan(boundingBox.getCenter(), 500.0)) {
                    LevelRenderer.renderLineBox(
                        poseStack,
                        vertexConsumer,
                        boundingBox.minX() - camX,
                        boundingBox.minY() - camY,
                        boundingBox.minZ() - camZ,
                        boundingBox.maxX() + 1 - camX,
                        boundingBox.maxY() + 1 - camY,
                        boundingBox.maxZ() + 1 - camZ,
                        1.0F,
                        1.0F,
                        1.0F,
                        1.0F,
                        1.0F,
                        1.0F,
                        1.0F
                    );
                }
            }
        }

        if (this.postPiecesBoxes.containsKey(dimensionType)) {
            for (Entry<String, BoundingBox> entry : this.postPiecesBoxes.get(dimensionType).entrySet()) {
                String string = entry.getKey();
                BoundingBox boundingBox2 = entry.getValue();
                Boolean boolean_ = this.startPiecesMap.get(dimensionType).get(string);
                if (blockPos.closerThan(boundingBox2.getCenter(), 500.0)) {
                    if (boolean_) {
                        LevelRenderer.renderLineBox(
                            poseStack,
                            vertexConsumer,
                            boundingBox2.minX() - camX,
                            boundingBox2.minY() - camY,
                            boundingBox2.minZ() - camZ,
                            boundingBox2.maxX() + 1 - camX,
                            boundingBox2.maxY() + 1 - camY,
                            boundingBox2.maxZ() + 1 - camZ,
                            0.0F,
                            1.0F,
                            0.0F,
                            1.0F,
                            0.0F,
                            1.0F,
                            0.0F
                        );
                    } else {
                        LevelRenderer.renderLineBox(
                            poseStack,
                            vertexConsumer,
                            boundingBox2.minX() - camX,
                            boundingBox2.minY() - camY,
                            boundingBox2.minZ() - camZ,
                            boundingBox2.maxX() + 1 - camX,
                            boundingBox2.maxY() + 1 - camY,
                            boundingBox2.maxZ() + 1 - camZ,
                            0.0F,
                            0.0F,
                            1.0F,
                            1.0F,
                            0.0F,
                            0.0F,
                            1.0F
                        );
                    }
                }
            }
        }
    }

    public void addBoundingBox(BoundingBox postMainBox, List<BoundingBox> pieceBoxes, List<Boolean> startPieceFlags, DimensionType dimensionType) {
        if (!this.postMainBoxes.containsKey(dimensionType)) {
            this.postMainBoxes.put(dimensionType, Maps.newHashMap());
        }

        if (!this.postPiecesBoxes.containsKey(dimensionType)) {
            this.postPiecesBoxes.put(dimensionType, Maps.newHashMap());
            this.startPiecesMap.put(dimensionType, Maps.newHashMap());
        }

        this.postMainBoxes.get(dimensionType).put(postMainBox.toString(), postMainBox);

        for (int i = 0; i < pieceBoxes.size(); i++) {
            BoundingBox boundingBox = pieceBoxes.get(i);
            Boolean boolean_ = startPieceFlags.get(i);
            this.postPiecesBoxes.get(dimensionType).put(boundingBox.toString(), boundingBox);
            this.startPiecesMap.get(dimensionType).put(boundingBox.toString(), boolean_);
        }
    }

    @Override
    public void clear() {
        this.postMainBoxes.clear();
        this.postPiecesBoxes.clear();
        this.startPiecesMap.clear();
    }
}

