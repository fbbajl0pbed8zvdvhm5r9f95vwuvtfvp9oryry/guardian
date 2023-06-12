package net.minecraft.client.renderer;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexMultiConsumer;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.io.IOException;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.SortedSet;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.client.renderer.chunk.RenderRegionCache;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SculkChargeParticleOptions;
import net.minecraft.core.particles.ShriekParticleOption;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector4f;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class LevelRenderer implements ResourceManagerReloadListener, AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int CHUNK_SIZE = 16;
    private static final int HALF_CHUNK_SIZE = 8;
    private static final float SKY_DISC_RADIUS = 512.0F;
    private static final int MINIMUM_ADVANCED_CULLING_DISTANCE = 60;
    private static final double CEILED_SECTION_DIAGONAL = Math.ceil(Math.sqrt(3.0) * 16.0);
    private static final int MIN_FOG_DISTANCE = 32;
    private static final int RAIN_RADIUS = 10;
    private static final int RAIN_DIAMETER = 21;
    private static final int TRANSPARENT_SORT_COUNT = 15;
    private static final int HALF_A_SECOND_IN_MILLIS = 500;
    private static final ResourceLocation MOON_LOCATION = new ResourceLocation("textures/environment/moon_phases.png");
    private static final ResourceLocation SUN_LOCATION = new ResourceLocation("textures/environment/sun.png");
    private static final ResourceLocation CLOUDS_LOCATION = new ResourceLocation("textures/environment/clouds.png");
    private static final ResourceLocation END_SKY_LOCATION = new ResourceLocation("textures/environment/end_sky.png");
    private static final ResourceLocation FORCEFIELD_LOCATION = new ResourceLocation("textures/misc/forcefield.png");
    private static final ResourceLocation RAIN_LOCATION = new ResourceLocation("textures/environment/rain.png");
    private static final ResourceLocation SNOW_LOCATION = new ResourceLocation("textures/environment/snow.png");
    public static final Direction[] DIRECTIONS = Direction.values();
    private final Minecraft minecraft;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private final BlockEntityRenderDispatcher blockEntityRenderDispatcher;
    private final RenderBuffers renderBuffers;
    @Nullable
    private ClientLevel level;
    private final BlockingQueue<ChunkRenderDispatcher.RenderChunk> recentlyCompiledChunks = new LinkedBlockingQueue<>();
    private final AtomicReference<LevelRenderer.RenderChunkStorage> renderChunkStorage = new AtomicReference<>();
    private final ObjectArrayList<LevelRenderer.RenderChunkInfo> renderChunksInFrustum = new ObjectArrayList<>(10000);
    /**
     * Global block entities; these are always rendered, even if off-screen.
     * Any block entity is added to this if {@link net.minecraft.client.renderer.blockentity.BlockEntityRenderer#shouldRenderOffScreen(net.minecraft.world.level.block.entity.BlockEntity)} returns {@code true}.
     */
    private final Set<BlockEntity> globalBlockEntities = Sets.newHashSet();
    @Nullable
    private Future<?> lastFullRenderChunkUpdate;
    @Nullable
    private ViewArea viewArea;
    @Nullable
    private VertexBuffer starBuffer;
    @Nullable
    private VertexBuffer skyBuffer;
    @Nullable
    private VertexBuffer darkBuffer;
    private boolean generateClouds = true;
    @Nullable
    private VertexBuffer cloudBuffer;
    private final RunningTrimmedMean frameTimes = new RunningTrimmedMean(100);
    private int ticks;
    private final Int2ObjectMap<BlockDestructionProgress> destroyingBlocks = new Int2ObjectOpenHashMap<>();
    private final Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress = new Long2ObjectOpenHashMap<>();
    private final Map<BlockPos, SoundInstance> playingRecords = Maps.newHashMap();
    @Nullable
    private RenderTarget entityTarget;
    @Nullable
    private PostChain entityEffect;
    @Nullable
    private RenderTarget translucentTarget;
    @Nullable
    private RenderTarget itemEntityTarget;
    @Nullable
    private RenderTarget particlesTarget;
    @Nullable
    private RenderTarget weatherTarget;
    @Nullable
    private RenderTarget cloudsTarget;
    @Nullable
    private PostChain transparencyChain;
    private double lastCameraX = Double.MIN_VALUE;
    private double lastCameraY = Double.MIN_VALUE;
    private double lastCameraZ = Double.MIN_VALUE;
    private int lastCameraChunkX = Integer.MIN_VALUE;
    private int lastCameraChunkY = Integer.MIN_VALUE;
    private int lastCameraChunkZ = Integer.MIN_VALUE;
    private double prevCamX = Double.MIN_VALUE;
    private double prevCamY = Double.MIN_VALUE;
    private double prevCamZ = Double.MIN_VALUE;
    private double prevCamRotX = Double.MIN_VALUE;
    private double prevCamRotY = Double.MIN_VALUE;
    private int prevCloudX = Integer.MIN_VALUE;
    private int prevCloudY = Integer.MIN_VALUE;
    private int prevCloudZ = Integer.MIN_VALUE;
    private Vec3 prevCloudColor = Vec3.ZERO;
    @Nullable
    private CloudStatus prevCloudsType;
    @Nullable
    private ChunkRenderDispatcher chunkRenderDispatcher;
    private int lastViewDistance = -1;
    private int renderedEntities;
    private int culledEntities;
    private Frustum cullingFrustum;
    private boolean captureFrustum;
    @Nullable
    private Frustum capturedFrustum;
    private final Vector4f[] frustumPoints = new Vector4f[8];
    private final Vector3d frustumPos = new Vector3d(0.0, 0.0, 0.0);
    private double xTransparentOld;
    private double yTransparentOld;
    private double zTransparentOld;
    private boolean needsFullRenderChunkUpdate = true;
    private final AtomicLong nextFullUpdateMillis = new AtomicLong(0L);
    private final AtomicBoolean needsFrustumUpdate = new AtomicBoolean(false);
    private int rainSoundTime;
    private final float[] rainSizeX = new float[1024];
    private final float[] rainSizeZ = new float[1024];

    public LevelRenderer(
        Minecraft minecraft,
        EntityRenderDispatcher entityRenderDispatcher,
        BlockEntityRenderDispatcher blockEntityRenderDispatcher,
        RenderBuffers renderBuffers
    ) {
        this.minecraft = minecraft;
        this.entityRenderDispatcher = entityRenderDispatcher;
        this.blockEntityRenderDispatcher = blockEntityRenderDispatcher;
        this.renderBuffers = renderBuffers;

        for (int i = 0; i < 32; i++) {
            for (int j = 0; j < 32; j++) {
                float f = j - 16;
                float g = i - 16;
                float h = Mth.sqrt(f * f + g * g);
                this.rainSizeX[i << 5 | j] = -g / h;
                this.rainSizeZ[i << 5 | j] = f / h;
            }
        }

        this.createStars();
        this.createLightSky();
        this.createDarkSky();
    }

    private void renderSnowAndRain(LightTexture lightTexture, float partialTick, double camX, double camY, double camZ) {
        float f = this.minecraft.level.getRainLevel(partialTick);
        if (!(f <= 0.0F)) {
            lightTexture.turnOnLightLayer();
            Level level = this.minecraft.level;
            int i = Mth.floor(camX);
            int j = Mth.floor(camY);
            int k = Mth.floor(camZ);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuilder();
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            int l = 5;
            if (Minecraft.useFancyGraphics()) {
                l = 10;
            }

            RenderSystem.depthMask(Minecraft.useShaderTransparency());
            int m = -1;
            float g = this.ticks + partialTick;
            RenderSystem.setShader(GameRenderer::getParticleShader);
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for (int n = k - l; n <= k + l; n++) {
                for (int o = i - l; o <= i + l; o++) {
                    int p = (n - k + 16) * 32 + o - i + 16;
                    double d = this.rainSizeX[p] * 0.5;
                    double e = this.rainSizeZ[p] * 0.5;
                    mutableBlockPos.set(o, camY, n);
                    Biome biome = level.getBiome(mutableBlockPos).value();
                    if (biome.hasPrecipitation()) {
                        int q = level.getHeight(Heightmap.Types.MOTION_BLOCKING, o, n);
                        int r = j - l;
                        int s = j + l;
                        if (r < q) {
                            r = q;
                        }

                        if (s < q) {
                            s = q;
                        }

                        int t = q;
                        if (t < j) {
                            t = j;
                        }

                        if (r != s) {
                            RandomSource randomSource = RandomSource.create(o * o * 3121 + o * 45238971 ^ n * n * 418711 + n * 13761);
                            mutableBlockPos.set(o, r, n);
                            Biome.Precipitation precipitation = biome.getPrecipitationAt(mutableBlockPos);
                            if (precipitation == Biome.Precipitation.RAIN) {
                                if (m != 0) {
                                    if (m >= 0) {
                                        tesselator.end();
                                    }

                                    m = 0;
                                    RenderSystem.setShaderTexture(0, RAIN_LOCATION);
                                    bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
                                }

                                int u = this.ticks + o * o * 3121 + o * 45238971 + n * n * 418711 + n * 13761 & 31;
                                float h = -(u + partialTick) / 32.0F * (3.0F + randomSource.nextFloat());
                                double v = o + 0.5 - camX;
                                double w = n + 0.5 - camZ;
                                float x = (float)Math.sqrt(v * v + w * w) / l;
                                float y = ((1.0F - x * x) * 0.5F + 0.5F) * f;
                                mutableBlockPos.set(o, t, n);
                                int z = getLightColor(level, mutableBlockPos);
                                bufferBuilder.vertex(o - camX - d + 0.5, s - camY, n - camZ - e + 0.5)
                                    .uv(0.0F, r * 0.25F + h)
                                    .color(1.0F, 1.0F, 1.0F, y)
                                    .uv2(z)
                                    .endVertex();
                                bufferBuilder.vertex(o - camX + d + 0.5, s - camY, n - camZ + e + 0.5)
                                    .uv(1.0F, r * 0.25F + h)
                                    .color(1.0F, 1.0F, 1.0F, y)
                                    .uv2(z)
                                    .endVertex();
                                bufferBuilder.vertex(o - camX + d + 0.5, r - camY, n - camZ + e + 0.5)
                                    .uv(1.0F, s * 0.25F + h)
                                    .color(1.0F, 1.0F, 1.0F, y)
                                    .uv2(z)
                                    .endVertex();
                                bufferBuilder.vertex(o - camX - d + 0.5, r - camY, n - camZ - e + 0.5)
                                    .uv(0.0F, s * 0.25F + h)
                                    .color(1.0F, 1.0F, 1.0F, y)
                                    .uv2(z)
                                    .endVertex();
                            } else if (precipitation == Biome.Precipitation.SNOW) {
                                if (m != 1) {
                                    if (m >= 0) {
                                        tesselator.end();
                                    }

                                    m = 1;
                                    RenderSystem.setShaderTexture(0, SNOW_LOCATION);
                                    bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
                                }

                                float ab = -((this.ticks & 511) + partialTick) / 512.0F;
                                float bb = (float)(randomSource.nextDouble() + g * 0.01 * (float)randomSource.nextGaussian());
                                float cb = (float)(randomSource.nextDouble() + g * (float)randomSource.nextGaussian() * 0.001);
                                double db = o + 0.5 - camX;
                                double eb = n + 0.5 - camZ;
                                float fb = (float)Math.sqrt(db * db + eb * eb) / l;
                                float gb = ((1.0F - fb * fb) * 0.3F + 0.5F) * f;
                                mutableBlockPos.set(o, t, n);
                                int hb = getLightColor(level, mutableBlockPos);
                                int ib = hb >> 16 & 65535;
                                int jb = hb & 65535;
                                int kb = (ib * 3 + 240) / 4;
                                int lb = (jb * 3 + 240) / 4;
                                bufferBuilder.vertex(o - camX - d + 0.5, s - camY, n - camZ - e + 0.5)
                                    .uv(0.0F + bb, r * 0.25F + ab + cb)
                                    .color(1.0F, 1.0F, 1.0F, gb)
                                    .uv2(lb, kb)
                                    .endVertex();
                                bufferBuilder.vertex(o - camX + d + 0.5, s - camY, n - camZ + e + 0.5)
                                    .uv(1.0F + bb, r * 0.25F + ab + cb)
                                    .color(1.0F, 1.0F, 1.0F, gb)
                                    .uv2(lb, kb)
                                    .endVertex();
                                bufferBuilder.vertex(o - camX + d + 0.5, r - camY, n - camZ + e + 0.5)
                                    .uv(1.0F + bb, s * 0.25F + ab + cb)
                                    .color(1.0F, 1.0F, 1.0F, gb)
                                    .uv2(lb, kb)
                                    .endVertex();
                                bufferBuilder.vertex(o - camX - d + 0.5, r - camY, n - camZ - e + 0.5)
                                    .uv(0.0F + bb, s * 0.25F + ab + cb)
                                    .color(1.0F, 1.0F, 1.0F, gb)
                                    .uv2(lb, kb)
                                    .endVertex();
                            }
                        }
                    }
                }
            }

            if (m >= 0) {
                tesselator.end();
            }

            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            lightTexture.turnOffLightLayer();
        }
    }

    public void tickRain(Camera camera) {
        float f = this.minecraft.level.getRainLevel(1.0F) / (Minecraft.useFancyGraphics() ? 1.0F : 2.0F);
        if (!(f <= 0.0F)) {
            RandomSource randomSource = RandomSource.create(this.ticks * 312987231L);
            LevelReader levelReader = this.minecraft.level;
            BlockPos blockPos = BlockPos.containing(camera.getPosition());
            BlockPos blockPos2 = null;
            int i = (int)(100.0F * f * f) / (this.minecraft.options.particles().get() == ParticleStatus.DECREASED ? 2 : 1);

            for (int j = 0; j < i; j++) {
                int k = randomSource.nextInt(21) - 10;
                int l = randomSource.nextInt(21) - 10;
                BlockPos blockPos3 = levelReader.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPos.offset(k, 0, l));
                if (blockPos3.getY() > levelReader.getMinBuildHeight() && blockPos3.getY() <= blockPos.getY() + 10 && blockPos3.getY() >= blockPos.getY() - 10) {
                    Biome biome = levelReader.getBiome(blockPos3).value();
                    if (biome.getPrecipitationAt(blockPos3) == Biome.Precipitation.RAIN) {
                        blockPos2 = blockPos3.below();
                        if (this.minecraft.options.particles().get() == ParticleStatus.MINIMAL) {
                            break;
                        }

                        double d = randomSource.nextDouble();
                        double e = randomSource.nextDouble();
                        BlockState blockState = levelReader.getBlockState(blockPos2);
                        FluidState fluidState = levelReader.getFluidState(blockPos2);
                        VoxelShape voxelShape = blockState.getCollisionShape(levelReader, blockPos2);
                        double g = voxelShape.max(Direction.Axis.Y, d, e);
                        double h = fluidState.getHeight(levelReader, blockPos2);
                        double m = Math.max(g, h);
                        ParticleOptions particleOptions = !fluidState.is(FluidTags.LAVA)
                                && !blockState.is(Blocks.MAGMA_BLOCK)
                                && !CampfireBlock.isLitCampfire(blockState)
                            ? ParticleTypes.RAIN
                            : ParticleTypes.SMOKE;
                        this.minecraft.level.addParticle(particleOptions, blockPos2.getX() + d, blockPos2.getY() + m, blockPos2.getZ() + e, 0.0, 0.0, 0.0);
                    }
                }
            }

            if (blockPos2 != null && randomSource.nextInt(3) < this.rainSoundTime++) {
                this.rainSoundTime = 0;
                if (blockPos2.getY() > blockPos.getY() + 1
                    && levelReader.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPos).getY() > Mth.floor(blockPos.getY())) {
                    this.minecraft.level.playLocalSound(blockPos2, SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER, 0.1F, 0.5F, false);
                } else {
                    this.minecraft.level.playLocalSound(blockPos2, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.2F, 1.0F, false);
                }
            }
        }
    }

    @Override
    public void close() {
        if (this.entityEffect != null) {
            this.entityEffect.close();
        }

        if (this.transparencyChain != null) {
            this.transparencyChain.close();
        }
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        this.initOutline();
        if (Minecraft.useShaderTransparency()) {
            this.initTransparency();
        }
    }

    public void initOutline() {
        if (this.entityEffect != null) {
            this.entityEffect.close();
        }

        ResourceLocation resourceLocation = new ResourceLocation("shaders/post/entity_outline.json");

        try {
            this.entityEffect = new PostChain(
                this.minecraft.getTextureManager(), this.minecraft.getResourceManager(), this.minecraft.getMainRenderTarget(), resourceLocation
            );
            this.entityEffect.resize(this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight());
            this.entityTarget = this.entityEffect.getTempTarget("final");
        } catch (IOException iOException) {
            LOGGER.warn("Failed to load shader: {}", resourceLocation, iOException);
            this.entityEffect = null;
            this.entityTarget = null;
        } catch (JsonSyntaxException jsonSyntaxException) {
            LOGGER.warn("Failed to parse shader: {}", resourceLocation, jsonSyntaxException);
            this.entityEffect = null;
            this.entityTarget = null;
        }
    }

    private void initTransparency() {
        this.deinitTransparency();
        ResourceLocation resourceLocation = new ResourceLocation("shaders/post/transparency.json");

        try {
            PostChain postChain = new PostChain(
                this.minecraft.getTextureManager(), this.minecraft.getResourceManager(), this.minecraft.getMainRenderTarget(), resourceLocation
            );
            postChain.resize(this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight());
            RenderTarget renderTarget = postChain.getTempTarget("translucent");
            RenderTarget renderTarget2 = postChain.getTempTarget("itemEntity");
            RenderTarget renderTarget3 = postChain.getTempTarget("particles");
            RenderTarget renderTarget4 = postChain.getTempTarget("weather");
            RenderTarget renderTarget5 = postChain.getTempTarget("clouds");
            this.transparencyChain = postChain;
            this.translucentTarget = renderTarget;
            this.itemEntityTarget = renderTarget2;
            this.particlesTarget = renderTarget3;
            this.weatherTarget = renderTarget4;
            this.cloudsTarget = renderTarget5;
        } catch (Exception exception) {
            String string = exception instanceof JsonSyntaxException ? "parse" : "load";
            String string2 = "Failed to " + string + " shader: " + resourceLocation;
            LevelRenderer.TransparencyShaderException transparencyShaderException = new LevelRenderer.TransparencyShaderException(string2, exception);
            if (this.minecraft.getResourcePackRepository().getSelectedIds().size() > 1) {
                Component component = this.minecraft
                    .getResourceManager()
                    .listPacks()
                    .findFirst()
                    .map(levelRenderer -> Component.literal(levelRenderer.packId()))
                    .orElse(null);
                this.minecraft.options.graphicsMode().set(GraphicsStatus.FANCY);
                this.minecraft.clearResourcePacksOnError(transparencyShaderException, component);
            } else {
                CrashReport crashReport = this.minecraft.fillReport(new CrashReport(string2, transparencyShaderException));
                this.minecraft.options.graphicsMode().set(GraphicsStatus.FANCY);
                this.minecraft.options.save();
                LOGGER.error(LogUtils.FATAL_MARKER, string2, transparencyShaderException);
                this.minecraft.emergencySave();
                Minecraft.crash(crashReport);
            }
        }
    }

    private void deinitTransparency() {
        if (this.transparencyChain != null) {
            this.transparencyChain.close();
            this.translucentTarget.destroyBuffers();
            this.itemEntityTarget.destroyBuffers();
            this.particlesTarget.destroyBuffers();
            this.weatherTarget.destroyBuffers();
            this.cloudsTarget.destroyBuffers();
            this.transparencyChain = null;
            this.translucentTarget = null;
            this.itemEntityTarget = null;
            this.particlesTarget = null;
            this.weatherTarget = null;
            this.cloudsTarget = null;
        }
    }

    public void doEntityOutline() {
        if (this.shouldShowEntityOutlines()) {
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ZERO,
                GlStateManager.DestFactor.ONE
            );
            this.entityTarget.blitToScreen(this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight(), false);
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
        }
    }

    protected boolean shouldShowEntityOutlines() {
        return !this.minecraft.gameRenderer.isPanoramicMode() && this.entityTarget != null && this.entityEffect != null && this.minecraft.player != null;
    }

    private void createDarkSky() {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        if (this.darkBuffer != null) {
            this.darkBuffer.close();
        }

        this.darkBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        BufferBuilder.RenderedBuffer renderedBuffer = buildSkyDisc(bufferBuilder, -16.0F);
        this.darkBuffer.bind();
        this.darkBuffer.upload(renderedBuffer);
        VertexBuffer.unbind();
    }

    private void createLightSky() {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        if (this.skyBuffer != null) {
            this.skyBuffer.close();
        }

        this.skyBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        BufferBuilder.RenderedBuffer renderedBuffer = buildSkyDisc(bufferBuilder, 16.0F);
        this.skyBuffer.bind();
        this.skyBuffer.upload(renderedBuffer);
        VertexBuffer.unbind();
    }

    private static BufferBuilder.RenderedBuffer buildSkyDisc(BufferBuilder builder, float y) {
        float f = Math.signum(y) * 512.0F;
        float g = 512.0F;
        RenderSystem.setShader(GameRenderer::getPositionShader);
        builder.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
        builder.vertex(0.0, y, 0.0).endVertex();

        for (int i = -180; i <= 180; i += 45) {
            builder.vertex(f * Mth.cos(i * (float) (Math.PI / 180.0)), y, 512.0F * Mth.sin(i * (float) (Math.PI / 180.0))).endVertex();
        }

        return builder.end();
    }

    private void createStars() {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionShader);
        if (this.starBuffer != null) {
            this.starBuffer.close();
        }

        this.starBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        BufferBuilder.RenderedBuffer renderedBuffer = this.drawStars(bufferBuilder);
        this.starBuffer.bind();
        this.starBuffer.upload(renderedBuffer);
        VertexBuffer.unbind();
    }

    private BufferBuilder.RenderedBuffer drawStars(BufferBuilder builder) {
        RandomSource randomSource = RandomSource.create(10842L);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);

        for (int i = 0; i < 1500; i++) {
            double d = randomSource.nextFloat() * 2.0F - 1.0F;
            double e = randomSource.nextFloat() * 2.0F - 1.0F;
            double f = randomSource.nextFloat() * 2.0F - 1.0F;
            double g = 0.15F + randomSource.nextFloat() * 0.1F;
            double h = d * d + e * e + f * f;
            if (h < 1.0 && h > 0.01) {
                h = 1.0 / Math.sqrt(h);
                d *= h;
                e *= h;
                f *= h;
                double j = d * 100.0;
                double k = e * 100.0;
                double l = f * 100.0;
                double m = Math.atan2(d, f);
                double n = Math.sin(m);
                double o = Math.cos(m);
                double p = Math.atan2(Math.sqrt(d * d + f * f), e);
                double q = Math.sin(p);
                double r = Math.cos(p);
                double s = randomSource.nextDouble() * Math.PI * 2.0;
                double t = Math.sin(s);
                double u = Math.cos(s);

                for (int v = 0; v < 4; v++) {
                    double w = 0.0;
                    double x = ((v & 2) - 1) * g;
                    double y = ((v + 1 & 2) - 1) * g;
                    double z = 0.0;
                    double ab = x * u - y * t;
                    double bb = y * u + x * t;
                    double cb = bb;
                    double db = ab * q + 0.0 * r;
                    double eb = 0.0 * q - ab * r;
                    double fb = eb * n - cb * o;
                    double gb = db;
                    double hb = cb * n + eb * o;
                    builder.vertex(j + fb, k + gb, l + hb).endVertex();
                }
            }
        }

        return builder.end();
    }

    /**
     * @param level the level to set, or {@code null} to clear
     */
    public void setLevel(@Nullable ClientLevel level) {
        this.lastCameraX = Double.MIN_VALUE;
        this.lastCameraY = Double.MIN_VALUE;
        this.lastCameraZ = Double.MIN_VALUE;
        this.lastCameraChunkX = Integer.MIN_VALUE;
        this.lastCameraChunkY = Integer.MIN_VALUE;
        this.lastCameraChunkZ = Integer.MIN_VALUE;
        this.entityRenderDispatcher.setLevel(level);
        this.level = level;
        if (level != null) {
            this.allChanged();
        } else {
            if (this.viewArea != null) {
                this.viewArea.releaseAllBuffers();
                this.viewArea = null;
            }

            if (this.chunkRenderDispatcher != null) {
                this.chunkRenderDispatcher.dispose();
            }

            this.chunkRenderDispatcher = null;
            this.globalBlockEntities.clear();
            this.renderChunkStorage.set(null);
            this.renderChunksInFrustum.clear();
        }
    }

    public void graphicsChanged() {
        if (Minecraft.useShaderTransparency()) {
            this.initTransparency();
        } else {
            this.deinitTransparency();
        }
    }

    /**
     * Loads all renderers and sets up the basic options usage.
     */
    public void allChanged() {
        if (this.level != null) {
            this.graphicsChanged();
            this.level.clearTintCaches();
            if (this.chunkRenderDispatcher == null) {
                this.chunkRenderDispatcher = new ChunkRenderDispatcher(
                    this.level, this, Util.backgroundExecutor(), this.minecraft.is64Bit(), this.renderBuffers.fixedBufferPack()
                );
            } else {
                this.chunkRenderDispatcher.setLevel(this.level);
            }

            this.needsFullRenderChunkUpdate = true;
            this.generateClouds = true;
            this.recentlyCompiledChunks.clear();
            ItemBlockRenderTypes.setFancy(Minecraft.useFancyGraphics());
            this.lastViewDistance = this.minecraft.options.getEffectiveRenderDistance();
            if (this.viewArea != null) {
                this.viewArea.releaseAllBuffers();
            }

            this.chunkRenderDispatcher.blockUntilClear();
            synchronized (this.globalBlockEntities) {
                this.globalBlockEntities.clear();
            }

            this.viewArea = new ViewArea(this.chunkRenderDispatcher, this.level, this.minecraft.options.getEffectiveRenderDistance(), this);
            if (this.lastFullRenderChunkUpdate != null) {
                try {
                    this.lastFullRenderChunkUpdate.get();
                    this.lastFullRenderChunkUpdate = null;
                } catch (Exception exception) {
                    LOGGER.warn("Full update failed", exception);
                }
            }

            this.renderChunkStorage.set(new LevelRenderer.RenderChunkStorage(this.viewArea.chunks.length));
            this.renderChunksInFrustum.clear();
            Entity entity = this.minecraft.getCameraEntity();
            if (entity != null) {
                this.viewArea.repositionCamera(entity.getX(), entity.getZ());
            }
        }
    }

    public void resize(int width, int height) {
        this.needsUpdate();
        if (this.entityEffect != null) {
            this.entityEffect.resize(width, height);
        }

        if (this.transparencyChain != null) {
            this.transparencyChain.resize(width, height);
        }
    }

    /**
     * @return chunk rendering statistics to display on the {@linkplain net.minecraft.client.gui.components.DebugScreenOverlay debug overlay}
     */
    public String getChunkStatistics() {
        int i = this.viewArea.chunks.length;
        int j = this.countRenderedChunks();
        return String.format(
            Locale.ROOT,
            "C: %d/%d %sD: %d, %s",
            j,
            i,
            this.minecraft.smartCull ? "(s) " : "",
            this.lastViewDistance,
            this.chunkRenderDispatcher == null ? "null" : this.chunkRenderDispatcher.getStats()
        );
    }

    public ChunkRenderDispatcher getChunkRenderDispatcher() {
        return this.chunkRenderDispatcher;
    }

    public double getTotalChunks() {
        return this.viewArea.chunks.length;
    }

    public double getLastViewDistance() {
        return this.lastViewDistance;
    }

    public int countRenderedChunks() {
        int i = 0;

        for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunksInFrustum) {
            if (!renderChunkInfo.chunk.getCompiledChunk().hasNoRenderableLayers()) {
                i++;
            }
        }

        return i;
    }

    /**
     * @return entity rendering statistics to display on the {@linkplain net.minecraft.client.gui.components.DebugScreenOverlay debug overlay}
     */
    public String getEntityStatistics() {
        return "E: "
            + this.renderedEntities
            + "/"
            + this.level.getEntityCount()
            + ", B: "
            + this.culledEntities
            + ", SD: "
            + this.level.getServerSimulationDistance();
    }

    private void setupRender(Camera camera, Frustum frustum, boolean hasCapturedFrustum, boolean isSpectator) {
        Vec3 vec3 = camera.getPosition();
        if (this.minecraft.options.getEffectiveRenderDistance() != this.lastViewDistance) {
            this.allChanged();
        }

        this.level.getProfiler().push("camera");
        double d = this.minecraft.player.getX();
        double e = this.minecraft.player.getY();
        double f = this.minecraft.player.getZ();
        int i = SectionPos.posToSectionCoord(d);
        int j = SectionPos.posToSectionCoord(e);
        int k = SectionPos.posToSectionCoord(f);
        if (this.lastCameraChunkX != i || this.lastCameraChunkY != j || this.lastCameraChunkZ != k) {
            this.lastCameraX = d;
            this.lastCameraY = e;
            this.lastCameraZ = f;
            this.lastCameraChunkX = i;
            this.lastCameraChunkY = j;
            this.lastCameraChunkZ = k;
            this.viewArea.repositionCamera(d, f);
        }

        this.chunkRenderDispatcher.setCamera(vec3);
        this.level.getProfiler().popPush("cull");
        this.minecraft.getProfiler().popPush("culling");
        BlockPos blockPos = camera.getBlockPosition();
        double g = Math.floor(vec3.x / 8.0);
        double h = Math.floor(vec3.y / 8.0);
        double l = Math.floor(vec3.z / 8.0);
        this.needsFullRenderChunkUpdate = this.needsFullRenderChunkUpdate || g != this.prevCamX || h != this.prevCamY || l != this.prevCamZ;
        this.nextFullUpdateMillis.updateAndGet(lx -> {
            if (lx > 0L && System.currentTimeMillis() > lx) {
                this.needsFullRenderChunkUpdate = true;
                return 0L;
            } else {
                return lx;
            }
        });
        this.prevCamX = g;
        this.prevCamY = h;
        this.prevCamZ = l;
        this.minecraft.getProfiler().popPush("update");
        boolean bl = this.minecraft.smartCull;
        if (isSpectator && this.level.getBlockState(blockPos).isSolidRender(this.level, blockPos)) {
            bl = false;
        }

        if (!hasCapturedFrustum) {
            if (this.needsFullRenderChunkUpdate && (this.lastFullRenderChunkUpdate == null || this.lastFullRenderChunkUpdate.isDone())) {
                this.minecraft.getProfiler().push("full_update_schedule");
                this.needsFullRenderChunkUpdate = false;
                boolean bl2 = bl;
                this.lastFullRenderChunkUpdate = Util.backgroundExecutor().submit(() -> {
                    Queue<LevelRenderer.RenderChunkInfo> queue = Queues.newArrayDeque();
                    this.initializeQueueForFullUpdate(camera, queue);
                    LevelRenderer.RenderChunkStorage renderChunkStoragex = new LevelRenderer.RenderChunkStorage(this.viewArea.chunks.length);
                    this.updateRenderChunks(renderChunkStoragex.renderChunks, renderChunkStoragex.renderInfoMap, vec3, queue, bl2);
                    this.renderChunkStorage.set(renderChunkStoragex);
                    this.needsFrustumUpdate.set(true);
                });
                this.minecraft.getProfiler().pop();
            }

            LevelRenderer.RenderChunkStorage renderChunkStorage = this.renderChunkStorage.get();
            if (!this.recentlyCompiledChunks.isEmpty()) {
                this.minecraft.getProfiler().push("partial_update");
                Queue<LevelRenderer.RenderChunkInfo> queue = Queues.newArrayDeque();

                while (!this.recentlyCompiledChunks.isEmpty()) {
                    ChunkRenderDispatcher.RenderChunk renderChunk = this.recentlyCompiledChunks.poll();
                    LevelRenderer.RenderChunkInfo renderChunkInfo = renderChunkStorage.renderInfoMap.get(renderChunk);
                    if (renderChunkInfo != null && renderChunkInfo.chunk == renderChunk) {
                        queue.add(renderChunkInfo);
                    }
                }

                this.updateRenderChunks(renderChunkStorage.renderChunks, renderChunkStorage.renderInfoMap, vec3, queue, bl);
                this.needsFrustumUpdate.set(true);
                this.minecraft.getProfiler().pop();
            }

            double m = Math.floor(camera.getXRot() / 2.0F);
            double n = Math.floor(camera.getYRot() / 2.0F);
            if (this.needsFrustumUpdate.compareAndSet(true, false) || m != this.prevCamRotX || n != this.prevCamRotY) {
                this.applyFrustum(new Frustum(frustum).offsetToFullyIncludeCameraCube(8));
                this.prevCamRotX = m;
                this.prevCamRotY = n;
            }
        }

        this.minecraft.getProfiler().pop();
    }

    private void applyFrustum(Frustum frustum) {
        if (!Minecraft.getInstance().isSameThread()) {
            throw new IllegalStateException("applyFrustum called from wrong thread: " + Thread.currentThread().getName());
        }

        this.minecraft.getProfiler().push("apply_frustum");
        this.renderChunksInFrustum.clear();

        for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunkStorage.get().renderChunks) {
            if (frustum.isVisible(renderChunkInfo.chunk.getBoundingBox())) {
                this.renderChunksInFrustum.add(renderChunkInfo);
            }
        }

        this.minecraft.getProfiler().pop();
    }

    private void initializeQueueForFullUpdate(Camera camera, Queue<LevelRenderer.RenderChunkInfo> infoQueue) {
        int i = 16;
        Vec3 vec3 = camera.getPosition();
        BlockPos blockPos = camera.getBlockPosition();
        ChunkRenderDispatcher.RenderChunk renderChunk = this.viewArea.getRenderChunkAt(blockPos);
        if (renderChunk == null) {
            boolean bl = blockPos.getY() > this.level.getMinBuildHeight();
            int j = bl ? this.level.getMaxBuildHeight() - 8 : this.level.getMinBuildHeight() + 8;
            int k = Mth.floor(vec3.x / 16.0) * 16;
            int l = Mth.floor(vec3.z / 16.0) * 16;
            List<LevelRenderer.RenderChunkInfo> list = Lists.newArrayList();

            for (int m = -this.lastViewDistance; m <= this.lastViewDistance; m++) {
                for (int n = -this.lastViewDistance; n <= this.lastViewDistance; n++) {
                    ChunkRenderDispatcher.RenderChunk renderChunk2 = this.viewArea
                        .getRenderChunkAt(new BlockPos(k + SectionPos.sectionToBlockCoord(m, 8), j, l + SectionPos.sectionToBlockCoord(n, 8)));
                    if (renderChunk2 != null) {
                        list.add(new LevelRenderer.RenderChunkInfo(renderChunk2, null, 0));
                    }
                }
            }

            list.sort(Comparator.comparingDouble(renderChunkInfo -> blockPos.distSqr(renderChunkInfo.chunk.getOrigin().offset(8, 8, 8))));
            infoQueue.addAll(list);
        } else {
            infoQueue.add(new LevelRenderer.RenderChunkInfo(renderChunk, null, 0));
        }
    }

    public void addRecentlyCompiledChunk(ChunkRenderDispatcher.RenderChunk renderChunk) {
        this.recentlyCompiledChunks.add(renderChunk);
    }

    private void updateRenderChunks(
        LinkedHashSet<LevelRenderer.RenderChunkInfo> chunkInfos,
        LevelRenderer.RenderInfoMap infoMap,
        Vec3 viewVector,
        Queue<LevelRenderer.RenderChunkInfo> infoQueue,
        boolean shouldCull
    ) {
        int i = 16;
        BlockPos blockPos = new BlockPos(Mth.floor(viewVector.x / 16.0) * 16, Mth.floor(viewVector.y / 16.0) * 16, Mth.floor(viewVector.z / 16.0) * 16);
        BlockPos blockPos2 = blockPos.offset(8, 8, 8);
        Entity.setViewScale(
            Mth.clamp(this.minecraft.options.getEffectiveRenderDistance() / 8.0, 1.0, 2.5) * this.minecraft.options.entityDistanceScaling().get()
        );

        while (!infoQueue.isEmpty()) {
            LevelRenderer.RenderChunkInfo renderChunkInfo = infoQueue.poll();
            ChunkRenderDispatcher.RenderChunk renderChunk = renderChunkInfo.chunk;
            chunkInfos.add(renderChunkInfo);
            boolean bl = Math.abs(renderChunk.getOrigin().getX() - blockPos.getX()) > 60
                || Math.abs(renderChunk.getOrigin().getY() - blockPos.getY()) > 60
                || Math.abs(renderChunk.getOrigin().getZ() - blockPos.getZ()) > 60;

            for (Direction direction : DIRECTIONS) {
                ChunkRenderDispatcher.RenderChunk renderChunk2 = this.getRelativeFrom(blockPos, renderChunk, direction);
                if (renderChunk2 != null && (!shouldCull || !renderChunkInfo.hasDirection(direction.getOpposite()))) {
                    if (shouldCull && renderChunkInfo.hasSourceDirections()) {
                        ChunkRenderDispatcher.CompiledChunk compiledChunk = renderChunk.getCompiledChunk();
                        boolean bl2 = false;

                        for (int j = 0; j < DIRECTIONS.length; j++) {
                            if (renderChunkInfo.hasSourceDirection(j) && compiledChunk.facesCanSeeEachother(DIRECTIONS[j].getOpposite(), direction)) {
                                bl2 = true;
                                break;
                            }
                        }

                        if (!bl2) {
                            continue;
                        }
                    }

                    if (shouldCull && bl) {
                        BlockPos blockPos3 = renderChunk2.getOrigin();
                        BlockPos blockPos4 = blockPos3.offset(
                            (direction.getAxis() == Direction.Axis.X ? blockPos2.getX() <= blockPos3.getX() : blockPos2.getX() >= blockPos3.getX()) ? 0 : 16,
                            (direction.getAxis() == Direction.Axis.Y ? blockPos2.getY() <= blockPos3.getY() : blockPos2.getY() >= blockPos3.getY()) ? 0 : 16,
                            (direction.getAxis() == Direction.Axis.Z ? blockPos2.getZ() <= blockPos3.getZ() : blockPos2.getZ() >= blockPos3.getZ()) ? 0 : 16
                        );
                        Vec3 vec3 = new Vec3(blockPos4.getX(), blockPos4.getY(), blockPos4.getZ());
                        Vec3 vec32 = viewVector.subtract(vec3).normalize().scale(CEILED_SECTION_DIAGONAL);
                        boolean bl3 = true;

                        while (viewVector.subtract(vec3).lengthSqr() > 3600.0) {
                            vec3 = vec3.add(vec32);
                            if (vec3.y > this.level.getMaxBuildHeight() || vec3.y < this.level.getMinBuildHeight()) {
                                break;
                            }

                            ChunkRenderDispatcher.RenderChunk renderChunk3 = this.viewArea.getRenderChunkAt(BlockPos.containing(vec3.x, vec3.y, vec3.z));
                            if (renderChunk3 == null || infoMap.get(renderChunk3) == null) {
                                bl3 = false;
                                break;
                            }
                        }

                        if (!bl3) {
                            continue;
                        }
                    }

                    LevelRenderer.RenderChunkInfo renderChunkInfo2 = infoMap.get(renderChunk2);
                    if (renderChunkInfo2 != null) {
                        renderChunkInfo2.addSourceDirection(direction);
                    } else if (!renderChunk2.hasAllNeighbors()) {
                        if (!this.closeToBorder(blockPos, renderChunk)) {
                            this.nextFullUpdateMillis.set(System.currentTimeMillis() + 500L);
                        }
                    } else {
                        LevelRenderer.RenderChunkInfo renderChunkInfo3 = new LevelRenderer.RenderChunkInfo(renderChunk2, direction, renderChunkInfo.step + 1);
                        renderChunkInfo3.setDirections(renderChunkInfo.directions, direction);
                        infoQueue.add(renderChunkInfo3);
                        infoMap.put(renderChunk2, renderChunkInfo3);
                    }
                }
            }
        }
    }

    /**
     * @return the specified {@code renderChunk} offset in the specified {@code direction}, or {@code null} if it can't be seen by the camera at the specified {@code cameraChunkPos}
     * 
     * @param cameraChunkPos the minimum block position of the chunk the camera is in
     */
    @Nullable
    private ChunkRenderDispatcher.RenderChunk getRelativeFrom(BlockPos cameraChunkPos, ChunkRenderDispatcher.RenderChunk renderChunk, Direction facing) {
        BlockPos blockPos = renderChunk.getRelativeOrigin(facing);
        if (Mth.abs(cameraChunkPos.getX() - blockPos.getX()) > this.lastViewDistance * 16) {
            return null;
        } else if (Mth.abs(cameraChunkPos.getY() - blockPos.getY()) > this.lastViewDistance * 16
            || blockPos.getY() < this.level.getMinBuildHeight()
            || blockPos.getY() >= this.level.getMaxBuildHeight()) {
            return null;
        } else {
            return Mth.abs(cameraChunkPos.getZ() - blockPos.getZ()) > this.lastViewDistance * 16 ? null : this.viewArea.getRenderChunkAt(blockPos);
        }
    }

    private boolean closeToBorder(BlockPos pos, ChunkRenderDispatcher.RenderChunk chunk) {
        int i = SectionPos.blockToSectionCoord(pos.getX());
        int j = SectionPos.blockToSectionCoord(pos.getZ());
        BlockPos blockPos = chunk.getOrigin();
        int k = SectionPos.blockToSectionCoord(blockPos.getX());
        int l = SectionPos.blockToSectionCoord(blockPos.getZ());
        return !ChunkMap.isChunkInRange(k, l, i, j, this.lastViewDistance - 3);
    }

    private void captureFrustum(Matrix4f viewMatrix, Matrix4f projectionMatrix, double camX, double camY, double camZ, Frustum capturedFrustrum) {
        this.capturedFrustum = capturedFrustrum;
        Matrix4f matrix4f = new Matrix4f(projectionMatrix);
        matrix4f.mul(viewMatrix);
        matrix4f.invert();
        this.frustumPos.x = camX;
        this.frustumPos.y = camY;
        this.frustumPos.z = camZ;
        this.frustumPoints[0] = new Vector4f(-1.0F, -1.0F, -1.0F, 1.0F);
        this.frustumPoints[1] = new Vector4f(1.0F, -1.0F, -1.0F, 1.0F);
        this.frustumPoints[2] = new Vector4f(1.0F, 1.0F, -1.0F, 1.0F);
        this.frustumPoints[3] = new Vector4f(-1.0F, 1.0F, -1.0F, 1.0F);
        this.frustumPoints[4] = new Vector4f(-1.0F, -1.0F, 1.0F, 1.0F);
        this.frustumPoints[5] = new Vector4f(1.0F, -1.0F, 1.0F, 1.0F);
        this.frustumPoints[6] = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.frustumPoints[7] = new Vector4f(-1.0F, 1.0F, 1.0F, 1.0F);

        for (int i = 0; i < 8; i++) {
            matrix4f.transform(this.frustumPoints[i]);
            this.frustumPoints[i].div(this.frustumPoints[i].w());
        }
    }

    public void prepareCullFrustum(PoseStack poseStack, Vec3 cameraPos, Matrix4f projectionMatrix) {
        Matrix4f matrix4f = poseStack.last().pose();
        double d = cameraPos.x();
        double e = cameraPos.y();
        double f = cameraPos.z();
        this.cullingFrustum = new Frustum(matrix4f, projectionMatrix);
        this.cullingFrustum.prepare(d, e, f);
    }

    public void renderLevel(
        PoseStack poseStack,
        float partialTick,
        long finishNanoTime,
        boolean renderBlockOutline,
        Camera camera,
        GameRenderer gameRenderer,
        LightTexture lightTexture,
        Matrix4f projectionMatrix
    ) {
        RenderSystem.setShaderGameTime(this.level.getGameTime(), partialTick);
        this.blockEntityRenderDispatcher.prepare(this.level, camera, this.minecraft.hitResult);
        this.entityRenderDispatcher.prepare(this.level, camera, this.minecraft.crosshairPickEntity);
        ProfilerFiller profilerFiller = this.level.getProfiler();
        profilerFiller.popPush("light_update_queue");
        this.level.pollLightUpdates();
        profilerFiller.popPush("light_updates");
        this.level.getChunkSource().getLightEngine().runLightUpdates();
        Vec3 vec3 = camera.getPosition();
        double d = vec3.x();
        double e = vec3.y();
        double f = vec3.z();
        Matrix4f matrix4f = poseStack.last().pose();
        profilerFiller.popPush("culling");
        boolean bl = this.capturedFrustum != null;
        Frustum frustum;
        if (bl) {
            frustum = this.capturedFrustum;
            frustum.prepare(this.frustumPos.x, this.frustumPos.y, this.frustumPos.z);
        } else {
            frustum = this.cullingFrustum;
        }

        this.minecraft.getProfiler().popPush("captureFrustum");
        if (this.captureFrustum) {
            this.captureFrustum(matrix4f, projectionMatrix, vec3.x, vec3.y, vec3.z, bl ? new Frustum(matrix4f, projectionMatrix) : frustum);
            this.captureFrustum = false;
        }

        profilerFiller.popPush("clear");
        FogRenderer.setupColor(
            camera, partialTick, this.minecraft.level, this.minecraft.options.getEffectiveRenderDistance(), gameRenderer.getDarkenWorldAmount(partialTick)
        );
        FogRenderer.levelFogColor();
        RenderSystem.clear(16640, Minecraft.ON_OSX);
        float g = gameRenderer.getRenderDistance();
        boolean bl2 = this.minecraft.level.effects().isFoggyAt(Mth.floor(d), Mth.floor(e)) || this.minecraft.gui.getBossOverlay().shouldCreateWorldFog();
        profilerFiller.popPush("sky");
        RenderSystem.setShader(GameRenderer::getPositionShader);
        this.renderSky(
            poseStack, projectionMatrix, partialTick, camera, bl2, () -> FogRenderer.setupFog(camera, FogRenderer.FogMode.FOG_SKY, g, bl2, partialTick)
        );
        profilerFiller.popPush("fog");
        FogRenderer.setupFog(camera, FogRenderer.FogMode.FOG_TERRAIN, Math.max(g, 32.0F), bl2, partialTick);
        profilerFiller.popPush("terrain_setup");
        this.setupRender(camera, frustum, bl, this.minecraft.player.isSpectator());
        profilerFiller.popPush("compilechunks");
        this.compileChunks(camera);
        profilerFiller.popPush("terrain");
        this.renderChunkLayer(RenderType.solid(), poseStack, d, e, f, projectionMatrix);
        this.renderChunkLayer(RenderType.cutoutMipped(), poseStack, d, e, f, projectionMatrix);
        this.renderChunkLayer(RenderType.cutout(), poseStack, d, e, f, projectionMatrix);
        if (this.level.effects().constantAmbientLight()) {
            Lighting.setupNetherLevel(poseStack.last().pose());
        } else {
            Lighting.setupLevel(poseStack.last().pose());
        }

        profilerFiller.popPush("entities");
        this.renderedEntities = 0;
        this.culledEntities = 0;
        if (this.itemEntityTarget != null) {
            this.itemEntityTarget.clear(Minecraft.ON_OSX);
            this.itemEntityTarget.copyDepthFrom(this.minecraft.getMainRenderTarget());
            this.minecraft.getMainRenderTarget().bindWrite(false);
        }

        if (this.weatherTarget != null) {
            this.weatherTarget.clear(Minecraft.ON_OSX);
        }

        if (this.shouldShowEntityOutlines()) {
            this.entityTarget.clear(Minecraft.ON_OSX);
            this.minecraft.getMainRenderTarget().bindWrite(false);
        }

        boolean bl3 = false;
        MultiBufferSource.BufferSource bufferSource = this.renderBuffers.bufferSource();

        for (Entity entity : this.level.entitiesForRendering()) {
            if (this.entityRenderDispatcher.shouldRender(entity, frustum, d, e, f) || entity.hasIndirectPassenger(this.minecraft.player)) {
                BlockPos blockPos = entity.blockPosition();
                if ((this.level.isOutsideBuildHeight(blockPos.getY()) || this.isChunkCompiled(blockPos))
                    && (
                        entity != camera.getEntity()
                            || camera.isDetached()
                            || camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).isSleeping()
                    )
                    && (!(entity instanceof LocalPlayer) || camera.getEntity() == entity)) {
                    this.renderedEntities++;
                    if (entity.tickCount == 0) {
                        entity.xOld = entity.getX();
                        entity.yOld = entity.getY();
                        entity.zOld = entity.getZ();
                    }

                    MultiBufferSource multiBufferSource;
                    if (this.shouldShowEntityOutlines() && this.minecraft.shouldEntityAppearGlowing(entity)) {
                        bl3 = true;
                        OutlineBufferSource outlineBufferSource = this.renderBuffers.outlineBufferSource();
                        multiBufferSource = outlineBufferSource;
                        int i = entity.getTeamColor();
                        outlineBufferSource.setColor(FastColor.ARGB32.red(i), FastColor.ARGB32.green(i), FastColor.ARGB32.blue(i), 255);
                    } else {
                        multiBufferSource = bufferSource;
                    }

                    this.renderEntity(entity, d, e, f, partialTick, poseStack, multiBufferSource);
                }
            }
        }

        bufferSource.endLastBatch();
        this.checkPoseStack(poseStack);
        bufferSource.endBatch(RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS));
        bufferSource.endBatch(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
        bufferSource.endBatch(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
        bufferSource.endBatch(RenderType.entitySmoothCutout(TextureAtlas.LOCATION_BLOCKS));
        profilerFiller.popPush("blockentities");

        for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunksInFrustum) {
            List<BlockEntity> list = renderChunkInfo.chunk.getCompiledChunk().getRenderableBlockEntities();
            if (!list.isEmpty()) {
                for (BlockEntity blockEntity : list) {
                    BlockPos blockPos2 = blockEntity.getBlockPos();
                    MultiBufferSource multiBufferSource3 = bufferSource;
                    poseStack.pushPose();
                    poseStack.translate(blockPos2.getX() - d, blockPos2.getY() - e, blockPos2.getZ() - f);
                    SortedSet<BlockDestructionProgress> sortedSet = this.destructionProgress.get(blockPos2.asLong());
                    if (sortedSet != null && !sortedSet.isEmpty()) {
                        int j = sortedSet.last().getProgress();
                        if (j >= 0) {
                            PoseStack.Pose pose = poseStack.last();
                            VertexConsumer vertexConsumer = new SheetedDecalTextureGenerator(
                                this.renderBuffers.crumblingBufferSource().getBuffer(ModelBakery.DESTROY_TYPES.get(j)), pose.pose(), pose.normal(), 1.0F
                            );
                            multiBufferSource3 = renderType -> {
                                VertexConsumer vertexConsumer2x = bufferSource.getBuffer(renderType);
                                return renderType.affectsCrumbling() ? VertexMultiConsumer.create(vertexConsumer, vertexConsumer2x) : vertexConsumer2x;
                            };
                        }
                    }

                    this.blockEntityRenderDispatcher.render(blockEntity, partialTick, poseStack, multiBufferSource3);
                    poseStack.popPose();
                }
            }
        }

        synchronized (this.globalBlockEntities) {
            for (BlockEntity blockEntity2 : this.globalBlockEntities) {
                BlockPos blockPos3 = blockEntity2.getBlockPos();
                poseStack.pushPose();
                poseStack.translate(blockPos3.getX() - d, blockPos3.getY() - e, blockPos3.getZ() - f);
                this.blockEntityRenderDispatcher.render(blockEntity2, partialTick, poseStack, bufferSource);
                poseStack.popPose();
            }
        }

        this.checkPoseStack(poseStack);
        bufferSource.endBatch(RenderType.solid());
        bufferSource.endBatch(RenderType.endPortal());
        bufferSource.endBatch(RenderType.endGateway());
        bufferSource.endBatch(Sheets.solidBlockSheet());
        bufferSource.endBatch(Sheets.cutoutBlockSheet());
        bufferSource.endBatch(Sheets.bedSheet());
        bufferSource.endBatch(Sheets.shulkerBoxSheet());
        bufferSource.endBatch(Sheets.signSheet());
        bufferSource.endBatch(Sheets.hangingSignSheet());
        bufferSource.endBatch(Sheets.chestSheet());
        this.renderBuffers.outlineBufferSource().endOutlineBatch();
        if (bl3) {
            this.entityEffect.process(partialTick);
            this.minecraft.getMainRenderTarget().bindWrite(false);
        }

        profilerFiller.popPush("destroyProgress");

        for (Entry<SortedSet<BlockDestructionProgress>> entry : this.destructionProgress.long2ObjectEntrySet()) {
            BlockPos blockPos4 = BlockPos.of(entry.getLongKey());
            double h = blockPos4.getX() - d;
            double k = blockPos4.getY() - e;
            double l = blockPos4.getZ() - f;
            if (!(h * h + k * k + l * l > 1024.0)) {
                SortedSet<BlockDestructionProgress> sortedSet2 = entry.getValue();
                if (sortedSet2 != null && !sortedSet2.isEmpty()) {
                    int m = sortedSet2.last().getProgress();
                    poseStack.pushPose();
                    poseStack.translate(blockPos4.getX() - d, blockPos4.getY() - e, blockPos4.getZ() - f);
                    PoseStack.Pose pose2 = poseStack.last();
                    VertexConsumer vertexConsumer2 = new SheetedDecalTextureGenerator(
                        this.renderBuffers.crumblingBufferSource().getBuffer(ModelBakery.DESTROY_TYPES.get(m)), pose2.pose(), pose2.normal(), 1.0F
                    );
                    this.minecraft
                        .getBlockRenderer()
                        .renderBreakingTexture(this.level.getBlockState(blockPos4), blockPos4, this.level, poseStack, vertexConsumer2);
                    poseStack.popPose();
                }
            }
        }

        this.checkPoseStack(poseStack);
        HitResult hitResult = this.minecraft.hitResult;
        if (renderBlockOutline && hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
            profilerFiller.popPush("outline");
            BlockPos blockPos5 = ((BlockHitResult)hitResult).getBlockPos();
            BlockState blockState = this.level.getBlockState(blockPos5);
            if (!blockState.isAir() && this.level.getWorldBorder().isWithinBounds(blockPos5)) {
                VertexConsumer vertexConsumer3 = bufferSource.getBuffer(RenderType.lines());
                this.renderHitOutline(poseStack, vertexConsumer3, camera.getEntity(), d, e, f, blockPos5, blockState);
            }
        }

        this.minecraft.debugRenderer.render(poseStack, bufferSource, d, e, f);
        bufferSource.endLastBatch();
        PoseStack poseStack2 = RenderSystem.getModelViewStack();
        RenderSystem.applyModelViewMatrix();
        bufferSource.endBatch(Sheets.translucentCullBlockSheet());
        bufferSource.endBatch(Sheets.bannerSheet());
        bufferSource.endBatch(Sheets.shieldSheet());
        bufferSource.endBatch(RenderType.armorGlint());
        bufferSource.endBatch(RenderType.armorEntityGlint());
        bufferSource.endBatch(RenderType.glint());
        bufferSource.endBatch(RenderType.glintDirect());
        bufferSource.endBatch(RenderType.glintTranslucent());
        bufferSource.endBatch(RenderType.entityGlint());
        bufferSource.endBatch(RenderType.entityGlintDirect());
        bufferSource.endBatch(RenderType.waterMask());
        this.renderBuffers.crumblingBufferSource().endBatch();
        if (this.transparencyChain != null) {
            bufferSource.endBatch(RenderType.lines());
            bufferSource.endBatch();
            this.translucentTarget.clear(Minecraft.ON_OSX);
            this.translucentTarget.copyDepthFrom(this.minecraft.getMainRenderTarget());
            profilerFiller.popPush("translucent");
            this.renderChunkLayer(RenderType.translucent(), poseStack, d, e, f, projectionMatrix);
            profilerFiller.popPush("string");
            this.renderChunkLayer(RenderType.tripwire(), poseStack, d, e, f, projectionMatrix);
            this.particlesTarget.clear(Minecraft.ON_OSX);
            this.particlesTarget.copyDepthFrom(this.minecraft.getMainRenderTarget());
            RenderStateShard.PARTICLES_TARGET.setupRenderState();
            profilerFiller.popPush("particles");
            this.minecraft.particleEngine.render(poseStack, bufferSource, lightTexture, camera, partialTick);
            RenderStateShard.PARTICLES_TARGET.clearRenderState();
        } else {
            profilerFiller.popPush("translucent");
            if (this.translucentTarget != null) {
                this.translucentTarget.clear(Minecraft.ON_OSX);
            }

            this.renderChunkLayer(RenderType.translucent(), poseStack, d, e, f, projectionMatrix);
            bufferSource.endBatch(RenderType.lines());
            bufferSource.endBatch();
            profilerFiller.popPush("string");
            this.renderChunkLayer(RenderType.tripwire(), poseStack, d, e, f, projectionMatrix);
            profilerFiller.popPush("particles");
            this.minecraft.particleEngine.render(poseStack, bufferSource, lightTexture, camera, partialTick);
        }

        poseStack2.pushPose();
        poseStack2.mulPoseMatrix(poseStack.last().pose());
        RenderSystem.applyModelViewMatrix();
        if (this.minecraft.options.getCloudsType() != CloudStatus.OFF) {
            if (this.transparencyChain != null) {
                this.cloudsTarget.clear(Minecraft.ON_OSX);
                RenderStateShard.CLOUDS_TARGET.setupRenderState();
                profilerFiller.popPush("clouds");
                this.renderClouds(poseStack, projectionMatrix, partialTick, d, e, f);
                RenderStateShard.CLOUDS_TARGET.clearRenderState();
            } else {
                profilerFiller.popPush("clouds");
                RenderSystem.setShader(GameRenderer::getPositionTexColorNormalShader);
                this.renderClouds(poseStack, projectionMatrix, partialTick, d, e, f);
            }
        }

        if (this.transparencyChain != null) {
            RenderStateShard.WEATHER_TARGET.setupRenderState();
            profilerFiller.popPush("weather");
            this.renderSnowAndRain(lightTexture, partialTick, d, e, f);
            this.renderWorldBorder(camera);
            RenderStateShard.WEATHER_TARGET.clearRenderState();
            this.transparencyChain.process(partialTick);
            this.minecraft.getMainRenderTarget().bindWrite(false);
        } else {
            RenderSystem.depthMask(false);
            profilerFiller.popPush("weather");
            this.renderSnowAndRain(lightTexture, partialTick, d, e, f);
            this.renderWorldBorder(camera);
            RenderSystem.depthMask(true);
        }

        poseStack2.popPose();
        RenderSystem.applyModelViewMatrix();
        this.renderDebug(poseStack, bufferSource, camera);
        bufferSource.endLastBatch();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        FogRenderer.setupNoFog();
    }

    /**
     * Asserts that the specified {@code poseStack} is {@linkplain com.mojang.blaze3d.vertex.PoseStack#clear() clear}.
     * @throws java.lang.IllegalStateException if the specified {@code poseStack} is not clear
     */
    private void checkPoseStack(PoseStack poseStack) {
        if (!poseStack.clear()) {
            throw new IllegalStateException("Pose stack not empty");
        }
    }

    private void renderEntity(Entity entity, double camX, double camY, double camZ, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource) {
        double d = Mth.lerp(partialTick, entity.xOld, entity.getX());
        double e = Mth.lerp(partialTick, entity.yOld, entity.getY());
        double f = Mth.lerp(partialTick, entity.zOld, entity.getZ());
        float g = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
        this.entityRenderDispatcher
            .render(
                entity,
                d - camX,
                e - camY,
                f - camZ,
                g,
                partialTick,
                poseStack,
                bufferSource,
                this.entityRenderDispatcher.getPackedLightCoords(entity, partialTick)
            );
    }

    private void renderChunkLayer(RenderType renderType, PoseStack poseStack, double camX, double camY, double camZ, Matrix4f projectionMatrix) {
        RenderSystem.assertOnRenderThread();
        renderType.setupRenderState();
        if (renderType == RenderType.translucent()) {
            this.minecraft.getProfiler().push("translucent_sort");
            double d = camX - this.xTransparentOld;
            double e = camY - this.yTransparentOld;
            double f = camZ - this.zTransparentOld;
            if (d * d + e * e + f * f > 1.0) {
                int i = SectionPos.posToSectionCoord(camX);
                int j = SectionPos.posToSectionCoord(camY);
                int k = SectionPos.posToSectionCoord(camZ);
                boolean bl = i != SectionPos.posToSectionCoord(this.xTransparentOld)
                    || k != SectionPos.posToSectionCoord(this.zTransparentOld)
                    || j != SectionPos.posToSectionCoord(this.yTransparentOld);
                this.xTransparentOld = camX;
                this.yTransparentOld = camY;
                this.zTransparentOld = camZ;
                int l = 0;

                for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunksInFrustum) {
                    if (l < 15
                        && (bl || renderChunkInfo.isAxisAlignedWith(i, j, k))
                        && renderChunkInfo.chunk.resortTransparency(renderType, this.chunkRenderDispatcher)) {
                        l++;
                    }
                }
            }

            this.minecraft.getProfiler().pop();
        }

        this.minecraft.getProfiler().push("filterempty");
        this.minecraft.getProfiler().popPush(() -> "render_" + renderType);
        boolean bl2 = renderType != RenderType.translucent();
        ObjectListIterator<LevelRenderer.RenderChunkInfo> objectListIterator = this.renderChunksInFrustum
            .listIterator(bl2 ? 0 : this.renderChunksInFrustum.size());
        ShaderInstance shaderInstance = RenderSystem.getShader();

        for (int m = 0; m < 12; m++) {
            int n = RenderSystem.getShaderTexture(m);
            shaderInstance.setSampler("Sampler" + m, n);
        }

        if (shaderInstance.MODEL_VIEW_MATRIX != null) {
            shaderInstance.MODEL_VIEW_MATRIX.set(poseStack.last().pose());
        }

        if (shaderInstance.PROJECTION_MATRIX != null) {
            shaderInstance.PROJECTION_MATRIX.set(projectionMatrix);
        }

        if (shaderInstance.COLOR_MODULATOR != null) {
            shaderInstance.COLOR_MODULATOR.set(RenderSystem.getShaderColor());
        }

        if (shaderInstance.GLINT_ALPHA != null) {
            shaderInstance.GLINT_ALPHA.set(RenderSystem.getShaderGlintAlpha());
        }

        if (shaderInstance.FOG_START != null) {
            shaderInstance.FOG_START.set(RenderSystem.getShaderFogStart());
        }

        if (shaderInstance.FOG_END != null) {
            shaderInstance.FOG_END.set(RenderSystem.getShaderFogEnd());
        }

        if (shaderInstance.FOG_COLOR != null) {
            shaderInstance.FOG_COLOR.set(RenderSystem.getShaderFogColor());
        }

        if (shaderInstance.FOG_SHAPE != null) {
            shaderInstance.FOG_SHAPE.set(RenderSystem.getShaderFogShape().getIndex());
        }

        if (shaderInstance.TEXTURE_MATRIX != null) {
            shaderInstance.TEXTURE_MATRIX.set(RenderSystem.getTextureMatrix());
        }

        if (shaderInstance.GAME_TIME != null) {
            shaderInstance.GAME_TIME.set(RenderSystem.getShaderGameTime());
        }

        RenderSystem.setupShaderLights(shaderInstance);
        shaderInstance.apply();
        Uniform uniform = shaderInstance.CHUNK_OFFSET;

        while (bl2 ? objectListIterator.hasNext() : objectListIterator.hasPrevious()) {
            LevelRenderer.RenderChunkInfo renderChunkInfo2 = bl2 ? objectListIterator.next() : objectListIterator.previous();
            ChunkRenderDispatcher.RenderChunk renderChunk = renderChunkInfo2.chunk;
            if (!renderChunk.getCompiledChunk().isEmpty(renderType)) {
                VertexBuffer vertexBuffer = renderChunk.getBuffer(renderType);
                BlockPos blockPos = renderChunk.getOrigin();
                if (uniform != null) {
                    uniform.set((float)(blockPos.getX() - camX), (float)(blockPos.getY() - camY), (float)(blockPos.getZ() - camZ));
                    uniform.upload();
                }

                vertexBuffer.bind();
                vertexBuffer.draw();
            }
        }

        if (uniform != null) {
            uniform.set(0.0F, 0.0F, 0.0F);
        }

        shaderInstance.clear();
        VertexBuffer.unbind();
        this.minecraft.getProfiler().pop();
        renderType.clearRenderState();
    }

    private void renderDebug(PoseStack poseStack, MultiBufferSource buffer, Camera camera) {
        if (this.minecraft.chunkPath || this.minecraft.chunkVisibility) {
            double d = camera.getPosition().x();
            double e = camera.getPosition().y();
            double f = camera.getPosition().z();

            for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunksInFrustum) {
                ChunkRenderDispatcher.RenderChunk renderChunk = renderChunkInfo.chunk;
                BlockPos blockPos = renderChunk.getOrigin();
                poseStack.pushPose();
                poseStack.translate(blockPos.getX() - d, blockPos.getY() - e, blockPos.getZ() - f);
                Matrix4f matrix4f = poseStack.last().pose();
                if (this.minecraft.chunkPath) {
                    VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.lines());
                    int i = renderChunkInfo.step == 0 ? 0 : Mth.hsvToRgb(renderChunkInfo.step / 50.0F, 0.9F, 0.9F);
                    int j = i >> 16 & 0xFF;
                    int k = i >> 8 & 0xFF;
                    int l = i & 0xFF;

                    for (int m = 0; m < DIRECTIONS.length; m++) {
                        if (renderChunkInfo.hasSourceDirection(m)) {
                            Direction direction = DIRECTIONS[m];
                            vertexConsumer.vertex(matrix4f, 8.0F, 8.0F, 8.0F)
                                .color(j, k, l, 255)
                                .normal(direction.getStepX(), direction.getStepY(), direction.getStepZ())
                                .endVertex();
                            vertexConsumer.vertex(matrix4f, 8 - 16 * direction.getStepX(), 8 - 16 * direction.getStepY(), 8 - 16 * direction.getStepZ())
                                .color(j, k, l, 255)
                                .normal(direction.getStepX(), direction.getStepY(), direction.getStepZ())
                                .endVertex();
                        }
                    }
                }

                if (this.minecraft.chunkVisibility && !renderChunk.getCompiledChunk().hasNoRenderableLayers()) {
                    VertexConsumer vertexConsumer2 = buffer.getBuffer(RenderType.lines());
                    int n = 0;

                    for (Direction direction2 : DIRECTIONS) {
                        for (Direction direction3 : DIRECTIONS) {
                            boolean bl = renderChunk.getCompiledChunk().facesCanSeeEachother(direction2, direction3);
                            if (!bl) {
                                n++;
                                vertexConsumer2.vertex(matrix4f, 8 + 8 * direction2.getStepX(), 8 + 8 * direction2.getStepY(), 8 + 8 * direction2.getStepZ())
                                    .color(255, 0, 0, 255)
                                    .normal(direction2.getStepX(), direction2.getStepY(), direction2.getStepZ())
                                    .endVertex();
                                vertexConsumer2.vertex(matrix4f, 8 + 8 * direction3.getStepX(), 8 + 8 * direction3.getStepY(), 8 + 8 * direction3.getStepZ())
                                    .color(255, 0, 0, 255)
                                    .normal(direction3.getStepX(), direction3.getStepY(), direction3.getStepZ())
                                    .endVertex();
                            }
                        }
                    }

                    if (n > 0) {
                        VertexConsumer vertexConsumer3 = buffer.getBuffer(RenderType.debugQuads());
                        float g = 0.5F;
                        float h = 0.2F;
                        vertexConsumer3.vertex(matrix4f, 0.5F, 15.5F, 0.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 15.5F, 15.5F, 0.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 15.5F, 15.5F, 15.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 0.5F, 15.5F, 15.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 0.5F, 0.5F, 15.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 15.5F, 0.5F, 15.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 15.5F, 0.5F, 0.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 0.5F, 0.5F, 0.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 0.5F, 15.5F, 0.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 0.5F, 15.5F, 15.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 0.5F, 0.5F, 15.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 0.5F, 0.5F, 0.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 15.5F, 0.5F, 0.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 15.5F, 0.5F, 15.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 15.5F, 15.5F, 15.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 15.5F, 15.5F, 0.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 0.5F, 0.5F, 0.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 15.5F, 0.5F, 0.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 15.5F, 15.5F, 0.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 0.5F, 15.5F, 0.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 0.5F, 15.5F, 15.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 15.5F, 15.5F, 15.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 15.5F, 0.5F, 15.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        vertexConsumer3.vertex(matrix4f, 0.5F, 0.5F, 15.5F).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                    }
                }

                poseStack.popPose();
            }
        }

        if (this.capturedFrustum != null) {
            poseStack.pushPose();
            poseStack.translate(
                (float)(this.frustumPos.x - camera.getPosition().x),
                (float)(this.frustumPos.y - camera.getPosition().y),
                (float)(this.frustumPos.z - camera.getPosition().z)
            );
            Matrix4f matrix4f2 = poseStack.last().pose();
            VertexConsumer vertexConsumer4 = buffer.getBuffer(RenderType.debugQuads());
            this.addFrustumQuad(vertexConsumer4, matrix4f2, 0, 1, 2, 3, 0, 1, 1);
            this.addFrustumQuad(vertexConsumer4, matrix4f2, 4, 5, 6, 7, 1, 0, 0);
            this.addFrustumQuad(vertexConsumer4, matrix4f2, 0, 1, 5, 4, 1, 1, 0);
            this.addFrustumQuad(vertexConsumer4, matrix4f2, 2, 3, 7, 6, 0, 0, 1);
            this.addFrustumQuad(vertexConsumer4, matrix4f2, 0, 4, 7, 3, 0, 1, 0);
            this.addFrustumQuad(vertexConsumer4, matrix4f2, 1, 5, 6, 2, 1, 0, 1);
            VertexConsumer vertexConsumer5 = buffer.getBuffer(RenderType.lines());
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 0);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 1);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 1);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 2);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 2);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 3);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 3);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 0);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 4);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 5);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 5);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 6);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 6);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 7);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 7);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 4);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 0);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 4);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 1);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 5);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 2);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 6);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 3);
            this.addFrustumVertex(vertexConsumer5, matrix4f2, 7);
            poseStack.popPose();
        }
    }

    private void addFrustumVertex(VertexConsumer consumer, Matrix4f matrix, int vertexIndex) {
        consumer.vertex(matrix, this.frustumPoints[vertexIndex].x(), this.frustumPoints[vertexIndex].y(), this.frustumPoints[vertexIndex].z())
            .color(0, 0, 0, 255)
            .normal(0.0F, 0.0F, -1.0F)
            .endVertex();
    }

    private void addFrustumQuad(VertexConsumer consumer, Matrix4f matrix, int index1, int index2, int index3, int index4, int red, int green, int blue) {
        float f = 0.25F;
        consumer.vertex(matrix, this.frustumPoints[index1].x(), this.frustumPoints[index1].y(), this.frustumPoints[index1].z())
            .color(red, green, blue, 0.25F)
            .endVertex();
        consumer.vertex(matrix, this.frustumPoints[index2].x(), this.frustumPoints[index2].y(), this.frustumPoints[index2].z())
            .color(red, green, blue, 0.25F)
            .endVertex();
        consumer.vertex(matrix, this.frustumPoints[index3].x(), this.frustumPoints[index3].y(), this.frustumPoints[index3].z())
            .color(red, green, blue, 0.25F)
            .endVertex();
        consumer.vertex(matrix, this.frustumPoints[index4].x(), this.frustumPoints[index4].y(), this.frustumPoints[index4].z())
            .color(red, green, blue, 0.25F)
            .endVertex();
    }

    public void captureFrustum() {
        this.captureFrustum = true;
    }

    public void killFrustum() {
        this.capturedFrustum = null;
    }

    public void tick() {
        this.ticks++;
        if (this.ticks % 20 == 0) {
            Iterator<BlockDestructionProgress> iterator = this.destroyingBlocks.values().iterator();

            while (iterator.hasNext()) {
                BlockDestructionProgress blockDestructionProgress = iterator.next();
                int i = blockDestructionProgress.getUpdatedRenderTick();
                if (this.ticks - i > 400) {
                    iterator.remove();
                    this.removeProgress(blockDestructionProgress);
                }
            }
        }
    }

    private void removeProgress(BlockDestructionProgress progress) {
        long l = progress.getPos().asLong();
        Set<BlockDestructionProgress> set = this.destructionProgress.get(l);
        set.remove(progress);
        if (set.isEmpty()) {
            this.destructionProgress.remove(l);
        }
    }

    private void renderEndSky(PoseStack poseStack) {
        RenderSystem.enableBlend();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, END_SKY_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();

        for (int i = 0; i < 6; i++) {
            poseStack.pushPose();
            if (i == 1) {
                poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
            }

            if (i == 2) {
                poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            }

            if (i == 3) {
                poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
            }

            if (i == 4) {
                poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
            }

            if (i == 5) {
                poseStack.mulPose(Axis.ZP.rotationDegrees(-90.0F));
            }

            Matrix4f matrix4f = poseStack.last().pose();
            bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            bufferBuilder.vertex(matrix4f, -100.0F, -100.0F, -100.0F).uv(0.0F, 0.0F).color(40, 40, 40, 255).endVertex();
            bufferBuilder.vertex(matrix4f, -100.0F, -100.0F, 100.0F).uv(0.0F, 16.0F).color(40, 40, 40, 255).endVertex();
            bufferBuilder.vertex(matrix4f, 100.0F, -100.0F, 100.0F).uv(16.0F, 16.0F).color(40, 40, 40, 255).endVertex();
            bufferBuilder.vertex(matrix4f, 100.0F, -100.0F, -100.0F).uv(16.0F, 0.0F).color(40, 40, 40, 255).endVertex();
            tesselator.end();
            poseStack.popPose();
        }

        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    public void renderSky(PoseStack poseStack, Matrix4f projectionMatrix, float partialTick, Camera camera, boolean isFoggy, Runnable skyFogSetup) {
        skyFogSetup.run();
        if (!isFoggy) {
            FogType fogType = camera.getFluidInCamera();
            if (fogType != FogType.POWDER_SNOW && fogType != FogType.LAVA && !this.doesMobEffectBlockSky(camera)) {
                if (this.minecraft.level.effects().skyType() == DimensionSpecialEffects.SkyType.END) {
                    this.renderEndSky(poseStack);
                } else if (this.minecraft.level.effects().skyType() == DimensionSpecialEffects.SkyType.NORMAL) {
                    Vec3 vec3 = this.level.getSkyColor(this.minecraft.gameRenderer.getMainCamera().getPosition(), partialTick);
                    float f = (float)vec3.x;
                    float g = (float)vec3.y;
                    float h = (float)vec3.z;
                    FogRenderer.levelFogColor();
                    BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
                    RenderSystem.depthMask(false);
                    RenderSystem.setShaderColor(f, g, h, 1.0F);
                    ShaderInstance shaderInstance = RenderSystem.getShader();
                    this.skyBuffer.bind();
                    this.skyBuffer.drawWithShader(poseStack.last().pose(), projectionMatrix, shaderInstance);
                    VertexBuffer.unbind();
                    RenderSystem.enableBlend();
                    float[] fs = this.level.effects().getSunriseColor(this.level.getTimeOfDay(partialTick), partialTick);
                    if (fs != null) {
                        RenderSystem.setShader(GameRenderer::getPositionColorShader);
                        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                        poseStack.pushPose();
                        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                        float i = Mth.sin(this.level.getSunAngle(partialTick)) < 0.0F ? 180.0F : 0.0F;
                        poseStack.mulPose(Axis.ZP.rotationDegrees(i));
                        poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
                        float j = fs[0];
                        float k = fs[1];
                        float l = fs[2];
                        Matrix4f matrix4f = poseStack.last().pose();
                        bufferBuilder.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder.vertex(matrix4f, 0.0F, 100.0F, 0.0F).color(j, k, l, fs[3]).endVertex();
                        int m = 16;

                        for (int n = 0; n <= 16; n++) {
                            float o = n * (float) (Math.PI * 2) / 16.0F;
                            float p = Mth.sin(o);
                            float q = Mth.cos(o);
                            bufferBuilder.vertex(matrix4f, p * 120.0F, q * 120.0F, -q * 40.0F * fs[3]).color(fs[0], fs[1], fs[2], 0.0F).endVertex();
                        }

                        BufferUploader.drawWithShader(bufferBuilder.end());
                        poseStack.popPose();
                    }

                    RenderSystem.blendFuncSeparate(
                        GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
                    );
                    poseStack.pushPose();
                    float r = 1.0F - this.level.getRainLevel(partialTick);
                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, r);
                    poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
                    poseStack.mulPose(Axis.XP.rotationDegrees(this.level.getTimeOfDay(partialTick) * 360.0F));
                    Matrix4f matrix4f2 = poseStack.last().pose();
                    float s = 30.0F;
                    RenderSystem.setShader(GameRenderer::getPositionTexShader);
                    RenderSystem.setShaderTexture(0, SUN_LOCATION);
                    bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                    bufferBuilder.vertex(matrix4f2, -s, 100.0F, -s).uv(0.0F, 0.0F).endVertex();
                    bufferBuilder.vertex(matrix4f2, s, 100.0F, -s).uv(1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex(matrix4f2, s, 100.0F, s).uv(1.0F, 1.0F).endVertex();
                    bufferBuilder.vertex(matrix4f2, -s, 100.0F, s).uv(0.0F, 1.0F).endVertex();
                    BufferUploader.drawWithShader(bufferBuilder.end());
                    s = 20.0F;
                    RenderSystem.setShaderTexture(0, MOON_LOCATION);
                    int t = this.level.getMoonPhase();
                    int u = t % 4;
                    int v = t / 4 % 2;
                    float w = (u + 0) / 4.0F;
                    float x = (v + 0) / 2.0F;
                    float y = (u + 1) / 4.0F;
                    float z = (v + 1) / 2.0F;
                    bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                    bufferBuilder.vertex(matrix4f2, -s, -100.0F, s).uv(y, z).endVertex();
                    bufferBuilder.vertex(matrix4f2, s, -100.0F, s).uv(w, z).endVertex();
                    bufferBuilder.vertex(matrix4f2, s, -100.0F, -s).uv(w, x).endVertex();
                    bufferBuilder.vertex(matrix4f2, -s, -100.0F, -s).uv(y, x).endVertex();
                    BufferUploader.drawWithShader(bufferBuilder.end());
                    float ab = this.level.getStarBrightness(partialTick) * r;
                    if (ab > 0.0F) {
                        RenderSystem.setShaderColor(ab, ab, ab, ab);
                        FogRenderer.setupNoFog();
                        this.starBuffer.bind();
                        this.starBuffer.drawWithShader(poseStack.last().pose(), projectionMatrix, GameRenderer.getPositionShader());
                        VertexBuffer.unbind();
                        skyFogSetup.run();
                    }

                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                    RenderSystem.disableBlend();
                    RenderSystem.defaultBlendFunc();
                    poseStack.popPose();
                    RenderSystem.setShaderColor(0.0F, 0.0F, 0.0F, 1.0F);
                    double d = this.minecraft.player.getEyePosition(partialTick).y - this.level.getLevelData().getHorizonHeight(this.level);
                    if (d < 0.0) {
                        poseStack.pushPose();
                        poseStack.translate(0.0F, 12.0F, 0.0F);
                        this.darkBuffer.bind();
                        this.darkBuffer.drawWithShader(poseStack.last().pose(), projectionMatrix, shaderInstance);
                        VertexBuffer.unbind();
                        poseStack.popPose();
                    }

                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                    RenderSystem.depthMask(true);
                }
            }
        }
    }

    private boolean doesMobEffectBlockSky(Camera camera) {
        return !(camera.getEntity() instanceof LivingEntity livingEntity)
            ? false
            : livingEntity.hasEffect(MobEffects.BLINDNESS) || livingEntity.hasEffect(MobEffects.DARKNESS);
    }

    public void renderClouds(PoseStack poseStack, Matrix4f projectionMatrix, float partialTick, double camX, double camY, double camZ) {
        float f = this.level.effects().getCloudHeight();
        if (!Float.isNaN(f)) {
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA
            );
            RenderSystem.depthMask(true);
            float g = 12.0F;
            float h = 4.0F;
            double d = 2.0E-4;
            double e = (this.ticks + partialTick) * 0.03F;
            double i = (camX + e) / 12.0;
            double j = f - (float)camY + 0.33F;
            double k = camZ / 12.0 + 0.33F;
            i -= Mth.floor(i / 2048.0) * 2048;
            k -= Mth.floor(k / 2048.0) * 2048;
            float l = (float)(i - Mth.floor(i));
            float m = (float)(j / 4.0 - Mth.floor(j / 4.0)) * 4.0F;
            float n = (float)(k - Mth.floor(k));
            Vec3 vec3 = this.level.getCloudColor(partialTick);
            int o = (int)Math.floor(i);
            int p = (int)Math.floor(j / 4.0);
            int q = (int)Math.floor(k);
            if (o != this.prevCloudX
                || p != this.prevCloudY
                || q != this.prevCloudZ
                || this.minecraft.options.getCloudsType() != this.prevCloudsType
                || this.prevCloudColor.distanceToSqr(vec3) > 2.0E-4) {
                this.prevCloudX = o;
                this.prevCloudY = p;
                this.prevCloudZ = q;
                this.prevCloudColor = vec3;
                this.prevCloudsType = this.minecraft.options.getCloudsType();
                this.generateClouds = true;
            }

            if (this.generateClouds) {
                this.generateClouds = false;
                BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
                if (this.cloudBuffer != null) {
                    this.cloudBuffer.close();
                }

                this.cloudBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
                BufferBuilder.RenderedBuffer renderedBuffer = this.buildClouds(bufferBuilder, i, j, k, vec3);
                this.cloudBuffer.bind();
                this.cloudBuffer.upload(renderedBuffer);
                VertexBuffer.unbind();
            }

            RenderSystem.setShader(GameRenderer::getPositionTexColorNormalShader);
            RenderSystem.setShaderTexture(0, CLOUDS_LOCATION);
            FogRenderer.levelFogColor();
            poseStack.pushPose();
            poseStack.scale(12.0F, 1.0F, 12.0F);
            poseStack.translate(-l, m, -n);
            if (this.cloudBuffer != null) {
                this.cloudBuffer.bind();
                int r = this.prevCloudsType == CloudStatus.FANCY ? 0 : 1;

                for (int s = r; s < 2; s++) {
                    if (s == 0) {
                        RenderSystem.colorMask(false, false, false, false);
                    } else {
                        RenderSystem.colorMask(true, true, true, true);
                    }

                    ShaderInstance shaderInstance = RenderSystem.getShader();
                    this.cloudBuffer.drawWithShader(poseStack.last().pose(), projectionMatrix, shaderInstance);
                }

                VertexBuffer.unbind();
            }

            poseStack.popPose();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
        }
    }

    private BufferBuilder.RenderedBuffer buildClouds(BufferBuilder builder, double x, double y, double z, Vec3 cloudColor) {
        float f = 4.0F;
        float g = 0.00390625F;
        int i = 8;
        int j = 4;
        float h = 9.765625E-4F;
        float k = Mth.floor(x) * 0.00390625F;
        float l = Mth.floor(z) * 0.00390625F;
        float m = (float)cloudColor.x;
        float n = (float)cloudColor.y;
        float o = (float)cloudColor.z;
        float p = m * 0.9F;
        float q = n * 0.9F;
        float r = o * 0.9F;
        float s = m * 0.7F;
        float t = n * 0.7F;
        float u = o * 0.7F;
        float v = m * 0.8F;
        float w = n * 0.8F;
        float ab = o * 0.8F;
        RenderSystem.setShader(GameRenderer::getPositionTexColorNormalShader);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        float bb = (float)Math.floor(y / 4.0) * 4.0F;
        if (this.prevCloudsType == CloudStatus.FANCY) {
            for (int cb = -3; cb <= 4; cb++) {
                for (int db = -3; db <= 4; db++) {
                    float eb = cb * 8;
                    float fb = db * 8;
                    if (bb > -5.0F) {
                        builder.vertex(eb + 0.0F, bb + 0.0F, fb + 8.0F)
                            .uv((eb + 0.0F) * 0.00390625F + k, (fb + 8.0F) * 0.00390625F + l)
                            .color(s, t, u, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .endVertex();
                        builder.vertex(eb + 8.0F, bb + 0.0F, fb + 8.0F)
                            .uv((eb + 8.0F) * 0.00390625F + k, (fb + 8.0F) * 0.00390625F + l)
                            .color(s, t, u, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .endVertex();
                        builder.vertex(eb + 8.0F, bb + 0.0F, fb + 0.0F)
                            .uv((eb + 8.0F) * 0.00390625F + k, (fb + 0.0F) * 0.00390625F + l)
                            .color(s, t, u, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .endVertex();
                        builder.vertex(eb + 0.0F, bb + 0.0F, fb + 0.0F)
                            .uv((eb + 0.0F) * 0.00390625F + k, (fb + 0.0F) * 0.00390625F + l)
                            .color(s, t, u, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .endVertex();
                    }

                    if (bb <= 5.0F) {
                        builder.vertex(eb + 0.0F, bb + 4.0F - 9.765625E-4F, fb + 8.0F)
                            .uv((eb + 0.0F) * 0.00390625F + k, (fb + 8.0F) * 0.00390625F + l)
                            .color(m, n, o, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .endVertex();
                        builder.vertex(eb + 8.0F, bb + 4.0F - 9.765625E-4F, fb + 8.0F)
                            .uv((eb + 8.0F) * 0.00390625F + k, (fb + 8.0F) * 0.00390625F + l)
                            .color(m, n, o, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .endVertex();
                        builder.vertex(eb + 8.0F, bb + 4.0F - 9.765625E-4F, fb + 0.0F)
                            .uv((eb + 8.0F) * 0.00390625F + k, (fb + 0.0F) * 0.00390625F + l)
                            .color(m, n, o, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .endVertex();
                        builder.vertex(eb + 0.0F, bb + 4.0F - 9.765625E-4F, fb + 0.0F)
                            .uv((eb + 0.0F) * 0.00390625F + k, (fb + 0.0F) * 0.00390625F + l)
                            .color(m, n, o, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .endVertex();
                    }

                    if (cb > -1) {
                        for (int gb = 0; gb < 8; gb++) {
                            builder.vertex(eb + gb + 0.0F, bb + 0.0F, fb + 8.0F)
                                .uv((eb + gb + 0.5F) * 0.00390625F + k, (fb + 8.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .endVertex();
                            builder.vertex(eb + gb + 0.0F, bb + 4.0F, fb + 8.0F)
                                .uv((eb + gb + 0.5F) * 0.00390625F + k, (fb + 8.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .endVertex();
                            builder.vertex(eb + gb + 0.0F, bb + 4.0F, fb + 0.0F)
                                .uv((eb + gb + 0.5F) * 0.00390625F + k, (fb + 0.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .endVertex();
                            builder.vertex(eb + gb + 0.0F, bb + 0.0F, fb + 0.0F)
                                .uv((eb + gb + 0.5F) * 0.00390625F + k, (fb + 0.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .endVertex();
                        }
                    }

                    if (cb <= 1) {
                        for (int hb = 0; hb < 8; hb++) {
                            builder.vertex(eb + hb + 1.0F - 9.765625E-4F, bb + 0.0F, fb + 8.0F)
                                .uv((eb + hb + 0.5F) * 0.00390625F + k, (fb + 8.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .endVertex();
                            builder.vertex(eb + hb + 1.0F - 9.765625E-4F, bb + 4.0F, fb + 8.0F)
                                .uv((eb + hb + 0.5F) * 0.00390625F + k, (fb + 8.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .endVertex();
                            builder.vertex(eb + hb + 1.0F - 9.765625E-4F, bb + 4.0F, fb + 0.0F)
                                .uv((eb + hb + 0.5F) * 0.00390625F + k, (fb + 0.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .endVertex();
                            builder.vertex(eb + hb + 1.0F - 9.765625E-4F, bb + 0.0F, fb + 0.0F)
                                .uv((eb + hb + 0.5F) * 0.00390625F + k, (fb + 0.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .endVertex();
                        }
                    }

                    if (db > -1) {
                        for (int ib = 0; ib < 8; ib++) {
                            builder.vertex(eb + 0.0F, bb + 4.0F, fb + ib + 0.0F)
                                .uv((eb + 0.0F) * 0.00390625F + k, (fb + ib + 0.5F) * 0.00390625F + l)
                                .color(v, w, ab, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .endVertex();
                            builder.vertex(eb + 8.0F, bb + 4.0F, fb + ib + 0.0F)
                                .uv((eb + 8.0F) * 0.00390625F + k, (fb + ib + 0.5F) * 0.00390625F + l)
                                .color(v, w, ab, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .endVertex();
                            builder.vertex(eb + 8.0F, bb + 0.0F, fb + ib + 0.0F)
                                .uv((eb + 8.0F) * 0.00390625F + k, (fb + ib + 0.5F) * 0.00390625F + l)
                                .color(v, w, ab, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .endVertex();
                            builder.vertex(eb + 0.0F, bb + 0.0F, fb + ib + 0.0F)
                                .uv((eb + 0.0F) * 0.00390625F + k, (fb + ib + 0.5F) * 0.00390625F + l)
                                .color(v, w, ab, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .endVertex();
                        }
                    }

                    if (db <= 1) {
                        for (int jb = 0; jb < 8; jb++) {
                            builder.vertex(eb + 0.0F, bb + 4.0F, fb + jb + 1.0F - 9.765625E-4F)
                                .uv((eb + 0.0F) * 0.00390625F + k, (fb + jb + 0.5F) * 0.00390625F + l)
                                .color(v, w, ab, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .endVertex();
                            builder.vertex(eb + 8.0F, bb + 4.0F, fb + jb + 1.0F - 9.765625E-4F)
                                .uv((eb + 8.0F) * 0.00390625F + k, (fb + jb + 0.5F) * 0.00390625F + l)
                                .color(v, w, ab, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .endVertex();
                            builder.vertex(eb + 8.0F, bb + 0.0F, fb + jb + 1.0F - 9.765625E-4F)
                                .uv((eb + 8.0F) * 0.00390625F + k, (fb + jb + 0.5F) * 0.00390625F + l)
                                .color(v, w, ab, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .endVertex();
                            builder.vertex(eb + 0.0F, bb + 0.0F, fb + jb + 1.0F - 9.765625E-4F)
                                .uv((eb + 0.0F) * 0.00390625F + k, (fb + jb + 0.5F) * 0.00390625F + l)
                                .color(v, w, ab, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .endVertex();
                        }
                    }
                }
            }
        } else {
            int kb = 1;
            int lb = 32;

            for (int mb = -32; mb < 32; mb += 32) {
                for (int nb = -32; nb < 32; nb += 32) {
                    builder.vertex(mb + 0, bb, nb + 32)
                        .uv((mb + 0) * 0.00390625F + k, (nb + 32) * 0.00390625F + l)
                        .color(m, n, o, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .endVertex();
                    builder.vertex(mb + 32, bb, nb + 32)
                        .uv((mb + 32) * 0.00390625F + k, (nb + 32) * 0.00390625F + l)
                        .color(m, n, o, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .endVertex();
                    builder.vertex(mb + 32, bb, nb + 0)
                        .uv((mb + 32) * 0.00390625F + k, (nb + 0) * 0.00390625F + l)
                        .color(m, n, o, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .endVertex();
                    builder.vertex(mb + 0, bb, nb + 0)
                        .uv((mb + 0) * 0.00390625F + k, (nb + 0) * 0.00390625F + l)
                        .color(m, n, o, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .endVertex();
                }
            }
        }

        return builder.end();
    }

    private void compileChunks(Camera camera) {
        this.minecraft.getProfiler().push("populate_chunks_to_compile");
        LevelLightEngine levelLightEngine = this.level.getLightEngine();
        RenderRegionCache renderRegionCache = new RenderRegionCache();
        BlockPos blockPos = camera.getBlockPosition();
        List<ChunkRenderDispatcher.RenderChunk> list = Lists.newArrayList();

        for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunksInFrustum) {
            ChunkRenderDispatcher.RenderChunk renderChunk = renderChunkInfo.chunk;
            SectionPos sectionPos = SectionPos.of(renderChunk.getOrigin());
            if (renderChunk.isDirty() && levelLightEngine.lightOnInSection(sectionPos)) {
                boolean bl = false;
                if (this.minecraft.options.prioritizeChunkUpdates().get() == PrioritizeChunkUpdates.NEARBY) {
                    BlockPos blockPos2 = renderChunk.getOrigin().offset(8, 8, 8);
                    bl = blockPos2.distSqr(blockPos) < 768.0 || renderChunk.isDirtyFromPlayer();
                } else if (this.minecraft.options.prioritizeChunkUpdates().get() == PrioritizeChunkUpdates.PLAYER_AFFECTED) {
                    bl = renderChunk.isDirtyFromPlayer();
                }

                if (bl) {
                    this.minecraft.getProfiler().push("build_near_sync");
                    this.chunkRenderDispatcher.rebuildChunkSync(renderChunk, renderRegionCache);
                    renderChunk.setNotDirty();
                    this.minecraft.getProfiler().pop();
                } else {
                    list.add(renderChunk);
                }
            }
        }

        this.minecraft.getProfiler().popPush("upload");
        this.chunkRenderDispatcher.uploadAllPendingUploads();
        this.minecraft.getProfiler().popPush("schedule_async_compile");

        for (ChunkRenderDispatcher.RenderChunk renderChunk2 : list) {
            renderChunk2.rebuildChunkAsync(this.chunkRenderDispatcher, renderRegionCache);
            renderChunk2.setNotDirty();
        }

        this.minecraft.getProfiler().pop();
    }

    private void renderWorldBorder(Camera camera) {
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        WorldBorder worldBorder = this.level.getWorldBorder();
        double d = this.minecraft.options.getEffectiveRenderDistance() * 16;
        if (!(camera.getPosition().x < worldBorder.getMaxX() - d)
            || !(camera.getPosition().x > worldBorder.getMinX() + d)
            || !(camera.getPosition().z < worldBorder.getMaxZ() - d)
            || !(camera.getPosition().z > worldBorder.getMinZ() + d)) {
            double e = 1.0 - worldBorder.getDistanceToBorder(camera.getPosition().x, camera.getPosition().z) / d;
            e = Math.pow(e, 4.0);
            e = Mth.clamp(e, 0.0, 1.0);
            double f = camera.getPosition().x;
            double g = camera.getPosition().z;
            double h = this.minecraft.gameRenderer.getDepthFar();
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
            );
            RenderSystem.setShaderTexture(0, FORCEFIELD_LOCATION);
            RenderSystem.depthMask(Minecraft.useShaderTransparency());
            PoseStack poseStack = RenderSystem.getModelViewStack();
            poseStack.pushPose();
            RenderSystem.applyModelViewMatrix();
            int i = worldBorder.getStatus().getColor();
            float j = (i >> 16 & 0xFF) / 255.0F;
            float k = (i >> 8 & 0xFF) / 255.0F;
            float l = (i & 0xFF) / 255.0F;
            RenderSystem.setShaderColor(j, k, l, (float)e);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.polygonOffset(-3.0F, -3.0F);
            RenderSystem.enablePolygonOffset();
            RenderSystem.disableCull();
            float m = (float)(Util.getMillis() % 3000L) / 3000.0F;
            float n = (float)(-Mth.frac(camera.getPosition().y * 0.5));
            float o = n + (float)h;
            bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            double p = Math.max(Mth.floor(g - d), worldBorder.getMinZ());
            double q = Math.min(Mth.ceil(g + d), worldBorder.getMaxZ());
            float r = (Mth.floor(p) & 1) * 0.5F;
            if (f > worldBorder.getMaxX() - d) {
                float s = r;

                for (double t = p; t < q; s += 0.5F) {
                    double u = Math.min(1.0, q - t);
                    float v = (float)u * 0.5F;
                    bufferBuilder.vertex(worldBorder.getMaxX() - f, -h, t - g).uv(m - s, m + o).endVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX() - f, -h, t + u - g).uv(m - (v + s), m + o).endVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX() - f, h, t + u - g).uv(m - (v + s), m + n).endVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX() - f, h, t - g).uv(m - s, m + n).endVertex();
                    t++;
                }
            }

            if (f < worldBorder.getMinX() + d) {
                float w = r;

                for (double x = p; x < q; w += 0.5F) {
                    double y = Math.min(1.0, q - x);
                    float z = (float)y * 0.5F;
                    bufferBuilder.vertex(worldBorder.getMinX() - f, -h, x - g).uv(m + w, m + o).endVertex();
                    bufferBuilder.vertex(worldBorder.getMinX() - f, -h, x + y - g).uv(m + z + w, m + o).endVertex();
                    bufferBuilder.vertex(worldBorder.getMinX() - f, h, x + y - g).uv(m + z + w, m + n).endVertex();
                    bufferBuilder.vertex(worldBorder.getMinX() - f, h, x - g).uv(m + w, m + n).endVertex();
                    x++;
                }
            }

            p = Math.max(Mth.floor(f - d), worldBorder.getMinX());
            q = Math.min(Mth.ceil(f + d), worldBorder.getMaxX());
            r = (Mth.floor(p) & 1) * 0.5F;
            if (g > worldBorder.getMaxZ() - d) {
                float ab = r;

                for (double bb = p; bb < q; ab += 0.5F) {
                    double cb = Math.min(1.0, q - bb);
                    float db = (float)cb * 0.5F;
                    bufferBuilder.vertex(bb - f, -h, worldBorder.getMaxZ() - g).uv(m + ab, m + o).endVertex();
                    bufferBuilder.vertex(bb + cb - f, -h, worldBorder.getMaxZ() - g).uv(m + db + ab, m + o).endVertex();
                    bufferBuilder.vertex(bb + cb - f, h, worldBorder.getMaxZ() - g).uv(m + db + ab, m + n).endVertex();
                    bufferBuilder.vertex(bb - f, h, worldBorder.getMaxZ() - g).uv(m + ab, m + n).endVertex();
                    bb++;
                }
            }

            if (g < worldBorder.getMinZ() + d) {
                float eb = r;

                for (double fb = p; fb < q; eb += 0.5F) {
                    double gb = Math.min(1.0, q - fb);
                    float hb = (float)gb * 0.5F;
                    bufferBuilder.vertex(fb - f, -h, worldBorder.getMinZ() - g).uv(m - eb, m + o).endVertex();
                    bufferBuilder.vertex(fb + gb - f, -h, worldBorder.getMinZ() - g).uv(m - (hb + eb), m + o).endVertex();
                    bufferBuilder.vertex(fb + gb - f, h, worldBorder.getMinZ() - g).uv(m - (hb + eb), m + n).endVertex();
                    bufferBuilder.vertex(fb - f, h, worldBorder.getMinZ() - g).uv(m - eb, m + n).endVertex();
                    fb++;
                }
            }

            BufferUploader.drawWithShader(bufferBuilder.end());
            RenderSystem.enableCull();
            RenderSystem.polygonOffset(0.0F, 0.0F);
            RenderSystem.disablePolygonOffset();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            poseStack.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.depthMask(true);
        }
    }

    private void renderHitOutline(
        PoseStack poseStack, VertexConsumer consumer, Entity entity, double camX, double camY, double camZ, BlockPos pos, BlockState state
    ) {
        renderShape(
            poseStack,
            consumer,
            state.getShape(this.level, pos, CollisionContext.of(entity)),
            pos.getX() - camX,
            pos.getY() - camY,
            pos.getZ() - camZ,
            0.0F,
            0.0F,
            0.0F,
            0.4F
        );
    }

    private static Vec3 mixColor(float hue) {
        float f = 5.99999F;
        int i = (int)(Mth.clamp(hue, 0.0F, 1.0F) * 5.99999F);
        float g = hue * 5.99999F - i;

        return switch (i) {
            case 0 -> new Vec3(1.0, g, 0.0);
            case 1 -> new Vec3(1.0F - g, 1.0, 0.0);
            case 2 -> new Vec3(0.0, 1.0, g);
            case 3 -> new Vec3(0.0, 1.0 - g, 1.0);
            case 4 -> new Vec3(g, 0.0, 1.0);
            case 5 -> new Vec3(1.0, 0.0, 1.0 - g);
            default -> throw new IllegalStateException("Unexpected value: " + i);
        };
    }

    private static Vec3 shiftHue(float red, float green, float blue, float hue) {
        Vec3 vec3 = mixColor(hue).scale(red);
        Vec3 vec32 = mixColor((hue + 0.33333334F) % 1.0F).scale(green);
        Vec3 vec33 = mixColor((hue + 0.6666667F) % 1.0F).scale(blue);
        Vec3 vec34 = vec3.add(vec32).add(vec33);
        double d = Math.max(Math.max(1.0, vec34.x), Math.max(vec34.y, vec34.z));
        return new Vec3(vec34.x / d, vec34.y / d, vec34.z / d);
    }

    public static void renderVoxelShape(
        PoseStack poseStack,
        VertexConsumer consumer,
        VoxelShape shape,
        double x,
        double y,
        double z,
        float red,
        float green,
        float blue,
        float alpha,
        boolean bl
    ) {
        List<AABB> list = shape.toAabbs();
        if (!list.isEmpty()) {
            int i = bl ? list.size() : list.size() * 8;
            renderShape(poseStack, consumer, Shapes.create(list.get(0)), x, y, z, red, green, blue, alpha);

            for (int j = 1; j < list.size(); j++) {
                AABB aABB = list.get(j);
                float f = (float)j / i;
                Vec3 vec3 = shiftHue(red, green, blue, f);
                renderShape(poseStack, consumer, Shapes.create(aABB), x, y, z, (float)vec3.x, (float)vec3.y, (float)vec3.z, alpha);
            }
        }
    }

    private static void renderShape(
        PoseStack poseStack, VertexConsumer consumer, VoxelShape shape, double x, double y, double z, float red, float green, float blue, float alpha
    ) {
        PoseStack.Pose pose = poseStack.last();
        shape.forAllEdges(
            (k, l, m, n, o, p) -> {
                float q = (float)(n - k);
                float r = (float)(o - l);
                float s = (float)(p - m);
                float t = Mth.sqrt(q * q + r * r + s * s);
                q /= t;
                r /= t;
                s /= t;
                consumer.vertex(pose.pose(), (float)(k + x), (float)(l + y), (float)(m + z))
                    .color(red, green, blue, alpha)
                    .normal(pose.normal(), q, r, s)
                    .endVertex();
                consumer.vertex(pose.pose(), (float)(n + x), (float)(o + y), (float)(p + z))
                    .color(red, green, blue, alpha)
                    .normal(pose.normal(), q, r, s)
                    .endVertex();
            }
        );
    }

    public static void renderLineBox(
        VertexConsumer consumer, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, float red, float green, float blue, float alpha
    ) {
        renderLineBox(new PoseStack(), consumer, minX, minY, minZ, maxX, maxY, maxZ, red, green, blue, alpha, red, green, blue);
    }

    public static void renderLineBox(PoseStack poseStack, VertexConsumer consumer, AABB box, float red, float green, float blue, float alpha) {
        renderLineBox(poseStack, consumer, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, red, green, blue, alpha, red, green, blue);
    }

    public static void renderLineBox(
        PoseStack poseStack,
        VertexConsumer consumer,
        double minX,
        double minY,
        double minZ,
        double maxX,
        double maxY,
        double maxZ,
        float red,
        float green,
        float blue,
        float alpha
    ) {
        renderLineBox(poseStack, consumer, minX, minY, minZ, maxX, maxY, maxZ, red, green, blue, alpha, red, green, blue);
    }

    public static void renderLineBox(
        PoseStack poseStack,
        VertexConsumer consumer,
        double minX,
        double minY,
        double minZ,
        double maxX,
        double maxY,
        double maxZ,
        float red,
        float green,
        float blue,
        float alpha,
        float red2,
        float green2,
        float blue2
    ) {
        Matrix4f matrix4f = poseStack.last().pose();
        Matrix3f matrix3f = poseStack.last().normal();
        float f = (float)minX;
        float g = (float)minY;
        float h = (float)minZ;
        float i = (float)maxX;
        float j = (float)maxY;
        float k = (float)maxZ;
        consumer.vertex(matrix4f, f, g, h).color(red, green2, blue2, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, i, g, h).color(red, green2, blue2, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, g, h).color(red2, green, blue2, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, j, h).color(red2, green, blue2, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, g, h).color(red2, green2, blue, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        consumer.vertex(matrix4f, f, g, k).color(red2, green2, blue, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        consumer.vertex(matrix4f, i, g, h).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, i, j, h).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, i, j, h).color(red, green, blue, alpha).normal(matrix3f, -1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, j, h).color(red, green, blue, alpha).normal(matrix3f, -1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, j, h).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        consumer.vertex(matrix4f, f, j, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        consumer.vertex(matrix4f, f, j, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, -1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, g, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, -1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, f, g, k).color(red, green, blue, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, i, g, k).color(red, green, blue, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, i, g, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 0.0F, -1.0F).endVertex();
        consumer.vertex(matrix4f, i, g, h).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 0.0F, -1.0F).endVertex();
        consumer.vertex(matrix4f, f, j, k).color(red, green, blue, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, i, j, k).color(red, green, blue, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, i, g, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, i, j, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        consumer.vertex(matrix4f, i, j, h).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        consumer.vertex(matrix4f, i, j, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
    }

    public static void addChainedFilledBoxVertices(
        PoseStack poseStack,
        VertexConsumer consumer,
        double minX,
        double minY,
        double minZ,
        double maxX,
        double maxY,
        double maxZ,
        float red,
        float green,
        float blue,
        float alpha
    ) {
        addChainedFilledBoxVertices(poseStack, consumer, (float)minX, (float)minY, (float)minZ, (float)maxX, (float)maxY, (float)maxZ, red, green, blue, alpha);
    }

    public static void addChainedFilledBoxVertices(
        PoseStack poseStack,
        VertexConsumer consumer,
        float minX,
        float minY,
        float minZ,
        float maxX,
        float maxY,
        float maxZ,
        float red,
        float green,
        float blue,
        float alpha
    ) {
        Matrix4f matrix4f = poseStack.last().pose();
        consumer.vertex(matrix4f, minX, minY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, minY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, minY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, minY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, maxY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, maxY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, maxY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, minY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, maxY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, minY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, minY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, minY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, maxY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, maxY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, maxY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, minY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, maxY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, minY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, minY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, minY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, minY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, minY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, minY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, maxY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, maxY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, minX, maxY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, maxY, minZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, maxY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, maxY, maxZ).color(red, green, blue, alpha).endVertex();
        consumer.vertex(matrix4f, maxX, maxY, maxZ).color(red, green, blue, alpha).endVertex();
    }

    public void blockChanged(BlockGetter level, BlockPos pos, BlockState oldState, BlockState newState, int flags) {
        this.setBlockDirty(pos, (flags & 8) != 0);
    }

    private void setBlockDirty(BlockPos pos, boolean reRenderOnMainThread) {
        for (int i = pos.getZ() - 1; i <= pos.getZ() + 1; i++) {
            for (int j = pos.getX() - 1; j <= pos.getX() + 1; j++) {
                for (int k = pos.getY() - 1; k <= pos.getY() + 1; k++) {
                    this.setSectionDirty(
                        SectionPos.blockToSectionCoord(j), SectionPos.blockToSectionCoord(k), SectionPos.blockToSectionCoord(i), reRenderOnMainThread
                    );
                }
            }
        }
    }

    /**
     * Re-renders all blocks in the specified range.
     */
    public void setBlocksDirty(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        for (int i = minZ - 1; i <= maxZ + 1; i++) {
            for (int j = minX - 1; j <= maxX + 1; j++) {
                for (int k = minY - 1; k <= maxY + 1; k++) {
                    this.setSectionDirty(SectionPos.blockToSectionCoord(j), SectionPos.blockToSectionCoord(k), SectionPos.blockToSectionCoord(i));
                }
            }
        }
    }

    public void setBlockDirty(BlockPos pos, BlockState oldState, BlockState newState) {
        if (this.minecraft.getModelManager().requiresRender(oldState, newState)) {
            this.setBlocksDirty(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
        }
    }

    public void setSectionDirtyWithNeighbors(int sectionX, int sectionY, int sectionZ) {
        for (int i = sectionZ - 1; i <= sectionZ + 1; i++) {
            for (int j = sectionX - 1; j <= sectionX + 1; j++) {
                for (int k = sectionY - 1; k <= sectionY + 1; k++) {
                    this.setSectionDirty(j, k, i);
                }
            }
        }
    }

    public void setSectionDirty(int sectionX, int sectionY, int sectionZ) {
        this.setSectionDirty(sectionX, sectionY, sectionZ, false);
    }

    private void setSectionDirty(int sectionX, int sectionY, int sectionZ, boolean reRenderOnMainThread) {
        this.viewArea.setDirty(sectionX, sectionY, sectionZ, reRenderOnMainThread);
    }

    public void playStreamingMusic(@Nullable SoundEvent soundEvent, BlockPos pos) {
        SoundInstance soundInstance = this.playingRecords.get(pos);
        if (soundInstance != null) {
            this.minecraft.getSoundManager().stop(soundInstance);
            this.playingRecords.remove(pos);
        }

        if (soundEvent != null) {
            RecordItem recordItem = RecordItem.getBySound(soundEvent);
            if (recordItem != null) {
                this.minecraft.gui.setNowPlaying(recordItem.getDisplayName());
            }

            soundInstance = SimpleSoundInstance.forRecord(soundEvent, Vec3.atCenterOf(pos));
            this.playingRecords.put(pos, soundInstance);
            this.minecraft.getSoundManager().play(soundInstance);
        }

        this.notifyNearbyEntities(this.level, pos, soundEvent != null);
    }

    /**
     * Notifies living entities in a 3 block range of the specified {@code pos} that a record is or isn't playing nearby, dependent on the specified {@code playing} parameter.
     * This is used to make parrots start or stop partying.
     */
    private void notifyNearbyEntities(Level level, BlockPos pos, boolean playing) {
        for (LivingEntity livingEntity : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(3.0))) {
            livingEntity.setRecordPlayingNearby(pos, playing);
        }
    }

    /**
     * @param force if {@code true}, the particle will be created regardless of its distance from the camera and the {@linkplain #calculateParticleLevel(boolean) calculated particle level}
     */
    public void addParticle(ParticleOptions options, boolean force, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        this.addParticle(options, force, false, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    /**
     * @param force if {@code true}, the particle will be created regardless of its distance from the camera and the {@linkplain #calculateParticleLevel(boolean) calculated particle level}
     * @param decreased if {@code true}, and the {@linkplain net.minecraft.client.Options#particles particles option} is set to minimal, attempts to spawn the particle at a decreased level
     */
    public void addParticle(
        ParticleOptions options, boolean force, boolean decreased, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
    ) {
        try {
            this.addParticleInternal(options, force, decreased, x, y, z, xSpeed, ySpeed, zSpeed);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Exception while adding particle");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Particle being added");
            crashReportCategory.setDetail("ID", BuiltInRegistries.PARTICLE_TYPE.getKey(options.getType()));
            crashReportCategory.setDetail("Parameters", options.writeToString());
            crashReportCategory.setDetail("Position", () -> CrashReportCategory.formatLocation(this.level, x, y, z));
            throw new ReportedException(crashReport);
        }
    }

    private <T extends ParticleOptions> void addParticle(T options, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        this.addParticle(options, options.getType().getOverrideLimiter(), x, y, z, xSpeed, ySpeed, zSpeed);
    }

    /**
     * @param force if {@code true}, the particle will be created regardless of its distance from the camera and the {@linkplain #calculateParticleLevel(boolean) calculated particle level}
     */
    @Nullable
    private Particle addParticleInternal(ParticleOptions options, boolean force, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        return this.addParticleInternal(options, force, false, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    /**
     * @param force if {@code true}, the particle will be created regardless of its distance from the camera and the {@linkplain #calculateParticleLevel(boolean) calculated particle level}
     * @param decreased if {@code true}, and the {@linkplain net.minecraft.client.Options#particles particles option} is set to minimal, attempts to spawn the particle at a decreased level
     */
    @Nullable
    private Particle addParticleInternal(
        ParticleOptions options, boolean force, boolean decreased, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
    ) {
        Camera camera = this.minecraft.gameRenderer.getMainCamera();
        ParticleStatus particleStatus = this.calculateParticleLevel(decreased);
        if (force) {
            return this.minecraft.particleEngine.createParticle(options, x, y, z, xSpeed, ySpeed, zSpeed);
        } else if (camera.getPosition().distanceToSqr(x, y, z) > 1024.0) {
            return null;
        } else {
            return particleStatus == ParticleStatus.MINIMAL ? null : this.minecraft.particleEngine.createParticle(options, x, y, z, xSpeed, ySpeed, zSpeed);
        }
    }

    /**
     * Calculates the level of particles to use based on the {@linkplain net.minecraft.client.Options#particles particles option} and the specified {@code decreased} parameter. This leads to randomly generating more or less particles than the set option.
     * 
     * @param decreased if {@code true}, and the {@linkplain net.minecraft.client.Options#particles particles option} is set to minimal, has a 1 in 10 chance to return a decreased level and a further 1 in 3 chance to minimise it
     */
    private ParticleStatus calculateParticleLevel(boolean decreased) {
        ParticleStatus particleStatus = this.minecraft.options.particles().get();
        if (decreased && particleStatus == ParticleStatus.MINIMAL && this.level.random.nextInt(10) == 0) {
            particleStatus = ParticleStatus.DECREASED;
        }

        if (particleStatus == ParticleStatus.DECREASED && this.level.random.nextInt(3) == 0) {
            particleStatus = ParticleStatus.MINIMAL;
        }

        return particleStatus;
    }

    public void clear() {
    }

    /**
     * Handles a global level event. This includes playing sounds that should be heard by any player, regardless of position and dimension, such as the Wither spawning.
     * 
     * @param type the type of level event to handle. This method only handles {@linkplain net.minecraft.world.level.block.LevelEvent#SOUND_WITHER_BOSS_SPAWN the wither boss spawn sound}, {@linkplain net.minecraft.world.level.block.LevelEvent#SOUND_DRAGON_DEATH the dragon's death sound}, and {@linkplain net.minecraft.world.level.block.LevelEvent#SOUND_END_PORTAL_SPAWN the end portal spawn sound}.
     */
    public void globalLevelEvent(int type, BlockPos pos, int data) {
        switch (type) {
            case 1023:
            case 1028:
            case 1038:
                Camera camera = this.minecraft.gameRenderer.getMainCamera();
                if (camera.isInitialized()) {
                    double d = pos.getX() - camera.getPosition().x;
                    double e = pos.getY() - camera.getPosition().y;
                    double f = pos.getZ() - camera.getPosition().z;
                    double g = Math.sqrt(d * d + e * e + f * f);
                    double h = camera.getPosition().x;
                    double i = camera.getPosition().y;
                    double j = camera.getPosition().z;
                    if (g > 0.0) {
                        h += d / g * 2.0;
                        i += e / g * 2.0;
                        j += f / g * 2.0;
                    }

                    if (type == 1023) {
                        this.level.playLocalSound(h, i, j, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 1.0F, false);
                    } else if (type == 1038) {
                        this.level.playLocalSound(h, i, j, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 1.0F, 1.0F, false);
                    } else {
                        this.level.playLocalSound(h, i, j, SoundEvents.ENDER_DRAGON_DEATH, SoundSource.HOSTILE, 5.0F, 1.0F, false);
                    }
                }
        }
    }

    public void levelEvent(int type, BlockPos pos, int data) {
        RandomSource randomSource = this.level.random;
        switch (type) {
            case 1000:
                this.level.playLocalSound(pos, SoundEvents.DISPENSER_DISPENSE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 1001:
                this.level.playLocalSound(pos, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 1.0F, 1.2F, false);
                break;
            case 1002:
                this.level.playLocalSound(pos, SoundEvents.DISPENSER_LAUNCH, SoundSource.BLOCKS, 1.0F, 1.2F, false);
                break;
            case 1003:
                this.level.playLocalSound(pos, SoundEvents.ENDER_EYE_LAUNCH, SoundSource.NEUTRAL, 1.0F, 1.2F, false);
                break;
            case 1004:
                this.level.playLocalSound(pos, SoundEvents.FIREWORK_ROCKET_SHOOT, SoundSource.NEUTRAL, 1.0F, 1.2F, false);
                break;
            case 1009:
                if (data == 0) {
                    this.level
                        .playLocalSound(
                            pos,
                            SoundEvents.FIRE_EXTINGUISH,
                            SoundSource.BLOCKS,
                            0.5F,
                            2.6F + (randomSource.nextFloat() - randomSource.nextFloat()) * 0.8F,
                            false
                        );
                } else if (data == 1) {
                    this.level
                        .playLocalSound(
                            pos,
                            SoundEvents.GENERIC_EXTINGUISH_FIRE,
                            SoundSource.BLOCKS,
                            0.7F,
                            1.6F + (randomSource.nextFloat() - randomSource.nextFloat()) * 0.4F,
                            false
                        );
                }
                break;
            case 1010:
                if (Item.byId(data) instanceof RecordItem recordItem) {
                    this.playStreamingMusic(recordItem.getSound(), pos);
                }
                break;
            case 1011:
                this.playStreamingMusic(null, pos);
                break;
            case 1015:
                this.level
                    .playLocalSound(
                        pos, SoundEvents.GHAST_WARN, SoundSource.HOSTILE, 10.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1016:
                this.level
                    .playLocalSound(
                        pos, SoundEvents.GHAST_SHOOT, SoundSource.HOSTILE, 10.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1017:
                this.level
                    .playLocalSound(
                        pos,
                        SoundEvents.ENDER_DRAGON_SHOOT,
                        SoundSource.HOSTILE,
                        10.0F,
                        (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1018:
                this.level
                    .playLocalSound(
                        pos, SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1019:
                this.level
                    .playLocalSound(
                        pos,
                        SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR,
                        SoundSource.HOSTILE,
                        2.0F,
                        (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1020:
                this.level
                    .playLocalSound(
                        pos,
                        SoundEvents.ZOMBIE_ATTACK_IRON_DOOR,
                        SoundSource.HOSTILE,
                        2.0F,
                        (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1021:
                this.level
                    .playLocalSound(
                        pos,
                        SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR,
                        SoundSource.HOSTILE,
                        2.0F,
                        (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1022:
                this.level
                    .playLocalSound(
                        pos,
                        SoundEvents.WITHER_BREAK_BLOCK,
                        SoundSource.HOSTILE,
                        2.0F,
                        (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1024:
                this.level
                    .playLocalSound(
                        pos, SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1025:
                this.level
                    .playLocalSound(
                        pos, SoundEvents.BAT_TAKEOFF, SoundSource.NEUTRAL, 0.05F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1026:
                this.level
                    .playLocalSound(
                        pos, SoundEvents.ZOMBIE_INFECT, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1027:
                this.level
                    .playLocalSound(
                        pos,
                        SoundEvents.ZOMBIE_VILLAGER_CONVERTED,
                        SoundSource.HOSTILE,
                        2.0F,
                        (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1029:
                this.level.playLocalSound(pos, SoundEvents.ANVIL_DESTROY, SoundSource.BLOCKS, 1.0F, randomSource.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1030:
                this.level.playLocalSound(pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, randomSource.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1031:
                this.level.playLocalSound(pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.3F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1032:
                this.minecraft
                    .getSoundManager()
                    .play(SimpleSoundInstance.forLocalAmbience(SoundEvents.PORTAL_TRAVEL, randomSource.nextFloat() * 0.4F + 0.8F, 0.25F));
                break;
            case 1033:
                this.level.playLocalSound(pos, SoundEvents.CHORUS_FLOWER_GROW, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 1034:
                this.level.playLocalSound(pos, SoundEvents.CHORUS_FLOWER_DEATH, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 1035:
                this.level.playLocalSound(pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 1039:
                this.level.playLocalSound(pos, SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 0.3F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1040:
                this.level
                    .playLocalSound(
                        pos,
                        SoundEvents.ZOMBIE_CONVERTED_TO_DROWNED,
                        SoundSource.HOSTILE,
                        2.0F,
                        (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1041:
                this.level
                    .playLocalSound(
                        pos,
                        SoundEvents.HUSK_CONVERTED_TO_ZOMBIE,
                        SoundSource.HOSTILE,
                        2.0F,
                        (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1042:
                this.level.playLocalSound(pos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1043:
                this.level.playLocalSound(pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1044:
                this.level.playLocalSound(pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1045:
                this.level
                    .playLocalSound(pos, SoundEvents.POINTED_DRIPSTONE_LAND, SoundSource.BLOCKS, 2.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1046:
                this.level
                    .playLocalSound(
                        pos,
                        SoundEvents.POINTED_DRIPSTONE_DRIP_LAVA_INTO_CAULDRON,
                        SoundSource.BLOCKS,
                        2.0F,
                        this.level.random.nextFloat() * 0.1F + 0.9F,
                        false
                    );
                break;
            case 1047:
                this.level
                    .playLocalSound(
                        pos,
                        SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON,
                        SoundSource.BLOCKS,
                        2.0F,
                        this.level.random.nextFloat() * 0.1F + 0.9F,
                        false
                    );
                break;
            case 1048:
                this.level
                    .playLocalSound(
                        pos,
                        SoundEvents.SKELETON_CONVERTED_TO_STRAY,
                        SoundSource.HOSTILE,
                        2.0F,
                        (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1500:
                ComposterBlock.handleFill(this.level, pos, data > 0);
                break;
            case 1501:
                this.level
                    .playLocalSound(
                        pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (randomSource.nextFloat() - randomSource.nextFloat()) * 0.8F, false
                    );

                for (int bc = 0; bc < 8; bc++) {
                    this.level
                        .addParticle(
                            ParticleTypes.LARGE_SMOKE,
                            pos.getX() + randomSource.nextDouble(),
                            pos.getY() + 1.2,
                            pos.getZ() + randomSource.nextDouble(),
                            0.0,
                            0.0,
                            0.0
                        );
                }
                break;
            case 1502:
                this.level
                    .playLocalSound(
                        pos,
                        SoundEvents.REDSTONE_TORCH_BURNOUT,
                        SoundSource.BLOCKS,
                        0.5F,
                        2.6F + (randomSource.nextFloat() - randomSource.nextFloat()) * 0.8F,
                        false
                    );

                for (int cc = 0; cc < 5; cc++) {
                    double dc = pos.getX() + randomSource.nextDouble() * 0.6 + 0.2;
                    double ec = pos.getY() + randomSource.nextDouble() * 0.6 + 0.2;
                    double fc = pos.getZ() + randomSource.nextDouble() * 0.6 + 0.2;
                    this.level.addParticle(ParticleTypes.SMOKE, dc, ec, fc, 0.0, 0.0, 0.0);
                }
                break;
            case 1503:
                this.level.playLocalSound(pos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1.0F, 1.0F, false);

                for (int gc = 0; gc < 16; gc++) {
                    double hc = pos.getX() + (5.0 + randomSource.nextDouble() * 6.0) / 16.0;
                    double ic = pos.getY() + 0.8125;
                    double jc = pos.getZ() + (5.0 + randomSource.nextDouble() * 6.0) / 16.0;
                    this.level.addParticle(ParticleTypes.SMOKE, hc, ic, jc, 0.0, 0.0, 0.0);
                }
                break;
            case 1504:
                PointedDripstoneBlock.spawnDripParticle(this.level, pos, this.level.getBlockState(pos));
                break;
            case 1505:
                BoneMealItem.addGrowthParticles(this.level, pos, data);
                this.level.playLocalSound(pos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 2000:
                Direction direction = Direction.from3DDataValue(data);
                int i = direction.getStepX();
                int j = direction.getStepY();
                int k = direction.getStepZ();
                double d = pos.getX() + i * 0.6 + 0.5;
                double e = pos.getY() + j * 0.6 + 0.5;
                double f = pos.getZ() + k * 0.6 + 0.5;

                for (int l = 0; l < 10; l++) {
                    double g = randomSource.nextDouble() * 0.2 + 0.01;
                    double h = d + i * 0.01 + (randomSource.nextDouble() - 0.5) * k * 0.5;
                    double m = e + j * 0.01 + (randomSource.nextDouble() - 0.5) * j * 0.5;
                    double n = f + k * 0.01 + (randomSource.nextDouble() - 0.5) * i * 0.5;
                    double o = i * g + randomSource.nextGaussian() * 0.01;
                    double p = j * g + randomSource.nextGaussian() * 0.01;
                    double q = k * g + randomSource.nextGaussian() * 0.01;
                    this.addParticle(ParticleTypes.SMOKE, h, m, n, o, p, q);
                }
                break;
            case 2001:
                BlockState blockState = Block.stateById(data);
                if (!blockState.isAir()) {
                    SoundType soundType = blockState.getSoundType();
                    this.level
                        .playLocalSound(
                            pos, soundType.getBreakSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F, false
                        );
                }

                this.level.addDestroyBlockEffect(pos, blockState);
                break;
            case 2002:
            case 2007:
                Vec3 vec3 = Vec3.atBottomCenterOf(pos);

                for (int w = 0; w < 8; w++) {
                    this.addParticle(
                        new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SPLASH_POTION)),
                        vec3.x,
                        vec3.y,
                        vec3.z,
                        randomSource.nextGaussian() * 0.15,
                        randomSource.nextDouble() * 0.2,
                        randomSource.nextGaussian() * 0.15
                    );
                }

                float x = (data >> 16 & 0xFF) / 255.0F;
                float y = (data >> 8 & 0xFF) / 255.0F;
                float z = (data >> 0 & 0xFF) / 255.0F;
                ParticleOptions particleOptions = type == 2007 ? ParticleTypes.INSTANT_EFFECT : ParticleTypes.EFFECT;

                for (int ab = 0; ab < 100; ab++) {
                    double bb = randomSource.nextDouble() * 4.0;
                    double cb = randomSource.nextDouble() * Math.PI * 2.0;
                    double db = Math.cos(cb) * bb;
                    double eb = 0.01 + randomSource.nextDouble() * 0.5;
                    double fb = Math.sin(cb) * bb;
                    Particle particle = this.addParticleInternal(
                        particleOptions, particleOptions.getType().getOverrideLimiter(), vec3.x + db * 0.1, vec3.y + 0.3, vec3.z + fb * 0.1, db, eb, fb
                    );
                    if (particle != null) {
                        float gb = 0.75F + randomSource.nextFloat() * 0.25F;
                        particle.setColor(x * gb, y * gb, z * gb);
                        particle.setPower((float)bb);
                    }
                }

                this.level.playLocalSound(pos, SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, randomSource.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 2003:
                double r = pos.getX() + 0.5;
                double s = pos.getY();
                double t = pos.getZ() + 0.5;

                for (int u = 0; u < 8; u++) {
                    this.addParticle(
                        new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.ENDER_EYE)),
                        r,
                        s,
                        t,
                        randomSource.nextGaussian() * 0.15,
                        randomSource.nextDouble() * 0.2,
                        randomSource.nextGaussian() * 0.15
                    );
                }

                for (double v = 0.0; v < Math.PI * 2; v += Math.PI / 20) {
                    this.addParticle(ParticleTypes.PORTAL, r + Math.cos(v) * 5.0, s - 0.4, t + Math.sin(v) * 5.0, Math.cos(v) * -5.0, 0.0, Math.sin(v) * -5.0);
                    this.addParticle(ParticleTypes.PORTAL, r + Math.cos(v) * 5.0, s - 0.4, t + Math.sin(v) * 5.0, Math.cos(v) * -7.0, 0.0, Math.sin(v) * -7.0);
                }
                break;
            case 2004:
                for (int hb = 0; hb < 20; hb++) {
                    double ib = pos.getX() + 0.5 + (randomSource.nextDouble() - 0.5) * 2.0;
                    double jb = pos.getY() + 0.5 + (randomSource.nextDouble() - 0.5) * 2.0;
                    double kb = pos.getZ() + 0.5 + (randomSource.nextDouble() - 0.5) * 2.0;
                    this.level.addParticle(ParticleTypes.SMOKE, ib, jb, kb, 0.0, 0.0, 0.0);
                    this.level.addParticle(ParticleTypes.FLAME, ib, jb, kb, 0.0, 0.0, 0.0);
                }
                break;
            case 2005:
                BoneMealItem.addGrowthParticles(this.level, pos, data);
                break;
            case 2006:
                for (int kc = 0; kc < 200; kc++) {
                    float lc = randomSource.nextFloat() * 4.0F;
                    float mc = randomSource.nextFloat() * (float) (Math.PI * 2);
                    double nc = Mth.cos(mc) * lc;
                    double oc = 0.01 + randomSource.nextDouble() * 0.5;
                    double pc = Mth.sin(mc) * lc;
                    Particle particle2 = this.addParticleInternal(
                        ParticleTypes.DRAGON_BREATH, false, pos.getX() + nc * 0.1, pos.getY() + 0.3, pos.getZ() + pc * 0.1, nc, oc, pc
                    );
                    if (particle2 != null) {
                        particle2.setPower(lc);
                    }
                }

                if (data == 1) {
                    this.level
                        .playLocalSound(pos, SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.HOSTILE, 1.0F, randomSource.nextFloat() * 0.1F + 0.9F, false);
                }
                break;
            case 2008:
                this.level.addParticle(ParticleTypes.EXPLOSION, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
                break;
            case 2009:
                for (int qc = 0; qc < 8; qc++) {
                    this.level
                        .addParticle(
                            ParticleTypes.CLOUD,
                            pos.getX() + randomSource.nextDouble(),
                            pos.getY() + 1.2,
                            pos.getZ() + randomSource.nextDouble(),
                            0.0,
                            0.0,
                            0.0
                        );
                }
                break;
            case 3000:
                this.level.addParticle(ParticleTypes.EXPLOSION_EMITTER, true, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
                this.level
                    .playLocalSound(
                        pos,
                        SoundEvents.END_GATEWAY_SPAWN,
                        SoundSource.BLOCKS,
                        10.0F,
                        (1.0F + (this.level.random.nextFloat() - this.level.random.nextFloat()) * 0.2F) * 0.7F,
                        false
                    );
                break;
            case 3001:
                this.level.playLocalSound(pos, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 64.0F, 0.8F + this.level.random.nextFloat() * 0.3F, false);
                break;
            case 3002:
                if (data >= 0 && data < Direction.Axis.VALUES.length) {
                    ParticleUtils.spawnParticlesAlongAxis(
                        Direction.Axis.VALUES[data], this.level, pos, 0.125, ParticleTypes.ELECTRIC_SPARK, UniformInt.of(10, 19)
                    );
                } else {
                    ParticleUtils.spawnParticlesOnBlockFaces(this.level, pos, ParticleTypes.ELECTRIC_SPARK, UniformInt.of(3, 5));
                }
                break;
            case 3003:
                ParticleUtils.spawnParticlesOnBlockFaces(this.level, pos, ParticleTypes.WAX_ON, UniformInt.of(3, 5));
                this.level.playLocalSound(pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 3004:
                ParticleUtils.spawnParticlesOnBlockFaces(this.level, pos, ParticleTypes.WAX_OFF, UniformInt.of(3, 5));
                break;
            case 3005:
                ParticleUtils.spawnParticlesOnBlockFaces(this.level, pos, ParticleTypes.SCRAPE, UniformInt.of(3, 5));
                break;
            case 3006:
                int lb = data >> 6;
                if (lb > 0) {
                    if (randomSource.nextFloat() < 0.3F + lb * 0.1F) {
                        float mb = 0.15F + 0.02F * lb * lb * randomSource.nextFloat();
                        float nb = 0.4F + 0.3F * lb * randomSource.nextFloat();
                        this.level.playLocalSound(pos, SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.BLOCKS, mb, nb, false);
                    }

                    byte b = (byte)(data & 63);
                    IntProvider intProvider = UniformInt.of(0, lb);
                    float ob = 0.005F;
                    Supplier<Vec3> supplier = () -> new Vec3(
                        Mth.nextDouble(randomSource, -0.005F, 0.005F),
                        Mth.nextDouble(randomSource, -0.005F, 0.005F),
                        Mth.nextDouble(randomSource, -0.005F, 0.005F)
                    );
                    if (b == 0) {
                        for (Direction direction2 : Direction.values()) {
                            float pb = direction2 == Direction.DOWN ? (float) Math.PI : 0.0F;
                            double qb = direction2.getAxis() == Direction.Axis.Y ? 0.65 : 0.57;
                            ParticleUtils.spawnParticlesOnBlockFace(this.level, pos, new SculkChargeParticleOptions(pb), intProvider, direction2, supplier, qb);
                        }
                    } else {
                        for (Direction direction3 : MultifaceBlock.unpack(b)) {
                            float rb = direction3 == Direction.UP ? (float) Math.PI : 0.0F;
                            double sb = 0.35;
                            ParticleUtils.spawnParticlesOnBlockFace(
                                this.level, pos, new SculkChargeParticleOptions(rb), intProvider, direction3, supplier, 0.35
                            );
                        }
                    }
                } else {
                    this.level.playLocalSound(pos, SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                    boolean bl = this.level.getBlockState(pos).isCollisionShapeFullBlock(this.level, pos);
                    int tb = bl ? 40 : 20;
                    float ub = bl ? 0.45F : 0.25F;
                    float vb = 0.07F;

                    for (int wb = 0; wb < tb; wb++) {
                        float xb = 2.0F * randomSource.nextFloat() - 1.0F;
                        float yb = 2.0F * randomSource.nextFloat() - 1.0F;
                        float zb = 2.0F * randomSource.nextFloat() - 1.0F;
                        this.level
                            .addParticle(
                                ParticleTypes.SCULK_CHARGE_POP,
                                pos.getX() + 0.5 + xb * ub,
                                pos.getY() + 0.5 + yb * ub,
                                pos.getZ() + 0.5 + zb * ub,
                                xb * 0.07F,
                                yb * 0.07F,
                                zb * 0.07F
                            );
                    }
                }
                break;
            case 3007:
                for (int ac = 0; ac < 10; ac++) {
                    this.level
                        .addParticle(
                            new ShriekParticleOption(ac * 5), false, pos.getX() + 0.5, pos.getY() + SculkShriekerBlock.TOP_Y, pos.getZ() + 0.5, 0.0, 0.0, 0.0
                        );
                }

                BlockState blockState3 = this.level.getBlockState(pos);
                boolean bl2 = blockState3.hasProperty(BlockStateProperties.WATERLOGGED) && blockState3.getValue(BlockStateProperties.WATERLOGGED);
                if (!bl2) {
                    this.level
                        .playLocalSound(
                            pos.getX() + 0.5,
                            pos.getY() + SculkShriekerBlock.TOP_Y,
                            pos.getZ() + 0.5,
                            SoundEvents.SCULK_SHRIEKER_SHRIEK,
                            SoundSource.BLOCKS,
                            2.0F,
                            0.6F + this.level.random.nextFloat() * 0.4F,
                            false
                        );
                }
                break;
            case 3008:
                BlockState blockState2 = Block.stateById(data);
                if (blockState2.getBlock() instanceof BrushableBlock brushableBlock) {
                    this.level.playLocalSound(pos, brushableBlock.getBrushCompletedSound(), SoundSource.PLAYERS, 1.0F, 1.0F, false);
                }

                this.level.addDestroyBlockEffect(pos, blockState2);
                break;
            case 3009:
                ParticleUtils.spawnParticlesOnBlockFaces(this.level, pos, ParticleTypes.EGG_CRACK, UniformInt.of(3, 6));
        }
    }

    public void destroyBlockProgress(int breakerId, BlockPos pos, int progress) {
        if (progress >= 0 && progress < 10) {
            BlockDestructionProgress blockDestructionProgress2 = this.destroyingBlocks.get(breakerId);
            if (blockDestructionProgress2 != null) {
                this.removeProgress(blockDestructionProgress2);
            }

            if (blockDestructionProgress2 == null
                || blockDestructionProgress2.getPos().getX() != pos.getX()
                || blockDestructionProgress2.getPos().getY() != pos.getY()
                || blockDestructionProgress2.getPos().getZ() != pos.getZ()) {
                blockDestructionProgress2 = new BlockDestructionProgress(breakerId, pos);
                this.destroyingBlocks.put(breakerId, blockDestructionProgress2);
            }

            blockDestructionProgress2.setProgress(progress);
            blockDestructionProgress2.updateTick(this.ticks);
            this.destructionProgress.computeIfAbsent(blockDestructionProgress2.getPos().asLong(), l -> Sets.newTreeSet()).add(blockDestructionProgress2);
        } else {
            BlockDestructionProgress blockDestructionProgress = this.destroyingBlocks.remove(breakerId);
            if (blockDestructionProgress != null) {
                this.removeProgress(blockDestructionProgress);
            }
        }
    }

    public boolean hasRenderedAllChunks() {
        return this.chunkRenderDispatcher.isQueueEmpty();
    }

    public void needsUpdate() {
        this.needsFullRenderChunkUpdate = true;
        this.generateClouds = true;
    }

    public void updateGlobalBlockEntities(Collection<BlockEntity> blockEntitiesToRemove, Collection<BlockEntity> blockEntitiesToAdd) {
        synchronized (this.globalBlockEntities) {
            this.globalBlockEntities.removeAll(blockEntitiesToRemove);
            this.globalBlockEntities.addAll(blockEntitiesToAdd);
        }
    }

    public static int getLightColor(BlockAndTintGetter level, BlockPos pos) {
        return getLightColor(level, level.getBlockState(pos), pos);
    }

    public static int getLightColor(BlockAndTintGetter level, BlockState state, BlockPos pos) {
        if (state.emissiveRendering(level, pos)) {
            return 15728880;
        }

        int i = level.getBrightness(LightLayer.SKY, pos);
        int j = level.getBrightness(LightLayer.BLOCK, pos);
        int k = state.getLightEmission();
        if (j < k) {
            j = k;
        }

        return i << 20 | j << 4;
    }

    public boolean isChunkCompiled(BlockPos pos) {
        ChunkRenderDispatcher.RenderChunk renderChunk = this.viewArea.getRenderChunkAt(pos);
        return renderChunk != null && renderChunk.compiled.get() != ChunkRenderDispatcher.CompiledChunk.UNCOMPILED;
    }

    @Nullable
    public RenderTarget entityTarget() {
        return this.entityTarget;
    }

    @Nullable
    public RenderTarget getTranslucentTarget() {
        return this.translucentTarget;
    }

    @Nullable
    public RenderTarget getItemEntityTarget() {
        return this.itemEntityTarget;
    }

    @Nullable
    public RenderTarget getParticlesTarget() {
        return this.particlesTarget;
    }

    @Nullable
    public RenderTarget getWeatherTarget() {
        return this.weatherTarget;
    }

    @Nullable
    public RenderTarget getCloudsTarget() {
        return this.cloudsTarget;
    }

    @Environment(EnvType.CLIENT)
    static class RenderChunkInfo {
        final ChunkRenderDispatcher.RenderChunk chunk;
        private byte sourceDirections;
        byte directions;
        final int step;

        RenderChunkInfo(ChunkRenderDispatcher.RenderChunk chunk, @Nullable Direction sourceDirection, int step) {
            this.chunk = chunk;
            if (sourceDirection != null) {
                this.addSourceDirection(sourceDirection);
            }

            this.step = step;
        }

        public void setDirections(byte dir, Direction facing) {
            this.directions = (byte)(this.directions | dir | 1 << facing.ordinal());
        }

        public boolean hasDirection(Direction facing) {
            return (this.directions & 1 << facing.ordinal()) > 0;
        }

        public void addSourceDirection(Direction direction) {
            this.sourceDirections = (byte)(this.sourceDirections | this.sourceDirections | 1 << direction.ordinal());
        }

        public boolean hasSourceDirection(int directionIndex) {
            return (this.sourceDirections & 1 << directionIndex) > 0;
        }

        public boolean hasSourceDirections() {
            return this.sourceDirections != 0;
        }

        public boolean isAxisAlignedWith(int x, int y, int z) {
            BlockPos blockPos = this.chunk.getOrigin();
            return x == blockPos.getX() / 16 || z == blockPos.getZ() / 16 || y == blockPos.getY() / 16;
        }

        @Override
        public int hashCode() {
            return this.chunk.getOrigin().hashCode();
        }

        @Override
        public boolean equals(Object other) {
            return !(other instanceof LevelRenderer.RenderChunkInfo renderChunkInfo) ? false : this.chunk.getOrigin().equals(renderChunkInfo.chunk.getOrigin());
        }
    }

    @Environment(EnvType.CLIENT)
    static class RenderChunkStorage {
        public final LevelRenderer.RenderInfoMap renderInfoMap;
        public final LinkedHashSet<LevelRenderer.RenderChunkInfo> renderChunks;

        public RenderChunkStorage(int size) {
            this.renderInfoMap = new LevelRenderer.RenderInfoMap(size);
            this.renderChunks = new LinkedHashSet<>(size);
        }
    }

    @Environment(EnvType.CLIENT)
    static class RenderInfoMap {
        private final LevelRenderer.RenderChunkInfo[] infos;

        RenderInfoMap(int size) {
            this.infos = new LevelRenderer.RenderChunkInfo[size];
        }

        public void put(ChunkRenderDispatcher.RenderChunk renderChunk, LevelRenderer.RenderChunkInfo info) {
            this.infos[renderChunk.index] = info;
        }

        @Nullable
        public LevelRenderer.RenderChunkInfo get(ChunkRenderDispatcher.RenderChunk renderChunk) {
            int i = renderChunk.index;
            return i >= 0 && i < this.infos.length ? this.infos[i] : null;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class TransparencyShaderException extends RuntimeException {
        public TransparencyShaderException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}

