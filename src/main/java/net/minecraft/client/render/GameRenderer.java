package net.minecraft.client.render;

import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.platform.GLX;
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
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.GlProgramManager;
import net.minecraft.client.gl.ShaderEffect;
import net.minecraft.client.gui.MapRenderer;
import net.minecraft.client.particle.FireSmokeParticle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.particle.RainSplashParticle;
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
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceReloadListener;
import net.minecraft.util.Identifier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.client.MouseLocationProvider;
import net.minecraft.util.crash.provider.client.RendererScreenNameProvider;
import net.minecraft.util.crash.provider.client.ScreenSizeProvider;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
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
    private float viewDistance;
    public final HeldItemRenderer firstPersonRenderer;
    private final MapRenderer mapRenderer;
    private int ticks;
    private Entity targetedEntity;
    private SmoothUtil cursorXSmoother = new SmoothUtil();
    private SmoothUtil cursorYSmoother = new SmoothUtil();
    private SmoothUtil field_1866 = new SmoothUtil();
    private SmoothUtil field_1867 = new SmoothUtil();
    private SmoothUtil field_1868 = new SmoothUtil();
    private SmoothUtil field_1812 = new SmoothUtil();
    private float thirdPersonDistance = 4.0F;
    private float lastThirdPersonDistance = 4.0F;
    private float field_1815;
    private float field_1816;
    private float field_1817;
    private float field_1818;
    /**
     * The {@code cursorDeltaX} and {@code cursorDeltaY} fields store the actual mouse movement without smoothing, and are only used when smooth camera is enabled.
     */
    private float cursorDeltaX;
    private float cursorDeltaY;
    private float smoothedCursorDeltaX;
    private float smoothedCursorDeltaY;
    private float lastTickDelta;
    private float field_1824;
    private float field_1825;
    private float field_1826;
    private float field_1827;
    private final NativeImageBackedTexture lightmapTexture;
    private final int[] lightmapTexturePixels;
    private final Identifier lightmapTextureId;
    private float movementFovMultiplier;
    private float lastMovementFovMultiplier;
    private float field_1831;
    private float skyDarkness;
    private float lastSkyDarkness;
    private boolean thickFog;
    private final ResourceManager resourceManager;
    public ShaderEffect shader;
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
        new Identifier("shaders/post/antialias.json")
    };
    public static final int SHADER_COUNT = SHADERS_LOCATIONS.length;
    private int forcedShaderIndex = SHADER_COUNT;
    private double zoom = 1.0;
    private double zoomX;
    private double zoomY;
    private long lastWindowFocusedTime = MinecraftClient.getTime();
    /**
     * Set to the current nano time before rendering the HUD or screen.
     */
    private long lastWorldRenderNanoTime;
    private boolean lightmapDirty;
    float lightmapFlicker;
    float field_1848;
    float field_1849;
    float field_1850;
    private Random random = new Random();
    /**
     * Counts the number of ticks in which the condition for playing weather sounds failed and thereby increases its chance every time,
     * until after at most four attempts the sound is played and the counter reset.
     */
    private int weatherSoundAttempts;
    float[] field_1851;
    float[] field_1852;
    FloatBuffer fogColorBuffer = GlAllocationUtils.allocateFloatBuffer(16);
    float fogRed;
    float fogGreen;
    float fogBlue;
    private float prevFogColor;
    private float fogColor;
    public int field_1859;

    public GameRenderer(MinecraftClient var1, ResourceManager var2) {
        this.client = var1;
        this.resourceManager = var2;
        this.mapRenderer = new MapRenderer(var1.getTextureManager());
        this.firstPersonRenderer = new HeldItemRenderer(var1);
        this.lightmapTexture = new NativeImageBackedTexture(16, 16);
        this.lightmapTextureId = var1.getTextureManager().registerDynamicTexture("lightMap", this.lightmapTexture);
        this.lightmapTexturePixels = this.lightmapTexture.getPixels();
        this.shader = null;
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

    public void superSecretSettings() {
        if (GLX.shadersSupported) {
            if (this.shader != null) {
                this.shader.disable();
            }

            this.forcedShaderIndex = (this.forcedShaderIndex + 1) % (SHADERS_LOCATIONS.length + 1);
            if (this.forcedShaderIndex != SHADER_COUNT) {
                try {
                    LOGGER.info("Selecting effect " + SHADERS_LOCATIONS[this.forcedShaderIndex]);
                    this.shader = new ShaderEffect(
                        this.client.getTextureManager(), this.resourceManager, this.client.getFramebuffer(), SHADERS_LOCATIONS[this.forcedShaderIndex]
                    );
                    this.shader.setupDimensions(this.client.width, this.client.height);
                } catch (IOException var2) {
                    LOGGER.warn("Failed to load shader: " + SHADERS_LOCATIONS[this.forcedShaderIndex], var2);
                    this.forcedShaderIndex = SHADER_COUNT;
                } catch (JsonSyntaxException var3) {
                    LOGGER.warn("Failed to load shader: " + SHADERS_LOCATIONS[this.forcedShaderIndex], var3);
                    this.forcedShaderIndex = SHADER_COUNT;
                }
            } else {
                this.shader = null;
                LOGGER.info("No effect selected");
            }
        }
    }

    @Override
    public void reload(ResourceManager var1) {
        if (this.shader != null) {
            this.shader.disable();
        }

        if (this.forcedShaderIndex != SHADER_COUNT) {
            try {
                this.shader = new ShaderEffect(this.client.getTextureManager(), var1, this.client.getFramebuffer(), SHADERS_LOCATIONS[this.forcedShaderIndex]);
                this.shader.setupDimensions(this.client.width, this.client.height);
            } catch (IOException var3) {
                LOGGER.warn("Failed to load shader: " + SHADERS_LOCATIONS[this.forcedShaderIndex], var3);
                this.forcedShaderIndex = SHADER_COUNT;
            }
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
        this.field_1816 = this.field_1815;
        this.field_1818 = this.field_1817;
        this.field_1825 = this.field_1824;
        this.field_1827 = this.field_1826;
        if (this.client.options.smoothCameraEnabled) {
            float var1 = this.client.options.sensitivity * 0.6F + 0.2F;
            float var2 = var1 * var1 * var1 * 8.0F;
            this.smoothedCursorDeltaX = this.cursorXSmoother.smooth(this.cursorDeltaX, 0.05F * var2);
            this.smoothedCursorDeltaY = this.cursorYSmoother.smooth(this.cursorDeltaY, 0.05F * var2);
            this.lastTickDelta = 0.0F;
            this.cursorDeltaX = 0.0F;
            this.cursorDeltaY = 0.0F;
        }

        if (this.client.field_6279 == null) {
            this.client.field_6279 = this.client.field_3805;
        }

        float var4 = this.client
            .world
            .method_3780(MathHelper.floor(this.client.field_6279.x), MathHelper.floor(this.client.field_6279.y), MathHelper.floor(this.client.field_6279.z));
        float var5 = this.client.options.viewDistance / 16.0F;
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
        }
    }

    public void updateTargetedEntity(float var1) {
        if (this.client.field_6279 != null) {
            if (this.client.world != null) {
                this.client.targetedEntity = null;
                double var2 = this.client.interactionManager.getReachDistance();
                this.client.result = this.client.field_6279.method_6105(var2, var1);
                double var4 = var2;
                Vec3d var6 = this.client.field_6279.method_8372(var1);
                if (this.client.interactionManager.hasExtendedReach()) {
                    var2 = 6.0;
                    var4 = 6.0;
                } else {
                    if (var4 > 3.0) {
                        var4 = 3.0;
                    }

                    var2 = var4;
                }

                if (this.client.result != null) {
                    var4 = this.client.result.pos.distanceTo(var6);
                }

                Vec3d var7 = this.client.field_6279.method_6146(var1);
                Vec3d var8 = var6.add(var7.x * var2, var7.y * var2, var7.z * var2);
                this.targetedEntity = null;
                Vec3d var9 = null;
                float var10 = 1.0F;
                List var11 = this.client
                    .world
                    .getEntitiesIn(
                        this.client.field_6279,
                        this.client.field_6279.boundingBox.stretch(var7.x * var2, var7.y * var2, var7.z * var2).expand(var10, var10, var10)
                    );
                double var12 = var4;

                for (int var14 = 0; var14 < var11.size(); var14++) {
                    Entity var15 = (Entity)var11.get(var14);
                    if (var15.collides()) {
                        float var16 = var15.getTargetingMargin();
                        Box var17 = var15.boundingBox.expand(var16, var16, var16);
                        BlockHitResult var18 = var17.method_585(var6, var8);
                        if (var17.contains(var6)) {
                            if (0.0 < var12 || var12 == 0.0) {
                                this.targetedEntity = var15;
                                var9 = var18 == null ? var6 : var18.pos;
                                var12 = 0.0;
                            }
                        } else if (var18 != null) {
                            double var19 = var6.distanceTo(var18.pos);
                            if (var19 < var12 || var12 == 0.0) {
                                if (var15 == this.client.field_6279.vehicle) {
                                    if (var12 == 0.0) {
                                        this.targetedEntity = var15;
                                        var9 = var18.pos;
                                    }
                                } else {
                                    this.targetedEntity = var15;
                                    var9 = var18.pos;
                                    var12 = var19;
                                }
                            }
                        }
                    }
                }

                if (this.targetedEntity != null && (var12 < var4 || this.client.result == null)) {
                    this.client.result = new BlockHitResult(this.targetedEntity, var9);
                    if (this.targetedEntity instanceof LivingEntity || this.targetedEntity instanceof ItemFrameEntity) {
                        this.client.targetedEntity = this.targetedEntity;
                    }
                }
            }
        }
    }

    private void updateMovementFovMultiplier() {
        ClientPlayerEntity var1 = (ClientPlayerEntity)this.client.field_6279;
        this.field_1831 = var1.method_1305();
        this.lastMovementFovMultiplier = this.movementFovMultiplier;
        this.movementFovMultiplier = this.movementFovMultiplier + (this.field_1831 - this.movementFovMultiplier) * 0.5F;
        if (this.movementFovMultiplier > 1.5F) {
            this.movementFovMultiplier = 1.5F;
        }

        if (this.movementFovMultiplier < 0.1F) {
            this.movementFovMultiplier = 0.1F;
        }
    }

    private float getFov(float var1, boolean var2) {
        if (this.field_1859 > 0) {
            return 90.0F;
        }

        PlayerEntity var3 = (PlayerEntity)this.client.field_6279;
        float var4 = 70.0F;
        if (var2) {
            var4 += this.client.options.fov * 40.0F;
            var4 *= this.lastMovementFovMultiplier + (this.movementFovMultiplier - this.lastMovementFovMultiplier) * var1;
        }

        if (var3.getHealth() <= 0.0F) {
            float var5 = var3.deathTime + var1;
            var4 /= (1.0F - 500.0F / (var5 + 500.0F)) * 2.0F + 1.0F;
        }

        Block var7 = Camera.method_805(this.client.world, var3, var1);
        if (var7.getMaterial() == Material.WATER) {
            var4 = var4 * 60.0F / 70.0F;
        }

        return var4 + this.field_1825 + (this.field_1824 - this.field_1825) * var1;
    }

    private void bobViewWhenHurt(float var1) {
        LivingEntity var2 = this.client.field_6279;
        float var3 = var2.hurtTime - var1;
        if (var2.getHealth() <= 0.0F) {
            float var4 = var2.deathTime + var1;
            GL11.glRotatef(40.0F - 8000.0F / (var4 + 200.0F), 0.0F, 0.0F, 1.0F);
        }

        if (!(var3 < 0.0F)) {
            var3 /= var2.maxHurtTime;
            var3 = MathHelper.sin(var3 * var3 * var3 * var3 * (float) Math.PI);
            float var7 = var2.knockbackVelocity;
            GL11.glRotatef(-var7, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-var3 * 14.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(var7, 0.0F, 1.0F, 0.0F);
        }
    }

    private void bobView(float var1) {
        if (this.client.field_6279 instanceof PlayerEntity) {
            PlayerEntity var2 = (PlayerEntity)this.client.field_6279;
            float var3 = var2.horizontalSpeed - var2.prevHorizontalSpeed;
            float var4 = -(var2.horizontalSpeed + var3 * var1);
            float var5 = var2.prevStrideDistance + (var2.strideDistance - var2.prevStrideDistance) * var1;
            float var6 = var2.field_6752 + (var2.field_6753 - var2.field_6752) * var1;
            GL11.glTranslatef(MathHelper.sin(var4 * (float) Math.PI) * var5 * 0.5F, -Math.abs(MathHelper.cos(var4 * (float) Math.PI) * var5), 0.0F);
            GL11.glRotatef(MathHelper.sin(var4 * (float) Math.PI) * var5 * 3.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(Math.abs(MathHelper.cos(var4 * (float) Math.PI - 0.2F) * var5) * 5.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var6, 1.0F, 0.0F, 0.0F);
        }
    }

    private void transformCamera(float var1) {
        LivingEntity var2 = this.client.field_6279;
        float var3 = var2.heightOffset - 1.62F;
        double var4 = var2.prevX + (var2.x - var2.prevX) * var1;
        double var6 = var2.prevY + (var2.y - var2.prevY) * var1 - var3;
        double var8 = var2.prevZ + (var2.z - var2.prevZ) * var1;
        GL11.glRotatef(this.field_1827 + (this.field_1826 - this.field_1827) * var1, 0.0F, 0.0F, 1.0F);
        if (var2.isSleeping()) {
            var3 = (float)(var3 + 1.0);
            GL11.glTranslatef(0.0F, 0.3F, 0.0F);
            if (!this.client.options.field_955) {
                Block var10 = this.client.world.getBlock(MathHelper.floor(var2.x), MathHelper.floor(var2.y), MathHelper.floor(var2.z));
                if (var10 == Blocks.BED) {
                    int var11 = this.client.world.getBlockData(MathHelper.floor(var2.x), MathHelper.floor(var2.y), MathHelper.floor(var2.z));
                    int var12 = var11 & 3;
                    GL11.glRotatef(var12 * 90, 0.0F, 1.0F, 0.0F);
                }

                GL11.glRotatef(var2.prevYaw + (var2.yaw - var2.prevYaw) * var1 + 180.0F, 0.0F, -1.0F, 0.0F);
                GL11.glRotatef(var2.prevPitch + (var2.pitch - var2.prevPitch) * var1, -1.0F, 0.0F, 0.0F);
            }
        } else if (this.client.options.perspective > 0) {
            double var30 = this.lastThirdPersonDistance + (this.thirdPersonDistance - this.lastThirdPersonDistance) * var1;
            if (this.client.options.field_955) {
                float var31 = this.field_1816 + (this.field_1815 - this.field_1816) * var1;
                float var13 = this.field_1818 + (this.field_1817 - this.field_1818) * var1;
                GL11.glTranslatef(0.0F, 0.0F, (float)(-var30));
                GL11.glRotatef(var13, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(var31, 0.0F, 1.0F, 0.0F);
            } else {
                float var32 = var2.yaw;
                float var33 = var2.pitch;
                if (this.client.options.perspective == 2) {
                    var33 += 180.0F;
                }

                double var14 = -MathHelper.sin(var32 / 180.0F * (float) Math.PI) * MathHelper.cos(var33 / 180.0F * (float) Math.PI) * var30;
                double var16 = MathHelper.cos(var32 / 180.0F * (float) Math.PI) * MathHelper.cos(var33 / 180.0F * (float) Math.PI) * var30;
                double var18 = -MathHelper.sin(var33 / 180.0F * (float) Math.PI) * var30;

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
                            this.client.world.method_22399().method_22408(var4 + var21, var6 + var22, var8 + var23),
                            this.client.world.method_22399().method_22408(var4 - var14 + var21 + var23, var6 - var18 + var22, var8 - var16 + var23)
                        );
                    if (var24 != null) {
                        double var25 = var24.pos.distanceTo(this.client.world.method_22399().method_22408(var4, var6, var8));
                        if (var25 < var30) {
                            var30 = var25;
                        }
                    }
                }

                if (this.client.options.perspective == 2) {
                    GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                GL11.glRotatef(var2.pitch - var33, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(var2.yaw - var32, 0.0F, 1.0F, 0.0F);
                GL11.glTranslatef(0.0F, 0.0F, (float)(-var30));
                GL11.glRotatef(var32 - var2.yaw, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(var33 - var2.pitch, 1.0F, 0.0F, 0.0F);
            }
        } else {
            GL11.glTranslatef(0.0F, 0.0F, -0.1F);
        }

        if (!this.client.options.field_955) {
            GL11.glRotatef(var2.prevPitch + (var2.pitch - var2.prevPitch) * var1, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(var2.prevYaw + (var2.yaw - var2.prevYaw) * var1 + 180.0F, 0.0F, 1.0F, 0.0F);
        }

        GL11.glTranslatef(0.0F, var3, 0.0F);
        var4 = var2.prevX + (var2.x - var2.prevX) * var1;
        var6 = var2.prevY + (var2.y - var2.prevY) * var1 - var3;
        var8 = var2.prevZ + (var2.z - var2.prevZ) * var1;
        this.thickFog = this.client.worldRenderer.hasThickFog(var4, var6, var8, var1);
    }

    private void setupCamera(float var1, int var2) {
        this.viewDistance = this.client.options.viewDistance * 16;
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        float var3 = 0.07F;
        if (this.client.options.anaglyph3d) {
            GL11.glTranslatef(-(var2 * 2 - 1) * var3, 0.0F, 0.0F);
        }

        if (this.zoom != 1.0) {
            GL11.glTranslatef((float)this.zoomX, (float)(-this.zoomY), 0.0F);
            GL11.glScaled(this.zoom, this.zoom, 1.0);
        }

        Project.gluPerspective(this.getFov(var1, true), (float)this.client.width / this.client.height, 0.05F, this.viewDistance * 2.0F);
        if (this.client.interactionManager.isSpectator()) {
            float var4 = 0.6666667F;
            GL11.glScalef(1.0F, var4, 1.0F);
        }

        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        if (this.client.options.anaglyph3d) {
            GL11.glTranslatef((var2 * 2 - 1) * 0.1F, 0.0F, 0.0F);
        }

        this.bobViewWhenHurt(var1);
        if (this.client.options.bobView) {
            this.bobView(var1);
        }

        float var7 = this.client.field_3805.lastTimeInPortal + (this.client.field_3805.timeInPortal - this.client.field_3805.lastTimeInPortal) * var1;
        if (var7 > 0.0F) {
            byte var5 = 20;
            if (this.client.field_3805.hasStatusEffect(StatusEffect.NAUSEA)) {
                var5 = 7;
            }

            float var6 = 5.0F / (var7 * var7 + 5.0F) - var7 * 0.04F;
            var6 *= var6;
            GL11.glRotatef((this.ticks + var1) * var5, 0.0F, 1.0F, 1.0F);
            GL11.glScalef(1.0F / var6, 1.0F, 1.0F);
            GL11.glRotatef(-(this.ticks + var1) * var5, 0.0F, 1.0F, 1.0F);
        }

        this.transformCamera(var1);
        if (this.field_1859 > 0) {
            int var8 = this.field_1859 - 1;
            if (var8 == 1) {
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var8 == 2) {
                GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var8 == 3) {
                GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            }

            if (var8 == 4) {
                GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            }

            if (var8 == 5) {
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            }
        }
    }

    private void renderHand(float var1, int var2) {
        if (this.field_1859 <= 0) {
            GL11.glMatrixMode(5889);
            GL11.glLoadIdentity();
            float var3 = 0.07F;
            if (this.client.options.anaglyph3d) {
                GL11.glTranslatef(-(var2 * 2 - 1) * var3, 0.0F, 0.0F);
            }

            if (this.zoom != 1.0) {
                GL11.glTranslatef((float)this.zoomX, (float)(-this.zoomY), 0.0F);
                GL11.glScaled(this.zoom, this.zoom, 1.0);
            }

            Project.gluPerspective(this.getFov(var1, false), (float)this.client.width / this.client.height, 0.05F, this.viewDistance * 2.0F);
            if (this.client.interactionManager.isSpectator()) {
                float var4 = 0.6666667F;
                GL11.glScalef(1.0F, var4, 1.0F);
            }

            GL11.glMatrixMode(5888);
            GL11.glLoadIdentity();
            if (this.client.options.anaglyph3d) {
                GL11.glTranslatef((var2 * 2 - 1) * 0.1F, 0.0F, 0.0F);
            }

            GL11.glPushMatrix();
            this.bobViewWhenHurt(var1);
            if (this.client.options.bobView) {
                this.bobView(var1);
            }

            if (this.client.options.perspective == 0
                && !this.client.field_6279.isSleeping()
                && !this.client.options.hudHidden
                && !this.client.interactionManager.isSpectator()) {
                this.beforeWorldRender(var1);
                this.firstPersonRenderer.renderArmHoldingItem(var1);
                this.afterWorldRender(var1);
            }

            GL11.glPopMatrix();
            if (this.client.options.perspective == 0 && !this.client.field_6279.isSleeping()) {
                this.firstPersonRenderer.renderOverlays(var1);
                this.bobViewWhenHurt(var1);
            }

            if (this.client.options.bobView) {
                this.bobView(var1);
            }
        }
    }

    public void afterWorldRender(double var1) {
        GLX.gl13ActiveTexture(GLX.lightmapTextureUnit);
        GL11.glDisable(3553);
        GLX.gl13ActiveTexture(GLX.textureUnit);
    }

    public void beforeWorldRender(double var1) {
        GLX.gl13ActiveTexture(GLX.lightmapTextureUnit);
        GL11.glMatrixMode(5890);
        GL11.glLoadIdentity();
        float var3 = 0.00390625F;
        GL11.glScalef(var3, var3, var3);
        GL11.glTranslatef(8.0F, 8.0F, 8.0F);
        GL11.glMatrixMode(5888);
        this.client.getTextureManager().bindTexture(this.lightmapTextureId);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glTexParameteri(3553, 10242, 10496);
        GL11.glTexParameteri(3553, 10243, 10496);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glEnable(3553);
        GLX.gl13ActiveTexture(GLX.textureUnit);
    }

    private void tickLightmap() {
        this.field_1848 = (float)(this.field_1848 + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.field_1850 = (float)(this.field_1850 + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.field_1848 = (float)(this.field_1848 * 0.9);
        this.field_1850 = (float)(this.field_1850 * 0.9);
        this.lightmapFlicker = this.lightmapFlicker + (this.field_1848 - this.lightmapFlicker) * 1.0F;
        this.field_1849 = this.field_1849 + (this.field_1850 - this.field_1849) * 1.0F;
        this.lightmapDirty = true;
    }

    private void updateLightmap(float var1) {
        ClientWorld var2 = this.client.world;
        if (var2 != null) {
            for (int var3 = 0; var3 < 256; var3++) {
                float var4 = var2.method_3649(1.0F) * 0.95F + 0.05F;
                float var5 = var2.dimension.lightLevelToBrightness[var3 / 16] * var4;
                float var6 = var2.dimension.lightLevelToBrightness[var3 % 16] * (this.lightmapFlicker * 0.1F + 1.5F);
                if (var2.field_4553 > 0) {
                    var5 = var2.dimension.lightLevelToBrightness[var3 / 16];
                }

                float var7 = var5 * (var2.method_3649(1.0F) * 0.65F + 0.35F);
                float var8 = var5 * (var2.method_3649(1.0F) * 0.65F + 0.35F);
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

                if (var2.dimension.dimensionType == 1) {
                    var13 = 0.22F + var10 * 0.75F;
                    var14 = 0.28F + var11 * 0.75F;
                    var15 = 0.25F + var12 * 0.75F;
                }

                if (this.client.field_3805.hasStatusEffect(StatusEffect.NIGHTVISION)) {
                    float var33 = this.method_4301(this.client.field_3805, var1);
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

                float var34 = this.client.options.gamma;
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
                this.lightmapTexturePixels[var3] = var20 << 24 | var21 << 16 | var22 << 8 | var23;
            }

            this.lightmapTexture.upload();
            this.lightmapDirty = false;
        }
    }

    private float method_4301(PlayerEntity var1, float var2) {
        int var3 = var1.getEffectInstance(StatusEffect.NIGHTVISION).getDuration();
        return var3 > 200 ? 1.0F : 0.7F + MathHelper.sin((var3 - var2) * (float) Math.PI * 0.2F) * 0.3F;
    }

    public void renderGui(float var1) {
        this.client.profiler.push("lightTex");
        if (this.lightmapDirty) {
            this.updateLightmap(var1);
        }

        this.client.profiler.pop();
        boolean var2 = Display.isActive();
        if (!var2 && this.client.options.pauseOnLostFocus && (!this.client.options.touchscreen || !Mouse.isButtonDown(1))) {
            if (MinecraftClient.getTime() - this.lastWindowFocusedTime > 500L) {
                this.client.openGameMenuScreen();
            }
        } else {
            this.lastWindowFocusedTime = MinecraftClient.getTime();
        }

        this.client.profiler.push("mouse");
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
                this.client.field_3805.increaseTransforms(var5, var6 * var7);
            } else {
                this.client.field_3805.increaseTransforms(var5, var6 * var7);
            }
        }

        this.client.profiler.pop();
        if (!this.client.skipGameRender) {
            anaglyphEnabled = this.client.options.anaglyph3d;
            Window var13 = new Window(this.client.options, this.client.width, this.client.height);
            int var14 = var13.getWidth();
            int var16 = var13.getHeight();
            int var18 = Mouse.getX() * var14 / this.client.width;
            int var19 = var16 - Mouse.getY() * var16 / this.client.height - 1;
            int var20 = this.client.options.maxFramerate;
            if (this.client.world != null) {
                this.client.profiler.push("level");
                if (this.client.isFramerateValid()) {
                    this.renderWorld(var1, this.lastWorldRenderNanoTime + 1000000000 / var20);
                } else {
                    this.renderWorld(var1, 0L);
                }

                if (GLX.shadersSupported) {
                    if (this.shader != null) {
                        GL11.glMatrixMode(5890);
                        GL11.glPushMatrix();
                        GL11.glLoadIdentity();
                        this.shader.render(var1);
                        GL11.glPopMatrix();
                    }

                    this.client.getFramebuffer().bind(true);
                }

                this.lastWorldRenderNanoTime = System.nanoTime();
                this.client.profiler.swap("gui");
                if (!this.client.options.hudHidden || this.client.currentScreen != null) {
                    GL11.glAlphaFunc(516, 0.1F);
                    this.client.inGameHud.render(var1, this.client.currentScreen != null, var18, var19);
                }

                this.client.profiler.pop();
            } else {
                GL11.glViewport(0, 0, this.client.width, this.client.height);
                GL11.glMatrixMode(5889);
                GL11.glLoadIdentity();
                GL11.glMatrixMode(5888);
                GL11.glLoadIdentity();
                this.setupHudMatrixMode();
                this.lastWorldRenderNanoTime = System.nanoTime();
            }

            if (this.client.currentScreen != null) {
                GL11.glClear(256);

                try {
                    this.client.currentScreen.method_21925(var18, var19, var1);
                } catch (Throwable var12) {
                    CrashReport var10 = CrashReport.create(var12, "Rendering screen");
                    CrashReportSection var11 = var10.addElement("Screen render details");
                    var11.add("Screen name", new RendererScreenNameProvider(this));
                    var11.add("Mouse location", new MouseLocationProvider(this, var18, var19));
                    var11.add("Screen size", new ScreenSizeProvider(this, var13));
                    throw new CrashException(var10);
                }
            }
        }
    }

    public void renderStreamIndicator(float var1) {
        this.setupHudMatrixMode();
        Window var2 = new Window(this.client.options, this.client.width, this.client.height);
        int var3 = var2.getWidth();
        int var4 = var2.getHeight();
        this.client.inGameHud.method_6673(var3, var4);
    }

    public void renderWorld(float var1, long var2) {
        this.client.profiler.push("lightTex");
        if (this.lightmapDirty) {
            this.updateLightmap(var1);
        }

        GL11.glEnable(2884);
        GL11.glEnable(2929);
        GL11.glEnable(3008);
        GL11.glAlphaFunc(516, 0.5F);
        if (this.client.field_6279 == null) {
            this.client.field_6279 = this.client.field_3805;
        }

        this.client.profiler.swap("pick");
        this.updateTargetedEntity(var1);
        LivingEntity var4 = this.client.field_6279;
        WorldRenderer var5 = this.client.worldRenderer;
        ParticleManager var6 = this.client.particleManager;
        double var7 = var4.prevTickX + (var4.x - var4.prevTickX) * var1;
        double var9 = var4.prevTickY + (var4.y - var4.prevTickY) * var1;
        double var11 = var4.prevTickZ + (var4.z - var4.prevTickZ) * var1;
        this.client.profiler.swap("center");

        for (int var13 = 0; var13 < 2; var13++) {
            if (this.client.options.anaglyph3d) {
                anaglyphFilter = var13;
                if (anaglyphFilter == 0) {
                    GL11.glColorMask(false, true, true, false);
                } else {
                    GL11.glColorMask(true, false, false, false);
                }
            }

            this.client.profiler.swap("clear");
            GL11.glViewport(0, 0, this.client.width, this.client.height);
            this.updateFog(var1);
            GL11.glClear(16640);
            GL11.glEnable(2884);
            this.client.profiler.swap("camera");
            this.setupCamera(var1, var13);
            Camera.update(this.client.field_3805, this.client.options.perspective == 2);
            this.client.profiler.swap("frustrum");
            Frustum.getInstance();
            if (this.client.options.viewDistance >= 4) {
                this.renderFog(-1, var1);
                this.client.profiler.swap("sky");
                var5.renderSky(var1);
            }

            GL11.glEnable(2912);
            this.renderFog(1, var1);
            if (this.client.options.ao != 0) {
                GL11.glShadeModel(7425);
            }

            this.client.profiler.swap("culling");
            CullingCameraView var14 = new CullingCameraView();
            var14.setPos(var7, var9, var11);
            this.client.worldRenderer.method_1373(var14, var1);
            if (var13 == 0) {
                this.client.profiler.swap("updatechunks");

                while (!this.client.worldRenderer.method_1375(var4, false) && var2 != 0L) {
                    long var15 = var2 - System.nanoTime();
                    if (var15 < 0L || var15 > 1000000000L) {
                        break;
                    }
                }
            }

            if (var4.y < 128.0) {
                this.method_4300(var5, var1);
            }

            this.client.profiler.swap("prepareterrain");
            this.renderFog(0, var1);
            GL11.glEnable(2912);
            this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            DiffuseLighting.disable();
            this.client.profiler.swap("terrain");
            GL11.glMatrixMode(5888);
            GL11.glPushMatrix();
            var5.method_1374(var4, 0, var1);
            GL11.glShadeModel(7424);
            GL11.glAlphaFunc(516, 0.1F);
            if (this.field_1859 == 0) {
                GL11.glMatrixMode(5888);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                DiffuseLighting.enableNormally();
                this.client.profiler.swap("entities");
                var5.method_6887(var4, var14, var1);
                DiffuseLighting.disable();
                this.afterWorldRender(var1);
                GL11.glMatrixMode(5888);
                GL11.glPopMatrix();
                GL11.glPushMatrix();
                if (this.client.result != null && var4.isSubmergedIn(Material.WATER) && var4 instanceof PlayerEntity && !this.client.options.hudHidden) {
                    PlayerEntity var17 = (PlayerEntity)var4;
                    GL11.glDisable(3008);
                    this.client.profiler.swap("outline");
                    var5.drawBlockOutline(var17, this.client.result, 0, var1);
                    GL11.glEnable(3008);
                }
            }

            GL11.glMatrixMode(5888);
            GL11.glPopMatrix();
            if (this.zoom == 1.0
                && var4 instanceof PlayerEntity
                && !this.client.options.hudHidden
                && this.client.result != null
                && !var4.isSubmergedIn(Material.WATER)) {
                PlayerEntity var18 = (PlayerEntity)var4;
                GL11.glDisable(3008);
                this.client.profiler.swap("outline");
                var5.drawBlockOutline(var18, this.client.result, 0, var1);
                GL11.glEnable(3008);
            }

            this.client.profiler.swap("destroyProgress");
            GL11.glEnable(3042);
            GLX.glBlendFuncSeparate(770, 1, 1, 0);
            var5.method_1372(Tessellator.INSTANCE, (PlayerEntity)var4, var1);
            GL11.glDisable(3042);
            if (this.field_1859 == 0) {
                this.beforeWorldRender(var1);
                this.client.profiler.swap("litParticles");
                var6.method_1299(var4, var1);
                DiffuseLighting.disable();
                this.renderFog(0, var1);
                this.client.profiler.swap("particles");
                var6.renderParticles(var4, var1);
                this.afterWorldRender(var1);
            }

            GL11.glDepthMask(false);
            GL11.glEnable(2884);
            this.client.profiler.swap("weather");
            this.renderWeather(var1);
            GL11.glDepthMask(true);
            GL11.glDisable(3042);
            GL11.glEnable(2884);
            GLX.glBlendFuncSeparate(770, 771, 1, 0);
            GL11.glAlphaFunc(516, 0.1F);
            this.renderFog(0, var1);
            GL11.glEnable(3042);
            GL11.glDepthMask(false);
            this.client.getTextureManager().bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
            if (this.client.options.fancyGraphics) {
                this.client.profiler.swap("water");
                if (this.client.options.ao != 0) {
                    GL11.glShadeModel(7425);
                }

                GL11.glEnable(3042);
                GLX.glBlendFuncSeparate(770, 771, 1, 0);
                if (this.client.options.anaglyph3d) {
                    if (anaglyphFilter == 0) {
                        GL11.glColorMask(false, true, true, true);
                    } else {
                        GL11.glColorMask(true, false, false, true);
                    }

                    var5.method_1374(var4, 1, var1);
                } else {
                    var5.method_1374(var4, 1, var1);
                }

                GL11.glDisable(3042);
                GL11.glShadeModel(7424);
            } else {
                this.client.profiler.swap("water");
                var5.method_1374(var4, 1, var1);
            }

            GL11.glDepthMask(true);
            GL11.glEnable(2884);
            GL11.glDisable(3042);
            GL11.glDisable(2912);
            if (var4.y >= 128.0) {
                this.client.profiler.swap("aboveClouds");
                this.method_4300(var5, var1);
            }

            this.client.profiler.swap("hand");
            if (this.zoom == 1.0) {
                GL11.glClear(256);
                this.renderHand(var1, var13);
            }

            if (!this.client.options.anaglyph3d) {
                this.client.profiler.pop();
                return;
            }
        }

        GL11.glColorMask(true, true, true, false);
        this.client.profiler.pop();
    }

    private void method_4300(WorldRenderer var1, float var2) {
        if (this.client.options.method_876()) {
            this.client.profiler.swap("clouds");
            GL11.glPushMatrix();
            this.renderFog(0, var2);
            GL11.glEnable(2912);
            var1.method_1377(var2);
            GL11.glDisable(2912);
            this.renderFog(1, var2);
            GL11.glPopMatrix();
        }
    }

    private void tickRainSplashing() {
        float var1 = this.client.world.getRainGradient(1.0F);
        if (!this.client.options.fancyGraphics) {
            var1 /= 2.0F;
        }

        if (var1 != 0.0F) {
            this.random.setSeed(this.ticks * 312987231L);
            LivingEntity var2 = this.client.field_6279;
            ClientWorld var3 = this.client.world;
            int var4 = MathHelper.floor(var2.x);
            int var5 = MathHelper.floor(var2.y);
            int var6 = MathHelper.floor(var2.z);
            byte var7 = 10;
            double var8 = 0.0;
            double var10 = 0.0;
            double var12 = 0.0;
            int var14 = 0;
            int var15 = (int)(100.0F * var1 * var1);
            if (this.client.options.particle == 1) {
                var15 >>= 1;
            } else if (this.client.options.particle == 2) {
                var15 = 0;
            }

            for (int var16 = 0; var16 < var15; var16++) {
                int var17 = var4 + this.random.nextInt(var7) - this.random.nextInt(var7);
                int var18 = var6 + this.random.nextInt(var7) - this.random.nextInt(var7);
                int var19 = var3.getSurfaceY(var17, var18);
                Block var20 = var3.getBlock(var17, var19 - 1, var18);
                Biome var21 = var3.getBiome(var17, var18);
                if (var19 <= var5 + var7 && var19 >= var5 - var7 && var21.method_3830() && var21.method_6418(var17, var19, var18) >= 0.15F) {
                    float var22 = this.random.nextFloat();
                    float var23 = this.random.nextFloat();
                    if (var20.getMaterial() == Material.LAVA) {
                        this.client
                            .particleManager
                            .addParticle(new FireSmokeParticle(var3, var17 + var22, var19 + 0.1F - var20.getMinY(), var18 + var23, 0.0, 0.0, 0.0));
                    } else if (var20.getMaterial() != Material.AIR) {
                        if (this.random.nextInt(++var14) == 0) {
                            var8 = var17 + var22;
                            var10 = var19 + 0.1F - var20.getMinY();
                            var12 = var18 + var23;
                        }

                        this.client.particleManager.addParticle(new RainSplashParticle(var3, var17 + var22, var19 + 0.1F - var20.getMinY(), var18 + var23));
                    }
                }
            }

            if (var14 > 0 && this.random.nextInt(3) < this.weatherSoundAttempts++) {
                this.weatherSoundAttempts = 0;
                if (var10 > var2.y + 1.0 && var3.getSurfaceY(MathHelper.floor(var2.x), MathHelper.floor(var2.z)) > MathHelper.floor(var2.y)) {
                    this.client.world.playSound(var8, var10, var12, "ambient.weather.rain", 0.1F, 0.5F, false);
                } else {
                    this.client.world.playSound(var8, var10, var12, "ambient.weather.rain", 0.2F, 1.0F, false);
                }
            }
        }
    }

    protected void renderWeather(float var1) {
        float var2 = this.client.world.getRainGradient(var1);
        if (!(var2 <= 0.0F)) {
            this.beforeWorldRender(var1);
            if (this.field_1851 == null) {
                this.field_1851 = new float[1024];
                this.field_1852 = new float[1024];

                for (int var3 = 0; var3 < 32; var3++) {
                    for (int var4 = 0; var4 < 32; var4++) {
                        float var5 = var4 - 16;
                        float var6 = var3 - 16;
                        float var7 = MathHelper.sqrt(var5 * var5 + var6 * var6);
                        this.field_1851[var3 << 5 | var4] = -var6 / var7;
                        this.field_1852[var3 << 5 | var4] = var5 / var7;
                    }
                }
            }

            LivingEntity var41 = this.client.field_6279;
            ClientWorld var42 = this.client.world;
            int var43 = MathHelper.floor(var41.x);
            int var44 = MathHelper.floor(var41.y);
            int var45 = MathHelper.floor(var41.z);
            Tessellator var8 = Tessellator.INSTANCE;
            GL11.glDisable(2884);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GL11.glEnable(3042);
            GLX.glBlendFuncSeparate(770, 771, 1, 0);
            GL11.glAlphaFunc(516, 0.1F);
            double var9 = var41.prevTickX + (var41.x - var41.prevTickX) * var1;
            double var11 = var41.prevTickY + (var41.y - var41.prevTickY) * var1;
            double var13 = var41.prevTickZ + (var41.z - var41.prevTickZ) * var1;
            int var15 = MathHelper.floor(var11);
            byte var16 = 5;
            if (this.client.options.fancyGraphics) {
                var16 = 10;
            }

            boolean var17 = false;
            byte var18 = -1;
            float var19 = this.ticks + var1;
            if (this.client.options.fancyGraphics) {
                var16 = 10;
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            var17 = false;

            for (int var20 = var45 - var16; var20 <= var45 + var16; var20++) {
                for (int var21 = var43 - var16; var21 <= var43 + var16; var21++) {
                    int var22 = (var20 - var45 + 16) * 32 + var21 - var43 + 16;
                    float var23 = this.field_1851[var22] * 0.5F;
                    float var24 = this.field_1852[var22] * 0.5F;
                    Biome var25 = var42.getBiome(var21, var20);
                    if (var25.method_3830() || var25.isMutated()) {
                        int var26 = var42.getSurfaceY(var21, var20);
                        int var27 = var44 - var16;
                        int var28 = var44 + var16;
                        if (var27 < var26) {
                            var27 = var26;
                        }

                        if (var28 < var26) {
                            var28 = var26;
                        }

                        float var29 = 1.0F;
                        int var30 = var26;
                        if (var30 < var15) {
                            var30 = var15;
                        }

                        if (var27 != var28) {
                            this.random.setSeed(var21 * var21 * 3121 + var21 * 45238971 ^ var20 * var20 * 418711 + var20 * 13761);
                            float var31 = var25.method_6418(var21, var27, var20);
                            if (var42.getBiomeSource().method_3852(var31, var26) >= 0.15F) {
                                if (var18 != 0) {
                                    if (var18 >= 0) {
                                        var8.end();
                                    }

                                    var18 = 0;
                                    this.client.getTextureManager().bindTexture(RAIN_TEXTURE);
                                    var8.begin();
                                }

                                float var32 = ((this.ticks + var21 * var21 * 3121 + var21 * 45238971 + var20 * var20 * 418711 + var20 * 13761 & 31) + var1)
                                    / 32.0F
                                    * (3.0F + this.random.nextFloat());
                                double var33 = var21 + 0.5F - var41.x;
                                double var35 = var20 + 0.5F - var41.z;
                                float var37 = MathHelper.sqrt(var33 * var33 + var35 * var35) / var16;
                                float var38 = 1.0F;
                                var8.setLight(var42.getLightmapCoordinates(var21, var30, var20, 0));
                                var8.color(var38, var38, var38, ((1.0F - var37 * var37) * 0.5F + 0.5F) * var2);
                                var8.offset(-var9 * 1.0, -var11 * 1.0, -var13 * 1.0);
                                var8.vertex(var21 - var23 + 0.5, var27, var20 - var24 + 0.5, 0.0F * var29, var27 * var29 / 4.0F + var32 * var29);
                                var8.vertex(var21 + var23 + 0.5, var27, var20 + var24 + 0.5, 1.0F * var29, var27 * var29 / 4.0F + var32 * var29);
                                var8.vertex(var21 + var23 + 0.5, var28, var20 + var24 + 0.5, 1.0F * var29, var28 * var29 / 4.0F + var32 * var29);
                                var8.vertex(var21 - var23 + 0.5, var28, var20 - var24 + 0.5, 0.0F * var29, var28 * var29 / 4.0F + var32 * var29);
                                var8.offset(0.0, 0.0, 0.0);
                            } else {
                                if (var18 != 1) {
                                    if (var18 >= 0) {
                                        var8.end();
                                    }

                                    var18 = 1;
                                    this.client.getTextureManager().bindTexture(SNOW_TEXTURE);
                                    var8.begin();
                                }

                                float var47 = ((this.ticks & 511) + var1) / 512.0F;
                                float var48 = this.random.nextFloat() + var19 * 0.01F * (float)this.random.nextGaussian();
                                float var34 = this.random.nextFloat() + var19 * (float)this.random.nextGaussian() * 0.001F;
                                double var49 = var21 + 0.5F - var41.x;
                                double var50 = var20 + 0.5F - var41.z;
                                float var39 = MathHelper.sqrt(var49 * var49 + var50 * var50) / var16;
                                float var40 = 1.0F;
                                var8.setLight((var42.getLightmapCoordinates(var21, var30, var20, 0) * 3 + 15728880) / 4);
                                var8.color(var40, var40, var40, ((1.0F - var39 * var39) * 0.3F + 0.5F) * var2);
                                var8.offset(-var9 * 1.0, -var11 * 1.0, -var13 * 1.0);
                                var8.vertex(var21 - var23 + 0.5, var27, var20 - var24 + 0.5, 0.0F * var29 + var48, var27 * var29 / 4.0F + var47 * var29 + var34);
                                var8.vertex(var21 + var23 + 0.5, var27, var20 + var24 + 0.5, 1.0F * var29 + var48, var27 * var29 / 4.0F + var47 * var29 + var34);
                                var8.vertex(var21 + var23 + 0.5, var28, var20 + var24 + 0.5, 1.0F * var29 + var48, var28 * var29 / 4.0F + var47 * var29 + var34);
                                var8.vertex(var21 - var23 + 0.5, var28, var20 - var24 + 0.5, 0.0F * var29 + var48, var28 * var29 / 4.0F + var47 * var29 + var34);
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
            this.afterWorldRender(var1);
        }
    }

    public void setupHudMatrixMode() {
        Window var1 = new Window(this.client.options, this.client.width, this.client.height);
        GL11.glClear(256);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, var1.getScaledWidth(), var1.getScaledHeight(), 0.0, 1000.0, 3000.0);
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
    }

    private void updateFog(float var1) {
        ClientWorld var2 = this.client.world;
        LivingEntity var3 = this.client.field_6279;
        float var4 = 0.25F + 0.75F * this.client.options.viewDistance / 16.0F;
        var4 = 1.0F - (float)Math.pow(var4, 0.25);
        Vec3d var5 = var2.method_3631(this.client.field_6279, var1);
        float var6 = (float)var5.x;
        float var7 = (float)var5.y;
        float var8 = (float)var5.z;
        Vec3d var9 = var2.getFogColor(var1);
        this.fogRed = (float)var9.x;
        this.fogGreen = (float)var9.y;
        this.fogBlue = (float)var9.z;
        if (this.client.options.viewDistance >= 4) {
            Vec3d var10 = MathHelper.sin(var2.getSkyAngleRadians(var1)) > 0.0F
                ? var2.method_22399().method_22408(-1.0, 0.0, 0.0)
                : var2.method_22399().method_22408(1.0, 0.0, 0.0);
            float var11 = (float)var3.method_6146(var1).dotProduct(var10);
            if (var11 < 0.0F) {
                var11 = 0.0F;
            }

            if (var11 > 0.0F) {
                float[] var12 = var2.dimension.getBackgroundColor(var2.getSkyAngle(var1), var1);
                if (var12 != null) {
                    var11 *= var12[3];
                    this.fogRed = this.fogRed * (1.0F - var11) + var12[0] * var11;
                    this.fogGreen = this.fogGreen * (1.0F - var11) + var12[1] * var11;
                    this.fogBlue = this.fogBlue * (1.0F - var11) + var12[2] * var11;
                }
            }
        }

        this.fogRed = this.fogRed + (var6 - this.fogRed) * var4;
        this.fogGreen = this.fogGreen + (var7 - this.fogGreen) * var4;
        this.fogBlue = this.fogBlue + (var8 - this.fogBlue) * var4;
        float var20 = var2.getRainGradient(var1);
        if (var20 > 0.0F) {
            float var22 = 1.0F - var20 * 0.5F;
            float var24 = 1.0F - var20 * 0.4F;
            this.fogRed *= var22;
            this.fogGreen *= var22;
            this.fogBlue *= var24;
        }

        float var23 = var2.getThunderGradient(var1);
        if (var23 > 0.0F) {
            float var25 = 1.0F - var23 * 0.5F;
            this.fogRed *= var25;
            this.fogGreen *= var25;
            this.fogBlue *= var25;
        }

        Block var26 = Camera.method_805(this.client.world, var3, var1);
        if (this.thickFog) {
            Vec3d var13 = var2.getCloudColor(var1);
            this.fogRed = (float)var13.x;
            this.fogGreen = (float)var13.y;
            this.fogBlue = (float)var13.z;
        } else if (var26.getMaterial() == Material.WATER) {
            float var27 = EnchantmentHelper.getKnockback(var3) * 0.2F;
            this.fogRed = 0.02F + var27;
            this.fogGreen = 0.02F + var27;
            this.fogBlue = 0.2F + var27;
        } else if (var26.getMaterial() == Material.LAVA) {
            this.fogRed = 0.6F;
            this.fogGreen = 0.1F;
            this.fogBlue = 0.0F;
        }

        float var28 = this.prevFogColor + (this.fogColor - this.prevFogColor) * var1;
        this.fogRed *= var28;
        this.fogGreen *= var28;
        this.fogBlue *= var28;
        double var14 = (var3.prevTickY + (var3.y - var3.prevTickY) * var1) * var2.dimension.method_3994();
        if (var3.hasStatusEffect(StatusEffect.BLINDNESS)) {
            int var16 = var3.getEffectInstance(StatusEffect.BLINDNESS).getDuration();
            if (var16 < 20) {
                var14 *= 1.0F - var16 / 20.0F;
            } else {
                var14 = 0.0;
            }
        }

        if (var14 < 1.0) {
            if (var14 < 0.0) {
                var14 = 0.0;
            }

            var14 *= var14;
            this.fogRed = (float)(this.fogRed * var14);
            this.fogGreen = (float)(this.fogGreen * var14);
            this.fogBlue = (float)(this.fogBlue * var14);
        }

        if (this.skyDarkness > 0.0F) {
            float var30 = this.lastSkyDarkness + (this.skyDarkness - this.lastSkyDarkness) * var1;
            this.fogRed = this.fogRed * (1.0F - var30) + this.fogRed * 0.7F * var30;
            this.fogGreen = this.fogGreen * (1.0F - var30) + this.fogGreen * 0.6F * var30;
            this.fogBlue = this.fogBlue * (1.0F - var30) + this.fogBlue * 0.6F * var30;
        }

        if (var3.hasStatusEffect(StatusEffect.NIGHTVISION)) {
            float var31 = this.method_4301(this.client.field_3805, var1);
            float var17 = 1.0F / this.fogRed;
            if (var17 > 1.0F / this.fogGreen) {
                var17 = 1.0F / this.fogGreen;
            }

            if (var17 > 1.0F / this.fogBlue) {
                var17 = 1.0F / this.fogBlue;
            }

            this.fogRed = this.fogRed * (1.0F - var31) + this.fogRed * var17 * var31;
            this.fogGreen = this.fogGreen * (1.0F - var31) + this.fogGreen * var17 * var31;
            this.fogBlue = this.fogBlue * (1.0F - var31) + this.fogBlue * var17 * var31;
        }

        if (this.client.options.anaglyph3d) {
            float var32 = (this.fogRed * 30.0F + this.fogGreen * 59.0F + this.fogBlue * 11.0F) / 100.0F;
            float var33 = (this.fogRed * 30.0F + this.fogGreen * 70.0F) / 100.0F;
            float var18 = (this.fogRed * 30.0F + this.fogBlue * 70.0F) / 100.0F;
            this.fogRed = var32;
            this.fogGreen = var33;
            this.fogBlue = var18;
        }

        GL11.glClearColor(this.fogRed, this.fogGreen, this.fogBlue, 0.0F);
    }

    private void renderFog(int var1, float var2) {
        LivingEntity var3 = this.client.field_6279;
        boolean var4 = false;
        if (var3 instanceof PlayerEntity) {
            var4 = ((PlayerEntity)var3).abilities.creativeMode;
        }

        if (var1 == 999) {
            GL11.glFog(2918, this.updateFogColorBuffer(0.0F, 0.0F, 0.0F, 1.0F));
            GL11.glFogi(2917, 9729);
            GL11.glFogf(2915, 0.0F);
            GL11.glFogf(2916, 8.0F);
            if (GLContext.getCapabilities().GL_NV_fog_distance) {
                GL11.glFogi(34138, 34139);
            }

            GL11.glFogf(2915, 0.0F);
        } else {
            GL11.glFog(2918, this.updateFogColorBuffer(this.fogRed, this.fogGreen, this.fogBlue, 1.0F));
            GL11.glNormal3f(0.0F, -1.0F, 0.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            Block var5 = Camera.method_805(this.client.world, var3, var2);
            if (var3.hasStatusEffect(StatusEffect.BLINDNESS)) {
                float var6 = 5.0F;
                int var7 = var3.getEffectInstance(StatusEffect.BLINDNESS).getDuration();
                if (var7 < 20) {
                    var6 = 5.0F + (this.viewDistance - 5.0F) * (1.0F - var7 / 20.0F);
                }

                GL11.glFogi(2917, 9729);
                if (var1 < 0) {
                    GL11.glFogf(2915, 0.0F);
                    GL11.glFogf(2916, var6 * 0.8F);
                } else {
                    GL11.glFogf(2915, var6 * 0.25F);
                    GL11.glFogf(2916, var6);
                }

                if (GLContext.getCapabilities().GL_NV_fog_distance) {
                    GL11.glFogi(34138, 34139);
                }
            } else if (this.thickFog) {
                GL11.glFogi(2917, 2048);
                GL11.glFogf(2914, 0.1F);
            } else if (var5.getMaterial() == Material.WATER) {
                GL11.glFogi(2917, 2048);
                if (var3.hasStatusEffect(StatusEffect.WATER_BREATHING)) {
                    GL11.glFogf(2914, 0.05F);
                } else {
                    GL11.glFogf(2914, 0.1F - EnchantmentHelper.getKnockback(var3) * 0.03F);
                }
            } else if (var5.getMaterial() == Material.LAVA) {
                GL11.glFogi(2917, 2048);
                GL11.glFogf(2914, 2.0F);
            } else {
                float var10 = this.viewDistance;
                if (this.client.world.dimension.hasVoidFog() && !var4) {
                    double var11 = ((var3.getLightmapCoordinates(var2) & 15728640) >> 20) / 16.0
                        + (var3.prevTickY + (var3.y - var3.prevTickY) * var2 + 4.0) / 32.0;
                    if (var11 < 1.0) {
                        if (var11 < 0.0) {
                            var11 = 0.0;
                        }

                        var11 *= var11;
                        float var9 = 100.0F * (float)var11;
                        if (var9 < 5.0F) {
                            var9 = 5.0F;
                        }

                        if (var10 > var9) {
                            var10 = var9;
                        }
                    }
                }

                GL11.glFogi(2917, 9729);
                if (var1 < 0) {
                    GL11.glFogf(2915, 0.0F);
                    GL11.glFogf(2916, var10);
                } else {
                    GL11.glFogf(2915, var10 * 0.75F);
                    GL11.glFogf(2916, var10);
                }

                if (GLContext.getCapabilities().GL_NV_fog_distance) {
                    GL11.glFogi(34138, 34139);
                }

                if (this.client.world.dimension.isFogThick((int)var3.x, (int)var3.z)) {
                    GL11.glFogf(2915, var10 * 0.05F);
                    GL11.glFogf(2916, Math.min(var10, 192.0F) * 0.5F);
                }
            }

            GL11.glEnable(2903);
            GL11.glColorMaterial(1028, 4608);
        }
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

