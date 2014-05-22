package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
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
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.particle.Particle;
import net.minecraft.client.render.Culler;
import net.minecraft.client.render.OpenGlCapabilities;
import net.minecraft.client.render.PostChain;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.shaders.ProgramManager;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.client.sound.instance.SoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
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
public class WorldRenderer implements WorldEventListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MOON_PHASES_LOCATION = new Identifier("textures/environment/moon_phases.png");
    private static final Identifier SUN_LOCATION = new Identifier("textures/environment/sun.png");
    private static final Identifier CLOUDS_LOCATION = new Identifier("textures/environment/clouds.png");
    private static final Identifier END_SKY_LOCATION = new Identifier("textures/environment/end_sky.png");
    private Minecraft minecraft;
    private final TextureManager textureManager;
    private List blockEntitiesToBeRendered = Lists.newArrayList();
    private ClientWorld world;
    private List dirtyChunks = Lists.newArrayList();
    private RenderChunk[] sortedChunks;
    private RenderChunk[] chunks;
    private int chunkCountX;
    private int chunkCountY;
    private int chunkCountZ;
    private int chunksGlList;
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
    private final Map playingSongs = Maps.newHashMap();
    private Sprite[] miningProgressSprites;
    private boolean shouldRebuildStaticEntities;
    private int glCallList;
    private RenderTarget entityOutlineRenderTarget;
    private PostChain entityOutline;
    private Identifier worldBorderTextureLocation = new Identifier("textures/misc/forcefield.png");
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
    private List chunksInCurrentLayer = Lists.newArrayList();
    private ChunkRenderer[] chunkRenderers = new ChunkRenderer[]{new ChunkRenderer(), new ChunkRenderer(), new ChunkRenderer(), new ChunkRenderer()};
    double prevCameraX = -9999.0;
    double prevCameraY = -9999.0;
    double prevCameraZ = -9999.0;
    double cameraX = -9999.0;
    double cameraY = -9999.0;
    double cameraZ = -9999.0;
    int prevCameraChunkX = -999;
    int prevCameraChunkY = -999;
    int prevCameraChunkZ = -999;
    int cullStep;

    public WorldRenderer(Minecraft var1) {
        this.minecraft = var1;
        this.textureManager = var1.getTextureManager();
        this.textureManager.bind(this.worldBorderTextureLocation);
        GL11.glTexParameteri(3553, 10242, 10497);
        GL11.glTexParameteri(3553, 10243, 10497);
        GL11.glBindTexture(3553, 0);
        byte var2 = 34;
        byte var3 = 16;
        this.chunksGlList = MemoryTracker.getLists(var2 * var2 * var3 * (BlockLayer.TRANSLUCENT.ordinal() + 2));
        this.shouldRebuildStaticEntities = false;
        this.glCallList = MemoryTracker.getLists(1);
        this.occlusion = OpenGlCapabilities.glArbOcclusionQuery();
        if (this.occlusion) {
            ((Buffer)this.occlusionQueryBuffer).clear();
            this.occlusionBuffer = MemoryTracker.createIntBuffer(var2 * var2 * var3);
            ((Buffer)this.occlusionBuffer).clear();
            ((Buffer)this.occlusionBuffer).position(0);
            ((Buffer)this.occlusionBuffer).limit(var2 * var2 * var3);
            ARBOcclusionQuery.glGenQueriesARB(this.occlusionBuffer);
        }

        this.starsGlList = MemoryTracker.getLists(3);
        GL11.glPushMatrix();
        GL11.glNewList(this.starsGlList, 4864);
        this.renderStars();
        GL11.glEndList();
        GL11.glPopMatrix();
        Tesselator var4 = Tesselator.INSTANCE;
        this.lightSkyGlList = this.starsGlList + 1;
        GL11.glNewList(this.lightSkyGlList, 4864);
        byte var6 = 64;
        int var7 = 256 / var6 + 2;
        float var5 = 16.0F;

        for (int var8 = -var6 * var7; var8 <= var6 * var7; var8 += var6) {
            for (int var9 = -var6 * var7; var9 <= var6 * var7; var9 += var6) {
                var4.begin();
                var4.vertex(var8 + 0, var5, var9 + 0);
                var4.vertex(var8 + var6, var5, var9 + 0);
                var4.vertex(var8 + var6, var5, var9 + var6);
                var4.vertex(var8 + 0, var5, var9 + var6);
                var4.end();
            }
        }

        GL11.glEndList();
        this.darkSkyGlList = this.starsGlList + 2;
        GL11.glNewList(this.darkSkyGlList, 4864);
        var5 = -16.0F;
        var4.begin();

        for (int var11 = -var6 * var7; var11 <= var6 * var7; var11 += var6) {
            for (int var12 = -var6 * var7; var12 <= var6 * var7; var12 += var6) {
                var4.vertex(var11 + var6, var5, var12 + 0);
                var4.vertex(var11 + 0, var5, var12 + 0);
                var4.vertex(var11 + 0, var5, var12 + var6);
                var4.vertex(var11 + var6, var5, var12 + var6);
            }
        }

        var4.end();
        GL11.glEndList();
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
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(770, 771, 0, 1);
            this.entityOutlineRenderTarget.draw(this.minecraft.width, this.minecraft.height, false);
            GL11.glDisable(3042);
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
        Tesselator var2 = Tesselator.INSTANCE;
        var2.begin();

        for (int var3 = 0; var3 < 1500; var3++) {
            double var4 = var1.nextFloat() * 2.0F - 1.0F;
            double var6 = var1.nextFloat() * 2.0F - 1.0F;
            double var8 = var1.nextFloat() * 2.0F - 1.0F;
            double var10 = 0.15F + var1.nextFloat() * 0.1F;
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
                double var32 = var1.nextDouble() * Math.PI * 2.0;
                double var34 = Math.sin(var32);
                double var36 = Math.cos(var32);

                for (int var38 = 0; var38 < 4; var38++) {
                    double var39 = 0.0;
                    double var41 = ((var38 & 2) - 1) * var10;
                    double var43 = ((var38 + 1 & 2) - 1) * var10;
                    double var45 = var39;
                    double var47 = var41 * var36 - var43 * var34;
                    double var49 = var43 * var36 + var41 * var34;
                    double var51 = var49;
                    double var53 = var47 * var28 + var45 * var30;
                    double var55 = var45 * var28 - var47 * var30;
                    double var57 = var55 * var22 - var51 * var24;
                    double var59 = var53;
                    double var61 = var51 * var22 + var55 * var24;
                    var2.vertex(var14 + var57, var16 + var59, var18 + var61);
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
        EntityRenderDispatcher.INSTANCE.setWorld(var1);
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

            int var7 = this.lastViewDistance * 2 + 1;
            this.chunkCountX = var7;
            this.chunkCountY = 16;
            this.chunkCountZ = var7;
            this.chunks = new RenderChunk[this.chunkCountX * this.chunkCountY * this.chunkCountZ];
            this.sortedChunks = new RenderChunk[this.chunkCountX * this.chunkCountY * this.chunkCountZ];
            int var2 = 0;
            int var3 = 0;
            this.minChunkX = 0;
            this.minChunkY = 0;
            this.minChunkZ = 0;
            this.maxChunkX = this.chunkCountX;
            this.maxChunkY = this.chunkCountY;
            this.maxChunkZ = this.chunkCountZ;

            for (int var4 = 0; var4 < this.dirtyChunks.size(); var4++) {
                ((RenderChunk)this.dirtyChunks.get(var4)).dirty = false;
            }

            this.dirtyChunks.clear();
            this.blockEntitiesToBeRendered.clear();
            this.notifyEntityChanged();

            for (int var8 = 0; var8 < this.chunkCountX; var8++) {
                for (int var5 = 0; var5 < this.chunkCountY; var5++) {
                    for (int var6 = 0; var6 < this.chunkCountZ; var6++) {
                        this.chunks[(var6 * this.chunkCountY + var5) * this.chunkCountX + var8] = new RenderChunk(
                            this.world, this.blockEntitiesToBeRendered, var8 * 16, var5 * 16, var6 * 16, this.chunksGlList + var2
                        );
                        if (this.occlusion) {
                            this.chunks[(var6 * this.chunkCountY + var5) * this.chunkCountX + var8].occlusionQuery = this.occlusionBuffer.get(var3);
                        }

                        this.chunks[(var6 * this.chunkCountY + var5) * this.chunkCountX + var8].occlusionQueryPending = false;
                        this.chunks[(var6 * this.chunkCountY + var5) * this.chunkCountX + var8].occlusionVisible = true;
                        this.chunks[(var6 * this.chunkCountY + var5) * this.chunkCountX + var8].visible = true;
                        this.chunks[(var6 * this.chunkCountY + var5) * this.chunkCountX + var8].id = var3++;
                        this.chunks[(var6 * this.chunkCountY + var5) * this.chunkCountX + var8].markDirty();
                        this.sortedChunks[(var6 * this.chunkCountY + var5) * this.chunkCountX + var8] = this.chunks[(var6 * this.chunkCountY + var5)
                                * this.chunkCountX
                            + var8];
                        this.dirtyChunks.add(this.chunks[(var6 * this.chunkCountY + var5) * this.chunkCountX + var8]);
                        var2 += BlockLayer.TRANSLUCENT.ordinal() + 2;
                    }
                }
            }

            if (this.world != null) {
                Entity var9 = this.minecraft.getCamera();
                if (var9 != null) {
                    this.sortChunks(MathHelper.floor(var9.x), MathHelper.floor(var9.y), MathHelper.floor(var9.z));
                    Arrays.sort(this.sortedChunks, new DistanceChunkSorter(var9));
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
            EntityRenderDispatcher.INSTANCE
                .prepare(
                    this.world,
                    this.minecraft.getTextureManager(),
                    this.minecraft.textRenderer,
                    this.minecraft.getCamera(),
                    this.minecraft.targetEntity,
                    this.minecraft.options,
                    var3
                );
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
            this.world.profiler.swap("staticentities");
            if (this.shouldRebuildStaticEntities) {
                EntityRenderDispatcher.offsetX = 0.0;
                EntityRenderDispatcher.offsetY = 0.0;
                EntityRenderDispatcher.offsetZ = 0.0;
                this.rebuildStaticEntities();
            }

            GL11.glMatrixMode(5888);
            GL11.glPushMatrix();
            GL11.glTranslated(-var11, -var13, -var15);
            GL11.glCallList(this.glCallList);
            GL11.glPopMatrix();
            EntityRenderDispatcher.offsetX = var11;
            EntityRenderDispatcher.offsetY = var13;
            EntityRenderDispatcher.offsetZ = var15;
            this.minecraft.gameRenderer.enableLightMap(var3);
            this.world.profiler.swap("global");
            List var17 = this.world.getEntities();
            this.entityCount = var17.size();

            for (int var18 = 0; var18 < this.world.globalEntities.size(); var18++) {
                Entity var19 = (Entity)this.world.globalEntities.get(var18);
                this.renderedEntityCount++;
                if (var19.shouldRender(var4, var6, var8)) {
                    EntityRenderDispatcher.INSTANCE.render(var19, var3);
                }
            }

            if (this.shouldRenderEntityOutlines()) {
                GL11.glDepthFunc(519);
                GL11.glDisable(2912);
                this.entityOutlineRenderTarget.clear();
                this.entityOutlineRenderTarget.bindWrite(false);
                this.world.profiler.swap("entityOutlines");
                Lighting.turnOff();
                EntityRenderDispatcher.INSTANCE.setSolidRender(true);

                for (int var23 = 0; var23 < var17.size(); var23++) {
                    Entity var26 = (Entity)var17.get(var23);
                    boolean var20 = this.minecraft.getCamera() instanceof LivingEntity && ((LivingEntity)this.minecraft.getCamera()).isSleeping();
                    boolean var21 = var26.shouldRender(var4, var6, var8)
                        && (var26.ignoreCameraFrustum || var2.isVisible(var26.getShape()) || var26.rider == this.minecraft.player)
                        && var26 instanceof PlayerEntity;
                    if ((var26 != this.minecraft.getCamera() || this.minecraft.options.perspective != 0 || var20) && var21) {
                        EntityRenderDispatcher.INSTANCE.render(var26, var3);
                    }
                }

                EntityRenderDispatcher.INSTANCE.setSolidRender(false);
                Lighting.turnOn();
                GL11.glDepthMask(false);
                this.entityOutline.process(var3);
                GL11.glDepthMask(true);
                this.minecraft.getRenderTarget().bindWrite(false);
                GL11.glEnable(2912);
                GL11.glDepthFunc(515);
                GL11.glEnable(2929);
                GL11.glEnable(3008);
            }

            this.world.profiler.swap("entities");

            for (int var24 = 0; var24 < var17.size(); var24++) {
                Entity var27 = (Entity)var17.get(var24);
                boolean var28 = var27.shouldRender(var4, var6, var8)
                    && (var27.ignoreCameraFrustum || var2.isVisible(var27.getShape()) || var27.rider == this.minecraft.player);
                if (!var28 && var27 instanceof MobEntity) {
                    MobEntity var29 = (MobEntity)var27;
                    if (var29.isLeashed() && var29.getLeashHolder() != null) {
                        Entity var22 = var29.getLeashHolder();
                        var28 = var2.isVisible(var22.getShape());
                    }
                }

                if (var28) {
                    boolean var30 = this.minecraft.getCamera() instanceof LivingEntity ? ((LivingEntity)this.minecraft.getCamera()).isSleeping() : false;
                    if (var27 == this.minecraft.getCamera() && this.minecraft.options.perspective == 0 && !var30
                        || !this.world.isChunkLoaded(new BlockPos(var27))) {
                        continue;
                    }

                    this.renderedEntityCount++;
                    EntityRenderDispatcher.INSTANCE.render(var27, var3);
                }

                if (!var28 && var27 instanceof WitherSkullEntity) {
                    EntityRenderDispatcher.INSTANCE.renderNameTag(var27, var3);
                }
            }

            this.world.profiler.swap("blockentities");
            Lighting.turnOn();

            for (int var25 = 0; var25 < this.blockEntitiesToBeRendered.size(); var25++) {
                BlockEntityRenderDispatcher.INSTANCE.render((BlockEntity)this.blockEntitiesToBeRendered.get(var25), var3);
            }

            this.minecraft.gameRenderer.disableLightMap(var3);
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

    private void rebuildStaticEntities() {
        this.world.profiler.push("staticentityrebuild");
        GL11.glPushMatrix();
        GL11.glNewList(this.glCallList, 4864);
        List var1 = this.world.getEntities();
        this.shouldRebuildStaticEntities = false;

        for (int var2 = 0; var2 < var1.size(); var2++) {
            Entity var3 = (Entity)var1.get(var2);
            if (EntityRenderDispatcher.INSTANCE.getRenderer(var3).isStatic()) {
                this.shouldRebuildStaticEntities = this.shouldRebuildStaticEntities || !EntityRenderDispatcher.INSTANCE.render(var3, 0.0F, true);
            }
        }

        GL11.glEndList();
        GL11.glPopMatrix();
        this.world.profiler.pop();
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
                    boolean var15 = var14.dirty;
                    var14.setOrigin(var7, var13, var10);
                    if (!var15 && var14.dirty) {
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
            if (var7.dirty && !this.dirtyChunks.contains(var7)) {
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

        double var40 = var1.prevX + (var1.x - var1.prevX) * var3;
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
                this.sortedChunks[var24].rebuildTranslucent(var1);
            }
        }

        Lighting.turnOff();
        int var41 = 0;
        if (this.occlusion && this.minecraft.options.advancedOpengl && var5 == 2 && var2 == BlockLayer.SOLID) {
            int var25 = 0;
            int var26 = 16;
            this.checkOcclusionQueries(var25, var26);

            for (int var27 = var25; var27 < var26; var27++) {
                this.sortedChunks[var27].occlusionVisible = true;
            }

            this.world.profiler.swap("render");
            var41 += this.renderChunks(var25, var26, var2, var3);

            do {
                this.world.profiler.swap("occ");
                var25 = var26;
                var26 *= 2;
                if (var26 > this.sortedChunks.length) {
                    var26 = this.sortedChunks.length;
                }

                GL11.glDisable(3553);
                GL11.glDisable(2896);
                GL11.glDisable(3008);
                GL11.glDisable(2912);
                GL11.glColorMask(false, false, false, false);
                GL11.glDepthMask(false);
                this.world.profiler.push("check");
                this.checkOcclusionQueries(var25, var26);
                this.world.profiler.pop();
                GL11.glPushMatrix();
                float var44 = 0.0F;
                float var28 = 0.0F;
                float var29 = 0.0F;

                for (int var30 = var25; var30 < var26; var30++) {
                    if (this.sortedChunks[var30].isEmpty()) {
                        this.sortedChunks[var30].visible = false;
                    } else {
                        if (!this.sortedChunks[var30].visible) {
                            this.sortedChunks[var30].occlusionVisible = true;
                        }

                        if (this.sortedChunks[var30].visible && !this.sortedChunks[var30].occlusionQueryPending) {
                            float var31 = MathHelper.sqrt(this.sortedChunks[var30].squaredDistanceToCenter(var1));
                            int var32 = (int)(1.0F + var31 / 128.0F);
                            if (this.ticks % var32 == var30 % var32) {
                                RenderChunk var33 = this.sortedChunks[var30];
                                float var34 = (float)(var33.renderX - var40);
                                float var35 = (float)(var33.renderY - var8);
                                float var36 = (float)(var33.renderZ - var10);
                                float var37 = var34 - var44;
                                float var38 = var35 - var28;
                                float var39 = var36 - var29;
                                if (var37 != 0.0F || var38 != 0.0F || var39 != 0.0F) {
                                    GL11.glTranslatef(var37, var38, var39);
                                    var44 += var37;
                                    var28 += var38;
                                    var29 += var39;
                                }

                                this.world.profiler.push("bb");
                                ARBOcclusionQuery.glBeginQueryARB(35092, this.sortedChunks[var30].occlusionQuery);
                                this.sortedChunks[var30].renderOcclusionTest();
                                ARBOcclusionQuery.glEndQueryARB(35092);
                                this.world.profiler.pop();
                                this.sortedChunks[var30].occlusionQueryPending = true;
                            }
                        }
                    }
                }

                GL11.glPopMatrix();
                GL11.glColorMask(true, true, true, true);
                GL11.glDepthMask(true);
                GL11.glEnable(3553);
                GL11.glEnable(3008);
                GL11.glEnable(2912);
                this.world.profiler.swap("render");
                var41 += this.renderChunks(var25, var26, var2, var3);
            } while (var26 < this.sortedChunks.length);
        } else {
            this.world.profiler.swap("render");
            var41 += this.renderChunks(0, this.sortedChunks.length, var2, var3);
        }

        this.world.profiler.pop();
        return var41;
    }

    private void checkOcclusionQueries(int var1, int var2) {
        for (int var3 = var1; var3 < var2; var3++) {
            if (this.sortedChunks[var3].occlusionQueryPending) {
                ((Buffer)this.occlusionQueryBuffer).clear();
                ARBOcclusionQuery.glGetQueryObjectuARB(this.sortedChunks[var3].occlusionQuery, 34919, this.occlusionQueryBuffer);
                if (this.occlusionQueryBuffer.get(0) != 0) {
                    this.sortedChunks[var3].occlusionQueryPending = false;
                    ((Buffer)this.occlusionQueryBuffer).clear();
                    ARBOcclusionQuery.glGetQueryObjectuARB(this.sortedChunks[var3].occlusionQuery, 34918, this.occlusionQueryBuffer);
                    this.sortedChunks[var3].occlusionVisible = this.occlusionQueryBuffer.get(0) != 0;
                }
            }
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
                if (this.sortedChunks[var10].empty[var3.ordinal()]) {
                    this.emptyChunkCount++;
                } else if (!this.sortedChunks[var10].visible) {
                    this.invisibleChunkCount++;
                } else if (this.occlusion && !this.sortedChunks[var10].occlusionVisible) {
                    this.occludedChunkCount++;
                } else {
                    this.compiledChunkCount++;
                }
            }

            if (!this.sortedChunks[var10].empty[var3.ordinal()]
                && this.sortedChunks[var10].visible
                && (!this.occlusion || this.sortedChunks[var10].occlusionVisible)) {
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
                if (this.chunkRenderers[var21].isAt(var19.renderX, var19.renderY, var19.renderZ)) {
                    var20 = var21;
                }
            }

            if (var20 < 0) {
                var20 = var17++;
                this.chunkRenderers[var20].init(var19.renderX, var19.renderY, var19.renderZ, var23, var13, var15);
            }

            this.chunkRenderers[var20].addGlList(var19.getGlList(var3.ordinal()));
        }

        int var25 = MathHelper.floor(var23);
        int var26 = MathHelper.floor(var15);
        int var27 = var25 - (var25 & 1023);
        int var28 = var26 - (var26 & 1023);
        Arrays.sort(this.chunkRenderers, new DistanceChunkRendererSorter(var27, var28));
        this.renderLastChunks(var4);
        return var6;
    }

    private void renderLastChunks(double var1) {
        this.minecraft.gameRenderer.enableLightMap(var1);

        for (int var3 = 0; var3 < this.chunkRenderers.length; var3++) {
            this.chunkRenderers[var3].render();
        }

        this.minecraft.gameRenderer.disableLightMap(var1);
    }

    public void tick() {
        this.ticks++;
        if (this.ticks % 20 == 0) {
            Iterator var1 = this.miningProgress.values().iterator();

            while (var1.hasNext()) {
                BlockMiningProgress var2 = (BlockMiningProgress)var1.next();
                int var3 = var2.getLastUpdateTick();
                if (this.ticks - var3 > 400) {
                    var1.remove();
                }
            }
        }
    }

    private void renderEndSky(float var1) {
        GL11.glDisable(2912);
        GL11.glDisable(3008);
        GL11.glEnable(3042);
        GLX.blendFuncSeparate(770, 771, 1, 0);
        Lighting.turnOff();
        GL11.glDepthMask(false);
        this.textureManager.bind(END_SKY_LOCATION);
        Tesselator var2 = Tesselator.INSTANCE;

        for (int var3 = 0; var3 < 6; var3++) {
            GL11.glPushMatrix();
            if (var3 == 1) {
                GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var3 == 2) {
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var3 == 3) {
                GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var3 == 4) {
                GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
            }

            if (var3 == 5) {
                GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
            }

            var2.begin();
            var2.color(2631720);
            var2.vertex(-100.0, -100.0, -100.0, 0.0, 0.0);
            var2.vertex(-100.0, -100.0, 100.0, 0.0, 16.0);
            var2.vertex(100.0, -100.0, 100.0, 16.0, 16.0);
            var2.vertex(100.0, -100.0, -100.0, 16.0, 0.0);
            var2.end();
            GL11.glPopMatrix();
        }

        GL11.glDepthMask(true);
        GL11.glEnable(3553);
        GL11.glEnable(3008);
    }

    public void renderSky(float var1, int var2) {
        if (this.minecraft.world.dimension.getId() == 1) {
            this.renderEndSky(var1);
        } else if (this.minecraft.world.dimension.isNatural()) {
            GL11.glDisable(3553);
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

            GL11.glColor3f(var4, var5, var6);
            Tesselator var22 = Tesselator.INSTANCE;
            GL11.glDepthMask(false);
            GL11.glEnable(2912);
            GL11.glColor3f(var4, var5, var6);
            GL11.glCallList(this.lightSkyGlList);
            GL11.glDisable(2912);
            GL11.glDisable(3008);
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(770, 771, 1, 0);
            Lighting.turnOff();
            float[] var23 = this.world.dimension.getSunriseColor(this.world.getTimeOfDay(var1), var1);
            if (var23 != null) {
                GL11.glDisable(3553);
                GL11.glShadeModel(7425);
                GL11.glPushMatrix();
                GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(MathHelper.sin(this.world.getSunAngle(var1)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
                float var24 = var23[0];
                float var10 = var23[1];
                float var11 = var23[2];
                if (var2 != 2) {
                    float var12 = (var24 * 30.0F + var10 * 59.0F + var11 * 11.0F) / 100.0F;
                    float var13 = (var24 * 30.0F + var10 * 70.0F) / 100.0F;
                    float var14 = (var24 * 30.0F + var11 * 70.0F) / 100.0F;
                    var24 = var12;
                    var10 = var13;
                    var11 = var14;
                }

                var22.begin(6);
                var22.color(var24, var10, var11, var23[3]);
                var22.vertex(0.0, 100.0, 0.0);
                byte var30 = 16;
                var22.color(var23[0], var23[1], var23[2], 0.0F);

                for (int var33 = 0; var33 <= var30; var33++) {
                    float var37 = var33 * (float) Math.PI * 2.0F / var30;
                    float var15 = MathHelper.sin(var37);
                    float var16 = MathHelper.cos(var37);
                    var22.vertex(var15 * 120.0F, var16 * 120.0F, -var16 * 40.0F * var23[3]);
                }

                var22.end();
                GL11.glPopMatrix();
                GL11.glShadeModel(7424);
            }

            GL11.glEnable(3553);
            GLX.blendFuncSeparate(770, 1, 1, 0);
            GL11.glPushMatrix();
            float var25 = 1.0F - this.world.getRain(var1);
            float var27 = 0.0F;
            float var28 = 0.0F;
            float var31 = 0.0F;
            GL11.glColor4f(1.0F, 1.0F, 1.0F, var25);
            GL11.glTranslatef(var27, var28, var31);
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(this.world.getTimeOfDay(var1) * 360.0F, 1.0F, 0.0F, 0.0F);
            float var34 = 30.0F;
            this.textureManager.bind(SUN_LOCATION);
            var22.begin();
            var22.vertex(-var34, 100.0, -var34, 0.0, 0.0);
            var22.vertex(var34, 100.0, -var34, 1.0, 0.0);
            var22.vertex(var34, 100.0, var34, 1.0, 1.0);
            var22.vertex(-var34, 100.0, var34, 0.0, 1.0);
            var22.end();
            var34 = 20.0F;
            this.textureManager.bind(MOON_PHASES_LOCATION);
            int var38 = this.world.getMoonPhase();
            int var40 = var38 % 4;
            int var41 = var38 / 4 % 2;
            float var17 = (var40 + 0) / 4.0F;
            float var18 = (var41 + 0) / 2.0F;
            float var19 = (var40 + 1) / 4.0F;
            float var20 = (var41 + 1) / 2.0F;
            var22.begin();
            var22.vertex(-var34, -100.0, var34, var19, var20);
            var22.vertex(var34, -100.0, var34, var17, var20);
            var22.vertex(var34, -100.0, -var34, var17, var18);
            var22.vertex(-var34, -100.0, -var34, var19, var18);
            var22.end();
            GL11.glDisable(3553);
            float var21 = this.world.getStarBrightness(var1) * var25;
            if (var21 > 0.0F) {
                GL11.glColor4f(var21, var21, var21, var21);
                GL11.glCallList(this.starsGlList);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(3042);
            GL11.glEnable(3008);
            GL11.glEnable(2912);
            GL11.glPopMatrix();
            GL11.glDisable(3553);
            GL11.glColor3f(0.0F, 0.0F, 0.0F);
            double var26 = this.minecraft.player.getEyePosition(var1).y - this.world.getHorizonHeight();
            if (var26 < 0.0) {
                GL11.glPushMatrix();
                GL11.glTranslatef(0.0F, 12.0F, 0.0F);
                GL11.glCallList(this.darkSkyGlList);
                GL11.glPopMatrix();
                var28 = 1.0F;
                var31 = -((float)(var26 + 65.0));
                var34 = -var28;
                float var39 = var31;
                var22.begin();
                var22.color(0, 255);
                var22.vertex(-var28, var39, var28);
                var22.vertex(var28, var39, var28);
                var22.vertex(var28, var34, var28);
                var22.vertex(-var28, var34, var28);
                var22.vertex(-var28, var34, -var28);
                var22.vertex(var28, var34, -var28);
                var22.vertex(var28, var39, -var28);
                var22.vertex(-var28, var39, -var28);
                var22.vertex(var28, var34, -var28);
                var22.vertex(var28, var34, var28);
                var22.vertex(var28, var39, var28);
                var22.vertex(var28, var39, -var28);
                var22.vertex(-var28, var39, -var28);
                var22.vertex(-var28, var39, var28);
                var22.vertex(-var28, var34, var28);
                var22.vertex(-var28, var34, -var28);
                var22.vertex(-var28, var34, -var28);
                var22.vertex(-var28, var34, var28);
                var22.vertex(var28, var34, var28);
                var22.vertex(var28, var34, -var28);
                var22.end();
            }

            if (this.world.dimension.hasGround()) {
                GL11.glColor3f(var4 * 0.2F + 0.04F, var5 * 0.2F + 0.04F, var6 * 0.6F + 0.1F);
            } else {
                GL11.glColor3f(var4, var5, var6);
            }

            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, -((float)(var26 - 16.0)), 0.0F);
            GL11.glCallList(this.darkSkyGlList);
            GL11.glPopMatrix();
            GL11.glEnable(3553);
            GL11.glDepthMask(true);
        }
    }

    public void renderClouds(float var1, int var2) {
        if (this.minecraft.world.dimension.isNatural()) {
            if (this.minecraft.options.fancyGraphics) {
                this.renderFancyClouds(var1, var2);
            } else {
                GL11.glDisable(2884);
                float var3 = (float)(this.minecraft.getCamera().prevY + (this.minecraft.getCamera().y - this.minecraft.getCamera().prevY) * var1);
                byte var4 = 32;
                int var5 = 256 / var4;
                Tesselator var6 = Tesselator.INSTANCE;
                this.textureManager.bind(CLOUDS_LOCATION);
                GL11.glEnable(3042);
                GLX.blendFuncSeparate(770, 771, 1, 0);
                Vec3d var7 = this.world.getCloudColor(var1);
                float var8 = (float)var7.x;
                float var9 = (float)var7.y;
                float var10 = (float)var7.z;
                if (var2 != 2) {
                    float var11 = (var8 * 30.0F + var9 * 59.0F + var10 * 11.0F) / 100.0F;
                    float var12 = (var8 * 30.0F + var9 * 70.0F) / 100.0F;
                    float var13 = (var8 * 30.0F + var10 * 70.0F) / 100.0F;
                    var8 = var11;
                    var9 = var12;
                    var10 = var13;
                }

                float var25 = 4.8828125E-4F;
                double var26 = this.ticks + var1;
                double var14 = this.minecraft.getCamera().lastX + (this.minecraft.getCamera().x - this.minecraft.getCamera().lastX) * var1 + var26 * 0.03F;
                double var16 = this.minecraft.getCamera().lastZ + (this.minecraft.getCamera().z - this.minecraft.getCamera().lastZ) * var1;
                int var18 = MathHelper.floor(var14 / 2048.0);
                int var19 = MathHelper.floor(var16 / 2048.0);
                var14 -= var18 * 2048;
                var16 -= var19 * 2048;
                float var20 = this.world.dimension.getCloudHeight() - var3 + 0.33F;
                float var21 = (float)(var14 * var25);
                float var22 = (float)(var16 * var25);
                var6.begin();
                var6.color(var8, var9, var10, 0.8F);

                for (int var23 = -var4 * var5; var23 < var4 * var5; var23 += var4) {
                    for (int var24 = -var4 * var5; var24 < var4 * var5; var24 += var4) {
                        var6.vertex(var23 + 0, var20, var24 + var4, (var23 + 0) * var25 + var21, (var24 + var4) * var25 + var22);
                        var6.vertex(var23 + var4, var20, var24 + var4, (var23 + var4) * var25 + var21, (var24 + var4) * var25 + var22);
                        var6.vertex(var23 + var4, var20, var24 + 0, (var23 + var4) * var25 + var21, (var24 + 0) * var25 + var22);
                        var6.vertex(var23 + 0, var20, var24 + 0, (var23 + 0) * var25 + var21, (var24 + 0) * var25 + var22);
                    }
                }

                var6.end();
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glDisable(3042);
                GL11.glEnable(2884);
            }
        }
    }

    public boolean hasThiccFog(double var1, double var3, double var5, float var7) {
        return false;
    }

    private void renderFancyClouds(float var1, int var2) {
        GL11.glDisable(2884);
        float var3 = (float)(this.minecraft.getCamera().prevY + (this.minecraft.getCamera().y - this.minecraft.getCamera().prevY) * var1);
        Tesselator var4 = Tesselator.INSTANCE;
        float var5 = 12.0F;
        float var6 = 4.0F;
        double var7 = this.ticks + var1;
        double var9 = (this.minecraft.getCamera().lastX + (this.minecraft.getCamera().x - this.minecraft.getCamera().lastX) * var1 + var7 * 0.03F) / var5;
        double var11 = (this.minecraft.getCamera().lastZ + (this.minecraft.getCamera().z - this.minecraft.getCamera().lastZ) * var1) / var5 + 0.33F;
        float var13 = this.world.dimension.getCloudHeight() - var3 + 0.33F;
        int var14 = MathHelper.floor(var9 / 2048.0);
        int var15 = MathHelper.floor(var11 / 2048.0);
        var9 -= var14 * 2048;
        var11 -= var15 * 2048;
        this.textureManager.bind(CLOUDS_LOCATION);
        GL11.glEnable(3042);
        GLX.blendFuncSeparate(770, 771, 1, 0);
        Vec3d var16 = this.world.getCloudColor(var1);
        float var17 = (float)var16.x;
        float var18 = (float)var16.y;
        float var19 = (float)var16.z;
        if (var2 != 2) {
            float var20 = (var17 * 30.0F + var18 * 59.0F + var19 * 11.0F) / 100.0F;
            float var21 = (var17 * 30.0F + var18 * 70.0F) / 100.0F;
            float var22 = (var17 * 30.0F + var19 * 70.0F) / 100.0F;
            var17 = var20;
            var18 = var21;
            var19 = var22;
        }

        float var38 = 0.00390625F;
        float var39 = MathHelper.floor(var9) * var38;
        float var40 = MathHelper.floor(var11) * var38;
        float var23 = (float)(var9 - MathHelper.floor(var9));
        float var24 = (float)(var11 - MathHelper.floor(var11));
        byte var25 = 8;
        byte var26 = 4;
        float var27 = 9.765625E-4F;
        GL11.glScalef(var5, 1.0F, var5);

        for (int var28 = 0; var28 < 2; var28++) {
            if (var28 == 0) {
                GL11.glColorMask(false, false, false, false);
            } else {
                switch (var2) {
                    case 0:
                        GL11.glColorMask(false, true, true, true);
                        break;
                    case 1:
                        GL11.glColorMask(true, false, false, true);
                        break;
                    case 2:
                        GL11.glColorMask(true, true, true, true);
                }
            }

            for (int var29 = -var26 + 1; var29 <= var26; var29++) {
                for (int var30 = -var26 + 1; var30 <= var26; var30++) {
                    var4.begin();
                    float var31 = var29 * var25;
                    float var32 = var30 * var25;
                    float var33 = var31 - var23;
                    float var34 = var32 - var24;
                    if (var13 > -var6 - 1.0F) {
                        var4.color(var17 * 0.7F, var18 * 0.7F, var19 * 0.7F, 0.8F);
                        var4.normal(0.0F, -1.0F, 0.0F);
                        var4.vertex(var33 + 0.0F, var13 + 0.0F, var34 + var25, (var31 + 0.0F) * var38 + var39, (var32 + var25) * var38 + var40);
                        var4.vertex(var33 + var25, var13 + 0.0F, var34 + var25, (var31 + var25) * var38 + var39, (var32 + var25) * var38 + var40);
                        var4.vertex(var33 + var25, var13 + 0.0F, var34 + 0.0F, (var31 + var25) * var38 + var39, (var32 + 0.0F) * var38 + var40);
                        var4.vertex(var33 + 0.0F, var13 + 0.0F, var34 + 0.0F, (var31 + 0.0F) * var38 + var39, (var32 + 0.0F) * var38 + var40);
                    }

                    if (var13 <= var6 + 1.0F) {
                        var4.color(var17, var18, var19, 0.8F);
                        var4.normal(0.0F, 1.0F, 0.0F);
                        var4.vertex(var33 + 0.0F, var13 + var6 - var27, var34 + var25, (var31 + 0.0F) * var38 + var39, (var32 + var25) * var38 + var40);
                        var4.vertex(var33 + var25, var13 + var6 - var27, var34 + var25, (var31 + var25) * var38 + var39, (var32 + var25) * var38 + var40);
                        var4.vertex(var33 + var25, var13 + var6 - var27, var34 + 0.0F, (var31 + var25) * var38 + var39, (var32 + 0.0F) * var38 + var40);
                        var4.vertex(var33 + 0.0F, var13 + var6 - var27, var34 + 0.0F, (var31 + 0.0F) * var38 + var39, (var32 + 0.0F) * var38 + var40);
                    }

                    var4.color(var17 * 0.9F, var18 * 0.9F, var19 * 0.9F, 0.8F);
                    if (var29 > -1) {
                        var4.normal(-1.0F, 0.0F, 0.0F);

                        for (int var35 = 0; var35 < var25; var35++) {
                            var4.vertex(
                                var33 + var35 + 0.0F, var13 + 0.0F, var34 + var25, (var31 + var35 + 0.5F) * var38 + var39, (var32 + var25) * var38 + var40
                            );
                            var4.vertex(
                                var33 + var35 + 0.0F, var13 + var6, var34 + var25, (var31 + var35 + 0.5F) * var38 + var39, (var32 + var25) * var38 + var40
                            );
                            var4.vertex(
                                var33 + var35 + 0.0F, var13 + var6, var34 + 0.0F, (var31 + var35 + 0.5F) * var38 + var39, (var32 + 0.0F) * var38 + var40
                            );
                            var4.vertex(
                                var33 + var35 + 0.0F, var13 + 0.0F, var34 + 0.0F, (var31 + var35 + 0.5F) * var38 + var39, (var32 + 0.0F) * var38 + var40
                            );
                        }
                    }

                    if (var29 <= 1) {
                        var4.normal(1.0F, 0.0F, 0.0F);

                        for (int var41 = 0; var41 < var25; var41++) {
                            var4.vertex(
                                var33 + var41 + 1.0F - var27,
                                var13 + 0.0F,
                                var34 + var25,
                                (var31 + var41 + 0.5F) * var38 + var39,
                                (var32 + var25) * var38 + var40
                            );
                            var4.vertex(
                                var33 + var41 + 1.0F - var27,
                                var13 + var6,
                                var34 + var25,
                                (var31 + var41 + 0.5F) * var38 + var39,
                                (var32 + var25) * var38 + var40
                            );
                            var4.vertex(
                                var33 + var41 + 1.0F - var27,
                                var13 + var6,
                                var34 + 0.0F,
                                (var31 + var41 + 0.5F) * var38 + var39,
                                (var32 + 0.0F) * var38 + var40
                            );
                            var4.vertex(
                                var33 + var41 + 1.0F - var27,
                                var13 + 0.0F,
                                var34 + 0.0F,
                                (var31 + var41 + 0.5F) * var38 + var39,
                                (var32 + 0.0F) * var38 + var40
                            );
                        }
                    }

                    var4.color(var17 * 0.8F, var18 * 0.8F, var19 * 0.8F, 0.8F);
                    if (var30 > -1) {
                        var4.normal(0.0F, 0.0F, -1.0F);

                        for (int var42 = 0; var42 < var25; var42++) {
                            var4.vertex(
                                var33 + 0.0F, var13 + var6, var34 + var42 + 0.0F, (var31 + 0.0F) * var38 + var39, (var32 + var42 + 0.5F) * var38 + var40
                            );
                            var4.vertex(
                                var33 + var25, var13 + var6, var34 + var42 + 0.0F, (var31 + var25) * var38 + var39, (var32 + var42 + 0.5F) * var38 + var40
                            );
                            var4.vertex(
                                var33 + var25, var13 + 0.0F, var34 + var42 + 0.0F, (var31 + var25) * var38 + var39, (var32 + var42 + 0.5F) * var38 + var40
                            );
                            var4.vertex(
                                var33 + 0.0F, var13 + 0.0F, var34 + var42 + 0.0F, (var31 + 0.0F) * var38 + var39, (var32 + var42 + 0.5F) * var38 + var40
                            );
                        }
                    }

                    if (var30 <= 1) {
                        var4.normal(0.0F, 0.0F, 1.0F);

                        for (int var43 = 0; var43 < var25; var43++) {
                            var4.vertex(
                                var33 + 0.0F,
                                var13 + var6,
                                var34 + var43 + 1.0F - var27,
                                (var31 + 0.0F) * var38 + var39,
                                (var32 + var43 + 0.5F) * var38 + var40
                            );
                            var4.vertex(
                                var33 + var25,
                                var13 + var6,
                                var34 + var43 + 1.0F - var27,
                                (var31 + var25) * var38 + var39,
                                (var32 + var43 + 0.5F) * var38 + var40
                            );
                            var4.vertex(
                                var33 + var25,
                                var13 + 0.0F,
                                var34 + var43 + 1.0F - var27,
                                (var31 + var25) * var38 + var39,
                                (var32 + var43 + 0.5F) * var38 + var40
                            );
                            var4.vertex(
                                var33 + 0.0F,
                                var13 + 0.0F,
                                var34 + var43 + 1.0F - var27,
                                (var31 + 0.0F) * var38 + var39,
                                (var32 + var43 + 0.5F) * var38 + var40
                            );
                        }
                    }

                    var4.end();
                }
            }
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
        GL11.glEnable(2884);
    }

    public boolean compileChunks(Entity var1, boolean var2) {
        byte var3 = 2;
        DirtyChunkSorter var4 = new DirtyChunkSorter(var1);
        RenderChunk[] var5 = new RenderChunk[var3];
        ArrayList var6 = null;
        int var7 = this.dirtyChunks.size();
        int var8 = 0;
        this.world.profiler.push("nearChunksSearch");

        for (int var9 = 0; var9 < var7; var9++) {
            RenderChunk var10 = (RenderChunk)this.dirtyChunks.get(var9);
            if (var10 != null) {
                if (!var2) {
                    if (var10.squaredDistanceToCenter(var1) > 272.0F) {
                        boolean var12 = false;
                        boolean var13 = true;

                        int var11;
                        for (var11 = 0; var11 < var3; var11++) {
                            if (var5[var11] != null) {
                                var13 = false;
                                if (var4.compare(var5[var11], var10) < 0) {
                                    var12 = true;
                                    break;
                                }
                            }
                        }

                        if (!var12) {
                            if (var13) {
                                var5[0] = var10;
                            }
                            continue;
                        }

                        for (int var14 = var11; var14 < var3 - 1; var14++) {
                            var5[var14 + 1] = var5[var14];
                        }

                        var5[var11] = var10;
                        continue;
                    }
                } else if (!var10.visible) {
                    continue;
                }

                if (var6 == null) {
                    var6 = Lists.newArrayList();
                }

                var8++;
                var6.add(var10);
                this.dirtyChunks.set(var9, null);
            }
        }

        this.world.profiler.pop();
        this.world.profiler.push("sort");
        if (var6 != null) {
            if (var6.size() > 1) {
                Collections.sort(var6, var4);
            }

            for (int var18 = var6.size() - 1; var18 >= 0; var18--) {
                RenderChunk var20 = (RenderChunk)var6.get(var18);

                try {
                    var20.compile(var1);
                } catch (Throwable var17) {
                    CrashReport var25 = CrashReport.of(var17, "Rebuilding primary chunks");
                    CrashReportCategory var27 = var25.addCategory("Chunk being rebuilt");
                    var27.add("Renderchunk location", new WorldRenderer__14597591(this, var20));
                    throw new CrashException(var25);
                }

                var20.dirty = false;
            }
        }

        this.world.profiler.pop();
        int var19 = 0;
        this.world.profiler.push("rebuild");

        for (int var21 = var3 - 1; var21 >= 0; var21--) {
            RenderChunk var23 = var5[var21];
            if (var23 != null) {
                if (!var23.visible) {
                    var5[var21] = null;
                } else {
                    try {
                        var23.compile(var1);
                    } catch (Throwable var16) {
                        CrashReport var28 = CrashReport.of(var16, "Rebuilding secondary chunks");
                        CrashReportCategory var30 = var28.addCategory("Chunk being rebuilt");
                        var30.add("Renderchunk location", new WorldRenderer__07196886(this, var23));
                        throw new CrashException(var28);
                    }

                    var23.dirty = false;
                    var19++;
                }
            }
        }

        this.world.profiler.pop();
        this.world.profiler.push("cleanup");
        int var22 = 0;
        int var24 = 0;

        for (int var26 = this.dirtyChunks.size(); var22 != var26; var22++) {
            RenderChunk var29 = (RenderChunk)this.dirtyChunks.get(var22);
            if (var29 != null) {
                boolean var31 = false;

                for (int var15 = 0; var15 < var3 && !var31; var15++) {
                    if (var29 == var5[var15]) {
                        var31 = true;
                    }
                }

                if (!var31) {
                    if (var24 != var22) {
                        this.dirtyChunks.set(var24, var29);
                    }

                    var24++;
                }
            }
        }

        this.world.profiler.pop();
        this.world.profiler.push("trim");

        while (--var22 >= var24) {
            this.dirtyChunks.remove(var22);
        }

        this.world.profiler.pop();
        return var7 == var8 + var19;
    }

    public void renderWorldBorder(Entity var1, float var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        WorldBorder var4 = this.world.getWorldBorder();
        double var5 = this.minecraft.options.viewDistance * 16;
        if (!(var1.x < var4.getMaxX() - var5) || !(var1.x > var4.getMinX() + var5) || !(var1.z < var4.getMaxZ() - var5) || !(var1.z > var4.getMinZ() + var5)) {
            double var7 = 1.0 - var4.getDistanceFrom(var1) / var5;
            var7 = Math.pow(var7, 4.0);
            double var9 = var1.prevX + (var1.x - var1.prevX) * var2;
            double var11 = var1.prevY + (var1.y - var1.prevY) * var2;
            double var13 = var1.prevZ + (var1.z - var1.prevZ) * var2;
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(770, 1, 1, 0);
            this.textureManager.bind(this.worldBorderTextureLocation);
            GL11.glDepthMask(false);
            GL11.glPushMatrix();
            int var15 = var4.getStatus().getColor();
            float var16 = (var15 >> 16 & 0xFF) / 255.0F;
            float var17 = (var15 >> 8 & 0xFF) / 255.0F;
            float var18 = (var15 & 0xFF) / 255.0F;
            GL11.glColor4f(var16, var17, var18, (float)var7);
            GL11.glPolygonOffset(-3.0F, -3.0F);
            GL11.glEnable(32823);
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glEnable(3008);
            GL11.glDisable(2884);
            float var19 = (float)(Minecraft.getTime() % 3000L) / 3000.0F;
            float var20 = 0.0F;
            float var21 = 0.0F;
            float var22 = 128.0F;
            var3.begin();
            var3.offset(-var9, -var11, -var13);
            var3.uncolored();
            double var23 = Math.max(MathHelper.floor(var13 - var5), var4.getMinZ());
            double var25 = Math.min(MathHelper.ceil(var13 + var5), var4.getMaxZ());
            if (var9 > var4.getMaxX() - var5) {
                float var27 = 0.0F;

                for (double var28 = var23; var28 < var25; var27 += 0.5F) {
                    double var30 = Math.min(1.0, var25 - var28);
                    float var32 = (float)var30 * 0.5F;
                    var3.vertex(var4.getMaxX(), 256.0, var28, var19 + var27, var19 + 0.0F);
                    var3.vertex(var4.getMaxX(), 256.0, var28 + var30, var19 + var32 + var27, var19 + 0.0F);
                    var3.vertex(var4.getMaxX(), 0.0, var28 + var30, var19 + var32 + var27, var19 + 128.0F);
                    var3.vertex(var4.getMaxX(), 0.0, var28, var19 + var27, var19 + 128.0F);
                    var28++;
                }
            }

            if (var9 < var4.getMinX() + var5) {
                float var36 = 0.0F;

                for (double var39 = var23; var39 < var25; var36 += 0.5F) {
                    double var42 = Math.min(1.0, var25 - var39);
                    float var45 = (float)var42 * 0.5F;
                    var3.vertex(var4.getMinX(), 256.0, var39, var19 + var36, var19 + 0.0F);
                    var3.vertex(var4.getMinX(), 256.0, var39 + var42, var19 + var45 + var36, var19 + 0.0F);
                    var3.vertex(var4.getMinX(), 0.0, var39 + var42, var19 + var45 + var36, var19 + 128.0F);
                    var3.vertex(var4.getMinX(), 0.0, var39, var19 + var36, var19 + 128.0F);
                    var39++;
                }
            }

            var23 = Math.max(MathHelper.floor(var9 - var5), var4.getMinX());
            var25 = Math.min(MathHelper.ceil(var9 + var5), var4.getMaxX());
            if (var13 > var4.getMaxZ() - var5) {
                float var37 = 0.0F;

                for (double var40 = var23; var40 < var25; var37 += 0.5F) {
                    double var43 = Math.min(1.0, var25 - var40);
                    float var46 = (float)var43 * 0.5F;
                    var3.vertex(var40, 256.0, var4.getMaxZ(), var19 + var37, var19 + 0.0F);
                    var3.vertex(var40 + var43, 256.0, var4.getMaxZ(), var19 + var46 + var37, var19 + 0.0F);
                    var3.vertex(var40 + var43, 0.0, var4.getMaxZ(), var19 + var46 + var37, var19 + 128.0F);
                    var3.vertex(var40, 0.0, var4.getMaxZ(), var19 + var37, var19 + 128.0F);
                    var40++;
                }
            }

            if (var13 < var4.getMinZ() + var5) {
                float var38 = 0.0F;

                for (double var41 = var23; var41 < var25; var38 += 0.5F) {
                    double var44 = Math.min(1.0, var25 - var41);
                    float var47 = (float)var44 * 0.5F;
                    var3.vertex(var41, 256.0, var4.getMinZ(), var19 + var38, var19 + 0.0F);
                    var3.vertex(var41 + var44, 256.0, var4.getMinZ(), var19 + var47 + var38, var19 + 0.0F);
                    var3.vertex(var41 + var44, 0.0, var4.getMinZ(), var19 + var47 + var38, var19 + 128.0F);
                    var3.vertex(var41, 0.0, var4.getMinZ(), var19 + var38, var19 + 128.0F);
                    var41++;
                }
            }

            var3.end();
            var3.offset(0.0, 0.0, 0.0);
            GL11.glEnable(2884);
            GL11.glDisable(3008);
            GL11.glPolygonOffset(0.0F, 0.0F);
            GL11.glDisable(32823);
            GL11.glEnable(3008);
            GL11.glDisable(3042);
            GL11.glPopMatrix();
            GL11.glDepthMask(true);
        }
    }

    public void renderMiningProgress(Tesselator var1, Entity var2, float var3) {
        double var4 = var2.prevX + (var2.x - var2.prevX) * var3;
        double var6 = var2.prevY + (var2.y - var2.prevY) * var3;
        double var8 = var2.prevZ + (var2.z - var2.prevZ) * var3;
        if (!this.miningProgress.isEmpty()) {
            GLX.blendFuncSeparate(774, 768, 1, 0);
            this.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
            GL11.glPushMatrix();
            GL11.glPolygonOffset(-3.0F, -3.0F);
            GL11.glEnable(32823);
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glEnable(3008);
            var1.begin();
            var1.format(DefaultVertexFormat.BLOCK);
            var1.offset(-var4, -var6, -var8);
            var1.uncolored();
            Iterator var10 = this.miningProgress.values().iterator();

            while (var10.hasNext()) {
                BlockMiningProgress var11 = (BlockMiningProgress)var10.next();
                BlockPos var12 = var11.getPos();
                double var13 = var12.getX() - var4;
                double var15 = var12.getY() - var6;
                double var17 = var12.getZ() - var8;
                if (var13 * var13 + var15 * var15 + var17 * var17 > 1024.0) {
                    var10.remove();
                } else {
                    Block var19 = this.world.getBlock(var12);
                    if (var19.getMaterial() != Material.AIR) {
                        this.minecraft
                            .getBlockRenderDispatcher()
                            .renderMiningProgress(var19, var12, this.miningProgressSprites[var11.getProgress()], this.world);
                    }
                }
            }

            var1.end();
            var1.offset(0.0, 0.0, 0.0);
            GL11.glDisable(3008);
            GL11.glPolygonOffset(0.0F, 0.0F);
            GL11.glDisable(32823);
            GL11.glEnable(3008);
            GL11.glDepthMask(true);
            GL11.glPopMatrix();
        }
    }

    public void renderBlockOutline(PlayerEntity var1, HitResult var2, int var3, float var4) {
        if (var3 == 0 && var2.type == HitResult__Type.BLOCK) {
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(770, 771, 1, 0);
            GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.4F);
            GL11.glLineWidth(2.0F);
            GL11.glDisable(3553);
            GL11.glDepthMask(false);
            float var5 = 0.002F;
            BlockPos var6 = var2.getPos();
            Block var7 = this.world.getBlock(var6);
            if (var7.getMaterial() != Material.AIR && this.world.getWorldBorder().contains(var6)) {
                var7.updateShape(this.world, var6);
                double var8 = var1.prevX + (var1.x - var1.prevX) * var4;
                double var10 = var1.prevY + (var1.y - var1.prevY) * var4;
                double var12 = var1.prevZ + (var1.z - var1.prevZ) * var4;
                renderOutline(var7.getOutlineShape(this.world, var6).grown(var5, var5, var5).moved(-var8, -var10, -var12), -1);
            }

            GL11.glDepthMask(true);
            GL11.glEnable(3553);
            GL11.glDisable(3042);
        }
    }

    public static void renderOutline(Box var0, int var1) {
        Tesselator var2 = Tesselator.INSTANCE;
        var2.begin(3);
        if (var1 != -1) {
            var2.color(var1);
        }

        var2.vertex(var0.minX, var0.minY, var0.minZ);
        var2.vertex(var0.maxX, var0.minY, var0.minZ);
        var2.vertex(var0.maxX, var0.minY, var0.maxZ);
        var2.vertex(var0.minX, var0.minY, var0.maxZ);
        var2.vertex(var0.minX, var0.minY, var0.minZ);
        var2.end();
        var2.begin(3);
        if (var1 != -1) {
            var2.color(var1);
        }

        var2.vertex(var0.minX, var0.maxY, var0.minZ);
        var2.vertex(var0.maxX, var0.maxY, var0.minZ);
        var2.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var2.vertex(var0.minX, var0.maxY, var0.maxZ);
        var2.vertex(var0.minX, var0.maxY, var0.minZ);
        var2.end();
        var2.begin(1);
        if (var1 != -1) {
            var2.color(var1);
        }

        var2.vertex(var0.minX, var0.minY, var0.minZ);
        var2.vertex(var0.minX, var0.maxY, var0.minZ);
        var2.vertex(var0.maxX, var0.minY, var0.minZ);
        var2.vertex(var0.maxX, var0.maxY, var0.minZ);
        var2.vertex(var0.maxX, var0.minY, var0.maxZ);
        var2.vertex(var0.maxX, var0.maxY, var0.maxZ);
        var2.vertex(var0.minX, var0.minY, var0.maxZ);
        var2.vertex(var0.minX, var0.maxY, var0.maxZ);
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
                    if (var20 != null && !var20.dirty) {
                        this.dirtyChunks.add(var20);
                        var20.markDirty();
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
        for (int var3 = 0; var3 < this.chunks.length; var3++) {
            if (!this.chunks[var3].isEmpty() && (!this.chunks[var3].visible || (var3 + this.cullStep & 15) == 0)) {
                this.chunks[var3].cull(var1);
            }
        }

        this.cullStep++;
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
                int var33 = var4 % 3 - 1;
                int var8 = var4 / 3 % 3 - 1;
                double var35 = var3.getX() + var33 * 0.6 + 0.5;
                double var37 = var3.getY() + 0.5;
                double var41 = var3.getZ() + var8 * 0.6 + 0.5;

                for (int var42 = 0; var42 < 10; var42++) {
                    double var43 = var5.nextDouble() * 0.2 + 0.01;
                    double var46 = var35 + var33 * 0.01 + (var5.nextDouble() - 0.5) * var8 * 0.5;
                    double var48 = var37 + (var5.nextDouble() - 0.5) * 0.5;
                    double var51 = var41 + var8 * 0.01 + (var5.nextDouble() - 0.5) * var33 * 0.5;
                    double var24 = var33 * var43 + var5.nextGaussian() * 0.01;
                    double var26 = -0.03 + var5.nextGaussian() * 0.01;
                    double var28 = var8 * var43 + var5.nextGaussian() * 0.01;
                    this.addParticle(ParticleType.SMOKE_NORMAL, var46, var48, var51, var24, var26, var28);
                }
                break;
            case 2001:
                Block var31 = Block.byId(var4 & 4095);
                if (var31.getMaterial() != Material.AIR) {
                    this.minecraft
                        .getSoundManager()
                        .play(
                            new SimpleSoundInstance(
                                new Identifier(var31.sounds.getBreaking()),
                                (var31.sounds.getVolume() + 1.0F) / 2.0F,
                                var31.sounds.getPitch() * 0.8F,
                                var3.getX() + 0.5F,
                                var3.getY() + 0.5F,
                                var3.getZ() + 0.5F
                            )
                        );
                }

                this.minecraft.particleManager.addBlockMiningParticles(var3, var31, var4 >> 12 & 0xFF);
                break;
            case 2002:
                double var32 = var3.getX();
                double var34 = var3.getY();
                double var36 = var3.getZ();

                for (int var39 = 0; var39 < 8; var39++) {
                    this.addParticle(
                        ParticleType.ITEM_CRACK,
                        var32,
                        var34,
                        var36,
                        var5.nextGaussian() * 0.15,
                        var5.nextDouble() * 0.2,
                        var5.nextGaussian() * 0.15,
                        Item.getId(Items.POTION),
                        var4
                    );
                }

                int var40 = Items.POTION.getPotionColor(var4);
                float var14 = (var40 >> 16 & 0xFF) / 255.0F;
                float var15 = (var40 >> 8 & 0xFF) / 255.0F;
                float var16 = (var40 >> 0 & 0xFF) / 255.0F;
                ParticleType var17 = ParticleType.SPELL;
                if (Items.POTION.hasInstantPotionEffect(var4)) {
                    var17 = ParticleType.SPELL_INSTANT;
                }

                for (int var45 = 0; var45 < 100; var45++) {
                    double var47 = var5.nextDouble() * 4.0;
                    double var50 = var5.nextDouble() * Math.PI * 2.0;
                    double var53 = Math.cos(var50) * var47;
                    double var54 = 0.01 + var5.nextDouble() * 0.5;
                    double var55 = Math.sin(var50) * var47;
                    Particle var56 = this.tryAddParticle(
                        var17.getId(), var17.ignoreDistance(), var32 + var53 * 0.1, var34 + 0.3, var36 + var55 * 0.1, var53, var54, var55
                    );
                    if (var56 != null) {
                        float var30 = 0.75F + var5.nextFloat() * 0.25F;
                        var56.setColor(var14 * var30, var15 * var30, var16 * var30);
                        var56.multiplyVelocity((float)var47);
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

                for (double var38 = 0.0; var38 < Math.PI * 2; var38 += Math.PI / 20) {
                    this.addParticle(
                        ParticleType.PORTAL,
                        var7 + Math.cos(var38) * 5.0,
                        var9 - 0.4,
                        var11 + Math.sin(var38) * 5.0,
                        Math.cos(var38) * -5.0,
                        0.0,
                        Math.sin(var38) * -5.0
                    );
                    this.addParticle(
                        ParticleType.PORTAL,
                        var7 + Math.cos(var38) * 5.0,
                        var9 - 0.4,
                        var11 + Math.sin(var38) * 5.0,
                        Math.cos(var38) * -7.0,
                        0.0,
                        Math.sin(var38) * -7.0
                    );
                }
                break;
            case 2004:
                for (int var44 = 0; var44 < 20; var44++) {
                    double var19 = var3.getX() + 0.5 + (this.world.random.nextFloat() - 0.5) * 2.0;
                    double var49 = var3.getY() + 0.5 + (this.world.random.nextFloat() - 0.5) * 2.0;
                    double var52 = var3.getZ() + 0.5 + (this.world.random.nextFloat() - 0.5) * 2.0;
                    this.world.addParticle(ParticleType.SMOKE_NORMAL, var19, var49, var52, 0.0, 0.0, 0.0);
                    this.world.addParticle(ParticleType.FLAME, var19, var49, var52, 0.0, 0.0, 0.0);
                }
                break;
            case 2005:
                DyeItem.spawnParticles(this.world, var3, var4);
                break;
            case 2006:
                Block var6 = this.world.getBlock(var3);
                if (var6.getMaterial() != Material.AIR) {
                    double var18 = Math.min(0.2F + var4 / 15.0F, 10.0F);
                    if (var18 > 2.5) {
                        var18 = 2.5;
                    }

                    int var20 = (int)(150.0 * var18);

                    for (int var21 = 0; var21 < var20; var21++) {
                        float var22 = MathHelper.nextFloat(var5, 0.0F, (float) (Math.PI * 2));
                        double var23 = MathHelper.nextFloat(var5, 0.75F, 1.0F);
                        double var25 = 0.2F + var18 / 100.0;
                        double var27 = MathHelper.cos(var22) * 0.2F * var23 * var23 * (var18 + 0.2);
                        double var29 = MathHelper.sin(var22) * 0.2F * var23 * var23 * (var18 + 0.2);
                        this.world
                            .addParticle(
                                ParticleType.BLOCK_DUST,
                                var3.getX() + 0.5F,
                                var3.getY() + 1.0F,
                                var3.getZ() + 0.5F,
                                var27,
                                var25,
                                var29,
                                Block.getId(var6),
                                this.world.getBlockMetadata(var3)
                            );
                    }
                }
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

    public void registerSprites(SpriteRegistry var1) {
        this.miningProgressSprites = new Sprite[10];

        for (int var2 = 0; var2 < this.miningProgressSprites.length; var2++) {
            this.miningProgressSprites[var2] = var1.registerSprite("destroy_stage_" + var2);
        }
    }
}

