package net.minecraft.client.renderer;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Frustum;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Vector3d;
import com.mojang.math.Vector4f;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.MultiPlayerLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.chunk.ChunkRenderDispatcher;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.client.renderer.culling.Culler;
import net.minecraft.client.renderer.culling.FrustumCuller;
import net.minecraft.client.renderer.culling.FrustumData;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.BlockDestructionProgress;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LevelRenderer implements AutoCloseable, ResourceManagerReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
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
    private final FogRenderer fog;
    private MultiPlayerLevel level;
    private Set<ChunkRenderDispatcher.RenderChunk> chunksToCompile = Sets.newLinkedHashSet();
    private List<LevelRenderer.RenderChunkInfo> renderChunks = Lists.newArrayListWithCapacity(69696);
    private final Set<BlockEntity> globalBlockEntities = Sets.newHashSet();
    private ViewArea viewArea;
    private final VertexFormat skyFormat = DefaultVertexFormat.POSITION;
    private VertexBuffer starBuffer;
    private VertexBuffer skyBuffer;
    private VertexBuffer darkBuffer;
    private boolean generateClouds = true;
    private VertexBuffer cloudBuffer;
    private int ticks;
    private final Map<Integer, BlockDestructionProgress> destroyingBlocks = Maps.newHashMap();
    private final Map<BlockPos, SoundInstance> playingRecords = Maps.newHashMap();
    private final List<TextureAtlasSprite> breakingTextures = IntStream.range(0, 10).mapToObj(ix -> null).collect(Collectors.toList());
    private RenderTarget entityTarget;
    private PostChain entityEffect;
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
    private final VertexFormat format = DefaultVertexFormat.BLOCK;
    private int lastViewDistance = -1;
    private int renderedEntities;
    private int culledEntities;
    private boolean captureFrustum;
    private FrustumData capturedFrustum;
    private final Vector4f[] frustumPoints = new Vector4f[8];
    private final Vector3d frustumPos = new Vector3d(0.0, 0.0, 0.0);
    private double xTransparentOld;
    private double yTransparentOld;
    private double zTransparentOld;
    private boolean needsUpdate = true;
    private boolean hadRenderedEntityOutlines;
    private int frameId;
    private int rainSoundTime;
    private final float[] rainSizeX = new float[1024];
    private final float[] rainSizeZ = new float[1024];
    private final BufferBuilder builder = new BufferBuilder(RenderType.ENTITY.bufferSize());

    public LevelRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
        this.fog = new FogRenderer();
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

    private void renderSnowAndRain(LightTexture lightTexture, Camera camera, float f) {
        float g = this.minecraft.level.getRainLevel(f);
        if (!(g <= 0.0F)) {
            lightTexture.turnOnLightLayer();
            Level level = this.minecraft.level;
            int i = Mth.floor(camera.getPosition().x);
            int j = Mth.floor(camera.getPosition().y);
            int k = Mth.floor(camera.getPosition().z);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuilder();
            RenderSystem.disableCull();
            RenderSystem.normal3f(0.0F, 1.0F, 0.0F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.defaultAlphaFunc();
            double d = camera.getPosition().x;
            double e = camera.getPosition().y;
            double h = camera.getPosition().z;
            int l = Mth.floor(e);
            int m = 5;
            if (this.minecraft.options.fancyGraphics) {
                m = 10;
            }

            int n = -1;
            float o = this.ticks + f;
            bufferBuilder.offset(-d, -e, -h);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for (int p = k - m; p <= k + m; p++) {
                for (int q = i - m; q <= i + m; q++) {
                    int r = (p - k + 16) * 32 + q - i + 16;
                    double s = this.rainSizeX[r] * 0.5;
                    double t = this.rainSizeZ[r] * 0.5;
                    mutableBlockPos.set(q, 0, p);
                    Biome biome = level.getBiome(mutableBlockPos);
                    if (biome.getPrecipitation() != Biome.Precipitation.NONE) {
                        int u = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, mutableBlockPos).getY();
                        int v = j - m;
                        int w = j + m;
                        if (v < u) {
                            v = u;
                        }

                        if (w < u) {
                            w = u;
                        }

                        int x = u;
                        if (x < l) {
                            x = l;
                        }

                        if (v != w) {
                            Random random = new Random(q * q * 3121 + q * 45238971 ^ p * p * 418711 + p * 13761);
                            mutableBlockPos.set(q, v, p);
                            float y = biome.getTemperature(mutableBlockPos);
                            if (y >= 0.15F) {
                                if (n != 0) {
                                    if (n >= 0) {
                                        tesselator.end();
                                    }

                                    n = 0;
                                    this.minecraft.getTextureManager().bind(RAIN_LOCATION);
                                    bufferBuilder.begin(7, DefaultVertexFormat.PARTICLE);
                                }

                                double z = -((double)(this.ticks + q * q * 3121 + q * 45238971 + p * p * 418711 + p * 13761 & 31) + f)
                                    / 32.0
                                    * (3.0 + random.nextDouble());
                                double ab = q + 0.5F - camera.getPosition().x;
                                double bb = p + 0.5F - camera.getPosition().z;
                                float cb = Mth.sqrt(ab * ab + bb * bb) / m;
                                float db = ((1.0F - cb * cb) * 0.5F + 0.5F) * g;
                                mutableBlockPos.set(q, x, p);
                                int eb = level.getLightColor(mutableBlockPos);
                                int fb = eb >> 16 & 65535;
                                int gb = eb & 65535;
                                bufferBuilder.vertex(q - s + 0.5, w, p - t + 0.5).uv(0.0, v * 0.25 + z).color(1.0F, 1.0F, 1.0F, db).uv2(fb, gb).endVertex();
                                bufferBuilder.vertex(q + s + 0.5, w, p + t + 0.5).uv(1.0, v * 0.25 + z).color(1.0F, 1.0F, 1.0F, db).uv2(fb, gb).endVertex();
                                bufferBuilder.vertex(q + s + 0.5, v, p + t + 0.5).uv(1.0, w * 0.25 + z).color(1.0F, 1.0F, 1.0F, db).uv2(fb, gb).endVertex();
                                bufferBuilder.vertex(q - s + 0.5, v, p - t + 0.5).uv(0.0, w * 0.25 + z).color(1.0F, 1.0F, 1.0F, db).uv2(fb, gb).endVertex();
                            } else {
                                if (n != 1) {
                                    if (n >= 0) {
                                        tesselator.end();
                                    }

                                    n = 1;
                                    this.minecraft.getTextureManager().bind(SNOW_LOCATION);
                                    bufferBuilder.begin(7, DefaultVertexFormat.PARTICLE);
                                }

                                double hb = -((this.ticks & 511) + f) / 512.0F;
                                double ib = random.nextDouble() + o * 0.01 * (float)random.nextGaussian();
                                double jb = random.nextDouble() + o * (float)random.nextGaussian() * 0.001;
                                double kb = q + 0.5F - camera.getPosition().x;
                                double lb = p + 0.5F - camera.getPosition().z;
                                float mb = Mth.sqrt(kb * kb + lb * lb) / m;
                                float nb = ((1.0F - mb * mb) * 0.3F + 0.5F) * g;
                                mutableBlockPos.set(q, x, p);
                                int ob = (level.getLightColor(mutableBlockPos) * 3 + 15728880) / 4;
                                int pb = ob >> 16 & 65535;
                                int qb = ob & 65535;
                                bufferBuilder.vertex(q - s + 0.5, w, p - t + 0.5)
                                    .uv(0.0 + ib, v * 0.25 + hb + jb)
                                    .color(1.0F, 1.0F, 1.0F, nb)
                                    .uv2(pb, qb)
                                    .endVertex();
                                bufferBuilder.vertex(q + s + 0.5, w, p + t + 0.5)
                                    .uv(1.0 + ib, v * 0.25 + hb + jb)
                                    .color(1.0F, 1.0F, 1.0F, nb)
                                    .uv2(pb, qb)
                                    .endVertex();
                                bufferBuilder.vertex(q + s + 0.5, v, p + t + 0.5)
                                    .uv(1.0 + ib, w * 0.25 + hb + jb)
                                    .color(1.0F, 1.0F, 1.0F, nb)
                                    .uv2(pb, qb)
                                    .endVertex();
                                bufferBuilder.vertex(q - s + 0.5, v, p - t + 0.5)
                                    .uv(0.0 + ib, w * 0.25 + hb + jb)
                                    .color(1.0F, 1.0F, 1.0F, nb)
                                    .uv2(pb, qb)
                                    .endVertex();
                            }
                        }
                    }
                }
            }

            if (n >= 0) {
                tesselator.end();
            }

            bufferBuilder.offset(0.0, 0.0, 0.0);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.defaultAlphaFunc();
            lightTexture.turnOffLightLayer();
        }
    }

    public void tickRain(Camera camera) {
        float f = this.minecraft.level.getRainLevel(1.0F);
        if (!this.minecraft.options.fancyGraphics) {
            f /= 2.0F;
        }

        if (f != 0.0F) {
            Random random = new Random(this.ticks * 312987231L);
            LevelReader levelReader = this.minecraft.level;
            BlockPos blockPos = new BlockPos(camera.getPosition());
            int i = 10;
            double d = 0.0;
            double e = 0.0;
            double g = 0.0;
            int j = 0;
            int k = (int)(100.0F * f * f);
            if (this.minecraft.options.particles == ParticleStatus.DECREASED) {
                k >>= 1;
            } else if (this.minecraft.options.particles == ParticleStatus.MINIMAL) {
                k = 0;
            }

            for (int l = 0; l < k; l++) {
                BlockPos blockPos2 = levelReader.getHeightmapPos(
                    Heightmap.Types.MOTION_BLOCKING, blockPos.offset(random.nextInt(10) - random.nextInt(10), 0, random.nextInt(10) - random.nextInt(10))
                );
                Biome biome = levelReader.getBiome(blockPos2);
                BlockPos blockPos3 = blockPos2.below();
                if (blockPos2.getY() <= blockPos.getY() + 10
                    && blockPos2.getY() >= blockPos.getY() - 10
                    && biome.getPrecipitation() == Biome.Precipitation.RAIN
                    && biome.getTemperature(blockPos2) >= 0.15F) {
                    double h = random.nextDouble();
                    double m = random.nextDouble();
                    BlockState blockState = levelReader.getBlockState(blockPos3);
                    FluidState fluidState = levelReader.getFluidState(blockPos2);
                    VoxelShape voxelShape = blockState.getCollisionShape(levelReader, blockPos3);
                    double n = voxelShape.max(Direction.Axis.Y, h, m);
                    double o = fluidState.getHeight(levelReader, blockPos2);
                    double p;
                    double q;
                    if (n >= o) {
                        p = n;
                        q = voxelShape.min(Direction.Axis.Y, h, m);
                    } else {
                        p = 0.0;
                        q = 0.0;
                    }

                    if (p > -Double.MAX_VALUE) {
                        if (!fluidState.is(FluidTags.LAVA)
                            && blockState.getBlock() != Blocks.MAGMA_BLOCK
                            && (blockState.getBlock() != Blocks.CAMPFIRE || !blockState.getValue(CampfireBlock.LIT))) {
                            if (random.nextInt(++j) == 0) {
                                d = blockPos3.getX() + h;
                                e = blockPos3.getY() + 0.1F + p - 1.0;
                                g = blockPos3.getZ() + m;
                            }

                            this.minecraft
                                .level
                                .addParticle(ParticleTypes.RAIN, blockPos3.getX() + h, blockPos3.getY() + 0.1F + p, blockPos3.getZ() + m, 0.0, 0.0, 0.0);
                        } else {
                            this.minecraft
                                .level
                                .addParticle(ParticleTypes.SMOKE, blockPos2.getX() + h, blockPos2.getY() + 0.1F - q, blockPos2.getZ() + m, 0.0, 0.0, 0.0);
                        }
                    }
                }
            }

            if (j > 0 && random.nextInt(3) < this.rainSoundTime++) {
                this.rainSoundTime = 0;
                if (e > blockPos.getY() + 1 && levelReader.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPos).getY() > Mth.floor(blockPos.getY())) {
                    this.minecraft.level.playLocalSound(d, e, g, SoundEvents.WEATHER_RAIN_ABOVE, SoundSource.WEATHER, 0.1F, 0.5F, false);
                } else {
                    this.minecraft.level.playLocalSound(d, e, g, SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, 0.2F, 1.0F, false);
                }
            }
        }
    }

    @Override
    public void close() {
        if (this.entityEffect != null) {
            this.entityEffect.close();
        }
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        this.textureManager.bind(FORCEFIELD_LOCATION);
        RenderSystem.texParameter(3553, 10242, 10497);
        RenderSystem.texParameter(3553, 10243, 10497);
        RenderSystem.bindTexture(0);
        this.setupBreakingTextureSprites();
        this.initOutline();
    }

    private void setupBreakingTextureSprites() {
        TextureAtlas textureAtlas = this.minecraft.getTextureAtlas();

        for (int i = 0; i < 10; i++) {
            this.breakingTextures.set(i, textureAtlas.getSprite(ModelBakery.DESTROY_STAGES.get(i)));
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
            LOGGER.warn("Failed to load shader: {}", resourceLocation, jsonSyntaxException);
            this.entityEffect = null;
            this.entityTarget = null;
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
        return this.entityTarget != null && this.entityEffect != null && this.minecraft.player != null;
    }

    private void createDarkSky() {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        if (this.darkBuffer != null) {
            this.darkBuffer.delete();
        }

        this.darkBuffer = new VertexBuffer(this.skyFormat);
        this.drawSkyHemisphere(bufferBuilder, -16.0F, true);
        bufferBuilder.end();
        this.darkBuffer.upload(bufferBuilder);
    }

    private void createLightSky() {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        if (this.skyBuffer != null) {
            this.skyBuffer.delete();
        }

        this.skyBuffer = new VertexBuffer(this.skyFormat);
        this.drawSkyHemisphere(bufferBuilder, 16.0F, false);
        bufferBuilder.end();
        this.skyBuffer.upload(bufferBuilder);
    }

    private void drawSkyHemisphere(BufferBuilder bufferBuilder, float f, boolean bl) {
        int i = 64;
        int j = 6;
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION);

        for (int k = -384; k <= 384; k += 64) {
            for (int l = -384; l <= 384; l += 64) {
                float g = k;
                float h = k + 64;
                if (bl) {
                    h = k;
                    g = k + 64;
                }

                bufferBuilder.vertex(g, f, l).endVertex();
                bufferBuilder.vertex(h, f, l).endVertex();
                bufferBuilder.vertex(h, f, l + 64).endVertex();
                bufferBuilder.vertex(g, f, l + 64).endVertex();
            }
        }
    }

    private void createStars() {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        if (this.starBuffer != null) {
            this.starBuffer.delete();
        }

        this.starBuffer = new VertexBuffer(this.skyFormat);
        this.drawStars(bufferBuilder);
        bufferBuilder.end();
        this.starBuffer.upload(bufferBuilder);
    }

    private void drawStars(BufferBuilder bufferBuilder) {
        Random random = new Random(10842L);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION);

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

    public void setLevel(@Nullable MultiPlayerLevel multiPlayerLevel) {
        this.lastCameraX = Double.MIN_VALUE;
        this.lastCameraY = Double.MIN_VALUE;
        this.lastCameraZ = Double.MIN_VALUE;
        this.lastCameraChunkX = Integer.MIN_VALUE;
        this.lastCameraChunkY = Integer.MIN_VALUE;
        this.lastCameraChunkZ = Integer.MIN_VALUE;
        this.entityRenderDispatcher.setLevel(multiPlayerLevel);
        this.level = multiPlayerLevel;
        if (multiPlayerLevel != null) {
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

    public void allChanged() {
        if (this.level != null) {
            if (this.chunkRenderDispatcher == null) {
                this.chunkRenderDispatcher = new ChunkRenderDispatcher(this.level, this, Util.backgroundExecutor(), this.minecraft.is64Bit());
            } else {
                this.chunkRenderDispatcher.setLevel(this.level);
            }

            this.needsUpdate = true;
            this.generateClouds = true;
            RenderType.setFancy(this.minecraft.options.fancyGraphics);
            this.lastViewDistance = this.minecraft.options.renderDistance;
            if (this.viewArea != null) {
                this.viewArea.releaseAllBuffers();
            }

            this.resetChunksToCompile();
            synchronized (this.globalBlockEntities) {
                this.globalBlockEntities.clear();
            }

            this.viewArea = new ViewArea(this.chunkRenderDispatcher, this.level, this.minecraft.options.renderDistance, this);
            if (this.level != null) {
                Entity entity = this.minecraft.getCameraEntity();
                if (entity != null) {
                    this.viewArea.repositionCamera(entity.x, entity.z);
                }
            }
        }
    }

    protected void resetChunksToCompile() {
        this.chunksToCompile.clear();
        this.chunkRenderDispatcher.blockUntilClear();
    }

    public void resize(int i, int j) {
        this.needsUpdate();
        if (this.entityEffect != null) {
            this.entityEffect.resize(i, j);
        }
    }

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

    protected int countRenderedChunks() {
        int i = 0;

        for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunks) {
            if (!renderChunkInfo.chunk.getCompiledChunk().hasNoRenderableLayers()) {
                i++;
            }
        }

        return i;
    }

    public String getEntityStatistics() {
        return "E: " + this.renderedEntities + "/" + this.level.getEntityCount() + ", B: " + this.culledEntities;
    }

    private void setupRender(Camera camera, Culler culler, int i, boolean bl) {
        if (this.minecraft.options.renderDistance != this.lastViewDistance) {
            this.allChanged();
        }

        this.level.getProfiler().push("camera");
        double d = this.minecraft.player.x - this.lastCameraX;
        double e = this.minecraft.player.y - this.lastCameraY;
        double f = this.minecraft.player.z - this.lastCameraZ;
        if (this.lastCameraChunkX != this.minecraft.player.xChunk
            || this.lastCameraChunkY != this.minecraft.player.yChunk
            || this.lastCameraChunkZ != this.minecraft.player.zChunk
            || d * d + e * e + f * f > 16.0) {
            this.lastCameraX = this.minecraft.player.x;
            this.lastCameraY = this.minecraft.player.y;
            this.lastCameraZ = this.minecraft.player.z;
            this.lastCameraChunkX = this.minecraft.player.xChunk;
            this.lastCameraChunkY = this.minecraft.player.yChunk;
            this.lastCameraChunkZ = this.minecraft.player.zChunk;
            this.viewArea.repositionCamera(this.minecraft.player.x, this.minecraft.player.z);
        }

        this.level.getProfiler().popPush("renderlistcamera");
        this.chunkRenderDispatcher.setCamera(camera.getPosition());
        this.level.getProfiler().popPush("cull");
        if (this.capturedFrustum != null) {
            FrustumCuller frustumCuller = new FrustumCuller(this.capturedFrustum);
            frustumCuller.prepare(this.frustumPos.x, this.frustumPos.y, this.frustumPos.z);
            culler = frustumCuller;
        }

        this.minecraft.getProfiler().popPush("culling");
        BlockPos blockPos = camera.getBlockPosition();
        ChunkRenderDispatcher.RenderChunk renderChunk = this.viewArea.getRenderChunkAt(blockPos);
        BlockPos blockPos2 = new BlockPos(
            Mth.floor(camera.getPosition().x / 16.0) * 16, Mth.floor(camera.getPosition().y / 16.0) * 16, Mth.floor(camera.getPosition().z / 16.0) * 16
        );
        float g = camera.getXRot();
        float h = camera.getYRot();
        this.needsUpdate = this.needsUpdate
            || !this.chunksToCompile.isEmpty()
            || camera.getPosition().x != this.prevCamX
            || camera.getPosition().y != this.prevCamY
            || camera.getPosition().z != this.prevCamZ
            || g != this.prevCamRotX
            || h != this.prevCamRotY;
        this.prevCamX = camera.getPosition().x;
        this.prevCamY = camera.getPosition().y;
        this.prevCamZ = camera.getPosition().z;
        this.prevCamRotX = g;
        this.prevCamRotY = h;
        boolean bl2 = this.capturedFrustum != null;
        this.minecraft.getProfiler().popPush("update");
        if (!bl2 && this.needsUpdate) {
            this.needsUpdate = false;
            this.renderChunks = Lists.newArrayList();
            Queue<LevelRenderer.RenderChunkInfo> queue = Queues.newArrayDeque();
            Entity.setViewScale(Mth.clamp(this.minecraft.options.renderDistance / 8.0, 1.0, 2.5));
            boolean bl3 = this.minecraft.smartCull;
            if (renderChunk != null) {
                boolean bl4 = false;
                LevelRenderer.RenderChunkInfo renderChunkInfo = new LevelRenderer.RenderChunkInfo(renderChunk, null, 0);
                Set<Direction> set = this.getVisibleDirections(blockPos);
                if (set.size() == 1) {
                    Vec3 vec3 = camera.getLookVector();
                    Direction direction = Direction.getNearest(vec3.x, vec3.y, vec3.z).getOpposite();
                    set.remove(direction);
                }

                if (set.isEmpty()) {
                    bl4 = true;
                }

                if (bl4 && !bl) {
                    this.renderChunks.add(renderChunkInfo);
                } else {
                    if (bl && this.level.getBlockState(blockPos).isSolidRender(this.level, blockPos)) {
                        bl3 = false;
                    }

                    renderChunk.setFrame(i);
                    queue.add(renderChunkInfo);
                }
            } else {
                int j = blockPos.getY() > 0 ? 248 : 8;

                for (int k = -this.lastViewDistance; k <= this.lastViewDistance; k++) {
                    for (int l = -this.lastViewDistance; l <= this.lastViewDistance; l++) {
                        ChunkRenderDispatcher.RenderChunk renderChunk2 = this.viewArea.getRenderChunkAt(new BlockPos((k << 4) + 8, j, (l << 4) + 8));
                        if (renderChunk2 != null && culler.isVisible(renderChunk2.bb)) {
                            renderChunk2.setFrame(i);
                            queue.add(new LevelRenderer.RenderChunkInfo(renderChunk2, null, 0));
                        }
                    }
                }
            }

            this.minecraft.getProfiler().push("iteration");

            while (!queue.isEmpty()) {
                LevelRenderer.RenderChunkInfo renderChunkInfo2 = queue.poll();
                ChunkRenderDispatcher.RenderChunk renderChunk3 = renderChunkInfo2.chunk;
                Direction direction2 = renderChunkInfo2.sourceDirection;
                this.renderChunks.add(renderChunkInfo2);

                for (Direction direction3 : DIRECTIONS) {
                    ChunkRenderDispatcher.RenderChunk renderChunk4 = this.getRelativeFrom(blockPos2, renderChunk3, direction3);
                    if ((!bl3 || !renderChunkInfo2.hasDirection(direction3.getOpposite()))
                        && (!bl3 || direction2 == null || renderChunk3.getCompiledChunk().facesCanSeeEachother(direction2.getOpposite(), direction3))
                        && renderChunk4 != null
                        && renderChunk4.hasAllNeighbors()
                        && renderChunk4.setFrame(i)
                        && culler.isVisible(renderChunk4.bb)) {
                        LevelRenderer.RenderChunkInfo renderChunkInfo3 = new LevelRenderer.RenderChunkInfo(renderChunk4, direction3, renderChunkInfo2.step + 1);
                        renderChunkInfo3.setDirections(renderChunkInfo2.directions, direction3);
                        queue.add(renderChunkInfo3);
                    }
                }
            }

            this.minecraft.getProfiler().pop();
        }

        this.minecraft.getProfiler().popPush("captureFrustum");
        if (this.captureFrustum) {
            this.captureFrustum(camera.getPosition().x, camera.getPosition().y, camera.getPosition().z);
            this.captureFrustum = false;
        }

        this.minecraft.getProfiler().popPush("rebuildNear");
        Set<ChunkRenderDispatcher.RenderChunk> set2 = this.chunksToCompile;
        this.chunksToCompile = Sets.newLinkedHashSet();

        for (LevelRenderer.RenderChunkInfo renderChunkInfo4 : this.renderChunks) {
            ChunkRenderDispatcher.RenderChunk renderChunk5 = renderChunkInfo4.chunk;
            if (renderChunk5.isDirty() || set2.contains(renderChunk5)) {
                this.needsUpdate = true;
                BlockPos blockPos3 = renderChunk5.getOrigin().offset(8, 8, 8);
                boolean bl5 = blockPos3.distSqr(blockPos) < 768.0;
                if (!renderChunk5.isDirtyFromPlayer() && !bl5) {
                    this.chunksToCompile.add(renderChunk5);
                } else {
                    this.minecraft.getProfiler().push("build near");
                    this.chunkRenderDispatcher.rebuildChunkSync(renderChunk5);
                    renderChunk5.setNotDirty();
                    this.minecraft.getProfiler().pop();
                }
            }
        }

        this.chunksToCompile.addAll(set2);
        this.minecraft.getProfiler().pop();
    }

    private Set<Direction> getVisibleDirections(BlockPos blockPos) {
        VisGraph visGraph = new VisGraph();
        BlockPos blockPos2 = new BlockPos(blockPos.getX() >> 4 << 4, blockPos.getY() >> 4 << 4, blockPos.getZ() >> 4 << 4);
        LevelChunk levelChunk = this.level.getChunkAt(blockPos2);

        for (BlockPos blockPos3 : BlockPos.betweenClosed(blockPos2, blockPos2.offset(15, 15, 15))) {
            if (levelChunk.getBlockState(blockPos3).isSolidRender(this.level, blockPos3)) {
                visGraph.setOpaque(blockPos3);
            }
        }

        return visGraph.floodFill(blockPos);
    }

    @Nullable
    private ChunkRenderDispatcher.RenderChunk getRelativeFrom(BlockPos blockPos, ChunkRenderDispatcher.RenderChunk renderChunk, Direction direction) {
        BlockPos blockPos2 = renderChunk.getRelativeOrigin(direction);
        if (Mth.abs(blockPos.getX() - blockPos2.getX()) > this.lastViewDistance * 16) {
            return null;
        } else if (blockPos2.getY() < 0 || blockPos2.getY() >= 256) {
            return null;
        } else {
            return Mth.abs(blockPos.getZ() - blockPos2.getZ()) > this.lastViewDistance * 16 ? null : this.viewArea.getRenderChunkAt(blockPos2);
        }
    }

    private void captureFrustum(double d, double e, double f) {
    }

    public void renderLevel(float f, long l, boolean bl, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture) {
        FrustumData frustumData = Frustum.getFrustum();
        BlockEntityRenderDispatcher.instance.prepare(this.level, this.minecraft.getTextureManager(), this.minecraft.font, camera, this.minecraft.hitResult);
        this.entityRenderDispatcher.prepare(this.level, this.minecraft.font, camera, this.minecraft.crosshairPickEntity, this.minecraft.options);
        ProfilerFiller profilerFiller = this.level.getProfiler();
        profilerFiller.popPush("light_updates");
        this.minecraft.level.getChunkSource().getLightEngine().runUpdates(Integer.MAX_VALUE, true, true);
        profilerFiller.popPush("clear");
        RenderSystem.viewport(0, 0, this.minecraft.getWindow().getWidth(), this.minecraft.getWindow().getHeight());
        this.fog.setupClearColor(camera, f, this.minecraft.level, this.minecraft.options.renderDistance, gameRenderer.getDarkenWorldAmount(f));
        RenderSystem.clear(16640, Minecraft.ON_OSX);
        profilerFiller.popPush("culling");
        Culler culler = new FrustumCuller(frustumData);
        double d = camera.getPosition().x;
        double e = camera.getPosition().y;
        double g = camera.getPosition().z;
        culler.prepare(d, e, g);
        float h = gameRenderer.getRenderDistance();
        boolean bl2 = this.minecraft.level.dimension.isFoggyAt(Mth.floor(d), Mth.floor(e)) || this.minecraft.gui.getBossOverlay().shouldCreateWorldFog();
        if (this.minecraft.options.renderDistance >= 4) {
            FogRenderer.setupFog(camera, -1, h, bl2);
            profilerFiller.popPush("sky");
            gameRenderer.resetProjectionMatrix(camera, f, true, false, 2.0F);
            this.renderSky(f);
            gameRenderer.resetProjectionMatrix(camera, f, true, false, Mth.SQRT_OF_TWO);
        }

        FogRenderer.setupFog(camera, 0, h, bl2);
        profilerFiller.popPush("prepareterrain");
        FogRenderer.setupFog(camera, 0, h, bl2);
        profilerFiller.popPush("terrain_setup");
        this.setupRender(camera, culler, this.frameId++, this.minecraft.player.isSpectator());
        profilerFiller.popPush("updatechunks");
        this.compileChunksUntil(l);
        profilerFiller.popPush("terrain");
        RenderSystem.pushMatrix();
        this.minecraft.getTextureManager().bind(TextureAtlas.LOCATION_BLOCKS);
        RenderSystem.enableCull();
        RenderSystem.shadeModel(7425);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        Lighting.turnOff();
        this.renderChunkLayer(RenderType.SOLID, camera, lightTexture);
        this.minecraft.getTextureManager().bind(TextureAtlas.LOCATION_BLOCKS);
        this.renderChunkLayer(RenderType.CUTOUT_MIPPED, camera, lightTexture);
        this.renderChunkLayer(RenderType.CUTOUT, camera, lightTexture);
        RenderSystem.popMatrix();
        profilerFiller.popPush("aboveClouds");
        if (this.minecraft.options.getCloudsType() != CloudStatus.OFF) {
            profilerFiller.popPush("clouds");
            gameRenderer.resetProjectionMatrix(camera, f, true, false, 4.0F);
            FogRenderer.setupFog(camera, 0, gameRenderer.getRenderDistance(), bl2);
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.enableAlphaTest();
            RenderSystem.enableDepthTest();
            RenderSystem.defaultAlphaFunc();
            RenderSystem.defaultBlendFunc();
            this.renderClouds(f, d, e, g);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableAlphaTest();
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.disableFog();
            gameRenderer.resetProjectionMatrix(camera, f, true, false, Mth.SQRT_OF_TWO);
        }

        RenderSystem.pushMatrix();
        profilerFiller.popPush("entities");
        profilerFiller.push("prepare");
        this.renderedEntities = 0;
        this.culledEntities = 0;
        BlockEntityRenderDispatcher.xOff = d;
        BlockEntityRenderDispatcher.yOff = e;
        BlockEntityRenderDispatcher.zOff = g;
        this.entityRenderDispatcher.setPosition(d, e, g);
        RenderSystem.shadeModel(7424);
        RenderSystem.defaultAlphaFunc();
        Lighting.turnOn();
        lightTexture.turnOnLightLayer();
        profilerFiller.popPush("entities");
        List<Entity> list = Lists.newArrayList();
        List<Entity> list2 = Lists.newArrayList();

        for (Entity entity : this.level.entitiesForRendering()) {
            if ((this.entityRenderDispatcher.shouldRender(entity, culler, d, e, g) || entity.hasIndirectPassenger(this.minecraft.player))
                && (
                    entity != camera.getEntity()
                        || camera.isDetached()
                        || camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).isSleeping()
                )) {
                this.renderedEntities++;
                this.entityRenderDispatcher.render(entity, f, false);
                if (entity.isGlowing()
                    || entity instanceof Player && this.minecraft.player.isSpectator() && this.minecraft.options.keySpectatorOutlines.isDown()) {
                    list.add(entity);
                }

                if (this.entityRenderDispatcher.hasSecondPass(entity)) {
                    list2.add(entity);
                }
            }
        }

        if (!list2.isEmpty()) {
            for (Entity entity2 : list2) {
                this.entityRenderDispatcher.renderSecondPass(entity2, f);
            }
        }

        if (this.shouldShowEntityOutlines() && (!list.isEmpty() || this.hadRenderedEntityOutlines)) {
            profilerFiller.popPush("entityOutlines");
            this.entityTarget.clear(Minecraft.ON_OSX);
            this.hadRenderedEntityOutlines = !list.isEmpty();
            if (!list.isEmpty()) {
                RenderSystem.depthFunc(519);
                RenderSystem.disableFog();
                Lighting.turnOff();
                this.entityTarget.bindWrite(false);
                this.entityRenderDispatcher.setSolidRendering(true);

                for (int i = 0; i < list.size(); i++) {
                    this.entityRenderDispatcher.render(list.get(i), f, false);
                }

                this.entityRenderDispatcher.setSolidRendering(false);
                Lighting.turnOn();
                RenderSystem.depthMask(false);
                this.entityEffect.process(f);
                RenderSystem.enableLighting();
                RenderSystem.depthMask(true);
                RenderSystem.enableFog();
                RenderSystem.enableBlend();
                RenderSystem.enableColorMaterial();
                RenderSystem.depthFunc(515);
                RenderSystem.enableDepthTest();
                RenderSystem.enableAlphaTest();
            }

            this.minecraft.getMainRenderTarget().bindWrite(false);
        }

        profilerFiller.popPush("blockentities");
        Lighting.turnOn();
        this.builder.begin(7, DefaultVertexFormat.BLOCK);

        for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunks) {
            List<BlockEntity> list3 = renderChunkInfo.chunk.getCompiledChunk().getRenderableBlockEntities();
            if (!list3.isEmpty()) {
                for (BlockEntity blockEntity : list3) {
                    BlockEntityRenderDispatcher.instance.render(blockEntity, f, RenderType.ENTITY, this.builder);
                }
            }
        }

        synchronized (this.globalBlockEntities) {
            for (BlockEntity blockEntity2 : this.globalBlockEntities) {
                BlockEntityRenderDispatcher.instance.render(blockEntity2, f, RenderType.ENTITY, this.builder);
            }
        }

        RenderType.ENTITY.setupRenderState();
        Lighting.turnOff();
        this.builder.end();
        BufferUploader.end(this.builder);
        RenderType.ENTITY.clearRenderState();
        Lighting.turnOff();
        profilerFiller.popPush("destroyProgress");
        this.textureManager.bind(TextureAtlas.LOCATION_BLOCKS);
        RenderSystem.pushMatrix();
        this.builder.begin(7, DefaultVertexFormat.BLOCK);
        this.builder.noColor();

        for (BlockDestructionProgress blockDestructionProgress : this.destroyingBlocks.values()) {
            BlockPos blockPos = blockDestructionProgress.getPos();
            BlockState blockState = this.level.getBlockState(blockPos);
            if (blockState.getBlock().isEntityBlock()) {
                BlockEntity blockEntity3 = this.level.getBlockEntity(blockPos);
                if (blockEntity3 instanceof ChestBlockEntity && blockState.getValue(ChestBlock.TYPE) == ChestType.LEFT) {
                    blockPos = blockPos.relative(blockState.getValue(ChestBlock.FACING).getClockWise());
                    blockEntity3 = this.level.getBlockEntity(blockPos);
                }

                if (blockEntity3 != null && blockState.hasCustomBreakingProgress()) {
                    BlockEntityRenderDispatcher.instance.renderBreaking(blockEntity3, f, blockDestructionProgress.getProgress(), this.builder);
                }
            }
        }

        RenderType.CRUMBLING.setupRenderState();
        lightTexture.turnOffLightLayer();
        if (!this.destroyingBlocks.isEmpty()) {
            this.builder.offset(-d, -e, -g);
            Iterator<BlockDestructionProgress> iterator = this.destroyingBlocks.values().iterator();

            while (iterator.hasNext()) {
                BlockDestructionProgress blockDestructionProgress2 = iterator.next();
                BlockPos blockPos2 = blockDestructionProgress2.getPos();
                Block block = this.level.getBlockState(blockPos2).getBlock();
                if (!(block instanceof ChestBlock)
                    && !(block instanceof EnderChestBlock)
                    && !(block instanceof SignBlock)
                    && !(block instanceof AbstractSkullBlock)) {
                    double j = blockPos2.getX() - d;
                    double k = blockPos2.getY() - e;
                    double m = blockPos2.getZ() - g;
                    if (j * j + k * k + m * m > 1024.0) {
                        iterator.remove();
                    } else {
                        BlockState blockState2 = this.level.getBlockState(blockPos2);
                        if (!blockState2.isAir()) {
                            int n = blockDestructionProgress2.getProgress();
                            TextureAtlasSprite textureAtlasSprite = this.breakingTextures.get(n);
                            BlockRenderDispatcher blockRenderDispatcher = this.minecraft.getBlockRenderer();
                            blockRenderDispatcher.renderBreakingTexture(this.builder, blockState2, blockPos2, textureAtlasSprite, this.level);
                        }
                    }
                }
            }

            this.builder.offset(0.0, 0.0, 0.0);
        }

        RenderType.CRUMBLING.setupRenderState();
        Lighting.turnOff();
        if (RenderType.CRUMBLING == RenderType.TRANSLUCENT) {
            this.builder.sortQuads((float)d, (float)e, (float)g);
        }

        this.builder.end();
        BufferUploader.end(this.builder);
        RenderType.CRUMBLING.clearRenderState();
        RenderSystem.popMatrix();
        profilerFiller.pop();
        Lighting.turnOff();
        lightTexture.turnOffLightLayer();
        RenderSystem.popMatrix();
        if (bl && this.minecraft.hitResult != null) {
            RenderSystem.disableAlphaTest();
            profilerFiller.popPush("outline");
            RenderSystem.lineWidth(Math.max(2.5F, this.minecraft.getWindow().getWidth() / 1920.0F * 2.5F));
            RenderSystem.disableTexture();
            RenderSystem.depthMask(false);
            RenderSystem.matrixMode(5889);
            RenderSystem.pushMatrix();
            RenderSystem.scalef(1.0F, 1.0F, 0.999F);
            this.renderHitOutline(camera.getEntity(), this.minecraft.hitResult, 0, d, e, g);
            RenderSystem.popMatrix();
            RenderSystem.matrixMode(5888);
            RenderSystem.depthMask(true);
            RenderSystem.enableTexture();
            RenderSystem.enableAlphaTest();
        }

        lightTexture.turnOnLightLayer();
        FogRenderer.setupFog(camera, 0, h, bl2);
        profilerFiller.popPush("particles");
        this.minecraft.particleEngine.render(camera, f);
        lightTexture.turnOffLightLayer();
        RenderSystem.depthMask(false);
        profilerFiller.popPush("weather");
        this.renderSnowAndRain(lightTexture, camera, f);
        RenderSystem.depthMask(true);
        this.renderWorldBounds(camera, f);
        this.minecraft.getTextureManager().bind(TextureAtlas.LOCATION_BLOCKS);
        FogRenderer.setupFog(camera, 0, h, bl2);
        RenderSystem.shadeModel(7425);
        profilerFiller.popPush("translucent");
        this.renderChunkLayer(RenderType.TRANSLUCENT, camera, lightTexture);
        RenderSystem.shadeModel(7424);
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.disableFog();
    }

    private void renderChunkLayer(RenderType renderType, Camera camera, LightTexture lightTexture) {
        renderType.setupRenderState();
        if (renderType == RenderType.TRANSLUCENT) {
            this.minecraft.getProfiler().push("translucent_sort");
            double d = camera.getPosition().x - this.xTransparentOld;
            double e = camera.getPosition().y - this.yTransparentOld;
            double f = camera.getPosition().z - this.zTransparentOld;
            if (d * d + e * e + f * f > 1.0) {
                this.xTransparentOld = camera.getPosition().x;
                this.yTransparentOld = camera.getPosition().y;
                this.zTransparentOld = camera.getPosition().z;
                int i = 0;

                for (LevelRenderer.RenderChunkInfo renderChunkInfo : this.renderChunks) {
                    if (i < 15 && renderChunkInfo.chunk.resortTransparency(renderType, this.chunkRenderDispatcher)) {
                        i++;
                    }
                }
            }

            this.minecraft.getProfiler().pop();
        }

        this.minecraft.getProfiler().push("filterempty");
        List<ChunkRenderDispatcher.RenderChunk> list = Lists.newArrayList();

        for (LevelRenderer.RenderChunkInfo renderChunkInfo2 : renderType == RenderType.TRANSLUCENT ? Lists.reverse(this.renderChunks) : this.renderChunks) {
            ChunkRenderDispatcher.RenderChunk renderChunk = renderChunkInfo2.chunk;
            if (!renderChunk.getCompiledChunk().isEmpty(renderType)) {
                list.add(renderChunk);
            }
        }

        this.minecraft.getProfiler().popPush(() -> "render_" + renderType);
        lightTexture.turnOnLightLayer();
        Lighting.turnOff();
        double g = camera.getPosition().x();
        double h = camera.getPosition().y();
        double j = camera.getPosition().z();

        for (ChunkRenderDispatcher.RenderChunk renderChunk2 : list) {
            VertexBuffer vertexBuffer = renderChunk2.getBuffer(renderType);
            RenderSystem.pushMatrix();
            BlockPos blockPos = renderChunk2.getOrigin();
            RenderSystem.translated(blockPos.getX() - g, blockPos.getY() - h, blockPos.getZ() - j);
            vertexBuffer.bind();
            this.format.setupBufferState(0L);
            vertexBuffer.draw(7);
            RenderSystem.popMatrix();
        }

        VertexBuffer.unbind();
        RenderSystem.clearCurrentColor();
        this.format.clearBufferState();
        lightTexture.turnOffLightLayer();
        this.minecraft.getProfiler().pop();
        renderType.clearRenderState();
    }

    private void updateBlockDestruction(Iterator<BlockDestructionProgress> iterator) {
        while (iterator.hasNext()) {
            BlockDestructionProgress blockDestructionProgress = iterator.next();
            int i = blockDestructionProgress.getUpdatedRenderTick();
            if (this.ticks - i > 400) {
                iterator.remove();
            }
        }
    }

    public void tick() {
        this.ticks++;
        if (this.ticks % 20 == 0) {
            this.updateBlockDestruction(this.destroyingBlocks.values().iterator());
        }
    }

    private void renderEndSky() {
        RenderSystem.disableFog();
        RenderSystem.disableAlphaTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        Lighting.turnOff();
        RenderSystem.depthMask(false);
        this.textureManager.bind(END_SKY_LOCATION);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();

        for (int i = 0; i < 6; i++) {
            RenderSystem.pushMatrix();
            if (i == 1) {
                RenderSystem.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (i == 2) {
                RenderSystem.rotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (i == 3) {
                RenderSystem.rotatef(180.0F, 1.0F, 0.0F, 0.0F);
            }

            if (i == 4) {
                RenderSystem.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
            }

            if (i == 5) {
                RenderSystem.rotatef(-90.0F, 0.0F, 0.0F, 1.0F);
            }

            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
            bufferBuilder.vertex(-100.0, -100.0, -100.0).uv(0.0, 0.0).color(40, 40, 40, 255).endVertex();
            bufferBuilder.vertex(-100.0, -100.0, 100.0).uv(0.0, 16.0).color(40, 40, 40, 255).endVertex();
            bufferBuilder.vertex(100.0, -100.0, 100.0).uv(16.0, 16.0).color(40, 40, 40, 255).endVertex();
            bufferBuilder.vertex(100.0, -100.0, -100.0).uv(16.0, 0.0).color(40, 40, 40, 255).endVertex();
            tesselator.end();
            RenderSystem.popMatrix();
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
        RenderSystem.enableAlphaTest();
    }

    public void renderSky(float f) {
        if (this.minecraft.level.dimension.getType() == DimensionType.THE_END) {
            this.renderEndSky();
        } else if (this.minecraft.level.dimension.isNaturalDimension()) {
            RenderSystem.disableTexture();
            Vec3 vec3 = this.level.getSkyColor(this.minecraft.gameRenderer.getMainCamera().getBlockPosition(), f);
            float g = (float)vec3.x;
            float h = (float)vec3.y;
            float i = (float)vec3.z;
            RenderSystem.color3f(g, h, i);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuilder();
            RenderSystem.depthMask(false);
            RenderSystem.enableFog();
            RenderSystem.color3f(g, h, i);
            this.skyBuffer.bind();
            this.skyFormat.setupBufferState(0L);
            this.skyBuffer.draw(7);
            VertexBuffer.unbind();
            this.skyFormat.clearBufferState();
            RenderSystem.disableFog();
            RenderSystem.disableAlphaTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            Lighting.turnOff();
            float[] fs = this.level.dimension.getSunriseColor(this.level.getTimeOfDay(f), f);
            if (fs != null) {
                RenderSystem.disableTexture();
                RenderSystem.shadeModel(7425);
                RenderSystem.pushMatrix();
                RenderSystem.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                RenderSystem.rotatef(Mth.sin(this.level.getSunAngle(f)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
                RenderSystem.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
                float j = fs[0];
                float k = fs[1];
                float l = fs[2];
                bufferBuilder.begin(6, DefaultVertexFormat.POSITION_COLOR);
                bufferBuilder.vertex(0.0, 100.0, 0.0).color(j, k, l, fs[3]).endVertex();
                int m = 16;

                for (int n = 0; n <= 16; n++) {
                    float o = n * (float) (Math.PI * 2) / 16.0F;
                    float p = Mth.sin(o);
                    float q = Mth.cos(o);
                    bufferBuilder.vertex(p * 120.0F, q * 120.0F, -q * 40.0F * fs[3]).color(fs[0], fs[1], fs[2], 0.0F).endVertex();
                }

                tesselator.end();
                RenderSystem.popMatrix();
                RenderSystem.shadeModel(7424);
            }

            RenderSystem.enableTexture();
            RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
            );
            RenderSystem.pushMatrix();
            float r = 1.0F - this.level.getRainLevel(f);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, r);
            RenderSystem.rotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            RenderSystem.rotatef(this.level.getTimeOfDay(f) * 360.0F, 1.0F, 0.0F, 0.0F);
            float s = 30.0F;
            this.textureManager.bind(SUN_LOCATION);
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(-s, 100.0, -s).uv(0.0, 0.0).endVertex();
            bufferBuilder.vertex(s, 100.0, -s).uv(1.0, 0.0).endVertex();
            bufferBuilder.vertex(s, 100.0, s).uv(1.0, 1.0).endVertex();
            bufferBuilder.vertex(-s, 100.0, s).uv(0.0, 1.0).endVertex();
            tesselator.end();
            s = 20.0F;
            this.textureManager.bind(MOON_LOCATION);
            int t = this.level.getMoonPhase();
            int u = t % 4;
            int v = t / 4 % 2;
            float w = (u + 0) / 4.0F;
            float x = (v + 0) / 2.0F;
            float y = (u + 1) / 4.0F;
            float z = (v + 1) / 2.0F;
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(-s, -100.0, s).uv(y, z).endVertex();
            bufferBuilder.vertex(s, -100.0, s).uv(w, z).endVertex();
            bufferBuilder.vertex(s, -100.0, -s).uv(w, x).endVertex();
            bufferBuilder.vertex(-s, -100.0, -s).uv(y, x).endVertex();
            tesselator.end();
            RenderSystem.disableTexture();
            float ab = this.level.getStarBrightness(f) * r;
            if (ab > 0.0F) {
                RenderSystem.color4f(ab, ab, ab, ab);
                this.starBuffer.bind();
                this.skyFormat.setupBufferState(0L);
                this.starBuffer.draw(7);
                VertexBuffer.unbind();
                this.skyFormat.clearBufferState();
            }

            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.enableAlphaTest();
            RenderSystem.enableFog();
            RenderSystem.popMatrix();
            RenderSystem.disableTexture();
            RenderSystem.color3f(0.0F, 0.0F, 0.0F);
            double d = this.minecraft.player.getEyePosition(f).y - this.level.getHorizonHeight();
            if (d < 0.0) {
                RenderSystem.pushMatrix();
                RenderSystem.translatef(0.0F, 12.0F, 0.0F);
                this.darkBuffer.bind();
                this.skyFormat.setupBufferState(0L);
                this.darkBuffer.draw(7);
                VertexBuffer.unbind();
                this.skyFormat.clearBufferState();
                RenderSystem.popMatrix();
            }

            if (this.level.dimension.hasGround()) {
                RenderSystem.color3f(g * 0.2F + 0.04F, h * 0.2F + 0.04F, i * 0.6F + 0.1F);
            } else {
                RenderSystem.color3f(g, h, i);
            }

            RenderSystem.enableTexture();
            RenderSystem.depthMask(true);
        }
    }

    public void renderClouds(float f, double d, double e, double g) {
        if (this.minecraft.level.dimension.isNaturalDimension()) {
            float h = 12.0F;
            float i = 4.0F;
            double j = 2.0E-4;
            double k = (this.ticks + f) * 0.03F;
            double l = (d + k) / 12.0;
            double m = this.level.dimension.getCloudHeight() - (float)e + 0.33F;
            double n = g / 12.0 + 0.33F;
            l -= Mth.floor(l / 2048.0) * 2048;
            n -= Mth.floor(n / 2048.0) * 2048;
            float o = (float)(l - Mth.floor(l));
            float p = (float)(m / 4.0 - Mth.floor(m / 4.0)) * 4.0F;
            float q = (float)(n - Mth.floor(n));
            Vec3 vec3 = this.level.getCloudColor(f);
            int r = (int)Math.floor(l);
            int s = (int)Math.floor(m / 4.0);
            int t = (int)Math.floor(n);
            if (r != this.prevCloudX
                || s != this.prevCloudY
                || t != this.prevCloudZ
                || this.minecraft.options.getCloudsType() != this.prevCloudsType
                || this.prevCloudColor.distanceToSqr(vec3) > 2.0E-4) {
                this.prevCloudX = r;
                this.prevCloudY = s;
                this.prevCloudZ = t;
                this.prevCloudColor = vec3;
                this.prevCloudsType = this.minecraft.options.getCloudsType();
                this.generateClouds = true;
            }

            if (this.generateClouds) {
                this.generateClouds = false;
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferBuilder = tesselator.getBuilder();
                if (this.cloudBuffer != null) {
                    this.cloudBuffer.delete();
                }

                this.cloudBuffer = new VertexBuffer(DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
                this.buildClouds(bufferBuilder, l, m, n, vec3);
                bufferBuilder.end();
                this.cloudBuffer.upload(bufferBuilder);
            }

            this.textureManager.bind(CLOUDS_LOCATION);
            RenderSystem.pushMatrix();
            RenderSystem.scalef(12.0F, 1.0F, 12.0F);
            RenderSystem.translatef(-o, p, -q);
            if (this.cloudBuffer != null) {
                this.cloudBuffer.bind();
                DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL.setupBufferState(0L);
                int u = this.prevCloudsType == CloudStatus.FANCY ? 0 : 1;

                for (int v = u; v < 2; v++) {
                    if (v == 0) {
                        RenderSystem.colorMask(false, false, false, false);
                    } else {
                        RenderSystem.colorMask(true, true, true, true);
                    }

                    this.cloudBuffer.draw(7);
                }

                VertexBuffer.unbind();
                DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL.clearBufferState();
            }

            RenderSystem.popMatrix();
        }
    }

    private void buildClouds(BufferBuilder bufferBuilder, double d, double e, double f, Vec3 vec3) {
        float g = 4.0F;
        float h = 0.00390625F;
        int i = 8;
        int j = 4;
        float k = 9.765625E-4F;
        float l = Mth.floor(d) * 0.00390625F;
        float m = Mth.floor(f) * 0.00390625F;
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
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        float z = (float)Math.floor(e / 4.0) * 4.0F;
        if (this.prevCloudsType == CloudStatus.FANCY) {
            for (int ab = -3; ab <= 4; ab++) {
                for (int bb = -3; bb <= 4; bb++) {
                    float cb = ab * 8;
                    float db = bb * 8;
                    if (z > -5.0F) {
                        bufferBuilder.vertex(cb + 0.0F, z + 0.0F, db + 8.0F)
                            .uv((cb + 0.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                            .color(t, u, v, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .endVertex();
                        bufferBuilder.vertex(cb + 8.0F, z + 0.0F, db + 8.0F)
                            .uv((cb + 8.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                            .color(t, u, v, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .endVertex();
                        bufferBuilder.vertex(cb + 8.0F, z + 0.0F, db + 0.0F)
                            .uv((cb + 8.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                            .color(t, u, v, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .endVertex();
                        bufferBuilder.vertex(cb + 0.0F, z + 0.0F, db + 0.0F)
                            .uv((cb + 0.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                            .color(t, u, v, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .endVertex();
                    }

                    if (z <= 5.0F) {
                        bufferBuilder.vertex(cb + 0.0F, z + 4.0F - 9.765625E-4F, db + 8.0F)
                            .uv((cb + 0.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                            .color(n, o, p, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .endVertex();
                        bufferBuilder.vertex(cb + 8.0F, z + 4.0F - 9.765625E-4F, db + 8.0F)
                            .uv((cb + 8.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                            .color(n, o, p, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .endVertex();
                        bufferBuilder.vertex(cb + 8.0F, z + 4.0F - 9.765625E-4F, db + 0.0F)
                            .uv((cb + 8.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                            .color(n, o, p, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .endVertex();
                        bufferBuilder.vertex(cb + 0.0F, z + 4.0F - 9.765625E-4F, db + 0.0F)
                            .uv((cb + 0.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                            .color(n, o, p, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .endVertex();
                    }

                    if (ab > -1) {
                        for (int eb = 0; eb < 8; eb++) {
                            bufferBuilder.vertex(cb + eb + 0.0F, z + 0.0F, db + 8.0F)
                                .uv((cb + eb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .endVertex();
                            bufferBuilder.vertex(cb + eb + 0.0F, z + 4.0F, db + 8.0F)
                                .uv((cb + eb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .endVertex();
                            bufferBuilder.vertex(cb + eb + 0.0F, z + 4.0F, db + 0.0F)
                                .uv((cb + eb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .endVertex();
                            bufferBuilder.vertex(cb + eb + 0.0F, z + 0.0F, db + 0.0F)
                                .uv((cb + eb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .endVertex();
                        }
                    }

                    if (ab <= 1) {
                        for (int fb = 0; fb < 8; fb++) {
                            bufferBuilder.vertex(cb + fb + 1.0F - 9.765625E-4F, z + 0.0F, db + 8.0F)
                                .uv((cb + fb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .endVertex();
                            bufferBuilder.vertex(cb + fb + 1.0F - 9.765625E-4F, z + 4.0F, db + 8.0F)
                                .uv((cb + fb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .endVertex();
                            bufferBuilder.vertex(cb + fb + 1.0F - 9.765625E-4F, z + 4.0F, db + 0.0F)
                                .uv((cb + fb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .endVertex();
                            bufferBuilder.vertex(cb + fb + 1.0F - 9.765625E-4F, z + 0.0F, db + 0.0F)
                                .uv((cb + fb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .endVertex();
                        }
                    }

                    if (bb > -1) {
                        for (int gb = 0; gb < 8; gb++) {
                            bufferBuilder.vertex(cb + 0.0F, z + 4.0F, db + gb + 0.0F)
                                .uv((cb + 0.0F) * 0.00390625F + l, (db + gb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .endVertex();
                            bufferBuilder.vertex(cb + 8.0F, z + 4.0F, db + gb + 0.0F)
                                .uv((cb + 8.0F) * 0.00390625F + l, (db + gb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .endVertex();
                            bufferBuilder.vertex(cb + 8.0F, z + 0.0F, db + gb + 0.0F)
                                .uv((cb + 8.0F) * 0.00390625F + l, (db + gb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .endVertex();
                            bufferBuilder.vertex(cb + 0.0F, z + 0.0F, db + gb + 0.0F)
                                .uv((cb + 0.0F) * 0.00390625F + l, (db + gb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .endVertex();
                        }
                    }

                    if (bb <= 1) {
                        for (int hb = 0; hb < 8; hb++) {
                            bufferBuilder.vertex(cb + 0.0F, z + 4.0F, db + hb + 1.0F - 9.765625E-4F)
                                .uv((cb + 0.0F) * 0.00390625F + l, (db + hb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .endVertex();
                            bufferBuilder.vertex(cb + 8.0F, z + 4.0F, db + hb + 1.0F - 9.765625E-4F)
                                .uv((cb + 8.0F) * 0.00390625F + l, (db + hb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .endVertex();
                            bufferBuilder.vertex(cb + 8.0F, z + 0.0F, db + hb + 1.0F - 9.765625E-4F)
                                .uv((cb + 8.0F) * 0.00390625F + l, (db + hb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .endVertex();
                            bufferBuilder.vertex(cb + 0.0F, z + 0.0F, db + hb + 1.0F - 9.765625E-4F)
                                .uv((cb + 0.0F) * 0.00390625F + l, (db + hb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .endVertex();
                        }
                    }
                }
            }
        } else {
            int ib = 1;
            int jb = 32;

            for (int kb = -32; kb < 32; kb += 32) {
                for (int lb = -32; lb < 32; lb += 32) {
                    bufferBuilder.vertex(kb + 0, z, lb + 32)
                        .uv((kb + 0) * 0.00390625F + l, (lb + 32) * 0.00390625F + m)
                        .color(n, o, p, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .endVertex();
                    bufferBuilder.vertex(kb + 32, z, lb + 32)
                        .uv((kb + 32) * 0.00390625F + l, (lb + 32) * 0.00390625F + m)
                        .color(n, o, p, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .endVertex();
                    bufferBuilder.vertex(kb + 32, z, lb + 0)
                        .uv((kb + 32) * 0.00390625F + l, (lb + 0) * 0.00390625F + m)
                        .color(n, o, p, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .endVertex();
                    bufferBuilder.vertex(kb + 0, z, lb + 0)
                        .uv((kb + 0) * 0.00390625F + l, (lb + 0) * 0.00390625F + m)
                        .color(n, o, p, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .endVertex();
                }
            }
        }
    }

    private void compileChunksUntil(long l) {
        this.needsUpdate = this.needsUpdate | this.chunkRenderDispatcher.uploadAllPendingUploads();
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
                long m = l - Util.getNanos();
                if (m < 0L) {
                    break;
                }
            }
        }
    }

    private void renderWorldBounds(Camera camera, float f) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        WorldBorder worldBorder = this.level.getWorldBorder();
        double d = this.minecraft.options.renderDistance * 16;
        if (!(camera.getPosition().x < worldBorder.getMaxX() - d)
            || !(camera.getPosition().x > worldBorder.getMinX() + d)
            || !(camera.getPosition().z < worldBorder.getMaxZ() - d)
            || !(camera.getPosition().z > worldBorder.getMinZ() + d)) {
            double e = 1.0 - worldBorder.getDistanceToBorder(camera.getPosition().x, camera.getPosition().z) / d;
            e = Math.pow(e, 4.0);
            double g = camera.getPosition().x;
            double h = camera.getPosition().y;
            double i = camera.getPosition().z;
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
            );
            this.textureManager.bind(FORCEFIELD_LOCATION);
            RenderSystem.depthMask(false);
            RenderSystem.pushMatrix();
            int j = worldBorder.getStatus().getColor();
            float k = (j >> 16 & 0xFF) / 255.0F;
            float l = (j >> 8 & 0xFF) / 255.0F;
            float m = (j & 0xFF) / 255.0F;
            RenderSystem.color4f(k, l, m, (float)e);
            RenderSystem.polygonOffset(-3.0F, -3.0F);
            RenderSystem.enablePolygonOffset();
            RenderSystem.defaultAlphaFunc();
            RenderSystem.enableAlphaTest();
            RenderSystem.disableCull();
            float n = (float)(Util.getMillis() % 3000L) / 3000.0F;
            float o = 0.0F;
            float p = 0.0F;
            float q = 128.0F;
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.offset(-g, -h, -i);
            double r = Math.max(Mth.floor(i - d), worldBorder.getMinZ());
            double s = Math.min(Mth.ceil(i + d), worldBorder.getMaxZ());
            if (g > worldBorder.getMaxX() - d) {
                float t = 0.0F;

                for (double u = r; u < s; t += 0.5F) {
                    double v = Math.min(1.0, s - u);
                    float w = (float)v * 0.5F;
                    bufferBuilder.vertex(worldBorder.getMaxX(), 256.0, u).uv(n + t, n + 0.0F).endVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX(), 256.0, u + v).uv(n + w + t, n + 0.0F).endVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX(), 0.0, u + v).uv(n + w + t, n + 128.0F).endVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX(), 0.0, u).uv(n + t, n + 128.0F).endVertex();
                    u++;
                }
            }

            if (g < worldBorder.getMinX() + d) {
                float x = 0.0F;

                for (double y = r; y < s; x += 0.5F) {
                    double z = Math.min(1.0, s - y);
                    float ab = (float)z * 0.5F;
                    bufferBuilder.vertex(worldBorder.getMinX(), 256.0, y).uv(n + x, n + 0.0F).endVertex();
                    bufferBuilder.vertex(worldBorder.getMinX(), 256.0, y + z).uv(n + ab + x, n + 0.0F).endVertex();
                    bufferBuilder.vertex(worldBorder.getMinX(), 0.0, y + z).uv(n + ab + x, n + 128.0F).endVertex();
                    bufferBuilder.vertex(worldBorder.getMinX(), 0.0, y).uv(n + x, n + 128.0F).endVertex();
                    y++;
                }
            }

            r = Math.max(Mth.floor(g - d), worldBorder.getMinX());
            s = Math.min(Mth.ceil(g + d), worldBorder.getMaxX());
            if (i > worldBorder.getMaxZ() - d) {
                float bb = 0.0F;

                for (double cb = r; cb < s; bb += 0.5F) {
                    double db = Math.min(1.0, s - cb);
                    float eb = (float)db * 0.5F;
                    bufferBuilder.vertex(cb, 256.0, worldBorder.getMaxZ()).uv(n + bb, n + 0.0F).endVertex();
                    bufferBuilder.vertex(cb + db, 256.0, worldBorder.getMaxZ()).uv(n + eb + bb, n + 0.0F).endVertex();
                    bufferBuilder.vertex(cb + db, 0.0, worldBorder.getMaxZ()).uv(n + eb + bb, n + 128.0F).endVertex();
                    bufferBuilder.vertex(cb, 0.0, worldBorder.getMaxZ()).uv(n + bb, n + 128.0F).endVertex();
                    cb++;
                }
            }

            if (i < worldBorder.getMinZ() + d) {
                float fb = 0.0F;

                for (double gb = r; gb < s; fb += 0.5F) {
                    double hb = Math.min(1.0, s - gb);
                    float ib = (float)hb * 0.5F;
                    bufferBuilder.vertex(gb, 256.0, worldBorder.getMinZ()).uv(n + fb, n + 0.0F).endVertex();
                    bufferBuilder.vertex(gb + hb, 256.0, worldBorder.getMinZ()).uv(n + ib + fb, n + 0.0F).endVertex();
                    bufferBuilder.vertex(gb + hb, 0.0, worldBorder.getMinZ()).uv(n + ib + fb, n + 128.0F).endVertex();
                    bufferBuilder.vertex(gb, 0.0, worldBorder.getMinZ()).uv(n + fb, n + 128.0F).endVertex();
                    gb++;
                }
            }

            tesselator.end();
            bufferBuilder.offset(0.0, 0.0, 0.0);
            RenderSystem.enableCull();
            RenderSystem.disableAlphaTest();
            RenderSystem.polygonOffset(0.0F, 0.0F);
            RenderSystem.disablePolygonOffset();
            RenderSystem.enableAlphaTest();
            RenderSystem.disableBlend();
            RenderSystem.popMatrix();
            RenderSystem.depthMask(true);
        }
    }

    private void renderHitOutline(Entity entity, HitResult hitResult, int i, double d, double e, double f) {
        if (i == 0 && hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
            BlockState blockState = this.level.getBlockState(blockPos);
            if (!blockState.isAir() && this.level.getWorldBorder().isWithinBounds(blockPos)) {
                renderShape(
                    blockState.getShape(this.level, blockPos, CollisionContext.of(entity)),
                    blockPos.getX() - d,
                    blockPos.getY() - e,
                    blockPos.getZ() - f,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.4F
                );
            }
        }
    }

    public static void renderShape(VoxelShape voxelShape, double d, double e, double f, float g, float h, float i, float j) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        bufferBuilder.begin(1, DefaultVertexFormat.POSITION_COLOR);
        voxelShape.forAllEdges((k, l, m, n, o, p) -> {
            bufferBuilder.vertex(k + d, l + e, m + f).color(g, h, i, j).endVertex();
            bufferBuilder.vertex(n + d, o + e, p + f).color(g, h, i, j).endVertex();
        });
        tesselator.end();
    }

    public static void renderLineBox(double d, double e, double f, double g, double h, double i, float j, float k, float l, float m) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuilder();
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
        addChainedLineBoxVertices(bufferBuilder, d, e, f, g, h, i, j, k, l, m);
        tesselator.end();
    }

    public static void addChainedLineBoxVertices(
        BufferBuilder bufferBuilder, double d, double e, double f, double g, double h, double i, float j, float k, float l, float m
    ) {
        bufferBuilder.vertex(d, e, f).color(j, k, l, 0.0F).endVertex();
        bufferBuilder.vertex(d, e, f).color(j, k, l, m).endVertex();
        bufferBuilder.vertex(g, e, f).color(j, k, l, m).endVertex();
        bufferBuilder.vertex(g, e, i).color(j, k, l, m).endVertex();
        bufferBuilder.vertex(d, e, i).color(j, k, l, m).endVertex();
        bufferBuilder.vertex(d, e, f).color(j, k, l, m).endVertex();
        bufferBuilder.vertex(d, h, f).color(j, k, l, m).endVertex();
        bufferBuilder.vertex(g, h, f).color(j, k, l, m).endVertex();
        bufferBuilder.vertex(g, h, i).color(j, k, l, m).endVertex();
        bufferBuilder.vertex(d, h, i).color(j, k, l, m).endVertex();
        bufferBuilder.vertex(d, h, f).color(j, k, l, m).endVertex();
        bufferBuilder.vertex(d, h, i).color(j, k, l, 0.0F).endVertex();
        bufferBuilder.vertex(d, e, i).color(j, k, l, m).endVertex();
        bufferBuilder.vertex(g, h, i).color(j, k, l, 0.0F).endVertex();
        bufferBuilder.vertex(g, e, i).color(j, k, l, m).endVertex();
        bufferBuilder.vertex(g, h, f).color(j, k, l, 0.0F).endVertex();
        bufferBuilder.vertex(g, e, f).color(j, k, l, m).endVertex();
        bufferBuilder.vertex(g, e, f).color(j, k, l, 0.0F).endVertex();
    }

    public void blockChanged(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, BlockState blockState2, int i) {
        this.setBlockDirty(blockPos, (i & 8) != 0);
    }

    private void setBlockDirty(BlockPos blockPos, boolean bl) {
        for (int i = blockPos.getZ() - 1; i <= blockPos.getZ() + 1; i++) {
            for (int j = blockPos.getX() - 1; j <= blockPos.getX() + 1; j++) {
                for (int k = blockPos.getY() - 1; k <= blockPos.getY() + 1; k++) {
                    this.setSectionDirty(j >> 4, k >> 4, i >> 4, bl);
                }
            }
        }
    }

    public void setBlocksDirty(int i, int j, int k, int l, int m, int n) {
        for (int o = k - 1; o <= n + 1; o++) {
            for (int p = i - 1; p <= l + 1; p++) {
                for (int q = j - 1; q <= m + 1; q++) {
                    this.setSectionDirty(p >> 4, q >> 4, o >> 4);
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
        for (int l = k - 1; l <= k + 1; l++) {
            for (int m = i - 1; m <= i + 1; m++) {
                for (int n = j - 1; n <= j + 1; n++) {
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
        SoundInstance soundInstance = this.playingRecords.get(blockPos);
        if (soundInstance != null) {
            this.minecraft.getSoundManager().stop(soundInstance);
            this.playingRecords.remove(blockPos);
        }

        if (soundEvent != null) {
            RecordItem recordItem = RecordItem.getBySound(soundEvent);
            if (recordItem != null) {
                this.minecraft.gui.setNowPlaying(recordItem.getDisplayName().getColoredString());
            }

            soundInstance = SimpleSoundInstance.forRecord(soundEvent, blockPos.getX(), blockPos.getY(), blockPos.getZ());
            this.playingRecords.put(blockPos, soundInstance);
            this.minecraft.getSoundManager().play(soundInstance);
        }

        this.notifyNearbyEntities(this.level, blockPos, soundEvent != null);
    }

    private void notifyNearbyEntities(Level level, BlockPos blockPos, boolean bl) {
        for (LivingEntity livingEntity : level.getEntitiesOfClass(LivingEntity.class, new AABB(blockPos).inflate(3.0))) {
            livingEntity.setRecordPlayingNearby(blockPos, bl);
        }
    }

    public void addParticle(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
        this.addParticle(particleOptions, bl, false, d, e, f, g, h, i);
    }

    public void addParticle(ParticleOptions particleOptions, boolean bl, boolean bl2, double d, double e, double f, double g, double h, double i) {
        try {
            this.addParticleInternal(particleOptions, bl, bl2, d, e, f, g, h, i);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Exception while adding particle");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Particle being added");
            crashReportCategory.setDetail("ID", Registry.PARTICLE_TYPE.getKey((ParticleType<? extends ParticleOptions>)particleOptions.getType()));
            crashReportCategory.setDetail("Parameters", particleOptions.writeToString());
            crashReportCategory.setDetail("Position", () -> CrashReportCategory.formatLocation(d, e, f));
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
        if (this.minecraft != null && camera.isInitialized() && this.minecraft.particleEngine != null) {
            ParticleStatus particleStatus = this.calculateParticleLevel(bl2);
            if (bl) {
                return this.minecraft.particleEngine.createParticle(particleOptions, d, e, f, g, h, i);
            } else if (camera.getPosition().distanceToSqr(d, e, f) > 1024.0) {
                return null;
            } else {
                return particleStatus == ParticleStatus.MINIMAL ? null : this.minecraft.particleEngine.createParticle(particleOptions, d, e, f, g, h, i);
            }
        } else {
            return null;
        }
    }

    private ParticleStatus calculateParticleLevel(boolean bl) {
        ParticleStatus particleStatus = this.minecraft.options.particles;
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
                    double d = blockPos.getX() - camera.getPosition().x;
                    double e = blockPos.getY() - camera.getPosition().y;
                    double f = blockPos.getZ() - camera.getPosition().z;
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
        }
    }

    public void levelEvent(Player player, int i, BlockPos blockPos, int j) {
        Random random = this.level.random;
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
            case 1005:
                this.level.playLocalSound(blockPos, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1006:
                this.level.playLocalSound(blockPos, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1007:
                this.level
                    .playLocalSound(blockPos, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1008:
                this.level.playLocalSound(blockPos, SoundEvents.FENCE_GATE_OPEN, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1009:
                this.level
                    .playLocalSound(
                        blockPos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (random.nextFloat() - random.nextFloat()) * 0.8F, false
                    );
                break;
            case 1010:
                if (Item.byId(j) instanceof RecordItem) {
                    this.playStreamingMusic(((RecordItem)Item.byId(j)).getSound(), blockPos);
                } else {
                    this.playStreamingMusic(null, blockPos);
                }
                break;
            case 1011:
                this.level.playLocalSound(blockPos, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1012:
                this.level
                    .playLocalSound(blockPos, SoundEvents.WOODEN_DOOR_CLOSE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1013:
                this.level
                    .playLocalSound(blockPos, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1014:
                this.level.playLocalSound(blockPos, SoundEvents.FENCE_GATE_CLOSE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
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
                this.level.playLocalSound(blockPos, SoundEvents.ANVIL_DESTROY, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1030:
                this.level.playLocalSound(blockPos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1031:
                this.level.playLocalSound(blockPos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.3F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1032:
                this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PORTAL_TRAVEL, random.nextFloat() * 0.4F + 0.8F));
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
                this.level
                    .playLocalSound(blockPos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1037:
                this.level
                    .playLocalSound(blockPos, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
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
            case 1500:
                ComposterBlock.handleFill(this.level, blockPos, j > 0);
                break;
            case 1501:
                this.level
                    .playLocalSound(
                        blockPos,
                        SoundEvents.LAVA_EXTINGUISH,
                        SoundSource.BLOCKS,
                        0.5F,
                        2.6F + (this.level.getRandom().nextFloat() - this.level.getRandom().nextFloat()) * 0.8F,
                        false
                    );

                for (int qb = 0; qb < 8; qb++) {
                    this.level
                        .addParticle(
                            ParticleTypes.LARGE_SMOKE, blockPos.getX() + Math.random(), blockPos.getY() + 1.2, blockPos.getZ() + Math.random(), 0.0, 0.0, 0.0
                        );
                }
                break;
            case 1502:
                this.level
                    .playLocalSound(
                        blockPos,
                        SoundEvents.REDSTONE_TORCH_BURNOUT,
                        SoundSource.BLOCKS,
                        0.5F,
                        2.6F + (this.level.random.nextFloat() - this.level.random.nextFloat()) * 0.8F,
                        false
                    );

                for (int rb = 0; rb < 5; rb++) {
                    double sb = blockPos.getX() + random.nextDouble() * 0.6 + 0.2;
                    double tb = blockPos.getY() + random.nextDouble() * 0.6 + 0.2;
                    double ub = blockPos.getZ() + random.nextDouble() * 0.6 + 0.2;
                    this.level.addParticle(ParticleTypes.SMOKE, sb, tb, ub, 0.0, 0.0, 0.0);
                }
                break;
            case 1503:
                this.level.playLocalSound(blockPos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 1.0F, 1.0F, false);

                for (int vb = 0; vb < 16; vb++) {
                    double wb = blockPos.getX() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
                    double xb = blockPos.getY() + 0.8125F;
                    double yb = blockPos.getZ() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
                    double zb = 0.0;
                    double ac = 0.0;
                    double bc = 0.0;
                    this.level.addParticle(ParticleTypes.SMOKE, wb, xb, yb, 0.0, 0.0, 0.0);
                }
                break;
            case 2000:
                Direction direction = Direction.from3DDataValue(j);
                int k = direction.getStepX();
                int l = direction.getStepY();
                int m = direction.getStepZ();
                double d = blockPos.getX() + k * 0.6 + 0.5;
                double e = blockPos.getY() + l * 0.6 + 0.5;
                double f = blockPos.getZ() + m * 0.6 + 0.5;

                for (int n = 0; n < 10; n++) {
                    double g = random.nextDouble() * 0.2 + 0.01;
                    double h = d + k * 0.01 + (random.nextDouble() - 0.5) * m * 0.5;
                    double o = e + l * 0.01 + (random.nextDouble() - 0.5) * l * 0.5;
                    double p = f + m * 0.01 + (random.nextDouble() - 0.5) * k * 0.5;
                    double q = k * g + random.nextGaussian() * 0.01;
                    double r = l * g + random.nextGaussian() * 0.01;
                    double s = m * g + random.nextGaussian() * 0.01;
                    this.addParticle(ParticleTypes.SMOKE, h, o, p, q, r, s);
                }
                break;
            case 2001:
                BlockState blockState = Block.stateById(j);
                if (!blockState.isAir()) {
                    SoundType soundType = blockState.getSoundType();
                    this.level
                        .playLocalSound(
                            blockPos, soundType.getBreakSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F, false
                        );
                }

                this.minecraft.particleEngine.destroy(blockPos, blockState);
                break;
            case 2002:
            case 2007:
                double y = blockPos.getX();
                double z = blockPos.getY();
                double ab = blockPos.getZ();

                for (int bb = 0; bb < 8; bb++) {
                    this.addParticle(
                        new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.SPLASH_POTION)),
                        y,
                        z,
                        ab,
                        random.nextGaussian() * 0.15,
                        random.nextDouble() * 0.2,
                        random.nextGaussian() * 0.15
                    );
                }

                float cb = (j >> 16 & 0xFF) / 255.0F;
                float db = (j >> 8 & 0xFF) / 255.0F;
                float eb = (j >> 0 & 0xFF) / 255.0F;
                ParticleOptions particleOptions = i == 2007 ? ParticleTypes.INSTANT_EFFECT : ParticleTypes.EFFECT;

                for (int fb = 0; fb < 100; fb++) {
                    double gb = random.nextDouble() * 4.0;
                    double hb = random.nextDouble() * Math.PI * 2.0;
                    double ib = Math.cos(hb) * gb;
                    double jb = 0.01 + random.nextDouble() * 0.5;
                    double kb = Math.sin(hb) * gb;
                    Particle particle = this.addParticleInternal(
                        particleOptions, particleOptions.getType().getOverrideLimiter(), y + ib * 0.1, z + 0.3, ab + kb * 0.1, ib, jb, kb
                    );
                    if (particle != null) {
                        float lb = 0.75F + random.nextFloat() * 0.25F;
                        particle.setColor(cb * lb, db * lb, eb * lb);
                        particle.setPower((float)gb);
                    }
                }

                this.level
                    .playLocalSound(blockPos, SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 2003:
                double t = blockPos.getX() + 0.5;
                double u = blockPos.getY();
                double v = blockPos.getZ() + 0.5;

                for (int w = 0; w < 8; w++) {
                    this.addParticle(
                        new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.ENDER_EYE)),
                        t,
                        u,
                        v,
                        random.nextGaussian() * 0.15,
                        random.nextDouble() * 0.2,
                        random.nextGaussian() * 0.15
                    );
                }

                for (double x = 0.0; x < Math.PI * 2; x += Math.PI / 20) {
                    this.addParticle(ParticleTypes.PORTAL, t + Math.cos(x) * 5.0, u - 0.4, v + Math.sin(x) * 5.0, Math.cos(x) * -5.0, 0.0, Math.sin(x) * -5.0);
                    this.addParticle(ParticleTypes.PORTAL, t + Math.cos(x) * 5.0, u - 0.4, v + Math.sin(x) * 5.0, Math.cos(x) * -7.0, 0.0, Math.sin(x) * -7.0);
                }
                break;
            case 2004:
                for (int mb = 0; mb < 20; mb++) {
                    double nb = blockPos.getX() + 0.5 + (this.level.random.nextFloat() - 0.5) * 2.0;
                    double ob = blockPos.getY() + 0.5 + (this.level.random.nextFloat() - 0.5) * 2.0;
                    double pb = blockPos.getZ() + 0.5 + (this.level.random.nextFloat() - 0.5) * 2.0;
                    this.level.addParticle(ParticleTypes.SMOKE, nb, ob, pb, 0.0, 0.0, 0.0);
                    this.level.addParticle(ParticleTypes.FLAME, nb, ob, pb, 0.0, 0.0, 0.0);
                }
                break;
            case 2005:
                BoneMealItem.addGrowthParticles(this.level, blockPos, j);
                break;
            case 2006:
                for (int cc = 0; cc < 200; cc++) {
                    float dc = random.nextFloat() * 4.0F;
                    float ec = random.nextFloat() * (float) (Math.PI * 2);
                    double fc = Mth.cos(ec) * dc;
                    double gc = 0.01 + random.nextDouble() * 0.5;
                    double hc = Mth.sin(ec) * dc;
                    Particle particle2 = this.addParticleInternal(
                        ParticleTypes.DRAGON_BREATH, false, blockPos.getX() + fc * 0.1, blockPos.getY() + 0.3, blockPos.getZ() + hc * 0.1, fc, gc, hc
                    );
                    if (particle2 != null) {
                        particle2.setPower(dc);
                    }
                }

                this.level
                    .playLocalSound(
                        blockPos, SoundEvents.DRAGON_FIREBALL_EXPLODE, SoundSource.HOSTILE, 1.0F, this.level.random.nextFloat() * 0.1F + 0.9F, false
                    );
                break;
            case 2008:
                this.level.addParticle(ParticleTypes.EXPLOSION, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, 0.0, 0.0, 0.0);
                break;
            case 2009:
                for (int ic = 0; ic < 8; ic++) {
                    this.level
                        .addParticle(
                            ParticleTypes.CLOUD, blockPos.getX() + Math.random(), blockPos.getY() + 1.2, blockPos.getZ() + Math.random(), 0.0, 0.0, 0.0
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
        }
    }

    public void destroyBlockProgress(int i, BlockPos blockPos, int j) {
        if (j >= 0 && j < 10) {
            BlockDestructionProgress blockDestructionProgress = this.destroyingBlocks.get(i);
            if (blockDestructionProgress == null
                || blockDestructionProgress.getPos().getX() != blockPos.getX()
                || blockDestructionProgress.getPos().getY() != blockPos.getY()
                || blockDestructionProgress.getPos().getZ() != blockPos.getZ()) {
                blockDestructionProgress = new BlockDestructionProgress(i, blockPos);
                this.destroyingBlocks.put(i, blockDestructionProgress);
            }

            blockDestructionProgress.setProgress(j);
            blockDestructionProgress.updateTick(this.ticks);
        } else {
            this.destroyingBlocks.remove(i);
        }
    }

    public boolean hasRenderedAllChunks() {
        return this.chunksToCompile.isEmpty() && this.chunkRenderDispatcher.isQueueEmpty();
    }

    public void needsUpdate() {
        this.needsUpdate = true;
        this.generateClouds = true;
    }

    public void updateGlobalBlockEntities(Collection<BlockEntity> collection, Collection<BlockEntity> collection2) {
        synchronized (this.globalBlockEntities) {
            this.globalBlockEntities.removeAll(collection);
            this.globalBlockEntities.addAll(collection2);
        }
    }

    @Environment(EnvType.CLIENT)
    class RenderChunkInfo {
        private final ChunkRenderDispatcher.RenderChunk chunk;
        private final Direction sourceDirection;
        private byte directions;
        private final int step;

        private RenderChunkInfo(ChunkRenderDispatcher.RenderChunk renderChunk, Direction direction, @Nullable int i) {
            this.chunk = renderChunk;
            this.sourceDirection = direction;
            this.step = i;
        }

        public void setDirections(byte b, Direction direction) {
            this.directions = (byte)(this.directions | b | 1 << direction.ordinal());
        }

        public boolean hasDirection(Direction direction) {
            return (this.directions & 1 << direction.ordinal()) > 0;
        }
    }
}

