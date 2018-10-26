package net.minecraft.client.render.debug;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.player.PlayerEntity;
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
    public void render(float f, long l) {
        PlayerEntity playerEntity = this.minecraft.player;
        WorldAccess worldAccess = this.minecraft.world;
        int i = worldAccess.getData().getDimension();
        double d = playerEntity.prevX + (playerEntity.x - playerEntity.prevX) * f;
        double e = playerEntity.prevY + (playerEntity.y - playerEntity.prevY) * f;
        double g = playerEntity.prevZ + (playerEntity.z - playerEntity.prevZ) * f;
        GlStateManager.m_55305366();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableTexture();
        GlStateManager.disableDepthTest();
        BlockPos blockPos = new BlockPos(playerEntity.x, 0.0, playerEntity.z);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
        GlStateManager.m_16290917(1.0F);
        if (this.startPositions.containsKey(i)) {
            for (StructureBox structureBox : this.startPositions.get(i).values()) {
                if (blockPos.distanceTo(structureBox.minX, structureBox.minY, structureBox.minZ) < 500.0) {
                    WorldRenderer.addVerticesForOutlineShape(
                        bufferBuilder,
                        structureBox.minX - d,
                        structureBox.minY - e,
                        structureBox.minZ - g,
                        structureBox.maxX + 1 - d,
                        structureBox.maxY + 1 - e,
                        structureBox.maxZ + 1 - g,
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
                            structureBox2.minZ - g,
                            structureBox2.maxX + 1 - d,
                            structureBox2.maxY + 1 - e,
                            structureBox2.maxZ + 1 - g,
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
                            structureBox2.minZ - g,
                            structureBox2.maxX + 1 - d,
                            structureBox2.maxY + 1 - e,
                            structureBox2.maxZ + 1 - g,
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
        GlStateManager.enableDepthTest();
        GlStateManager.enableTexture();
        GlStateManager.m_23590488();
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

