package net.minecraft.client.render;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.SortedSet;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.DynamicUniforms;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.gl.SimpleFramebufferFactory;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.render.block.entity.BlockEntityRenderManager;
import net.minecraft.client.render.block.entity.state.BlockEntityRenderState;
import net.minecraft.client.render.chunk.AbstractChunkRenderData;
import net.minecraft.client.render.chunk.Buffers;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.render.chunk.ChunkRenderData;
import net.minecraft.client.render.chunk.ChunkRendererRegionBuilder;
import net.minecraft.client.render.chunk.NormalizedRelativePos;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.OrderedRenderCommandQueueImpl;
import net.minecraft.client.render.command.RenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.EntityRenderStates;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.model.ModelBaker;
import net.minecraft.client.util.Handle;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.Brightness;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.BlockBreakingInfo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.registry.Registries;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SynchronousResourceReloader;
import net.minecraft.util.Colors;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.annotation.Debug;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.profiler.Profilers;
import net.minecraft.world.BlockRenderView;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.tick.TickManager;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldRenderer implements SynchronousResourceReloader, AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Identifier TRANSPARENCY = Identifier.ofVanilla("transparency");
    private static final Identifier ENTITY_OUTLINE = Identifier.ofVanilla("entity_outline");
    public static final int field_32759 = 16;
    public static final int field_34812 = 8;
    public static final int field_54162 = 32;
    private static final int field_54163 = 15;
    private final MinecraftClient client;
    private final EntityRenderManager entityRenderManager;
    private final BlockEntityRenderManager blockEntityRenderManager;
    private final BufferBuilderStorage bufferBuilders;
    private final SkyRendering skyRendering = new SkyRendering();
    private final CloudRenderer cloudRenderer = new CloudRenderer();
    private final WorldBorderRendering worldBorderRendering = new WorldBorderRendering();
    private final WeatherRendering weatherRendering = new WeatherRendering();
    private final SubmittableBatch particleBatch = new SubmittableBatch();
    @Nullable
    private ClientWorld world;
    private final ChunkRenderingDataPreparer chunkRenderingDataPreparer = new ChunkRenderingDataPreparer();
    private final ObjectArrayList<ChunkBuilder.BuiltChunk> builtChunks = new ObjectArrayList<>(10000);
    private final ObjectArrayList<ChunkBuilder.BuiltChunk> nearbyChunks = new ObjectArrayList<>(50);
    @Nullable
    private BuiltChunkStorage chunks;
    private int ticks;
    private final Int2ObjectMap<BlockBreakingInfo> blockBreakingInfos = new Int2ObjectOpenHashMap<>();
    private final Long2ObjectMap<SortedSet<BlockBreakingInfo>> blockBreakingProgressions = new Long2ObjectOpenHashMap<>();
    @Nullable
    private Framebuffer entityOutlineFramebuffer;
    private final DefaultFramebufferSet framebufferSet = new DefaultFramebufferSet();
    private int cameraChunkX = Integer.MIN_VALUE;
    private int cameraChunkY = Integer.MIN_VALUE;
    private int cameraChunkZ = Integer.MIN_VALUE;
    private double lastCameraX = Double.MIN_VALUE;
    private double lastCameraY = Double.MIN_VALUE;
    private double lastCameraZ = Double.MIN_VALUE;
    private double lastCameraPitch = Double.MIN_VALUE;
    private double lastCameraYaw = Double.MIN_VALUE;
    @Nullable
    private ChunkBuilder chunkBuilder;
    private int viewDistance = -1;
    private boolean field_62945;
    @Nullable
    private Frustum capturedFrustum;
    @Nullable
    private BlockPos lastTranslucencySortCameraPos;
    private int chunkIndex;
    private final EntityRenderStates entityRenderStates;
    private final OrderedRenderCommandQueueImpl entityRenderCommandQueue;
    private final RenderDispatcher entityRenderDispatcher;

    public WorldRenderer(
        MinecraftClient client,
        EntityRenderManager entityRenderManager,
        BlockEntityRenderManager blockEntityRenderManager,
        BufferBuilderStorage bufferBuilders,
        EntityRenderStates entityRenderStates,
        RenderDispatcher entityRenderDispatcher
    ) {
        this.client = client;
        this.entityRenderManager = entityRenderManager;
        this.blockEntityRenderManager = blockEntityRenderManager;
        this.bufferBuilders = bufferBuilders;
        this.entityRenderCommandQueue = entityRenderDispatcher.getQueue();
        this.entityRenderStates = entityRenderStates;
        this.entityRenderDispatcher = entityRenderDispatcher;
    }

    public void addWeatherParticlesAndSound(Camera camera) {
        this.weatherRendering.addParticlesAndSound(this.client.world, camera, this.ticks, this.client.options.getParticles().getValue());
    }

    @Override
    public void close() {
        if (this.entityOutlineFramebuffer != null) {
            this.entityOutlineFramebuffer.delete();
        }

        this.skyRendering.close();
        this.cloudRenderer.close();
    }

    @Override
    public void reload(ResourceManager manager) {
        this.loadEntityOutlinePostProcessor();
    }

    public void loadEntityOutlinePostProcessor() {
        if (this.entityOutlineFramebuffer != null) {
            this.entityOutlineFramebuffer.delete();
        }

        this.entityOutlineFramebuffer = new SimpleFramebuffer(
            "Entity Outline", this.client.getWindow().getFramebufferWidth(), this.client.getWindow().getFramebufferHeight(), true
        );
    }

    @Nullable
    private PostEffectProcessor getTransparencyPostEffectProcessor() {
        if (!MinecraftClient.isFabulousGraphicsOrBetter()) {
            return null;
        }

        PostEffectProcessor postEffectProcessor = this.client.getShaderLoader().loadPostEffect(TRANSPARENCY, DefaultFramebufferSet.STAGES);
        if (postEffectProcessor == null) {
            this.client.options.getGraphicsMode().setValue(GraphicsMode.FANCY);
            this.client.options.write();
        }

        return postEffectProcessor;
    }

    public void drawEntityOutlinesFramebuffer() {
        if (this.canDrawEntityOutlines()) {
            this.entityOutlineFramebuffer.drawBlit(this.client.getFramebuffer().getColorAttachmentView());
        }
    }

    protected boolean canDrawEntityOutlines() {
        return !this.client.gameRenderer.isRenderingPanorama() && this.entityOutlineFramebuffer != null && this.client.player != null;
    }

    public void setWorld(@Nullable ClientWorld world) {
        this.cameraChunkX = Integer.MIN_VALUE;
        this.cameraChunkY = Integer.MIN_VALUE;
        this.cameraChunkZ = Integer.MIN_VALUE;
        this.world = world;
        if (world != null) {
            this.reload();
        } else {
            this.entityRenderManager.clearCamera();
            if (this.chunks != null) {
                this.chunks.clear();
                this.chunks = null;
            }

            if (this.chunkBuilder != null) {
                this.chunkBuilder.stop();
            }

            this.chunkBuilder = null;
            this.chunkRenderingDataPreparer.setStorage(null);
            this.clear();
        }
    }

    private void clear() {
        this.builtChunks.clear();
        this.nearbyChunks.clear();
    }

    public void reload() {
        if (this.world != null) {
            this.world.reloadColor();
            if (this.chunkBuilder == null) {
                this.chunkBuilder = new ChunkBuilder(
                    this.world,
                    this,
                    Util.getMainWorkerExecutor(),
                    this.bufferBuilders,
                    this.client.getBlockRenderManager(),
                    this.client.getBlockEntityRenderDispatcher()
                );
            } else {
                this.chunkBuilder.setWorld(this.world);
            }

            this.cloudRenderer.scheduleTerrainUpdate();
            RenderLayers.setFancyGraphicsOrBetter(MinecraftClient.isFancyGraphicsOrBetter());
            this.viewDistance = this.client.options.getClampedViewDistance();
            if (this.chunks != null) {
                this.chunks.clear();
            }

            this.chunkBuilder.cancelAllTasks();
            this.chunks = new BuiltChunkStorage(this.chunkBuilder, this.world, this.client.options.getClampedViewDistance(), this);
            this.chunkRenderingDataPreparer.setStorage(this.chunks);
            this.clear();
            Camera camera = this.client.gameRenderer.getCamera();
            this.chunks.updateCameraPosition(ChunkSectionPos.from(camera.getPos()));
        }
    }

    public void onResized(int width, int height) {
        this.scheduleTerrainUpdate();
        if (this.entityOutlineFramebuffer != null) {
            this.entityOutlineFramebuffer.resize(width, height);
        }
    }

    @Nullable
    public String getChunksDebugString() {
        if (this.chunks == null) {
            return null;
        }

        int i = this.chunks.chunks.length;
        int j = this.getCompletedChunkCount();
        return String.format(
            Locale.ROOT,
            "C: %d/%d %sD: %d, %s",
            j,
            i,
            this.client.chunkCullingEnabled ? "(s) " : "",
            this.viewDistance,
            this.chunkBuilder == null ? "null" : this.chunkBuilder.getDebugString()
        );
    }

    @Nullable
    public ChunkBuilder getChunkBuilder() {
        return this.chunkBuilder;
    }

    public double getChunkCount() {
        return this.chunks == null ? 0.0 : this.chunks.chunks.length;
    }

    public double getViewDistance() {
        return this.viewDistance;
    }

    public int getCompletedChunkCount() {
        int i = 0;

        for (ChunkBuilder.BuiltChunk builtChunk : this.builtChunks) {
            if (builtChunk.getCurrentRenderData().hasData()) {
                i++;
            }
        }

        return i;
    }

    @Nullable
    public String getEntitiesDebugString() {
        return this.world == null
            ? null
            : "E: " + this.entityRenderStates.entityStates.size() + "/" + this.world.getRegularEntityCount() + ", SD: " + this.world.getSimulationDistance();
    }

    private void method_74752(Camera camera, Frustum frustum, boolean bl) {
        Vec3d vec3d = camera.getPos();
        if (this.client.options.getClampedViewDistance() != this.viewDistance) {
            this.reload();
        }

        Profiler profiler = Profilers.get();
        profiler.push("repositionCamera");
        int i = ChunkSectionPos.getSectionCoord(vec3d.getX());
        int j = ChunkSectionPos.getSectionCoord(vec3d.getY());
        int k = ChunkSectionPos.getSectionCoord(vec3d.getZ());
        if (this.cameraChunkX != i || this.cameraChunkY != j || this.cameraChunkZ != k) {
            this.cameraChunkX = i;
            this.cameraChunkY = j;
            this.cameraChunkZ = k;
            this.chunks.updateCameraPosition(ChunkSectionPos.from(vec3d));
            this.worldBorderRendering.markBuffersDirty();
        }

        this.chunkBuilder.setCameraPosition(vec3d);
        double d = Math.floor(vec3d.x / 8.0);
        double e = Math.floor(vec3d.y / 8.0);
        double f = Math.floor(vec3d.z / 8.0);
        if (d != this.lastCameraX || e != this.lastCameraY || f != this.lastCameraZ) {
            this.chunkRenderingDataPreparer.scheduleTerrainUpdate();
        }

        this.lastCameraX = d;
        this.lastCameraY = e;
        this.lastCameraZ = f;
        profiler.pop();
        if (this.capturedFrustum == null) {
            boolean bl2 = this.client.chunkCullingEnabled;
            if (bl && this.world.getBlockState(camera.getBlockPos()).isOpaqueFullCube()) {
                bl2 = false;
            }

            profiler.push("updateSOG");
            this.chunkRenderingDataPreparer
                .updateSectionOcclusionGraph(bl2, camera, frustum, this.builtChunks, this.world.getChunkManager().getActiveSections());
            profiler.pop();
            double g = Math.floor(camera.getPitch() / 2.0F);
            double h = Math.floor(camera.getYaw() / 2.0F);
            if (this.chunkRenderingDataPreparer.updateFrustum() || g != this.lastCameraPitch || h != this.lastCameraYaw) {
                profiler.push("applyFrustum");
                this.applyFrustum(offsetFrustum(frustum));
                profiler.pop();
                this.lastCameraPitch = g;
                this.lastCameraYaw = h;
            }
        }
    }

    public static Frustum offsetFrustum(Frustum frustum) {
        return new Frustum(frustum).coverBoxAroundSetPosition(8);
    }

    private void applyFrustum(Frustum frustum) {
        if (!MinecraftClient.getInstance().isOnThread()) {
            throw new IllegalStateException("applyFrustum called from wrong thread: " + Thread.currentThread().getName());
        }

        this.clear();
        this.chunkRenderingDataPreparer.collectChunks(frustum, this.builtChunks, this.nearbyChunks);
    }

    public void addBuiltChunk(ChunkBuilder.BuiltChunk chunk) {
        this.chunkRenderingDataPreparer.schedulePropagationFrom(chunk);
    }

    private Frustum setupFrustum(Matrix4f matrix4f, Matrix4f matrix4f2, Vec3d vec3d) {
        Frustum frustum;
        if (this.capturedFrustum != null && !this.field_62945) {
            frustum = this.capturedFrustum;
        } else {
            frustum = new Frustum(matrix4f, matrix4f2);
            frustum.setPosition(vec3d.getX(), vec3d.getY(), vec3d.getZ());
        }

        if (this.field_62945) {
            this.capturedFrustum = frustum;
            this.field_62945 = false;
        }

        return frustum;
    }

    public void render(
        ObjectAllocator allocator,
        RenderTickCounter tickCounter,
        boolean renderBlockOutline,
        Camera camera,
        Matrix4f matrix4f,
        Matrix4f projectionMatrix,
        Matrix4f matrix4f2,
        GpuBufferSlice gpuBufferSlice,
        Vector4f vector4f,
        boolean bl
    ) {
        float f = tickCounter.getTickProgress(false);
        this.entityRenderStates.clear();
        this.blockEntityRenderManager.configure(this.world, camera, this.client.crosshairTarget);
        this.entityRenderManager.configure(camera, this.client.targetedEntity);
        final Profiler profiler = Profilers.get();
        profiler.push("populateLightUpdates");
        this.world.runQueuedChunkUpdates();
        profiler.swap("runLightUpdates");
        this.world.getChunkManager().getLightingProvider().doLightUpdates();
        profiler.swap("prepareCullFrustum");
        Vec3d vec3d = camera.getPos();
        Frustum frustum = this.setupFrustum(matrix4f, matrix4f2, vec3d);
        profiler.swap("cullTerrain");
        this.method_74752(camera, frustum, this.client.player.isSpectator());
        profiler.swap("compileSections");
        this.updateChunks(camera);
        profiler.swap("extractEntities");
        this.fillEntityRenderStates(camera, frustum, tickCounter, this.entityRenderStates);
        profiler.swap("extractBlockEntities");
        this.fillBlockEntityRenderStates(camera, f, this.entityRenderStates);
        profiler.swap("setupFrameGraph");
        Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
        matrix4fStack.pushMatrix();
        matrix4fStack.mul(matrix4f);
        FrameGraphBuilder frameGraphBuilder = new FrameGraphBuilder();
        this.framebufferSet.mainFramebuffer = frameGraphBuilder.createObjectNode("main", this.client.getFramebuffer());
        int i = this.client.getFramebuffer().textureWidth;
        int j = this.client.getFramebuffer().textureHeight;
        SimpleFramebufferFactory simpleFramebufferFactory = new SimpleFramebufferFactory(i, j, true, 0);
        PostEffectProcessor postEffectProcessor = this.getTransparencyPostEffectProcessor();
        if (postEffectProcessor != null) {
            this.framebufferSet.translucentFramebuffer = frameGraphBuilder.createResourceHandle("translucent", simpleFramebufferFactory);
            this.framebufferSet.itemEntityFramebuffer = frameGraphBuilder.createResourceHandle("item_entity", simpleFramebufferFactory);
            this.framebufferSet.particlesFramebuffer = frameGraphBuilder.createResourceHandle("particles", simpleFramebufferFactory);
            this.framebufferSet.weatherFramebuffer = frameGraphBuilder.createResourceHandle("weather", simpleFramebufferFactory);
            this.framebufferSet.cloudsFramebuffer = frameGraphBuilder.createResourceHandle("clouds", simpleFramebufferFactory);
        }

        if (this.entityOutlineFramebuffer != null) {
            this.framebufferSet.entityOutlineFramebuffer = frameGraphBuilder.createObjectNode("entity_outline", this.entityOutlineFramebuffer);
        }

        FramePass framePass = frameGraphBuilder.createPass("clear");
        this.framebufferSet.mainFramebuffer = framePass.transfer(this.framebufferSet.mainFramebuffer);
        framePass.setRenderer(
            () -> {
                Framebuffer framebuffer = this.client.getFramebuffer();
                RenderSystem.getDevice()
                    .createCommandEncoder()
                    .clearColorAndDepthTextures(
                        framebuffer.getColorAttachment(),
                        ColorHelper.fromFloats(0.0F, vector4f.x, vector4f.y, vector4f.z),
                        framebuffer.getDepthAttachment(),
                        1.0
                    );
            }
        );
        if (bl) {
            this.renderSky(frameGraphBuilder, camera, f, gpuBufferSlice);
        }

        this.renderMain(frameGraphBuilder, frustum, camera, matrix4f, gpuBufferSlice, renderBlockOutline, this.entityRenderStates, tickCounter, profiler);
        PostEffectProcessor postEffectProcessor2 = this.client.getShaderLoader().loadPostEffect(ENTITY_OUTLINE, DefaultFramebufferSet.MAIN_AND_ENTITY_OUTLINE);
        if (this.entityRenderStates.hasOutline && postEffectProcessor2 != null) {
            postEffectProcessor2.render(frameGraphBuilder, i, j, this.framebufferSet);
        }

        this.client.particleManager.addToBatch(this.particleBatch, new Frustum(frustum).method_74403(-3.0F), camera, f);
        this.renderParticles(frameGraphBuilder, gpuBufferSlice);
        CloudRenderMode cloudRenderMode = this.client.options.getCloudRenderModeValue();
        if (cloudRenderMode != CloudRenderMode.OFF) {
            Optional<Integer> optional = this.world.getDimension().cloudHeight();
            if (optional.isPresent()) {
                float g = this.ticks + f;
                int k = this.world.getCloudsColor(f);
                this.renderClouds(frameGraphBuilder, cloudRenderMode, camera.getPos(), g, k, optional.get().intValue() + 0.33F);
            }
        }

        this.renderWeather(frameGraphBuilder, camera.getPos(), f, gpuBufferSlice);
        if (postEffectProcessor != null) {
            postEffectProcessor.render(frameGraphBuilder, i, j, this.framebufferSet);
        }

        this.renderLateDebug(frameGraphBuilder, vec3d, gpuBufferSlice);
        profiler.swap("executeFrameGraph");
        frameGraphBuilder.run(allocator, new FrameGraphBuilder.Profiler() {
            @Override
            public void push(String location) {
                profiler.push(location);
            }

            @Override
            public void pop(String location) {
                profiler.pop();
            }
        });
        this.framebufferSet.clear();
        matrix4fStack.popMatrix();
        profiler.pop();
    }

    private void renderMain(
        FrameGraphBuilder frameGraphBuilder,
        Frustum frustum,
        Camera camera,
        Matrix4f positionMatrix,
        GpuBufferSlice fog,
        boolean renderBlockOutline,
        EntityRenderStates entityRenderStates,
        RenderTickCounter tickCounter,
        Profiler profiler
    ) {
        FramePass framePass = frameGraphBuilder.createPass("main");
        this.framebufferSet.mainFramebuffer = framePass.transfer(this.framebufferSet.mainFramebuffer);
        if (this.framebufferSet.translucentFramebuffer != null) {
            this.framebufferSet.translucentFramebuffer = framePass.transfer(this.framebufferSet.translucentFramebuffer);
        }

        if (this.framebufferSet.itemEntityFramebuffer != null) {
            this.framebufferSet.itemEntityFramebuffer = framePass.transfer(this.framebufferSet.itemEntityFramebuffer);
        }

        if (this.framebufferSet.weatherFramebuffer != null) {
            this.framebufferSet.weatherFramebuffer = framePass.transfer(this.framebufferSet.weatherFramebuffer);
        }

        if (entityRenderStates.hasOutline && this.framebufferSet.entityOutlineFramebuffer != null) {
            this.framebufferSet.entityOutlineFramebuffer = framePass.transfer(this.framebufferSet.entityOutlineFramebuffer);
        }

        Handle<Framebuffer> handle = this.framebufferSet.mainFramebuffer;
        Handle<Framebuffer> handle2 = this.framebufferSet.translucentFramebuffer;
        Handle<Framebuffer> handle3 = this.framebufferSet.itemEntityFramebuffer;
        Handle<Framebuffer> handle4 = this.framebufferSet.entityOutlineFramebuffer;
        framePass.setRenderer(
            () -> {
                RenderSystem.setShaderFog(fog);
                float f = tickCounter.getTickProgress(false);
                Vec3d vec3d = camera.getPos();
                double d = vec3d.getX();
                double e = vec3d.getY();
                double g = vec3d.getZ();
                profiler.push("terrain");
                SectionRenderState sectionRenderState = this.renderBlockLayers(positionMatrix, d, e, g);
                sectionRenderState.renderSection(BlockRenderLayerGroup.OPAQUE);
                this.client.gameRenderer.getDiffuseLighting().setShaderLights(DiffuseLighting.Type.LEVEL);
                if (handle3 != null) {
                    handle3.get().copyDepthFrom(this.client.getFramebuffer());
                }

                if (this.canDrawEntityOutlines() && handle4 != null) {
                    Framebuffer framebuffer = handle4.get();
                    RenderSystem.getDevice()
                        .createCommandEncoder()
                        .clearColorAndDepthTextures(framebuffer.getColorAttachment(), 0, framebuffer.getDepthAttachment(), 1.0);
                }

                MatrixStack matrixStack = new MatrixStack();
                VertexConsumerProvider.Immediate immediate = this.bufferBuilders.getEntityVertexConsumers();
                VertexConsumerProvider.Immediate immediate2 = this.bufferBuilders.getEffectVertexConsumers();
                profiler.swap("submitEntities");
                this.pushEntityRenders(matrixStack, camera, entityRenderStates, this.entityRenderCommandQueue);
                profiler.swap("submitBlockEntities");
                this.renderBlockEntities(matrixStack, camera, entityRenderStates, this.entityRenderCommandQueue);
                profiler.swap("renderFeatures");
                this.entityRenderDispatcher.render();
                immediate.drawCurrentLayer();
                this.checkEmpty(matrixStack);
                immediate.draw(RenderLayer.getSolid());
                immediate.draw(RenderLayer.getEndPortal());
                immediate.draw(RenderLayer.getEndGateway());
                immediate.draw(TexturedRenderLayers.getEntitySolid());
                immediate.draw(TexturedRenderLayers.getEntityCutout());
                immediate.draw(TexturedRenderLayers.getBeds());
                immediate.draw(TexturedRenderLayers.getShulkerBoxes());
                immediate.draw(TexturedRenderLayers.getSign());
                immediate.draw(TexturedRenderLayers.getHangingSign());
                immediate.draw(TexturedRenderLayers.getChest());
                this.bufferBuilders.getOutlineVertexConsumers().draw();
                if (renderBlockOutline) {
                    this.renderTargetBlockOutline(camera, immediate, matrixStack, false);
                }

                profiler.swap("debug");
                this.client.debugRenderer.render(matrixStack, frustum, immediate, d, e, g);
                immediate.drawCurrentLayer();
                profiler.pop();
                this.checkEmpty(matrixStack);
                immediate.draw(TexturedRenderLayers.getItemEntityTranslucentCull());
                immediate.draw(TexturedRenderLayers.getBannerPatterns());
                immediate.draw(TexturedRenderLayers.getShieldPatterns());
                immediate.draw(RenderLayer.getArmorEntityGlint());
                immediate.draw(RenderLayer.getGlint());
                immediate.draw(RenderLayer.getGlintTranslucent());
                immediate.draw(RenderLayer.getEntityGlint());
                profiler.push("destroyProgress");
                this.renderBlockDamage(matrixStack, camera, immediate2);
                immediate2.draw();
                profiler.pop();
                this.checkEmpty(matrixStack);
                immediate.draw(RenderLayer.getWaterMask());
                immediate.draw();
                if (handle2 != null) {
                    handle2.get().copyDepthFrom(handle.get());
                }

                profiler.push("translucent");
                sectionRenderState.renderSection(BlockRenderLayerGroup.TRANSLUCENT);
                profiler.swap("string");
                sectionRenderState.renderSection(BlockRenderLayerGroup.TRIPWIRE);
                if (renderBlockOutline) {
                    this.renderTargetBlockOutline(camera, immediate, matrixStack, true);
                }

                immediate.draw();
                profiler.pop();
            }
        );
    }

    private void renderParticles(FrameGraphBuilder frameGraphBuilder, GpuBufferSlice gpuBufferSlice) {
        FramePass framePass = frameGraphBuilder.createPass("particles");
        if (this.framebufferSet.particlesFramebuffer != null) {
            this.framebufferSet.particlesFramebuffer = framePass.transfer(this.framebufferSet.particlesFramebuffer);
            framePass.dependsOn(this.framebufferSet.mainFramebuffer);
        } else {
            this.framebufferSet.mainFramebuffer = framePass.transfer(this.framebufferSet.mainFramebuffer);
        }

        Handle<Framebuffer> handle = this.framebufferSet.mainFramebuffer;
        Handle<Framebuffer> handle2 = this.framebufferSet.particlesFramebuffer;
        framePass.setRenderer(() -> {
            RenderSystem.setShaderFog(gpuBufferSlice);
            if (handle2 != null) {
                handle2.get().copyDepthFrom(handle.get());
            }

            this.particleBatch.submit(this.entityRenderCommandQueue);
            this.entityRenderDispatcher.render();
            this.particleBatch.onFrameEnd();
        });
    }

    private void renderClouds(FrameGraphBuilder frameGraphBuilder, CloudRenderMode mode, Vec3d cameraPos, float cloudPhase, int color, float cloudHeight) {
        FramePass framePass = frameGraphBuilder.createPass("clouds");
        if (this.framebufferSet.cloudsFramebuffer != null) {
            this.framebufferSet.cloudsFramebuffer = framePass.transfer(this.framebufferSet.cloudsFramebuffer);
        } else {
            this.framebufferSet.mainFramebuffer = framePass.transfer(this.framebufferSet.mainFramebuffer);
        }

        framePass.setRenderer(() -> this.cloudRenderer.renderClouds(color, mode, cloudHeight, cameraPos, cloudPhase));
    }

    private void renderWeather(FrameGraphBuilder frameGraphBuilder, Vec3d cameraPos, float tickProgress, GpuBufferSlice fog) {
        int i = this.client.options.getClampedViewDistance() * 16;
        float f = this.client.gameRenderer.getFarPlaneDistance();
        FramePass framePass = frameGraphBuilder.createPass("weather");
        if (this.framebufferSet.weatherFramebuffer != null) {
            this.framebufferSet.weatherFramebuffer = framePass.transfer(this.framebufferSet.weatherFramebuffer);
        } else {
            this.framebufferSet.mainFramebuffer = framePass.transfer(this.framebufferSet.mainFramebuffer);
        }

        framePass.setRenderer(() -> {
            RenderSystem.setShaderFog(fog);
            VertexConsumerProvider.Immediate immediate = this.bufferBuilders.getEntityVertexConsumers();
            this.weatherRendering.renderPrecipitation(this.client.world, immediate, this.ticks, tickProgress, cameraPos);
            this.worldBorderRendering.render(this.world.getWorldBorder(), cameraPos, i, f);
            immediate.draw();
        });
    }

    private void renderLateDebug(FrameGraphBuilder frameGraphBuilder, Vec3d pos, GpuBufferSlice fog) {
        FramePass framePass = frameGraphBuilder.createPass("late_debug");
        this.framebufferSet.mainFramebuffer = framePass.transfer(this.framebufferSet.mainFramebuffer);
        if (this.framebufferSet.itemEntityFramebuffer != null) {
            this.framebufferSet.itemEntityFramebuffer = framePass.transfer(this.framebufferSet.itemEntityFramebuffer);
        }

        Handle<Framebuffer> handle = this.framebufferSet.mainFramebuffer;
        framePass.setRenderer(() -> {
            RenderSystem.setShaderFog(fog);
            MatrixStack matrixStack = new MatrixStack();
            VertexConsumerProvider.Immediate immediate = this.bufferBuilders.getEntityVertexConsumers();
            RenderSystem.outputColorTextureOverride = handle.get().getColorAttachmentView();
            RenderSystem.outputDepthTextureOverride = handle.get().getDepthAttachmentView();
            this.client.debugRenderer.renderLate(matrixStack, immediate, pos.x, pos.y, pos.z);
            immediate.drawCurrentLayer();
            RenderSystem.outputColorTextureOverride = null;
            RenderSystem.outputDepthTextureOverride = null;
            this.checkEmpty(matrixStack);
        });
    }

    private void fillEntityRenderStates(Camera camera, Frustum frustum, RenderTickCounter tickCounter, EntityRenderStates entityRenderStates) {
        Vec3d vec3d = camera.getPos();
        double d = vec3d.getX();
        double e = vec3d.getY();
        double f = vec3d.getZ();
        TickManager tickManager = this.client.world.getTickManager();
        boolean bl = this.canDrawEntityOutlines();
        Entity.setRenderDistanceMultiplier(
            MathHelper.clamp(this.client.options.getClampedViewDistance() / 8.0, 1.0, 2.5) * this.client.options.getEntityDistanceScaling().getValue()
        );

        for (Entity entity : this.world.getEntities()) {
            if (this.entityRenderManager.shouldRender(entity, frustum, d, e, f) || entity.hasPassengerDeep(this.client.player)) {
                BlockPos blockPos = entity.getBlockPos();
                if ((this.world.isOutOfHeightLimit(blockPos.getY()) || this.isRenderingReady(blockPos))
                    && (
                        entity != camera.getFocusedEntity()
                            || camera.isThirdPerson()
                            || camera.getFocusedEntity() instanceof LivingEntity && ((LivingEntity)camera.getFocusedEntity()).isSleeping()
                    )
                    && (!(entity instanceof ClientPlayerEntity) || camera.getFocusedEntity() == entity)) {
                    if (entity.age == 0) {
                        entity.lastRenderX = entity.getX();
                        entity.lastRenderY = entity.getY();
                        entity.lastRenderZ = entity.getZ();
                    }

                    float g = tickCounter.getTickProgress(!tickManager.shouldSkipTick(entity));
                    EntityRenderState entityRenderState = this.getAndUpdateRenderState(entity, g);
                    entityRenderStates.entityStates.add(entityRenderState);
                    if (entityRenderState.hasOutline() && bl) {
                        entityRenderStates.hasOutline = true;
                    }
                }
            }
        }
    }

    private void pushEntityRenders(MatrixStack matrices, Camera camera, EntityRenderStates renderStates, OrderedRenderCommandQueue queue) {
        Vec3d vec3d = camera.getPos();
        double d = vec3d.getX();
        double e = vec3d.getY();
        double f = vec3d.getZ();

        for (EntityRenderState entityRenderState : renderStates.entityStates) {
            if (!renderStates.hasOutline) {
                entityRenderState.outlineColor = 0;
            }

            this.entityRenderManager.render(entityRenderState, entityRenderState.x - d, entityRenderState.y - e, entityRenderState.z - f, matrices, queue);
        }
    }

    private void fillBlockEntityRenderStates(Camera camera, float tickProgress, EntityRenderStates renderStates) {
        Vec3d vec3d = camera.getPos();
        double d = vec3d.getX();
        double e = vec3d.getY();
        double f = vec3d.getZ();
        MatrixStack matrixStack = new MatrixStack();

        for (ChunkBuilder.BuiltChunk builtChunk : this.builtChunks) {
            List<BlockEntity> list = builtChunk.getCurrentRenderData().getBlockEntities();
            if (!list.isEmpty()) {
                for (BlockEntity blockEntity : list) {
                    BlockPos blockPos = blockEntity.getPos();
                    SortedSet<BlockBreakingInfo> sortedSet = this.blockBreakingProgressions.get(blockPos.asLong());
                    ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand2;
                    if (sortedSet != null && !sortedSet.isEmpty()) {
                        matrixStack.push();
                        matrixStack.translate(blockPos.getX() - d, blockPos.getY() - e, blockPos.getZ() - f);
                        crumblingOverlayCommand2 = new ModelCommandRenderer.CrumblingOverlayCommand(sortedSet.last().getStage(), matrixStack.peek());
                        matrixStack.pop();
                    } else {
                        crumblingOverlayCommand2 = null;
                    }

                    BlockEntityRenderState blockEntityRenderState = this.blockEntityRenderManager
                        .getRenderState(blockEntity, tickProgress, crumblingOverlayCommand2);
                    if (blockEntityRenderState != null) {
                        renderStates.blockEntityRenderStates.add(blockEntityRenderState);
                    }
                }
            }
        }

        Iterator<BlockEntity> iterator = this.world.getBlockEntities().iterator();

        while (iterator.hasNext()) {
            BlockEntity blockEntity2 = iterator.next();
            if (blockEntity2.isRemoved()) {
                iterator.remove();
            } else {
                BlockEntityRenderState blockEntityRenderState2 = this.blockEntityRenderManager.getRenderState(blockEntity2, tickProgress, null);
                if (blockEntityRenderState2 != null) {
                    renderStates.blockEntityRenderStates.add(blockEntityRenderState2);
                }
            }
        }
    }

    private void renderBlockEntities(MatrixStack matrices, Camera camera, EntityRenderStates renderStates, OrderedRenderCommandQueueImpl queue) {
        Vec3d vec3d = camera.getPos();
        double d = vec3d.getX();
        double e = vec3d.getY();
        double f = vec3d.getZ();

        for (BlockEntityRenderState blockEntityRenderState : renderStates.blockEntityRenderStates) {
            BlockPos blockPos = blockEntityRenderState.pos;
            matrices.push();
            matrices.translate(blockPos.getX() - d, blockPos.getY() - e, blockPos.getZ() - f);
            this.blockEntityRenderManager.render(blockEntityRenderState, matrices, queue);
            matrices.pop();
        }
    }

    private void renderBlockDamage(MatrixStack matrices, Camera camera, VertexConsumerProvider.Immediate vertexConsumers) {
        Vec3d vec3d = camera.getPos();
        double d = vec3d.getX();
        double e = vec3d.getY();
        double f = vec3d.getZ();

        for (Entry<SortedSet<BlockBreakingInfo>> entry : this.blockBreakingProgressions.long2ObjectEntrySet()) {
            BlockPos blockPos = BlockPos.fromLong(entry.getLongKey());
            if (!(blockPos.getSquaredDistanceFromCenter(d, e, f) > 1024.0)) {
                SortedSet<BlockBreakingInfo> sortedSet = entry.getValue();
                if (sortedSet != null && !sortedSet.isEmpty()) {
                    int i = sortedSet.last().getStage();
                    matrices.push();
                    matrices.translate(blockPos.getX() - d, blockPos.getY() - e, blockPos.getZ() - f);
                    MatrixStack.Entry entry2 = matrices.peek();
                    VertexConsumer vertexConsumer = new OverlayVertexConsumer(
                        vertexConsumers.getBuffer(ModelBaker.BLOCK_DESTRUCTION_RENDER_LAYERS.get(i)), entry2, 1.0F
                    );
                    this.client.getBlockRenderManager().renderDamage(this.world.getBlockState(blockPos), blockPos, this.world, matrices, vertexConsumer);
                    matrices.pop();
                }
            }
        }
    }

    private void renderTargetBlockOutline(Camera camera, VertexConsumerProvider.Immediate vertexConsumers, MatrixStack matrices, boolean translucent) {
        if (this.client.crosshairTarget instanceof BlockHitResult blockHitResult) {
            if (blockHitResult.getType() != HitResult.Type.MISS) {
                BlockPos blockPos = blockHitResult.getBlockPos();
                BlockState blockState = this.world.getBlockState(blockPos);
                if (!blockState.isAir() && this.world.getWorldBorder().contains(blockPos)) {
                    boolean bl = RenderLayers.getBlockLayer(blockState).isTranslucent();
                    if (bl != translucent) {
                        return;
                    }

                    Vec3d vec3d = camera.getPos();
                    Boolean boolean_ = this.client.options.getHighContrastBlockOutline().getValue();
                    if (boolean_) {
                        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getSecondaryBlockOutline());
                        this.drawBlockOutline(matrices, vertexConsumer, camera.getFocusedEntity(), vec3d.x, vec3d.y, vec3d.z, blockPos, blockState, -16777216);
                    }

                    VertexConsumer vertexConsumer2 = vertexConsumers.getBuffer(RenderLayer.getLines());
                    int i = boolean_ ? Colors.CYAN : ColorHelper.withAlpha(102, Colors.BLACK);
                    this.drawBlockOutline(matrices, vertexConsumer2, camera.getFocusedEntity(), vec3d.x, vec3d.y, vec3d.z, blockPos, blockState, i);
                    vertexConsumers.drawCurrentLayer();
                }
            }
        }
    }

    private void checkEmpty(MatrixStack matrices) {
        if (!matrices.isEmpty()) {
            throw new IllegalStateException("Pose stack not empty");
        }
    }

    private EntityRenderState getAndUpdateRenderState(Entity entity, float tickProgress) {
        return this.entityRenderManager.getAndUpdateRenderState(entity, tickProgress);
    }

    private void translucencySort(Vec3d cameraPos) {
        if (!this.builtChunks.isEmpty()) {
            BlockPos blockPos = BlockPos.ofFloored(cameraPos);
            boolean bl = !blockPos.equals(this.lastTranslucencySortCameraPos);
            NormalizedRelativePos normalizedRelativePos = new NormalizedRelativePos();

            for (ChunkBuilder.BuiltChunk builtChunk : this.nearbyChunks) {
                this.scheduleChunkTranslucencySort(builtChunk, normalizedRelativePos, cameraPos, bl, true);
            }

            this.chunkIndex = this.chunkIndex % this.builtChunks.size();
            int i = Math.max(this.builtChunks.size() / 8, 15);

            while (i-- > 0) {
                int j = this.chunkIndex++ % this.builtChunks.size();
                this.scheduleChunkTranslucencySort(this.builtChunks.get(j), normalizedRelativePos, cameraPos, bl, false);
            }

            this.lastTranslucencySortCameraPos = blockPos;
        }
    }

    private void scheduleChunkTranslucencySort(
        ChunkBuilder.BuiltChunk chunk, NormalizedRelativePos relativePos, Vec3d cameraPos, boolean needsUpdate, boolean ignoreCameraAlignment
    ) {
        relativePos.with(cameraPos, chunk.getSectionPos());
        boolean bl = chunk.getCurrentRenderData().hasPosition(relativePos);
        boolean bl2 = needsUpdate && (relativePos.isOnCameraAxis() || ignoreCameraAlignment);
        if ((bl2 || bl) && !chunk.isCurrentlySorting() && chunk.hasTranslucentLayer()) {
            chunk.scheduleSort(this.chunkBuilder);
        }
    }

    private SectionRenderState renderBlockLayers(Matrix4fc matrix, double cameraX, double cameraY, double cameraZ) {
        ObjectListIterator<ChunkBuilder.BuiltChunk> objectListIterator = this.builtChunks.listIterator(0);
        EnumMap<BlockRenderLayer, List<RenderPass.RenderObject<GpuBufferSlice[]>>> enumMap = new EnumMap<>(BlockRenderLayer.class);
        int i = 0;

        for (BlockRenderLayer blockRenderLayer : BlockRenderLayer.values()) {
            enumMap.put(blockRenderLayer, new ArrayList<>());
        }

        List<DynamicUniforms.UniformValue> list = new ArrayList<>();
        Vector4f vector4f = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
        Matrix4f matrix4f = new Matrix4f();

        while (objectListIterator.hasNext()) {
            ChunkBuilder.BuiltChunk builtChunk = objectListIterator.next();
            AbstractChunkRenderData abstractChunkRenderData = builtChunk.getCurrentRenderData();

            for (BlockRenderLayer blockRenderLayer2 : BlockRenderLayer.values()) {
                Buffers buffers = abstractChunkRenderData.getBuffersForLayer(blockRenderLayer2);
                if (buffers != null) {
                    GpuBuffer gpuBuffer;
                    VertexFormat.IndexType indexType;
                    if (buffers.getIndexBuffer() == null) {
                        if (buffers.getIndexCount() > i) {
                            i = buffers.getIndexCount();
                        }

                        gpuBuffer = null;
                        indexType = null;
                    } else {
                        gpuBuffer = buffers.getIndexBuffer();
                        indexType = buffers.getIndexType();
                    }

                    BlockPos blockPos = builtChunk.getOrigin();
                    int j = list.size();
                    list.add(
                        new DynamicUniforms.UniformValue(
                            matrix,
                            vector4f,
                            new Vector3f((float)(blockPos.getX() - cameraX), (float)(blockPos.getY() - cameraY), (float)(blockPos.getZ() - cameraZ)),
                            matrix4f,
                            1.0F
                        )
                    );
                    enumMap.get(blockRenderLayer2)
                        .add(
                            new RenderPass.RenderObject<>(
                                0,
                                buffers.getVertexBuffer(),
                                gpuBuffer,
                                indexType,
                                0,
                                buffers.getIndexCount(),
                                (gpuBufferSlicesx, uniformUploader) -> uniformUploader.upload("DynamicTransforms", gpuBufferSlicesx[j])
                            )
                        );
                }
            }
        }

        GpuBufferSlice[] gpuBufferSlices = RenderSystem.getDynamicUniforms().writeAll(list.toArray(new DynamicUniforms.UniformValue[0]));
        return new SectionRenderState(enumMap, i, gpuBufferSlices);
    }

    public void rotate() {
        this.cloudRenderer.rotate();
    }

    public void captureFrustum() {
        this.field_62945 = true;
    }

    public void killFrustum() {
        this.capturedFrustum = null;
    }

    public void tick() {
        if (this.world.getTickManager().shouldTick()) {
            this.ticks++;
        }

        if (this.ticks % 20 == 0) {
            Iterator<BlockBreakingInfo> iterator = this.blockBreakingInfos.values().iterator();

            while (iterator.hasNext()) {
                BlockBreakingInfo blockBreakingInfo = iterator.next();
                int i = blockBreakingInfo.getLastUpdateTick();
                if (this.ticks - i > 400) {
                    iterator.remove();
                    this.removeBlockBreakingInfo(blockBreakingInfo);
                }
            }
        }
    }

    private void removeBlockBreakingInfo(BlockBreakingInfo info) {
        long l = info.getPos().asLong();
        Set<BlockBreakingInfo> set = this.blockBreakingProgressions.get(l);
        set.remove(info);
        if (set.isEmpty()) {
            this.blockBreakingProgressions.remove(l);
        }
    }

    private void renderSky(FrameGraphBuilder frameGraphBuilder, Camera camera, float tickProgress, GpuBufferSlice fog) {
        CameraSubmersionType cameraSubmersionType = camera.getSubmersionType();
        if (cameraSubmersionType != CameraSubmersionType.POWDER_SNOW
            && cameraSubmersionType != CameraSubmersionType.LAVA
            && !this.hasBlindnessOrDarkness(camera)) {
            DimensionEffects dimensionEffects = this.world.getDimensionEffects();
            DimensionEffects.SkyType skyType = dimensionEffects.getSkyType();
            if (skyType != DimensionEffects.SkyType.NONE) {
                FramePass framePass = frameGraphBuilder.createPass("sky");
                this.framebufferSet.mainFramebuffer = framePass.transfer(this.framebufferSet.mainFramebuffer);
                framePass.setRenderer(() -> {
                    RenderSystem.setShaderFog(fog);
                    if (skyType == DimensionEffects.SkyType.END) {
                        this.skyRendering.renderEndSky();
                        EndLightFlashManager endLightFlashManager = this.world.getEndLightFlashManager();
                        if (endLightFlashManager != null) {
                            float g = endLightFlashManager.getSkyFactor(tickProgress);
                            if (g > 1.0E-5F) {
                                MatrixStack matrixStack = new MatrixStack();
                                this.skyRendering.drawEndLightFlash(matrixStack, g, endLightFlashManager.getPitch(), endLightFlashManager.getYaw());
                            }
                        }
                    } else {
                        MatrixStack matrixStack2 = new MatrixStack();
                        float h = this.world.getSkyAngleRadians(tickProgress);
                        float i = this.world.getSkyAngle(tickProgress);
                        float j = 1.0F - this.world.getRainGradient(tickProgress);
                        float k = this.world.getStarBrightness(tickProgress) * j;
                        int l = dimensionEffects.getSkyColor(i);
                        int m = this.world.getMoonPhase();
                        int n = this.world.getSkyColor(this.client.gameRenderer.getCamera().getPos(), tickProgress);
                        float o = ColorHelper.getRedFloat(n);
                        float p = ColorHelper.getGreenFloat(n);
                        float q = ColorHelper.getBlueFloat(n);
                        this.skyRendering.renderTopSky(o, p, q);
                        if (dimensionEffects.isSunRisingOrSetting(i)) {
                            this.skyRendering.renderGlowingSky(matrixStack2, h, l);
                        }

                        this.skyRendering.renderCelestialBodies(matrixStack2, i, m, j, k);
                        if (this.isSkyDark(tickProgress)) {
                            this.skyRendering.renderSkyDark();
                        }
                    }
                });
            }
        }
    }

    private boolean isSkyDark(float tickProgress) {
        return this.client.player.getCameraPosVec(tickProgress).y - this.world.getLevelProperties().getSkyDarknessHeight(this.world) < 0.0;
    }

    private boolean hasBlindnessOrDarkness(Camera camera) {
        return !(camera.getFocusedEntity() instanceof LivingEntity livingEntity)
            ? false
            : livingEntity.hasStatusEffect(StatusEffects.BLINDNESS) || livingEntity.hasStatusEffect(StatusEffects.DARKNESS);
    }

    private void updateChunks(Camera camera) {
        Profiler profiler = Profilers.get();
        profiler.push("populateSectionsToCompile");
        ChunkRendererRegionBuilder chunkRendererRegionBuilder = new ChunkRendererRegionBuilder();
        BlockPos blockPos = camera.getBlockPos();
        List<ChunkBuilder.BuiltChunk> list = Lists.newArrayList();

        for (ChunkBuilder.BuiltChunk builtChunk : this.builtChunks) {
            if (builtChunk.needsRebuild() && (builtChunk.getCurrentRenderData() != ChunkRenderData.HIDDEN || builtChunk.shouldBuild())) {
                boolean bl = false;
                if (this.client.options.getChunkBuilderMode().getValue() == ChunkBuilderMode.NEARBY) {
                    BlockPos blockPos2 = ChunkSectionPos.from(builtChunk.getSectionPos()).getCenterPos();
                    bl = blockPos2.getSquaredDistance(blockPos) < 768.0 || builtChunk.needsImportantRebuild();
                } else if (this.client.options.getChunkBuilderMode().getValue() == ChunkBuilderMode.PLAYER_AFFECTED) {
                    bl = builtChunk.needsImportantRebuild();
                }

                if (bl) {
                    profiler.push("compileSectionSynchronously");
                    this.chunkBuilder.rebuild(builtChunk, chunkRendererRegionBuilder);
                    builtChunk.cancelRebuild();
                    profiler.pop();
                } else {
                    list.add(builtChunk);
                }
            }
        }

        profiler.swap("uploadSectionMeshes");
        this.chunkBuilder.upload();
        profiler.swap("scheduleAsyncCompile");

        for (ChunkBuilder.BuiltChunk builtChunk2 : list) {
            builtChunk2.scheduleRebuild(chunkRendererRegionBuilder);
            builtChunk2.cancelRebuild();
        }

        profiler.swap("scheduleTranslucentResort");
        this.translucencySort(camera.getPos());
        profiler.pop();
    }

    private void drawBlockOutline(
        MatrixStack matrices,
        VertexConsumer vertexConsumer,
        Entity entity,
        double cameraX,
        double cameraY,
        double cameraZ,
        BlockPos pos,
        BlockState state,
        int color
    ) {
        if (SharedConstants.SHAPES) {
            VertexRendering.drawOutline(
                matrices,
                vertexConsumer,
                state.getOutlineShape(this.world, pos),
                pos.getX() - cameraX,
                pos.getY() - cameraY,
                pos.getZ() - cameraZ,
                ColorHelper.fromFloats(1.0F, 1.0F, 1.0F, 1.0F)
            );
            VertexRendering.drawOutline(
                matrices,
                vertexConsumer,
                state.getCollisionShape(this.world, pos),
                pos.getX() - cameraX,
                pos.getY() - cameraY,
                pos.getZ() - cameraZ,
                ColorHelper.fromFloats(0.4F, 0.0F, 0.0F, 0.0F)
            );
            VertexRendering.drawOutline(
                matrices,
                vertexConsumer,
                state.getCullingShape(),
                pos.getX() - cameraX,
                pos.getY() - cameraY,
                pos.getZ() - cameraZ,
                ColorHelper.fromFloats(0.4F, 0.0F, 1.0F, 0.0F)
            );
            VertexRendering.drawOutline(
                matrices,
                vertexConsumer,
                state.getRaycastShape(this.world, pos),
                pos.getX() - cameraX,
                pos.getY() - cameraY,
                pos.getZ() - cameraZ,
                ColorHelper.fromFloats(0.4F, 0.0F, 0.0F, 1.0F)
            );
        } else {
            VertexRendering.drawOutline(
                matrices,
                vertexConsumer,
                state.getOutlineShape(this.world, pos, ShapeContext.of(entity)),
                pos.getX() - cameraX,
                pos.getY() - cameraY,
                pos.getZ() - cameraZ,
                color
            );
        }
    }

    public void updateBlock(BlockView world, BlockPos pos, BlockState oldState, BlockState newState, int flags) {
        this.scheduleSectionRender(pos, (flags & 8) != 0);
    }

    private void scheduleSectionRender(BlockPos pos, boolean important) {
        for (int i = pos.getZ() - 1; i <= pos.getZ() + 1; i++) {
            for (int j = pos.getX() - 1; j <= pos.getX() + 1; j++) {
                for (int k = pos.getY() - 1; k <= pos.getY() + 1; k++) {
                    this.scheduleChunkRender(
                        ChunkSectionPos.getSectionCoord(j), ChunkSectionPos.getSectionCoord(k), ChunkSectionPos.getSectionCoord(i), important
                    );
                }
            }
        }
    }

    public void scheduleBlockRenders(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        for (int i = minZ - 1; i <= maxZ + 1; i++) {
            for (int j = minX - 1; j <= maxX + 1; j++) {
                for (int k = minY - 1; k <= maxY + 1; k++) {
                    this.scheduleChunkRender(ChunkSectionPos.getSectionCoord(j), ChunkSectionPos.getSectionCoord(k), ChunkSectionPos.getSectionCoord(i));
                }
            }
        }
    }

    public void scheduleBlockRerenderIfNeeded(BlockPos pos, BlockState old, BlockState updated) {
        if (this.client.getBakedModelManager().shouldRerender(old, updated)) {
            this.scheduleBlockRenders(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
        }
    }

    public void scheduleChunkRenders3x3x3(int x, int y, int z) {
        this.scheduleChunkRenders(x - 1, y - 1, z - 1, x + 1, y + 1, z + 1);
    }

    public void scheduleChunkRenders(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        for (int i = minZ; i <= maxZ; i++) {
            for (int j = minX; j <= maxX; j++) {
                for (int k = minY; k <= maxY; k++) {
                    this.scheduleChunkRender(j, k, i);
                }
            }
        }
    }

    public void scheduleChunkRender(int chunkX, int chunkY, int chunkZ) {
        this.scheduleChunkRender(chunkX, chunkY, chunkZ, false);
    }

    private void scheduleChunkRender(int x, int y, int z, boolean important) {
        this.chunks.scheduleRebuild(x, y, z, important);
    }

    public void onChunkUnload(long sectionPos) {
        ChunkBuilder.BuiltChunk builtChunk = this.chunks.getRenderedChunk(sectionPos);
        if (builtChunk != null) {
            this.chunkRenderingDataPreparer.schedulePropagationFrom(builtChunk);
        }
    }

    public void addParticle(ParticleEffect particle, boolean force, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
        this.addParticle(particle, force, false, x, y, z, velocityX, velocityY, velocityZ);
    }

    public void addParticle(
        ParticleEffect particle, boolean force, boolean canSpawnOnMinimal, double x, double y, double z, double velocityX, double velocityY, double velocityZ
    ) {
        try {
            Camera camera = this.client.gameRenderer.getCamera();
            ParticlesMode particlesMode = this.getRandomParticleSpawnChance(canSpawnOnMinimal);
            if (force) {
                this.client.particleManager.addParticle(particle, x, y, z, velocityX, velocityY, velocityZ);
            } else if (!(camera.getPos().squaredDistanceTo(x, y, z) > 1024.0)) {
                if (particlesMode != ParticlesMode.MINIMAL) {
                    this.client.particleManager.addParticle(particle, x, y, z, velocityX, velocityY, velocityZ);
                }
            }
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Exception while adding particle");
            CrashReportSection crashReportSection = crashReport.addElement("Particle being added");
            crashReportSection.add("ID", Registries.PARTICLE_TYPE.getId(particle.getType()));
            crashReportSection.add(
                "Parameters", () -> ParticleTypes.TYPE_CODEC.encodeStart(this.world.getRegistryManager().getOps(NbtOps.INSTANCE), particle).toString()
            );
            crashReportSection.add("Position", () -> CrashReportSection.createPositionString(this.world, x, y, z));
            throw new CrashException(crashReport);
        }
    }

    public <T extends ParticleEffect> void addParticle(T parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
        this.addParticle(parameters, parameters.getType().shouldAlwaysSpawn(), x, y, z, velocityX, velocityY, velocityZ);
    }

    private ParticlesMode getRandomParticleSpawnChance(boolean canSpawnOnMinimal) {
        ParticlesMode particlesMode = this.client.options.getParticles().getValue();
        if (canSpawnOnMinimal && particlesMode == ParticlesMode.MINIMAL && this.world.random.nextInt(10) == 0) {
            particlesMode = ParticlesMode.DECREASED;
        }

        if (particlesMode == ParticlesMode.DECREASED && this.world.random.nextInt(3) == 0) {
            particlesMode = ParticlesMode.MINIMAL;
        }

        return particlesMode;
    }

    public void setBlockBreakingInfo(int entityId, BlockPos pos, int stage) {
        if (stage >= 0 && stage < 10) {
            BlockBreakingInfo blockBreakingInfo2 = this.blockBreakingInfos.get(entityId);
            if (blockBreakingInfo2 != null) {
                this.removeBlockBreakingInfo(blockBreakingInfo2);
            }

            if (blockBreakingInfo2 == null
                || blockBreakingInfo2.getPos().getX() != pos.getX()
                || blockBreakingInfo2.getPos().getY() != pos.getY()
                || blockBreakingInfo2.getPos().getZ() != pos.getZ()) {
                blockBreakingInfo2 = new BlockBreakingInfo(entityId, pos);
                this.blockBreakingInfos.put(entityId, blockBreakingInfo2);
            }

            blockBreakingInfo2.setStage(stage);
            blockBreakingInfo2.setLastUpdateTick(this.ticks);
            this.blockBreakingProgressions.computeIfAbsent(blockBreakingInfo2.getPos().asLong(), l -> Sets.newTreeSet()).add(blockBreakingInfo2);
        } else {
            BlockBreakingInfo blockBreakingInfo = this.blockBreakingInfos.remove(entityId);
            if (blockBreakingInfo != null) {
                this.removeBlockBreakingInfo(blockBreakingInfo);
            }
        }
    }

    public boolean isTerrainRenderComplete() {
        return this.chunkBuilder.isEmpty();
    }

    public void scheduleNeighborUpdates(ChunkPos chunkPos) {
        this.chunkRenderingDataPreparer.addNeighbors(chunkPos);
    }

    public void scheduleTerrainUpdate() {
        this.chunkRenderingDataPreparer.scheduleTerrainUpdate();
        this.cloudRenderer.scheduleTerrainUpdate();
    }

    public static int getLightmapCoordinates(BlockRenderView world, BlockPos pos) {
        return getLightmapCoordinates(WorldRenderer.BrightnessGetter.DEFAULT, world, world.getBlockState(pos), pos);
    }

    public static int getLightmapCoordinates(WorldRenderer.BrightnessGetter brightnessGetter, BlockRenderView world, BlockState state, BlockPos pos) {
        if (state.hasEmissiveLighting(world, pos)) {
            return 15728880;
        } else {
            int i = brightnessGetter.packedBrightness(world, pos);
            int j = LightmapTextureManager.getBlockLightCoordinates(i);
            int k = state.getLuminance();
            if (j < k) {
                int l = LightmapTextureManager.getSkyLightCoordinates(i);
                return LightmapTextureManager.pack(k, l);
            } else {
                return i;
            }
        }
    }

    public boolean isRenderingReady(BlockPos pos) {
        ChunkBuilder.BuiltChunk builtChunk = this.chunks.getRenderedChunk(pos);
        return builtChunk != null && builtChunk.currentRenderData.get() != ChunkRenderData.HIDDEN;
    }

    @Nullable
    public Framebuffer getEntityOutlinesFramebuffer() {
        return this.framebufferSet.entityOutlineFramebuffer != null ? this.framebufferSet.entityOutlineFramebuffer.get() : null;
    }

    @Nullable
    public Framebuffer getTranslucentFramebuffer() {
        return this.framebufferSet.translucentFramebuffer != null ? this.framebufferSet.translucentFramebuffer.get() : null;
    }

    @Nullable
    public Framebuffer getEntityFramebuffer() {
        return this.framebufferSet.itemEntityFramebuffer != null ? this.framebufferSet.itemEntityFramebuffer.get() : null;
    }

    @Nullable
    public Framebuffer getParticlesFramebuffer() {
        return this.framebufferSet.particlesFramebuffer != null ? this.framebufferSet.particlesFramebuffer.get() : null;
    }

    @Nullable
    public Framebuffer getWeatherFramebuffer() {
        return this.framebufferSet.weatherFramebuffer != null ? this.framebufferSet.weatherFramebuffer.get() : null;
    }

    @Nullable
    public Framebuffer getCloudsFramebuffer() {
        return this.framebufferSet.cloudsFramebuffer != null ? this.framebufferSet.cloudsFramebuffer.get() : null;
    }

    @Debug
    public ObjectArrayList<ChunkBuilder.BuiltChunk> getBuiltChunks() {
        return this.builtChunks;
    }

    @Debug
    public ChunkRenderingDataPreparer getChunkRenderingDataPreparer() {
        return this.chunkRenderingDataPreparer;
    }

    @Nullable
    public Frustum getCapturedFrustum() {
        return this.capturedFrustum;
    }

    public CloudRenderer getCloudRenderer() {
        return this.cloudRenderer;
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface BrightnessGetter {
        WorldRenderer.BrightnessGetter DEFAULT = (world, pos) -> {
            int i = world.getLightLevel(LightType.SKY, pos);
            int j = world.getLightLevel(LightType.BLOCK, pos);
            return Brightness.pack(j, i);
        };

        int packedBrightness(BlockRenderView world, BlockPos pos);
    }
}

