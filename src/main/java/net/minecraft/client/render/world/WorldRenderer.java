package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.MemoryTracker;
import com.mojang.blaze3d.shaders.ProgramManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.math.Vector3f;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BannerBlock;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.ComposterBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.SignBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.ChestType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.particle.Particle;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.FrustumCuller;
import net.minecraft.client.render.FrustumData;
import net.minecraft.client.render.PostChain;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.model.ModelBakery;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ItemParticleOptions;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_40247566;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.TypeInstanceMultiMap;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vector3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldEventListener;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.DimensionType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldRenderer implements WorldEventListener, AutoCloseable, ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MOON_PHASES_LOCATION = new Identifier("textures/environment/moon_phases.png");
    private static final Identifier SUN_LOCATION = new Identifier("textures/environment/sun.png");
    private static final Identifier CLOUDS_LOCATION = new Identifier("textures/environment/clouds.png");
    private static final Identifier END_SKY_LOCATION = new Identifier("textures/environment/end_sky.png");
    private static final Identifier WORLD_BORDER_LOCATION = new Identifier("textures/misc/forcefield.png");
    public static final Direction[] DIRECTIONS = Direction.values();
    private final Minecraft minecraft;
    private final TextureManager textureManager;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private ClientWorld world;
    private Set<RenderChunk> dirtyChunks = Sets.newLinkedHashSet();
    private List<WorldRenderer.RenderChunkInfo> compiledChunks = Lists.newArrayListWithCapacity(69696);
    private final Set<BlockEntity> globalBlockEntities = Sets.newHashSet();
    private RenderChunkStorage chunkStorage;
    private int starsGlList = -1;
    private int lightSkyGlList = -1;
    private int darkSkyGlList = -1;
    private final VertexFormat skyVertexFormat;
    private VertexBuffer starsBuffer;
    private VertexBuffer lightSkyBuffer;
    private VertexBuffer darkSkyBuffer;
    private final int f_11669729 = 28;
    private boolean f_58898825 = true;
    private int f_45646533 = -1;
    private VertexBuffer f_96971178;
    private int ticks;
    private final Map<Integer, BlockMiningProgress> miningProgress = Maps.newHashMap();
    private final Map<BlockPos, SoundInstance> playingSongs = Maps.newHashMap();
    private final TextureAtlasSprite[] miningProgressSprites = new TextureAtlasSprite[10];
    private RenderTarget entityOutlineRenderTarget;
    private PostChain entityOutline;
    private double prevCameraX = Double.MIN_VALUE;
    private double prevCameraY = Double.MIN_VALUE;
    private double prevCameraZ = Double.MIN_VALUE;
    private int prevCameraChunkX = Integer.MIN_VALUE;
    private int prevCameraChunkZ = Integer.MIN_VALUE;
    private int prevCameraChunkY = Integer.MIN_VALUE;
    private double cameraPitch = Double.MIN_VALUE;
    private double cameraYaw = Double.MIN_VALUE;
    private double cameraX = Double.MIN_VALUE;
    private double cameraY = Double.MIN_VALUE;
    private double cameraZ = Double.MIN_VALUE;
    private int f_45415337 = Integer.MIN_VALUE;
    private int f_17236356 = Integer.MIN_VALUE;
    private int f_22044643 = Integer.MIN_VALUE;
    private Vec3d f_78495917 = Vec3d.ZERO;
    private int f_73436308 = -1;
    private ChunkRenderDispatcher chunkRenderDispatcher;
    private RenderChunkList chunkList;
    private int lastViewDistance = -1;
    private int entityRenderCooldown = 2;
    private int entityCount;
    private int renderedEntityCount;
    private int culledEntityCount;
    private boolean captureFrustum;
    private FrustumData capturedFrustum;
    private final C_40247566[] frustumPoints = new C_40247566[8];
    private final Vector3d frustumPos = new Vector3d();
    private boolean useVbo;
    private RenderChunkFactory chunkFactory;
    private double lastCameraX;
    private double lastCameraY;
    private double lastCameraZ;
    private boolean viewChanged = true;
    private boolean hasEntityOutlines;

    public WorldRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
        this.entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
        this.textureManager = minecraft.getTextureManager();
        this.textureManager.bind(WORLD_BORDER_LOCATION);
        GlStateManager.texParam(3553, 10242, 10497);
        GlStateManager.texParam(3553, 10243, 10497);
        GlStateManager.bindTexture(0);
        this.reloadMiningProgressTextures();
        this.useVbo = GLX.m_14995630();
        if (this.useVbo) {
            this.chunkList = new VboRenderChunkList();
            this.chunkFactory = RenderChunk::new;
        } else {
            this.chunkList = new GlListRenderChunkList();
            this.chunkFactory = GlListRenderChunk::new;
        }

        this.skyVertexFormat = new VertexFormat();
        this.skyVertexFormat.addElement(new VertexFormatElement(0, VertexFormatElement.Type.FLOAT, VertexFormatElement.Usage.POSITION, 3));
        this.renderStars();
        this.renderLightSky();
        this.renderDarkSky();
    }

    @Override
    public void close() {
        if (this.entityOutline != null) {
            this.entityOutline.close();
        }
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        this.reloadMiningProgressTextures();
    }

    private void reloadMiningProgressTextures() {
        TextureAtlas textureAtlas = this.minecraft.getBlocksAtlas();
        this.miningProgressSprites[0] = textureAtlas.getSprite(ModelBakery.MINING_PROGRESS_0_LOCATION);
        this.miningProgressSprites[1] = textureAtlas.getSprite(ModelBakery.MINING_PROGRESS_1_LOCATION);
        this.miningProgressSprites[2] = textureAtlas.getSprite(ModelBakery.MINING_PROGRESS_2_LOCATION);
        this.miningProgressSprites[3] = textureAtlas.getSprite(ModelBakery.MINING_PROGRESS_3_LOCATION);
        this.miningProgressSprites[4] = textureAtlas.getSprite(ModelBakery.MINING_PROGRESS_4_LOCATION);
        this.miningProgressSprites[5] = textureAtlas.getSprite(ModelBakery.MINING_PROGRESS_5_LOCATION);
        this.miningProgressSprites[6] = textureAtlas.getSprite(ModelBakery.MINING_PROGRESS_6_LOCATION);
        this.miningProgressSprites[7] = textureAtlas.getSprite(ModelBakery.MINING_PROGRESS_7_LOCATION);
        this.miningProgressSprites[8] = textureAtlas.getSprite(ModelBakery.MINING_PROGRESS_8_LOCATION);
        this.miningProgressSprites[9] = textureAtlas.getSprite(ModelBakery.MINING_PROGRESS_9_LOCATION);
    }

    public void loadEntityOutline() {
        if (GLX.f_87214299) {
            if (ProgramManager.getInstance() == null) {
                ProgramManager.createInstance();
            }

            Identifier identifier = new Identifier("shaders/post/entity_outline.json");

            try {
                this.entityOutline = new PostChain(
                    this.minecraft.getTextureManager(), this.minecraft.getResourceManager(), this.minecraft.getRenderTarget(), identifier
                );
                this.entityOutline.resize(this.minecraft.window.getWidth(), this.minecraft.window.getHeight());
                this.entityOutlineRenderTarget = this.entityOutline.getTempTarget("final");
            } catch (IOException iOException) {
                LOGGER.warn("Failed to load shader: {}", identifier, iOException);
                this.entityOutline = null;
                this.entityOutlineRenderTarget = null;
            } catch (JsonSyntaxException jsonSyntaxException) {
                LOGGER.warn("Failed to load shader: {}", identifier, jsonSyntaxException);
                this.entityOutline = null;
                this.entityOutlineRenderTarget = null;
            }
        } else {
            this.entityOutline = null;
            this.entityOutlineRenderTarget = null;
        }
    }

    public void renderEntityOutlines() {
        if (this.shouldRenderEntityOutlines()) {
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ZERO,
                GlStateManager.DestFactor.ONE
            );
            this.entityOutlineRenderTarget.draw(this.minecraft.window.getWidth(), this.minecraft.window.getHeight(), false);
            GlStateManager.disableBlend();
        }
    }

    protected boolean shouldRenderEntityOutlines() {
        return this.entityOutlineRenderTarget != null && this.entityOutline != null && this.minecraft.player != null;
    }

    private void renderDarkSky() {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        if (this.darkSkyBuffer != null) {
            this.darkSkyBuffer.delete();
        }

        if (this.darkSkyGlList >= 0) {
            MemoryTracker.releaseList(this.darkSkyGlList);
            this.darkSkyGlList = -1;
        }

        if (this.useVbo) {
            this.darkSkyBuffer = new VertexBuffer(this.skyVertexFormat);
            this.renderSkyHemisphere(bufferBuilder, -16.0F, true);
            bufferBuilder.end();
            bufferBuilder.clear();
            this.darkSkyBuffer.upload(bufferBuilder.getBuffer());
        } else {
            this.darkSkyGlList = MemoryTracker.getLists(1);
            GlStateManager.newList(this.darkSkyGlList, 4864);
            this.renderSkyHemisphere(bufferBuilder, -16.0F, true);
            tessellator.end();
            GlStateManager.endList();
        }
    }

    private void renderLightSky() {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        if (this.lightSkyBuffer != null) {
            this.lightSkyBuffer.delete();
        }

        if (this.lightSkyGlList >= 0) {
            MemoryTracker.releaseList(this.lightSkyGlList);
            this.lightSkyGlList = -1;
        }

        if (this.useVbo) {
            this.lightSkyBuffer = new VertexBuffer(this.skyVertexFormat);
            this.renderSkyHemisphere(bufferBuilder, 16.0F, false);
            bufferBuilder.end();
            bufferBuilder.clear();
            this.lightSkyBuffer.upload(bufferBuilder.getBuffer());
        } else {
            this.lightSkyGlList = MemoryTracker.getLists(1);
            GlStateManager.newList(this.lightSkyGlList, 4864);
            this.renderSkyHemisphere(bufferBuilder, 16.0F, false);
            tessellator.end();
            GlStateManager.endList();
        }
    }

    private void renderSkyHemisphere(BufferBuilder bufferBuilder, float f, boolean bl) {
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

                bufferBuilder.vertex(g, f, l).nextVertex();
                bufferBuilder.vertex(h, f, l).nextVertex();
                bufferBuilder.vertex(h, f, l + 64).nextVertex();
                bufferBuilder.vertex(g, f, l + 64).nextVertex();
            }
        }
    }

    private void renderStars() {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        if (this.starsBuffer != null) {
            this.starsBuffer.delete();
        }

        if (this.starsGlList >= 0) {
            MemoryTracker.releaseList(this.starsGlList);
            this.starsGlList = -1;
        }

        if (this.useVbo) {
            this.starsBuffer = new VertexBuffer(this.skyVertexFormat);
            this.renderStars(bufferBuilder);
            bufferBuilder.end();
            bufferBuilder.clear();
            this.starsBuffer.upload(bufferBuilder.getBuffer());
        } else {
            this.starsGlList = MemoryTracker.getLists(1);
            GlStateManager.pushMatrix();
            GlStateManager.newList(this.starsGlList, 4864);
            this.renderStars(bufferBuilder);
            tessellator.end();
            GlStateManager.endList();
            GlStateManager.popMatrix();
        }
    }

    private void renderStars(BufferBuilder bufferBuilder) {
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
                    bufferBuilder.vertex(j + fb, k + gb, l + hb).nextVertex();
                }
            }
        }
    }

    public void setWorld(@Nullable ClientWorld clientWorld) {
        if (this.world != null) {
            this.world.removeEventListener(this);
        }

        this.prevCameraX = Double.MIN_VALUE;
        this.prevCameraY = Double.MIN_VALUE;
        this.prevCameraZ = Double.MIN_VALUE;
        this.prevCameraChunkX = Integer.MIN_VALUE;
        this.prevCameraChunkZ = Integer.MIN_VALUE;
        this.prevCameraChunkY = Integer.MIN_VALUE;
        this.entityRenderDispatcher.setWorld(clientWorld);
        this.world = clientWorld;
        if (clientWorld != null) {
            clientWorld.addEventListener(this);
            this.reload();
        } else {
            this.dirtyChunks.clear();
            this.compiledChunks.clear();
            if (this.chunkStorage != null) {
                this.chunkStorage.releaseBuffers();
                this.chunkStorage = null;
            }

            if (this.chunkRenderDispatcher != null) {
                this.chunkRenderDispatcher.dispose();
            }

            this.chunkRenderDispatcher = null;
        }
    }

    public void reload() {
        if (this.world != null) {
            if (this.chunkRenderDispatcher == null) {
                this.chunkRenderDispatcher = new ChunkRenderDispatcher();
            }

            this.viewChanged = true;
            this.f_58898825 = true;
            LeavesBlock.setCulling(this.minecraft.options.fancyGraphics);
            this.lastViewDistance = this.minecraft.options.viewDistance;
            boolean bl = this.useVbo;
            this.useVbo = GLX.m_14995630();
            if (bl && !this.useVbo) {
                this.chunkList = new GlListRenderChunkList();
                this.chunkFactory = GlListRenderChunk::new;
            } else if (!bl && this.useVbo) {
                this.chunkList = new VboRenderChunkList();
                this.chunkFactory = RenderChunk::new;
            }

            if (bl != this.useVbo) {
                this.renderStars();
                this.renderLightSky();
                this.renderDarkSky();
            }

            if (this.chunkStorage != null) {
                this.chunkStorage.releaseBuffers();
            }

            this.resetDirtyChunks();
            synchronized (this.globalBlockEntities) {
                this.globalBlockEntities.clear();
            }

            this.chunkStorage = new RenderChunkStorage(this.world, this.minecraft.options.viewDistance, this, this.chunkFactory);
            if (this.world != null) {
                Entity entity = this.minecraft.getCamera();
                if (entity != null) {
                    this.chunkStorage.updateCameraPos(entity.x, entity.z);
                }
            }

            this.entityRenderCooldown = 2;
        }
    }

    protected void resetDirtyChunks() {
        this.dirtyChunks.clear();
        this.chunkRenderDispatcher.runTasks();
    }

    public void onResolutionChanged(int i, int j) {
        this.onViewChanged();
        if (GLX.f_87214299) {
            if (this.entityOutline != null) {
                this.entityOutline.resize(i, j);
            }
        }
    }

    public void renderEntities(Entity entity, Culler culler, float f) {
        if (this.entityRenderCooldown > 0) {
            this.entityRenderCooldown--;
        } else {
            double d = MathHelper.m_23874002(f, entity.lastX, entity.x);
            double e = MathHelper.m_23874002(f, entity.lastY, entity.y);
            double g = MathHelper.m_23874002(f, entity.lastZ, entity.z);
            this.world.m_29372137().push("prepare");
            BlockEntityRenderDispatcher.INSTANCE
                .prepare(
                    this.world, this.minecraft.getTextureManager(), this.minecraft.textRenderer, this.minecraft.getCamera(), this.minecraft.crosshairTarget, f
                );
            this.entityRenderDispatcher
                .prepare(this.world, this.minecraft.textRenderer, this.minecraft.getCamera(), this.minecraft.targetEntity, this.minecraft.options, f);
            this.entityCount = 0;
            this.renderedEntityCount = 0;
            this.culledEntityCount = 0;
            Entity entity2 = this.minecraft.getCamera();
            double h = MathHelper.m_23874002(f, entity2.prevX, entity2.x);
            double i = MathHelper.m_23874002(f, entity2.prevY, entity2.y);
            double j = MathHelper.m_23874002(f, entity2.prevZ, entity2.z);
            BlockEntityRenderDispatcher.offsetX = h;
            BlockEntityRenderDispatcher.offsetY = i;
            BlockEntityRenderDispatcher.offsetZ = j;
            this.entityRenderDispatcher.setCameraPos(h, i, j);
            this.minecraft.gameRenderer.enableLightMap();
            this.world.m_29372137().swap("global");
            this.entityCount = this.world.getEntityCount();

            for (int k = 0; k < this.world.globalEntities.size(); k++) {
                Entity entity3 = this.world.globalEntities.get(k);
                this.renderedEntityCount++;
                if (entity3.shouldRender(d, e, g)) {
                    this.entityRenderDispatcher.render(entity3, f, false);
                }
            }

            this.world.m_29372137().swap("entities");
            List<Entity> list = Lists.newArrayList();
            List<Entity> list2 = Lists.newArrayList();

            try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
                for (WorldRenderer.RenderChunkInfo renderChunkInfo : this.compiledChunks) {
                    WorldChunk worldChunk = this.world.getChunk(renderChunkInfo.chunk.getOrigin());
                    TypeInstanceMultiMap<Entity> typeInstanceMultiMap = worldChunk.getEntities()[renderChunkInfo.chunk.getOrigin().getY() / 16];
                    if (!typeInstanceMultiMap.isEmpty()) {
                        for (Entity entity4 : typeInstanceMultiMap) {
                            boolean bl = this.entityRenderDispatcher.shouldRender(entity4, culler, d, e, g) || entity4.isPassenger(this.minecraft.player);
                            if (bl) {
                                boolean bl2 = this.minecraft.getCamera() instanceof LivingEntity && ((LivingEntity)this.minecraft.getCamera()).isSleeping();
                                if ((entity4 != this.minecraft.getCamera() || this.minecraft.options.perspective != 0 || bl2)
                                    && (!(entity4.y >= 0.0) || !(entity4.y < 256.0) || this.world.isChunkLoaded(pooledMutable.set(entity4)))) {
                                    this.renderedEntityCount++;
                                    this.entityRenderDispatcher.render(entity4, f, false);
                                    if (this.shouldRenderEntity(entity4, entity2, culler)) {
                                        list.add(entity4);
                                    }

                                    if (this.entityRenderDispatcher.shouldRenderSecondPass(entity4)) {
                                        list2.add(entity4);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!list2.isEmpty()) {
                for (Entity entity5 : list2) {
                    this.entityRenderDispatcher.renderSecondPass(entity5, f);
                }
            }

            if (this.shouldRenderEntityOutlines() && (!list.isEmpty() || this.hasEntityOutlines)) {
                this.world.m_29372137().swap("entityOutlines");
                this.entityOutlineRenderTarget.clear(Minecraft.IS_MAC);
                this.hasEntityOutlines = !list.isEmpty();
                if (!list.isEmpty()) {
                    GlStateManager.depthFunc(519);
                    GlStateManager.disableFog();
                    this.entityOutlineRenderTarget.bindWrite(false);
                    Lighting.turnOff();
                    this.entityRenderDispatcher.setSolidRender(true);

                    for (int l = 0; l < list.size(); l++) {
                        this.entityRenderDispatcher.render(list.get(l), f, false);
                    }

                    this.entityRenderDispatcher.setSolidRender(false);
                    Lighting.turnOn();
                    GlStateManager.depthMask(false);
                    this.entityOutline.process(f);
                    GlStateManager.enableLighting();
                    GlStateManager.depthMask(true);
                    GlStateManager.enableFog();
                    GlStateManager.enableBlend();
                    GlStateManager.enableColorMaterial();
                    GlStateManager.depthFunc(515);
                    GlStateManager.enableDepth();
                    GlStateManager.enableAlphaFunc();
                }

                this.minecraft.getRenderTarget().bindWrite(false);
            }

            this.world.m_29372137().swap("blockentities");
            Lighting.turnOn();

            for (WorldRenderer.RenderChunkInfo renderChunkInfo2 : this.compiledChunks) {
                List<BlockEntity> list3 = renderChunkInfo2.chunk.getCompiledChunk().getRenderableBlockEntities();
                if (!list3.isEmpty()) {
                    for (BlockEntity blockEntity : list3) {
                        BlockEntityRenderDispatcher.INSTANCE.render(blockEntity, f, -1);
                    }
                }
            }

            synchronized (this.globalBlockEntities) {
                for (BlockEntity blockEntity2 : this.globalBlockEntities) {
                    BlockEntityRenderDispatcher.INSTANCE.render(blockEntity2, f, -1);
                }
            }

            this.setupMiningProgressState();

            for (BlockMiningProgress blockMiningProgress : this.miningProgress.values()) {
                BlockPos blockPos = blockMiningProgress.getPos();
                BlockState blockState = this.world.getBlockState(blockPos);
                if (blockState.getBlock().hasBlockEntity()) {
                    BlockEntity blockEntity3 = this.world.getBlockEntity(blockPos);
                    if (blockEntity3 instanceof ChestBlockEntity && blockState.get(ChestBlock.TYPE) == ChestType.LEFT) {
                        blockPos = blockPos.offset(blockState.get(ChestBlock.FACING).clockwiseY());
                        blockEntity3 = this.world.getBlockEntity(blockPos);
                    }

                    if (blockEntity3 != null && blockState.hasCustomMiningProgress()) {
                        BlockEntityRenderDispatcher.INSTANCE.render(blockEntity3, f, blockMiningProgress.getProgress());
                    }
                }
            }

            this.restoreMiningProgressState();
            this.minecraft.gameRenderer.disableLightMap();
            this.minecraft.m_04248554().pop();
        }
    }

    private boolean shouldRenderEntity(Entity entity, Entity entity2, Culler culler) {
        boolean bl = entity2 instanceof LivingEntity && ((LivingEntity)entity2).isSleeping();
        if (entity == entity2 && this.minecraft.options.perspective == 0 && !bl) {
            return false;
        } else if (entity.isGlowing()) {
            return true;
        } else {
            return this.minecraft.player.isSpectator() && this.minecraft.options.spectatorOutlinesKey.isPressed() && entity instanceof PlayerEntity
                ? entity.ignoreCameraFrustum || culler.isVisible(entity.getShape()) || entity.isPassenger(this.minecraft.player)
                : false;
        }
    }

    public String getChunkDebugInfo() {
        int i = this.chunkStorage.chunks.length;
        int j = this.countRenderedChunks();
        return String.format(
            "C: %d/%d %sD: %d, %s",
            j,
            i,
            this.minecraft.smartCull ? "(s) " : "",
            this.lastViewDistance,
            this.chunkRenderDispatcher == null ? "null" : this.chunkRenderDispatcher.getChunkDebugInfo()
        );
    }

    protected int countRenderedChunks() {
        int i = 0;

        for (WorldRenderer.RenderChunkInfo renderChunkInfo : this.compiledChunks) {
            CompiledChunk compiledChunk = renderChunkInfo.chunk.compiled;
            if (compiledChunk != CompiledChunk.UNCOMPILED && !compiledChunk.isEmpty()) {
                i++;
            }
        }

        return i;
    }

    public String getEntityDebugInfo() {
        return "E: " + this.renderedEntityCount + "/" + this.entityCount + ", B: " + this.culledEntityCount;
    }

    public void setupRender(Entity entity, float f, Culler culler, int i, boolean bl) {
        if (this.minecraft.options.viewDistance != this.lastViewDistance) {
            this.reload();
        }

        this.world.m_29372137().push("camera");
        double d = entity.x - this.prevCameraX;
        double e = entity.y - this.prevCameraY;
        double g = entity.z - this.prevCameraZ;
        if (this.prevCameraChunkX != entity.chunkX
            || this.prevCameraChunkZ != entity.chunkY
            || this.prevCameraChunkY != entity.chunkZ
            || d * d + e * e + g * g > 16.0) {
            this.prevCameraX = entity.x;
            this.prevCameraY = entity.y;
            this.prevCameraZ = entity.z;
            this.prevCameraChunkX = entity.chunkX;
            this.prevCameraChunkZ = entity.chunkY;
            this.prevCameraChunkY = entity.chunkZ;
            this.chunkStorage.updateCameraPos(entity.x, entity.z);
        }

        this.world.m_29372137().swap("renderlistcamera");
        double h = MathHelper.m_23874002(f, entity.prevX, entity.x);
        double j = MathHelper.m_23874002(f, entity.prevY, entity.y);
        double k = MathHelper.m_23874002(f, entity.prevZ, entity.z);
        this.chunkList.setCameraPos(h, j, k);
        this.world.m_29372137().swap("cull");
        if (this.capturedFrustum != null) {
            FrustumCuller frustumCuller = new FrustumCuller(this.capturedFrustum);
            frustumCuller.prepare(this.frustumPos.x, this.frustumPos.y, this.frustumPos.z);
            culler = frustumCuller;
        }

        this.minecraft.m_04248554().swap("culling");
        BlockPos blockPos = new BlockPos(h, j + entity.getEyeHeight(), k);
        RenderChunk renderChunk = this.chunkStorage.getChunk(blockPos);
        BlockPos blockPos2 = new BlockPos(MathHelper.floor(h / 16.0) * 16, MathHelper.floor(j / 16.0) * 16, MathHelper.floor(k / 16.0) * 16);
        float l = entity.getPitch(f);
        float m = entity.getYaw(f);
        this.viewChanged = this.viewChanged
            || !this.dirtyChunks.isEmpty()
            || entity.x != this.cameraPitch
            || entity.y != this.cameraYaw
            || entity.z != this.cameraX
            || l != this.cameraY
            || m != this.cameraZ;
        this.cameraPitch = entity.x;
        this.cameraYaw = entity.y;
        this.cameraX = entity.z;
        this.cameraY = l;
        this.cameraZ = m;
        boolean bl2 = this.capturedFrustum != null;
        this.minecraft.m_04248554().swap("update");
        if (!bl2 && this.viewChanged) {
            this.viewChanged = false;
            this.compiledChunks = Lists.newArrayList();
            Queue<WorldRenderer.RenderChunkInfo> queue = Queues.newArrayDeque();
            Entity.setViewDistanceScaling(MathHelper.clamp(this.minecraft.options.viewDistance / 8.0, 1.0, 2.5));
            boolean bl3 = this.minecraft.smartCull;
            if (renderChunk != null) {
                boolean bl4 = false;
                WorldRenderer.RenderChunkInfo renderChunkInfo = new WorldRenderer.RenderChunkInfo(renderChunk, null, 0);
                Set<Direction> set = this.getOpenChunkFaces(blockPos);
                if (set.size() == 1) {
                    Vector3f vector3f = this.getLookVector(entity, f);
                    Direction direction = Direction.getNearest(vector3f.x(), vector3f.y(), vector3f.z()).getOpposite();
                    set.remove(direction);
                }

                if (set.isEmpty()) {
                    bl4 = true;
                }

                if (bl4 && !bl) {
                    this.compiledChunks.add(renderChunkInfo);
                } else {
                    if (bl && this.world.getBlockState(blockPos).isSolidRender(this.world, blockPos)) {
                        bl3 = false;
                    }

                    renderChunk.setFrame(i);
                    queue.add(renderChunkInfo);
                }
            } else {
                int n = blockPos.getY() > 0 ? 248 : 8;

                for (int o = -this.lastViewDistance; o <= this.lastViewDistance; o++) {
                    for (int p = -this.lastViewDistance; p <= this.lastViewDistance; p++) {
                        RenderChunk renderChunk2 = this.chunkStorage.getChunk(new BlockPos((o << 4) + 8, n, (p << 4) + 8));
                        if (renderChunk2 != null && culler.isVisible(renderChunk2.bounds)) {
                            renderChunk2.setFrame(i);
                            queue.add(new WorldRenderer.RenderChunkInfo(renderChunk2, null, 0));
                        }
                    }
                }
            }

            this.minecraft.m_04248554().push("iteration");

            while (!queue.isEmpty()) {
                WorldRenderer.RenderChunkInfo renderChunkInfo2 = queue.poll();
                RenderChunk renderChunk3 = renderChunkInfo2.chunk;
                Direction direction2 = renderChunkInfo2.sourceDir;
                this.compiledChunks.add(renderChunkInfo2);

                for (Direction direction3 : DIRECTIONS) {
                    RenderChunk renderChunk4 = this.getNeighborChunk(blockPos2, renderChunk3, direction3);
                    if ((!bl3 || !renderChunkInfo2.hasDirection(direction3.getOpposite()))
                        && (!bl3 || direction2 == null || renderChunk3.getCompiledChunk().isVisible(direction2.getOpposite(), direction3))
                        && renderChunk4 != null
                        && renderChunk4.m_61485612()
                        && renderChunk4.setFrame(i)
                        && culler.isVisible(renderChunk4.bounds)) {
                        WorldRenderer.RenderChunkInfo renderChunkInfo3 = new WorldRenderer.RenderChunkInfo(renderChunk4, direction3, renderChunkInfo2.step + 1);
                        renderChunkInfo3.setDirection(renderChunkInfo2.directions, direction3);
                        queue.add(renderChunkInfo3);
                    }
                }
            }

            this.minecraft.m_04248554().pop();
        }

        this.minecraft.m_04248554().swap("captureFrustum");
        if (this.captureFrustum) {
            this.captureFrustum(h, j, k);
            this.captureFrustum = false;
        }

        this.minecraft.m_04248554().swap("rebuildNear");
        Set<RenderChunk> set2 = this.dirtyChunks;
        this.dirtyChunks = Sets.newLinkedHashSet();

        for (WorldRenderer.RenderChunkInfo renderChunkInfo4 : this.compiledChunks) {
            RenderChunk renderChunk5 = renderChunkInfo4.chunk;
            if (renderChunk5.isDirty() || set2.contains(renderChunk5)) {
                this.viewChanged = true;
                BlockPos blockPos3 = renderChunk5.getOrigin().add(8, 8, 8);
                boolean bl5 = blockPos3.squaredDistanceTo(blockPos) < 768.0;
                if (!renderChunk5.isDirtyFromPlayer() && !bl5) {
                    this.dirtyChunks.add(renderChunk5);
                } else {
                    this.minecraft.m_04248554().push("build near");
                    this.chunkRenderDispatcher.rebuildSync(renderChunk5);
                    renderChunk5.setNotDirty();
                    this.minecraft.m_04248554().pop();
                }
            }
        }

        this.dirtyChunks.addAll(set2);
        this.minecraft.m_04248554().pop();
    }

    private Set<Direction> getOpenChunkFaces(BlockPos blockPos) {
        ChunkOcclusionGraph chunkOcclusionGraph = new ChunkOcclusionGraph();
        BlockPos blockPos2 = new BlockPos(blockPos.getX() >> 4 << 4, blockPos.getY() >> 4 << 4, blockPos.getZ() >> 4 << 4);
        WorldChunk worldChunk = this.world.getChunk(blockPos2);

        for (BlockPos blockPos3 : BlockPos.iterateRegion(blockPos2, blockPos2.add(15, 15, 15))) {
            if (worldChunk.getBlockState(blockPos3).isSolidRender(this.world, blockPos3)) {
                chunkOcclusionGraph.close(blockPos3);
            }
        }

        return chunkOcclusionGraph.getFaces(blockPos);
    }

    @Nullable
    private RenderChunk getNeighborChunk(BlockPos blockPos, RenderChunk renderChunk, Direction direction) {
        BlockPos blockPos2 = renderChunk.getRelativeOrigin(direction);
        if (MathHelper.abs(blockPos.getX() - blockPos2.getX()) > this.lastViewDistance * 16) {
            return null;
        } else if (blockPos2.getY() < 0 || blockPos2.getY() >= 256) {
            return null;
        } else {
            return MathHelper.abs(blockPos.getZ() - blockPos2.getZ()) > this.lastViewDistance * 16 ? null : this.chunkStorage.getChunk(blockPos2);
        }
    }

    private void captureFrustum(double d, double e, double f) {
    }

    protected Vector3f getLookVector(Entity entity, double d) {
        float f = (float)MathHelper.m_23874002(d, entity.lastPitch, entity.pitch);
        float g = (float)MathHelper.m_23874002(d, entity.lastYaw, entity.yaw);
        if (Minecraft.getInstance().options.perspective == 2) {
            f += 180.0F;
        }

        float h = MathHelper.cos(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float i = MathHelper.sin(-g * (float) (Math.PI / 180.0) - (float) Math.PI);
        float j = -MathHelper.cos(-f * (float) (Math.PI / 180.0));
        float k = MathHelper.sin(-f * (float) (Math.PI / 180.0));
        return new Vector3f(i * j, k, h * j);
    }

    public int render(BlockLayer blockLayer, double d, Entity entity) {
        Lighting.turnOff();
        if (blockLayer == BlockLayer.TRANSLUCENT) {
            this.minecraft.m_04248554().push("translucent_sort");
            double e = entity.x - this.lastCameraX;
            double f = entity.y - this.lastCameraY;
            double g = entity.z - this.lastCameraZ;
            if (e * e + f * f + g * g > 1.0) {
                this.lastCameraX = entity.x;
                this.lastCameraY = entity.y;
                this.lastCameraZ = entity.z;
                int i = 0;

                for (WorldRenderer.RenderChunkInfo renderChunkInfo : this.compiledChunks) {
                    if (renderChunkInfo.chunk.compiled.hasLayer(blockLayer) && i++ < 15) {
                        this.chunkRenderDispatcher.resortTransparency(renderChunkInfo.chunk);
                    }
                }
            }

            this.minecraft.m_04248554().pop();
        }

        this.minecraft.m_04248554().push("filterempty");
        int j = 0;
        boolean bl = blockLayer == BlockLayer.TRANSLUCENT;
        int k = bl ? this.compiledChunks.size() - 1 : 0;
        int l = bl ? -1 : this.compiledChunks.size();
        int m = bl ? -1 : 1;

        for (int n = k; n != l; n += m) {
            RenderChunk renderChunk = this.compiledChunks.get(n).chunk;
            if (!renderChunk.getCompiledChunk().hasBlock(blockLayer)) {
                j++;
                this.chunkList.add(renderChunk, blockLayer);
            }
        }

        this.minecraft.m_04248554().swap(() -> "render_" + blockLayer);
        this.renderLastChunks(blockLayer);
        this.minecraft.m_04248554().pop();
        return j;
    }

    private void renderLastChunks(BlockLayer blockLayer) {
        this.minecraft.gameRenderer.enableLightMap();
        if (GLX.m_14995630()) {
            GlStateManager.enableClientState(32884);
            GLX.clientActiveTexture(GLX.GL_TEXTURE0);
            GlStateManager.enableClientState(32888);
            GLX.clientActiveTexture(GLX.GL_TEXTURE1);
            GlStateManager.enableClientState(32888);
            GLX.clientActiveTexture(GLX.GL_TEXTURE0);
            GlStateManager.enableClientState(32886);
        }

        this.chunkList.render(blockLayer);
        if (GLX.m_14995630()) {
            for (VertexFormatElement vertexFormatElement : DefaultVertexFormat.BLOCK.getElements()) {
                VertexFormatElement.Usage usage = vertexFormatElement.getUsage();
                int i = vertexFormatElement.getIndex();
                switch (usage) {
                    case POSITION:
                        GlStateManager.disableClientState(32884);
                        break;
                    case UV:
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0 + i);
                        GlStateManager.disableClientState(32888);
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
                        break;
                    case COLOR:
                        GlStateManager.disableClientState(32886);
                        GlStateManager.invalidateColorState();
                }
            }
        }

        this.minecraft.gameRenderer.disableLightMap();
    }

    private void updateMiningProgress(Iterator<BlockMiningProgress> iterator) {
        while (iterator.hasNext()) {
            BlockMiningProgress blockMiningProgress = iterator.next();
            int i = blockMiningProgress.getLastUpdateTick();
            if (this.ticks - i > 400) {
                iterator.remove();
            }
        }
    }

    public void tick() {
        this.ticks++;
        if (this.ticks % 20 == 0) {
            this.updateMiningProgress(this.miningProgress.values().iterator());
        }
    }

    private void renderEndSky() {
        GlStateManager.disableFog();
        GlStateManager.disableAlphaFunc();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        Lighting.turnOff();
        GlStateManager.depthMask(false);
        this.textureManager.bind(END_SKY_LOCATION);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();

        for (int i = 0; i < 6; i++) {
            GlStateManager.pushMatrix();
            if (i == 1) {
                GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (i == 2) {
                GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (i == 3) {
                GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
            }

            if (i == 4) {
                GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
            }

            if (i == 5) {
                GlStateManager.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
            }

            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
            bufferBuilder.vertex(-100.0, -100.0, -100.0).texture(0.0, 0.0).color(40, 40, 40, 255).nextVertex();
            bufferBuilder.vertex(-100.0, -100.0, 100.0).texture(0.0, 16.0).color(40, 40, 40, 255).nextVertex();
            bufferBuilder.vertex(100.0, -100.0, 100.0).texture(16.0, 16.0).color(40, 40, 40, 255).nextVertex();
            bufferBuilder.vertex(100.0, -100.0, -100.0).texture(16.0, 0.0).color(40, 40, 40, 255).nextVertex();
            tessellator.end();
            GlStateManager.popMatrix();
        }

        GlStateManager.depthMask(true);
        GlStateManager.enableBoundTexture();
        GlStateManager.enableAlphaFunc();
    }

    public void renderSky(float f) {
        if (this.minecraft.world.dimension.getType() == DimensionType.THE_END) {
            this.renderEndSky();
        } else if (this.minecraft.world.dimension.isNatural()) {
            GlStateManager.disableBoundTexture();
            Vec3d vec3d = this.world.getSkyColor(this.minecraft.getCamera(), f);
            float g = (float)vec3d.x;
            float h = (float)vec3d.y;
            float i = (float)vec3d.z;
            GlStateManager.color(g, h, i);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            GlStateManager.depthMask(false);
            GlStateManager.enableFog();
            GlStateManager.color(g, h, i);
            if (this.useVbo) {
                this.lightSkyBuffer.bind();
                GlStateManager.enableClientState(32884);
                GlStateManager.vertexPointer(3, 5126, 12, 0);
                this.lightSkyBuffer.draw(7);
                VertexBuffer.unbind();
                GlStateManager.disableClientState(32884);
            } else {
                GlStateManager.callList(this.lightSkyGlList);
            }

            GlStateManager.disableFog();
            GlStateManager.disableAlphaFunc();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            Lighting.turnOff();
            float[] fs = this.world.dimension.getSunriseColor(this.world.getTimeOfDay(f), f);
            if (fs != null) {
                GlStateManager.disableBoundTexture();
                GlStateManager.shadeModel(7425);
                GlStateManager.pushMatrix();
                GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(MathHelper.sin(this.world.getSunAngle(f)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
                float j = fs[0];
                float k = fs[1];
                float l = fs[2];
                bufferBuilder.begin(6, DefaultVertexFormat.POSITION_COLOR);
                bufferBuilder.vertex(0.0, 100.0, 0.0).color(j, k, l, fs[3]).nextVertex();
                int m = 16;

                for (int n = 0; n <= 16; n++) {
                    float o = n * (float) (Math.PI * 2) / 16.0F;
                    float p = MathHelper.sin(o);
                    float q = MathHelper.cos(o);
                    bufferBuilder.vertex(p * 120.0F, q * 120.0F, -q * 40.0F * fs[3]).color(fs[0], fs[1], fs[2], 0.0F).nextVertex();
                }

                tessellator.end();
                GlStateManager.popMatrix();
                GlStateManager.shadeModel(7424);
            }

            GlStateManager.enableBoundTexture();
            GlStateManager.blendFunc(
                GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
            );
            GlStateManager.pushMatrix();
            float r = 1.0F - this.world.getRain(f);
            GlStateManager.color(1.0F, 1.0F, 1.0F, r);
            GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(this.world.getTimeOfDay(f) * 360.0F, 1.0F, 0.0F, 0.0F);
            float s = 30.0F;
            this.textureManager.bind(SUN_LOCATION);
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(-s, 100.0, -s).texture(0.0, 0.0).nextVertex();
            bufferBuilder.vertex(s, 100.0, -s).texture(1.0, 0.0).nextVertex();
            bufferBuilder.vertex(s, 100.0, s).texture(1.0, 1.0).nextVertex();
            bufferBuilder.vertex(-s, 100.0, s).texture(0.0, 1.0).nextVertex();
            tessellator.end();
            s = 20.0F;
            this.textureManager.bind(MOON_PHASES_LOCATION);
            int t = this.world.getMoonPhase();
            int u = t % 4;
            int v = t / 4 % 2;
            float w = (u + 0) / 4.0F;
            float x = (v + 0) / 2.0F;
            float y = (u + 1) / 4.0F;
            float z = (v + 1) / 2.0F;
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.vertex(-s, -100.0, s).texture(y, z).nextVertex();
            bufferBuilder.vertex(s, -100.0, s).texture(w, z).nextVertex();
            bufferBuilder.vertex(s, -100.0, -s).texture(w, x).nextVertex();
            bufferBuilder.vertex(-s, -100.0, -s).texture(y, x).nextVertex();
            tessellator.end();
            GlStateManager.disableBoundTexture();
            float ab = this.world.getStarBrightness(f) * r;
            if (ab > 0.0F) {
                GlStateManager.color(ab, ab, ab, ab);
                if (this.useVbo) {
                    this.starsBuffer.bind();
                    GlStateManager.enableClientState(32884);
                    GlStateManager.vertexPointer(3, 5126, 12, 0);
                    this.starsBuffer.draw(7);
                    VertexBuffer.unbind();
                    GlStateManager.disableClientState(32884);
                } else {
                    GlStateManager.callList(this.starsGlList);
                }
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableBlend();
            GlStateManager.enableAlphaFunc();
            GlStateManager.enableFog();
            GlStateManager.popMatrix();
            GlStateManager.disableBoundTexture();
            GlStateManager.color(0.0F, 0.0F, 0.0F);
            double d = this.minecraft.player.getEyePosition(f).y - this.world.getHorizonHeight();
            if (d < 0.0) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(0.0F, 12.0F, 0.0F);
                if (this.useVbo) {
                    this.darkSkyBuffer.bind();
                    GlStateManager.enableClientState(32884);
                    GlStateManager.vertexPointer(3, 5126, 12, 0);
                    this.darkSkyBuffer.draw(7);
                    VertexBuffer.unbind();
                    GlStateManager.disableClientState(32884);
                } else {
                    GlStateManager.callList(this.darkSkyGlList);
                }

                GlStateManager.popMatrix();
            }

            if (this.world.dimension.hasGround()) {
                GlStateManager.color(g * 0.2F + 0.04F, h * 0.2F + 0.04F, i * 0.6F + 0.1F);
            } else {
                GlStateManager.color(g, h, i);
            }

            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, -((float)(d - 16.0)), 0.0F);
            GlStateManager.callList(this.darkSkyGlList);
            GlStateManager.popMatrix();
            GlStateManager.enableBoundTexture();
            GlStateManager.depthMask(true);
        }
    }

    public void renderClouds(float f, double d, double e, double g) {
        if (this.minecraft.world.dimension.isNatural()) {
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
            Vec3d vec3d = this.world.getCloudColor(f);
            int r = (int)Math.floor(l);
            int s = (int)Math.floor(m / 4.0);
            int t = (int)Math.floor(n);
            if (r != this.f_45415337
                || s != this.f_17236356
                || t != this.f_22044643
                || this.minecraft.options.getCloudRenderMode() != this.f_73436308
                || this.f_78495917.squaredDistanceTo(vec3d) > 2.0E-4) {
                this.f_45415337 = r;
                this.f_17236356 = s;
                this.f_22044643 = t;
                this.f_78495917 = vec3d;
                this.f_73436308 = this.minecraft.options.getCloudRenderMode();
                this.f_58898825 = true;
            }

            if (this.f_58898825) {
                this.f_58898825 = false;
                Tessellator tessellator = Tessellator.getInstance();
                BufferBuilder bufferBuilder = tessellator.getBuffer();
                if (this.f_96971178 != null) {
                    this.f_96971178.delete();
                }

                if (this.f_45646533 >= 0) {
                    MemoryTracker.releaseList(this.f_45646533);
                    this.f_45646533 = -1;
                }

                if (this.useVbo) {
                    this.f_96971178 = new VertexBuffer(DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
                    this.renderFancyClouds(bufferBuilder, l, m, n, vec3d);
                    bufferBuilder.end();
                    bufferBuilder.clear();
                    this.f_96971178.upload(bufferBuilder.getBuffer());
                } else {
                    this.f_45646533 = MemoryTracker.getLists(1);
                    GlStateManager.newList(this.f_45646533, 4864);
                    this.renderFancyClouds(bufferBuilder, l, m, n, vec3d);
                    tessellator.end();
                    GlStateManager.endList();
                }
            }

            GlStateManager.disableCull();
            this.textureManager.bind(CLOUDS_LOCATION);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            GlStateManager.pushMatrix();
            GlStateManager.scale(12.0F, 1.0F, 12.0F);
            GlStateManager.translate(-o, p, -q);
            if (this.useVbo && this.f_96971178 != null) {
                this.f_96971178.bind();
                GlStateManager.enableClientState(32884);
                GlStateManager.enableClientState(32888);
                GLX.clientActiveTexture(GLX.GL_TEXTURE0);
                GlStateManager.enableClientState(32886);
                GlStateManager.enableClientState(32885);
                GlStateManager.vertexPointer(3, 5126, 28, 0);
                GlStateManager.texCoordPointer(2, 5126, 28, 12);
                GlStateManager.colorPointer(4, 5121, 28, 20);
                GlStateManager.normalPointer(5120, 28, 24);
                int u = this.f_73436308 == 2 ? 0 : 1;

                for (int v = u; v < 2; v++) {
                    if (v == 0) {
                        GlStateManager.colorMask(false, false, false, false);
                    } else {
                        GlStateManager.colorMask(true, true, true, true);
                    }

                    this.f_96971178.draw(7);
                }

                VertexBuffer.unbind();
                GlStateManager.disableClientState(32884);
                GlStateManager.disableClientState(32888);
                GlStateManager.disableClientState(32886);
                GlStateManager.disableClientState(32885);
            } else if (this.f_45646533 >= 0) {
                int w = this.f_73436308 == 2 ? 0 : 1;

                for (int x = w; x < 2; x++) {
                    if (x == 0) {
                        GlStateManager.colorMask(false, false, false, false);
                    } else {
                        GlStateManager.colorMask(true, true, true, true);
                    }

                    GlStateManager.callList(this.f_45646533);
                }
            }

            GlStateManager.popMatrix();
            GlStateManager.invalidateColorState();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableBlend();
            GlStateManager.enableCull();
        }
    }

    private void renderFancyClouds(BufferBuilder bufferBuilder, double d, double e, double f, Vec3d vec3d) {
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
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL);
        float z = (float)Math.floor(e / 4.0) * 4.0F;
        if (this.f_73436308 == 2) {
            for (int ab = -3; ab <= 4; ab++) {
                for (int bb = -3; bb <= 4; bb++) {
                    float cb = ab * 8;
                    float db = bb * 8;
                    if (z > -5.0F) {
                        bufferBuilder.vertex(cb + 0.0F, z + 0.0F, db + 8.0F)
                            .texture((cb + 0.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                            .color(t, u, v, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .nextVertex();
                        bufferBuilder.vertex(cb + 8.0F, z + 0.0F, db + 8.0F)
                            .texture((cb + 8.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                            .color(t, u, v, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .nextVertex();
                        bufferBuilder.vertex(cb + 8.0F, z + 0.0F, db + 0.0F)
                            .texture((cb + 8.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                            .color(t, u, v, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .nextVertex();
                        bufferBuilder.vertex(cb + 0.0F, z + 0.0F, db + 0.0F)
                            .texture((cb + 0.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                            .color(t, u, v, 0.8F)
                            .normal(0.0F, -1.0F, 0.0F)
                            .nextVertex();
                    }

                    if (z <= 5.0F) {
                        bufferBuilder.vertex(cb + 0.0F, z + 4.0F - 9.765625E-4F, db + 8.0F)
                            .texture((cb + 0.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                            .color(n, o, p, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .nextVertex();
                        bufferBuilder.vertex(cb + 8.0F, z + 4.0F - 9.765625E-4F, db + 8.0F)
                            .texture((cb + 8.0F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                            .color(n, o, p, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .nextVertex();
                        bufferBuilder.vertex(cb + 8.0F, z + 4.0F - 9.765625E-4F, db + 0.0F)
                            .texture((cb + 8.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                            .color(n, o, p, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .nextVertex();
                        bufferBuilder.vertex(cb + 0.0F, z + 4.0F - 9.765625E-4F, db + 0.0F)
                            .texture((cb + 0.0F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                            .color(n, o, p, 0.8F)
                            .normal(0.0F, 1.0F, 0.0F)
                            .nextVertex();
                    }

                    if (ab > -1) {
                        for (int eb = 0; eb < 8; eb++) {
                            bufferBuilder.vertex(cb + eb + 0.0F, z + 0.0F, db + 8.0F)
                                .texture((cb + eb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .nextVertex();
                            bufferBuilder.vertex(cb + eb + 0.0F, z + 4.0F, db + 8.0F)
                                .texture((cb + eb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .nextVertex();
                            bufferBuilder.vertex(cb + eb + 0.0F, z + 4.0F, db + 0.0F)
                                .texture((cb + eb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .nextVertex();
                            bufferBuilder.vertex(cb + eb + 0.0F, z + 0.0F, db + 0.0F)
                                .texture((cb + eb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(-1.0F, 0.0F, 0.0F)
                                .nextVertex();
                        }
                    }

                    if (ab <= 1) {
                        for (int fb = 0; fb < 8; fb++) {
                            bufferBuilder.vertex(cb + fb + 1.0F - 9.765625E-4F, z + 0.0F, db + 8.0F)
                                .texture((cb + fb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .nextVertex();
                            bufferBuilder.vertex(cb + fb + 1.0F - 9.765625E-4F, z + 4.0F, db + 8.0F)
                                .texture((cb + fb + 0.5F) * 0.00390625F + l, (db + 8.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .nextVertex();
                            bufferBuilder.vertex(cb + fb + 1.0F - 9.765625E-4F, z + 4.0F, db + 0.0F)
                                .texture((cb + fb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .nextVertex();
                            bufferBuilder.vertex(cb + fb + 1.0F - 9.765625E-4F, z + 0.0F, db + 0.0F)
                                .texture((cb + fb + 0.5F) * 0.00390625F + l, (db + 0.0F) * 0.00390625F + m)
                                .color(q, r, s, 0.8F)
                                .normal(1.0F, 0.0F, 0.0F)
                                .nextVertex();
                        }
                    }

                    if (bb > -1) {
                        for (int gb = 0; gb < 8; gb++) {
                            bufferBuilder.vertex(cb + 0.0F, z + 4.0F, db + gb + 0.0F)
                                .texture((cb + 0.0F) * 0.00390625F + l, (db + gb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .nextVertex();
                            bufferBuilder.vertex(cb + 8.0F, z + 4.0F, db + gb + 0.0F)
                                .texture((cb + 8.0F) * 0.00390625F + l, (db + gb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .nextVertex();
                            bufferBuilder.vertex(cb + 8.0F, z + 0.0F, db + gb + 0.0F)
                                .texture((cb + 8.0F) * 0.00390625F + l, (db + gb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .nextVertex();
                            bufferBuilder.vertex(cb + 0.0F, z + 0.0F, db + gb + 0.0F)
                                .texture((cb + 0.0F) * 0.00390625F + l, (db + gb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, -1.0F)
                                .nextVertex();
                        }
                    }

                    if (bb <= 1) {
                        for (int hb = 0; hb < 8; hb++) {
                            bufferBuilder.vertex(cb + 0.0F, z + 4.0F, db + hb + 1.0F - 9.765625E-4F)
                                .texture((cb + 0.0F) * 0.00390625F + l, (db + hb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .nextVertex();
                            bufferBuilder.vertex(cb + 8.0F, z + 4.0F, db + hb + 1.0F - 9.765625E-4F)
                                .texture((cb + 8.0F) * 0.00390625F + l, (db + hb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .nextVertex();
                            bufferBuilder.vertex(cb + 8.0F, z + 0.0F, db + hb + 1.0F - 9.765625E-4F)
                                .texture((cb + 8.0F) * 0.00390625F + l, (db + hb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .nextVertex();
                            bufferBuilder.vertex(cb + 0.0F, z + 0.0F, db + hb + 1.0F - 9.765625E-4F)
                                .texture((cb + 0.0F) * 0.00390625F + l, (db + hb + 0.5F) * 0.00390625F + m)
                                .color(w, x, y, 0.8F)
                                .normal(0.0F, 0.0F, 1.0F)
                                .nextVertex();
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
                        .nextVertex();
                    bufferBuilder.vertex(kb + 32, z, lb + 32)
                        .texture((kb + 32) * 0.00390625F + l, (lb + 32) * 0.00390625F + m)
                        .color(n, o, p, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .nextVertex();
                    bufferBuilder.vertex(kb + 32, z, lb + 0)
                        .texture((kb + 32) * 0.00390625F + l, (lb + 0) * 0.00390625F + m)
                        .color(n, o, p, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .nextVertex();
                    bufferBuilder.vertex(kb + 0, z, lb + 0)
                        .texture((kb + 0) * 0.00390625F + l, (lb + 0) * 0.00390625F + m)
                        .color(n, o, p, 0.8F)
                        .normal(0.0F, -1.0F, 0.0F)
                        .nextVertex();
                }
            }
        }
    }

    public void compileChunksUntil(long l) {
        this.viewChanged = this.viewChanged | this.chunkRenderDispatcher.runTasksUntil(l);
        if (!this.dirtyChunks.isEmpty()) {
            Iterator<RenderChunk> iterator = this.dirtyChunks.iterator();

            while (iterator.hasNext()) {
                RenderChunk renderChunk = iterator.next();
                boolean bl;
                if (renderChunk.isDirtyFromPlayer()) {
                    bl = this.chunkRenderDispatcher.rebuildSync(renderChunk);
                } else {
                    bl = this.chunkRenderDispatcher.rebuildAsync(renderChunk);
                }

                if (!bl) {
                    break;
                }

                renderChunk.setNotDirty();
                iterator.remove();
                long m = l - Utils.getTimeNanos();
                if (m < 0L) {
                    break;
                }
            }
        }
    }

    public void renderWorldBorder(Entity entity, float f) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        WorldBorder worldBorder = this.world.getWorldBorder();
        double d = this.minecraft.options.viewDistance * 16;
        if (!(entity.x < worldBorder.getMaxX() - d)
            || !(entity.x > worldBorder.getMinX() + d)
            || !(entity.z < worldBorder.getMaxZ() - d)
            || !(entity.z > worldBorder.getMinZ() + d)) {
            double e = 1.0 - worldBorder.getDistanceFrom(entity) / d;
            e = Math.pow(e, 4.0);
            double g = MathHelper.m_23874002(f, entity.prevX, entity.x);
            double h = MathHelper.m_23874002(f, entity.prevY, entity.y);
            double i = MathHelper.m_23874002(f, entity.prevZ, entity.z);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(
                GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
            );
            this.textureManager.bind(WORLD_BORDER_LOCATION);
            GlStateManager.depthMask(false);
            GlStateManager.pushMatrix();
            int j = worldBorder.getStatus().getColor();
            float k = (j >> 16 & 0xFF) / 255.0F;
            float l = (j >> 8 & 0xFF) / 255.0F;
            float m = (j & 0xFF) / 255.0F;
            GlStateManager.color(k, l, m, (float)e);
            GlStateManager.polygonOffset(-3.0F, -3.0F);
            GlStateManager.enablePolygonOffset();
            GlStateManager.alphaFunc(516, 0.1F);
            GlStateManager.enableAlphaFunc();
            GlStateManager.disableCull();
            float n = (float)(Utils.getTimeMillis() % 3000L) / 3000.0F;
            float o = 0.0F;
            float p = 0.0F;
            float q = 128.0F;
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
            bufferBuilder.offset(-g, -h, -i);
            double r = Math.max(MathHelper.floor(i - d), worldBorder.getMinZ());
            double s = Math.min(MathHelper.ceil(i + d), worldBorder.getMaxZ());
            if (g > worldBorder.getMaxX() - d) {
                float t = 0.0F;

                for (double u = r; u < s; t += 0.5F) {
                    double v = Math.min(1.0, s - u);
                    float w = (float)v * 0.5F;
                    bufferBuilder.vertex(worldBorder.getMaxX(), 256.0, u).texture(n + t, n + 0.0F).nextVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX(), 256.0, u + v).texture(n + w + t, n + 0.0F).nextVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX(), 0.0, u + v).texture(n + w + t, n + 128.0F).nextVertex();
                    bufferBuilder.vertex(worldBorder.getMaxX(), 0.0, u).texture(n + t, n + 128.0F).nextVertex();
                    u++;
                }
            }

            if (g < worldBorder.getMinX() + d) {
                float x = 0.0F;

                for (double y = r; y < s; x += 0.5F) {
                    double z = Math.min(1.0, s - y);
                    float ab = (float)z * 0.5F;
                    bufferBuilder.vertex(worldBorder.getMinX(), 256.0, y).texture(n + x, n + 0.0F).nextVertex();
                    bufferBuilder.vertex(worldBorder.getMinX(), 256.0, y + z).texture(n + ab + x, n + 0.0F).nextVertex();
                    bufferBuilder.vertex(worldBorder.getMinX(), 0.0, y + z).texture(n + ab + x, n + 128.0F).nextVertex();
                    bufferBuilder.vertex(worldBorder.getMinX(), 0.0, y).texture(n + x, n + 128.0F).nextVertex();
                    y++;
                }
            }

            r = Math.max(MathHelper.floor(g - d), worldBorder.getMinX());
            s = Math.min(MathHelper.ceil(g + d), worldBorder.getMaxX());
            if (i > worldBorder.getMaxZ() - d) {
                float bb = 0.0F;

                for (double cb = r; cb < s; bb += 0.5F) {
                    double db = Math.min(1.0, s - cb);
                    float eb = (float)db * 0.5F;
                    bufferBuilder.vertex(cb, 256.0, worldBorder.getMaxZ()).texture(n + bb, n + 0.0F).nextVertex();
                    bufferBuilder.vertex(cb + db, 256.0, worldBorder.getMaxZ()).texture(n + eb + bb, n + 0.0F).nextVertex();
                    bufferBuilder.vertex(cb + db, 0.0, worldBorder.getMaxZ()).texture(n + eb + bb, n + 128.0F).nextVertex();
                    bufferBuilder.vertex(cb, 0.0, worldBorder.getMaxZ()).texture(n + bb, n + 128.0F).nextVertex();
                    cb++;
                }
            }

            if (i < worldBorder.getMinZ() + d) {
                float fb = 0.0F;

                for (double gb = r; gb < s; fb += 0.5F) {
                    double hb = Math.min(1.0, s - gb);
                    float ib = (float)hb * 0.5F;
                    bufferBuilder.vertex(gb, 256.0, worldBorder.getMinZ()).texture(n + fb, n + 0.0F).nextVertex();
                    bufferBuilder.vertex(gb + hb, 256.0, worldBorder.getMinZ()).texture(n + ib + fb, n + 0.0F).nextVertex();
                    bufferBuilder.vertex(gb + hb, 0.0, worldBorder.getMinZ()).texture(n + ib + fb, n + 128.0F).nextVertex();
                    bufferBuilder.vertex(gb, 0.0, worldBorder.getMinZ()).texture(n + fb, n + 128.0F).nextVertex();
                    gb++;
                }
            }

            tessellator.end();
            bufferBuilder.offset(0.0, 0.0, 0.0);
            GlStateManager.enableCull();
            GlStateManager.disableAlphaFunc();
            GlStateManager.polygonOffset(0.0F, 0.0F);
            GlStateManager.disablePolygonOffset();
            GlStateManager.enableAlphaFunc();
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
            GlStateManager.depthMask(true);
        }
    }

    private void setupMiningProgressState() {
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.DST_COLOR, GlStateManager.DestFactor.SRC_COLOR, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
        );
        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 0.5F);
        GlStateManager.polygonOffset(-1.0F, -10.0F);
        GlStateManager.enablePolygonOffset();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.enableAlphaFunc();
        GlStateManager.pushMatrix();
    }

    private void restoreMiningProgressState() {
        GlStateManager.disableAlphaFunc();
        GlStateManager.polygonOffset(0.0F, 0.0F);
        GlStateManager.disablePolygonOffset();
        GlStateManager.enableAlphaFunc();
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
    }

    public void renderMiningProgress(Tessellator tessellator, BufferBuilder bufferBuilder, Entity entity, float f) {
        double d = MathHelper.m_23874002(f, entity.prevX, entity.x);
        double e = MathHelper.m_23874002(f, entity.prevY, entity.y);
        double g = MathHelper.m_23874002(f, entity.prevZ, entity.z);
        if (!this.miningProgress.isEmpty()) {
            this.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
            this.setupMiningProgressState();
            bufferBuilder.begin(7, DefaultVertexFormat.BLOCK);
            bufferBuilder.offset(-d, -e, -g);
            bufferBuilder.uncolored();
            Iterator<BlockMiningProgress> iterator = this.miningProgress.values().iterator();

            while (iterator.hasNext()) {
                BlockMiningProgress blockMiningProgress = iterator.next();
                BlockPos blockPos = blockMiningProgress.getPos();
                Block block = this.world.getBlockState(blockPos).getBlock();
                if (!(block instanceof ChestBlock) && !(block instanceof EnderChestBlock) && !(block instanceof SignBlock) && !(block instanceof BannerBlock)) {
                    double h = blockPos.getX() - d;
                    double i = blockPos.getY() - e;
                    double j = blockPos.getZ() - g;
                    if (h * h + i * i + j * j > 1024.0) {
                        iterator.remove();
                    } else {
                        BlockState blockState = this.world.getBlockState(blockPos);
                        if (!blockState.isAir()) {
                            int k = blockMiningProgress.getProgress();
                            TextureAtlasSprite textureAtlasSprite = this.miningProgressSprites[k];
                            BlockRenderDispatcher blockRenderDispatcher = this.minecraft.getBlockRenderDispatcher();
                            blockRenderDispatcher.renderMiningProgress(blockState, blockPos, textureAtlasSprite, this.world);
                        }
                    }
                }
            }

            tessellator.end();
            bufferBuilder.offset(0.0, 0.0, 0.0);
            this.restoreMiningProgressState();
        }
    }

    public void renderBlockOutline(Entity entity, HitResult hitResult, int i, float f) {
        if (i == 0 && hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)hitResult).getPos();
            BlockState blockState = this.world.getBlockState(blockPos);
            if (!blockState.isAir() && this.world.getWorldBorder().contains(blockPos)) {
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(
                    GlStateManager.SourceFactor.SRC_ALPHA,
                    GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                    GlStateManager.SourceFactor.ONE,
                    GlStateManager.DestFactor.ZERO
                );
                GlStateManager.lineWidth(Math.max(2.5F, this.minecraft.window.getWidth() / 1920.0F * 2.5F));
                GlStateManager.disableBoundTexture();
                GlStateManager.depthMask(false);
                GlStateManager.matrixMode(5889);
                GlStateManager.pushMatrix();
                GlStateManager.scale(1.0F, 1.0F, 0.999F);
                double d = MathHelper.m_23874002(f, entity.prevX, entity.x);
                double e = MathHelper.m_23874002(f, entity.prevY, entity.y);
                double g = MathHelper.m_23874002(f, entity.prevZ, entity.z);
                m_27126209(
                    blockState.getShape(this.world, blockPos, C_76113457.m_90894710(entity)),
                    blockPos.getX() - d,
                    blockPos.getY() - e,
                    blockPos.getZ() - g,
                    0.0F,
                    0.0F,
                    0.0F,
                    0.4F
                );
                GlStateManager.popMatrix();
                GlStateManager.matrixMode(5888);
                GlStateManager.depthMask(true);
                GlStateManager.enableBoundTexture();
                GlStateManager.disableBlend();
            }
        }
    }

    public static void m_50931160(VoxelShape voxelShape, double d, double e, double f, float g, float h, float i, float j) {
        List<Box> list = voxelShape.getBoundingBoxes();
        int k = MathHelper.ceil(list.size() / 3.0);

        for (int l = 0; l < list.size(); l++) {
            Box box = list.get(l);
            float m = (l % k + 1.0F) / k;
            float n = l / k;
            float o = m * (n == 0.0F ? 1 : 0);
            float p = m * (n == 1.0F ? 1 : 0);
            float q = m * (n == 2.0F ? 1 : 0);
            m_27126209(VoxelShapes.block(box.moved(0.0, 0.0, 0.0)), d, e, f, o, p, q, 1.0F);
        }
    }

    public static void m_27126209(VoxelShape voxelShape, double d, double e, double f, float g, float h, float i, float j) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(1, DefaultVertexFormat.POSITION_COLOR);
        voxelShape.forEachEdge((k, l, m, n, o, p) -> {
            bufferBuilder.vertex(k + d, l + e, m + f).color(g, h, i, j).nextVertex();
            bufferBuilder.vertex(n + d, o + e, p + f).color(g, h, i, j).nextVertex();
        });
        tessellator.end();
    }

    public static void renderOutlineShape(Box box, float f, float g, float h, float i) {
        renderOutlineShape(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, f, g, h, i);
    }

    public static void renderOutlineShape(double d, double e, double f, double g, double h, double i, float j, float k, float l, float m) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
        addVerticesForOutlineShape(bufferBuilder, d, e, f, g, h, i, j, k, l, m);
        tessellator.end();
    }

    public static void addVerticesForOutlineShape(
        BufferBuilder bufferBuilder, double d, double e, double f, double g, double h, double i, float j, float k, float l, float m
    ) {
        bufferBuilder.vertex(d, e, f).color(j, k, l, 0.0F).nextVertex();
        bufferBuilder.vertex(d, e, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, e, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, e, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, e, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, e, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, h, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, h, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, h, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, h, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, h, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, h, i).color(j, k, l, 0.0F).nextVertex();
        bufferBuilder.vertex(d, e, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, h, i).color(j, k, l, 0.0F).nextVertex();
        bufferBuilder.vertex(g, e, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, h, f).color(j, k, l, 0.0F).nextVertex();
        bufferBuilder.vertex(g, e, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, e, f).color(j, k, l, 0.0F).nextVertex();
    }

    public static void renderShape(Box box, float f, float g, float h, float i) {
        renderShape(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, f, g, h, i);
    }

    public static void renderShape(double d, double e, double f, double g, double h, double i, float j, float k, float l, float m) {
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);
        addVerticesForShape(bufferBuilder, d, e, f, g, h, i, j, k, l, m);
        tessellator.end();
    }

    public static void addVerticesForShape(
        BufferBuilder bufferBuilder, double d, double e, double f, double g, double h, double i, float j, float k, float l, float m
    ) {
        bufferBuilder.vertex(d, e, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, e, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, e, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, e, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, h, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, h, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, h, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, e, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, h, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, e, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, e, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, e, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, h, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, h, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, h, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, e, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, h, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, e, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, e, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, e, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, e, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, e, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, e, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, h, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, h, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(d, h, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, h, f).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, h, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, h, i).color(j, k, l, m).nextVertex();
        bufferBuilder.vertex(g, h, i).color(j, k, l, m).nextVertex();
    }

    @Override
    public void notifyBlockChanged(BlockView blockView, BlockPos blockPos, BlockState blockState, BlockState blockState2, int i) {
        this.m_22006592(blockPos, (i & 8) != 0);
    }

    private void m_22006592(BlockPos blockPos, boolean bl) {
        for (int i = blockPos.getZ() - 1; i <= blockPos.getZ() + 1; i++) {
            for (int j = blockPos.getX() - 1; j <= blockPos.getX() + 1; j++) {
                for (int k = blockPos.getY() - 1; k <= blockPos.getY() + 1; k++) {
                    this.setDirty(j >> 4, k >> 4, i >> 4, bl);
                }
            }
        }
    }

    @Override
    public void notifyRegionChanged(int i, int j, int k) {
        this.setDirty(i, j, k, false);
    }

    private void setDirty(int i, int j, int k, boolean bl) {
        this.chunkStorage.m_83512283(i, j, k, bl);
    }

    @Override
    public void playGlobalSound(@Nullable SoundEvent soundEvent, BlockPos blockPos) {
        SoundInstance soundInstance = this.playingSongs.get(blockPos);
        if (soundInstance != null) {
            this.minecraft.getSoundManager().stop(soundInstance);
            this.playingSongs.remove(blockPos);
        }

        if (soundEvent != null) {
            MusicDiscItem musicDiscItem = MusicDiscItem.getByName(soundEvent);
            if (musicDiscItem != null) {
                this.minecraft.gui.setRecordPlayingOverlay(musicDiscItem.getDescription().getFormattedString());
            }

            soundInstance = SimpleSoundInstance.of(soundEvent, blockPos.getX(), blockPos.getY(), blockPos.getZ());
            this.playingSongs.put(blockPos, soundInstance);
            this.minecraft.getSoundManager().play(soundInstance);
        }

        this.notifyEntitiesOfRecord(this.world, blockPos, soundEvent != null);
    }

    private void notifyEntitiesOfRecord(World world, BlockPos blockPos, boolean bl) {
        for (LivingEntity livingEntity : world.getEntities(LivingEntity.class, new Box(blockPos).expand(3.0))) {
            livingEntity.setRecordPlayingNearby(blockPos, bl);
        }
    }

    @Override
    public void playSound(
        @Nullable PlayerEntity playerEntity, SoundEvent soundEvent, SoundCategory soundCategory, double d, double e, double f, float g, float h
    ) {
    }

    @Override
    public void playSound(@Nullable PlayerEntity playerEntity, SoundEvent soundEvent, SoundCategory soundCategory, Entity entity, float f, float g) {
    }

    @Override
    public void addParticle(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
        this.addParticle(particleOptions, bl, false, d, e, f, g, h, i);
    }

    @Override
    public void addParticle(ParticleOptions particleOptions, boolean bl, boolean bl2, double d, double e, double f, double g, double h, double i) {
        try {
            this.tryAddParticle(particleOptions, bl, bl2, d, e, f, g, h, i);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Exception while adding particle");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Particle being added");
            crashReportCategory.add("ID", Registry.PARTICLE_TYPE.getKey((ParticleType<? extends ParticleOptions>)particleOptions.getType()));
            crashReportCategory.add("Parameters", particleOptions.writeToString());
            crashReportCategory.add("Position", () -> CrashReportCategory.formatPosition(d, e, f));
            throw new CrashException(crashReport);
        }
    }

    private <T extends ParticleOptions> void addParticle(T particleOptions, double d, double e, double f, double g, double h, double i) {
        this.addParticle(particleOptions, particleOptions.getType().ignoreDistance(), d, e, f, g, h, i);
    }

    @Nullable
    private Particle tryAddParticle(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
        return this.tryAddParticle(particleOptions, bl, false, d, e, f, g, h, i);
    }

    @Nullable
    private Particle tryAddParticle(ParticleOptions particleOptions, boolean bl, boolean bl2, double d, double e, double f, double g, double h, double i) {
        Entity entity = this.minecraft.getCamera();
        if (this.minecraft != null && entity != null && this.minecraft.particleManager != null) {
            int j = this.getParticleStatus(bl2);
            double k = entity.x - d;
            double l = entity.y - e;
            double m = entity.z - f;
            if (bl) {
                return this.minecraft.particleManager.addParticle(particleOptions, d, e, f, g, h, i);
            } else if (k * k + l * l + m * m > 1024.0) {
                return null;
            } else {
                return j > 1 ? null : this.minecraft.particleManager.addParticle(particleOptions, d, e, f, g, h, i);
            }
        } else {
            return null;
        }
    }

    private int getParticleStatus(boolean bl) {
        int i = this.minecraft.options.particles;
        if (bl && i == 2 && this.world.random.nextInt(10) == 0) {
            i = 1;
        }

        if (i == 1 && this.world.random.nextInt(3) == 0) {
            i = 2;
        }

        return i;
    }

    @Override
    public void notifyEntityAdded(Entity entity) {
    }

    @Override
    public void notifyEntityRemoved(Entity entity) {
    }

    public void releaseGlLists() {
    }

    @Override
    public void doGlobalEvent(int i, BlockPos blockPos, int j) {
        switch (i) {
            case 1023:
            case 1028:
            case 1038:
                Entity entity = this.minecraft.getCamera();
                if (entity != null) {
                    double d = blockPos.getX() - entity.x;
                    double e = blockPos.getY() - entity.y;
                    double f = blockPos.getZ() - entity.z;
                    double g = Math.sqrt(d * d + e * e + f * f);
                    double h = entity.x;
                    double k = entity.y;
                    double l = entity.z;
                    if (g > 0.0) {
                        h += d / g * 2.0;
                        k += e / g * 2.0;
                        l += f / g * 2.0;
                    }

                    if (i == 1023) {
                        this.world.playSound(h, k, l, SoundEvents.ENTITY_WITHER_SPAWN, SoundCategory.MOBS, 1.0F, 1.0F, false);
                    } else if (i == 1038) {
                        this.world.playSound(h, k, l, SoundEvents.BLOCK_END_PORTAL_SPAWN, SoundCategory.MOBS, 1.0F, 1.0F, false);
                    } else {
                        this.world.playSound(h, k, l, SoundEvents.ENTITY_ENDERDRAGON_DEATH, SoundCategory.MOBS, 5.0F, 1.0F, false);
                    }
                }
        }
    }

    @Override
    public void doEvent(PlayerEntity playerEntity, int i, BlockPos blockPos, int j) {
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
                this.world.playSound(blockPos, SoundEvents.ENTITY_ENDEREYE_LAUNCH, SoundCategory.ANIMALS, 1.0F, 1.2F, false);
                break;
            case 1004:
                this.world.playSound(blockPos, SoundEvents.ENTITY_FIREWORK_SHOOT, SoundCategory.ANIMALS, 1.0F, 1.2F, false);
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
                if (Item.byId(j) instanceof MusicDiscItem) {
                    this.world.playGlobalSound(blockPos, ((MusicDiscItem)Item.byId(j)).getSound());
                } else {
                    this.world.playGlobalSound(blockPos, null);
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
                        blockPos, SoundEvents.ENTITY_GHAST_WARN, SoundCategory.MOBS, 10.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1016:
                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_GHAST_SHOOT, SoundCategory.MOBS, 10.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1017:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.ENTITY_ENDERDRAGON_SHOOT,
                        SoundCategory.MOBS,
                        10.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1018:
                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.MOBS, 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1019:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.ENTITY_ZOMBIE_ATTACK_DOOR_WOOD,
                        SoundCategory.MOBS,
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
                        SoundCategory.MOBS,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1021:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.ENTITY_ZOMBIE_BREAK_DOOR_WOOD,
                        SoundCategory.MOBS,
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
                        SoundCategory.MOBS,
                        2.0F,
                        (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F,
                        false
                    );
                break;
            case 1024:
                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_WITHER_SHOOT, SoundCategory.MOBS, 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1025:
                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_BAT_TAKEOFF, SoundCategory.ANIMALS, 0.05F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1026:
                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_ZOMBIE_INFECT, SoundCategory.MOBS, 2.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F, false
                    );
                break;
            case 1027:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.ENTITY_ZOMBIE_VILLAGER_CONVERTED,
                        SoundCategory.ANIMALS,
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
                this.minecraft.getSoundManager().play(SimpleSoundInstance.of(SoundEvents.BLOCK_PORTAL_TRAVEL, random.nextFloat() * 0.4F + 0.8F));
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
                this.world.playSound(blockPos, SoundEvents.ENTITY_PHANTOM_BITE, SoundCategory.MOBS, 0.3F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1040:
                this.world
                    .playSound(
                        blockPos,
                        SoundEvents.ENTITY_ZOMBIE_CONVERTED_TO_DROWNED,
                        SoundCategory.ANIMALS,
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
                        SoundCategory.ANIMALS,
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
                ComposterBlock.onCompost(this.world, blockPos, j > 0);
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
                BlockState blockState = Block.deserialize(j);
                if (!blockState.isAir()) {
                    BlockSounds blockSounds = blockState.m_40112543();
                    this.world
                        .playSound(
                            blockPos,
                            blockSounds.getBreaking(),
                            SoundCategory.BLOCKS,
                            (blockSounds.getVolume() + 1.0F) / 2.0F,
                            blockSounds.getPitch() * 0.8F,
                            false
                        );
                }

                this.minecraft.particleManager.addBlockMiningParticles(blockPos, blockState);
                break;
            case 2002:
            case 2007:
                double y = blockPos.getX();
                double z = blockPos.getY();
                double ab = blockPos.getZ();

                for (int bb = 0; bb < 8; bb++) {
                    this.addParticle(
                        new ItemParticleOptions(ParticleTypes.ITEM, new ItemStack(Items.SPLASH_POTION)),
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
                    Particle particle = this.tryAddParticle(
                        particleOptions, particleOptions.getType().ignoreDistance(), y + ib * 0.1, z + 0.3, ab + kb * 0.1, ib, jb, kb
                    );
                    if (particle != null) {
                        float lb = 0.75F + random.nextFloat() * 0.25F;
                        particle.setColor(cb * lb, db * lb, eb * lb);
                        particle.multiplyVelocity((float)gb);
                    }
                }

                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_SPLASH_POTION_BREAK, SoundCategory.ANIMALS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false
                    );
                break;
            case 2003:
                double t = blockPos.getX() + 0.5;
                double u = blockPos.getY();
                double v = blockPos.getZ() + 0.5;

                for (int w = 0; w < 8; w++) {
                    this.addParticle(
                        new ItemParticleOptions(ParticleTypes.ITEM, new ItemStack(Items.ENDER_EYE)),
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
                BoneMealItem.addGrowthParticles(this.world, blockPos, j);
                break;
            case 2006:
                for (int qb = 0; qb < 200; qb++) {
                    float rb = random.nextFloat() * 4.0F;
                    float sb = random.nextFloat() * (float) (Math.PI * 2);
                    double tb = MathHelper.cos(sb) * rb;
                    double ub = 0.01 + random.nextDouble() * 0.5;
                    double vb = MathHelper.sin(sb) * rb;
                    Particle particle2 = this.tryAddParticle(
                        ParticleTypes.DRAGON_BREATH, false, blockPos.getX() + tb * 0.1, blockPos.getY() + 0.3, blockPos.getZ() + vb * 0.1, tb, ub, vb
                    );
                    if (particle2 != null) {
                        particle2.multiplyVelocity(rb);
                    }
                }

                this.world
                    .playSound(
                        blockPos, SoundEvents.ENTITY_ENDERDRAGON_FIREBALL_EXPLODE, SoundCategory.MOBS, 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false
                    );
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
                    .playSound(blockPos, SoundEvents.ENTITY_ENDERDRAGON_GROWL, SoundCategory.MOBS, 64.0F, 0.8F + this.world.random.nextFloat() * 0.3F, false);
        }
    }

    @Override
    public void updateBlockMiningProgress(int i, BlockPos blockPos, int j) {
        if (j >= 0 && j < 10) {
            BlockMiningProgress blockMiningProgress = this.miningProgress.get(i);
            if (blockMiningProgress == null
                || blockMiningProgress.getPos().getX() != blockPos.getX()
                || blockMiningProgress.getPos().getY() != blockPos.getY()
                || blockMiningProgress.getPos().getZ() != blockPos.getZ()) {
                blockMiningProgress = new BlockMiningProgress(i, blockPos);
                this.miningProgress.put(i, blockMiningProgress);
            }

            blockMiningProgress.setProgress(j);
            blockMiningProgress.setLastUpdateTick(this.ticks);
        } else {
            this.miningProgress.remove(i);
        }
    }

    public boolean hasRenderedAllChunks() {
        return this.dirtyChunks.isEmpty() && this.chunkRenderDispatcher.isQueueEmpty();
    }

    public void onViewChanged() {
        this.viewChanged = true;
        this.f_58898825 = true;
    }

    public void updateGlobalBlockEntities(Collection<BlockEntity> collection, Collection<BlockEntity> collection2) {
        synchronized (this.globalBlockEntities) {
            this.globalBlockEntities.removeAll(collection);
            this.globalBlockEntities.addAll(collection2);
        }
    }

    @Environment(EnvType.CLIENT)
    class RenderChunkInfo {
        private final RenderChunk chunk;
        private final Direction sourceDir;
        private byte directions;
        private final int step;

        private RenderChunkInfo(RenderChunk renderChunk, Direction direction, @Nullable int i) {
            this.chunk = renderChunk;
            this.sourceDir = direction;
            this.step = i;
        }

        public void setDirection(byte b, Direction direction) {
            this.directions = (byte)(this.directions | b | 1 << direction.ordinal());
        }

        public boolean hasDirection(Direction direction) {
            return (this.directions & 1 << direction.ordinal()) > 0;
        }
    }
}

