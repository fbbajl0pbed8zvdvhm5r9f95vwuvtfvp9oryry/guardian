package net.minecraft.client.render;

import com.google.common.base.Predicates;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4779;
import net.minecraft.class_4780;
import net.minecraft.class_4781;
import net.minecraft.class_4782;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GlProgramManager;
import net.minecraft.client.gl.ShaderEffect;
import net.minecraft.client.gui.MapRenderer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.client.util.SmoothUtil;
import net.minecraft.client.util.Window;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloadListener;
import net.minecraft.util.Identifier;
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
import net.minecraft.world.GameMode;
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
    private static final Identifier RAIN_TEXTURE = new Identifier("textures/environment/rain.png");
    private static final Identifier SNOW_TEXTURE = new Identifier("textures/environment/snow.png");
    public static boolean anaglyphEnabled;
    /**
     * Set to 0 before enabling cyan filter and to 1 before enabling the red filter; otherwise unused.
     */
    public static int anaglyphFilter;
    private MinecraftClient client;
    private final ResourceManager resourceManager;
    private Random random = new Random();
    private float viewDistance;
    public final HeldItemRenderer firstPersonRenderer;
    private final MapRenderer mapRenderer;
    private int ticks;
    private Entity targetedEntity;
    private SmoothUtil cursorXSmoother = new SmoothUtil();
    private SmoothUtil cursorYSmoother = new SmoothUtil();
    private float thirdPersonDistance = 4.0F;
    private float lastThirdPersonDistance = 4.0F;
    /**
     * The {@code cursorDeltaX} and {@code cursorDeltaY} fields store the actual mouse movement without smoothing, and are only used when smooth camera is enabled.
     */
    private float cursorDeltaX;
    private float cursorDeltaY;
    private float smoothedCursorDeltaX;
    private float smoothedCursorDeltaY;
    private float lastTickDelta;
    private float movementFovMultiplier;
    private float lastMovementFovMultiplier;
    private float skyDarkness;
    private float lastSkyDarkness;
    private boolean thickFog;
    private boolean renderHand = true;
    private boolean blockOutlineEnabled = true;
    private long lastWindowFocusedTime = MinecraftClient.getTime();
    /**
     * Set to the current nano time before rendering the HUD or screen.
     */
    private long lastWorldRenderNanoTime;
    private final NativeImageBackedTexture lightmapTexture;
    private final int[] lightmapTexturePixels;
    private final Identifier lightmapTextureId;
    private boolean lightmapDirty;
    private float lightmapFlicker;
    /**
     * Always the same as {@link GameRenderer#lightmapFlicker}, probably unfinished or left-behind code.
     */
    private float lastLightmapFlicker;
    /**
     * Counts the number of ticks in which the condition for playing weather sounds failed and thereby increases its chance every time,
     * until after at most four attempts the sound is played and the counter reset.
     */
    private int weatherSoundAttempts;
    private float[] rainOffsetX = new float[1024];
    private float[] rainOffsetY = new float[1024];
    private FloatBuffer fogColorBuffer = GlAllocationUtils.allocateFloatBuffer(16);
    private float fogRed;
    private float fogGreen;
    private float fogBlue;
    private float prevFogColor;
    private float fogColor;
    private int panoramaDirection = 0;
    private boolean renderingPanorama = false;
    private double zoom = 1.0;
    private double zoomX;
    private double zoomY;
    private ShaderEffect shader;
    private static final Identifier[] SHADERS_LOCATIONS = new Identifier[]{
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
    public static final int SHADER_COUNT = SHADERS_LOCATIONS.length;
    private int forcedShaderIndex = SHADER_COUNT;
    private boolean shadersEnabled = false;
    private int frameCount = 0;

    public GameRenderer(MinecraftClient var1, ResourceManager var2) {
        this.client = var1;
        this.resourceManager = var2;
        this.firstPersonRenderer = var1.getHeldItemRenderer();
        this.mapRenderer = new MapRenderer(var1.getTextureManager());
        this.lightmapTexture = new NativeImageBackedTexture(16, 16);
        this.lightmapTextureId = var1.getTextureManager().registerDynamicTexture("lightMap", this.lightmapTexture);
        this.lightmapTexturePixels = this.lightmapTexture.getPixels();
        this.shader = null;

        for (int var3 = 0; var3 < 32; var3++) {
            for (int var4 = 0; var4 < 32; var4++) {
                float var5 = var4 - 16;
                float var6 = var3 - 16;
                float var7 = MathHelper.sqrt(var5 * var5 + var6 * var6);
                this.rainOffsetX[var3 << 5 | var4] = -var6 / var7;
                this.rainOffsetY[var3 << 5 | var4] = var5 / var7;
            }
        }
    }

    public boolean areShadersSupported() {
        return GLX.shadersSupported && this.shader != null;
    }

    public void disableShader() {
        if (this.shader != null) {
            this.shader.disable();
        }

        this.shader = null;
        this.forcedShaderIndex = SHADER_COUNT;
    }

    public void toggleShadersEnabled() {
        this.shadersEnabled = !this.shadersEnabled;
    }

    public void onCameraEntitySet(Entity var1) {
        if (GLX.shadersSupported) {
            if (this.shader != null) {
                this.shader.disable();
            }

            this.shader = null;
            if (var1 instanceof CreeperEntity) {
                this.loadShader(new Identifier("shaders/post/creeper.json"));
            } else if (var1 instanceof SpiderEntity) {
                this.loadShader(new Identifier("shaders/post/spider.json"));
            } else if (var1 instanceof EndermanEntity) {
                this.loadShader(new Identifier("shaders/post/invert.json"));
            }
        }
    }

    public void superSecretSettings() {
        if (GLX.shadersSupported) {
            if (this.client.getCameraEntity() instanceof PlayerEntity) {
                if (this.shader != null) {
                    this.shader.disable();
                }

                this.forcedShaderIndex = (this.forcedShaderIndex + 1) % (SHADERS_LOCATIONS.length + 1);
                if (this.forcedShaderIndex != SHADER_COUNT) {
                    this.loadShader(SHADERS_LOCATIONS[this.forcedShaderIndex]);
                } else {
                    this.shader = null;
                }
            }
        }
    }

    private void loadShader(Identifier var1) {
        try {
            this.shader = new ShaderEffect(this.client.getTextureManager(), this.resourceManager, this.client.getFramebuffer(), var1);
            this.shader.setupDimensions(this.client.width, this.client.height);
            this.shadersEnabled = true;
        } catch (IOException var3) {
            LOGGER.warn("Failed to load shader: " + var1, var3);
            this.forcedShaderIndex = SHADER_COUNT;
            this.shadersEnabled = false;
        } catch (JsonSyntaxException var4) {
            LOGGER.warn("Failed to load shader: " + var1, var4);
            this.forcedShaderIndex = SHADER_COUNT;
            this.shadersEnabled = false;
        }
    }

    @Override
    public void reload(ResourceManager var1) {
        if (this.shader != null) {
            this.shader.disable();
        }

        this.shader = null;
        if (this.forcedShaderIndex != SHADER_COUNT) {
            this.loadShader(SHADERS_LOCATIONS[this.forcedShaderIndex]);
        } else {
            this.onCameraEntitySet(this.client.getCameraEntity());
        }
    }

    public void tick() {
        if (GLX.shadersSupported && GlProgramManager.getInstance() == null) {
            GlProgramManager.newInstance();
        }

        this.updateMovementFovMultiplier();
        this.tickLightmap();
        this.prevFogColor = this.fogColor;
        this.lastThirdPersonDistance = this.thirdPersonDistance;
        if (this.client.options.smoothCameraEnabled) {
            float var1 = this.client.options.sensitivity * 0.6F + 0.2F;
            float var2 = var1 * var1 * var1 * 8.0F;
            this.smoothedCursorDeltaX = this.cursorXSmoother.smooth(this.cursorDeltaX, 0.05F * var2);
            this.smoothedCursorDeltaY = this.cursorYSmoother.smooth(this.cursorDeltaY, 0.05F * var2);
            this.lastTickDelta = 0.0F;
            this.cursorDeltaX = 0.0F;
            this.cursorDeltaY = 0.0F;
        } else {
            this.smoothedCursorDeltaX = 0.0F;
            this.smoothedCursorDeltaY = 0.0F;
            this.cursorXSmoother.clear();
            this.cursorYSmoother.clear();
        }

        if (this.client.getCameraEntity() == null) {
            this.client.setCameraEntity(this.client.player);
        }

        float var4 = this.client.world.getBrightness(new BlockPos(this.client.getCameraEntity()));
        float var5 = this.client.options.viewDistance / 32.0F;
        float var3 = var4 * (1.0F - var5) + var5;
        this.fogColor = this.fogColor + (var3 - this.fogColor) * 0.1F;
        this.ticks++;
        this.firstPersonRenderer.updateHeldItems();
        this.tickRainSplashing();
        this.lastSkyDarkness = this.skyDarkness;
        if (BossBar.darkenSky) {
            this.skyDarkness += 0.05F;
            if (this.skyDarkness > 1.0F) {
                this.skyDarkness = 1.0F;
            }

            BossBar.darkenSky = false;
        } else if (this.skyDarkness > 0.0F) {
            this.skyDarkness -= 0.0125F;
        }
    }

    public ShaderEffect getShader() {
        return this.shader;
    }

    public void onResized(int var1, int var2) {
        if (GLX.shadersSupported) {
            if (this.shader != null) {
                this.shader.setupDimensions(var1, var2);
            }

            this.client.worldRenderer.onResized(var1, var2);
        }
    }

    public void updateTargetedEntity(float var1) {
        Entity var2 = this.client.getCameraEntity();
        if (var2 != null) {
            if (this.client.world != null) {
                this.client.profiler.push("pick");
                this.client.targetedEntity = null;
                double var3 = this.client.interactionManager.getReachDistance();
                this.client.result = var2.rayTrace(var3, var1);
                double var5 = var3;
                Vec3d var7 = var2.getCameraPosVec(var1);
                if (this.client.interactionManager.hasExtendedReach()) {
                    var3 = 6.0;
                    var5 = 6.0;
                } else {
                    if (var5 > 3.0) {
                        var5 = 3.0;
                    }

                    var3 = var5;
                }

                if (this.client.result != null) {
                    var5 = this.client.result.pos.distanceTo(var7);
                }

                Vec3d var8 = var2.getRotationVector(var1);
                Vec3d var9 = var7.add(var8.x * var3, var8.y * var3, var8.z * var3);
                this.targetedEntity = null;
                Vec3d var10 = null;
                float var11 = 1.0F;
                List var12 = this.client
                    .world
                    .getEntitiesIn(
                        var2,
                        var2.getBoundingBox().stretch(var8.x * var3, var8.y * var3, var8.z * var3).expand(var11, var11, var11),
                        Predicates.and(EntityPredicate.EXCEPT_SPECTATOR, new class_4779(this))
                    );
                double var13 = var5;

                for (int var15 = 0; var15 < var12.size(); var15++) {
                    Entity var16 = (Entity)var12.get(var15);
                    float var17 = var16.getTargetingMargin();
                    Box var18 = var16.getBoundingBox().expand(var17, var17, var17);
                    BlockHitResult var19 = var18.method_585(var7, var9);
                    if (var18.contains(var7)) {
                        if (0.0 < var13 || var13 == 0.0) {
                            this.targetedEntity = var16;
                            var10 = var19 == null ? var7 : var19.pos;
                            var13 = 0.0;
                        }
                    } else if (var19 != null) {
                        double var20 = var7.distanceTo(var19.pos);
                        if (var20 < var13 || var13 == 0.0) {
                            if (var16 == var2.vehicle) {
                                if (var13 == 0.0) {
                                    this.targetedEntity = var16;
                                    var10 = var19.pos;
                                }
                            } else {
                                this.targetedEntity = var16;
                                var10 = var19.pos;
                                var13 = var20;
                            }
                        }
                    }
                }

                if (this.targetedEntity != null && (var13 < var5 || this.client.result == null)) {
                    this.client.result = new BlockHitResult(this.targetedEntity, var10);
                    if (this.targetedEntity instanceof LivingEntity || this.targetedEntity instanceof ItemFrameEntity) {
                        this.client.targetedEntity = this.targetedEntity;
                    }
                }

                this.client.profiler.pop();
            }
        }
    }

    private void updateMovementFovMultiplier() {
        float var1 = 1.0F;
        if (this.client.getCameraEntity() instanceof AbstractClientPlayerEntity) {
            AbstractClientPlayerEntity var2 = (AbstractClientPlayerEntity)this.client.getCameraEntity();
            var1 = var2.getSpeed();
        }

        this.lastMovementFovMultiplier = this.movementFovMultiplier;
        this.movementFovMultiplier = this.movementFovMultiplier + (var1 - this.movementFovMultiplier) * 0.5F;
        if (this.movementFovMultiplier > 1.5F) {
            this.movementFovMultiplier = 1.5F;
        }

        if (this.movementFovMultiplier < 0.1F) {
            this.movementFovMultiplier = 0.1F;
        }
    }

    private float getFov(float var1, boolean var2) {
        if (this.renderingPanorama) {
            return 90.0F;
        }

        Entity var3 = this.client.getCameraEntity();
        float var4 = 70.0F;
        if (var2) {
            var4 = this.client.options.fov;
            var4 *= this.lastMovementFovMultiplier + (this.movementFovMultiplier - this.lastMovementFovMultiplier) * var1;
        }

        if (var3 instanceof LivingEntity && ((LivingEntity)var3).getHealth() <= 0.0F) {
            float var5 = ((LivingEntity)var3).deathTime + var1;
            var4 /= (1.0F - 500.0F / (var5 + 500.0F)) * 2.0F + 1.0F;
        }

        Block var7 = Camera.getSubmergedBlock(this.client.world, var3, var1);
        if (var7.getMaterial() == Material.WATER) {
            var4 = var4 * 60.0F / 70.0F;
        }

        return var4;
    }

    private void bobViewWhenHurt(float var1) {
        if (this.client.getCameraEntity() instanceof LivingEntity) {
            LivingEntity var2 = (LivingEntity)this.client.getCameraEntity();
            float var3 = var2.hurtTime - var1;
            if (var2.getHealth() <= 0.0F) {
                float var4 = var2.deathTime + var1;
                GlStateManager.rotate(40.0F - 8000.0F / (var4 + 200.0F), 0.0F, 0.0F, 1.0F);
            }

            if (var3 < 0.0F) {
                return;
            }

            var3 /= var2.maxHurtTime;
            var3 = MathHelper.sin(var3 * var3 * var3 * var3 * (float) Math.PI);
            float var7 = var2.knockbackVelocity;
            GlStateManager.rotate(-var7, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate(-var3 * 14.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(var7, 0.0F, 1.0F, 0.0F);
        }
    }

    private void bobView(float var1) {
        if (this.client.getCameraEntity() instanceof PlayerEntity) {
            PlayerEntity var2 = (PlayerEntity)this.client.getCameraEntity();
            float var3 = var2.horizontalSpeed - var2.prevHorizontalSpeed;
            float var4 = -(var2.horizontalSpeed + var3 * var1);
            float var5 = var2.prevStrideDistance + (var2.strideDistance - var2.prevStrideDistance) * var1;
            float var6 = var2.field_6752 + (var2.field_6753 - var2.field_6752) * var1;
            GlStateManager.translate(MathHelper.sin(var4 * (float) Math.PI) * var5 * 0.5F, -Math.abs(MathHelper.cos(var4 * (float) Math.PI) * var5), 0.0F);
            GlStateManager.rotate(MathHelper.sin(var4 * (float) Math.PI) * var5 * 3.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotate(Math.abs(MathHelper.cos(var4 * (float) Math.PI - 0.2F) * var5) * 5.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(var6, 1.0F, 0.0F, 0.0F);
        }
    }

    private void transformCamera(float var1) {
        Entity var2 = this.client.getCameraEntity();
        float var3 = var2.getEyeHeight();
        double var4 = var2.prevX + (var2.x - var2.prevX) * var1;
        double var6 = var2.prevY + (var2.y - var2.prevY) * var1 + var3;
        double var8 = var2.prevZ + (var2.z - var2.prevZ) * var1;
        if (var2 instanceof LivingEntity && ((LivingEntity)var2).isSleeping()) {
            var3 = (float)(var3 + 1.0);
            GlStateManager.translate(0.0F, 0.3F, 0.0F);
            if (!this.client.options.field_955) {
                BlockPos var30 = new BlockPos(var2);
                BlockState var11 = this.client.world.getBlockState(var30);
                Block var32 = var11.getBlock();
                if (var32 == Blocks.BED) {
                    int var33 = ((Direction)var11.get(BedBlock.FACING)).getHorizontal();
                    GlStateManager.rotate(var33 * 90, 0.0F, 1.0F, 0.0F);
                }

                GlStateManager.rotate(var2.prevYaw + (var2.yaw - var2.prevYaw) * var1 + 180.0F, 0.0F, -1.0F, 0.0F);
                GlStateManager.rotate(var2.prevPitch + (var2.pitch - var2.prevPitch) * var1, -1.0F, 0.0F, 0.0F);
            }
        } else if (this.client.options.perspective > 0) {
            double var10 = this.lastThirdPersonDistance + (this.thirdPersonDistance - this.lastThirdPersonDistance) * var1;
            if (this.client.options.field_955) {
                GlStateManager.translate(0.0F, 0.0F, (float)(-var10));
            } else {
                float var12 = var2.yaw;
                float var13 = var2.pitch;
                if (this.client.options.perspective == 2) {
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
                    BlockHitResult var24 = this.client
                        .world
                        .rayTrace(
                            new Vec3d(var4 + var21, var6 + var22, var8 + var23),
                            new Vec3d(var4 - var14 + var21 + var23, var6 - var18 + var22, var8 - var16 + var23)
                        );
                    if (var24 != null) {
                        double var25 = var24.pos.distanceTo(new Vec3d(var4, var6, var8));
                        if (var25 < var10) {
                            var10 = var25;
                        }
                    }
                }

                if (this.client.options.perspective == 2) {
                    GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
                }

                GlStateManager.rotate(var2.pitch - var13, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(var2.yaw - var12, 0.0F, 1.0F, 0.0F);
                GlStateManager.translate(0.0F, 0.0F, (float)(-var10));
                GlStateManager.rotate(var12 - var2.yaw, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(var13 - var2.pitch, 1.0F, 0.0F, 0.0F);
            }
        } else {
            GlStateManager.translate(0.0F, 0.0F, -0.1F);
        }

        if (!this.client.options.field_955) {
            GlStateManager.rotate(var2.prevPitch + (var2.pitch - var2.prevPitch) * var1, 1.0F, 0.0F, 0.0F);
            if (var2 instanceof AnimalEntity) {
                AnimalEntity var31 = (AnimalEntity)var2;
                GlStateManager.rotate(var31.prevHeadYaw + (var31.headYaw - var31.prevHeadYaw) * var1 + 180.0F, 0.0F, 1.0F, 0.0F);
            } else {
                GlStateManager.rotate(var2.prevYaw + (var2.yaw - var2.prevYaw) * var1 + 180.0F, 0.0F, 1.0F, 0.0F);
            }
        }

        GlStateManager.translate(0.0F, -var3, 0.0F);
        var4 = var2.prevX + (var2.x - var2.prevX) * var1;
        var6 = var2.prevY + (var2.y - var2.prevY) * var1 + var3;
        var8 = var2.prevZ + (var2.z - var2.prevZ) * var1;
        this.thickFog = this.client.worldRenderer.hasThickFog(var4, var6, var8, var1);
    }

    private void setupCamera(float var1, int var2) {
        this.viewDistance = this.client.options.viewDistance * 16;
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        float var3 = 0.07F;
        if (this.client.options.anaglyph3d) {
            GlStateManager.translate(-(var2 * 2 - 1) * var3, 0.0F, 0.0F);
        }

        if (this.zoom != 1.0) {
            GlStateManager.translate((float)this.zoomX, (float)(-this.zoomY), 0.0F);
            GlStateManager.scale(this.zoom, this.zoom, 1.0);
        }

        Project.gluPerspective(this.getFov(var1, true), (float)this.client.width / this.client.height, 0.05F, this.viewDistance * MathHelper.SQUARE_ROOT_OF_TWO);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        if (this.client.options.anaglyph3d) {
            GlStateManager.translate((var2 * 2 - 1) * 0.1F, 0.0F, 0.0F);
        }

        this.bobViewWhenHurt(var1);
        if (this.client.options.bobView) {
            this.bobView(var1);
        }

        float var4 = this.client.player.lastTimeInPortal + (this.client.player.timeInPortal - this.client.player.lastTimeInPortal) * var1;
        if (var4 > 0.0F) {
            byte var5 = 20;
            if (this.client.player.hasStatusEffect(StatusEffect.NAUSEA)) {
                var5 = 7;
            }

            float var6 = 5.0F / (var4 * var4 + 5.0F) - var4 * 0.04F;
            var6 *= var6;
            GlStateManager.rotate((this.ticks + var1) * var5, 0.0F, 1.0F, 1.0F);
            GlStateManager.scale(1.0F / var6, 1.0F, 1.0F);
            GlStateManager.rotate(-(this.ticks + var1) * var5, 0.0F, 1.0F, 1.0F);
        }

        this.transformCamera(var1);
        if (this.renderingPanorama) {
            switch (this.panoramaDirection) {
                case 0:
                    GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
                    break;
                case 1:
                    GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
                    break;
                case 2:
                    GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
                    break;
                case 3:
                    GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
                    break;
                case 4:
                    GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
            }
        }
    }

    private void renderHand(float var1, int var2) {
        if (!this.renderingPanorama) {
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            float var3 = 0.07F;
            if (this.client.options.anaglyph3d) {
                GlStateManager.translate(-(var2 * 2 - 1) * var3, 0.0F, 0.0F);
            }

            Project.gluPerspective(this.getFov(var1, false), (float)this.client.width / this.client.height, 0.05F, this.viewDistance * 2.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            if (this.client.options.anaglyph3d) {
                GlStateManager.translate((var2 * 2 - 1) * 0.1F, 0.0F, 0.0F);
            }

            GlStateManager.pushMatrix();
            this.bobViewWhenHurt(var1);
            if (this.client.options.bobView) {
                this.bobView(var1);
            }

            boolean var4 = this.client.getCameraEntity() instanceof LivingEntity && ((LivingEntity)this.client.getCameraEntity()).isSleeping();
            if (this.client.options.perspective == 0 && !var4 && !this.client.options.hudHidden && !this.client.interactionManager.isSpectator()) {
                this.enableLightmap();
                this.firstPersonRenderer.renderArmHoldingItem(var1);
                this.disableLightmap();
            }

            GlStateManager.popMatrix();
            if (this.client.options.perspective == 0 && !var4) {
                this.firstPersonRenderer.renderOverlays(var1);
                this.bobViewWhenHurt(var1);
            }

            if (this.client.options.bobView) {
                this.bobView(var1);
            }
        }
    }

    public void disableLightmap() {
        GlStateManager.activeTexture(GLX.lightmapTextureUnit);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.textureUnit);
    }

    public void enableLightmap() {
        GlStateManager.activeTexture(GLX.lightmapTextureUnit);
        GlStateManager.matrixMode(5890);
        GlStateManager.loadIdentity();
        float var1 = 0.00390625F;
        GlStateManager.scale(var1, var1, var1);
        GlStateManager.translate(8.0F, 8.0F, 8.0F);
        GlStateManager.matrixMode(5888);
        this.client.getTextureManager().bindTexture(this.lightmapTextureId);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glTexParameteri(3553, 10242, 10496);
        GL11.glTexParameteri(3553, 10243, 10496);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.textureUnit);
    }

    private void tickLightmap() {
        this.lastLightmapFlicker = (float)(this.lastLightmapFlicker + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.lastLightmapFlicker = (float)(this.lastLightmapFlicker * 0.9);
        this.lightmapFlicker = this.lightmapFlicker + (this.lastLightmapFlicker - this.lightmapFlicker) * 1.0F;
        this.lightmapDirty = true;
    }

    private void updateLightmap(float var1) {
        if (this.lightmapDirty) {
            this.client.profiler.push("lightTex");
            ClientWorld var2 = this.client.world;
            if (var2 != null) {
                float var3 = var2.method_3649(1.0F);
                float var4 = var3 * 0.95F + 0.05F;

                for (int var5 = 0; var5 < 256; var5++) {
                    float var6 = var2.dimension.getLightLevelToBrightness()[var5 / 16] * var4;
                    float var7 = var2.dimension.getLightLevelToBrightness()[var5 % 16] * (this.lightmapFlicker * 0.1F + 1.5F);
                    if (var2.getLightningTicksLeft() > 0) {
                        var6 = var2.dimension.getLightLevelToBrightness()[var5 / 16];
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

                    if (var2.dimension.getType() == 1) {
                        var14 = 0.22F + var11 * 0.75F;
                        var15 = 0.28F + var12 * 0.75F;
                        var16 = 0.25F + var13 * 0.75F;
                    }

                    if (this.client.player.hasStatusEffect(StatusEffect.NIGHTVISION)) {
                        float var34 = this.getNightVisionStrength(this.client.player, var1);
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

                    float var35 = this.client.options.gamma;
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
                    this.lightmapTexturePixels[var5] = var21 << 24 | var22 << 16 | var23 << 8 | var24;
                }

                this.lightmapTexture.upload();
                this.lightmapDirty = false;
                this.client.profiler.pop();
            }
        }
    }

    private float getNightVisionStrength(LivingEntity var1, float var2) {
        int var3 = var1.getEffectInstance(StatusEffect.NIGHTVISION).getDuration();
        return var3 > 200 ? 1.0F : 0.7F + MathHelper.sin((var3 - var2) * (float) Math.PI * 0.2F) * 0.3F;
    }

    public void method_9775(float var1) {
        boolean var2 = Display.isActive();
        if (!var2 && this.client.options.pauseOnLostFocus && (!this.client.options.touchscreen || !Mouse.isButtonDown(1))) {
            if (MinecraftClient.getTime() - this.lastWindowFocusedTime > 500L) {
                this.client.openGameMenuScreen();
            }
        } else {
            this.lastWindowFocusedTime = MinecraftClient.getTime();
        }

        this.client.profiler.push("mouse");
        if (var2 && MinecraftClient.IS_MAC && this.client.focused && !Mouse.isInsideWindow()) {
            Mouse.setGrabbed(false);
            Mouse.setCursorPosition(Display.getWidth() / 2, Display.getHeight() / 2);
            Mouse.setGrabbed(true);
        }

        if (this.client.focused && var2) {
            this.client.mouse.updateMouse();
            float var3 = this.client.options.sensitivity * 0.6F + 0.2F;
            float var4 = var3 * var3 * var3 * 8.0F;
            float var5 = this.client.mouse.x * var4;
            float var6 = this.client.mouse.y * var4;
            byte var7 = 1;
            if (this.client.options.invertYMouse) {
                var7 = -1;
            }

            if (this.client.options.smoothCameraEnabled) {
                this.cursorDeltaX += var5;
                this.cursorDeltaY += var6;
                float var8 = var1 - this.lastTickDelta;
                this.lastTickDelta = var1;
                var5 = this.smoothedCursorDeltaX * var8;
                var6 = this.smoothedCursorDeltaY * var8;
                this.client.player.increaseTransforms(var5, var6 * var7);
            } else {
                this.cursorDeltaX = 0.0F;
                this.cursorDeltaY = 0.0F;
                this.client.player.increaseTransforms(var5, var6 * var7);
            }
        }

        this.client.profiler.pop();
        if (!this.client.skipGameRender) {
            anaglyphEnabled = this.client.options.anaglyph3d;
            Window var13 = new Window(this.client, this.client.width, this.client.height);
            int var14 = var13.getWidth();
            int var16 = var13.getHeight();
            int var18 = Mouse.getX() * var14 / this.client.width;
            int var19 = var16 - Mouse.getY() * var16 / this.client.height - 1;
            int var20 = this.client.options.maxFramerate;
            if (this.client.world != null) {
                this.client.profiler.push("level");
                int var9 = Math.max(MinecraftClient.getCurrentFps(), 30);
                this.renderWorld(var1, this.lastWorldRenderNanoTime + 1000000000 / var9);
                if (GLX.shadersSupported) {
                    this.client.worldRenderer.drawEntityOutlineFramebuffer();
                    if (this.shader != null && this.shadersEnabled) {
                        GlStateManager.matrixMode(5890);
                        GlStateManager.pushMatrix();
                        GlStateManager.loadIdentity();
                        this.shader.render(var1);
                        GlStateManager.popMatrix();
                    }

                    this.client.getFramebuffer().bind(true);
                }

                this.lastWorldRenderNanoTime = System.nanoTime();
                this.client.profiler.swap("gui");
                if (!this.client.options.hudHidden || this.client.currentScreen != null) {
                    GlStateManager.alphaFunc(516, 0.1F);
                    this.client.inGameHud.render(var1);
                }

                this.client.profiler.pop();
            } else {
                GlStateManager.viewport(0, 0, this.client.width, this.client.height);
                GlStateManager.matrixMode(5889);
                GlStateManager.loadIdentity();
                GlStateManager.matrixMode(5888);
                GlStateManager.loadIdentity();
                this.setupHudMatrixMode();
                this.lastWorldRenderNanoTime = System.nanoTime();
            }

            if (this.client.currentScreen != null) {
                GlStateManager.clear(256);

                try {
                    this.client.currentScreen.render(var18, var19, var1);
                } catch (Throwable var12) {
                    CrashReport var10 = CrashReport.create(var12, "Rendering screen");
                    CrashReportSection var11 = var10.addElement("Screen render details");
                    var11.add("Screen name", new class_4780(this));
                    var11.add("Mouse location", new class_4781(this, var18, var19));
                    var11.add("Screen size", new class_4782(this, var13));
                    throw new CrashException(var10);
                }
            }
        }
    }

    public void renderStreamIndicator(float var1) {
        this.setupHudMatrixMode();
        this.client.inGameHud.renderStreamIndicator(new Window(this.client, this.client.width, this.client.height));
    }

    private boolean shouldRenderBlockOutline() {
        if (!this.blockOutlineEnabled) {
            return false;
        }

        Entity var1 = this.client.getCameraEntity();
        boolean var2 = var1 instanceof PlayerEntity && !this.client.options.hudHidden;
        if (var2 && !((PlayerEntity)var1).abilities.allowModifyWorld) {
            ItemStack var3 = ((PlayerEntity)var1).getMainHandStack();
            if (this.client.result != null && this.client.result.hitResult == HitResultType.BLOCK) {
                BlockPos var4 = this.client.result.getBlockPos();
                Block var5 = this.client.world.getBlockState(var4).getBlock();
                if (this.client.interactionManager.method_9667() == GameMode.SPECTATOR) {
                    var2 = var5.hasBlockEntity() && this.client.world.getBlockEntity(var4) instanceof Inventory;
                } else {
                    var2 = var3 != null && (var3.canDestroy(var5) || var3.canPlaceOn(var5));
                }
            }
        }

        return var2;
    }

    private void renderDebugCrosshair(float var1) {
        if (this.client.options.debugEnabled
            && !this.client.options.hudHidden
            && !this.client.player.getReducedDebugInfo()
            && !this.client.options.reducedDebugInfo) {
            Entity var2 = this.client.getCameraEntity();
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            GL11.glLineWidth(1.0F);
            GlStateManager.disableTexture();
            GlStateManager.depthMask(false);
            GlStateManager.pushMatrix();
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            this.transformCamera(var1);
            GlStateManager.translate(0.0F, var2.getEyeHeight(), 0.0F);
            WorldRenderer.method_9896(new Box(0.0, 0.0, 0.0, 0.005, 1.0E-4, 1.0E-4), -65536);
            WorldRenderer.method_9896(new Box(0.0, 0.0, 0.0, 1.0E-4, 1.0E-4, 0.005), -16776961);
            WorldRenderer.method_9896(new Box(0.0, 0.0, 0.0, 1.0E-4, 0.0033, 1.0E-4), -16711936);
            GlStateManager.popMatrix();
            GlStateManager.depthMask(true);
            GlStateManager.enableTexture();
            GlStateManager.disableBlend();
        }
    }

    public void renderWorld(float var1, long var2) {
        this.updateLightmap(var1);
        if (this.client.getCameraEntity() == null) {
            this.client.setCameraEntity(this.client.player);
        }

        this.updateTargetedEntity(var1);
        GlStateManager.enableDepthTest();
        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(516, 0.5F);
        this.client.profiler.push("center");
        if (this.client.options.anaglyph3d) {
            anaglyphFilter = 0;
            GlStateManager.colorMask(false, true, true, false);
            this.renderWorld(0, var1, var2);
            anaglyphFilter = 1;
            GlStateManager.colorMask(true, false, false, false);
            this.renderWorld(1, var1, var2);
            GlStateManager.colorMask(true, true, true, false);
        } else {
            this.renderWorld(2, var1, var2);
        }

        this.client.profiler.pop();
    }

    private void renderWorld(int var1, float var2, long var3) {
        WorldRenderer var5 = this.client.worldRenderer;
        ParticleManager var6 = this.client.particleManager;
        boolean var7 = this.shouldRenderBlockOutline();
        GlStateManager.enableCull();
        this.client.profiler.swap("clear");
        GlStateManager.viewport(0, 0, this.client.width, this.client.height);
        this.updateFog(var2);
        GlStateManager.clear(16640);
        this.client.profiler.swap("camera");
        this.setupCamera(var2, var1);
        Camera.update(this.client.player, this.client.options.perspective == 2);
        this.client.profiler.swap("frustum");
        Frustum.getInstance();
        this.client.profiler.swap("culling");
        CullingCameraView var8 = new CullingCameraView();
        Entity var9 = this.client.getCameraEntity();
        double var10 = var9.prevTickX + (var9.x - var9.prevTickX) * var2;
        double var12 = var9.prevTickY + (var9.y - var9.prevTickY) * var2;
        double var14 = var9.prevTickZ + (var9.z - var9.prevTickZ) * var2;
        var8.setPos(var10, var12, var14);
        if (this.client.options.viewDistance >= 4) {
            this.renderFog(-1, var2);
            this.client.profiler.swap("sky");
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective(this.getFov(var2, true), (float)this.client.width / this.client.height, 0.05F, this.viewDistance * 2.0F);
            GlStateManager.matrixMode(5888);
            var5.renderSky(var2, var1);
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective(
                this.getFov(var2, true), (float)this.client.width / this.client.height, 0.05F, this.viewDistance * MathHelper.SQUARE_ROOT_OF_TWO
            );
            GlStateManager.matrixMode(5888);
        }

        this.renderFog(0, var2);
        GlStateManager.shadeModel(7425);
        if (var9.y + var9.getEyeHeight() < 128.0) {
            this.renderClouds(var5, var2, var1);
        }

        this.client.profiler.swap("prepareterrain");
        this.renderFog(0, var2);
        this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        DiffuseLighting.disable();
        this.client.profiler.swap("terrain_setup");
        var5.setupTerrain(var9, var2, var8, this.frameCount++, this.client.player.isSpectator());
        if (var1 == 0 || var1 == 2) {
            this.client.profiler.swap("updatechunks");
            this.client.worldRenderer.updateChunks(var3);
        }

        this.client.profiler.swap("terrain");
        GlStateManager.matrixMode(5888);
        GlStateManager.pushMatrix();
        GlStateManager.disableAlphaTest();
        var5.renderLayer(RenderLayer.SOLID, var2, var1, var9);
        GlStateManager.enableAlphaTest();
        var5.renderLayer(RenderLayer.CUTOUT_MIPPED, var2, var1, var9);
        this.client.getTextureManager().getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX).pushFilter(false, false);
        var5.renderLayer(RenderLayer.CUTOUT, var2, var1, var9);
        this.client.getTextureManager().getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX).pop();
        GlStateManager.shadeModel(7424);
        GlStateManager.alphaFunc(516, 0.1F);
        if (!this.renderingPanorama) {
            GlStateManager.matrixMode(5888);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            DiffuseLighting.enableNormally();
            this.client.profiler.swap("entities");
            var5.renderEntities(var9, var8, var2);
            DiffuseLighting.disable();
            this.disableLightmap();
            GlStateManager.matrixMode(5888);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            if (this.client.result != null && var9.isSubmergedIn(Material.WATER) && var7) {
                PlayerEntity var16 = (PlayerEntity)var9;
                GlStateManager.disableAlphaTest();
                this.client.profiler.swap("outline");
                var5.drawBlockOutline(var16, this.client.result, 0, var2);
                GlStateManager.enableAlphaTest();
            }
        }

        GlStateManager.matrixMode(5888);
        GlStateManager.popMatrix();
        if (var7 && this.client.result != null && !var9.isSubmergedIn(Material.WATER)) {
            PlayerEntity var17 = (PlayerEntity)var9;
            GlStateManager.disableAlphaTest();
            this.client.profiler.swap("outline");
            var5.drawBlockOutline(var17, this.client.result, 0, var2);
            GlStateManager.enableAlphaTest();
        }

        this.client.profiler.swap("destroyProgress");
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 1, 1, 0);
        this.client.getTextureManager().getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX).pushFilter(false, false);
        var5.drawBlockDamage(Tessellator.getInstance(), Tessellator.getInstance().getBuffer(), var9, var2);
        this.client.getTextureManager().getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX).pop();
        GlStateManager.disableBlend();
        if (!this.renderingPanorama) {
            this.enableLightmap();
            this.client.profiler.swap("litParticles");
            var6.method_1299(var9, var2);
            DiffuseLighting.disable();
            this.renderFog(0, var2);
            this.client.profiler.swap("particles");
            var6.renderParticles(var9, var2);
            this.disableLightmap();
        }

        GlStateManager.depthMask(false);
        GlStateManager.enableCull();
        this.client.profiler.swap("weather");
        this.renderWeather(var2);
        GlStateManager.depthMask(true);
        var5.renderWorldBorder(var9, var2);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.alphaFunc(516, 0.1F);
        this.renderFog(0, var2);
        GlStateManager.enableBlend();
        GlStateManager.depthMask(false);
        this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        GlStateManager.shadeModel(7425);
        if (this.client.options.fancyGraphics) {
            this.client.profiler.swap("translucent");
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            var5.renderLayer(RenderLayer.TRANSLUCENT, var2, var1, var9);
            GlStateManager.disableBlend();
        } else {
            this.client.profiler.swap("translucent");
            var5.renderLayer(RenderLayer.TRANSLUCENT, var2, var1, var9);
        }

        GlStateManager.shadeModel(7424);
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.disableFog();
        if (var9.y + var9.getEyeHeight() >= 128.0) {
            this.client.profiler.swap("aboveClouds");
            this.renderClouds(var5, var2, var1);
        }

        this.client.profiler.swap("hand");
        if (this.renderHand) {
            GlStateManager.clear(256);
            this.renderHand(var2, var1);
            this.renderDebugCrosshair(var2);
        }
    }

    private void renderClouds(WorldRenderer var1, float var2, int var3) {
        if (this.client.options.method_9414()) {
            this.client.profiler.swap("clouds");
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective(this.getFov(var2, true), (float)this.client.width / this.client.height, 0.05F, this.viewDistance * 4.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.pushMatrix();
            this.renderFog(0, var2);
            var1.renderClouds(var2, var3);
            GlStateManager.disableFog();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective(
                this.getFov(var2, true), (float)this.client.width / this.client.height, 0.05F, this.viewDistance * MathHelper.SQUARE_ROOT_OF_TWO
            );
            GlStateManager.matrixMode(5888);
        }
    }

    private void tickRainSplashing() {
        float var1 = this.client.world.getRainGradient(1.0F);
        if (!this.client.options.fancyGraphics) {
            var1 /= 2.0F;
        }

        if (var1 != 0.0F) {
            this.random.setSeed(this.ticks * 312987231L);
            Entity var2 = this.client.getCameraEntity();
            ClientWorld var3 = this.client.world;
            BlockPos var4 = new BlockPos(var2);
            byte var5 = 10;
            double var6 = 0.0;
            double var8 = 0.0;
            double var10 = 0.0;
            int var12 = 0;
            int var13 = (int)(100.0F * var1 * var1);
            if (this.client.options.particle == 1) {
                var13 >>= 1;
            } else if (this.client.options.particle == 2) {
                var13 = 0;
            }

            for (int var14 = 0; var14 < var13; var14++) {
                BlockPos var15 = var3.method_8562(
                    var4.add(this.random.nextInt(var5) - this.random.nextInt(var5), 0, this.random.nextInt(var5) - this.random.nextInt(var5))
                );
                Biome var16 = var3.getBiome(var15);
                BlockPos var17 = var15.down();
                Block var18 = var3.getBlockState(var17).getBlock();
                if (var15.getY() <= var4.getY() + var5 && var15.getY() >= var4.getY() - var5 && var16.method_3830() && var16.getTemperature(var15) >= 0.15F) {
                    float var19 = this.random.nextFloat();
                    float var20 = this.random.nextFloat();
                    if (var18.getMaterial() == Material.LAVA) {
                        this.client
                            .world
                            .addParticle(ParticleType.SMOKE, var15.getX() + var19, var15.getY() + 0.1F - var18.getMinY(), var15.getZ() + var20, 0.0, 0.0, 0.0);
                    } else if (var18.getMaterial() != Material.AIR) {
                        var18.setBoundingBox(var3, var17);
                        if (this.random.nextInt(++var12) == 0) {
                            var6 = var17.getX() + var19;
                            var8 = var17.getY() + 0.1F + var18.getMaxY() - 1.0;
                            var10 = var17.getZ() + var20;
                        }

                        this.client
                            .world
                            .addParticle(
                                ParticleType.WATER_DROP, var17.getX() + var19, var17.getY() + 0.1F + var18.getMaxY(), var17.getZ() + var20, 0.0, 0.0, 0.0
                            );
                    }
                }
            }

            if (var12 > 0 && this.random.nextInt(3) < this.weatherSoundAttempts++) {
                this.weatherSoundAttempts = 0;
                if (var8 > var4.getY() + 1 && var3.method_8562(var4).getY() > MathHelper.floor(var4.getY())) {
                    this.client.world.playSound(var6, var8, var10, "ambient.weather.rain", 0.1F, 0.5F, false);
                } else {
                    this.client.world.playSound(var6, var8, var10, "ambient.weather.rain", 0.2F, 1.0F, false);
                }
            }
        }
    }

    protected void renderWeather(float var1) {
        float var2 = this.client.world.getRainGradient(var1);
        if (!(var2 <= 0.0F)) {
            this.enableLightmap();
            Entity var3 = this.client.getCameraEntity();
            ClientWorld var4 = this.client.world;
            int var5 = MathHelper.floor(var3.x);
            int var6 = MathHelper.floor(var3.y);
            int var7 = MathHelper.floor(var3.z);
            Tessellator var8 = Tessellator.getInstance();
            BufferBuilder var9 = var8.getBuffer();
            GlStateManager.disableCull();
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            GlStateManager.alphaFunc(516, 0.1F);
            double var10 = var3.prevTickX + (var3.x - var3.prevTickX) * var1;
            double var12 = var3.prevTickY + (var3.y - var3.prevTickY) * var1;
            double var14 = var3.prevTickZ + (var3.z - var3.prevTickZ) * var1;
            int var16 = MathHelper.floor(var12);
            byte var17 = 5;
            if (this.client.options.fancyGraphics) {
                var17 = 10;
            }

            byte var18 = -1;
            float var19 = this.ticks + var1;
            if (this.client.options.fancyGraphics) {
                var17 = 10;
            }

            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);

            for (int var20 = var7 - var17; var20 <= var7 + var17; var20++) {
                for (int var21 = var5 - var17; var21 <= var5 + var17; var21++) {
                    int var22 = (var20 - var7 + 16) * 32 + var21 - var5 + 16;
                    float var23 = this.rainOffsetX[var22] * 0.5F;
                    float var24 = this.rainOffsetY[var22] * 0.5F;
                    BlockPos var25 = new BlockPos(var21, 0, var20);
                    Biome var26 = var4.getBiome(var25);
                    if (var26.method_3830() || var26.isMutated()) {
                        int var27 = var4.method_8562(var25).getY();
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
                            if (var4.getBiomeSource().method_3852(var32, var27) >= 0.15F) {
                                if (var18 != 0) {
                                    if (var18 >= 0) {
                                        var8.method_9927();
                                    }

                                    var18 = 0;
                                    this.client.getTextureManager().bindTexture(RAIN_TEXTURE);
                                    var9.method_21806();
                                }

                                float var33 = ((this.ticks + var21 * var21 * 3121 + var21 * 45238971 + var20 * var20 * 418711 + var20 * 13761 & 31) + var1)
                                    / 32.0F
                                    * (3.0F + this.random.nextFloat());
                                double var34 = var21 + 0.5F - var3.x;
                                double var36 = var20 + 0.5F - var3.z;
                                float var38 = MathHelper.sqrt(var34 * var34 + var36 * var36) / var17;
                                float var39 = 1.0F;
                                var9.method_21804(var4.getLight(new BlockPos(var21, var31, var20), 0));
                                var9.method_9731(var39, var39, var39, ((1.0F - var38 * var38) * 0.5F + 0.5F) * var2);
                                var9.offset(-var10 * 1.0, -var12 * 1.0, -var14 * 1.0);
                                var9.method_9728(var21 - var23 + 0.5, var28, var20 - var24 + 0.5, 0.0F * var30, var28 * var30 / 4.0F + var33 * var30);
                                var9.method_9728(var21 + var23 + 0.5, var28, var20 + var24 + 0.5, 1.0F * var30, var28 * var30 / 4.0F + var33 * var30);
                                var9.method_9728(var21 + var23 + 0.5, var29, var20 + var24 + 0.5, 1.0F * var30, var29 * var30 / 4.0F + var33 * var30);
                                var9.method_9728(var21 - var23 + 0.5, var29, var20 - var24 + 0.5, 0.0F * var30, var29 * var30 / 4.0F + var33 * var30);
                                var9.offset(0.0, 0.0, 0.0);
                            } else {
                                if (var18 != 1) {
                                    if (var18 >= 0) {
                                        var8.method_9927();
                                    }

                                    var18 = 1;
                                    this.client.getTextureManager().bindTexture(SNOW_TEXTURE);
                                    var9.method_21806();
                                }

                                float var42 = ((this.ticks & 511) + var1) / 512.0F;
                                float var43 = this.random.nextFloat() + var19 * 0.01F * (float)this.random.nextGaussian();
                                float var35 = this.random.nextFloat() + var19 * (float)this.random.nextGaussian() * 0.001F;
                                double var44 = var21 + 0.5F - var3.x;
                                double var45 = var20 + 0.5F - var3.z;
                                float var40 = MathHelper.sqrt(var44 * var44 + var45 * var45) / var17;
                                float var41 = 1.0F;
                                var9.method_21804((var4.getLight(new BlockPos(var21, var31, var20), 0) * 3 + 15728880) / 4);
                                var9.method_9731(var41, var41, var41, ((1.0F - var40 * var40) * 0.3F + 0.5F) * var2);
                                var9.offset(-var10 * 1.0, -var12 * 1.0, -var14 * 1.0);
                                var9.method_9728(
                                    var21 - var23 + 0.5, var28, var20 - var24 + 0.5, 0.0F * var30 + var43, var28 * var30 / 4.0F + var42 * var30 + var35
                                );
                                var9.method_9728(
                                    var21 + var23 + 0.5, var28, var20 + var24 + 0.5, 1.0F * var30 + var43, var28 * var30 / 4.0F + var42 * var30 + var35
                                );
                                var9.method_9728(
                                    var21 + var23 + 0.5, var29, var20 + var24 + 0.5, 1.0F * var30 + var43, var29 * var30 / 4.0F + var42 * var30 + var35
                                );
                                var9.method_9728(
                                    var21 - var23 + 0.5, var29, var20 - var24 + 0.5, 0.0F * var30 + var43, var29 * var30 / 4.0F + var42 * var30 + var35
                                );
                                var9.offset(0.0, 0.0, 0.0);
                            }
                        }
                    }
                }
            }

            if (var18 >= 0) {
                var8.method_9927();
            }

            GlStateManager.enableCull();
            GlStateManager.disableBlend();
            GlStateManager.alphaFunc(516, 0.1F);
            this.disableLightmap();
        }
    }

    public void setupHudMatrixMode() {
        Window var1 = new Window(this.client, this.client.width, this.client.height);
        GlStateManager.clear(256);
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0, var1.getScaledWidth(), var1.getScaledHeight(), 0.0, 1000.0, 3000.0);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        GlStateManager.translate(0.0F, 0.0F, -2000.0F);
    }

    private void updateFog(float var1) {
        ClientWorld var2 = this.client.world;
        Entity var3 = this.client.getCameraEntity();
        float var4 = 0.25F + 0.75F * this.client.options.viewDistance / 32.0F;
        var4 = 1.0F - (float)Math.pow(var4, 0.25);
        Vec3d var5 = var2.method_3631(this.client.getCameraEntity(), var1);
        float var6 = (float)var5.x;
        float var7 = (float)var5.y;
        float var8 = (float)var5.z;
        Vec3d var9 = var2.getFogColor(var1);
        this.fogRed = (float)var9.x;
        this.fogGreen = (float)var9.y;
        this.fogBlue = (float)var9.z;
        if (this.client.options.viewDistance >= 4) {
            double var10 = -1.0;
            Vec3d var12 = MathHelper.sin(var2.getSkyAngleRadians(var1)) > 0.0F ? new Vec3d(var10, 0.0, 0.0) : new Vec3d(1.0, 0.0, 0.0);
            float var13 = (float)var3.getRotationVector(var1).dotProduct(var12);
            if (var13 < 0.0F) {
                var13 = 0.0F;
            }

            if (var13 > 0.0F) {
                float[] var14 = var2.dimension.getBackgroundColor(var2.getSkyAngle(var1), var1);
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
        float var20 = var2.getRainGradient(var1);
        if (var20 > 0.0F) {
            float var11 = 1.0F - var20 * 0.5F;
            float var22 = 1.0F - var20 * 0.4F;
            this.fogRed *= var11;
            this.fogGreen *= var11;
            this.fogBlue *= var22;
        }

        float var21 = var2.getThunderGradient(var1);
        if (var21 > 0.0F) {
            float var23 = 1.0F - var21 * 0.5F;
            this.fogRed *= var23;
            this.fogGreen *= var23;
            this.fogBlue *= var23;
        }

        Block var24 = Camera.getSubmergedBlock(this.client.world, var3, var1);
        if (this.thickFog) {
            Vec3d var26 = var2.getCloudColor(var1);
            this.fogRed = (float)var26.x;
            this.fogGreen = (float)var26.y;
            this.fogBlue = (float)var26.z;
        } else if (var24.getMaterial() == Material.WATER) {
            float var27 = EnchantmentHelper.getRespiration(var3) * 0.2F;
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

        float var28 = this.prevFogColor + (this.fogColor - this.prevFogColor) * var1;
        this.fogRed *= var28;
        this.fogGreen *= var28;
        this.fogBlue *= var28;
        double var29 = (var3.prevTickY + (var3.y - var3.prevTickY) * var1) * var2.dimension.method_3994();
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
            float var32 = this.getNightVisionStrength((LivingEntity)var3, var1);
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

        if (this.client.options.anaglyph3d) {
            float var33 = (this.fogRed * 30.0F + this.fogGreen * 59.0F + this.fogBlue * 11.0F) / 100.0F;
            float var34 = (this.fogRed * 30.0F + this.fogGreen * 70.0F) / 100.0F;
            float var18 = (this.fogRed * 30.0F + this.fogBlue * 70.0F) / 100.0F;
            this.fogRed = var33;
            this.fogGreen = var34;
            this.fogBlue = var18;
        }

        GlStateManager.clearColor(this.fogRed, this.fogGreen, this.fogBlue, 0.0F);
    }

    private void renderFog(int var1, float var2) {
        Entity var3 = this.client.getCameraEntity();
        boolean var4 = false;
        if (var3 instanceof PlayerEntity) {
            var4 = ((PlayerEntity)var3).abilities.creativeMode;
        }

        GL11.glFog(2918, this.updateFogColorBuffer(this.fogRed, this.fogGreen, this.fogBlue, 1.0F));
        GL11.glNormal3f(0.0F, -1.0F, 0.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        Block var5 = Camera.getSubmergedBlock(this.client.world, var3, var2);
        if (var3 instanceof LivingEntity && ((LivingEntity)var3).hasStatusEffect(StatusEffect.BLINDNESS)) {
            float var9 = 5.0F;
            int var7 = ((LivingEntity)var3).getEffectInstance(StatusEffect.BLINDNESS).getDuration();
            if (var7 < 20) {
                var9 = 5.0F + (this.viewDistance - 5.0F) * (1.0F - var7 / 20.0F);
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
        } else if (this.thickFog) {
            GlStateManager.fogMode(2048);
            GlStateManager.fogDensity(0.1F);
        } else if (var5.getMaterial() == Material.WATER) {
            GlStateManager.fogMode(2048);
            if (var3 instanceof LivingEntity && ((LivingEntity)var3).hasStatusEffect(StatusEffect.WATER_BREATHING)) {
                GlStateManager.fogDensity(0.01F);
            } else {
                GlStateManager.fogDensity(0.1F - EnchantmentHelper.getRespiration(var3) * 0.03F);
            }
        } else if (var5.getMaterial() == Material.LAVA) {
            GlStateManager.fogMode(2048);
            GlStateManager.fogDensity(2.0F);
        } else {
            float var6 = this.viewDistance;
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

            if (this.client.world.dimension.isFogThick((int)var3.x, (int)var3.z)) {
                GlStateManager.fogStart(var6 * 0.05F);
                GlStateManager.fogEnd(Math.min(var6, 192.0F) * 0.5F);
            }
        }

        GlStateManager.enableColorMaterial();
        GlStateManager.enableFog();
        GlStateManager.colorMaterial(1028, 4608);
    }

    private FloatBuffer updateFogColorBuffer(float var1, float var2, float var3, float var4) {
        ((Buffer)this.fogColorBuffer).clear();
        this.fogColorBuffer.put(var1).put(var2).put(var3).put(var4);
        ((Buffer)this.fogColorBuffer).flip();
        return this.fogColorBuffer;
    }

    public MapRenderer getMapRenderer() {
        return this.mapRenderer;
    }
}

