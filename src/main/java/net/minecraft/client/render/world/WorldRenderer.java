package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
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
import net.minecraft.client.render.OpenGlCapabilities;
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
import net.minecraft.client.render.vertex.BufferUploader;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.vertex.VertexBuffer;
import net.minecraft.client.render.vertex.VertexBufferUploader;
import net.minecraft.client.render.vertex.VertexFormatElement;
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
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.WorldEventListener;
import net.minecraft.world.border.WorldBorder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.ARBOcclusionQuery;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WorldRenderer implements WorldEventListener, ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MOON_PHASES_LOCATION = new Identifier("textures/environment/moon_phases.png");
    private static final Identifier SUN_LOCATION = new Identifier("textures/environment/sun.png");
    private static final Identifier CLOUDS_LOCATION = new Identifier("textures/environment/clouds.png");
    private static final Identifier END_SKY_LOCATION = new Identifier("textures/environment/end_sky.png");
    private static final Identifier WORLD_BORDER_LOCATION = new Identifier("textures/misc/forcefield.png");
    private Minecraft minecraft;
    private final TextureManager textureManager;
    private List blockEntitiesToBeRendered = Lists.newArrayList();
    private EntityRenderDispatcher entityRenderDispatcher;
    private ClientWorld world;
    private List dirtyChunks = Lists.newArrayList();
    private RenderChunk[] sortedChunks;
    private RenderChunk[] chunks;
    private int chunkCountX;
    private int chunkCountY;
    private int chunkCountZ;
    private int chunksGlList;
    private int chunkBoundsGlList;
    private IntBuffer occlusionBuffer;
    private boolean occlusion;
    private int ticks;
    private int starsGlList;
    private int lightSkyGlList;
    private int darkSkyGlList;
    private int minChunkX;
    private int minChunkY;
    private int minChunkZ;
    private int maxChunkX;
    private int maxChunkY;
    private int maxChunkZ;
    private final Map miningProgress = Maps.newHashMap();
    private final Map customMiningProgress = Maps.newHashMap();
    private final Map playingSongs = Maps.newHashMap();
    private TextureAtlasSprite[] miningProgressSprites = new TextureAtlasSprite[10];
    private boolean shouldRebuildStaticEntities;
    private RenderTarget entityOutlineRenderTarget;
    private PostChain entityOutline;
    private double prevCameraX = Double.MIN_VALUE;
    private double prevCameraY = Double.MIN_VALUE;
    private double prevCameraZ = Double.MIN_VALUE;
    private double cameraX = Double.MIN_VALUE;
    private double cameraY = Double.MIN_VALUE;
    private double cameraZ = Double.MIN_VALUE;
    private int prevCameraChunkX = Integer.MIN_VALUE;
    private int prevCameraChunkY = Integer.MIN_VALUE;
    private int prevCameraChunkZ = Integer.MIN_VALUE;
    private final ChunkBufferBuilders chunkBufferBuilders;
    private final BufferUploader chunkBufferUploader = new BufferUploader();
    private final VertexBufferUploader chunkVertexBufferUploader = new VertexBufferUploader();
    private int lastViewDistance = -1;
    private int entityRenderCooldown = 2;
    private int entityCount;
    private int renderedEntityCount;
    private int culledEntityCount;
    IntBuffer occlusionQueryBuffer = MemoryTracker.createIntBuffer(64);
    private int chunkCount;
    private int invisibleChunkCount;
    private int occludedChunkCount;
    private int compiledChunkCount;
    private int emptyChunkCount;
    private int chunkCheckIndex;
    private List chunksInCurrentLayer = Lists.newArrayListWithCapacity(18496);
    private ChunkRenderer[] chunkRenderers = new ChunkRenderer[]{new ChunkRenderer(), new ChunkRenderer(), new ChunkRenderer(), new ChunkRenderer()};
    int cullStep;

    public WorldRenderer(Minecraft var1) {
        this.minecraft = var1;
        this.entityRenderDispatcher = var1.getEntityRenderDispatcher();
        this.textureManager = var1.getTextureManager();
        this.textureManager.bind(WORLD_BORDER_LOCATION);
        GL11.glTexParameteri(3553, 10242, 10497);
        GL11.glTexParameteri(3553, 10243, 10497);
        GlStateManager.bindTexture(0);
        this.reloadMiningProgressTextures();
        this.chunksGlList = MemoryTracker.getLists(18496 * BlockLayer.values().length);
        this.chunkBoundsGlList = MemoryTracker.getLists(18496);
        this.shouldRebuildStaticEntities = false;
        this.reloadGlArbOcclusion(false);
        this.starsGlList = MemoryTracker.getLists(3);
        GlStateManager.pushMatrix();
        GL11.glNewList(this.starsGlList, 4864);
        this.renderStars();
        GL11.glEndList();
        GlStateManager.popMatrix();
        Tesselator var2 = Tesselator.getInstance();
        BufferBuilder var3 = var2.getBuffer();
        this.lightSkyGlList = this.starsGlList + 1;
        GL11.glNewList(this.lightSkyGlList, 4864);
        byte var5 = 64;
        int var6 = 256 / var5 + 2;
        float var4 = 16.0F;

        for (int var7 = -var5 * var6; var7 <= var5 * var6; var7 += var5) {
            for (int var8 = -var5 * var6; var8 <= var5 * var6; var8 += var5) {
                var3.begin();
                var3.vertex(var7 + 0, var4, var8 + 0);
                var3.vertex(var7 + var5, var4, var8 + 0);
                var3.vertex(var7 + var5, var4, var8 + var5);
                var3.vertex(var7 + 0, var4, var8 + var5);
                var2.end();
            }
        }

        GL11.glEndList();
        this.darkSkyGlList = this.starsGlList + 2;
        GL11.glNewList(this.darkSkyGlList, 4864);
        var4 = -16.0F;
        var3.begin();

        for (int var10 = -var5 * var6; var10 <= var5 * var6; var10 += var5) {
            for (int var11 = -var5 * var6; var11 <= var5 * var6; var11 += var5) {
                var3.vertex(var10 + var5, var4, var11 + 0);
                var3.vertex(var10 + 0, var4, var11 + 0);
                var3.vertex(var10 + 0, var4, var11 + var5);
                var3.vertex(var10 + var5, var4, var11 + var5);
            }
        }

        var2.end();
        GL11.glEndList();
        this.chunkBufferBuilders = new ChunkBufferBuilders();
    }

    private void reloadGlArbOcclusion(boolean var1) {
        this.occlusion = OpenGlCapabilities.glArbOcclusionQuery() && this.minecraft.options.advancedOpengl;
        if (this.occlusion && !var1) {
            ((Buffer)this.occlusionQueryBuffer).clear();
            this.occlusionBuffer = MemoryTracker.createIntBuffer(18496);
            ((Buffer)this.occlusionBuffer).clear();
            ((Buffer)this.occlusionBuffer).position(0);
            ((Buffer)this.occlusionBuffer).limit(18496);
            ARBOcclusionQuery.glGenQueriesARB(this.occlusionBuffer);
        }
    }

    @Override
    public void reload(ResourceManager var1) {
        this.reloadMiningProgressTextures();
    }

    protected void reloadMiningProgressTextures() {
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

    private void renderStars() {
        Random var1 = new Random(10842L);
        Tesselator var2 = Tesselator.getInstance();
        BufferBuilder var3 = var2.getBuffer();
        var3.begin();

        for (int var4 = 0; var4 < 1500; var4++) {
            double var5 = var1.nextFloat() * 2.0F - 1.0F;
            double var7 = var1.nextFloat() * 2.0F - 1.0F;
            double var9 = var1.nextFloat() * 2.0F - 1.0F;
            double var11 = 0.15F + var1.nextFloat() * 0.1F;
            double var13 = var5 * var5 + var7 * var7 + var9 * var9;
            if (var13 < 1.0 && var13 > 0.01) {
                var13 = 1.0 / Math.sqrt(var13);
                var5 *= var13;
                var7 *= var13;
                var9 *= var13;
                double var15 = var5 * 100.0;
                double var17 = var7 * 100.0;
                double var19 = var9 * 100.0;
                double var21 = Math.atan2(var5, var9);
                double var23 = Math.sin(var21);
                double var25 = Math.cos(var21);
                double var27 = Math.atan2(Math.sqrt(var5 * var5 + var9 * var9), var7);
                double var29 = Math.sin(var27);
                double var31 = Math.cos(var27);
                double var33 = var1.nextDouble() * Math.PI * 2.0;
                double var35 = Math.sin(var33);
                double var37 = Math.cos(var33);

                for (int var39 = 0; var39 < 4; var39++) {
                    double var40 = 0.0;
                    double var42 = ((var39 & 2) - 1) * var11;
                    double var44 = ((var39 + 1 & 2) - 1) * var11;
                    double var46 = var40;
                    double var48 = var42 * var37 - var44 * var35;
                    double var50 = var44 * var37 + var42 * var35;
                    double var52 = var50;
                    double var54 = var48 * var29 + var46 * var31;
                    double var56 = var46 * var29 - var48 * var31;
                    double var58 = var56 * var23 - var52 * var25;
                    double var60 = var54;
                    double var62 = var52 * var23 + var56 * var25;
                    var3.vertex(var15 + var58, var17 + var60, var19 + var62);
                }
            }
        }

        var2.end();
    }

    public void setWorld(ClientWorld var1) {
        if (this.world != null) {
            this.world.removeEventListener(this);
        }

        this.prevCameraX = -9999.0;
        this.prevCameraY = -9999.0;
        this.prevCameraZ = -9999.0;
        this.cameraX = -9999.0;
        this.cameraY = -9999.0;
        this.cameraZ = -9999.0;
        this.prevCameraChunkX = -9999;
        this.prevCameraChunkY = -9999;
        this.prevCameraChunkZ = -9999;
        this.entityRenderDispatcher.setWorld(var1);
        this.world = var1;
        if (var1 != null) {
            var1.addEventListener(this);
            this.reload();
        }
    }

    public void reload() {
        if (this.world != null) {
            Blocks.LEAVES.setCulling(this.minecraft.options.fancyGraphics);
            Blocks.LEAVES2.setCulling(this.minecraft.options.fancyGraphics);
            this.lastViewDistance = this.minecraft.options.viewDistance;
            if (this.chunks != null) {
                for (int var1 = 0; var1 < this.chunks.length; var1++) {
                    this.chunks[var1].delete();
                }
            }

            this.reloadGlArbOcclusion(this.occlusion);
            int var11 = this.lastViewDistance * 2 + 1;
            this.chunkCountX = var11;
            this.chunkCountY = 16;
            this.chunkCountZ = var11;
            int var2 = this.chunkCountX * this.chunkCountY * this.chunkCountZ;
            this.chunks = new RenderChunk[var2];
            this.sortedChunks = new RenderChunk[var2];
            int var3 = 0;
            int var4 = 0;
            int var5 = 0;
            this.minChunkX = 0;
            this.minChunkY = 0;
            this.minChunkZ = 0;
            this.maxChunkX = this.chunkCountX;
            this.maxChunkY = this.chunkCountY;
            this.maxChunkZ = this.chunkCountZ;

            for (int var6 = 0; var6 < this.dirtyChunks.size(); var6++) {
                ((RenderChunk)this.dirtyChunks.get(var6)).setDirty(false);
            }

            this.dirtyChunks.clear();
            this.blockEntitiesToBeRendered.clear();
            this.notifyEntityChanged();

            for (int var12 = 0; var12 < this.chunkCountX; var12++) {
                for (int var7 = 0; var7 < this.chunkCountY; var7++) {
                    for (int var8 = 0; var8 < this.chunkCountZ; var8++) {
                        int var9 = (var8 * this.chunkCountY + var7) * this.chunkCountX + var12;
                        BlockPos var10 = new BlockPos(var12, var7, var8).scale(16);
                        this.chunks[var9] = new RenderChunk(this.world, this.blockEntitiesToBeRendered, var10, this.chunksGlList + var3, var5++);
                        if (this.occlusion) {
                            this.chunks[var9].setBoundsRenderer(new ChunkBoundsRenderer(this.chunkBoundsGlList + var4, this.occlusionBuffer.get(var5), var10));
                        }

                        this.sortedChunks[var9] = this.chunks[var9];
                        this.dirtyChunks.add(this.chunks[var9]);
                        var3 += BlockLayer.values().length;
                        var4++;
                    }
                }
            }

            if (this.world != null) {
                Entity var13 = this.minecraft.getCamera();
                if (var13 != null) {
                    this.sortChunks(MathHelper.floor(var13.x), MathHelper.floor(var13.y), MathHelper.floor(var13.z));
                    Arrays.sort(this.sortedChunks, new DistanceChunkSorter(var13));
                }
            }

            this.entityRenderCooldown = 2;
        }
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

                for (int var23 = 0; var23 < var17.size(); var23++) {
                    Entity var27 = (Entity)var17.get(var23);
                    boolean var20 = this.minecraft.getCamera() instanceof LivingEntity && ((LivingEntity)this.minecraft.getCamera()).isSleeping();
                    boolean var21 = var27.shouldRender(var4, var6, var8)
                        && (var27.ignoreCameraFrustum || var2.isVisible(var27.getShape()) || var27.rider == this.minecraft.player)
                        && var27 instanceof PlayerEntity;
                    if ((var27 != this.minecraft.getCamera() || this.minecraft.options.perspective != 0 || var20) && var21) {
                        this.entityRenderDispatcher.render(var27, var3);
                    }
                }

                this.entityRenderDispatcher.setSolidRender(false);
                Lighting.turnOn();
                GlStateManager.depthMask(false);
                this.entityOutline.process(var3);
                GlStateManager.depthMask(true);
                this.minecraft.getRenderTarget().bindWrite(false);
                GlStateManager.enableFog();
                GlStateManager.depthFunc(515);
                GlStateManager.enableDepthTest();
                GlStateManager.enableAlphaTest();
            }

            this.world.profiler.swap("entities");

            for (int var24 = 0; var24 < var17.size(); var24++) {
                Entity var28 = (Entity)var17.get(var24);
                boolean var30 = this.entityRenderDispatcher.shouldRender(var28, var2, var4, var6, var8) || var28.rider == this.minecraft.player;
                if (var30) {
                    boolean var34 = this.minecraft.getCamera() instanceof LivingEntity ? ((LivingEntity)this.minecraft.getCamera()).isSleeping() : false;
                    if (var28 == this.minecraft.getCamera() && this.minecraft.options.perspective == 0 && !var34
                        || var28.y >= 0.0 && var28.y < 256.0 && !this.world.isChunkLoaded(new BlockPos(var28))) {
                        continue;
                    }

                    this.renderedEntityCount++;
                    this.entityRenderDispatcher.render(var28, var3);
                }

                if (!var30 && var28 instanceof WitherSkullEntity) {
                    this.minecraft.getEntityRenderDispatcher().renderNameTag(var28, var3);
                }
            }

            this.world.profiler.swap("blockentities");
            Lighting.turnOn();

            for (int var25 = 0; var25 < this.blockEntitiesToBeRendered.size(); var25++) {
                BlockEntityRenderDispatcher.INSTANCE.render((BlockEntity)this.blockEntitiesToBeRendered.get(var25), var3, -1);
            }

            this.setupMiningProgressState();
            Iterator var26 = this.customMiningProgress.values().iterator();

            while (var26.hasNext()) {
                BlockMiningProgress var29 = (BlockMiningProgress)var26.next();
                BlockPos var31 = var29.getPos();
                BlockEntity var35 = this.world.getBlockEntity(var31);
                if (var35 instanceof ChestBlockEntity) {
                    ChestBlockEntity var22 = (ChestBlockEntity)var35;
                    if (var22.westNeighbor != null) {
                        var31 = var31.offset(Direction.WEST);
                        var35 = this.world.getBlockEntity(var31);
                    } else if (var22.northNeighbor != null) {
                        var31 = var31.offset(Direction.NORTH);
                        var35 = this.world.getBlockEntity(var31);
                    }
                }

                if (var35 != null) {
                    BlockEntityRenderDispatcher.INSTANCE.render(var35, var3, var29.getProgress());
                } else {
                    var26.remove();
                }
            }

            this.restoreMiningProgressState();
            this.minecraft.gameRenderer.disableLightMap();
            this.world.profiler.pop();
        }
    }

    public String getChunkDebugInfo() {
        return "C: "
            + this.compiledChunkCount
            + "/"
            + this.chunkCount
            + ". F: "
            + this.invisibleChunkCount
            + ", O: "
            + this.occludedChunkCount
            + ", E: "
            + this.emptyChunkCount;
    }

    public String getEntityDebugInfo() {
        return "E: "
            + this.renderedEntityCount
            + "/"
            + this.entityCount
            + ". B: "
            + this.culledEntityCount
            + ", I: "
            + (this.entityCount - this.culledEntityCount - this.renderedEntityCount);
    }

    @Override
    public void notifyEntityChanged() {
        this.shouldRebuildStaticEntities = true;
    }

    private void sortChunks(int var1, int var2, int var3) {
        var1 -= 8;
        var2 -= 8;
        var3 -= 8;
        this.minChunkX = Integer.MAX_VALUE;
        this.minChunkY = Integer.MAX_VALUE;
        this.minChunkZ = Integer.MAX_VALUE;
        this.maxChunkX = Integer.MIN_VALUE;
        this.maxChunkY = Integer.MIN_VALUE;
        this.maxChunkZ = Integer.MIN_VALUE;
        int var4 = this.chunkCountX * 16;
        int var5 = var4 / 2;

        for (int var6 = 0; var6 < this.chunkCountX; var6++) {
            int var7 = var6 * 16;
            int var8 = var7 + var5 - var1;
            if (var8 < 0) {
                var8 -= var4 - 1;
            }

            var8 /= var4;
            var7 -= var8 * var4;
            if (var7 < this.minChunkX) {
                this.minChunkX = var7;
            }

            if (var7 > this.maxChunkX) {
                this.maxChunkX = var7;
            }

            for (int var9 = 0; var9 < this.chunkCountZ; var9++) {
                int var10 = var9 * 16;
                int var11 = var10 + var5 - var3;
                if (var11 < 0) {
                    var11 -= var4 - 1;
                }

                var11 /= var4;
                var10 -= var11 * var4;
                if (var10 < this.minChunkZ) {
                    this.minChunkZ = var10;
                }

                if (var10 > this.maxChunkZ) {
                    this.maxChunkZ = var10;
                }

                for (int var12 = 0; var12 < this.chunkCountY; var12++) {
                    int var13 = var12 * 16;
                    if (var13 < this.minChunkY) {
                        this.minChunkY = var13;
                    }

                    if (var13 > this.maxChunkY) {
                        this.maxChunkY = var13;
                    }

                    RenderChunk var14 = this.chunks[(var9 * this.chunkCountY + var12) * this.chunkCountX + var6];
                    boolean var15 = var14.isDirty();
                    var14.setOrigin(new BlockPos(var7, var13, var10));
                    if (!var15 && var14.isDirty() && !this.dirtyChunks.contains(var14)) {
                        this.dirtyChunks.add(var14);
                    }
                }
            }
        }
    }

    public int render(Entity var1, BlockLayer var2, double var3, int var5) {
        this.world.profiler.push("sortchunks");

        for (int var6 = 0; var6 < 10; var6++) {
            this.chunkCheckIndex = (this.chunkCheckIndex + 1) % this.chunks.length;
            RenderChunk var7 = this.chunks[this.chunkCheckIndex];
            if (var7.isDirty() && !this.dirtyChunks.contains(var7)) {
                this.dirtyChunks.add(var7);
            }
        }

        if (this.minecraft.options.viewDistance != this.lastViewDistance) {
            this.reload();
        }

        if (var2 == BlockLayer.SOLID) {
            this.chunkCount = 0;
            this.invisibleChunkCount = 0;
            this.occludedChunkCount = 0;
            this.compiledChunkCount = 0;
            this.emptyChunkCount = 0;
        }

        double var42 = var1.prevX + (var1.x - var1.prevX) * var3;
        double var8 = var1.prevY + (var1.y - var1.prevY) * var3;
        double var10 = var1.prevZ + (var1.z - var1.prevZ) * var3;
        double var12 = var1.x - this.prevCameraX;
        double var14 = var1.y - this.prevCameraY;
        double var16 = var1.z - this.prevCameraZ;
        if (this.prevCameraChunkX != var1.chunkX
            || this.prevCameraChunkY != var1.chunkY
            || this.prevCameraChunkZ != var1.chunkZ
            || var12 * var12 + var14 * var14 + var16 * var16 > 16.0) {
            this.prevCameraX = var1.x;
            this.prevCameraY = var1.y;
            this.prevCameraZ = var1.z;
            this.prevCameraChunkX = var1.chunkX;
            this.prevCameraChunkY = var1.chunkY;
            this.prevCameraChunkZ = var1.chunkZ;
            this.sortChunks(MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z));
            Arrays.sort(this.sortedChunks, new DistanceChunkSorter(var1));
        }

        double var18 = var1.x - this.cameraX;
        double var20 = var1.y - this.cameraY;
        double var22 = var1.z - this.cameraZ;
        if (var18 * var18 + var20 * var20 + var22 * var22 > 1.0) {
            this.cameraX = var1.x;
            this.cameraY = var1.y;
            this.cameraZ = var1.z;

            for (int var24 = 0; var24 < 27; var24++) {
                BufferBuilder var25 = this.chunkBufferBuilders.get(BlockLayer.TRANSLUCENT);
                this.sortedChunks[var24].rebuildTranslucent((float)var1.x, (float)var1.y + var1.getEyeHeight(), (float)var1.z, var25);
                this.m_66385106(BlockLayer.TRANSLUCENT, var25, this.sortedChunks[var24]);
            }
        }

        Lighting.turnOff();
        int var43 = 0;
        if (this.occlusion && var5 == 2 && var2 == BlockLayer.SOLID) {
            int var45 = 0;
            int var26 = 16;
            this.checkOcclusionQueries(var45, var26);

            for (int var27 = var45; var27 < var26; var27++) {
                this.sortedChunks[var27].getBoundsRenderer().setOccluded(true);
            }

            this.world.profiler.swap("render");
            var43 += this.renderChunks(var45, var26, var2, var3);

            do {
                this.world.profiler.swap("occ");
                var45 = var26;
                var26 *= 2;
                if (var26 > this.sortedChunks.length) {
                    var26 = this.sortedChunks.length;
                }

                GlStateManager.disableTexture();
                GlStateManager.disableLighting();
                GlStateManager.disableAlphaTest();
                GlStateManager.disableFog();
                GlStateManager.colorMask(false, false, false, false);
                GlStateManager.depthMask(false);
                this.world.profiler.push("check");
                this.checkOcclusionQueries(var45, var26);
                this.world.profiler.pop();
                GlStateManager.pushMatrix();
                float var47 = 0.0F;
                float var28 = 0.0F;
                float var29 = 0.0F;

                for (int var30 = var45; var30 < var26; var30++) {
                    if (this.sortedChunks[var30].isEmpty()) {
                        this.sortedChunks[var30].setVisible(false);
                    } else {
                        ChunkBoundsRenderer var31 = this.sortedChunks[var30].getBoundsRenderer();
                        if (!this.sortedChunks[var30].isVisible()) {
                            var31.setOccluded(true);
                        }

                        if (this.sortedChunks[var30].isVisible() && !var31.isPending()) {
                            float var32 = MathHelper.sqrt(this.sortedChunks[var30].squaredDistanceToCenter(var1));
                            int var33 = (int)(1.0F + var32 / 128.0F);
                            if (this.ticks % var33 == var30 % var33) {
                                RenderChunk var34 = this.sortedChunks[var30];
                                BlockPos var35 = var34.getEdge();
                                float var36 = (float)(var35.getX() - var42);
                                float var37 = (float)(var35.getY() - var8);
                                float var38 = (float)(var35.getZ() - var10);
                                float var39 = var36 - var47;
                                float var40 = var37 - var28;
                                float var41 = var38 - var29;
                                if (var39 != 0.0F || var40 != 0.0F || var41 != 0.0F) {
                                    GlStateManager.translatef(var39, var40, var41);
                                    var47 += var39;
                                    var28 += var40;
                                    var29 += var41;
                                }

                                this.world.profiler.push("bb");
                                var31.render();
                                this.world.profiler.pop();
                                var31.setPending(true);
                            }
                        }
                    }
                }

                GlStateManager.popMatrix();
                GlStateManager.colorMask(true, true, true, true);
                GlStateManager.depthMask(true);
                GlStateManager.enableTexture();
                GlStateManager.enableAlphaTest();
                GlStateManager.enableFog();
                this.world.profiler.swap("render");
                var43 += this.renderChunks(var45, var26, var2, var3);
            } while (var26 < this.sortedChunks.length);
        } else {
            this.world.profiler.swap("render");
            var43 += this.renderChunks(0, this.sortedChunks.length, var2, var3);
        }

        this.world.profiler.pop();
        return var43;
    }

    private void checkOcclusionQueries(int var1, int var2) {
        for (int var3 = var1; var3 < var2; var3++) {
            this.sortedChunks[var3].getBoundsRenderer().queryGlArbOcclusion(this.occlusionQueryBuffer);
        }
    }

    private int renderChunks(int var1, int var2, BlockLayer var3, double var4) {
        this.chunksInCurrentLayer.clear();
        int var6 = 0;
        int var7 = var1;
        int var8 = var2;
        byte var9 = 1;
        if (var3 == BlockLayer.TRANSLUCENT) {
            var7 = this.sortedChunks.length - 1 - var1;
            var8 = this.sortedChunks.length - 1 - var2;
            var9 = -1;
        }

        for (int var10 = var7; var10 != var8; var10 += var9) {
            if (var3 == BlockLayer.SOLID) {
                this.chunkCount++;
                if (this.sortedChunks[var10].hasBlocks(var3)) {
                    this.emptyChunkCount++;
                } else if (!this.sortedChunks[var10].isVisible()) {
                    this.invisibleChunkCount++;
                } else if (this.occlusion && !this.sortedChunks[var10].getBoundsRenderer().isOccluded()) {
                    this.occludedChunkCount++;
                } else {
                    this.compiledChunkCount++;
                }
            }

            if (!this.sortedChunks[var10].hasBlocks(var3)
                && this.sortedChunks[var10].isVisible()
                && (!this.occlusion || this.sortedChunks[var10].getBoundsRenderer().isOccluded())) {
                int var11 = this.sortedChunks[var10].getGlList(var3.ordinal());
                if (var11 >= 0) {
                    this.chunksInCurrentLayer.add(this.sortedChunks[var10]);
                    var6++;
                }
            }
        }

        Entity var22 = this.minecraft.getCamera();
        double var23 = var22.prevX + (var22.x - var22.prevX) * var4;
        double var13 = var22.prevY + (var22.y - var22.prevY) * var4;
        double var15 = var22.prevZ + (var22.z - var22.prevZ) * var4;
        int var17 = 0;

        for (int var18 = 0; var18 < this.chunkRenderers.length; var18++) {
            this.chunkRenderers[var18].clear();
        }

        for (int var24 = 0; var24 < this.chunksInCurrentLayer.size(); var24++) {
            RenderChunk var19 = (RenderChunk)this.chunksInCurrentLayer.get(var24);
            int var20 = -1;

            for (int var21 = 0; var21 < var17; var21++) {
                if (this.chunkRenderers[var21].isAt(var19.getEdge())) {
                    var20 = var21;
                }
            }

            if (var20 < 0) {
                var20 = var17++;
                this.chunkRenderers[var20].init(var19.getEdge(), var23, var13, var15);
            }

            if (GLX.useVbo()) {
                this.chunkRenderers[var20].addChunk(var19);
            } else {
                this.chunkRenderers[var20].addGlList(var19.getGlList(var3.ordinal()));
            }
        }

        int var25 = MathHelper.floor(var23);
        int var26 = MathHelper.floor(var15);
        int var27 = var25 - (var25 & 1023);
        int var28 = var26 - (var26 & 1023);
        Arrays.sort(this.chunkRenderers, new DistanceChunkRendererSorter(var27, var28));
        this.renderLastChunks(var3);
        return var6;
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

        for (int var2 = 0; var2 < this.chunkRenderers.length; var2++) {
            this.chunkRenderers[var2].renderLayer(var1);
        }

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
            this.updateMiningProgress(this.customMiningProgress.values().iterator());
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
            GlStateManager.callList(this.lightSkyGlList);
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

                for (int var34 = 0; var34 <= var31; var34++) {
                    float var38 = var34 * (float) Math.PI * 2.0F / var31;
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
            GlStateManager.translatef(var28, var29, var32);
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
                GlStateManager.callList(this.starsGlList);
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
                GlStateManager.callList(this.darkSkyGlList);
                GlStateManager.popMatrix();
                var29 = 1.0F;
                var32 = -((float)(var27 + 65.0));
                var35 = -var29;
                float var40 = var32;
                var24.begin();
                var24.color(0, 255);
                var24.vertex(-var29, var40, var29);
                var24.vertex(var29, var40, var29);
                var24.vertex(var29, var35, var29);
                var24.vertex(-var29, var35, var29);
                var24.vertex(-var29, var35, -var29);
                var24.vertex(var29, var35, -var29);
                var24.vertex(var29, var40, -var29);
                var24.vertex(-var29, var40, -var29);
                var24.vertex(var29, var35, -var29);
                var24.vertex(var29, var35, var29);
                var24.vertex(var29, var40, var29);
                var24.vertex(var29, var40, -var29);
                var24.vertex(-var29, var40, -var29);
                var24.vertex(-var29, var40, var29);
                var24.vertex(-var29, var35, var29);
                var24.vertex(-var29, var35, -var29);
                var24.vertex(-var29, var35, -var29);
                var24.vertex(-var29, var35, var29);
                var24.vertex(var29, var35, var29);
                var24.vertex(var29, var35, -var29);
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
            if (this.minecraft.options.fancyGraphics) {
                this.renderFancyClouds(var1, var2);
            } else {
                GlStateManager.disableCull();
                float var3 = (float)(this.minecraft.getCamera().prevY + (this.minecraft.getCamera().y - this.minecraft.getCamera().prevY) * var1);
                byte var4 = 32;
                int var5 = 256 / var4;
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
                float var22 = (float)(var15 * var26);
                float var23 = (float)(var17 * var26);
                var7.begin();
                var7.color(var9, var10, var11, 0.8F);

                for (int var24 = -var4 * var5; var24 < var4 * var5; var24 += var4) {
                    for (int var25 = -var4 * var5; var25 < var4 * var5; var25 += var4) {
                        var7.vertex(var24 + 0, var21, var25 + var4, (var24 + 0) * var26 + var22, (var25 + var4) * var26 + var23);
                        var7.vertex(var24 + var4, var21, var25 + var4, (var24 + var4) * var26 + var22, (var25 + var4) * var26 + var23);
                        var7.vertex(var24 + var4, var21, var25 + 0, (var24 + var4) * var26 + var22, (var25 + 0) * var26 + var23);
                        var7.vertex(var24 + 0, var21, var25 + 0, (var24 + 0) * var26 + var22, (var25 + 0) * var26 + var23);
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
        double var10 = (this.minecraft.getCamera().lastX + (this.minecraft.getCamera().x - this.minecraft.getCamera().lastX) * var1 + var8 * 0.03F) / var6;
        double var12 = (this.minecraft.getCamera().lastZ + (this.minecraft.getCamera().z - this.minecraft.getCamera().lastZ) * var1) / var6 + 0.33F;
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
        GlStateManager.scalef(var6, 1.0F, var6);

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
                    if (var14 > -var7 - 1.0F) {
                        var5.color(var18 * 0.7F, var19 * 0.7F, var20 * 0.7F, 0.8F);
                        var5.normal(0.0F, -1.0F, 0.0F);
                        var5.vertex(var34 + 0.0F, var14 + 0.0F, var35 + 8.0F, (var32 + 0.0F) * 0.00390625F + var40, (var33 + 8.0F) * 0.00390625F + var41);
                        var5.vertex(var34 + 8.0F, var14 + 0.0F, var35 + 8.0F, (var32 + 8.0F) * 0.00390625F + var40, (var33 + 8.0F) * 0.00390625F + var41);
                        var5.vertex(var34 + 8.0F, var14 + 0.0F, var35 + 0.0F, (var32 + 8.0F) * 0.00390625F + var40, (var33 + 0.0F) * 0.00390625F + var41);
                        var5.vertex(var34 + 0.0F, var14 + 0.0F, var35 + 0.0F, (var32 + 0.0F) * 0.00390625F + var40, (var33 + 0.0F) * 0.00390625F + var41);
                    }

                    if (var14 <= var7 + 1.0F) {
                        var5.color(var18, var19, var20, 0.8F);
                        var5.normal(0.0F, 1.0F, 0.0F);
                        var5.vertex(
                            var34 + 0.0F, var14 + var7 - 9.765625E-4F, var35 + 8.0F, (var32 + 0.0F) * 0.00390625F + var40, (var33 + 8.0F) * 0.00390625F + var41
                        );
                        var5.vertex(
                            var34 + 8.0F, var14 + var7 - 9.765625E-4F, var35 + 8.0F, (var32 + 8.0F) * 0.00390625F + var40, (var33 + 8.0F) * 0.00390625F + var41
                        );
                        var5.vertex(
                            var34 + 8.0F, var14 + var7 - 9.765625E-4F, var35 + 0.0F, (var32 + 8.0F) * 0.00390625F + var40, (var33 + 0.0F) * 0.00390625F + var41
                        );
                        var5.vertex(
                            var34 + 0.0F, var14 + var7 - 9.765625E-4F, var35 + 0.0F, (var32 + 0.0F) * 0.00390625F + var40, (var33 + 0.0F) * 0.00390625F + var41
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
                                var14 + var7,
                                var35 + 8.0F,
                                (var32 + var36 + 0.5F) * 0.00390625F + var40,
                                (var33 + 8.0F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + var36 + 0.0F,
                                var14 + var7,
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
                                var14 + var7,
                                var35 + 8.0F,
                                (var32 + var42 + 0.5F) * 0.00390625F + var40,
                                (var33 + 8.0F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + var42 + 1.0F - 9.765625E-4F,
                                var14 + var7,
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
                                var14 + var7,
                                var35 + var43 + 0.0F,
                                (var32 + 0.0F) * 0.00390625F + var40,
                                (var33 + var43 + 0.5F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + 8.0F,
                                var14 + var7,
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
                                var14 + var7,
                                var35 + var44 + 1.0F - 9.765625E-4F,
                                (var32 + 0.0F) * 0.00390625F + var40,
                                (var33 + var44 + 0.5F) * 0.00390625F + var41
                            );
                            var5.vertex(
                                var34 + 8.0F,
                                var14 + var7,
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

    private void m_01526377(BufferBuilder var1, int var2, RenderChunk var3) {
        GL11.glNewList(var2, 4864);
        GlStateManager.pushMatrix();
        var3.glMultMatrix();
        this.chunkBufferUploader.end(var1, var1.getLimit());
        GlStateManager.popMatrix();
        GL11.glEndList();
    }

    private void m_58688556(BufferBuilder var1, VertexBuffer var2) {
        this.chunkVertexBufferUploader.setBuffer(var2);
        this.chunkVertexBufferUploader.end(var1, var1.getLimit());
    }

    private void m_66385106(BlockLayer var1, BufferBuilder var2, RenderChunk var3) {
        if (GLX.useVbo()) {
            this.m_58688556(var2, var3.getBuffer(var1.ordinal()));
        } else {
            this.m_01526377(var2, var3.getGlList(var1.ordinal()), var3);
        }

        var2.offset(0.0, 0.0, 0.0);
    }

    private void m_44701581(RenderChunk var1, ChunkBufferBuilders var2) {
        for (BlockLayer var6 : BlockLayer.values()) {
            if (var1.hasLayer(var6)) {
                this.m_66385106(var6, var2.get(var6), var1);
            }
        }
    }

    public void compileChunksUntil(long var1, Entity var3) {
        if (this.dirtyChunks.size() != 0) {
            Collections.sort(this.dirtyChunks, new DirtyChunkSorter(var3));

            while (!this.compileChunks(var3) && var1 != 0L) {
                long var4 = var1 - System.nanoTime();
                if (var4 < 0L || var4 > 1000000000L) {
                    break;
                }
            }
        }
    }

    private boolean compileChunks(Entity var1) {
        if (this.dirtyChunks.size() == 0) {
            return true;
        }

        RenderChunk var2 = (RenderChunk)this.dirtyChunks.get(this.dirtyChunks.size() - 1);
        if (!var2.isVisible()) {
            return true;
        }

        try {
            this.world.profiler.push("chunkRebuild");
            var2.compile((float)var1.x, (float)var1.y + var1.getEyeHeight(), (float)var1.z, this.chunkBufferBuilders);
            if (!var2.isEmpty()) {
                this.m_44701581(var2, this.chunkBufferBuilders);
            }

            var2.setDirty(false);
            this.dirtyChunks.remove(this.dirtyChunks.size() - 1);
            this.world.profiler.pop();
            return false;
        } catch (Throwable var7) {
            CrashReport var4 = CrashReport.of(var7, "Rebuilding primary chunks");
            CrashReportCategory var5 = var4.addCategory("Chunk being rebuilt");
            BlockPos var6 = var2.getOrigin();
            var5.add("Renderchunk location", new WorldRenderer__14597591(this, var6));
            throw new CrashException(var4);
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
                if (var14 * var14 + var16 * var16 + var18 * var18 > 1024.0) {
                    var11.remove();
                } else {
                    BlockState var20 = this.world.getBlockState(var13);
                    if (var20.getBlock().getMaterial() != Material.AIR) {
                        int var21 = var12.getProgress();
                        TextureAtlasSprite var22 = this.miningProgressSprites[var21];
                        BlockRenderDispatcher var23 = this.minecraft.getBlockRenderDispatcher();
                        var23.renderMiningProgress(var20, var13, var22, this.world);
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
                renderOutline(var7.getOutlineShape(this.world, var6).grown(var5, var5, var5).moved(-var8, -var10, -var12), -1);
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
        int var7 = MathHelper.floorDiv(var1, 16);
        int var8 = MathHelper.floorDiv(var2, 16);
        int var9 = MathHelper.floorDiv(var3, 16);
        int var10 = MathHelper.floorDiv(var4, 16);
        int var11 = MathHelper.floorDiv(var5, 16);
        int var12 = MathHelper.floorDiv(var6, 16);

        for (int var13 = var7; var13 <= var10; var13++) {
            int var14 = var13 % this.chunkCountX;
            if (var14 < 0) {
                var14 += this.chunkCountX;
            }

            for (int var15 = var8; var15 <= var11; var15++) {
                int var16 = var15 % this.chunkCountY;
                if (var16 < 0) {
                    var16 += this.chunkCountY;
                }

                for (int var17 = var9; var17 <= var12; var17++) {
                    int var18 = var17 % this.chunkCountZ;
                    if (var18 < 0) {
                        var18 += this.chunkCountZ;
                    }

                    int var19 = (var18 * this.chunkCountY + var16) * this.chunkCountX + var14;
                    RenderChunk var20 = this.chunks[var19];
                    if (var20 != null && !var20.isDirty() && !this.dirtyChunks.contains(var20)) {
                        this.dirtyChunks.add(var20);
                        var20.setDirty(true);
                    }
                }
            }
        }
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

    public void cullChunks(Culler var1, float var2) {
        for (int var3 = this.cullStep; var3 < this.chunks.length; var3 += 16) {
            if (!this.chunks[var3].isEmpty() && !this.chunks[var3].isVisible()) {
                this.chunks[var3].cull(var1);
            }
        }

        this.cullStep++;
        this.cullStep &= -17;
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
                if (var17 * var17 + var19 * var19 + var21 * var21 > var23 * var23) {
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
        MemoryTracker.releaseList(this.chunksGlList);
    }

    @Override
    public void doGlobalEvent(int var1, BlockPos var2, int var3) {
        Random var4 = this.world.random;
        switch (var1) {
            case 1013:
            case 1018:
                if (this.minecraft.getCamera() != null) {
                    double var5 = var2.getX() - this.minecraft.getCamera().x;
                    double var7 = var2.getY() - this.minecraft.getCamera().y;
                    double var9 = var2.getZ() - this.minecraft.getCamera().z;
                    double var11 = Math.sqrt(var5 * var5 + var7 * var7 + var9 * var9);
                    double var13 = this.minecraft.getCamera().x;
                    double var15 = this.minecraft.getCamera().y;
                    double var17 = this.minecraft.getCamera().z;
                    if (var11 > 0.0) {
                        var13 += var5 / var11 * 2.0;
                        var15 += var7 / var11 * 2.0;
                        var17 += var9 / var11 * 2.0;
                    }

                    if (var1 == 1013) {
                        this.world.playSound(var13, var15, var17, "mob.wither.spawn", 1.0F, 1.0F, false);
                    } else {
                        this.world.playSound(var13, var15, var17, "mob.enderdragon.end", 5.0F, 1.0F, false);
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
                if (Math.random() < 0.5) {
                    this.world.playSound(var3, "random.door_open", 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                } else {
                    this.world.playSound(var3, "random.door_close", 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                }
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
        Map var4 = this.miningProgress;
        Block var5 = this.world.getBlockState(var2).getBlock();
        if (var5 instanceof ChestBlock || var5 instanceof EnderChestBlock || var5 instanceof SignBlock || var5 instanceof SkullBlock) {
            var4 = this.customMiningProgress;
        }

        if (var3 >= 0 && var3 < 10) {
            BlockMiningProgress var6 = (BlockMiningProgress)var4.get(var1);
            if (var6 == null || var6.getPos().getX() != var2.getX() || var6.getPos().getY() != var2.getY() || var6.getPos().getZ() != var2.getZ()) {
                var6 = new BlockMiningProgress(var1, var2);
                var4.put(var1, var6);
            }

            var6.setProgress(var3);
            var6.setLastUpdateTick(this.ticks);
        } else {
            var4.remove(var1);
        }
    }
}

