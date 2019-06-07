package net.minecraft.client.render.debug;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.structure.StructureBox;

@Environment(EnvType.CLIENT)
public class StructureRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private final Map<DimensionType, Map<String, StructureBox>> startPositions = Maps.newIdentityHashMap();
    private final Map<DimensionType, Map<String, StructureBox>> piecePositions = Maps.newIdentityHashMap();
    private final Map<DimensionType, Map<String, Boolean>> piecesByStart = Maps.newIdentityHashMap();

    public StructureRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(long l) {
        Camera camera = this.minecraft.gameRenderer.m_96156592();
        WorldAccess worldAccess = this.minecraft.world;
        DimensionType dimensionType = worldAccess.getDimension().getType();
        double d = camera.m_10610650().x;
        double e = camera.m_10610650().y;
        double f = camera.m_10610650().z;
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableBoundTexture();
        GlStateManager.disableDepth();
        BlockPos blockPos = new BlockPos(camera.m_10610650().x, 0.0, camera.m_10610650().z);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
        GlStateManager.lineWidth(1.0F);
        if (this.startPositions.containsKey(dimensionType)) {
            for (StructureBox structureBox : this.startPositions.get(dimensionType).values()) {
                if (blockPos.m_53847091(structureBox.m_58967881(), 500.0)) {
                    WorldRenderer.addVerticesForOutlineShape(
                        bufferBuilder,
                        structureBox.minX - d,
                        structureBox.minY - e,
                        structureBox.minZ - f,
                        structureBox.maxX + 1 - d,
                        structureBox.maxY + 1 - e,
                        structureBox.maxZ + 1 - f,
                        1.0F,
                        1.0F,
                        1.0F,
                        1.0F
                    );
                }
            }
        }

        if (this.piecePositions.containsKey(dimensionType)) {
            for (Entry<String, StructureBox> entry : this.piecePositions.get(dimensionType).entrySet()) {
                String string = entry.getKey();
                StructureBox structureBox2 = entry.getValue();
                Boolean boolean_ = this.piecesByStart.get(dimensionType).get(string);
                if (blockPos.m_53847091(structureBox2.m_58967881(), 500.0)) {
                    if (boolean_) {
                        WorldRenderer.addVerticesForOutlineShape(
                            bufferBuilder,
                            structureBox2.minX - d,
                            structureBox2.minY - e,
                            structureBox2.minZ - f,
                            structureBox2.maxX + 1 - d,
                            structureBox2.maxY + 1 - e,
                            structureBox2.maxZ + 1 - f,
                            0.0F,
                            1.0F,
                            0.0F,
                            1.0F
                        );
                    } else {
                        WorldRenderer.addVerticesForOutlineShape(
                            bufferBuilder,
                            structureBox2.minX - d,
                            structureBox2.minY - e,
                            structureBox2.minZ - f,
                            structureBox2.maxX + 1 - d,
                            structureBox2.maxY + 1 - e,
                            structureBox2.maxZ + 1 - f,
                            0.0F,
                            0.0F,
                            1.0F,
                            1.0F
                        );
                    }
                }
            }
        }

        tessellator.end();
        GlStateManager.enableDepth();
        GlStateManager.enableBoundTexture();
        GlStateManager.popMatrix();
    }

    public void add(StructureBox structureBox, List<StructureBox> list, List<Boolean> list2, DimensionType dimensionType) {
        if (!this.startPositions.containsKey(dimensionType)) {
            this.startPositions.put(dimensionType, Maps.newHashMap());
        }

        if (!this.piecePositions.containsKey(dimensionType)) {
            this.piecePositions.put(dimensionType, Maps.newHashMap());
            this.piecesByStart.put(dimensionType, Maps.newHashMap());
        }

        this.startPositions.get(dimensionType).put(structureBox.toString(), structureBox);

        for (int i = 0; i < list.size(); i++) {
            StructureBox structureBox2 = list.get(i);
            Boolean boolean_ = list2.get(i);
            this.piecePositions.get(dimensionType).put(structureBox2.toString(), structureBox2);
            this.piecesByStart.get(dimensionType).put(structureBox2.toString(), boolean_);
        }
    }

    @Override
    public void m_04721891() {
        this.startPositions.clear();
        this.piecePositions.clear();
        this.piecesByStart.clear();
    }
}

