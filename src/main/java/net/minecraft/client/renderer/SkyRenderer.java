package net.minecraft.client.renderer;

import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.dimension.DimensionSpecialEffects;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class SkyRenderer implements AutoCloseable {
    private static final ResourceLocation SUN_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/sun.png");
    private static final ResourceLocation MOON_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/moon_phases.png");
    public static final ResourceLocation END_SKY_LOCATION = ResourceLocation.withDefaultNamespace("textures/environment/end_sky.png");
    public static final ResourceLocation HUB_SKY_LOCATION = ResourceLocation.withDefaultNamespace("textures/block/bedrock.png");
    private static final ResourceLocation PANORAMA_BASE = ResourceLocation.withDefaultNamespace("textures/environment/skynorama/panorama");
    private static final List<ResourceLocation> PANORAMA_SIDES = IntStream.range(0, 6).mapToObj(i -> PANORAMA_BASE.withSuffix("_" + i + ".png")).toList();
    private static final float SKY_DISC_RADIUS = 512.0F;
    private static final int SKY_VERTICES = 10;
    private static final int STAR_COUNT = 1500;
    private static final int END_SKY_QUAD_COUNT = 6;
    private static final int CODE_SKY_QUAD_COUNT = 4;
    public static final ResourceLocation THE_CODE = ResourceLocation.withDefaultNamespace("textures/font/code.png");
    private final GpuBuffer starBuffer;
    private final RenderSystem.AutoStorageIndexBuffer starIndices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
    private final GpuBuffer topSkyBuffer;
    private final GpuBuffer bottomSkyBuffer;
    private final GpuBuffer endSkyBuffer;
    private final GpuBuffer panoramaSkyBuffer = CubeMap.initializeVertices();
    private final GpuBuffer codeSkyBuffer;
    private final GpuBuffer codeTitleBuffer;
    @Nullable
    private SkyRenderer.CachedCubeSky cubeSkyCache;
    private int starIndexCount;

    public SkyRenderer() {
        this.starBuffer = this.buildStars();
        this.endSkyBuffer = buildEndSky();
        this.codeSkyBuffer = buildCodeSky();
        this.codeTitleBuffer = buildCodeTitle();

        try (ByteBufferBuilder byteBufferBuilder = new ByteBufferBuilder(10 * DefaultVertexFormat.POSITION.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
            this.buildSkyDisc(bufferBuilder, 16.0F);

            try (MeshData meshData = bufferBuilder.buildOrThrow()) {
                this.topSkyBuffer = RenderSystem.getDevice()
                    .createBuffer(() -> "Top sky vertex buffer", BufferType.VERTICES, BufferUsage.STATIC_WRITE, meshData.vertexBuffer());
            }

            bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
            this.buildSkyDisc(bufferBuilder, -16.0F);

            try (MeshData meshData2 = bufferBuilder.buildOrThrow()) {
                this.bottomSkyBuffer = RenderSystem.getDevice()
                    .createBuffer(() -> "Bottom sky vertex buffer", BufferType.VERTICES, BufferUsage.STATIC_WRITE, meshData2.vertexBuffer());
            }
        }
    }

    private GpuBuffer buildStars() {
        RandomSource randomSource = RandomSource.create(10842L);
        float f = 100.0F;

        try (ByteBufferBuilder byteBufferBuilder = new ByteBufferBuilder(DefaultVertexFormat.POSITION.getVertexSize() * 1500 * 4)) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);

            for (int i = 0; i < 1500; i++) {
                float g = randomSource.nextFloat() * 2.0F - 1.0F;
                float h = randomSource.nextFloat() * 2.0F - 1.0F;
                float j = randomSource.nextFloat() * 2.0F - 1.0F;
                float k = 0.15F + randomSource.nextFloat() * 0.1F;
                float l = Mth.lengthSquared(g, h, j);
                if (!(l <= 0.010000001F) && !(l >= 1.0F)) {
                    Vector3f vector3f = new Vector3f(g, h, j).normalize(100.0F);
                    float m = (float)(randomSource.nextDouble() * (float) Math.PI * 2.0);
                    Matrix3f matrix3f = new Matrix3f().rotateTowards(new Vector3f(vector3f).negate(), new Vector3f(0.0F, 1.0F, 0.0F)).rotateZ(-m);
                    bufferBuilder.addVertex(new Vector3f(k, -k, 0.0F).mul(matrix3f).add(vector3f));
                    bufferBuilder.addVertex(new Vector3f(k, k, 0.0F).mul(matrix3f).add(vector3f));
                    bufferBuilder.addVertex(new Vector3f(-k, k, 0.0F).mul(matrix3f).add(vector3f));
                    bufferBuilder.addVertex(new Vector3f(-k, -k, 0.0F).mul(matrix3f).add(vector3f));
                }
            }

            try (MeshData meshData = bufferBuilder.buildOrThrow()) {
                this.starIndexCount = meshData.drawState().indexCount();
                return RenderSystem.getDevice()
                    .createBuffer(() -> "Stars vertex buffer", BufferType.VERTICES, BufferUsage.STATIC_WRITE, meshData.vertexBuffer());
            }
        }
    }

    private void buildSkyDisc(VertexConsumer vertexConsumer, float f) {
        float g = Math.signum(f) * 512.0F;
        vertexConsumer.addVertex(0.0F, f, 0.0F);

        for (int i = -180; i <= 180; i += 45) {
            vertexConsumer.addVertex(g * Mth.cos(i * (float) (Math.PI / 180.0)), f, 512.0F * Mth.sin(i * (float) (Math.PI / 180.0)));
        }
    }

    public void renderSkyDisc(RenderTarget renderTarget, float f, float g, float h) {
        RenderSystem.setShaderColor(f, g, h, 1.0F);
        GpuTexture gpuTexture = renderTarget.getColorTexture();
        GpuTexture gpuTexture2 = renderTarget.getDepthTexture();

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(gpuTexture, OptionalInt.empty(), gpuTexture2, OptionalDouble.empty())) {
            renderPass.setPipeline(RenderPipelines.SKY);
            renderPass.setVertexBuffer(0, this.topSkyBuffer);
            renderPass.draw(0, 10);
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void renderDarkDisc(RenderTarget renderTarget) {
        RenderSystem.setShaderColor(0.0F, 0.0F, 0.0F, 1.0F);
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.translate(0.0F, 12.0F, 0.0F);
        GpuTexture gpuTexture = renderTarget.getColorTexture();
        GpuTexture gpuTexture2 = renderTarget.getDepthTexture();

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(gpuTexture, OptionalInt.empty(), gpuTexture2, OptionalDouble.empty())) {
            renderPass.setPipeline(RenderPipelines.SKY);
            renderPass.setVertexBuffer(0, this.bottomSkyBuffer);
            renderPass.draw(0, 10);
        }

        matrix4fStack.popMatrix();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public void renderSunMoonAndStars(
        RenderTarget renderTarget,
        PoseStack poseStack,
        MultiBufferSource.BufferSource bufferSource,
        float f,
        int i,
        float g,
        float h,
        FogParameters fogParameters
    ) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(f * 360.0F));
        this.renderSun(g, bufferSource, poseStack);
        this.renderMoon(i, g, bufferSource, poseStack);
        bufferSource.endBatch();
        if (h > 0.0F) {
            this.renderStars(renderTarget, fogParameters, h, poseStack);
        }

        poseStack.popPose();
    }

    private void renderSun(float f, MultiBufferSource multiBufferSource, PoseStack poseStack) {
        float g = 30.0F;
        float h = 100.0F;
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.celestial(SUN_LOCATION));
        int i = ARGB.white(f);
        Matrix4f matrix4f = poseStack.last().pose();
        vertexConsumer.addVertex(matrix4f, -30.0F, 100.0F, -30.0F).setUv(0.0F, 0.0F).setColor(i);
        vertexConsumer.addVertex(matrix4f, 30.0F, 100.0F, -30.0F).setUv(1.0F, 0.0F).setColor(i);
        vertexConsumer.addVertex(matrix4f, 30.0F, 100.0F, 30.0F).setUv(1.0F, 1.0F).setColor(i);
        vertexConsumer.addVertex(matrix4f, -30.0F, 100.0F, 30.0F).setUv(0.0F, 1.0F).setColor(i);
    }

    private void renderMoon(int i, float f, MultiBufferSource multiBufferSource, PoseStack poseStack) {
        float g = 20.0F;
        int j = i % 4;
        int k = i / 4 % 2;
        float h = (j + 0) / 4.0F;
        float l = (k + 0) / 2.0F;
        float m = (j + 1) / 4.0F;
        float n = (k + 1) / 2.0F;
        float o = 100.0F;
        VertexConsumer vertexConsumer = multiBufferSource.getBuffer(RenderType.celestial(MOON_LOCATION));
        int p = ARGB.white(f);
        Matrix4f matrix4f = poseStack.last().pose();
        vertexConsumer.addVertex(matrix4f, -20.0F, -100.0F, 20.0F).setUv(m, n).setColor(p);
        vertexConsumer.addVertex(matrix4f, 20.0F, -100.0F, 20.0F).setUv(h, n).setColor(p);
        vertexConsumer.addVertex(matrix4f, 20.0F, -100.0F, -20.0F).setUv(h, l).setColor(p);
        vertexConsumer.addVertex(matrix4f, -20.0F, -100.0F, -20.0F).setUv(m, l).setColor(p);
    }

    private void renderStars(RenderTarget renderTarget, FogParameters fogParameters, float f, PoseStack poseStack) {
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.mul(poseStack.last().pose());
        RenderSystem.setShaderColor(f, f, f, f);
        RenderSystem.setShaderFog(FogParameters.NO_FOG);
        RenderPipeline renderPipeline = RenderPipelines.STARS;
        GpuTexture gpuTexture = renderTarget.getColorTexture();
        GpuTexture gpuTexture2 = renderTarget.getDepthTexture();
        GpuBuffer gpuBuffer = this.starIndices.getBuffer(this.starIndexCount);

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(gpuTexture, OptionalInt.empty(), gpuTexture2, OptionalDouble.empty())) {
            renderPass.setPipeline(renderPipeline);
            renderPass.setVertexBuffer(0, this.starBuffer);
            renderPass.setIndexBuffer(gpuBuffer, this.starIndices.type());
            renderPass.drawIndexed(0, this.starIndexCount);
        }

        RenderSystem.setShaderFog(fogParameters);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        matrix4fStack.popMatrix();
    }

    public void renderSunriseAndSunset(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, float f, int i) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
        float g = Mth.sin(f) < 0.0F ? 180.0F : 0.0F;
        poseStack.mulPose(Axis.ZP.rotationDegrees(g));
        poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
        Matrix4f matrix4f = poseStack.last().pose();
        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.sunriseSunset());
        float h = ARGB.alphaFloat(i);
        vertexConsumer.addVertex(matrix4f, 0.0F, 100.0F, 0.0F).setColor(i);
        int j = ARGB.transparent(i);
        int k = 16;

        for (int l = 0; l <= 16; l++) {
            float m = l * (float) (Math.PI * 2) / 16.0F;
            float n = Mth.sin(m);
            float o = Mth.cos(m);
            vertexConsumer.addVertex(matrix4f, n * 120.0F, o * 120.0F, -o * 40.0F * h).setColor(j);
        }

        poseStack.popPose();
    }

    private static GpuBuffer buildEndSky() {
        try (ByteBufferBuilder byteBufferBuilder = new ByteBufferBuilder(24 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

            for (int i = 0; i < 6; i++) {
                Matrix4f matrix4f = new Matrix4f();
                switch (i) {
                    case 1:
                        matrix4f.rotationX((float) (Math.PI / 2));
                        break;
                    case 2:
                        matrix4f.rotationX((float) (-Math.PI / 2));
                        break;
                    case 3:
                        matrix4f.rotationX((float) Math.PI);
                        break;
                    case 4:
                        matrix4f.rotationZ((float) (Math.PI / 2));
                        break;
                    case 5:
                        matrix4f.rotationZ((float) (-Math.PI / 2));
                }

                bufferBuilder.addVertex(matrix4f, -100.0F, -100.0F, -100.0F).setUv(0.0F, 0.0F).setColor(-14145496);
                bufferBuilder.addVertex(matrix4f, -100.0F, -100.0F, 100.0F).setUv(0.0F, 16.0F).setColor(-14145496);
                bufferBuilder.addVertex(matrix4f, 100.0F, -100.0F, 100.0F).setUv(16.0F, 16.0F).setColor(-14145496);
                bufferBuilder.addVertex(matrix4f, 100.0F, -100.0F, -100.0F).setUv(16.0F, 0.0F).setColor(-14145496);
            }

            try (MeshData meshData = bufferBuilder.buildOrThrow()) {
                return RenderSystem.getDevice()
                    .createBuffer(() -> "End sky vertex buffer", BufferType.VERTICES, BufferUsage.STATIC_WRITE, meshData.vertexBuffer());
            }
        }
    }

    public void renderEndSky(RenderTarget renderTarget) {
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        AbstractTexture abstractTexture = textureManager.getTexture(END_SKY_LOCATION);
        abstractTexture.setFilter(TriState.FALSE, false);
        RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        GpuBuffer gpuBuffer = autoStorageIndexBuffer.getBuffer(36);
        GpuTexture gpuTexture = renderTarget.getColorTexture();
        GpuTexture gpuTexture2 = renderTarget.getDepthTexture();

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(gpuTexture, OptionalInt.empty(), gpuTexture2, OptionalDouble.empty())) {
            renderPass.setPipeline(RenderPipelines.END_SKY);
            renderPass.bindSampler("Sampler0", abstractTexture.getTexture());
            renderPass.setVertexBuffer(0, this.endSkyBuffer);
            renderPass.setIndexBuffer(gpuBuffer, autoStorageIndexBuffer.type());
            renderPass.drawIndexed(0, 36);
        }
    }

    private static GpuBuffer buildHubSky(DimensionSpecialEffects.CubeSky cubeSky) {
        try (ByteBufferBuilder byteBufferBuilder = new ByteBufferBuilder(24 * DefaultVertexFormat.POSITION_TEX_COLOR.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);

            for (int i = 0; i < 6; i++) {
                Matrix4f matrix4f = new Matrix4f();
                switch (i) {
                    case 1:
                        matrix4f.rotationX((float) (Math.PI / 2));
                        break;
                    case 2:
                        matrix4f.rotationX((float) (-Math.PI / 2));
                        break;
                    case 3:
                        matrix4f.rotationX((float) Math.PI);
                        break;
                    case 4:
                        matrix4f.rotationZ((float) (Math.PI / 2));
                        break;
                    case 5:
                        matrix4f.rotationZ((float) (-Math.PI / 2));
                }

                float f = cubeSky.size();
                float g = cubeSky.repeats();
                bufferBuilder.addVertex(matrix4f, -f, -f, -f).setUv(0.0F, 0.0F).setColor(-1);
                bufferBuilder.addVertex(matrix4f, -f, -f, f).setUv(0.0F, g).setColor(-1);
                bufferBuilder.addVertex(matrix4f, f, -f, f).setUv(g, g).setColor(-1);
                bufferBuilder.addVertex(matrix4f, f, -f, -f).setUv(g, 0.0F).setColor(-1);
            }

            try (MeshData meshData = bufferBuilder.buildOrThrow()) {
                return RenderSystem.getDevice()
                    .createBuffer(() -> "Hub sky vertex buffer", BufferType.VERTICES, BufferUsage.STATIC_WRITE, meshData.vertexBuffer());
            }
        }
    }

    public void renderCubeSky(DimensionSpecialEffects.CubeSky cubeSky, RenderTarget renderTarget) {
        if (this.cubeSkyCache != null && !this.cubeSkyCache.dasObjekt().equals(cubeSky)) {
            this.cubeSkyCache.close();
            this.cubeSkyCache = null;
        }

        if (this.cubeSkyCache == null) {
            GpuBuffer gpuBuffer = buildHubSky(cubeSky);
            this.cubeSkyCache = new SkyRenderer.CachedCubeSky(cubeSky, cubeSky.textureId().withPath(string -> "textures/" + string + ".png"), gpuBuffer);
        }

        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        AbstractTexture abstractTexture = textureManager.getTexture(this.cubeSkyCache.textureId());
        abstractTexture.setFilter(TriState.FALSE, false);
        RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        GpuBuffer gpuBuffer2 = autoStorageIndexBuffer.getBuffer(36);
        GpuTexture gpuTexture = renderTarget.getColorTexture();
        GpuTexture gpuTexture2 = renderTarget.getDepthTexture();

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(gpuTexture, OptionalInt.empty(), gpuTexture2, OptionalDouble.empty())) {
            renderPass.setPipeline(RenderPipelines.HUB_SKY);
            renderPass.bindSampler("Sampler0", abstractTexture.getTexture());
            renderPass.setVertexBuffer(0, this.cubeSkyCache.buffer());
            renderPass.setIndexBuffer(gpuBuffer2, autoStorageIndexBuffer.type());
            renderPass.drawIndexed(0, 36);
        }
    }

    public void renderPanorama(RenderTarget renderTarget) {
        RenderPipeline renderPipeline = RenderPipelines.PANORAMA;
        GpuTexture gpuTexture = renderTarget.getColorTexture();
        GpuTexture gpuTexture2 = renderTarget.getDepthTexture();
        RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        GpuBuffer gpuBuffer = autoStorageIndexBuffer.getBuffer(36);
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        List<AbstractTexture> list = PANORAMA_SIDES.stream().map(textureManager::getTexture).toList();
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.rotateX((float) Math.PI);

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(gpuTexture, OptionalInt.empty(), gpuTexture2, OptionalDouble.empty())) {
            renderPass.setPipeline(renderPipeline);
            renderPass.setVertexBuffer(0, this.panoramaSkyBuffer);
            renderPass.setIndexBuffer(gpuBuffer, autoStorageIndexBuffer.type());

            for (int i = 0; i < 6; i++) {
                renderPass.bindSampler("Sampler0", list.get(i).getTexture());
                renderPass.drawIndexed(6 * i, 6);
            }
        }

        matrix4fStack.popMatrix();
    }

    private static GpuBuffer buildCodeSky() {
        try (ByteBufferBuilder byteBufferBuilder = new ByteBufferBuilder(16 * DefaultVertexFormat.POSITION_TEX.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);

            for (int i = 0; i < 4; i++) {
                Matrix4f matrix4f = new Matrix4f();
                switch (i) {
                    case 1:
                        matrix4f.rotationY((float) (-Math.PI / 2));
                        break;
                    case 2:
                        matrix4f.rotationY((float) (Math.PI / 2));
                        break;
                    case 3:
                        matrix4f.rotationY((float) Math.PI);
                }

                float f = 100.0F;
                float g = 400.0F;
                bufferBuilder.addVertex(matrix4f, 100.0F, 400.0F, -100.0F).setUv(1.0F, 1.0F);
                bufferBuilder.addVertex(matrix4f, -100.0F, 400.0F, -100.0F).setUv(0.0F, 1.0F);
                bufferBuilder.addVertex(matrix4f, -100.0F, -400.0F, -100.0F).setUv(0.0F, 0.0F);
                bufferBuilder.addVertex(matrix4f, 100.0F, -400.0F, -100.0F).setUv(1.0F, 0.0F);
            }

            try (MeshData meshData = bufferBuilder.buildOrThrow()) {
                return RenderSystem.getDevice()
                    .createBuffer(() -> "Code sky vertex buffer", BufferType.VERTICES, BufferUsage.STATIC_WRITE, meshData.vertexBuffer());
            }
        }
    }

    public void renderCodeSky(RenderTarget renderTarget) {
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        AbstractTexture abstractTexture = textureManager.getTexture(THE_CODE);
        RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        GpuBuffer gpuBuffer = autoStorageIndexBuffer.getBuffer(24);
        GpuTexture gpuTexture = renderTarget.getColorTexture();
        GpuTexture gpuTexture2 = renderTarget.getDepthTexture();

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(gpuTexture, OptionalInt.empty(), gpuTexture2, OptionalDouble.empty())) {
            renderPass.setPipeline(RenderPipelines.CODE_SKY);
            renderPass.bindSampler("Sampler0", abstractTexture.getTexture());
            renderPass.setVertexBuffer(0, this.codeSkyBuffer);
            renderPass.setIndexBuffer(gpuBuffer, autoStorageIndexBuffer.type());
            renderPass.drawIndexed(0, 24);
        }
    }

    private static GpuBuffer buildCodeTitle() {
        try (ByteBufferBuilder byteBufferBuilder = new ByteBufferBuilder(4 * DefaultVertexFormat.POSITION_TEX.getVertexSize())) {
            BufferBuilder bufferBuilder = new BufferBuilder(byteBufferBuilder, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.addVertex(-1.0F, -1.0F, 0.0F).setUv(0.0F, 1.0F);
            bufferBuilder.addVertex(-1.0F, 1.0F, 0.0F).setUv(0.0F, 0.0F);
            bufferBuilder.addVertex(1.0F, 1.0F, 0.0F).setUv(1.0F, 0.0F);
            bufferBuilder.addVertex(1.0F, -1.0F, 0.0F).setUv(1.0F, 1.0F);

            try (MeshData meshData = bufferBuilder.buildOrThrow()) {
                return RenderSystem.getDevice()
                    .createBuffer(() -> "Code title vertex buffer", BufferType.VERTICES, BufferUsage.STATIC_WRITE, meshData.vertexBuffer());
            }
        }
    }

    public void renderCodeSkyForTitle(Minecraft minecraft, float f, float g) {
        RenderSystem.setShaderGameTime(minecraft.tickCount() + 1000L, g);
        AbstractTexture abstractTexture = minecraft.getTextureManager().getTexture(THE_CODE);
        RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        GpuBuffer gpuBuffer = autoStorageIndexBuffer.getBuffer(6);
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f(), ProjectionType.ORTHOGRAPHIC);
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.rotationX((float) Math.PI);
        RenderTarget renderTarget = minecraft.getMainRenderTarget();
        GpuTexture gpuTexture = renderTarget.getColorTexture();
        GpuTexture gpuTexture2 = renderTarget.getDepthTexture();

        try (RenderPass renderPass = RenderSystem.getDevice()
                .createCommandEncoder()
                .createRenderPass(gpuTexture, OptionalInt.empty(), gpuTexture2, OptionalDouble.empty())) {
            renderPass.setPipeline(RenderPipelines.CODE_PANORAMA);
            renderPass.bindSampler("Sampler0", abstractTexture.getTexture());
            renderPass.setVertexBuffer(0, this.codeTitleBuffer);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, f);
            renderPass.setIndexBuffer(gpuBuffer, autoStorageIndexBuffer.type());
            int i = 0;
            renderPass.drawIndexed(0, 6);
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.restoreProjectionMatrix();
        matrix4fStack.popMatrix();
    }

    @Override
    public void close() {
        this.starBuffer.close();
        this.topSkyBuffer.close();
        this.bottomSkyBuffer.close();
        this.endSkyBuffer.close();
        if (this.cubeSkyCache != null) {
            this.cubeSkyCache.close();
        }

        this.panoramaSkyBuffer.close();
        this.codeSkyBuffer.close();
        this.codeTitleBuffer.close();
    }

    @Environment(EnvType.CLIENT)
    record CachedCubeSky(DimensionSpecialEffects.CubeSky dasObjekt, ResourceLocation textureId, GpuBuffer buffer) implements AutoCloseable {
        @Override
        public void close() {
            this.buffer.close();
        }
    }
}

