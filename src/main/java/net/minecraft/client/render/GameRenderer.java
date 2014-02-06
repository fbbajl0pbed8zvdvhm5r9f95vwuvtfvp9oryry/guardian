package net.minecraft.client.render;

import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleManager;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.entity.particle.RainSplashParticle;
import net.minecraft.client.entity.particle.SmokeParticle;
import net.minecraft.client.gui.BossBar;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.shaders.ProgramManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.client.util.SmoothUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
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
    private float renderDistance;
    public final ItemInHandRenderer itemInHandRenderer;
    private final MapRenderer mapRenderer;
    private int ticks;
    private Entity targetEntity;
    private SmoothUtil smoothUtilMouseX = new SmoothUtil();
    private SmoothUtil smoothUtilMouseY = new SmoothUtil();
    private SmoothUtil f_49954986 = new SmoothUtil();
    private SmoothUtil f_45824848 = new SmoothUtil();
    private SmoothUtil f_09739681 = new SmoothUtil();
    private SmoothUtil f_60257034 = new SmoothUtil();
    private float oldCamPos = 4.0F;
    private float newCamPos = 4.0F;
    private float oldCamPitch;
    private float newCamPitch;
    private float oldCamYaw;
    private float newCamYaw;
    private float totalMouseDX;
    private float totalMouseDY;
    private float smoothMouseDX;
    private float smoothMouseDY;
    private float lastTickDelta;
    private float oldFov;
    private float newFov;
    private float oldCamRoll;
    private float newCamRoll;
    private final DynamicTexture lightmapTexture;
    private final int[] lightMapPixels;
    private final Identifier lightMapTextureLocation;
    private float movementFovMultiplier;
    private float lastFov;
    private float fov;
    private float skyDarkness;
    private float lastSkyDarkness;
    private boolean thiccFog;
    private final ResourceManager resourceManager;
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
    private double zoom = 1.0;
    private double zoomX;
    private double zoomY;
    private long lastActiveTime = Minecraft.getTime();
    private long lastWorldRenderTime;
    private boolean lightMapDirty;
    float lightMapFlicker;
    float lightMapFlickerTotal;
    float lightMapFlicker2;
    float lightMapFlickerTotal2;
    private Random random = new Random();
    private int weatherSoundAttempts;
    float[] rainSizeX;
    float[] rainSizeZ;
    FloatBuffer colorBuffer = MemoryTracker.createFloatBuffer(16);
    float fogRed;
    float fogGreen;
    float fogBlue;
    private float lastFogBrightness;
    private float fogBrightness;
    public int hasNausea;

    public GameRenderer(Minecraft var1, ResourceManager var2) {
        this.minecraft = var1;
        this.resourceManager = var2;
        this.mapRenderer = new MapRenderer(var1.getTextureManager());
        this.itemInHandRenderer = new ItemInHandRenderer(var1);
        this.lightmapTexture = new DynamicTexture(16, 16);
        this.lightMapTextureLocation = var1.getTextureManager().register("lightMap", this.lightmapTexture);
        this.lightMapPixels = this.lightmapTexture.getPixels();
        this.shaderEffect = null;
    }

    public boolean hasShader() {
        return GLX.usePostProcess && this.shaderEffect != null;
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
        this.newCamPitch = this.oldCamPitch;
        this.newCamYaw = this.oldCamYaw;
        this.newFov = this.oldFov;
        this.newCamRoll = this.oldCamRoll;
        if (this.minecraft.options.smoothCamera) {
            float var1 = this.minecraft.options.mouseSensitivity * 0.6F + 0.2F;
            float var2 = var1 * var1 * var1 * 8.0F;
            this.smoothMouseDX = this.smoothUtilMouseX.smooth(this.totalMouseDX, 0.05F * var2);
            this.smoothMouseDY = this.smoothUtilMouseY.smooth(this.totalMouseDY, 0.05F * var2);
            this.lastTickDelta = 0.0F;
            this.totalMouseDX = 0.0F;
            this.totalMouseDY = 0.0F;
        }

        if (this.minecraft.getCamera() == null) {
            this.minecraft.setCamera(this.minecraft.player);
        }

        float var4 = this.minecraft.world.getBrightness(new BlockPos(this.minecraft.getCamera()));
        float var5 = this.minecraft.options.viewDistance / 16.0F;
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
                    .getEntities(var2, var2.getShape().expanded(var8.x * var3, var8.y * var3, var8.z * var3).grown(var11, var11, var11));
                double var13 = var5;

                for (int var15 = 0; var15 < var12.size(); var15++) {
                    Entity var16 = (Entity)var12.get(var15);
                    if (var16.hasCollision()) {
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
                }

                if (this.targetEntity != null && (var13 < var5 || this.minecraft.crosshairTarget == null)) {
                    this.minecraft.crosshairTarget = new HitResult(this.targetEntity, var10);
                    if (this.targetEntity instanceof LivingEntity || this.targetEntity instanceof ItemFrameEntity) {
                        this.minecraft.targetEntity = this.targetEntity;
                    }
                }
            }
        }
    }

    private void tickFov() {
        if (this.minecraft.getCamera() instanceof ClientPlayerEntity) {
            ClientPlayerEntity var1 = (ClientPlayerEntity)this.minecraft.getCamera();
            this.fov = var1.getFovModifier();
        } else {
            this.fov = 1.0F;
        }

        this.lastFov = this.movementFovMultiplier;
        this.movementFovMultiplier = this.movementFovMultiplier + (this.fov - this.movementFovMultiplier) * 0.5F;
        if (this.movementFovMultiplier > 1.5F) {
            this.movementFovMultiplier = 1.5F;
        }

        if (this.movementFovMultiplier < 0.1F) {
            this.movementFovMultiplier = 0.1F;
        }
    }

    private float getFov(float var1, boolean var2) {
        if (this.hasNausea > 0) {
            return 90.0F;
        }

        Entity var3 = this.minecraft.getCamera();
        float var4 = 70.0F;
        if (var2) {
            var4 += this.minecraft.options.fov * 40.0F;
            var4 *= this.lastFov + (this.movementFovMultiplier - this.lastFov) * var1;
        }

        if (var3 instanceof LivingEntity && ((LivingEntity)var3).getHealth() <= 0.0F) {
            float var5 = ((LivingEntity)var3).deathTicks + var1;
            var4 /= (1.0F - 500.0F / (var5 + 500.0F)) * 2.0F + 1.0F;
        }

        Block var7 = Camera.getBlockInside(this.minecraft.world, var3, var1);
        if (var7.getMaterial() == Material.WATER) {
            var4 = var4 * 60.0F / 70.0F;
        }

        return var4 + this.newFov + (this.oldFov - this.newFov) * var1;
    }

    private void applyHurtCam(float var1) {
        if (this.minecraft.getCamera() instanceof LivingEntity) {
            LivingEntity var2 = (LivingEntity)this.minecraft.getCamera();
            float var3 = var2.damagedTimer - var1;
            if (var2.getHealth() <= 0.0F) {
                float var4 = var2.deathTicks + var1;
                GL11.glRotatef(40.0F - 8000.0F / (var4 + 200.0F), 0.0F, 0.0F, 1.0F);
            }

            if (var3 < 0.0F) {
                return;
            }

            var3 /= var2.damagedTime;
            var3 = MathHelper.sin(var3 * var3 * var3 * var3 * (float) Math.PI);
            float var7 = var2.damagedSwingDir;
            GL11.glRotatef(-var7, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var3 * 14.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(var7, 0.0F, 1.0F, 0.0F);
        }
    }

    private void applyViewBobbing(float var1) {
        if (this.minecraft.getCamera() instanceof PlayerEntity) {
            PlayerEntity var2 = (PlayerEntity)this.minecraft.getCamera();
            float var3 = var2.walkDistance - var2.lastWalkDistance;
            float var4 = -(var2.walkDistance + var3 * var1);
            float var5 = var2.lastBob + (var2.bob - var2.lastBob) * var1;
            float var6 = var2.lastTilt + (var2.tilt - var2.lastTilt) * var1;
            GL11.glTranslatef(MathHelper.sin(var4 * (float) Math.PI) * var5 * 0.5F, -Math.abs(MathHelper.cos(var4 * (float) Math.PI) * var5), 0.0F);
            GL11.glRotatef(MathHelper.sin(var4 * (float) Math.PI) * var5 * 3.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(Math.abs(MathHelper.cos(var4 * (float) Math.PI - 0.2F) * var5) * 5.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var6, 1.0F, 0.0F, 0.0F);
        }
    }

    private void transformCamera(float var1) {
        Entity var2 = this.minecraft.getCamera();
        float var3 = var2.getEyeHeight();
        double var4 = var2.lastX + (var2.x - var2.lastX) * var1;
        double var6 = var2.lastY + (var2.y - var2.lastY) * var1 + var3;
        double var8 = var2.lastZ + (var2.z - var2.lastZ) * var1;
        GL11.glRotatef(this.newCamRoll + (this.oldCamRoll - this.newCamRoll) * var1, 0.0F, 0.0F, 1.0F);
        if (var2 instanceof LivingEntity && ((LivingEntity)var2).isSleeping()) {
            var3 = (float)(var3 + 1.0);
            GL11.glTranslatef(0.0F, 0.3F, 0.0F);
            if (!this.minecraft.options.debugCamera) {
                BlockPos var30 = new BlockPos(var2);
                Block var11 = this.minecraft.world.getBlock(var30);
                if (var11 == Blocks.BED) {
                    int var33 = this.minecraft.world.getBlockMetadata(var30);
                    int var35 = var33 & 3;
                    GL11.glRotatef(var35 * 90, 0.0F, 1.0F, 0.0F);
                }

                GL11.glRotatef(var2.lastYaw + (var2.yaw - var2.lastYaw) * var1 + 180.0F, 0.0F, -1.0F, 0.0F);
                GL11.glRotatef(var2.lastPitch + (var2.pitch - var2.lastPitch) * var1, -1.0F, 0.0F, 0.0F);
            }
        } else if (this.minecraft.options.perspective > 0) {
            double var10 = this.newCamPos + (this.oldCamPos - this.newCamPos) * var1;
            if (this.minecraft.options.debugCamera) {
                float var12 = this.newCamPitch + (this.oldCamPitch - this.newCamPitch) * var1;
                float var13 = this.newCamYaw + (this.oldCamYaw - this.newCamYaw) * var1;
                GL11.glTranslatef(0.0F, 0.0F, (float)(-var10));
                GL11.glRotatef(var13, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(var12, 0.0F, 1.0F, 0.0F);
            } else {
                float var32 = var2.yaw;
                float var34 = var2.pitch;
                if (this.minecraft.options.perspective == 2) {
                    var34 += 180.0F;
                }

                double var14 = -MathHelper.sin(var32 / 180.0F * (float) Math.PI) * MathHelper.cos(var34 / 180.0F * (float) Math.PI) * var10;
                double var16 = MathHelper.cos(var32 / 180.0F * (float) Math.PI) * MathHelper.cos(var34 / 180.0F * (float) Math.PI) * var10;
                double var18 = -MathHelper.sin(var34 / 180.0F * (float) Math.PI) * var10;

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
                    GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                GL11.glRotatef(var2.pitch - var34, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(var2.yaw - var32, 0.0F, 1.0F, 0.0F);
                GL11.glTranslatef(0.0F, 0.0F, (float)(-var10));
                GL11.glRotatef(var32 - var2.yaw, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var34 - var2.pitch, 1.0F, 0.0F, 0.0F);
            }
        } else {
            GL11.glTranslatef(0.0F, 0.0F, -0.1F);
        }

        if (!this.minecraft.options.debugCamera) {
            GL11.glRotatef(var2.lastPitch + (var2.pitch - var2.lastPitch) * var1, 1.0F, 0.0F, 0.0F);
            if (var2 instanceof AnimalEntity) {
                AnimalEntity var31 = (AnimalEntity)var2;
                GL11.glRotatef(var31.lastHeadYaw + (var31.headYaw - var31.lastHeadYaw) * var1 + 180.0F, 0.0F, 1.0F, 0.0F);
            } else {
                GL11.glRotatef(var2.lastYaw + (var2.yaw - var2.lastYaw) * var1 + 180.0F, 0.0F, 1.0F, 0.0F);
            }
        }

        GL11.glTranslatef(0.0F, -var3, 0.0F);
        var4 = var2.lastX + (var2.x - var2.lastX) * var1;
        var6 = var2.lastY + (var2.y - var2.lastY) * var1 + var3;
        var8 = var2.lastZ + (var2.z - var2.lastZ) * var1;
        this.thiccFog = this.minecraft.worldRenderer.hasThiccFog(var4, var6, var8, var1);
    }

    private void setupCamera(float var1, int var2) {
        this.renderDistance = this.minecraft.options.viewDistance * 16;
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        float var3 = 0.07F;
        if (this.minecraft.options.anaglyph) {
            GL11.glTranslatef(-(var2 * 2 - 1) * var3, 0.0F, 0.0F);
        }

        if (this.zoom != 1.0) {
            GL11.glTranslatef((float)this.zoomX, (float)(-this.zoomY), 0.0F);
            GL11.glScaled(this.zoom, this.zoom, 1.0);
        }

        Project.gluPerspective(this.getFov(var1, true), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * 2.0F);
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        if (this.minecraft.options.anaglyph) {
            GL11.glTranslatef((var2 * 2 - 1) * 0.1F, 0.0F, 0.0F);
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
            GL11.glRotatef((this.ticks + var1) * var5, 0.0F, 1.0F, 1.0F);
            GL11.glScalef(1.0F / var6, 1.0F, 1.0F);
            GL11.glRotatef(-(this.ticks + var1) * var5, 0.0F, 1.0F, 1.0F);
        }

        this.transformCamera(var1);
        if (this.hasNausea > 0) {
            int var7 = this.hasNausea - 1;
            if (var7 == 1) {
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var7 == 2) {
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var7 == 3) {
                GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var7 == 4) {
                GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var7 == 5) {
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            }
        }
    }

    private void renderItemInHand(float var1, int var2) {
        if (this.hasNausea <= 0) {
            GL11.glMatrixMode(5889);
            GL11.glLoadIdentity();
            float var3 = 0.07F;
            if (this.minecraft.options.anaglyph) {
                GL11.glTranslatef(-(var2 * 2 - 1) * var3, 0.0F, 0.0F);
            }

            if (this.zoom != 1.0) {
                GL11.glTranslatef((float)this.zoomX, (float)(-this.zoomY), 0.0F);
                GL11.glScaled(this.zoom, this.zoom, 1.0);
            }

            Project.gluPerspective(this.getFov(var1, false), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * 2.0F);
            GL11.glMatrixMode(5888);
            GL11.glLoadIdentity();
            if (this.minecraft.options.anaglyph) {
                GL11.glTranslatef((var2 * 2 - 1) * 0.1F, 0.0F, 0.0F);
            }

            GL11.glPushMatrix();
            this.applyHurtCam(var1);
            if (this.minecraft.options.viewBobbing) {
                this.applyViewBobbing(var1);
            }

            boolean var4 = this.minecraft.getCamera() instanceof LivingEntity && ((LivingEntity)this.minecraft.getCamera()).isSleeping();
            if (this.minecraft.options.perspective == 0 && !var4 && !this.minecraft.options.hideGui && !this.minecraft.interactionManager.hidesGui()) {
                this.enableLightMap(var1);
                this.itemInHandRenderer.renderHand(var1);
                this.disableLightMap(var1);
            }

            GL11.glPopMatrix();
            if (this.minecraft.options.perspective == 0 && !var4) {
                this.itemInHandRenderer.renderScreenEffects(var1);
                this.applyHurtCam(var1);
            }

            if (this.minecraft.options.viewBobbing) {
                this.applyViewBobbing(var1);
            }
        }
    }

    public void disableLightMap(double var1) {
        GLX.activeTexture(GLX.GL_TEXTURE1);
        GL11.glDisable(3553);
        GLX.activeTexture(GLX.GL_TEXTURE0);
    }

    public void enableLightMap(double var1) {
        GLX.activeTexture(GLX.GL_TEXTURE1);
        GL11.glMatrixMode(5890);
        GL11.glLoadIdentity();
        float var3 = 0.00390625F;
        GL11.glScalef(var3, var3, var3);
        GL11.glTranslatef(8.0F, 8.0F, 8.0F);
        GL11.glMatrixMode(5888);
        this.minecraft.getTextureManager().bind(this.lightMapTextureLocation);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glTexParameteri(3553, 10242, 10496);
        GL11.glTexParameteri(3553, 10243, 10496);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(3553);
        GLX.activeTexture(GLX.GL_TEXTURE0);
    }

    private void tickLightMap() {
        this.lightMapFlickerTotal = (float)(this.lightMapFlickerTotal + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.lightMapFlickerTotal2 = (float)(this.lightMapFlickerTotal2 + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.lightMapFlickerTotal = (float)(this.lightMapFlickerTotal * 0.9);
        this.lightMapFlickerTotal2 = (float)(this.lightMapFlickerTotal2 * 0.9);
        this.lightMapFlicker = this.lightMapFlicker + (this.lightMapFlickerTotal - this.lightMapFlicker) * 1.0F;
        this.lightMapFlicker2 = this.lightMapFlicker2 + (this.lightMapFlickerTotal2 - this.lightMapFlicker2) * 1.0F;
        this.lightMapDirty = true;
    }

    private void updateLightMap(float var1) {
        ClientWorld var2 = this.minecraft.world;
        if (var2 != null) {
            for (int var3 = 0; var3 < 256; var3++) {
                float var4 = var2.calculateAmbientLight(1.0F) * 0.95F + 0.05F;
                float var5 = var2.dimension.getBrightnessTable()[var3 / 16] * var4;
                float var6 = var2.dimension.getBrightnessTable()[var3 % 16] * (this.lightMapFlicker * 0.1F + 1.5F);
                if (var2.getLightningCooldown() > 0) {
                    var5 = var2.dimension.getBrightnessTable()[var3 / 16];
                }

                float var7 = var5 * (var2.calculateAmbientLight(1.0F) * 0.65F + 0.35F);
                float var8 = var5 * (var2.calculateAmbientLight(1.0F) * 0.65F + 0.35F);
                float var9 = var5;
                float var10 = var6;
                float var11 = var6 * ((var6 * 0.6F + 0.4F) * 0.6F + 0.4F);
                float var12 = var6 * (var6 * var6 * 0.6F + 0.4F);
                float var13 = var7 + var10;
                float var14 = var8 + var11;
                float var15 = var9 + var12;
                var13 = var13 * 0.96F + 0.03F;
                var14 = var14 * 0.96F + 0.03F;
                var15 = var15 * 0.96F + 0.03F;
                if (this.skyDarkness > 0.0F) {
                    float var16 = this.lastSkyDarkness + (this.skyDarkness - this.lastSkyDarkness) * var1;
                    var13 = var13 * (1.0F - var16) + var13 * 0.7F * var16;
                    var14 = var14 * (1.0F - var16) + var14 * 0.6F * var16;
                    var15 = var15 * (1.0F - var16) + var15 * 0.6F * var16;
                }

                if (var2.dimension.getId() == 1) {
                    var13 = 0.22F + var10 * 0.75F;
                    var14 = 0.28F + var11 * 0.75F;
                    var15 = 0.25F + var12 * 0.75F;
                }

                if (this.minecraft.player.hasStatusEffect(StatusEffect.NIGHTVISION)) {
                    float var33 = this.getNightVisionScale(this.minecraft.player, var1);
                    float var17 = 1.0F / var13;
                    if (var17 > 1.0F / var14) {
                        var17 = 1.0F / var14;
                    }

                    if (var17 > 1.0F / var15) {
                        var17 = 1.0F / var15;
                    }

                    var13 = var13 * (1.0F - var33) + var13 * var17 * var33;
                    var14 = var14 * (1.0F - var33) + var14 * var17 * var33;
                    var15 = var15 * (1.0F - var33) + var15 * var17 * var33;
                }

                if (var13 > 1.0F) {
                    var13 = 1.0F;
                }

                if (var14 > 1.0F) {
                    var14 = 1.0F;
                }

                if (var15 > 1.0F) {
                    var15 = 1.0F;
                }

                float var34 = this.minecraft.options.gamma;
                float var35 = 1.0F - var13;
                float var18 = 1.0F - var14;
                float var19 = 1.0F - var15;
                var35 = 1.0F - var35 * var35 * var35 * var35;
                var18 = 1.0F - var18 * var18 * var18 * var18;
                var19 = 1.0F - var19 * var19 * var19 * var19;
                var13 = var13 * (1.0F - var34) + var35 * var34;
                var14 = var14 * (1.0F - var34) + var18 * var34;
                var15 = var15 * (1.0F - var34) + var19 * var34;
                var13 = var13 * 0.96F + 0.03F;
                var14 = var14 * 0.96F + 0.03F;
                var15 = var15 * 0.96F + 0.03F;
                if (var13 > 1.0F) {
                    var13 = 1.0F;
                }

                if (var14 > 1.0F) {
                    var14 = 1.0F;
                }

                if (var15 > 1.0F) {
                    var15 = 1.0F;
                }

                if (var13 < 0.0F) {
                    var13 = 0.0F;
                }

                if (var14 < 0.0F) {
                    var14 = 0.0F;
                }

                if (var15 < 0.0F) {
                    var15 = 0.0F;
                }

                short var20 = 255;
                int var21 = (int)(var13 * 255.0F);
                int var22 = (int)(var14 * 255.0F);
                int var23 = (int)(var15 * 255.0F);
                this.lightMapPixels[var3] = var20 << 24 | var21 << 16 | var22 << 8 | var23;
            }

            this.lightmapTexture.upload();
            this.lightMapDirty = false;
        }
    }

    private float getNightVisionScale(PlayerEntity var1, float var2) {
        int var3 = var1.getEffectInstance(StatusEffect.NIGHTVISION).getDuration();
        return var3 > 200 ? 1.0F : 0.7F + MathHelper.sin((var3 - var2) * (float) Math.PI * 0.2F) * 0.3F;
    }

    public void render(float var1) {
        this.minecraft.profiler.push("lightTex");
        if (this.lightMapDirty) {
            this.updateLightMap(var1);
        }

        this.minecraft.profiler.pop();
        boolean var2 = Display.isActive();
        if (!var2 && this.minecraft.options.pauseOnUnfocus && (!this.minecraft.options.touchscreen || !Mouse.isButtonDown(1))) {
            if (Minecraft.getTime() - this.lastActiveTime > 500L) {
                this.minecraft.pauseGame();
            }
        } else {
            this.lastActiveTime = Minecraft.getTime();
        }

        this.minecraft.profiler.push("mouse");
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
                if (this.minecraft.isFramerateValid()) {
                    this.renderWorld(var1, this.lastWorldRenderTime + 1000000000 / var20);
                } else {
                    this.renderWorld(var1, 0L);
                }

                if (GLX.usePostProcess) {
                    this.minecraft.worldRenderer.renderEntityOutlines();
                    if (this.shaderEffect != null && this.shadersEnabled) {
                        GL11.glMatrixMode(5890);
                        GL11.glPushMatrix();
                        GL11.glLoadIdentity();
                        this.shaderEffect.process(var1);
                        GL11.glPopMatrix();
                    }

                    this.minecraft.getRenderTarget().bindWrite(true);
                }

                this.lastWorldRenderTime = System.nanoTime();
                this.minecraft.profiler.swap("gui");
                if (!this.minecraft.options.hideGui || this.minecraft.screen != null) {
                    GL11.glAlphaFunc(516, 0.1F);
                    this.minecraft.gui.render(var1);
                }

                this.minecraft.profiler.pop();
            } else {
                GL11.glViewport(0, 0, this.minecraft.width, this.minecraft.height);
                GL11.glMatrixMode(5889);
                GL11.glLoadIdentity();
                GL11.glMatrixMode(5888);
                GL11.glLoadIdentity();
                this.setupGuiState();
                this.lastWorldRenderTime = System.nanoTime();
            }

            if (this.minecraft.screen != null) {
                GL11.glClear(256);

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

    public void renderWorld(float var1, long var2) {
        this.minecraft.profiler.push("lightTex");
        if (this.lightMapDirty) {
            this.updateLightMap(var1);
        }

        GL11.glEnable(2884);
        GL11.glEnable(2929);
        GL11.glEnable(3008);
        GL11.glAlphaFunc(516, 0.5F);
        if (this.minecraft.getCamera() == null) {
            this.minecraft.setCamera(this.minecraft.player);
        }

        this.minecraft.profiler.swap("pick");
        this.pick(var1);
        Entity var4 = this.minecraft.getCamera();
        WorldRenderer var5 = this.minecraft.worldRenderer;
        ParticleManager var6 = this.minecraft.particleManager;
        double var7 = var4.prevX + (var4.x - var4.prevX) * var1;
        double var9 = var4.prevY + (var4.y - var4.prevY) * var1;
        double var11 = var4.prevZ + (var4.z - var4.prevZ) * var1;
        boolean var13 = var4 instanceof PlayerEntity && !this.minecraft.options.hideGui;
        if (var13 && !((PlayerEntity)var4).abilities.canModifyWorld) {
            ItemStack var14 = ((PlayerEntity)var4).getItemInHand();
            if (this.minecraft.crosshairTarget != null && this.minecraft.crosshairTarget.type == HitResult__Type.BLOCK) {
                BlockPos var15 = this.minecraft.crosshairTarget.getPos();
                Block var16 = this.minecraft.world.getBlock(var15);
                if (this.minecraft.interactionManager.getGameMode() == WorldSettings__GameMode.SPECTATOR) {
                    var13 = var16.hasBlockEntity() && this.minecraft.world.getBlockEntity(var15) instanceof Inventory;
                } else {
                    var13 = var14 != null && (var14.hasMineBlockOverride(var16) || var14.hasPlaceOnBlockOverride(var16));
                }
            }
        }

        this.minecraft.profiler.swap("center");

        for (int var18 = 0; var18 < 2; var18++) {
            if (this.minecraft.options.anaglyph) {
                anaglyphFilter = var18;
                if (anaglyphFilter == 0) {
                    GL11.glColorMask(false, true, true, false);
                } else {
                    GL11.glColorMask(true, false, false, false);
                }
            }

            this.minecraft.profiler.swap("clear");
            GL11.glViewport(0, 0, this.minecraft.width, this.minecraft.height);
            this.setupClearColor(var1);
            GL11.glClear(16640);
            GL11.glEnable(2884);
            this.minecraft.profiler.swap("camera");
            this.setupCamera(var1, var18);
            Camera.setup(this.minecraft.player, this.minecraft.options.perspective == 2);
            this.minecraft.profiler.swap("frustrum");
            Frustum.getInstance();
            if (this.minecraft.options.viewDistance >= 4) {
                this.setupFog(-1, var1);
                this.minecraft.profiler.swap("sky");
                var5.renderSky(var1);
            }

            GL11.glEnable(2912);
            this.setupFog(1, var1);
            if (this.minecraft.options.ambientOcclusion != 0) {
                GL11.glShadeModel(7425);
            }

            this.minecraft.profiler.swap("culling");
            FrustumCuller var19 = new FrustumCuller();
            var19.prepare(var7, var9, var11);
            this.minecraft.worldRenderer.cullChunks(var19, var1);
            if (var18 == 0) {
                this.minecraft.profiler.swap("updatechunks");

                while (!this.minecraft.worldRenderer.compileChunks(var4, false) && var2 != 0L) {
                    long var20 = var2 - System.nanoTime();
                    if (var20 < 0L || var20 > 1000000000L) {
                        break;
                    }
                }
            }

            if (var4.y < 128.0) {
                this.renderClouds(var5, var1);
            }

            this.minecraft.profiler.swap("prepareterrain");
            this.setupFog(0, var1);
            GL11.glEnable(2912);
            this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
            Lighting.turnOff();
            this.minecraft.profiler.swap("terrain");
            GL11.glMatrixMode(5888);
            GL11.glPushMatrix();
            GL11.glDisable(3008);
            var5.render(var4, BlockLayer.SOLID, var1);
            GL11.glEnable(3008);
            var5.render(var4, BlockLayer.CUTOUT_MIPPED, var1);
            this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
            TextureUtil.m_23274534(false, false, 1.0F);
            var5.render(var4, BlockLayer.CUTOUT, var1);
            this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
            TextureUtil.resetTextureFilter();
            GL11.glShadeModel(7424);
            GL11.glAlphaFunc(516, 0.1F);
            if (this.hasNausea == 0) {
                GL11.glMatrixMode(5888);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                Lighting.turnOn();
                this.minecraft.profiler.swap("entities");
                var5.renderEntities(var4, var19, var1);
                Lighting.turnOff();
                this.disableLightMap(var1);
                GL11.glMatrixMode(5888);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                if (this.minecraft.crosshairTarget != null && var4.isSubmergedIn(Material.WATER) && var13) {
                    PlayerEntity var21 = (PlayerEntity)var4;
                    GL11.glDisable(3008);
                    this.minecraft.profiler.swap("outline");
                    var5.renderBlockOutline(var21, this.minecraft.crosshairTarget, 0, var1);
                    GL11.glEnable(3008);
                }
            }

            GL11.glMatrixMode(5888);
            GL11.glPopMatrix();
            if (this.zoom == 1.0 && var13 && this.minecraft.crosshairTarget != null && !var4.isSubmergedIn(Material.WATER)) {
                PlayerEntity var22 = (PlayerEntity)var4;
                GL11.glDisable(3008);
                this.minecraft.profiler.swap("outline");
                var5.renderBlockOutline(var22, this.minecraft.crosshairTarget, 0, var1);
                GL11.glEnable(3008);
            }

            this.minecraft.profiler.swap("destroyProgress");
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(770, 1, 1, 0);
            var5.renderMiningProgress(Tesselator.INSTANCE, var4, var1);
            GL11.glDisable(3042);
            if (this.hasNausea == 0) {
                this.enableLightMap(var1);
                this.minecraft.profiler.swap("litParticles");
                var6.renderLit(var4, var1);
                Lighting.turnOff();
                this.setupFog(0, var1);
                this.minecraft.profiler.swap("particles");
                var6.render(var4, var1);
                this.disableLightMap(var1);
            }

            GL11.glDepthMask(false);
            GL11.glEnable(2884);
            this.minecraft.profiler.swap("weather");
            this.renderSnowAndRain(var1);
            GL11.glDepthMask(true);
            GL11.glDisable(3042);
            GL11.glEnable(2884);
            GLX.blendFuncSeparate(770, 771, 1, 0);
            GL11.glAlphaFunc(516, 0.1F);
            this.setupFog(0, var1);
            GL11.glEnable(3042);
            GL11.glDepthMask(false);
            this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
            if (this.minecraft.options.fancyGraphics) {
                this.minecraft.profiler.swap("water");
                if (this.minecraft.options.ambientOcclusion != 0) {
                    GL11.glShadeModel(7425);
                }

                GL11.glEnable(3042);
                GLX.blendFuncSeparate(770, 771, 1, 0);
                if (this.minecraft.options.anaglyph) {
                    if (anaglyphFilter == 0) {
                        GL11.glColorMask(false, true, true, true);
                    } else {
                        GL11.glColorMask(true, false, false, true);
                    }

                    var5.render(var4, BlockLayer.TRANSLUCENT, var1);
                } else {
                    var5.render(var4, BlockLayer.TRANSLUCENT, var1);
                }

                GL11.glDisable(3042);
                GL11.glShadeModel(7424);
            } else {
                this.minecraft.profiler.swap("water");
                var5.render(var4, BlockLayer.TRANSLUCENT, var1);
            }

            GL11.glDepthMask(true);
            GL11.glEnable(2884);
            GL11.glDisable(3042);
            GL11.glDisable(2912);
            if (var4.y >= 128.0) {
                this.minecraft.profiler.swap("aboveClouds");
                this.renderClouds(var5, var1);
            }

            this.minecraft.profiler.swap("hand");
            if (this.zoom == 1.0) {
                GL11.glClear(256);
                this.renderItemInHand(var1, var18);
                if (this.minecraft.options.debugEnabled && !this.minecraft.options.hideGui) {
                    GL11.glEnable(3042);
                    GLX.blendFuncSeparate(770, 771, 1, 0);
                    GL11.glLineWidth(1.0F);
                    GL11.glDisable(3553);
                    GL11.glDepthMask(false);
                    GL11.glPushMatrix();
                    GL11.glMatrixMode(5888);
                    GL11.glLoadIdentity();
                    this.transformCamera(var1);
                    GL11.glTranslatef(0.0F, var4.getEyeHeight(), 0.0F);
                    WorldRenderer.renderOutline(new Box(0.0, 0.0, 0.0, 0.005, 1.0E-4, 1.0E-4), -65536);
                    WorldRenderer.renderOutline(new Box(0.0, 0.0, 0.0, 1.0E-4, 0.0033, 1.0E-4), -16711936);
                    WorldRenderer.renderOutline(new Box(0.0, 0.0, 0.0, 1.0E-4, 1.0E-4, 0.005), -16776961);
                    GL11.glPopMatrix();
                    GL11.glDepthMask(true);
                    GL11.glEnable(3553);
                    GL11.glDisable(3042);
                }
            }

            if (!this.minecraft.options.anaglyph) {
                this.minecraft.profiler.pop();
                return;
            }
        }

        GL11.glColorMask(true, true, true, false);
        this.minecraft.profiler.pop();
    }

    private void renderClouds(WorldRenderer var1, float var2) {
        if (this.minecraft.options.renderClouds()) {
            this.minecraft.profiler.swap("clouds");
            GL11.glPushMatrix();
            this.setupFog(0, var2);
            GL11.glEnable(2912);
            var1.renderClouds(var2);
            GL11.glDisable(2912);
            this.setupFog(1, var2);
            GL11.glPopMatrix();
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
                Block var17 = var3.getBlock(var15.down());
                if (var15.getY() <= var4.getY() + var5 && var15.getY() >= var4.getY() - var5 && var16.isRainy() && var16.getTemperature(var15) >= 0.15F) {
                    float var18 = this.random.nextFloat();
                    float var19 = this.random.nextFloat();
                    if (var17.getMaterial() == Material.LAVA) {
                        this.minecraft
                            .particleManager
                            .add(new SmokeParticle(var3, var15.getX() + var18, var15.getY() + 0.1F - var17.getMinY(), var15.getZ() + var19, 0.0, 0.0, 0.0));
                    } else if (var17.getMaterial() != Material.AIR) {
                        if (this.random.nextInt(++var12) == 0) {
                            var6 = var15.getX() + var18;
                            var8 = var15.getY() + 0.1F - var17.getMinY();
                            var10 = var15.getZ() + var19;
                        }

                        this.minecraft
                            .particleManager
                            .add(new RainSplashParticle(var3, var15.getX() + var18, var15.getY() + 0.1F - var17.getMinY(), var15.getZ() + var19));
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
            this.enableLightMap(var1);
            if (this.rainSizeX == null) {
                this.rainSizeX = new float[1024];
                this.rainSizeZ = new float[1024];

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

            Entity var42 = this.minecraft.getCamera();
            ClientWorld var43 = this.minecraft.world;
            int var44 = MathHelper.floor(var42.x);
            int var45 = MathHelper.floor(var42.y);
            int var46 = MathHelper.floor(var42.z);
            Tesselator var8 = Tesselator.INSTANCE;
            GL11.glDisable(2884);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GL11.glEnable(3042);
            GLX.blendFuncSeparate(770, 771, 1, 0);
            GL11.glAlphaFunc(516, 0.1F);
            double var9 = var42.prevX + (var42.x - var42.prevX) * var1;
            double var11 = var42.prevY + (var42.y - var42.prevY) * var1;
            double var13 = var42.prevZ + (var42.z - var42.prevZ) * var1;
            int var15 = MathHelper.floor(var11);
            byte var16 = 5;
            if (this.minecraft.options.fancyGraphics) {
                var16 = 10;
            }

            boolean var17 = false;
            byte var18 = -1;
            float var19 = this.ticks + var1;
            if (this.minecraft.options.fancyGraphics) {
                var16 = 10;
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            var17 = false;

            for (int var20 = var46 - var16; var20 <= var46 + var16; var20++) {
                for (int var21 = var44 - var16; var21 <= var44 + var16; var21++) {
                    int var22 = (var20 - var46 + 16) * 32 + var21 - var44 + 16;
                    float var23 = this.rainSizeX[var22] * 0.5F;
                    float var24 = this.rainSizeZ[var22] * 0.5F;
                    BlockPos var25 = new BlockPos(var21, 0, var20);
                    Biome var26 = var43.getBiome(var25);
                    if (var26.isRainy() || var26.isSnowy()) {
                        int var27 = var43.getPrecipitationHeight(var25).getY();
                        int var28 = var45 - var16;
                        int var29 = var45 + var16;
                        if (var28 < var27) {
                            var28 = var27;
                        }

                        if (var29 < var27) {
                            var29 = var27;
                        }

                        float var30 = 1.0F;
                        int var31 = var27;
                        if (var31 < var15) {
                            var31 = var15;
                        }

                        if (var28 != var29) {
                            this.random.setSeed(var21 * var21 * 3121 + var21 * 45238971 ^ var20 * var20 * 418711 + var20 * 13761);
                            float var32 = var26.getTemperature(new BlockPos(var21, var28, var20));
                            if (var43.getBiomeSource().adjustTemperatureForHeight(var32, var27) >= 0.15F) {
                                if (var18 != 0) {
                                    if (var18 >= 0) {
                                        var8.end();
                                    }

                                    var18 = 0;
                                    this.minecraft.getTextureManager().bind(RAIN_TEXTURE_LOCATION);
                                    var8.begin();
                                }

                                float var33 = ((this.ticks + var21 * var21 * 3121 + var21 * 45238971 + var20 * var20 * 418711 + var20 * 13761 & 31) + var1)
                                    / 32.0F
                                    * (3.0F + this.random.nextFloat());
                                double var34 = var21 + 0.5F - var42.x;
                                double var36 = var20 + 0.5F - var42.z;
                                float var38 = MathHelper.sqrt(var34 * var34 + var36 * var36) / var16;
                                float var39 = 1.0F;
                                var8.brightness(var43.getLightColor(new BlockPos(var21, var31, var20), 0));
                                var8.color(var39, var39, var39, ((1.0F - var38 * var38) * 0.5F + 0.5F) * var2);
                                var8.offset(-var9 * 1.0, -var11 * 1.0, -var13 * 1.0);
                                var8.vertex(var21 - var23 + 0.5, var28, var20 - var24 + 0.5, 0.0F * var30, var28 * var30 / 4.0F + var33 * var30);
                                var8.vertex(var21 + var23 + 0.5, var28, var20 + var24 + 0.5, 1.0F * var30, var28 * var30 / 4.0F + var33 * var30);
                                var8.vertex(var21 + var23 + 0.5, var29, var20 + var24 + 0.5, 1.0F * var30, var29 * var30 / 4.0F + var33 * var30);
                                var8.vertex(var21 - var23 + 0.5, var29, var20 - var24 + 0.5, 0.0F * var30, var29 * var30 / 4.0F + var33 * var30);
                                var8.offset(0.0, 0.0, 0.0);
                            } else {
                                if (var18 != 1) {
                                    if (var18 >= 0) {
                                        var8.end();
                                    }

                                    var18 = 1;
                                    this.minecraft.getTextureManager().bind(SNOW_TEXTURE_LOCATION);
                                    var8.begin();
                                }

                                float var48 = ((this.ticks & 511) + var1) / 512.0F;
                                float var49 = this.random.nextFloat() + var19 * 0.01F * (float)this.random.nextGaussian();
                                float var35 = this.random.nextFloat() + var19 * (float)this.random.nextGaussian() * 0.001F;
                                double var50 = var21 + 0.5F - var42.x;
                                double var51 = var20 + 0.5F - var42.z;
                                float var40 = MathHelper.sqrt(var50 * var50 + var51 * var51) / var16;
                                float var41 = 1.0F;
                                var8.brightness((var43.getLightColor(new BlockPos(var21, var31, var20), 0) * 3 + 15728880) / 4);
                                var8.color(var41, var41, var41, ((1.0F - var40 * var40) * 0.3F + 0.5F) * var2);
                                var8.offset(-var9 * 1.0, -var11 * 1.0, -var13 * 1.0);
                                var8.vertex(var21 - var23 + 0.5, var28, var20 - var24 + 0.5, 0.0F * var30 + var49, var28 * var30 / 4.0F + var48 * var30 + var35);
                                var8.vertex(var21 + var23 + 0.5, var28, var20 + var24 + 0.5, 1.0F * var30 + var49, var28 * var30 / 4.0F + var48 * var30 + var35);
                                var8.vertex(var21 + var23 + 0.5, var29, var20 + var24 + 0.5, 1.0F * var30 + var49, var29 * var30 / 4.0F + var48 * var30 + var35);
                                var8.vertex(var21 - var23 + 0.5, var29, var20 - var24 + 0.5, 0.0F * var30 + var49, var29 * var30 / 4.0F + var48 * var30 + var35);
                                var8.offset(0.0, 0.0, 0.0);
                            }
                        }
                    }
                }
            }

            if (var18 >= 0) {
                var8.end();
            }

            GL11.glEnable(2884);
            GL11.glDisable(3042);
            GL11.glAlphaFunc(516, 0.1F);
            this.disableLightMap(var1);
        }
    }

    public void setupGuiState() {
        Window var1 = new Window(this.minecraft, this.minecraft.width, this.minecraft.height);
        GL11.glClear(256);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, var1.getScaledWidth(), var1.getScaledHeight(), 0.0, 1000.0, 3000.0);
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
    }

    private void setupClearColor(float var1) {
        ClientWorld var2 = this.minecraft.world;
        Entity var3 = this.minecraft.getCamera();
        float var4 = 0.25F + 0.75F * this.minecraft.options.viewDistance / 16.0F;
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
            float var32 = this.getNightVisionScale(this.minecraft.player, var1);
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

        GL11.glClearColor(this.fogRed, this.fogGreen, this.fogBlue, 0.0F);
    }

    private void setupFog(int var1, float var2) {
        Entity var3 = this.minecraft.getCamera();
        boolean var4 = false;
        if (var3 instanceof PlayerEntity) {
            var4 = ((PlayerEntity)var3).abilities.creativeMode;
        }

        if (var1 == 999) {
            GL11.glFog(2918, this.updateColorBuffer(0.0F, 0.0F, 0.0F, 1.0F));
            GL11.glFogi(2917, 9729);
            GL11.glFogf(2915, 0.0F);
            GL11.glFogf(2916, 8.0F);
            if (GLContext.getCapabilities().GL_NV_fog_distance) {
                GL11.glFogi(34138, 34139);
            }

            GL11.glFogf(2915, 0.0F);
        } else {
            GL11.glFog(2918, this.updateColorBuffer(this.fogRed, this.fogGreen, this.fogBlue, 1.0F));
            GL11.glNormal3f(0.0F, -1.0F, 0.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            Block var5 = Camera.getBlockInside(this.minecraft.world, var3, var2);
            if (var3 instanceof LivingEntity && ((LivingEntity)var3).hasStatusEffect(StatusEffect.BLINDNESS)) {
                float var10 = 5.0F;
                int var12 = ((LivingEntity)var3).getEffectInstance(StatusEffect.BLINDNESS).getDuration();
                if (var12 < 20) {
                    var10 = 5.0F + (this.renderDistance - 5.0F) * (1.0F - var12 / 20.0F);
                }

                GL11.glFogi(2917, 9729);
                if (var1 < 0) {
                    GL11.glFogf(2915, 0.0F);
                    GL11.glFogf(2916, var10 * 0.8F);
                } else {
                    GL11.glFogf(2915, var10 * 0.25F);
                    GL11.glFogf(2916, var10);
                }

                if (GLContext.getCapabilities().GL_NV_fog_distance) {
                    GL11.glFogi(34138, 34139);
                }
            } else if (this.thiccFog) {
                GL11.glFogi(2917, 2048);
                GL11.glFogf(2914, 0.1F);
            } else if (var5.getMaterial() == Material.WATER) {
                GL11.glFogi(2917, 2048);
                if (var3 instanceof LivingEntity && ((LivingEntity)var3).hasStatusEffect(StatusEffect.WATER_BREATHING)) {
                    GL11.glFogf(2914, 0.05F);
                } else {
                    GL11.glFogf(2914, 0.1F - EnchantmentHelper.getRespirationLevel(var3) * 0.03F);
                }
            } else if (var5.getMaterial() == Material.LAVA) {
                GL11.glFogi(2917, 2048);
                GL11.glFogf(2914, 2.0F);
            } else {
                float var6 = this.renderDistance;
                if (this.minecraft.world.dimension.hasFog() && !var4) {
                    double var7 = ((var3.getLightLevel(var2) & 15728640) >> 20) / 16.0 + (var3.prevY + (var3.y - var3.prevY) * var2 + 4.0) / 32.0;
                    if (var7 < 1.0) {
                        if (var7 < 0.0) {
                            var7 = 0.0;
                        }

                        var7 *= var7;
                        float var9 = 100.0F * (float)var7;
                        if (var9 < 5.0F) {
                            var9 = 5.0F;
                        }

                        if (var6 > var9) {
                            var6 = var9;
                        }
                    }
                }

                GL11.glFogi(2917, 9729);
                if (var1 < 0) {
                    GL11.glFogf(2915, 0.0F);
                    GL11.glFogf(2916, var6);
                } else {
                    GL11.glFogf(2915, var6 * 0.75F);
                    GL11.glFogf(2916, var6);
                }

                if (GLContext.getCapabilities().GL_NV_fog_distance) {
                    GL11.glFogi(34138, 34139);
                }

                if (this.minecraft.world.dimension.isFogThick((int)var3.x, (int)var3.z)) {
                    GL11.glFogf(2915, var6 * 0.05F);
                    GL11.glFogf(2916, Math.min(var6, 192.0F) * 0.5F);
                }
            }

            GL11.glEnable(2903);
            GL11.glColorMaterial(1028, 4608);
        }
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

