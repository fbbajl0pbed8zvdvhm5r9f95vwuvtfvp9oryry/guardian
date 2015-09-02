package net.minecraft.client.render.block;

import com.google.common.collect.Iterables;
import java.util.BitSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BakedQuad;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public class BlockModelRenderer {
    public boolean render(WorldView worldView, BakedModel bakedModel, BlockState blockState, BlockPos blockPos, BufferBuilder bufferBuilder) {
        Block block = blockState.getBlock();
        block.updateShape(worldView, blockPos);
        return this.render(worldView, bakedModel, blockState, blockPos, bufferBuilder, true);
    }

    public boolean render(WorldView worldView, BakedModel bakedModel, BlockState blockState, BlockPos blockPos, BufferBuilder bufferBuilder, boolean bl) {
        boolean bl2 = Minecraft.isAmbientOcclusionEnabled() && blockState.getBlock().getLight() == 0 && bakedModel.useAmbientOcclusion();

        try {
            return bl2
                ? this.tesselateWithAmbientOcclusion(worldView, bakedModel, blockState, blockPos, bufferBuilder, bl)
                : this.tesselateWithoutAmbientOcclusion(worldView, bakedModel, blockState, blockPos, bufferBuilder, bl);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Tesselating block model");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Block model being tesselated");
            CrashReportCategory.addBlockDetails(crashReportCategory, blockPos, blockState);
            crashReportCategory.add("Using AO", bl2);
            throw new CrashException(crashReport);
        }
    }

    public boolean tesselateWithAmbientOcclusion(
        WorldView worldView, BakedModel bakedModel, BlockState blockState, BlockPos blockPos, BufferBuilder bufferBuilder, boolean bl
    ) {
        Block block = blockState.getBlock();
        boolean bl2 = false;
        float[] fs = new float[Direction.values().length * 2];
        BitSet bitSet = new BitSet(3);
        BlockModelRenderer.AmbientOcclusionFace ambientOcclusionFace = new BlockModelRenderer.AmbientOcclusionFace();
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        for (Direction direction : Direction.values()) {
            Iterable<BakedQuad> iterable = bakedModel.getQuads(blockState, blockPos, direction);
            if (!Iterables.isEmpty(iterable)) {
                pooledMutable.m_68908930(blockPos).m_12314202(direction);
                if (!bl || block.shouldRenderFace(worldView, pooledMutable, direction)) {
                    this.tesselateFaceWithAmbientOcclusion(worldView, block, blockPos, bufferBuilder, iterable, fs, bitSet, ambientOcclusionFace);
                    bl2 = true;
                }
            }
        }

        pooledMutable.release();
        Iterable<BakedQuad> iterable2 = bakedModel.getQuads(blockState, blockPos);
        if (!Iterables.isEmpty(iterable2)) {
            this.tesselateFaceWithAmbientOcclusion(worldView, block, blockPos, bufferBuilder, iterable2, fs, bitSet, ambientOcclusionFace);
            bl2 = true;
        }

        return bl2;
    }

    public boolean tesselateWithoutAmbientOcclusion(
        WorldView worldView, BakedModel bakedModel, BlockState blockState, BlockPos blockPos, BufferBuilder bufferBuilder, boolean bl
    ) {
        Block block = blockState.getBlock();
        boolean bl2 = false;
        BitSet bitSet = new BitSet(3);

        for (Direction direction : Direction.values()) {
            Iterable<BakedQuad> iterable = bakedModel.getQuads(blockState, blockPos, direction);
            if (!Iterables.isEmpty(iterable)) {
                BlockPos blockPos2 = blockPos.offset(direction);
                if (!bl || block.shouldRenderFace(worldView, blockPos2, direction)) {
                    int k = block.getLightColor(worldView, blockPos2);
                    this.tesselateFaceWithoutAmbientOcclusion(worldView, block, blockPos, direction, k, false, bufferBuilder, iterable, bitSet);
                    bl2 = true;
                }
            }
        }

        Iterable<BakedQuad> iterable2 = bakedModel.getQuads(blockState, blockPos);
        if (!Iterables.isEmpty(iterable2)) {
            this.tesselateFaceWithoutAmbientOcclusion(worldView, block, blockPos, null, -1, true, bufferBuilder, iterable2, bitSet);
            bl2 = true;
        }

        return bl2;
    }

    private void tesselateFaceWithAmbientOcclusion(
        WorldView worldView,
        Block block,
        BlockPos blockPos,
        BufferBuilder bufferBuilder,
        Iterable<BakedQuad> iterable,
        float[] fs,
        BitSet bitSet,
        BlockModelRenderer.AmbientOcclusionFace ambientOcclusionFace
    ) {
        double d = blockPos.getX();
        double e = blockPos.getY();
        double f = blockPos.getZ();
        Block.OffsetType offsetType = block.getOffsetType();
        if (offsetType != Block.OffsetType.NONE) {
            long l = MathHelper.hashCode(blockPos);
            d += ((float)(l >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            f += ((float)(l >> 24 & 15L) / 15.0F - 0.5) * 0.5;
            if (offsetType == Block.OffsetType.XYZ) {
                e += ((float)(l >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            }
        }

        for (BakedQuad bakedQuad : iterable) {
            this.computeFaceShape(block, bakedQuad.getVertices(), bakedQuad.getFace(), fs, bitSet);
            ambientOcclusionFace.compute(worldView, block, blockPos, bakedQuad.getFace(), fs, bitSet);
            bufferBuilder.vertices(bakedQuad.getVertices());
            bufferBuilder.lightColor(
                ambientOcclusionFace.lightMap[0], ambientOcclusionFace.lightMap[1], ambientOcclusionFace.lightMap[2], ambientOcclusionFace.lightMap[3]
            );
            if (bakedQuad.hasTint()) {
                int i = block.getColor(worldView, blockPos, bakedQuad.getTintIndex());
                if (GameRenderer.anaglyphEnabled) {
                    i = TextureUtil.getAnaglyphColor(i);
                }

                float g = (i >> 16 & 0xFF) / 255.0F;
                float h = (i >> 8 & 0xFF) / 255.0F;
                float j = (i & 0xFF) / 255.0F;
                bufferBuilder.multiplyColor(
                    ambientOcclusionFace.brightness[0] * g, ambientOcclusionFace.brightness[0] * h, ambientOcclusionFace.brightness[0] * j, 4
                );
                bufferBuilder.multiplyColor(
                    ambientOcclusionFace.brightness[1] * g, ambientOcclusionFace.brightness[1] * h, ambientOcclusionFace.brightness[1] * j, 3
                );
                bufferBuilder.multiplyColor(
                    ambientOcclusionFace.brightness[2] * g, ambientOcclusionFace.brightness[2] * h, ambientOcclusionFace.brightness[2] * j, 2
                );
                bufferBuilder.multiplyColor(
                    ambientOcclusionFace.brightness[3] * g, ambientOcclusionFace.brightness[3] * h, ambientOcclusionFace.brightness[3] * j, 1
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

    private void computeFaceShape(Block block, int[] is, Direction direction, float[] fs, BitSet bitSet) {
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
            fs[Direction.WEST.getId() + Direction.values().length] = 1.0F - f;
            fs[Direction.EAST.getId() + Direction.values().length] = 1.0F - i;
            fs[Direction.DOWN.getId() + Direction.values().length] = 1.0F - g;
            fs[Direction.UP.getId() + Direction.values().length] = 1.0F - j;
            fs[Direction.NORTH.getId() + Direction.values().length] = 1.0F - h;
            fs[Direction.SOUTH.getId() + Direction.values().length] = 1.0F - k;
        }

        float p = 1.0E-4F;
        float q = 0.9999F;
        switch (direction) {
            case DOWN:
                bitSet.set(1, f >= 1.0E-4F || h >= 1.0E-4F || i <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, (g < 1.0E-4F || block.isCube()) && g == j);
                break;
            case UP:
                bitSet.set(1, f >= 1.0E-4F || h >= 1.0E-4F || i <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, (j > 0.9999F || block.isCube()) && g == j);
                break;
            case NORTH:
                bitSet.set(1, f >= 1.0E-4F || g >= 1.0E-4F || i <= 0.9999F || j <= 0.9999F);
                bitSet.set(0, (h < 1.0E-4F || block.isCube()) && h == k);
                break;
            case SOUTH:
                bitSet.set(1, f >= 1.0E-4F || g >= 1.0E-4F || i <= 0.9999F || j <= 0.9999F);
                bitSet.set(0, (k > 0.9999F || block.isCube()) && h == k);
                break;
            case WEST:
                bitSet.set(1, g >= 1.0E-4F || h >= 1.0E-4F || j <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, (f < 1.0E-4F || block.isCube()) && f == i);
                break;
            case EAST:
                bitSet.set(1, g >= 1.0E-4F || h >= 1.0E-4F || j <= 0.9999F || k <= 0.9999F);
                bitSet.set(0, (i > 0.9999F || block.isCube()) && f == i);
        }
    }

    private void tesselateFaceWithoutAmbientOcclusion(
        WorldView worldView,
        Block block,
        BlockPos blockPos,
        Direction direction,
        int i,
        boolean bl,
        BufferBuilder bufferBuilder,
        Iterable<BakedQuad> iterable,
        BitSet bitSet
    ) {
        double d = blockPos.getX();
        double e = blockPos.getY();
        double f = blockPos.getZ();
        Block.OffsetType offsetType = block.getOffsetType();
        if (offsetType != Block.OffsetType.NONE) {
            int j = blockPos.getX();
            int k = blockPos.getZ();
            long l = j * 3129871 ^ k * 116129781L;
            l = l * l * 42317861L + l * 11L;
            d += ((float)(l >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            f += ((float)(l >> 24 & 15L) / 15.0F - 0.5) * 0.5;
            if (offsetType == Block.OffsetType.XYZ) {
                e += ((float)(l >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            }
        }

        for (BakedQuad bakedQuad : iterable) {
            if (bl) {
                this.computeFaceShape(block, bakedQuad.getVertices(), bakedQuad.getFace(), null, bitSet);
                i = bitSet.get(0) ? block.getLightColor(worldView, blockPos.offset(bakedQuad.getFace())) : block.getLightColor(worldView, blockPos);
            }

            bufferBuilder.vertices(bakedQuad.getVertices());
            bufferBuilder.lightColor(i, i, i, i);
            if (bakedQuad.hasTint()) {
                int m = block.getColor(worldView, blockPos, bakedQuad.getTintIndex());
                if (GameRenderer.anaglyphEnabled) {
                    m = TextureUtil.getAnaglyphColor(m);
                }

                float g = (m >> 16 & 0xFF) / 255.0F;
                float h = (m >> 8 & 0xFF) / 255.0F;
                float n = (m & 0xFF) / 255.0F;
                bufferBuilder.multiplyColor(g, h, n, 4);
                bufferBuilder.multiplyColor(g, h, n, 3);
                bufferBuilder.multiplyColor(g, h, n, 2);
                bufferBuilder.multiplyColor(g, h, n, 1);
            }

            bufferBuilder.postPosition(d, e, f);
        }
    }

    public void render(BakedModel bakedModel, float f, float g, float h, float i) {
        this.render(null, bakedModel, f, g, h, i);
    }

    public void render(BlockState blockState, BakedModel bakedModel, float f, float g, float h, float i) {
        for (Direction direction : Direction.values()) {
            this.renderQuads(f, g, h, i, bakedModel.getQuads(blockState, null, direction));
        }

        this.renderQuads(f, g, h, i, bakedModel.getQuads(blockState, null));
    }

    public void render(BakedModel bakedModel, BlockState blockState, float f, boolean bl) {
        Block block = blockState.getBlock();
        block.resetShape();
        GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
        int i = block.getColor(block.getStateForRendering(blockState));
        if (GameRenderer.anaglyphEnabled) {
            i = TextureUtil.getAnaglyphColor(i);
        }

        float g = (i >> 16 & 0xFF) / 255.0F;
        float h = (i >> 8 & 0xFF) / 255.0F;
        float j = (i & 0xFF) / 255.0F;
        if (!bl) {
            GlStateManager.color4f(f, f, f, 1.0F);
        }

        this.render(blockState, bakedModel, f, g, h, j);
    }

    private void renderQuads(float f, float g, float h, float i, Iterable<BakedQuad> iterable) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();

        for (BakedQuad bakedQuad : iterable) {
            bufferBuilder.begin(7, DefaultVertexFormat.BLOCK_NORMALS);
            bufferBuilder.vertices(bakedQuad.getVertices());
            if (bakedQuad.hasTint()) {
                bufferBuilder.setQuadColor(g * f, h * f, i * f);
            } else {
                bufferBuilder.setQuadColor(f, f, f);
            }

            Vec3i vec3i = bakedQuad.getFace().getNormal();
            bufferBuilder.postNormal(vec3i.getX(), vec3i.getY(), vec3i.getZ());
            tesselator.end();
        }
    }

    @Environment(EnvType.CLIENT)
    public enum AdjacencyData {
        DOWN(
            new Direction[]{Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH},
            0.5F,
            false,
            new BlockModelRenderer.SizeData[0],
            new BlockModelRenderer.SizeData[0],
            new BlockModelRenderer.SizeData[0],
            new BlockModelRenderer.SizeData[0]
        ),
        UP(
            new Direction[]{Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH},
            1.0F,
            false,
            new BlockModelRenderer.SizeData[0],
            new BlockModelRenderer.SizeData[0],
            new BlockModelRenderer.SizeData[0],
            new BlockModelRenderer.SizeData[0]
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

        protected final Direction[] corners;
        protected final float weight;
        protected final boolean nonCubicWeight;
        protected final BlockModelRenderer.SizeData[] vertex1Weights;
        protected final BlockModelRenderer.SizeData[] vertex2Weights;
        protected final BlockModelRenderer.SizeData[] vertex3Weights;
        protected final BlockModelRenderer.SizeData[] vertex4Weights;
        private static final BlockModelRenderer.AdjacencyData[] ALL = new BlockModelRenderer.AdjacencyData[6];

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
            this.weight = f;
            this.nonCubicWeight = bl;
            this.vertex1Weights = sizeDatas;
            this.vertex2Weights = sizeDatas2;
            this.vertex3Weights = sizeDatas3;
            this.vertex4Weights = sizeDatas4;
        }

        public static BlockModelRenderer.AdjacencyData byDirection(Direction direction) {
            return ALL[direction.getId()];
        }

        static {
            ALL[Direction.DOWN.getId()] = DOWN;
            ALL[Direction.UP.getId()] = UP;
            ALL[Direction.NORTH.getId()] = NORTH;
            ALL[Direction.SOUTH.getId()] = SOUTH;
            ALL[Direction.WEST.getId()] = WEST;
            ALL[Direction.EAST.getId()] = EAST;
        }
    }

    @Environment(EnvType.CLIENT)
    class AmbientOcclusionFace {
        private final float[] brightness = new float[4];
        private final int[] lightMap = new int[4];

        public AmbientOcclusionFace() {
        }

        public void compute(WorldView worldView, Block block, BlockPos blockPos, Direction direction, float[] fs, BitSet bitSet) {
            BlockPos blockPos2 = bitSet.get(0) ? blockPos.offset(direction) : blockPos;
            BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();
            BlockModelRenderer.AdjacencyData adjacencyData = BlockModelRenderer.AdjacencyData.byDirection(direction);
            BlockPos.PooledMutable pooledMutable2 = BlockPos.PooledMutable.of(blockPos2).m_12314202(adjacencyData.corners[0]);
            BlockPos.PooledMutable pooledMutable3 = BlockPos.PooledMutable.of(blockPos2).m_12314202(adjacencyData.corners[1]);
            BlockPos.PooledMutable pooledMutable4 = BlockPos.PooledMutable.of(blockPos2).m_12314202(adjacencyData.corners[2]);
            BlockPos.PooledMutable pooledMutable5 = BlockPos.PooledMutable.of(blockPos2).m_12314202(adjacencyData.corners[3]);
            int i = block.getLightColor(worldView, pooledMutable2);
            int j = block.getLightColor(worldView, pooledMutable3);
            int k = block.getLightColor(worldView, pooledMutable4);
            int l = block.getLightColor(worldView, pooledMutable5);
            float f = worldView.getBlockState(pooledMutable2).getBlock().getAmbientOcclusionLight();
            float g = worldView.getBlockState(pooledMutable3).getBlock().getAmbientOcclusionLight();
            float h = worldView.getBlockState(pooledMutable4).getBlock().getAmbientOcclusionLight();
            float m = worldView.getBlockState(pooledMutable5).getBlock().getAmbientOcclusionLight();
            boolean bl = worldView.getBlockState(pooledMutable.m_68908930(pooledMutable2).m_12314202(direction)).getBlock().isTranslucent();
            boolean bl2 = worldView.getBlockState(pooledMutable.m_68908930(pooledMutable3).m_12314202(direction)).getBlock().isTranslucent();
            boolean bl3 = worldView.getBlockState(pooledMutable.m_68908930(pooledMutable4).m_12314202(direction)).getBlock().isTranslucent();
            boolean bl4 = worldView.getBlockState(pooledMutable.m_68908930(pooledMutable5).m_12314202(direction)).getBlock().isTranslucent();
            float p;
            int q;
            if (!bl3 && !bl) {
                p = f;
                q = i;
            } else {
                BlockPos blockPos3 = pooledMutable.m_68908930(pooledMutable2).m_12314202(adjacencyData.corners[2]);
                p = worldView.getBlockState(blockPos3).getBlock().getAmbientOcclusionLight();
                q = block.getLightColor(worldView, blockPos3);
            }

            float t;
            int u;
            if (!bl4 && !bl) {
                t = f;
                u = i;
            } else {
                BlockPos blockPos4 = pooledMutable.m_68908930(pooledMutable2).m_12314202(adjacencyData.corners[3]);
                t = worldView.getBlockState(blockPos4).getBlock().getAmbientOcclusionLight();
                u = block.getLightColor(worldView, blockPos4);
            }

            float x;
            int y;
            if (!bl3 && !bl2) {
                x = g;
                y = j;
            } else {
                BlockPos blockPos5 = pooledMutable.m_68908930(pooledMutable3).m_12314202(adjacencyData.corners[2]);
                x = worldView.getBlockState(blockPos5).getBlock().getAmbientOcclusionLight();
                y = block.getLightColor(worldView, blockPos5);
            }

            float bb;
            int cb;
            if (!bl4 && !bl2) {
                bb = g;
                cb = j;
            } else {
                BlockPos blockPos6 = pooledMutable.m_68908930(pooledMutable3).m_12314202(adjacencyData.corners[3]);
                bb = worldView.getBlockState(blockPos6).getBlock().getAmbientOcclusionLight();
                cb = block.getLightColor(worldView, blockPos6);
            }

            int db = block.getLightColor(worldView, blockPos);
            if (bitSet.get(0) || !worldView.getBlockState(blockPos.offset(direction)).getBlock().isSolidRender()) {
                db = block.getLightColor(worldView, blockPos.offset(direction));
            }

            float eb = bitSet.get(0)
                ? worldView.getBlockState(blockPos2).getBlock().getAmbientOcclusionLight()
                : worldView.getBlockState(blockPos).getBlock().getAmbientOcclusionLight();
            BlockModelRenderer.AmbientVertexRemap ambientVertexRemap = BlockModelRenderer.AmbientVertexRemap.byDirection(direction);
            pooledMutable.release();
            pooledMutable2.release();
            pooledMutable3.release();
            pooledMutable4.release();
            pooledMutable5.release();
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
        private static final BlockModelRenderer.AmbientVertexRemap[] ALL = new BlockModelRenderer.AmbientVertexRemap[6];

        AmbientVertexRemap(int i, int j, int k, int l) {
            this.vertex1 = i;
            this.vertex2 = j;
            this.vertex3 = k;
            this.vertex4 = l;
        }

        public static BlockModelRenderer.AmbientVertexRemap byDirection(Direction direction) {
            return ALL[direction.getId()];
        }

        static {
            ALL[Direction.DOWN.getId()] = DOWN;
            ALL[Direction.UP.getId()] = UP;
            ALL[Direction.NORTH.getId()] = NORTH;
            ALL[Direction.SOUTH.getId()] = SOUTH;
            ALL[Direction.WEST.getId()] = WEST;
            ALL[Direction.EAST.getId()] = EAST;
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

        protected final int shape;

        SizeData(Direction direction, boolean bl) {
            this.shape = direction.getId() + (bl ? Direction.values().length : 0);
        }
    }
}

