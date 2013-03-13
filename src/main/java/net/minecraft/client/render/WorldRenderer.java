package net.minecraft.client.render;

import java.nio.Buffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.GLHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureManager;
import net.minecraft.client.TextureRegistry;
import net.minecraft.client.class_1340;
import net.minecraft.client.class_521;
import net.minecraft.client.class_522;
import net.minecraft.client.particle.BlockDustParticle;
import net.minecraft.client.particle.BlockLeakParticle;
import net.minecraft.client.particle.CloudParticle;
import net.minecraft.client.particle.EmotionParticle;
import net.minecraft.client.particle.EnchantGlyphParticle;
import net.minecraft.client.particle.ExplosionEmitterParticle;
import net.minecraft.client.particle.ExplosionSmokeParticle;
import net.minecraft.client.particle.FireSmokeParticle;
import net.minecraft.client.particle.FlameParticle;
import net.minecraft.client.particle.FootstepParticle;
import net.minecraft.client.particle.LargeExplosionParticle;
import net.minecraft.client.particle.LargeFireSmokeParticle;
import net.minecraft.client.particle.LavaEmberParticle;
import net.minecraft.client.particle.NoteParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.PortalParticle;
import net.minecraft.client.particle.RedstoneParticle;
import net.minecraft.client.particle.SnowShovelParticle;
import net.minecraft.client.particle.SnowballParticle;
import net.minecraft.client.particle.SpellParticle;
import net.minecraft.client.particle.SuspendedParticle;
import net.minecraft.client.particle.VillageParticle;
import net.minecraft.client.particle.WaterBubbleParticle;
import net.minecraft.client.particle.WaterSplashParticle;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.world.ListedChunkRenderManager;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.client.ParticlePositionProvider;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldEventListener;
import org.lwjgl.opengl.ARBOcclusionQuery;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WorldRenderer implements WorldEventListener {
    public List blockEntities = new ArrayList();
    private ClientWorld world;
    private final TextureManager textureManager;
    private List field_1911 = new ArrayList();
    private BufferBuilder[] field_1912;
    private BufferBuilder[] field_1913;
    private int field_1914;
    private int field_1915;
    private int field_1916;
    private int field_1917;
    private Minecraft client;
    private BlockRenderer blockRenderer;
    private IntBuffer field_1920;
    private boolean field_1921 = false;
    private int ticks = 0;
    private int starsList;
    private int lightSkyList;
    private int darkSkyList;
    private int field_1926;
    private int field_1927;
    private int field_1883;
    private int field_1884;
    private int field_1885;
    private int field_1886;
    private Map blockBreakingInfos = new HashMap();
    private Texture[] field_5937;
    private int renderDistance = -1;
    private int totalEntityCount = 2;
    private int renderedEntityCount;
    private int hiddenEntityCount;
    private int blockEntityCount;
    int[] field_1903 = new int[50000];
    IntBuffer field_1904 = GlAllocationUtils.allocateIntBuffer(64);
    private int field_1893;
    private int field_1894;
    private int field_1895;
    private int field_1896;
    private int field_1897;
    private int field_1898;
    private int field_1899;
    private List visibleChunks = new ArrayList();
    private ListedChunkRenderManager[] field_1901 = new ListedChunkRenderManager[]{
        new ListedChunkRenderManager(), new ListedChunkRenderManager(), new ListedChunkRenderManager(), new ListedChunkRenderManager()
    };
    double field_1905 = -9999.0;
    double field_1906 = -9999.0;
    double field_1907 = -9999.0;
    int field_1908 = 0;

    public WorldRenderer(Minecraft var1, TextureManager var2) {
        this.client = var1;
        this.textureManager = var2;
        byte var3 = 34;
        byte var4 = 32;
        this.field_1917 = GlAllocationUtils.genLists(var3 * var3 * var4 * 3);
        this.field_1921 = GLHelper.supportsOcclusionQuery();
        if (this.field_1921) {
            ((Buffer)this.field_1904).clear();
            this.field_1920 = GlAllocationUtils.allocateIntBuffer(var3 * var3 * var4);
            ((Buffer)this.field_1920).clear();
            ((Buffer)this.field_1920).position(0);
            ((Buffer)this.field_1920).limit(var3 * var3 * var4);
            ARBOcclusionQuery.glGenQueriesARB(this.field_1920);
        }

        this.starsList = GlAllocationUtils.genLists(3);
        GL11.glPushMatrix();
        GL11.glNewList(this.starsList, 4864);
        this.method_1387();
        GL11.glEndList();
        GL11.glPopMatrix();
        Tessellator var5 = Tessellator.INSTANCE;
        this.lightSkyList = this.starsList + 1;
        GL11.glNewList(this.lightSkyList, 4864);
        byte var7 = 64;
        int var8 = 256 / var7 + 2;
        float var6 = 16.0F;

        for (int var9 = -var7 * var8; var9 <= var7 * var8; var9 += var7) {
            for (int var10 = -var7 * var8; var10 <= var7 * var8; var10 += var7) {
                var5.begin();
                var5.vertex(var9 + 0, var6, var10 + 0);
                var5.vertex(var9 + var7, var6, var10 + 0);
                var5.vertex(var9 + var7, var6, var10 + var7);
                var5.vertex(var9 + 0, var6, var10 + var7);
                var5.end();
            }
        }

        GL11.glEndList();
        this.darkSkyList = this.starsList + 2;
        GL11.glNewList(this.darkSkyList, 4864);
        var6 = -16.0F;
        var5.begin();

        for (int var12 = -var7 * var8; var12 <= var7 * var8; var12 += var7) {
            for (int var13 = -var7 * var8; var13 <= var7 * var8; var13 += var7) {
                var5.vertex(var12 + var7, var6, var13 + 0);
                var5.vertex(var12 + 0, var6, var13 + 0);
                var5.vertex(var12 + 0, var6, var13 + var7);
                var5.vertex(var12 + var7, var6, var13 + var7);
            }
        }

        var5.end();
        GL11.glEndList();
    }

    private void method_1387() {
        Random var1 = new Random(10842L);
        Tessellator var2 = Tessellator.INSTANCE;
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
            this.world.removeListener(this);
        }

        this.field_1905 = -9999.0;
        this.field_1906 = -9999.0;
        this.field_1907 = -9999.0;
        EntityRenderDispatcher.INSTANCE.setWorld(var1);
        this.world = var1;
        this.blockRenderer = new BlockRenderer(var1);
        if (var1 != null) {
            var1.addListener(this);
            this.reload();
        }
    }

    public void reload() {
        if (this.world != null) {
            Block.LEAVES.setGraphics(this.client.options.fancyGraphics);
            this.renderDistance = this.client.options.renderDistance;
            if (this.field_1913 != null) {
                for (int var1 = 0; var1 < this.field_1913.length; var1++) {
                    this.field_1913[var1].method_1313();
                }
            }

            int var7 = 64 << 3 - this.renderDistance;
            if (var7 > 400) {
                var7 = 400;
            }

            this.field_1914 = var7 / 16 + 1;
            this.field_1915 = 16;
            this.field_1916 = var7 / 16 + 1;
            this.field_1913 = new BufferBuilder[this.field_1914 * this.field_1915 * this.field_1916];
            this.field_1912 = new BufferBuilder[this.field_1914 * this.field_1915 * this.field_1916];
            byte var2 = 0;
            int var3 = 0;
            this.field_1926 = 0;
            this.field_1927 = 0;
            this.field_1883 = 0;
            this.field_1884 = this.field_1914;
            this.field_1885 = this.field_1915;
            this.field_1886 = this.field_1916;

            for (int var4 = 0; var4 < this.field_1911.size(); var4++) {
                ((BufferBuilder)this.field_1911.get(var4)).textured = false;
            }

            this.field_1911.clear();
            this.blockEntities.clear();

            for (int var8 = 0; var8 < this.field_1914; var8++) {
                for (int var5 = 0; var5 < this.field_1915; var5++) {
                    for (int var6 = 0; var6 < this.field_1916; var6++) {
                        this.field_1913[(var6 * this.field_1915 + var5) * this.field_1914 + var8] = new BufferBuilder(
                            this.world, this.blockEntities, var8 * 16, var5 * 16, var6 * 16, this.field_1917 + var2
                        );
                        if (this.field_1921) {
                            this.field_1913[(var6 * this.field_1915 + var5) * this.field_1914 + var8].field_1800 = this.field_1920.get(var3);
                        }

                        this.field_1913[(var6 * this.field_1915 + var5) * this.field_1914 + var8].field_1799 = false;
                        this.field_1913[(var6 * this.field_1915 + var5) * this.field_1914 + var8].field_1798 = true;
                        this.field_1913[(var6 * this.field_1915 + var5) * this.field_1914 + var8].field_1790 = true;
                        this.field_1913[(var6 * this.field_1915 + var5) * this.field_1914 + var8].field_1797 = var3++;
                        this.field_1913[(var6 * this.field_1915 + var5) * this.field_1914 + var8].enableTexture();
                        this.field_1912[(var6 * this.field_1915 + var5) * this.field_1914 + var8] = this.field_1913[(var6 * this.field_1915 + var5)
                                * this.field_1914
                            + var8];
                        this.field_1911.add(this.field_1913[(var6 * this.field_1915 + var5) * this.field_1914 + var8]);
                        var2 += 3;
                    }
                }
            }

            if (this.world != null) {
                MobEntity var9 = this.client.cameraEntity;
                if (var9 != null) {
                    this.method_1383(MathHelper.floor(var9.x), MathHelper.floor(var9.y), MathHelper.floor(var9.z));
                    Arrays.sort(this.field_1912, new class_522(var9));
                }
            }

            this.totalEntityCount = 2;
        }
    }

    public void method_1370(Vec3d var1, CameraView var2, float var3) {
        if (this.totalEntityCount > 0) {
            this.totalEntityCount--;
        } else {
            this.world.profiler.push("prepare");
            BlockEntityRenderDispatcher.INSTANCE.initialize(this.world, this.textureManager, this.client.textRenderer, this.client.cameraEntity, var3);
            EntityRenderDispatcher.INSTANCE
                .method_1523(
                    this.world, this.textureManager, this.client.textRenderer, this.client.cameraEntity, this.client.field_6123, this.client.options, var3
                );
            this.renderedEntityCount = 0;
            this.hiddenEntityCount = 0;
            this.blockEntityCount = 0;
            MobEntity var4 = this.client.cameraEntity;
            EntityRenderDispatcher.CAMERA_X = var4.prevTickX + (var4.x - var4.prevTickX) * var3;
            EntityRenderDispatcher.CAMERA_Y = var4.prevTickY + (var4.y - var4.prevTickY) * var3;
            EntityRenderDispatcher.CAMERA_Z = var4.prevTickZ + (var4.z - var4.prevTickZ) * var3;
            BlockEntityRenderDispatcher.CAMERA_X = var4.prevTickX + (var4.x - var4.prevTickX) * var3;
            BlockEntityRenderDispatcher.CAMERA_Y = var4.prevTickY + (var4.y - var4.prevTickY) * var3;
            BlockEntityRenderDispatcher.CAMERA_Z = var4.prevTickZ + (var4.z - var4.prevTickZ) * var3;
            this.client.gameRenderer.beforeWorldRender(var3);
            this.world.profiler.swap("global");
            List var5 = this.world.getLoadedEntities();
            this.renderedEntityCount = var5.size();

            for (int var6 = 0; var6 < this.world.entities.size(); var6++) {
                Entity var7 = (Entity)this.world.entities.get(var6);
                this.hiddenEntityCount++;
                if (var7.shouldRender(var1)) {
                    EntityRenderDispatcher.INSTANCE.render(var7, var3);
                }
            }

            this.world.profiler.swap("entities");

            for (int var8 = 0; var8 < var5.size(); var8++) {
                Entity var10 = (Entity)var5.get(var8);
                if (var10.shouldRender(var1)
                    && (var10.ignoreCameraFrustum || var2.isBoxInFrustum(var10.boundingBox) || var10.rider == this.client.playerEntity)
                    && (var10 != this.client.cameraEntity || this.client.options.perspective != 0 || this.client.cameraEntity.method_2641())
                    && this.world.isPosLoaded(MathHelper.floor(var10.x), 0, MathHelper.floor(var10.z))) {
                    this.hiddenEntityCount++;
                    EntityRenderDispatcher.INSTANCE.render(var10, var3);
                }
            }

            this.world.profiler.swap("tileentities");
            DiffuseLighting.enableNormally();

            for (int var9 = 0; var9 < this.blockEntities.size(); var9++) {
                BlockEntityRenderDispatcher.INSTANCE.render((BlockEntity)this.blockEntities.get(var9), var3);
            }

            this.client.gameRenderer.afterWorldRender(var3);
            this.world.profiler.pop();
        }
    }

    public String getChunksDebugString() {
        return "C: " + this.field_1896 + "/" + this.field_1893 + ". F: " + this.field_1894 + ", O: " + this.field_1895 + ", E: " + this.field_1897;
    }

    public String getEntitiesDebugString() {
        return "E: "
            + this.hiddenEntityCount
            + "/"
            + this.renderedEntityCount
            + ". B: "
            + this.blockEntityCount
            + ", I: "
            + (this.renderedEntityCount - this.blockEntityCount - this.hiddenEntityCount);
    }

    private void method_1383(int var1, int var2, int var3) {
        var1 -= 8;
        var2 -= 8;
        var3 -= 8;
        this.field_1926 = Integer.MAX_VALUE;
        this.field_1927 = Integer.MAX_VALUE;
        this.field_1883 = Integer.MAX_VALUE;
        this.field_1884 = Integer.MIN_VALUE;
        this.field_1885 = Integer.MIN_VALUE;
        this.field_1886 = Integer.MIN_VALUE;
        int var4 = this.field_1914 * 16;
        int var5 = var4 / 2;

        for (int var6 = 0; var6 < this.field_1914; var6++) {
            int var7 = var6 * 16;
            int var8 = var7 + var5 - var1;
            if (var8 < 0) {
                var8 -= var4 - 1;
            }

            var8 /= var4;
            var7 -= var8 * var4;
            if (var7 < this.field_1926) {
                this.field_1926 = var7;
            }

            if (var7 > this.field_1884) {
                this.field_1884 = var7;
            }

            for (int var9 = 0; var9 < this.field_1916; var9++) {
                int var10 = var9 * 16;
                int var11 = var10 + var5 - var3;
                if (var11 < 0) {
                    var11 -= var4 - 1;
                }

                var11 /= var4;
                var10 -= var11 * var4;
                if (var10 < this.field_1883) {
                    this.field_1883 = var10;
                }

                if (var10 > this.field_1886) {
                    this.field_1886 = var10;
                }

                for (int var12 = 0; var12 < this.field_1915; var12++) {
                    int var13 = var12 * 16;
                    if (var13 < this.field_1927) {
                        this.field_1927 = var13;
                    }

                    if (var13 > this.field_1885) {
                        this.field_1885 = var13;
                    }

                    BufferBuilder var14 = this.field_1913[(var9 * this.field_1915 + var12) * this.field_1914 + var6];
                    boolean var15 = var14.textured;
                    var14.method_1309(var7, var13, var10);
                    if (!var15 && var14.textured) {
                        this.field_1911.add(var14);
                    }
                }
            }
        }
    }

    public int method_1374(MobEntity var1, int var2, double var3) {
        this.world.profiler.push("sortchunks");

        for (int var5 = 0; var5 < 10; var5++) {
            this.field_1899 = (this.field_1899 + 1) % this.field_1913.length;
            BufferBuilder var6 = this.field_1913[this.field_1899];
            if (var6.textured && !this.field_1911.contains(var6)) {
                this.field_1911.add(var6);
            }
        }

        if (this.client.options.renderDistance != this.renderDistance) {
            this.reload();
        }

        if (var2 == 0) {
            this.field_1893 = 0;
            this.field_1898 = 0;
            this.field_1894 = 0;
            this.field_1895 = 0;
            this.field_1896 = 0;
            this.field_1897 = 0;
        }

        double var33 = var1.prevTickX + (var1.x - var1.prevTickX) * var3;
        double var7 = var1.prevTickY + (var1.y - var1.prevTickY) * var3;
        double var9 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var3;
        double var11 = var1.x - this.field_1905;
        double var13 = var1.y - this.field_1906;
        double var15 = var1.z - this.field_1907;
        if (var11 * var11 + var13 * var13 + var15 * var15 > 16.0) {
            this.field_1905 = var1.x;
            this.field_1906 = var1.y;
            this.field_1907 = var1.z;
            this.method_1383(MathHelper.floor(var1.x), MathHelper.floor(var1.y), MathHelper.floor(var1.z));
            Arrays.sort(this.field_1912, new class_522(var1));
        }

        DiffuseLighting.disable();
        int var17 = 0;
        if (this.field_1921 && this.client.options.advancedOpengl && !this.client.options.anaglyph3d && var2 == 0) {
            int var18 = 0;
            int var19 = 16;
            this.onResized(var18, var19);

            for (int var20 = var18; var20 < var19; var20++) {
                this.field_1912[var20].field_1798 = true;
            }

            this.world.profiler.swap("render");
            var17 += this.method_1368(var18, var19, var2, var3);

            do {
                this.world.profiler.swap("occ");
                var18 = var19;
                var19 *= 2;
                if (var19 > this.field_1912.length) {
                    var19 = this.field_1912.length;
                }

                GL11.glDisable(3553);
                GL11.glDisable(2896);
                GL11.glDisable(3008);
                GL11.glDisable(2912);
                GL11.glColorMask(false, false, false, false);
                GL11.glDepthMask(false);
                this.world.profiler.push("check");
                this.onResized(var18, var19);
                this.world.profiler.pop();
                GL11.glPushMatrix();
                float var36 = 0.0F;
                float var21 = 0.0F;
                float var22 = 0.0F;

                for (int var23 = var18; var23 < var19; var23++) {
                    if (this.field_1912[var23].method_1315()) {
                        this.field_1912[var23].field_1790 = false;
                    } else {
                        if (!this.field_1912[var23].field_1790) {
                            this.field_1912[var23].field_1798 = true;
                        }

                        if (this.field_1912[var23].field_1790 && !this.field_1912[var23].field_1799) {
                            float var24 = MathHelper.sqrt(this.field_1912[var23].method_1311(var1));
                            int var25 = (int)(1.0F + var24 / 128.0F);
                            if (this.ticks % var25 == var23 % var25) {
                                BufferBuilder var26 = this.field_1912[var23];
                                float var27 = (float)(var26.field_1784 - var33);
                                float var28 = (float)(var26.field_1785 - var7);
                                float var29 = (float)(var26.field_1786 - var9);
                                float var30 = var27 - var36;
                                float var31 = var28 - var21;
                                float var32 = var29 - var22;
                                if (var30 != 0.0F || var31 != 0.0F || var32 != 0.0F) {
                                    GL11.glTranslatef(var30, var31, var32);
                                    var36 += var30;
                                    var21 += var31;
                                    var22 += var32;
                                }

                                this.world.profiler.push("bb");
                                ARBOcclusionQuery.glBeginQueryARB(35092, this.field_1912[var23].field_1800);
                                this.field_1912[var23].method_1314();
                                ARBOcclusionQuery.glEndQueryARB(35092);
                                this.world.profiler.pop();
                                this.field_1912[var23].field_1799 = true;
                            }
                        }
                    }
                }

                GL11.glPopMatrix();
                if (this.client.options.anaglyph3d) {
                    if (GameRenderer.anaglyphFilter == 0) {
                        GL11.glColorMask(false, true, true, true);
                    } else {
                        GL11.glColorMask(true, false, false, true);
                    }
                } else {
                    GL11.glColorMask(true, true, true, true);
                }

                GL11.glDepthMask(true);
                GL11.glEnable(3553);
                GL11.glEnable(3008);
                GL11.glEnable(2912);
                this.world.profiler.swap("render");
                var17 += this.method_1368(var18, var19, var2, var3);
            } while (var19 < this.field_1912.length);
        } else {
            this.world.profiler.swap("render");
            var17 += this.method_1368(0, this.field_1912.length, var2, var3);
        }

        this.world.profiler.pop();
        return var17;
    }

    private void onResized(int var1, int var2) {
        for (int var3 = var1; var3 < var2; var3++) {
            if (this.field_1912[var3].field_1799) {
                ((Buffer)this.field_1904).clear();
                ARBOcclusionQuery.glGetQueryObjectuARB(this.field_1912[var3].field_1800, 34919, this.field_1904);
                if (this.field_1904.get(0) != 0) {
                    this.field_1912[var3].field_1799 = false;
                    ((Buffer)this.field_1904).clear();
                    ARBOcclusionQuery.glGetQueryObjectuARB(this.field_1912[var3].field_1800, 34918, this.field_1904);
                    this.field_1912[var3].field_1798 = this.field_1904.get(0) != 0;
                }
            }
        }
    }

    private int method_1368(int var1, int var2, int var3, double var4) {
        this.visibleChunks.clear();
        int var6 = 0;

        for (int var7 = var1; var7 < var2; var7++) {
            if (var3 == 0) {
                this.field_1893++;
                if (this.field_1912[var7].field_1791[var3]) {
                    this.field_1897++;
                } else if (!this.field_1912[var7].field_1790) {
                    this.field_1894++;
                } else if (this.field_1921 && !this.field_1912[var7].field_1798) {
                    this.field_1895++;
                } else {
                    this.field_1896++;
                }
            }

            if (!this.field_1912[var7].field_1791[var3] && this.field_1912[var7].field_1790 && (!this.field_1921 || this.field_1912[var7].field_1798)) {
                int var8 = this.field_1912[var7].method_1308(var3);
                if (var8 >= 0) {
                    this.visibleChunks.add(this.field_1912[var7]);
                    var6++;
                }
            }
        }

        MobEntity var19 = this.client.cameraEntity;
        double var20 = var19.prevTickX + (var19.x - var19.prevTickX) * var4;
        double var10 = var19.prevTickY + (var19.y - var19.prevTickY) * var4;
        double var12 = var19.prevTickZ + (var19.z - var19.prevTickZ) * var4;
        int var14 = 0;

        for (int var15 = 0; var15 < this.field_1901.length; var15++) {
            this.field_1901[var15].method_1395();
        }

        for (int var21 = 0; var21 < this.visibleChunks.size(); var21++) {
            BufferBuilder var16 = (BufferBuilder)this.visibleChunks.get(var21);
            int var17 = -1;

            for (int var18 = 0; var18 < var14; var18++) {
                if (this.field_1901[var18].method_1393(var16.field_1784, var16.field_1785, var16.field_1786)) {
                    var17 = var18;
                }
            }

            if (var17 < 0) {
                var17 = var14++;
                this.field_1901[var17].method_1394(var16.field_1784, var16.field_1785, var16.field_1786, var20, var10, var12);
            }

            this.field_1901[var17].method_1392(var16.method_1308(var3));
        }

        this.method_1366(var3, var4);
        return var6;
    }

    public void method_1366(int var1, double var2) {
        this.client.gameRenderer.beforeWorldRender(var2);

        for (int var4 = 0; var4 < this.field_1901.length; var4++) {
            this.field_1901[var4].method_1391();
        }

        this.client.gameRenderer.afterWorldRender(var2);
    }

    public void tick() {
        this.ticks++;
        if (this.ticks % 20 == 0) {
            Iterator var1 = this.blockBreakingInfos.values().iterator();

            while (var1.hasNext()) {
                BlockBreakingInfo var2 = (BlockBreakingInfo)var1.next();
                int var3 = var2.getLastUpdateTick();
                if (this.ticks - var3 > 400) {
                    var1.remove();
                }
            }
        }
    }

    public void renderSky(float var1) {
        if (this.client.world.dimension.dimensionType == 1) {
            GL11.glDisable(2912);
            GL11.glDisable(3008);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            DiffuseLighting.disable();
            GL11.glDepthMask(false);
            this.textureManager.method_5146("/misc/tunnel.png");
            Tessellator var21 = Tessellator.INSTANCE;

            for (int var22 = 0; var22 < 6; var22++) {
                GL11.glPushMatrix();
                if (var22 == 1) {
                    GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                }

                if (var22 == 2) {
                    GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                }

                if (var22 == 3) {
                    GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
                }

                if (var22 == 4) {
                    GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
                }

                if (var22 == 5) {
                    GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
                }

                var21.begin();
                var21.color(2631720);
                var21.vertex(-100.0, -100.0, -100.0, 0.0, 0.0);
                var21.vertex(-100.0, -100.0, 100.0, 0.0, 16.0);
                var21.vertex(100.0, -100.0, 100.0, 16.0, 16.0);
                var21.vertex(100.0, -100.0, -100.0, 16.0, 0.0);
                var21.end();
                GL11.glPopMatrix();
            }

            GL11.glDepthMask(true);
            GL11.glEnable(3553);
            GL11.glEnable(3008);
        } else if (this.client.world.dimension.canPlayersSleep()) {
            GL11.glDisable(3553);
            Vec3d var2 = this.world.method_3631(this.client.cameraEntity, var1);
            float var3 = (float)var2.x;
            float var4 = (float)var2.y;
            float var5 = (float)var2.z;
            if (this.client.options.anaglyph3d) {
                float var6 = (var3 * 30.0F + var4 * 59.0F + var5 * 11.0F) / 100.0F;
                float var7 = (var3 * 30.0F + var4 * 70.0F) / 100.0F;
                float var8 = (var3 * 30.0F + var5 * 70.0F) / 100.0F;
                var3 = var6;
                var4 = var7;
                var5 = var8;
            }

            GL11.glColor3f(var3, var4, var5);
            Tessellator var23 = Tessellator.INSTANCE;
            GL11.glDepthMask(false);
            GL11.glEnable(2912);
            GL11.glColor3f(var3, var4, var5);
            GL11.glCallList(this.lightSkyList);
            GL11.glDisable(2912);
            GL11.glDisable(3008);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            DiffuseLighting.disable();
            float[] var24 = this.world.dimension.getBackgroundColor(this.world.getSkyAngle(var1), var1);
            if (var24 != null) {
                GL11.glDisable(3553);
                GL11.glShadeModel(7425);
                GL11.glPushMatrix();
                GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(MathHelper.sin(this.world.getSkyAngleRadians(var1)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
                float var25 = var24[0];
                float var9 = var24[1];
                float var10 = var24[2];
                if (this.client.options.anaglyph3d) {
                    float var11 = (var25 * 30.0F + var9 * 59.0F + var10 * 11.0F) / 100.0F;
                    float var12 = (var25 * 30.0F + var9 * 70.0F) / 100.0F;
                    float var13 = (var25 * 30.0F + var10 * 70.0F) / 100.0F;
                    var25 = var11;
                    var9 = var12;
                    var10 = var13;
                }

                var23.begin(6);
                var23.color(var25, var9, var10, var24[3]);
                var23.vertex(0.0, 100.0, 0.0);
                byte var31 = 16;
                var23.color(var24[0], var24[1], var24[2], 0.0F);

                for (int var34 = 0; var34 <= var31; var34++) {
                    float var38 = var34 * (float) Math.PI * 2.0F / var31;
                    float var14 = MathHelper.sin(var38);
                    float var15 = MathHelper.cos(var38);
                    var23.vertex(var14 * 120.0F, var15 * 120.0F, -var15 * 40.0F * var24[3]);
                }

                var23.end();
                GL11.glPopMatrix();
                GL11.glShadeModel(7424);
            }

            GL11.glEnable(3553);
            GL11.glBlendFunc(770, 1);
            GL11.glPushMatrix();
            float var26 = 1.0F - this.world.getRainGradient(var1);
            float var28 = 0.0F;
            float var29 = 0.0F;
            float var32 = 0.0F;
            GL11.glColor4f(1.0F, 1.0F, 1.0F, var26);
            GL11.glTranslatef(var28, var29, var32);
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(this.world.getSkyAngle(var1) * 360.0F, 1.0F, 0.0F, 0.0F);
            float var35 = 30.0F;
            this.textureManager.method_5146("/environment/sun.png");
            var23.begin();
            var23.vertex(-var35, 100.0, -var35, 0.0, 0.0);
            var23.vertex(var35, 100.0, -var35, 1.0, 0.0);
            var23.vertex(var35, 100.0, var35, 1.0, 1.0);
            var23.vertex(-var35, 100.0, var35, 0.0, 1.0);
            var23.end();
            var35 = 20.0F;
            this.textureManager.method_5146("/environment/moon_phases.png");
            int var39 = this.world.getMoonPhase();
            int var41 = var39 % 4;
            int var42 = var39 / 4 % 2;
            float var16 = (var41 + 0) / 4.0F;
            float var17 = (var42 + 0) / 2.0F;
            float var18 = (var41 + 1) / 4.0F;
            float var19 = (var42 + 1) / 2.0F;
            var23.begin();
            var23.vertex(-var35, -100.0, var35, var18, var19);
            var23.vertex(var35, -100.0, var35, var16, var19);
            var23.vertex(var35, -100.0, -var35, var16, var17);
            var23.vertex(-var35, -100.0, -var35, var18, var17);
            var23.end();
            GL11.glDisable(3553);
            float var20 = this.world.method_3707(var1) * var26;
            if (var20 > 0.0F) {
                GL11.glColor4f(var20, var20, var20, var20);
                GL11.glCallList(this.starsList);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(3042);
            GL11.glEnable(3008);
            GL11.glEnable(2912);
            GL11.glPopMatrix();
            GL11.glDisable(3553);
            GL11.glColor3f(0.0F, 0.0F, 0.0F);
            double var27 = this.client.playerEntity.method_2663(var1).y - this.world.getHorizonHeight();
            if (var27 < 0.0) {
                GL11.glPushMatrix();
                GL11.glTranslatef(0.0F, 12.0F, 0.0F);
                GL11.glCallList(this.darkSkyList);
                GL11.glPopMatrix();
                var29 = 1.0F;
                var32 = -((float)(var27 + 65.0));
                var35 = -var29;
                float var40 = var32;
                var23.begin();
                var23.color(0, 255);
                var23.vertex(-var29, var40, var29);
                var23.vertex(var29, var40, var29);
                var23.vertex(var29, var35, var29);
                var23.vertex(-var29, var35, var29);
                var23.vertex(-var29, var35, -var29);
                var23.vertex(var29, var35, -var29);
                var23.vertex(var29, var40, -var29);
                var23.vertex(-var29, var40, -var29);
                var23.vertex(var29, var35, -var29);
                var23.vertex(var29, var35, var29);
                var23.vertex(var29, var40, var29);
                var23.vertex(var29, var40, -var29);
                var23.vertex(-var29, var40, -var29);
                var23.vertex(-var29, var40, var29);
                var23.vertex(-var29, var35, var29);
                var23.vertex(-var29, var35, -var29);
                var23.vertex(-var29, var35, -var29);
                var23.vertex(-var29, var35, var29);
                var23.vertex(var29, var35, var29);
                var23.vertex(var29, var35, -var29);
                var23.end();
            }

            if (this.world.dimension.hasGround()) {
                GL11.glColor3f(var3 * 0.2F + 0.04F, var4 * 0.2F + 0.04F, var5 * 0.6F + 0.1F);
            } else {
                GL11.glColor3f(var3, var4, var5);
            }

            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, -((float)(var27 - 16.0)), 0.0F);
            GL11.glCallList(this.darkSkyList);
            GL11.glPopMatrix();
            GL11.glEnable(3553);
            GL11.glDepthMask(true);
        }
    }

    public void method_1377(float var1) {
        if (this.client.world.dimension.canPlayersSleep()) {
            if (this.client.options.fancyGraphics) {
                this.method_1382(var1);
            } else {
                GL11.glDisable(2884);
                float var2 = (float)(this.client.cameraEntity.prevTickY + (this.client.cameraEntity.y - this.client.cameraEntity.prevTickY) * var1);
                byte var3 = 32;
                int var4 = 256 / var3;
                Tessellator var5 = Tessellator.INSTANCE;
                this.textureManager.method_5146("/environment/clouds.png");
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                Vec3d var6 = this.world.getCloudColor(var1);
                float var7 = (float)var6.x;
                float var8 = (float)var6.y;
                float var9 = (float)var6.z;
                if (this.client.options.anaglyph3d) {
                    float var10 = (var7 * 30.0F + var8 * 59.0F + var9 * 11.0F) / 100.0F;
                    float var11 = (var7 * 30.0F + var8 * 70.0F) / 100.0F;
                    float var12 = (var7 * 30.0F + var9 * 70.0F) / 100.0F;
                    var7 = var10;
                    var8 = var11;
                    var9 = var12;
                }

                float var24 = 4.8828125E-4F;
                double var25 = this.ticks + var1;
                double var13 = this.client.cameraEntity.prevX + (this.client.cameraEntity.x - this.client.cameraEntity.prevX) * var1 + var25 * 0.03F;
                double var15 = this.client.cameraEntity.prevZ + (this.client.cameraEntity.z - this.client.cameraEntity.prevZ) * var1;
                int var17 = MathHelper.floor(var13 / 2048.0);
                int var18 = MathHelper.floor(var15 / 2048.0);
                var13 -= var17 * 2048;
                var15 -= var18 * 2048;
                float var19 = this.world.dimension.getCloudHeight() - var2 + 0.33F;
                float var20 = (float)(var13 * var24);
                float var21 = (float)(var15 * var24);
                var5.begin();
                var5.color(var7, var8, var9, 0.8F);

                for (int var22 = -var3 * var4; var22 < var3 * var4; var22 += var3) {
                    for (int var23 = -var3 * var4; var23 < var3 * var4; var23 += var3) {
                        var5.vertex(var22 + 0, var19, var23 + var3, (var22 + 0) * var24 + var20, (var23 + var3) * var24 + var21);
                        var5.vertex(var22 + var3, var19, var23 + var3, (var22 + var3) * var24 + var20, (var23 + var3) * var24 + var21);
                        var5.vertex(var22 + var3, var19, var23 + 0, (var22 + var3) * var24 + var20, (var23 + 0) * var24 + var21);
                        var5.vertex(var22 + 0, var19, var23 + 0, (var22 + 0) * var24 + var20, (var23 + 0) * var24 + var21);
                    }
                }

                var5.end();
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glDisable(3042);
                GL11.glEnable(2884);
            }
        }
    }

    public boolean hasThickFog(double var1, double var3, double var5, float var7) {
        return false;
    }

    public void method_1382(float var1) {
        GL11.glDisable(2884);
        float var2 = (float)(this.client.cameraEntity.prevTickY + (this.client.cameraEntity.y - this.client.cameraEntity.prevTickY) * var1);
        Tessellator var3 = Tessellator.INSTANCE;
        float var4 = 12.0F;
        float var5 = 4.0F;
        double var6 = this.ticks + var1;
        double var8 = (this.client.cameraEntity.prevX + (this.client.cameraEntity.x - this.client.cameraEntity.prevX) * var1 + var6 * 0.03F) / var4;
        double var10 = (this.client.cameraEntity.prevZ + (this.client.cameraEntity.z - this.client.cameraEntity.prevZ) * var1) / var4 + 0.33F;
        float var12 = this.world.dimension.getCloudHeight() - var2 + 0.33F;
        int var13 = MathHelper.floor(var8 / 2048.0);
        int var14 = MathHelper.floor(var10 / 2048.0);
        var8 -= var13 * 2048;
        var10 -= var14 * 2048;
        this.textureManager.method_5146("/environment/clouds.png");
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        Vec3d var15 = this.world.getCloudColor(var1);
        float var16 = (float)var15.x;
        float var17 = (float)var15.y;
        float var18 = (float)var15.z;
        if (this.client.options.anaglyph3d) {
            float var19 = (var16 * 30.0F + var17 * 59.0F + var18 * 11.0F) / 100.0F;
            float var20 = (var16 * 30.0F + var17 * 70.0F) / 100.0F;
            float var21 = (var16 * 30.0F + var18 * 70.0F) / 100.0F;
            var16 = var19;
            var17 = var20;
            var18 = var21;
        }

        float var37 = (float)(var8 * 0.0);
        float var39 = (float)(var10 * 0.0);
        float var41 = 0.00390625F;
        var37 = MathHelper.floor(var8) * var41;
        var39 = MathHelper.floor(var10) * var41;
        float var22 = (float)(var8 - MathHelper.floor(var8));
        float var23 = (float)(var10 - MathHelper.floor(var10));
        byte var24 = 8;
        byte var25 = 4;
        float var26 = 9.765625E-4F;
        GL11.glScalef(var4, 1.0F, var4);

        for (int var27 = 0; var27 < 2; var27++) {
            if (var27 == 0) {
                GL11.glColorMask(false, false, false, false);
            } else if (this.client.options.anaglyph3d) {
                if (GameRenderer.anaglyphFilter == 0) {
                    GL11.glColorMask(false, true, true, true);
                } else {
                    GL11.glColorMask(true, false, false, true);
                }
            } else {
                GL11.glColorMask(true, true, true, true);
            }

            for (int var28 = -var25 + 1; var28 <= var25; var28++) {
                for (int var29 = -var25 + 1; var29 <= var25; var29++) {
                    var3.begin();
                    float var30 = var28 * var24;
                    float var31 = var29 * var24;
                    float var32 = var30 - var22;
                    float var33 = var31 - var23;
                    if (var12 > -var5 - 1.0F) {
                        var3.color(var16 * 0.7F, var17 * 0.7F, var18 * 0.7F, 0.8F);
                        var3.normal(0.0F, -1.0F, 0.0F);
                        var3.vertex(var32 + 0.0F, var12 + 0.0F, var33 + var24, (var30 + 0.0F) * var41 + var37, (var31 + var24) * var41 + var39);
                        var3.vertex(var32 + var24, var12 + 0.0F, var33 + var24, (var30 + var24) * var41 + var37, (var31 + var24) * var41 + var39);
                        var3.vertex(var32 + var24, var12 + 0.0F, var33 + 0.0F, (var30 + var24) * var41 + var37, (var31 + 0.0F) * var41 + var39);
                        var3.vertex(var32 + 0.0F, var12 + 0.0F, var33 + 0.0F, (var30 + 0.0F) * var41 + var37, (var31 + 0.0F) * var41 + var39);
                    }

                    if (var12 <= var5 + 1.0F) {
                        var3.color(var16, var17, var18, 0.8F);
                        var3.normal(0.0F, 1.0F, 0.0F);
                        var3.vertex(var32 + 0.0F, var12 + var5 - var26, var33 + var24, (var30 + 0.0F) * var41 + var37, (var31 + var24) * var41 + var39);
                        var3.vertex(var32 + var24, var12 + var5 - var26, var33 + var24, (var30 + var24) * var41 + var37, (var31 + var24) * var41 + var39);
                        var3.vertex(var32 + var24, var12 + var5 - var26, var33 + 0.0F, (var30 + var24) * var41 + var37, (var31 + 0.0F) * var41 + var39);
                        var3.vertex(var32 + 0.0F, var12 + var5 - var26, var33 + 0.0F, (var30 + 0.0F) * var41 + var37, (var31 + 0.0F) * var41 + var39);
                    }

                    var3.color(var16 * 0.9F, var17 * 0.9F, var18 * 0.9F, 0.8F);
                    if (var28 > -1) {
                        var3.normal(-1.0F, 0.0F, 0.0F);

                        for (int var34 = 0; var34 < var24; var34++) {
                            var3.vertex(
                                var32 + var34 + 0.0F, var12 + 0.0F, var33 + var24, (var30 + var34 + 0.5F) * var41 + var37, (var31 + var24) * var41 + var39
                            );
                            var3.vertex(
                                var32 + var34 + 0.0F, var12 + var5, var33 + var24, (var30 + var34 + 0.5F) * var41 + var37, (var31 + var24) * var41 + var39
                            );
                            var3.vertex(
                                var32 + var34 + 0.0F, var12 + var5, var33 + 0.0F, (var30 + var34 + 0.5F) * var41 + var37, (var31 + 0.0F) * var41 + var39
                            );
                            var3.vertex(
                                var32 + var34 + 0.0F, var12 + 0.0F, var33 + 0.0F, (var30 + var34 + 0.5F) * var41 + var37, (var31 + 0.0F) * var41 + var39
                            );
                        }
                    }

                    if (var28 <= 1) {
                        var3.normal(1.0F, 0.0F, 0.0F);

                        for (int var42 = 0; var42 < var24; var42++) {
                            var3.vertex(
                                var32 + var42 + 1.0F - var26,
                                var12 + 0.0F,
                                var33 + var24,
                                (var30 + var42 + 0.5F) * var41 + var37,
                                (var31 + var24) * var41 + var39
                            );
                            var3.vertex(
                                var32 + var42 + 1.0F - var26,
                                var12 + var5,
                                var33 + var24,
                                (var30 + var42 + 0.5F) * var41 + var37,
                                (var31 + var24) * var41 + var39
                            );
                            var3.vertex(
                                var32 + var42 + 1.0F - var26,
                                var12 + var5,
                                var33 + 0.0F,
                                (var30 + var42 + 0.5F) * var41 + var37,
                                (var31 + 0.0F) * var41 + var39
                            );
                            var3.vertex(
                                var32 + var42 + 1.0F - var26,
                                var12 + 0.0F,
                                var33 + 0.0F,
                                (var30 + var42 + 0.5F) * var41 + var37,
                                (var31 + 0.0F) * var41 + var39
                            );
                        }
                    }

                    var3.color(var16 * 0.8F, var17 * 0.8F, var18 * 0.8F, 0.8F);
                    if (var29 > -1) {
                        var3.normal(0.0F, 0.0F, -1.0F);

                        for (int var43 = 0; var43 < var24; var43++) {
                            var3.vertex(
                                var32 + 0.0F, var12 + var5, var33 + var43 + 0.0F, (var30 + 0.0F) * var41 + var37, (var31 + var43 + 0.5F) * var41 + var39
                            );
                            var3.vertex(
                                var32 + var24, var12 + var5, var33 + var43 + 0.0F, (var30 + var24) * var41 + var37, (var31 + var43 + 0.5F) * var41 + var39
                            );
                            var3.vertex(
                                var32 + var24, var12 + 0.0F, var33 + var43 + 0.0F, (var30 + var24) * var41 + var37, (var31 + var43 + 0.5F) * var41 + var39
                            );
                            var3.vertex(
                                var32 + 0.0F, var12 + 0.0F, var33 + var43 + 0.0F, (var30 + 0.0F) * var41 + var37, (var31 + var43 + 0.5F) * var41 + var39
                            );
                        }
                    }

                    if (var29 <= 1) {
                        var3.normal(0.0F, 0.0F, 1.0F);

                        for (int var44 = 0; var44 < var24; var44++) {
                            var3.vertex(
                                var32 + 0.0F,
                                var12 + var5,
                                var33 + var44 + 1.0F - var26,
                                (var30 + 0.0F) * var41 + var37,
                                (var31 + var44 + 0.5F) * var41 + var39
                            );
                            var3.vertex(
                                var32 + var24,
                                var12 + var5,
                                var33 + var44 + 1.0F - var26,
                                (var30 + var24) * var41 + var37,
                                (var31 + var44 + 0.5F) * var41 + var39
                            );
                            var3.vertex(
                                var32 + var24,
                                var12 + 0.0F,
                                var33 + var44 + 1.0F - var26,
                                (var30 + var24) * var41 + var37,
                                (var31 + var44 + 0.5F) * var41 + var39
                            );
                            var3.vertex(
                                var32 + 0.0F,
                                var12 + 0.0F,
                                var33 + var44 + 1.0F - var26,
                                (var30 + 0.0F) * var41 + var37,
                                (var31 + var44 + 0.5F) * var41 + var39
                            );
                        }
                    }

                    var3.end();
                }
            }
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glDisable(3042);
        GL11.glEnable(2884);
    }

    public boolean method_1375(MobEntity var1, boolean var2) {
        byte var3 = 2;
        class_521 var4 = new class_521(var1);
        BufferBuilder[] var5 = new BufferBuilder[var3];
        ArrayList var6 = null;
        int var7 = this.field_1911.size();
        int var8 = 0;
        this.world.profiler.push("nearChunksSearch");

        for (int var9 = 0; var9 < var7; var9++) {
            BufferBuilder var10 = (BufferBuilder)this.field_1911.get(var9);
            if (var10 != null) {
                if (!var2) {
                    if (var10.method_1311(var1) > 256.0F) {
                        int var11 = 0;

                        while (var11 < var3 && (var5[var11] == null || var4.compare(var5[var11], var10) <= 0)) {
                            var11++;
                        }

                        if (--var11 <= 0) {
                            continue;
                        }

                        int var12 = var11;

                        while (--var12 != 0) {
                            var5[var12 - 1] = var5[var12];
                        }

                        var5[var11] = var10;
                        continue;
                    }
                } else if (!var10.field_1790) {
                    continue;
                }

                if (var6 == null) {
                    var6 = new ArrayList();
                }

                var8++;
                var6.add(var10);
                this.field_1911.set(var9, null);
            }
        }

        this.world.profiler.pop();
        this.world.profiler.push("sort");
        if (var6 != null) {
            if (var6.size() > 1) {
                Collections.sort(var6, var4);
            }

            for (int var16 = var6.size() - 1; var16 >= 0; var16--) {
                BufferBuilder var18 = (BufferBuilder)var6.get(var16);
                var18.method_1307();
                var18.textured = false;
            }
        }

        this.world.profiler.pop();
        int var17 = 0;
        this.world.profiler.push("rebuild");

        for (int var19 = var3 - 1; var19 >= 0; var19--) {
            BufferBuilder var22 = var5[var19];
            if (var22 != null) {
                if (!var22.field_1790 && var19 != var3 - 1) {
                    var5[var19] = null;
                    var5[0] = null;
                    break;
                }

                var5[var19].method_1307();
                var5[var19].textured = false;
                var17++;
            }
        }

        this.world.profiler.pop();
        this.world.profiler.push("cleanup");
        int var20 = 0;
        int var23 = 0;

        for (int var24 = this.field_1911.size(); var20 != var24; var20++) {
            BufferBuilder var13 = (BufferBuilder)this.field_1911.get(var20);
            if (var13 != null) {
                boolean var14 = false;

                for (int var15 = 0; var15 < var3 && !var14; var15++) {
                    if (var13 == var5[var15]) {
                        var14 = true;
                    }
                }

                if (!var14) {
                    if (var23 != var20) {
                        this.field_1911.set(var23, var13);
                    }

                    var23++;
                }
            }
        }

        this.world.profiler.pop();
        this.world.profiler.push("trim");

        while (--var20 >= var23) {
            this.field_1911.remove(var20);
        }

        this.world.profiler.pop();
        return var7 == var8 + var17;
    }

    public void method_1376(PlayerEntity var1, BlockHitResult var2, int var3, ItemStack var4, float var5) {
        Tessellator var6 = Tessellator.INSTANCE;
        GL11.glEnable(3042);
        GL11.glEnable(3008);
        GL11.glBlendFunc(770, 1);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, (MathHelper.sin((float)Minecraft.getTime() / 100.0F) * 0.2F + 0.4F) * 0.5F);
        if (var3 != 0 && var4 != null) {
            GL11.glBlendFunc(770, 771);
            float var7 = MathHelper.sin((float)Minecraft.getTime() / 100.0F) * 0.2F + 0.8F;
            GL11.glColor4f(var7, var7, var7, MathHelper.sin((float)Minecraft.getTime() / 200.0F) * 0.2F + 0.5F);
            this.textureManager.method_5146("/terrain.png");
        }

        GL11.glDisable(3042);
        GL11.glDisable(3008);
    }

    public void method_1372(Tessellator var1, PlayerEntity var2, float var3) {
        double var4 = var2.prevTickX + (var2.x - var2.prevTickX) * var3;
        double var6 = var2.prevTickY + (var2.y - var2.prevTickY) * var3;
        double var8 = var2.prevTickZ + (var2.z - var2.prevTickZ) * var3;
        if (!this.blockBreakingInfos.isEmpty()) {
            GL11.glBlendFunc(774, 768);
            this.textureManager.method_5146("/terrain.png");
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5F);
            GL11.glPushMatrix();
            GL11.glDisable(3008);
            GL11.glPolygonOffset(-3.0F, -3.0F);
            GL11.glEnable(32823);
            GL11.glEnable(3008);
            var1.begin();
            var1.offset(-var4, -var6, -var8);
            var1.setFixedColor();
            Iterator var10 = this.blockBreakingInfos.values().iterator();

            while (var10.hasNext()) {
                BlockBreakingInfo var11 = (BlockBreakingInfo)var10.next();
                double var12 = var11.method_2090() - var4;
                double var14 = var11.method_2091() - var6;
                double var16 = var11.method_2092() - var8;
                if (var12 * var12 + var14 * var14 + var16 * var16 > 1024.0) {
                    var10.remove();
                } else {
                    int var18 = this.world.getBlock(var11.method_2090(), var11.method_2091(), var11.method_2092());
                    Block var19 = var18 > 0 ? Block.BLOCKS[var18] : null;
                    if (var19 == null) {
                        var19 = Block.STONE_BLOCK;
                    }

                    this.blockRenderer.method_5162(var19, var11.method_2090(), var11.method_2091(), var11.method_2092(), this.field_5937[var11.getStage()]);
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

    public void method_1380(PlayerEntity var1, BlockHitResult var2, int var3, ItemStack var4, float var5) {
        if (var3 == 0 && var2.hitResult == HitResultType.TILE) {
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.4F);
            GL11.glLineWidth(2.0F);
            GL11.glDisable(3553);
            GL11.glDepthMask(false);
            float var6 = 0.002F;
            int var7 = this.world.getBlock(var2.x, var2.y, var2.z);
            if (var7 > 0) {
                Block.BLOCKS[var7].onRender(this.world, var2.x, var2.y, var2.z);
                double var8 = var1.prevTickX + (var1.x - var1.prevTickX) * var5;
                double var10 = var1.prevTickY + (var1.y - var1.prevTickY) * var5;
                double var12 = var1.prevTickZ + (var1.z - var1.prevTickZ) * var5;
                this.renderBox(
                    Block.BLOCKS[var7].getRenderBoundingBox(this.world, var2.x, var2.y, var2.z).expand(var6, var6, var6).method_592(-var8, -var10, -var12)
                );
            }

            GL11.glDepthMask(true);
            GL11.glEnable(3553);
            GL11.glDisable(3042);
        }
    }

    private void renderBox(Box var1) {
        Tessellator var2 = Tessellator.INSTANCE;
        var2.begin(3);
        var2.vertex(var1.minX, var1.minY, var1.minZ);
        var2.vertex(var1.maxX, var1.minY, var1.minZ);
        var2.vertex(var1.maxX, var1.minY, var1.maxZ);
        var2.vertex(var1.minX, var1.minY, var1.maxZ);
        var2.vertex(var1.minX, var1.minY, var1.minZ);
        var2.end();
        var2.begin(3);
        var2.vertex(var1.minX, var1.maxY, var1.minZ);
        var2.vertex(var1.maxX, var1.maxY, var1.minZ);
        var2.vertex(var1.maxX, var1.maxY, var1.maxZ);
        var2.vertex(var1.minX, var1.maxY, var1.maxZ);
        var2.vertex(var1.minX, var1.maxY, var1.minZ);
        var2.end();
        var2.begin(1);
        var2.vertex(var1.minX, var1.minY, var1.minZ);
        var2.vertex(var1.minX, var1.maxY, var1.minZ);
        var2.vertex(var1.maxX, var1.minY, var1.minZ);
        var2.vertex(var1.maxX, var1.maxY, var1.minZ);
        var2.vertex(var1.maxX, var1.minY, var1.maxZ);
        var2.vertex(var1.maxX, var1.maxY, var1.maxZ);
        var2.vertex(var1.minX, var1.minY, var1.maxZ);
        var2.vertex(var1.minX, var1.maxY, var1.maxZ);
        var2.end();
    }

    public void updateBlock(int var1, int var2, int var3, int var4, int var5, int var6) {
        int var7 = MathHelper.floorDiv(var1, 16);
        int var8 = MathHelper.floorDiv(var2, 16);
        int var9 = MathHelper.floorDiv(var3, 16);
        int var10 = MathHelper.floorDiv(var4, 16);
        int var11 = MathHelper.floorDiv(var5, 16);
        int var12 = MathHelper.floorDiv(var6, 16);

        for (int var13 = var7; var13 <= var10; var13++) {
            int var14 = var13 % this.field_1914;
            if (var14 < 0) {
                var14 += this.field_1914;
            }

            for (int var15 = var8; var15 <= var11; var15++) {
                int var16 = var15 % this.field_1915;
                if (var16 < 0) {
                    var16 += this.field_1915;
                }

                for (int var17 = var9; var17 <= var12; var17++) {
                    int var18 = var17 % this.field_1916;
                    if (var18 < 0) {
                        var18 += this.field_1916;
                    }

                    int var19 = (var18 * this.field_1915 + var16) * this.field_1914 + var14;
                    BufferBuilder var20 = this.field_1913[var19];
                    if (var20 != null && !var20.textured) {
                        this.field_1911.add(var20);
                        var20.enableTexture();
                    }
                }
            }
        }
    }

    @Override
    public void method_3743(int var1, int var2, int var3) {
        this.updateBlock(var1 - 1, var2 - 1, var3 - 1, var1 + 1, var2 + 1, var3 + 1);
    }

    @Override
    public void method_3751(int var1, int var2, int var3) {
        this.updateBlock(var1 - 1, var2 - 1, var3 - 1, var1 + 1, var2 + 1, var3 + 1);
    }

    @Override
    public void onRenderRegionUpdate(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.updateBlock(var1 - 1, var2 - 1, var3 - 1, var4 + 1, var5 + 1, var6 + 1);
    }

    public void method_1373(CameraView var1, float var2) {
        for (int var3 = 0; var3 < this.field_1913.length; var3++) {
            if (!this.field_1913[var3].method_1315() && (!this.field_1913[var3].field_1790 || (var3 + this.field_1908 & 15) == 0)) {
                this.field_1913[var3].method_1310(var1);
            }
        }

        this.field_1908++;
    }

    @Override
    public void playRecord(String var1, int var2, int var3, int var4) {
        MusicDiscItem var5 = MusicDiscItem.getByName(var1);
        if (var1 != null && var5 != null) {
            this.client.inGameHud.setRecordPlayingOverlay(var5.getDescription());
        }

        this.client.soundSystem.method_1711(var1, var2, var3, var4);
    }

    @Override
    public void playSound(String var1, double var2, double var4, double var6, float var8, float var9) {
    }

    @Override
    public void playSound(PlayerEntity var1, String var2, double var3, double var5, double var7, float var9, float var10) {
    }

    @Override
    public void spawnParticle(String var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        try {
            this.spawnParticleInternal(var1, var2, var4, var6, var8, var10, var12);
        } catch (Throwable var17) {
            CrashReport var15 = CrashReport.create(var17, "Exception while adding particle");
            CrashReportSection var16 = var15.addElement("Particle being added");
            var16.add("Name", var1);
            var16.add("Position", new ParticlePositionProvider(this, var2, var4, var6));
            throw new CrashException(var15);
        }
    }

    public Particle spawnParticleInternal(String var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        if (this.client != null && this.client.cameraEntity != null && this.client.particleManager != null) {
            int var14 = this.client.options.particle;
            if (var14 == 1 && this.world.random.nextInt(3) == 0) {
                var14 = 2;
            }

            double var15 = this.client.cameraEntity.x - var2;
            double var17 = this.client.cameraEntity.y - var4;
            double var19 = this.client.cameraEntity.z - var6;
            Particle var21 = null;
            if (var1.equals("hugeexplosion")) {
                this.client.particleManager.addParticle(var21 = new ExplosionEmitterParticle(this.world, var2, var4, var6, var8, var10, var12));
            } else if (var1.equals("largeexplode")) {
                this.client
                    .particleManager
                    .addParticle(var21 = new LargeExplosionParticle(this.textureManager, this.world, var2, var4, var6, var8, var10, var12));
            } else if (var1.equals("fireworksSpark")) {
                this.client.particleManager.addParticle(var21 = new class_1340(this.world, var2, var4, var6, var8, var10, var12, this.client.particleManager));
            }

            if (var21 != null) {
                return var21;
            }

            double var22 = 16.0;
            if (var15 * var15 + var17 * var17 + var19 * var19 > var22 * var22) {
                return null;
            }

            if (var14 > 1) {
                return null;
            }

            if (var1.equals("bubble")) {
                var21 = new WaterBubbleParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("suspended")) {
                var21 = new SuspendedParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("depthsuspend")) {
                var21 = new VillageParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("townaura")) {
                var21 = new VillageParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("crit")) {
                var21 = new LargeFireSmokeParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("magicCrit")) {
                var21 = new LargeFireSmokeParticle(this.world, var2, var4, var6, var8, var10, var12);
                var21.setColor(var21.getRed() * 0.3F, var21.getGreen() * 0.8F, var21.getBlue());
                var21.method_5133();
            } else if (var1.equals("smoke")) {
                var21 = new FireSmokeParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("mobSpell")) {
                var21 = new SpellParticle(this.world, var2, var4, var6, 0.0, 0.0, 0.0);
                var21.setColor((float)var8, (float)var10, (float)var12);
            } else if (var1.equals("mobSpellAmbient")) {
                var21 = new SpellParticle(this.world, var2, var4, var6, 0.0, 0.0, 0.0);
                var21.setColorAlpha(0.15F);
                var21.setColor((float)var8, (float)var10, (float)var12);
            } else if (var1.equals("spell")) {
                var21 = new SpellParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("instantSpell")) {
                var21 = new SpellParticle(this.world, var2, var4, var6, var8, var10, var12);
                ((SpellParticle)var21).setTextureIndex(144);
            } else if (var1.equals("witchMagic")) {
                var21 = new SpellParticle(this.world, var2, var4, var6, var8, var10, var12);
                ((SpellParticle)var21).setTextureIndex(144);
                float var24 = this.world.random.nextFloat() * 0.5F + 0.35F;
                var21.setColor(1.0F * var24, 0.0F * var24, 1.0F * var24);
            } else if (var1.equals("note")) {
                var21 = new NoteParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("portal")) {
                var21 = new PortalParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("enchantmenttable")) {
                var21 = new EnchantGlyphParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("explode")) {
                var21 = new ExplosionSmokeParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("flame")) {
                var21 = new FlameParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("lava")) {
                var21 = new LavaEmberParticle(this.world, var2, var4, var6);
            } else if (var1.equals("footstep")) {
                var21 = new FootstepParticle(this.textureManager, this.world, var2, var4, var6);
            } else if (var1.equals("splash")) {
                var21 = new WaterSplashParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("largesmoke")) {
                var21 = new FireSmokeParticle(this.world, var2, var4, var6, var8, var10, var12, 2.5F);
            } else if (var1.equals("cloud")) {
                var21 = new CloudParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("reddust")) {
                var21 = new RedstoneParticle(this.world, var2, var4, var6, (float)var8, (float)var10, (float)var12);
            } else if (var1.equals("snowballpoof")) {
                var21 = new SnowballParticle(this.world, var2, var4, var6, Item.SNOWBALL, this.textureManager);
            } else if (var1.equals("dripWater")) {
                var21 = new BlockLeakParticle(this.world, var2, var4, var6, Material.WATER);
            } else if (var1.equals("dripLava")) {
                var21 = new BlockLeakParticle(this.world, var2, var4, var6, Material.LAVA);
            } else if (var1.equals("snowshovel")) {
                var21 = new SnowShovelParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("slime")) {
                var21 = new SnowballParticle(this.world, var2, var4, var6, Item.SLIMEBALL, this.textureManager);
            } else if (var1.equals("heart")) {
                var21 = new EmotionParticle(this.world, var2, var4, var6, var8, var10, var12);
            } else if (var1.equals("angryVillager")) {
                var21 = new EmotionParticle(this.world, var2, var4 + 0.5, var6, var8, var10, var12);
                var21.setMiscTexture(81);
                var21.setColor(1.0F, 1.0F, 1.0F);
            } else if (var1.equals("happyVillager")) {
                var21 = new VillageParticle(this.world, var2, var4, var6, var8, var10, var12);
                var21.setMiscTexture(82);
                var21.setColor(1.0F, 1.0F, 1.0F);
            } else if (var1.startsWith("iconcrack_")) {
                int var27 = Integer.parseInt(var1.substring(var1.indexOf("_") + 1));
                var21 = new SnowballParticle(this.world, var2, var4, var6, var8, var10, var12, Item.ITEMS[var27], this.textureManager);
            } else if (var1.startsWith("tilecrack_")) {
                String[] var28 = var1.split("_", 3);
                int var25 = Integer.parseInt(var28[1]);
                int var26 = Integer.parseInt(var28[2]);
                var21 = new BlockDustParticle(this.world, var2, var4, var6, var8, var10, var12, Block.BLOCKS[var25], 0, var26, this.textureManager)
                    .method_4297(var26);
            }

            if (var21 != null) {
                this.client.particleManager.addParticle(var21);
            }

            return var21;
        } else {
            return null;
        }
    }

    @Override
    public void onEntitySpawned(Entity var1) {
        var1.method_2510();
        if (var1.skinUrl != null) {
            this.textureManager.addPlayerSkin(var1.skinUrl, new DownloadedSkinParser());
        }

        if (var1.field_3236 != null) {
            this.textureManager.addPlayerSkin(var1.field_3236, new DownloadedSkinParser());
        }
    }

    @Override
    public void onEntityRemoved(Entity var1) {
        if (var1.skinUrl != null) {
            this.textureManager.removePlayerSkin(var1.skinUrl);
        }

        if (var1.field_3236 != null) {
            this.textureManager.removePlayerSkin(var1.field_3236);
        }
    }

    public void cleanUp() {
        GlAllocationUtils.deleteSingletonList(this.field_1917);
    }

    @Override
    public void dispatchWorldEvent(int var1, int var2, int var3, int var4, int var5) {
        Random var6 = this.world.random;
        switch (var1) {
            case 1013:
            case 1018:
                if (this.client.cameraEntity != null) {
                    double var7 = var2 - this.client.cameraEntity.x;
                    double var9 = var3 - this.client.cameraEntity.y;
                    double var11 = var4 - this.client.cameraEntity.z;
                    double var13 = Math.sqrt(var7 * var7 + var9 * var9 + var11 * var11);
                    double var15 = this.client.cameraEntity.x;
                    double var17 = this.client.cameraEntity.y;
                    double var19 = this.client.cameraEntity.z;
                    if (var13 > 0.0) {
                        var15 += var7 / var13 * 2.0;
                        var17 += var9 / var13 * 2.0;
                        var19 += var11 / var13 * 2.0;
                    }

                    if (var1 == 1013) {
                        this.world.playSound(var15, var17, var19, "mob.wither.spawn", 1.0F, 1.0F, false);
                    } else if (var1 == 1018) {
                        this.world.playSound(var15, var17, var19, "mob.enderdragon.end", 5.0F, 1.0F, false);
                    }
                }
        }
    }

    @Override
    public void dispatchEvent(PlayerEntity var1, int var2, int var3, int var4, int var5, int var6) {
        Random var7 = this.world.random;
        switch (var2) {
            case 1000:
                this.world.playSound(var3, var4, var5, "random.click", 1.0F, 1.0F, false);
                break;
            case 1001:
                this.world.playSound(var3, var4, var5, "random.click", 1.0F, 1.2F, false);
                break;
            case 1002:
                this.world.playSound(var3, var4, var5, "random.bow", 1.0F, 1.2F, false);
                break;
            case 1003:
                if (Math.random() < 0.5) {
                    this.world.playSound(var3 + 0.5, var4 + 0.5, var5 + 0.5, "random.door_open", 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                } else {
                    this.world.playSound(var3 + 0.5, var4 + 0.5, var5 + 0.5, "random.door_close", 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                }
                break;
            case 1004:
                this.world.playSound(var3 + 0.5F, var4 + 0.5F, var5 + 0.5F, "random.fizz", 0.5F, 2.6F + (var7.nextFloat() - var7.nextFloat()) * 0.8F, false);
                break;
            case 1005:
                if (Item.ITEMS[var6] instanceof MusicDiscItem) {
                    this.world.playRecord(((MusicDiscItem)Item.ITEMS[var6]).recordType, var3, var4, var5);
                } else {
                    this.world.playRecord(null, var3, var4, var5);
                }
                break;
            case 1007:
                this.world.playSound(var3 + 0.5, var4 + 0.5, var5 + 0.5, "mob.ghast.charge", 10.0F, (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1008:
                this.world
                    .playSound(var3 + 0.5, var4 + 0.5, var5 + 0.5, "mob.ghast.fireball", 10.0F, (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1009:
                this.world
                    .playSound(var3 + 0.5, var4 + 0.5, var5 + 0.5, "mob.ghast.fireball", 2.0F, (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1010:
                this.world.playSound(var3 + 0.5, var4 + 0.5, var5 + 0.5, "mob.zombie.wood", 2.0F, (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1011:
                this.world.playSound(var3 + 0.5, var4 + 0.5, var5 + 0.5, "mob.zombie.metal", 2.0F, (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1012:
                this.world
                    .playSound(var3 + 0.5, var4 + 0.5, var5 + 0.5, "mob.zombie.woodbreak", 2.0F, (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1014:
                this.world.playSound(var3 + 0.5, var4 + 0.5, var5 + 0.5, "mob.wither.shoot", 2.0F, (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1015:
                this.world.playSound(var3 + 0.5, var4 + 0.5, var5 + 0.5, "mob.bat.takeoff", 0.05F, (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1016:
                this.world.playSound(var3 + 0.5, var4 + 0.5, var5 + 0.5, "mob.zombie.infect", 2.0F, (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1017:
                this.world.playSound(var3 + 0.5, var4 + 0.5, var5 + 0.5, "mob.zombie.unfect", 2.0F, (var7.nextFloat() - var7.nextFloat()) * 0.2F + 1.0F, false);
                break;
            case 1020:
                this.world.playSound(var3 + 0.5F, var4 + 0.5F, var5 + 0.5F, "random.anvil_break", 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1021:
                this.world.playSound(var3 + 0.5F, var4 + 0.5F, var5 + 0.5F, "random.anvil_use", 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 1022:
                this.world.playSound(var3 + 0.5F, var4 + 0.5F, var5 + 0.5F, "random.anvil_land", 0.3F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 2000:
                int var34 = var6 % 3 - 1;
                int var9 = var6 / 3 % 3 - 1;
                double var36 = var3 + var34 * 0.6 + 0.5;
                double var38 = var4 + 0.5;
                double var40 = var5 + var9 * 0.6 + 0.5;

                for (int var44 = 0; var44 < 10; var44++) {
                    double var45 = var7.nextDouble() * 0.2 + 0.01;
                    double var46 = var36 + var34 * 0.01 + (var7.nextDouble() - 0.5) * var9 * 0.5;
                    double var50 = var38 + (var7.nextDouble() - 0.5) * 0.5;
                    double var51 = var40 + var9 * 0.01 + (var7.nextDouble() - 0.5) * var34 * 0.5;
                    double var52 = var34 * var45 + var7.nextGaussian() * 0.01;
                    double var53 = -0.03 + var7.nextGaussian() * 0.01;
                    double var54 = var9 * var45 + var7.nextGaussian() * 0.01;
                    this.spawnParticle("smoke", var46, var50, var51, var52, var53, var54);
                }
                break;
            case 2001:
                int var47 = var6 & 4095;
                if (var47 > 0) {
                    Block var49 = Block.BLOCKS[var47];
                    this.client
                        .soundSystem
                        .playSound(
                            var49.soundGroup.getHitId(),
                            var3 + 0.5F,
                            var4 + 0.5F,
                            var5 + 0.5F,
                            (var49.soundGroup.getVolume() + 1.0F) / 2.0F,
                            var49.soundGroup.getPitch() * 0.8F
                        );
                }

                this.client.particleManager.method_1294(var3, var4, var5, var6 & 4095, var6 >> 12 & 0xFF);
                break;
            case 2002:
                double var33 = var3;
                double var35 = var4;
                double var37 = var5;
                String var39 = "iconcrack_" + Item.POTION.id;

                for (int var42 = 0; var42 < 8; var42++) {
                    this.spawnParticle(var39, var33, var35, var37, var7.nextGaussian() * 0.15, var7.nextDouble() * 0.2, var7.nextGaussian() * 0.15);
                }

                int var43 = Item.POTION.getColor(var6);
                float var16 = (var43 >> 16 & 0xFF) / 255.0F;
                float var17 = (var43 >> 8 & 0xFF) / 255.0F;
                float var18 = (var43 >> 0 & 0xFF) / 255.0F;
                String var19 = "spell";
                if (Item.POTION.isInstant(var6)) {
                    var19 = "instantSpell";
                }

                for (int var20 = 0; var20 < 100; var20++) {
                    double var48 = var7.nextDouble() * 4.0;
                    double var23 = var7.nextDouble() * Math.PI * 2.0;
                    double var25 = Math.cos(var23) * var48;
                    double var27 = 0.01 + var7.nextDouble() * 0.5;
                    double var29 = Math.sin(var23) * var48;
                    Particle var31 = this.spawnParticleInternal(var19, var33 + var25 * 0.1, var35 + 0.3, var37 + var29 * 0.1, var25, var27, var29);
                    if (var31 != null) {
                        float var32 = 0.75F + var7.nextFloat() * 0.25F;
                        var31.setColor(var16 * var32, var17 * var32, var18 * var32);
                        var31.move((float)var48);
                    }
                }

                this.world.playSound(var3 + 0.5, var4 + 0.5, var5 + 0.5, "random.glass", 1.0F, this.world.random.nextFloat() * 0.1F + 0.9F, false);
                break;
            case 2003:
                double var8 = var3 + 0.5;
                double var10 = var4;
                double var12 = var5 + 0.5;
                String var14 = "iconcrack_" + Item.EYE_OF_ENDER.id;

                for (int var15 = 0; var15 < 8; var15++) {
                    this.spawnParticle(var14, var8, var10, var12, var7.nextGaussian() * 0.15, var7.nextDouble() * 0.2, var7.nextGaussian() * 0.15);
                }

                for (double var41 = 0.0; var41 < Math.PI * 2; var41 += Math.PI / 20) {
                    this.spawnParticle(
                        "portal", var8 + Math.cos(var41) * 5.0, var10 - 0.4, var12 + Math.sin(var41) * 5.0, Math.cos(var41) * -5.0, 0.0, Math.sin(var41) * -5.0
                    );
                    this.spawnParticle(
                        "portal", var8 + Math.cos(var41) * 5.0, var10 - 0.4, var12 + Math.sin(var41) * 5.0, Math.cos(var41) * -7.0, 0.0, Math.sin(var41) * -7.0
                    );
                }
                break;
            case 2004:
                for (int var21 = 0; var21 < 20; var21++) {
                    double var22 = var3 + 0.5 + (this.world.random.nextFloat() - 0.5) * 2.0;
                    double var24 = var4 + 0.5 + (this.world.random.nextFloat() - 0.5) * 2.0;
                    double var26 = var5 + 0.5 + (this.world.random.nextFloat() - 0.5) * 2.0;
                    this.world.spawnParticle("smoke", var22, var24, var26, 0.0, 0.0, 0.0);
                    this.world.spawnParticle("flame", var22, var24, var26, 0.0, 0.0, 0.0);
                }
                break;
            case 2005:
                DyeItem.method_5459(this.world, var3, var4, var5, var6);
        }
    }

    @Override
    public void method_3744(int var1, int var2, int var3, int var4, int var5) {
        if (var5 >= 0 && var5 < 10) {
            BlockBreakingInfo var6 = (BlockBreakingInfo)this.blockBreakingInfos.get(var1);
            if (var6 == null || var6.method_2090() != var2 || var6.method_2091() != var3 || var6.method_2092() != var4) {
                var6 = new BlockBreakingInfo(var1, var2, var3, var4);
                this.blockBreakingInfos.put(var1, var6);
            }

            var6.setStage(var5);
            var6.setLastUpdateTick(this.ticks);
        } else {
            this.blockBreakingInfos.remove(var1);
        }
    }

    public void method_5136(TextureRegistry var1) {
        this.field_5937 = new Texture[10];

        for (int var2 = 0; var2 < this.field_5937.length; var2++) {
            this.field_5937[var2] = var1.registerTexture("destroy_" + var2);
        }
    }
}

