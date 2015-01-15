package net.minecraft.client.render;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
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
import net.minecraft.class_2424;
import net.minecraft.class_2524;
import net.minecraft.class_2525;
import net.minecraft.class_2553;
import net.minecraft.class_4785;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GlProgramManager;
import net.minecraft.client.gl.ShaderEffect;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.render.chunk.ChunkOcclusionDataBuilder;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.world.AbstractChunkRenderManager;
import net.minecraft.client.render.world.ChunkRenderFactory;
import net.minecraft.client.render.world.ListChunkRenderFactoryImpl;
import net.minecraft.client.render.world.ListedChunkRenderManager;
import net.minecraft.client.render.world.VboChunkRenderFactoryImpl;
import net.minecraft.client.render.world.VboChunkRenderManager;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.client.util.math.Matrix4f;
import net.minecraft.client.util.math.Vector3d;
import net.minecraft.client.world.BuiltChunk;
import net.minecraft.client.world.ChunkAssemblyHelper;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.WitherSkullEntity;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloadListener;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypeFilterableList;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldEventListener;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.Chunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector3f;
import org.lwjgl.util.vector.Vector4f;

@Environment(EnvType.CLIENT)
public class WorldRenderer implements WorldEventListener, ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MOON_PHASES = new Identifier("textures/environment/moon_phases.png");
    private static final Identifier SUN = new Identifier("textures/environment/sun.png");
    private static final Identifier CLOUDS = new Identifier("textures/environment/clouds.png");
    private static final Identifier END_SKY = new Identifier("textures/environment/end_sky.png");
    private static final Identifier FORCEFIELD = new Identifier("textures/misc/forcefield.png");
    private final MinecraftClient client;
    private final TextureManager textureManager;
    private final EntityRenderDispatcher entityRenderDispatcher;
    private ClientWorld world;
    private Set chunksToRebuild = Sets.newLinkedHashSet();
    private List visibleChunks = Lists.newArrayListWithCapacity(69696);
    private final Set noCullingBlockEntities = Sets.newHashSet();
    private BuiltChunkStorage chunks;
    private int starsList = -1;
    private int lightSkyList = -1;
    private int darkSkyList = -1;
    private VertexFormat skyVertexFormat;
    private VertexBuffer starsBuffer;
    private VertexBuffer lightSkyBuffer;
    private VertexBuffer darkSkyBuffer;
    private int ticks;
    private final Map blockBreakingInfos = Maps.newHashMap();
    private final Map playingSongs = Maps.newHashMap();
    private final Sprite[] destroySprites = new Sprite[10];
    private Framebuffer entityOutlineFramebuffer;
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
    private final ChunkBuilder chunkBuilder = new ChunkBuilder();
    private AbstractChunkRenderManager chunkRenderManager;
    private int renderDistance = -1;
    private int totalEntityCount = 2;
    private int renderedEntityCount;
    private int hiddenEntityCount;
    private int blockEntityCount;
    private boolean field_10813 = false;
    private BaseFrustum capturedFrustum;
    private final Vector4f[] capturedFrustumOrientation = new Vector4f[8];
    private final Vector3d capturedFrustumPosition = new Vector3d();
    private boolean vbo = false;
    ChunkRenderFactory chunkRenderFactory;
    private double lastTranslucentSortX;
    private double lastTranslucentSortY;
    private double lastTranslucentSortZ;
    private boolean needsTerrainUpdate = true;

    public WorldRenderer(MinecraftClient var1) {
        this.client = var1;
        this.entityRenderDispatcher = var1.getEntityRenderManager();
        this.textureManager = var1.getTextureManager();
        this.textureManager.bindTexture(FORCEFIELD);
        GL11.glTexParameteri(3553, 10242, 10497);
        GL11.glTexParameteri(3553, 10243, 10497);
        GlStateManager.bindTexture(0);
        this.fillDestroySprites();
        this.vbo = GLX.supportsVbo();
        if (this.vbo) {
            this.chunkRenderManager = new VboChunkRenderManager();
            this.chunkRenderFactory = new VboChunkRenderFactoryImpl();
        } else {
            this.chunkRenderManager = new ListedChunkRenderManager();
            this.chunkRenderFactory = new ListChunkRenderFactoryImpl();
        }

        this.skyVertexFormat = new VertexFormat();
        this.skyVertexFormat.method_10334(new VertexFormatElement(0, class_2524.FLOAT, class_2525.POSITION, 3));
        this.renderStars();
        this.renderLightSky();
        this.renderDarkSky();
    }

    @Override
    public void reload(ResourceManager var1) {
        this.fillDestroySprites();
    }

    private void fillDestroySprites() {
        SpriteAtlasTexture var1 = this.client.getSpriteAtlasTexture();

        for (int var2 = 0; var2 < this.destroySprites.length; var2++) {
            this.destroySprites[var2] = var1.getSprite("minecraft:blocks/destroy_stage_" + var2);
        }
    }

    public void setupEntityOutlineShader() {
        if (GLX.shadersSupported) {
            if (GlProgramManager.getInstance() == null) {
                GlProgramManager.newInstance();
            }

            Identifier var1 = new Identifier("shaders/post/entity_outline.json");

            try {
                this.entityOutlineShader = new ShaderEffect(
                    this.client.getTextureManager(), this.client.getResourceManager(), this.client.getFramebuffer(), var1
                );
                this.entityOutlineShader.setupDimensions(this.client.width, this.client.height);
                this.entityOutlineFramebuffer = this.entityOutlineShader.getSecondaryTarget("final");
            } catch (IOException var3) {
                LOGGER.warn("Failed to load shader: " + var1, var3);
                this.entityOutlineShader = null;
                this.entityOutlineFramebuffer = null;
            } catch (JsonSyntaxException var4) {
                LOGGER.warn("Failed to load shader: " + var1, var4);
                this.entityOutlineShader = null;
                this.entityOutlineFramebuffer = null;
            }
        } else {
            this.entityOutlineShader = null;
            this.entityOutlineFramebuffer = null;
        }
    }

    public void drawEntityOutlineFramebuffer() {
        if (this.isEntityOutline()) {
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 0, 1);
            this.entityOutlineFramebuffer.drawInternal(this.client.width, this.client.height, false);
            GlStateManager.disableBlend();
        }
    }

    protected boolean isEntityOutline() {
        return this.entityOutlineFramebuffer != null
            && this.entityOutlineShader != null
            && this.client.player != null
            && this.client.player.isSpectator()
            && this.client.options.spectatorOutlines.isPressed();
    }

    private void renderDarkSky() {
        Tessellator var1 = Tessellator.getInstance();
        BufferBuilder var2 = var1.getBuffer();
        if (this.darkSkyBuffer != null) {
            this.darkSkyBuffer.delete();
        }

        if (this.darkSkyList >= 0) {
            GlAllocationUtils.deleteSingletonList(this.darkSkyList);
            this.darkSkyList = -1;
        }

        if (this.vbo) {
            this.darkSkyBuffer = new VertexBuffer(this.skyVertexFormat);
            this.renderSkyHalf(var2, -16.0F, true);
            var2.end();
            var2.reset();
            this.darkSkyBuffer.data(var2.getByteBuffer());
        } else {
            this.darkSkyList = GlAllocationUtils.genLists(1);
            GL11.glNewList(this.darkSkyList, 4864);
            this.renderSkyHalf(var2, -16.0F, true);
            var1.draw();
            GL11.glEndList();
        }
    }

    private void renderLightSky() {
        Tessellator var1 = Tessellator.getInstance();
        BufferBuilder var2 = var1.getBuffer();
        if (this.lightSkyBuffer != null) {
            this.lightSkyBuffer.delete();
        }

        if (this.lightSkyList >= 0) {
            GlAllocationUtils.deleteSingletonList(this.lightSkyList);
            this.lightSkyList = -1;
        }

        if (this.vbo) {
            this.lightSkyBuffer = new VertexBuffer(this.skyVertexFormat);
            this.renderSkyHalf(var2, 16.0F, false);
            var2.end();
            var2.reset();
            this.lightSkyBuffer.data(var2.getByteBuffer());
        } else {
            this.lightSkyList = GlAllocationUtils.genLists(1);
            GL11.glNewList(this.lightSkyList, 4864);
            this.renderSkyHalf(var2, 16.0F, false);
            var1.draw();
            GL11.glEndList();
        }
    }

    private void renderSkyHalf(BufferBuilder var1, float var2, boolean var3) {
        byte var4 = 64;
        byte var5 = 6;
        var1.method_21806();

        for (short var6 = -384; var6 <= 384; var6 += 64) {
            for (short var7 = -384; var7 <= 384; var7 += 64) {
                float var8 = var6;
                float var9 = var6 + 64;
                if (var3) {
                    var9 = var6;
                    var8 = var6 + 64;
                }

                var1.method_9742(var8, var2, var7);
                var1.method_9742(var9, var2, var7);
                var1.method_9742(var9, var2, var7 + 64);
                var1.method_9742(var8, var2, var7 + 64);
            }
        }
    }

    private void renderStars() {
        Tessellator var1 = Tessellator.getInstance();
        BufferBuilder var2 = var1.getBuffer();
        if (this.starsBuffer != null) {
            this.starsBuffer.delete();
        }

        if (this.starsList >= 0) {
            GlAllocationUtils.deleteSingletonList(this.starsList);
            this.starsList = -1;
        }

        if (this.vbo) {
            this.starsBuffer = new VertexBuffer(this.skyVertexFormat);
            this.renderStars(var2);
            var2.end();
            var2.reset();
            this.starsBuffer.data(var2.getByteBuffer());
        } else {
            this.starsList = GlAllocationUtils.genLists(1);
            GlStateManager.pushMatrix();
            GL11.glNewList(this.starsList, 4864);
            this.renderStars(var2);
            var1.draw();
            GL11.glEndList();
            GlStateManager.popMatrix();
        }
    }

    private void renderStars(BufferBuilder var1) {
        Random var2 = new Random(10842L);
        var1.method_21806();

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
                    var1.method_9742(var14 + var57, var16 + var59, var18 + var61);
                }
            }
        }
    }

    public void setWorld(ClientWorld var1) {
        if (this.world != null) {
            this.world.removeListener(this);
        }

        this.lastCameraChunkUpdateX = Double.MIN_VALUE;
        this.lastCameraChunkUpdateY = Double.MIN_VALUE;
        this.lastCameraChunkUpdateZ = Double.MIN_VALUE;
        this.cameraChunkX = Integer.MIN_VALUE;
        this.cameraChunkY = Integer.MIN_VALUE;
        this.cameraChunkZ = Integer.MIN_VALUE;
        this.entityRenderDispatcher.setWorld(var1);
        this.world = var1;
        if (var1 != null) {
            var1.addListener(this);
            this.reload();
        }
    }

    public void reload() {
        if (this.world != null) {
            this.needsTerrainUpdate = true;
            Blocks.LEAVES.setGraphics(this.client.options.fancyGraphics);
            Blocks.LEAVES2.setGraphics(this.client.options.fancyGraphics);
            this.renderDistance = this.client.options.viewDistance;
            boolean var1 = this.vbo;
            this.vbo = GLX.supportsVbo();
            if (var1 && !this.vbo) {
                this.chunkRenderManager = new ListedChunkRenderManager();
                this.chunkRenderFactory = new ListChunkRenderFactoryImpl();
            } else if (!var1 && this.vbo) {
                this.chunkRenderManager = new VboChunkRenderManager();
                this.chunkRenderFactory = new VboChunkRenderFactoryImpl();
            }

            if (var1 != this.vbo) {
                this.renderStars();
                this.renderLightSky();
                this.renderDarkSky();
            }

            if (this.chunks != null) {
                this.chunks.clear();
            }

            this.clearChunkRenderers();
            synchronized (this.noCullingBlockEntities) {
                this.noCullingBlockEntities.clear();
            }

            this.chunks = new BuiltChunkStorage(this.world, this.client.options.viewDistance, this, this.chunkRenderFactory);
            if (this.world != null) {
                Entity var5 = this.client.getCameraEntity();
                if (var5 != null) {
                    this.chunks.updateCameraPosition(var5.x, var5.z);
                }
            }

            this.totalEntityCount = 2;
        }
    }

    protected void clearChunkRenderers() {
        this.chunksToRebuild.clear();
        this.chunkBuilder.stop();
    }

    public void onResized(int var1, int var2) {
        if (GLX.shadersSupported) {
            if (this.entityOutlineShader != null) {
                this.entityOutlineShader.setupDimensions(var1, var2);
            }
        }
    }

    public void renderEntities(Entity var1, CameraView var2, float var3) {
        if (this.totalEntityCount > 0) {
            this.totalEntityCount--;
        } else {
            double var4 = var1.prevX + (var1.x - var1.prevX) * var3;
            double var6 = var1.prevY + (var1.y - var1.prevY) * var3;
            double var8 = var1.prevZ + (var1.z - var1.prevZ) * var3;
            this.world.profiler.push("prepare");
            BlockEntityRenderDispatcher.INSTANCE
                .updateCamera(this.world, this.client.getTextureManager(), this.client.textRenderer, this.client.getCameraEntity(), var3);
            this.entityRenderDispatcher
                .updateCamera(this.world, this.client.textRenderer, this.client.getCameraEntity(), this.client.targetedEntity, this.client.options, var3);
            this.renderedEntityCount = 0;
            this.hiddenEntityCount = 0;
            this.blockEntityCount = 0;
            Entity var10 = this.client.getCameraEntity();
            double var11 = var10.prevTickX + (var10.x - var10.prevTickX) * var3;
            double var13 = var10.prevTickY + (var10.y - var10.prevTickY) * var3;
            double var15 = var10.prevTickZ + (var10.z - var10.prevTickZ) * var3;
            BlockEntityRenderDispatcher.CAMERA_X = var11;
            BlockEntityRenderDispatcher.CAMERA_Y = var13;
            BlockEntityRenderDispatcher.CAMERA_Z = var15;
            this.entityRenderDispatcher.updateCamera(var11, var13, var15);
            this.client.gameRenderer.enableLightmap();
            this.world.profiler.swap("global");
            List var17 = this.world.getLoadedEntities();
            this.renderedEntityCount = var17.size();

            for (int var18 = 0; var18 < this.world.entities.size(); var18++) {
                Entity var19 = (Entity)this.world.entities.get(var18);
                this.hiddenEntityCount++;
                if (var19.shouldRender(var4, var6, var8)) {
                    this.entityRenderDispatcher.renderEntity(var19, var3);
                }
            }

            if (this.isEntityOutline()) {
                GlStateManager.depthFunc(519);
                GlStateManager.disableFog();
                this.entityOutlineFramebuffer.clear();
                this.entityOutlineFramebuffer.bind(false);
                this.world.profiler.swap("entityOutlines");
                DiffuseLighting.disable();
                this.entityRenderDispatcher.method_10206(true);

                for (int var28 = 0; var28 < var17.size(); var28++) {
                    Entity var33 = (Entity)var17.get(var28);
                    boolean var20 = this.client.getCameraEntity() instanceof LivingEntity && ((LivingEntity)this.client.getCameraEntity()).isSleeping();
                    boolean var21 = var33.shouldRender(var4, var6, var8)
                        && (var33.ignoreCameraFrustum || var2.isBoxInFrustum(var33.getBoundingBox()) || var33.rider == this.client.player)
                        && var33 instanceof PlayerEntity;
                    if ((var33 != this.client.getCameraEntity() || this.client.options.perspective != 0 || var20) && var21) {
                        this.entityRenderDispatcher.renderEntity(var33, var3);
                    }
                }

                this.entityRenderDispatcher.method_10206(false);
                DiffuseLighting.enableNormally();
                GlStateManager.depthMask(false);
                this.entityOutlineShader.render(var3);
                GlStateManager.enableLighting();
                GlStateManager.depthMask(true);
                this.client.getFramebuffer().bind(false);
                GlStateManager.enableFog();
                GlStateManager.enableBlend();
                GlStateManager.enableColorMaterial();
                GlStateManager.depthFunc(515);
                GlStateManager.enableDepthTest();
                GlStateManager.enableAlphaTest();
            }

            this.world.profiler.swap("entities");

            for (class_2424 var34 : this.visibleChunks) {
                Chunk var38 = this.world.getChunk(var34.field_10830.getPos());
                TypeFilterableList var42 = var38.getEntities()[var34.field_10830.getPos().getY() / 16];
                if (!var42.isEmpty()) {
                    for (Entity var23 : var42) {
                        boolean var24 = this.entityRenderDispatcher.shouldRender(var23, var2, var4, var6, var8) || var23.rider == this.client.player;
                        if (var24) {
                            boolean var25 = this.client.getCameraEntity() instanceof LivingEntity
                                ? ((LivingEntity)this.client.getCameraEntity()).isSleeping()
                                : false;
                            if (var23 == this.client.getCameraEntity() && this.client.options.perspective == 0 && !var25
                                || var23.y >= 0.0 && var23.y < 256.0 && !this.world.blockExists(new BlockPos(var23))) {
                                continue;
                            }

                            this.hiddenEntityCount++;
                            this.entityRenderDispatcher.renderEntity(var23, var3);
                        }

                        if (!var24 && var23 instanceof WitherSkullEntity) {
                            this.client.getEntityRenderManager().method_10204(var23, var3);
                        }
                    }
                }
            }

            this.world.profiler.swap("blockentities");
            DiffuseLighting.enableNormally();

            for (class_2424 var35 : this.visibleChunks) {
                List var39 = var35.field_10830.method_10170().getBlockEntities();
                if (!var39.isEmpty()) {
                    for (BlockEntity var45 : var39) {
                        BlockEntityRenderDispatcher.INSTANCE.renderEntity(var45, var3, -1);
                    }
                }
            }

            synchronized (this.noCullingBlockEntities) {
                for (BlockEntity var40 : this.noCullingBlockEntities) {
                    BlockEntityRenderDispatcher.INSTANCE.renderEntity(var40, var3, -1);
                }
            }

            this.preDrawBlockDamage();

            for (BlockBreakingInfo var37 : this.blockBreakingInfos.values()) {
                BlockPos var41 = var37.getPos();
                BlockEntity var44 = this.world.getBlockEntity(var41);
                if (var44 instanceof ChestBlockEntity) {
                    ChestBlockEntity var46 = (ChestBlockEntity)var44;
                    if (var46.neighborChestWest != null) {
                        var41 = var41.offset(Direction.WEST);
                        var44 = this.world.getBlockEntity(var41);
                    } else if (var46.neighborChestNorth != null) {
                        var41 = var41.offset(Direction.NORTH);
                        var44 = this.world.getBlockEntity(var41);
                    }
                }

                Block var47 = this.world.getBlockState(var41).getBlock();
                if (var44 != null
                    && (var47 instanceof ChestBlock || var47 instanceof EnderChestBlock || var47 instanceof AbstractSignBlock || var47 instanceof SkullBlock)) {
                    BlockEntityRenderDispatcher.INSTANCE.renderEntity(var44, var3, var37.getStage());
                }
            }

            this.postDrawBlockDamage();
            this.client.gameRenderer.disableLightmap();
            this.client.profiler.pop();
        }
    }

    public String getChunksDebugString() {
        int var1 = this.chunks.chunks.length;
        int var2 = 0;

        for (class_2424 var4 : this.visibleChunks) {
            ChunkAssemblyHelper var5 = var4.field_10830.field_11070;
            if (var5 != ChunkAssemblyHelper.UNSUPPORTED && !var5.method_10142()) {
                var2++;
            }
        }

        return String.format(
            "C: %d/%d %sD: %d, %s", var2, var1, this.client.chunkCullingEnabled ? "(s) " : "", this.renderDistance, this.chunkBuilder.getDebugString()
        );
    }

    public String getEntitiesDebugString() {
        return "E: "
            + this.hiddenEntityCount
            + "/"
            + this.renderedEntityCount
            + ", B: "
            + this.blockEntityCount
            + ", I: "
            + (this.renderedEntityCount - this.blockEntityCount - this.hiddenEntityCount);
    }

    public void setupTerrain(Entity var1, double var2, CameraView var4, int var5, boolean var6) {
        if (this.client.options.viewDistance != this.renderDistance) {
            this.reload();
        }

        this.world.profiler.push("camera");
        double var7 = var1.x - this.lastCameraChunkUpdateX;
        double var9 = var1.y - this.lastCameraChunkUpdateY;
        double var11 = var1.z - this.lastCameraChunkUpdateZ;
        if (this.cameraChunkX != var1.chunkX
            || this.cameraChunkY != var1.chunkY
            || this.cameraChunkZ != var1.chunkZ
            || var7 * var7 + var9 * var9 + var11 * var11 > 16.0) {
            this.lastCameraChunkUpdateX = var1.x;
            this.lastCameraChunkUpdateY = var1.y;
            this.lastCameraChunkUpdateZ = var1.z;
            this.cameraChunkX = var1.chunkX;
            this.cameraChunkY = var1.chunkY;
            this.cameraChunkZ = var1.chunkZ;
            this.chunks.updateCameraPosition(var1.x, var1.z);
        }

        this.world.profiler.swap("renderlistcamera");
        double var13 = var1.prevTickX + (var1.x - var1.prevTickX) * var2;
        double var15 = var1.prevTickY + (var1.y - var1.prevTickY) * var2;
        double var17 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var2;
        this.chunkRenderManager.setViewPos(var13, var15, var17);
        this.world.profiler.swap("cull");
        if (this.capturedFrustum != null) {
            CullingCameraView var19 = new CullingCameraView(this.capturedFrustum);
            var19.setPos(this.capturedFrustumPosition.x, this.capturedFrustumPosition.y, this.capturedFrustumPosition.z);
            var4 = var19;
        }

        this.client.profiler.swap("culling");
        BlockPos var35 = new BlockPos(var13, var15 + var1.getEyeHeight(), var17);
        BuiltChunk var20 = this.chunks.getRenderedChunk(var35);
        BlockPos var21 = new BlockPos(MathHelper.floor(var13 / 16.0) * 16, MathHelper.floor(var15 / 16.0) * 16, MathHelper.floor(var17 / 16.0) * 16);
        this.needsTerrainUpdate = this.needsTerrainUpdate
            || !this.chunksToRebuild.isEmpty()
            || var1.x != this.lastCameraX
            || var1.y != this.lastCameraY
            || var1.z != this.lastCameraZ
            || var1.pitch != this.lastCameraPitch
            || var1.yaw != this.lastCameraYaw;
        this.lastCameraX = var1.x;
        this.lastCameraY = var1.y;
        this.lastCameraZ = var1.z;
        this.lastCameraPitch = var1.pitch;
        this.lastCameraYaw = var1.yaw;
        boolean var22 = this.capturedFrustum != null;
        if (!var22 && this.needsTerrainUpdate) {
            this.needsTerrainUpdate = false;
            this.visibleChunks = Lists.newArrayList();
            LinkedList var23 = Lists.newLinkedList();
            boolean var24 = this.client.chunkCullingEnabled;
            if (var20 != null) {
                boolean var38 = false;
                class_2424 var41 = new class_2424(this, var20, null, 0, null);
                Set var44 = this.getOpenChunkFaces(var35);
                if (!var44.isEmpty() && var44.size() == 1) {
                    Vector3f var46 = this.getFacing(var1, var2);
                    Direction var29 = Direction.getFacing(var46.x, var46.y, var46.z).getOpposite();
                    var44.remove(var29);
                }

                if (var44.isEmpty()) {
                    var38 = true;
                }

                if (var38 && !var6) {
                    this.visibleChunks.add(var41);
                } else {
                    if (var6 && this.world.getBlockState(var35).getBlock().hasTransparency()) {
                        var24 = false;
                    }

                    var20.method_10156(var5);
                    var23.add(var41);
                }
            } else {
                int var25 = var35.getY() > 0 ? 248 : 8;

                for (int var26 = -this.renderDistance; var26 <= this.renderDistance; var26++) {
                    for (int var27 = -this.renderDistance; var27 <= this.renderDistance; var27++) {
                        BuiltChunk var28 = this.chunks.getRenderedChunk(new BlockPos((var26 << 4) + 8, var25, (var27 << 4) + 8));
                        if (var28 != null && var4.isBoxInFrustum(var28.field_11071)) {
                            var28.method_10156(var5);
                            var23.add(new class_2424(this, var28, null, 0, null));
                        }
                    }
                }
            }

            while (!var23.isEmpty()) {
                class_2424 var39 = (class_2424)var23.poll();
                BuiltChunk var42 = var39.field_10830;
                Direction var45 = var39.field_10831;
                BlockPos var47 = var42.getPos();
                this.visibleChunks.add(var39);

                for (Direction var32 : Direction.values()) {
                    BuiltChunk var33 = this.getAdjacentChunk(var35, var42, var32);
                    if ((!var24 || !var39.field_10832.contains(var32.getOpposite()))
                        && (!var24 || var45 == null || var42.method_10170().isVisibleThrough(var45.getOpposite(), var32))
                        && var33 != null
                        && var33.method_10156(var5)
                        && var4.isBoxInFrustum(var33.field_11071)) {
                        class_2424 var34 = new class_2424(this, var33, var32, var39.field_10833 + 1, null);
                        var34.field_10832.addAll(var39.field_10832);
                        var34.field_10832.add(var32);
                        var23.add(var34);
                    }
                }
            }
        }

        if (this.field_10813) {
            this.captureFrustum(var13, var15, var17);
            this.field_10813 = false;
        }

        this.chunkBuilder.clear();
        Set var36 = this.chunksToRebuild;
        this.chunksToRebuild = Sets.newLinkedHashSet();

        for (class_2424 var40 : this.visibleChunks) {
            BuiltChunk var43 = var40.field_10830;
            if (var43.method_10173() || var36.contains(var43)) {
                this.needsTerrainUpdate = true;
                if (this.isInChunk(var21, var40.field_10830)) {
                    this.client.profiler.push("build near");
                    this.chunkBuilder.upload(var43);
                    var43.method_10162(false);
                    this.client.profiler.pop();
                } else {
                    this.chunksToRebuild.add(var43);
                }
            }
        }

        this.chunksToRebuild.addAll(var36);
        this.client.profiler.pop();
    }

    private boolean isInChunk(BlockPos var1, BuiltChunk var2) {
        BlockPos var3 = var2.getPos();
        if (MathHelper.abs(var1.getX() - var3.getX()) > 16) {
            return false;
        } else {
            return MathHelper.abs(var1.getY() - var3.getY()) > 16 ? false : MathHelper.abs(var1.getZ() - var3.getZ()) <= 16;
        }
    }

    private Set getOpenChunkFaces(BlockPos var1) {
        ChunkOcclusionDataBuilder var2 = new ChunkOcclusionDataBuilder();
        BlockPos var3 = new BlockPos(var1.getX() >> 4 << 4, var1.getY() >> 4 << 4, var1.getZ() >> 4 << 4);
        Chunk var4 = this.world.getChunk(var3);

        for (class_2553 var6 : BlockPos.mutableIterate(var3, var3.add(15, 15, 15))) {
            if (var4.getBlockAtPos(var6).hasTransparency()) {
                var2.markClosed(var6);
            }
        }

        return var2.getOpenFaces(var1);
    }

    private BuiltChunk getAdjacentChunk(BlockPos var1, BuiltChunk var2, Direction var3) {
        BlockPos var4 = var2.method_10161(var3);
        if (MathHelper.abs(var1.getX() - var4.getX()) > this.renderDistance * 16) {
            return null;
        } else if (var4.getY() < 0 || var4.getY() >= 256) {
            return null;
        } else {
            return MathHelper.abs(var1.getZ() - var4.getZ()) > this.renderDistance * 16 ? null : this.chunks.getRenderedChunk(var4);
        }
    }

    private void captureFrustum(double var1, double var3, double var5) {
        this.capturedFrustum = new Frustum();
        ((Frustum)this.capturedFrustum).start();
        Matrix4f var7 = new Matrix4f(this.capturedFrustum.modelMatrix);
        var7.transpose();
        Matrix4f var8 = new Matrix4f(this.capturedFrustum.projectionMatrix);
        var8.transpose();
        Matrix4f var9 = new Matrix4f();
        Matrix4f.mul(var8, var7, var9);
        var9.invert();
        this.capturedFrustumPosition.x = var1;
        this.capturedFrustumPosition.y = var3;
        this.capturedFrustumPosition.z = var5;
        this.capturedFrustumOrientation[0] = new Vector4f(-1.0F, -1.0F, -1.0F, 1.0F);
        this.capturedFrustumOrientation[1] = new Vector4f(1.0F, -1.0F, -1.0F, 1.0F);
        this.capturedFrustumOrientation[2] = new Vector4f(1.0F, 1.0F, -1.0F, 1.0F);
        this.capturedFrustumOrientation[3] = new Vector4f(-1.0F, 1.0F, -1.0F, 1.0F);
        this.capturedFrustumOrientation[4] = new Vector4f(-1.0F, -1.0F, 1.0F, 1.0F);
        this.capturedFrustumOrientation[5] = new Vector4f(1.0F, -1.0F, 1.0F, 1.0F);
        this.capturedFrustumOrientation[6] = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.capturedFrustumOrientation[7] = new Vector4f(-1.0F, 1.0F, 1.0F, 1.0F);

        for (int var10 = 0; var10 < 8; var10++) {
            Matrix4f.transform(var9, this.capturedFrustumOrientation[var10], this.capturedFrustumOrientation[var10]);
            this.capturedFrustumOrientation[var10].x = this.capturedFrustumOrientation[var10].x / this.capturedFrustumOrientation[var10].w;
            this.capturedFrustumOrientation[var10].y = this.capturedFrustumOrientation[var10].y / this.capturedFrustumOrientation[var10].w;
            this.capturedFrustumOrientation[var10].z = this.capturedFrustumOrientation[var10].z / this.capturedFrustumOrientation[var10].w;
            this.capturedFrustumOrientation[var10].w = 1.0F;
        }
    }

    protected Vector3f getFacing(Entity var1, double var2) {
        float var4 = (float)(var1.prevPitch + (var1.pitch - var1.prevPitch) * var2);
        float var5 = (float)(var1.prevYaw + (var1.yaw - var1.prevYaw) * var2);
        if (MinecraftClient.getInstance().options.perspective == 2) {
            var4 += 180.0F;
        }

        float var6 = MathHelper.cos(-var5 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var7 = MathHelper.sin(-var5 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var8 = -MathHelper.cos(-var4 * (float) (Math.PI / 180.0));
        float var9 = MathHelper.sin(-var4 * (float) (Math.PI / 180.0));
        return new Vector3f(var7 * var8, var9, var6 * var8);
    }

    public int renderLayer(RenderLayer var1, double var2, int var4, Entity var5) {
        DiffuseLighting.disable();
        if (var1 == RenderLayer.TRANSLUCENT) {
            this.client.profiler.push("translucent_sort");
            double var6 = var5.x - this.lastTranslucentSortX;
            double var8 = var5.y - this.lastTranslucentSortY;
            double var10 = var5.z - this.lastTranslucentSortZ;
            if (var6 * var6 + var8 * var8 + var10 * var10 > 1.0) {
                this.lastTranslucentSortX = var5.x;
                this.lastTranslucentSortY = var5.y;
                this.lastTranslucentSortZ = var5.z;
                int var12 = 0;

                for (class_2424 var14 : this.visibleChunks) {
                    if (var14.field_10830.field_11070.isUnused(var1) && var12++ < 15) {
                        this.chunkBuilder.method_10133(var14.field_10830);
                    }
                }
            }

            this.client.profiler.pop();
        }

        this.client.profiler.push("filterempty");
        int var15 = 0;
        boolean var7 = var1 == RenderLayer.TRANSLUCENT;
        int var16 = var7 ? this.visibleChunks.size() - 1 : 0;
        int var9 = var7 ? -1 : this.visibleChunks.size();
        int var17 = var7 ? -1 : 1;

        for (int var11 = var16; var11 != var9; var11 += var17) {
            BuiltChunk var18 = ((class_2424)this.visibleChunks.get(var11)).field_10830;
            if (!var18.method_10170().method_10149(var1)) {
                var15++;
                this.chunkRenderManager.method_9771(var18, var1);
            }
        }

        this.client.profiler.swap("render_" + var1);
        this.renderLayer(var1);
        this.client.profiler.pop();
        return var15;
    }

    private void renderLayer(RenderLayer var1) {
        this.client.gameRenderer.enableLightmap();
        if (GLX.supportsVbo()) {
            GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
            GLX.gl13ClientActiveTexture(GLX.textureUnit);
            GL11.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            GLX.gl13ClientActiveTexture(GLX.lightmapTextureUnit);
            GL11.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            GLX.gl13ClientActiveTexture(GLX.textureUnit);
            GL11.glEnableClientState(GL11.GL_COLOR_ARRAY);
        }

        this.chunkRenderManager.render(var1);
        if (GLX.supportsVbo()) {
            for (VertexFormatElement var4 : VertexFormats.BLOCK.getElements()) {
                class_2525 var5 = var4.method_10349();
                int var6 = var4.getIndex();
                switch (var5) {
                    case POSITION:
                        GL11.glDisableClientState(GL11.GL_VERTEX_ARRAY);
                        break;
                    case UV:
                        GLX.gl13ClientActiveTexture(GLX.textureUnit + var6);
                        GL11.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
                        GLX.gl13ClientActiveTexture(GLX.textureUnit);
                        break;
                    case COLOR:
                        GL11.glDisableClientState(GL11.GL_COLOR_ARRAY);
                        GlStateManager.clearColor();
                }
            }
        }

        this.client.gameRenderer.disableLightmap();
    }

    private void clearBlockBreakingInfo(Iterator var1) {
        while (var1.hasNext()) {
            BlockBreakingInfo var2 = (BlockBreakingInfo)var1.next();
            int var3 = var2.getLastUpdateTick();
            if (this.ticks - var3 > 400) {
                var1.remove();
            }
        }
    }

    public void tick() {
        this.ticks++;
        if (this.ticks % 20 == 0) {
            this.clearBlockBreakingInfo(this.blockBreakingInfos.values().iterator());
        }
    }

    private void renderEndSky() {
        GlStateManager.disableFog();
        GlStateManager.disableAlphaTest();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        DiffuseLighting.disable();
        GlStateManager.depthMask(false);
        this.textureManager.bindTexture(END_SKY);
        Tessellator var1 = Tessellator.getInstance();
        BufferBuilder var2 = var1.getBuffer();

        for (int var3 = 0; var3 < 6; var3++) {
            GlStateManager.pushMatrix();
            if (var3 == 1) {
                GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var3 == 2) {
                GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var3 == 3) {
                GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var3 == 4) {
                GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
            }

            if (var3 == 5) {
                GlStateManager.rotate(-90.0F, 0.0F, 0.0F, 1.0F);
            }

            var2.method_21806();
            var2.method_21807(2631720);
            var2.method_9728(-100.0, -100.0, -100.0, 0.0, 0.0);
            var2.method_9728(-100.0, -100.0, 100.0, 0.0, 16.0);
            var2.method_9728(100.0, -100.0, 100.0, 16.0, 16.0);
            var2.method_9728(100.0, -100.0, -100.0, 16.0, 0.0);
            var1.draw();
            GlStateManager.popMatrix();
        }

        GlStateManager.depthMask(true);
        GlStateManager.enableTexture();
        GlStateManager.enableAlphaTest();
    }

    public void renderSky(float var1, int var2) {
        if (this.client.world.dimension.getType() == 1) {
            this.renderEndSky();
        } else if (this.client.world.dimension.canPlayersSleep()) {
            GlStateManager.disableTexture();
            Vec3d var3 = this.world.method_3631(this.client.getCameraEntity(), var1);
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

            GlStateManager.color(var4, var5, var6);
            Tessellator var23 = Tessellator.getInstance();
            BufferBuilder var24 = var23.getBuffer();
            GlStateManager.depthMask(false);
            GlStateManager.enableFog();
            GlStateManager.color(var4, var5, var6);
            if (this.vbo) {
                this.lightSkyBuffer.bind();
                GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
                GL11.glVertexPointer(3, 5126, 12, 0L);
                this.lightSkyBuffer.draw(7);
                this.lightSkyBuffer.unbind();
                GL11.glDisableClientState(GL11.GL_VERTEX_ARRAY);
            } else {
                GlStateManager.callList(this.lightSkyList);
            }

            GlStateManager.disableFog();
            GlStateManager.disableAlphaTest();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            DiffuseLighting.disable();
            float[] var25 = this.world.dimension.getBackgroundColor(this.world.getSkyAngle(var1), var1);
            if (var25 != null) {
                GlStateManager.disableTexture();
                GlStateManager.shadeModel(7425);
                GlStateManager.pushMatrix();
                GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(MathHelper.sin(this.world.getSkyAngleRadians(var1)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
                GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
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

                var24.method_9737(6);
                var24.method_9731(var10, var11, var12, var25[3]);
                var24.method_9742(0.0, 100.0, 0.0);
                byte var31 = 16;
                var24.method_9731(var25[0], var25[1], var25[2], 0.0F);

                for (int var34 = 0; var34 <= 16; var34++) {
                    float var38 = var34 * (float) Math.PI * 2.0F / 16.0F;
                    float var16 = MathHelper.sin(var38);
                    float var17 = MathHelper.cos(var38);
                    var24.method_9742(var16 * 120.0F, var17 * 120.0F, -var17 * 40.0F * var25[3]);
                }

                var23.draw();
                GlStateManager.popMatrix();
                GlStateManager.shadeModel(7424);
            }

            GlStateManager.enableTexture();
            GlStateManager.blendFuncSeparate(770, 1, 1, 0);
            GlStateManager.pushMatrix();
            float var26 = 1.0F - this.world.getRainGradient(var1);
            float var28 = 0.0F;
            float var29 = 0.0F;
            float var32 = 0.0F;
            GlStateManager.color(1.0F, 1.0F, 1.0F, var26);
            GlStateManager.translate(0.0F, 0.0F, 0.0F);
            GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(this.world.getSkyAngle(var1) * 360.0F, 1.0F, 0.0F, 0.0F);
            float var35 = 30.0F;
            this.textureManager.bindTexture(SUN);
            var24.method_21806();
            var24.method_9728(-var35, 100.0, -var35, 0.0, 0.0);
            var24.method_9728(var35, 100.0, -var35, 1.0, 0.0);
            var24.method_9728(var35, 100.0, var35, 1.0, 1.0);
            var24.method_9728(-var35, 100.0, var35, 0.0, 1.0);
            var23.draw();
            var35 = 20.0F;
            this.textureManager.bindTexture(MOON_PHASES);
            int var39 = this.world.getMoonPhase();
            int var41 = var39 % 4;
            int var42 = var39 / 4 % 2;
            float var18 = (var41 + 0) / 4.0F;
            float var19 = (var42 + 0) / 2.0F;
            float var20 = (var41 + 1) / 4.0F;
            float var21 = (var42 + 1) / 2.0F;
            var24.method_21806();
            var24.method_9728(-var35, -100.0, var35, var20, var21);
            var24.method_9728(var35, -100.0, var35, var18, var21);
            var24.method_9728(var35, -100.0, -var35, var18, var19);
            var24.method_9728(-var35, -100.0, -var35, var20, var19);
            var23.draw();
            GlStateManager.disableTexture();
            float var22 = this.world.method_3707(var1) * var26;
            if (var22 > 0.0F) {
                GlStateManager.color(var22, var22, var22, var22);
                if (this.vbo) {
                    this.starsBuffer.bind();
                    GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
                    GL11.glVertexPointer(3, 5126, 12, 0L);
                    this.starsBuffer.draw(7);
                    this.starsBuffer.unbind();
                    GL11.glDisableClientState(GL11.GL_VERTEX_ARRAY);
                } else {
                    GlStateManager.callList(this.starsList);
                }
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.disableBlend();
            GlStateManager.enableAlphaTest();
            GlStateManager.enableFog();
            GlStateManager.popMatrix();
            GlStateManager.disableTexture();
            GlStateManager.color(0.0F, 0.0F, 0.0F);
            double var27 = this.client.player.getCameraPosVec(var1).y - this.world.getHorizonHeight();
            if (var27 < 0.0) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(0.0F, 12.0F, 0.0F);
                if (this.vbo) {
                    this.darkSkyBuffer.bind();
                    GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
                    GL11.glVertexPointer(3, 5126, 12, 0L);
                    this.darkSkyBuffer.draw(7);
                    this.darkSkyBuffer.unbind();
                    GL11.glDisableClientState(GL11.GL_VERTEX_ARRAY);
                } else {
                    GlStateManager.callList(this.darkSkyList);
                }

                GlStateManager.popMatrix();
                var29 = 1.0F;
                var32 = -((float)(var27 + 65.0));
                var35 = -1.0F;
                float var40 = var32;
                var24.method_21806();
                var24.method_21800(0, 255);
                var24.method_9742(-1.0, var40, 1.0);
                var24.method_9742(1.0, var40, 1.0);
                var24.method_9742(1.0, -1.0, 1.0);
                var24.method_9742(-1.0, -1.0, 1.0);
                var24.method_9742(-1.0, -1.0, -1.0);
                var24.method_9742(1.0, -1.0, -1.0);
                var24.method_9742(1.0, var40, -1.0);
                var24.method_9742(-1.0, var40, -1.0);
                var24.method_9742(1.0, -1.0, -1.0);
                var24.method_9742(1.0, -1.0, 1.0);
                var24.method_9742(1.0, var40, 1.0);
                var24.method_9742(1.0, var40, -1.0);
                var24.method_9742(-1.0, var40, -1.0);
                var24.method_9742(-1.0, var40, 1.0);
                var24.method_9742(-1.0, -1.0, 1.0);
                var24.method_9742(-1.0, -1.0, -1.0);
                var24.method_9742(-1.0, -1.0, -1.0);
                var24.method_9742(-1.0, -1.0, 1.0);
                var24.method_9742(1.0, -1.0, 1.0);
                var24.method_9742(1.0, -1.0, -1.0);
                var23.draw();
            }

            if (this.world.dimension.hasGround()) {
                GlStateManager.color(var4 * 0.2F + 0.04F, var5 * 0.2F + 0.04F, var6 * 0.6F + 0.1F);
            } else {
                GlStateManager.color(var4, var5, var6);
            }

            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, -((float)(var27 - 16.0)), 0.0F);
            GlStateManager.callList(this.darkSkyList);
            GlStateManager.popMatrix();
            GlStateManager.enableTexture();
            GlStateManager.depthMask(true);
        }
    }

    public void renderClouds(float var1, int var2) {
        if (this.client.world.dimension.canPlayersSleep()) {
            if (this.client.options.getCloudMode() == 2) {
                this.renderFancyClouds(var1, var2);
            } else {
                GlStateManager.disableCull();
                float var3 = (float)(
                    this.client.getCameraEntity().prevTickY + (this.client.getCameraEntity().y - this.client.getCameraEntity().prevTickY) * var1
                );
                byte var4 = 32;
                byte var5 = 8;
                Tessellator var6 = Tessellator.getInstance();
                BufferBuilder var7 = var6.getBuffer();
                this.textureManager.bindTexture(CLOUDS);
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
                double var15 = this.client.getCameraEntity().prevX
                    + (this.client.getCameraEntity().x - this.client.getCameraEntity().prevX) * var1
                    + var27 * 0.03F;
                double var17 = this.client.getCameraEntity().prevZ + (this.client.getCameraEntity().z - this.client.getCameraEntity().prevZ) * var1;
                int var19 = MathHelper.floor(var15 / 2048.0);
                int var20 = MathHelper.floor(var17 / 2048.0);
                var15 -= var19 * 2048;
                var17 -= var20 * 2048;
                float var21 = this.world.dimension.getCloudHeight() - var3 + 0.33F;
                float var22 = (float)(var15 * 4.8828125E-4);
                float var23 = (float)(var17 * 4.8828125E-4);
                var7.method_21806();
                var7.method_9731(var9, var10, var11, 0.8F);

                for (short var24 = -256; var24 < 256; var24 += 32) {
                    for (short var25 = -256; var25 < 256; var25 += 32) {
                        var7.method_9728(var24 + 0, var21, var25 + 32, (var24 + 0) * 4.8828125E-4F + var22, (var25 + 32) * 4.8828125E-4F + var23);
                        var7.method_9728(var24 + 32, var21, var25 + 32, (var24 + 32) * 4.8828125E-4F + var22, (var25 + 32) * 4.8828125E-4F + var23);
                        var7.method_9728(var24 + 32, var21, var25 + 0, (var24 + 32) * 4.8828125E-4F + var22, (var25 + 0) * 4.8828125E-4F + var23);
                        var7.method_9728(var24 + 0, var21, var25 + 0, (var24 + 0) * 4.8828125E-4F + var22, (var25 + 0) * 4.8828125E-4F + var23);
                    }
                }

                var6.draw();
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.disableBlend();
                GlStateManager.enableCull();
            }
        }
    }

    public boolean hasThickFog(double var1, double var3, double var5, float var7) {
        return false;
    }

    private void renderFancyClouds(float var1, int var2) {
        GlStateManager.disableCull();
        float var3 = (float)(this.client.getCameraEntity().prevTickY + (this.client.getCameraEntity().y - this.client.getCameraEntity().prevTickY) * var1);
        Tessellator var4 = Tessellator.getInstance();
        BufferBuilder var5 = var4.getBuffer();
        float var6 = 12.0F;
        float var7 = 4.0F;
        double var8 = this.ticks + var1;
        double var10 = (this.client.getCameraEntity().prevX + (this.client.getCameraEntity().x - this.client.getCameraEntity().prevX) * var1 + var8 * 0.03F)
            / 12.0;
        double var12 = (this.client.getCameraEntity().prevZ + (this.client.getCameraEntity().z - this.client.getCameraEntity().prevZ) * var1) / 12.0 + 0.33F;
        float var14 = this.world.dimension.getCloudHeight() - var3 + 0.33F;
        int var15 = MathHelper.floor(var10 / 2048.0);
        int var16 = MathHelper.floor(var12 / 2048.0);
        var10 -= var15 * 2048;
        var12 -= var16 * 2048;
        this.textureManager.bindTexture(CLOUDS);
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
        GlStateManager.scale(12.0F, 1.0F, 12.0F);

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
                    var5.method_21806();
                    float var32 = var30 * 8;
                    float var33 = var31 * 8;
                    float var34 = var32 - var24;
                    float var35 = var33 - var25;
                    if (var14 > -5.0F) {
                        var5.method_9731(var18 * 0.7F, var19 * 0.7F, var20 * 0.7F, 0.8F);
                        var5.method_21808(0.0F, -1.0F, 0.0F);
                        var5.method_9728(var34 + 0.0F, var14 + 0.0F, var35 + 8.0F, (var32 + 0.0F) * 0.00390625F + var40, (var33 + 8.0F) * 0.00390625F + var41);
                        var5.method_9728(var34 + 8.0F, var14 + 0.0F, var35 + 8.0F, (var32 + 8.0F) * 0.00390625F + var40, (var33 + 8.0F) * 0.00390625F + var41);
                        var5.method_9728(var34 + 8.0F, var14 + 0.0F, var35 + 0.0F, (var32 + 8.0F) * 0.00390625F + var40, (var33 + 0.0F) * 0.00390625F + var41);
                        var5.method_9728(var34 + 0.0F, var14 + 0.0F, var35 + 0.0F, (var32 + 0.0F) * 0.00390625F + var40, (var33 + 0.0F) * 0.00390625F + var41);
                    }

                    if (var14 <= 5.0F) {
                        var5.method_9731(var18, var19, var20, 0.8F);
                        var5.method_21808(0.0F, 1.0F, 0.0F);
                        var5.method_9728(
                            var34 + 0.0F, var14 + 4.0F - 9.765625E-4F, var35 + 8.0F, (var32 + 0.0F) * 0.00390625F + var40, (var33 + 8.0F) * 0.00390625F + var41
                        );
                        var5.method_9728(
                            var34 + 8.0F, var14 + 4.0F - 9.765625E-4F, var35 + 8.0F, (var32 + 8.0F) * 0.00390625F + var40, (var33 + 8.0F) * 0.00390625F + var41
                        );
                        var5.method_9728(
                            var34 + 8.0F, var14 + 4.0F - 9.765625E-4F, var35 + 0.0F, (var32 + 8.0F) * 0.00390625F + var40, (var33 + 0.0F) * 0.00390625F + var41
                        );
                        var5.method_9728(
                            var34 + 0.0F, var14 + 4.0F - 9.765625E-4F, var35 + 0.0F, (var32 + 0.0F) * 0.00390625F + var40, (var33 + 0.0F) * 0.00390625F + var41
                        );
                    }

                    var5.method_9731(var18 * 0.9F, var19 * 0.9F, var20 * 0.9F, 0.8F);
                    if (var30 > -1) {
                        var5.method_21808(-1.0F, 0.0F, 0.0F);

                        for (int var36 = 0; var36 < 8; var36++) {
                            var5.method_9728(
                                var34 + var36 + 0.0F,
                                var14 + 0.0F,
                                var35 + 8.0F,
                                (var32 + var36 + 0.5F) * 0.00390625F + var40,
                                (var33 + 8.0F) * 0.00390625F + var41
                            );
                            var5.method_9728(
                                var34 + var36 + 0.0F,
                                var14 + 4.0F,
                                var35 + 8.0F,
                                (var32 + var36 + 0.5F) * 0.00390625F + var40,
                                (var33 + 8.0F) * 0.00390625F + var41
                            );
                            var5.method_9728(
                                var34 + var36 + 0.0F,
                                var14 + 4.0F,
                                var35 + 0.0F,
                                (var32 + var36 + 0.5F) * 0.00390625F + var40,
                                (var33 + 0.0F) * 0.00390625F + var41
                            );
                            var5.method_9728(
                                var34 + var36 + 0.0F,
                                var14 + 0.0F,
                                var35 + 0.0F,
                                (var32 + var36 + 0.5F) * 0.00390625F + var40,
                                (var33 + 0.0F) * 0.00390625F + var41
                            );
                        }
                    }

                    if (var30 <= 1) {
                        var5.method_21808(1.0F, 0.0F, 0.0F);

                        for (int var42 = 0; var42 < 8; var42++) {
                            var5.method_9728(
                                var34 + var42 + 1.0F - 9.765625E-4F,
                                var14 + 0.0F,
                                var35 + 8.0F,
                                (var32 + var42 + 0.5F) * 0.00390625F + var40,
                                (var33 + 8.0F) * 0.00390625F + var41
                            );
                            var5.method_9728(
                                var34 + var42 + 1.0F - 9.765625E-4F,
                                var14 + 4.0F,
                                var35 + 8.0F,
                                (var32 + var42 + 0.5F) * 0.00390625F + var40,
                                (var33 + 8.0F) * 0.00390625F + var41
                            );
                            var5.method_9728(
                                var34 + var42 + 1.0F - 9.765625E-4F,
                                var14 + 4.0F,
                                var35 + 0.0F,
                                (var32 + var42 + 0.5F) * 0.00390625F + var40,
                                (var33 + 0.0F) * 0.00390625F + var41
                            );
                            var5.method_9728(
                                var34 + var42 + 1.0F - 9.765625E-4F,
                                var14 + 0.0F,
                                var35 + 0.0F,
                                (var32 + var42 + 0.5F) * 0.00390625F + var40,
                                (var33 + 0.0F) * 0.00390625F + var41
                            );
                        }
                    }

                    var5.method_9731(var18 * 0.8F, var19 * 0.8F, var20 * 0.8F, 0.8F);
                    if (var31 > -1) {
                        var5.method_21808(0.0F, 0.0F, -1.0F);

                        for (int var43 = 0; var43 < 8; var43++) {
                            var5.method_9728(
                                var34 + 0.0F,
                                var14 + 4.0F,
                                var35 + var43 + 0.0F,
                                (var32 + 0.0F) * 0.00390625F + var40,
                                (var33 + var43 + 0.5F) * 0.00390625F + var41
                            );
                            var5.method_9728(
                                var34 + 8.0F,
                                var14 + 4.0F,
                                var35 + var43 + 0.0F,
                                (var32 + 8.0F) * 0.00390625F + var40,
                                (var33 + var43 + 0.5F) * 0.00390625F + var41
                            );
                            var5.method_9728(
                                var34 + 8.0F,
                                var14 + 0.0F,
                                var35 + var43 + 0.0F,
                                (var32 + 8.0F) * 0.00390625F + var40,
                                (var33 + var43 + 0.5F) * 0.00390625F + var41
                            );
                            var5.method_9728(
                                var34 + 0.0F,
                                var14 + 0.0F,
                                var35 + var43 + 0.0F,
                                (var32 + 0.0F) * 0.00390625F + var40,
                                (var33 + var43 + 0.5F) * 0.00390625F + var41
                            );
                        }
                    }

                    if (var31 <= 1) {
                        var5.method_21808(0.0F, 0.0F, 1.0F);

                        for (int var44 = 0; var44 < 8; var44++) {
                            var5.method_9728(
                                var34 + 0.0F,
                                var14 + 4.0F,
                                var35 + var44 + 1.0F - 9.765625E-4F,
                                (var32 + 0.0F) * 0.00390625F + var40,
                                (var33 + var44 + 0.5F) * 0.00390625F + var41
                            );
                            var5.method_9728(
                                var34 + 8.0F,
                                var14 + 4.0F,
                                var35 + var44 + 1.0F - 9.765625E-4F,
                                (var32 + 8.0F) * 0.00390625F + var40,
                                (var33 + var44 + 0.5F) * 0.00390625F + var41
                            );
                            var5.method_9728(
                                var34 + 8.0F,
                                var14 + 0.0F,
                                var35 + var44 + 1.0F - 9.765625E-4F,
                                (var32 + 8.0F) * 0.00390625F + var40,
                                (var33 + var44 + 0.5F) * 0.00390625F + var41
                            );
                            var5.method_9728(
                                var34 + 0.0F,
                                var14 + 0.0F,
                                var35 + var44 + 1.0F - 9.765625E-4F,
                                (var32 + 0.0F) * 0.00390625F + var40,
                                (var33 + var44 + 0.5F) * 0.00390625F + var41
                            );
                        }
                    }

                    var4.draw();
                }
            }
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
    }

    public void updateChunks(long var1) {
        this.needsTerrainUpdate = this.needsTerrainUpdate | this.chunkBuilder.upload(var1);
        if (!this.chunksToRebuild.isEmpty()) {
            Iterator var3 = this.chunksToRebuild.iterator();

            for (int var4 = Math.max(this.client.options.field_22365, 1); var3.hasNext() && var4 > 0; var4--) {
                BuiltChunk var5 = (BuiltChunk)var3.next();
                if (!this.chunkBuilder.send(var5)) {
                    break;
                }

                var5.method_10162(false);
                var3.remove();
                long var6 = var1 - System.nanoTime();
                if (var6 < 0L) {
                    break;
                }
            }
        }
    }

    public void renderWorldBorder(Entity var1, float var2) {
        Tessellator var3 = Tessellator.getInstance();
        BufferBuilder var4 = var3.getBuffer();
        WorldBorder var5 = this.world.getWorldBorder();
        double var6 = this.client.options.viewDistance * 16;
        if (!(var1.x < var5.getBoundEast() - var6)
            || !(var1.x > var5.getBoundWest() + var6)
            || !(var1.z < var5.getBoundSouth() - var6)
            || !(var1.z > var5.getBoundNorth() + var6)) {
            double var8 = 1.0 - var5.getDistanceInsideBorder(var1) / var6;
            var8 = Math.pow(var8, 4.0);
            double var10 = var1.prevTickX + (var1.x - var1.prevTickX) * var2;
            double var12 = var1.prevTickY + (var1.y - var1.prevTickY) * var2;
            double var14 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var2;
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 1, 1, 0);
            this.textureManager.bindTexture(FORCEFIELD);
            GlStateManager.depthMask(false);
            GlStateManager.pushMatrix();
            int var16 = var5.getWorldBorderStage().getColor();
            float var17 = (var16 >> 16 & 0xFF) / 255.0F;
            float var18 = (var16 >> 8 & 0xFF) / 255.0F;
            float var19 = (var16 & 0xFF) / 255.0F;
            GlStateManager.color(var17, var18, var19, (float)var8);
            GlStateManager.polygonOffset(-3.0F, -3.0F);
            GlStateManager.enablePolyOffset();
            GlStateManager.alphaFunc(516, 0.1F);
            GlStateManager.enableAlphaTest();
            GlStateManager.disableCull();
            float var20 = (float)(MinecraftClient.getTime() % 3000L) / 3000.0F;
            float var21 = 0.0F;
            float var22 = 0.0F;
            float var23 = 128.0F;
            var4.method_21806();
            var4.offset(-var10, -var12, -var14);
            var4.enableTexture();
            double var24 = Math.max(MathHelper.floor(var14 - var6), var5.getBoundNorth());
            double var26 = Math.min(MathHelper.ceil(var14 + var6), var5.getBoundSouth());
            if (var10 > var5.getBoundEast() - var6) {
                float var28 = 0.0F;

                for (double var29 = var24; var29 < var26; var28 += 0.5F) {
                    double var31 = Math.min(1.0, var26 - var29);
                    float var33 = (float)var31 * 0.5F;
                    var4.method_9728(var5.getBoundEast(), 256.0, var29, var20 + var28, var20 + 0.0F);
                    var4.method_9728(var5.getBoundEast(), 256.0, var29 + var31, var20 + var33 + var28, var20 + 0.0F);
                    var4.method_9728(var5.getBoundEast(), 0.0, var29 + var31, var20 + var33 + var28, var20 + 128.0F);
                    var4.method_9728(var5.getBoundEast(), 0.0, var29, var20 + var28, var20 + 128.0F);
                    var29++;
                }
            }

            if (var10 < var5.getBoundWest() + var6) {
                float var37 = 0.0F;

                for (double var40 = var24; var40 < var26; var37 += 0.5F) {
                    double var43 = Math.min(1.0, var26 - var40);
                    float var46 = (float)var43 * 0.5F;
                    var4.method_9728(var5.getBoundWest(), 256.0, var40, var20 + var37, var20 + 0.0F);
                    var4.method_9728(var5.getBoundWest(), 256.0, var40 + var43, var20 + var46 + var37, var20 + 0.0F);
                    var4.method_9728(var5.getBoundWest(), 0.0, var40 + var43, var20 + var46 + var37, var20 + 128.0F);
                    var4.method_9728(var5.getBoundWest(), 0.0, var40, var20 + var37, var20 + 128.0F);
                    var40++;
                }
            }

            var24 = Math.max(MathHelper.floor(var10 - var6), var5.getBoundWest());
            var26 = Math.min(MathHelper.ceil(var10 + var6), var5.getBoundEast());
            if (var14 > var5.getBoundSouth() - var6) {
                float var38 = 0.0F;

                for (double var41 = var24; var41 < var26; var38 += 0.5F) {
                    double var44 = Math.min(1.0, var26 - var41);
                    float var47 = (float)var44 * 0.5F;
                    var4.method_9728(var41, 256.0, var5.getBoundSouth(), var20 + var38, var20 + 0.0F);
                    var4.method_9728(var41 + var44, 256.0, var5.getBoundSouth(), var20 + var47 + var38, var20 + 0.0F);
                    var4.method_9728(var41 + var44, 0.0, var5.getBoundSouth(), var20 + var47 + var38, var20 + 128.0F);
                    var4.method_9728(var41, 0.0, var5.getBoundSouth(), var20 + var38, var20 + 128.0F);
                    var41++;
                }
            }

            if (var14 < var5.getBoundNorth() + var6) {
                float var39 = 0.0F;

                for (double var42 = var24; var42 < var26; var39 += 0.5F) {
                    double var45 = Math.min(1.0, var26 - var42);
                    float var48 = (float)var45 * 0.5F;
                    var4.method_9728(var42, 256.0, var5.getBoundNorth(), var20 + var39, var20 + 0.0F);
                    var4.method_9728(var42 + var45, 256.0, var5.getBoundNorth(), var20 + var48 + var39, var20 + 0.0F);
                    var4.method_9728(var42 + var45, 0.0, var5.getBoundNorth(), var20 + var48 + var39, var20 + 128.0F);
                    var4.method_9728(var42, 0.0, var5.getBoundNorth(), var20 + var39, var20 + 128.0F);
                    var42++;
                }
            }

            var3.draw();
            var4.offset(0.0, 0.0, 0.0);
            GlStateManager.enableCull();
            GlStateManager.disableAlphaTest();
            GlStateManager.polygonOffset(0.0F, 0.0F);
            GlStateManager.disablePolyOffset();
            GlStateManager.enableAlphaTest();
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
            GlStateManager.depthMask(true);
        }
    }

    private void preDrawBlockDamage() {
        GlStateManager.blendFuncSeparate(774, 768, 1, 0);
        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 0.5F);
        GlStateManager.polygonOffset(-3.0F, -3.0F);
        GlStateManager.enablePolyOffset();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.enableAlphaTest();
        GlStateManager.pushMatrix();
    }

    private void postDrawBlockDamage() {
        GlStateManager.disableAlphaTest();
        GlStateManager.polygonOffset(0.0F, 0.0F);
        GlStateManager.disablePolyOffset();
        GlStateManager.enableAlphaTest();
        GlStateManager.depthMask(true);
        GlStateManager.popMatrix();
    }

    public void drawBlockDamage(Tessellator var1, BufferBuilder var2, Entity var3, float var4) {
        double var5 = var3.prevTickX + (var3.x - var3.prevTickX) * var4;
        double var7 = var3.prevTickY + (var3.y - var3.prevTickY) * var4;
        double var9 = var3.prevTickZ + (var3.z - var3.prevTickZ) * var4;
        if (!this.blockBreakingInfos.isEmpty()) {
            this.textureManager.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            this.preDrawBlockDamage();
            var2.method_21806();
            var2.method_21802(VertexFormats.BLOCK);
            var2.offset(-var5, -var7, -var9);
            var2.enableTexture();
            Iterator var11 = this.blockBreakingInfos.values().iterator();

            while (var11.hasNext()) {
                BlockBreakingInfo var12 = (BlockBreakingInfo)var11.next();
                BlockPos var13 = var12.getPos();
                double var14 = var13.getX() - var5;
                double var16 = var13.getY() - var7;
                double var18 = var13.getZ() - var9;
                Block var20 = this.world.getBlockState(var13).getBlock();
                if (!(var20 instanceof ChestBlock)
                    && !(var20 instanceof EnderChestBlock)
                    && !(var20 instanceof AbstractSignBlock)
                    && !(var20 instanceof SkullBlock)) {
                    if (var14 * var14 + var16 * var16 + var18 * var18 > 1024.0) {
                        var11.remove();
                    } else {
                        BlockState var21 = this.world.getBlockState(var13);
                        if (var21.getBlock().getMaterial() != Material.AIR) {
                            int var22 = var12.getStage();
                            Sprite var23 = this.destroySprites[var22];
                            BlockRenderManager var24 = this.client.getBlockRenderManager();
                            var24.renderDamage(var21, var13, var23, this.world);
                        }
                    }
                }
            }

            var1.draw();
            var2.offset(0.0, 0.0, 0.0);
            this.postDrawBlockDamage();
        }
    }

    public void drawBlockOutline(PlayerEntity var1, BlockHitResult var2, int var3, float var4) {
        if (var3 == 0 && var2.hitResult == HitResultType.BLOCK) {
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            GlStateManager.color(0.0F, 0.0F, 0.0F, 0.4F);
            GL11.glLineWidth(2.0F);
            GlStateManager.disableTexture();
            GlStateManager.depthMask(false);
            float var5 = 0.002F;
            BlockPos var6 = var2.getBlockPos();
            Block var7 = this.world.getBlockState(var6).getBlock();
            if (var7.getMaterial() != Material.AIR && this.world.getWorldBorder().contains(var6)) {
                var7.setBoundingBox(this.world, var6);
                double var8 = var1.prevTickX + (var1.x - var1.prevTickX) * var4;
                double var10 = var1.prevTickY + (var1.y - var1.prevTickY) * var4;
                double var12 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var4;
                method_9896(var7.getSelectionBox(this.world, var6).expand(0.002F, 0.002F, 0.002F).offset(-var8, -var10, -var12), -1);
            }

            GlStateManager.depthMask(true);
            GlStateManager.enableTexture();
            GlStateManager.disableBlend();
        }
    }

    public static void method_9896(Box var0, int var1) {
        Tessellator var2 = Tessellator.getInstance();
        BufferBuilder var3 = var2.getBuffer();
        var3.method_9737(3);
        if (var1 != -1) {
            var3.method_21807(var1);
        }

        var3.method_9742(var0.minX, var0.minY, var0.minZ);
        var3.method_9742(var0.maxX, var0.minY, var0.minZ);
        var3.method_9742(var0.maxX, var0.minY, var0.maxZ);
        var3.method_9742(var0.minX, var0.minY, var0.maxZ);
        var3.method_9742(var0.minX, var0.minY, var0.minZ);
        var2.draw();
        var3.method_9737(3);
        if (var1 != -1) {
            var3.method_21807(var1);
        }

        var3.method_9742(var0.minX, var0.maxY, var0.minZ);
        var3.method_9742(var0.maxX, var0.maxY, var0.minZ);
        var3.method_9742(var0.maxX, var0.maxY, var0.maxZ);
        var3.method_9742(var0.minX, var0.maxY, var0.maxZ);
        var3.method_9742(var0.minX, var0.maxY, var0.minZ);
        var2.draw();
        var3.method_9737(1);
        if (var1 != -1) {
            var3.method_21807(var1);
        }

        var3.method_9742(var0.minX, var0.minY, var0.minZ);
        var3.method_9742(var0.minX, var0.maxY, var0.minZ);
        var3.method_9742(var0.maxX, var0.minY, var0.minZ);
        var3.method_9742(var0.maxX, var0.maxY, var0.minZ);
        var3.method_9742(var0.maxX, var0.minY, var0.maxZ);
        var3.method_9742(var0.maxX, var0.maxY, var0.maxZ);
        var3.method_9742(var0.minX, var0.minY, var0.maxZ);
        var3.method_9742(var0.minX, var0.maxY, var0.maxZ);
        var2.draw();
    }

    private void updateBlock(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.chunks.scheduleRebuild(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void onBlockUpdate(BlockPos var1) {
        int var2 = var1.getX();
        int var3 = var1.getY();
        int var4 = var1.getZ();
        this.updateBlock(var2 - 1, var3 - 1, var4 - 1, var2 + 1, var3 + 1, var4 + 1);
    }

    @Override
    public void onLightUpdate(BlockPos var1) {
        int var2 = var1.getX();
        int var3 = var1.getY();
        int var4 = var1.getZ();
        this.updateBlock(var2 - 1, var3 - 1, var4 - 1, var2 + 1, var3 + 1, var4 + 1);
    }

    @Override
    public void onRenderRegionUpdate(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.updateBlock(var1 - 1, var2 - 1, var3 - 1, var4 + 1, var5 + 1, var6 + 1);
    }

    @Override
    public void playMusicDisc(String var1, BlockPos var2) {
        SoundInstance var3 = (SoundInstance)this.playingSongs.get(var2);
        if (var3 != null) {
            this.client.getSoundManager().stop(var3);
            this.playingSongs.remove(var2);
        }

        if (var1 != null) {
            MusicDiscItem var4 = MusicDiscItem.getByName(var1);
            if (var4 != null) {
                this.client.inGameHud.setRecordPlayingOverlay(var4.getDescription());
            }

            var3 = PositionedSoundInstance.method_7053(new Identifier(var1), var2.getX(), var2.getY(), var2.getZ());
            this.playingSongs.put(var2, var3);
            this.client.getSoundManager().play(var3);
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
            this.addParticleInternal(var1, var2, var3, var5, var7, var9, var11, var13, var15);
        } catch (Throwable var19) {
            CrashReport var17 = CrashReport.create(var19, "Exception while adding particle");
            CrashReportSection var18 = var17.addElement("Particle being added");
            var18.add("ID", var1);
            if (var15 != null) {
                var18.add("Parameters", var15);
            }

            var18.add("Position", new class_4785(this, var3, var5, var7));
            throw new CrashException(var17);
        }
    }

    private void addParticleInternal(ParticleType var1, double var2, double var4, double var6, double var8, double var10, double var12, int... var14) {
        this.addParticle(var1.getId(), var1.getAlwaysShow(), var2, var4, var6, var8, var10, var12, var14);
    }

    private Particle addParticleInternal(int var1, boolean var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        if (this.client != null && this.client.getCameraEntity() != null && this.client.particleManager != null) {
            int var16 = this.client.options.particle;
            if (var16 == 1 && this.world.random.nextInt(3) == 0) {
                var16 = 2;
            }

            double var17 = this.client.getCameraEntity().x - var3;
            double var19 = this.client.getCameraEntity().y - var5;
            double var21 = this.client.getCameraEntity().z - var7;
            if (var2) {
                return this.client.particleManager.addParticle(var1, var3, var5, var7, var9, var11, var13, var15);
            } else {
                double var23 = 16.0;
                if (var17 * var17 + var19 * var19 + var21 * var21 > 256.0) {
                    return null;
                } else {
                    return var16 > 1 ? null : this.client.particleManager.addParticle(var1, var3, var5, var7, var9, var11, var13, var15);
                }
            }
        } else {
            return null;
        }
    }

    @Override
    public void onEntitySpawned(Entity var1) {
    }

    @Override
    public void onEntityRemoved(Entity var1) {
    }

    public void cleanUp() {
    }

    @Override
    public void processGlobalEvent(int var1, BlockPos var2, int var3) {
        switch (var1) {
            case 1013:
            case 1018:
                if (this.client.getCameraEntity() != null) {
                    double var4 = var2.getX() - this.client.getCameraEntity().x;
                    double var6 = var2.getY() - this.client.getCameraEntity().y;
                    double var8 = var2.getZ() - this.client.getCameraEntity().z;
                    double var10 = Math.sqrt(var4 * var4 + var6 * var6 + var8 * var8);
                    double var12 = this.client.getCameraEntity().x;
                    double var14 = this.client.getCameraEntity().y;
                    double var16 = this.client.getCameraEntity().z;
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
    public void processWorldEvent(PlayerEntity var1, int var2, BlockPos var3, int var4) {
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
                if (Item.byRawId(var4) instanceof MusicDiscItem) {
                    this.world.playMusicDisc(var3, "records." + ((MusicDiscItem)Item.byRawId(var4)).recordType);
                } else {
                    this.world.playMusicDisc(var3, null);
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
                    this.addParticleInternal(ParticleType.SMOKE, var44, var20, var22, var24, var26, var28);
                }
                break;
            case 2001:
                Block var6 = Block.getById(var4 & 4095);
                if (var6.getMaterial() != Material.AIR) {
                    this.client
                        .getSoundManager()
                        .play(
                            new PositionedSoundInstance(
                                new Identifier(var6.soundGroup.getHitId()),
                                (var6.soundGroup.getVolume() + 1.0F) / 2.0F,
                                var6.soundGroup.getPitch() * 0.8F,
                                var3.getX() + 0.5F,
                                var3.getY() + 0.5F,
                                var3.getZ() + 0.5F
                            )
                        );
                }

                this.client.particleManager.addBlockBreakParticles(var3, var6.stateFromData(var4 >> 12 & 0xFF));
                break;
            case 2002:
                double var31 = var3.getX();
                double var33 = var3.getY();
                double var35 = var3.getZ();

                for (int var38 = 0; var38 < 8; var38++) {
                    this.addParticleInternal(
                        ParticleType.ITEM_CRACK,
                        var31,
                        var33,
                        var35,
                        var5.nextGaussian() * 0.15,
                        var5.nextDouble() * 0.2,
                        var5.nextGaussian() * 0.15,
                        Item.getRawId(Items.POTION),
                        var4
                    );
                }

                int var39 = Items.POTION.getColor(var4);
                float var14 = (var39 >> 16 & 0xFF) / 255.0F;
                float var15 = (var39 >> 8 & 0xFF) / 255.0F;
                float var16 = (var39 >> 0 & 0xFF) / 255.0F;
                ParticleType var17 = ParticleType.SPELL;
                if (Items.POTION.isInstant(var4)) {
                    var17 = ParticleType.INSTANT_SPELL;
                }

                for (int var43 = 0; var43 < 100; var43++) {
                    double var45 = var5.nextDouble() * 4.0;
                    double var46 = var5.nextDouble() * Math.PI * 2.0;
                    double var47 = Math.cos(var46) * var45;
                    double var25 = 0.01 + var5.nextDouble() * 0.5;
                    double var27 = Math.sin(var46) * var45;
                    Particle var29 = this.addParticleInternal(
                        var17.getId(), var17.getAlwaysShow(), var31 + var47 * 0.1, var33 + 0.3, var35 + var27 * 0.1, var47, var25, var27
                    );
                    if (var29 != null) {
                        float var30 = 0.75F + var5.nextFloat() * 0.25F;
                        var29.setColor(var14 * var30, var15 * var30, var16 * var30);
                        var29.move((float)var45);
                    }
                }

                this.world.playSound(var3, "game.potion.smash", 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 2003:
                double var7 = var3.getX() + 0.5;
                double var9 = var3.getY();
                double var11 = var3.getZ() + 0.5;

                for (int var13 = 0; var13 < 8; var13++) {
                    this.addParticleInternal(
                        ParticleType.ITEM_CRACK,
                        var7,
                        var9,
                        var11,
                        var5.nextGaussian() * 0.15,
                        var5.nextDouble() * 0.2,
                        var5.nextGaussian() * 0.15,
                        Item.getRawId(Items.EYE_OF_ENDER)
                    );
                }

                for (double var37 = 0.0; var37 < Math.PI * 2; var37 += Math.PI / 20) {
                    this.addParticleInternal(
                        ParticleType.NETHER_PORTAL,
                        var7 + Math.cos(var37) * 5.0,
                        var9 - 0.4,
                        var11 + Math.sin(var37) * 5.0,
                        Math.cos(var37) * -5.0,
                        0.0,
                        Math.sin(var37) * -5.0
                    );
                    this.addParticleInternal(
                        ParticleType.NETHER_PORTAL,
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
                    this.world.addParticle(ParticleType.SMOKE, var19, var21, var23, 0.0, 0.0, 0.0);
                    this.world.addParticle(ParticleType.FIRE, var19, var21, var23, 0.0, 0.0, 0.0);
                }
                break;
            case 2005:
                DyeItem.spawnParticles(this.world, var3, var4);
        }
    }

    @Override
    public void setBlockBreakInfo(int var1, BlockPos var2, int var3) {
        if (var3 >= 0 && var3 < 10) {
            BlockBreakingInfo var4 = (BlockBreakingInfo)this.blockBreakingInfos.get(var1);
            if (var4 == null || var4.getPos().getX() != var2.getX() || var4.getPos().getY() != var2.getY() || var4.getPos().getZ() != var2.getZ()) {
                var4 = new BlockBreakingInfo(var1, var2);
                this.blockBreakingInfos.put(var1, var4);
            }

            var4.setStage(var3);
            var4.setLastUpdateTick(this.ticks);
        } else {
            this.blockBreakingInfos.remove(var1);
        }
    }

    public void scheduleTerrainUpdate() {
        this.needsTerrainUpdate = true;
    }

    public void updateNoCullingBlockEntities(Collection var1, Collection var2) {
        synchronized (this.noCullingBlockEntities) {
            this.noCullingBlockEntities.removeAll(var1);
            this.noCullingBlockEntities.addAll(var2);
        }
    }
}

