package net.minecraft.client.render;

import com.google.common.base.Predicates;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleManager;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.gui.BossBar;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.shaders.ProgramManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.client.util.SmoothUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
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
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.biome.Biome;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.Project;

@Environment(EnvType.CLIENT)
public class GameRenderer implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier RAIN_TEXTURE_LOCATION = new Identifier("textures/environment/rain.png");
    private static final Identifier SNOW_TEXTURE_LOCATION = new Identifier("textures/environment/snow.png");
    public static boolean anaglyphEnabled;
    public static int anaglyphFilter;
    private Minecraft minecraft;
    private final ResourceManager resourceManager;
    private Random random = new Random();
    private float renderDistance;
    public final ItemInHandRenderer itemInHandRenderer;
    private final MapRenderer mapRenderer;
    private int ticks;
    private Entity targetEntity;
    private SmoothUtil smoothUtilMouseX = new SmoothUtil();
    private SmoothUtil smoothUtilMouseY = new SmoothUtil();
    private float oldCamPos = 4.0F;
    private float newCamPos = 4.0F;
    private float totalMouseDX;
    private float totalMouseDY;
    private float smoothMouseDX;
    private float smoothMouseDY;
    private float lastTickDelta;
    private float fov;
    private float lastFov;
    private float skyDarkness;
    private float lastSkyDarkness;
    private boolean thiccFog;
    private boolean newCamPitch = true;
    private boolean renderBlockOutline = true;
    private long lastActiveTime = Minecraft.getTime();
    private long lastWorldRenderTime;
    private final DynamicTexture lightmapTexture;
    private final int[] lightMapPixels;
    private final Identifier lightMapTextureLocation;
    private boolean lightMapDirty;
    private float lightMapFlicker;
    private float lightMapFlickerTotal;
    private int weatherSoundAttempts;
    private float[] rainSizeX = new float[1024];
    private float[] rainSizeZ = new float[1024];
    private FloatBuffer colorBuffer = MemoryTracker.createFloatBuffer(16);
    private float fogRed;
    private float fogGreen;
    private float fogBlue;
    private float lastFogBrightness;
    private float fogBrightness;
    private int hasNausea = 0;
    private boolean debugCamera = false;
    private double zoom = 1.0;
    private double zoomX;
    private double zoomY;
    private PostChain shaderEffect;
    private static final Identifier[] SHADERS = new Identifier[]{
        new Identifier("shaders/post/notch.json"),
        new Identifier("shaders/post/fxaa.json"),
        new Identifier("shaders/post/art.json"),
        new Identifier("shaders/post/bumpy.json"),
        new Identifier("shaders/post/blobs2.json"),
        new Identifier("shaders/post/pencil.json"),
        new Identifier("shaders/post/color_convolve.json"),
        new Identifier("shaders/post/deconverge.json"),
        new Identifier("shaders/post/flip.json"),
        new Identifier("shaders/post/invert.json"),
        new Identifier("shaders/post/ntsc.json"),
        new Identifier("shaders/post/outline.json"),
        new Identifier("shaders/post/phosphor.json"),
        new Identifier("shaders/post/scan_pincushion.json"),
        new Identifier("shaders/post/sobel.json"),
        new Identifier("shaders/post/bits.json"),
        new Identifier("shaders/post/desaturate.json"),
        new Identifier("shaders/post/green.json"),
        new Identifier("shaders/post/blur.json"),
        new Identifier("shaders/post/wobble.json"),
        new Identifier("shaders/post/blobs.json"),
        new Identifier("shaders/post/antialias.json"),
        new Identifier("shaders/post/creeper.json"),
        new Identifier("shaders/post/spider.json")
    };
    public static final int SHADER_NONE = SHADERS.length;
    private int shaderIndex = SHADER_NONE;
    private boolean shadersEnabled = false;
    private int frameId = 0;

    public GameRenderer(Minecraft var1, ResourceManager var2) {
        this.minecraft = var1;
        this.resourceManager = var2;
        this.itemInHandRenderer = var1.getItemInHandRenderer();
        this.mapRenderer = new MapRenderer(var1.getTextureManager());
        this.lightmapTexture = new DynamicTexture(16, 16);
        this.lightMapTextureLocation = var1.getTextureManager().register("lightMap", this.lightmapTexture);
        this.lightMapPixels = this.lightmapTexture.getPixels();
        this.shaderEffect = null;

        for (int var3 = 0; var3 < 32; var3++) {
            for (int var4 = 0; var4 < 32; var4++) {
                float var5 = var4 - 16;
                float var6 = var3 - 16;
                float var7 = MathHelper.sqrt(var5 * var5 + var6 * var6);
                this.rainSizeX[var3 << 5 | var4] = -var6 / var7;
                this.rainSizeZ[var3 << 5 | var4] = var5 / var7;
            }
        }
    }

    public boolean hasShader() {
        return GLX.usePostProcess && this.shaderEffect != null;
    }

    public void closeShader() {
        if (this.shaderEffect != null) {
            this.shaderEffect.close();
        }

        this.shaderEffect = null;
        this.shaderIndex = SHADER_NONE;
    }

    public void disableShader() {
        this.shadersEnabled = !this.shadersEnabled;
    }

    public void updateShader(Entity var1) {
        if (GLX.usePostProcess) {
            if (this.shaderEffect != null) {
                this.shaderEffect.close();
            }

            this.shaderEffect = null;
            if (var1 instanceof CreeperEntity) {
                this.loadShader(new Identifier("shaders/post/creeper.json"));
            } else if (var1 instanceof SpiderEntity) {
                this.loadShader(new Identifier("shaders/post/spider.json"));
            } else if (var1 instanceof EndermanEntity) {
                this.loadShader(new Identifier("shaders/post/invert.json"));
            }
        }
    }

    public void nextShader() {
        if (GLX.usePostProcess) {
            if (this.minecraft.getCamera() instanceof PlayerEntity) {
                if (this.shaderEffect != null) {
                    this.shaderEffect.close();
                }

                this.shaderIndex = (this.shaderIndex + 1) % (SHADERS.length + 1);
                if (this.shaderIndex != SHADER_NONE) {
                    this.loadShader(SHADERS[this.shaderIndex]);
                } else {
                    this.shaderEffect = null;
                }
            }
        }
    }

    private void loadShader(Identifier var1) {
        try {
            this.shaderEffect = new PostChain(this.minecraft.getTextureManager(), this.resourceManager, this.minecraft.getRenderTarget(), var1);
            this.shaderEffect.resize(this.minecraft.width, this.minecraft.height);
            this.shadersEnabled = true;
        } catch (IOException var3) {
            LOGGER.warn("Failed to load shader: " + var1, var3);
            this.shaderIndex = SHADER_NONE;
            this.shadersEnabled = false;
        } catch (JsonSyntaxException var4) {
            LOGGER.warn("Failed to load shader: " + var1, var4);
            this.shaderIndex = SHADER_NONE;
            this.shadersEnabled = false;
        }
    }

    @Override
    public void reload(ResourceManager var1) {
        if (this.shaderEffect != null) {
            this.shaderEffect.close();
        }

        this.shaderEffect = null;
        if (this.shaderIndex != SHADER_NONE) {
            this.loadShader(SHADERS[this.shaderIndex]);
        } else {
            this.updateShader(this.minecraft.getCamera());
        }
    }

    public void tick() {
        if (GLX.usePostProcess && ProgramManager.getInstance() == null) {
            ProgramManager.createInstance();
        }

        this.tickFov();
        this.tickLightMap();
        this.lastFogBrightness = this.fogBrightness;
        this.newCamPos = this.oldCamPos;
        if (this.minecraft.options.smoothCamera) {
            float var1 = this.minecraft.options.mouseSensitivity * 0.6F + 0.2F;
            float var2 = var1 * var1 * var1 * 8.0F;
            this.smoothMouseDX = this.smoothUtilMouseX.smooth(this.totalMouseDX, 0.05F * var2);
            this.smoothMouseDY = this.smoothUtilMouseY.smooth(this.totalMouseDY, 0.05F * var2);
            this.lastTickDelta = 0.0F;
            this.totalMouseDX = 0.0F;
            this.totalMouseDY = 0.0F;
        } else {
            this.smoothMouseDX = 0.0F;
            this.smoothMouseDY = 0.0F;
            this.smoothUtilMouseX.reset();
            this.smoothUtilMouseY.reset();
        }

        if (this.minecraft.getCamera() == null) {
            this.minecraft.setCamera(this.minecraft.player);
        }

        float var4 = this.minecraft.world.getBrightness(new BlockPos(this.minecraft.getCamera()));
        float var5 = this.minecraft.options.viewDistance / 32.0F;
        float var3 = var4 * (1.0F - var5) + var5;
        this.fogBrightness = this.fogBrightness + (var3 - this.fogBrightness) * 0.1F;
        this.ticks++;
        this.itemInHandRenderer.tick();
        this.tickRain();
        this.lastSkyDarkness = this.skyDarkness;
        if (BossBar.modifiesSkyColor) {
            this.skyDarkness += 0.05F;
            if (this.skyDarkness > 1.0F) {
                this.skyDarkness = 1.0F;
            }

            BossBar.modifiesSkyColor = false;
        } else if (this.skyDarkness > 0.0F) {
            this.skyDarkness -= 0.0125F;
        }
    }

    public PostChain getShader() {
        return this.shaderEffect;
    }

    public void onResolutionChanged(int var1, int var2) {
        if (GLX.usePostProcess) {
            if (this.shaderEffect != null) {
                this.shaderEffect.resize(var1, var2);
            }

            this.minecraft.worldRenderer.onResolutionChanged(var1, var2);
        }
    }

    public void pick(float var1) {
        Entity var2 = this.minecraft.getCamera();
        if (var2 != null) {
            if (this.minecraft.world != null) {
                this.minecraft.profiler.push("pick");
                this.minecraft.targetEntity = null;
                double var3 = this.minecraft.interactionManager.getReach();
                this.minecraft.crosshairTarget = var2.rayTrace(var3, var1);
                double var5 = var3;
                Vec3d var7 = var2.getEyePosition(var1);
                if (this.minecraft.interactionManager.hasExtendedReach()) {
                    var3 = 6.0;
                    var5 = 6.0;
                } else {
                    if (var5 > 3.0) {
                        var5 = 3.0;
                    }

                    var3 = var5;
                }

                if (this.minecraft.crosshairTarget != null) {
                    var5 = this.minecraft.crosshairTarget.facePos.distanceTo(var7);
                }

                Vec3d var8 = var2.getRotationVec(var1);
                Vec3d var9 = var7.add(var8.x * var3, var8.y * var3, var8.z * var3);
                this.targetEntity = null;
                Vec3d var10 = null;
                float var11 = 1.0F;
                List var12 = this.minecraft
                    .world
                    .getEntities(
                        var2,
                        var2.getShape().expanded(var8.x * var3, var8.y * var3, var8.z * var3).grown(var11, var11, var11),
                        Predicates.and(EntityFilter.NOT_SPECTATOR, new GameRenderer__99874091(this))
                    );
                double var13 = var5;

                for (int var15 = 0; var15 < var12.size(); var15++) {
                    Entity var16 = (Entity)var12.get(var15);
                    float var17 = var16.getPickRadius();
                    Box var18 = var16.getShape().grown(var17, var17, var17);
                    HitResult var19 = var18.clip(var7, var9);
                    if (var18.contains(var7)) {
                        if (0.0 < var13 || var13 == 0.0) {
                            this.targetEntity = var16;
                            var10 = var19 == null ? var7 : var19.facePos;
                            var13 = 0.0;
                        }
                    } else if (var19 != null) {
                        double var20 = var7.distanceTo(var19.facePos);
                        if (var20 < var13 || var13 == 0.0) {
                            if (var16 == var2.vehicle) {
                                if (var13 == 0.0) {
                                    this.targetEntity = var16;
                                    var10 = var19.facePos;
                                }
                            } else {
                                this.targetEntity = var16;
                                var10 = var19.facePos;
                                var13 = var20;
                            }
                        }
                    }
                }

                if (this.targetEntity != null && (var13 < var5 || this.minecraft.crosshairTarget == null)) {
                    this.minecraft.crosshairTarget = new HitResult(this.targetEntity, var10);
                    if (this.targetEntity instanceof LivingEntity || this.targetEntity instanceof ItemFrameEntity) {
                        this.minecraft.targetEntity = this.targetEntity;
                    }
                }

                this.minecraft.profiler.pop();
            }
        }
    }

    private void tickFov() {
        float var1 = 1.0F;
        if (this.minecraft.getCamera() instanceof ClientPlayerEntity) {
            ClientPlayerEntity var2 = (ClientPlayerEntity)this.minecraft.getCamera();
            var1 = var2.getFovModifier();
        }

        this.lastFov = this.fov;
        this.fov = this.fov + (var1 - this.fov) * 0.5F;
        if (this.fov > 1.5F) {
            this.fov = 1.5F;
        }

        if (this.fov < 0.1F) {
            this.fov = 0.1F;
        }
    }

    private float getFov(float var1, boolean var2) {
        if (this.debugCamera) {
            return 90.0F;
        }

        Entity var3 = this.minecraft.getCamera();
        float var4 = 70.0F;
        if (var2) {
            var4 = this.minecraft.options.fov;
            var4 *= this.lastFov + (this.fov - this.lastFov) * var1;
        }

        if (var3 instanceof LivingEntity && ((LivingEntity)var3).getHealth() <= 0.0F) {
            float var5 = ((LivingEntity)var3).deathTicks + var1;
            var4 /= (1.0F - 500.0F / (var5 + 500.0F)) * 2.0F + 1.0F;
        }

        Block var7 = Camera.getBlockInside(this.minecraft.world, var3, var1);
        if (var7.getMaterial() == Material.WATER) {
            var4 = var4 * 60.0F / 70.0F;
        }

        return var4;
    }

    private void applyHurtCam(float var1) {
        if (this.minecraft.getCamera() instanceof LivingEntity) {
            LivingEntity var2 = (LivingEntity)this.minecraft.getCamera();
            float var3 = var2.damagedTimer - var1;
            if (var2.getHealth() <= 0.0F) {
                float var4 = var2.deathTicks + var1;
                GlStateManager.rotatef(40.0F - 8000.0F / (var4 + 200.0F), 0.0F, 0.0F, 1.0F);
            }

            if (var3 < 0.0F) {
                return;
            }

            var3 /= var2.damagedTime;
            var3 = MathHelper.sin(var3 * var3 * var3 * var3 * (float) Math.PI);
            float var7 = var2.damagedSwingDir;
            GlStateManager.rotatef(-var7, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(-var3 * 14.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotatef(var7, 0.0F, 1.0F, 0.0F);
        }
    }

    private void applyViewBobbing(float var1) {
        if (this.minecraft.getCamera() instanceof PlayerEntity) {
            PlayerEntity var2 = (PlayerEntity)this.minecraft.getCamera();
            float var3 = var2.walkDistance - var2.lastWalkDistance;
            float var4 = -(var2.walkDistance + var3 * var1);
            float var5 = var2.lastBob + (var2.bob - var2.lastBob) * var1;
            float var6 = var2.lastTilt + (var2.tilt - var2.lastTilt) * var1;
            GlStateManager.translatef(MathHelper.sin(var4 * (float) Math.PI) * var5 * 0.5F, -Math.abs(MathHelper.cos(var4 * (float) Math.PI) * var5), 0.0F);
            GlStateManager.rotatef(MathHelper.sin(var4 * (float) Math.PI) * var5 * 3.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotatef(Math.abs(MathHelper.cos(var4 * (float) Math.PI - 0.2F) * var5) * 5.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(var6, 1.0F, 0.0F, 0.0F);
        }
    }

    private void transformCamera(float var1) {
        Entity var2 = this.minecraft.getCamera();
        float var3 = var2.getEyeHeight();
        double var4 = var2.lastX + (var2.x - var2.lastX) * var1;
        double var6 = var2.lastY + (var2.y - var2.lastY) * var1 + var3;
        double var8 = var2.lastZ + (var2.z - var2.lastZ) * var1;
        if (var2 instanceof LivingEntity && ((LivingEntity)var2).isSleeping()) {
            var3 = (float)(var3 + 1.0);
            GlStateManager.translatef(0.0F, 0.3F, 0.0F);
            if (!this.minecraft.options.debugCamera) {
                BlockPos var30 = new BlockPos(var2);
                BlockState var11 = this.minecraft.world.getBlockState(var30);
                Block var32 = var11.getBlock();
                if (var32 == Blocks.BED) {
                    int var33 = ((Direction)var11.get(BedBlock.FACING)).getIdHorizontal();
                    GlStateManager.rotatef(var33 * 90, 0.0F, 1.0F, 0.0F);
                }

                GlStateManager.rotatef(var2.lastYaw + (var2.yaw - var2.lastYaw) * var1 + 180.0F, 0.0F, -1.0F, 0.0F);
                GlStateManager.rotatef(var2.lastPitch + (var2.pitch - var2.lastPitch) * var1, -1.0F, 0.0F, 0.0F);
            }
        } else if (this.minecraft.options.perspective > 0) {
            double var10 = this.newCamPos + (this.oldCamPos - this.newCamPos) * var1;
            if (this.minecraft.options.debugCamera) {
                GlStateManager.translatef(0.0F, 0.0F, (float)(-var10));
            } else {
                float var12 = var2.yaw;
                float var13 = var2.pitch;
                if (this.minecraft.options.perspective == 2) {
                    var13 += 180.0F;
                }

                double var14 = -MathHelper.sin(var12 / 180.0F * (float) Math.PI) * MathHelper.cos(var13 / 180.0F * (float) Math.PI) * var10;
                double var16 = MathHelper.cos(var12 / 180.0F * (float) Math.PI) * MathHelper.cos(var13 / 180.0F * (float) Math.PI) * var10;
                double var18 = -MathHelper.sin(var13 / 180.0F * (float) Math.PI) * var10;

                for (int var20 = 0; var20 < 8; var20++) {
                    float var21 = (var20 & 1) * 2 - 1;
                    float var22 = (var20 >> 1 & 1) * 2 - 1;
                    float var23 = (var20 >> 2 & 1) * 2 - 1;
                    var21 *= 0.1F;
                    var22 *= 0.1F;
                    var23 *= 0.1F;
                    HitResult var24 = this.minecraft
                        .world
                        .rayTrace(
                            new Vec3d(var4 + var21, var6 + var22, var8 + var23),
                            new Vec3d(var4 - var14 + var21 + var23, var6 - var18 + var22, var8 - var16 + var23)
                        );
                    if (var24 != null) {
                        double var25 = var24.facePos.distanceTo(new Vec3d(var4, var6, var8));
                        if (var25 < var10) {
                            var10 = var25;
                        }
                    }
                }

                if (this.minecraft.options.perspective == 2) {
                    GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                GlStateManager.rotatef(var2.pitch - var13, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(var2.yaw - var12, 0.0F, 1.0F, 0.0F);
                GlStateManager.translatef(0.0F, 0.0F, (float)(-var10));
                GlStateManager.rotatef(var12 - var2.yaw, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotatef(var13 - var2.pitch, 1.0F, 0.0F, 0.0F);
            }
        } else {
            GlStateManager.translatef(0.0F, 0.0F, -0.1F);
        }

        if (!this.minecraft.options.debugCamera) {
            GlStateManager.rotatef(var2.lastPitch + (var2.pitch - var2.lastPitch) * var1, 1.0F, 0.0F, 0.0F);
            if (var2 instanceof AnimalEntity) {
                AnimalEntity var31 = (AnimalEntity)var2;
                GlStateManager.rotatef(var31.lastHeadYaw + (var31.headYaw - var31.lastHeadYaw) * var1 + 180.0F, 0.0F, 1.0F, 0.0F);
            } else {
                GlStateManager.rotatef(var2.lastYaw + (var2.yaw - var2.lastYaw) * var1 + 180.0F, 0.0F, 1.0F, 0.0F);
            }
        }

        GlStateManager.translatef(0.0F, -var3, 0.0F);
        var4 = var2.lastX + (var2.x - var2.lastX) * var1;
        var6 = var2.lastY + (var2.y - var2.lastY) * var1 + var3;
        var8 = var2.lastZ + (var2.z - var2.lastZ) * var1;
        this.thiccFog = this.minecraft.worldRenderer.hasThiccFog(var4, var6, var8, var1);
    }

    private void setupCamera(float var1, int var2) {
        this.renderDistance = this.minecraft.options.viewDistance * 16;
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        float var3 = 0.07F;
        if (this.minecraft.options.anaglyph) {
            GlStateManager.translatef(-(var2 * 2 - 1) * var3, 0.0F, 0.0F);
        }

        if (this.zoom != 1.0) {
            GlStateManager.translatef((float)this.zoomX, (float)(-this.zoomY), 0.0F);
            GlStateManager.scaled(this.zoom, this.zoom, 1.0);
        }

        Project.gluPerspective(this.getFov(var1, true), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * MathHelper.SQRT_TWO);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        if (this.minecraft.options.anaglyph) {
            GlStateManager.translatef((var2 * 2 - 1) * 0.1F, 0.0F, 0.0F);
        }

        this.applyHurtCam(var1);
        if (this.minecraft.options.viewBobbing) {
            this.applyViewBobbing(var1);
        }

        float var4 = this.minecraft.player.lastPortalTime + (this.minecraft.player.portalTime - this.minecraft.player.lastPortalTime) * var1;
        if (var4 > 0.0F) {
            byte var5 = 20;
            if (this.minecraft.player.hasStatusEffect(StatusEffect.NAUSEA)) {
                var5 = 7;
            }

            float var6 = 5.0F / (var4 * var4 + 5.0F) - var4 * 0.04F;
            var6 *= var6;
            GlStateManager.rotatef((this.ticks + var1) * var5, 0.0F, 1.0F, 1.0F);
            GlStateManager.scalef(1.0F / var6, 1.0F, 1.0F);
            GlStateManager.rotatef(-(this.ticks + var1) * var5, 0.0F, 1.0F, 1.0F);
        }

        this.transformCamera(var1);
        if (this.debugCamera) {
            switch (this.hasNausea) {
                case 0:
                    GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
                    break;
                case 1:
                    GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                    break;
                case 2:
                    GlStateManager.rotatef(-90.0F, 0.0F, 1.0F, 0.0F);
                    break;
                case 3:
                    GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                    break;
                case 4:
                    GlStateManager.rotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            }
        }
    }

    private void renderItemInHand(float var1, int var2) {
        if (!this.debugCamera) {
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            float var3 = 0.07F;
            if (this.minecraft.options.anaglyph) {
                GlStateManager.translatef(-(var2 * 2 - 1) * var3, 0.0F, 0.0F);
            }

            Project.gluPerspective(this.getFov(var1, false), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * 2.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            if (this.minecraft.options.anaglyph) {
                GlStateManager.translatef((var2 * 2 - 1) * 0.1F, 0.0F, 0.0F);
            }

            GlStateManager.pushMatrix();
            this.applyHurtCam(var1);
            if (this.minecraft.options.viewBobbing) {
                this.applyViewBobbing(var1);
            }

            boolean var4 = this.minecraft.getCamera() instanceof LivingEntity && ((LivingEntity)this.minecraft.getCamera()).isSleeping();
            if (this.minecraft.options.perspective == 0 && !var4 && !this.minecraft.options.hideGui && !this.minecraft.interactionManager.hidesGui()) {
                this.enableLightMap();
                this.itemInHandRenderer.renderInFirstPerson(var1);
                this.disableLightMap();
            }

            GlStateManager.popMatrix();
            if (this.minecraft.options.perspective == 0 && !var4) {
                this.itemInHandRenderer.renderScreenEffects(var1);
                this.applyHurtCam(var1);
            }

            if (this.minecraft.options.viewBobbing) {
                this.applyViewBobbing(var1);
            }
        }
    }

    public void disableLightMap() {
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    public void enableLightMap() {
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.matrixMode(5890);
        GlStateManager.loadIdentity();
        float var1 = 0.00390625F;
        GlStateManager.scalef(var1, var1, var1);
        GlStateManager.translatef(8.0F, 8.0F, 8.0F);
        GlStateManager.matrixMode(5888);
        this.minecraft.getTextureManager().bind(this.lightMapTextureLocation);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glTexParameteri(3553, 10242, 10496);
        GL11.glTexParameteri(3553, 10243, 10496);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    private void tickLightMap() {
        this.lightMapFlickerTotal = (float)(this.lightMapFlickerTotal + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.lightMapFlickerTotal = (float)(this.lightMapFlickerTotal * 0.9);
        this.lightMapFlicker = this.lightMapFlicker + (this.lightMapFlickerTotal - this.lightMapFlicker) * 1.0F;
        this.lightMapDirty = true;
    }

    private void updateLightMap(float var1) {
        if (this.lightMapDirty) {
            this.minecraft.profiler.push("lightTex");
            ClientWorld var2 = this.minecraft.world;
            if (var2 != null) {
                float var3 = var2.calculateAmbientLight(1.0F);
                float var4 = var3 * 0.95F + 0.05F;

                for (int var5 = 0; var5 < 256; var5++) {
                    float var6 = var2.dimension.getBrightnessTable()[var5 / 16] * var4;
                    float var7 = var2.dimension.getBrightnessTable()[var5 % 16] * (this.lightMapFlicker * 0.1F + 1.5F);
                    if (var2.getLightningCooldown() > 0) {
                        var6 = var2.dimension.getBrightnessTable()[var5 / 16];
                    }

                    float var8 = var6 * (var3 * 0.65F + 0.35F);
                    float var9 = var6 * (var3 * 0.65F + 0.35F);
                    float var10 = var6;
                    float var11 = var7;
                    float var12 = var7 * ((var7 * 0.6F + 0.4F) * 0.6F + 0.4F);
                    float var13 = var7 * (var7 * var7 * 0.6F + 0.4F);
                    float var14 = var8 + var11;
                    float var15 = var9 + var12;
                    float var16 = var10 + var13;
                    var14 = var14 * 0.96F + 0.03F;
                    var15 = var15 * 0.96F + 0.03F;
                    var16 = var16 * 0.96F + 0.03F;
                    if (this.skyDarkness > 0.0F) {
                        float var17 = this.lastSkyDarkness + (this.skyDarkness - this.lastSkyDarkness) * var1;
                        var14 = var14 * (1.0F - var17) + var14 * 0.7F * var17;
                        var15 = var15 * (1.0F - var17) + var15 * 0.6F * var17;
                        var16 = var16 * (1.0F - var17) + var16 * 0.6F * var17;
                    }

                    if (var2.dimension.getId() == 1) {
                        var14 = 0.22F + var11 * 0.75F;
                        var15 = 0.28F + var12 * 0.75F;
                        var16 = 0.25F + var13 * 0.75F;
                    }

                    if (this.minecraft.player.hasStatusEffect(StatusEffect.NIGHTVISION)) {
                        float var34 = this.getNightVisionScale(this.minecraft.player, var1);
                        float var18 = 1.0F / var14;
                        if (var18 > 1.0F / var15) {
                            var18 = 1.0F / var15;
                        }

                        if (var18 > 1.0F / var16) {
                            var18 = 1.0F / var16;
                        }

                        var14 = var14 * (1.0F - var34) + var14 * var18 * var34;
                        var15 = var15 * (1.0F - var34) + var15 * var18 * var34;
                        var16 = var16 * (1.0F - var34) + var16 * var18 * var34;
                    }

                    if (var14 > 1.0F) {
                        var14 = 1.0F;
                    }

                    if (var15 > 1.0F) {
                        var15 = 1.0F;
                    }

                    if (var16 > 1.0F) {
                        var16 = 1.0F;
                    }

                    float var35 = this.minecraft.options.gamma;
                    float var36 = 1.0F - var14;
                    float var19 = 1.0F - var15;
                    float var20 = 1.0F - var16;
                    var36 = 1.0F - var36 * var36 * var36 * var36;
                    var19 = 1.0F - var19 * var19 * var19 * var19;
                    var20 = 1.0F - var20 * var20 * var20 * var20;
                    var14 = var14 * (1.0F - var35) + var36 * var35;
                    var15 = var15 * (1.0F - var35) + var19 * var35;
                    var16 = var16 * (1.0F - var35) + var20 * var35;
                    var14 = var14 * 0.96F + 0.03F;
                    var15 = var15 * 0.96F + 0.03F;
                    var16 = var16 * 0.96F + 0.03F;
                    if (var14 > 1.0F) {
                        var14 = 1.0F;
                    }

                    if (var15 > 1.0F) {
                        var15 = 1.0F;
                    }

                    if (var16 > 1.0F) {
                        var16 = 1.0F;
                    }

                    if (var14 < 0.0F) {
                        var14 = 0.0F;
                    }

                    if (var15 < 0.0F) {
                        var15 = 0.0F;
                    }

                    if (var16 < 0.0F) {
                        var16 = 0.0F;
                    }

                    short var21 = 255;
                    int var22 = (int)(var14 * 255.0F);
                    int var23 = (int)(var15 * 255.0F);
                    int var24 = (int)(var16 * 255.0F);
                    this.lightMapPixels[var5] = var21 << 24 | var22 << 16 | var23 << 8 | var24;
                }

                this.lightmapTexture.upload();
                this.lightMapDirty = false;
                this.minecraft.profiler.pop();
            }
        }
    }

    private float getNightVisionScale(LivingEntity var1, float var2) {
        int var3 = var1.getEffectInstance(StatusEffect.NIGHTVISION).getDuration();
        return var3 > 200 ? 1.0F : 0.7F + MathHelper.sin((var3 - var2) * (float) Math.PI * 0.2F) * 0.3F;
    }

    public void render(float var1) {
        boolean var2 = Display.isActive();
        if (!var2 && this.minecraft.options.pauseOnUnfocus && (!this.minecraft.options.touchscreen || !Mouse.isButtonDown(1))) {
            if (Minecraft.getTime() - this.lastActiveTime > 500L) {
                this.minecraft.pauseGame();
            }
        } else {
            this.lastActiveTime = Minecraft.getTime();
        }

        this.minecraft.profiler.push("mouse");
        if (var2 && Minecraft.IS_MAC && this.minecraft.focused && !Mouse.isInsideWindow()) {
            Mouse.setGrabbed(false);
            Mouse.setCursorPosition(Display.getWidth() / 2, Display.getHeight() / 2);
            Mouse.setGrabbed(true);
        }

        if (this.minecraft.focused && var2) {
            this.minecraft.mouse.tick();
            float var3 = this.minecraft.options.mouseSensitivity * 0.6F + 0.2F;
            float var4 = var3 * var3 * var3 * 8.0F;
            float var5 = this.minecraft.mouse.x * var4;
            float var6 = this.minecraft.mouse.y * var4;
            byte var7 = 1;
            if (this.minecraft.options.invertMouseY) {
                var7 = -1;
            }

            if (this.minecraft.options.smoothCamera) {
                this.totalMouseDX += var5;
                this.totalMouseDY += var6;
                float var8 = var1 - this.lastTickDelta;
                this.lastTickDelta = var1;
                var5 = this.smoothMouseDX * var8;
                var6 = this.smoothMouseDY * var8;
                this.minecraft.player.updateLocalPlayerCamera(var5, var6 * var7);
            } else {
                this.totalMouseDX = 0.0F;
                this.totalMouseDY = 0.0F;
                this.minecraft.player.updateLocalPlayerCamera(var5, var6 * var7);
            }
        }

        this.minecraft.profiler.pop();
        if (!this.minecraft.skipGameRender) {
            anaglyphEnabled = this.minecraft.options.anaglyph;
            Window var13 = new Window(this.minecraft, this.minecraft.width, this.minecraft.height);
            int var14 = var13.getWidth();
            int var16 = var13.getHeight();
            int var18 = Mouse.getX() * var14 / this.minecraft.width;
            int var19 = var16 - Mouse.getY() * var16 / this.minecraft.height - 1;
            int var20 = this.minecraft.options.fpsLimit;
            if (this.minecraft.world != null) {
                this.minecraft.profiler.push("level");
                int var9 = Math.max(Minecraft.getCurrentFps(), 30);
                this.renderWorld(var1, this.lastWorldRenderTime + 1000000000 / var9);
                if (GLX.usePostProcess) {
                    this.minecraft.worldRenderer.renderEntityOutlines();
                    if (this.shaderEffect != null && this.shadersEnabled) {
                        GlStateManager.matrixMode(5890);
                        GlStateManager.pushMatrix();
                        GlStateManager.loadIdentity();
                        this.shaderEffect.process(var1);
                        GlStateManager.popMatrix();
                    }

                    this.minecraft.getRenderTarget().bindWrite(true);
                }

                this.lastWorldRenderTime = System.nanoTime();
                this.minecraft.profiler.swap("gui");
                if (!this.minecraft.options.hideGui || this.minecraft.screen != null) {
                    GlStateManager.alphaFunc(516, 0.1F);
                    this.minecraft.gui.render(var1);
                }

                this.minecraft.profiler.pop();
            } else {
                GlStateManager.viewport(0, 0, this.minecraft.width, this.minecraft.height);
                GlStateManager.matrixMode(5889);
                GlStateManager.loadIdentity();
                GlStateManager.matrixMode(5888);
                GlStateManager.loadIdentity();
                this.setupGuiState();
                this.lastWorldRenderTime = System.nanoTime();
            }

            if (this.minecraft.screen != null) {
                GlStateManager.clear(256);

                try {
                    this.minecraft.screen.render(var18, var19, var1);
                } catch (Throwable var12) {
                    CrashReport var10 = CrashReport.of(var12, "Rendering screen");
                    CrashReportCategory var11 = var10.addCategory("Screen render details");
                    var11.add("Screen name", new GameRenderer__41283809(this));
                    var11.add("Mouse location", new GameRenderer__01297707(this, var18, var19));
                    var11.add("Screen size", new GameRenderer__04606502(this, var13));
                    throw new CrashException(var10);
                }
            }
        }
    }

    public void renderStreamOverlay(float var1) {
        this.setupGuiState();
        this.minecraft.gui.renderStreamOverlay(new Window(this.minecraft, this.minecraft.width, this.minecraft.height));
    }

    private boolean shouldRenderBlockOutline() {
        if (!this.renderBlockOutline) {
            return false;
        }

        Entity var1 = this.minecraft.getCamera();
        boolean var2 = var1 instanceof PlayerEntity && !this.minecraft.options.hideGui;
        if (var2 && !((PlayerEntity)var1).abilities.canModifyWorld) {
            ItemStack var3 = ((PlayerEntity)var1).getItemInHand();
            if (this.minecraft.crosshairTarget != null && this.minecraft.crosshairTarget.type == HitResult__Type.BLOCK) {
                BlockPos var4 = this.minecraft.crosshairTarget.getPos();
                Block var5 = this.minecraft.world.getBlockState(var4).getBlock();
                if (this.minecraft.interactionManager.getGameMode() == WorldSettings__GameMode.SPECTATOR) {
                    var2 = var5.hasBlockEntity() && this.minecraft.world.getBlockEntity(var4) instanceof Inventory;
                } else {
                    var2 = var3 != null && (var3.hasMineBlockOverride(var5) || var3.hasPlaceOnBlockOverride(var5));
                }
            }
        }

        return var2;
    }

    private void renderAxisIndicators(float var1) {
        if (this.minecraft.options.debugEnabled
            && !this.minecraft.options.hideGui
            && !this.minecraft.player.hasReducedDebugInfo()
            && !this.minecraft.options.reducedDebugInfo) {
            Entity var2 = this.minecraft.getCamera();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            GL11.glLineWidth(1.0F);
            GlStateManager.disableTexture();
            GlStateManager.depthMask(false);
            GlStateManager.pushMatrix();
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            this.transformCamera(var1);
            GlStateManager.translatef(0.0F, var2.getEyeHeight(), 0.0F);
            WorldRenderer.renderOutline(new Box(0.0, 0.0, 0.0, 0.005, 1.0E-4, 1.0E-4), -65536);
            WorldRenderer.renderOutline(new Box(0.0, 0.0, 0.0, 1.0E-4, 1.0E-4, 0.005), -16776961);
            WorldRenderer.renderOutline(new Box(0.0, 0.0, 0.0, 1.0E-4, 0.0033, 1.0E-4), -16711936);
            GlStateManager.popMatrix();
            GlStateManager.depthMask(true);
            GlStateManager.enableTexture();
            GlStateManager.disableBlend();
        }
    }

    public void renderWorld(float var1, long var2) {
        this.updateLightMap(var1);
        if (this.minecraft.getCamera() == null) {
            this.minecraft.setCamera(this.minecraft.player);
        }

        this.pick(var1);
        GlStateManager.enableDepthTest();
        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(516, 0.5F);
        this.minecraft.profiler.push("center");
        if (this.minecraft.options.anaglyph) {
            anaglyphFilter = 0;
            GlStateManager.colorMask(false, true, true, false);
            this.render(0, var1, var2);
            anaglyphFilter = 1;
            GlStateManager.colorMask(true, false, false, false);
            this.render(1, var1, var2);
            GlStateManager.colorMask(true, true, true, false);
        } else {
            this.render(2, var1, var2);
        }

        this.minecraft.profiler.pop();
    }

    private void render(int var1, float var2, long var3) {
        WorldRenderer var5 = this.minecraft.worldRenderer;
        ParticleManager var6 = this.minecraft.particleManager;
        boolean var7 = this.shouldRenderBlockOutline();
        GlStateManager.enableCull();
        this.minecraft.profiler.swap("clear");
        GlStateManager.viewport(0, 0, this.minecraft.width, this.minecraft.height);
        this.setupClearColor(var2);
        GlStateManager.clear(16640);
        this.minecraft.profiler.swap("camera");
        this.setupCamera(var2, var1);
        Camera.setup(this.minecraft.player, this.minecraft.options.perspective == 2);
        this.minecraft.profiler.swap("frustum");
        Frustum.getInstance();
        this.minecraft.profiler.swap("culling");
        FrustumCuller var8 = new FrustumCuller();
        Entity var9 = this.minecraft.getCamera();
        double var10 = var9.prevX + (var9.x - var9.prevX) * var2;
        double var12 = var9.prevY + (var9.y - var9.prevY) * var2;
        double var14 = var9.prevZ + (var9.z - var9.prevZ) * var2;
        var8.prepare(var10, var12, var14);
        if (this.minecraft.options.viewDistance >= 4) {
            this.setupFog(-1, var2);
            this.minecraft.profiler.swap("sky");
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective(this.getFov(var2, true), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * 2.0F);
            GlStateManager.matrixMode(5888);
            var5.renderSky(var2, var1);
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective(
                this.getFov(var2, true), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * MathHelper.SQRT_TWO
            );
            GlStateManager.matrixMode(5888);
        }

        this.setupFog(0, var2);
        GlStateManager.shadeModel(7425);
        if (var9.y + var9.getEyeHeight() < 128.0) {
            this.renderClouds(var5, var2, var1);
        }

        this.minecraft.profiler.swap("prepareterrain");
        this.setupFog(0, var2);
        this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
        Lighting.turnOff();
        this.minecraft.profiler.swap("terrain_setup");
        var5.setupRender(var9, var2, var8, this.frameId++, this.minecraft.player.isSpectator());
        if (var1 == 0 || var1 == 2) {
            this.minecraft.profiler.swap("updatechunks");
            this.minecraft.worldRenderer.compileChunksUntil(var3);
        }

        this.minecraft.profiler.swap("terrain");
        GlStateManager.matrixMode(5888);
        GlStateManager.pushMatrix();
        GlStateManager.disableAlphaTest();
        var5.render(BlockLayer.SOLID, var2, var1, var9);
        GlStateManager.enableAlphaTest();
        var5.render(BlockLayer.CUTOUT_MIPPED, var2, var1, var9);
        this.minecraft.getTextureManager().get(TextureAtlas.BLOCKS_LOCATION).pushFilter(false, false);
        var5.render(BlockLayer.CUTOUT, var2, var1, var9);
        this.minecraft.getTextureManager().get(TextureAtlas.BLOCKS_LOCATION).popFilter();
        GlStateManager.shadeModel(7424);
        GlStateManager.alphaFunc(516, 0.1F);
        if (!this.debugCamera) {
            GlStateManager.matrixMode(5888);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            Lighting.turnOn();
            this.minecraft.profiler.swap("entities");
            var5.renderEntities(var9, var8, var2);
            Lighting.turnOff();
            this.disableLightMap();
            GlStateManager.matrixMode(5888);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            if (this.minecraft.crosshairTarget != null && var9.isSubmergedIn(Material.WATER) && var7) {
                PlayerEntity var16 = (PlayerEntity)var9;
                GlStateManager.disableAlphaTest();
                this.minecraft.profiler.swap("outline");
                var5.renderBlockOutline(var16, this.minecraft.crosshairTarget, 0, var2);
                GlStateManager.enableAlphaTest();
            }
        }

        GlStateManager.matrixMode(5888);
        GlStateManager.popMatrix();
        if (var7 && this.minecraft.crosshairTarget != null && !var9.isSubmergedIn(Material.WATER)) {
            PlayerEntity var17 = (PlayerEntity)var9;
            GlStateManager.disableAlphaTest();
            this.minecraft.profiler.swap("outline");
            var5.renderBlockOutline(var17, this.minecraft.crosshairTarget, 0, var2);
            GlStateManager.enableAlphaTest();
        }

        this.minecraft.profiler.swap("destroyProgress");
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 1, 1, 0);
        this.minecraft.getTextureManager().get(TextureAtlas.BLOCKS_LOCATION).pushFilter(false, false);
        var5.renderMiningProgress(Tesselator.getInstance(), Tesselator.getInstance().getBuffer(), var9, var2);
        this.minecraft.getTextureManager().get(TextureAtlas.BLOCKS_LOCATION).popFilter();
        GlStateManager.disableBlend();
        if (!this.debugCamera) {
            this.enableLightMap();
            this.minecraft.profiler.swap("litParticles");
            var6.renderLit(var9, var2);
            Lighting.turnOff();
            this.setupFog(0, var2);
            this.minecraft.profiler.swap("particles");
            var6.render(var9, var2);
            this.disableLightMap();
        }

        GlStateManager.depthMask(false);
        GlStateManager.enableCull();
        this.minecraft.profiler.swap("weather");
        this.renderSnowAndRain(var2);
        GlStateManager.depthMask(true);
        var5.renderWorldBorder(var9, var2);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.alphaFunc(516, 0.1F);
        this.setupFog(0, var2);
        GlStateManager.enableBlend();
        GlStateManager.depthMask(false);
        this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
        GlStateManager.shadeModel(7425);
        if (this.minecraft.options.fancyGraphics) {
            this.minecraft.profiler.swap("translucent");
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            var5.render(BlockLayer.TRANSLUCENT, var2, var1, var9);
            GlStateManager.disableBlend();
        } else {
            this.minecraft.profiler.swap("translucent");
            var5.render(BlockLayer.TRANSLUCENT, var2, var1, var9);
        }

        GlStateManager.shadeModel(7424);
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.disableFog();
        if (var9.y + var9.getEyeHeight() >= 128.0) {
            this.minecraft.profiler.swap("aboveClouds");
            this.renderClouds(var5, var2, var1);
        }

        this.minecraft.profiler.swap("hand");
        if (this.newCamPitch) {
            GlStateManager.clear(256);
            this.renderItemInHand(var2, var1);
            this.renderAxisIndicators(var2);
        }
    }

    private void renderClouds(WorldRenderer var1, float var2, int var3) {
        if (this.minecraft.options.renderClouds()) {
            this.minecraft.profiler.swap("clouds");
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective(this.getFov(var2, true), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * 4.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.pushMatrix();
            this.setupFog(0, var2);
            var1.renderClouds(var2, var3);
            GlStateManager.disableFog();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective(
                this.getFov(var2, true), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * MathHelper.SQRT_TWO
            );
            GlStateManager.matrixMode(5888);
        }
    }

    private void tickRain() {
        float var1 = this.minecraft.world.getRain(1.0F);
        if (!this.minecraft.options.fancyGraphics) {
            var1 /= 2.0F;
        }

        if (var1 != 0.0F) {
            this.random.setSeed(this.ticks * 312987231L);
            Entity var2 = this.minecraft.getCamera();
            ClientWorld var3 = this.minecraft.world;
            BlockPos var4 = new BlockPos(var2);
            byte var5 = 10;
            double var6 = 0.0;
            double var8 = 0.0;
            double var10 = 0.0;
            int var12 = 0;
            int var13 = (int)(100.0F * var1 * var1);
            if (this.minecraft.options.particles == 1) {
                var13 >>= 1;
            } else if (this.minecraft.options.particles == 2) {
                var13 = 0;
            }

            for (int var14 = 0; var14 < var13; var14++) {
                BlockPos var15 = var3.getPrecipitationHeight(
                    var4.add(this.random.nextInt(var5) - this.random.nextInt(var5), 0, this.random.nextInt(var5) - this.random.nextInt(var5))
                );
                Biome var16 = var3.getBiome(var15);
                BlockPos var17 = var15.down();
                Block var18 = var3.getBlockState(var17).getBlock();
                if (var15.getY() <= var4.getY() + var5 && var15.getY() >= var4.getY() - var5 && var16.isRainy() && var16.getTemperature(var15) >= 0.15F) {
                    float var19 = this.random.nextFloat();
                    float var20 = this.random.nextFloat();
                    if (var18.getMaterial() == Material.LAVA) {
                        this.minecraft
                            .world
                            .addParticle(
                                ParticleType.SMOKE_NORMAL, var15.getX() + var19, var15.getY() + 0.1F - var18.getMinY(), var15.getZ() + var20, 0.0, 0.0, 0.0
                            );
                    } else if (var18.getMaterial() != Material.AIR) {
                        var18.updateShape(var3, var17);
                        if (this.random.nextInt(++var12) == 0) {
                            var6 = var17.getX() + var19;
                            var8 = var17.getY() + 0.1F + var18.getMaxY() - 1.0;
                            var10 = var17.getZ() + var20;
                        }

                        this.minecraft
                            .world
                            .addParticle(
                                ParticleType.WATER_DROP, var17.getX() + var19, var17.getY() + 0.1F + var18.getMaxY(), var17.getZ() + var20, 0.0, 0.0, 0.0
                            );
                    }
                }
            }

            if (var12 > 0 && this.random.nextInt(3) < this.weatherSoundAttempts++) {
                this.weatherSoundAttempts = 0;
                if (var8 > var4.getY() + 1 && var3.getPrecipitationHeight(var4).getY() > MathHelper.floor(var4.getY())) {
                    this.minecraft.world.playSound(var6, var8, var10, "ambient.weather.rain", 0.1F, 0.5F, false);
                } else {
                    this.minecraft.world.playSound(var6, var8, var10, "ambient.weather.rain", 0.2F, 1.0F, false);
                }
            }
        }
    }

    protected void renderSnowAndRain(float var1) {
        float var2 = this.minecraft.world.getRain(var1);
        if (!(var2 <= 0.0F)) {
            this.enableLightMap();
            Entity var3 = this.minecraft.getCamera();
            ClientWorld var4 = this.minecraft.world;
            int var5 = MathHelper.floor(var3.x);
            int var6 = MathHelper.floor(var3.y);
            int var7 = MathHelper.floor(var3.z);
            Tesselator var8 = Tesselator.getInstance();
            BufferBuilder var9 = var8.getBuffer();
            GlStateManager.disableCull();
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            GlStateManager.alphaFunc(516, 0.1F);
            double var10 = var3.prevX + (var3.x - var3.prevX) * var1;
            double var12 = var3.prevY + (var3.y - var3.prevY) * var1;
            double var14 = var3.prevZ + (var3.z - var3.prevZ) * var1;
            int var16 = MathHelper.floor(var12);
            byte var17 = 5;
            if (this.minecraft.options.fancyGraphics) {
                var17 = 10;
            }

            byte var18 = -1;
            float var19 = this.ticks + var1;
            if (this.minecraft.options.fancyGraphics) {
                var17 = 10;
            }

            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);

            for (int var20 = var7 - var17; var20 <= var7 + var17; var20++) {
                for (int var21 = var5 - var17; var21 <= var5 + var17; var21++) {
                    int var22 = (var20 - var7 + 16) * 32 + var21 - var5 + 16;
                    float var23 = this.rainSizeX[var22] * 0.5F;
                    float var24 = this.rainSizeZ[var22] * 0.5F;
                    BlockPos var25 = new BlockPos(var21, 0, var20);
                    Biome var26 = var4.getBiome(var25);
                    if (var26.isRainy() || var26.isSnowy()) {
                        int var27 = var4.getPrecipitationHeight(var25).getY();
                        int var28 = var6 - var17;
                        int var29 = var6 + var17;
                        if (var28 < var27) {
                            var28 = var27;
                        }

                        if (var29 < var27) {
                            var29 = var27;
                        }

                        float var30 = 1.0F;
                        int var31 = var27;
                        if (var31 < var16) {
                            var31 = var16;
                        }

                        if (var28 != var29) {
                            this.random.setSeed(var21 * var21 * 3121 + var21 * 45238971 ^ var20 * var20 * 418711 + var20 * 13761);
                            float var32 = var26.getTemperature(new BlockPos(var21, var28, var20));
                            if (var4.getBiomeSource().adjustTemperatureForHeight(var32, var27) >= 0.15F) {
                                if (var18 != 0) {
                                    if (var18 >= 0) {
                                        var8.end();
                                    }

                                    var18 = 0;
                                    this.minecraft.getTextureManager().bind(RAIN_TEXTURE_LOCATION);
                                    var9.begin();
                                }

                                float var33 = ((this.ticks + var21 * var21 * 3121 + var21 * 45238971 + var20 * var20 * 418711 + var20 * 13761 & 31) + var1)
                                    / 32.0F
                                    * (3.0F + this.random.nextFloat());
                                double var34 = var21 + 0.5F - var3.x;
                                double var36 = var20 + 0.5F - var3.z;
                                float var38 = MathHelper.sqrt(var34 * var34 + var36 * var36) / var17;
                                float var39 = 1.0F;
                                var9.brightness(var4.getLightColor(new BlockPos(var21, var31, var20), 0));
                                var9.color(var39, var39, var39, ((1.0F - var38 * var38) * 0.5F + 0.5F) * var2);
                                var9.offset(-var10 * 1.0, -var12 * 1.0, -var14 * 1.0);
                                var9.vertex(var21 - var23 + 0.5, var28, var20 - var24 + 0.5, 0.0F * var30, var28 * var30 / 4.0F + var33 * var30);
                                var9.vertex(var21 + var23 + 0.5, var28, var20 + var24 + 0.5, 1.0F * var30, var28 * var30 / 4.0F + var33 * var30);
                                var9.vertex(var21 + var23 + 0.5, var29, var20 + var24 + 0.5, 1.0F * var30, var29 * var30 / 4.0F + var33 * var30);
                                var9.vertex(var21 - var23 + 0.5, var29, var20 - var24 + 0.5, 0.0F * var30, var29 * var30 / 4.0F + var33 * var30);
                                var9.offset(0.0, 0.0, 0.0);
                            } else {
                                if (var18 != 1) {
                                    if (var18 >= 0) {
                                        var8.end();
                                    }

                                    var18 = 1;
                                    this.minecraft.getTextureManager().bind(SNOW_TEXTURE_LOCATION);
                                    var9.begin();
                                }

                                float var42 = ((this.ticks & 511) + var1) / 512.0F;
                                float var43 = this.random.nextFloat() + var19 * 0.01F * (float)this.random.nextGaussian();
                                float var35 = this.random.nextFloat() + var19 * (float)this.random.nextGaussian() * 0.001F;
                                double var44 = var21 + 0.5F - var3.x;
                                double var45 = var20 + 0.5F - var3.z;
                                float var40 = MathHelper.sqrt(var44 * var44 + var45 * var45) / var17;
                                float var41 = 1.0F;
                                var9.brightness((var4.getLightColor(new BlockPos(var21, var31, var20), 0) * 3 + 15728880) / 4);
                                var9.color(var41, var41, var41, ((1.0F - var40 * var40) * 0.3F + 0.5F) * var2);
                                var9.offset(-var10 * 1.0, -var12 * 1.0, -var14 * 1.0);
                                var9.vertex(var21 - var23 + 0.5, var28, var20 - var24 + 0.5, 0.0F * var30 + var43, var28 * var30 / 4.0F + var42 * var30 + var35);
                                var9.vertex(var21 + var23 + 0.5, var28, var20 + var24 + 0.5, 1.0F * var30 + var43, var28 * var30 / 4.0F + var42 * var30 + var35);
                                var9.vertex(var21 + var23 + 0.5, var29, var20 + var24 + 0.5, 1.0F * var30 + var43, var29 * var30 / 4.0F + var42 * var30 + var35);
                                var9.vertex(var21 - var23 + 0.5, var29, var20 - var24 + 0.5, 0.0F * var30 + var43, var29 * var30 / 4.0F + var42 * var30 + var35);
                                var9.offset(0.0, 0.0, 0.0);
                            }
                        }
                    }
                }
            }

            if (var18 >= 0) {
                var8.end();
            }

            GlStateManager.enableCull();
            GlStateManager.disableBlend();
            GlStateManager.alphaFunc(516, 0.1F);
            this.disableLightMap();
        }
    }

    public void setupGuiState() {
        Window var1 = new Window(this.minecraft, this.minecraft.width, this.minecraft.height);
        GlStateManager.clear(256);
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0, var1.getScaledWidth(), var1.getScaledHeight(), 0.0, 1000.0, 3000.0);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        GlStateManager.translatef(0.0F, 0.0F, -2000.0F);
    }

    private void setupClearColor(float var1) {
        ClientWorld var2 = this.minecraft.world;
        Entity var3 = this.minecraft.getCamera();
        float var4 = 0.25F + 0.75F * this.minecraft.options.viewDistance / 32.0F;
        var4 = 1.0F - (float)Math.pow(var4, 0.25);
        Vec3d var5 = var2.getSkyColor(this.minecraft.getCamera(), var1);
        float var6 = (float)var5.x;
        float var7 = (float)var5.y;
        float var8 = (float)var5.z;
        Vec3d var9 = var2.getFogColor(var1);
        this.fogRed = (float)var9.x;
        this.fogGreen = (float)var9.y;
        this.fogBlue = (float)var9.z;
        if (this.minecraft.options.viewDistance >= 4) {
            double var10 = -1.0;
            Vec3d var12 = MathHelper.sin(var2.getSunAngle(var1)) > 0.0F ? new Vec3d(var10, 0.0, 0.0) : new Vec3d(1.0, 0.0, 0.0);
            float var13 = (float)var3.getRotationVec(var1).dot(var12);
            if (var13 < 0.0F) {
                var13 = 0.0F;
            }

            if (var13 > 0.0F) {
                float[] var14 = var2.dimension.getSunriseColor(var2.getTimeOfDay(var1), var1);
                if (var14 != null) {
                    var13 *= var14[3];
                    this.fogRed = this.fogRed * (1.0F - var13) + var14[0] * var13;
                    this.fogGreen = this.fogGreen * (1.0F - var13) + var14[1] * var13;
                    this.fogBlue = this.fogBlue * (1.0F - var13) + var14[2] * var13;
                }
            }
        }

        this.fogRed = this.fogRed + (var6 - this.fogRed) * var4;
        this.fogGreen = this.fogGreen + (var7 - this.fogGreen) * var4;
        this.fogBlue = this.fogBlue + (var8 - this.fogBlue) * var4;
        float var20 = var2.getRain(var1);
        if (var20 > 0.0F) {
            float var11 = 1.0F - var20 * 0.5F;
            float var22 = 1.0F - var20 * 0.4F;
            this.fogRed *= var11;
            this.fogGreen *= var11;
            this.fogBlue *= var22;
        }

        float var21 = var2.getThunder(var1);
        if (var21 > 0.0F) {
            float var23 = 1.0F - var21 * 0.5F;
            this.fogRed *= var23;
            this.fogGreen *= var23;
            this.fogBlue *= var23;
        }

        Block var24 = Camera.getBlockInside(this.minecraft.world, var3, var1);
        if (this.thiccFog) {
            Vec3d var26 = var2.getCloudColor(var1);
            this.fogRed = (float)var26.x;
            this.fogGreen = (float)var26.y;
            this.fogBlue = (float)var26.z;
        } else if (var24.getMaterial() == Material.WATER) {
            float var27 = EnchantmentHelper.getRespirationLevel(var3) * 0.2F;
            if (var3 instanceof LivingEntity && ((LivingEntity)var3).hasStatusEffect(StatusEffect.WATER_BREATHING)) {
                var27 = var27 * 0.3F + 0.6F;
            }

            this.fogRed = 0.02F + var27;
            this.fogGreen = 0.02F + var27;
            this.fogBlue = 0.2F + var27;
        } else if (var24.getMaterial() == Material.LAVA) {
            this.fogRed = 0.6F;
            this.fogGreen = 0.1F;
            this.fogBlue = 0.0F;
        }

        float var28 = this.lastFogBrightness + (this.fogBrightness - this.lastFogBrightness) * var1;
        this.fogRed *= var28;
        this.fogGreen *= var28;
        this.fogBlue *= var28;
        double var29 = (var3.prevY + (var3.y - var3.prevY) * var1) * var2.dimension.getFogSize();
        if (var3 instanceof LivingEntity && ((LivingEntity)var3).hasStatusEffect(StatusEffect.BLINDNESS)) {
            int var16 = ((LivingEntity)var3).getEffectInstance(StatusEffect.BLINDNESS).getDuration();
            if (var16 < 20) {
                var29 *= 1.0F - var16 / 20.0F;
            } else {
                var29 = 0.0;
            }
        }

        if (var29 < 1.0) {
            if (var29 < 0.0) {
                var29 = 0.0;
            }

            var29 *= var29;
            this.fogRed = (float)(this.fogRed * var29);
            this.fogGreen = (float)(this.fogGreen * var29);
            this.fogBlue = (float)(this.fogBlue * var29);
        }

        if (this.skyDarkness > 0.0F) {
            float var31 = this.lastSkyDarkness + (this.skyDarkness - this.lastSkyDarkness) * var1;
            this.fogRed = this.fogRed * (1.0F - var31) + this.fogRed * 0.7F * var31;
            this.fogGreen = this.fogGreen * (1.0F - var31) + this.fogGreen * 0.6F * var31;
            this.fogBlue = this.fogBlue * (1.0F - var31) + this.fogBlue * 0.6F * var31;
        }

        if (var3 instanceof LivingEntity && ((LivingEntity)var3).hasStatusEffect(StatusEffect.NIGHTVISION)) {
            float var32 = this.getNightVisionScale((LivingEntity)var3, var1);
            float var17 = 1.0F / this.fogRed;
            if (var17 > 1.0F / this.fogGreen) {
                var17 = 1.0F / this.fogGreen;
            }

            if (var17 > 1.0F / this.fogBlue) {
                var17 = 1.0F / this.fogBlue;
            }

            this.fogRed = this.fogRed * (1.0F - var32) + this.fogRed * var17 * var32;
            this.fogGreen = this.fogGreen * (1.0F - var32) + this.fogGreen * var17 * var32;
            this.fogBlue = this.fogBlue * (1.0F - var32) + this.fogBlue * var17 * var32;
        }

        if (this.minecraft.options.anaglyph) {
            float var33 = (this.fogRed * 30.0F + this.fogGreen * 59.0F + this.fogBlue * 11.0F) / 100.0F;
            float var34 = (this.fogRed * 30.0F + this.fogGreen * 70.0F) / 100.0F;
            float var18 = (this.fogRed * 30.0F + this.fogBlue * 70.0F) / 100.0F;
            this.fogRed = var33;
            this.fogGreen = var34;
            this.fogBlue = var18;
        }

        GlStateManager.clearColor(this.fogRed, this.fogGreen, this.fogBlue, 0.0F);
    }

    private void setupFog(int var1, float var2) {
        Entity var3 = this.minecraft.getCamera();
        boolean var4 = false;
        if (var3 instanceof PlayerEntity) {
            var4 = ((PlayerEntity)var3).abilities.creativeMode;
        }

        GL11.glFog(2918, this.updateColorBuffer(this.fogRed, this.fogGreen, this.fogBlue, 1.0F));
        GL11.glNormal3f(0.0F, -1.0F, 0.0F);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        Block var5 = Camera.getBlockInside(this.minecraft.world, var3, var2);
        if (var3 instanceof LivingEntity && ((LivingEntity)var3).hasStatusEffect(StatusEffect.BLINDNESS)) {
            float var9 = 5.0F;
            int var7 = ((LivingEntity)var3).getEffectInstance(StatusEffect.BLINDNESS).getDuration();
            if (var7 < 20) {
                var9 = 5.0F + (this.renderDistance - 5.0F) * (1.0F - var7 / 20.0F);
            }

            GlStateManager.fogMode(9729);
            if (var1 == -1) {
                GlStateManager.fogStart(0.0F);
                GlStateManager.fogEnd(var9 * 0.8F);
            } else {
                GlStateManager.fogStart(var9 * 0.25F);
                GlStateManager.fogEnd(var9);
            }

            if (GLContext.getCapabilities().GL_NV_fog_distance) {
                GL11.glFogi(34138, 34139);
            }
        } else if (this.thiccFog) {
            GlStateManager.fogMode(2048);
            GlStateManager.fogDensity(0.1F);
        } else if (var5.getMaterial() == Material.WATER) {
            GlStateManager.fogMode(2048);
            if (var3 instanceof LivingEntity && ((LivingEntity)var3).hasStatusEffect(StatusEffect.WATER_BREATHING)) {
                GlStateManager.fogDensity(0.01F);
            } else {
                GlStateManager.fogDensity(0.1F - EnchantmentHelper.getRespirationLevel(var3) * 0.03F);
            }
        } else if (var5.getMaterial() == Material.LAVA) {
            GlStateManager.fogMode(2048);
            GlStateManager.fogDensity(2.0F);
        } else {
            float var6 = this.renderDistance;
            GlStateManager.fogMode(9729);
            if (var1 == -1) {
                GlStateManager.fogStart(0.0F);
                GlStateManager.fogEnd(var6);
            } else {
                GlStateManager.fogStart(var6 * 0.75F);
                GlStateManager.fogEnd(var6);
            }

            if (GLContext.getCapabilities().GL_NV_fog_distance) {
                GL11.glFogi(34138, 34139);
            }

            if (this.minecraft.world.dimension.isFogThick((int)var3.x, (int)var3.z)) {
                GlStateManager.fogStart(var6 * 0.05F);
                GlStateManager.fogEnd(Math.min(var6, 192.0F) * 0.5F);
            }
        }

        GlStateManager.enableColorMaterial();
        GlStateManager.enableFog();
        GlStateManager.colorMaterial(1028, 4608);
    }

    private FloatBuffer updateColorBuffer(float var1, float var2, float var3, float var4) {
        ((Buffer)this.colorBuffer).clear();
        this.colorBuffer.put(var1).put(var2).put(var3).put(var4);
        ((Buffer)this.colorBuffer).flip();
        return this.colorBuffer;
    }

    public MapRenderer getMapRenderer() {
        return this.mapRenderer;
    }
}

