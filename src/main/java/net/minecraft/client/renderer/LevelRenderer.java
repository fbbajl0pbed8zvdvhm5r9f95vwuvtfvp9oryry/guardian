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
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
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
import org.joml.Matrix4fc;
import org.joml.Vector3d;
import org.joml.Vector4f;
import org.slf4j.Logger;
import org.slf4j.Marker;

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
    private final BlockingQueue<ChunkRenderDispatcher.RenderChunk> recentlyCompiledChunks = new LinkedBlockingQueue();
    private final AtomicReference<RenderChunkStorage> renderChunkStorage = new AtomicReference();
    private final ObjectArrayList<RenderChunkInfo> renderChunksInFrustum = new ObjectArrayList(10000);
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
    private final Int2ObjectMap<BlockDestructionProgress> destroyingBlocks = new Int2ObjectOpenHashMap();
    private final Long2ObjectMap<SortedSet<BlockDestructionProgress>> destructionProgress = new Long2ObjectOpenHashMap();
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
    private Vec3 prevCloudColor;
    @Nullable
    private CloudStatus prevCloudsType;
    @Nullable
    private ChunkRenderDispatcher chunkRenderDispatcher;
    private int lastViewDistance;
    private int renderedEntities;
    private int culledEntities;
    private Frustum cullingFrustum;
    private boolean captureFrustum;
    @Nullable
    private Frustum capturedFrustum;
    private final Vector4f[] frustumPoints;
    private final Vector3d frustumPos;
    private double xTransparentOld;
    private double yTransparentOld;
    private double zTransparentOld;
    private boolean needsFullRenderChunkUpdate;
    private final AtomicLong nextFullUpdateMillis;
    private final AtomicBoolean needsFrustumUpdate;
    private int rainSoundTime;
    private final float[] rainSizeX;
    private final float[] rainSizeZ;

    public LevelRenderer(Minecraft minecraft, EntityRenderDispatcher entityRenderDispatcher, BlockEntityRenderDispatcher blockEntityRenderDispatcher, RenderBuffers renderBuffers) {
        this.prevCloudColor = Vec3.ZERO;
        this.lastViewDistance = -1;
        this.frustumPoints = new Vector4f[8];
        this.frustumPos = new Vector3d(0.0, 0.0, 0.0);
        this.needsFullRenderChunkUpdate = true;
        this.nextFullUpdateMillis = new AtomicLong(0L);
        this.needsFrustumUpdate = new AtomicBoolean(false);
        this.rainSizeX = new float[1024];
        this.rainSizeZ = new float[1024];
        this.minecraft = minecraft;
        this.entityRenderDispatcher = entityRenderDispatcher;
        this.blockEntityRenderDispatcher = blockEntityRenderDispatcher;
        this.renderBuffers = renderBuffers;

        for(int i = 0; i < 32; ++i) {
            for(int j = 0; j < 32; ++j) {
                float f = (float)(j - 16);
                float g = (float)(i - 16);
                float h = Mth.sqrt(f * f + g * g);
                this.rainSizeX[i << 5 | j] = -g / h;
                this.rainSizeZ[i << 5 | j] = f / h;
            }
        }

        this.createStars();
        this.createLightSky();
        this.createDarkSky();
    }

    private void renderSnowAndRain(LightTexture lightTexture, float f, double d, double e, double g) {
        float h = this.minecraft.level.getRainLevel(f);
        if (!(h <= 0.0F)) {
            lightTexture.turnOnLightLayer();
            Level level = this.minecraft.level;
            int i = Mth.floor(d);
            int j = Mth.floor(e);
            int k = Mth.floor(g);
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
            float n = (float)this.ticks + f;
            RenderSystem.setShader(GameRenderer::getParticleShader);
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for(int o = k - l; o <= k + l; ++o) {
                for(int p = i - l; p <= i + l; ++p) {
                    int q = (o - k + 16) * 32 + p - i + 16;
                    double r = (double)this.rainSizeX[q] * 0.5;
                    double s = (double)this.rainSizeZ[q] * 0.5;
                    mutableBlockPos.set((double)p, e, (double)o);
                    Biome biome = (Biome)level.getBiome(mutableBlockPos).value();
                    if (biome.hasPrecipitation()) {
                        int t = level.getHeight(Heightmap.Types.MOTION_BLOCKING, p, o);
                        int u = j - l;
                        int v = j + l;
                        if (u < t) {
                            u = t;
                        }

                        if (v < t) {
                            v = t;
                        }

                        int w = t;
                        if (t < j) {
                            w = j;
                        }

                        if (u != v) {
                            RandomSource randomSource = RandomSource.create((long)(p * p * 3121 + p * 45238971 ^ o * o * 418711 + o * 13761));
                            mutableBlockPos.set(p, u, o);
                            Biome.Precipitation precipitation = biome.getPrecipitationAt(mutableBlockPos);
                            float fb;
                            float jb;
                            if (precipitation == Biome.Precipitation.RAIN) {
                                if (m != 0) {
                                    if (m >= 0) {
                                        tesselator.end();
                                    }

                                    m = 0;
                                    RenderSystem.setShaderTexture(0, RAIN_LOCATION);
                                    bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
                                }

                                int x = this.ticks + p * p * 3121 + p * 45238971 + o * o * 418711 + o * 13761 & 31;
                                fb = -((float)x + f) / 32.0F * (3.0F + randomSource.nextFloat());
                                double z = (double)p + 0.5 - d;
                                double ab = (double)o + 0.5 - g;
                                float bb = (float)Math.sqrt(z * z + ab * ab) / (float)l;
                                jb = ((1.0F - bb * bb) * 0.5F + 0.5F) * h;
                                mutableBlockPos.set(p, w, o);
                                int db = getLightColor(level, mutableBlockPos);
                                bufferBuilder.vertex((double)p - d - r + 0.5, (double)v - e, (double)o - g - s + 0.5).uv(0.0F, (float)u * 0.25F + fb).color(1.0F, 1.0F, 1.0F, jb).uv2(db).endVertex();
                                bufferBuilder.vertex((double)p - d + r + 0.5, (double)v - e, (double)o - g + s + 0.5).uv(1.0F, (float)u * 0.25F + fb).color(1.0F, 1.0F, 1.0F, jb).uv2(db).endVertex();
                                bufferBuilder.vertex((double)p - d + r + 0.5, (double)u - e, (double)o - g + s + 0.5).uv(1.0F, (float)v * 0.25F + fb).color(1.0F, 1.0F, 1.0F, jb).uv2(db).endVertex();
                                bufferBuilder.vertex((double)p - d - r + 0.5, (double)u - e, (double)o - g - s + 0.5).uv(0.0F, (float)v * 0.25F + fb).color(1.0F, 1.0F, 1.0F, jb).uv2(db).endVertex();
                            } else if (precipitation == Biome.Precipitation.SNOW) {
                                if (m != 1) {
                                    if (m >= 0) {
                                        tesselator.end();
                                    }

                                    m = 1;
                                    RenderSystem.setShaderTexture(0, SNOW_LOCATION);
                                    bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
                                }

                                float eb = -((float)(this.ticks & 511) + f) / 512.0F;
                                fb = (float)(randomSource.nextDouble() + (double)n * 0.01 * (double)((float)randomSource.nextGaussian()));
                                float gb = (float)(randomSource.nextDouble() + (double)(n * (float)randomSource.nextGaussian()) * 0.001);
                                double hb = (double)p + 0.5 - d;
                                double ib = (double)o + 0.5 - g;
                                jb = (float)Math.sqrt(hb * hb + ib * ib) / (float)l;
                                float kb = ((1.0F - jb * jb) * 0.3F + 0.5F) * h;
                                mutableBlockPos.set(p, w, o);
                                int lb = getLightColor(level, mutableBlockPos);
                                int mb = lb >> 16 & '\uffff';
                                int nb = lb & '\uffff';
                                int ob = (mb * 3 + 240) / 4;
                                int pb = (nb * 3 + 240) / 4;
                                bufferBuilder.vertex((double)p - d - r + 0.5, (double)v - e, (double)o - g - s + 0.5).uv(0.0F + fb, (float)u * 0.25F + eb + gb).color(1.0F, 1.0F, 1.0F, kb).uv2(pb, ob).endVertex();
                                bufferBuilder.vertex((double)p - d + r + 0.5, (double)v - e, (double)o - g + s + 0.5).uv(1.0F + fb, (float)u * 0.25F + eb + gb).color(1.0F, 1.0F, 1.0F, kb).uv2(pb, ob).endVertex();
                                bufferBuilder.vertex((double)p - d + r + 0.5, (double)u - e, (double)o - g + s + 0.5).uv(1.0F + fb, (float)v * 0.25F + eb + gb).color(1.0F, 1.0F, 1.0F, kb).uv2(pb, ob).endVertex();
                                bufferBuilder.vertex((double)p - d - r + 0.5, (double)u - e, (double)o - g - s + 0.5).uv(0.0F + fb, (float)v * 0.25F + eb + gb).color(1.0F, 1.0F, 1.0F, kb).uv2(pb, ob).endVertex();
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
            RandomSource randomSource = RandomSource.create((long)this.ticks * 312987231L);
            LevelReader levelReader = this.minecraft.level;
            BlockPos blockPos = BlockPos.containing(camera.getPosition());
            BlockPos blockPos2 = null;
            int i = (int)(100.0F * f * f) / (this.minecraft.options.particles().get() == ParticleStatus.DECREASED ? 2 : 1);

            for(int j = 0; j < i; ++j) {
                int k = randomSource.nextInt(21) - 10;
                int l = randomSource.nextInt(21) - 10;
                BlockPos blockPos3 = levelReader.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPos.offset(k, 0, l));
                if (blockPos3.getY() > levelReader.getMinBuildHeight() && blockPos3.getY() <= blockPos.getY() + 10 && blockPos3.getY() >= blockPos.getY() - 10) {
                    Biome biome = (Biome)levelReader.getBiome(blockPos3).value();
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
                        double h = (double)fluidState.getHeight(levelReader, blockPos2);
                        double m = Math.max(g, h);
                        ParticleOptions particleOptions = !fluidState.is(FluidTags.LAVA) && !blockState.is(Blocks.MAGMA_BLOCK) && !CampfireBlock.isLitCampfire(blockState) ? ParticleTypes.RAIN : ParticleTypes.SMOKE;
                        this.minecraft.level.addParticle(particleOptions, (double)blockPos2.getX() + d, (double)blockPos2.getY() + m, (double)blockPos2.getZ() + e, 0.0, 0.0, 0.0);
                    }
                }
            }

            if (blockPos2 != null && randomSource.nextInt(3) < this.rainSoundTime++) {
                this.rainSoundTime = 0;
                if (blockPos2.getY() > blockPos.getY() + 1 && levelReader.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPos).getY() > Mth.floor((float)blockPos.getY())) {
                    this.minecraft.level.playLocalSound(blockPos2, SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER, 0.1F, 0.5F, false);
                } else {
                    this.minecraft.level.playLocalSound(blockPos2, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.2F, 1.0F, false);
                }
            }

        }
    }

    public void close() {
        if (this.entityEffect != null) {
            this.entityEffect.close();
        }

        if (this.transparencyChain != null) {
            this.transparencyChain.close();
        }

    }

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
            this.entityEffect = new PostChain(this.minecraft.getTextureManager(), this.minecraft.getResourceManager(), this.minecraft.getMainRenderTarget(), resourceLocation);
            this.entityEffect.resize(this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight());
            this.entityTarget = this.entityEffect.getTempTarget("final");
        } catch (IOException var3) {
            LOGGER.warn((String)"Failed to load shader: {}", (Object)resourceLocation, (Object)var3);
            this.entityEffect = null;
            this.entityTarget = null;
        } catch (JsonSyntaxException var4) {
            LOGGER.warn((String)"Failed to parse shader: {}", (Object)resourceLocation, (Object)var4);
            this.entityEffect = null;
            this.entityTarget = null;
        }

    }

    private void initTransparency() {
        this.deinitTransparency();
        ResourceLocation resourceLocation = new ResourceLocation("shaders/post/transparency.json");

        try {
            PostChain postChain = new PostChain(this.minecraft.getTextureManager(), this.minecraft.getResourceManager(), this.minecraft.getMainRenderTarget(), resourceLocation);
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
        } catch (Exception var8) {
            String string = var8 instanceof JsonSyntaxException ? "parse" : "load";
            String string2 = "Failed to " + string + " shader: " + resourceLocation;
            TransparencyShaderException transparencyShaderException = new TransparencyShaderException(string2, var8);
            if (this.minecraft.getResourcePackRepository().getSelectedIds().size() > 1) {
                Component component = (Component)this.minecraft.getResourceManager().listPacks().findFirst().map((packResources) -> {
                    return Component.literal(packResources.packId());
                }).orElse((Object)null);
                this.minecraft.options.graphicsMode().set(GraphicsStatus.FANCY);
                this.minecraft.clearResourcePacksOnError(transparencyShaderException, component);
            } else {
                CrashReport crashReport = this.minecraft.fillReport(new CrashReport(string2, transparencyShaderException));
                this.minecraft.options.graphicsMode().set(GraphicsStatus.FANCY);
                this.minecraft.options.save();
                LOGGER.error((Marker)LogUtils.FATAL_MARKER, (String)string2, (Throwable)transparencyShaderException);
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
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE);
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

    private static BufferBuilder.RenderedBuffer buildSkyDisc(BufferBuilder bufferBuilder, float f) {
        float g = Math.signum(f) * 512.0F;
        float h = 512.0F;
        RenderSystem.setShader(GameRenderer::getPositionShader);
        bufferBuilder.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
        bufferBuilder.vertex(0.0, (double)f, 0.0).endVertex();

        for(int i = -180; i <= 180; i += 45) {
            bufferBuilder.vertex((double)(g * Mth.cos((float)i * 0.017453292F)), (double)f, (double)(512.0F * Mth.sin((float)i * 0.017453292F))).endVertex();
        }

        return bufferBuilder.end();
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

    private BufferBuilder.RenderedBuffer drawStars(BufferBuilder bufferBuilder) {
        RandomSource randomSource = RandomSource.create(10842L);
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);

        for(int i = 0; i < 1500; ++i) {
            double d = (double)(randomSource.nextFloat() * 2.0F - 1.0F);
            double e = (double)(randomSource.nextFloat() * 2.0F - 1.0F);
            double f = (double)(randomSource.nextFloat() * 2.0F - 1.0F);
            double g = (double)(0.15F + randomSource.nextFloat() * 0.1F);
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

                for(int v = 0; v < 4; ++v) {
                    double w = 0.0;
                    double x = (double)((v & 2) - 1) * g;
                    double y = (double)((v + 1 & 2) - 1) * g;
                    double z = 0.0;
                    double ab = x * u - y * t;
                    double bb = y * u + x * t;
                    double db = ab * q + 0.0 * r;
                    double eb = 0.0 * q - ab * r;
                    double fb = eb * n - bb * o;
                    double hb = bb * n + eb * o;
                    bufferBuilder.vertex(j + fb, k + db, l + hb).endVertex();
                }
            }
        }

        return bufferBuilder.end();
    }

    public void setLevel(@Nullable ClientLevel clientLevel) {
        this.lastCameraX = Double.MIN_VALUE;
        this.lastCameraY = Double.MIN_VALUE;
        this.lastCameraZ = Double.MIN_VALUE;
        this.lastCameraChunkX = Integer.MIN_VALUE;
        this.lastCameraChunkY = Integer.MIN_VALUE;
        this.lastCameraChunkZ = Integer.MIN_VALUE;
        this.entityRenderDispatcher.setLevel(clientLevel);
        this.level = clientLevel;
        if (clientLevel != null) {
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
            this.renderChunkStorage.set((Object)null);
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

    public void allChanged() {
        if (this.level != null) {
            this.graphicsChanged();
            this.level.clearTintCaches();
            if (this.chunkRenderDispatcher == null) {
                this.chunkRenderDispatcher = new ChunkRenderDispatcher(this.level, this, Util.backgroundExecutor(), this.minecraft.is64Bit(), this.renderBuffers.fixedBufferPack());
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
            synchronized(this.globalBlockEntities) {
                this.globalBlockEntities.clear();
            }

            this.viewArea = new ViewArea(this.chunkRenderDispatcher, this.level, this.minecraft.options.getEffectiveRenderDistance(), this);
            if (this.lastFullRenderChunkUpdate != null) {
                try {
                    this.lastFullRenderChunkUpdate.get();
                    this.lastFullRenderChunkUpdate = null;
                } catch (Exception var3) {
                    LOGGER.warn((String)"Full update failed", (Throwable)var3);
                }
            }

            this.renderChunkStorage.set(new RenderChunkStorage(this.viewArea.chunks.length));
            this.renderChunksInFrustum.clear();
            Entity entity = this.minecraft.getCameraEntity();
            if (entity != null) {
                this.viewArea.repositionCamera(entity.getX(), entity.getZ());
            }

        }
    }

    public void resize(int i, int j) {
        this.needsUpdate();
        if (this.entityEffect != null) {
            this.entityEffect.resize(i, j);
        }

        if (this.transparencyChain != null) {
            this.transparencyChain.resize(i, j);
        }

    }

    public String getChunkStatistics() {
        int i = this.viewArea.chunks.length;
        int j = this.countRenderedChunks();
        return String.format(Locale.ROOT, "C: %d/%d %sD: %d, %s", j, i, this.minecraft.smartCull ? "(s) " : "", this.lastViewDistance, this.chunkRenderDispatcher == null ? "null" : this.chunkRenderDispatcher.getStats());
    }

    public ChunkRenderDispatcher getChunkRenderDispatcher() {
        return this.chunkRenderDispatcher;
    }

    public double getTotalChunks() {
        return (double)this.viewArea.chunks.length;
    }

    public double getLastViewDistance() {
        return (double)this.lastViewDistance;
    }

    public int countRenderedChunks() {
        int i = 0;
        ObjectListIterator var2 = this.renderChunksInFrustum.iterator();

        while(var2.hasNext()) {
            RenderChunkInfo renderChunkInfo = (RenderChunkInfo)var2.next();
            if (!renderChunkInfo.chunk.getCompiledChunk().hasNoRenderableLayers()) {
                ++i;
            }
        }

        return i;
    }

    public String getEntityStatistics() {
        int var10000 = this.renderedEntities;
        return "E: " + var10000 + "/" + this.level.getEntityCount() + ", B: " + this.culledEntities + ", SD: " + this.level.getServerSimulationDistance();
    }

    private void setupRender(Camera camera, Frustum frustum, boolean bl, boolean bl2) {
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
        this.nextFullUpdateMillis.updateAndGet((lx) -> {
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
        boolean bl3 = this.minecraft.smartCull;
        if (bl2 && this.level.getBlockState(blockPos).isSolidRender(this.level, blockPos)) {
            bl3 = false;
        }

        if (!bl) {
            if (this.needsFullRenderChunkUpdate && (this.lastFullRenderChunkUpdate == null || this.lastFullRenderChunkUpdate.isDone())) {
                this.minecraft.getProfiler().push("full_update_schedule");
                this.needsFullRenderChunkUpdate = false;
                this.lastFullRenderChunkUpdate = Util.backgroundExecutor().submit(() -> {
                    Queue<RenderChunkInfo> queue = Queues.newArrayDeque();
                    this.initializeQueueForFullUpdate(camera, queue);
                    RenderChunkStorage renderChunkStorage = new RenderChunkStorage(this.viewArea.chunks.length);
                    this.updateRenderChunks(renderChunkStorage.renderChunks, renderChunkStorage.renderInfoMap, vec3, queue, bl3);
                    this.renderChunkStorage.set(renderChunkStorage);
                    this.needsFrustumUpdate.set(true);
                });
                this.minecraft.getProfiler().pop();
            }

            RenderChunkStorage renderChunkStorage = (RenderChunkStorage)this.renderChunkStorage.get();
            if (!this.recentlyCompiledChunks.isEmpty()) {
                this.minecraft.getProfiler().push("partial_update");
                Queue<RenderChunkInfo> queue = Queues.newArrayDeque();

                while(!this.recentlyCompiledChunks.isEmpty()) {
                    ChunkRenderDispatcher.RenderChunk renderChunk = (ChunkRenderDispatcher.RenderChunk)this.recentlyCompiledChunks.poll();
                    RenderChunkInfo renderChunkInfo = renderChunkStorage.renderInfoMap.get(renderChunk);
                    if (renderChunkInfo != null && renderChunkInfo.chunk == renderChunk) {
                        queue.add(renderChunkInfo);
                    }
                }

                this.updateRenderChunks(renderChunkStorage.renderChunks, renderChunkStorage.renderInfoMap, vec3, queue, bl3);
                this.needsFrustumUpdate.set(true);
                this.minecraft.getProfiler().pop();
            }

            double m = Math.floor((double)(camera.getXRot() / 2.0F));
            double n = Math.floor((double)(camera.getYRot() / 2.0F));
            if (this.needsFrustumUpdate.compareAndSet(true, false) || m != this.prevCamRotX || n != this.prevCamRotY) {
                this.applyFrustum((new Frustum(frustum)).offsetToFullyIncludeCameraCube(8));
                this.prevCamRotX = m;
                this.prevCamRotY = n;
            }
        }

        this.minecraft.getProfiler().pop();
    }

    private void applyFrustum(Frustum frustum) {
        if (!Minecraft.getInstance().isSameThread()) {
            throw new IllegalStateException("applyFrustum called from wrong thread: " + Thread.currentThread().getName());
        } else {
            this.minecraft.getProfiler().push("apply_frustum");
            this.renderChunksInFrustum.clear();
            Iterator var2 = ((RenderChunkStorage)this.renderChunkStorage.get()).renderChunks.iterator();

            while(var2.hasNext()) {
                RenderChunkInfo renderChunkInfo = (RenderChunkInfo)var2.next();
                if (frustum.isVisible(renderChunkInfo.chunk.getBoundingBox())) {
                    this.renderChunksInFrustum.add(renderChunkInfo);
                }
            }

            this.minecraft.getProfiler().pop();
        }
    }

    private void initializeQueueForFullUpdate(Camera camera, Queue<RenderChunkInfo> queue) {
        int i = true;
        Vec3 vec3 = camera.getPosition();
        BlockPos blockPos = camera.getBlockPosition();
        ChunkRenderDispatcher.RenderChunk renderChunk = this.viewArea.getRenderChunkAt(blockPos);
        if (renderChunk == null) {
            boolean bl = blockPos.getY() > this.level.getMinBuildHeight();
            int j = bl ? this.level.getMaxBuildHeight() - 8 : this.level.getMinBuildHeight() + 8;
            int k = Mth.floor(vec3.x / 16.0) * 16;
            int l = Mth.floor(vec3.z / 16.0) * 16;
            List<RenderChunkInfo> list = Lists.newArrayList();

            for(int m = -this.lastViewDistance; m <= this.lastViewDistance; ++m) {
                for(int n = -this.lastViewDistance; n <= this.lastViewDistance; ++n) {
                    ChunkRenderDispatcher.RenderChunk renderChunk2 = this.viewArea.getRenderChunkAt(new BlockPos(k + SectionPos.sectionToBlockCoord(m, 8), j, l + SectionPos.sectionToBlockCoord(n, 8)));
                    if (renderChunk2 != null) {
                        list.add(new RenderChunkInfo(renderChunk2, (Direction)null, 0));
                    }
                }
            }

            list.sort(Comparator.comparingDouble((renderChunkInfo) -> {
                return blockPos.distSqr(renderChunkInfo.chunk.getOrigin().offset(8, 8, 8));
            }));
            queue.addAll(list);
        } else {
            queue.add(new RenderChunkInfo(renderChunk, (Direction)null, 0));
        }

    }

    public void addRecentlyCompiledChunk(ChunkRenderDispatcher.RenderChunk renderChunk) {
        this.recentlyCompiledChunks.add(renderChunk);
    }

    private void updateRenderChunks(LinkedHashSet<RenderChunkInfo> linkedHashSet, RenderInfoMap renderInfoMap, Vec3 vec3, Queue<RenderChunkInfo> queue, boolean bl) {
        int i = true;
        BlockPos blockPos = new BlockPos(Mth.floor(vec3.x / 16.0) * 16, Mth.floor(vec3.y / 16.0) * 16, Mth.floor(vec3.z / 16.0) * 16);
        BlockPos blockPos2 = blockPos.offset(8, 8, 8);
        Entity.setViewScale(Mth.clamp((double)this.minecraft.options.getEffectiveRenderDistance() / 8.0, 1.0, 2.5) * (Double)this.minecraft.options.entityDistanceScaling().get());

        while(!queue.isEmpty()) {
            RenderChunkInfo renderChunkInfo = (RenderChunkInfo)queue.poll();
            ChunkRenderDispatcher.RenderChunk renderChunk = renderChunkInfo.chunk;
            linkedHashSet.add(renderChunkInfo);
            boolean bl2 = Math.abs(renderChunk.getOrigin().getX() - blockPos.getX()) > 60 || Math.abs(renderChunk.getOrigin().getY() - blockPos.getY()) > 60 || Math.abs(renderChunk.getOrigin().getZ() - blockPos.getZ()) > 60;
            Direction[] var12 = DIRECTIONS;
            int var13 = var12.length;

            for(int var14 = 0; var14 < var13; ++var14) {
                Direction direction = var12[var14];
                ChunkRenderDispatcher.RenderChunk renderChunk2 = this.getRelativeFrom(blockPos, renderChunk, direction);
                if (renderChunk2 != null && (!bl || !renderChunkInfo.hasDirection(direction.getOpposite()))) {
                    if (bl && renderChunkInfo.hasSourceDirections()) {
                        ChunkRenderDispatcher.CompiledChunk compiledChunk = renderChunk.getCompiledChunk();
                        boolean bl3 = false;

                        for(int j = 0; j < DIRECTIONS.length; ++j) {
                            if (renderChunkInfo.hasSourceDirection(j) && compiledChunk.facesCanSeeEachother(DIRECTIONS[j].getOpposite(), direction)) {
                                bl3 = true;
                                break;
                            }
                        }

                        if (!bl3) {
                            continue;
                        }
                    }

                    if (bl && bl2) {
                        byte var10001;
                        BlockPos blockPos3;
                        label126: {
                            label125: {
                                blockPos3 = renderChunk2.getOrigin();
                                if (direction.getAxis() == Direction.Axis.X) {
                                    if (blockPos2.getX() <= blockPos3.getX()) {
                                        break label125;
                                    }
                                } else if (blockPos2.getX() >= blockPos3.getX()) {
                                    break label125;
                                }

                                var10001 = 16;
                                break label126;
                            }

                            var10001 = 0;
                        }

                        byte var10002;
                        label118: {
                            label117: {
                                if (direction.getAxis() == Direction.Axis.Y) {
                                    if (blockPos2.getY() > blockPos3.getY()) {
                                        break label117;
                                    }
                                } else if (blockPos2.getY() < blockPos3.getY()) {
                                    break label117;
                                }

                                var10002 = 0;
                                break label118;
                            }

                            var10002 = 16;
                        }

                        byte var10003;
                        label110: {
                            label109: {
                                if (direction.getAxis() == Direction.Axis.Z) {
                                    if (blockPos2.getZ() > blockPos3.getZ()) {
                                        break label109;
                                    }
                                } else if (blockPos2.getZ() < blockPos3.getZ()) {
                                    break label109;
                                }

                                var10003 = 0;
                                break label110;
                            }

                            var10003 = 16;
                        }

                        BlockPos blockPos4 = blockPos3.offset(var10001, var10002, var10003);
                        Vec3 vec32 = new Vec3((double)blockPos4.getX(), (double)blockPos4.getY(), (double)blockPos4.getZ());
                        Vec3 vec33 = vec3.subtract(vec32).normalize().scale(CEILED_SECTION_DIAGONAL);
                        boolean bl4 = true;

                        label101: {
                            ChunkRenderDispatcher.RenderChunk renderChunk3;
                            do {
                                if (!(vec3.subtract(vec32).lengthSqr() > 3600.0)) {
                                    break label101;
                                }

                                vec32 = vec32.add(vec33);
                                if (vec32.y > (double)this.level.getMaxBuildHeight() || vec32.y < (double)this.level.getMinBuildHeight()) {
                                    break label101;
                                }

                                renderChunk3 = this.viewArea.getRenderChunkAt(BlockPos.containing(vec32.x, vec32.y, vec32.z));
                            } while(renderChunk3 != null && renderInfoMap.get(renderChunk3) != null);

                            bl4 = false;
                        }

                        if (!bl4) {
                            continue;
                        }
                    }

                    RenderChunkInfo renderChunkInfo2 = renderInfoMap.get(renderChunk2);
                    if (renderChunkInfo2 != null) {
                        renderChunkInfo2.addSourceDirection(direction);
                    } else if (!renderChunk2.hasAllNeighbors()) {
                        if (!this.closeToBorder(blockPos, renderChunk)) {
                            this.nextFullUpdateMillis.set(System.currentTimeMillis() + 500L);
                        }
                    } else {
                        RenderChunkInfo renderChunkInfo3 = new RenderChunkInfo(renderChunk2, direction, renderChunkInfo.step + 1);
                        renderChunkInfo3.setDirections(renderChunkInfo.directions, direction);
                        queue.add(renderChunkInfo3);
                        renderInfoMap.put(renderChunk2, renderChunkInfo3);
                    }
                }
            }
        }

    }

    @Nullable
    private ChunkRenderDispatcher.RenderChunk getRelativeFrom(BlockPos blockPos, ChunkRenderDispatcher.RenderChunk renderChunk, Direction direction) {
        BlockPos blockPos2 = renderChunk.getRelativeOrigin(direction);
        if (Mth.abs(blockPos.getX() - blockPos2.getX()) > this.lastViewDistance * 16) {
            return null;
        } else if (Mth.abs(blockPos.getY() - blockPos2.getY()) <= this.lastViewDistance * 16 && blockPos2.getY() >= this.level.getMinBuildHeight() && blockPos2.getY() < this.level.getMaxBuildHeight()) {
            return Mth.abs(blockPos.getZ() - blockPos2.getZ()) > this.lastViewDistance * 16 ? null : this.viewArea.getRenderChunkAt(blockPos2);
        } else {
            return null;
        }
    }

    private boolean closeToBorder(BlockPos blockPos, ChunkRenderDispatcher.RenderChunk renderChunk) {
        int i = SectionPos.blockToSectionCoord(blockPos.getX());
        int j = SectionPos.blockToSectionCoord(blockPos.getZ());
        BlockPos blockPos2 = renderChunk.getOrigin();
        int k = SectionPos.blockToSectionCoord(blockPos2.getX());
        int l = SectionPos.blockToSectionCoord(blockPos2.getZ());
        return !ChunkMap.isChunkInRange(k, l, i, j, this.lastViewDistance - 3);
    }

    private void captureFrustum(Matrix4f matrix4f, Matrix4f matrix4f2, double d, double e, double f, Frustum frustum) {
        this.capturedFrustum = frustum;
        Matrix4f matrix4f3 = new Matrix4f(matrix4f2);
        matrix4f3.mul((Matrix4fc)matrix4f);
        matrix4f3.invert();
        this.frustumPos.x = d;
        this.frustumPos.y = e;
        this.frustumPos.z = f;
        this.frustumPoints[0] = new Vector4f(-1.0F, -1.0F, -1.0F, 1.0F);
        this.frustumPoints[1] = new Vector4f(1.0F, -1.0F, -1.0F, 1.0F);
        this.frustumPoints[2] = new Vector4f(1.0F, 1.0F, -1.0F, 1.0F);
        this.frustumPoints[3] = new Vector4f(-1.0F, 1.0F, -1.0F, 1.0F);
        this.frustumPoints[4] = new Vector4f(-1.0F, -1.0F, 1.0F, 1.0F);
        this.frustumPoints[5] = new Vector4f(1.0F, -1.0F, 1.0F, 1.0F);
        this.frustumPoints[6] = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.frustumPoints[7] = new Vector4f(-1.0F, 1.0F, 1.0F, 1.0F);

        for(int i = 0; i < 8; ++i) {
            matrix4f3.transform(this.frustumPoints[i]);
            this.frustumPoints[i].div(this.frustumPoints[i].w());
        }

    }

    public void prepareCullFrustum(PoseStack poseStack, Vec3 vec3, Matrix4f matrix4f) {
        Matrix4f matrix4f2 = poseStack.last().pose();
        double d = vec3.x();
        double e = vec3.y();
        double f = vec3.z();
        this.cullingFrustum = new Frustum(matrix4f2, matrix4f);
        this.cullingFrustum.prepare(d, e, f);
    }

    public void renderLevel(PoseStack poseStack, float f, long l, boolean bl, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f matrix4f) {
        RenderSystem.setShaderGameTime(this.level.getGameTime(), f);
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
        double g = vec3.z();
        Matrix4f matrix4f2 = poseStack.last().pose();
        profilerFiller.popPush("culling");
        boolean bl2 = this.capturedFrustum != null;
        Frustum frustum2;
        if (bl2) {
            frustum2 = this.capturedFrustum;
            frustum2.prepare(this.frustumPos.x, this.frustumPos.y, this.frustumPos.z);
        } else {
            frustum2 = this.cullingFrustum;
        }

        this.minecraft.getProfiler().popPush("captureFrustum");
        if (this.captureFrustum) {
            this.captureFrustum(matrix4f2, matrix4f, vec3.x, vec3.y, vec3.z, bl2 ? new Frustum(matrix4f2, matrix4f) : frustum2);
            this.captureFrustum = false;
        }

        profilerFiller.popPush("clear");
        FogRenderer.setupColor(camera, f, this.minecraft.level, this.minecraft.options.getEffectiveRenderDistance(), gameRenderer.getDarkenWorldAmount(f));
        FogRenderer.levelFogColor();
        RenderSystem.clear(16640, Minecraft.ON_OSX);
        float h = gameRenderer.getRenderDistance();
        boolean bl3 = this.minecraft.level.effects().isFoggyAt(Mth.floor(d), Mth.floor(e)) || this.minecraft.gui.getBossOverlay().shouldCreateWorldFog();
        profilerFiller.popPush("sky");
        RenderSystem.setShader(GameRenderer::getPositionShader);
        this.renderSky(poseStack, matrix4f, f, camera, bl3, () -> {
            FogRenderer.setupFog(camera, FogRenderer.FogMode.FOG_SKY, h, bl3, f);
        });
        profilerFiller.popPush("fog");
        FogRenderer.setupFog(camera, FogRenderer.FogMode.FOG_TERRAIN, Math.max(h, 32.0F), bl3, f);
        profilerFiller.popPush("terrain_setup");
        this.setupRender(camera, frustum2, bl2, this.minecraft.player.isSpectator());
        profilerFiller.popPush("compilechunks");
        this.compileChunks(camera);
        profilerFiller.popPush("terrain");
        this.renderChunkLayer(RenderType.solid(), poseStack, d, e, g, matrix4f);
        this.renderChunkLayer(RenderType.cutoutMipped(), poseStack, d, e, g, matrix4f);
        this.renderChunkLayer(RenderType.cutout(), poseStack, d, e, g, matrix4f);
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

        boolean bl4 = false;
        MultiBufferSource.BufferSource bufferSource = this.renderBuffers.bufferSource();
        Iterator var25 = this.level.entitiesForRendering().iterator();

        while(true) {
            Entity entity;
            do {
                BlockPos blockPos4;
                do {
                    do {
                        do {
                            if (!var25.hasNext()) {
                                bufferSource.endLastBatch();
                                this.checkPoseStack(poseStack);
                                bufferSource.endBatch(RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS));
                                bufferSource.endBatch(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
                                bufferSource.endBatch(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
                                bufferSource.endBatch(RenderType.entitySmoothCutout(TextureAtlas.LOCATION_BLOCKS));
                                profilerFiller.popPush("blockentities");
                                ObjectListIterator var39 = this.renderChunksInFrustum.iterator();

                                while(true) {
                                    List list;
                                    do {
                                        if (!var39.hasNext()) {
                                            synchronized(this.globalBlockEntities) {
                                                Iterator var43 = this.globalBlockEntities.iterator();

                                                while(var43.hasNext()) {
                                                    BlockEntity blockEntity2 = (BlockEntity)var43.next();
                                                    BlockPos blockPos3 = blockEntity2.getBlockPos();
                                                    poseStack.pushPose();
                                                    poseStack.translate((double)blockPos3.getX() - d, (double)blockPos3.getY() - e, (double)blockPos3.getZ() - g);
                                                    this.blockEntityRenderDispatcher.render(blockEntity2, f, poseStack, bufferSource);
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
                                            if (bl4) {
                                                this.entityEffect.process(f);
                                                this.minecraft.getMainRenderTarget().bindWrite(false);
                                            }

                                            profilerFiller.popPush("destroyProgress");
                                            ObjectIterator var40 = this.destructionProgress.long2ObjectEntrySet().iterator();

                                            while(var40.hasNext()) {
                                                Long2ObjectMap.Entry<SortedSet<BlockDestructionProgress>> entry = (Long2ObjectMap.Entry)var40.next();
                                                blockPos4 = BlockPos.of(entry.getLongKey());
                                                double k = (double)blockPos4.getX() - d;
                                                double m = (double)blockPos4.getY() - e;
                                                double n = (double)blockPos4.getZ() - g;
                                                if (!(k * k + m * m + n * n > 1024.0)) {
                                                    SortedSet<BlockDestructionProgress> sortedSet2 = (SortedSet)entry.getValue();
                                                    if (sortedSet2 != null && !sortedSet2.isEmpty()) {
                                                        int o = ((BlockDestructionProgress)sortedSet2.last()).getProgress();
                                                        poseStack.pushPose();
                                                        poseStack.translate((double)blockPos4.getX() - d, (double)blockPos4.getY() - e, (double)blockPos4.getZ() - g);
                                                        PoseStack.Pose pose2 = poseStack.last();
                                                        VertexConsumer vertexConsumer2 = new SheetedDecalTextureGenerator(this.renderBuffers.crumblingBufferSource().getBuffer((RenderType)ModelBakery.DESTROY_TYPES.get(o)), pose2.pose(), pose2.normal(), 1.0F);
                                                        this.minecraft.getBlockRenderer().renderBreakingTexture(this.level.getBlockState(blockPos4), blockPos4, this.level, poseStack, vertexConsumer2);
                                                        poseStack.popPose();
                                                    }
                                                }
                                            }

                                            this.checkPoseStack(poseStack);
                                            HitResult hitResult = this.minecraft.hitResult;
                                            if (bl && hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
                                                profilerFiller.popPush("outline");
                                                BlockPos blockPos5 = ((BlockHitResult)hitResult).getBlockPos();
                                                BlockState blockState = this.level.getBlockState(blockPos5);
                                                if (!blockState.isAir() && this.level.getWorldBorder().isWithinBounds(blockPos5)) {
                                                    VertexConsumer vertexConsumer3 = bufferSource.getBuffer(RenderType.lines());
                                                    this.renderHitOutline(poseStack, vertexConsumer3, camera.getEntity(), d, e, g, blockPos5, blockState);
                                                }
                                            }

                                            this.minecraft.debugRenderer.render(poseStack, bufferSource, d, e, g);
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
                                                this.renderChunkLayer(RenderType.translucent(), poseStack, d, e, g, matrix4f);
                                                profilerFiller.popPush("string");
                                                this.renderChunkLayer(RenderType.tripwire(), poseStack, d, e, g, matrix4f);
                                                this.particlesTarget.clear(Minecraft.ON_OSX);
                                                this.particlesTarget.copyDepthFrom(this.minecraft.getMainRenderTarget());
                                                RenderStateShard.PARTICLES_TARGET.setupRenderState();
                                                profilerFiller.popPush("particles");
                                                this.minecraft.particleEngine.render(poseStack, bufferSource, lightTexture, camera, f);
                                                RenderStateShard.PARTICLES_TARGET.clearRenderState();
                                            } else {
                                                profilerFiller.popPush("translucent");
                                                if (this.translucentTarget != null) {
                                                    this.translucentTarget.clear(Minecraft.ON_OSX);
                                                }

                                                this.renderChunkLayer(RenderType.translucent(), poseStack, d, e, g, matrix4f);
                                                bufferSource.endBatch(RenderType.lines());
                                                bufferSource.endBatch();
                                                profilerFiller.popPush("string");
                                                this.renderChunkLayer(RenderType.tripwire(), poseStack, d, e, g, matrix4f);
                                                profilerFiller.popPush("particles");
                                                this.minecraft.particleEngine.render(poseStack, bufferSource, lightTexture, camera, f);
                                            }

                                            poseStack2.pushPose();
                                            poseStack2.mulPoseMatrix(poseStack.last().pose());
                                            RenderSystem.applyModelViewMatrix();
                                            if (this.minecraft.options.getCloudsType() != CloudStatus.OFF) {
                                                if (this.transparencyChain != null) {
                                                    this.cloudsTarget.clear(Minecraft.ON_OSX);
                                                    RenderStateShard.CLOUDS_TARGET.setupRenderState();
                                                    profilerFiller.popPush("clouds");
                                                    this.renderClouds(poseStack, matrix4f, f, d, e, g);
                                                    RenderStateShard.CLOUDS_TARGET.clearRenderState();
                                                } else {
                                                    profilerFiller.popPush("clouds");
                                                    RenderSystem.setShader(GameRenderer::getPositionTexColorNormalShader);
                                                    this.renderClouds(poseStack, matrix4f, f, d, e, g);
                                                }
                                            }

                                            if (this.transparencyChain != null) {
                                                RenderStateShard.WEATHER_TARGET.setupRenderState();
                                                profilerFiller.popPush("weather");
                                                this.renderSnowAndRain(lightTexture, f, d, e, g);
                                                this.renderWorldBorder(camera);
                                                RenderStateShard.WEATHER_TARGET.clearRenderState();
                                                this.transparencyChain.process(f);
                                                this.minecraft.getMainRenderTarget().bindWrite(false);
                                            } else {
                                                RenderSystem.depthMask(false);
                                                profilerFiller.popPush("weather");
                                                this.renderSnowAndRain(lightTexture, f, d, e, g);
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
                                            return;
                                        }

                                        RenderChunkInfo renderChunkInfo = (RenderChunkInfo)var39.next();
                                        list = renderChunkInfo.chunk.getCompiledChunk().getRenderableBlockEntities();
                                    } while(list.isEmpty());

                                    Iterator var50 = list.iterator();

                                    while(var50.hasNext()) {
                                        BlockEntity blockEntity = (BlockEntity)var50.next();
                                        BlockPos blockPos2 = blockEntity.getBlockPos();
                                        MultiBufferSource multiBufferSource3 = bufferSource;
                                        poseStack.pushPose();
                                        poseStack.translate((double)blockPos2.getX() - d, (double)blockPos2.getY() - e, (double)blockPos2.getZ() - g);
                                        SortedSet<BlockDestructionProgress> sortedSet = (SortedSet)this.destructionProgress.get(blockPos2.asLong());
                                        if (sortedSet != null && !sortedSet.isEmpty()) {
                                            int j = ((BlockDestructionProgress)sortedSet.last()).getProgress();
                                            if (j >= 0) {
                                                PoseStack.Pose pose = poseStack.last();
                                                VertexConsumer vertexConsumer = new SheetedDecalTextureGenerator(this.renderBuffers.crumblingBufferSource().getBuffer((RenderType)ModelBakery.DESTROY_TYPES.get(j)), pose.pose(), pose.normal(), 1.0F);
                                                multiBufferSource3 = (renderType) -> {
                                                    VertexConsumer vertexConsumer2 = bufferSource.getBuffer(renderType);
                                                    return renderType.affectsCrumbling() ? VertexMultiConsumer.create(vertexConsumer, vertexConsumer2) : vertexConsumer2;
                                                };
                                            }
                                        }

                                        this.blockEntityRenderDispatcher.render(blockEntity, f, poseStack, (MultiBufferSource)multiBufferSource3);
                                        poseStack.popPose();
                                    }
                                }
                            }

                            entity = (Entity)var25.next();
                        } while(!this.entityRenderDispatcher.shouldRender(entity, frustum2, d, e, g) && !entity.hasIndirectPassenger(this.minecraft.player));

                        blockPos4 = entity.blockPosition();
                    } while(!this.level.isOutsideBuildHeight(blockPos4.getY()) && !this.isChunkCompiled(blockPos4));
                } while(entity == camera.getEntity() && !camera.isDetached() && (!(camera.getEntity() instanceof LivingEntity) || !((LivingEntity)camera.getEntity()).isSleeping()));
            } while(entity instanceof LocalPlayer && camera.getEntity() != entity);

            ++this.renderedEntities;
            if (entity.tickCount == 0) {
                entity.xOld = entity.getX();
                entity.yOld = entity.getY();
                entity.zOld = entity.getZ();
            }

            Object multiBufferSource2;
            if (this.shouldShowEntityOutlines() && this.minecraft.shouldEntityAppearGlowing(entity)) {
                bl4 = true;
                OutlineBufferSource outlineBufferSource = this.renderBuffers.outlineBufferSource();
                multiBufferSource2 = outlineBufferSource;
                int i = entity.getTeamColor();
                outlineBufferSource.setColor(FastColor.ARGB32.red(i), FastColor.ARGB32.green(i), FastColor.ARGB32.blue(i), 255);
            } else {
                multiBufferSource2 = bufferSource;
            }

            this.renderEntity(entity, d, e, g, f, poseStack, (MultiBufferSource)multiBufferSource2);
        }
    }

    private void checkPoseStack(PoseStack poseStack) {
        if (!poseStack.clear()) {
            throw new IllegalStateException("Pose stack not empty");
        }
    }

    private void renderEntity(Entity entity, double d, double e, double f, float g, PoseStack poseStack, MultiBufferSource multiBufferSource) {
        double h = Mth.lerp((double)g, entity.xOld, entity.getX());
        double i = Mth.lerp((double)g, entity.yOld, entity.getY());
        double j = Mth.lerp((double)g, entity.zOld, entity.getZ());
        float k = Mth.lerp(g, entity.yRotO, entity.getYRot());
        this.entityRenderDispatcher.render(entity, h - d, i - e, j - f, k, g, poseStack, multiBufferSource, this.entityRenderDispatcher.getPackedLightCoords(entity, g));
    }

    private void renderChunkLayer(RenderType renderType, PoseStack poseStack, double d, double e, double f, Matrix4f matrix4f) {
        RenderSystem.assertOnRenderThread();
        renderType.setupRenderState();
        if (renderType == RenderType.translucent()) {
            this.minecraft.getProfiler().push("translucent_sort");
            double g = d - this.xTransparentOld;
            double h = e - this.yTransparentOld;
            double i = f - this.zTransparentOld;
            if (g * g + h * h + i * i > 1.0) {
                int j = SectionPos.posToSectionCoord(d);
                int k = SectionPos.posToSectionCoord(e);
                int l = SectionPos.posToSectionCoord(f);
                boolean bl = j != SectionPos.posToSectionCoord(this.xTransparentOld) || l != SectionPos.posToSectionCoord(this.zTransparentOld) || k != SectionPos.posToSectionCoord(this.yTransparentOld);
                this.xTransparentOld = d;
                this.yTransparentOld = e;
                this.zTransparentOld = f;
                int m = 0;
                ObjectListIterator var21 = this.renderChunksInFrustum.iterator();

                label125:
                while(true) {
                    RenderChunkInfo renderChunkInfo;
                    do {
                        do {
                            if (!var21.hasNext()) {
                                break label125;
                            }

                            renderChunkInfo = (RenderChunkInfo)var21.next();
                        } while(m >= 15);
                    } while(!bl && !renderChunkInfo.isAxisAlignedWith(j, k, l));

                    if (renderChunkInfo.chunk.resortTransparency(renderType, this.chunkRenderDispatcher)) {
                        ++m;
                    }
                }
            }

            this.minecraft.getProfiler().pop();
        }

        this.minecraft.getProfiler().push("filterempty");
        this.minecraft.getProfiler().popPush(() -> {
            return "render_" + renderType;
        });
        boolean bl2 = renderType != RenderType.translucent();
        ObjectListIterator<RenderChunkInfo> objectListIterator = this.renderChunksInFrustum.listIterator(bl2 ? 0 : this.renderChunksInFrustum.size());
        ShaderInstance shaderInstance = RenderSystem.getShader();

        for(int n = 0; n < 12; ++n) {
            int o = RenderSystem.getShaderTexture(n);
            shaderInstance.setSampler("Sampler" + n, o);
        }

        if (shaderInstance.MODEL_VIEW_MATRIX != null) {
            shaderInstance.MODEL_VIEW_MATRIX.set(poseStack.last().pose());
        }

        if (shaderInstance.PROJECTION_MATRIX != null) {
            shaderInstance.PROJECTION_MATRIX.set(matrix4f);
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

        while(true) {
            if (bl2) {
                if (!objectListIterator.hasNext()) {
                    break;
                }
            } else if (!objectListIterator.hasPrevious()) {
                break;
            }

            RenderChunkInfo renderChunkInfo2 = bl2 ? (RenderChunkInfo)objectListIterator.next() : (RenderChunkInfo)objectListIterator.previous();
            ChunkRenderDispatcher.RenderChunk renderChunk = renderChunkInfo2.chunk;
            if (!renderChunk.getCompiledChunk().isEmpty(renderType)) {
                VertexBuffer vertexBuffer = renderChunk.getBuffer(renderType);
                BlockPos blockPos = renderChunk.getOrigin();
                if (uniform != null) {
                    uniform.set((float)((double)blockPos.getX() - d), (float)((double)blockPos.getY() - e), (float)((double)blockPos.getZ() - f));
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

    private void renderDebug(PoseStack poseStack, MultiBufferSource multiBufferSource, Camera camera) {
        if (this.minecraft.chunkPath || this.minecraft.chunkVisibility) {
            double d = camera.getPosition().x();
            double e = camera.getPosition().y();
            double f = camera.getPosition().z();

            for(ObjectListIterator var10 = this.renderChunksInFrustum.iterator(); var10.hasNext(); poseStack.popPose()) {
                RenderChunkInfo renderChunkInfo = (RenderChunkInfo)var10.next();
                ChunkRenderDispatcher.RenderChunk renderChunk = renderChunkInfo.chunk;
                BlockPos blockPos = renderChunk.getOrigin();
                poseStack.pushPose();
                poseStack.translate((double)blockPos.getX() - d, (double)blockPos.getY() - e, (double)blockPos.getZ() - f);
                Matrix4f matrix4f = poseStack.last().pose();
                VertexConsumer vertexConsumer2;
                int n;
                int k;
                int l;
                if (this.minecraft.chunkPath) {
                    vertexConsumer2 = multiBufferSource.getBuffer(RenderType.lines());
                    n = renderChunkInfo.step == 0 ? 0 : Mth.hsvToRgb((float)renderChunkInfo.step / 50.0F, 0.9F, 0.9F);
                    int j = n >> 16 & 255;
                    k = n >> 8 & 255;
                    l = n & 255;

                    for(int m = 0; m < DIRECTIONS.length; ++m) {
                        if (renderChunkInfo.hasSourceDirection(m)) {
                            Direction direction = DIRECTIONS[m];
                            vertexConsumer2.vertex(matrix4f, 8.0F, 8.0F, 8.0F).color(j, k, l, 255).normal((float)direction.getStepX(), (float)direction.getStepY(), (float)direction.getStepZ()).endVertex();
                            vertexConsumer2.vertex(matrix4f, (float)(8 - 16 * direction.getStepX()), (float)(8 - 16 * direction.getStepY()), (float)(8 - 16 * direction.getStepZ())).color(j, k, l, 255).normal((float)direction.getStepX(), (float)direction.getStepY(), (float)direction.getStepZ()).endVertex();
                        }
                    }
                }

                if (this.minecraft.chunkVisibility && !renderChunk.getCompiledChunk().hasNoRenderableLayers()) {
                    vertexConsumer2 = multiBufferSource.getBuffer(RenderType.lines());
                    n = 0;
                    Direction[] var28 = DIRECTIONS;
                    k = var28.length;

                    for(l = 0; l < k; ++l) {
                        Direction direction2 = var28[l];
                        Direction[] var33 = DIRECTIONS;
                        int var22 = var33.length;

                        for(int var23 = 0; var23 < var22; ++var23) {
                            Direction direction3 = var33[var23];
                            boolean bl = renderChunk.getCompiledChunk().facesCanSeeEachother(direction2, direction3);
                            if (!bl) {
                                ++n;
                                vertexConsumer2.vertex(matrix4f, (float)(8 + 8 * direction2.getStepX()), (float)(8 + 8 * direction2.getStepY()), (float)(8 + 8 * direction2.getStepZ())).color(255, 0, 0, 255).normal((float)direction2.getStepX(), (float)direction2.getStepY(), (float)direction2.getStepZ()).endVertex();
                                vertexConsumer2.vertex(matrix4f, (float)(8 + 8 * direction3.getStepX()), (float)(8 + 8 * direction3.getStepY()), (float)(8 + 8 * direction3.getStepZ())).color(255, 0, 0, 255).normal((float)direction3.getStepX(), (float)direction3.getStepY(), (float)direction3.getStepZ()).endVertex();
                            }
                        }
                    }

                    if (n > 0) {
                        VertexConsumer vertexConsumer3 = multiBufferSource.getBuffer(RenderType.debugQuads());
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
            }
        }

        if (this.capturedFrustum != null) {
            poseStack.pushPose();
            poseStack.translate((float)(this.frustumPos.x - camera.getPosition().x), (float)(this.frustumPos.y - camera.getPosition().y), (float)(this.frustumPos.z - camera.getPosition().z));
            Matrix4f matrix4f2 = poseStack.last().pose();
            VertexConsumer vertexConsumer4 = multiBufferSource.getBuffer(RenderType.debugQuads());
            this.addFrustumQuad(vertexConsumer4, matrix4f2, 0, 1, 2, 3, 0, 1, 1);
            this.addFrustumQuad(vertexConsumer4, matrix4f2, 4, 5, 6, 7, 1, 0, 0);
            this.addFrustumQuad(vertexConsumer4, matrix4f2, 0, 1, 5, 4, 1, 1, 0);
            this.addFrustumQuad(vertexConsumer4, matrix4f2, 2, 3, 7, 6, 0, 0, 1);
            this.addFrustumQuad(vertexConsumer4, matrix4f2, 0, 4, 7, 3, 0, 1, 0);
            this.addFrustumQuad(vertexConsumer4, matrix4f2, 1, 5, 6, 2, 1, 0, 1);
            VertexConsumer vertexConsumer5 = multiBufferSource.getBuffer(RenderType.lines());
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

    private void addFrustumVertex(VertexConsumer vertexConsumer, Matrix4f matrix4f, int i) {
        vertexConsumer.vertex(matrix4f, this.frustumPoints[i].x(), this.frustumPoints[i].y(), this.frustumPoints[i].z()).color(0, 0, 0, 255).normal(0.0F, 0.0F, -1.0F).endVertex();
    }

    private void addFrustumQuad(VertexConsumer vertexConsumer, Matrix4f matrix4f, int i, int j, int k, int l, int m, int n, int o) {
        float f = 0.25F;
        vertexConsumer.vertex(matrix4f, this.frustumPoints[i].x(), this.frustumPoints[i].y(), this.frustumPoints[i].z()).color((float)m, (float)n, (float)o, 0.25F).endVertex();
        vertexConsumer.vertex(matrix4f, this.frustumPoints[j].x(), this.frustumPoints[j].y(), this.frustumPoints[j].z()).color((float)m, (float)n, (float)o, 0.25F).endVertex();
        vertexConsumer.vertex(matrix4f, this.frustumPoints[k].x(), this.frustumPoints[k].y(), this.frustumPoints[k].z()).color((float)m, (float)n, (float)o, 0.25F).endVertex();
        vertexConsumer.vertex(matrix4f, this.frustumPoints[l].x(), this.frustumPoints[l].y(), this.frustumPoints[l].z()).color((float)m, (float)n, (float)o, 0.25F).endVertex();
    }

    public void captureFrustum() {
        this.captureFrustum = true;
    }

    public void killFrustum() {
        this.capturedFrustum = null;
    }

    public void tick() {
        ++this.ticks;
        if (this.ticks % 20 == 0) {
            Iterator<BlockDestructionProgress> iterator = this.destroyingBlocks.values().iterator();

            while(iterator.hasNext()) {
                BlockDestructionProgress blockDestructionProgress = (BlockDestructionProgress)iterator.next();
                int i = blockDestructionProgress.getUpdatedRenderTick();
                if (this.ticks - i > 400) {
                    iterator.remove();
                    this.removeProgress(blockDestructionProgress);
                }
            }

        }
    }

    private void removeProgress(BlockDestructionProgress blockDestructionProgress) {
        long l = blockDestructionProgress.getPos().asLong();
        Set<BlockDestructionProgress> set = (Set)this.destructionProgress.get(l);
        set.remove(blockDestructionProgress);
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

        for(int i = 0; i < 6; ++i) {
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

    public void renderSky(PoseStack poseStack, Matrix4f matrix4f, float f, Camera camera, boolean bl, Runnable runnable) {
        runnable.run();
        if (!bl) {
            FogType fogType = camera.getFluidInCamera();
            if (fogType != FogType.POWDER_SNOW && fogType != FogType.LAVA && !this.doesMobEffectBlockSky(camera)) {
                if (this.minecraft.level.effects().skyType() == DimensionSpecialEffects.SkyType.END) {
                    this.renderEndSky(poseStack);
                } else if (this.minecraft.level.effects().skyType() == DimensionSpecialEffects.SkyType.NORMAL) {
                    Vec3 vec3 = this.level.getSkyColor(this.minecraft.gameRenderer.getMainCamera().getPosition(), f);
                    float g = (float)vec3.x;
                    float h = (float)vec3.y;
                    float i = (float)vec3.z;
                    FogRenderer.levelFogColor();
                    BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
                    RenderSystem.depthMask(false);
                    RenderSystem.setShaderColor(g, h, i, 1.0F);
                    ShaderInstance shaderInstance = RenderSystem.getShader();
                    this.skyBuffer.bind();
                    this.skyBuffer.drawWithShader(poseStack.last().pose(), matrix4f, shaderInstance);
                    VertexBuffer.unbind();
                    RenderSystem.enableBlend();
                    float[] fs = this.level.effects().getSunriseColor(this.level.getTimeOfDay(f), f);
                    float s;
                    float t;
                    float p;
                    float q;
                    float r;
                    if (fs != null) {
                        RenderSystem.setShader(GameRenderer::getPositionColorShader);
                        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                        poseStack.pushPose();
                        poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
                        s = Mth.sin(this.level.getSunAngle(f)) < 0.0F ? 180.0F : 0.0F;
                        poseStack.mulPose(Axis.ZP.rotationDegrees(s));
                        poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
                        float k = fs[0];
                        t = fs[1];
                        float m = fs[2];
                        Matrix4f matrix4f2 = poseStack.last().pose();
                        bufferBuilder.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
                        bufferBuilder.vertex(matrix4f2, 0.0F, 100.0F, 0.0F).color(k, t, m, fs[3]).endVertex();
                        int n = true;

                        for(int o = 0; o <= 16; ++o) {
                            p = (float)o * 6.2831855F / 16.0F;
                            q = Mth.sin(p);
                            r = Mth.cos(p);
                            bufferBuilder.vertex(matrix4f2, q * 120.0F, r * 120.0F, -r * 40.0F * fs[3]).color(fs[0], fs[1], fs[2], 0.0F).endVertex();
                        }

                        BufferUploader.drawWithShader(bufferBuilder.end());
                        poseStack.popPose();
                    }

                    RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
                    poseStack.pushPose();
                    s = 1.0F - this.level.getRainLevel(f);
                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, s);
                    poseStack.mulPose(Axis.YP.rotationDegrees(-90.0F));
                    poseStack.mulPose(Axis.XP.rotationDegrees(this.level.getTimeOfDay(f) * 360.0F));
                    Matrix4f matrix4f3 = poseStack.last().pose();
                    t = 30.0F;
                    RenderSystem.setShader(GameRenderer::getPositionTexShader);
                    RenderSystem.setShaderTexture(0, SUN_LOCATION);
                    bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                    bufferBuilder.vertex(matrix4f3, -t, 100.0F, -t).uv(0.0F, 0.0F).endVertex();
                    bufferBuilder.vertex(matrix4f3, t, 100.0F, -t).uv(1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex(matrix4f3, t, 100.0F, t).uv(1.0F, 1.0F).endVertex();
                    bufferBuilder.vertex(matrix4f3, -t, 100.0F, t).uv(0.0F, 1.0F).endVertex();
                    BufferUploader.drawWithShader(bufferBuilder.end());
                    t = 20.0F;
                    RenderSystem.setShaderTexture(0, MOON_LOCATION);
                    int u = this.level.getMoonPhase();
                    int v = u % 4;
                    int w = u / 4 % 2;
                    float x = (float)(v + 0) / 4.0F;
                    p = (float)(w + 0) / 2.0F;
                    q = (float)(v + 1) / 4.0F;
                    r = (float)(w + 1) / 2.0F;
                    bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
                    bufferBuilder.vertex(matrix4f3, -t, -100.0F, t).uv(q, r).endVertex();
                    bufferBuilder.vertex(matrix4f3, t, -100.0F, t).uv(x, r).endVertex();
                    bufferBuilder.vertex(matrix4f3, t, -100.0F, -t).uv(x, p).endVertex();
                    bufferBuilder.vertex(matrix4f3, -t, -100.0F, -t).uv(q, p).endVertex();
                    BufferUploader.drawWithShader(bufferBuilder.end());
                    float bb = this.level.getStarBrightness(f) * s;
                    if (bb > 0.0F) {
                        RenderSystem.setShaderColor(bb, bb, bb, bb);
                        FogRenderer.setupNoFog();
                        this.starBuffer.bind();
                        this.starBuffer.drawWithShader(poseStack.last().pose(), matrix4f, GameRenderer.getPositionShader());
                        VertexBuffer.unbind();
                        runnable.run();
                    }

                    RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                    RenderSystem.disableBlend();
                    RenderSystem.defaultBlendFunc();
                    poseStack.popPose();
                    RenderSystem.setShaderColor(0.0F, 0.0F, 0.0F, 1.0F);
                    double d = this.minecraft.player.getEyePosition(f).y - this.level.getLevelData().getHorizonHeight(this.level);
                    if (d < 0.0) {
                        poseStack.pushPose();
                        poseStack.translate(0.0F, 12.0F, 0.0F);
                        this.darkBuffer.bind();
                        this.darkBuffer.drawWithShader(poseStack.last().pose(), matrix4f, shaderInstance);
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
        Entity var3 = camera.getEntity();
        if (!(var3 instanceof LivingEntity livingEntity)) {
            return false;
        } else {
            return livingEntity.hasEffect(MobEffects.BLINDNESS) || livingEntity.hasEffect(MobEffects.DARKNESS);
        }
    }

    public void renderClouds(PoseStack poseStack, Matrix4f matrix4f, float f, double d, double e, double g) {
        float h = this.level.effects().getCloudHeight();
        if (!Float.isNaN(h)) {
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
            RenderSystem.depthMask(true);
            float i = 12.0F;
            float j = 4.0F;
            double k = 2.0E-4;
            double l = (double)(((float)this.ticks + f) * 0.03F);
            double m = (d + l) / 12.0;
            double n = (double)(h - (float)e + 0.33F);
            double o = g / 12.0 + 0.33000001311302185;
            m -= (double)(Mth.floor(m / 2048.0) * 2048);
            o -= (double)(Mth.floor(o / 2048.0) * 2048);
            float p = (float)(m - (double)Mth.floor(m));
            float q = (float)(n / 4.0 - (double)Mth.floor(n / 4.0)) * 4.0F;
            float r = (float)(o - (double)Mth.floor(o));
            Vec3 vec3 = this.level.getCloudColor(f);
            int s = (int)Math.floor(m);
            int t = (int)Math.floor(n / 4.0);
            int u = (int)Math.floor(o);
            if (s != this.prevCloudX || t != this.prevCloudY || u != this.prevCloudZ || this.minecraft.options.getCloudsType() != this.prevCloudsType || this.prevCloudColor.distanceToSqr(vec3) > 2.0E-4) {
                this.prevCloudX = s;
                this.prevCloudY = t;
                this.prevCloudZ = u;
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
                BufferBuilder.RenderedBuffer renderedBuffer = this.buildClouds(bufferBuilder, m, n, o, vec3);
                this.cloudBuffer.bind();
                this.cloudBuffer.upload(renderedBuffer);
                VertexBuffer.unbind();
            }

            RenderSystem.setShader(GameRenderer::getPositionTexColorNormalShader);
            RenderSystem.setShaderTexture(0, CLOUDS_LOCATION);
            FogRenderer.levelFogColor();
            poseStack.pushPose();
            poseStack.scale(12.0F, 1.0F, 12.0F);
            poseStack.translate(-p, q, -r);
            if (this.cloudBuffer != null) {
                this.cloudBuffer.bind();
                int v = this.prevCloudsType == CloudStatus.FANCY ? 0 : 1;

                for(int w = v; w < 2; ++w) {
                    if (w == 0) {
                        RenderSystem.colorMask(false, false, false, false);
                    } else {
                        RenderSystem.colorMask(true, true, true, true);
                    }

                    ShaderInstance shaderInstance = RenderSystem.getShader();
                    this.cloudBuffer.drawWithShader(poseStack.last().pose(), matrix4f, shaderInstance);
                }

                VertexBuffer.unbind();
            }

            poseStack.popPose();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
        }
    }

    private BufferBuilder.RenderedBuffer buildClouds(BufferBuilder bufferBuilder, double d, double e, double f, Vec3 vec3) {
        float g = 4.0F;
        float h = 0.00390625F;
        int i = true;
        int j = true;
        float k = 9.765625E-4F;
        float l = (float)Mth.floor(d) * 0.00390625F;
        float m = (float)Mth.floor(f) * 0.00390625F;
        float n = (float)vec3.x;
        float o = (float)vec3.y;
        float p = (float)vec3.z;
        float q = n * 0.9F;
        float r = o * 0.9F;
        float s = p * 0.9F;
        float t = n * 0.7F;
        float u = o * 0.7F;
        float v = p * 0.7F;
        float w = n * 0.8F;
        float x = o * 0.8F;
        float y = p * 0.8F;
        RenderSystem.setShader(GameRenderer::getPositionTexColorNormalShader);
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        float z = (float)Math.floor(e / 4.0) * 4.0F;
        if (this.prevCloudsType == CloudStatus.FANCY) {
            for(int ab = -3; ab <= 4; ++ab) {
                for(int bb = -3; bb <= 4; ++bb) {
                    float cb = (float)(ab * 8);
                    float db = (float)(bb * 8);
                    if (z > -5.0F) {
                        bufferBuilder.vertex((double)(cb + 0.0F), (double)(z + 0.0F), (double)(db + 8.0F)).uv((cb + 0.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m).color(t, u, v, 0.8F).normal(0.0F, -1.0F, 0.0F).endVertex();
                        bufferBuilder.vertex((double)(cb + 8.0F), (double)(z + 0.0F), (double)(db + 8.0F)).uv((cb + 8.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m).color(t, u, v, 0.8F).normal(0.0F, -1.0F, 0.0F).endVertex();
                        bufferBuilder.vertex((double)(cb + 8.0F), (double)(z + 0.0F), (double)(db + 0.0F)).uv((cb + 8.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m).color(t, u, v, 0.8F).normal(0.0F, -1.0F, 0.0F).endVertex();
                        bufferBuilder.vertex((double)(cb + 0.0F), (double)(z + 0.0F), (double)(db + 0.0F)).uv((cb + 0.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m).color(t, u, v, 0.8F).normal(0.0F, -1.0F, 0.0F).endVertex();
                    }

                    if (z <= 5.0F) {
                        bufferBuilder.vertex((double)(cb + 0.0F), (double)(z + 4.0F - 9.765625E-4F), (double)(db + 8.0F)).uv((cb + 0.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m).color(n, o, p, 0.8F).normal(0.0F, 1.0F, 0.0F).endVertex();
                        bufferBuilder.vertex((double)(cb + 8.0F), (double)(z + 4.0F - 9.765625E-4F), (double)(db + 8.0F)).uv((cb + 8.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m).color(n, o, p, 0.8F).normal(0.0F, 1.0F, 0.0F).endVertex();
                        bufferBuilder.vertex((double)(cb + 8.0F), (double)(z + 4.0F - 9.765625E-4F), (double)(db + 0.0F)).uv((cb + 8.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m).color(n, o, p, 0.8F).normal(0.0F, 1.0F, 0.0F).endVertex();
                        bufferBuilder.vertex((double)(cb + 0.0F), (double)(z + 4.0F - 9.765625E-4F), (double)(db + 0.0F)).uv((cb + 0.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m).color(n, o, p, 0.8F).normal(0.0F, 1.0F, 0.0F).endVertex();
                    }

                    int hb;
                    if (ab > -1) {
                        for(hb = 0; hb < 8; ++hb) {
                            bufferBuilder.vertex((double)(cb + (float)hb + 0.0F), (double)(z + 0.0F), (double)(db + 8.0F)).uv((cb + (float)hb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m).color(q, r, s, 0.8F).normal(-1.0F, 0.0F, 0.0F).endVertex();
                            bufferBuilder.vertex((double)(cb + (float)hb + 0.0F), (double)(z + 4.0F), (double)(db + 8.0F)).uv((cb + (float)hb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m).color(q, r, s, 0.8F).normal(-1.0F, 0.0F, 0.0F).endVertex();
                            bufferBuilder.vertex((double)(cb + (float)hb + 0.0F), (double)(z + 4.0F), (double)(db + 0.0F)).uv((cb + (float)hb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m).color(q, r, s, 0.8F).normal(-1.0F, 0.0F, 0.0F).endVertex();
                            bufferBuilder.vertex((double)(cb + (float)hb + 0.0F), (double)(z + 0.0F), (double)(db + 0.0F)).uv((cb + (float)hb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m).color(q, r, s, 0.8F).normal(-1.0F, 0.0F, 0.0F).endVertex();
                        }
                    }

                    if (ab <= 1) {
                        for(hb = 0; hb < 8; ++hb) {
                            bufferBuilder.vertex((double)(cb + (float)hb + 1.0F - 9.765625E-4F), (double)(z + 0.0F), (double)(db + 8.0F)).uv((cb + (float)hb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m).color(q, r, s, 0.8F).normal(1.0F, 0.0F, 0.0F).endVertex();
                            bufferBuilder.vertex((double)(cb + (float)hb + 1.0F - 9.765625E-4F), (double)(z + 4.0F), (double)(db + 8.0F)).uv((cb + (float)hb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m).color(q, r, s, 0.8F).normal(1.0F, 0.0F, 0.0F).endVertex();
                            bufferBuilder.vertex((double)(cb + (float)hb + 1.0F - 9.765625E-4F), (double)(z + 4.0F), (double)(db + 0.0F)).uv((cb + (float)hb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m).color(q, r, s, 0.8F).normal(1.0F, 0.0F, 0.0F).endVertex();
                            bufferBuilder.vertex((double)(cb + (float)hb + 1.0F - 9.765625E-4F), (double)(z + 0.0F), (double)(db + 0.0F)).uv((cb + (float)hb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m).color(q, r, s, 0.8F).normal(1.0F, 0.0F, 0.0F).endVertex();
                        }
                    }

                    if (bb > -1) {
                        for(hb = 0; hb < 8; ++hb) {
                            bufferBuilder.vertex((double)(cb + 0.0F), (double)(z + 4.0F), (double)(db + (float)hb + 0.0F)).uv((cb + 0.0F) * 0.00390625F + l, (db + (float)hb + 0.5F) * 0.00390625F + m).color(w, x, y, 0.8F).normal(0.0F, 0.0F, -1.0F).endVertex();
                            bufferBuilder.vertex((double)(cb + 8.0F), (double)(z + 4.0F), (double)(db + (float)hb + 0.0F)).uv((cb + 8.0F) * 0.00390625F + l, (db + (float)hb + 0.5F) * 0.00390625F + m).color(w, x, y, 0.8F).normal(0.0F, 0.0F, -1.0F).endVertex();
                            bufferBuilder.vertex((double)(cb + 8.0F), (double)(z + 0.0F), (double)(db + (float)hb + 0.0F)).uv((cb + 8.0F) * 0.00390625F + l, (db + (float)hb + 0.5F) * 0.00390625F + m).color(w, x, y, 0.8F).normal(0.0F, 0.0F, -1.0F).endVertex();
                            bufferBuilder.vertex((double)(cb + 0.0F), (double)(z + 0.0F), (double)(db + (float)hb + 0.0F)).uv((cb + 0.0F) * 0.00390625F + l, (db + (float)hb + 0.5F) * 0.00390625F + m).color(w, x, y, 0.8F).normal(0.0F, 0.0F, -1.0F).endVertex();
                        }
                    }

                    if (bb <= 1) {
                        for(hb = 0; hb < 8; ++hb) {
                            bufferBuilder.vertex((double)(cb + 0.0F), (double)(z + 4.0F), (double)(db + (float)hb + 1.0F - 9.765625E-4F)).uv((cb + 0.0F) * 0.00390625F + l, (db + (float)hb + 0.5F) * 0.00390625F + m).color(w, x, y, 0.8F).normal(0.0F, 0.0F, 1.0F).endVertex();
                            bufferBuilder.vertex((double)(cb + 8.0F), (double)(z + 4.0F), (double)(db + (float)hb + 1.0F - 9.765625E-4F)).uv((cb + 8.0F) * 0.00390625F + l, (db + (float)hb + 0.5F) * 0.00390625F + m).color(w, x, y, 0.8F).normal(0.0F, 0.0F, 1.0F).endVertex();
                            bufferBuilder.vertex((double)(cb + 8.0F), (double)(z + 0.0F), (double)(db + (float)hb + 1.0F - 9.765625E-4F)).uv((cb + 8.0F) * 0.00390625F + l, (db + (float)hb + 0.5F) * 0.00390625F + m).color(w, x, y, 0.8F).normal(0.0F, 0.0F, 1.0F).endVertex();
                            bufferBuilder.vertex((double)(cb + 0.0F), (double)(z + 0.0F), (double)(db + (float)hb + 1.0F - 9.765625E-4F)).uv((cb + 0.0F) * 0.00390625F + l, (db + (float)hb + 0.5F) * 0.00390625F + m).color(w, x, y, 0.8F).normal(0.0F, 0.0F, 1.0F).endVertex();
                        }
                    }
                }
            }
        } else {
            int ib = true;
            int jb = true;

            for(int kb = -32; kb < 32; kb += 32) {
                for(int lb = -32; lb < 32; lb += 32) {
                    bufferBuilder.vertex((double)(kb + 0), (double)z, (double)(lb + 32)).uv((float)(kb + 0) * 0.00390625F + l, (float)(lb + 32) * 0.00390625F + m).color(n, o, p, 0.8F).normal(0.0F, -1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex((double)(kb + 32), (double)z, (double)(lb + 32)).uv((float)(kb + 32) * 0.00390625F + l, (float)(lb + 32) * 0.00390625F + m).color(n, o, p, 0.8F).normal(0.0F, -1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex((double)(kb + 32), (double)z, (double)(lb + 0)).uv((float)(kb + 32) * 0.00390625F + l, (float)(lb + 0) * 0.00390625F + m).color(n, o, p, 0.8F).normal(0.0F, -1.0F, 0.0F).endVertex();
                    bufferBuilder.vertex((double)(kb + 0), (double)z, (double)(lb + 0)).uv((float)(kb + 0) * 0.00390625F + l, (float)(lb + 0) * 0.00390625F + m).color(n, o, p, 0.8F).normal(0.0F, -1.0F, 0.0F).endVertex();
                }
            }
        }

        return bufferBuilder.end();
    }

    private void compileChunks(Camera camera) {
        this.minecraft.getProfiler().push("populate_chunks_to_compile");
        LevelLightEngine levelLightEngine = this.level.getLightEngine();
        RenderRegionCache renderRegionCache = new RenderRegionCache();
        BlockPos blockPos = camera.getBlockPosition();
        List<ChunkRenderDispatcher.RenderChunk> list = Lists.newArrayList();
        ObjectListIterator var6 = this.renderChunksInFrustum.iterator();

        while(true) {
            ChunkRenderDispatcher.RenderChunk renderChunk;
            SectionPos sectionPos;
            do {
                do {
                    if (!var6.hasNext()) {
                        this.minecraft.getProfiler().popPush("upload");
                        this.chunkRenderDispatcher.uploadAllPendingUploads();
                        this.minecraft.getProfiler().popPush("schedule_async_compile");
                        Iterator var12 = list.iterator();

                        while(var12.hasNext()) {
                            ChunkRenderDispatcher.RenderChunk renderChunk2 = (ChunkRenderDispatcher.RenderChunk)var12.next();
                            renderChunk2.rebuildChunkAsync(this.chunkRenderDispatcher, renderRegionCache);
                            renderChunk2.setNotDirty();
                        }

                        this.minecraft.getProfiler().pop();
                        return;
                    }

                    RenderChunkInfo renderChunkInfo = (RenderChunkInfo)var6.next();
                    renderChunk = renderChunkInfo.chunk;
                    sectionPos = SectionPos.of(renderChunk.getOrigin());
                } while(!renderChunk.isDirty());
            } while(!levelLightEngine.lightOnInSection(sectionPos));

            boolean bl = false;
            if (this.minecraft.options.prioritizeChunkUpdates().get() != PrioritizeChunkUpdates.NEARBY) {
                if (this.minecraft.options.prioritizeChunkUpdates().get() == PrioritizeChunkUpdates.PLAYER_AFFECTED) {
                    bl = renderChunk.isDirtyFromPlayer();
                }
            } else {
                BlockPos blockPos2 = renderChunk.getOrigin().offset(8, 8, 8);
                bl = blockPos2.distSqr(blockPos) < 768.0 || renderChunk.isDirtyFromPlayer();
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

    private void renderWorldBorder(Camera camera) {
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        WorldBorder worldBorder = this.level.getWorldBorder();
        double d = (double)(this.minecraft.options.getEffectiveRenderDistance() * 16);
        if (!(camera.getPosition().x < worldBorder.getMaxX() - d) || !(camera.getPosition().x > worldBorder.getMinX() + d) || !(camera.getPosition().z < worldBorder.getMaxZ() - d) || !(camera.getPosition().z > worldBorder.getMinZ() + d)) {
            double e = 1.0 - worldBorder.getDistanceToBorder(camera.getPosition().x, camera.getPosition().z) / d;
            e = Math.pow(e, 4.0);
            e = Mth.clamp(e, 0.0, 1.0);
            double f = camera.getPosition().x;
            double g = camera.getPosition().z;
            double h = (double)this.minecraft.gameRenderer.getDepthFar();
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            RenderSystem.setShaderTexture(0, FORCEFIELD_LOCATION);
            RenderSystem.depthMask(Minecraft.useShaderTransparency());
            PoseStack poseStack = RenderSystem.getModelViewStack();
            poseStack.pushPose();
            RenderSystem.applyModelViewMatrix();
            int i = worldBorder.getStatus().getColor();
            float j = (float)(i >> 16 & 255) / 255.0F;
            float k = (float)(i >> 8 & 255) / 255.0F;
            float l = (float)(i & 255) / 255.0F;
            RenderSystem.setShaderColor(j, k, l, (float)e);
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.polygonOffset(-3.0F, -3.0F);
            RenderSystem.enablePolygonOffset();
            RenderSystem.disableCull();
            float m = (float)(Util.getMillis() % 3000L) / 3000.0F;
            float n = (float)(-Mth.frac(camera.getPosition().y * 0.5));
            float o = n + (float)h;
            bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            double p = Math.max((double)Mth.floor(g - d), worldBorder.getMinZ());
            double q = Math.min((double)Mth.ceil(g + d), worldBorder.getMaxZ());
            float r = (float)(Mth.floor(p) & 1) * 0.5F;
            float hb;
            float eb;
            double fb;
            double gb;
            if (f > worldBorder.getMaxX() - d) {
                eb = r;

                for(fb = p; fb < q; eb += 0.5F) {
                    gb = Math.min(1.0, q - fb);
                    hb = (float)gb * 0.5F;
                    bufferBuilder.vertex(worldBorder.getMaxX() - f, -h, fb - g).uv(m - eb, m + o).endVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX() - f, -h, fb + gb - g).uv(m - (hb + eb), m + o).endVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX() - f, h, fb + gb - g).uv(m - (hb + eb), m + n).endVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX() - f, h, fb - g).uv(m - eb, m + n).endVertex();
                    ++fb;
                }
            }

            if (f < worldBorder.getMinX() + d) {
                eb = r;

                for(fb = p; fb < q; eb += 0.5F) {
                    gb = Math.min(1.0, q - fb);
                    hb = (float)gb * 0.5F;
                    bufferBuilder.vertex(worldBorder.getMinX() - f, -h, fb - g).uv(m + eb, m + o).endVertex();
                    bufferBuilder.vertex(worldBorder.getMinX() - f, -h, fb + gb - g).uv(m + hb + eb, m + o).endVertex();
                    bufferBuilder.vertex(worldBorder.getMinX() - f, h, fb + gb - g).uv(m + hb + eb, m + n).endVertex();
                    bufferBuilder.vertex(worldBorder.getMinX() - f, h, fb - g).uv(m + eb, m + n).endVertex();
                    ++fb;
                }
            }

            p = Math.max((double)Mth.floor(f - d), worldBorder.getMinX());
            q = Math.min((double)Mth.ceil(f + d), worldBorder.getMaxX());
            r = (float)(Mth.floor(p) & 1) * 0.5F;
            if (g > worldBorder.getMaxZ() - d) {
                eb = r;

                for(fb = p; fb < q; eb += 0.5F) {
                    gb = Math.min(1.0, q - fb);
                    hb = (float)gb * 0.5F;
                    bufferBuilder.vertex(fb - f, -h, worldBorder.getMaxZ() - g).uv(m + eb, m + o).endVertex();
                    bufferBuilder.vertex(fb + gb - f, -h, worldBorder.getMaxZ() - g).uv(m + hb + eb, m + o).endVertex();
                    bufferBuilder.vertex(fb + gb - f, h, worldBorder.getMaxZ() - g).uv(m + hb + eb, m + n).endVertex();
                    bufferBuilder.vertex(fb - f, h, worldBorder.getMaxZ() - g).uv(m + eb, m + n).endVertex();
                    ++fb;
                }
            }

            if (g < worldBorder.getMinZ() + d) {
                eb = r;

                for(fb = p; fb < q; eb += 0.5F) {
                    gb = Math.min(1.0, q - fb);
                    hb = (float)gb * 0.5F;
                    bufferBuilder.vertex(fb - f, -h, worldBorder.getMinZ() - g).uv(m - eb, m + o).endVertex();
                    bufferBuilder.vertex(fb + gb - f, -h, worldBorder.getMinZ() - g).uv(m - (hb + eb), m + o).endVertex();
                    bufferBuilder.vertex(fb + gb - f, h, worldBorder.getMinZ() - g).uv(m - (hb + eb), m + n).endVertex();
                    bufferBuilder.vertex(fb - f, h, worldBorder.getMinZ() - g).uv(m - eb, m + n).endVertex();
                    ++fb;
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

    private void renderHitOutline(PoseStack poseStack, VertexConsumer vertexConsumer, Entity entity, double d, double e, double f, BlockPos blockPos, BlockState blockState) {
        renderShape(poseStack, vertexConsumer, blockState.getShape(this.level, blockPos, CollisionContext.of(entity)), (double)blockPos.getX() - d, (double)blockPos.getY() - e, (double)blockPos.getZ() - f, 0.0F, 0.0F, 0.0F, 0.4F);
    }

    private static Vec3 mixColor(float f) {
        float g = 5.99999F;
        int i = (int)(Mth.clamp(f, 0.0F, 1.0F) * 5.99999F);
        float h = f * 5.99999F - (float)i;
        Vec3 var10000;
        switch (i) {
            case 0:
                var10000 = new Vec3(1.0, (double)h, 0.0);
                break;
            case 1:
                var10000 = new Vec3((double)(1.0F - h), 1.0, 0.0);
                break;
            case 2:
                var10000 = new Vec3(0.0, 1.0, (double)h);
                break;
            case 3:
                var10000 = new Vec3(0.0, 1.0 - (double)h, 1.0);
                break;
            case 4:
                var10000 = new Vec3((double)h, 0.0, 1.0);
                break;
            case 5:
                var10000 = new Vec3(1.0, 0.0, 1.0 - (double)h);
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + i);
        }

        return var10000;
    }

    private static Vec3 shiftHue(float f, float g, float h, float i) {
        Vec3 vec3 = mixColor(i).scale((double)f);
        Vec3 vec32 = mixColor((i + 0.33333334F) % 1.0F).scale((double)g);
        Vec3 vec33 = mixColor((i + 0.6666667F) % 1.0F).scale((double)h);
        Vec3 vec34 = vec3.add(vec32).add(vec33);
        double d = Math.max(Math.max(1.0, vec34.x), Math.max(vec34.y, vec34.z));
        return new Vec3(vec34.x / d, vec34.y / d, vec34.z / d);
    }

    public static void renderVoxelShape(PoseStack poseStack, VertexConsumer vertexConsumer, VoxelShape voxelShape, double d, double e, double f, float g, float h, float i, float j, boolean bl) {
        List<AABB> list = voxelShape.toAabbs();
        if (!list.isEmpty()) {
            int k = bl ? list.size() : list.size() * 8;
            renderShape(poseStack, vertexConsumer, Shapes.create((AABB)list.get(0)), d, e, f, g, h, i, j);

            for(int l = 1; l < list.size(); ++l) {
                AABB aABB = (AABB)list.get(l);
                float m = (float)l / (float)k;
                Vec3 vec3 = shiftHue(g, h, i, m);
                renderShape(poseStack, vertexConsumer, Shapes.create(aABB), d, e, f, (float)vec3.x, (float)vec3.y, (float)vec3.z, j);
            }

        }
    }

    private static void renderShape(PoseStack poseStack, VertexConsumer vertexConsumer, VoxelShape voxelShape, double d, double e, double f, float g, float h, float i, float j) {
        PoseStack.Pose pose = poseStack.last();
        voxelShape.forAllEdges((k, l, m, n, o, p) -> {
            float q = (float)(n - k);
            float r = (float)(o - l);
            float s = (float)(p - m);
            float t = Mth.sqrt(q * q + r * r + s * s);
            q /= t;
            r /= t;
            s /= t;
            vertexConsumer.vertex(pose.pose(), (float)(k + d), (float)(l + e), (float)(m + f)).color(g, h, i, j).normal(pose.normal(), q, r, s).endVertex();
            vertexConsumer.vertex(pose.pose(), (float)(n + d), (float)(o + e), (float)(p + f)).color(g, h, i, j).normal(pose.normal(), q, r, s).endVertex();
        });
    }

    public static void renderLineBox(VertexConsumer vertexConsumer, double d, double e, double f, double g, double h, double i, float j, float k, float l, float m) {
        renderLineBox(new PoseStack(), vertexConsumer, d, e, f, g, h, i, j, k, l, m, j, k, l);
    }

    public static void renderLineBox(PoseStack poseStack, VertexConsumer vertexConsumer, AABB aABB, float f, float g, float h, float i) {
        renderLineBox(poseStack, vertexConsumer, aABB.minX, aABB.minY, aABB.minZ, aABB.maxX, aABB.maxY, aABB.maxZ, f, g, h, i, f, g, h);
    }

    public static void renderLineBox(PoseStack poseStack, VertexConsumer vertexConsumer, double d, double e, double f, double g, double h, double i, float j, float k, float l, float m) {
        renderLineBox(poseStack, vertexConsumer, d, e, f, g, h, i, j, k, l, m, j, k, l);
    }

    public static void renderLineBox(PoseStack poseStack, VertexConsumer vertexConsumer, double d, double e, double f, double g, double h, double i, float j, float k, float l, float m, float n, float o, float p) {
        Matrix4f matrix4f = poseStack.last().pose();
        Matrix3f matrix3f = poseStack.last().normal();
        float q = (float)d;
        float r = (float)e;
        float s = (float)f;
        float t = (float)g;
        float u = (float)h;
        float v = (float)i;
        vertexConsumer.vertex(matrix4f, q, r, s).color(j, o, p, m).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, t, r, s).color(j, o, p, m).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, q, r, s).color(n, k, p, m).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, q, u, s).color(n, k, p, m).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, q, r, s).color(n, o, l, m).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        vertexConsumer.vertex(matrix4f, q, r, v).color(n, o, l, m).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        vertexConsumer.vertex(matrix4f, t, r, s).color(j, k, l, m).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, t, u, s).color(j, k, l, m).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, t, u, s).color(j, k, l, m).normal(matrix3f, -1.0F, 0.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, q, u, s).color(j, k, l, m).normal(matrix3f, -1.0F, 0.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, q, u, s).color(j, k, l, m).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        vertexConsumer.vertex(matrix4f, q, u, v).color(j, k, l, m).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        vertexConsumer.vertex(matrix4f, q, u, v).color(j, k, l, m).normal(matrix3f, 0.0F, -1.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, q, r, v).color(j, k, l, m).normal(matrix3f, 0.0F, -1.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, q, r, v).color(j, k, l, m).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, t, r, v).color(j, k, l, m).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, t, r, v).color(j, k, l, m).normal(matrix3f, 0.0F, 0.0F, -1.0F).endVertex();
        vertexConsumer.vertex(matrix4f, t, r, s).color(j, k, l, m).normal(matrix3f, 0.0F, 0.0F, -1.0F).endVertex();
        vertexConsumer.vertex(matrix4f, q, u, v).color(j, k, l, m).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, t, u, v).color(j, k, l, m).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, t, r, v).color(j, k, l, m).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, t, u, v).color(j, k, l, m).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        vertexConsumer.vertex(matrix4f, t, u, s).color(j, k, l, m).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        vertexConsumer.vertex(matrix4f, t, u, v).color(j, k, l, m).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
    }

    public static void addChainedFilledBoxVertices(PoseStack poseStack, VertexConsumer vertexConsumer, double d, double e, double f, double g, double h, double i, float j, float k, float l, float m) {
        addChainedFilledBoxVertices(poseStack, vertexConsumer, (float)d, (float)e, (float)f, (float)g, (float)h, (float)i, j, k, l, m);
    }

    public static void addChainedFilledBoxVertices(PoseStack poseStack, VertexConsumer vertexConsumer, float f, float g, float h, float i, float j, float k, float l, float m, float n, float o) {
        Matrix4f matrix4f = poseStack.last().pose();
        vertexConsumer.vertex(matrix4f, f, g, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, g, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, g, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, g, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, j, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, j, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, j, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, g, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, j, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, g, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, g, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, g, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, j, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, j, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, j, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, g, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, j, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, g, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, g, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, g, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, g, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, g, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, g, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, j, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, j, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, f, j, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, j, h).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, j, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, j, k).color(l, m, n, o).endVertex();
        vertexConsumer.vertex(matrix4f, i, j, k).color(l, m, n, o).endVertex();
    }

    public void blockChanged(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, BlockState blockState2, int i) {
        this.setBlockDirty(blockPos, (i & 8) != 0);
    }

    private void setBlockDirty(BlockPos blockPos, boolean bl) {
        for(int i = blockPos.getZ() - 1; i <= blockPos.getZ() + 1; ++i) {
            for(int j = blockPos.getX() - 1; j <= blockPos.getX() + 1; ++j) {
                for(int k = blockPos.getY() - 1; k <= blockPos.getY() + 1; ++k) {
                    this.setSectionDirty(SectionPos.blockToSectionCoord(j), SectionPos.blockToSectionCoord(k), SectionPos.blockToSectionCoord(i), bl);
                }
            }
        }

    }

    public void setBlocksDirty(int i, int j, int k, int l, int m, int n) {
        for(int o = k - 1; o <= n + 1; ++o) {
            for(int p = i - 1; p <= l + 1; ++p) {
                for(int q = j - 1; q <= m + 1; ++q) {
                    this.setSectionDirty(SectionPos.blockToSectionCoord(p), SectionPos.blockToSectionCoord(q), SectionPos.blockToSectionCoord(o));
                }
            }
        }

    }

    public void setBlockDirty(BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        if (this.minecraft.getModelManager().requiresRender(blockState, blockState2)) {
            this.setBlocksDirty(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX(), blockPos.getY(), blockPos.getZ());
        }

    }

    public void setSectionDirtyWithNeighbors(int i, int j, int k) {
        for(int l = k - 1; l <= k + 1; ++l) {
            for(int m = i - 1; m <= i + 1; ++m) {
                for(int n = j - 1; n <= j + 1; ++n) {
                    this.setSectionDirty(m, n, l);
                }
            }
        }

    }

    public void setSectionDirty(int i, int j, int k) {
        this.setSectionDirty(i, j, k, false);
    }

    private void setSectionDirty(int i, int j, int k, boolean bl) {
        this.viewArea.setDirty(i, j, k, bl);
    }

    public void playStreamingMusic(@Nullable SoundEvent soundEvent, BlockPos blockPos) {
        SoundInstance soundInstance = (SoundInstance)this.playingRecords.get(blockPos);
        if (soundInstance != null) {
            this.minecraft.getSoundManager().stop(soundInstance);
            this.playingRecords.remove(blockPos);
        }

        if (soundEvent != null) {
            RecordItem recordItem = RecordItem.getBySound(soundEvent);
            if (recordItem != null) {
                this.minecraft.gui.setNowPlaying(recordItem.getDisplayName());
            }

            SoundInstance soundInstance = SimpleSoundInstance.forRecord(soundEvent, Vec3.atCenterOf(blockPos));
            this.playingRecords.put(blockPos, soundInstance);
            this.minecraft.getSoundManager().play(soundInstance);
        }

        this.notifyNearbyEntities(this.level, blockPos, soundEvent != null);
    }

    private void notifyNearbyEntities(Level level, BlockPos blockPos, boolean bl) {
        List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, (new AABB(blockPos)).inflate(3.0));
        Iterator var5 = list.iterator();

        while(var5.hasNext()) {
            LivingEntity livingEntity = (LivingEntity)var5.next();
            livingEntity.setRecordPlayingNearby(blockPos, bl);
        }

    }

    public void addParticle(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
        this.addParticle(particleOptions, bl, false, d, e, f, g, h, i);
    }

    public void addParticle(ParticleOptions particleOptions, boolean bl, boolean bl2, double d, double e, double f, double g, double h, double i) {
        try {
            this.addParticleInternal(particleOptions, bl, bl2, d, e, f, g, h, i);
        } catch (Throwable var19) {
            CrashReport crashReport = CrashReport.forThrowable(var19, "Exception while adding particle");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Particle being added");
            crashReportCategory.setDetail("ID", (Object)BuiltInRegistries.PARTICLE_TYPE.getKey(particleOptions.getType()));
            crashReportCategory.setDetail("Parameters", (Object)particleOptions.writeToString());
            crashReportCategory.setDetail("Position", () -> {
                return CrashReportCategory.formatLocation(this.level, d, e, f);
            });
            throw new ReportedException(crashReport);
        }
    }

    private <T extends ParticleOptions> void addParticle(T particleOptions, double d, double e, double f, double g, double h, double i) {
        this.addParticle(particleOptions, particleOptions.getType().getOverrideLimiter(), d, e, f, g, h, i);
    }

    @Nullable
    private Particle addParticleInternal(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
        return this.addParticleInternal(particleOptions, bl, false, d, e, f, g, h, i);
    }

    @Nullable
    private Particle addParticleInternal(ParticleOptions particleOptions, boolean bl, boolean bl2, double d, double e, double f, double g, double h, double i) {
        Camera camera = this.minecraft.gameRenderer.getMainCamera();
        ParticleStatus particleStatus = this.calculateParticleLevel(bl2);
        if (bl) {
            return this.minecraft.particleEngine.createParticle(particleOptions, d, e, f, g, h, i);
        } else if (camera.getPosition().distanceToSqr(d, e, f) > 1024.0) {
            return null;
        } else {
            return particleStatus == ParticleStatus.MINIMAL ? null : this.minecraft.particleEngine.createParticle(particleOptions, d, e, f, g, h, i);
        }
    }

    private ParticleStatus calculateParticleLevel(boolean bl) {
        ParticleStatus particleStatus = (ParticleStatus)this.minecraft.options.particles().get();
        if (bl && particleStatus == ParticleStatus.MINIMAL && this.level.random.nextInt(10) == 0) {
            particleStatus = ParticleStatus.DECREASED;
        }

        if (particleStatus == ParticleStatus.DECREASED && this.level.random.nextInt(3) == 0) {
            particleStatus = ParticleStatus.MINIMAL;
        }

        return particleStatus;
    }

    public void clear() {
    }

    public void globalLevelEvent(int i, BlockPos blockPos, int j) {
        switch (i) {
            case 1023:
            case 1028:
            case 1038:
                Camera camera = this.minecraft.gameRenderer.getMainCamera();
                if (camera.isInitialized()) {
                    double d = (double)blockPos.getX() - camera.getPosition().x;
                    double e = (double)blockPos.getY() - camera.getPosition().y;
                    double f = (double)blockPos.getZ() - camera.getPosition().z;
                    double g = Math.sqrt(d * d + e * e + f * f);
                    double h = camera.getPosition().x;
                    double k = camera.getPosition().y;
                    double l = camera.getPosition().z;
                    if (g > 0.0) {
                        h += d / g * 2.0;
                        k += e / g * 2.0;
                        l += f / g * 2.0;
                    }

                    if (i == 1023) {
                        this.level.playLocalSound(h, k, l, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 1.0F, false);
                    } else if (i == 1038) {
                        this.level.playLocalSound(h, k, l, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 1.0F, 1.0F, false);
                    } else {
                        this.level.playLocalSound(h, k, l, SoundEvents.ENDER_DRAGON_DEATH, SoundSource.HOSTILE, 5.0F, 1.0F, false);
                    }
                }
            default:
        }
    }

    public void levelEvent(int i, BlockPos blockPos, int j) {
        RandomSource randomSource = this.level.random;
        double sb;
        int k;
        int nb;
        int m;
        float bb;
        double v;
        int cb;
        float nc;
        double db;
        double eb;
        double ub;
        switch (i) {
            case 1000:
                this.level.playLocalSound(blockPos, SoundEvents.DISPENSER_DISPENSE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 1001:
                this.level.playLocalSound(blockPos, SoundEvents.DISPENSER_FAIL, SoundSource.BLOCKS, 1.0F, 1.2F, false);
                break;
            case 1002:
                this.level.playLocalSound(blockPos, SoundEvents.DISPENSER_LAUNCH, SoundSource.BLOCKS, 1.0F, 1.2F, false);
                break;
            case 1003:
                this.level.playLocalSound(blockPos, SoundEvents.ENDER_EYE_LAUNCH, SoundSource.NEUTRAL, 1.0F, 1.2F, false);
                break;
            case 1004:
                this.level.playLocalSound(blockPos, SoundEvents.FIREWORK_ROCKET_SHOOT, SoundSource.NEUTRAL, 1.0F, 1.2F, false);
                break;
            case 1009:
                if (j == 0) {
                    this.level.playLocalSound(blockPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (randomSource.nextFloat() - randomSource.nextFloat()) * 0.8F, false);
                } else if (j == 1) {
                    this.level.playLocalSound(blockPos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.7F, 1.6F + (randomSource.nextFloat() - randomSource.nextFloat()) * 0.4F, false);
                }
                break;
            case 1010:
                Item var62 = Item.byId(j);
                if (var62 instanceof RecordItem recordItem) {
                    this.playStreamingMusic(recordItem.getSound(), blockPos);
                }
                break;
            case 1011:
                this.playStreamingMusic((SoundEvent)null, blockPos);
                break;
            case 1015:
                this.level.playLocalSound(blockPos, SoundEvents.GHAST_WARN, SoundSource.HOSTILE, 10.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1016:
                this.level.playLocalSound(blockPos, SoundEvents.GHAST_SHOOT, SoundSource.HOSTILE, 10.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1017:
                this.level.playLocalSound(blockPos, SoundEvents.ENDER_DRAGON_SHOOT, SoundSource.HOSTILE, 10.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1018:
                this.level.playLocalSound(blockPos, SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1019:
                this.level.playLocalSound(blockPos, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1020:
                this.level.playLocalSound(blockPos, SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1021:
                this.level.playLocalSound(blockPos, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1022:
                this.level.playLocalSound(blockPos, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1024:
                this.level.playLocalSound(blockPos, SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1025:
                this.level.playLocalSound(blockPos, SoundEvents.BAT_TAKEOFF, SoundSource.NEUTRAL, 0.05F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1026:
                this.level.playLocalSound(blockPos, SoundEvents.ZOMBIE_INFECT, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1027:
                this.level.playLocalSound(blockPos, SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1029:
                this.level.playLocalSound(blockPos, SoundEvents.ANVIL_DESTROY, SoundSource.BLOCKS, 1.0F, randomSource.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1030:
                this.level.playLocalSound(blockPos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, randomSource.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1031:
                this.level.playLocalSound(blockPos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.3F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1032:
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forLocalAmbience(SoundEvents.PORTAL_TRAVEL, randomSource.nextFloat() * 0.4F + 0.8F, 0.25F));
                break;
            case 1033:
                this.level.playLocalSound(blockPos, SoundEvents.CHORUS_FLOWER_GROW, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 1034:
                this.level.playLocalSound(blockPos, SoundEvents.CHORUS_FLOWER_DEATH, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 1035:
                this.level.playLocalSound(blockPos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 1039:
                this.level.playLocalSound(blockPos, SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 0.3F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1040:
                this.level.playLocalSound(blockPos, SoundEvents.ZOMBIE_CONVERTED_TO_DROWNED, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1041:
                this.level.playLocalSound(blockPos, SoundEvents.HUSK_CONVERTED_TO_ZOMBIE, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1042:
                this.level.playLocalSound(blockPos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1043:
                this.level.playLocalSound(blockPos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1044:
                this.level.playLocalSound(blockPos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1045:
                this.level.playLocalSound(blockPos, SoundEvents.POINTED_DRIPSTONE_LAND, SoundSource.BLOCKS, 2.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1046:
                this.level.playLocalSound(blockPos, SoundEvents.POINTED_DRIPSTONE_DRIP_LAVA_INTO_CAULDRON, SoundSource.BLOCKS, 2.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1047:
                this.level.playLocalSound(blockPos, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON, SoundSource.BLOCKS, 2.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1048:
                this.level.playLocalSound(blockPos, SoundEvents.SKELETON_CONVERTED_TO_STRAY, SoundSource.HOSTILE, 2.0F, (randomSource.nextFloat() - randomSource.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1500:
                ComposterBlock.handleFill(this.level, blockPos, j > 0);
                break;
            case 1501:
                this.level.playLocalSound(blockPos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (randomSource.nextFloat() - randomSource.nextFloat()) * 0.8F, false);

                for(cb = 0; cb < 8; ++cb) {
                    this.level.addParticle(ParticleTypes.LARGE_SMOKE, (double)blockPos.getX() + randomSource.nextDouble(), (double)blockPos.getY() + 1.2, (double)blockPos.getZ() + randomSource.nextDouble(), 0.0, 0.0, 0.0);
                }

                return;
            case 1502:
                this.level.playLocalSound(blockPos, SoundEvents.REDSTONE_TORCH_BURNOUT, SoundSource.BLOCKS, 0.5F, 2.6F + (randomSource.nextFloat() - randomSource.nextFloat()) * 0.8F, false);

                for(cb = 0; cb < 5; ++cb) {
                    db = (double)blockPos.getX() + randomSource.nextDouble() * 0.6 + 0.2;
                    eb = (double)blockPos.getY() + randomSource.nextDouble() * 0.6 + 0.2;
                    ub = (double)blockPos.getZ() + randomSource.nextDouble() * 0.6 + 0.2;
                    this.level.addParticle(ParticleTypes.SMOKE, db, eb, ub, 0.0, 0.0, 0.0);
                }

                return;
            case 1503:
                this.level.playLocalSound(blockPos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1.0F, 1.0F, false);

                for(cb = 0; cb < 16; ++cb) {
                    db = (double)blockPos.getX() + (5.0 + randomSource.nextDouble() * 6.0) / 16.0;
                    eb = (double)blockPos.getY() + 0.8125;
                    ub = (double)blockPos.getZ() + (5.0 + randomSource.nextDouble() * 6.0) / 16.0;
                    this.level.addParticle(ParticleTypes.SMOKE, db, eb, ub, 0.0, 0.0, 0.0);
                }

                return;
            case 1504:
                PointedDripstoneBlock.spawnDripParticle(this.level, blockPos, this.level.getBlockState(blockPos));
                break;
            case 1505:
                BoneMealItem.addGrowthParticles(this.level, blockPos, j);
                this.level.playLocalSound(blockPos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 2000:
                Direction direction = Direction.from3DDataValue(j);
                k = direction.getStepX();
                nb = direction.getStepY();
                m = direction.getStepZ();
                v = (double)blockPos.getX() + (double)k * 0.6 + 0.5;
                db = (double)blockPos.getY() + (double)nb * 0.6 + 0.5;
                eb = (double)blockPos.getZ() + (double)m * 0.6 + 0.5;

                for(int n = 0; n < 10; ++n) {
                    double g = randomSource.nextDouble() * 0.2 + 0.01;
                    double h = v + (double)k * 0.01 + (randomSource.nextDouble() - 0.5) * (double)m * 0.5;
                    double o = db + (double)nb * 0.01 + (randomSource.nextDouble() - 0.5) * (double)nb * 0.5;
                    double p = eb + (double)m * 0.01 + (randomSource.nextDouble() - 0.5) * (double)k * 0.5;
                    double q = (double)k * g + randomSource.nextGaussian() * 0.01;
                    double r = (double)nb * g + randomSource.nextGaussian() * 0.01;
                    double s = (double)m * g + randomSource.nextGaussian() * 0.01;
                    this.addParticle(ParticleTypes.SMOKE, h, o, p, q, r, s);
                }

                return;
            case 2001:
                BlockState blockState = Block.stateById(j);
                if (!blockState.isAir()) {
                    SoundType soundType = blockState.getSoundType();
                    this.level.playLocalSound(blockPos, soundType.getBreakSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F, false);
                }

                this.level.addDestroyBlockEffect(blockPos, blockState);
                break;
            case 2002:
            case 2007:
                Vec3 vec3 = Vec3.atBottomCenterOf(blockPos);

                for(k = 0; k < 8; ++k) {
                    this.addParticle(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SPLASH_POTION)), vec3.x, vec3.y, vec3.z, randomSource.nextGaussian() * 0.15, randomSource.nextDouble() * 0.2, randomSource.nextGaussian() * 0.15);
                }

                float z = (float)(j >> 16 & 255) / 255.0F;
                float ab = (float)(j >> 8 & 255) / 255.0F;
                bb = (float)(j >> 0 & 255) / 255.0F;
                ParticleOptions particleOptions = i == 2007 ? ParticleTypes.INSTANT_EFFECT : ParticleTypes.EFFECT;

                for(cb = 0; cb < 100; ++cb) {
                    db = randomSource.nextDouble() * 4.0;
                    eb = randomSource.nextDouble() * Math.PI * 2.0;
                    ub = Math.cos(eb) * db;
                    sb = 0.01 + randomSource.nextDouble() * 0.5;
                    double hb = Math.sin(eb) * db;
                    Particle particle = this.addParticleInternal(particleOptions, particleOptions.getType().getOverrideLimiter(), vec3.x + ub * 0.1, vec3.y + 0.3, vec3.z + hb * 0.1, ub, sb, hb);
                    if (particle != null) {
                        float ib = 0.75F + randomSource.nextFloat() * 0.25F;
                        particle.setColor(z * ib, ab * ib, bb * ib);
                        particle.setPower((float)db);
                    }
                }

                this.level.playLocalSound(blockPos, SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, randomSource.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 2003:
                double t = (double)blockPos.getX() + 0.5;
                double u = (double)blockPos.getY();
                v = (double)blockPos.getZ() + 0.5;

                for(int w = 0; w < 8; ++w) {
                    this.addParticle(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.ENDER_EYE)), t, u, v, randomSource.nextGaussian() * 0.15, randomSource.nextDouble() * 0.2, randomSource.nextGaussian() * 0.15);
                }

                for(db = 0.0; db < 6.283185307179586; db += 0.15707963267948966) {
                    this.addParticle(ParticleTypes.PORTAL, t + Math.cos(db) * 5.0, u - 0.4, v + Math.sin(db) * 5.0, Math.cos(db) * -5.0, 0.0, Math.sin(db) * -5.0);
                    this.addParticle(ParticleTypes.PORTAL, t + Math.cos(db) * 5.0, u - 0.4, v + Math.sin(db) * 5.0, Math.cos(db) * -7.0, 0.0, Math.sin(db) * -7.0);
                }

                return;
            case 2004:
                for(nb = 0; nb < 20; ++nb) {
                    double kb = (double)blockPos.getX() + 0.5 + (randomSource.nextDouble() - 0.5) * 2.0;
                    double lb = (double)blockPos.getY() + 0.5 + (randomSource.nextDouble() - 0.5) * 2.0;
                    double mb = (double)blockPos.getZ() + 0.5 + (randomSource.nextDouble() - 0.5) * 2.0;
                    this.level.addParticle(ParticleTypes.SMOKE, kb, lb, mb, 0.0, 0.0, 0.0);
                    this.level.addParticle(ParticleTypes.FLAME, kb, lb, mb, 0.0, 0.0, 0.0);
                }

                return;
            case 2005:
                BoneMealItem.addGrowthParticles(this.level, blockPos, j);
                break;
            case 2006:
                for(cb = 0; cb < 200; ++cb) {
                    nc = randomSource.nextFloat() * 4.0F;
                    float oc = randomSource.nextFloat() * 6.2831855F;
                    eb = (double)(Mth.cos(oc) * nc);
                    ub = 0.01 + randomSource.nextDouble() * 0.5;
                    sb = (double)(Mth.sin(oc) * nc);
                    Particle particle2 = this.addParticleInternal(ParticleTypes.DRAGON_BREATH, false, (double)blockPos.getX() + eb * 0.1, (double)blockPos.getY() + 0.3, (double)blockPos.getZ() + sb * 0.1, eb, ub, sb);
                    if (particle2 != null) {
                        particle2.setPower(nc);
                    }
                }

                if (j == 1) {
                    this.level.playLocalSound(blockPos, SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.HOSTILE, 1.0F, randomSource.nextFloat() * 0.1F + 0.9F, false);
                }
                break;
            case 2008:
                this.level.addParticle(ParticleTypes.EXPLOSION, (double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, 0.0, 0.0, 0.0);
                break;
            case 2009:
                for(cb = 0; cb < 8; ++cb) {
                    this.level.addParticle(ParticleTypes.CLOUD, (double)blockPos.getX() + randomSource.nextDouble(), (double)blockPos.getY() + 1.2, (double)blockPos.getZ() + randomSource.nextDouble(), 0.0, 0.0, 0.0);
                }

                return;
            case 3000:
                this.level.addParticle(ParticleTypes.EXPLOSION_EMITTER, true, (double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, 0.0, 0.0, 0.0);
                this.level.playLocalSound(blockPos, SoundEvents.END_GATEWAY_SPAWN, SoundSource.BLOCKS, 10.0F, (1.0F + (this.level.random.nextFloat() - this.level.random.nextFloat()) * 0.2F) * 0.7F, false);
                break;
            case 3001:
                this.level.playLocalSound(blockPos, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 64.0F, 0.8F + this.level.random.nextFloat() * 0.3F, false);
                break;
            case 3002:
                if (j >= 0 && j < Direction.Axis.VALUES.length) {
                    ParticleUtils.spawnParticlesAlongAxis(Direction.Axis.VALUES[j], this.level, blockPos, 0.125, ParticleTypes.ELECTRIC_SPARK, UniformInt.of(10, 19));
                } else {
                    ParticleUtils.spawnParticlesOnBlockFaces(this.level, blockPos, ParticleTypes.ELECTRIC_SPARK, UniformInt.of(3, 5));
                }
                break;
            case 3003:
                ParticleUtils.spawnParticlesOnBlockFaces(this.level, blockPos, ParticleTypes.WAX_ON, UniformInt.of(3, 5));
                this.level.playLocalSound(blockPos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 3004:
                ParticleUtils.spawnParticlesOnBlockFaces(this.level, blockPos, ParticleTypes.WAX_OFF, UniformInt.of(3, 5));
                break;
            case 3005:
                ParticleUtils.spawnParticlesOnBlockFaces(this.level, blockPos, ParticleTypes.SCRAPE, UniformInt.of(3, 5));
                break;
            case 3006:
                nb = j >> 6;
                float wb;
                float tb;
                if (nb > 0) {
                    if (randomSource.nextFloat() < 0.3F + (float)nb * 0.1F) {
                        bb = 0.15F + 0.02F * (float)nb * (float)nb * randomSource.nextFloat();
                        float pb = 0.4F + 0.3F * (float)nb * randomSource.nextFloat();
                        this.level.playLocalSound(blockPos, SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.BLOCKS, bb, pb, false);
                    }

                    byte b = (byte)(j & 63);
                    IntProvider intProvider = UniformInt.of(0, nb);
                    wb = 0.005F;
                    Supplier<Vec3> supplier = () -> {
                        return new Vec3(Mth.nextDouble(randomSource, -0.004999999888241291, 0.004999999888241291), Mth.nextDouble(randomSource, -0.004999999888241291, 0.004999999888241291), Mth.nextDouble(randomSource, -0.004999999888241291, 0.004999999888241291));
                    };
                    if (b == 0) {
                        Direction[] var12 = Direction.values();
                        int var13 = var12.length;

                        for(int var14 = 0; var14 < var13; ++var14) {
                            Direction direction2 = var12[var14];
                            float rb = direction2 == Direction.DOWN ? 3.1415927F : 0.0F;
                            sb = direction2.getAxis() == Direction.Axis.Y ? 0.65 : 0.57;
                            ParticleUtils.spawnParticlesOnBlockFace(this.level, blockPos, new SculkChargeParticleOptions(rb), intProvider, direction2, supplier, sb);
                        }

                        return;
                    } else {
                        Iterator var54 = MultifaceBlock.unpack(b).iterator();

                        while(var54.hasNext()) {
                            Direction direction3 = (Direction)var54.next();
                            tb = direction3 == Direction.UP ? 3.1415927F : 0.0F;
                            ub = 0.35;
                            ParticleUtils.spawnParticlesOnBlockFace(this.level, blockPos, new SculkChargeParticleOptions(tb), intProvider, direction3, supplier, 0.35);
                        }

                        return;
                    }
                } else {
                    this.level.playLocalSound(blockPos, SoundEvents.SCULK_BLOCK_CHARGE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                    boolean bl = this.level.getBlockState(blockPos).isCollisionShapeFullBlock(this.level, blockPos);
                    int vb = bl ? 40 : 20;
                    wb = bl ? 0.45F : 0.25F;
                    nc = 0.07F;

                    for(int yb = 0; yb < vb; ++yb) {
                        float zb = 2.0F * randomSource.nextFloat() - 1.0F;
                        tb = 2.0F * randomSource.nextFloat() - 1.0F;
                        float bc = 2.0F * randomSource.nextFloat() - 1.0F;
                        this.level.addParticle(ParticleTypes.SCULK_CHARGE_POP, (double)blockPos.getX() + 0.5 + (double)(zb * wb), (double)blockPos.getY() + 0.5 + (double)(tb * wb), (double)blockPos.getZ() + 0.5 + (double)(bc * wb), (double)(zb * 0.07F), (double)(tb * 0.07F), (double)(bc * 0.07F));
                    }

                    return;
                }
            case 3007:
                for(m = 0; m < 10; ++m) {
                    this.level.addParticle(new ShriekParticleOption(m * 5), false, (double)blockPos.getX() + 0.5, (double)blockPos.getY() + SculkShriekerBlock.TOP_Y, (double)blockPos.getZ() + 0.5, 0.0, 0.0, 0.0);
                }

                BlockState blockState3 = this.level.getBlockState(blockPos);
                boolean bl2 = blockState3.hasProperty(BlockStateProperties.WATERLOGGED) && (Boolean)blockState3.getValue(BlockStateProperties.WATERLOGGED);
                if (!bl2) {
                    this.level.playLocalSound((double)blockPos.getX() + 0.5, (double)blockPos.getY() + SculkShriekerBlock.TOP_Y, (double)blockPos.getZ() + 0.5, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundSource.BLOCKS, 2.0F, 0.6F + this.level.random.nextFloat() * 0.4F, false);
                }
                break;
            case 3008:
                BlockState blockState2 = Block.stateById(j);
                Block var8 = blockState2.getBlock();
                if (var8 instanceof BrushableBlock brushableBlock) {
                    this.level.playLocalSound(blockPos, brushableBlock.getBrushCompletedSound(), SoundSource.PLAYERS, 1.0F, 1.0F, false);
                }

                this.level.addDestroyBlockEffect(blockPos, blockState2);
                break;
            case 3009:
                ParticleUtils.spawnParticlesOnBlockFaces(this.level, blockPos, ParticleTypes.EGG_CRACK, UniformInt.of(3, 6));
        }

    }

    public void destroyBlockProgress(int i, BlockPos blockPos, int j) {
        BlockDestructionProgress blockDestructionProgress2;
        if (j >= 0 && j < 10) {
            blockDestructionProgress2 = (BlockDestructionProgress)this.destroyingBlocks.get(i);
            if (blockDestructionProgress2 != null) {
                this.removeProgress(blockDestructionProgress2);
            }

            if (blockDestructionProgress2 == null || blockDestructionProgress2.getPos().getX() != blockPos.getX() || blockDestructionProgress2.getPos().getY() != blockPos.getY() || blockDestructionProgress2.getPos().getZ() != blockPos.getZ()) {
                blockDestructionProgress2 = new BlockDestructionProgress(i, blockPos);
                this.destroyingBlocks.put(i, blockDestructionProgress2);
            }

            blockDestructionProgress2.setProgress(j);
            blockDestructionProgress2.updateTick(this.ticks);
            ((SortedSet)this.destructionProgress.computeIfAbsent(blockDestructionProgress2.getPos().asLong(), (l) -> {
                return Sets.newTreeSet();
            })).add(blockDestructionProgress2);
        } else {
            blockDestructionProgress2 = (BlockDestructionProgress)this.destroyingBlocks.remove(i);
            if (blockDestructionProgress2 != null) {
                this.removeProgress(blockDestructionProgress2);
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

    public void updateGlobalBlockEntities(Collection<BlockEntity> collection, Collection<BlockEntity> collection2) {
        synchronized(this.globalBlockEntities) {
            this.globalBlockEntities.removeAll(collection);
            this.globalBlockEntities.addAll(collection2);
        }
    }

    public static int getLightColor(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos) {
        return getLightColor(blockAndTintGetter, blockAndTintGetter.getBlockState(blockPos), blockPos);
    }

    public static int getLightColor(BlockAndTintGetter blockAndTintGetter, BlockState blockState, BlockPos blockPos) {
        if (blockState.emissiveRendering(blockAndTintGetter, blockPos)) {
            return 15728880;
        } else {
            int i = blockAndTintGetter.getBrightness(LightLayer.SKY, blockPos);
            int j = blockAndTintGetter.getBrightness(LightLayer.BLOCK, blockPos);
            int k = blockState.getLightEmission();
            if (j < k) {
                j = k;
            }

            return i << 20 | j << 4;
        }
    }

    public boolean isChunkCompiled(BlockPos blockPos) {
        ChunkRenderDispatcher.RenderChunk renderChunk = this.viewArea.getRenderChunkAt(blockPos);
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
    public static class TransparencyShaderException extends RuntimeException {
        public TransparencyShaderException(String string, Throwable throwable) {
            super(string, throwable);
        }
    }

    @Environment(EnvType.CLIENT)
    private static class RenderChunkStorage {
        public final RenderInfoMap renderInfoMap;
        public final LinkedHashSet<RenderChunkInfo> renderChunks;

        public RenderChunkStorage(int i) {
            this.renderInfoMap = new RenderInfoMap(i);
            this.renderChunks = new LinkedHashSet(i);
        }
    }

    @Environment(EnvType.CLIENT)
    private static class RenderChunkInfo {
        final ChunkRenderDispatcher.RenderChunk chunk;
        private byte sourceDirections;
        byte directions;
        final int step;

        RenderChunkInfo(ChunkRenderDispatcher.RenderChunk renderChunk, @Nullable Direction direction, int i) {
            this.chunk = renderChunk;
            if (direction != null) {
                this.addSourceDirection(direction);
            }

            this.step = i;
        }

        public void setDirections(byte b, Direction direction) {
            this.directions = (byte)(this.directions | b | 1 << direction.ordinal());
        }

        public boolean hasDirection(Direction direction) {
            return (this.directions & 1 << direction.ordinal()) > 0;
        }

        public void addSourceDirection(Direction direction) {
            this.sourceDirections = (byte)(this.sourceDirections | this.sourceDirections | 1 << direction.ordinal());
        }

        public boolean hasSourceDirection(int i) {
            return (this.sourceDirections & 1 << i) > 0;
        }

        public boolean hasSourceDirections() {
            return this.sourceDirections != 0;
        }

        public boolean isAxisAlignedWith(int i, int j, int k) {
            BlockPos blockPos = this.chunk.getOrigin();
            return i == blockPos.getX() / 16 || k == blockPos.getZ() / 16 || j == blockPos.getY() / 16;
        }

        public int hashCode() {
            return this.chunk.getOrigin().hashCode();
        }

        public boolean equals(Object object) {
            if (!(object instanceof RenderChunkInfo renderChunkInfo)) {
                return false;
            } else {
                return this.chunk.getOrigin().equals(renderChunkInfo.chunk.getOrigin());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class RenderInfoMap {
        private final RenderChunkInfo[] infos;

        RenderInfoMap(int i) {
            this.infos = new RenderChunkInfo[i];
        }

        public void put(ChunkRenderDispatcher.RenderChunk renderChunk, RenderChunkInfo renderChunkInfo) {
            this.infos[renderChunk.index] = renderChunkInfo;
        }

        @Nullable
        public RenderChunkInfo get(ChunkRenderDispatcher.RenderChunk renderChunk) {
            int i = renderChunk.index;
            return i >= 0 && i < this.infos.length ? this.infos[i] : null;
        }
    }
}

