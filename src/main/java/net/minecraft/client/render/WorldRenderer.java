package net.minecraft.client.render;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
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
import net.minecraft.class_4538;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.AbstractSkullBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.ComposterBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GlBuffer;
import net.minecraft.client.gl.GlFramebuffer;
import net.minecraft.client.gl.ShaderEffect;
import net.minecraft.client.options.CloudRenderMode;
import net.minecraft.client.options.ParticlesOption;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.chunk.ChunkBatcher;
import net.minecraft.client.render.chunk.ChunkOcclusionGraphBuilder;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.model.ModelLoader;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.math.Vector4f;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.SynchronousResourceReloadListener;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.SystemUtil;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.registry.Registry;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.DimensionType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldRenderer implements AutoCloseable, SynchronousResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MOON_PHASES_TEX = new Identifier("textures/environment/moon_phases.png");
    private static final Identifier SUN_TEX = new Identifier("textures/environment/sun.png");
    private static final Identifier CLOUDS_TEX = new Identifier("textures/environment/clouds.png");
    private static final Identifier END_SKY_TEX = new Identifier("textures/environment/end_sky.png");
    private static final Identifier FORCEFIELD_TEX = new Identifier("textures/misc/forcefield.png");
    private static final Identifier field_20797 = new Identifier("textures/environment/rain.png");
    private static final Identifier field_20798 = new Identifier("textures/environment/snow.png");
    public static final Direction[] DIRECTIONS = Direction.values();
    private final MinecraftClient client;
    private final TextureManager textureManager;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private final BackgroundRenderer chunkRendererList;
    private ClientWorld world;
    private Set<ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer> chunkRenderers = Sets.newLinkedHashSet();
    private List<WorldRenderer.ChunkInfo> chunkInfos = Lists.newArrayListWithCapacity(69696);
    private final Set<BlockEntity> blockEntities = Sets.newHashSet();
    private ChunkRenderDispatcher chunkRenderDispatcher;
    private final VertexFormat field_4100 = VertexFormats.POSITION;
    private GlBuffer starsBuffer;
    private GlBuffer field_4087;
    private GlBuffer field_4102;
    private boolean cloudsDirty = true;
    private GlBuffer cloudsBuffer;
    private int ticks;
    private final Map<Integer, PartiallyBrokenBlockEntry> partiallyBrokenBlocks = Maps.newHashMap();
    private final Map<BlockPos, SoundInstance> playingSongs = Maps.newHashMap();
    private final List<Sprite> destroyStages = IntStream.range(0, 10).mapToObj(ix -> null).collect(Collectors.toList());
    private GlFramebuffer entityOutlinesFramebuffer;
    private ShaderEffect entityOutlineShader;
    private double lastCameraChunkUpdateX = Double.MIN_VALUE;
    private double lastCameraChunkUpdateY = Double.MIN_VALUE;
    private double lastCameraChunkUpdateZ = Double.MIN_VALUE;
    private int cameraChunkX = Integer.MIN_VALUE;
    private int cameraChunkY = Integer.MIN_VALUE;
    private int cameraChunkZ = Integer.MIN_VALUE;
    private double lastCameraX = Double.MIN_VALUE;
    private double lastCameraY = Double.MIN_VALUE;
    private double lastCameraZ = Double.MIN_VALUE;
    private double lastCameraPitch = Double.MIN_VALUE;
    private double lastCameraYaw = Double.MIN_VALUE;
    private int field_4082 = Integer.MIN_VALUE;
    private int field_4097 = Integer.MIN_VALUE;
    private int field_4116 = Integer.MIN_VALUE;
    private net.minecraft.util.math.Vec3d field_4072 = net.minecraft.util.math.Vec3d.ZERO;
    private CloudRenderMode field_4080;
    private ChunkBatcher chunkBatcher;
    private final VertexFormat field_20791 = VertexFormats.POSITION_COLOR_UV_NORMAL;
    private int renderDistance = -1;
    private int regularEntityCount;
    private int blockEntityCount;
    private boolean field_4066;
    private Frustum forcedFrustum;
    private final Vector4f[] field_4065 = new Vector4f[8];
    private final Vec3d forcedFrustumPosition = new Vec3d(0.0, 0.0, 0.0);
    private double lastTranslucentSortX;
    private double lastTranslucentSortY;
    private double lastTranslucentSortZ;
    private boolean terrainUpdateNecessary = true;
    private boolean entityOutlinesUpdateNecessary;
    private int field_20792;
    private int field_20793;
    private final float[] field_20794 = new float[1024];
    private final float[] field_20795 = new float[1024];
    private final BufferBuilder field_20796 = new BufferBuilder(BlockRenderLayer.field_20799.method_22722());

    public WorldRenderer(MinecraftClient minecraftClient) {
        this.client = minecraftClient;
        this.entityRenderDispatcher = minecraftClient.getEntityRenderManager();
        this.chunkRendererList = new BackgroundRenderer();
        this.textureManager = minecraftClient.getTextureManager();

        for (int i = 0; i < 32; i++) {
            for (int j = 0; j < 32; j++) {
                float f = j - 16;
                float g = i - 16;
                float h = MathHelper.sqrt(f * f + g * g);
                this.field_20794[i << 5 | j] = -g / h;
                this.field_20795[i << 5 | j] = f / h;
            }
        }

        this.renderStars();
        this.method_3277();
        this.method_3265();
    }

    private void method_22714(LightmapTextureManager lightmapTextureManager, Camera camera, float f) {
        float g = this.client.world.getRainGradient(f);
        if (!(g <= 0.0F)) {
            lightmapTextureManager.enable();
            World world = this.client.world;
            int i = MathHelper.floor(camera.getPos().x);
            int j = MathHelper.floor(camera.getPos().y);
            int k = MathHelper.floor(camera.getPos().z);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
            RenderSystem.disableCull();
            RenderSystem.normal3f(0.0F, 1.0F, 0.0F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.defaultAlphaFunc();
            double d = camera.getPos().x;
            double e = camera.getPos().y;
            double h = camera.getPos().z;
            int l = MathHelper.floor(e);
            int m = 5;
            if (this.client.options.fancyGraphics) {
                m = 10;
            }

            int n = -1;
            float o = this.ticks + f;
            bufferBuilder.setOffset(-d, -e, -h);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int p = k - m; p <= k + m; p++) {
                for (int q = i - m; q <= i + m; q++) {
                    int r = (p - k + 16) * 32 + q - i + 16;
                    double s = this.field_20794[r] * 0.5;
                    double t = this.field_20795[r] * 0.5;
                    mutable.set(q, 0, p);
                    Biome biome = world.getBiome(mutable);
                    if (biome.getPrecipitation() != Biome.Precipitation.NONE) {
                        int u = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, mutable).getY();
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
                            mutable.set(q, v, p);
                            float y = biome.getTemperature(mutable);
                            if (y >= 0.15F) {
                                if (n != 0) {
                                    if (n >= 0) {
                                        tessellator.draw();
                                    }

                                    n = 0;
                                    this.client.getTextureManager().method_22813(field_20797);
                                    bufferBuilder.begin(7, VertexFormats.POSITION_UV_COLOR_LMAP);
                                }

                                double z = -((double)(this.ticks + q * q * 3121 + q * 45238971 + p * p * 418711 + p * 13761 & 31) + f)
                                    / 32.0
                                    * (3.0 + random.nextDouble());
                                double ab = q + 0.5F - camera.getPos().x;
                                double bb = p + 0.5F - camera.getPos().z;
                                float cb = MathHelper.sqrt(ab * ab + bb * bb) / m;
                                float db = ((1.0F - cb * cb) * 0.5F + 0.5F) * g;
                                mutable.set(q, x, p);
                                int eb = world.getLightmapIndex(mutable);
                                int fb = eb >> 16 & 65535;
                                int gb = eb & 65535;
                                bufferBuilder.vertex(q - s + 0.5, w, p - t + 0.5).texture(0.0, v * 0.25 + z).color(1.0F, 1.0F, 1.0F, db).texture(fb, gb).next();
                                bufferBuilder.vertex(q + s + 0.5, w, p + t + 0.5).texture(1.0, v * 0.25 + z).color(1.0F, 1.0F, 1.0F, db).texture(fb, gb).next();
                                bufferBuilder.vertex(q + s + 0.5, v, p + t + 0.5).texture(1.0, w * 0.25 + z).color(1.0F, 1.0F, 1.0F, db).texture(fb, gb).next();
                                bufferBuilder.vertex(q - s + 0.5, v, p - t + 0.5).texture(0.0, w * 0.25 + z).color(1.0F, 1.0F, 1.0F, db).texture(fb, gb).next();
                            } else {
                                if (n != 1) {
                                    if (n >= 0) {
                                        tessellator.draw();
                                    }

                                    n = 1;
                                    this.client.getTextureManager().method_22813(field_20798);
                                    bufferBuilder.begin(7, VertexFormats.POSITION_UV_COLOR_LMAP);
                                }

                                double hb = -((this.ticks & 511) + f) / 512.0F;
                                double ib = random.nextDouble() + o * 0.01 * (float)random.nextGaussian();
                                double jb = random.nextDouble() + o * (float)random.nextGaussian() * 0.001;
                                double kb = q + 0.5F - camera.getPos().x;
                                double lb = p + 0.5F - camera.getPos().z;
                                float mb = MathHelper.sqrt(kb * kb + lb * lb) / m;
                                float nb = ((1.0F - mb * mb) * 0.3F + 0.5F) * g;
                                mutable.set(q, x, p);
                                int ob = (world.getLightmapIndex(mutable) * 3 + 15728880) / 4;
                                int pb = ob >> 16 & 65535;
                                int qb = ob & 65535;
                                bufferBuilder.vertex(q - s + 0.5, w, p - t + 0.5)
                                    .texture(0.0 + ib, v * 0.25 + hb + jb)
                                    .color(1.0F, 1.0F, 1.0F, nb)
                                    .texture(pb, qb)
                                    .next();
                                bufferBuilder.vertex(q + s + 0.5, w, p + t + 0.5)
                                    .texture(1.0 + ib, v * 0.25 + hb + jb)
                                    .color(1.0F, 1.0F, 1.0F, nb)
                                    .texture(pb, qb)
                                    .next();
                                bufferBuilder.vertex(q + s + 0.5, v, p + t + 0.5)
                                    .texture(1.0 + ib, w * 0.25 + hb + jb)
                                    .color(1.0F, 1.0F, 1.0F, nb)
                                    .texture(pb, qb)
                                    .next();
                                bufferBuilder.vertex(q - s + 0.5, v, p - t + 0.5)
                                    .texture(0.0 + ib, w * 0.25 + hb + jb)
                                    .color(1.0F, 1.0F, 1.0F, nb)
                                    .texture(pb, qb)
                                    .next();
                            }
                        }
                    }
                }
            }

            if (n >= 0) {
                tessellator.draw();
            }

            bufferBuilder.setOffset(0.0, 0.0, 0.0);
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.defaultAlphaFunc();
            lightmapTextureManager.disable();
        }
    }

    public void method_22713(Camera camera) {
        float f = this.client.world.getRainGradient(1.0F);
        if (!this.client.options.fancyGraphics) {
            f /= 2.0F;
        }

        if (f != 0.0F) {
            Random random = new Random(this.ticks * 312987231L);
            class_4538 blockRenderView = this.client.world;
            BlockPos blockPos = new BlockPos(camera.getPos());
            int i = 10;
            double d = 0.0;
            double e = 0.0;
            double g = 0.0;
            int j = 0;
            int k = (int)(100.0F * f * f);
            if (this.client.options.particles == ParticlesOption.DECREASED) {
                k >>= 1;
            } else if (this.client.options.particles == ParticlesOption.MINIMAL) {
                k = 0;
            }

            for (int l = 0; l < k; l++) {
                BlockPos blockPos2 = blockRenderView.getTopPosition(
                    Heightmap.Type.MOTION_BLOCKING, blockPos.add(random.nextInt(10) - random.nextInt(10), 0, random.nextInt(10) - random.nextInt(10))
                );
                Biome biome = blockRenderView.getBiome(blockPos2);
                BlockPos blockPos3 = blockPos2.down();
                if (blockPos2.getY() <= blockPos.getY() + 10
                    && blockPos2.getY() >= blockPos.getY() - 10
                    && biome.getPrecipitation() == Biome.Precipitation.RAIN
                    && biome.getTemperature(blockPos2) >= 0.15F) {
                    double h = random.nextDouble();
                    double m = random.nextDouble();
                    BlockState blockState = blockRenderView.getBlockState(blockPos3);
                    FluidState fluidState = blockRenderView.getFluidState(blockPos2);
                    VoxelShape voxelShape = blockState.getCollisionShape(blockRenderView, blockPos3);
                    double n = voxelShape.method_1102(Direction.Axis.Y, h, m);
                    double o = fluidState.getHeight(blockRenderView, blockPos2);
                    double p;
                    double q;
                    if (n >= o) {
                        p = n;
                        q = voxelShape.method_1093(Direction.Axis.Y, h, m);
                    } else {
                        p = 0.0;
                        q = 0.0;
                    }

                    if (p > -Double.MAX_VALUE) {
                        if (!fluidState.matches(FluidTags.LAVA)
                            && blockState.getBlock() != Blocks.MAGMA_BLOCK
                            && (blockState.getBlock() != Blocks.CAMPFIRE || !blockState.get(CampfireBlock.LIT))) {
                            if (random.nextInt(++j) == 0) {
                                d = blockPos3.getX() + h;
                                e = blockPos3.getY() + 0.1F + p - 1.0;
                                g = blockPos3.getZ() + m;
                            }

                            this.client
                                .world
                                .addParticle(ParticleTypes.RAIN, blockPos3.getX() + h, blockPos3.getY() + 0.1F + p, blockPos3.getZ() + m, 0.0, 0.0, 0.0);
                        } else {
                            this.client
                                .world
                                .addParticle(ParticleTypes.SMOKE, blockPos2.getX() + h, blockPos2.getY() + 0.1F - q, blockPos2.getZ() + m, 0.0, 0.0, 0.0);
                        }
                    }
                }
            }

            if (j > 0 && random.nextInt(3) < this.field_20793++) {
                this.field_20793 = 0;
                if (e > blockPos.getY() + 1
                    && blockRenderView.getTopPosition(Heightmap.Type.MOTION_BLOCKING, blockPos).getY() > MathHelper.floor(blockPos.getY())) {
                    this.client.world.playSound(d, e, g, SoundEvents.WEATHER_RAIN_ABOVE, SoundCategory.WEATHER, 0.1F, 0.5F, false);
                } else {
                    this.client.world.playSound(d, e, g, SoundEvents.WEATHER_RAIN, SoundCategory.WEATHER, 0.2F, 1.0F, false);
                }
            }
        }
    }

    @Override
    public void close() {
        if (this.entityOutlineShader != null) {
            this.entityOutlineShader.close();
        }
    }

    @Override
    public void apply(ResourceManager resourceManager) {
        this.textureManager.method_22813(FORCEFIELD_TEX);
        RenderSystem.texParameter(3553, 10242, 10497);
        RenderSystem.texParameter(3553, 10243, 10497);
        RenderSystem.bindTexture(0);
        this.loadDestroyStageTextures();
        this.loadEntityOutlineShader();
    }

    private void loadDestroyStageTextures() {
        SpriteAtlasTexture spriteAtlasTexture = this.client.getSpriteAtlas();

        for (int i = 0; i < 10; i++) {
            this.destroyStages.set(i, spriteAtlasTexture.getSprite(ModelLoader.field_20848.get(i)));
        }
    }

    public void loadEntityOutlineShader() {
        if (this.entityOutlineShader != null) {
            this.entityOutlineShader.close();
        }

        Identifier identifier = new Identifier("shaders/post/entity_outline.json");

        try {
            this.entityOutlineShader = new ShaderEffect(
                this.client.getTextureManager(), this.client.getResourceManager(), this.client.getFramebuffer(), identifier
            );
            this.entityOutlineShader.setupDimensions(this.client.method_22683().getFramebufferWidth(), this.client.method_22683().getFramebufferHeight());
            this.entityOutlinesFramebuffer = this.entityOutlineShader.getSecondaryTarget("final");
        } catch (IOException iOException) {
            LOGGER.warn("Failed to load shader: {}", identifier, iOException);
            this.entityOutlineShader = null;
            this.entityOutlinesFramebuffer = null;
        } catch (JsonSyntaxException jsonSyntaxException) {
            LOGGER.warn("Failed to load shader: {}", identifier, jsonSyntaxException);
            this.entityOutlineShader = null;
            this.entityOutlinesFramebuffer = null;
        }
    }

    public void drawEntityOutlinesFramebuffer() {
        if (this.canDrawEntityOutlines()) {
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(
                GlStateManager.class_4535.SRC_ALPHA,
                GlStateManager.class_4534.ONE_MINUS_SRC_ALPHA,
                GlStateManager.class_4535.ZERO,
                GlStateManager.class_4534.ONE
            );
            this.entityOutlinesFramebuffer
                .method_22594(this.client.method_22683().getFramebufferWidth(), this.client.method_22683().getFramebufferHeight(), false);
            RenderSystem.disableBlend();
        }
    }

    protected boolean canDrawEntityOutlines() {
        return this.entityOutlinesFramebuffer != null && this.entityOutlineShader != null && this.client.player != null;
    }

    private void method_3265() {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
        if (this.field_4102 != null) {
            this.field_4102.delete();
        }

        this.field_4102 = new GlBuffer(this.field_4100);
        this.method_3283(bufferBuilder, -16.0F, true);
        bufferBuilder.end();
        this.field_4102.set(bufferBuilder);
    }

    private void method_3277() {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
        if (this.field_4087 != null) {
            this.field_4087.delete();
        }

        this.field_4087 = new GlBuffer(this.field_4100);
        this.method_3283(bufferBuilder, 16.0F, false);
        bufferBuilder.end();
        this.field_4087.set(bufferBuilder);
    }

    private void method_3283(BufferBuilder bufferBuilder, float f, boolean bl) {
        int i = 64;
        int j = 6;
        bufferBuilder.begin(7, VertexFormats.POSITION);

        for (int k = -384; k <= 384; k += 64) {
            for (int l = -384; l <= 384; l += 64) {
                float g = k;
                float h = k + 64;
                if (bl) {
                    h = k;
                    g = k + 64;
                }

                bufferBuilder.vertex(g, f, l).next();
                bufferBuilder.vertex(h, f, l).next();
                bufferBuilder.vertex(h, f, l + 64).next();
                bufferBuilder.vertex(g, f, l + 64).next();
            }
        }
    }

    private void renderStars() {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
        if (this.starsBuffer != null) {
            this.starsBuffer.delete();
        }

        this.starsBuffer = new GlBuffer(this.field_4100);
        this.renderStars(bufferBuilder);
        bufferBuilder.end();
        this.starsBuffer.set(bufferBuilder);
    }

    private void renderStars(BufferBuilder bufferBuilder) {
        Random random = new Random(10842L);
        bufferBuilder.begin(7, VertexFormats.POSITION);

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
                    bufferBuilder.vertex(j + fb, k + gb, l + hb).next();
                }
            }
        }
    }

    public void setWorld(@Nullable ClientWorld clientWorld) {
        this.lastCameraChunkUpdateX = Double.MIN_VALUE;
        this.lastCameraChunkUpdateY = Double.MIN_VALUE;
        this.lastCameraChunkUpdateZ = Double.MIN_VALUE;
        this.cameraChunkX = Integer.MIN_VALUE;
        this.cameraChunkY = Integer.MIN_VALUE;
        this.cameraChunkZ = Integer.MIN_VALUE;
        this.entityRenderDispatcher.setWorld(clientWorld);
        this.world = clientWorld;
        if (clientWorld != null) {
            this.reload();
        } else {
            this.chunkRenderers.clear();
            this.chunkInfos.clear();
            if (this.chunkRenderDispatcher != null) {
                this.chunkRenderDispatcher.delete();
                this.chunkRenderDispatcher = null;
            }

            if (this.chunkBatcher != null) {
                this.chunkBatcher.stop();
            }

            this.chunkBatcher = null;
            this.blockEntities.clear();
        }
    }

    public void reload() {
        if (this.world != null) {
            if (this.chunkBatcher == null) {
                this.chunkBatcher = new ChunkBatcher(this.world, this, SystemUtil.getServerWorkerExecutor(), this.client.is64Bit());
            } else {
                this.chunkBatcher.method_22752(this.world);
            }

            this.terrainUpdateNecessary = true;
            this.cloudsDirty = true;
            BlockRenderLayer.method_22719(this.client.options.fancyGraphics);
            this.renderDistance = this.client.options.viewDistance;
            if (this.chunkRenderDispatcher != null) {
                this.chunkRenderDispatcher.delete();
            }

            this.clearChunkRenderers();
            synchronized (this.blockEntities) {
                this.blockEntities.clear();
            }

            this.chunkRenderDispatcher = new ChunkRenderDispatcher(this.chunkBatcher, this.world, this.client.options.viewDistance, this);
            if (this.world != null) {
                Entity entity = this.client.getCameraEntity();
                if (entity != null) {
                    this.chunkRenderDispatcher.updateCameraPosition(entity.x, entity.z);
                }
            }
        }
    }

    protected void clearChunkRenderers() {
        this.chunkRenderers.clear();
        this.chunkBatcher.reset();
    }

    public void onResized(int i, int j) {
        this.scheduleTerrainUpdate();
        if (this.entityOutlineShader != null) {
            this.entityOutlineShader.setupDimensions(i, j);
        }
    }

    public String getChunksDebugString() {
        int i = this.chunkRenderDispatcher.renderers.length;
        int j = this.getChunkNumber();
        return String.format(
            "C: %d/%d %sD: %d, %s",
            j,
            i,
            this.client.field_1730 ? "(s) " : "",
            this.renderDistance,
            this.chunkBatcher == null ? "null" : this.chunkBatcher.getDebugString()
        );
    }

    protected int getChunkNumber() {
        int i = 0;

        for (WorldRenderer.ChunkInfo chunkInfo : this.chunkInfos) {
            if (!chunkInfo.renderer.getData().isEmpty()) {
                i++;
            }
        }

        return i;
    }

    public String getEntitiesDebugString() {
        return "E: " + this.regularEntityCount + "/" + this.world.getRegularEntityCount() + ", B: " + this.blockEntityCount;
    }

    private void setUpTerrain(Camera camera, VisibleRegion visibleRegion, int i, boolean bl) {
        if (this.client.options.viewDistance != this.renderDistance) {
            this.reload();
        }

        this.world.getProfiler().push("camera");
        double d = this.client.player.x - this.lastCameraChunkUpdateX;
        double e = this.client.player.y - this.lastCameraChunkUpdateY;
        double f = this.client.player.z - this.lastCameraChunkUpdateZ;
        if (this.cameraChunkX != this.client.player.chunkX
            || this.cameraChunkY != this.client.player.chunkY
            || this.cameraChunkZ != this.client.player.chunkZ
            || d * d + e * e + f * f > 16.0) {
            this.lastCameraChunkUpdateX = this.client.player.x;
            this.lastCameraChunkUpdateY = this.client.player.y;
            this.lastCameraChunkUpdateZ = this.client.player.z;
            this.cameraChunkX = this.client.player.chunkX;
            this.cameraChunkY = this.client.player.chunkY;
            this.cameraChunkZ = this.client.player.chunkZ;
            this.chunkRenderDispatcher.updateCameraPosition(this.client.player.x, this.client.player.z);
        }

        this.world.getProfiler().swap("renderlistcamera");
        this.chunkBatcher.setCameraPosition(camera.getPos());
        this.world.getProfiler().swap("cull");
        if (this.forcedFrustum != null) {
            FrustumWithOrigin frustumWithOrigin = new FrustumWithOrigin(this.forcedFrustum);
            frustumWithOrigin.setOrigin(this.forcedFrustumPosition.x, this.forcedFrustumPosition.y, this.forcedFrustumPosition.z);
            visibleRegion = frustumWithOrigin;
        }

        this.client.getProfiler().swap("culling");
        BlockPos blockPos = camera.getBlockPos();
        ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer chunkRenderer = this.chunkRenderDispatcher.getChunkRenderer(blockPos);
        BlockPos blockPos2 = new BlockPos(
            MathHelper.floor(camera.getPos().x / 16.0) * 16, MathHelper.floor(camera.getPos().y / 16.0) * 16, MathHelper.floor(camera.getPos().z / 16.0) * 16
        );
        float g = camera.getPitch();
        float h = camera.getYaw();
        this.terrainUpdateNecessary = this.terrainUpdateNecessary
            || !this.chunkRenderers.isEmpty()
            || camera.getPos().x != this.lastCameraX
            || camera.getPos().y != this.lastCameraY
            || camera.getPos().z != this.lastCameraZ
            || g != this.lastCameraPitch
            || h != this.lastCameraYaw;
        this.lastCameraX = camera.getPos().x;
        this.lastCameraY = camera.getPos().y;
        this.lastCameraZ = camera.getPos().z;
        this.lastCameraPitch = g;
        this.lastCameraYaw = h;
        boolean bl2 = this.forcedFrustum != null;
        this.client.getProfiler().swap("update");
        if (!bl2 && this.terrainUpdateNecessary) {
            this.terrainUpdateNecessary = false;
            this.chunkInfos = Lists.newArrayList();
            Queue<WorldRenderer.ChunkInfo> queue = Queues.newArrayDeque();
            Entity.setRenderDistanceMultiplier(MathHelper.clamp(this.client.options.viewDistance / 8.0, 1.0, 2.5));
            boolean bl3 = this.client.field_1730;
            if (chunkRenderer != null) {
                boolean bl4 = false;
                WorldRenderer.ChunkInfo chunkInfo = new WorldRenderer.ChunkInfo(chunkRenderer, null, 0);
                Set<Direction> set = this.getOpenChunkFaces(blockPos);
                if (set.size() == 1) {
                    net.minecraft.util.math.Vec3d vec3d = camera.getHorizontalPlane();
                    Direction direction = Direction.getFacing(vec3d.x, vec3d.y, vec3d.z).getOpposite();
                    set.remove(direction);
                }

                if (set.isEmpty()) {
                    bl4 = true;
                }

                if (bl4 && !bl) {
                    this.chunkInfos.add(chunkInfo);
                } else {
                    if (bl && this.world.getBlockState(blockPos).isFullOpaque(this.world, blockPos)) {
                        bl3 = false;
                    }

                    chunkRenderer.method_3671(i);
                    queue.add(chunkInfo);
                }
            } else {
                int j = blockPos.getY() > 0 ? 248 : 8;

                for (int k = -this.renderDistance; k <= this.renderDistance; k++) {
                    for (int l = -this.renderDistance; l <= this.renderDistance; l++) {
                        ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer chunkRenderer2 = this.chunkRenderDispatcher
                            .getChunkRenderer(new BlockPos((k << 4) + 8, j, (l << 4) + 8));
                        if (chunkRenderer2 != null && visibleRegion.intersects(chunkRenderer2.boundingBox)) {
                            chunkRenderer2.method_3671(i);
                            queue.add(new WorldRenderer.ChunkInfo(chunkRenderer2, null, 0));
                        }
                    }
                }
            }

            this.client.getProfiler().push("iteration");

            while (!queue.isEmpty()) {
                WorldRenderer.ChunkInfo chunkInfo2 = queue.poll();
                ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer chunkRenderer3 = chunkInfo2.renderer;
                Direction direction2 = chunkInfo2.field_4125;
                this.chunkInfos.add(chunkInfo2);

                for (Direction direction3 : DIRECTIONS) {
                    ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer chunkRenderer4 = this.getAdjacentChunkRenderer(
                        blockPos2, chunkRenderer3, direction3
                    );
                    if ((!bl3 || !chunkInfo2.method_3298(direction3.getOpposite()))
                        && (!bl3 || direction2 == null || chunkRenderer3.getData().isVisibleThrough(direction2.getOpposite(), direction3))
                        && chunkRenderer4 != null
                        && chunkRenderer4.shouldBuild()
                        && chunkRenderer4.method_3671(i)
                        && visibleRegion.intersects(chunkRenderer4.boundingBox)) {
                        WorldRenderer.ChunkInfo chunkInfo3 = new WorldRenderer.ChunkInfo(chunkRenderer4, direction3, chunkInfo2.field_4122 + 1);
                        chunkInfo3.method_3299(chunkInfo2.field_4126, direction3);
                        queue.add(chunkInfo3);
                    }
                }
            }

            this.client.getProfiler().pop();
        }

        this.client.getProfiler().swap("captureFrustum");
        if (this.field_4066) {
            this.method_3275(camera.getPos().x, camera.getPos().y, camera.getPos().z);
            this.field_4066 = false;
        }

        this.client.getProfiler().swap("rebuildNear");
        Set<ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer> set2 = this.chunkRenderers;
        this.chunkRenderers = Sets.newLinkedHashSet();

        for (WorldRenderer.ChunkInfo chunkInfo4 : this.chunkInfos) {
            ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer chunkRenderer5 = chunkInfo4.renderer;
            if (chunkRenderer5.shouldRebuild() || set2.contains(chunkRenderer5)) {
                this.terrainUpdateNecessary = true;
                BlockPos blockPos3 = chunkRenderer5.getOrigin().add(8, 8, 8);
                boolean bl5 = blockPos3.getSquaredDistance(blockPos) < 768.0;
                if (!chunkRenderer5.shouldRebuildOnClientThread() && !bl5) {
                    this.chunkRenderers.add(chunkRenderer5);
                } else {
                    this.client.getProfiler().push("build near");
                    this.chunkBatcher.rebuildSync(chunkRenderer5);
                    chunkRenderer5.unscheduleRebuild();
                    this.client.getProfiler().pop();
                }
            }
        }

        this.chunkRenderers.addAll(set2);
        this.client.getProfiler().pop();
    }

    private Set<Direction> getOpenChunkFaces(BlockPos blockPos) {
        ChunkOcclusionGraphBuilder chunkOcclusionGraphBuilder = new ChunkOcclusionGraphBuilder();
        BlockPos blockPos2 = new BlockPos(blockPos.getX() >> 4 << 4, blockPos.getY() >> 4 << 4, blockPos.getZ() >> 4 << 4);
        WorldChunk worldChunk = this.world.getWorldChunk(blockPos2);

        for (BlockPos blockPos3 : BlockPos.iterate(blockPos2, blockPos2.add(15, 15, 15))) {
            if (worldChunk.getBlockState(blockPos3).isFullOpaque(this.world, blockPos3)) {
                chunkOcclusionGraphBuilder.markClosed(blockPos3);
            }
        }

        return chunkOcclusionGraphBuilder.getOpenFaces(blockPos);
    }

    @Nullable
    private ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer getAdjacentChunkRenderer(
        BlockPos blockPos, ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer chunkRenderer, Direction direction
    ) {
        BlockPos blockPos2 = chunkRenderer.getNeighborPosition(direction);
        if (MathHelper.abs(blockPos.getX() - blockPos2.getX()) > this.renderDistance * 16) {
            return null;
        } else if (blockPos2.getY() < 0 || blockPos2.getY() >= 256) {
            return null;
        } else {
            return MathHelper.abs(blockPos.getZ() - blockPos2.getZ()) > this.renderDistance * 16
                ? null
                : this.chunkRenderDispatcher.getChunkRenderer(blockPos2);
        }
    }

    private void method_3275(double d, double e, double f) {
    }

    public void method_22710(float f, long l, boolean bl, Camera camera, GameRenderer gameRenderer, LightmapTextureManager lightmapTextureManager) {
        Frustum frustum = GlMatrixFrustum.get();
        BlockEntityRenderDispatcher.INSTANCE.configure(this.world, this.client.getTextureManager(), this.client.textRenderer, camera, this.client.hitResult);
        this.entityRenderDispatcher.configure(this.world, this.client.textRenderer, camera, this.client.targetedEntity, this.client.options);
        Profiler profiler = this.world.getProfiler();
        profiler.swap("light_updates");
        this.client.world.method_2935().getLightingProvider().doLightUpdates(Integer.MAX_VALUE, true, true);
        profiler.swap("clear");
        RenderSystem.viewport(0, 0, this.client.method_22683().getFramebufferWidth(), this.client.method_22683().getFramebufferHeight());
        this.chunkRendererList.renderBackground(camera, f, this.client.world, this.client.options.viewDistance, gameRenderer.getSkyDarkness(f));
        RenderSystem.clear(16640, MinecraftClient.IS_SYSTEM_MAC);
        profiler.swap("culling");
        VisibleRegion visibleRegion = new FrustumWithOrigin(frustum);
        double d = camera.getPos().x;
        double e = camera.getPos().y;
        double g = camera.getPos().z;
        visibleRegion.setOrigin(d, e, g);
        float h = gameRenderer.getViewDistance();
        boolean bl2 = this.client.world.dimension.shouldRenderFog(MathHelper.floor(d), MathHelper.floor(e))
            || this.client.inGameHud.getBossBarHud().shouldThickenFog();
        if (this.client.options.viewDistance >= 4) {
            BackgroundRenderer.applyFog(camera, -1, h, bl2);
            profiler.swap("sky");
            gameRenderer.method_22709(camera, f, true, false, 2.0F);
            this.renderSky(f);
            gameRenderer.method_22709(camera, f, true, false, MathHelper.SQUARE_ROOT_OF_TWO);
        }

        BackgroundRenderer.applyFog(camera, 0, h, bl2);
        profiler.swap("prepareterrain");
        BackgroundRenderer.applyFog(camera, 0, h, bl2);
        profiler.swap("terrain_setup");
        this.setUpTerrain(camera, visibleRegion, this.field_20792++, this.client.player.isSpectator());
        profiler.swap("updatechunks");
        this.updateChunks(l);
        profiler.swap("terrain");
        RenderSystem.pushMatrix();
        this.client.getTextureManager().method_22813(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        RenderSystem.enableCull();
        RenderSystem.shadeModel(7425);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        GuiLighting.disable();
        this.renderLayer(BlockRenderLayer.field_9178, camera, lightmapTextureManager);
        this.client.getTextureManager().method_22813(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        this.renderLayer(BlockRenderLayer.CUTOUT_MIPPED, camera, lightmapTextureManager);
        this.renderLayer(BlockRenderLayer.field_9174, camera, lightmapTextureManager);
        RenderSystem.popMatrix();
        profiler.swap("aboveClouds");
        if (this.client.options.getCloudRenderMode() != CloudRenderMode.OFF) {
            profiler.swap("clouds");
            gameRenderer.method_22709(camera, f, true, false, 4.0F);
            BackgroundRenderer.applyFog(camera, 0, gameRenderer.getViewDistance(), bl2);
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
            gameRenderer.method_22709(camera, f, true, false, MathHelper.SQUARE_ROOT_OF_TWO);
        }

        RenderSystem.pushMatrix();
        profiler.swap("entities");
        profiler.push("prepare");
        this.regularEntityCount = 0;
        this.blockEntityCount = 0;
        BlockEntityRenderDispatcher.renderOffsetX = d;
        BlockEntityRenderDispatcher.renderOffsetY = e;
        BlockEntityRenderDispatcher.renderOffsetZ = g;
        this.entityRenderDispatcher.setRenderPosition(d, e, g);
        RenderSystem.shadeModel(7424);
        RenderSystem.defaultAlphaFunc();
        GuiLighting.enable();
        lightmapTextureManager.enable();
        profiler.swap("entities");
        List<Entity> list = Lists.newArrayList();
        List<Entity> list2 = Lists.newArrayList();

        for (Entity entity : this.world.getEntities()) {
            if ((this.entityRenderDispatcher.shouldRender(entity, visibleRegion, d, e, g) || entity.hasPassengerDeep(this.client.player))
                && (
                    entity != camera.getFocusedEntity()
                        || camera.isThirdPerson()
                        || camera.getFocusedEntity() instanceof LivingEntity && ((LivingEntity)camera.getFocusedEntity()).isSleeping()
                )) {
                this.regularEntityCount++;
                this.entityRenderDispatcher.render(entity, f, false);
                if (entity.isGlowing()
                    || entity instanceof PlayerEntity && this.client.player.isSpectator() && this.client.options.keySpectatorOutlines.isPressed()) {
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

        if (this.canDrawEntityOutlines() && (!list.isEmpty() || this.entityOutlinesUpdateNecessary)) {
            profiler.swap("entityOutlines");
            this.entityOutlinesFramebuffer.clear(MinecraftClient.IS_SYSTEM_MAC);
            this.entityOutlinesUpdateNecessary = !list.isEmpty();
            if (!list.isEmpty()) {
                RenderSystem.depthFunc(519);
                RenderSystem.disableFog();
                GuiLighting.disable();
                this.entityOutlinesFramebuffer.beginWrite(false);
                this.entityRenderDispatcher.setRenderOutlines(true);

                for (int i = 0; i < list.size(); i++) {
                    this.entityRenderDispatcher.render(list.get(i), f, false);
                }

                this.entityRenderDispatcher.setRenderOutlines(false);
                GuiLighting.enable();
                RenderSystem.depthMask(false);
                this.entityOutlineShader.render(f);
                RenderSystem.enableLighting();
                RenderSystem.depthMask(true);
                RenderSystem.enableFog();
                RenderSystem.enableBlend();
                RenderSystem.enableColorMaterial();
                RenderSystem.depthFunc(515);
                RenderSystem.enableDepthTest();
                RenderSystem.enableAlphaTest();
            }

            this.client.getFramebuffer().beginWrite(false);
        }

        profiler.swap("blockentities");
        GuiLighting.enable();
        this.field_20796.begin(7, VertexFormats.POSITION_COLOR_UV_NORMAL);

        for (WorldRenderer.ChunkInfo chunkInfo : this.chunkInfos) {
            List<BlockEntity> list3 = chunkInfo.renderer.getData().getBlockEntities();
            if (!list3.isEmpty()) {
                for (BlockEntity blockEntity : list3) {
                    BlockEntityRenderDispatcher.INSTANCE.renderEntity(blockEntity, f, BlockRenderLayer.field_20799, this.field_20796);
                }
            }
        }

        synchronized (this.blockEntities) {
            for (BlockEntity blockEntity2 : this.blockEntities) {
                BlockEntityRenderDispatcher.INSTANCE.renderEntity(blockEntity2, f, BlockRenderLayer.field_20799, this.field_20796);
            }
        }

        BlockRenderLayer.field_20799.method_22723();
        GuiLighting.disable();
        this.field_20796.end();
        BufferRenderer.draw(this.field_20796);
        BlockRenderLayer.field_20799.method_22724();
        GuiLighting.disable();
        profiler.swap("destroyProgress");
        this.textureManager.method_22813(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        RenderSystem.pushMatrix();
        this.field_20796.begin(7, VertexFormats.POSITION_COLOR_UV_NORMAL);
        this.field_20796.disableColor();

        for (PartiallyBrokenBlockEntry partiallyBrokenBlockEntry : this.partiallyBrokenBlocks.values()) {
            BlockPos blockPos = partiallyBrokenBlockEntry.getPos();
            BlockState blockState = this.world.getBlockState(blockPos);
            if (blockState.getBlock().hasBlockEntity()) {
                BlockEntity blockEntity3 = this.world.getBlockEntity(blockPos);
                if (blockEntity3 instanceof ChestBlockEntity && blockState.get(ChestBlock.CHEST_TYPE) == ChestType.LEFT) {
                    blockPos = blockPos.offset(blockState.get(ChestBlock.FACING).rotateYClockwise());
                    blockEntity3 = this.world.getBlockEntity(blockPos);
                }

                if (blockEntity3 != null && blockState.hasBlockEntityBreakingRender()) {
                    BlockEntityRenderDispatcher.INSTANCE.method_22743(blockEntity3, f, partiallyBrokenBlockEntry.getStage(), this.field_20796);
                }
            }
        }

        BlockRenderLayer.field_20800.method_22723();
        lightmapTextureManager.disable();
        if (!this.partiallyBrokenBlocks.isEmpty()) {
            this.field_20796.setOffset(-d, -e, -g);
            Iterator<PartiallyBrokenBlockEntry> iterator = this.partiallyBrokenBlocks.values().iterator();

            while (iterator.hasNext()) {
                PartiallyBrokenBlockEntry partiallyBrokenBlockEntry2 = iterator.next();
                BlockPos blockPos2 = partiallyBrokenBlockEntry2.getPos();
                Block block = this.world.getBlockState(blockPos2).getBlock();
                if (!(block instanceof ChestBlock)
                    && !(block instanceof EnderChestBlock)
                    && !(block instanceof AbstractSignBlock)
                    && !(block instanceof AbstractSkullBlock)) {
                    double j = blockPos2.getX() - d;
                    double k = blockPos2.getY() - e;
                    double m = blockPos2.getZ() - g;
                    if (j * j + k * k + m * m > 1024.0) {
                        iterator.remove();
                    } else {
                        BlockState blockState2 = this.world.getBlockState(blockPos2);
                        if (!blockState2.isAir()) {
                            int n = partiallyBrokenBlockEntry2.getStage();
                            Sprite sprite = this.destroyStages.get(n);
                            BlockRenderManager blockRenderManager = this.client.getBlockRenderManager();
                            blockRenderManager.tesselateDamage(blockState2, blockPos2, sprite, this.world);
                        }
                    }
                }
            }

            this.field_20796.setOffset(0.0, 0.0, 0.0);
        }

        BlockRenderLayer.field_20800.method_22723();
        GuiLighting.disable();
        if (BlockRenderLayer.field_20800 == BlockRenderLayer.field_9179) {
            this.field_20796.sortQuads((float)d, (float)e, (float)g);
        }

        this.field_20796.end();
        BufferRenderer.draw(this.field_20796);
        BlockRenderLayer.field_20800.method_22724();
        RenderSystem.popMatrix();
        profiler.pop();
        GuiLighting.disable();
        lightmapTextureManager.disable();
        RenderSystem.popMatrix();
        if (bl && this.client.hitResult != null) {
            RenderSystem.disableAlphaTest();
            profiler.swap("outline");
            RenderSystem.lineWidth(Math.max(2.5F, this.client.method_22683().getFramebufferWidth() / 1920.0F * 2.5F));
            RenderSystem.disableTexture();
            RenderSystem.depthMask(false);
            RenderSystem.matrixMode(5889);
            RenderSystem.pushMatrix();
            RenderSystem.scalef(1.0F, 1.0F, 0.999F);
            this.method_22712(camera.getFocusedEntity(), this.client.hitResult, 0, d, e, g);
            RenderSystem.popMatrix();
            RenderSystem.matrixMode(5888);
            RenderSystem.depthMask(true);
            RenderSystem.enableTexture();
            RenderSystem.enableAlphaTest();
        }

        lightmapTextureManager.enable();
        BackgroundRenderer.applyFog(camera, 0, h, bl2);
        profiler.swap("particles");
        this.client.particleManager.renderParticles(camera, f);
        lightmapTextureManager.disable();
        RenderSystem.depthMask(false);
        profiler.swap("weather");
        this.method_22714(lightmapTextureManager, camera, f);
        RenderSystem.depthMask(true);
        this.renderWorldBorder(camera, f);
        this.client.getTextureManager().method_22813(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        BackgroundRenderer.applyFog(camera, 0, h, bl2);
        RenderSystem.shadeModel(7425);
        profiler.swap("translucent");
        this.renderLayer(BlockRenderLayer.field_9179, camera, lightmapTextureManager);
        RenderSystem.shadeModel(7424);
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.disableFog();
    }

    private void renderLayer(BlockRenderLayer blockRenderLayer, Camera camera, LightmapTextureManager lightmapTextureManager) {
        blockRenderLayer.method_22723();
        if (blockRenderLayer == BlockRenderLayer.field_9179) {
            this.client.getProfiler().push("translucent_sort");
            double d = camera.getPos().x - this.lastTranslucentSortX;
            double e = camera.getPos().y - this.lastTranslucentSortY;
            double f = camera.getPos().z - this.lastTranslucentSortZ;
            if (d * d + e * e + f * f > 1.0) {
                this.lastTranslucentSortX = camera.getPos().x;
                this.lastTranslucentSortY = camera.getPos().y;
                this.lastTranslucentSortZ = camera.getPos().z;
                int i = 0;

                for (WorldRenderer.ChunkInfo chunkInfo : this.chunkInfos) {
                    if (i < 15 && chunkInfo.renderer.method_22773(blockRenderLayer, this.chunkBatcher)) {
                        i++;
                    }
                }
            }

            this.client.getProfiler().pop();
        }

        this.client.getProfiler().push("filterempty");
        List<ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer> list = Lists.newArrayList();

        for (WorldRenderer.ChunkInfo chunkInfo2 : blockRenderLayer == BlockRenderLayer.field_9179 ? Lists.reverse(this.chunkInfos) : this.chunkInfos) {
            ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer chunkRenderer = chunkInfo2.renderer;
            if (!chunkRenderer.getData().isEmpty(blockRenderLayer)) {
                list.add(chunkRenderer);
            }
        }

        this.client.getProfiler().swap(() -> "render_" + blockRenderLayer);
        lightmapTextureManager.enable();
        GuiLighting.disable();
        double g = camera.getPos().getX();
        double h = camera.getPos().getY();
        double j = camera.getPos().getZ();

        for (ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer chunkRenderer2 : list) {
            GlBuffer glBuffer = chunkRenderer2.getGlBuffer(blockRenderLayer);
            RenderSystem.pushMatrix();
            BlockPos blockPos = chunkRenderer2.getOrigin();
            RenderSystem.translated(blockPos.getX() - g, blockPos.getY() - h, blockPos.getZ() - j);
            glBuffer.bind();
            this.field_20791.method_22649(0L);
            glBuffer.draw(7);
            RenderSystem.popMatrix();
        }

        GlBuffer.unbind();
        RenderSystem.clearCurrentColor();
        this.field_20791.method_22651();
        lightmapTextureManager.disable();
        this.client.getProfiler().pop();
        blockRenderLayer.method_22724();
    }

    private void removeOutdatedPartiallyBrokenBlocks(Iterator<PartiallyBrokenBlockEntry> iterator) {
        while (iterator.hasNext()) {
            PartiallyBrokenBlockEntry partiallyBrokenBlockEntry = iterator.next();
            int i = partiallyBrokenBlockEntry.getLastUpdateTicks();
            if (this.ticks - i > 400) {
                iterator.remove();
            }
        }
    }

    public void tick() {
        this.ticks++;
        if (this.ticks % 20 == 0) {
            this.removeOutdatedPartiallyBrokenBlocks(this.partiallyBrokenBlocks.values().iterator());
        }
    }

    private void renderEndSky() {
        RenderSystem.disableFog();
        RenderSystem.disableAlphaTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        GuiLighting.disable();
        RenderSystem.depthMask(false);
        this.textureManager.method_22813(END_SKY_TEX);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBufferBuilder();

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

            bufferBuilder.begin(7, VertexFormats.POSITION_UV_COLOR);
            bufferBuilder.vertex(-100.0, -100.0, -100.0).texture(0.0, 0.0).color(40, 40, 40, 255).next();
            bufferBuilder.vertex(-100.0, -100.0, 100.0).texture(0.0, 16.0).color(40, 40, 40, 255).next();
            bufferBuilder.vertex(100.0, -100.0, 100.0).texture(16.0, 16.0).color(40, 40, 40, 255).next();
            bufferBuilder.vertex(100.0, -100.0, -100.0).texture(16.0, 0.0).color(40, 40, 40, 255).next();
            tessellator.draw();
            RenderSystem.popMatrix();
        }

        RenderSystem.depthMask(true);
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
        RenderSystem.enableAlphaTest();
    }

    public void renderSky(float f) {
        if (this.client.world.dimension.getType() == DimensionType.THE_END) {
            this.renderEndSky();
        } else if (this.client.world.dimension.hasVisibleSky()) {
            RenderSystem.disableTexture();
            net.minecraft.util.math.Vec3d vec3d = this.world.getSkyColor(this.client.gameRenderer.getCamera().getBlockPos(), f);
            float g = (float)vec3d.x;
            float h = (float)vec3d.y;
            float i = (float)vec3d.z;
            RenderSystem.color3f(g, h, i);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
            RenderSystem.depthMask(false);
            RenderSystem.enableFog();
            RenderSystem.color3f(g, h, i);
            this.field_4087.bind();
            this.field_4100.method_22649(0L);
            this.field_4087.draw(7);
            GlBuffer.unbind();
            this.field_4100.method_22651();
            RenderSystem.disableFog();
            RenderSystem.disableAlphaTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            GuiLighting.disable();
            float[] fs = this.world.dimension.getBackgroundColor(this.world.getSkyAngle(f), f);
            if (fs != null) {
                RenderSystem.disableTexture();
                RenderSystem.shadeModel(7425);
                RenderSystem.pushMatrix();
                RenderSystem.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                RenderSystem.rotatef(MathHelper.sin(this.world.getSkyAngleRadians(f)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
                RenderSystem.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
                float j = fs[0];
                float k = fs[1];
                float l = fs[2];
                bufferBuilder.begin(6, VertexFormats.POSITION_COLOR);
                bufferBuilder.vertex(0.0, 100.0, 0.0).color(j, k, l, fs[3]).next();
                int m = 16;

                for (int n = 0; n <= 16; n++) {
                    float o = n * (float) (Math.PI * 2) / 16.0F;
                    float p = MathHelper.sin(o);
                    float q = MathHelper.cos(o);
                    bufferBuilder.vertex(p * 120.0F, q * 120.0F, -q * 40.0F * fs[3]).color(fs[0], fs[1], fs[2], 0.0F).next();
                }

                tessellator.draw();
                RenderSystem.popMatrix();
                RenderSystem.shadeModel(7424);
            }

            RenderSystem.enableTexture();
            RenderSystem.blendFuncSeparate(
                GlStateManager.class_4535.SRC_ALPHA, GlStateManager.class_4534.ONE, GlStateManager.class_4535.ONE, GlStateManager.class_4534.ZERO
            );
            RenderSystem.pushMatrix();
            float r = 1.0F - this.world.getRainGradient(f);
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, r);
            RenderSystem.rotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            RenderSystem.rotatef(this.world.getSkyAngle(f) * 360.0F, 1.0F, 0.0F, 0.0F);
            float s = 30.0F;
            this.textureManager.method_22813(SUN_TEX);
            bufferBuilder.begin(7, VertexFormats.POSITION_UV);
            bufferBuilder.vertex(-s, 100.0, -s).texture(0.0, 0.0).next();
            bufferBuilder.vertex(s, 100.0, -s).texture(1.0, 0.0).next();
            bufferBuilder.vertex(s, 100.0, s).texture(1.0, 1.0).next();
            bufferBuilder.vertex(-s, 100.0, s).texture(0.0, 1.0).next();
            tessellator.draw();
            s = 20.0F;
            this.textureManager.method_22813(MOON_PHASES_TEX);
            int t = this.world.getMoonPhase();
            int u = t % 4;
            int v = t / 4 % 2;
            float w = (u + 0) / 4.0F;
            float x = (v + 0) / 2.0F;
            float y = (u + 1) / 4.0F;
            float z = (v + 1) / 2.0F;
            bufferBuilder.begin(7, VertexFormats.POSITION_UV);
            bufferBuilder.vertex(-s, -100.0, s).texture(y, z).next();
            bufferBuilder.vertex(s, -100.0, s).texture(w, z).next();
            bufferBuilder.vertex(s, -100.0, -s).texture(w, x).next();
            bufferBuilder.vertex(-s, -100.0, -s).texture(y, x).next();
            tessellator.draw();
            RenderSystem.disableTexture();
            float ab = this.world.getStarsBrightness(f) * r;
            if (ab > 0.0F) {
                RenderSystem.color4f(ab, ab, ab, ab);
                this.starsBuffer.bind();
                this.field_4100.method_22649(0L);
                this.starsBuffer.draw(7);
                GlBuffer.unbind();
                this.field_4100.method_22651();
            }

            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.enableAlphaTest();
            RenderSystem.enableFog();
            RenderSystem.popMatrix();
            RenderSystem.disableTexture();
            RenderSystem.color3f(0.0F, 0.0F, 0.0F);
            double d = this.client.player.getCameraPosVec(f).y - this.world.getHorizonHeight();
            if (d < 0.0) {
                RenderSystem.pushMatrix();
                RenderSystem.translatef(0.0F, 12.0F, 0.0F);
                this.field_4102.bind();
                this.field_4100.method_22649(0L);
                this.field_4102.draw(7);
                GlBuffer.unbind();
                this.field_4100.method_22651();
                RenderSystem.popMatrix();
            }

            if (this.world.dimension.method_12449()) {
                RenderSystem.color3f(g * 0.2F + 0.04F, h * 0.2F + 0.04F, i * 0.6F + 0.1F);
            } else {
                RenderSystem.color3f(g, h, i);
            }

            RenderSystem.enableTexture();
            RenderSystem.depthMask(true);
        }
    }

    public void renderClouds(float f, double d, double e, double g) {
        if (this.client.world.dimension.hasVisibleSky()) {
            float h = 12.0F;
            float i = 4.0F;
            double j = 2.0E-4;
            double k = (this.ticks + f) * 0.03F;
            double l = (d + k) / 12.0;
            double m = this.world.dimension.getCloudHeight() - (float)e + 0.33F;
            double n = g / 12.0 + 0.33F;
            l -= MathHelper.floor(l / 2048.0) * 2048;
            n -= MathHelper.floor(n / 2048.0) * 2048;
            float o = (float)(l - MathHelper.floor(l));
            float p = (float)(m / 4.0 - MathHelper.floor(m / 4.0)) * 4.0F;
            float q = (float)(n - MathHelper.floor(n));
            net.minecraft.util.math.Vec3d vec3d = this.world.getCloudColor(f);
            int r = (int)Math.floor(l);
            int s = (int)Math.floor(m / 4.0);
            int t = (int)Math.floor(n);
            if (r != this.field_4082
                || s != this.field_4097
                || t != this.field_4116
                || this.client.options.getCloudRenderMode() != this.field_4080
                || this.field_4072.squaredDistanceTo(vec3d) > 2.0E-4) {
                this.field_4082 = r;
                this.field_4097 = s;
                this.field_4116 = t;
                this.field_4072 = vec3d;
                this.field_4080 = this.client.options.getCloudRenderMode();
                this.cloudsDirty = true;
            }

            if (this.cloudsDirty) {
                this.cloudsDirty = false;
                Tessellator tessellator = Tessellator.getInstance();
                BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
                if (this.cloudsBuffer != null) {
                    this.cloudsBuffer.delete();
                }

                this.cloudsBuffer = new GlBuffer(VertexFormats.POSITION_UV_COLOR_NORMAL);
                this.renderClouds(bufferBuilder, l, m, n, vec3d);
                bufferBuilder.end();
                this.cloudsBuffer.set(bufferBuilder);
            }

            this.textureManager.method_22813(CLOUDS_TEX);
            RenderSystem.pushMatrix();
            RenderSystem.scalef(12.0F, 1.0F, 12.0F);
            RenderSystem.translatef(-o, p, -q);
            if (this.cloudsBuffer != null) {
                this.cloudsBuffer.bind();
                VertexFormats.POSITION_UV_COLOR_NORMAL.method_22649(0L);
                int u = this.field_4080 == CloudRenderMode.FANCY ? 0 : 1;

                for (int v = u; v < 2; v++) {
                    if (v == 0) {
                        RenderSystem.colorMask(false, false, false, false);
                    } else {
                        RenderSystem.colorMask(true, true, true, true);
                    }

                    this.cloudsBuffer.draw(7);
                }

                GlBuffer.unbind();
                VertexFormats.POSITION_UV_COLOR_NORMAL.method_22651();
            }

            RenderSystem.popMatrix();
        }
    }

    private void renderClouds(BufferBuilder bufferBuilder, double d, double e, double f, net.minecraft.util.math.Vec3d vec3d) {
        float g = 4.0F;
        float h = 0.00390625F;
        int i = 8;
        int j = 4;
        float k = 9.765625E-4F;
        float l = MathHelper.floor(d) * 0.00390625F;
        float m = MathHelper.floor(f) * 0.00390625F;
        float n = (float)vec3d.x;
        float o = (float)vec3d.y;
        float p = (float)vec3d.z;
        float q = n * 0.9F;
        float r = o * 0.9F;
        float s = p * 0.9F;
        float t = n * 0.7F;
        float u = o * 0.7F;
        float v = p * 0.7F;
        float w = n * 0.8F;
        float x = o * 0.8F;
        float y = p * 0.8F;
        bufferBuilder.begin(7, VertexFormats.POSITION_UV_COLOR_NORMAL);
        float z = (float)Math.floor(e / 4.0) * 4.0F;
        if (this.field_4080 == CloudRenderMode.FANCY) {
            for (int ab = -3; ab <= 4; ab++) {
                for (int bb = -3; bb <= 4; bb++) {
                    float cb = ab * 8;
                    float db = bb * 8;
                    if (z > -5.0F) {
                        bufferBuilder.vertex(cb + 0.0F, z + 0.0F, db + 8.0F)
                            .texture((cb + 0.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                            .color(t, u, v, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .next();
                        bufferBuilder.vertex(cb + 8.0F, z + 0.0F, db + 8.0F)
                            .texture((cb + 8.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                            .color(t, u, v, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .next();
                        bufferBuilder.vertex(cb + 8.0F, z + 0.0F, db + 0.0F)
                            .texture((cb + 8.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                            .color(t, u, v, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .next();
                        bufferBuilder.vertex(cb + 0.0F, z + 0.0F, db + 0.0F)
                            .texture((cb + 0.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                            .color(t, u, v, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .next();
                    }

                    if (z <= 5.0F) {
                        bufferBuilder.vertex(cb + 0.0F, z + 4.0F - 9.765625E-4F, db + 8.0F)
                            .texture((cb + 0.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                            .color(n, o, p, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .next();
                        bufferBuilder.vertex(cb + 8.0F, z + 4.0F - 9.765625E-4F, db + 8.0F)
                            .texture((cb + 8.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                            .color(n, o, p, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .next();
                        bufferBuilder.vertex(cb + 8.0F, z + 4.0F - 9.765625E-4F, db + 0.0F)
                            .texture((cb + 8.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                            .color(n, o, p, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .next();
                        bufferBuilder.vertex(cb + 0.0F, z + 4.0F - 9.765625E-4F, db + 0.0F)
                            .texture((cb + 0.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                            .color(n, o, p, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .next();
                    }

                    if (ab > -1) {
                        for (int eb = 0; eb < 8; eb++) {
                            bufferBuilder.vertex(cb + eb + 0.0F, z + 0.0F, db + 8.0F)
                                .texture((cb + eb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .next();
                            bufferBuilder.vertex(cb + eb + 0.0F, z + 4.0F, db + 8.0F)
                                .texture((cb + eb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .next();
                            bufferBuilder.vertex(cb + eb + 0.0F, z + 4.0F, db + 0.0F)
                                .texture((cb + eb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .next();
                            bufferBuilder.vertex(cb + eb + 0.0F, z + 0.0F, db + 0.0F)
                                .texture((cb + eb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .next();
                        }
                    }

                    if (ab <= 1) {
                        for (int fb = 0; fb < 8; fb++) {
                            bufferBuilder.vertex(cb + fb + 1.0F - 9.765625E-4F, z + 0.0F, db + 8.0F)
                                .texture((cb + fb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .next();
                            bufferBuilder.vertex(cb + fb + 1.0F - 9.765625E-4F, z + 4.0F, db + 8.0F)
                                .texture((cb + fb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .next();
                            bufferBuilder.vertex(cb + fb + 1.0F - 9.765625E-4F, z + 4.0F, db + 0.0F)
                                .texture((cb + fb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .next();
                            bufferBuilder.vertex(cb + fb + 1.0F - 9.765625E-4F, z + 0.0F, db + 0.0F)
                                .texture((cb + fb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .next();
                        }
                    }

                    if (bb > -1) {
                        for (int gb = 0; gb < 8; gb++) {
                            bufferBuilder.vertex(cb + 0.0F, z + 4.0F, db + gb + 0.0F)
                                .texture((cb + 0.0F) * 0.00390625F + l, (db + gb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .next();
                            bufferBuilder.vertex(cb + 8.0F, z + 4.0F, db + gb + 0.0F)
                                .texture((cb + 8.0F) * 0.00390625F + l, (db + gb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .next();
                            bufferBuilder.vertex(cb + 8.0F, z + 0.0F, db + gb + 0.0F)
                                .texture((cb + 8.0F) * 0.00390625F + l, (db + gb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .next();
                            bufferBuilder.vertex(cb + 0.0F, z + 0.0F, db + gb + 0.0F)
                                .texture((cb + 0.0F) * 0.00390625F + l, (db + gb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .next();
                        }
                    }

                    if (bb <= 1) {
                        for (int hb = 0; hb < 8; hb++) {
                            bufferBuilder.vertex(cb + 0.0F, z + 4.0F, db + hb + 1.0F - 9.765625E-4F)
                                .texture((cb + 0.0F) * 0.00390625F + l, (db + hb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .next();
                            bufferBuilder.vertex(cb + 8.0F, z + 4.0F, db + hb + 1.0F - 9.765625E-4F)
                                .texture((cb + 8.0F) * 0.00390625F + l, (db + hb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .next();
                            bufferBuilder.vertex(cb + 8.0F, z + 0.0F, db + hb + 1.0F - 9.765625E-4F)
                                .texture((cb + 8.0F) * 0.00390625F + l, (db + hb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .next();
                            bufferBuilder.vertex(cb + 0.0F, z + 0.0F, db + hb + 1.0F - 9.765625E-4F)
                                .texture((cb + 0.0F) * 0.00390625F + l, (db + hb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .next();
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
                        .texture((kb + 0) * 0.00390625F + l, (lb + 32) * 0.00390625F + m)
                        .color(n, o, p, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .next();
                    bufferBuilder.vertex(kb + 32, z, lb + 32)
                        .texture((kb + 32) * 0.00390625F + l, (lb + 32) * 0.00390625F + m)
                        .color(n, o, p, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .next();
                    bufferBuilder.vertex(kb + 32, z, lb + 0)
                        .texture((kb + 32) * 0.00390625F + l, (lb + 0) * 0.00390625F + m)
                        .color(n, o, p, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .next();
                    bufferBuilder.vertex(kb + 0, z, lb + 0)
                        .texture((kb + 0) * 0.00390625F + l, (lb + 0) * 0.00390625F + m)
                        .color(n, o, p, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .next();
                }
            }
        }
    }

    private void updateChunks(long l) {
        this.terrainUpdateNecessary = this.terrainUpdateNecessary | this.chunkBatcher.method_22761();
        if (!this.chunkRenderers.isEmpty()) {
            Iterator<ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer> iterator = this.chunkRenderers.iterator();

            while (iterator.hasNext()) {
                ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer chunkRenderer = iterator.next();
                if (chunkRenderer.shouldRebuildOnClientThread()) {
                    this.chunkBatcher.rebuildSync(chunkRenderer);
                } else {
                    chunkRenderer.method_22777(this.chunkBatcher);
                }

                chunkRenderer.unscheduleRebuild();
                iterator.remove();
                long m = l - SystemUtil.getMeasuringTimeNano();
                if (m < 0L) {
                    break;
                }
            }
        }
    }

    private void renderWorldBorder(Camera camera, float f) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
        WorldBorder worldBorder = this.world.getWorldBorder();
        double d = this.client.options.viewDistance * 16;
        if (!(camera.getPos().x < worldBorder.getBoundEast() - d)
            || !(camera.getPos().x > worldBorder.getBoundWest() + d)
            || !(camera.getPos().z < worldBorder.getBoundSouth() - d)
            || !(camera.getPos().z > worldBorder.getBoundNorth() + d)) {
            double e = 1.0 - worldBorder.contains(camera.getPos().x, camera.getPos().z) / d;
            e = Math.pow(e, 4.0);
            double g = camera.getPos().x;
            double h = camera.getPos().y;
            double i = camera.getPos().z;
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(
                GlStateManager.class_4535.SRC_ALPHA, GlStateManager.class_4534.ONE, GlStateManager.class_4535.ONE, GlStateManager.class_4534.ZERO
            );
            this.textureManager.method_22813(FORCEFIELD_TEX);
            RenderSystem.depthMask(false);
            RenderSystem.pushMatrix();
            int j = worldBorder.getStage().getColor();
            float k = (j >> 16 & 0xFF) / 255.0F;
            float l = (j >> 8 & 0xFF) / 255.0F;
            float m = (j & 0xFF) / 255.0F;
            RenderSystem.color4f(k, l, m, (float)e);
            RenderSystem.polygonOffset(-3.0F, -3.0F);
            RenderSystem.enablePolygonOffset();
            RenderSystem.defaultAlphaFunc();
            RenderSystem.enableAlphaTest();
            RenderSystem.disableCull();
            float n = (float)(SystemUtil.getMeasuringTimeMs() % 3000L) / 3000.0F;
            float o = 0.0F;
            float p = 0.0F;
            float q = 128.0F;
            bufferBuilder.begin(7, VertexFormats.POSITION_UV);
            bufferBuilder.setOffset(-g, -h, -i);
            double r = Math.max(MathHelper.floor(i - d), worldBorder.getBoundNorth());
            double s = Math.min(MathHelper.ceil(i + d), worldBorder.getBoundSouth());
            if (g > worldBorder.getBoundEast() - d) {
                float t = 0.0F;

                for (double u = r; u < s; t += 0.5F) {
                    double v = Math.min(1.0, s - u);
                    float w = (float)v * 0.5F;
                    bufferBuilder.vertex(worldBorder.getBoundEast(), 256.0, u).texture(n + t, n + 0.0F).next();
                    bufferBuilder.vertex(worldBorder.getBoundEast(), 256.0, u + v).texture(n + w + t, n + 0.0F).next();
                    bufferBuilder.vertex(worldBorder.getBoundEast(), 0.0, u + v).texture(n + w + t, n + 128.0F).next();
                    bufferBuilder.vertex(worldBorder.getBoundEast(), 0.0, u).texture(n + t, n + 128.0F).next();
                    u++;
                }
            }

            if (g < worldBorder.getBoundWest() + d) {
                float x = 0.0F;

                for (double y = r; y < s; x += 0.5F) {
                    double z = Math.min(1.0, s - y);
                    float ab = (float)z * 0.5F;
                    bufferBuilder.vertex(worldBorder.getBoundWest(), 256.0, y).texture(n + x, n + 0.0F).next();
                    bufferBuilder.vertex(worldBorder.getBoundWest(), 256.0, y + z).texture(n + ab + x, n + 0.0F).next();
                    bufferBuilder.vertex(worldBorder.getBoundWest(), 0.0, y + z).texture(n + ab + x, n + 128.0F).next();
                    bufferBuilder.vertex(worldBorder.getBoundWest(), 0.0, y).texture(n + x, n + 128.0F).next();
                    y++;
                }
            }

            r = Math.max(MathHelper.floor(g - d), worldBorder.getBoundWest());
            s = Math.min(MathHelper.ceil(g + d), worldBorder.getBoundEast());
            if (i > worldBorder.getBoundSouth() - d) {
                float bb = 0.0F;

                for (double cb = r; cb < s; bb += 0.5F) {
                    double db = Math.min(1.0, s - cb);
                    float eb = (float)db * 0.5F;
                    bufferBuilder.vertex(cb, 256.0, worldBorder.getBoundSouth()).texture(n + bb, n + 0.0F).next();
                    bufferBuilder.vertex(cb + db, 256.0, worldBorder.getBoundSouth()).texture(n + eb + bb, n + 0.0F).next();
                    bufferBuilder.vertex(cb + db, 0.0, worldBorder.getBoundSouth()).texture(n + eb + bb, n + 128.0F).next();
                    bufferBuilder.vertex(cb, 0.0, worldBorder.getBoundSouth()).texture(n + bb, n + 128.0F).next();
                    cb++;
                }
            }

            if (i < worldBorder.getBoundNorth() + d) {
                float fb = 0.0F;

                for (double gb = r; gb < s; fb += 0.5F) {
                    double hb = Math.min(1.0, s - gb);
                    float ib = (float)hb * 0.5F;
                    bufferBuilder.vertex(gb, 256.0, worldBorder.getBoundNorth()).texture(n + fb, n + 0.0F).next();
                    bufferBuilder.vertex(gb + hb, 256.0, worldBorder.getBoundNorth()).texture(n + ib + fb, n + 0.0F).next();
                    bufferBuilder.vertex(gb + hb, 0.0, worldBorder.getBoundNorth()).texture(n + ib + fb, n + 128.0F).next();
                    bufferBuilder.vertex(gb, 0.0, worldBorder.getBoundNorth()).texture(n + fb, n + 128.0F).next();
                    gb++;
                }
            }

            tessellator.draw();
            bufferBuilder.setOffset(0.0, 0.0, 0.0);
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

    private void method_22712(Entity entity, HitResult hitResult, int i, double d, double e, double f) {
        if (i == 0 && hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)hitResult).getBlockPos();
            BlockState blockState = this.world.getBlockState(blockPos);
            if (!blockState.isAir() && this.world.getWorldBorder().contains(blockPos)) {
                drawShapeOutline(
                    blockState.getOutlineShape(this.world, blockPos, EntityContext.of(entity)),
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

    public static void drawShapeOutline(VoxelShape voxelShape, double d, double e, double f, float g, float h, float i, float j) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
        bufferBuilder.begin(1, VertexFormats.POSITION_COLOR);
        voxelShape.forEachEdge((k, l, m, n, o, p) -> {
            bufferBuilder.vertex(k + d, l + e, m + f).color(g, h, i, j).next();
            bufferBuilder.vertex(n + d, o + e, p + f).color(g, h, i, j).next();
        });
        tessellator.draw();
    }

    public static void drawBoxOutline(double d, double e, double f, double g, double h, double i, float j, float k, float l, float m) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
        bufferBuilder.begin(3, VertexFormats.POSITION_COLOR);
        buildBoxOutline(bufferBuilder, d, e, f, g, h, i, j, k, l, m);
        tessellator.draw();
    }

    public static void buildBoxOutline(
        BufferBuilder bufferBuilder, double d, double e, double f, double g, double h, double i, float j, float k, float l, float m
    ) {
        bufferBuilder.vertex(d, e, f).color(j, k, l, 0.0F).next();
        bufferBuilder.vertex(d, e, f).color(j, k, l, m).next();
        bufferBuilder.vertex(g, e, f).color(j, k, l, m).next();
        bufferBuilder.vertex(g, e, i).color(j, k, l, m).next();
        bufferBuilder.vertex(d, e, i).color(j, k, l, m).next();
        bufferBuilder.vertex(d, e, f).color(j, k, l, m).next();
        bufferBuilder.vertex(d, h, f).color(j, k, l, m).next();
        bufferBuilder.vertex(g, h, f).color(j, k, l, m).next();
        bufferBuilder.vertex(g, h, i).color(j, k, l, m).next();
        bufferBuilder.vertex(d, h, i).color(j, k, l, m).next();
        bufferBuilder.vertex(d, h, f).color(j, k, l, m).next();
        bufferBuilder.vertex(d, h, i).color(j, k, l, 0.0F).next();
        bufferBuilder.vertex(d, e, i).color(j, k, l, m).next();
        bufferBuilder.vertex(g, h, i).color(j, k, l, 0.0F).next();
        bufferBuilder.vertex(g, e, i).color(j, k, l, m).next();
        bufferBuilder.vertex(g, h, f).color(j, k, l, 0.0F).next();
        bufferBuilder.vertex(g, e, f).color(j, k, l, m).next();
        bufferBuilder.vertex(g, e, f).color(j, k, l, 0.0F).next();
    }

    public void updateBlock(BlockView blockView, BlockPos blockPos, BlockState blockState, BlockState blockState2, int i) {
        this.scheduleSectionRender(blockPos, (i & 8) != 0);
    }

    private void scheduleSectionRender(BlockPos blockPos, boolean bl) {
        for (int i = blockPos.getZ() - 1; i <= blockPos.getZ() + 1; i++) {
            for (int j = blockPos.getX() - 1; j <= blockPos.getX() + 1; j++) {
                for (int k = blockPos.getY() - 1; k <= blockPos.getY() + 1; k++) {
                    this.scheduleChunkRender(j >> 4, k >> 4, i >> 4, bl);
                }
            }
        }
    }

    public void scheduleBlockRenders(int i, int j, int k, int l, int m, int n) {
        for (int o = k - 1; o <= n + 1; o++) {
            for (int p = i - 1; p <= l + 1; p++) {
                for (int q = j - 1; q <= m + 1; q++) {
                    this.scheduleBlockRender(p >> 4, q >> 4, o >> 4);
                }
            }
        }
    }

    public void method_21596(BlockPos blockPos, BlockState blockState, BlockState blockState2) {
        if (this.client.getBakedModelManager().method_21611(blockState, blockState2)) {
            this.scheduleBlockRenders(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX(), blockPos.getY(), blockPos.getZ());
        }
    }

    public void scheduleBlockRenders(int i, int j, int k) {
        for (int l = k - 1; l <= k + 1; l++) {
            for (int m = i - 1; m <= i + 1; m++) {
                for (int n = j - 1; n <= j + 1; n++) {
                    this.scheduleBlockRender(m, n, l);
                }
            }
        }
    }

    public void scheduleBlockRender(int i, int j, int k) {
        this.scheduleChunkRender(i, j, k, false);
    }

    private void scheduleChunkRender(int i, int j, int k, boolean bl) {
        this.chunkRenderDispatcher.scheduleChunkRender(i, j, k, bl);
    }

    public void playSong(@Nullable SoundEvent soundEvent, BlockPos blockPos) {
        SoundInstance soundInstance = this.playingSongs.get(blockPos);
        if (soundInstance != null) {
            this.client.getSoundManager().stop(soundInstance);
            this.playingSongs.remove(blockPos);
        }

        if (soundEvent != null) {
            MusicDiscItem musicDiscItem = MusicDiscItem.bySound(soundEvent);
            if (musicDiscItem != null) {
                this.client.inGameHud.setRecordPlayingOverlay(musicDiscItem.getDescription().asFormattedString());
            }

            soundInstance = PositionedSoundInstance.record(soundEvent, blockPos.getX(), blockPos.getY(), blockPos.getZ());
            this.playingSongs.put(blockPos, soundInstance);
            this.client.getSoundManager().play(soundInstance);
        }

        this.updateEntitiesForSong(this.world, blockPos, soundEvent != null);
    }

    private void updateEntitiesForSong(World world, BlockPos blockPos, boolean bl) {
        for (LivingEntity livingEntity : world.getNonSpectatingEntities(LivingEntity.class, new Box(blockPos).expand(3.0))) {
            livingEntity.setNearbySongPlaying(blockPos, bl);
        }
    }

    public void addParticle(ParticleEffect particleEffect, boolean bl, double d, double e, double f, double g, double h, double i) {
        this.addParticle(particleEffect, bl, false, d, e, f, g, h, i);
    }

    public void addParticle(ParticleEffect particleEffect, boolean bl, boolean bl2, double d, double e, double f, double g, double h, double i) {
        try {
            this.spawnParticle(particleEffect, bl, bl2, d, e, f, g, h, i);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.create(throwable, "Exception while adding particle");
            CrashReportSection crashReportSection = crashReport.addElement("Particle being added");
            crashReportSection.add("ID", Registry.PARTICLE_TYPE.getId((ParticleType<? extends ParticleEffect>)particleEffect.getType()));
            crashReportSection.add("Parameters", particleEffect.asString());
            crashReportSection.add("Position", () -> CrashReportSection.createPositionString(d, e, f));
            throw new CrashException(crashReport);
        }
    }

    private <T extends ParticleEffect> void addParticle(T particleEffect, double d, double e, double f, double g, double h, double i) {
        this.addParticle(particleEffect, particleEffect.getType().shouldAlwaysSpawn(), d, e, f, g, h, i);
    }

    @Nullable
    private Particle spawnParticle(ParticleEffect particleEffect, boolean bl, double d, double e, double f, double g, double h, double i) {
        return this.spawnParticle(particleEffect, bl, false, d, e, f, g, h, i);
    }

    @Nullable
    private Particle spawnParticle(ParticleEffect particleEffect, boolean bl, boolean bl2, double d, double e, double f, double g, double h, double i) {
        Camera camera = this.client.gameRenderer.getCamera();
        if (this.client != null && camera.isReady() && this.client.particleManager != null) {
            ParticlesOption particlesOption = this.getRandomParticleSpawnChance(bl2);
            if (bl) {
                return this.client.particleManager.addParticle(particleEffect, d, e, f, g, h, i);
            } else if (camera.getPos().squaredDistanceTo(d, e, f) > 1024.0) {
                return null;
            } else {
                return particlesOption == ParticlesOption.MINIMAL ? null : this.client.particleManager.addParticle(particleEffect, d, e, f, g, h, i);
            }
        } else {
            return null;
        }
    }

    private ParticlesOption getRandomParticleSpawnChance(boolean bl) {
        ParticlesOption particlesOption = this.client.options.particles;
        if (bl && particlesOption == ParticlesOption.MINIMAL && this.world.random.nextInt(10) == 0) {
            particlesOption = ParticlesOption.DECREASED;
        }

        if (particlesOption == ParticlesOption.DECREASED && this.world.random.nextInt(3) == 0) {
            particlesOption = ParticlesOption.MINIMAL;
        }

        return particlesOption;
    }

    public void method_3267() {
    }

    public void playGlobalEvent(int i, BlockPos blockPos, int j) {
        switch (i) {
            case 1023:
            case 1028:
            case 1038:
                Camera camera = this.client.gameRenderer.getCamera();
                if (camera.isReady()) {
                    double d = blockPos.getX() - camera.getPos().x;
                    double e = blockPos.getY() - camera.getPos().y;
                    double f = blockPos.getZ() - camera.getPos().z;
                    double g = Math.sqrt(d * d + e * e + f * f);
                    double h = camera.getPos().x;
                    double k = camera.getPos().y;
                    double l = camera.getPos().z;
                    if (g > 0.0) {
                        h += d / g * 2.0;
                        k += e / g * 2.0;
                        l += f / g * 2.0;
                    }

                    if (i == 1023) {
                        this.world.playSound(h, k, l, SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.HOSTILE, 1.0F, 1.0F, false);
                    } else if (i == 1038) {
                        this.world.playSound(h, k, l, SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.HOSTILE, 1.0F, 1.0F, false);
                    } else {
                        this.world.playSound(h, k, l, SoundEvents.ENTITY_ENDER_DRAGON_DEATH, SoundCategory.HOSTILE, 5.0F, 1.0F, false);
                    }
                }
        }
    }

    public void playLevelEvent(PlayerEntity playerEntity, int i, BlockPos blockPos, int j) {
        Random random = this.world.random;
        switch (i) {
            case 1000:
                this.world.playSound(blockPos, SoundEvents.BLOCK_DISPENSER_DISPENSE, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 1001:
                this.world.playSound(blockPos, SoundEvents.BLOCK_DISPENSER_FAIL, SoundCategory.BLOCKS, 1.0F, 1.2F, false);
                break;
            case 1002:
                this.world.playSound(blockPos, SoundEvents.BLOCK_DISPENSER_LAUNCH, SoundCategory.BLOCKS, 1.0F, 1.2F, false);
                break;
            case 1003:
                this.world.playSound(blockPos, SoundEvents.ENTITY_ENDER_EYE_LAUNCH, SoundCategory.NEUTRAL, 1.0F, 1.2F, false);
                break;
            case 1004:
                this.world.playSound(blockPos, SoundEvents.ENTITY_FIREWORK_ROCKET_SHOOT, SoundCategory.NEUTRAL, 1.0F, 1.2F, false);
                break;
            case 1005:
                this.world
                    .playSound(blockPos, SoundEvents.BLOCK_IRON_DOOR_OPEN, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1006:
                this.world
                    .playSound(blockPos, SoundEvents.BLOCK_WOODEN_DOOR_OPEN, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1007:
                this.world
                    .playSound(blockPos, SoundEvents.BLOCK_WOODEN_TRAPDOOR_OPEN, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1008:
                this.world
                    .playSound(blockPos, SoundEvents.BLOCK_FENCE_GATE_OPEN, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1009:
                this.world
                    .playSound(
                        blockPos, SoundEvents.BLOCK_FIRE_EXTINGUISH, SoundCategory.BLOCKS, 0.5F, 2.6F + (random.nextFloat() - random.nextFloat()) * 0.8F, false
                    );
                break;
            case 1010:
                if (Item.byRawId(j) instanceof MusicDiscItem) {
                    this.playSong(((MusicDiscItem)Item.byRawId(j)).getSound(), blockPos);
                } else {
                    this.playSong(null, blockPos);
                }
                break;
            case 1011:
                this.world
                    .playSound(blockPos, SoundEvents.BLOCK_IRON_DOOR_CLOSE, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1012:
                this.world
                    .playSound(blockPos, SoundEvents.BLOCK_WOODEN_DOOR_CLOSE, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1013:
                this.world
                    .playSound(
                        blockPos, SoundEvents.BLOCK_WOODEN_TRAPDOOR_CLOSE, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false
                    );
                break;
            case 1014:
                this.world
                    .playSound(blockPos, SoundEvents.BLOCK_FENCE_GATE_CLOSE, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1015:
                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_GHAST_WARN, SoundCategory.HOSTILE, 10.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1016:
                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_GHAST_SHOOT, SoundCategory.HOSTILE, 10.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1017:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.ENTITY_ENDER_DRAGON_SHOOT,
                        SoundCategory.HOSTILE,
                        10.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1018:
                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.HOSTILE, 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1019:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR,
                        SoundCategory.HOSTILE,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1020:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.ENTITY_ZOMBIE_ATTACK_IRON_DOOR,
                        SoundCategory.HOSTILE,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1021:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.ENTITY_ZOMBIE_BREAK_WOODEN_DOOR,
                        SoundCategory.HOSTILE,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1022:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.ENTITY_WITHER_BREAK_BLOCK,
                        SoundCategory.HOSTILE,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1024:
                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_WITHER_SHOOT, SoundCategory.HOSTILE, 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1025:
                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_BAT_TAKEOFF, SoundCategory.NEUTRAL, 0.05F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1026:
                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_ZOMBIE_INFECT, SoundCategory.HOSTILE, 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1027:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.ENTITY_ZOMBIE_VILLAGER_CONVERTED,
                        SoundCategory.NEUTRAL,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1029:
                this.world.playSound(blockPos, SoundEvents.BLOCK_ANVIL_DESTROY, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1030:
                this.world.playSound(blockPos, SoundEvents.BLOCK_ANVIL_USE, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1031:
                this.world.playSound(blockPos, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS, 0.3F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1032:
                this.client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.BLOCK_PORTAL_TRAVEL, random.nextFloat() * 0.4F + 0.8F));
                break;
            case 1033:
                this.world.playSound(blockPos, SoundEvents.BLOCK_CHORUS_FLOWER_GROW, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 1034:
                this.world.playSound(blockPos, SoundEvents.BLOCK_CHORUS_FLOWER_DEATH, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 1035:
                this.world.playSound(blockPos, SoundEvents.BLOCK_BREWING_STAND_BREW, SoundCategory.BLOCKS, 1.0F, 1.0F, false);
                break;
            case 1036:
                this.world
                    .playSound(blockPos, SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1037:
                this.world
                    .playSound(blockPos, SoundEvents.BLOCK_IRON_TRAPDOOR_OPEN, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1039:
                this.world
                    .playSound(blockPos, SoundEvents.ENTITY_PHANTOM_BITE, SoundCategory.HOSTILE, 0.3F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1040:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.ENTITY_ZOMBIE_CONVERTED_TO_DROWNED,
                        SoundCategory.NEUTRAL,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1041:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.ENTITY_HUSK_CONVERTED_TO_ZOMBIE,
                        SoundCategory.NEUTRAL,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1042:
                this.world
                    .playSound(blockPos, SoundEvents.BLOCK_GRINDSTONE_USE, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1043:
                this.world.playSound(blockPos, SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.BLOCKS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1500:
                ComposterBlock.playEffects(this.world, blockPos, j > 0);
                break;
            case 1501:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.BLOCK_LAVA_EXTINGUISH,
                        SoundCategory.BLOCKS,
                        0.5F,
                        2.6F + (this.world.getRandom().nextFloat() - this.world.getRandom().nextFloat()) * 0.8F,
                        false
                    );

                for (int qb = 0; qb < 8; qb++) {
                    this.world
                        .addParticle(
                            ParticleTypes.LARGE_SMOKE, blockPos.getX() + Math.random(), blockPos.getY() + 1.2, blockPos.getZ() + Math.random(), 0.0, 0.0, 0.0
                        );
                }
                break;
            case 1502:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.BLOCK_REDSTONE_TORCH_BURNOUT,
                        SoundCategory.BLOCKS,
                        0.5F,
                        2.6F + (this.world.random.nextFloat() - this.world.random.nextFloat()) * 0.8F,
                        false
                    );

                for (int rb = 0; rb < 5; rb++) {
                    double sb = blockPos.getX() + random.nextDouble() * 0.6 + 0.2;
                    double tb = blockPos.getY() + random.nextDouble() * 0.6 + 0.2;
                    double ub = blockPos.getZ() + random.nextDouble() * 0.6 + 0.2;
                    this.world.addParticle(ParticleTypes.SMOKE, sb, tb, ub, 0.0, 0.0, 0.0);
                }
                break;
            case 1503:
                this.world.playSound(blockPos, SoundEvents.BLOCK_END_PORTAL_FRAME_FILL, SoundCategory.BLOCKS, 1.0F, 1.0F, false);

                for (int vb = 0; vb < 16; vb++) {
                    double wb = blockPos.getX() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
                    double xb = blockPos.getY() + 0.8125F;
                    double yb = blockPos.getZ() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
                    double zb = 0.0;
                    double ac = 0.0;
                    double bc = 0.0;
                    this.world.addParticle(ParticleTypes.SMOKE, wb, xb, yb, 0.0, 0.0, 0.0);
                }
                break;
            case 2000:
                Direction direction = Direction.byId(j);
                int k = direction.getOffsetX();
                int l = direction.getOffsetY();
                int m = direction.getOffsetZ();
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
                BlockState blockState = Block.getStateFromRawId(j);
                if (!blockState.isAir()) {
                    BlockSoundGroup blockSoundGroup = blockState.getSoundGroup();
                    this.world
                        .playSound(
                            blockPos,
                            blockSoundGroup.getBreakSound(),
                            SoundCategory.BLOCKS,
                            (blockSoundGroup.getVolume() + 1.0F) / 2.0F,
                            blockSoundGroup.getPitch() * 0.8F,
                            false
                        );
                }

                this.client.particleManager.addBlockBreakParticles(blockPos, blockState);
                break;
            case 2002:
            case 2007:
                double y = blockPos.getX();
                double z = blockPos.getY();
                double ab = blockPos.getZ();

                for (int bb = 0; bb < 8; bb++) {
                    this.addParticle(
                        new ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(Items.SPLASH_POTION)),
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
                ParticleEffect particleEffect = i == 2007 ? ParticleTypes.INSTANT_EFFECT : ParticleTypes.EFFECT;

                for (int fb = 0; fb < 100; fb++) {
                    double gb = random.nextDouble() * 4.0;
                    double hb = random.nextDouble() * Math.PI * 2.0;
                    double ib = Math.cos(hb) * gb;
                    double jb = 0.01 + random.nextDouble() * 0.5;
                    double kb = Math.sin(hb) * gb;
                    Particle particle = this.spawnParticle(
                        particleEffect, particleEffect.getType().shouldAlwaysSpawn(), y + ib * 0.1, z + 0.3, ab + kb * 0.1, ib, jb, kb
                    );
                    if (particle != null) {
                        float lb = 0.75F + random.nextFloat() * 0.25F;
                        particle.setColor(cb * lb, db * lb, eb * lb);
                        particle.move((float)gb);
                    }
                }

                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_SPLASH_POTION_BREAK, SoundCategory.NEUTRAL, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false
                    );
                break;
            case 2003:
                double t = blockPos.getX() + 0.5;
                double u = blockPos.getY();
                double v = blockPos.getZ() + 0.5;

                for (int w = 0; w < 8; w++) {
                    this.addParticle(
                        new ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(Items.ENDER_EYE)),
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
                    double nb = blockPos.getX() + 0.5 + (this.world.random.nextFloat() - 0.5) * 2.0;
                    double ob = blockPos.getY() + 0.5 + (this.world.random.nextFloat() - 0.5) * 2.0;
                    double pb = blockPos.getZ() + 0.5 + (this.world.random.nextFloat() - 0.5) * 2.0;
                    this.world.addParticle(ParticleTypes.SMOKE, nb, ob, pb, 0.0, 0.0, 0.0);
                    this.world.addParticle(ParticleTypes.FLAME, nb, ob, pb, 0.0, 0.0, 0.0);
                }
                break;
            case 2005:
                BoneMealItem.createParticles(this.world, blockPos, j);
                break;
            case 2006:
                for (int cc = 0; cc < 200; cc++) {
                    float dc = random.nextFloat() * 4.0F;
                    float ec = random.nextFloat() * (float) (Math.PI * 2);
                    double fc = MathHelper.cos(ec) * dc;
                    double gc = 0.01 + random.nextDouble() * 0.5;
                    double hc = MathHelper.sin(ec) * dc;
                    Particle particle2 = this.spawnParticle(
                        ParticleTypes.DRAGON_BREATH, false, blockPos.getX() + fc * 0.1, blockPos.getY() + 0.3, blockPos.getZ() + hc * 0.1, fc, gc, hc
                    );
                    if (particle2 != null) {
                        particle2.move(dc);
                    }
                }

                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_DRAGON_FIREBALL_EXPLODE, SoundCategory.HOSTILE, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false
                    );
                break;
            case 2008:
                this.world.addParticle(ParticleTypes.EXPLOSION, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, 0.0, 0.0, 0.0);
                break;
            case 2009:
                for (int ic = 0; ic < 8; ic++) {
                    this.world
                        .addParticle(
                            ParticleTypes.CLOUD, blockPos.getX() + Math.random(), blockPos.getY() + 1.2, blockPos.getZ() + Math.random(), 0.0, 0.0, 0.0
                        );
                }
                break;
            case 3000:
                this.world
                    .addParticle(ParticleTypes.EXPLOSION_EMITTER, true, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, 0.0, 0.0, 0.0);
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.BLOCK_END_GATEWAY_SPAWN,
                        SoundCategory.BLOCKS,
                        10.0F,
                        (1.0F + (this.world.random.nextFloat() - this.world.random.nextFloat()) * 0.2F) * 0.7F,
                        false
                    );
                break;
            case 3001:
                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, SoundCategory.HOSTILE, 64.0F, 0.8F + this.world.random.nextFloat() * 0.3F, false
                    );
        }
    }

    public void setBlockBreakingProgress(int i, BlockPos blockPos, int j) {
        if (j >= 0 && j < 10) {
            PartiallyBrokenBlockEntry partiallyBrokenBlockEntry = this.partiallyBrokenBlocks.get(i);
            if (partiallyBrokenBlockEntry == null
                || partiallyBrokenBlockEntry.getPos().getX() != blockPos.getX()
                || partiallyBrokenBlockEntry.getPos().getY() != blockPos.getY()
                || partiallyBrokenBlockEntry.getPos().getZ() != blockPos.getZ()) {
                partiallyBrokenBlockEntry = new PartiallyBrokenBlockEntry(i, blockPos);
                this.partiallyBrokenBlocks.put(i, partiallyBrokenBlockEntry);
            }

            partiallyBrokenBlockEntry.setStage(j);
            partiallyBrokenBlockEntry.setLastUpdateTicks(this.ticks);
        } else {
            this.partiallyBrokenBlocks.remove(i);
        }
    }

    public boolean isTerrainRenderComplete() {
        return this.chunkRenderers.isEmpty() && this.chunkBatcher.isEmpty();
    }

    public void scheduleTerrainUpdate() {
        this.terrainUpdateNecessary = true;
        this.cloudsDirty = true;
    }

    public void updateBlockEntities(Collection<BlockEntity> collection, Collection<BlockEntity> collection2) {
        synchronized (this.blockEntities) {
            this.blockEntities.removeAll(collection);
            this.blockEntities.addAll(collection2);
        }
    }

    @Environment(EnvType.CLIENT)
    class ChunkInfo {
        private final ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer renderer;
        private final Direction field_4125;
        private byte field_4126;
        private final int field_4122;

        private ChunkInfo(ChunkBatcher.net/minecraft/client/render/chunk/ChunkRenderer chunkRenderer, Direction direction, @Nullable int i) {
            this.renderer = chunkRenderer;
            this.field_4125 = direction;
            this.field_4122 = i;
        }

        public void method_3299(byte b, Direction direction) {
            this.field_4126 = (byte)(this.field_4126 | b | 1 << direction.ordinal());
        }

        public boolean method_3298(Direction direction) {
            return (this.field_4126 & 1 << direction.ordinal()) > 0;
        }
    }
}

