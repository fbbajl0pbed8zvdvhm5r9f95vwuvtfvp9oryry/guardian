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
import com.mojang.math.Matrix3f;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3d;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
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
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.SortedSet;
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
import net.minecraft.client.Option;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LevelRenderer implements ResourceManagerReloadListener, AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final int CHUNK_SIZE = 16;
    public static final int MAX_CHUNKS_WIDTH = 66;
    public static final int MAX_CHUNKS_AREA = 4356;
    private static final float SKY_DISC_RADIUS = 512.0F;
    private static final int MIN_FOG_DISTANCE = 32;
    private static final int RAIN_RADIUS = 10;
    private static final int RAIN_DIAMETER = 21;
    private static final int TRANSPARENT_SORT_COUNT = 15;
    private static final ResourceLocation MOON_LOCATION = new ResourceLocation("textures/environment/moon_phases.png");
    private static final ResourceLocation SUN_LOCATION = new ResourceLocation("textures/environment/sun.png");
    private static final ResourceLocation CLOUDS_LOCATION = new ResourceLocation("textures/environment/clouds.png");
    private static final ResourceLocation END_SKY_LOCATION = new ResourceLocation("textures/environment/end_sky.png");
    private static final ResourceLocation FORCEFIELD_LOCATION = new ResourceLocation("textures/misc/forcefield.png");
    private static final ResourceLocation RAIN_LOCATION = new ResourceLocation("textures/environment/rain.png");
    private static final ResourceLocation SNOW_LOCATION = new ResourceLocation("textures/environment/snow.png");
    public static final Direction[] DIRECTIONS = Direction.values();
    private final Minecraft minecraft;
    private final TextureManager textureManager;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private final BlockEntityRenderDispatcher blockEntityRenderDispatcher;
    private final RenderBuffers renderBuffers;
    private ClientLevel level;
    private Set<ChunkRenderDispatcher.RenderChunk> chunksToCompile = Sets.newLinkedHashSet();
    private final ObjectArrayList<LevelRenderer.RenderChunkInfo> renderChunks = new ObjectArrayList<>();
    /**
     * Global tile entities, always rendered (beacon, end teleporter, structures)
     */
    private final Set<BlockEntity> globalBlockEntities = Sets.newHashSet();
    private ViewArea viewArea;
    private LevelRenderer.RenderInfoMap renderInfoMap;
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
    /**
     * Currently playing sounds. Type: HashMap<ChunkCoordinates, ISound>
     */
    private final Map<BlockPos, SoundInstance> playingRecords = Maps.newHashMap();
    @Nullable
    private RenderTarget entityTarget;
    /**
     * Stores the shader group for the entity_outline shader
     */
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
    private CloudStatus prevCloudsType;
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
    private boolean needsUpdate = true;
    private int frameId;
    private int rainSoundTime;
    private final float[] rainSizeX = new float[1024];
    private final float[] rainSizeZ = new float[1024];

    public LevelRenderer(Minecraft minecraft, RenderBuffers renderBuffers) {
        this.minecraft = minecraft;
        this.entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
        this.blockEntityRenderDispatcher = minecraft.getBlockEntityRenderDispatcher();
        this.renderBuffers = renderBuffers;
        this.textureManager = minecraft.getTextureManager();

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

    private void renderSnowAndRain(LightTexture lightmap, float partialTicks, double x, double y, double z) {
        float f = this.minecraft.level.getRainLevel(partialTicks);
        if (!(f <= 0.0F)) {
            lightmap.turnOnLightLayer();
            Level level = this.minecraft.level;
            int i = Mth.floor(x);
            int j = Mth.floor(y);
            int k = Mth.floor(z);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuilder();
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            int l = 5;
            if (Minecraft.useFancyGraphics()) {
                l = 10;
            }

            RenderSystem.depthMask(Minecraft.useShaderTransparency());
            int m = -1;
            float g = this.ticks + partialTicks;
            RenderSystem.setShader(GameRenderer::getParticleShader);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for (int n = k - l; n <= k + l; n++) {
                for (int o = i - l; o <= i + l; o++) {
                    int p = (n - k + 16) * 32 + o - i + 16;
                    double d = this.rainSizeX[p] * 0.5;
                    double e = this.rainSizeZ[p] * 0.5;
                    mutableBlockPos.set(o, 0, n);
                    Biome biome = level.getBiome(mutableBlockPos);
                    if (biome.getPrecipitation() != Biome.Precipitation.NONE) {
                        int q = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, mutableBlockPos).getY();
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
                            Random random = new Random(o * o * 3121 + o * 45238971 ^ n * n * 418711 + n * 13761);
                            mutableBlockPos.set(o, r, n);
                            float h = biome.getTemperature(mutableBlockPos);
                            if (h >= 0.15F) {
                                if (m != 0) {
                                    if (m >= 0) {
                                        tesselator.end();
                                    }

                                    m = 0;
                                    RenderSystem.setShaderTexture(0, RAIN_LOCATION);
                                    bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
                                }

                                int u = this.ticks + o * o * 3121 + o * 45238971 + n * n * 418711 + n * 13761 & 31;
                                float v = -(u + partialTicks) / 32.0F * (3.0F + random.nextFloat());
                                double w = o + 0.5 - x;
                                double ab = n + 0.5 - z;
                                float bb = (float)Math.sqrt(w * w + ab * ab) / l;
                                float cb = ((1.0F - bb * bb) * 0.5F + 0.5F) * f;
                                mutableBlockPos.set(o, t, n);
                                int db = getLightColor(level, mutableBlockPos);
                                bufferBuilder.vertex(o - x - d + 0.5, s - y, n - z - e + 0.5)
                                    .uv(0.0F, r * 0.25F + v)
                                    .color(1.0F, 1.0F, 1.0F, cb)
                                    .uv2(db)
                                    .endVertex();
                                bufferBuilder.vertex(o - x + d + 0.5, s - y, n - z + e + 0.5)
                                    .uv(1.0F, r * 0.25F + v)
                                    .color(1.0F, 1.0F, 1.0F, cb)
                                    .uv2(db)
                                    .endVertex();
                                bufferBuilder.vertex(o - x + d + 0.5, r - y, n - z + e + 0.5)
                                    .uv(1.0F, s * 0.25F + v)
                                    .color(1.0F, 1.0F, 1.0F, cb)
                                    .uv2(db)
                                    .endVertex();
                                bufferBuilder.vertex(o - x - d + 0.5, r - y, n - z - e + 0.5)
                                    .uv(0.0F, s * 0.25F + v)
                                    .color(1.0F, 1.0F, 1.0F, cb)
                                    .uv2(db)
                                    .endVertex();
                            } else {
                                if (m != 1) {
                                    if (m >= 0) {
                                        tesselator.end();
                                    }

                                    m = 1;
                                    RenderSystem.setShaderTexture(0, SNOW_LOCATION);
                                    bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
                                }

                                float eb = -((this.ticks & 511) + partialTicks) / 512.0F;
                                float fb = (float)(random.nextDouble() + g * 0.01 * (float)random.nextGaussian());
                                float gb = (float)(random.nextDouble() + g * (float)random.nextGaussian() * 0.001);
                                double hb = o + 0.5 - x;
                                double ib = n + 0.5 - z;
                                float jb = (float)Math.sqrt(hb * hb + ib * ib) / l;
                                float kb = ((1.0F - jb * jb) * 0.3F + 0.5F) * f;
                                mutableBlockPos.set(o, t, n);
                                int lb = getLightColor(level, mutableBlockPos);
                                int mb = lb >> 16 & 65535;
                                int nb = lb & 65535;
                                int ob = (mb * 3 + 240) / 4;
                                int pb = (nb * 3 + 240) / 4;
                                bufferBuilder.vertex(o - x - d + 0.5, s - y, n - z - e + 0.5)
                                    .uv(0.0F + fb, r * 0.25F + eb + gb)
                                    .color(1.0F, 1.0F, 1.0F, kb)
                                    .uv2(pb, ob)
                                    .endVertex();
                                bufferBuilder.vertex(o - x + d + 0.5, s - y, n - z + e + 0.5)
                                    .uv(1.0F + fb, r * 0.25F + eb + gb)
                                    .color(1.0F, 1.0F, 1.0F, kb)
                                    .uv2(pb, ob)
                                    .endVertex();
                                bufferBuilder.vertex(o - x + d + 0.5, r - y, n - z + e + 0.5)
                                    .uv(1.0F + fb, s * 0.25F + eb + gb)
                                    .color(1.0F, 1.0F, 1.0F, kb)
                                    .uv2(pb, ob)
                                    .endVertex();
                                bufferBuilder.vertex(o - x - d + 0.5, r - y, n - z - e + 0.5)
                                    .uv(0.0F + fb, s * 0.25F + eb + gb)
                                    .color(1.0F, 1.0F, 1.0F, kb)
                                    .uv2(pb, ob)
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
            lightmap.turnOffLightLayer();
        }
    }

    public void tickRain(Camera activeRenderInfo) {
        float f = this.minecraft.level.getRainLevel(1.0F) / (Minecraft.useFancyGraphics() ? 1.0F : 2.0F);
        if (!(f <= 0.0F)) {
            Random random = new Random(this.ticks * 312987231L);
            LevelReader levelReader = this.minecraft.level;
            BlockPos blockPos = new BlockPos(activeRenderInfo.getPosition());
            BlockPos blockPos2 = null;
            int i = (int)(100.0F * f * f) / (this.minecraft.options.particles == ParticleStatus.DECREASED ? 2 : 1);

            for (int j = 0; j < i; j++) {
                int k = random.nextInt(21) - 10;
                int l = random.nextInt(21) - 10;
                BlockPos blockPos3 = levelReader.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPos.offset(k, 0, l)).below();
                Biome biome = levelReader.getBiome(blockPos3);
                if (blockPos3.getY() > levelReader.getMinBuildHeight()
                    && blockPos3.getY() <= blockPos.getY() + 10
                    && blockPos3.getY() >= blockPos.getY() - 10
                    && biome.getPrecipitation() == Biome.Precipitation.RAIN
                    && biome.getTemperature(blockPos3) >= 0.15F) {
                    blockPos2 = blockPos3;
                    if (this.minecraft.options.particles == ParticleStatus.MINIMAL) {
                        break;
                    }

                    double d = random.nextDouble();
                    double e = random.nextDouble();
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

            if (blockPos2 != null && random.nextInt(3) < this.rainSoundTime++) {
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

    /**
     * Creates the entity outline shader to be stored in RenderGlobal.entityOutlineShader
     */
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
                Component component;
                try {
                    component = new TextComponent(this.minecraft.getResourceManager().getResource(resourceLocation).getSourceName());
                } catch (IOException iOException) {
                    component = null;
                }

                this.minecraft.options.graphicsMode = GraphicsStatus.FANCY;
                this.minecraft.clearResourcePacksOnError(transparencyShaderException, component);
            } else {
                CrashReport crashReport = this.minecraft.fillReport(new CrashReport(string2, transparencyShaderException));
                this.minecraft.options.graphicsMode = GraphicsStatus.FANCY;
                this.minecraft.options.save();
                LOGGER.fatal(string2, transparencyShaderException);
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

        this.darkBuffer = new VertexBuffer();
        buildSkyDisc(bufferBuilder, -16.0F);
        this.darkBuffer.upload(bufferBuilder);
    }

    private void createLightSky() {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        if (this.skyBuffer != null) {
            this.skyBuffer.close();
        }

        this.skyBuffer = new VertexBuffer();
        buildSkyDisc(bufferBuilder, 16.0F);
        this.skyBuffer.upload(bufferBuilder);
    }

    private static void buildSkyDisc(BufferBuilder bufferBuilder, float f) {
        float g = Math.signum(f) * 512.0F;
        float h = 512.0F;
        RenderSystem.setShader(GameRenderer::getPositionShader);
        bufferBuilder.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
        bufferBuilder.vertex(0.0, f, 0.0).endVertex();

        for (int i = -180; i <= 180; i += 45) {
            bufferBuilder.vertex(g * Mth.cos(i * (float) (Math.PI / 180.0)), f, 512.0F * Mth.sin(i * (float) (Math.PI / 180.0))).endVertex();
        }

        bufferBuilder.end();
    }

    private void createStars() {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionShader);
        if (this.starBuffer != null) {
            this.starBuffer.close();
        }

        this.starBuffer = new VertexBuffer();
        this.drawStars(bufferBuilder);
        bufferBuilder.end();
        this.starBuffer.upload(bufferBuilder);
    }

    private void drawStars(BufferBuilder bufferBuilder) {
        Random random = new Random(10842L);
        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);

        for (int i = 0; i < 1500; i++) {
            double d = random.nextFloat() * 2.0F - 1.0F;
            double e = random.nextFloat() * 2.0F - 1.0F;
            double f = random.nextFloat() * 2.0F - 1.0F;
            double g = 0.15F + random.nextFloat() * 0.1F;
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
                double s = random.nextDouble() * Math.PI * 2.0;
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
                    bufferBuilder.vertex(j + fb, k + gb, l + hb).endVertex();
                }
            }
        }
    }

    /**
     * set null to clear
     */
    public void setLevel(@Nullable ClientLevel levelClient) {
        this.lastCameraX = Double.MIN_VALUE;
        this.lastCameraY = Double.MIN_VALUE;
        this.lastCameraZ = Double.MIN_VALUE;
        this.lastCameraChunkX = Integer.MIN_VALUE;
        this.lastCameraChunkY = Integer.MIN_VALUE;
        this.lastCameraChunkZ = Integer.MIN_VALUE;
        this.entityRenderDispatcher.setLevel(levelClient);
        this.level = levelClient;
        if (levelClient != null) {
            this.renderChunks.ensureCapacity(4356 * levelClient.getSectionsCount());
            this.allChanged();
        } else {
            this.chunksToCompile.clear();
            this.renderChunks.clear();
            if (this.viewArea != null) {
                this.viewArea.releaseAllBuffers();
                this.viewArea = null;
            }

            if (this.chunkRenderDispatcher != null) {
                this.chunkRenderDispatcher.dispose();
            }

            this.chunkRenderDispatcher = null;
            this.globalBlockEntities.clear();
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
     * Loads all the renderers and sets up the basic settings usage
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

            this.needsUpdate = true;
            this.generateClouds = true;
            ItemBlockRenderTypes.setFancy(Minecraft.useFancyGraphics());
            this.lastViewDistance = this.minecraft.options.renderDistance;
            if (this.viewArea != null) {
                this.viewArea.releaseAllBuffers();
            }

            this.resetChunksToCompile();
            synchronized (this.globalBlockEntities) {
                this.globalBlockEntities.clear();
            }

            this.viewArea = new ViewArea(this.chunkRenderDispatcher, this.level, this.minecraft.options.renderDistance, this);
            this.renderInfoMap = new LevelRenderer.RenderInfoMap(this.viewArea.chunks.length);
            if (this.level != null) {
                Entity entity = this.minecraft.getCameraEntity();
                if (entity != null) {
                    this.viewArea.repositionCamera(entity.getX(), entity.getZ());
                }
            }
        }
    }

    protected void resetChunksToCompile() {
        this.chunksToCompile.clear();
        this.chunkRenderDispatcher.blockUntilClear();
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
     * Gets the render info for use on the Debug screen
     */
    public String getChunkStatistics() {
        int i = this.viewArea.chunks.length;
        int j = this.countRenderedChunks();
        return String.format(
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

        for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunks) {
            if (!renderChunkInfo.chunk.getCompiledChunk().hasNoRenderableLayers()) {
                i++;
            }
        }

        return i;
    }

    /**
     * Gets the entities info for use on the Debug screen
     */
    public String getEntityStatistics() {
        return "E: " + this.renderedEntities + "/" + this.level.getEntityCount() + ", B: " + this.culledEntities;
    }

    private void setupRender(Camera activeRenderInfo, Frustum camera, boolean debugCamera, int frameCount, boolean playerSpectator) {
        Vec3 vec3 = activeRenderInfo.getPosition();
        if (this.minecraft.options.renderDistance != this.lastViewDistance) {
            this.allChanged();
        }

        this.level.getProfiler().push("camera");
        double d = this.minecraft.player.getX();
        double e = this.minecraft.player.getY();
        double f = this.minecraft.player.getZ();
        double g = d - this.lastCameraX;
        double h = e - this.lastCameraY;
        double i = f - this.lastCameraZ;
        int j = SectionPos.posToSectionCoord(d);
        int k = SectionPos.posToSectionCoord(e);
        int l = SectionPos.posToSectionCoord(f);
        if (this.lastCameraChunkX != j || this.lastCameraChunkY != k || this.lastCameraChunkZ != l || g * g + h * h + i * i > 16.0) {
            this.lastCameraX = d;
            this.lastCameraY = e;
            this.lastCameraZ = f;
            this.lastCameraChunkX = j;
            this.lastCameraChunkY = k;
            this.lastCameraChunkZ = l;
            this.viewArea.repositionCamera(d, f);
        }

        this.chunkRenderDispatcher.setCamera(vec3);
        this.level.getProfiler().popPush("cull");
        this.minecraft.getProfiler().popPush("culling");
        BlockPos blockPos = activeRenderInfo.getBlockPosition();
        ChunkRenderDispatcher.RenderChunk renderChunk = this.viewArea.getRenderChunkAt(blockPos);
        int m = 16;
        BlockPos blockPos2 = new BlockPos(Mth.floor(vec3.x / 16.0) * 16, Mth.floor(vec3.y / 16.0) * 16, Mth.floor(vec3.z / 16.0) * 16);
        float n = activeRenderInfo.getXRot();
        float o = activeRenderInfo.getYRot();
        this.needsUpdate = this.needsUpdate
            || !this.chunksToCompile.isEmpty()
            || vec3.x != this.prevCamX
            || vec3.y != this.prevCamY
            || vec3.z != this.prevCamZ
            || n != this.prevCamRotX
            || o != this.prevCamRotY;
        this.prevCamX = vec3.x;
        this.prevCamY = vec3.y;
        this.prevCamZ = vec3.z;
        this.prevCamRotX = n;
        this.prevCamRotY = o;
        this.minecraft.getProfiler().popPush("update");
        if (!debugCamera && this.needsUpdate) {
            this.needsUpdate = false;
            this.updateRenderChunks(camera, frameCount, playerSpectator, vec3, blockPos, renderChunk, 16, blockPos2);
        }

        this.minecraft.getProfiler().popPush("rebuildNear");
        Set<ChunkRenderDispatcher.RenderChunk> set = this.chunksToCompile;
        this.chunksToCompile = Sets.newLinkedHashSet();

        for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunks) {
            ChunkRenderDispatcher.RenderChunk renderChunk2 = renderChunkInfo.chunk;
            if (renderChunk2.isDirty() || set.contains(renderChunk2)) {
                this.needsUpdate = true;
                BlockPos blockPos3 = renderChunk2.getOrigin().offset(8, 8, 8);
                boolean bl = blockPos3.distSqr(blockPos) < 768.0;
                if (!renderChunk2.isDirtyFromPlayer() && !bl) {
                    this.chunksToCompile.add(renderChunk2);
                } else {
                    this.minecraft.getProfiler().push("build near");
                    this.chunkRenderDispatcher.rebuildChunkSync(renderChunk2);
                    renderChunk2.setNotDirty();
                    this.minecraft.getProfiler().pop();
                }
            }
        }

        this.chunksToCompile.addAll(set);
        this.minecraft.getProfiler().pop();
    }

    private void updateRenderChunks(
        Frustum frustum, int i, boolean bl, Vec3 vec3, BlockPos blockPos, ChunkRenderDispatcher.RenderChunk renderChunk, int j, BlockPos blockPos2
    ) {
        this.renderChunks.clear();
        Queue<LevelRenderer.RenderChunkInfo> queue = Queues.newArrayDeque();
        Entity.setViewScale(Mth.clamp(this.minecraft.options.renderDistance / 8.0, 1.0, 2.5) * this.minecraft.options.entityDistanceScaling);
        boolean bl2 = this.minecraft.smartCull;
        if (renderChunk == null) {
            int k = blockPos.getY() > this.level.getMinBuildHeight() ? this.level.getMaxBuildHeight() - 8 : this.level.getMinBuildHeight() + 8;
            int l = Mth.floor(vec3.x / j) * j;
            int m = Mth.floor(vec3.z / j) * j;
            List<LevelRenderer.RenderChunkInfo> list = Lists.newArrayList();

            for (int n = -this.lastViewDistance; n <= this.lastViewDistance; n++) {
                for (int o = -this.lastViewDistance; o <= this.lastViewDistance; o++) {
                    ChunkRenderDispatcher.RenderChunk renderChunk2 = this.viewArea
                        .getRenderChunkAt(new BlockPos(l + SectionPos.sectionToBlockCoord(n, 8), k, m + SectionPos.sectionToBlockCoord(o, 8)));
                    if (renderChunk2 != null && frustum.isVisible(renderChunk2.bb)) {
                        renderChunk2.setFrame(i);
                        list.add(new LevelRenderer.RenderChunkInfo(renderChunk2, null, 0));
                    }
                }
            }

            list.sort(Comparator.comparingDouble(renderChunkInfox -> blockPos.distSqr(renderChunkInfox.chunk.getOrigin().offset(8, 8, 8))));
            queue.addAll(list);
        } else {
            if (bl && this.level.getBlockState(blockPos).isSolidRender(this.level, blockPos)) {
                bl2 = false;
            }

            renderChunk.setFrame(i);
            queue.add(new LevelRenderer.RenderChunkInfo(renderChunk, null, 0));
        }

        this.minecraft.getProfiler().push("iteration");
        int p = this.minecraft.options.renderDistance;
        this.renderInfoMap.clear();

        while (!queue.isEmpty()) {
            LevelRenderer.RenderChunkInfo renderChunkInfo = queue.poll();
            ChunkRenderDispatcher.RenderChunk renderChunk3 = renderChunkInfo.chunk;
            this.renderChunks.add(renderChunkInfo);

            for (Direction direction : DIRECTIONS) {
                ChunkRenderDispatcher.RenderChunk renderChunk4 = this.getRelativeFrom(blockPos2, renderChunk3, direction);
                if (!bl2 || !renderChunkInfo.hasDirection(direction.getOpposite())) {
                    if (bl2 && renderChunkInfo.hasSourceDirections()) {
                        ChunkRenderDispatcher.CompiledChunk compiledChunk = renderChunk3.getCompiledChunk();
                        boolean bl3 = false;

                        for (int q = 0; q < DIRECTIONS.length; q++) {
                            if (renderChunkInfo.hasSourceDirection(q) && compiledChunk.facesCanSeeEachother(DIRECTIONS[q].getOpposite(), direction)) {
                                bl3 = true;
                                break;
                            }
                        }

                        if (!bl3) {
                            continue;
                        }
                    }

                    if (renderChunk4 != null && renderChunk4.hasAllNeighbors()) {
                        if (!renderChunk4.setFrame(i)) {
                            LevelRenderer.RenderChunkInfo renderChunkInfo2 = this.renderInfoMap.get(renderChunk4);
                            if (renderChunkInfo2 != null) {
                                renderChunkInfo2.addSourceDirection(direction);
                            }
                        } else if (frustum.isVisible(renderChunk4.bb)) {
                            LevelRenderer.RenderChunkInfo renderChunkInfo3 = new LevelRenderer.RenderChunkInfo(
                                renderChunk4, direction, renderChunkInfo.step + 1
                            );
                            renderChunkInfo3.setDirections(renderChunkInfo.directions, direction);
                            queue.add(renderChunkInfo3);
                            this.renderInfoMap.put(renderChunk4, renderChunkInfo3);
                        }
                    }
                }
            }
        }

        this.minecraft.getProfiler().pop();
    }

    /**
     * Returns RenderChunk offset from given RenderChunk in given direction, or null if it can't be seen by player at given BlockPos.
     */
    @Nullable
    private ChunkRenderDispatcher.RenderChunk getRelativeFrom(BlockPos playerPos, ChunkRenderDispatcher.RenderChunk renderChunkBase, Direction facing) {
        BlockPos blockPos = renderChunkBase.getRelativeOrigin(facing);
        if (Mth.abs(playerPos.getX() - blockPos.getX()) > this.lastViewDistance * 16) {
            return null;
        } else if (blockPos.getY() < this.level.getMinBuildHeight() || blockPos.getY() >= this.level.getMaxBuildHeight()) {
            return null;
        } else {
            return Mth.abs(playerPos.getZ() - blockPos.getZ()) > this.lastViewDistance * 16 ? null : this.viewArea.getRenderChunkAt(blockPos);
        }
    }

    private void captureFrustum(Matrix4f matrix4f, Matrix4f matrix4f2, double d, double e, double f, Frustum frustum) {
        this.capturedFrustum = frustum;
        Matrix4f matrix4f3 = matrix4f2.copy();
        matrix4f3.multiply(matrix4f);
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

        for (int i = 0; i < 8; i++) {
            this.frustumPoints[i].transform(matrix4f3);
            this.frustumPoints[i].perspectiveDivide();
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

    public void renderLevel(
        PoseStack matrixStack,
        float partialTicks,
        long finishTimeNano,
        boolean drawBlockOutline,
        Camera activeRenderInfo,
        GameRenderer gameRenderer,
        LightTexture lightmap,
        Matrix4f projection
    ) {
        RenderSystem.setShaderGameTime(this.level.getGameTime(), partialTicks);
        this.blockEntityRenderDispatcher.prepare(this.level, activeRenderInfo, this.minecraft.hitResult);
        this.entityRenderDispatcher.prepare(this.level, activeRenderInfo, this.minecraft.crosshairPickEntity);
        ProfilerFiller profilerFiller = this.level.getProfiler();
        profilerFiller.popPush("light_updates");
        this.minecraft.level.getChunkSource().getLightEngine().runUpdates(Integer.MAX_VALUE, true, true);
        Vec3 vec3 = activeRenderInfo.getPosition();
        double d = vec3.x();
        double e = vec3.y();
        double f = vec3.z();
        Matrix4f matrix4f = matrixStack.last().pose();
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
            this.captureFrustum(matrix4f, projection, vec3.x, vec3.y, vec3.z, bl ? new Frustum(matrix4f, projection) : frustum);
            this.captureFrustum = false;
        }

        profilerFiller.popPush("clear");
        FogRenderer.setupColor(
            activeRenderInfo, partialTicks, this.minecraft.level, this.minecraft.options.renderDistance, gameRenderer.getDarkenWorldAmount(partialTicks)
        );
        FogRenderer.levelFogColor();
        RenderSystem.clear(16640, Minecraft.ON_OSX);
        float g = gameRenderer.getRenderDistance();
        boolean bl2 = this.minecraft.level.effects().isFoggyAt(Mth.floor(d), Mth.floor(e)) || this.minecraft.gui.getBossOverlay().shouldCreateWorldFog();
        if (this.minecraft.options.renderDistance >= 4) {
            profilerFiller.popPush("sky");
            RenderSystem.setShader(GameRenderer::getPositionShader);
            this.renderSky(matrixStack, projection, partialTicks, () -> FogRenderer.setupFog(activeRenderInfo, FogRenderer.FogMode.FOG_SKY, g, bl2));
        }

        profilerFiller.popPush("fog");
        FogRenderer.setupFog(activeRenderInfo, FogRenderer.FogMode.FOG_TERRAIN, Math.max(g - 16.0F, 32.0F), bl2);
        profilerFiller.popPush("terrain_setup");
        this.setupRender(activeRenderInfo, frustum, bl, this.frameId++, this.minecraft.player.isSpectator());
        profilerFiller.popPush("updatechunks");
        int i = 30;
        int j = this.minecraft.options.framerateLimit;
        long l = 33333333L;
        long m;
        if (j == Option.FRAMERATE_LIMIT.getMaxValue()) {
            m = 0L;
        } else {
            m = 1000000000 / j;
        }

        long o = Util.getNanos() - finishTimeNano;
        long p = this.frameTimes.registerValueAndGetMean(o);
        long q = p * 3L / 2L;
        long r = Mth.clamp(q, m, 33333333L);
        this.compileChunksUntil(finishTimeNano + r);
        profilerFiller.popPush("terrain");
        this.renderChunkLayer(RenderType.solid(), matrixStack, d, e, f, projection);
        this.renderChunkLayer(RenderType.cutoutMipped(), matrixStack, d, e, f, projection);
        this.renderChunkLayer(RenderType.cutout(), matrixStack, d, e, f, projection);
        if (this.level.effects().constantAmbientLight()) {
            Lighting.setupNetherLevel(matrixStack.last().pose());
        } else {
            Lighting.setupLevel(matrixStack.last().pose());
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
            if ((this.entityRenderDispatcher.shouldRender(entity, frustum, d, e, f) || entity.hasIndirectPassenger(this.minecraft.player))
                && (
                    entity != activeRenderInfo.getEntity()
                        || activeRenderInfo.isDetached()
                        || activeRenderInfo.getEntity() instanceof LivingEntity && ((LivingEntity)activeRenderInfo.getEntity()).isSleeping()
                )
                && (!(entity instanceof LocalPlayer) || activeRenderInfo.getEntity() == entity)) {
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
                    int k = entity.getTeamColor();
                    int s = 255;
                    int t = k >> 16 & 0xFF;
                    int u = k >> 8 & 0xFF;
                    int v = k & 0xFF;
                    outlineBufferSource.setColor(t, u, v, 255);
                } else {
                    multiBufferSource = bufferSource;
                }

                this.renderEntity(entity, d, e, f, partialTicks, matrixStack, multiBufferSource);
            }
        }

        bufferSource.endLastBatch();
        this.checkPoseStack(matrixStack);
        bufferSource.endBatch(RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS));
        bufferSource.endBatch(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
        bufferSource.endBatch(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
        bufferSource.endBatch(RenderType.entitySmoothCutout(TextureAtlas.LOCATION_BLOCKS));
        profilerFiller.popPush("blockentities");

        for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunks) {
            List<BlockEntity> list = renderChunkInfo.chunk.getCompiledChunk().getRenderableBlockEntities();
            if (!list.isEmpty()) {
                for (BlockEntity blockEntity : list) {
                    BlockPos blockPos = blockEntity.getBlockPos();
                    MultiBufferSource multiBufferSource3 = bufferSource;
                    matrixStack.pushPose();
                    matrixStack.translate(blockPos.getX() - d, blockPos.getY() - e, blockPos.getZ() - f);
                    SortedSet<BlockDestructionProgress> sortedSet = this.destructionProgress.get(blockPos.asLong());
                    if (sortedSet != null && !sortedSet.isEmpty()) {
                        int w = sortedSet.last().getProgress();
                        if (w >= 0) {
                            PoseStack.Pose pose = matrixStack.last();
                            VertexConsumer vertexConsumer = new SheetedDecalTextureGenerator(
                                this.renderBuffers.crumblingBufferSource().getBuffer(ModelBakery.DESTROY_TYPES.get(w)), pose.pose(), pose.normal()
                            );
                            multiBufferSource3 = renderType -> {
                                VertexConsumer vertexConsumer2x = bufferSource.getBuffer(renderType);
                                return renderType.affectsCrumbling() ? VertexMultiConsumer.create(vertexConsumer, vertexConsumer2x) : vertexConsumer2x;
                            };
                        }
                    }

                    this.blockEntityRenderDispatcher.render(blockEntity, partialTicks, matrixStack, multiBufferSource3);
                    matrixStack.popPose();
                }
            }
        }

        synchronized (this.globalBlockEntities) {
            for (BlockEntity blockEntity2 : this.globalBlockEntities) {
                BlockPos blockPos2 = blockEntity2.getBlockPos();
                matrixStack.pushPose();
                matrixStack.translate(blockPos2.getX() - d, blockPos2.getY() - e, blockPos2.getZ() - f);
                this.blockEntityRenderDispatcher.render(blockEntity2, partialTicks, matrixStack, bufferSource);
                matrixStack.popPose();
            }
        }

        this.checkPoseStack(matrixStack);
        bufferSource.endBatch(RenderType.solid());
        bufferSource.endBatch(RenderType.endPortal());
        bufferSource.endBatch(RenderType.endGateway());
        bufferSource.endBatch(Sheets.solidBlockSheet());
        bufferSource.endBatch(Sheets.cutoutBlockSheet());
        bufferSource.endBatch(Sheets.bedSheet());
        bufferSource.endBatch(Sheets.shulkerBoxSheet());
        bufferSource.endBatch(Sheets.signSheet());
        bufferSource.endBatch(Sheets.chestSheet());
        this.renderBuffers.outlineBufferSource().endOutlineBatch();
        if (bl3) {
            this.entityEffect.process(partialTicks);
            this.minecraft.getMainRenderTarget().bindWrite(false);
        }

        profilerFiller.popPush("destroyProgress");

        for (Entry<SortedSet<BlockDestructionProgress>> entry : this.destructionProgress.long2ObjectEntrySet()) {
            BlockPos blockPos3 = BlockPos.of(entry.getLongKey());
            double h = blockPos3.getX() - d;
            double x = blockPos3.getY() - e;
            double y = blockPos3.getZ() - f;
            if (!(h * h + x * x + y * y > 1024.0)) {
                SortedSet<BlockDestructionProgress> sortedSet2 = entry.getValue();
                if (sortedSet2 != null && !sortedSet2.isEmpty()) {
                    int z = sortedSet2.last().getProgress();
                    matrixStack.pushPose();
                    matrixStack.translate(blockPos3.getX() - d, blockPos3.getY() - e, blockPos3.getZ() - f);
                    PoseStack.Pose pose2 = matrixStack.last();
                    VertexConsumer vertexConsumer2 = new SheetedDecalTextureGenerator(
                        this.renderBuffers.crumblingBufferSource().getBuffer(ModelBakery.DESTROY_TYPES.get(z)), pose2.pose(), pose2.normal()
                    );
                    this.minecraft
                        .getBlockRenderer()
                        .renderBreakingTexture(this.level.getBlockState(blockPos3), blockPos3, this.level, matrixStack, vertexConsumer2);
                    matrixStack.popPose();
                }
            }
        }

        this.checkPoseStack(matrixStack);
        HitResult hitResult = this.minecraft.hitResult;
        if (drawBlockOutline && hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
            profilerFiller.popPush("outline");
            BlockPos blockPos4 = ((BlockHitResult)hitResult).getBlockPos();
            BlockState blockState = this.level.getBlockState(blockPos4);
            if (!blockState.isAir() && this.level.getWorldBorder().isWithinBounds(blockPos4)) {
                VertexConsumer vertexConsumer3 = bufferSource.getBuffer(RenderType.lines());
                this.renderHitOutline(matrixStack, vertexConsumer3, activeRenderInfo.getEntity(), d, e, f, blockPos4, blockState);
            }
        }

        PoseStack poseStack = RenderSystem.getModelViewStack();
        poseStack.pushPose();
        poseStack.mulPoseMatrix(matrixStack.last().pose());
        RenderSystem.applyModelViewMatrix();
        this.minecraft.debugRenderer.render(matrixStack, bufferSource, d, e, f);
        poseStack.popPose();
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
            this.renderChunkLayer(RenderType.translucent(), matrixStack, d, e, f, projection);
            profilerFiller.popPush("string");
            this.renderChunkLayer(RenderType.tripwire(), matrixStack, d, e, f, projection);
            this.particlesTarget.clear(Minecraft.ON_OSX);
            this.particlesTarget.copyDepthFrom(this.minecraft.getMainRenderTarget());
            RenderStateShard.PARTICLES_TARGET.setupRenderState();
            profilerFiller.popPush("particles");
            this.minecraft.particleEngine.render(matrixStack, bufferSource, lightmap, activeRenderInfo, partialTicks);
            RenderStateShard.PARTICLES_TARGET.clearRenderState();
        } else {
            profilerFiller.popPush("translucent");
            if (this.translucentTarget != null) {
                this.translucentTarget.clear(Minecraft.ON_OSX);
            }

            this.renderChunkLayer(RenderType.translucent(), matrixStack, d, e, f, projection);
            bufferSource.endBatch(RenderType.lines());
            bufferSource.endBatch();
            profilerFiller.popPush("string");
            this.renderChunkLayer(RenderType.tripwire(), matrixStack, d, e, f, projection);
            profilerFiller.popPush("particles");
            this.minecraft.particleEngine.render(matrixStack, bufferSource, lightmap, activeRenderInfo, partialTicks);
        }

        poseStack.pushPose();
        poseStack.mulPoseMatrix(matrixStack.last().pose());
        RenderSystem.applyModelViewMatrix();
        if (this.minecraft.options.getCloudsType() != CloudStatus.OFF) {
            if (this.transparencyChain != null) {
                this.cloudsTarget.clear(Minecraft.ON_OSX);
                RenderStateShard.CLOUDS_TARGET.setupRenderState();
                profilerFiller.popPush("clouds");
                this.renderClouds(matrixStack, projection, partialTicks, d, e, f);
                RenderStateShard.CLOUDS_TARGET.clearRenderState();
            } else {
                profilerFiller.popPush("clouds");
                RenderSystem.setShader(GameRenderer::getPositionTexColorNormalShader);
                this.renderClouds(matrixStack, projection, partialTicks, d, e, f);
            }
        }

        if (this.transparencyChain != null) {
            RenderStateShard.WEATHER_TARGET.setupRenderState();
            profilerFiller.popPush("weather");
            this.renderSnowAndRain(lightmap, partialTicks, d, e, f);
            this.renderWorldBorder(activeRenderInfo);
            RenderStateShard.WEATHER_TARGET.clearRenderState();
            this.transparencyChain.process(partialTicks);
            this.minecraft.getMainRenderTarget().bindWrite(false);
        } else {
            RenderSystem.depthMask(false);
            profilerFiller.popPush("weather");
            this.renderSnowAndRain(lightmap, partialTicks, d, e, f);
            this.renderWorldBorder(activeRenderInfo);
            RenderSystem.depthMask(true);
        }

        this.renderDebug(activeRenderInfo);
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        poseStack.popPose();
        RenderSystem.applyModelViewMatrix();
        FogRenderer.setupNoFog();
    }

    private void checkPoseStack(PoseStack matrixStack) {
        if (!matrixStack.clear()) {
            throw new IllegalStateException("Pose stack not empty");
        }
    }

    private void renderEntity(Entity entity, double camX, double camY, double camZ, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer) {
        double d = Mth.lerp(partialTicks, entity.xOld, entity.getX());
        double e = Mth.lerp(partialTicks, entity.yOld, entity.getY());
        double f = Mth.lerp(partialTicks, entity.zOld, entity.getZ());
        float g = Mth.lerp(partialTicks, entity.yRotO, entity.getYRot());
        this.entityRenderDispatcher
            .render(
                entity,
                d - camX,
                e - camY,
                f - camZ,
                g,
                partialTicks,
                matrixStack,
                buffer,
                this.entityRenderDispatcher.getPackedLightCoords(entity, partialTicks)
            );
    }

    private void renderChunkLayer(RenderType renderType, PoseStack poseStack, double d, double e, double f, Matrix4f matrix4f) {
        RenderSystem.assertThread(RenderSystem::isOnRenderThread);
        renderType.setupRenderState();
        if (renderType == RenderType.translucent()) {
            this.minecraft.getProfiler().push("translucent_sort");
            double g = d - this.xTransparentOld;
            double h = e - this.yTransparentOld;
            double i = f - this.zTransparentOld;
            if (g * g + h * h + i * i > 1.0) {
                this.xTransparentOld = d;
                this.yTransparentOld = e;
                this.zTransparentOld = f;
                int j = 0;

                for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunks) {
                    if (j < 15 && renderChunkInfo.chunk.resortTransparency(renderType, this.chunkRenderDispatcher)) {
                        j++;
                    }
                }
            }

            this.minecraft.getProfiler().pop();
        }

        this.minecraft.getProfiler().push("filterempty");
        this.minecraft.getProfiler().popPush(() -> "render_" + renderType);
        boolean bl = renderType != RenderType.translucent();
        ObjectListIterator<LevelRenderer.RenderChunkInfo> objectListIterator = this.renderChunks.listIterator(bl ? 0 : this.renderChunks.size());
        VertexFormat vertexFormat = renderType.format();
        ShaderInstance shaderInstance = RenderSystem.getShader();
        BufferUploader.reset();

        for (int k = 0; k < 12; k++) {
            int l = RenderSystem.getShaderTexture(k);
            shaderInstance.setSampler("Sampler" + k, l);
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

        if (shaderInstance.FOG_START != null) {
            shaderInstance.FOG_START.set(RenderSystem.getShaderFogStart());
        }

        if (shaderInstance.FOG_END != null) {
            shaderInstance.FOG_END.set(RenderSystem.getShaderFogEnd());
        }

        if (shaderInstance.FOG_COLOR != null) {
            shaderInstance.FOG_COLOR.set(RenderSystem.getShaderFogColor());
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
        boolean bl2 = false;

        while (bl ? objectListIterator.hasNext() : objectListIterator.hasPrevious()) {
            LevelRenderer.RenderChunkInfo renderChunkInfo2 = bl ? objectListIterator.next() : objectListIterator.previous();
            ChunkRenderDispatcher.RenderChunk renderChunk = renderChunkInfo2.chunk;
            if (!renderChunk.getCompiledChunk().isEmpty(renderType)) {
                VertexBuffer vertexBuffer = renderChunk.getBuffer(renderType);
                BlockPos blockPos = renderChunk.getOrigin();
                if (uniform != null) {
                    uniform.set((float)(blockPos.getX() - d), (float)(blockPos.getY() - e), (float)(blockPos.getZ() - f));
                    uniform.upload();
                }

                vertexBuffer.drawChunkLayer();
                bl2 = true;
            }
        }

        if (uniform != null) {
            uniform.set(Vector3f.ZERO);
        }

        shaderInstance.clear();
        if (bl2) {
            vertexFormat.clearBufferState();
        }

        VertexBuffer.unbind();
        VertexBuffer.unbindVertexArray();
        this.minecraft.getProfiler().pop();
        renderType.clearRenderState();
    }

    private void renderDebug(Camera activeRenderInfo) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        if (this.minecraft.chunkPath || this.minecraft.chunkVisibility) {
            double d = activeRenderInfo.getPosition().x();
            double e = activeRenderInfo.getPosition().y();
            double f = activeRenderInfo.getPosition().z();
            RenderSystem.depthMask(true);
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableTexture();

            for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunks) {
                ChunkRenderDispatcher.RenderChunk renderChunk = renderChunkInfo.chunk;
                BlockPos blockPos = renderChunk.getOrigin();
                PoseStack poseStack = RenderSystem.getModelViewStack();
                poseStack.pushPose();
                poseStack.translate(blockPos.getX() - d, blockPos.getY() - e, blockPos.getZ() - f);
                RenderSystem.applyModelViewMatrix();
                if (this.minecraft.chunkPath) {
                    bufferBuilder.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
                    RenderSystem.lineWidth(10.0F);
                    int i = renderChunkInfo.step == 0 ? 0 : Mth.hsvToRgb(renderChunkInfo.step / 50.0F, 0.9F, 0.9F);
                    int j = i >> 16 & 0xFF;
                    int k = i >> 8 & 0xFF;
                    int l = i & 0xFF;

                    for (int m = 0; m < DIRECTIONS.length; m++) {
                        if (renderChunkInfo.hasSourceDirection(m)) {
                            Direction direction = DIRECTIONS[m];
                            bufferBuilder.vertex(8.0, 8.0, 8.0).color(j, k, l, 255).endVertex();
                            bufferBuilder.vertex(8 - 16 * direction.getStepX(), 8 - 16 * direction.getStepY(), 8 - 16 * direction.getStepZ())
                                .color(j, k, l, 255)
                                .endVertex();
                        }
                    }

                    tesselator.end();
                    RenderSystem.lineWidth(1.0F);
                }

                if (this.minecraft.chunkVisibility && !renderChunk.getCompiledChunk().hasNoRenderableLayers()) {
                    bufferBuilder.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
                    RenderSystem.lineWidth(10.0F);
                    int n = 0;

                    for (Direction direction2 : DIRECTIONS) {
                        for (Direction direction3 : DIRECTIONS) {
                            boolean bl = renderChunk.getCompiledChunk().facesCanSeeEachother(direction2, direction3);
                            if (!bl) {
                                n++;
                                bufferBuilder.vertex(8 + 8 * direction2.getStepX(), 8 + 8 * direction2.getStepY(), 8 + 8 * direction2.getStepZ())
                                    .color(1, 0, 0, 1)
                                    .endVertex();
                                bufferBuilder.vertex(8 + 8 * direction3.getStepX(), 8 + 8 * direction3.getStepY(), 8 + 8 * direction3.getStepZ())
                                    .color(1, 0, 0, 1)
                                    .endVertex();
                            }
                        }
                    }

                    tesselator.end();
                    RenderSystem.lineWidth(1.0F);
                    if (n > 0) {
                        bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
                        float g = 0.5F;
                        float h = 0.2F;
                        bufferBuilder.vertex(0.5, 15.5, 0.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(15.5, 15.5, 0.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(15.5, 15.5, 15.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(0.5, 15.5, 15.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(0.5, 0.5, 15.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(15.5, 0.5, 15.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(15.5, 0.5, 0.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(0.5, 0.5, 0.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(0.5, 15.5, 0.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(0.5, 15.5, 15.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(0.5, 0.5, 15.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(0.5, 0.5, 0.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(15.5, 0.5, 0.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(15.5, 0.5, 15.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(15.5, 15.5, 15.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(15.5, 15.5, 0.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(0.5, 0.5, 0.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(15.5, 0.5, 0.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(15.5, 15.5, 0.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(0.5, 15.5, 0.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(0.5, 15.5, 15.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(15.5, 15.5, 15.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(15.5, 0.5, 15.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        bufferBuilder.vertex(0.5, 0.5, 15.5).color(0.9F, 0.9F, 0.0F, 0.2F).endVertex();
                        tesselator.end();
                    }
                }

                poseStack.popPose();
                RenderSystem.applyModelViewMatrix();
            }

            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.enableTexture();
        }

        if (this.capturedFrustum != null) {
            RenderSystem.disableCull();
            RenderSystem.disableTexture();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.lineWidth(10.0F);
            PoseStack poseStack2 = RenderSystem.getModelViewStack();
            poseStack2.pushPose();
            poseStack2.translate(
                (float)(this.frustumPos.x - activeRenderInfo.getPosition().x),
                (float)(this.frustumPos.y - activeRenderInfo.getPosition().y),
                (float)(this.frustumPos.z - activeRenderInfo.getPosition().z)
            );
            RenderSystem.applyModelViewMatrix();
            RenderSystem.depthMask(true);
            bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            this.addFrustumQuad(bufferBuilder, 0, 1, 2, 3, 0, 1, 1);
            this.addFrustumQuad(bufferBuilder, 4, 5, 6, 7, 1, 0, 0);
            this.addFrustumQuad(bufferBuilder, 0, 1, 5, 4, 1, 1, 0);
            this.addFrustumQuad(bufferBuilder, 2, 3, 7, 6, 0, 0, 1);
            this.addFrustumQuad(bufferBuilder, 0, 4, 7, 3, 0, 1, 0);
            this.addFrustumQuad(bufferBuilder, 1, 5, 6, 2, 1, 0, 1);
            tesselator.end();
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getPositionShader);
            bufferBuilder.begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            this.addFrustumVertex(bufferBuilder, 0);
            this.addFrustumVertex(bufferBuilder, 1);
            this.addFrustumVertex(bufferBuilder, 1);
            this.addFrustumVertex(bufferBuilder, 2);
            this.addFrustumVertex(bufferBuilder, 2);
            this.addFrustumVertex(bufferBuilder, 3);
            this.addFrustumVertex(bufferBuilder, 3);
            this.addFrustumVertex(bufferBuilder, 0);
            this.addFrustumVertex(bufferBuilder, 4);
            this.addFrustumVertex(bufferBuilder, 5);
            this.addFrustumVertex(bufferBuilder, 5);
            this.addFrustumVertex(bufferBuilder, 6);
            this.addFrustumVertex(bufferBuilder, 6);
            this.addFrustumVertex(bufferBuilder, 7);
            this.addFrustumVertex(bufferBuilder, 7);
            this.addFrustumVertex(bufferBuilder, 4);
            this.addFrustumVertex(bufferBuilder, 0);
            this.addFrustumVertex(bufferBuilder, 4);
            this.addFrustumVertex(bufferBuilder, 1);
            this.addFrustumVertex(bufferBuilder, 5);
            this.addFrustumVertex(bufferBuilder, 2);
            this.addFrustumVertex(bufferBuilder, 6);
            this.addFrustumVertex(bufferBuilder, 3);
            this.addFrustumVertex(bufferBuilder, 7);
            tesselator.end();
            poseStack2.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.enableTexture();
            RenderSystem.lineWidth(1.0F);
        }
    }

    private void addFrustumVertex(VertexConsumer buffer, int vertex) {
        buffer.vertex(this.frustumPoints[vertex].x(), this.frustumPoints[vertex].y(), this.frustumPoints[vertex].z()).endVertex();
    }

    private void addFrustumQuad(VertexConsumer buffer, int vertex1, int vertex2, int vertex3, int vertex4, int red, int green, int blue) {
        float f = 0.25F;
        buffer.vertex(this.frustumPoints[vertex1].x(), this.frustumPoints[vertex1].y(), this.frustumPoints[vertex1].z())
            .color(red, green, blue, 0.25F)
            .endVertex();
        buffer.vertex(this.frustumPoints[vertex2].x(), this.frustumPoints[vertex2].y(), this.frustumPoints[vertex2].z())
            .color(red, green, blue, 0.25F)
            .endVertex();
        buffer.vertex(this.frustumPoints[vertex3].x(), this.frustumPoints[vertex3].y(), this.frustumPoints[vertex3].z())
            .color(red, green, blue, 0.25F)
            .endVertex();
        buffer.vertex(this.frustumPoints[vertex4].x(), this.frustumPoints[vertex4].y(), this.frustumPoints[vertex4].z())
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

    private void renderEndSky(PoseStack matrixStack) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, END_SKY_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();

        for (int i = 0; i < 6; i++) {
            matrixStack.pushPose();
            if (i == 1) {
                matrixStack.mulPose(Vector3f.XP.rotationDegrees(90.0F));
            }

            if (i == 2) {
                matrixStack.mulPose(Vector3f.XP.rotationDegrees(-90.0F));
            }

            if (i == 3) {
                matrixStack.mulPose(Vector3f.XP.rotationDegrees(180.0F));
            }

            if (i == 4) {
                matrixStack.mulPose(Vector3f.ZP.rotationDegrees(90.0F));
            }

            if (i == 5) {
                matrixStack.mulPose(Vector3f.ZP.rotationDegrees(-90.0F));
            }

            Matrix4f matrix4f = matrixStack.last().pose();
            bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            bufferBuilder.vertex(matrix4f, -100.0F, -100.0F, -100.0F).uv(0.0F, 0.0F).color(40, 40, 40, 255).endVertex();
            bufferBuilder.vertex(matrix4f, -100.0F, -100.0F, 100.0F).uv(0.0F, 16.0F).color(40, 40, 40, 255).endVertex();
            bufferBuilder.vertex(matrix4f, 100.0F, -100.0F, 100.0F).uv(16.0F, 16.0F).color(40, 40, 40, 255).endVertex();
            bufferBuilder.vertex(matrix4f, 100.0F, -100.0F, -100.0F).uv(16.0F, 0.0F).color(40, 40, 40, 255).endVertex();
            tesselator.end();
            matrixStack.popPose();
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    public void renderSky(PoseStack poseStack, Matrix4f matrix4f, float f, Runnable runnable) {
        runnable.run();
        if (this.minecraft.level.effects().skyType() == DimensionSpecialEffects.SkyType.END) {
            this.renderEndSky(poseStack);
        } else if (this.minecraft.level.effects().skyType() == DimensionSpecialEffects.SkyType.NORMAL) {
            RenderSystem.disableTexture();
            Vec3 vec3 = this.level.getSkyColor(this.minecraft.gameRenderer.getMainCamera().getPosition(), f);
            float g = (float)vec3.x;
            float h = (float)vec3.y;
            float i = (float)vec3.z;
            FogRenderer.levelFogColor();
            BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
            RenderSystem.depthMask(false);
            RenderSystem.setShaderColor(g, h, i, 1.0F);
            ShaderInstance shaderInstance = RenderSystem.getShader();
            this.skyBuffer.drawWithShader(poseStack.last().pose(), matrix4f, shaderInstance);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            float[] fs = this.level.effects().getSunriseColor(this.level.getTimeOfDay(f), f);
            if (fs != null) {
                RenderSystem.setShader(GameRenderer::getPositionColorShader);
                RenderSystem.disableTexture();
                RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
                poseStack.pushPose();
                poseStack.mulPose(Vector3f.XP.rotationDegrees(90.0F));
                float j = Mth.sin(this.level.getSunAngle(f)) < 0.0F ? 180.0F : 0.0F;
                poseStack.mulPose(Vector3f.ZP.rotationDegrees(j));
                poseStack.mulPose(Vector3f.ZP.rotationDegrees(90.0F));
                float k = fs[0];
                float l = fs[1];
                float m = fs[2];
                Matrix4f matrix4f2 = poseStack.last().pose();
                bufferBuilder.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
                bufferBuilder.vertex(matrix4f2, 0.0F, 100.0F, 0.0F).color(k, l, m, fs[3]).endVertex();
                int n = 16;

                for (int o = 0; o <= 16; o++) {
                    float p = o * (float) (Math.PI * 2) / 16.0F;
                    float q = Mth.sin(p);
                    float r = Mth.cos(p);
                    bufferBuilder.vertex(matrix4f2, q * 120.0F, r * 120.0F, -r * 40.0F * fs[3]).color(fs[0], fs[1], fs[2], 0.0F).endVertex();
                }

                bufferBuilder.end();
                BufferUploader.end(bufferBuilder);
                poseStack.popPose();
            }

            RenderSystem.enableTexture();
            RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
            );
            poseStack.pushPose();
            float s = 1.0F - this.level.getRainLevel(f);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, s);
            poseStack.mulPose(Vector3f.YP.rotationDegrees(-90.0F));
            poseStack.mulPose(Vector3f.XP.rotationDegrees(this.level.getTimeOfDay(f) * 360.0F));
            Matrix4f matrix4f3 = poseStack.last().pose();
            float t = 30.0F;
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, SUN_LOCATION);
            bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(matrix4f3, -t, 100.0F, -t).uv(0.0F, 0.0F).endVertex();
            bufferBuilder.vertex(matrix4f3, t, 100.0F, -t).uv(1.0F, 0.0F).endVertex();
            bufferBuilder.vertex(matrix4f3, t, 100.0F, t).uv(1.0F, 1.0F).endVertex();
            bufferBuilder.vertex(matrix4f3, -t, 100.0F, t).uv(0.0F, 1.0F).endVertex();
            bufferBuilder.end();
            BufferUploader.end(bufferBuilder);
            t = 20.0F;
            RenderSystem.setShaderTexture(0, MOON_LOCATION);
            int u = this.level.getMoonPhase();
            int v = u % 4;
            int w = u / 4 % 2;
            float x = (v + 0) / 4.0F;
            float y = (w + 0) / 2.0F;
            float z = (v + 1) / 4.0F;
            float ab = (w + 1) / 2.0F;
            bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(matrix4f3, -t, -100.0F, t).uv(z, ab).endVertex();
            bufferBuilder.vertex(matrix4f3, t, -100.0F, t).uv(x, ab).endVertex();
            bufferBuilder.vertex(matrix4f3, t, -100.0F, -t).uv(x, y).endVertex();
            bufferBuilder.vertex(matrix4f3, -t, -100.0F, -t).uv(z, y).endVertex();
            bufferBuilder.end();
            BufferUploader.end(bufferBuilder);
            RenderSystem.disableTexture();
            float bb = this.level.getStarBrightness(f) * s;
            if (bb > 0.0F) {
                RenderSystem.setShaderColor(bb, bb, bb, bb);
                FogRenderer.setupNoFog();
                this.starBuffer.drawWithShader(poseStack.last().pose(), matrix4f, GameRenderer.getPositionShader());
                runnable.run();
            }

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            poseStack.popPose();
            RenderSystem.disableTexture();
            RenderSystem.setShaderColor(0.0F, 0.0F, 0.0F, 1.0F);
            double d = this.minecraft.player.getEyePosition(f).y - this.level.getLevelData().getHorizonHeight(this.level);
            if (d < 0.0) {
                poseStack.pushPose();
                poseStack.translate(0.0, 12.0, 0.0);
                this.darkBuffer.drawWithShader(poseStack.last().pose(), matrix4f, shaderInstance);
                poseStack.popPose();
            }

            if (this.level.effects().hasGround()) {
                RenderSystem.setShaderColor(g * 0.2F + 0.04F, h * 0.2F + 0.04F, i * 0.6F + 0.1F, 1.0F);
            } else {
                RenderSystem.setShaderColor(g, h, i, 1.0F);
            }

            RenderSystem.enableTexture();
            RenderSystem.depthMask(true);
        }
    }

    public void renderClouds(PoseStack poseStack, Matrix4f matrix4f, float f, double d, double e, double g) {
        float h = this.level.effects().getCloudHeight();
        if (!Float.isNaN(h)) {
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
            float i = 12.0F;
            float j = 4.0F;
            double k = 2.0E-4;
            double l = (this.ticks + f) * 0.03F;
            double m = (d + l) / 12.0;
            double n = h - (float)e + 0.33F;
            double o = g / 12.0 + 0.33F;
            m -= Mth.floor(m / 2048.0) * 2048;
            o -= Mth.floor(o / 2048.0) * 2048;
            float p = (float)(m - Mth.floor(m));
            float q = (float)(n / 4.0 - Mth.floor(n / 4.0)) * 4.0F;
            float r = (float)(o - Mth.floor(o));
            Vec3 vec3 = this.level.getCloudColor(f);
            int s = (int)Math.floor(m);
            int t = (int)Math.floor(n / 4.0);
            int u = (int)Math.floor(o);
            if (s != this.prevCloudX
                || t != this.prevCloudY
                || u != this.prevCloudZ
                || this.minecraft.options.getCloudsType() != this.prevCloudsType
                || this.prevCloudColor.distanceToSqr(vec3) > 2.0E-4) {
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

                this.cloudBuffer = new VertexBuffer();
                this.buildClouds(bufferBuilder, m, n, o, vec3);
                bufferBuilder.end();
                this.cloudBuffer.upload(bufferBuilder);
            }

            RenderSystem.setShader(GameRenderer::getPositionTexColorNormalShader);
            RenderSystem.setShaderTexture(0, CLOUDS_LOCATION);
            FogRenderer.levelFogColor();
            poseStack.pushPose();
            poseStack.scale(12.0F, 1.0F, 12.0F);
            poseStack.translate(-p, q, -r);
            if (this.cloudBuffer != null) {
                int v = this.prevCloudsType == CloudStatus.FANCY ? 0 : 1;

                for (int w = v; w < 2; w++) {
                    if (w == 0) {
                        RenderSystem.colorMask(false, false, false, false);
                    } else {
                        RenderSystem.colorMask(true, true, true, true);
                    }

                    ShaderInstance shaderInstance = RenderSystem.getShader();
                    this.cloudBuffer.drawWithShader(poseStack.last().pose(), matrix4f, shaderInstance);
                }
            }

            poseStack.popPose();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
        }
    }

    private void buildClouds(BufferBuilder buffer, double cloudsX, double cloudsY, double cloudsZ, Vec3 cloudsColor) {
        float f = 4.0F;
        float g = 0.00390625F;
        int i = 8;
        int j = 4;
        float h = 9.765625E-4F;
        float k = Mth.floor(cloudsX) * 0.00390625F;
        float l = Mth.floor(cloudsZ) * 0.00390625F;
        float m = (float)cloudsColor.x;
        float n = (float)cloudsColor.y;
        float o = (float)cloudsColor.z;
        float p = m * 0.9F;
        float q = n * 0.9F;
        float r = o * 0.9F;
        float s = m * 0.7F;
        float t = n * 0.7F;
        float u = o * 0.7F;
        float v = m * 0.8F;
        float w = n * 0.8F;
        float x = o * 0.8F;
        RenderSystem.setShader(GameRenderer::getPositionTexColorNormalShader);
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        float y = (float)Math.floor(cloudsY / 4.0) * 4.0F;
        if (this.prevCloudsType == CloudStatus.FANCY) {
            for (int z = -3; z <= 4; z++) {
                for (int ab = -3; ab <= 4; ab++) {
                    float bb = z * 8;
                    float cb = ab * 8;
                    if (y > -5.0F) {
                        buffer.vertex(bb + 0.0F, y + 0.0F, cb + 8.0F)
                            .uv((bb + 0.0F) * 0.00390625F + k, (cb + 8.0F) * 0.00390625F + l)
                            .color(s, t, u, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .endVertex();
                        buffer.vertex(bb + 8.0F, y + 0.0F, cb + 8.0F)
                            .uv((bb + 8.0F) * 0.00390625F + k, (cb + 8.0F) * 0.00390625F + l)
                            .color(s, t, u, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .endVertex();
                        buffer.vertex(bb + 8.0F, y + 0.0F, cb + 0.0F)
                            .uv((bb + 8.0F) * 0.00390625F + k, (cb + 0.0F) * 0.00390625F + l)
                            .color(s, t, u, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .endVertex();
                        buffer.vertex(bb + 0.0F, y + 0.0F, cb + 0.0F)
                            .uv((bb + 0.0F) * 0.00390625F + k, (cb + 0.0F) * 0.00390625F + l)
                            .color(s, t, u, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .endVertex();
                    }

                    if (y <= 5.0F) {
                        buffer.vertex(bb + 0.0F, y + 4.0F - 9.765625E-4F, cb + 8.0F)
                            .uv((bb + 0.0F) * 0.00390625F + k, (cb + 8.0F) * 0.00390625F + l)
                            .color(m, n, o, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .endVertex();
                        buffer.vertex(bb + 8.0F, y + 4.0F - 9.765625E-4F, cb + 8.0F)
                            .uv((bb + 8.0F) * 0.00390625F + k, (cb + 8.0F) * 0.00390625F + l)
                            .color(m, n, o, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .endVertex();
                        buffer.vertex(bb + 8.0F, y + 4.0F - 9.765625E-4F, cb + 0.0F)
                            .uv((bb + 8.0F) * 0.00390625F + k, (cb + 0.0F) * 0.00390625F + l)
                            .color(m, n, o, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .endVertex();
                        buffer.vertex(bb + 0.0F, y + 4.0F - 9.765625E-4F, cb + 0.0F)
                            .uv((bb + 0.0F) * 0.00390625F + k, (cb + 0.0F) * 0.00390625F + l)
                            .color(m, n, o, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .endVertex();
                    }

                    if (z > -1) {
                        for (int db = 0; db < 8; db++) {
                            buffer.vertex(bb + db + 0.0F, y + 0.0F, cb + 8.0F)
                                .uv((bb + db + 0.5F) * 0.00390625F + k, (cb + 8.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .endVertex();
                            buffer.vertex(bb + db + 0.0F, y + 4.0F, cb + 8.0F)
                                .uv((bb + db + 0.5F) * 0.00390625F + k, (cb + 8.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .endVertex();
                            buffer.vertex(bb + db + 0.0F, y + 4.0F, cb + 0.0F)
                                .uv((bb + db + 0.5F) * 0.00390625F + k, (cb + 0.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .endVertex();
                            buffer.vertex(bb + db + 0.0F, y + 0.0F, cb + 0.0F)
                                .uv((bb + db + 0.5F) * 0.00390625F + k, (cb + 0.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .endVertex();
                        }
                    }

                    if (z <= 1) {
                        for (int eb = 0; eb < 8; eb++) {
                            buffer.vertex(bb + eb + 1.0F - 9.765625E-4F, y + 0.0F, cb + 8.0F)
                                .uv((bb + eb + 0.5F) * 0.00390625F + k, (cb + 8.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .endVertex();
                            buffer.vertex(bb + eb + 1.0F - 9.765625E-4F, y + 4.0F, cb + 8.0F)
                                .uv((bb + eb + 0.5F) * 0.00390625F + k, (cb + 8.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .endVertex();
                            buffer.vertex(bb + eb + 1.0F - 9.765625E-4F, y + 4.0F, cb + 0.0F)
                                .uv((bb + eb + 0.5F) * 0.00390625F + k, (cb + 0.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .endVertex();
                            buffer.vertex(bb + eb + 1.0F - 9.765625E-4F, y + 0.0F, cb + 0.0F)
                                .uv((bb + eb + 0.5F) * 0.00390625F + k, (cb + 0.0F) * 0.00390625F + l)
                                .color(p, q, r, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .endVertex();
                        }
                    }

                    if (ab > -1) {
                        for (int fb = 0; fb < 8; fb++) {
                            buffer.vertex(bb + 0.0F, y + 4.0F, cb + fb + 0.0F)
                                .uv((bb + 0.0F) * 0.00390625F + k, (cb + fb + 0.5F) * 0.00390625F + l)
                                .color(v, w, x, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .endVertex();
                            buffer.vertex(bb + 8.0F, y + 4.0F, cb + fb + 0.0F)
                                .uv((bb + 8.0F) * 0.00390625F + k, (cb + fb + 0.5F) * 0.00390625F + l)
                                .color(v, w, x, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .endVertex();
                            buffer.vertex(bb + 8.0F, y + 0.0F, cb + fb + 0.0F)
                                .uv((bb + 8.0F) * 0.00390625F + k, (cb + fb + 0.5F) * 0.00390625F + l)
                                .color(v, w, x, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .endVertex();
                            buffer.vertex(bb + 0.0F, y + 0.0F, cb + fb + 0.0F)
                                .uv((bb + 0.0F) * 0.00390625F + k, (cb + fb + 0.5F) * 0.00390625F + l)
                                .color(v, w, x, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .endVertex();
                        }
                    }

                    if (ab <= 1) {
                        for (int gb = 0; gb < 8; gb++) {
                            buffer.vertex(bb + 0.0F, y + 4.0F, cb + gb + 1.0F - 9.765625E-4F)
                                .uv((bb + 0.0F) * 0.00390625F + k, (cb + gb + 0.5F) * 0.00390625F + l)
                                .color(v, w, x, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .endVertex();
                            buffer.vertex(bb + 8.0F, y + 4.0F, cb + gb + 1.0F - 9.765625E-4F)
                                .uv((bb + 8.0F) * 0.00390625F + k, (cb + gb + 0.5F) * 0.00390625F + l)
                                .color(v, w, x, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .endVertex();
                            buffer.vertex(bb + 8.0F, y + 0.0F, cb + gb + 1.0F - 9.765625E-4F)
                                .uv((bb + 8.0F) * 0.00390625F + k, (cb + gb + 0.5F) * 0.00390625F + l)
                                .color(v, w, x, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .endVertex();
                            buffer.vertex(bb + 0.0F, y + 0.0F, cb + gb + 1.0F - 9.765625E-4F)
                                .uv((bb + 0.0F) * 0.00390625F + k, (cb + gb + 0.5F) * 0.00390625F + l)
                                .color(v, w, x, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .endVertex();
                        }
                    }
                }
            }
        } else {
            int hb = 1;
            int ib = 32;

            for (int jb = -32; jb < 32; jb += 32) {
                for (int kb = -32; kb < 32; kb += 32) {
                    buffer.vertex(jb + 0, y, kb + 32)
                        .uv((jb + 0) * 0.00390625F + k, (kb + 32) * 0.00390625F + l)
                        .color(m, n, o, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .endVertex();
                    buffer.vertex(jb + 32, y, kb + 32)
                        .uv((jb + 32) * 0.00390625F + k, (kb + 32) * 0.00390625F + l)
                        .color(m, n, o, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .endVertex();
                    buffer.vertex(jb + 32, y, kb + 0)
                        .uv((jb + 32) * 0.00390625F + k, (kb + 0) * 0.00390625F + l)
                        .color(m, n, o, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .endVertex();
                    buffer.vertex(jb + 0, y, kb + 0)
                        .uv((jb + 0) * 0.00390625F + k, (kb + 0) * 0.00390625F + l)
                        .color(m, n, o, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .endVertex();
                }
            }
        }
    }

    private void compileChunksUntil(long finishTimeNano) {
        this.needsUpdate = this.needsUpdate | this.chunkRenderDispatcher.uploadAllPendingUploads();
        long l = Util.getNanos();
        int i = 0;
        if (!this.chunksToCompile.isEmpty()) {
            Iterator<ChunkRenderDispatcher.RenderChunk> iterator = this.chunksToCompile.iterator();

            while (iterator.hasNext()) {
                ChunkRenderDispatcher.RenderChunk renderChunk = iterator.next();
                if (renderChunk.isDirtyFromPlayer()) {
                    this.chunkRenderDispatcher.rebuildChunkSync(renderChunk);
                } else {
                    renderChunk.rebuildChunkAsync(this.chunkRenderDispatcher);
                }

                renderChunk.setNotDirty();
                iterator.remove();
                i++;
                long m = Util.getNanos();
                long n = m - l;
                long o = n / i;
                long p = finishTimeNano - m;
                if (p < o) {
                    break;
                }
            }
        }
    }

    private void renderWorldBorder(Camera camera) {
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
        WorldBorder worldBorder = this.level.getWorldBorder();
        double d = this.minecraft.options.renderDistance * 16;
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
            float n = 0.0F;
            float o = 0.0F;
            float p = (float)(h - Mth.frac(camera.getPosition().y));
            bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            double q = Math.max(Mth.floor(g - d), worldBorder.getMinZ());
            double r = Math.min(Mth.ceil(g + d), worldBorder.getMaxZ());
            if (f > worldBorder.getMaxX() - d) {
                float s = 0.0F;

                for (double t = q; t < r; s += 0.5F) {
                    double u = Math.min(1.0, r - t);
                    float v = (float)u * 0.5F;
                    bufferBuilder.vertex(worldBorder.getMaxX() - f, -h, t - g).uv(m - s, m + p).endVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX() - f, -h, t + u - g).uv(m - (v + s), m + p).endVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX() - f, h, t + u - g).uv(m - (v + s), m + 0.0F).endVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX() - f, h, t - g).uv(m - s, m + 0.0F).endVertex();
                    t++;
                }
            }

            if (f < worldBorder.getMinX() + d) {
                float w = 0.0F;

                for (double x = q; x < r; w += 0.5F) {
                    double y = Math.min(1.0, r - x);
                    float z = (float)y * 0.5F;
                    bufferBuilder.vertex(worldBorder.getMinX() - f, -h, x - g).uv(m + w, m + p).endVertex();
                    bufferBuilder.vertex(worldBorder.getMinX() - f, -h, x + y - g).uv(m + z + w, m + p).endVertex();
                    bufferBuilder.vertex(worldBorder.getMinX() - f, h, x + y - g).uv(m + z + w, m + 0.0F).endVertex();
                    bufferBuilder.vertex(worldBorder.getMinX() - f, h, x - g).uv(m + w, m + 0.0F).endVertex();
                    x++;
                }
            }

            q = Math.max(Mth.floor(f - d), worldBorder.getMinX());
            r = Math.min(Mth.ceil(f + d), worldBorder.getMaxX());
            if (g > worldBorder.getMaxZ() - d) {
                float ab = 0.0F;

                for (double bb = q; bb < r; ab += 0.5F) {
                    double cb = Math.min(1.0, r - bb);
                    float db = (float)cb * 0.5F;
                    bufferBuilder.vertex(bb - f, -h, worldBorder.getMaxZ() - g).uv(m + ab, m + p).endVertex();
                    bufferBuilder.vertex(bb + cb - f, -h, worldBorder.getMaxZ() - g).uv(m + db + ab, m + p).endVertex();
                    bufferBuilder.vertex(bb + cb - f, h, worldBorder.getMaxZ() - g).uv(m + db + ab, m + 0.0F).endVertex();
                    bufferBuilder.vertex(bb - f, h, worldBorder.getMaxZ() - g).uv(m + ab, m + 0.0F).endVertex();
                    bb++;
                }
            }

            if (g < worldBorder.getMinZ() + d) {
                float eb = 0.0F;

                for (double fb = q; fb < r; eb += 0.5F) {
                    double gb = Math.min(1.0, r - fb);
                    float hb = (float)gb * 0.5F;
                    bufferBuilder.vertex(fb - f, -h, worldBorder.getMinZ() - g).uv(m - eb, m + p).endVertex();
                    bufferBuilder.vertex(fb + gb - f, -h, worldBorder.getMinZ() - g).uv(m - (hb + eb), m + p).endVertex();
                    bufferBuilder.vertex(fb + gb - f, h, worldBorder.getMinZ() - g).uv(m - (hb + eb), m + 0.0F).endVertex();
                    bufferBuilder.vertex(fb - f, h, worldBorder.getMinZ() - g).uv(m - eb, m + 0.0F).endVertex();
                    fb++;
                }
            }

            bufferBuilder.end();
            BufferUploader.end(bufferBuilder);
            RenderSystem.enableCull();
            RenderSystem.polygonOffset(0.0F, 0.0F);
            RenderSystem.disablePolygonOffset();
            RenderSystem.disableBlend();
            poseStack.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.depthMask(true);
        }
    }

    private void renderHitOutline(
        PoseStack matrixStack, VertexConsumer buffer, Entity entity, double x, double y, double z, BlockPos blockPos, BlockState blockState
    ) {
        renderShape(
            matrixStack,
            buffer,
            blockState.getShape(this.level, blockPos, CollisionContext.of(entity)),
            blockPos.getX() - x,
            blockPos.getY() - y,
            blockPos.getZ() - z,
            0.0F,
            0.0F,
            0.0F,
            0.4F
        );
    }

    public static void renderVoxelShape(
        PoseStack matrixStack, VertexConsumer buffer, VoxelShape shape, double x, double y, double z, float red, float green, float blue, float alpha
    ) {
        List<AABB> list = shape.toAabbs();
        int i = Mth.ceil(list.size() / 3.0);

        for (int j = 0; j < list.size(); j++) {
            AABB aABB = list.get(j);
            float f = (j % i + 1.0F) / i;
            float g = j / i;
            float h = f * (g == 0.0F ? 1 : 0);
            float k = f * (g == 1.0F ? 1 : 0);
            float l = f * (g == 2.0F ? 1 : 0);
            renderShape(matrixStack, buffer, Shapes.create(aABB.move(0.0, 0.0, 0.0)), x, y, z, h, k, l, 1.0F);
        }
    }

    private static void renderShape(
        PoseStack matrixStack, VertexConsumer buffer, VoxelShape shape, double x, double y, double z, float red, float green, float blue, float alpha
    ) {
        PoseStack.Pose pose = matrixStack.last();
        shape.forAllEdges(
            (k, l, m, n, o, p) -> {
                float q = (float)(n - k);
                float r = (float)(o - l);
                float s = (float)(p - m);
                float t = Mth.sqrt(q * q + r * r + s * s);
                q /= t;
                r /= t;
                s /= t;
                buffer.vertex(pose.pose(), (float)(k + x), (float)(l + y), (float)(m + z))
                    .color(red, green, blue, alpha)
                    .normal(pose.normal(), q, r, s)
                    .endVertex();
                buffer.vertex(pose.pose(), (float)(n + x), (float)(o + y), (float)(p + z))
                    .color(red, green, blue, alpha)
                    .normal(pose.normal(), q, r, s)
                    .endVertex();
            }
        );
    }

    public static void renderLineBox(
        VertexConsumer vertexConsumer, double d, double e, double f, double g, double h, double i, float j, float k, float l, float m
    ) {
        renderLineBox(new PoseStack(), vertexConsumer, d, e, f, g, h, i, j, k, l, m, j, k, l);
    }

    public static void renderLineBox(PoseStack matrixStack, VertexConsumer buffer, AABB aabb, float red, float green, float blue, float alpha) {
        renderLineBox(matrixStack, buffer, aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ, red, green, blue, alpha, red, green, blue);
    }

    public static void renderLineBox(
        PoseStack matrixStack,
        VertexConsumer buffer,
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
        renderLineBox(matrixStack, buffer, minX, minY, minZ, maxX, maxY, maxZ, red, green, blue, alpha, red, green, blue);
    }

    public static void renderLineBox(
        PoseStack matrixStack,
        VertexConsumer buffer,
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
        Matrix4f matrix4f = matrixStack.last().pose();
        Matrix3f matrix3f = matrixStack.last().normal();
        float f = (float)minX;
        float g = (float)minY;
        float h = (float)minZ;
        float i = (float)maxX;
        float j = (float)maxY;
        float k = (float)maxZ;
        buffer.vertex(matrix4f, f, g, h).color(red, green2, blue2, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, i, g, h).color(red, green2, blue2, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, f, g, h).color(red2, green, blue2, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, f, j, h).color(red2, green, blue2, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, f, g, h).color(red2, green2, blue, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        buffer.vertex(matrix4f, f, g, k).color(red2, green2, blue, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        buffer.vertex(matrix4f, i, g, h).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, i, j, h).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, i, j, h).color(red, green, blue, alpha).normal(matrix3f, -1.0F, 0.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, f, j, h).color(red, green, blue, alpha).normal(matrix3f, -1.0F, 0.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, f, j, h).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        buffer.vertex(matrix4f, f, j, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        buffer.vertex(matrix4f, f, j, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, -1.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, f, g, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, -1.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, f, g, k).color(red, green, blue, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, i, g, k).color(red, green, blue, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, i, g, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 0.0F, -1.0F).endVertex();
        buffer.vertex(matrix4f, i, g, h).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 0.0F, -1.0F).endVertex();
        buffer.vertex(matrix4f, f, j, k).color(red, green, blue, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, i, j, k).color(red, green, blue, alpha).normal(matrix3f, 1.0F, 0.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, i, g, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, i, j, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
        buffer.vertex(matrix4f, i, j, h).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
        buffer.vertex(matrix4f, i, j, k).color(red, green, blue, alpha).normal(matrix3f, 0.0F, 0.0F, 1.0F).endVertex();
    }

    public static void addChainedFilledBoxVertices(
        BufferBuilder builder, double x1, double y1, double z1, double x2, double y2, double z2, float red, float green, float blue, float alpha
    ) {
        builder.vertex(x1, y1, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y1, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y1, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y1, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y2, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y2, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y2, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y1, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y2, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y1, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y1, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y1, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y2, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y2, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y2, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y1, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y2, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y1, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y1, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y1, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y1, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y1, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y1, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y2, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y2, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x1, y2, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y2, z1).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y2, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y2, z2).color(red, green, blue, alpha).endVertex();
        builder.vertex(x2, y2, z2).color(red, green, blue, alpha).endVertex();
    }

    public void blockChanged(BlockGetter level, BlockPos pos, BlockState oldState, BlockState newState, int flags) {
        this.setBlockDirty(pos, (flags & 8) != 0);
    }

    private void setBlockDirty(BlockPos pos, boolean rerenderOnMainThread) {
        for (int i = pos.getZ() - 1; i <= pos.getZ() + 1; i++) {
            for (int j = pos.getX() - 1; j <= pos.getX() + 1; j++) {
                for (int k = pos.getY() - 1; k <= pos.getY() + 1; k++) {
                    this.setSectionDirty(
                        SectionPos.blockToSectionCoord(j), SectionPos.blockToSectionCoord(k), SectionPos.blockToSectionCoord(i), rerenderOnMainThread
                    );
                }
            }
        }
    }

    /**
     * On the client, re-renders all blocks in this range, inclusive. On the server, does nothing.
     */
    public void setBlocksDirty(int x1, int y1, int z1, int x2, int y2, int z2) {
        for (int i = z1 - 1; i <= z2 + 1; i++) {
            for (int j = x1 - 1; j <= x2 + 1; j++) {
                for (int k = y1 - 1; k <= y2 + 1; k++) {
                    this.setSectionDirty(SectionPos.blockToSectionCoord(j), SectionPos.blockToSectionCoord(k), SectionPos.blockToSectionCoord(i));
                }
            }
        }
    }

    public void setBlockDirty(BlockPos blockPos, BlockState oldState, BlockState newState) {
        if (this.minecraft.getModelManager().requiresRender(oldState, newState)) {
            this.setBlocksDirty(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX(), blockPos.getY(), blockPos.getZ());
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

    private void setSectionDirty(int sectionX, int sectionY, int sectionZ, boolean rerenderOnMainThread) {
        this.viewArea.setDirty(sectionX, sectionY, sectionZ, rerenderOnMainThread);
    }

    public void playStreamingMusic(@Nullable SoundEvent sound, BlockPos pos) {
        SoundInstance soundInstance = this.playingRecords.get(pos);
        if (soundInstance != null) {
            this.minecraft.getSoundManager().stop(soundInstance);
            this.playingRecords.remove(pos);
        }

        if (sound != null) {
            RecordItem recordItem = RecordItem.getBySound(sound);
            if (recordItem != null) {
                this.minecraft.gui.setNowPlaying(recordItem.getDisplayName());
            }

            soundInstance = SimpleSoundInstance.forRecord(sound, pos.getX(), pos.getY(), pos.getZ());
            this.playingRecords.put(pos, soundInstance);
            this.minecraft.getSoundManager().play(soundInstance);
        }

        this.notifyNearbyEntities(this.level, pos, sound != null);
    }

    /**
     * Called when a record starts or stops playing. Used to make parrots start or stop partying.
     */
    private void notifyNearbyEntities(Level level, BlockPos pos, boolean isPartying) {
        for (LivingEntity livingEntity : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(3.0))) {
            livingEntity.setRecordPlayingNearby(pos, isPartying);
        }
    }

    public void addParticle(ParticleOptions particleData, boolean alwaysRender, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        this.addParticle(particleData, alwaysRender, false, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    public void addParticle(
        ParticleOptions particleData, boolean ignoreRange, boolean minimizeLevel, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
    ) {
        try {
            this.addParticleInternal(particleData, ignoreRange, minimizeLevel, x, y, z, xSpeed, ySpeed, zSpeed);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Exception while adding particle");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Particle being added");
            crashReportCategory.setDetail("ID", Registry.PARTICLE_TYPE.getKey(particleData.getType()));
            crashReportCategory.setDetail("Parameters", particleData.writeToString());
            crashReportCategory.setDetail("Position", () -> CrashReportCategory.formatLocation(this.level, x, y, z));
            throw new ReportedException(crashReport);
        }
    }

    private <T extends ParticleOptions> void addParticle(T particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
        this.addParticle(particleData, particleData.getType().getOverrideLimiter(), x, y, z, xSpeed, ySpeed, zSpeed);
    }

    @Nullable
    private Particle addParticleInternal(
        ParticleOptions particleData, boolean alwaysRender, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
    ) {
        return this.addParticleInternal(particleData, alwaysRender, false, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    @Nullable
    private Particle addParticleInternal(
        ParticleOptions particleData, boolean alwaysRender, boolean minimizeLevel, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
    ) {
        Camera camera = this.minecraft.gameRenderer.getMainCamera();
        if (this.minecraft != null && camera.isInitialized() && this.minecraft.particleEngine != null) {
            ParticleStatus particleStatus = this.calculateParticleLevel(minimizeLevel);
            if (alwaysRender) {
                return this.minecraft.particleEngine.createParticle(particleData, x, y, z, xSpeed, ySpeed, zSpeed);
            } else if (camera.getPosition().distanceToSqr(x, y, z) > 1024.0) {
                return null;
            } else {
                return particleStatus == ParticleStatus.MINIMAL
                    ? null
                    : this.minecraft.particleEngine.createParticle(particleData, x, y, z, xSpeed, ySpeed, zSpeed);
            }
        } else {
            return null;
        }
    }

    private ParticleStatus calculateParticleLevel(boolean minimiseLevel) {
        ParticleStatus particleStatus = this.minecraft.options.particles;
        if (minimiseLevel && particleStatus == ParticleStatus.MINIMAL && this.level.random.nextInt(10) == 0) {
            particleStatus = ParticleStatus.DECREASED;
        }

        if (particleStatus == ParticleStatus.DECREASED && this.level.random.nextInt(3) == 0) {
            particleStatus = ParticleStatus.MINIMAL;
        }

        return particleStatus;
    }

    /**
     * Deletes all display lists
     */
    public void clear() {
    }

    public void globalLevelEvent(int soundID, BlockPos pos, int data) {
        switch (soundID) {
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

                    if (soundID == 1023) {
                        this.level.playLocalSound(h, i, j, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 1.0F, false);
                    } else if (soundID == 1038) {
                        this.level.playLocalSound(h, i, j, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 1.0F, 1.0F, false);
                    } else {
                        this.level.playLocalSound(h, i, j, SoundEvents.ENDER_DRAGON_DEATH, SoundSource.HOSTILE, 5.0F, 1.0F, false);
                    }
                }
        }
    }

    public void levelEvent(Player player, int type, BlockPos blockPos, int data) {
        Random random = this.level.random;
        switch (type) {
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
            case 1005:
                this.level.playLocalSound(blockPos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1006:
                this.level.playLocalSound(blockPos, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1007:
                this.level.playLocalSound(blockPos, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1008:
                this.level.playLocalSound(blockPos, SoundEvents.FENCE_GATE_OPEN, SoundSource.BLOCKS, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1009:
                if (data == 0) {
                    this.level
                        .playLocalSound(
                            blockPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (random.nextFloat() - random.nextFloat()) * 0.8F, false
                        );
                } else if (data == 1) {
                    this.level
                        .playLocalSound(
                            blockPos,
                            SoundEvents.GENERIC_EXTINGUISH_FIRE,
                            SoundSource.BLOCKS,
                            0.7F,
                            1.6F + (random.nextFloat() - random.nextFloat()) * 0.4F,
                            false
                        );
                }
                break;
            case 1010:
                if (Item.byId(data) instanceof RecordItem) {
                    this.playStreamingMusic(((RecordItem)Item.byId(data)).getSound(), blockPos);
                } else {
                    this.playStreamingMusic(null, blockPos);
                }
                break;
            case 1011:
                this.level.playLocalSound(blockPos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1012:
                this.level.playLocalSound(blockPos, SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1013:
                this.level.playLocalSound(blockPos, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1014:
                this.level.playLocalSound(blockPos, SoundEvents.FENCE_GATE_CLOSE, SoundSource.BLOCKS, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1015:
                this.level
                    .playLocalSound(
                        blockPos, SoundEvents.GHAST_WARN, SoundSource.HOSTILE, 10.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1016:
                this.level
                    .playLocalSound(
                        blockPos, SoundEvents.GHAST_SHOOT, SoundSource.HOSTILE, 10.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1017:
                this.level
                    .playLocalSound(
                        blockPos, SoundEvents.ENDER_DRAGON_SHOOT, SoundSource.HOSTILE, 10.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1018:
                this.level
                    .playLocalSound(
                        blockPos, SoundEvents.BLAZE_SHOOT, SoundSource.HOSTILE, 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1019:
                this.level
                    .playLocalSound(
                        blockPos,
                        SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR,
                        SoundSource.HOSTILE,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1020:
                this.level
                    .playLocalSound(
                        blockPos,
                        SoundEvents.ZOMBIE_ATTACK_IRON_DOOR,
                        SoundSource.HOSTILE,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1021:
                this.level
                    .playLocalSound(
                        blockPos,
                        SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR,
                        SoundSource.HOSTILE,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1022:
                this.level
                    .playLocalSound(
                        blockPos, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1024:
                this.level
                    .playLocalSound(
                        blockPos, SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1025:
                this.level
                    .playLocalSound(
                        blockPos, SoundEvents.BAT_TAKEOFF, SoundSource.NEUTRAL, 0.05F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1026:
                this.level
                    .playLocalSound(
                        blockPos, SoundEvents.ZOMBIE_INFECT, SoundSource.HOSTILE, 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1027:
                this.level
                    .playLocalSound(
                        blockPos,
                        SoundEvents.ZOMBIE_VILLAGER_CONVERTED,
                        SoundSource.NEUTRAL,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1029:
                this.level.playLocalSound(blockPos, SoundEvents.ANVIL_DESTROY, SoundSource.BLOCKS, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1030:
                this.level.playLocalSound(blockPos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1031:
                this.level.playLocalSound(blockPos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.3F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1032:
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forLocalAmbience(SoundEvents.PORTAL_TRAVEL, random.nextFloat() * 0.4F + 0.8F, 0.25F));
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
            case 1036:
                this.level.playLocalSound(blockPos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1037:
                this.level.playLocalSound(blockPos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1039:
                this.level.playLocalSound(blockPos, SoundEvents.PHANTOM_BITE, SoundSource.HOSTILE, 0.3F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1040:
                this.level
                    .playLocalSound(
                        blockPos,
                        SoundEvents.ZOMBIE_CONVERTED_TO_DROWNED,
                        SoundSource.NEUTRAL,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1041:
                this.level
                    .playLocalSound(
                        blockPos,
                        SoundEvents.HUSK_CONVERTED_TO_ZOMBIE,
                        SoundSource.NEUTRAL,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1042:
                this.level.playLocalSound(blockPos, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1043:
                this.level.playLocalSound(blockPos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1044:
                this.level
                    .playLocalSound(blockPos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1045:
                this.level
                    .playLocalSound(blockPos, SoundEvents.POINTED_DRIPSTONE_LAND, SoundSource.BLOCKS, 2.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1046:
                this.level
                    .playLocalSound(
                        blockPos,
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
                        blockPos,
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
                        blockPos,
                        SoundEvents.SKELETON_CONVERTED_TO_STRAY,
                        SoundSource.NEUTRAL,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1500:
                ComposterBlock.handleFill(this.level, blockPos, data > 0);
                break;
            case 1501:
                this.level
                    .playLocalSound(
                        blockPos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (random.nextFloat() - random.nextFloat()) * 0.8F, false
                    );

                for (int lb = 0; lb < 8; lb++) {
                    this.level
                        .addParticle(
                            ParticleTypes.LARGE_SMOKE,
                            blockPos.getX() + random.nextDouble(),
                            blockPos.getY() + 1.2,
                            blockPos.getZ() + random.nextDouble(),
                            0.0,
                            0.0,
                            0.0
                        );
                }
                break;
            case 1502:
                this.level
                    .playLocalSound(
                        blockPos, SoundEvents.REDSTONE_TORCH_BURNOUT, SoundSource.BLOCKS, 0.5F, 2.6F + (random.nextFloat() - random.nextFloat()) * 0.8F, false
                    );

                for (int mb = 0; mb < 5; mb++) {
                    double nb = blockPos.getX() + random.nextDouble() * 0.6 + 0.2;
                    double ob = blockPos.getY() + random.nextDouble() * 0.6 + 0.2;
                    double pb = blockPos.getZ() + random.nextDouble() * 0.6 + 0.2;
                    this.level.addParticle(ParticleTypes.SMOKE, nb, ob, pb, 0.0, 0.0, 0.0);
                }
                break;
            case 1503:
                this.level.playLocalSound(blockPos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1.0F, 1.0F, false);

                for (int qb = 0; qb < 16; qb++) {
                    double rb = blockPos.getX() + (5.0 + random.nextDouble() * 6.0) / 16.0;
                    double sb = blockPos.getY() + 0.8125;
                    double tb = blockPos.getZ() + (5.0 + random.nextDouble() * 6.0) / 16.0;
                    this.level.addParticle(ParticleTypes.SMOKE, rb, sb, tb, 0.0, 0.0, 0.0);
                }
                break;
            case 1504:
                PointedDripstoneBlock.spawnDripParticle(this.level, blockPos, this.level.getBlockState(blockPos));
                break;
            case 1505:
                BoneMealItem.addGrowthParticles(this.level, blockPos, data);
                this.level.playLocalSound(blockPos, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 2000:
                Direction direction = Direction.from3DDataValue(data);
                int i = direction.getStepX();
                int j = direction.getStepY();
                int k = direction.getStepZ();
                double d = blockPos.getX() + i * 0.6 + 0.5;
                double e = blockPos.getY() + j * 0.6 + 0.5;
                double f = blockPos.getZ() + k * 0.6 + 0.5;

                for (int l = 0; l < 10; l++) {
                    double g = random.nextDouble() * 0.2 + 0.01;
                    double h = d + i * 0.01 + (random.nextDouble() - 0.5) * k * 0.5;
                    double m = e + j * 0.01 + (random.nextDouble() - 0.5) * j * 0.5;
                    double n = f + k * 0.01 + (random.nextDouble() - 0.5) * i * 0.5;
                    double o = i * g + random.nextGaussian() * 0.01;
                    double p = j * g + random.nextGaussian() * 0.01;
                    double q = k * g + random.nextGaussian() * 0.01;
                    this.addParticle(ParticleTypes.SMOKE, h, m, n, o, p, q);
                }
                break;
            case 2001:
                BlockState blockState = Block.stateById(data);
                if (!blockState.isAir()) {
                    SoundType soundType = blockState.getSoundType();
                    this.level
                        .playLocalSound(
                            blockPos, soundType.getBreakSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F, false
                        );
                }

                this.level.addDestroyBlockEffect(blockPos, blockState);
                break;
            case 2002:
            case 2007:
                Vec3 vec3 = Vec3.atBottomCenterOf(blockPos);

                for (int w = 0; w < 8; w++) {
                    this.addParticle(
                        new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SPLASH_POTION)),
                        vec3.x,
                        vec3.y,
                        vec3.z,
                        random.nextGaussian() * 0.15,
                        random.nextDouble() * 0.2,
                        random.nextGaussian() * 0.15
                    );
                }

                float x = (data >> 16 & 0xFF) / 255.0F;
                float y = (data >> 8 & 0xFF) / 255.0F;
                float z = (data >> 0 & 0xFF) / 255.0F;
                ParticleOptions particleOptions = type == 2007 ? ParticleTypes.INSTANT_EFFECT : ParticleTypes.EFFECT;

                for (int ab = 0; ab < 100; ab++) {
                    double bb = random.nextDouble() * 4.0;
                    double cb = random.nextDouble() * Math.PI * 2.0;
                    double db = Math.cos(cb) * bb;
                    double eb = 0.01 + random.nextDouble() * 0.5;
                    double fb = Math.sin(cb) * bb;
                    Particle particle = this.addParticleInternal(
                        particleOptions, particleOptions.getType().getOverrideLimiter(), vec3.x + db * 0.1, vec3.y + 0.3, vec3.z + fb * 0.1, db, eb, fb
                    );
                    if (particle != null) {
                        float gb = 0.75F + random.nextFloat() * 0.25F;
                        particle.setColor(x * gb, y * gb, z * gb);
                        particle.setPower((float)bb);
                    }
                }

                this.level.playLocalSound(blockPos, SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 2003:
                double r = blockPos.getX() + 0.5;
                double s = blockPos.getY();
                double t = blockPos.getZ() + 0.5;

                for (int u = 0; u < 8; u++) {
                    this.addParticle(
                        new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.ENDER_EYE)),
                        r,
                        s,
                        t,
                        random.nextGaussian() * 0.15,
                        random.nextDouble() * 0.2,
                        random.nextGaussian() * 0.15
                    );
                }

                for (double v = 0.0; v < Math.PI * 2; v += Math.PI / 20) {
                    this.addParticle(ParticleTypes.PORTAL, r + Math.cos(v) * 5.0, s - 0.4, t + Math.sin(v) * 5.0, Math.cos(v) * -5.0, 0.0, Math.sin(v) * -5.0);
                    this.addParticle(ParticleTypes.PORTAL, r + Math.cos(v) * 5.0, s - 0.4, t + Math.sin(v) * 5.0, Math.cos(v) * -7.0, 0.0, Math.sin(v) * -7.0);
                }
                break;
            case 2004:
                for (int hb = 0; hb < 20; hb++) {
                    double ib = blockPos.getX() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
                    double jb = blockPos.getY() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
                    double kb = blockPos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 2.0;
                    this.level.addParticle(ParticleTypes.SMOKE, ib, jb, kb, 0.0, 0.0, 0.0);
                    this.level.addParticle(ParticleTypes.FLAME, ib, jb, kb, 0.0, 0.0, 0.0);
                }
                break;
            case 2005:
                BoneMealItem.addGrowthParticles(this.level, blockPos, data);
                break;
            case 2006:
                for (int ub = 0; ub < 200; ub++) {
                    float vb = random.nextFloat() * 4.0F;
                    float wb = random.nextFloat() * (float) (Math.PI * 2);
                    double xb = Mth.cos(wb) * vb;
                    double yb = 0.01 + random.nextDouble() * 0.5;
                    double zb = Mth.sin(wb) * vb;
                    Particle particle2 = this.addParticleInternal(
                        ParticleTypes.DRAGON_BREATH, false, blockPos.getX() + xb * 0.1, blockPos.getY() + 0.3, blockPos.getZ() + zb * 0.1, xb, yb, zb
                    );
                    if (particle2 != null) {
                        particle2.setPower(vb);
                    }
                }

                if (data == 1) {
                    this.level
                        .playLocalSound(blockPos, SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.HOSTILE, 1.0F, random.nextFloat() * 0.1F + 0.9F, false);
                }
                break;
            case 2008:
                this.level.addParticle(ParticleTypes.EXPLOSION, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, 0.0, 0.0, 0.0);
                break;
            case 2009:
                for (int ac = 0; ac < 8; ac++) {
                    this.level
                        .addParticle(
                            ParticleTypes.CLOUD,
                            blockPos.getX() + random.nextDouble(),
                            blockPos.getY() + 1.2,
                            blockPos.getZ() + random.nextDouble(),
                            0.0,
                            0.0,
                            0.0
                        );
                }
                break;
            case 3000:
                this.level
                    .addParticle(ParticleTypes.EXPLOSION_EMITTER, true, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, 0.0, 0.0, 0.0);
                this.level
                    .playLocalSound(
                        blockPos,
                        SoundEvents.END_GATEWAY_SPAWN,
                        SoundSource.BLOCKS,
                        10.0F,
                        (1.0F + (this.level.random.nextFloat() - this.level.random.nextFloat()) * 0.2F) * 0.7F,
                        false
                    );
                break;
            case 3001:
                this.level
                    .playLocalSound(blockPos, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 64.0F, 0.8F + this.level.random.nextFloat() * 0.3F, false);
                break;
            case 3002:
                if (data >= 0 && data < Direction.Axis.VALUES.length) {
                    ParticleUtils.spawnParticlesAlongAxis(
                        Direction.Axis.VALUES[data], this.level, blockPos, 0.125, ParticleTypes.ELECTRIC_SPARK, UniformInt.of(10, 19)
                    );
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
        return this.chunksToCompile.isEmpty() && this.chunkRenderDispatcher.isQueueEmpty();
    }

    public void needsUpdate() {
        this.needsUpdate = true;
        this.generateClouds = true;
    }

    public void updateGlobalBlockEntities(Collection<BlockEntity> tileEntitiesToRemove, Collection<BlockEntity> tileEntitiesToAdd) {
        synchronized (this.globalBlockEntities) {
            this.globalBlockEntities.removeAll(tileEntitiesToRemove);
            this.globalBlockEntities.addAll(tileEntitiesToAdd);
        }
    }

    public static int getLightColor(BlockAndTintGetter lightReader, BlockPos blockPos) {
        return getLightColor(lightReader, lightReader.getBlockState(blockPos), blockPos);
    }

    public static int getLightColor(BlockAndTintGetter lightReader, BlockState blockState, BlockPos blockPos) {
        if (blockState.emissiveRendering(lightReader, blockPos)) {
            return 15728880;
        }

        int i = lightReader.getBrightness(LightLayer.SKY, blockPos);
        int j = lightReader.getBrightness(LightLayer.BLOCK, blockPos);
        int k = blockState.getLightEmission();
        if (j < k) {
            j = k;
        }

        return i << 20 | j << 4;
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

        RenderChunkInfo(ChunkRenderDispatcher.RenderChunk renderChunk, @Nullable Direction direction, int i) {
            this.chunk = renderChunk;
            if (direction != null) {
                this.addSourceDirection(direction);
            }

            this.step = i;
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

        public boolean hasSourceDirection(int i) {
            return (this.sourceDirections & 1 << i) > 0;
        }

        public boolean hasSourceDirections() {
            return this.sourceDirections != 0;
        }
    }

    @Environment(EnvType.CLIENT)
    static class RenderInfoMap {
        private final LevelRenderer.RenderChunkInfo[] infos;
        private final LevelRenderer.RenderChunkInfo[] blank;

        RenderInfoMap(int i) {
            this.infos = new LevelRenderer.RenderChunkInfo[i];
            this.blank = new LevelRenderer.RenderChunkInfo[i];
        }

        void clear() {
            System.arraycopy(this.blank, 0, this.infos, 0, this.infos.length);
        }

        public void put(ChunkRenderDispatcher.RenderChunk renderChunk, LevelRenderer.RenderChunkInfo renderChunkInfo) {
            this.infos[renderChunk.index] = renderChunkInfo;
        }

        public LevelRenderer.RenderChunkInfo get(ChunkRenderDispatcher.RenderChunk renderChunk) {
            return this.infos[renderChunk.index];
        }
    }

    @Environment(EnvType.CLIENT)
    public static class TransparencyShaderException extends RuntimeException {
        public TransparencyShaderException(String string, Throwable throwable) {
            super(string, throwable);
        }
    }
}

