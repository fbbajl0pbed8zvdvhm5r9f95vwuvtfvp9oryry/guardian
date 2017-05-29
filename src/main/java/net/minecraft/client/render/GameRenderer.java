package net.minecraft.client.render;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.gson.JsonSyntaxException;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleManager;
import net.minecraft.client.Screenshot;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.shaders.ProgramManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.ResourceReloadListener;
import net.minecraft.client.util.SmoothUtil;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.Project;

@Environment(EnvType.CLIENT)
public class GameRenderer implements ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier RAIN_TEXTURE_LOCATION = new Identifier("textures/environment/rain.png");
    private static final Identifier SNOW_TEXTURE_LOCATION = new Identifier("textures/environment/snow.png");
    public static boolean anaglyphEnabled;
    public static int anaglyphFilter;
    private final Minecraft minecraft;
    private final ResourceManager resourceManager;
    private final Random random = new Random();
    private float renderDistance;
    public final ItemInHandRenderer itemInHandRenderer;
    private final MapRenderer mapRenderer;
    private int ticks;
    private Entity targetEntity;
    private final SmoothUtil smoothUtilMouseX = new SmoothUtil();
    private final SmoothUtil smoothUtilMouseY = new SmoothUtil();
    private final float oldCamPos = 4.0F;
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
    private long f_39012282;
    private long lastActiveTime = Minecraft.getTime();
    private long lastWorldRenderTime;
    private final DynamicTexture lightmapTexture;
    private final int[] lightMapPixels;
    private final Identifier lightMapTextureLocation;
    private boolean lightMapDirty;
    private float lightMapFlicker;
    private float lightMapFlickerTotal;
    private int weatherSoundAttempts;
    private final float[] rainSizeX = new float[1024];
    private final float[] rainSizeZ = new float[1024];
    private final FloatBuffer colorBuffer = MemoryTracker.createFloatBuffer(16);
    private float fogRed;
    private float fogGreen;
    private float fogBlue;
    private float lastFogBrightness;
    private float fogBrightness;
    private int hasNausea;
    private boolean debugCamera;
    private double zoom = 1.0;
    private double zoomX;
    private double zoomY;
    private ItemStack f_05130525;
    private int f_42941257;
    private float f_99409787;
    private float f_94132695;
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
    private boolean shadersEnabled;
    private int frameId;

    public GameRenderer(Minecraft minecraft, ResourceManager resourceManager) {
        this.minecraft = minecraft;
        this.resourceManager = resourceManager;
        this.itemInHandRenderer = minecraft.getItemInHandRenderer();
        this.mapRenderer = new MapRenderer(minecraft.getTextureManager());
        this.lightmapTexture = new DynamicTexture(16, 16);
        this.lightMapTextureLocation = minecraft.getTextureManager().register("lightMap", this.lightmapTexture);
        this.lightMapPixels = this.lightmapTexture.getPixels();
        this.shaderEffect = null;

        for (int i = 0; i < 32; i++) {
            for (int j = 0; j < 32; j++) {
                float f = j - 16;
                float g = i - 16;
                float h = MathHelper.sqrt(f * f + g * g);
                this.rainSizeX[i << 5 | j] = -g / h;
                this.rainSizeZ[i << 5 | j] = f / h;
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

    public void updateShader(@Nullable Entity entity) {
        if (GLX.usePostProcess) {
            if (this.shaderEffect != null) {
                this.shaderEffect.close();
            }

            this.shaderEffect = null;
            if (entity instanceof CreeperEntity) {
                this.loadShader(new Identifier("shaders/post/creeper.json"));
            } else if (entity instanceof SpiderEntity) {
                this.loadShader(new Identifier("shaders/post/spider.json"));
            } else if (entity instanceof EndermanEntity) {
                this.loadShader(new Identifier("shaders/post/invert.json"));
            }
        }
    }

    private void loadShader(Identifier identifier) {
        try {
            this.shaderEffect = new PostChain(this.minecraft.getTextureManager(), this.resourceManager, this.minecraft.getRenderTarget(), identifier);
            this.shaderEffect.resize(this.minecraft.width, this.minecraft.height);
            this.shadersEnabled = true;
        } catch (IOException iOException) {
            LOGGER.warn("Failed to load shader: {}", identifier, iOException);
            this.shaderIndex = SHADER_NONE;
            this.shadersEnabled = false;
        } catch (JsonSyntaxException jsonSyntaxException) {
            LOGGER.warn("Failed to load shader: {}", identifier, jsonSyntaxException);
            this.shaderIndex = SHADER_NONE;
            this.shadersEnabled = false;
        }
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        if (this.shaderEffect != null) {
            this.shaderEffect.close();
        }

        this.shaderEffect = null;
        if (this.shaderIndex == SHADER_NONE) {
            this.updateShader(this.minecraft.getCamera());
        } else {
            this.loadShader(SHADERS[this.shaderIndex]);
        }
    }

    public void tick() {
        if (GLX.usePostProcess && ProgramManager.getInstance() == null) {
            ProgramManager.createInstance();
        }

        this.tickFov();
        this.tickLightMap();
        this.lastFogBrightness = this.fogBrightness;
        this.newCamPos = 4.0F;
        if (this.minecraft.options.smoothCamera) {
            float f = this.minecraft.options.mouseSensitivity * 0.6F + 0.2F;
            float g = f * f * f * 8.0F;
            this.smoothMouseDX = this.smoothUtilMouseX.smooth(this.totalMouseDX, 0.05F * g);
            this.smoothMouseDY = this.smoothUtilMouseY.smooth(this.totalMouseDY, 0.05F * g);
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

        float h = this.minecraft.world.getBrightness(new BlockPos(this.minecraft.getCamera()));
        float i = this.minecraft.options.viewDistance / 32.0F;
        float j = h * (1.0F - i) + i;
        this.fogBrightness = this.fogBrightness + (j - this.fogBrightness) * 0.1F;
        this.ticks++;
        this.itemInHandRenderer.tick();
        this.tickRain();
        this.lastSkyDarkness = this.skyDarkness;
        if (this.minecraft.gui.getBossEventOverlay().hasScreenEffects()) {
            this.skyDarkness += 0.05F;
            if (this.skyDarkness > 1.0F) {
                this.skyDarkness = 1.0F;
            }
        } else if (this.skyDarkness > 0.0F) {
            this.skyDarkness -= 0.0125F;
        }

        if (this.f_42941257 > 0) {
            this.f_42941257--;
            if (this.f_42941257 == 0) {
                this.f_05130525 = null;
            }
        }
    }

    public PostChain getShader() {
        return this.shaderEffect;
    }

    public void onResolutionChanged(int i, int j) {
        if (GLX.usePostProcess) {
            if (this.shaderEffect != null) {
                this.shaderEffect.resize(i, j);
            }

            this.minecraft.worldRenderer.onResolutionChanged(i, j);
        }
    }

    public void pick(float f) {
        Entity entity = this.minecraft.getCamera();
        if (entity != null) {
            if (this.minecraft.world != null) {
                this.minecraft.profiler.push("pick");
                this.minecraft.targetEntity = null;
                double d = this.minecraft.interactionManager.getReach();
                this.minecraft.crosshairTarget = entity.rayTrace(d, f);
                Vec3d vec3d = entity.getEyePosition(f);
                boolean bl = false;
                int i = 3;
                double e = d;
                if (this.minecraft.interactionManager.hasExtendedReach()) {
                    e = 6.0;
                    d = e;
                } else {
                    if (e > 3.0) {
                        bl = true;
                    }

                    d = e;
                }

                if (this.minecraft.crosshairTarget != null) {
                    e = this.minecraft.crosshairTarget.facePos.distanceTo(vec3d);
                }

                Vec3d vec3d2 = entity.getRotationVec(1.0F);
                Vec3d vec3d3 = vec3d.add(vec3d2.x * d, vec3d2.y * d, vec3d2.z * d);
                this.targetEntity = null;
                Vec3d vec3d4 = null;
                float g = 1.0F;
                List<Entity> list = this.minecraft
                    .world
                    .getEntities(
                        entity,
                        entity.getShape().expanded(vec3d2.x * d, vec3d2.y * d, vec3d2.z * d).grown(1.0, 1.0, 1.0),
                        Predicates.and(EntityFilter.NOT_SPECTATOR, new Predicate<Entity>() {
                            public boolean apply(@Nullable Entity entity) {
                                return entity != null && entity.hasCollision();
                            }
                        })
                    );
                double h = e;

                for (int j = 0; j < list.size(); j++) {
                    Entity entity2 = list.get(j);
                    Box box = entity2.getShape().expand(entity2.getPickRadius());
                    HitResult hitResult = box.clip(vec3d, vec3d3);
                    if (box.contains(vec3d)) {
                        if (h >= 0.0) {
                            this.targetEntity = entity2;
                            vec3d4 = hitResult == null ? vec3d : hitResult.facePos;
                            h = 0.0;
                        }
                    } else if (hitResult != null) {
                        double k = vec3d.distanceTo(hitResult.facePos);
                        if (k < h || h == 0.0) {
                            if (entity2.getVehicle() == entity.getVehicle()) {
                                if (h == 0.0) {
                                    this.targetEntity = entity2;
                                    vec3d4 = hitResult.facePos;
                                }
                            } else {
                                this.targetEntity = entity2;
                                vec3d4 = hitResult.facePos;
                                h = k;
                            }
                        }
                    }
                }

                if (this.targetEntity != null && bl && vec3d.distanceTo(vec3d4) > 3.0) {
                    this.targetEntity = null;
                    this.minecraft.crosshairTarget = new HitResult(HitResult.Type.MISS, vec3d4, null, new BlockPos(vec3d4));
                }

                if (this.targetEntity != null && (h < e || this.minecraft.crosshairTarget == null)) {
                    this.minecraft.crosshairTarget = new HitResult(this.targetEntity, vec3d4);
                    if (this.targetEntity instanceof LivingEntity || this.targetEntity instanceof ItemFrameEntity) {
                        this.minecraft.targetEntity = this.targetEntity;
                    }
                }

                this.minecraft.profiler.pop();
            }
        }
    }

    private void tickFov() {
        float f = 1.0F;
        if (this.minecraft.getCamera() instanceof ClientPlayerEntity) {
            ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)this.minecraft.getCamera();
            f = clientPlayerEntity.getFovModifier();
        }

        this.lastFov = this.fov;
        this.fov = this.fov + (f - this.fov) * 0.5F;
        if (this.fov > 1.5F) {
            this.fov = 1.5F;
        }

        if (this.fov < 0.1F) {
            this.fov = 0.1F;
        }
    }

    private float getFov(float f, boolean bl) {
        if (this.debugCamera) {
            return 90.0F;
        }

        Entity entity = this.minecraft.getCamera();
        float g = 70.0F;
        if (bl) {
            g = this.minecraft.options.fov;
            g *= this.lastFov + (this.fov - this.lastFov) * f;
        }

        if (entity instanceof LivingEntity && ((LivingEntity)entity).getHealth() <= 0.0F) {
            float h = ((LivingEntity)entity).deathTicks + f;
            g /= (1.0F - 500.0F / (h + 500.0F)) * 2.0F + 1.0F;
        }

        BlockState blockState = Camera.getBlockInside(this.minecraft.world, entity, f);
        if (blockState.getMaterial() == Material.WATER) {
            g = g * 60.0F / 70.0F;
        }

        return g;
    }

    private void applyHurtCam(float f) {
        if (this.minecraft.getCamera() instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)this.minecraft.getCamera();
            float g = livingEntity.damagedTimer - f;
            if (livingEntity.getHealth() <= 0.0F) {
                float h = livingEntity.deathTicks + f;
                GlStateManager.rotatef(40.0F - 8000.0F / (h + 200.0F), 0.0F, 0.0F, 1.0F);
            }

            if (g < 0.0F) {
                return;
            }

            g /= livingEntity.damagedTime;
            g = MathHelper.sin(g * g * g * g * (float) Math.PI);
            float i = livingEntity.damagedSwingDir;
            GlStateManager.rotatef(-i, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(-g * 14.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotatef(i, 0.0F, 1.0F, 0.0F);
        }
    }

    private void applyViewBobbing(float f) {
        if (this.minecraft.getCamera() instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)this.minecraft.getCamera();
            float g = playerEntity.walkDistance - playerEntity.lastWalkDistance;
            float h = -(playerEntity.walkDistance + g * f);
            float i = playerEntity.lastBob + (playerEntity.bob - playerEntity.lastBob) * f;
            float j = playerEntity.lastTilt + (playerEntity.tilt - playerEntity.lastTilt) * f;
            GlStateManager.translatef(MathHelper.sin(h * (float) Math.PI) * i * 0.5F, -Math.abs(MathHelper.cos(h * (float) Math.PI) * i), 0.0F);
            GlStateManager.rotatef(MathHelper.sin(h * (float) Math.PI) * i * 3.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotatef(Math.abs(MathHelper.cos(h * (float) Math.PI - 0.2F) * i) * 5.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(j, 1.0F, 0.0F, 0.0F);
        }
    }

    private void transformCamera(float f) {
        Entity entity = this.minecraft.getCamera();
        float g = entity.getEyeHeight();
        double d = entity.lastX + (entity.x - entity.lastX) * f;
        double e = entity.lastY + (entity.y - entity.lastY) * f + g;
        double h = entity.lastZ + (entity.z - entity.lastZ) * f;
        if (entity instanceof LivingEntity && ((LivingEntity)entity).isSleeping()) {
            g = (float)(g + 1.0);
            GlStateManager.translatef(0.0F, 0.3F, 0.0F);
            if (!this.minecraft.options.debugCamera) {
                BlockPos blockPos = new BlockPos(entity);
                BlockState blockState = this.minecraft.world.getBlockState(blockPos);
                Block block = blockState.getBlock();
                if (block == Blocks.BED) {
                    int i = blockState.get(BedBlock.FACING).getIdHorizontal();
                    GlStateManager.rotatef(i * 90, 0.0F, 1.0F, 0.0F);
                }

                GlStateManager.rotatef(entity.lastYaw + (entity.yaw - entity.lastYaw) * f + 180.0F, 0.0F, -1.0F, 0.0F);
                GlStateManager.rotatef(entity.lastPitch + (entity.pitch - entity.lastPitch) * f, -1.0F, 0.0F, 0.0F);
            }
        } else if (this.minecraft.options.perspective > 0) {
            double j = this.newCamPos + (4.0F - this.newCamPos) * f;
            if (this.minecraft.options.debugCamera) {
                GlStateManager.translatef(0.0F, 0.0F, (float)(-j));
            } else {
                float k = entity.yaw;
                float l = entity.pitch;
                if (this.minecraft.options.perspective == 2) {
                    l += 180.0F;
                }

                double m = -MathHelper.sin(k * (float) (Math.PI / 180.0)) * MathHelper.cos(l * (float) (Math.PI / 180.0)) * j;
                double n = MathHelper.cos(k * (float) (Math.PI / 180.0)) * MathHelper.cos(l * (float) (Math.PI / 180.0)) * j;
                double o = -MathHelper.sin(l * (float) (Math.PI / 180.0)) * j;

                for (int p = 0; p < 8; p++) {
                    float q = (p & 1) * 2 - 1;
                    float r = (p >> 1 & 1) * 2 - 1;
                    float s = (p >> 2 & 1) * 2 - 1;
                    q *= 0.1F;
                    r *= 0.1F;
                    s *= 0.1F;
                    HitResult hitResult = this.minecraft.world.rayTrace(new Vec3d(d + q, e + r, h + s), new Vec3d(d - m + q + s, e - o + r, h - n + s));
                    if (hitResult != null) {
                        double t = hitResult.facePos.distanceTo(new Vec3d(d, e, h));
                        if (t < j) {
                            j = t;
                        }
                    }
                }

                if (this.minecraft.options.perspective == 2) {
                    GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                GlStateManager.rotatef(entity.pitch - l, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(entity.yaw - k, 0.0F, 1.0F, 0.0F);
                GlStateManager.translatef(0.0F, 0.0F, (float)(-j));
                GlStateManager.rotatef(k - entity.yaw, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotatef(l - entity.pitch, 1.0F, 0.0F, 0.0F);
            }
        } else {
            GlStateManager.translatef(0.0F, 0.0F, 0.05F);
        }

        if (!this.minecraft.options.debugCamera) {
            GlStateManager.rotatef(entity.lastPitch + (entity.pitch - entity.lastPitch) * f, 1.0F, 0.0F, 0.0F);
            if (entity instanceof AnimalEntity) {
                AnimalEntity animalEntity = (AnimalEntity)entity;
                GlStateManager.rotatef(animalEntity.lastHeadYaw + (animalEntity.headYaw - animalEntity.lastHeadYaw) * f + 180.0F, 0.0F, 1.0F, 0.0F);
            } else {
                GlStateManager.rotatef(entity.lastYaw + (entity.yaw - entity.lastYaw) * f + 180.0F, 0.0F, 1.0F, 0.0F);
            }
        }

        GlStateManager.translatef(0.0F, -g, 0.0F);
        d = entity.lastX + (entity.x - entity.lastX) * f;
        e = entity.lastY + (entity.y - entity.lastY) * f + g;
        h = entity.lastZ + (entity.z - entity.lastZ) * f;
        this.thiccFog = this.minecraft.worldRenderer.hasThiccFog(d, e, h, f);
    }

    private void setupCamera(float f, int i) {
        this.renderDistance = this.minecraft.options.viewDistance * 16;
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        float g = 0.07F;
        if (this.minecraft.options.anaglyph) {
            GlStateManager.translatef(-(i * 2 - 1) * 0.07F, 0.0F, 0.0F);
        }

        if (this.zoom != 1.0) {
            GlStateManager.translatef((float)this.zoomX, (float)(-this.zoomY), 0.0F);
            GlStateManager.scaled(this.zoom, this.zoom, 1.0);
        }

        Project.gluPerspective(this.getFov(f, true), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * MathHelper.SQRT_TWO);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        if (this.minecraft.options.anaglyph) {
            GlStateManager.translatef((i * 2 - 1) * 0.1F, 0.0F, 0.0F);
        }

        this.applyHurtCam(f);
        if (this.minecraft.options.viewBobbing) {
            this.applyViewBobbing(f);
        }

        float h = this.minecraft.player.lastPortalTime + (this.minecraft.player.portalTime - this.minecraft.player.lastPortalTime) * f;
        if (h > 0.0F) {
            int j = 20;
            if (this.minecraft.player.hasStatusEffect(StatusEffects.NAUSEA)) {
                j = 7;
            }

            float k = 5.0F / (h * h + 5.0F) - h * 0.04F;
            k *= k;
            GlStateManager.rotatef((this.ticks + f) * j, 0.0F, 1.0F, 1.0F);
            GlStateManager.scalef(1.0F / k, 1.0F, 1.0F);
            GlStateManager.rotatef(-(this.ticks + f) * j, 0.0F, 1.0F, 1.0F);
        }

        this.transformCamera(f);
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

    private void renderItemInHand(float f, int i) {
        if (!this.debugCamera) {
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            float g = 0.07F;
            if (this.minecraft.options.anaglyph) {
                GlStateManager.translatef(-(i * 2 - 1) * 0.07F, 0.0F, 0.0F);
            }

            Project.gluPerspective(this.getFov(f, false), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * 2.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            if (this.minecraft.options.anaglyph) {
                GlStateManager.translatef((i * 2 - 1) * 0.1F, 0.0F, 0.0F);
            }

            GlStateManager.pushMatrix();
            this.applyHurtCam(f);
            if (this.minecraft.options.viewBobbing) {
                this.applyViewBobbing(f);
            }

            boolean bl = this.minecraft.getCamera() instanceof LivingEntity && ((LivingEntity)this.minecraft.getCamera()).isSleeping();
            if (this.minecraft.options.perspective == 0 && !bl && !this.minecraft.options.hideGui && !this.minecraft.interactionManager.hidesGui()) {
                this.enableLightMap();
                this.itemInHandRenderer.renderInFirstPerson(f);
                this.disableLightMap();
            }

            GlStateManager.popMatrix();
            if (this.minecraft.options.perspective == 0 && !bl) {
                this.itemInHandRenderer.renderScreenEffects(f);
                this.applyHurtCam(f);
            }

            if (this.minecraft.options.viewBobbing) {
                this.applyViewBobbing(f);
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
        float f = 0.00390625F;
        GlStateManager.scalef(0.00390625F, 0.00390625F, 0.00390625F);
        GlStateManager.translatef(8.0F, 8.0F, 8.0F);
        GlStateManager.matrixMode(5888);
        this.minecraft.getTextureManager().bind(this.lightMapTextureLocation);
        GlStateManager.texParameter(3553, 10241, 9729);
        GlStateManager.texParameter(3553, 10240, 9729);
        GlStateManager.texParameter(3553, 10242, 10496);
        GlStateManager.texParameter(3553, 10243, 10496);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    private void tickLightMap() {
        this.lightMapFlickerTotal = (float)(this.lightMapFlickerTotal + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.lightMapFlickerTotal = (float)(this.lightMapFlickerTotal * 0.9);
        this.lightMapFlicker = this.lightMapFlicker + (this.lightMapFlickerTotal - this.lightMapFlicker);
        this.lightMapDirty = true;
    }

    private void updateLightMap(float f) {
        if (this.lightMapDirty) {
            this.minecraft.profiler.push("lightTex");
            World world = this.minecraft.world;
            if (world != null) {
                float g = world.calculateAmbientLight(1.0F);
                float h = g * 0.95F + 0.05F;

                for (int i = 0; i < 256; i++) {
                    float j = world.dimension.getBrightnessTable()[i / 16] * h;
                    float k = world.dimension.getBrightnessTable()[i % 16] * (this.lightMapFlicker * 0.1F + 1.5F);
                    if (world.getLightningCooldown() > 0) {
                        j = world.dimension.getBrightnessTable()[i / 16];
                    }

                    float l = j * (g * 0.65F + 0.35F);
                    float m = j * (g * 0.65F + 0.35F);
                    float n = j;
                    float o = k;
                    float p = k * ((k * 0.6F + 0.4F) * 0.6F + 0.4F);
                    float q = k * (k * k * 0.6F + 0.4F);
                    float r = l + o;
                    float s = m + p;
                    float t = n + q;
                    r = r * 0.96F + 0.03F;
                    s = s * 0.96F + 0.03F;
                    t = t * 0.96F + 0.03F;
                    if (this.skyDarkness > 0.0F) {
                        float u = this.lastSkyDarkness + (this.skyDarkness - this.lastSkyDarkness) * f;
                        r = r * (1.0F - u) + r * 0.7F * u;
                        s = s * (1.0F - u) + s * 0.6F * u;
                        t = t * (1.0F - u) + t * 0.6F * u;
                    }

                    if (world.dimension.getType().getId() == 1) {
                        r = 0.22F + o * 0.75F;
                        s = 0.28F + p * 0.75F;
                        t = 0.25F + q * 0.75F;
                    }

                    if (this.minecraft.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                        float v = this.getNightVisionScale(this.minecraft.player, f);
                        float w = 1.0F / r;
                        if (w > 1.0F / s) {
                            w = 1.0F / s;
                        }

                        if (w > 1.0F / t) {
                            w = 1.0F / t;
                        }

                        r = r * (1.0F - v) + r * w * v;
                        s = s * (1.0F - v) + s * w * v;
                        t = t * (1.0F - v) + t * w * v;
                    }

                    if (r > 1.0F) {
                        r = 1.0F;
                    }

                    if (s > 1.0F) {
                        s = 1.0F;
                    }

                    if (t > 1.0F) {
                        t = 1.0F;
                    }

                    float x = this.minecraft.options.gamma;
                    float y = 1.0F - r;
                    float z = 1.0F - s;
                    float ab = 1.0F - t;
                    y = 1.0F - y * y * y * y;
                    z = 1.0F - z * z * z * z;
                    ab = 1.0F - ab * ab * ab * ab;
                    r = r * (1.0F - x) + y * x;
                    s = s * (1.0F - x) + z * x;
                    t = t * (1.0F - x) + ab * x;
                    r = r * 0.96F + 0.03F;
                    s = s * 0.96F + 0.03F;
                    t = t * 0.96F + 0.03F;
                    if (r > 1.0F) {
                        r = 1.0F;
                    }

                    if (s > 1.0F) {
                        s = 1.0F;
                    }

                    if (t > 1.0F) {
                        t = 1.0F;
                    }

                    if (r < 0.0F) {
                        r = 0.0F;
                    }

                    if (s < 0.0F) {
                        s = 0.0F;
                    }

                    if (t < 0.0F) {
                        t = 0.0F;
                    }

                    int bb = 255;
                    int cb = (int)(r * 255.0F);
                    int db = (int)(s * 255.0F);
                    int eb = (int)(t * 255.0F);
                    this.lightMapPixels[i] = 0xFF000000 | cb << 16 | db << 8 | eb;
                }

                this.lightmapTexture.upload();
                this.lightMapDirty = false;
                this.minecraft.profiler.pop();
            }
        }
    }

    private float getNightVisionScale(LivingEntity livingEntity, float f) {
        int i = livingEntity.getEffectInstance(StatusEffects.NIGHT_VISION).getDuration();
        return i > 200 ? 1.0F : 0.7F + MathHelper.sin((i - f) * (float) Math.PI * 0.2F) * 0.3F;
    }

    public void render(float f, long l) {
        boolean bl = Display.isActive();
        if (!bl && this.minecraft.options.pauseOnUnfocus && (!this.minecraft.options.touchscreen || !Mouse.isButtonDown(1))) {
            if (Minecraft.getTime() - this.lastActiveTime > 500L) {
                this.minecraft.pauseGame();
            }
        } else {
            this.lastActiveTime = Minecraft.getTime();
        }

        this.minecraft.profiler.push("mouse");
        if (bl && Minecraft.IS_MAC && this.minecraft.focused && !Mouse.isInsideWindow()) {
            Mouse.setGrabbed(false);
            Mouse.setCursorPosition(Display.getWidth() / 2, Display.getHeight() / 2 - 20);
            Mouse.setGrabbed(true);
        }

        if (this.minecraft.focused && bl) {
            this.minecraft.mouse.tick();
            this.minecraft.getTutorial().onMouseInput(this.minecraft.mouse);
            float g = this.minecraft.options.mouseSensitivity * 0.6F + 0.2F;
            float h = g * g * g * 8.0F;
            float i = this.minecraft.mouse.x * h;
            float j = this.minecraft.mouse.y * h;
            int k = 1;
            if (this.minecraft.options.invertMouseY) {
                k = -1;
            }

            if (this.minecraft.options.smoothCamera) {
                this.totalMouseDX += i;
                this.totalMouseDY += j;
                float m = f - this.lastTickDelta;
                this.lastTickDelta = f;
                i = this.smoothMouseDX * m;
                j = this.smoothMouseDY * m;
                this.minecraft.player.updateLocalPlayerCamera(i, j * k);
            } else {
                this.totalMouseDX = 0.0F;
                this.totalMouseDY = 0.0F;
                this.minecraft.player.updateLocalPlayerCamera(i, j * k);
            }
        }

        this.minecraft.profiler.pop();
        if (!this.minecraft.skipGameRender) {
            anaglyphEnabled = this.minecraft.options.anaglyph;
            final Window window = new Window(this.minecraft);
            int n = window.getWidth();
            int o = window.getHeight();
            final int p = Mouse.getX() * n / this.minecraft.width;
            final int q = o - Mouse.getY() * o / this.minecraft.height - 1;
            int r = this.minecraft.options.fpsLimit;
            if (this.minecraft.world != null) {
                this.minecraft.profiler.push("level");
                int s = Math.min(Minecraft.getCurrentFps(), r);
                s = Math.max(s, 60);
                long t = System.nanoTime() - l;
                long u = Math.max(1000000000 / s / 4 - t, 0L);
                this.renderWorld(f, System.nanoTime() + u);
                if (this.minecraft.isSingleplayer() && this.f_39012282 < Minecraft.getTime() - 1000L) {
                    this.f_39012282 = Minecraft.getTime();
                    if (!this.minecraft.getServer().hasIcon()) {
                        this.takeScreenshotForServerIcon();
                    }
                }

                if (GLX.usePostProcess) {
                    this.minecraft.worldRenderer.renderEntityOutlines();
                    if (this.shaderEffect != null && this.shadersEnabled) {
                        GlStateManager.matrixMode(5890);
                        GlStateManager.pushMatrix();
                        GlStateManager.loadIdentity();
                        this.shaderEffect.process(f);
                        GlStateManager.popMatrix();
                    }

                    this.minecraft.getRenderTarget().bindWrite(true);
                }

                this.lastWorldRenderTime = System.nanoTime();
                this.minecraft.profiler.swap("gui");
                if (!this.minecraft.options.hideGui || this.minecraft.screen != null) {
                    GlStateManager.alphaFunc(516, 0.1F);
                    this.setupGuiState();
                    this.renderHandsInInventory(n, o, f);
                    this.minecraft.gui.render(f);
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
                    this.minecraft.screen.render(p, q, this.minecraft.getTickDelta());
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.of(throwable, "Rendering screen");
                    CrashReportCategory crashReportCategory = crashReport.addCategory("Screen render details");
                    crashReportCategory.add("Screen name", new CrashReportDetail<String>() {
                        public String call() throws Exception {
                            return GameRenderer.this.minecraft.screen.getClass().getCanonicalName();
                        }
                    });
                    crashReportCategory.add("Mouse location", new CrashReportDetail<String>() {
                        public String call() throws Exception {
                            return String.format("Scaled: (%d, %d). Absolute: (%d, %d)", p, q, Mouse.getX(), Mouse.getY());
                        }
                    });
                    crashReportCategory.add(
                        "Screen size",
                        new CrashReportDetail<String>() {
                            public String call() throws Exception {
                                return String.format(
                                    "Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %d",
                                    window.getWidth(),
                                    window.getHeight(),
                                    GameRenderer.this.minecraft.width,
                                    GameRenderer.this.minecraft.height,
                                    window.getScale()
                                );
                            }
                        }
                    );
                    throw new CrashException(crashReport);
                }
            }
        }
    }

    private void takeScreenshotForServerIcon() {
        if (this.minecraft.worldRenderer.countRenderedChunks() > 10
            && this.minecraft.worldRenderer.hasRenderedAllChunks()
            && !this.minecraft.getServer().hasIcon()) {
            BufferedImage bufferedImage = Screenshot.take(this.minecraft.width, this.minecraft.height, this.minecraft.getRenderTarget());
            int i = bufferedImage.getWidth();
            int j = bufferedImage.getHeight();
            int k = 0;
            int l = 0;
            if (i > j) {
                k = (i - j) / 2;
                i = j;
            } else {
                l = (j - i) / 2;
            }

            try {
                BufferedImage bufferedImage2 = new BufferedImage(64, 64, 1);
                Graphics graphics = bufferedImage2.createGraphics();
                graphics.drawImage(bufferedImage, 0, 0, 64, 64, k, l, k + i, l + i, null);
                graphics.dispose();
                ImageIO.write(bufferedImage2, "png", this.minecraft.getServer().getIcon());
            } catch (IOException iOException) {
                LOGGER.warn("Couldn't save auto screenshot", iOException);
            }
        }
    }

    public void renderStreamOverlay(float f) {
        this.setupGuiState();
    }

    private boolean shouldRenderBlockOutline() {
        if (!this.renderBlockOutline) {
            return false;
        }

        Entity entity = this.minecraft.getCamera();
        boolean bl = entity instanceof PlayerEntity && !this.minecraft.options.hideGui;
        if (bl && !((PlayerEntity)entity).abilities.canModifyWorld) {
            ItemStack itemStack = ((PlayerEntity)entity).getItemInMainHand();
            if (this.minecraft.crosshairTarget != null && this.minecraft.crosshairTarget.type == HitResult.Type.BLOCK) {
                BlockPos blockPos = this.minecraft.crosshairTarget.getPos();
                Block block = this.minecraft.world.getBlockState(blockPos).getBlock();
                if (this.minecraft.interactionManager.getGameMode() == GameMode.SPECTATOR) {
                    bl = block.hasBlockEntity() && this.minecraft.world.getBlockEntity(blockPos) instanceof Inventory;
                } else {
                    bl = !itemStack.isEmpty() && (itemStack.hasMineBlockOverride(block) || itemStack.hasPlaceOnBlockOverride(block));
                }
            }
        }

        return bl;
    }

    public void renderWorld(float f, long l) {
        this.updateLightMap(f);
        if (this.minecraft.getCamera() == null) {
            this.minecraft.setCamera(this.minecraft.player);
        }

        this.pick(f);
        GlStateManager.enableDepthTest();
        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(516, 0.5F);
        this.minecraft.profiler.push("center");
        if (this.minecraft.options.anaglyph) {
            anaglyphFilter = 0;
            GlStateManager.colorMask(false, true, true, false);
            this.render(0, f, l);
            anaglyphFilter = 1;
            GlStateManager.colorMask(true, false, false, false);
            this.render(1, f, l);
            GlStateManager.colorMask(true, true, true, false);
        } else {
            this.render(2, f, l);
        }

        this.minecraft.profiler.pop();
    }

    private void render(int i, float f, long l) {
        WorldRenderer worldRenderer = this.minecraft.worldRenderer;
        ParticleManager particleManager = this.minecraft.particleManager;
        boolean bl = this.shouldRenderBlockOutline();
        GlStateManager.enableCull();
        this.minecraft.profiler.swap("clear");
        GlStateManager.viewport(0, 0, this.minecraft.width, this.minecraft.height);
        this.setupClearColor(f);
        GlStateManager.clear(16640);
        this.minecraft.profiler.swap("camera");
        this.setupCamera(f, i);
        Camera.setup(this.minecraft.player, this.minecraft.options.perspective == 2);
        this.minecraft.profiler.swap("frustum");
        Frustum.getInstance();
        this.minecraft.profiler.swap("culling");
        Culler culler = new FrustumCuller();
        Entity entity = this.minecraft.getCamera();
        double d = entity.prevX + (entity.x - entity.prevX) * f;
        double e = entity.prevY + (entity.y - entity.prevY) * f;
        double g = entity.prevZ + (entity.z - entity.prevZ) * f;
        culler.prepare(d, e, g);
        if (this.minecraft.options.viewDistance >= 4) {
            this.setupFog(-1, f);
            this.minecraft.profiler.swap("sky");
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective(this.getFov(f, true), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * 2.0F);
            GlStateManager.matrixMode(5888);
            worldRenderer.renderSky(f, i);
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective(this.getFov(f, true), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * MathHelper.SQRT_TWO);
            GlStateManager.matrixMode(5888);
        }

        this.setupFog(0, f);
        GlStateManager.shadeModel(7425);
        if (entity.y + entity.getEyeHeight() < 128.0) {
            this.renderClouds(worldRenderer, f, i, d, e, g);
        }

        this.minecraft.profiler.swap("prepareterrain");
        this.setupFog(0, f);
        this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
        Lighting.turnOff();
        this.minecraft.profiler.swap("terrain_setup");
        worldRenderer.setupRender(entity, f, culler, this.frameId++, this.minecraft.player.isSpectator());
        if (i == 0 || i == 2) {
            this.minecraft.profiler.swap("updatechunks");
            this.minecraft.worldRenderer.compileChunksUntil(l);
        }

        this.minecraft.profiler.swap("terrain");
        GlStateManager.matrixMode(5888);
        GlStateManager.pushMatrix();
        GlStateManager.disableAlphaTest();
        worldRenderer.render(BlockLayer.SOLID, f, i, entity);
        GlStateManager.enableAlphaTest();
        worldRenderer.render(BlockLayer.CUTOUT_MIPPED, f, i, entity);
        this.minecraft.getTextureManager().get(TextureAtlas.BLOCKS_LOCATION).pushFilter(false, false);
        worldRenderer.render(BlockLayer.CUTOUT, f, i, entity);
        this.minecraft.getTextureManager().get(TextureAtlas.BLOCKS_LOCATION).popFilter();
        GlStateManager.shadeModel(7424);
        GlStateManager.alphaFunc(516, 0.1F);
        if (!this.debugCamera) {
            GlStateManager.matrixMode(5888);
            GlStateManager.popMatrix();
            GlStateManager.pushMatrix();
            Lighting.turnOn();
            this.minecraft.profiler.swap("entities");
            worldRenderer.renderEntities(entity, culler, f);
            Lighting.turnOff();
            this.disableLightMap();
        }

        GlStateManager.matrixMode(5888);
        GlStateManager.popMatrix();
        if (bl && this.minecraft.crosshairTarget != null && !entity.isSubmergedIn(Material.WATER)) {
            PlayerEntity playerEntity = (PlayerEntity)entity;
            GlStateManager.disableAlphaTest();
            this.minecraft.profiler.swap("outline");
            worldRenderer.renderBlockOutline(playerEntity, this.minecraft.crosshairTarget, 0, f);
            GlStateManager.enableAlphaTest();
        }

        if (this.minecraft.debugRenderer.shouldRender()) {
            this.minecraft.debugRenderer.render(f, l);
        }

        this.minecraft.profiler.swap("destroyProgress");
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
        );
        this.minecraft.getTextureManager().get(TextureAtlas.BLOCKS_LOCATION).pushFilter(false, false);
        worldRenderer.renderMiningProgress(Tesselator.getInstance(), Tesselator.getInstance().getBuffer(), entity, f);
        this.minecraft.getTextureManager().get(TextureAtlas.BLOCKS_LOCATION).popFilter();
        GlStateManager.disableBlend();
        if (!this.debugCamera) {
            this.enableLightMap();
            this.minecraft.profiler.swap("litParticles");
            particleManager.renderLit(entity, f);
            Lighting.turnOff();
            this.setupFog(0, f);
            this.minecraft.profiler.swap("particles");
            particleManager.render(entity, f);
            this.disableLightMap();
        }

        GlStateManager.depthMask(false);
        GlStateManager.enableCull();
        this.minecraft.profiler.swap("weather");
        this.renderSnowAndRain(f);
        GlStateManager.depthMask(true);
        worldRenderer.renderWorldBorder(entity, f);
        GlStateManager.disableBlend();
        GlStateManager.enableCull();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.alphaFunc(516, 0.1F);
        this.setupFog(0, f);
        GlStateManager.enableBlend();
        GlStateManager.depthMask(false);
        this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
        GlStateManager.shadeModel(7425);
        this.minecraft.profiler.swap("translucent");
        worldRenderer.render(BlockLayer.TRANSLUCENT, f, i, entity);
        GlStateManager.shadeModel(7424);
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.disableFog();
        if (entity.y + entity.getEyeHeight() >= 128.0) {
            this.minecraft.profiler.swap("aboveClouds");
            this.renderClouds(worldRenderer, f, i, d, e, g);
        }

        this.minecraft.profiler.swap("hand");
        if (this.newCamPitch) {
            GlStateManager.clear(256);
            this.renderItemInHand(f, i);
        }
    }

    private void renderClouds(WorldRenderer worldRenderer, float f, int i, double d, double e, double g) {
        if (this.minecraft.options.getCloudRenderMode() != 0) {
            this.minecraft.profiler.swap("clouds");
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective(this.getFov(f, true), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * 4.0F);
            GlStateManager.matrixMode(5888);
            GlStateManager.pushMatrix();
            this.setupFog(0, f);
            worldRenderer.renderClouds(f, i, d, e, g);
            GlStateManager.disableFog();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            Project.gluPerspective(this.getFov(f, true), (float)this.minecraft.width / this.minecraft.height, 0.05F, this.renderDistance * MathHelper.SQRT_TWO);
            GlStateManager.matrixMode(5888);
        }
    }

    private void tickRain() {
        float f = this.minecraft.world.getRain(1.0F);
        if (!this.minecraft.options.fancyGraphics) {
            f /= 2.0F;
        }

        if (f != 0.0F) {
            this.random.setSeed(this.ticks * 312987231L);
            Entity entity = this.minecraft.getCamera();
            World world = this.minecraft.world;
            BlockPos blockPos = new BlockPos(entity);
            int i = 10;
            double d = 0.0;
            double e = 0.0;
            double g = 0.0;
            int j = 0;
            int k = (int)(100.0F * f * f);
            if (this.minecraft.options.particles == 1) {
                k >>= 1;
            } else if (this.minecraft.options.particles == 2) {
                k = 0;
            }

            for (int l = 0; l < k; l++) {
                BlockPos blockPos2 = world.getPrecipitationHeight(
                    blockPos.add(this.random.nextInt(10) - this.random.nextInt(10), 0, this.random.nextInt(10) - this.random.nextInt(10))
                );
                Biome biome = world.getBiome(blockPos2);
                BlockPos blockPos3 = blockPos2.down();
                BlockState blockState = world.getBlockState(blockPos3);
                if (blockPos2.getY() <= blockPos.getY() + 10
                    && blockPos2.getY() >= blockPos.getY() - 10
                    && biome.isRainy()
                    && biome.getTemperature(blockPos2) >= 0.15F) {
                    double h = this.random.nextDouble();
                    double m = this.random.nextDouble();
                    Box box = blockState.getShape(world, blockPos3);
                    if (blockState.getMaterial() == Material.LAVA || blockState.getBlock() == Blocks.MAGMA) {
                        this.minecraft
                            .world
                            .addParticle(
                                ParticleType.SMOKE_NORMAL, blockPos2.getX() + h, blockPos2.getY() + 0.1F - box.minY, blockPos2.getZ() + m, 0.0, 0.0, 0.0
                            );
                    } else if (blockState.getMaterial() != Material.AIR) {
                        if (this.random.nextInt(++j) == 0) {
                            d = blockPos3.getX() + h;
                            e = blockPos3.getY() + 0.1F + box.maxY - 1.0;
                            g = blockPos3.getZ() + m;
                        }

                        this.minecraft
                            .world
                            .addParticle(ParticleType.WATER_DROP, blockPos3.getX() + h, blockPos3.getY() + 0.1F + box.maxY, blockPos3.getZ() + m, 0.0, 0.0, 0.0);
                    }
                }
            }

            if (j > 0 && this.random.nextInt(3) < this.weatherSoundAttempts++) {
                this.weatherSoundAttempts = 0;
                if (e > blockPos.getY() + 1 && world.getPrecipitationHeight(blockPos).getY() > MathHelper.floor(blockPos.getY())) {
                    this.minecraft.world.playSound(d, e, g, SoundEvents.WEATHER_RAIN_ABOVE, SoundCategory.WEATHER, 0.1F, 0.5F, false);
                } else {
                    this.minecraft.world.playSound(d, e, g, SoundEvents.WEATHER_RAIN, SoundCategory.WEATHER, 0.2F, 1.0F, false);
                }
            }
        }
    }

    protected void renderSnowAndRain(float f) {
        float g = this.minecraft.world.getRain(f);
        if (!(g <= 0.0F)) {
            this.enableLightMap();
            Entity entity = this.minecraft.getCamera();
            World world = this.minecraft.world;
            int i = MathHelper.floor(entity.x);
            int j = MathHelper.floor(entity.y);
            int k = MathHelper.floor(entity.z);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            GlStateManager.disableCull();
            GlStateManager.normal3f(0.0F, 1.0F, 0.0F);
            GlStateManager.enableBlend();
            GlStateManager.blendFuncSeparate(
                GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO
            );
            GlStateManager.alphaFunc(516, 0.1F);
            double d = entity.prevX + (entity.x - entity.prevX) * f;
            double e = entity.prevY + (entity.y - entity.prevY) * f;
            double h = entity.prevZ + (entity.z - entity.prevZ) * f;
            int l = MathHelper.floor(e);
            int m = 5;
            if (this.minecraft.options.fancyGraphics) {
                m = 10;
            }

            int n = -1;
            float o = this.ticks + f;
            bufferBuilder.offset(-d, -e, -h);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int p = k - m; p <= k + m; p++) {
                for (int q = i - m; q <= i + m; q++) {
                    int r = (p - k + 16) * 32 + q - i + 16;
                    double s = this.rainSizeX[r] * 0.5;
                    double t = this.rainSizeZ[r] * 0.5;
                    mutable.set(q, 0, p);
                    Biome biome = world.getBiome(mutable);
                    if (biome.isRainy() || biome.isSnowy()) {
                        int u = world.getPrecipitationHeight(mutable).getY();
                        int v = j - m;
                        int w = j + m;
                        if (v < u) {
                            v = u;
                        }

                        if (w < u) {
                            w = u;
                        }

                        int x = u;
                        if (x < l) {
                            x = l;
                        }

                        if (v != w) {
                            this.random.setSeed(q * q * 3121 + q * 45238971 ^ p * p * 418711 + p * 13761);
                            mutable.set(q, v, p);
                            float y = biome.getTemperature(mutable);
                            if (world.getBiomeSource().adjustTemperatureForHeight(y, u) >= 0.15F) {
                                if (n != 0) {
                                    if (n >= 0) {
                                        tesselator.end();
                                    }

                                    n = 0;
                                    this.minecraft.getTextureManager().bind(RAIN_TEXTURE_LOCATION);
                                    bufferBuilder.begin(7, DefaultVertexFormat.PARTICLE);
                                }

                                double z = -((double)(this.ticks + q * q * 3121 + q * 45238971 + p * p * 418711 + p * 13761 & 31) + f)
                                    / 32.0
                                    * (3.0 + this.random.nextDouble());
                                double ab = q + 0.5F - entity.x;
                                double bb = p + 0.5F - entity.z;
                                float cb = MathHelper.sqrt(ab * ab + bb * bb) / m;
                                float db = ((1.0F - cb * cb) * 0.5F + 0.5F) * g;
                                mutable.set(q, x, p);
                                int eb = world.getLightColor(mutable, 0);
                                int fb = eb >> 16 & 65535;
                                int gb = eb & 65535;
                                bufferBuilder.vertex(q - s + 0.5, w, p - t + 0.5)
                                    .texture(0.0, v * 0.25 + z)
                                    .color(1.0F, 1.0F, 1.0F, db)
                                    .texture(fb, gb)
                                    .nextVertex();
                                bufferBuilder.vertex(q + s + 0.5, w, p + t + 0.5)
                                    .texture(1.0, v * 0.25 + z)
                                    .color(1.0F, 1.0F, 1.0F, db)
                                    .texture(fb, gb)
                                    .nextVertex();
                                bufferBuilder.vertex(q + s + 0.5, v, p + t + 0.5)
                                    .texture(1.0, w * 0.25 + z)
                                    .color(1.0F, 1.0F, 1.0F, db)
                                    .texture(fb, gb)
                                    .nextVertex();
                                bufferBuilder.vertex(q - s + 0.5, v, p - t + 0.5)
                                    .texture(0.0, w * 0.25 + z)
                                    .color(1.0F, 1.0F, 1.0F, db)
                                    .texture(fb, gb)
                                    .nextVertex();
                            } else {
                                if (n != 1) {
                                    if (n >= 0) {
                                        tesselator.end();
                                    }

                                    n = 1;
                                    this.minecraft.getTextureManager().bind(SNOW_TEXTURE_LOCATION);
                                    bufferBuilder.begin(7, DefaultVertexFormat.PARTICLE);
                                }

                                double hb = -((this.ticks & 511) + f) / 512.0F;
                                double ib = this.random.nextDouble() + o * 0.01 * (float)this.random.nextGaussian();
                                double jb = this.random.nextDouble() + o * (float)this.random.nextGaussian() * 0.001;
                                double kb = q + 0.5F - entity.x;
                                double lb = p + 0.5F - entity.z;
                                float mb = MathHelper.sqrt(kb * kb + lb * lb) / m;
                                float nb = ((1.0F - mb * mb) * 0.3F + 0.5F) * g;
                                mutable.set(q, x, p);
                                int ob = (world.getLightColor(mutable, 0) * 3 + 15728880) / 4;
                                int pb = ob >> 16 & 65535;
                                int qb = ob & 65535;
                                bufferBuilder.vertex(q - s + 0.5, w, p - t + 0.5)
                                    .texture(0.0 + ib, v * 0.25 + hb + jb)
                                    .color(1.0F, 1.0F, 1.0F, nb)
                                    .texture(pb, qb)
                                    .nextVertex();
                                bufferBuilder.vertex(q + s + 0.5, w, p + t + 0.5)
                                    .texture(1.0 + ib, v * 0.25 + hb + jb)
                                    .color(1.0F, 1.0F, 1.0F, nb)
                                    .texture(pb, qb)
                                    .nextVertex();
                                bufferBuilder.vertex(q + s + 0.5, v, p + t + 0.5)
                                    .texture(1.0 + ib, w * 0.25 + hb + jb)
                                    .color(1.0F, 1.0F, 1.0F, nb)
                                    .texture(pb, qb)
                                    .nextVertex();
                                bufferBuilder.vertex(q - s + 0.5, v, p - t + 0.5)
                                    .texture(0.0 + ib, w * 0.25 + hb + jb)
                                    .color(1.0F, 1.0F, 1.0F, nb)
                                    .texture(pb, qb)
                                    .nextVertex();
                            }
                        }
                    }
                }
            }

            if (n >= 0) {
                tesselator.end();
            }

            bufferBuilder.offset(0.0, 0.0, 0.0);
            GlStateManager.enableCull();
            GlStateManager.disableBlend();
            GlStateManager.alphaFunc(516, 0.1F);
            this.disableLightMap();
        }
    }

    public void setupGuiState() {
        Window window = new Window(this.minecraft);
        GlStateManager.clear(256);
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0, window.getScaledWidth(), window.getScaledHeight(), 0.0, 1000.0, 3000.0);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        GlStateManager.translatef(0.0F, 0.0F, -2000.0F);
    }

    private void setupClearColor(float f) {
        World world = this.minecraft.world;
        Entity entity = this.minecraft.getCamera();
        float g = 0.25F + 0.75F * this.minecraft.options.viewDistance / 32.0F;
        g = 1.0F - (float)Math.pow(g, 0.25);
        Vec3d vec3d = world.getSkyColor(this.minecraft.getCamera(), f);
        float h = (float)vec3d.x;
        float i = (float)vec3d.y;
        float j = (float)vec3d.z;
        Vec3d vec3d2 = world.getFogColor(f);
        this.fogRed = (float)vec3d2.x;
        this.fogGreen = (float)vec3d2.y;
        this.fogBlue = (float)vec3d2.z;
        if (this.minecraft.options.viewDistance >= 4) {
            double d = MathHelper.sin(world.getSunAngle(f)) > 0.0F ? -1.0 : 1.0;
            Vec3d vec3d3 = new Vec3d(d, 0.0, 0.0);
            float k = (float)entity.getRotationVec(f).dot(vec3d3);
            if (k < 0.0F) {
                k = 0.0F;
            }

            if (k > 0.0F) {
                float[] fs = world.dimension.getSunriseColor(world.getTimeOfDay(f), f);
                if (fs != null) {
                    k *= fs[3];
                    this.fogRed = this.fogRed * (1.0F - k) + fs[0] * k;
                    this.fogGreen = this.fogGreen * (1.0F - k) + fs[1] * k;
                    this.fogBlue = this.fogBlue * (1.0F - k) + fs[2] * k;
                }
            }
        }

        this.fogRed = this.fogRed + (h - this.fogRed) * g;
        this.fogGreen = this.fogGreen + (i - this.fogGreen) * g;
        this.fogBlue = this.fogBlue + (j - this.fogBlue) * g;
        float l = world.getRain(f);
        if (l > 0.0F) {
            float m = 1.0F - l * 0.5F;
            float n = 1.0F - l * 0.4F;
            this.fogRed *= m;
            this.fogGreen *= m;
            this.fogBlue *= n;
        }

        float o = world.getThunder(f);
        if (o > 0.0F) {
            float p = 1.0F - o * 0.5F;
            this.fogRed *= p;
            this.fogGreen *= p;
            this.fogBlue *= p;
        }

        BlockState blockState = Camera.getBlockInside(this.minecraft.world, entity, f);
        if (this.thiccFog) {
            Vec3d vec3d4 = world.getCloudColor(f);
            this.fogRed = (float)vec3d4.x;
            this.fogGreen = (float)vec3d4.y;
            this.fogBlue = (float)vec3d4.z;
        } else if (blockState.getMaterial() == Material.WATER) {
            float q = 0.0F;
            if (entity instanceof LivingEntity) {
                q = EnchantmentHelper.getRespirationLevel((LivingEntity)entity) * 0.2F;
                if (((LivingEntity)entity).hasStatusEffect(StatusEffects.WATER_BREATHING)) {
                    q = q * 0.3F + 0.6F;
                }
            }

            this.fogRed = 0.02F + q;
            this.fogGreen = 0.02F + q;
            this.fogBlue = 0.2F + q;
        } else if (blockState.getMaterial() == Material.LAVA) {
            this.fogRed = 0.6F;
            this.fogGreen = 0.1F;
            this.fogBlue = 0.0F;
        }

        float r = this.lastFogBrightness + (this.fogBrightness - this.lastFogBrightness) * f;
        this.fogRed *= r;
        this.fogGreen *= r;
        this.fogBlue *= r;
        double e = (entity.prevY + (entity.y - entity.prevY) * f) * world.dimension.getFogSize();
        if (entity instanceof LivingEntity && ((LivingEntity)entity).hasStatusEffect(StatusEffects.BLINDNESS)) {
            int s = ((LivingEntity)entity).getEffectInstance(StatusEffects.BLINDNESS).getDuration();
            if (s < 20) {
                e *= 1.0F - s / 20.0F;
            } else {
                e = 0.0;
            }
        }

        if (e < 1.0) {
            if (e < 0.0) {
                e = 0.0;
            }

            e *= e;
            this.fogRed = (float)(this.fogRed * e);
            this.fogGreen = (float)(this.fogGreen * e);
            this.fogBlue = (float)(this.fogBlue * e);
        }

        if (this.skyDarkness > 0.0F) {
            float t = this.lastSkyDarkness + (this.skyDarkness - this.lastSkyDarkness) * f;
            this.fogRed = this.fogRed * (1.0F - t) + this.fogRed * 0.7F * t;
            this.fogGreen = this.fogGreen * (1.0F - t) + this.fogGreen * 0.6F * t;
            this.fogBlue = this.fogBlue * (1.0F - t) + this.fogBlue * 0.6F * t;
        }

        if (entity instanceof LivingEntity && ((LivingEntity)entity).hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            float u = this.getNightVisionScale((LivingEntity)entity, f);
            float v = 1.0F / this.fogRed;
            if (v > 1.0F / this.fogGreen) {
                v = 1.0F / this.fogGreen;
            }

            if (v > 1.0F / this.fogBlue) {
                v = 1.0F / this.fogBlue;
            }

            this.fogRed = this.fogRed * (1.0F - u) + this.fogRed * v * u;
            this.fogGreen = this.fogGreen * (1.0F - u) + this.fogGreen * v * u;
            this.fogBlue = this.fogBlue * (1.0F - u) + this.fogBlue * v * u;
        }

        if (this.minecraft.options.anaglyph) {
            float w = (this.fogRed * 30.0F + this.fogGreen * 59.0F + this.fogBlue * 11.0F) / 100.0F;
            float x = (this.fogRed * 30.0F + this.fogGreen * 70.0F) / 100.0F;
            float y = (this.fogRed * 30.0F + this.fogBlue * 70.0F) / 100.0F;
            this.fogRed = w;
            this.fogGreen = x;
            this.fogBlue = y;
        }

        GlStateManager.clearColor(this.fogRed, this.fogGreen, this.fogBlue, 0.0F);
    }

    private void setupFog(int i, float f) {
        Entity entity = this.minecraft.getCamera();
        this.resetFogColor(false);
        GlStateManager.normal3f(0.0F, -1.0F, 0.0F);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        BlockState blockState = Camera.getBlockInside(this.minecraft.world, entity, f);
        if (entity instanceof LivingEntity && ((LivingEntity)entity).hasStatusEffect(StatusEffects.BLINDNESS)) {
            float g = 5.0F;
            int j = ((LivingEntity)entity).getEffectInstance(StatusEffects.BLINDNESS).getDuration();
            if (j < 20) {
                g = 5.0F + (this.renderDistance - 5.0F) * (1.0F - j / 20.0F);
            }

            GlStateManager.fogMode(GlStateManager.FogMode.LINEAR);
            if (i == -1) {
                GlStateManager.fogStart(0.0F);
                GlStateManager.fogEnd(g * 0.8F);
            } else {
                GlStateManager.fogStart(g * 0.25F);
                GlStateManager.fogEnd(g);
            }

            if (GLContext.getCapabilities().GL_NV_fog_distance) {
                GlStateManager.fog(34138, 34139);
            }
        } else if (this.thiccFog) {
            GlStateManager.fogMode(GlStateManager.FogMode.EXP);
            GlStateManager.fogDensity(0.1F);
        } else if (blockState.getMaterial() == Material.WATER) {
            GlStateManager.fogMode(GlStateManager.FogMode.EXP);
            if (entity instanceof LivingEntity) {
                if (((LivingEntity)entity).hasStatusEffect(StatusEffects.WATER_BREATHING)) {
                    GlStateManager.fogDensity(0.01F);
                } else {
                    GlStateManager.fogDensity(0.1F - EnchantmentHelper.getRespirationLevel((LivingEntity)entity) * 0.03F);
                }
            } else {
                GlStateManager.fogDensity(0.1F);
            }
        } else if (blockState.getMaterial() == Material.LAVA) {
            GlStateManager.fogMode(GlStateManager.FogMode.EXP);
            GlStateManager.fogDensity(2.0F);
        } else {
            float h = this.renderDistance;
            GlStateManager.fogMode(GlStateManager.FogMode.LINEAR);
            if (i == -1) {
                GlStateManager.fogStart(0.0F);
                GlStateManager.fogEnd(h);
            } else {
                GlStateManager.fogStart(h * 0.75F);
                GlStateManager.fogEnd(h);
            }

            if (GLContext.getCapabilities().GL_NV_fog_distance) {
                GlStateManager.fog(34138, 34139);
            }

            if (this.minecraft.world.dimension.isFogThick((int)entity.x, (int)entity.z) || this.minecraft.gui.getBossEventOverlay().hasFog()) {
                GlStateManager.fogStart(h * 0.05F);
                GlStateManager.fogEnd(Math.min(h, 192.0F) * 0.5F);
            }
        }

        GlStateManager.enableColorMaterial();
        GlStateManager.enableFog();
        GlStateManager.colorMaterial(1028, 4608);
    }

    public void resetFogColor(boolean bl) {
        if (bl) {
            GlStateManager.fog(2918, this.updateColorBuffer(0.0F, 0.0F, 0.0F, 1.0F));
        } else {
            GlStateManager.fog(2918, this.updateColorBuffer(this.fogRed, this.fogGreen, this.fogBlue, 1.0F));
        }
    }

    private FloatBuffer updateColorBuffer(float f, float g, float h, float i) {
        ((Buffer)this.colorBuffer).clear();
        this.colorBuffer.put(f).put(g).put(h).put(i);
        ((Buffer)this.colorBuffer).flip();
        return this.colorBuffer;
    }

    public void clearState() {
        this.f_05130525 = null;
        this.mapRenderer.clearStateTextures();
    }

    public MapRenderer getMapRenderer() {
        return this.mapRenderer;
    }

    public static void renderNameTag(TextRenderer textRenderer, String string, float f, float g, float h, int i, float j, float k, boolean bl, boolean bl2) {
        GlStateManager.pushMatrix();
        GlStateManager.translatef(f, g, h);
        GlStateManager.normal3f(0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(-j, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef((bl ? -1 : 1) * k, 1.0F, 0.0F, 0.0F);
        GlStateManager.scalef(-0.025F, -0.025F, 0.025F);
        GlStateManager.disableLighting();
        GlStateManager.depthMask(false);
        if (!bl2) {
            GlStateManager.disableDepthTest();
        }

        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        int l = textRenderer.getWidth(string) / 2;
        GlStateManager.disableTexture();
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(-l - 1, -1 + i, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
        bufferBuilder.vertex(-l - 1, 8 + i, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
        bufferBuilder.vertex(l + 1, 8 + i, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
        bufferBuilder.vertex(l + 1, -1 + i, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
        tesselator.end();
        GlStateManager.enableTexture();
        if (!bl2) {
            textRenderer.draw(string, -textRenderer.getWidth(string) / 2, i, 553648127);
            GlStateManager.enableDepthTest();
        }

        GlStateManager.depthMask(true);
        textRenderer.draw(string, -textRenderer.getWidth(string) / 2, i, bl2 ? 553648127 : -1);
        GlStateManager.enableLighting();
        GlStateManager.disableBlend();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    public void m_33193085(ItemStack itemStack) {
        this.f_05130525 = itemStack;
        this.f_42941257 = 40;
        this.f_99409787 = this.random.nextFloat() * 2.0F - 1.0F;
        this.f_94132695 = this.random.nextFloat() * 2.0F - 1.0F;
    }

    private void renderHandsInInventory(int i, int j, float f) {
        if (this.f_05130525 != null && this.f_42941257 > 0) {
            int k = 40 - this.f_42941257;
            float g = (k + f) / 40.0F;
            float h = g * g;
            float l = g * h;
            float m = 10.25F * l * h + -24.95F * h * h + 25.5F * l + -13.8F * h + 4.0F * g;
            float n = m * (float) Math.PI;
            float o = this.f_99409787 * (i / 4);
            float p = this.f_94132695 * (j / 4);
            GlStateManager.enableAlphaTest();
            GlStateManager.pushMatrix();
            GlStateManager.pushLightingAttributes();
            GlStateManager.enableDepthTest();
            GlStateManager.disableCull();
            Lighting.turnOn();
            GlStateManager.translatef(i / 2 + o * MathHelper.abs(MathHelper.sin(n * 2.0F)), j / 2 + p * MathHelper.abs(MathHelper.sin(n * 2.0F)), -50.0F);
            float q = 50.0F + 175.0F * MathHelper.sin(n);
            GlStateManager.scalef(q, -q, q);
            GlStateManager.rotatef(900.0F * MathHelper.abs(MathHelper.sin(n)), 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(6.0F * MathHelper.cos(g * 8.0F), 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(6.0F * MathHelper.cos(g * 8.0F), 0.0F, 0.0F, 1.0F);
            this.minecraft.getItemRenderer().renderItemInHand(this.f_05130525, ModelTransformations.Type.FIXED);
            GlStateManager.popAttributes();
            GlStateManager.popMatrix();
            Lighting.turnOff();
            GlStateManager.enableCull();
            GlStateManager.disableDepthTest();
        }
    }
}

