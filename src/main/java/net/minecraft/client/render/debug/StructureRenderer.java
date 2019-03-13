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
import net.minecraft.world.gen.structure.StructureBox;

@Environment(EnvType.CLIENT)
public class StructureRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private final Map<Integer, Map<String, StructureBox>> startPositions = Maps.newHashMap();
    private final Map<Integer, Map<String, StructureBox>> piecePositions = Maps.newHashMap();
    private final Map<Integer, Map<String, Boolean>> piecesByStart = Maps.newHashMap();

    public StructureRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(long l) {
        Camera camera = this.minecraft.gameRenderer.m_8594964();
        WorldAccess worldAccess = this.minecraft.world;
        int i = worldAccess.getData().getDimension();
        double d = camera.m_0477329().x;
        double e = camera.m_0477329().y;
        double f = camera.m_0477329().z;
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableTexture();
        GlStateManager.disableDepthTest();
        BlockPos blockPos = new BlockPos(camera.m_0477329().x, 0.0, camera.m_0477329().z);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
        GlStateManager.lineWidth(1.0F);
        if (this.startPositions.containsKey(i)) {
            for (StructureBox structureBox : this.startPositions.get(i).values()) {
                if (blockPos.distanceTo(structureBox.minX, structureBox.minY, structureBox.minZ) < 500.0) {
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

        if (this.piecePositions.containsKey(i)) {
            for (Entry<String, StructureBox> entry : this.piecePositions.get(i).entrySet()) {
                String string = entry.getKey();
                StructureBox structureBox2 = entry.getValue();
                Boolean boolean_ = this.piecesByStart.get(i).get(string);
                if (blockPos.distanceTo(structureBox2.minX, structureBox2.minY, structureBox2.minZ) < 500.0) {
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
        GlStateManager.enableDepthTest();
        GlStateManager.enableTexture();
        GlStateManager.popMatrix();
    }

    public void add(StructureBox structureBox, List<StructureBox> list, List<Boolean> list2, int i) {
        if (!this.startPositions.containsKey(i)) {
            this.startPositions.put(i, Maps.newHashMap());
        }

        if (!this.piecePositions.containsKey(i)) {
            this.piecePositions.put(i, Maps.newHashMap());
            this.piecesByStart.put(i, Maps.newHashMap());
        }

        this.startPositions.get(i).put(structureBox.toString(), structureBox);

        for (int j = 0; j < list.size(); j++) {
            StructureBox structureBox2 = list.get(j);
            Boolean boolean_ = list2.get(j);
            this.piecePositions.get(i).put(structureBox2.toString(), structureBox2);
            this.piecesByStart.get(i).put(structureBox2.toString(), boolean_);
        }
    }
}

