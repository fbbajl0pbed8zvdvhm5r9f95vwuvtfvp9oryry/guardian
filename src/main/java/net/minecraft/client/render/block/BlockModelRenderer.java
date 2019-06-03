package net.minecraft.client.render.block;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import it.unimi.dsi.fastutil.objects.Object2FloatLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import java.util.BitSet;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BakedQuad;
import net.minecraft.client.world.color.BlockColors;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockBiomeView;

@Environment(EnvType.CLIENT)
public class BlockModelRenderer {
    private final BlockColors colors;
    private static final ThreadLocal<BlockModelRenderer.C_33359539> LIGHT_COLOR_CACHE_ENABLED = ThreadLocal.withInitial(
        () -> new BlockModelRenderer.C_33359539()
    );

    public BlockModelRenderer(BlockColors blockColors) {
        this.colors = blockColors;
    }

    public boolean render(
        BlockBiomeView blockBiomeView,
        BakedModel bakedModel,
        BlockState blockState,
        BlockPos blockPos,
        BufferBuilder bufferBuilder,
        boolean bl,
        Random random,
        long l
    ) {
        boolean bl2 = Minecraft.isAmbientOcclusionEnabled() && blockState.getLight() == 0 && bakedModel.useAmbientOcclusion();

        try {
            return bl2
                ? this.tesselateWithAmbientOcclusion(blockBiomeView, bakedModel, blockState, blockPos, bufferBuilder, bl, random, l)
                : this.tesselateWithoutAmbientOcclusion(blockBiomeView, bakedModel, blockState, blockPos, bufferBuilder, bl, random, l);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Tesselating block model");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block model being tesselated");
            CrashReportCategory.addBlockDetails(crashReportCategory, blockPos, blockState);
            crashReportCategory.add("Using AO", bl2);
            throw new CrashException(crashReport);
        }
    }

    public boolean tesselateWithAmbientOcclusion(
        BlockBiomeView blockBiomeView,
        BakedModel bakedModel,
        BlockState blockState,
        BlockPos blockPos,
        BufferBuilder bufferBuilder,
        boolean bl,
        Random random,
        long l
    ) {
        boolean bl2 = false;
        float[] fs = new float[Direction.values().length * 2];
        BitSet bitSet = new BitSet(3);
        BlockModelRenderer.AmbientOcclusionFace ambientOcclusionFace = new BlockModelRenderer.AmbientOcclusionFace();

        for (Direction direction : Direction.values()) {
            random.setSeed(l);
            List<BakedQuad> list = bakedModel.getQuads(blockState, direction, random);
            if (!list.isEmpty() && (!bl || Block.shouldRender(blockState, blockBiomeView, blockPos, direction))) {
                this.tesselateFaceWithAmbientOcclusion(blockBiomeView, blockState, blockPos, bufferBuilder, list, fs, bitSet, ambientOcclusionFace);
                bl2 = true;
            }
        }

        random.setSeed(l);
        List<BakedQuad> list2 = bakedModel.getQuads(blockState, null, random);
        if (!list2.isEmpty()) {
            this.tesselateFaceWithAmbientOcclusion(blockBiomeView, blockState, blockPos, bufferBuilder, list2, fs, bitSet, ambientOcclusionFace);
            bl2 = true;
        }

        return bl2;
    }

    public boolean tesselateWithoutAmbientOcclusion(
        BlockBiomeView blockBiomeView,
        BakedModel bakedModel,
        BlockState blockState,
        BlockPos blockPos,
        BufferBuilder bufferBuilder,
        boolean bl,
        Random random,
        long l
    ) {
        boolean bl2 = false;
        BitSet bitSet = new BitSet(3);

        for (Direction direction : Direction.values()) {
            random.setSeed(l);
            List<BakedQuad> list = bakedModel.getQuads(blockState, direction, random);
            if (!list.isEmpty() && (!bl || Block.shouldRender(blockState, blockBiomeView, blockPos, direction))) {
                int i = blockState.getLightColor(blockBiomeView, blockPos.offset(direction));
                this.tesselateFaceWithoutAmbientOcclusion(blockBiomeView, blockState, blockPos, i, false, bufferBuilder, list, bitSet);
                bl2 = true;
            }
        }

        random.setSeed(l);
        List<BakedQuad> list2 = bakedModel.getQuads(blockState, null, random);
        if (!list2.isEmpty()) {
            this.tesselateFaceWithoutAmbientOcclusion(blockBiomeView, blockState, blockPos, -1, true, bufferBuilder, list2, bitSet);
            bl2 = true;
        }

        return bl2;
    }

    private void tesselateFaceWithAmbientOcclusion(
        BlockBiomeView blockBiomeView,
        BlockState blockState,
        BlockPos blockPos,
        BufferBuilder bufferBuilder,
        List<BakedQuad> list,
        float[] fs,
        BitSet bitSet,
        BlockModelRenderer.AmbientOcclusionFace ambientOcclusionFace
    ) {
        Vec3d vec3d = blockState.getOffset(blockBiomeView, blockPos);
        double d = blockPos.getX() + vec3d.x;
        double e = blockPos.getY() + vec3d.y;
        double f = blockPos.getZ() + vec3d.z;
        int i = 0;

        for (int j = list.size(); i < j; i++) {
            BakedQuad bakedQuad = list.get(i);
            this.computeFaceShape(blockBiomeView, blockState, blockPos, bakedQuad.getVertices(), bakedQuad.getFace(), fs, bitSet);
            ambientOcclusionFace.compute(blockBiomeView, blockState, blockPos, bakedQuad.getFace(), fs, bitSet);
            bufferBuilder.vertices(bakedQuad.getVertices());
            bufferBuilder.lightColor(
                ambientOcclusionFace.lightMap[0], ambientOcclusionFace.lightMap[1], ambientOcclusionFace.lightMap[2], ambientOcclusionFace.lightMap[3]
            );
            if (bakedQuad.hasTint()) {
                int k = this.colors.get(blockState, blockBiomeView, blockPos, bakedQuad.getTintIndex());
                float g = (k >> 16 & 0xFF) / 255.0F;
                float h = (k >> 8 & 0xFF) / 255.0F;
                float l = (k & 0xFF) / 255.0F;
                bufferBuilder.multiplyColor(
                    ambientOcclusionFace.brightness[0] * g, ambientOcclusionFace.brightness[0] * h, ambientOcclusionFace.brightness[0] * l, 4
                );
                bufferBuilder.multiplyColor(
                    ambientOcclusionFace.brightness[1] * g, ambientOcclusionFace.brightness[1] * h, ambientOcclusionFace.brightness[1] * l, 3
                );
                bufferBuilder.multiplyColor(
                    ambientOcclusionFace.brightness[2] * g, ambientOcclusionFace.brightness[2] * h, ambientOcclusionFace.brightness[2] * l, 2
                );
                bufferBuilder.multiplyColor(
                    ambientOcclusionFace.brightness[3] * g, ambientOcclusionFace.brightness[3] * h, ambientOcclusionFace.brightness[3] * l, 1
                );
            } else {
                bufferBuilder.multiplyColor(ambientOcclusionFace.brightness[0], ambientOcclusionFace.brightness[0], ambientOcclusionFace.brightness[0], 4);
                bufferBuilder.multiplyColor(ambientOcclusionFace.brightness[1], ambientOcclusionFace.brightness[1], ambientOcclusionFace.brightness[1], 3);
                bufferBuilder.multiplyColor(ambientOcclusionFace.brightness[2], ambientOcclusionFace.brightness[2], ambientOcclusionFace.brightness[2], 2);
                bufferBuilder.multiplyColor(ambientOcclusionFace.brightness[3], ambientOcclusionFace.brightness[3], ambientOcclusionFace.brightness[3], 1);
            }

            bufferBuilder.postPosition(d, e, f);
        }
    }

    private void computeFaceShape(
        BlockBiomeView blockBiomeView, BlockState blockState, BlockPos blockPos, int[] is, Direction direction, @Nullable float[] fs, BitSet bitSet
    ) {
        float f = 32.0F;
        float g = 32.0F;
        float h = 32.0F;
        float i = -32.0F;
        float j = -32.0F;
        float k = -32.0F;

        for (int l = 0; l < 4; l++) {
            float m = Float.intBitsToFloat(is[l * 7]);
            float n = Float.intBitsToFloat(is[l * 7 + 1]);
            float o = Float.intBitsToFloat(is[l * 7 + 2]);
            f = Math.min(f, m);
            g = Math.min(g, n);
            h = Math.min(h, o);
            i = Math.max(i, m);
            j = Math.max(j, n);
            k = Math.max(k, o);
        }

        if (fs != null) {
            fs[Direction.WEST.getId()] = f;
            fs[Direction.EAST.getId()] = i;
            fs[Direction.DOWN.getId()] = g;
            fs[Direction.UP.getId()] = j;
            fs[Direction.NORTH.getId()] = h;
            fs[Direction.SOUTH.getId()] = k;
            int p = Direction.values().length;
            fs[Direction.WEST.getId() + p] = 1.0F - f;
            fs[Direction.EAST.getId() + p] = 1.0F - i;
            fs[Direction.DOWN.getId() + p] = 1.0F - g;
            fs[Direction.UP.getId() + p] = 1.0F - j;
            fs[Direction.NORTH.getId() + p] = 1.0F - h;
            fs[Direction.SOUTH.getId() + p] = 1.0F - k;
        }

        float q = 1.0E-4F;
        float r = 0.9999F;
        switch (direction) {
            case DOWN:
                bitSet.set(1, f >= 1.0E-4F || h >= 1.0E-4F || i <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, (g < 1.0E-4F || Block.isShapeFullBlock(blockState.getCollisionShape(blockBiomeView, blockPos))) && g == j);
                break;
            case UP:
                bitSet.set(1, f >= 1.0E-4F || h >= 1.0E-4F || i <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, (j > 0.9999F || Block.isShapeFullBlock(blockState.getCollisionShape(blockBiomeView, blockPos))) && g == j);
                break;
            case NORTH:
                bitSet.set(1, f >= 1.0E-4F || g >= 1.0E-4F || i <= 0.9999F || j <= 0.9999F);
                bitSet.set(0, (h < 1.0E-4F || Block.isShapeFullBlock(blockState.getCollisionShape(blockBiomeView, blockPos))) && h == k);
                break;
            case SOUTH:
                bitSet.set(1, f >= 1.0E-4F || g >= 1.0E-4F || i <= 0.9999F || j <= 0.9999F);
                bitSet.set(0, (k > 0.9999F || Block.isShapeFullBlock(blockState.getCollisionShape(blockBiomeView, blockPos))) && h == k);
                break;
            case WEST:
                bitSet.set(1, g >= 1.0E-4F || h >= 1.0E-4F || j <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, (f < 1.0E-4F || Block.isShapeFullBlock(blockState.getCollisionShape(blockBiomeView, blockPos))) && f == i);
                break;
            case EAST:
                bitSet.set(1, g >= 1.0E-4F || h >= 1.0E-4F || j <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, (i > 0.9999F || Block.isShapeFullBlock(blockState.getCollisionShape(blockBiomeView, blockPos))) && f == i);
        }
    }

    private void tesselateFaceWithoutAmbientOcclusion(
        BlockBiomeView blockBiomeView,
        BlockState blockState,
        BlockPos blockPos,
        int i,
        boolean bl,
        BufferBuilder bufferBuilder,
        List<BakedQuad> list,
        BitSet bitSet
    ) {
        Vec3d vec3d = blockState.getOffset(blockBiomeView, blockPos);
        double d = blockPos.getX() + vec3d.x;
        double e = blockPos.getY() + vec3d.y;
        double f = blockPos.getZ() + vec3d.z;
        int j = 0;

        for (int k = list.size(); j < k; j++) {
            BakedQuad bakedQuad = list.get(j);
            if (bl) {
                this.computeFaceShape(blockBiomeView, blockState, blockPos, bakedQuad.getVertices(), bakedQuad.getFace(), null, bitSet);
                BlockPos blockPos2 = bitSet.get(0) ? blockPos.offset(bakedQuad.getFace()) : blockPos;
                i = blockState.getLightColor(blockBiomeView, blockPos2);
            }

            bufferBuilder.vertices(bakedQuad.getVertices());
            bufferBuilder.lightColor(i, i, i, i);
            if (bakedQuad.hasTint()) {
                int l = this.colors.get(blockState, blockBiomeView, blockPos, bakedQuad.getTintIndex());
                float g = (l >> 16 & 0xFF) / 255.0F;
                float h = (l >> 8 & 0xFF) / 255.0F;
                float m = (l & 0xFF) / 255.0F;
                bufferBuilder.multiplyColor(g, h, m, 4);
                bufferBuilder.multiplyColor(g, h, m, 3);
                bufferBuilder.multiplyColor(g, h, m, 2);
                bufferBuilder.multiplyColor(g, h, m, 1);
            }

            bufferBuilder.postPosition(d, e, f);
        }
    }

    public void render(BakedModel bakedModel, float f, float g, float h, float i) {
        this.render(null, bakedModel, f, g, h, i);
    }

    public void render(@Nullable BlockState blockState, BakedModel bakedModel, float f, float g, float h, float i) {
        Random random = new Random();
        long l = 42L;

        for (Direction direction : Direction.values()) {
            random.setSeed(42L);
            this.renderQuads(f, g, h, i, bakedModel.getQuads(blockState, direction, random));
        }

        random.setSeed(42L);
        this.renderQuads(f, g, h, i, bakedModel.getQuads(blockState, null, random));
    }

    public void render(BakedModel bakedModel, BlockState blockState, float f, boolean bl) {
        GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
        int i = this.colors.get(blockState, null, null, 0);
        float g = (i >> 16 & 0xFF) / 255.0F;
        float h = (i >> 8 & 0xFF) / 255.0F;
        float j = (i & 0xFF) / 255.0F;
        if (!bl) {
            GlStateManager.color(f, f, f, 1.0F);
        }

        this.render(blockState, bakedModel, f, g, h, j);
    }

    private void renderQuads(float f, float g, float h, float i, List<BakedQuad> list) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        int j = 0;

        for (int k = list.size(); j < k; j++) {
            BakedQuad bakedQuad = list.get(j);
            bufferBuilder.begin(7, DefaultVertexFormat.BLOCK_NORMALS);
            bufferBuilder.vertices(bakedQuad.getVertices());
            if (bakedQuad.hasTint()) {
                bufferBuilder.setQuadColor(g * f, h * f, i * f);
            } else {
                bufferBuilder.setQuadColor(f, f, f);
            }

            Vec3i vec3i = bakedQuad.getFace().getNormal();
            bufferBuilder.postNormal(vec3i.getX(), vec3i.getY(), vec3i.getZ());
            tessellator.end();
        }
    }

    public static void m_17600867() {
        LIGHT_COLOR_CACHE_ENABLED.get().m_36032002();
    }

    public static void m_91452343() {
        LIGHT_COLOR_CACHE_ENABLED.get().m_05811423();
    }

    @Environment(EnvType.CLIENT)
    public enum AdjacencyData {
        DOWN(
            new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH},
            0.5F,
            true,
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.SOUTH,
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.SOUTH
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.NORTH,
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.NORTH
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.NORTH,
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.NORTH
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.SOUTH,
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.SOUTH
            }
        ),
        UP(
            new Direction[]{Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH},
            1.0F,
            true,
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.SOUTH,
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.SOUTH
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.NORTH,
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.NORTH
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.NORTH,
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.NORTH
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.SOUTH,
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.SOUTH
            }
        ),
        NORTH(
            new Direction[]{Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST},
            0.8F,
            true,
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.FLIP_WEST
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.FLIP_EAST
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.FLIP_EAST
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.FLIP_WEST
            }
        ),
        SOUTH(
            new Direction[]{Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP},
            0.8F,
            true,
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.WEST
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.FLIP_WEST,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.WEST,
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.WEST
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.EAST
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.FLIP_EAST,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.EAST,
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.EAST
            }
        ),
        WEST(
            new Direction[]{Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH},
            0.6F,
            true,
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.SOUTH,
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.SOUTH
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.NORTH,
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.NORTH
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.NORTH,
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.NORTH
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.SOUTH,
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.SOUTH
            }
        ),
        EAST(
            new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH},
            0.6F,
            true,
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.SOUTH,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.SOUTH
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.NORTH,
                BlockModelRenderer.SizeData.FLIP_DOWN,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.DOWN,
                BlockModelRenderer.SizeData.NORTH
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.NORTH,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.FLIP_NORTH,
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.NORTH
            },
            new BlockModelRenderer.SizeData[]{
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.SOUTH,
                BlockModelRenderer.SizeData.FLIP_UP,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.FLIP_SOUTH,
                BlockModelRenderer.SizeData.UP,
                BlockModelRenderer.SizeData.SOUTH
            }
        );

        private final Direction[] corners;
        private final boolean nonCubicWeight;
        private final BlockModelRenderer.SizeData[] vertex1Weights;
        private final BlockModelRenderer.SizeData[] vertex2Weights;
        private final BlockModelRenderer.SizeData[] vertex3Weights;
        private final BlockModelRenderer.SizeData[] vertex4Weights;
        private static final BlockModelRenderer.AdjacencyData[] ALL = Utils.make(new BlockModelRenderer.AdjacencyData[6], adjacencyDatas -> {
            adjacencyDatas[Direction.DOWN.getId()] = DOWN;
            adjacencyDatas[Direction.UP.getId()] = UP;
            adjacencyDatas[Direction.NORTH.getId()] = NORTH;
            adjacencyDatas[Direction.SOUTH.getId()] = SOUTH;
            adjacencyDatas[Direction.WEST.getId()] = WEST;
            adjacencyDatas[Direction.EAST.getId()] = EAST;
        });

        AdjacencyData(
            Direction[] directions,
            float f,
            boolean bl,
            BlockModelRenderer.SizeData[] sizeDatas,
            BlockModelRenderer.SizeData[] sizeDatas2,
            BlockModelRenderer.SizeData[] sizeDatas3,
            BlockModelRenderer.SizeData[] sizeDatas4
        ) {
            this.corners = directions;
            this.nonCubicWeight = bl;
            this.vertex1Weights = sizeDatas;
            this.vertex2Weights = sizeDatas2;
            this.vertex3Weights = sizeDatas3;
            this.vertex4Weights = sizeDatas4;
        }

        public static BlockModelRenderer.AdjacencyData byDirection(Direction direction) {
            return ALL[direction.getId()];
        }
    }

    @Environment(EnvType.CLIENT)
    class AmbientOcclusionFace {
        private final float[] brightness = new float[4];
        private final int[] lightMap = new int[4];

        public AmbientOcclusionFace() {
        }

        public void compute(BlockBiomeView blockBiomeView, BlockState blockState, BlockPos blockPos, Direction direction, float[] fs, BitSet bitSet) {
            BlockPos blockPos2 = bitSet.get(0) ? blockPos.offset(direction) : blockPos;
            BlockModelRenderer.AdjacencyData adjacencyData = BlockModelRenderer.AdjacencyData.byDirection(direction);
            BlockPos.Mutable mutable = new BlockPos.Mutable();
            BlockModelRenderer.C_33359539 c_33359539 = BlockModelRenderer.LIGHT_COLOR_CACHE_ENABLED.get();
            mutable.set(blockPos2).move(adjacencyData.corners[0]);
            BlockState blockState2 = blockBiomeView.getBlockState(mutable);
            int i = c_33359539.m_10124187(blockState2, blockBiomeView, mutable);
            float f = c_33359539.m_49087650(blockState2, blockBiomeView, mutable);
            mutable.set(blockPos2).move(adjacencyData.corners[1]);
            BlockState blockState3 = blockBiomeView.getBlockState(mutable);
            int j = c_33359539.m_10124187(blockState3, blockBiomeView, mutable);
            float g = c_33359539.m_49087650(blockState3, blockBiomeView, mutable);
            mutable.set(blockPos2).move(adjacencyData.corners[2]);
            BlockState blockState4 = blockBiomeView.getBlockState(mutable);
            int k = c_33359539.m_10124187(blockState4, blockBiomeView, mutable);
            float h = c_33359539.m_49087650(blockState4, blockBiomeView, mutable);
            mutable.set(blockPos2).move(adjacencyData.corners[3]);
            BlockState blockState5 = blockBiomeView.getBlockState(mutable);
            int l = c_33359539.m_10124187(blockState5, blockBiomeView, mutable);
            float m = c_33359539.m_49087650(blockState5, blockBiomeView, mutable);
            mutable.set(blockPos2).move(adjacencyData.corners[0]).move(direction);
            boolean bl = blockBiomeView.getBlockState(mutable).getOpacity(blockBiomeView, mutable) == 0;
            mutable.set(blockPos2).move(adjacencyData.corners[1]).move(direction);
            boolean bl2 = blockBiomeView.getBlockState(mutable).getOpacity(blockBiomeView, mutable) == 0;
            mutable.set(blockPos2).move(adjacencyData.corners[2]).move(direction);
            boolean bl3 = blockBiomeView.getBlockState(mutable).getOpacity(blockBiomeView, mutable) == 0;
            mutable.set(blockPos2).move(adjacencyData.corners[3]).move(direction);
            boolean bl4 = blockBiomeView.getBlockState(mutable).getOpacity(blockBiomeView, mutable) == 0;
            float p;
            int q;
            if (!bl3 && !bl) {
                p = f;
                q = i;
            } else {
                mutable.set(blockPos2).move(adjacencyData.corners[0]).move(adjacencyData.corners[2]);
                BlockState blockState6 = blockBiomeView.getBlockState(mutable);
                p = c_33359539.m_49087650(blockState6, blockBiomeView, mutable);
                q = c_33359539.m_10124187(blockState6, blockBiomeView, mutable);
            }

            float t;
            int u;
            if (!bl4 && !bl) {
                t = f;
                u = i;
            } else {
                mutable.set(blockPos2).move(adjacencyData.corners[0]).move(adjacencyData.corners[3]);
                BlockState blockState7 = blockBiomeView.getBlockState(mutable);
                t = c_33359539.m_49087650(blockState7, blockBiomeView, mutable);
                u = c_33359539.m_10124187(blockState7, blockBiomeView, mutable);
            }

            float x;
            int y;
            if (!bl3 && !bl2) {
                x = f;
                y = i;
            } else {
                mutable.set(blockPos2).move(adjacencyData.corners[1]).move(adjacencyData.corners[2]);
                BlockState blockState8 = blockBiomeView.getBlockState(mutable);
                x = c_33359539.m_49087650(blockState8, blockBiomeView, mutable);
                y = c_33359539.m_10124187(blockState8, blockBiomeView, mutable);
            }

            float bb;
            int cb;
            if (!bl4 && !bl2) {
                bb = f;
                cb = i;
            } else {
                mutable.set(blockPos2).move(adjacencyData.corners[1]).move(adjacencyData.corners[3]);
                BlockState blockState9 = blockBiomeView.getBlockState(mutable);
                bb = c_33359539.m_49087650(blockState9, blockBiomeView, mutable);
                cb = c_33359539.m_10124187(blockState9, blockBiomeView, mutable);
            }

            int db = c_33359539.m_10124187(blockState, blockBiomeView, blockPos);
            mutable.set(blockPos).move(direction);
            BlockState blockState10 = blockBiomeView.getBlockState(mutable);
            if (bitSet.get(0) || !blockState10.isSolidRender(blockBiomeView, mutable)) {
                db = c_33359539.m_10124187(blockState10, blockBiomeView, mutable);
            }

            float eb = bitSet.get(0)
                ? c_33359539.m_49087650(blockBiomeView.getBlockState(blockPos2), blockBiomeView, blockPos2)
                : c_33359539.m_49087650(blockBiomeView.getBlockState(blockPos), blockBiomeView, blockPos);
            BlockModelRenderer.AmbientVertexRemap ambientVertexRemap = BlockModelRenderer.AmbientVertexRemap.byDirection(direction);
            if (bitSet.get(1) && adjacencyData.nonCubicWeight) {
                float jb = (m + f + t + eb) * 0.25F;
                float kb = (h + f + p + eb) * 0.25F;
                float lb = (h + g + x + eb) * 0.25F;
                float mb = (m + g + bb + eb) * 0.25F;
                float nb = fs[adjacencyData.vertex1Weights[0].shape] * fs[adjacencyData.vertex1Weights[1].shape];
                float ob = fs[adjacencyData.vertex1Weights[2].shape] * fs[adjacencyData.vertex1Weights[3].shape];
                float pb = fs[adjacencyData.vertex1Weights[4].shape] * fs[adjacencyData.vertex1Weights[5].shape];
                float qb = fs[adjacencyData.vertex1Weights[6].shape] * fs[adjacencyData.vertex1Weights[7].shape];
                float rb = fs[adjacencyData.vertex2Weights[0].shape] * fs[adjacencyData.vertex2Weights[1].shape];
                float sb = fs[adjacencyData.vertex2Weights[2].shape] * fs[adjacencyData.vertex2Weights[3].shape];
                float tb = fs[adjacencyData.vertex2Weights[4].shape] * fs[adjacencyData.vertex2Weights[5].shape];
                float ub = fs[adjacencyData.vertex2Weights[6].shape] * fs[adjacencyData.vertex2Weights[7].shape];
                float vb = fs[adjacencyData.vertex3Weights[0].shape] * fs[adjacencyData.vertex3Weights[1].shape];
                float wb = fs[adjacencyData.vertex3Weights[2].shape] * fs[adjacencyData.vertex3Weights[3].shape];
                float xb = fs[adjacencyData.vertex3Weights[4].shape] * fs[adjacencyData.vertex3Weights[5].shape];
                float yb = fs[adjacencyData.vertex3Weights[6].shape] * fs[adjacencyData.vertex3Weights[7].shape];
                float zb = fs[adjacencyData.vertex4Weights[0].shape] * fs[adjacencyData.vertex4Weights[1].shape];
                float ac = fs[adjacencyData.vertex4Weights[2].shape] * fs[adjacencyData.vertex4Weights[3].shape];
                float bc = fs[adjacencyData.vertex4Weights[4].shape] * fs[adjacencyData.vertex4Weights[5].shape];
                float cc = fs[adjacencyData.vertex4Weights[6].shape] * fs[adjacencyData.vertex4Weights[7].shape];
                this.brightness[ambientVertexRemap.vertex1] = jb * nb + kb * ob + lb * pb + mb * qb;
                this.brightness[ambientVertexRemap.vertex2] = jb * rb + kb * sb + lb * tb + mb * ub;
                this.brightness[ambientVertexRemap.vertex3] = jb * vb + kb * wb + lb * xb + mb * yb;
                this.brightness[ambientVertexRemap.vertex4] = jb * zb + kb * ac + lb * bc + mb * cc;
                int dc = this.blend(l, i, u, db);
                int ec = this.blend(k, i, q, db);
                int fc = this.blend(k, j, y, db);
                int gc = this.blend(l, j, cb, db);
                this.lightMap[ambientVertexRemap.vertex1] = this.blend(dc, ec, fc, gc, nb, ob, pb, qb);
                this.lightMap[ambientVertexRemap.vertex2] = this.blend(dc, ec, fc, gc, rb, sb, tb, ub);
                this.lightMap[ambientVertexRemap.vertex3] = this.blend(dc, ec, fc, gc, vb, wb, xb, yb);
                this.lightMap[ambientVertexRemap.vertex4] = this.blend(dc, ec, fc, gc, zb, ac, bc, cc);
            } else {
                float fb = (m + f + t + eb) * 0.25F;
                float gb = (h + f + p + eb) * 0.25F;
                float hb = (h + g + x + eb) * 0.25F;
                float ib = (m + g + bb + eb) * 0.25F;
                this.lightMap[ambientVertexRemap.vertex1] = this.blend(l, i, u, db);
                this.lightMap[ambientVertexRemap.vertex2] = this.blend(k, i, q, db);
                this.lightMap[ambientVertexRemap.vertex3] = this.blend(k, j, y, db);
                this.lightMap[ambientVertexRemap.vertex4] = this.blend(l, j, cb, db);
                this.brightness[ambientVertexRemap.vertex1] = fb;
                this.brightness[ambientVertexRemap.vertex2] = gb;
                this.brightness[ambientVertexRemap.vertex3] = hb;
                this.brightness[ambientVertexRemap.vertex4] = ib;
            }
        }

        private int blend(int i, int j, int k, int l) {
            if (i == 0) {
                i = l;
            }

            if (j == 0) {
                j = l;
            }

            if (k == 0) {
                k = l;
            }

            return i + j + k + l >> 2 & 16711935;
        }

        private int blend(int i, int j, int k, int l, float f, float g, float h, float m) {
            int n = (int)((i >> 16 & 0xFF) * f + (j >> 16 & 0xFF) * g + (k >> 16 & 0xFF) * h + (l >> 16 & 0xFF) * m) & 0xFF;
            int o = (int)((i & 0xFF) * f + (j & 0xFF) * g + (k & 0xFF) * h + (l & 0xFF) * m) & 0xFF;
            return n << 16 | o;
        }
    }

    @Environment(EnvType.CLIENT)
    enum AmbientVertexRemap {
        DOWN(0, 1, 2, 3),
        UP(2, 3, 0, 1),
        NORTH(3, 0, 1, 2),
        SOUTH(0, 1, 2, 3),
        WEST(3, 0, 1, 2),
        EAST(1, 2, 3, 0);

        private final int vertex1;
        private final int vertex2;
        private final int vertex3;
        private final int vertex4;
        private static final BlockModelRenderer.AmbientVertexRemap[] ALL = Utils.make(new BlockModelRenderer.AmbientVertexRemap[6], ambientVertexRemaps -> {
            ambientVertexRemaps[Direction.DOWN.getId()] = DOWN;
            ambientVertexRemaps[Direction.UP.getId()] = UP;
            ambientVertexRemaps[Direction.NORTH.getId()] = NORTH;
            ambientVertexRemaps[Direction.SOUTH.getId()] = SOUTH;
            ambientVertexRemaps[Direction.WEST.getId()] = WEST;
            ambientVertexRemaps[Direction.EAST.getId()] = EAST;
        });

        AmbientVertexRemap(int i, int j, int k, int l) {
            this.vertex1 = i;
            this.vertex2 = j;
            this.vertex3 = k;
            this.vertex4 = l;
        }

        public static BlockModelRenderer.AmbientVertexRemap byDirection(Direction direction) {
            return ALL[direction.getId()];
        }
    }

    @Environment(EnvType.CLIENT)
    static class C_33359539 {
        private boolean f_28252228;
        private final Object2IntLinkedOpenHashMap<BlockPos> f_17632187 = Utils.make(() -> {
            Object2IntLinkedOpenHashMap<BlockPos> object2IntLinkedOpenHashMap = new Object2IntLinkedOpenHashMap<BlockPos>(100, 0.25F) {
                @Override
                protected void rehash(int i) {
                }
            };
            object2IntLinkedOpenHashMap.defaultReturnValue(Integer.MAX_VALUE);
            return object2IntLinkedOpenHashMap;
        });
        private final Object2FloatLinkedOpenHashMap<BlockPos> f_81835098 = Utils.make(() -> {
            Object2FloatLinkedOpenHashMap<BlockPos> object2FloatLinkedOpenHashMap = new Object2FloatLinkedOpenHashMap<BlockPos>(100, 0.25F) {
                @Override
                protected void rehash(int i) {
                }
            };
            object2FloatLinkedOpenHashMap.defaultReturnValue(Float.NaN);
            return object2FloatLinkedOpenHashMap;
        });

        private C_33359539() {
        }

        public void m_36032002() {
            this.f_28252228 = true;
        }

        public void m_05811423() {
            this.f_28252228 = false;
            this.f_17632187.clear();
            this.f_81835098.clear();
        }

        public int m_10124187(BlockState blockState, BlockBiomeView blockBiomeView, BlockPos blockPos) {
            if (this.f_28252228) {
                int i = this.f_17632187.getInt(blockPos);
                if (i != Integer.MAX_VALUE) {
                    return i;
                }
            }

            int j = blockState.getLightColor(blockBiomeView, blockPos);
            if (this.f_28252228) {
                if (this.f_17632187.size() == 100) {
                    this.f_17632187.removeFirstInt();
                }

                this.f_17632187.put(blockPos.immutable(), j);
            }

            return j;
        }

        public float m_49087650(BlockState blockState, BlockBiomeView blockBiomeView, BlockPos blockPos) {
            if (this.f_28252228) {
                float f = this.f_81835098.getFloat(blockPos);
                if (!Float.isNaN(f)) {
                    return f;
                }
            }

            float g = blockState.getAmbientOcclusionLightLevel(blockBiomeView, blockPos);
            if (this.f_28252228) {
                if (this.f_81835098.size() == 100) {
                    this.f_81835098.removeFirstFloat();
                }

                this.f_81835098.put(blockPos.immutable(), g);
            }

            return g;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum SizeData {
        DOWN(Direction.DOWN, false),
        UP(Direction.UP, false),
        NORTH(Direction.NORTH, false),
        SOUTH(Direction.SOUTH, false),
        WEST(Direction.WEST, false),
        EAST(Direction.EAST, false),
        FLIP_DOWN(Direction.DOWN, true),
        FLIP_UP(Direction.UP, true),
        FLIP_NORTH(Direction.NORTH, true),
        FLIP_SOUTH(Direction.SOUTH, true),
        FLIP_WEST(Direction.WEST, true),
        FLIP_EAST(Direction.EAST, true);

        private final int shape;

        SizeData(Direction direction, boolean bl) {
            this.shape = direction.getId() + (bl ? Direction.values().length : 0);
        }
    }
}

