package net.minecraft.client.render;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.MappableRingBuffer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SinglePreparationResourceReloader;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class CloudRenderer extends SinglePreparationResourceReloader<Optional<CloudRenderer.CloudCells>> implements AutoCloseable {
    public static final int field_60075 = 16;
    public static final int field_60076 = 32;
    private static final float field_53043 = 12.0F;
    public static final int field_60077 = 2048;
    private static final int field_60082 = MathHelper.ceil(170.66667F);
    public static final int field_60078 = 4;
    public static final int field_60079 = (field_60082 + 1) * 2 * (field_60082 + 1) * 2 / 2;
    public static final int field_60080 = field_60079 * 4 + 54;
    public static final int field_60081 = 48;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Identifier CLOUD_TEXTURE = Identifier.ofVanilla("textures/environment/clouds.png");
    private static final float field_53045 = 0.6F;
    private static final long field_53046 = 0L;
    private static final int field_53047 = 4;
    private static final int field_53048 = 3;
    private static final int field_53049 = 2;
    private static final int field_53050 = 1;
    private static final int field_53051 = 0;
    private boolean rebuild = true;
    private int centerX = Integer.MIN_VALUE;
    private int centerZ = Integer.MIN_VALUE;
    private CloudRenderer.ViewMode viewMode = CloudRenderer.ViewMode.INSIDE_CLOUDS;
    @Nullable
    private CloudRenderMode renderMode;
    @Nullable
    private CloudRenderer.CloudCells cells;
    private int field_60083 = 0;
    private final RenderSystem.ShapeIndexBuffer indexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.DrawMode.QUADS);
    private final MappableRingBuffer field_60073 = new MappableRingBuffer("Cloud UBO", 130, 48);
    private final MappableRingBuffer field_60074 = new MappableRingBuffer("Cloud UTB", 258, field_60080 * 3);

    protected Optional<CloudRenderer.CloudCells> prepare(ResourceManager resourceManager, Profiler profiler) {
        try (
            InputStream inputStream = resourceManager.open(CLOUD_TEXTURE);
            NativeImage nativeImage = NativeImage.read(inputStream);
        ) {
            int i = nativeImage.getWidth();
            int j = nativeImage.getHeight();
            long[] ls = new long[i * j];

            for (int k = 0; k < j; k++) {
                for (int l = 0; l < i; l++) {
                    int m = nativeImage.getColorArgb(l, k);
                    if (isEmpty(m)) {
                        ls[l + k * i] = 0L;
                    } else {
                        boolean bl = isEmpty(nativeImage.getColorArgb(l, Math.floorMod(k - 1, j)));
                        boolean bl2 = isEmpty(nativeImage.getColorArgb(Math.floorMod(l + 1, j), k));
                        boolean bl3 = isEmpty(nativeImage.getColorArgb(l, Math.floorMod(k + 1, j)));
                        boolean bl4 = isEmpty(nativeImage.getColorArgb(Math.floorMod(l - 1, j), k));
                        ls[l + k * i] = packCloudCell(m, bl, bl2, bl3, bl4);
                    }
                }
            }

            return Optional.of(new CloudRenderer.CloudCells(ls, i, j));
        } catch (IOException iOException) {
            LOGGER.error("Failed to load cloud texture", iOException);
            return Optional.empty();
        }
    }

    protected void apply(Optional<CloudRenderer.CloudCells> optional, ResourceManager resourceManager, Profiler profiler) {
        this.cells = optional.orElse(null);
        this.rebuild = true;
    }

    private static boolean isEmpty(int color) {
        return ColorHelper.getAlpha(color) < 10;
    }

    private static long packCloudCell(int color, boolean borderNorth, boolean borderEast, boolean borderSouth, boolean borderWest) {
        return (long)color << 4 | (borderNorth ? 1 : 0) << 3 | (borderEast ? 1 : 0) << 2 | (borderSouth ? 1 : 0) << 1 | (borderWest ? 1 : 0) << 0;
    }

    private static boolean hasBorderNorth(long packed) {
        return (packed >> 3 & 1L) != 0L;
    }

    private static boolean hasBorderEast(long packed) {
        return (packed >> 2 & 1L) != 0L;
    }

    private static boolean hasBorderSouth(long packed) {
        return (packed >> 1 & 1L) != 0L;
    }

    private static boolean hasBorderWest(long packed) {
        return (packed >> 0 & 1L) != 0L;
    }

    public void renderClouds(int color, CloudRenderMode cloudRenderMode, float cloudHeight, Vec3d cameraPos, float cloudsHeight) {
        if (this.cells != null) {
            float f = (float)(cloudHeight - cameraPos.y);
            float g = f + 4.0F;
            CloudRenderer.ViewMode viewMode;
            if (g < 0.0F) {
                viewMode = CloudRenderer.ViewMode.ABOVE_CLOUDS;
            } else if (f > 0.0F) {
                viewMode = CloudRenderer.ViewMode.BELOW_CLOUDS;
            } else {
                viewMode = CloudRenderer.ViewMode.INSIDE_CLOUDS;
            }

            double d = cameraPos.x + cloudsHeight * 0.030000001F;
            double e = cameraPos.z + 3.96F;
            double h = this.cells.width * 12.0;
            double i = this.cells.height * 12.0;
            d -= MathHelper.floor(d / h) * h;
            e -= MathHelper.floor(e / i) * i;
            int j = MathHelper.floor(d / 12.0);
            int k = MathHelper.floor(e / 12.0);
            float l = (float)(d - j * 12.0F);
            float m = (float)(e - k * 12.0F);
            boolean bl = cloudRenderMode == CloudRenderMode.FANCY;
            RenderPipeline renderPipeline = bl ? RenderPipelines.CLOUDS : RenderPipelines.FLAT_CLOUDS;
            if (this.rebuild || j != this.centerX || k != this.centerZ || viewMode != this.viewMode || cloudRenderMode != this.renderMode) {
                this.rebuild = false;
                this.centerX = j;
                this.centerZ = k;
                this.viewMode = viewMode;
                this.renderMode = cloudRenderMode;
                this.field_60074.rotate();

                try (GpuBuffer.MappedView mappedView = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.field_60074.getBlocking(), false, true)) {
                    this.buildCloudCells(viewMode, mappedView.data(), j, k, bl);
                    this.field_60083 = mappedView.data().position() / 3;
                }
            }

            if (this.field_60083 != 0) {
                try (GpuBuffer.MappedView mappedView2 = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.field_60073.getBlocking(), false, true)) {
                    Std140Builder.intoBuffer(mappedView2.data())
                        .putVec4(ColorHelper.getRedFloat(color), ColorHelper.getGreenFloat(color), ColorHelper.getBlueFloat(color), 1.0F)
                        .putVec3(-l, f, -m)
                        .putVec3(12.0F, 4.0F, 12.0F);
                }

                GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
                    .write(RenderSystem.getModelViewMatrix(), new Vector4f(1.0F, 1.0F, 1.0F, 1.0F), new Vector3f(), new Matrix4f(), 0.0F);
                Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
                Framebuffer framebuffer2 = MinecraftClient.getInstance().worldRenderer.getCloudsFramebuffer();
                GpuTexture gpuTexture;
                GpuTexture gpuTexture2;
                if (framebuffer2 != null) {
                    gpuTexture = framebuffer2.getColorAttachment();
                    gpuTexture2 = framebuffer2.getDepthAttachment();
                } else {
                    gpuTexture = framebuffer.getColorAttachment();
                    gpuTexture2 = framebuffer.getDepthAttachment();
                }

                GpuBuffer gpuBuffer = this.indexBuffer.getIndexBuffer(6);

                try (RenderPass renderPass = RenderSystem.getDevice()
                        .createCommandEncoder()
                        .createRenderPass(gpuTexture, OptionalInt.empty(), gpuTexture2, OptionalDouble.empty())) {
                    renderPass.setPipeline(renderPipeline);
                    RenderSystem.bindDefaultUniforms(renderPass);
                    renderPass.setUniform("DynamicTransforms", gpuBufferSlice);
                    renderPass.setIndexBuffer(gpuBuffer, this.indexBuffer.getIndexType());
                    renderPass.setVertexBuffer(0, RenderSystem.getQuadVertexBuffer());
                    renderPass.setUniform("CloudInfo", this.field_60073.getBlocking());
                    renderPass.setUniform("CloudFaces", this.field_60074.getBlocking());
                    if (bl) {
                        renderPass.setPipeline(RenderPipelines.CLOUDS_DEPTH_ONLY);
                        renderPass.drawIndexed(0, 6, this.field_60083);
                    }

                    renderPass.setPipeline(renderPipeline);
                    renderPass.drawIndexed(0, 6, this.field_60083);
                }
            }
        }
    }

    private void buildCloudCells(CloudRenderer.ViewMode viewMode, ByteBuffer byteBuffer, int x, int z, boolean bl) {
        if (this.cells != null) {
            long[] ls = this.cells.cells;
            int i = this.cells.width;
            int j = this.cells.height;

            for (int k = -field_60082; k <= field_60082; k++) {
                for (int l = -field_60082; l <= field_60082; l++) {
                    int m = Math.floorMod(x + l, i);
                    int n = Math.floorMod(z + k, j);
                    long o = ls[m + n * i];
                    if (o != 0L) {
                        if (bl) {
                            this.buildCloudCellFancy(viewMode, byteBuffer, l, k, o);
                        } else {
                            this.buildCloudCellFast(byteBuffer, l, k);
                        }
                    }
                }
            }
        }
    }

    private void buildCloudCellFast(ByteBuffer byteBuffer, int color, int x) {
        this.method_71098(byteBuffer, color, x, Direction.DOWN, 32);
    }

    private void method_71098(ByteBuffer byteBuffer, int i, int j, Direction direction, int k) {
        int l = direction.getIndex() | k;
        l |= (i & 1) << 7;
        l |= (j & 1) << 6;
        byteBuffer.put((byte)(i >> 1)).put((byte)(j >> 1)).put((byte)l);
    }

    private void buildCloudCellFancy(CloudRenderer.ViewMode viewMode, ByteBuffer byteBuffer, int i, int j, long l) {
        if (viewMode != CloudRenderer.ViewMode.BELOW_CLOUDS) {
            this.method_71098(byteBuffer, i, j, Direction.UP, 0);
        }

        if (viewMode != CloudRenderer.ViewMode.ABOVE_CLOUDS) {
            this.method_71098(byteBuffer, i, j, Direction.DOWN, 0);
        }

        if (hasBorderNorth(l) && j > 0) {
            this.method_71098(byteBuffer, i, j, Direction.NORTH, 0);
        }

        if (hasBorderSouth(l) && j < 0) {
            this.method_71098(byteBuffer, i, j, Direction.SOUTH, 0);
        }

        if (hasBorderWest(l) && i > 0) {
            this.method_71098(byteBuffer, i, j, Direction.WEST, 0);
        }

        if (hasBorderEast(l) && i < 0) {
            this.method_71098(byteBuffer, i, j, Direction.EAST, 0);
        }

        boolean bl = Math.abs(i) <= 1 && Math.abs(j) <= 1;
        if (bl) {
            for (Direction direction : Direction.values()) {
                this.method_71098(byteBuffer, i, j, direction, 16);
            }
        }
    }

    public void scheduleTerrainUpdate() {
        this.rebuild = true;
    }

    public void method_71099() {
        this.field_60073.rotate();
    }

    @Override
    public void close() {
        this.field_60073.close();
        this.field_60074.close();
    }

    @Environment(EnvType.CLIENT)
    public record CloudCells(long[] cells, int width, int height) {
    }

    @Environment(EnvType.CLIENT)
    enum ViewMode {
        ABOVE_CLOUDS,
        INSIDE_CLOUDS,
        BELOW_CLOUDS;
    }
}

