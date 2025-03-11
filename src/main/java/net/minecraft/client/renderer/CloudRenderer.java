package net.minecraft.client.renderer;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class CloudRenderer extends SimplePreparableReloadListener<Optional<CloudRenderer.TextureData>> implements AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation TEXTURE_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/clouds.png");
    private static final float CELL_SIZE_IN_BLOCKS = 12.0F;
    private static final float HEIGHT_IN_BLOCKS = 4.0F;
    private static final float BLOCKS_PER_SECOND = 0.6F;
    private static final long EMPTY_CELL = 0L;
    private static final int COLOR_OFFSET = 4;
    private static final int NORTH_OFFSET = 3;
    private static final int EAST_OFFSET = 2;
    private static final int SOUTH_OFFSET = 1;
    private static final int WEST_OFFSET = 0;
    private boolean needsRebuild = true;
    private int prevCellX = Integer.MIN_VALUE;
    private int prevCellZ = Integer.MIN_VALUE;
    private CloudRenderer.RelativeCameraPos prevRelativeCameraPos = CloudRenderer.RelativeCameraPos.INSIDE_CLOUDS;
    @Nullable
    private CloudStatus prevType;
    @Nullable
    private CloudRenderer.TextureData texture;
    @Nullable
    private GpuBuffer vertexBuffer = null;
    private int indexCount = 0;
    private final RenderSystem.AutoStorageIndexBuffer indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);

    protected Optional<CloudRenderer.TextureData> prepare(ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        try (
            InputStream inputStream = resourceManager.open(TEXTURE_LOCATION);
            NativeImage nativeImage = NativeImage.read(inputStream);
        ) {
            int i = nativeImage.getWidth();
            int j = nativeImage.getHeight();
            long[] ls = new long[i * j];

            for (int k = 0; k < j; k++) {
                for (int l = 0; l < i; l++) {
                    int m = nativeImage.getPixel(l, k);
                    if (isCellEmpty(m)) {
                        ls[l + k * i] = 0L;
                    } else {
                        boolean bl = isCellEmpty(nativeImage.getPixel(l, Math.floorMod(k - 1, j)));
                        boolean bl2 = isCellEmpty(nativeImage.getPixel(Math.floorMod(l + 1, j), k));
                        boolean bl3 = isCellEmpty(nativeImage.getPixel(l, Math.floorMod(k + 1, j)));
                        boolean bl4 = isCellEmpty(nativeImage.getPixel(Math.floorMod(l - 1, j), k));
                        ls[l + k * i] = packCellData(m, bl, bl2, bl3, bl4);
                    }
                }
            }

            return Optional.of(new CloudRenderer.TextureData(ls, i, j));
        } catch (IOException iOException) {
            LOGGER.error("Failed to load cloud texture", iOException);
            return Optional.empty();
        }
    }

    protected void apply(Optional<CloudRenderer.TextureData> optional, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        this.texture = optional.orElse(null);
        this.needsRebuild = true;
    }

    private static boolean isCellEmpty(int i) {
        return ARGB.alpha(i) < 10;
    }

    private static long packCellData(int i, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        return (long)i << 4 | (bl ? 1 : 0) << 3 | (bl2 ? 1 : 0) << 2 | (bl3 ? 1 : 0) << 1 | (bl4 ? 1 : 0) << 0;
    }

    private static int getColor(long l) {
        return (int)(l >> 4 & 4294967295L);
    }

    private static boolean isNorthEmpty(long l) {
        return (l >> 3 & 1L) != 0L;
    }

    private static boolean isEastEmpty(long l) {
        return (l >> 2 & 1L) != 0L;
    }

    private static boolean isSouthEmpty(long l) {
        return (l >> 1 & 1L) != 0L;
    }

    private static boolean isWestEmpty(long l) {
        return (l >> 0 & 1L) != 0L;
    }

    public void render(int i, CloudStatus cloudStatus, float f, Vec3 vec3, float g) {
        if (this.texture != null) {
            float h = (float)(f - vec3.y);
            float j = h + 4.0F;
            CloudRenderer.RelativeCameraPos relativeCameraPos;
            if (j < 0.0F) {
                relativeCameraPos = CloudRenderer.RelativeCameraPos.ABOVE_CLOUDS;
            } else if (h > 0.0F) {
                relativeCameraPos = CloudRenderer.RelativeCameraPos.BELOW_CLOUDS;
            } else {
                relativeCameraPos = CloudRenderer.RelativeCameraPos.INSIDE_CLOUDS;
            }

            double d = vec3.x + g * 0.030000001F;
            double e = vec3.z + 3.96F;
            double k = this.texture.width * 12.0;
            double l = this.texture.height * 12.0;
            d -= Mth.floor(d / k) * k;
            e -= Mth.floor(e / l) * l;
            int m = Mth.floor(d / 12.0);
            int n = Mth.floor(e / 12.0);
            float o = (float)(d - m * 12.0F);
            float p = (float)(e - n * 12.0F);
            boolean bl = cloudStatus == CloudStatus.FANCY;
            RenderPipeline renderPipeline = bl ? RenderPipelines.CLOUDS : RenderPipelines.FLAT_CLOUDS;
            if (this.needsRebuild
                || m != this.prevCellX
                || n != this.prevCellZ
                || relativeCameraPos != this.prevRelativeCameraPos
                || cloudStatus != this.prevType) {
                this.needsRebuild = false;
                this.prevCellX = m;
                this.prevCellZ = n;
                this.prevRelativeCameraPos = relativeCameraPos;
                this.prevType = cloudStatus;

                try (MeshData meshData = this.buildMesh(Tesselator.getInstance(), m, n, cloudStatus, relativeCameraPos, renderPipeline)) {
                    if (meshData == null) {
                        this.indexCount = 0;
                    } else {
                        if (this.vertexBuffer != null && this.vertexBuffer.size >= meshData.vertexBuffer().remaining()) {
                            CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                            commandEncoder.writeToBuffer(this.vertexBuffer, meshData.vertexBuffer(), 0);
                        } else {
                            if (this.vertexBuffer != null) {
                                this.vertexBuffer.close();
                            }

                            this.vertexBuffer = RenderSystem.getDevice()
                                .createBuffer(() -> "Cloud vertex buffer", BufferType.VERTICES, BufferUsage.DYNAMIC_WRITE, meshData.vertexBuffer());
                        }

                        this.indexCount = meshData.drawState().indexCount();
                    }
                }
            }

            if (this.indexCount != 0) {
                RenderSystem.setShaderColor(ARGB.redFloat(i), ARGB.greenFloat(i), ARGB.blueFloat(i), 1.0F);
                if (bl) {
                    this.draw(RenderPipelines.CLOUDS_DEPTH_ONLY, o, h, p);
                }

                this.draw(renderPipeline, o, h, p);
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    private void draw(RenderPipeline renderPipeline, float f, float g, float h) {
        RenderSystem.setModelOffset(-f, g, -h);
        RenderTarget renderTarget = Minecraft.getInstance().getMainRenderTarget();
        RenderTarget renderTarget2 = Minecraft.getInstance().levelRenderer.getCloudsTarget();
        GpuTexture gpuTexture;
        GpuTexture gpuTexture2;
        if (renderTarget2 != null) {
            gpuTexture = renderTarget2.getColorTexture();
            gpuTexture2 = renderTarget2.getDepthTexture();
        } else {
            gpuTexture = renderTarget.getColorTexture();
            gpuTexture2 = renderTarget.getDepthTexture();
        }

        GpuBuffer gpuBuffer = this.indices.getBuffer(this.indexCount);

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(gpuTexture, OptionalInt.empty(), gpuTexture2, OptionalDouble.empty())) {
            renderPass.setPipeline(renderPipeline);
            renderPass.setIndexBuffer(gpuBuffer, this.indices.type());
            renderPass.setVertexBuffer(0, this.vertexBuffer);
            renderPass.drawIndexed(0, this.indexCount);
        }

        RenderSystem.resetModelOffset();
    }

    @Nullable
    private MeshData buildMesh(
        Tesselator tesselator, int i, int j, CloudStatus cloudStatus, CloudRenderer.RelativeCameraPos relativeCameraPos, RenderPipeline renderPipeline
    ) {
        float f = 0.8F;
        int k = ARGB.colorFromFloat(0.8F, 1.0F, 1.0F, 1.0F);
        int l = ARGB.colorFromFloat(0.8F, 0.9F, 0.9F, 0.9F);
        int m = ARGB.colorFromFloat(0.8F, 0.7F, 0.7F, 0.7F);
        int n = ARGB.colorFromFloat(0.8F, 0.8F, 0.8F, 0.8F);
        BufferBuilder bufferBuilder = tesselator.begin(renderPipeline.getVertexFormatMode(), renderPipeline.getVertexFormat());
        this.buildMesh(relativeCameraPos, bufferBuilder, i, j, m, k, l, n, cloudStatus == CloudStatus.FANCY);
        return bufferBuilder.build();
    }

    private void buildMesh(CloudRenderer.RelativeCameraPos relativeCameraPos, BufferBuilder bufferBuilder, int i, int j, int k, int l, int m, int n, boolean bl) {
        if (this.texture != null) {
            int o = 32;
            long[] ls = this.texture.cells;
            int p = this.texture.width;
            int q = this.texture.height;

            for (int r = -32; r <= 32; r++) {
                for (int s = -32; s <= 32; s++) {
                    int t = Math.floorMod(i + s, p);
                    int u = Math.floorMod(j + r, q);
                    long v = ls[t + u * p];
                    if (v != 0L) {
                        int w = getColor(v);
                        if (bl) {
                            this.buildExtrudedCell(
                                relativeCameraPos, bufferBuilder, ARGB.multiply(k, w), ARGB.multiply(l, w), ARGB.multiply(m, w), ARGB.multiply(n, w), s, r, v
                            );
                        } else {
                            this.buildFlatCell(bufferBuilder, ARGB.multiply(l, w), s, r);
                        }
                    }
                }
            }
        }
    }

    private void buildFlatCell(BufferBuilder bufferBuilder, int i, int j, int k) {
        float f = j * 12.0F;
        float g = f + 12.0F;
        float h = k * 12.0F;
        float l = h + 12.0F;
        bufferBuilder.addVertex(f, 0.0F, h).setColor(i);
        bufferBuilder.addVertex(f, 0.0F, l).setColor(i);
        bufferBuilder.addVertex(g, 0.0F, l).setColor(i);
        bufferBuilder.addVertex(g, 0.0F, h).setColor(i);
    }

    private void buildExtrudedCell(
        CloudRenderer.RelativeCameraPos relativeCameraPos, BufferBuilder bufferBuilder, int i, int j, int k, int l, int m, int n, long o
    ) {
        float f = m * 12.0F;
        float g = f + 12.0F;
        float h = 0.0F;
        float p = 4.0F;
        float q = n * 12.0F;
        float r = q + 12.0F;
        if (relativeCameraPos != CloudRenderer.RelativeCameraPos.BELOW_CLOUDS) {
            bufferBuilder.addVertex(f, 4.0F, q).setColor(j);
            bufferBuilder.addVertex(f, 4.0F, r).setColor(j);
            bufferBuilder.addVertex(g, 4.0F, r).setColor(j);
            bufferBuilder.addVertex(g, 4.0F, q).setColor(j);
        }

        if (relativeCameraPos != CloudRenderer.RelativeCameraPos.ABOVE_CLOUDS) {
            bufferBuilder.addVertex(g, 0.0F, q).setColor(i);
            bufferBuilder.addVertex(g, 0.0F, r).setColor(i);
            bufferBuilder.addVertex(f, 0.0F, r).setColor(i);
            bufferBuilder.addVertex(f, 0.0F, q).setColor(i);
        }

        if (isNorthEmpty(o) && n > 0) {
            bufferBuilder.addVertex(f, 0.0F, q).setColor(l);
            bufferBuilder.addVertex(f, 4.0F, q).setColor(l);
            bufferBuilder.addVertex(g, 4.0F, q).setColor(l);
            bufferBuilder.addVertex(g, 0.0F, q).setColor(l);
        }

        if (isSouthEmpty(o) && n < 0) {
            bufferBuilder.addVertex(g, 0.0F, r).setColor(l);
            bufferBuilder.addVertex(g, 4.0F, r).setColor(l);
            bufferBuilder.addVertex(f, 4.0F, r).setColor(l);
            bufferBuilder.addVertex(f, 0.0F, r).setColor(l);
        }

        if (isWestEmpty(o) && m > 0) {
            bufferBuilder.addVertex(f, 0.0F, r).setColor(k);
            bufferBuilder.addVertex(f, 4.0F, r).setColor(k);
            bufferBuilder.addVertex(f, 4.0F, q).setColor(k);
            bufferBuilder.addVertex(f, 0.0F, q).setColor(k);
        }

        if (isEastEmpty(o) && m < 0) {
            bufferBuilder.addVertex(g, 0.0F, q).setColor(k);
            bufferBuilder.addVertex(g, 4.0F, q).setColor(k);
            bufferBuilder.addVertex(g, 4.0F, r).setColor(k);
            bufferBuilder.addVertex(g, 0.0F, r).setColor(k);
        }

        boolean bl = Math.abs(m) <= 1 && Math.abs(n) <= 1;
        if (bl) {
            bufferBuilder.addVertex(g, 4.0F, q).setColor(j);
            bufferBuilder.addVertex(g, 4.0F, r).setColor(j);
            bufferBuilder.addVertex(f, 4.0F, r).setColor(j);
            bufferBuilder.addVertex(f, 4.0F, q).setColor(j);
            bufferBuilder.addVertex(f, 0.0F, q).setColor(i);
            bufferBuilder.addVertex(f, 0.0F, r).setColor(i);
            bufferBuilder.addVertex(g, 0.0F, r).setColor(i);
            bufferBuilder.addVertex(g, 0.0F, q).setColor(i);
            bufferBuilder.addVertex(g, 0.0F, q).setColor(l);
            bufferBuilder.addVertex(g, 4.0F, q).setColor(l);
            bufferBuilder.addVertex(f, 4.0F, q).setColor(l);
            bufferBuilder.addVertex(f, 0.0F, q).setColor(l);
            bufferBuilder.addVertex(f, 0.0F, r).setColor(l);
            bufferBuilder.addVertex(f, 4.0F, r).setColor(l);
            bufferBuilder.addVertex(g, 4.0F, r).setColor(l);
            bufferBuilder.addVertex(g, 0.0F, r).setColor(l);
            bufferBuilder.addVertex(f, 0.0F, q).setColor(k);
            bufferBuilder.addVertex(f, 4.0F, q).setColor(k);
            bufferBuilder.addVertex(f, 4.0F, r).setColor(k);
            bufferBuilder.addVertex(f, 0.0F, r).setColor(k);
            bufferBuilder.addVertex(g, 0.0F, r).setColor(k);
            bufferBuilder.addVertex(g, 4.0F, r).setColor(k);
            bufferBuilder.addVertex(g, 4.0F, q).setColor(k);
            bufferBuilder.addVertex(g, 0.0F, q).setColor(k);
        }
    }

    public void markForRebuild() {
        this.needsRebuild = true;
    }

    @Override
    public void close() {
        if (this.vertexBuffer != null) {
            this.vertexBuffer.close();
        }
    }

    @Environment(EnvType.CLIENT)
    enum RelativeCameraPos {
        ABOVE_CLOUDS,
        INSIDE_CLOUDS,
        BELOW_CLOUDS;
    }

    @Environment(EnvType.CLIENT)
    public record TextureData(long[] cells, int width, int height) {
    }
}

