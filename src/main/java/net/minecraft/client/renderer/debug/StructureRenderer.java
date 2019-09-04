package net.minecraft.client.renderer.debug;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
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

    public StructureRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(long l) {
        Camera camera = this.minecraft.gameRenderer.getMainCamera();
        LevelAccessor levelAccessor = this.minecraft.level;
        DimensionType dimensionType = levelAccessor.getDimension().getType();
        double d = camera.getPosition().x;
        double e = camera.getPosition().y;
        double f = camera.getPosition().z;
        RenderSystem.pushMatrix();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        RenderSystem.disableTexture();
        RenderSystem.disableDepthTest();
        BlockPos blockPos = new BlockPos(camera.getPosition().x, 0.0, camera.getPosition().z);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
        RenderSystem.lineWidth(1.0F);
        if (this.postMainBoxes.containsKey(dimensionType)) {
            for (BoundingBox boundingBox : this.postMainBoxes.get(dimensionType).values()) {
                if (blockPos.closerThan(boundingBox.getCenter(), 500.0)) {
                    LevelRenderer.addChainedLineBoxVertices(
                        bufferBuilder,
                        boundingBox.x0 - d,
                        boundingBox.y0 - e,
                        boundingBox.z0 - f,
                        boundingBox.x1 + 1 - d,
                        boundingBox.y1 + 1 - e,
                        boundingBox.z1 + 1 - f,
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
                        LevelRenderer.addChainedLineBoxVertices(
                            bufferBuilder,
                            boundingBox2.x0 - d,
                            boundingBox2.y0 - e,
                            boundingBox2.z0 - f,
                            boundingBox2.x1 + 1 - d,
                            boundingBox2.y1 + 1 - e,
                            boundingBox2.z1 + 1 - f,
                            0.0F,
                            1.0F,
                            0.0F,
                            1.0F
                        );
                    } else {
                        LevelRenderer.addChainedLineBoxVertices(
                            bufferBuilder,
                            boundingBox2.x0 - d,
                            boundingBox2.y0 - e,
                            boundingBox2.z0 - f,
                            boundingBox2.x1 + 1 - d,
                            boundingBox2.y1 + 1 - e,
                            boundingBox2.z1 + 1 - f,
                            0.0F,
                            0.0F,
                            1.0F,
                            1.0F
                        );
                    }
                }
            }
        }

        tesselator.end();
        RenderSystem.enableDepthTest();
        RenderSystem.enableTexture();
        RenderSystem.popMatrix();
    }

    public void addBoundingBox(BoundingBox boundingBox, List<BoundingBox> list, List<Boolean> list2, DimensionType dimensionType) {
        if (!this.postMainBoxes.containsKey(dimensionType)) {
            this.postMainBoxes.put(dimensionType, Maps.newHashMap());
        }

        if (!this.postPiecesBoxes.containsKey(dimensionType)) {
            this.postPiecesBoxes.put(dimensionType, Maps.newHashMap());
            this.startPiecesMap.put(dimensionType, Maps.newHashMap());
        }

        this.postMainBoxes.get(dimensionType).put(boundingBox.toString(), boundingBox);

        for (int i = 0; i < list.size(); i++) {
            BoundingBox boundingBox2 = list.get(i);
            Boolean boolean_ = list2.get(i);
            this.postPiecesBoxes.get(dimensionType).put(boundingBox2.toString(), boundingBox2);
            this.startPiecesMap.get(dimensionType).put(boundingBox2.toString(), boolean_);
        }
    }

    @Override
    public void clear() {
        this.postMainBoxes.clear();
        this.postPiecesBoxes.clear();
        this.startPiecesMap.clear();
    }
}

