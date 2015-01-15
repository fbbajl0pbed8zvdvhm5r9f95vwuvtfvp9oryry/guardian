package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.SignBlock;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.particle.Particle;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.FrustumCuller;
import net.minecraft.client.render.FrustumData;
import net.minecraft.client.render.FrustumMatrix;
import net.minecraft.client.render.PostChain;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.shaders.ProgramManager;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.vertex.VertexBuffer;
import net.minecraft.client.render.vertex.VertexFormat;
import net.minecraft.client.render.vertex.VertexFormatElement;
import net.minecraft.client.render.vertex.VertexFormatElement__Type;
import net.minecraft.client.render.vertex.VertexFormatElement__Usage;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.resource.Identifier;
import net.minecraft.util.TypeInstanceMultiMap;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vector3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.WorldEventListener;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

@Environment(EnvType.CLIENT)
public class WorldRenderer implements WorldEventListener, ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MOON_PHASES_LOCATION = new Identifier("textures/environment/moon_phases.png");
    private static final Identifier SUN_LOCATION = new Identifier("textures/environment/sun.png");
    private static final Identifier CLOUDS_LOCATION = new Identifier("textures/environment/clouds.png");
    private static final Identifier END_SKY_LOCATION = new Identifier("textures/environment/end_sky.png");
    private static final Identifier WORLD_BORDER_LOCATION = new Identifier("textures/misc/forcefield.png");
    private final Minecraft minecraft;
    private final TextureManager textureManager;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private ClientWorld world;
    private Set dirtyChunks = Sets.newLinkedHashSet();
    private List compiledChunks = Lists.newArrayListWithCapacity(69696);
    private final Set globalBlockEntities = Sets.newHashSet();
    private RenderChunkStorage chunkStorage;
    private int starsGlList = -1;
    private int lightSkyGlList = -1;
    private int darkSkyGlList = -1;
    private VertexFormat skyVertexFormat;
    private VertexBuffer starsBuffer;
    private VertexBuffer lightSkyBuffer;
    private VertexBuffer darkSkyBuffer;
    private int ticks;
    private final Map miningProgress = Maps.newHashMap();
    private final Map playingSongs = Maps.newHashMap();
    private final TextureAtlasSprite[] miningProgressSprites = new TextureAtlasSprite[10];
    private RenderTarget entityOutlineRenderTarget;
    private PostChain entityOutline;
    private double prevCameraX = Double.MIN_VALUE;
    private double prevCameraY = Double.MIN_VALUE;
    private double prevCameraZ = Double.MIN_VALUE;
    private int prevCameraChunkX = Integer.MIN_VALUE;
    private int prevCameraChunkY = Integer.MIN_VALUE;
    private int prevCameraChunkZ = Integer.MIN_VALUE;
    private double cameraX = Double.MIN_VALUE;
    private double cameraY = Double.MIN_VALUE;
    private double cameraZ = Double.MIN_VALUE;
    private double cameraPitch = Double.MIN_VALUE;
    private double cameraYaw = Double.MIN_VALUE;
    private final ChunkRenderDispatcher chunkRenderDispatcher = new ChunkRenderDispatcher();
    private RenderChunkList chunkList;
    private int lastViewDistance = -1;
    private int entityRenderCooldown = 2;
    private int entityCount;
    private int renderedEntityCount;
    private int culledEntityCount;
    private boolean captureFrustum = false;
    private FrustumData capturedFrustum;
    private final Vector4f[] frustumPoints = new Vector4f[8];
    private final Vector3d frustumPos = new Vector3d();
    private boolean useVbo = false;
    RenderChunkFactory chunkFactory;
    private double lastCameraX;
    private double lastCameraY;
    private double lastCameraZ;
    private boolean viewChanged = true;

    public WorldRenderer(Minecraft var1) {
        this.minecraft = var1;
        this.entityRenderDispatcher = var1.getEntityRenderDispatcher();
        this.textureManager = var1.getTextureManager();
        this.textureManager.bind(WORLD_BORDER_LOCATION);
        GL11.glTexParameteri(3553, 10242, 10497);
        GL11.glTexParameteri(3553, 10243, 10497);
        GlStateManager.bindTexture(0);
        this.reloadMiningProgressTextures();
        this.useVbo = GLX.useVbo();
        if (this.useVbo) {
            this.chunkList = new VboRenderChunkList();
            this.chunkFactory = new VboRenderChunkFactory();
        } else {
            this.chunkList = new GlListRenderChunkList();
            this.chunkFactory = new GlListRenderChunkFactory();
        }

        this.skyVertexFormat = new VertexFormat();
        this.skyVertexFormat.add(new VertexFormatElement(0, VertexFormatElement__Type.FLOAT, VertexFormatElement__Usage.POSITION, 3));
        this.renderStars();
        this.renderLightSky();
        this.renderDarkSky();
    }

    @Override
    public void reload(ResourceManager var1) {
        this.reloadMiningProgressTextures();
    }

    private void reloadMiningProgressTextures() {
        TextureAtlas var1 = this.minecraft.getBlocksAtlas();

        for (int var2 = 0; var2 < this.miningProgressSprites.length; var2++) {
            this.miningProgressSprites[var2] = var1.getSprite("minecraft:blocks/destroy_stage_" + var2);
        }
    }

    public void loadEntityOutline() {
        if (GLX.usePostProcess) {
            if (ProgramManager.getInstance() == null) {
                ProgramManager.createInstance();
            }

            Identifier var1 = new Identifier("shaders/post/entity_outline.json");

            try {
                this.entityOutline = new PostChain(
                    this.minecraft.getTextureManager(), this.minecraft.getResourceManager(), this.minecraft.getRenderTarget(), var1
                );
                this.entityOutline.resize(this.minecraft.width, this.minecraft.height);
                this.entityOutlineRenderTarget = this.entityOutline.getTempTarget("final");
            } catch (IOException var3) {
                LOGGER.warn("Failed to load shader: " + var1, var3);
                this.entityOutline = null;
                this.entityOutlineRenderTarget = null;
            } catch (JsonSyntaxException var4) {
                LOGGER.warn("Failed to load shader: " + var1, var4);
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
            GlStateManager.blendFuncSeparate(770, 771, 0, 1);
            this.entityOutlineRenderTarget.draw(this.minecraft.width, this.minecraft.height, false);
            GlStateManager.disableBlend();
        }
    }

    protected boolean shouldRenderEntityOutlines() {
        return this.entityOutlineRenderTarget != null
            && this.entityOutline != null
            && this.minecraft.player != null
            && this.minecraft.player.isSpectator()
            && this.minecraft.options.spectatorOutlinesKey.isPressed();
    }

    private void renderDarkSky() {
        Tesselator var1 = Tesselator.getInstance();
        BufferBuilder var2 = var1.getBuffer();
        if (this.darkSkyBuffer != null) {
            this.darkSkyBuffer.delete();
        }

        if (this.darkSkyGlList >= 0) {
            MemoryTracker.releaseList(this.darkSkyGlList);
            this.darkSkyGlList = -1;
        }

        if (this.useVbo) {
            this.darkSkyBuffer = new VertexBuffer(this.skyVertexFormat);
            this.renderSkyHemisphere(var2, -16.0F, true);
            var2.end();
            var2.clear();
            this.darkSkyBuffer.upload(var2.getBuffer());
        } else {
            this.darkSkyGlList = MemoryTracker.getLists(1);
            GL11.glNewList(this.darkSkyGlList, 4864);
            this.renderSkyHemisphere(var2, -16.0F, true);
            var1.end();
            GL11.glEndList();
        }
    }

    private void renderLightSky() {
        Tesselator var1 = Tesselator.getInstance();
        BufferBuilder var2 = var1.getBuffer();
        if (this.lightSkyBuffer != null) {
            this.lightSkyBuffer.delete();
        }

        if (this.lightSkyGlList >= 0) {
            MemoryTracker.releaseList(this.lightSkyGlList);
            this.lightSkyGlList = -1;
        }

        if (this.useVbo) {
            this.lightSkyBuffer = new VertexBuffer(this.skyVertexFormat);
            this.renderSkyHemisphere(var2, 16.0F, false);
            var2.end();
            var2.clear();
            this.lightSkyBuffer.upload(var2.getBuffer());
        } else {
            this.lightSkyGlList = MemoryTracker.getLists(1);
            GL11.glNewList(this.lightSkyGlList, 4864);
            this.renderSkyHemisphere(var2, 16.0F, false);
            var1.end();
            GL11.glEndList();
        }
    }

    private void renderSkyHemisphere(BufferBuilder var1, float var2, boolean var3) {
        byte var4 = 64;
        byte var5 = 6;
        var1.begin();

        for (short var6 = -384; var6 <= 384; var6 += 64) {
            for (short var7 = -384; var7 <= 384; var7 += 64) {
                float var8 = var6;
                float var9 = var6 + 64;
                if (var3) {
                    var9 = var6;
                    var8 = var6 + 64;
                }

                var1.vertex(var8, var2, var7);
                var1.vertex(var9, var2, var7);
                var1.vertex(var9, var2, var7 + 64);
                var1.vertex(var8, var2, var7 + 64);
            }
        }
    }

    private void renderStars() {
        Tesselator var1 = Tesselator.getInstance();
        BufferBuilder var2 = var1.getBuffer();
        if (this.starsBuffer != null) {
            this.starsBuffer.delete();
        }

        if (this.starsGlList >= 0) {
            MemoryTracker.releaseList(this.starsGlList);
            this.starsGlList = -1;
        }

        if (this.useVbo) {
            this.starsBuffer = new VertexBuffer(this.skyVertexFormat);
            this.renderStars(var2);
            var2.end();
            var2.clear();
            this.starsBuffer.upload(var2.getBuffer());
        } else {
            this.starsGlList = MemoryTracker.getLists(1);
            GlStateManager.pushMatrix();
            GL11.glNewList(this.starsGlList, 4864);
            this.renderStars(var2);
            var1.end();
            GL11.glEndList();
            GlStateManager.popMatrix();
        }
    }

    private void renderStars(BufferBuilder var1) {
        Random var2 = new Random(10842L);
        var1.begin();

        for (int var3 = 0; var3 < 1500; var3++) {
            double var4 = var2.nextFloat() * 2.0F - 1.0F;
            double var6 = var2.nextFloat() * 2.0F - 1.0F;
            double var8 = var2.nextFloat() * 2.0F - 1.0F;
            double var10 = 0.15F + var2.nextFloat() * 0.1F;
            double var12 = var4 * var4 + var6 * var6 + var8 * var8;
            if (var12 < 1.0 && var12 > 0.01) {
                var12 = 1.0 / Math.sqrt(var12);
                var4 *= var12;
                var6 *= var12;
                var8 *= var12;
                double var14 = var4 * 100.0;
                double var16 = var6 * 100.0;
                double var18 = var8 * 100.0;
                double var20 = Math.atan2(var4, var8);
                double var22 = Math.sin(var20);
                double var24 = Math.cos(var20);
                double var26 = Math.atan2(Math.sqrt(var4 * var4 + var8 * var8), var6);
                double var28 = Math.sin(var26);
                double var30 = Math.cos(var26);
                double var32 = var2.nextDouble() * Math.PI * 2.0;
                double var34 = Math.sin(var32);
                double var36 = Math.cos(var32);

                for (int var38 = 0; var38 < 4; var38++) {
                    double var39 = 0.0;
                    double var41 = ((var38 & 2) - 1) * var10;
                    double var43 = ((var38 + 1 & 2) - 1) * var10;
                    double var45 = 0.0;
                    double var47 = var41 * var36 - var43 * var34;
                    double var49 = var43 * var36 + var41 * var34;
                    double var51 = var49;
                    double var53 = var47 * var28 + 0.0 * var30;
                    double var55 = 0.0 * var28 - var47 * var30;
                    double var57 = var55 * var22 - var51 * var24;
                    double var59 = var53;
                    double var61 = var51 * var22 + var55 * var24;
                    var1.vertex(var14 + var57, var16 + var59, var18 + var61);
                }
            }
        }
    }

    public void setWorld(ClientWorld var1) {
        if (this.world != null) {
            this.world.removeEventListener(this);
        }

        this.prevCameraX = Double.MIN_VALUE;
        this.prevCameraY = Double.MIN_VALUE;
        this.prevCameraZ = Double.MIN_VALUE;
        this.prevCameraChunkX = Integer.MIN_VALUE;
        this.prevCameraChunkY = Integer.MIN_VALUE;
        this.prevCameraChunkZ = Integer.MIN_VALUE;
        this.entityRenderDispatcher.setWorld(var1);
        this.world = var1;
        if (var1 != null) {
            var1.addEventListener(this);
            this.reload();
        }
    }

    public void reload() {
        if (this.world != null) {
            this.viewChanged = true;
            Blocks.LEAVES.setCulling(this.minecraft.options.fancyGraphics);
            Blocks.LEAVES2.setCulling(this.minecraft.options.fancyGraphics);
            this.lastViewDistance = this.minecraft.options.viewDistance;
            boolean var1 = this.useVbo;
            this.useVbo = GLX.useVbo();
            if (var1 && !this.useVbo) {
                this.chunkList = new GlListRenderChunkList();
                this.chunkFactory = new GlListRenderChunkFactory();
            } else if (!var1 && this.useVbo) {
                this.chunkList = new VboRenderChunkList();
                this.chunkFactory = new VboRenderChunkFactory();
            }

            if (var1 != this.useVbo) {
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
                Entity var5 = this.minecraft.getCamera();
                if (var5 != null) {
                    this.chunkStorage.updateCameraPos(var5.x, var5.z);
                }
            }

            this.entityRenderCooldown = 2;
        }
    }

    protected void resetDirtyChunks() {
        this.dirtyChunks.clear();
        this.chunkRenderDispatcher.runTasks();
    }

    public void onResolutionChanged(int var1, int var2) {
        if (GLX.usePostProcess) {
            if (this.entityOutline != null) {
                this.entityOutline.resize(var1, var2);
            }
        }
    }

    public void renderEntities(Entity var1, Culler var2, float var3) {
        if (this.entityRenderCooldown > 0) {
            this.entityRenderCooldown--;
        } else {
            double var4 = var1.lastX + (var1.x - var1.lastX) * var3;
            double var6 = var1.lastY + (var1.y - var1.lastY) * var3;
            double var8 = var1.lastZ + (var1.z - var1.lastZ) * var3;
            this.world.profiler.push("prepare");
            BlockEntityRenderDispatcher.INSTANCE
                .prepare(this.world, this.minecraft.getTextureManager(), this.minecraft.textRenderer, this.minecraft.getCamera(), var3);
            this.entityRenderDispatcher
                .prepare(this.world, this.minecraft.textRenderer, this.minecraft.getCamera(), this.minecraft.targetEntity, this.minecraft.options, var3);
            this.entityCount = 0;
            this.renderedEntityCount = 0;
            this.culledEntityCount = 0;
            Entity var10 = this.minecraft.getCamera();
            double var11 = var10.prevX + (var10.x - var10.prevX) * var3;
            double var13 = var10.prevY + (var10.y - var10.prevY) * var3;
            double var15 = var10.prevZ + (var10.z - var10.prevZ) * var3;
            BlockEntityRenderDispatcher.offsetX = var11;
            BlockEntityRenderDispatcher.offsetY = var13;
            BlockEntityRenderDispatcher.offsetZ = var15;
            this.entityRenderDispatcher.setCameraPos(var11, var13, var15);
            this.minecraft.gameRenderer.enableLightMap();
            this.world.profiler.swap("global");
            List var17 = this.world.getEntities();
            this.entityCount = var17.size();

            for (int var18 = 0; var18 < this.world.globalEntities.size(); var18++) {
                Entity var19 = (Entity)this.world.globalEntities.get(var18);
                this.renderedEntityCount++;
                if (var19.shouldRender(var4, var6, var8)) {
                    this.entityRenderDispatcher.render(var19, var3);
                }
            }

            if (this.shouldRenderEntityOutlines()) {
                GlStateManager.depthFunc(519);
                GlStateManager.disableFog();
                this.entityOutlineRenderTarget.clear();
                this.entityOutlineRenderTarget.bindWrite(false);
                this.world.profiler.swap("entityOutlines");
                Lighting.turnOff();
                this.entityRenderDispatcher.setSolidRender(true);

                for (int var28 = 0; var28 < var17.size(); var28++) {
                    Entity var33 = (Entity)var17.get(var28);
                    boolean var20 = this.minecraft.getCamera() instanceof LivingEntity && ((LivingEntity)this.minecraft.getCamera()).isSleeping();
                    boolean var21 = var33.shouldRender(var4, var6, var8)
                        && (var33.ignoreCameraFrustum || var2.isVisible(var33.getShape()) || var33.rider == this.minecraft.player)
                        && var33 instanceof PlayerEntity;
                    if ((var33 != this.minecraft.getCamera() || this.minecraft.options.perspective != 0 || var20) && var21) {
                        this.entityRenderDispatcher.render(var33, var3);
                    }
                }

                this.entityRenderDispatcher.setSolidRender(false);
                Lighting.turnOn();
                GlStateManager.depthMask(false);
                this.entityOutline.process(var3);
                GlStateManager.enableLighting();
                GlStateManager.depthMask(true);
                this.minecraft.getRenderTarget().bindWrite(false);
                GlStateManager.enableFog();
                GlStateManager.enableBlend();
                GlStateManager.enableColorMaterial();
                GlStateManager.depthFunc(515);
                GlStateManager.enableDepthTest();
                GlStateManager.enableAlphaTest();
            }

            this.world.profiler.swap("entities");

            for (WorldRenderer__RenderChunkInfo var34 : this.compiledChunks) {
                WorldChunk var38 = this.world.getChunk(var34.chunk.getOrigin());
                TypeInstanceMultiMap var42 = var38.getEntities()[var34.chunk.getOrigin().getY() / 16];
                if (!var42.isEmpty()) {
                    for (Entity var23 : var42) {
                        boolean var24 = this.entityRenderDispatcher.shouldRender(var23, var2, var4, var6, var8) || var23.rider == this.minecraft.player;
                        if (var24) {
                            boolean var25 = this.minecraft.getCamera() instanceof LivingEntity
                                ? ((LivingEntity)this.minecraft.getCamera()).isSleeping()
                                : false;
                            if (var23 == this.minecraft.getCamera() && this.minecraft.options.perspective == 0 && !var25
                                || var23.y >= 0.0 && var23.y < 256.0 && !this.world.isChunkLoaded(new BlockPos(var23))) {
                                continue;
                            }

                            this.renderedEntityCount++;
                            this.entityRenderDispatcher.render(var23, var3);
                        }

                        if (!var24 && var23 instanceof WitherSkullEntity) {
                            this.minecraft.getEntityRenderDispatcher().renderNameTag(var23, var3);
                        }
                    }
                }
            }

            this.world.profiler.swap("blockentities");
            Lighting.turnOn();

            for (WorldRenderer__RenderChunkInfo var35 : this.compiledChunks) {
                List var39 = var35.chunk.getCompiledChunk().getRenderableBlockEntities();
                if (!var39.isEmpty()) {
                    for (BlockEntity var45 : var39) {
                        BlockEntityRenderDispatcher.INSTANCE.render(var45, var3, -1);
                    }
                }
            }

            synchronized (this.globalBlockEntities) {
                for (BlockEntity var40 : this.globalBlockEntities) {
                    BlockEntityRenderDispatcher.INSTANCE.render(var40, var3, -1);
                }
            }

            this.setupMiningProgressState();

            for (BlockMiningProgress var37 : this.miningProgress.values()) {
                BlockPos var41 = var37.getPos();
                BlockEntity var44 = this.world.getBlockEntity(var41);
                if (var44 instanceof ChestBlockEntity) {
                    ChestBlockEntity var46 = (ChestBlockEntity)var44;
                    if (var46.westNeighbor != null) {
                        var41 = var41.offset(Direction.WEST);
                        var44 = this.world.getBlockEntity(var41);
                    } else if (var46.northNeighbor != null) {
                        var41 = var41.offset(Direction.NORTH);
                        var44 = this.world.getBlockEntity(var41);
                    }
                }

                Block var47 = this.world.getBlockState(var41).getBlock();
                if (var44 != null
                    && (var47 instanceof ChestBlock || var47 instanceof EnderChestBlock || var47 instanceof SignBlock || var47 instanceof SkullBlock)) {
                    BlockEntityRenderDispatcher.INSTANCE.render(var44, var3, var37.getProgress());
                }
            }

            this.restoreMiningProgressState();
            this.minecraft.gameRenderer.disableLightMap();
            this.minecraft.profiler.pop();
        }
    }

    public String getChunkDebugInfo() {
        int var1 = this.chunkStorage.chunks.length;
        int var2 = 0;

        for (WorldRenderer__RenderChunkInfo var4 : this.compiledChunks) {
            CompiledChunk var5 = var4.chunk.compiled;
            if (var5 != CompiledChunk.UNCOMPILED && !var5.isEmpty()) {
                var2++;
            }
        }

        return String.format(
            "C: %d/%d %sD: %d, %s", var2, var1, this.minecraft.smartCull ? "(s) " : "", this.lastViewDistance, this.chunkRenderDispatcher.getChunkDebugInfo()
        );
    }

    public String getEntityDebugInfo() {
        return "E: "
            + this.renderedEntityCount
            + "/"
            + this.entityCount
            + ", B: "
            + this.culledEntityCount
            + ", I: "
            + (this.entityCount - this.culledEntityCount - this.renderedEntityCount);
    }

    public void setupRender(Entity var1, double var2, Culler var4, int var5, boolean var6) {
        if (this.minecraft.options.viewDistance != this.lastViewDistance) {
            this.reload();
        }

        this.world.profiler.push("camera");
        double var7 = var1.x - this.prevCameraX;
        double var9 = var1.y - this.prevCameraY;
        double var11 = var1.z - this.prevCameraZ;
        if (this.prevCameraChunkX != var1.chunkX
            || this.prevCameraChunkY != var1.chunkY
            || this.prevCameraChunkZ != var1.chunkZ
            || var7 * var7 + var9 * var9 + var11 * var11 > 16.0) {
            this.prevCameraX = var1.x;
            this.prevCameraY = var1.y;
            this.prevCameraZ = var1.z;
            this.prevCameraChunkX = var1.chunkX;
            this.prevCameraChunkY = var1.chunkY;
            this.prevCameraChunkZ = var1.chunkZ;
            this.chunkStorage.updateCameraPos(var1.x, var1.z);
        }

        this.world.profiler.swap("renderlistcamera");
        double var13 = var1.prevX + (var1.x - var1.prevX) * var2;
        double var15 = var1.prevY + (var1.y - var1.prevY) * var2;
        double var17 = var1.prevZ + (var1.z - var1.prevZ) * var2;
        this.chunkList.setCameraPos(var13, var15, var17);
        this.world.profiler.swap("cull");
        if (this.capturedFrustum != null) {
            FrustumCuller var19 = new FrustumCuller(this.capturedFrustum);
            var19.prepare(this.frustumPos.x, this.frustumPos.y, this.frustumPos.z);
            var4 = var19;
        }

        this.minecraft.profiler.swap("culling");
        BlockPos var35 = new BlockPos(var13, var15 + var1.getEyeHeight(), var17);
        RenderChunk var20 = this.chunkStorage.getChunk(var35);
        BlockPos var21 = new BlockPos(MathHelper.floor(var13 / 16.0) * 16, MathHelper.floor(var15 / 16.0) * 16, MathHelper.floor(var17 / 16.0) * 16);
        this.viewChanged = this.viewChanged
            || !this.dirtyChunks.isEmpty()
            || var1.x != this.cameraX
            || var1.y != this.cameraY
            || var1.z != this.cameraZ
            || var1.pitch != this.cameraPitch
            || var1.yaw != this.cameraYaw;
        this.cameraX = var1.x;
        this.cameraY = var1.y;
        this.cameraZ = var1.z;
        this.cameraPitch = var1.pitch;
        this.cameraYaw = var1.yaw;
        boolean var22 = this.capturedFrustum != null;
        if (!var22 && this.viewChanged) {
            this.viewChanged = false;
            this.compiledChunks = Lists.newArrayList();
            LinkedList var23 = Lists.newLinkedList();
            boolean var24 = this.minecraft.smartCull;
            if (var20 != null) {
                boolean var38 = false;
                WorldRenderer__RenderChunkInfo var41 = new WorldRenderer__RenderChunkInfo(this, var20, null, 0, null);
                Set var44 = this.getOpenChunkFaces(var35);
                if (!var44.isEmpty() && var44.size() == 1) {
                    Vector3f var46 = this.getLookVector(var1, var2);
                    Direction var29 = Direction.getNearest(var46.x, var46.y, var46.z).getOpposite();
                    var44.remove(var29);
                }

                if (var44.isEmpty()) {
                    var38 = true;
                }

                if (var38 && !var6) {
                    this.compiledChunks.add(var41);
                } else {
                    if (var6 && this.world.getBlockState(var35).getBlock().isSolidRender()) {
                        var24 = false;
                    }

                    var20.setFrame(var5);
                    var23.add(var41);
                }
            } else {
                int var25 = var35.getY() > 0 ? 248 : 8;

                for (int var26 = -this.lastViewDistance; var26 <= this.lastViewDistance; var26++) {
                    for (int var27 = -this.lastViewDistance; var27 <= this.lastViewDistance; var27++) {
                        RenderChunk var28 = this.chunkStorage.getChunk(new BlockPos((var26 << 4) + 8, var25, (var27 << 4) + 8));
                        if (var28 != null && var4.isVisible(var28.bounds)) {
                            var28.setFrame(var5);
                            var23.add(new WorldRenderer__RenderChunkInfo(this, var28, null, 0, null));
                        }
                    }
                }
            }

            while (!var23.isEmpty()) {
                WorldRenderer__RenderChunkInfo var39 = (WorldRenderer__RenderChunkInfo)var23.poll();
                RenderChunk var42 = var39.chunk;
                Direction var45 = var39.sourceDir;
                BlockPos var47 = var42.getOrigin();
                this.compiledChunks.add(var39);

                for (Direction var32 : Direction.values()) {
                    RenderChunk var33 = this.getNeighborChunk(var35, var42, var32);
                    if ((!var24 || !var39.culling.contains(var32.getOpposite()))
                        && (!var24 || var45 == null || var42.getCompiledChunk().isVisible(var45.getOpposite(), var32))
                        && var33 != null
                        && var33.setFrame(var5)
                        && var4.isVisible(var33.bounds)) {
                        WorldRenderer__RenderChunkInfo var34 = new WorldRenderer__RenderChunkInfo(this, var33, var32, var39.step + 1, null);
                        var34.culling.addAll(var39.culling);
                        var34.culling.add(var32);
                        var23.add(var34);
                    }
                }
            }
        }

        if (this.captureFrustum) {
            this.captureFrustum(var13, var15, var17);
            this.captureFrustum = false;
        }

        this.chunkRenderDispatcher.clear();
        Set var36 = this.dirtyChunks;
        this.dirtyChunks = Sets.newLinkedHashSet();

        for (WorldRenderer__RenderChunkInfo var40 : this.compiledChunks) {
            RenderChunk var43 = var40.chunk;
            if (var43.isDirty() || var36.contains(var43)) {
                this.viewChanged = true;
                if (this.isNear(var21, var40.chunk)) {
                    this.minecraft.profiler.push("build near");
                    this.chunkRenderDispatcher.rebuildSync(var43);
                    var43.setDirty(false);
                    this.minecraft.profiler.pop();
                } else {
                    this.dirtyChunks.add(var43);
                }
            }
        }

        this.dirtyChunks.addAll(var36);
        this.minecraft.profiler.pop();
    }

    private boolean isNear(BlockPos var1, RenderChunk var2) {
        BlockPos var3 = var2.getOrigin();
        if (MathHelper.abs(var1.getX() - var3.getX()) > 16) {
            return false;
        } else {
            return MathHelper.abs(var1.getY() - var3.getY()) > 16 ? false : MathHelper.abs(var1.getZ() - var3.getZ()) <= 16;
        }
    }

    private Set getOpenChunkFaces(BlockPos var1) {
        ChunkOcclusionGraph var2 = new ChunkOcclusionGraph();
        BlockPos var3 = new BlockPos(var1.getX() >> 4 << 4, var1.getY() >> 4 << 4, var1.getZ() >> 4 << 4);
        WorldChunk var4 = this.world.getChunk(var3);

        for (BlockPos__Mutable var6 : BlockPos.iterateRegionMutable(var3, var3.add(15, 15, 15))) {
            if (var4.getBlock(var6).isSolidRender()) {
                var2.close(var6);
            }
        }

        return var2.getFaces(var1);
    }

    private RenderChunk getNeighborChunk(BlockPos var1, RenderChunk var2, Direction var3) {
        BlockPos var4 = var2.getRelativeOrigin(var3);
        if (MathHelper.abs(var1.getX() - var4.getX()) > this.lastViewDistance * 16) {
            return null;
        } else if (var4.getY() < 0 || var4.getY() >= 256) {
            return null;
        } else {
            return MathHelper.abs(var1.getZ() - var4.getZ()) > this.lastViewDistance * 16 ? null : this.chunkStorage.getChunk(var4);
        }
    }

    private void captureFrustum(double var1, double var3, double var5) {
        this.capturedFrustum = new Frustum();
        ((Frustum)this.capturedFrustum).compute();
        FrustumMatrix var7 = new FrustumMatrix(this.capturedFrustum.modelMatrix);
        var7.transpose();
        FrustumMatrix var8 = new FrustumMatrix(this.capturedFrustum.projectionMatrix);
        var8.transpose();
        FrustumMatrix var9 = new FrustumMatrix();
        FrustumMatrix.mul(var8, var7, var9);
        var9.invert();
        this.frustumPos.x = var1;
        this.frustumPos.y = var3;
        this.frustumPos.z = var5;
        this.frustumPoints[0] = new Vector4f(-1.0F, -1.0F, -1.0F, 1.0F);
        this.frustumPoints[1] = new Vector4f(1.0F, -1.0F, -1.0F, 1.0F);
        this.frustumPoints[2] = new Vector4f(1.0F, 1.0F, -1.0F, 1.0F);
        this.frustumPoints[3] = new Vector4f(-1.0F, 1.0F, -1.0F, 1.0F);
        this.frustumPoints[4] = new Vector4f(-1.0F, -1.0F, 1.0F, 1.0F);
        this.frustumPoints[5] = new Vector4f(1.0F, -1.0F, 1.0F, 1.0F);
        this.frustumPoints[6] = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.frustumPoints[7] = new Vector4f(-1.0F, 1.0F, 1.0F, 1.0F);

        for (int var10 = 0; var10 < 8; var10++) {
            FrustumMatrix.transform(var9, this.frustumPoints[var10], this.frustumPoints[var10]);
            this.frustumPoints[var10].x = this.frustumPoints[var10].x / this.frustumPoints[var10].w;
            this.frustumPoints[var10].y = this.frustumPoints[var10].y / this.frustumPoints[var10].w;
            this.frustumPoints[var10].z = this.frustumPoints[var10].z / this.frustumPoints[var10].w;
            this.frustumPoints[var10].w = 1.0F;
        }
    }

    protected Vector3f getLookVector(Entity var1, double var2) {
        float var4 = (float)(var1.lastPitch + (var1.pitch - var1.lastPitch) * var2);
        float var5 = (float)(var1.lastYaw + (var1.yaw - var1.lastYaw) * var2);
        if (Minecraft.getInstance().options.perspective == 2) {
            var4 += 180.0F;
        }

        float var6 = MathHelper.cos(-var5 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var7 = MathHelper.sin(-var5 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var8 = -MathHelper.cos(-var4 * (float) (Math.PI / 180.0));
        float var9 = MathHelper.sin(-var4 * (float) (Math.PI / 180.0));
        return new Vector3f(var7 * var8, var9, var6 * var8);
    }

    public int render(BlockLayer var1, double var2, int var4, Entity var5) {
        Lighting.turnOff();
        if (var1 == BlockLayer.TRANSLUCENT) {
            this.minecraft.profiler.push("translucent_sort");
            double var6 = var5.x - this.lastCameraX;
            double var8 = var5.y - this.lastCameraY;
            double var10 = var5.z - this.lastCameraZ;
            if (var6 * var6 + var8 * var8 + var10 * var10 > 1.0) {
                this.lastCameraX = var5.x;
                this.lastCameraY = var5.y;
                this.lastCameraZ = var5.z;
                int var12 = 0;

                for (WorldRenderer__RenderChunkInfo var14 : this.compiledChunks) {
                    if (var14.chunk.compiled.hasLayer(var1) && var12++ < 15) {
                        this.chunkRenderDispatcher.resortTransparency(var14.chunk);
                    }
                }
            }

            this.minecraft.profiler.pop();
        }

        this.minecraft.profiler.push("filterempty");
        int var15 = 0;
        boolean var7 = var1 == BlockLayer.TRANSLUCENT;
        int var16 = var7 ? this.compiledChunks.size() - 1 : 0;
        int var9 = var7 ? -1 : this.compiledChunks.size();
        int var17 = var7 ? -1 : 1;

        for (int var11 = var16; var11 != var9; var11 += var17) {
            RenderChunk var18 = ((WorldRenderer__RenderChunkInfo)this.compiledChunks.get(var11)).chunk;
            if (!var18.getCompiledChunk().hasBlock(var1)) {
                var15++;
                this.chunkList.add(var18, var1);
            }
        }

        this.minecraft.profiler.swap("render_" + var1);
        this.renderLastChunks(var1);
        this.minecraft.profiler.pop();
        return var15;
    }

    private void renderLastChunks(BlockLayer var1) {
        this.minecraft.gameRenderer.enableLightMap();
        if (GLX.useVbo()) {
            GL11.glEnableClientState(32884);
            GLX.clientActiveTexture(GLX.GL_TEXTURE0);
            GL11.glEnableClientState(32888);
            GLX.clientActiveTexture(GLX.GL_TEXTURE1);
            GL11.glEnableClientState(32888);
            GLX.clientActiveTexture(GLX.GL_TEXTURE0);
            GL11.glEnableClientState(32886);
        }

        this.chunkList.render(var1);
        if (GLX.useVbo()) {
            for (VertexFormatElement var4 : DefaultVertexFormat.BLOCK.getElements()) {
                VertexFormatElement__Usage var5 = var4.getUsage();
                int var6 = var4.getIndex();
                switch (var5) {
                    case POSITION:
                        GL11.glDisableClientState(32884);
                        break;
                    case UV:
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0 + var6);
                        GL11.glDisableClientState(32888);
                        GLX.clientActiveTexture(GLX.GL_TEXTURE0);
                        break;
                    case COLOR:
                        GL11.glDisableClientState(32886);
                        GlStateManager.clearColor();
                }
            }
        }

        this.minecraft.gameRenderer.disableLightMap();
    }

    private void updateMiningProgress(Iterator var1) {
        while (var1.hasNext()) {
            BlockMiningProgress var2 = (BlockMiningProgress)var1.next();
            int var3 = var2.getLastUpdateTick();
            if (this.ticks - var3 > 400) {
                var1.remove();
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
        GlStateManager.disableAlphaTest();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        Lighting.turnOff();
        GlStateManager.depthMask(false);
        this.textureManager.bind(END_SKY_LOCATION);
        Tesselator var1 = Tesselator.getInstance();
        BufferBuilder var2 = var1.getBuffer();

        for (int var3 = 0; var3 < 6; var3++) {
            GlStateManager.pushMatrix();
            if (var3 == 1) {
                GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var3 == 2) {
                GlStateManager.rotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var3 == 3) {
                GlStateManager.rotatef(180.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var3 == 4) {
                GlStateManager.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
            }

            if (var3 == 5) {
                GlStateManager.rotatef(-90.0F, 0.0F, 0.0F, 1.0F);
            }

            var2.begin();
            var2.color(2631720);
            var2.vertex(-100.0, -100.0, -100.0, 0.0, 0.0);
            var2.vertex(-100.0, -100.0, 100.0, 0.0, 16.0);
            var2.vertex(100.0, -100.0, 100.0, 16.0, 16.0);
            var2.vertex(100.0, -100.0, -100.0, 16.0, 0.0);
            var1.end();
            GlStateManager.popMatrix();
        }

        GlStateManager.depthMask(true);
        GlStateManager.enableTexture();
        GlStateManager.enableAlphaTest();
    }

    public void renderSky(float var1, int var2) {
        if (this.minecraft.world.dimension.getId() == 1) {
            this.renderEndSky();
        } else if (this.minecraft.world.dimension.isNatural()) {
            GlStateManager.disableTexture();
            Vec3d var3 = this.world.getSkyColor(this.minecraft.getCamera(), var1);
            float var4 = (float)var3.x;
            float var5 = (float)var3.y;
            float var6 = (float)var3.z;
            if (var2 != 2) {
                float var7 = (var4 * 30.0F + var5 * 59.0F + var6 * 11.0F) / 100.0F;
                float var8 = (var4 * 30.0F + var5 * 70.0F) / 100.0F;
                float var9 = (var4 * 30.0F + var6 * 70.0F) / 100.0F;
                var4 = var7;
                var5 = var8;
                var6 = var9;
            }

            GlStateManager.color3f(var4, var5, var6);
            Tesselator var23 = Tesselator.getInstance();
            BufferBuilder var24 = var23.getBuffer();
            GlStateManager.depthMask(false);
            GlStateManager.enableFog();
            GlStateManager.color3f(var4, var5, var6);
            if (this.useVbo) {
                this.lightSkyBuffer.bind();
                GL11.glEnableClientState(32884);
                GL11.glVertexPointer(3, 5126, 12, 0L);
                this.lightSkyBuffer.draw(7);
                this.lightSkyBuffer.unbind();
                GL11.glDisableClientState(32884);
            } else {
                GlStateManager.callList(this.lightSkyGlList);
            }

            GlStateManager.disableFog();
            GlStateManager.disableAlphaTest();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            Lighting.turnOff();
            float[] var25 = this.world.dimension.getSunriseColor(this.world.getTimeOfDay(var1), var1);
            if (var25 != null) {
                GlStateManager.disableTexture();
                GlStateManager.shadeModel(7425);
                GlStateManager.pushMatrix();
                GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(MathHelper.sin(this.world.getSunAngle(var1)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
                float var10 = var25[0];
                float var11 = var25[1];
                float var12 = var25[2];
                if (var2 != 2) {
                    float var13 = (var10 * 30.0F + var11 * 59.0F + var12 * 11.0F) / 100.0F;
                    float var14 = (var10 * 30.0F + var11 * 70.0F) / 100.0F;
                    float var15 = (var10 * 30.0F + var12 * 70.0F) / 100.0F;
                    var10 = var13;
                    var11 = var14;
                    var12 = var15;
                }

                var24.begin(6);
                var24.color(var10, var11, var12, var25[3]);
                var24.vertex(0.0, 100.0, 0.0);
                byte var31 = 16;
                var24.color(var25[0], var25[1], var25[2], 0.0F);

                for (int var34 = 0; var34 <= 16; var34++) {
                    float var38 = var34 * (float) Math.PI * 2.0F / 16.0F;
                    float var16 = MathHelper.sin(var38);
                    float var17 = MathHelper.cos(var38);
                    var24.vertex(var16 * 120.0F, var17 * 120.0F, -var17 * 40.0F * var25[3]);
                }

                var23.end();
                GlStateManager.popMatrix();
                GlStateManager.shadeModel(7424);
            }

            GlStateManager.enableTexture();
            GlStateManager.blendFuncSeparate(770, 1, 1, 0);
            GlStateManager.pushMatrix();
            float var26 = 1.0F - this.world.getRain(var1);
            float var28 = 0.0F;
            float var29 = 0.0F;
            float var32 = 0.0F;
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, var26);
            GlStateManager.translatef(0.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(this.world.getTimeOfDay(var1) * 360.0F, 1.0F, 0.0F, 0.0F);
            float var35 = 30.0F;
            this.textureManager.bind(SUN_LOCATION);
            var24.begin();
            var24.vertex(-var35, 100.0, -var35, 0.0, 0.0);
            var24.vertex(var35, 100.0, -var35, 1.0, 0.0);
            var24.vertex(var35, 100.0, var35, 1.0, 1.0);
            var24.vertex(-var35, 100.0, var35, 0.0, 1.0);
            var23.end();
            var35 = 20.0F;
            this.textureManager.bind(MOON_PHASES_LOCATION);
            int var39 = this.world.getMoonPhase();
            int var41 = var39 % 4;
            int var42 = var39 / 4 % 2;
            float var18 = (var41 + 0) / 4.0F;
            float var19 = (var42 + 0) / 2.0F;
            float var20 = (var41 + 1) / 4.0F;
            float var21 = (var42 + 1) / 2.0F;
            var24.begin();
            var24.vertex(-var35, -100.0, var35, var20, var21);
            var24.vertex(var35, -100.0, var35, var18, var21);
            var24.vertex(var35, -100.0, -var35, var18, var19);
            var24.vertex(-var35, -100.0, -var35, var20, var19);
            var23.end();
            GlStateManager.disableTexture();
            float var22 = this.world.getStarBrightness(var1) * var26;
            if (var22 > 0.0F) {
                GlStateManager.color4f(var22, var22, var22, var22);
                if (this.useVbo) {
                    this.starsBuffer.bind();
                    GL11.glEnableClientState(32884);
                    GL11.glVertexPointer(3, 5126, 12, 0L);
                    this.starsBuffer.draw(7);
                    this.starsBuffer.unbind();
                    GL11.glDisableClientState(32884);
                } else {
                    GlStateManager.callList(this.starsGlList);
                }
            }

            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableBlend();
            GlStateManager.enableAlphaTest();
            GlStateManager.enableFog();
            GlStateManager.popMatrix();
            GlStateManager.disableTexture();
            GlStateManager.color3f(0.0F, 0.0F, 0.0F);
            double var27 = this.minecraft.player.getEyePosition(var1).y - this.world.getHorizonHeight();
            if (var27 < 0.0) {
                GlStateManager.pushMatrix();
                GlStateManager.translatef(0.0F, 12.0F, 0.0F);
                if (this.useVbo) {
                    this.darkSkyBuffer.bind();
                    GL11.glEnableClientState(32884);
                    GL11.glVertexPointer(3, 5126, 12, 0L);
                    this.darkSkyBuffer.draw(7);
                    this.darkSkyBuffer.unbind();
                    GL11.glDisableClientState(32884);
                } else {
                    GlStateManager.callList(this.darkSkyGlList);
                }

                GlStateManager.popMatrix();
                var29 = 1.0F;
                var32 = -((float)(var27 + 65.0));
                var35 = -1.0F;
                float var40 = var32;
                var24.begin();
                var24.color(0, 255);
                var24.vertex(-1.0, var40, 1.0);
                var24.vertex(1.0, var40, 1.0);
                var24.vertex(1.0, -1.0, 1.0);
                var24.vertex(-1.0, -1.0, 1.0);
                var24.vertex(-1.0, -1.0, -1.0);
                var24.vertex(1.0, -1.0, -1.0);
                var24.vertex(1.0, var40, -1.0);
                var24.vertex(-1.0, var40, -1.0);
                var24.vertex(1.0, -1.0, -1.0);
                var24.vertex(1.0, -1.0, 1.0);
                var24.vertex(1.0, var40, 1.0);
                var24.vertex(1.0, var40, -1.0);
                var24.vertex(-1.0, var40, -1.0);
                var24.vertex(-1.0, var40, 1.0);
                var24.vertex(-1.0, -1.0, 1.0);
                var24.vertex(-1.0, -1.0, -1.0);
                var24.vertex(-1.0, -1.0, -1.0);
                var24.vertex(-1.0, -1.0, 1.0);
                var24.vertex(1.0, -1.0, 1.0);
                var24.vertex(1.0, -1.0, -1.0);
                var23.end();
            }

            if (this.world.dimension.hasGround()) {
                GlStateManager.color3f(var4 * 0.2F + 0.04F, var5 * 0.2F + 0.04F, var6 * 0.6F + 0.1F);
            } else {
                GlStateManager.color3f(var4, var5, var6);
            }

            GlStateManager.pushMatrix();
            GlStateManager.translatef(0.0F, -((float)(var27 - 16.0)), 0.0F);
            GlStateManager.callList(this.darkSkyGlList);
            GlStateManager.popMatrix();
            GlStateManager.enableTexture();
            GlStateManager.depthMask(true);
        }
    }

    public void renderClouds(float var1, int var2) {
        if (this.minecraft.world.dimension.isNatural()) {
            if (this.minecraft.options.getCloudRenderMode() == 2) {
                this.renderFancyClouds(var1, var2);
            } else {
                GlStateManager.disableCull();
                float var3 = (float)(this.minecraft.getCamera().prevY + (this.minecraft.getCamera().y - this.minecraft.getCamera().prevY) * var1);
                byte var4 = 32;
                byte var5 = 8;
                Tesselator var6 = Tesselator.getInstance();
                BufferBuilder var7 = var6.getBuffer();
                this.textureManager.bind(CLOUDS_LOCATION);
                GlStateManager.enableBlend();
                GlStateManager.blendFuncSeparate(770, 771, 1, 0);
                Vec3d var8 = this.world.getCloudColor(var1);
                float var9 = (float)var8.x;
                float var10 = (float)var8.y;
                float var11 = (float)var8.z;
                if (var2 != 2) {
                    float var12 = (var9 * 30.0F + var10 * 59.0F + var11 * 11.0F) / 100.0F;
                    float var13 = (var9 * 30.0F + var10 * 70.0F) / 100.0F;
                    float var14 = (var9 * 30.0F + var11 * 70.0F) / 100.0F;
                    var9 = var12;
                    var10 = var13;
                    var11 = var14;
                }

                float var26 = 4.8828125E-4F;
                double var27 = this.ticks + var1;
                double var15 = this.minecraft.getCamera().lastX + (this.minecraft.getCamera().x - this.minecraft.getCamera().lastX) * var1 + var27 * 0.03F;
                double var17 = this.minecraft.getCamera().lastZ + (this.minecraft.getCamera().z - this.minecraft.getCamera().lastZ) * var1;
                int var19 = MathHelper.floor(var15 / 2048.0);
                int var20 = MathHelper.floor(var17 / 2048.0);
                var15 -= var19 * 2048;
                var17 -= var20 * 2048;
                float var21 = this.world.dimension.getCloudHeight() - var3 + 0.33F;
                float var22 = (float)(var15 * 4.8828125E-4);
                float var23 = (float)(var17 * 4.8828125E-4);
                var7.begin();
                var7.color(var9, var10, var11, 0.8F);

                for (short var24 = -256; var24 < 256; var24 += 32) {
                    for (short var25 = -256; var25 < 256; var25 += 32) {
                        var7.vertex(var24 + 0, var21, var25 + 32, (var24 + 0) * 4.8828125E-4F + var22, (var25 + 32) * 4.8828125E-4F + var23);
                        var7.vertex(var24 + 32, var21, var25 + 32, (var24 + 32) * 4.8828125E-4F + var22, (var25 + 32) * 4.8828125E-4F + var23);
                        var7.vertex(var24 + 32, var21, var25 + 0, (var24 + 32) * 4.8828125E-4F + var22, (var25 + 0) * 4.8828125E-4F + var23);
                        var7.vertex(var24 + 0, var21, var25 + 0, (var24 + 0) * 4.8828125E-4F + var22, (var25 + 0) * 4.8828125E-4F + var23);
                    }
                }

                var6.end();
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.disableBlend();
                GlStateManager.enableCull();
            }
        }
    }

    public boolean hasThiccFog(double var1, double var3, double var5, float var7) {
        return false;
    }

    private void renderFancyClouds(float var1, int var2) {
        GlStateManager.disableCull();
        float var3 = (float)(this.minecraft.getCamera().prevY + (this.minecraft.getCamera().y - this.minecraft.getCamera().prevY) * var1);
        Tesselator var4 = Tesselator.getInstance();
        BufferBuilder var5 = var4.getBuffer();
        float var6 = 12.0F;
        float var7 = 4.0F;
        double var8 = this.ticks + var1;
        double var10 = (this.minecraft.getCamera().lastX + (this.minecraft.getCamera().x - this.minecraft.getCamera().lastX) * var1 + var8 * 0.03F) / 12.0;
        double var12 = (this.minecraft.getCamera().lastZ + (this.minecraft.getCamera().z - this.minecraft.getCamera().lastZ) * var1) / 12.0 + 0.33F;
        float var14 = this.world.dimension.getCloudHeight() - var3 + 0.33F;
        int var15 = MathHelper.floor(var10 / 2048.0);
        int var16 = MathHelper.floor(var12 / 2048.0);
        var10 -= var15 * 2048;
        var12 -= var16 * 2048;
        this.textureManager.bind(CLOUDS_LOCATION);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        Vec3d var17 = this.world.getCloudColor(var1);
        float var18 = (float)var17.x;
        float var19 = (float)var17.y;
        float var20 = (float)var17.z;
        if (var2 != 2) {
            float var21 = (var18 * 30.0F + var19 * 59.0F + var20 * 11.0F) / 100.0F;
            float var22 = (var18 * 30.0F + var19 * 70.0F) / 100.0F;
            float var23 = (var18 * 30.0F + var20 * 70.0F) / 100.0F;
            var18 = var21;
            var19 = var22;
            var20 = var23;
        }

        float var39 = 0.00390625F;
        float var40 = MathHelper.floor(var10) * 0.00390625F;
        float var41 = MathHelper.floor(var12) * 0.00390625F;
        float var24 = (float)(var10 - MathHelper.floor(var10));
        float var25 = (float)(var12 - MathHelper.floor(var12));
        byte var26 = 8;
        byte var27 = 4;
        float var28 = 9.765625E-4F;
        GlStateManager.scalef(12.0F, 1.0F, 12.0F);

        for (int var29 = 0; var29 < 2; var29++) {
            if (var29 == 0) {
                GlStateManager.colorMask(false, false, false, false);
            } else {
                switch (var2) {
                    case 0:
                        GlStateManager.colorMask(false, true, true, true);
                        break;
                    case 1:
                        GlStateManager.colorMask(true, false, false, true);
                        break;
                    case 2:
                        GlStateManager.colorMask(true, true, true, true);
                }
            }

            for (int var30 = -3; var30 <= 4; var30++) {
                for (int var31 = -3; var31 <= 4; var31++) {
                    var5.begin();
                    float var32 = var30 * 8;
                    float var33 = var31 * 8;
                    float var34 = var32 - var24;
                    float var35 = var33 - var25;
                    if (var14 > -5.0F) {
                        var5.color(var18 * 0.7F, var19 * 0.7F, var20 * 0.7F, 0.8F);
                        var5.normal(0.0F, -1.0F, 0.0F);
                        var5.vertex(var34 + 0.0F, var14 + 0.0F, var35 + 8.0F, (var32 + 0.0F) * 0.00390625F + var40, (var33 + 8.0F) * 0.00390625F + var41);
                        var5.vertex(var34 + 8.0F, var14 + 0.0F, var35 + 8.0F, (var32 + 8.0F) * 0.00390625F + var40, (var33 + 8.0F) * 0.00390625F + var41);
                        var5.vertex(var34 + 8.0F, var14 + 0.0F, var35 + 0.0F, (var32 + 8.0F) * 0.00390625F + var40, (var33 + 0.0F) * 0.00390625F + var41);
                        var5.vertex(var34 + 0.0F, var14 + 0.0F, var35 + 0.0F, (var32 + 0.0F) * 0.00390625F + var40, (var33 + 0.0F) * 0.00390625F + var41);
                    }

                    if (var14 <= 5.0F) {
                        var5.color(var18, var19, var20, 0.8F);
                        var5.normal(0.0F, 1.0F, 0.0F);
                        var5.vertex(
                            var34 + 0.0F, var14 + 4.0F - 9.765625E-4F, var35 + 8.0F, (var32 + 0.0F) * 0.00390625F + var40, (var33 + 8.0F) * 0.00390625F + var41
                        );
                        var5.vertex(
                            var34 + 8.0F, var14 + 4.0F - 9.765625E-4F, var35 + 8.0F, (var32 + 8.0F) * 0.00390625F + var40, (var33 + 8.0F) * 0.00390625F + var41
                        );
                        var5.vertex(
                            var34 + 8.0F, var14 + 4.0F - 9.765625E-4F, var35 + 0.0F, (var32 + 8.0F) * 0.00390625F + var40, (var33 + 0.0F) * 0.00390625F + var41
                        );
                        var5.vertex(
                            var34 + 0.0F, var14 + 4.0F - 9.765625E-4F, var35 + 0.0F, (var32 + 0.0F) * 0.00390625F + var40, (var33 + 0.0F) * 0.00390625F + var41
                        );
                    }

                    var5.color(var18 * 0.9F, var19 * 0.9F, var20 * 0.9F, 0.8F);
                    if (var30 > -1) {
                        var5.normal(-1.0F, 0.0F, 0.0F);

                        for (int var36 = 0; var36 < 8; var36++) {
                            var5.vertex(
                                var34 + var36 + 0.0F,
                                var14 + 0.0F,
                                var35 + 8.0F,
                                (var32 + var36 + 0.5F) * 0.00390625F + var40,
                                (var33 + 8.0F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + var36 + 0.0F,
                                var14 + 4.0F,
                                var35 + 8.0F,
                                (var32 + var36 + 0.5F) * 0.00390625F + var40,
                                (var33 + 8.0F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + var36 + 0.0F,
                                var14 + 4.0F,
                                var35 + 0.0F,
                                (var32 + var36 + 0.5F) * 0.00390625F + var40,
                                (var33 + 0.0F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + var36 + 0.0F,
                                var14 + 0.0F,
                                var35 + 0.0F,
                                (var32 + var36 + 0.5F) * 0.00390625F + var40,
                                (var33 + 0.0F) * 0.00390625F + var41
                            );
                        }
                    }

                    if (var30 <= 1) {
                        var5.normal(1.0F, 0.0F, 0.0F);

                        for (int var42 = 0; var42 < 8; var42++) {
                            var5.vertex(
                                var34 + var42 + 1.0F - 9.765625E-4F,
                                var14 + 0.0F,
                                var35 + 8.0F,
                                (var32 + var42 + 0.5F) * 0.00390625F + var40,
                                (var33 + 8.0F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + var42 + 1.0F - 9.765625E-4F,
                                var14 + 4.0F,
                                var35 + 8.0F,
                                (var32 + var42 + 0.5F) * 0.00390625F + var40,
                                (var33 + 8.0F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + var42 + 1.0F - 9.765625E-4F,
                                var14 + 4.0F,
                                var35 + 0.0F,
                                (var32 + var42 + 0.5F) * 0.00390625F + var40,
                                (var33 + 0.0F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + var42 + 1.0F - 9.765625E-4F,
                                var14 + 0.0F,
                                var35 + 0.0F,
                                (var32 + var42 + 0.5F) * 0.00390625F + var40,
                                (var33 + 0.0F) * 0.00390625F + var41
                            );
                        }
                    }

                    var5.color(var18 * 0.8F, var19 * 0.8F, var20 * 0.8F, 0.8F);
                    if (var31 > -1) {
                        var5.normal(0.0F, 0.0F, -1.0F);

                        for (int var43 = 0; var43 < 8; var43++) {
                            var5.vertex(
                                var34 + 0.0F,
                                var14 + 4.0F,
                                var35 + var43 + 0.0F,
                                (var32 + 0.0F) * 0.00390625F + var40,
                                (var33 + var43 + 0.5F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + 8.0F,
                                var14 + 4.0F,
                                var35 + var43 + 0.0F,
                                (var32 + 8.0F) * 0.00390625F + var40,
                                (var33 + var43 + 0.5F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + 8.0F,
                                var14 + 0.0F,
                                var35 + var43 + 0.0F,
                                (var32 + 8.0F) * 0.00390625F + var40,
                                (var33 + var43 + 0.5F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + 0.0F,
                                var14 + 0.0F,
                                var35 + var43 + 0.0F,
                                (var32 + 0.0F) * 0.00390625F + var40,
                                (var33 + var43 + 0.5F) * 0.00390625F + var41
                            );
                        }
                    }

                    if (var31 <= 1) {
                        var5.normal(0.0F, 0.0F, 1.0F);

                        for (int var44 = 0; var44 < 8; var44++) {
                            var5.vertex(
                                var34 + 0.0F,
                                var14 + 4.0F,
                                var35 + var44 + 1.0F - 9.765625E-4F,
                                (var32 + 0.0F) * 0.00390625F + var40,
                                (var33 + var44 + 0.5F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + 8.0F,
                                var14 + 4.0F,
                                var35 + var44 + 1.0F - 9.765625E-4F,
                                (var32 + 8.0F) * 0.00390625F + var40,
                                (var33 + var44 + 0.5F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + 8.0F,
                                var14 + 0.0F,
                                var35 + var44 + 1.0F - 9.765625E-4F,
                                (var32 + 8.0F) * 0.00390625F + var40,
                                (var33 + var44 + 0.5F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + 0.0F,
                                var14 + 0.0F,
                                var35 + var44 + 1.0F - 9.765625E-4F,
                                (var32 + 0.0F) * 0.00390625F + var40,
                                (var33 + var44 + 0.5F) * 0.00390625F + var41
                            );
                        }
                    }

                    var4.end();
                }
            }
        }

        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
    }

    public void compileChunksUntil(long var1) {
        this.viewChanged = this.viewChanged | this.chunkRenderDispatcher.runTasksUntil(var1);
        if (!this.dirtyChunks.isEmpty()) {
            Iterator var3 = this.dirtyChunks.iterator();

            for (int var4 = Math.max(this.minecraft.options.chunksPerFrame, 1); var3.hasNext() && var4 > 0; var4--) {
                RenderChunk var5 = (RenderChunk)var3.next();
                if (!this.chunkRenderDispatcher.rebuildAsync(var5)) {
                    break;
                }

                var5.setDirty(false);
                var3.remove();
                long var6 = var1 - System.nanoTime();
                if (var6 < 0L) {
                    break;
                }
            }
        }
    }

    public void renderWorldBorder(Entity var1, float var2) {
        Tesselator var3 = Tesselator.getInstance();
        BufferBuilder var4 = var3.getBuffer();
        WorldBorder var5 = this.world.getWorldBorder();
        double var6 = this.minecraft.options.viewDistance * 16;
        if (!(var1.x < var5.getMaxX() - var6) || !(var1.x > var5.getMinX() + var6) || !(var1.z < var5.getMaxZ() - var6) || !(var1.z > var5.getMinZ() + var6)) {
            double var8 = 1.0 - var5.getDistanceFrom(var1) / var6;
            var8 = Math.pow(var8, 4.0);
            double var10 = var1.prevX + (var1.x - var1.prevX) * var2;
            double var12 = var1.prevY + (var1.y - var1.prevY) * var2;
            double var14 = var1.prevZ + (var1.z - var1.prevZ) * var2;
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 1, 1, 0);
            this.textureManager.bind(WORLD_BORDER_LOCATION);
            GlStateManager.depthMask(false);
            GlStateManager.pushMatrix();
            int var16 = var5.getStatus().getColor();
            float var17 = (var16 >> 16 & 0xFF) / 255.0F;
            float var18 = (var16 >> 8 & 0xFF) / 255.0F;
            float var19 = (var16 & 0xFF) / 255.0F;
            GlStateManager.color4f(var17, var18, var19, (float)var8);
            GlStateManager.polygonOffset(-3.0F, -3.0F);
            GlStateManager.enablePolygonOffset();
            GlStateManager.alphaFunc(516, 0.1F);
            GlStateManager.enableAlphaTest();
            GlStateManager.disableCull();
            float var20 = (float)(Minecraft.getTime() % 3000L) / 3000.0F;
            float var21 = 0.0F;
            float var22 = 0.0F;
            float var23 = 128.0F;
            var4.begin();
            var4.offset(-var10, -var12, -var14);
            var4.uncolored();
            double var24 = Math.max(MathHelper.floor(var14 - var6), var5.getMinZ());
            double var26 = Math.min(MathHelper.ceil(var14 + var6), var5.getMaxZ());
            if (var10 > var5.getMaxX() - var6) {
                float var28 = 0.0F;

                for (double var29 = var24; var29 < var26; var28 += 0.5F) {
                    double var31 = Math.min(1.0, var26 - var29);
                    float var33 = (float)var31 * 0.5F;
                    var4.vertex(var5.getMaxX(), 256.0, var29, var20 + var28, var20 + 0.0F);
                    var4.vertex(var5.getMaxX(), 256.0, var29 + var31, var20 + var33 + var28, var20 + 0.0F);
                    var4.vertex(var5.getMaxX(), 0.0, var29 + var31, var20 + var33 + var28, var20 + 128.0F);
                    var4.vertex(var5.getMaxX(), 0.0, var29, var20 + var28, var20 + 128.0F);
                    var29++;
                }
            }

            if (var10 < var5.getMinX() + var6) {
                float var37 = 0.0F;

                for (double var40 = var24; var40 < var26; var37 += 0.5F) {
                    double var43 = Math.min(1.0, var26 - var40);
                    float var46 = (float)var43 * 0.5F;
                    var4.vertex(var5.getMinX(), 256.0, var40, var20 + var37, var20 + 0.0F);
                    var4.vertex(var5.getMinX(), 256.0, var40 + var43, var20 + var46 + var37, var20 + 0.0F);
                    var4.vertex(var5.getMinX(), 0.0, var40 + var43, var20 + var46 + var37, var20 + 128.0F);
                    var4.vertex(var5.getMinX(), 0.0, var40, var20 + var37, var20 + 128.0F);
                    var40++;
                }
            }

            var24 = Math.max(MathHelper.floor(var10 - var6), var5.getMinX());
            var26 = Math.min(MathHelper.ceil(var10 + var6), var5.getMaxX());
            if (var14 > var5.getMaxZ() - var6) {
                float var38 = 0.0F;

                for (double var41 = var24; var41 < var26; var38 += 0.5F) {
                    double var44 = Math.min(1.0, var26 - var41);
                    float var47 = (float)var44 * 0.5F;
                    var4.vertex(var41, 256.0, var5.getMaxZ(), var20 + var38, var20 + 0.0F);
                    var4.vertex(var41 + var44, 256.0, var5.getMaxZ(), var20 + var47 + var38, var20 + 0.0F);
                    var4.vertex(var41 + var44, 0.0, var5.getMaxZ(), var20 + var47 + var38, var20 + 128.0F);
                    var4.vertex(var41, 0.0, var5.getMaxZ(), var20 + var38, var20 + 128.0F);
                    var41++;
                }
            }

            if (var14 < var5.getMinZ() + var6) {
                float var39 = 0.0F;

                for (double var42 = var24; var42 < var26; var39 += 0.5F) {
                    double var45 = Math.min(1.0, var26 - var42);
                    float var48 = (float)var45 * 0.5F;
                    var4.vertex(var42, 256.0, var5.getMinZ(), var20 + var39, var20 + 0.0F);
                    var4.vertex(var42 + var45, 256.0, var5.getMinZ(), var20 + var48 + var39, var20 + 0.0F);
                    var4.vertex(var42 + var45, 0.0, var5.getMinZ(), var20 + var48 + var39, var20 + 128.0F);
                    var4.vertex(var42, 0.0, var5.getMinZ(), var20 + var39, var20 + 128.0F);
                    var42++;
                }
            }

            var3.end();
            var4.offset(0.0, 0.0, 0.0);
            GlStateManager.enableCull();
            GlStateManager.disableAlphaTest();
            GlStateManager.polygonOffset(0.0F, 0.0F);
            GlStateManager.disablePolygonOffset();
            GlStateManager.enableAlphaTest();
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
            GlStateManager.depthMask(true);
        }
    }

    private void setupMiningProgressState() {
        GlStateManager.blendFuncSeparate(774, 768, 1, 0);
        GlStateManager.enableBlend();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 0.5F);
        GlStateManager.polygonOffset(-3.0F, -3.0F);
        GlStateManager.enablePolygonOffset();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.enableAlphaTest();
        GlStateManager.pushMatrix();
    }

    private void restoreMiningProgressState() {
        GlStateManager.disableAlphaTest();
        GlStateManager.polygonOffset(0.0F, 0.0F);
        GlStateManager.disablePolygonOffset();
        GlStateManager.enableAlphaTest();
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
    }

    public void renderMiningProgress(Tesselator var1, BufferBuilder var2, Entity var3, float var4) {
        double var5 = var3.prevX + (var3.x - var3.prevX) * var4;
        double var7 = var3.prevY + (var3.y - var3.prevY) * var4;
        double var9 = var3.prevZ + (var3.z - var3.prevZ) * var4;
        if (!this.miningProgress.isEmpty()) {
            this.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
            this.setupMiningProgressState();
            var2.begin();
            var2.format(DefaultVertexFormat.BLOCK);
            var2.offset(-var5, -var7, -var9);
            var2.uncolored();
            Iterator var11 = this.miningProgress.values().iterator();

            while (var11.hasNext()) {
                BlockMiningProgress var12 = (BlockMiningProgress)var11.next();
                BlockPos var13 = var12.getPos();
                double var14 = var13.getX() - var5;
                double var16 = var13.getY() - var7;
                double var18 = var13.getZ() - var9;
                Block var20 = this.world.getBlockState(var13).getBlock();
                if (!(var20 instanceof ChestBlock) && !(var20 instanceof EnderChestBlock) && !(var20 instanceof SignBlock) && !(var20 instanceof SkullBlock)) {
                    if (var14 * var14 + var16 * var16 + var18 * var18 > 1024.0) {
                        var11.remove();
                    } else {
                        BlockState var21 = this.world.getBlockState(var13);
                        if (var21.getBlock().getMaterial() != Material.AIR) {
                            int var22 = var12.getProgress();
                            TextureAtlasSprite var23 = this.miningProgressSprites[var22];
                            BlockRenderDispatcher var24 = this.minecraft.getBlockRenderDispatcher();
                            var24.renderMiningProgress(var21, var13, var23, this.world);
                        }
                    }
                }
            }

            var1.end();
            var2.offset(0.0, 0.0, 0.0);
            this.restoreMiningProgressState();
        }
    }

    public void renderBlockOutline(PlayerEntity var1, HitResult var2, int var3, float var4) {
        if (var3 == 0 && var2.type == HitResult__Type.BLOCK) {
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            GlStateManager.color4f(0.0F, 0.0F, 0.0F, 0.4F);
            GL11.glLineWidth(2.0F);
            GlStateManager.disableTexture();
            GlStateManager.depthMask(false);
            float var5 = 0.002F;
            BlockPos var6 = var2.getPos();
            Block var7 = this.world.getBlockState(var6).getBlock();
            if (var7.getMaterial() != Material.AIR && this.world.getWorldBorder().contains(var6)) {
                var7.updateShape(this.world, var6);
                double var8 = var1.prevX + (var1.x - var1.prevX) * var4;
                double var10 = var1.prevY + (var1.y - var1.prevY) * var4;
                double var12 = var1.prevZ + (var1.z - var1.prevZ) * var4;
                renderOutline(var7.getOutlineShape(this.world, var6).grown(0.002F, 0.002F, 0.002F).moved(-var8, -var10, -var12), -1);
            }

            GlStateManager.depthMask(true);
            GlStateManager.enableTexture();
            GlStateManager.disableBlend();
        }
    }

    public static void renderOutline(Box var0, int var1) {
        Tesselator var2 = Tesselator.getInstance();
        BufferBuilder var3 = var2.getBuffer();
        var3.begin(3);
        if (var1 != -1) {
            var3.color(var1);
        }

        var3.vertex(var0.minX, var0.minY, var0.minZ);
        var3.vertex(var0.maxX, var0.minY, var0.minZ);
        var3.vertex(var0.maxX, var0.minY, var0.maxZ);
        var3.vertex(var0.minX, var0.minY, var0.maxZ);
        var3.vertex(var0.minX, var0.minY, var0.minZ);
        var2.end();
        var3.begin(3);
        if (var1 != -1) {
            var3.color(var1);
        }

        var3.vertex(var0.minX, var0.maxY, var0.minZ);
        var3.vertex(var0.maxX, var0.maxY, var0.minZ);
        var3.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var3.vertex(var0.minX, var0.maxY, var0.maxZ);
        var3.vertex(var0.minX, var0.maxY, var0.minZ);
        var2.end();
        var3.begin(1);
        if (var1 != -1) {
            var3.color(var1);
        }

        var3.vertex(var0.minX, var0.minY, var0.minZ);
        var3.vertex(var0.minX, var0.maxY, var0.minZ);
        var3.vertex(var0.maxX, var0.minY, var0.minZ);
        var3.vertex(var0.maxX, var0.maxY, var0.minZ);
        var3.vertex(var0.maxX, var0.minY, var0.maxZ);
        var3.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var3.vertex(var0.minX, var0.minY, var0.maxZ);
        var3.vertex(var0.minX, var0.maxY, var0.maxZ);
        var2.end();
    }

    private void markDirty(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.chunkStorage.markDirty(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void notifyBlockChanged(BlockPos var1) {
        int var2 = var1.getX();
        int var3 = var1.getY();
        int var4 = var1.getZ();
        this.markDirty(var2 - 1, var3 - 1, var4 - 1, var2 + 1, var3 + 1, var4 + 1);
    }

    @Override
    public void notifyLightChanged(BlockPos var1) {
        int var2 = var1.getX();
        int var3 = var1.getY();
        int var4 = var1.getZ();
        this.markDirty(var2 - 1, var3 - 1, var4 - 1, var2 + 1, var3 + 1, var4 + 1);
    }

    @Override
    public void notifyRegionChanged(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.markDirty(var1 - 1, var2 - 1, var3 - 1, var4 + 1, var5 + 1, var6 + 1);
    }

    @Override
    public void playRecordMusic(String var1, BlockPos var2) {
        SoundInstance var3 = (SoundInstance)this.playingSongs.get(var2);
        if (var3 != null) {
            this.minecraft.getSoundManager().stop(var3);
            this.playingSongs.remove(var2);
        }

        if (var1 != null) {
            MusicDiscItem var4 = MusicDiscItem.getByName(var1);
            if (var4 != null) {
                this.minecraft.gui.setRecordPlayingOverlay(var4.getDescription());
            }

            var3 = SimpleSoundInstance.of(new Identifier(var1), var2.getX(), var2.getY(), var2.getZ());
            this.playingSongs.put(var2, var3);
            this.minecraft.getSoundManager().play(var3);
        }
    }

    @Override
    public void playSound(String var1, double var2, double var4, double var6, float var8, float var9) {
    }

    @Override
    public void playSound(PlayerEntity var1, String var2, double var3, double var5, double var7, float var9, float var10) {
    }

    @Override
    public void addParticle(int var1, boolean var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        try {
            this.tryAddParticle(var1, var2, var3, var5, var7, var9, var11, var13, var15);
        } catch (Throwable var19) {
            CrashReport var17 = CrashReport.of(var19, "Exception while adding particle");
            CrashReportCategory var18 = var17.addCategory("Particle being added");
            var18.add("ID", var1);
            if (var15 != null) {
                var18.add("Parameters", var15);
            }

            var18.add("Position", new WorldRenderer__01582041(this, var3, var5, var7));
            throw new CrashException(var17);
        }
    }

    private void addParticle(ParticleType var1, double var2, double var4, double var6, double var8, double var10, double var12, int... var14) {
        this.addParticle(var1.getId(), var1.ignoreDistance(), var2, var4, var6, var8, var10, var12, var14);
    }

    private Particle tryAddParticle(int var1, boolean var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        if (this.minecraft != null && this.minecraft.getCamera() != null && this.minecraft.particleManager != null) {
            int var16 = this.minecraft.options.particles;
            if (var16 == 1 && this.world.random.nextInt(3) == 0) {
                var16 = 2;
            }

            double var17 = this.minecraft.getCamera().x - var3;
            double var19 = this.minecraft.getCamera().y - var5;
            double var21 = this.minecraft.getCamera().z - var7;
            if (var2) {
                return this.minecraft.particleManager.addParticle(var1, var3, var5, var7, var9, var11, var13, var15);
            } else {
                double var23 = 16.0;
                if (var17 * var17 + var19 * var19 + var21 * var21 > 256.0) {
                    return null;
                } else {
                    return var16 > 1 ? null : this.minecraft.particleManager.addParticle(var1, var3, var5, var7, var9, var11, var13, var15);
                }
            }
        } else {
            return null;
        }
    }

    @Override
    public void notifyEntityAdded(Entity var1) {
    }

    @Override
    public void notifyEntityRemoved(Entity var1) {
    }

    public void releaseGlLists() {
    }

    @Override
    public void doGlobalEvent(int var1, BlockPos var2, int var3) {
        switch (var1) {
            case 1013:
            case 1018:
                if (this.minecraft.getCamera() != null) {
                    double var4 = var2.getX() - this.minecraft.getCamera().x;
                    double var6 = var2.getY() - this.minecraft.getCamera().y;
                    double var8 = var2.getZ() - this.minecraft.getCamera().z;
                    double var10 = Math.sqrt(var4 * var4 + var6 * var6 + var8 * var8);
                    double var12 = this.minecraft.getCamera().x;
                    double var14 = this.minecraft.getCamera().y;
                    double var16 = this.minecraft.getCamera().z;
                    if (var10 > 0.0) {
                        var12 += var4 / var10 * 2.0;
                        var14 += var6 / var10 * 2.0;
                        var16 += var8 / var10 * 2.0;
                    }

                    if (var1 == 1013) {
                        this.world.playSound(var12, var14, var16, "mob.wither.spawn", 1.0F, 1.0F, false);
                    } else {
                        this.world.playSound(var12, var14, var16, "mob.enderdragon.end", 5.0F, 1.0F, false);
                    }
                }
        }
    }

    @Override
    public void doEvent(PlayerEntity var1, int var2, BlockPos var3, int var4) {
        Random var5 = this.world.random;
        switch (var2) {
            case 1000:
                this.world.playSound(var3, "random.click", 1.0F, 1.0F, false);
                break;
            case 1001:
                this.world.playSound(var3, "random.click", 1.0F, 1.2F, false);
                break;
            case 1002:
                this.world.playSound(var3, "random.bow", 1.0F, 1.2F, false);
                break;
            case 1003:
                this.world.playSound(var3, "random.door_open", 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1004:
                this.world.playSound(var3, "random.fizz", 0.5F, 2.6F + (var5.nextFloat() - var5.nextFloat()) * 0.8F, false);
                break;
            case 1005:
                if (Item.byId(var4) instanceof MusicDiscItem) {
                    this.world.playRecordMusic(var3, "records." + ((MusicDiscItem)Item.byId(var4)).record);
                } else {
                    this.world.playRecordMusic(var3, null);
                }
                break;
            case 1006:
                this.world.playSound(var3, "random.door_close", 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1007:
                this.world.playSound(var3, "mob.ghast.charge", 10.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1008:
                this.world.playSound(var3, "mob.ghast.fireball", 10.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1009:
                this.world.playSound(var3, "mob.ghast.fireball", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1010:
                this.world.playSound(var3, "mob.zombie.wood", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1011:
                this.world.playSound(var3, "mob.zombie.metal", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1012:
                this.world.playSound(var3, "mob.zombie.woodbreak", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1014:
                this.world.playSound(var3, "mob.wither.shoot", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1015:
                this.world.playSound(var3, "mob.bat.takeoff", 0.05F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1016:
                this.world.playSound(var3, "mob.zombie.infect", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1017:
                this.world.playSound(var3, "mob.zombie.unfect", 2.0F, (var5.nextFloat() - var5.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1020:
                this.world.playSound(var3, "random.anvil_break", 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1021:
                this.world.playSound(var3, "random.anvil_use", 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1022:
                this.world.playSound(var3, "random.anvil_land", 0.3F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 2000:
                int var32 = var4 % 3 - 1;
                int var8 = var4 / 3 % 3 - 1;
                double var34 = var3.getX() + var32 * 0.6 + 0.5;
                double var36 = var3.getY() + 0.5;
                double var40 = var3.getZ() + var8 * 0.6 + 0.5;

                for (int var41 = 0; var41 < 10; var41++) {
                    double var42 = var5.nextDouble() * 0.2 + 0.01;
                    double var44 = var34 + var32 * 0.01 + (var5.nextDouble() - 0.5) * var8 * 0.5;
                    double var20 = var36 + (var5.nextDouble() - 0.5) * 0.5;
                    double var22 = var40 + var8 * 0.01 + (var5.nextDouble() - 0.5) * var32 * 0.5;
                    double var24 = var32 * var42 + var5.nextGaussian() * 0.01;
                    double var26 = -0.03 + var5.nextGaussian() * 0.01;
                    double var28 = var8 * var42 + var5.nextGaussian() * 0.01;
                    this.addParticle(ParticleType.SMOKE_NORMAL, var44, var20, var22, var24, var26, var28);
                }
                break;
            case 2001:
                Block var6 = Block.byId(var4 & 4095);
                if (var6.getMaterial() != Material.AIR) {
                    this.minecraft
                        .getSoundManager()
                        .play(
                            new SimpleSoundInstance(
                                new Identifier(var6.sounds.getBreaking()),
                                (var6.sounds.getVolume() + 1.0F) / 2.0F,
                                var6.sounds.getPitch() * 0.8F,
                                var3.getX() + 0.5F,
                                var3.getY() + 0.5F,
                                var3.getZ() + 0.5F
                            )
                        );
                }

                this.minecraft.particleManager.addBlockMiningParticles(var3, var6.getStateFromMetadata(var4 >> 12 & 0xFF));
                break;
            case 2002:
                double var31 = var3.getX();
                double var33 = var3.getY();
                double var35 = var3.getZ();

                for (int var38 = 0; var38 < 8; var38++) {
                    this.addParticle(
                        ParticleType.ITEM_CRACK,
                        var31,
                        var33,
                        var35,
                        var5.nextGaussian() * 0.15,
                        var5.nextDouble() * 0.2,
                        var5.nextGaussian() * 0.15,
                        Item.getId(Items.POTION),
                        var4
                    );
                }

                int var39 = Items.POTION.getPotionColor(var4);
                float var14 = (var39 >> 16 & 0xFF) / 255.0F;
                float var15 = (var39 >> 8 & 0xFF) / 255.0F;
                float var16 = (var39 >> 0 & 0xFF) / 255.0F;
                ParticleType var17 = ParticleType.SPELL;
                if (Items.POTION.hasInstantPotionEffect(var4)) {
                    var17 = ParticleType.SPELL_INSTANT;
                }

                for (int var43 = 0; var43 < 100; var43++) {
                    double var45 = var5.nextDouble() * 4.0;
                    double var46 = var5.nextDouble() * Math.PI * 2.0;
                    double var47 = Math.cos(var46) * var45;
                    double var25 = 0.01 + var5.nextDouble() * 0.5;
                    double var27 = Math.sin(var46) * var45;
                    Particle var29 = this.tryAddParticle(
                        var17.getId(), var17.ignoreDistance(), var31 + var47 * 0.1, var33 + 0.3, var35 + var27 * 0.1, var47, var25, var27
                    );
                    if (var29 != null) {
                        float var30 = 0.75F + var5.nextFloat() * 0.25F;
                        var29.setColor(var14 * var30, var15 * var30, var16 * var30);
                        var29.multiplyVelocity((float)var45);
                    }
                }

                this.world.playSound(var3, "game.potion.smash", 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 2003:
                double var7 = var3.getX() + 0.5;
                double var9 = var3.getY();
                double var11 = var3.getZ() + 0.5;

                for (int var13 = 0; var13 < 8; var13++) {
                    this.addParticle(
                        ParticleType.ITEM_CRACK,
                        var7,
                        var9,
                        var11,
                        var5.nextGaussian() * 0.15,
                        var5.nextDouble() * 0.2,
                        var5.nextGaussian() * 0.15,
                        Item.getId(Items.ENDER_EYE)
                    );
                }

                for (double var37 = 0.0; var37 < Math.PI * 2; var37 += Math.PI / 20) {
                    this.addParticle(
                        ParticleType.PORTAL,
                        var7 + Math.cos(var37) * 5.0,
                        var9 - 0.4,
                        var11 + Math.sin(var37) * 5.0,
                        Math.cos(var37) * -5.0,
                        0.0,
                        Math.sin(var37) * -5.0
                    );
                    this.addParticle(
                        ParticleType.PORTAL,
                        var7 + Math.cos(var37) * 5.0,
                        var9 - 0.4,
                        var11 + Math.sin(var37) * 5.0,
                        Math.cos(var37) * -7.0,
                        0.0,
                        Math.sin(var37) * -7.0
                    );
                }
                break;
            case 2004:
                for (int var18 = 0; var18 < 20; var18++) {
                    double var19 = var3.getX() + 0.5 + (this.world.random.nextFloat() - 0.5) * 2.0;
                    double var21 = var3.getY() + 0.5 + (this.world.random.nextFloat() - 0.5) * 2.0;
                    double var23 = var3.getZ() + 0.5 + (this.world.random.nextFloat() - 0.5) * 2.0;
                    this.world.addParticle(ParticleType.SMOKE_NORMAL, var19, var21, var23, 0.0, 0.0, 0.0);
                    this.world.addParticle(ParticleType.FLAME, var19, var21, var23, 0.0, 0.0, 0.0);
                }
                break;
            case 2005:
                DyeItem.spawnParticles(this.world, var3, var4);
        }
    }

    @Override
    public void updateBlockMiningProgress(int var1, BlockPos var2, int var3) {
        if (var3 >= 0 && var3 < 10) {
            BlockMiningProgress var4 = (BlockMiningProgress)this.miningProgress.get(var1);
            if (var4 == null || var4.getPos().getX() != var2.getX() || var4.getPos().getY() != var2.getY() || var4.getPos().getZ() != var2.getZ()) {
                var4 = new BlockMiningProgress(var1, var2);
                this.miningProgress.put(var1, var4);
            }

            var4.setProgress(var3);
            var4.setLastUpdateTick(this.ticks);
        } else {
            this.miningProgress.remove(var1);
        }
    }

    public void onViewChanged() {
        this.viewChanged = true;
    }

    public void updateGlobalBlockEntities(Collection var1, Collection var2) {
        synchronized (this.globalBlockEntities) {
            this.globalBlockEntities.removeAll(var1);
            this.globalBlockEntities.addAll(var2);
        }
    }
}

