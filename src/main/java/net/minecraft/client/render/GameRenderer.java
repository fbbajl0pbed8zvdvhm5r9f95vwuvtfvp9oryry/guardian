package net.minecraft.client.render;

import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.shaders.ProgramManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import com.mojang.math.Matrix4f;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleManager;
import net.minecraft.client.Screenshot;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.SimpleResource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.ResourceReloadListener;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_8075157;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.GameMode;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.HeightMap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class GameRenderer implements AutoCloseable, ResourceReloadListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier RAIN_TEXTURE_LOCATION = new Identifier("textures/environment/rain.png");
    private static final Identifier SNOW_TEXTURE_LOCATION = new Identifier("textures/environment/snow.png");
    private final Minecraft minecraft;
    private final ResourceManager resourceManager;
    private final Random random = new Random();
    private float renderDistance;
    public final ItemInHandRenderer itemInHandRenderer;
    private final MapRenderer mapRenderer;
    private int ticks;
    private Entity targetEntity;
    private final float oldCamPos = 4.0F;
    private float newCamPos = 4.0F;
    private float fov;
    private float lastFov;
    private float skyDarkness;
    private float lastSkyDarkness;
    private boolean newCamPitch = true;
    private boolean renderBlockOutline = true;
    private long f_8753513;
    private long lastWorldRenderTime = Utils.getTimeMillis();
    private final LightMap lightMap;
    private int weatherSoundAttempts;
    private final float[] rainSizeX = new float[1024];
    private final float[] rainSizeZ = new float[1024];
    private final FogRenderer fogRenderer;
    private boolean debugCamera;
    private double zoom = 1.0;
    private double zoomX;
    private double zoomY;
    private ItemStack f_7665741;
    private int f_0019627;
    private float f_4946255;
    private float f_5994906;
    private PostChain shaderEffect;
    private float f_4943100;
    private float f_7482934;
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
        this.lightMap = new LightMap(this);
        this.fogRenderer = new FogRenderer(this);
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

    @Override
    public void close() {
        this.lightMap.close();
        this.mapRenderer.close();
        this.closeShader();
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
        if (this.shaderEffect != null) {
            this.shaderEffect.close();
        }

        try {
            this.shaderEffect = new PostChain(this.minecraft.getTextureManager(), this.resourceManager, this.minecraft.getRenderTarget(), identifier);
            this.shaderEffect.resize(this.minecraft.window.getWidth(), this.minecraft.window.getHeight());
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
        this.lightMap.tick();
        this.newCamPos = 4.0F;
        if (this.minecraft.getCamera() == null) {
            this.minecraft.setCamera(this.minecraft.player);
        }

        this.f_7482934 = this.f_4943100;
        this.f_4943100 = this.f_4943100 + (this.minecraft.getCamera().getEyeHeight() - this.f_4943100) * 0.5F;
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

        if (this.f_0019627 > 0) {
            this.f_0019627--;
            if (this.f_0019627 == 0) {
                this.f_7665741 = null;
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
                this.minecraft.m_2080361().push("pick");
                this.minecraft.targetEntity = null;
                double d = this.minecraft.interactionManager.getReach();
                this.minecraft.crosshairTarget = entity.rayTrace(d, f, false);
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
                    e = this.minecraft.crosshairTarget.getFacePos().distanceTo(vec3d);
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
                        EntityFilter.NOT_SPECTATOR.and(Entity::hasCollision)
                    );
                double h = e;

                for (int j = 0; j < list.size(); j++) {
                    Entity entity2 = list.get(j);
                    Box box = entity2.getShape().expand(entity2.getPickRadius());
                    if (box.contains(vec3d)) {
                        if (h >= 0.0) {
                            this.targetEntity = entity2;
                            vec3d4 = box.clip(vec3d, vec3d3).orElse(vec3d);
                            h = 0.0;
                        }
                    } else {
                        Optional<Vec3d> optional = box.clip(vec3d, vec3d3);
                        if (optional.isPresent()) {
                            Vec3d vec3d5 = optional.get();
                            double k = vec3d.distanceTo(vec3d5);
                            if (k < h || h == 0.0) {
                                if (entity2.getVehicle() == entity.getVehicle()) {
                                    if (h == 0.0) {
                                        this.targetEntity = entity2;
                                        vec3d4 = vec3d5;
                                    }
                                } else {
                                    this.targetEntity = entity2;
                                    vec3d4 = vec3d5;
                                    h = k;
                                }
                            }
                        }
                    }
                }

                if (this.targetEntity != null && bl && vec3d.distanceTo(vec3d4) > 3.0) {
                    this.targetEntity = null;
                    this.minecraft.crosshairTarget = BlockHitResult.miss(vec3d4, Direction.getNearest(vec3d2.x, vec3d2.y, vec3d2.z), new BlockPos(vec3d4));
                }

                if (this.targetEntity != null && (h < e || this.minecraft.crosshairTarget == null)) {
                    this.minecraft.crosshairTarget = new EntityHitResult(this.targetEntity, vec3d4);
                    if (this.targetEntity instanceof LivingEntity || this.targetEntity instanceof ItemFrameEntity) {
                        this.minecraft.targetEntity = this.targetEntity;
                    }
                }

                this.minecraft.m_2080361().pop();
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

    private double getFov(float f, boolean bl) {
        if (this.debugCamera) {
            return 90.0;
        }

        Entity entity = this.minecraft.getCamera();
        double d = 70.0;
        if (bl) {
            d = this.minecraft.options.fov;
            d *= MathHelper.m_0266501(f, this.lastFov, this.fov);
        }

        if (entity instanceof LivingEntity && ((LivingEntity)entity).getHealth() <= 0.0F) {
            float g = ((LivingEntity)entity).deathTicks + f;
            d /= (1.0F - 500.0F / (g + 500.0F)) * 2.0F + 1.0F;
        }

        FluidState fluidState = Camera.getFluidInside(this.minecraft.world, entity, f);
        if (!fluidState.isEmpty()) {
            d = d * 60.0 / 70.0;
        }

        return d;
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
            float i = MathHelper.m_0266501(f, playerEntity.lastBob, playerEntity.bob);
            float j = MathHelper.m_0266501(f, playerEntity.lastTilt, playerEntity.tilt);
            GlStateManager.translatef(MathHelper.sin(h * (float) Math.PI) * i * 0.5F, -Math.abs(MathHelper.cos(h * (float) Math.PI) * i), 0.0F);
            GlStateManager.rotatef(MathHelper.sin(h * (float) Math.PI) * i * 3.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.rotatef(Math.abs(MathHelper.cos(h * (float) Math.PI - 0.2F) * i) * 5.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(j, 1.0F, 0.0F, 0.0F);
        }
    }

    private void transformCamera(float f) {
        Entity entity = this.minecraft.getCamera();
        float g = MathHelper.m_0266501(f, this.f_7482934, this.f_4943100);
        double d = MathHelper.m_4848186(f, entity.lastX, entity.x);
        double e = MathHelper.m_4848186(f, entity.lastY, entity.y) + entity.getEyeHeight();
        double h = MathHelper.m_4848186(f, entity.lastZ, entity.z);
        if (entity instanceof LivingEntity && ((LivingEntity)entity).isSleeping()) {
            g = (float)(g + 1.0);
            GlStateManager.translatef(0.0F, 0.3F, 0.0F);
            if (!this.minecraft.options.debugCamera) {
                BlockPos blockPos = new BlockPos(entity);
                BlockState blockState = this.minecraft.world.getBlockState(blockPos);
                Block block = blockState.getBlock();
                if (block instanceof BedBlock) {
                    GlStateManager.rotatef(blockState.get(BedBlock.FACING).getRotation(), 0.0F, 1.0F, 0.0F);
                }

                GlStateManager.rotatef(MathHelper.m_0266501(f, entity.lastYaw, entity.yaw) + 180.0F, 0.0F, -1.0F, 0.0F);
                GlStateManager.rotatef(MathHelper.m_0266501(f, entity.lastPitch, entity.pitch), -1.0F, 0.0F, 0.0F);
            }
        } else if (this.minecraft.options.perspective > 0) {
            double i = MathHelper.m_0266501(f, this.newCamPos, 4.0F);
            if (this.minecraft.options.debugCamera) {
                GlStateManager.translatef(0.0F, 0.0F, (float)(-i));
            } else {
                float j = entity.yaw;
                float k = entity.pitch;
                if (this.minecraft.options.perspective == 2) {
                    k += 180.0F;
                }

                double l = -MathHelper.sin(j * (float) (Math.PI / 180.0)) * MathHelper.cos(k * (float) (Math.PI / 180.0)) * i;
                double m = MathHelper.cos(j * (float) (Math.PI / 180.0)) * MathHelper.cos(k * (float) (Math.PI / 180.0)) * i;
                double n = -MathHelper.sin(k * (float) (Math.PI / 180.0)) * i;

                for (int o = 0; o < 8; o++) {
                    float p = (o & 1) * 2 - 1;
                    float q = (o >> 1 & 1) * 2 - 1;
                    float r = (o >> 2 & 1) * 2 - 1;
                    p *= 0.1F;
                    q *= 0.1F;
                    r *= 0.1F;
                    HitResult hitResult = this.minecraft
                        .world
                        .m_0211792(
                            new C_8075157(
                                new Vec3d(d + p, e + q, h + r),
                                new Vec3d(d - l + p + r, e - n + q, h - m + r),
                                C_8075157.C_9353126.f_6257370,
                                C_8075157.C_2235948.f_9620361,
                                entity
                            )
                        );
                    if (hitResult.getType() != HitResult.Type.MISS) {
                        double s = hitResult.getFacePos().distanceTo(new Vec3d(d, e, h));
                        if (s < i) {
                            i = s;
                        }
                    }
                }

                if (this.minecraft.options.perspective == 2) {
                    GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                GlStateManager.rotatef(entity.pitch - k, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotatef(entity.yaw - j, 0.0F, 1.0F, 0.0F);
                GlStateManager.translatef(0.0F, 0.0F, (float)(-i));
                GlStateManager.rotatef(j - entity.yaw, 0.0F, 1.0F, 0.0F);
                GlStateManager.rotatef(k - entity.pitch, 1.0F, 0.0F, 0.0F);
            }
        } else if (!this.debugCamera) {
            GlStateManager.translatef(0.0F, 0.0F, 0.05F);
        }

        if (!this.minecraft.options.debugCamera) {
            GlStateManager.rotatef(entity.getPitch(f), 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(entity.getYaw(f) + 180.0F, 0.0F, 1.0F, 0.0F);
        }

        GlStateManager.translatef(0.0F, -g, 0.0F);
    }

    private void setupCamera(float f) {
        this.renderDistance = this.minecraft.options.viewDistance * 16;
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        if (this.zoom != 1.0) {
            GlStateManager.translatef((float)this.zoomX, (float)(-this.zoomY), 0.0F);
            GlStateManager.scaled(this.zoom, this.zoom, 1.0);
        }

        GlStateManager.multMatrix(
            Matrix4f.m_1153697(
                this.getFov(f, true),
                (float)this.minecraft.window.getWidth() / this.minecraft.window.getHeight(),
                0.05F,
                this.renderDistance * MathHelper.SQRT_TWO
            )
        );
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        this.applyHurtCam(f);
        if (this.minecraft.options.viewBobbing) {
            this.applyViewBobbing(f);
        }

        float g = MathHelper.m_0266501(f, this.minecraft.player.lastPortalTime, this.minecraft.player.portalTime);
        if (g > 0.0F) {
            int i = 20;
            if (this.minecraft.player.hasStatusEffect(StatusEffects.NAUSEA)) {
                i = 7;
            }

            float h = 5.0F / (g * g + 5.0F) - g * 0.04F;
            h *= h;
            GlStateManager.rotatef((this.ticks + f) * i, 0.0F, 1.0F, 1.0F);
            GlStateManager.scalef(1.0F / h, 1.0F, 1.0F);
            GlStateManager.rotatef(-(this.ticks + f) * i, 0.0F, 1.0F, 1.0F);
        }

        this.transformCamera(f);
    }

    private void renderItemInHand(float f) {
        if (!this.debugCamera) {
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            GlStateManager.multMatrix(
                Matrix4f.m_1153697(
                    this.getFov(f, false), (float)this.minecraft.window.getWidth() / this.minecraft.window.getHeight(), 0.05F, this.renderDistance * 2.0F
                )
            );
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            GlStateManager.pushMatrix();
            this.applyHurtCam(f);
            if (this.minecraft.options.viewBobbing) {
                this.applyViewBobbing(f);
            }

            boolean bl = this.minecraft.getCamera() instanceof LivingEntity && ((LivingEntity)this.minecraft.getCamera()).isSleeping();
            if (this.minecraft.options.perspective == 0
                && !bl
                && !this.minecraft.options.hideGui
                && this.minecraft.interactionManager.getGameMode() != GameMode.SPECTATOR) {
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
        this.lightMap.disable();
    }

    public void enableLightMap() {
        this.lightMap.enable();
    }

    public float getNightVisionScale(LivingEntity livingEntity, float f) {
        int i = livingEntity.getEffectInstance(StatusEffects.NIGHT_VISION).getDuration();
        return i > 200 ? 1.0F : 0.7F + MathHelper.sin((i - f) * (float) Math.PI * 0.2F) * 0.3F;
    }

    public void render(float f, long l, boolean bl) {
        if (!this.minecraft.isFullscreen()
            && this.minecraft.options.pauseOnUnfocus
            && (!this.minecraft.options.touchscreen || !this.minecraft.mouseHandler.isRightPressed())) {
            if (Utils.getTimeMillis() - this.lastWorldRenderTime > 500L) {
                this.minecraft.pauseGame();
            }
        } else {
            this.lastWorldRenderTime = Utils.getTimeMillis();
        }

        if (!this.minecraft.skipGameRender) {
            int i = (int)(this.minecraft.mouseHandler.xpos() * this.minecraft.window.getGuiScaledWidth() / this.minecraft.window.getScreenWidth());
            int j = (int)(this.minecraft.mouseHandler.ypos() * this.minecraft.window.getGuiScaledHeight() / this.minecraft.window.getScreenHeight());
            int k = this.minecraft.options.fpsLimit;
            if (bl && this.minecraft.world != null) {
                this.minecraft.m_2080361().push("level");
                int m = Math.min(Minecraft.getCurrentFps(), k);
                m = Math.max(m, 60);
                long n = Utils.getTimeNanos() - l;
                long o = Math.max(1000000000 / m / 4 - n, 0L);
                this.renderWorld(f, Utils.getTimeNanos() + o);
                if (this.minecraft.isSingleplayer() && this.f_8753513 < Utils.getTimeMillis() - 1000L) {
                    this.f_8753513 = Utils.getTimeMillis();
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

                this.minecraft.m_2080361().swap("gui");
                if (!this.minecraft.options.hideGui || this.minecraft.screen != null) {
                    GlStateManager.alphaFunc(516, 0.1F);
                    this.minecraft.window.setupGuiState(Minecraft.IS_MAC);
                    this.renderHandsInInventory(this.minecraft.window.getGuiScaledWidth(), this.minecraft.window.getGuiScaledHeight(), f);
                    this.minecraft.gui.render(f);
                }

                this.minecraft.m_2080361().pop();
            } else {
                GlStateManager.viewport(0, 0, this.minecraft.window.getWidth(), this.minecraft.window.getHeight());
                GlStateManager.matrixMode(5889);
                GlStateManager.loadIdentity();
                GlStateManager.matrixMode(5888);
                GlStateManager.loadIdentity();
                this.minecraft.window.setupGuiState(Minecraft.IS_MAC);
            }

            if (this.minecraft.screen != null) {
                GlStateManager.clear(256, Minecraft.IS_MAC);

                try {
                    this.minecraft.screen.render(i, j, this.minecraft.getTickDelta());
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.of(throwable, "Rendering screen");
                    CrashReportCategory crashReportCategory = crashReport.addCategory("Screen render details");
                    crashReportCategory.add("Screen name", () -> this.minecraft.screen.getClass().getCanonicalName());
                    crashReportCategory.add(
                        "Mouse location",
                        () -> String.format(
                            Locale.ROOT, "Scaled: (%d, %d). Absolute: (%f, %f)", i, j, this.minecraft.mouseHandler.xpos(), this.minecraft.mouseHandler.ypos()
                        )
                    );
                    crashReportCategory.add(
                        "Screen size",
                        () -> String.format(
                            Locale.ROOT,
                            "Scaled: (%d, %d). Absolute: (%d, %d). Scale factor of %f",
                            this.minecraft.window.getGuiScaledWidth(),
                            this.minecraft.window.getGuiScaledHeight(),
                            this.minecraft.window.getWidth(),
                            this.minecraft.window.getHeight(),
                            this.minecraft.window.getGuiScale()
                        )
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
            NativeImage nativeImage = Screenshot.take(this.minecraft.window.getWidth(), this.minecraft.window.getHeight(), this.minecraft.getRenderTarget());
            SimpleResource.RESOURCE_IO.execute(() -> {
                int i = nativeImage.getWidth();
                int j = nativeImage.getHeight();
                int k = 0;
                int l = 0;
                if (i > j) {
                    k = (i - j) / 2;
                    i = j;
                } else {
                    l = (j - i) / 2;
                    j = i;
                }

                try (NativeImage nativeImage2 = new NativeImage(64, 64, false)) {
                    nativeImage.resizeSubRectTo(k, l, i, j, nativeImage2);
                    nativeImage2.write(this.minecraft.getServer().getIcon());
                } catch (IOException iOException) {
                    LOGGER.warn("Couldn't save auto screenshot", iOException);
                } finally {
                    nativeImage.close();
                }
            });
        }
    }

    public void renderStreamOverlay(float f) {
        this.minecraft.window.setupGuiState(Minecraft.IS_MAC);
    }

    private boolean shouldRenderBlockOutline() {
        if (!this.renderBlockOutline) {
            return false;
        }

        Entity entity = this.minecraft.getCamera();
        boolean bl = entity instanceof PlayerEntity && !this.minecraft.options.hideGui;
        if (bl && !((PlayerEntity)entity).abilities.canModifyWorld) {
            ItemStack itemStack = ((LivingEntity)entity).getItemInMainHand();
            HitResult hitResult = this.minecraft.crosshairTarget;
            if (hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
                BlockPos blockPos = ((BlockHitResult)hitResult).getPos();
                BlockState blockState = this.minecraft.world.getBlockState(blockPos);
                if (this.minecraft.interactionManager.getGameMode() == GameMode.SPECTATOR) {
                    bl = blockState.m_6834596(this.minecraft.world, blockPos) != null;
                } else {
                    BlockPointer blockPointer = new BlockPointer(this.minecraft.world, blockPos, false);
                    bl = !itemStack.isEmpty()
                        && (
                            itemStack.hasMineBlockOverride(this.minecraft.world.getTagManager(), blockPointer)
                                || itemStack.hasPlaceOnBlockOverride(this.minecraft.world.getTagManager(), blockPointer)
                        );
                }
            }
        }

        return bl;
    }

    public void renderWorld(float f, long l) {
        this.lightMap.update(f);
        if (this.minecraft.getCamera() == null) {
            this.minecraft.setCamera(this.minecraft.player);
        }

        this.pick(f);
        GlStateManager.enableDepthTest();
        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(516, 0.5F);
        this.minecraft.m_2080361().push("center");
        this.render(f, l);
        this.minecraft.m_2080361().pop();
    }

    private void render(float f, long l) {
        WorldRenderer worldRenderer = this.minecraft.worldRenderer;
        ParticleManager particleManager = this.minecraft.particleManager;
        boolean bl = this.shouldRenderBlockOutline();
        GlStateManager.enableCull();
        this.minecraft.m_2080361().swap("clear");
        GlStateManager.viewport(0, 0, this.minecraft.window.getWidth(), this.minecraft.window.getHeight());
        this.fogRenderer.setupClearColor(f);
        GlStateManager.clear(16640, Minecraft.IS_MAC);
        this.minecraft.m_2080361().swap("camera");
        this.setupCamera(f);
        FrustumData frustumData = Frustum.getInstance();
        Camera.setup(this.minecraft.player, this.minecraft.options.perspective == 2, this.renderDistance, frustumData);
        this.minecraft.m_2080361().swap("culling");
        Culler culler = new FrustumCuller(frustumData);
        Entity entity = this.minecraft.getCamera();
        double d = MathHelper.m_4848186(f, entity.prevX, entity.x);
        double e = MathHelper.m_4848186(f, entity.prevY, entity.y);
        double g = MathHelper.m_4848186(f, entity.prevZ, entity.z);
        culler.prepare(d, e, g);
        if (this.minecraft.options.viewDistance >= 4) {
            this.fogRenderer.setupFog(-1, f);
            this.minecraft.m_2080361().swap("sky");
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            GlStateManager.multMatrix(
                Matrix4f.m_1153697(
                    this.getFov(f, true), (float)this.minecraft.window.getWidth() / this.minecraft.window.getHeight(), 0.05F, this.renderDistance * 2.0F
                )
            );
            GlStateManager.matrixMode(5888);
            worldRenderer.renderSky(f);
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            GlStateManager.multMatrix(
                Matrix4f.m_1153697(
                    this.getFov(f, true),
                    (float)this.minecraft.window.getWidth() / this.minecraft.window.getHeight(),
                    0.05F,
                    this.renderDistance * MathHelper.SQRT_TWO
                )
            );
            GlStateManager.matrixMode(5888);
        }

        this.fogRenderer.setupFog(0, f);
        GlStateManager.shadeModel(7425);
        if (entity.y + entity.getEyeHeight() < 128.0) {
            this.renderClouds(worldRenderer, f, d, e, g);
        }

        this.minecraft.m_2080361().swap("prepareterrain");
        this.fogRenderer.setupFog(0, f);
        this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
        Lighting.turnOff();
        this.minecraft.m_2080361().swap("terrain_setup");
        this.minecraft.world.getChunkSource().m_4366730().m_6588904(Integer.MAX_VALUE, true, true);
        worldRenderer.setupRender(entity, f, culler, this.frameId++, this.minecraft.player.isSpectator());
        this.minecraft.m_2080361().swap("updatechunks");
        this.minecraft.worldRenderer.compileChunksUntil(l);
        this.minecraft.m_2080361().swap("terrain");
        GlStateManager.matrixMode(5888);
        GlStateManager.pushMatrix();
        GlStateManager.disableAlphaTest();
        worldRenderer.render(BlockLayer.SOLID, f, entity);
        GlStateManager.enableAlphaTest();
        worldRenderer.render(BlockLayer.CUTOUT_MIPPED, f, entity);
        this.minecraft.getTextureManager().get(TextureAtlas.BLOCKS_LOCATION).pushFilter(false, false);
        worldRenderer.render(BlockLayer.CUTOUT, f, entity);
        this.minecraft.getTextureManager().get(TextureAtlas.BLOCKS_LOCATION).popFilter();
        GlStateManager.shadeModel(7424);
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.matrixMode(5888);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        Lighting.turnOn();
        this.minecraft.m_2080361().swap("entities");
        worldRenderer.renderEntities(entity, culler, f);
        Lighting.turnOff();
        this.disableLightMap();
        GlStateManager.matrixMode(5888);
        GlStateManager.popMatrix();
        if (bl && this.minecraft.crosshairTarget != null) {
            GlStateManager.disableAlphaTest();
            this.minecraft.m_2080361().swap("outline");
            worldRenderer.renderBlockOutline(entity, this.minecraft.crosshairTarget, 0, f);
            GlStateManager.enableAlphaTest();
        }

        if (this.minecraft.debugRenderer.shouldRender()) {
            this.minecraft.debugRenderer.render(f, l);
        }

        this.minecraft.m_2080361().swap("destroyProgress");
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO
        );
        this.minecraft.getTextureManager().get(TextureAtlas.BLOCKS_LOCATION).pushFilter(false, false);
        worldRenderer.renderMiningProgress(Tessellator.getInstance(), Tessellator.getInstance().getBuffer(), entity, f);
        this.minecraft.getTextureManager().get(TextureAtlas.BLOCKS_LOCATION).popFilter();
        GlStateManager.disableBlend();
        this.enableLightMap();
        this.minecraft.m_2080361().swap("litParticles");
        particleManager.renderLit(entity, f);
        Lighting.turnOff();
        this.fogRenderer.setupFog(0, f);
        this.minecraft.m_2080361().swap("particles");
        particleManager.render(entity, f);
        this.disableLightMap();
        GlStateManager.depthMask(false);
        GlStateManager.enableCull();
        this.minecraft.m_2080361().swap("weather");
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
        this.fogRenderer.setupFog(0, f);
        GlStateManager.enableBlend();
        GlStateManager.depthMask(false);
        this.minecraft.getTextureManager().bind(TextureAtlas.BLOCKS_LOCATION);
        GlStateManager.shadeModel(7425);
        this.minecraft.m_2080361().swap("translucent");
        worldRenderer.render(BlockLayer.TRANSLUCENT, f, entity);
        GlStateManager.shadeModel(7424);
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.disableBlend();
        GlStateManager.disableFog();
        if (entity.y + entity.getEyeHeight() >= 128.0) {
            this.minecraft.m_2080361().swap("aboveClouds");
            this.renderClouds(worldRenderer, f, d, e, g);
        }

        this.minecraft.m_2080361().swap("hand");
        if (this.newCamPitch) {
            GlStateManager.clear(256, Minecraft.IS_MAC);
            this.renderItemInHand(f);
        }
    }

    private void renderClouds(WorldRenderer worldRenderer, float f, double d, double e, double g) {
        if (this.minecraft.options.getCloudRenderMode() != 0) {
            this.minecraft.m_2080361().swap("clouds");
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            GlStateManager.multMatrix(
                Matrix4f.m_1153697(
                    this.getFov(f, true), (float)this.minecraft.window.getWidth() / this.minecraft.window.getHeight(), 0.05F, this.renderDistance * 4.0F
                )
            );
            GlStateManager.matrixMode(5888);
            GlStateManager.pushMatrix();
            this.fogRenderer.setupFog(0, f);
            worldRenderer.renderClouds(f, d, e, g);
            GlStateManager.disableFog();
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5889);
            GlStateManager.loadIdentity();
            GlStateManager.multMatrix(
                Matrix4f.m_1153697(
                    this.getFov(f, true),
                    (float)this.minecraft.window.getWidth() / this.minecraft.window.getHeight(),
                    0.05F,
                    this.renderDistance * MathHelper.SQRT_TWO
                )
            );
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
            WorldView worldView = this.minecraft.world;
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
                BlockPos blockPos2 = worldView.getHeight(
                    HeightMap.Type.MOTION_BLOCKING,
                    blockPos.add(this.random.nextInt(10) - this.random.nextInt(10), 0, this.random.nextInt(10) - this.random.nextInt(10))
                );
                Biome biome = worldView.getBiome(blockPos2);
                BlockPos blockPos3 = blockPos2.down();
                if (blockPos2.getY() <= blockPos.getY() + 10
                    && blockPos2.getY() >= blockPos.getY() - 10
                    && biome.getPrecipitation() == Biome.Precipitation.RAIN
                    && biome.getTemperature(blockPos2) >= 0.15F) {
                    double h = this.random.nextDouble();
                    double m = this.random.nextDouble();
                    BlockState blockState = worldView.getBlockState(blockPos3);
                    FluidState fluidState = worldView.getFluidState(blockPos2);
                    VoxelShape voxelShape = blockState.getCollisionShape(worldView, blockPos3);
                    double n = voxelShape.getEndingCoord(Direction.Axis.Y, h, m);
                    double o = fluidState.getHeight(worldView, blockPos2);
                    double p;
                    double q;
                    if (n >= o) {
                        p = n;
                        q = voxelShape.getStartingCoord(Direction.Axis.Y, h, m);
                    } else {
                        p = 0.0;
                        q = 0.0;
                    }

                    if (p > -Double.MAX_VALUE) {
                        if (!fluidState.is(FluidTags.LAVA)
                            && blockState.getBlock() != Blocks.MAGMA
                            && (blockState.getBlock() != Blocks.CAMPFIRE || !blockState.get(CampfireBlock.LIT))) {
                            if (this.random.nextInt(++j) == 0) {
                                d = blockPos3.getX() + h;
                                e = blockPos3.getY() + 0.1F + p - 1.0;
                                g = blockPos3.getZ() + m;
                            }

                            this.minecraft
                                .world
                                .addParticle(ParticleTypes.RAIN, blockPos3.getX() + h, blockPos3.getY() + 0.1F + p, blockPos3.getZ() + m, 0.0, 0.0, 0.0);
                        } else {
                            this.minecraft
                                .world
                                .addParticle(ParticleTypes.SMOKE, blockPos2.getX() + h, blockPos2.getY() + 0.1F - q, blockPos2.getZ() + m, 0.0, 0.0, 0.0);
                        }
                    }
                }
            }

            if (j > 0 && this.random.nextInt(3) < this.weatherSoundAttempts++) {
                this.weatherSoundAttempts = 0;
                if (e > blockPos.getY() + 1 && worldView.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos).getY() > MathHelper.floor(blockPos.getY())) {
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
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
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
            double d = MathHelper.m_4848186(f, entity.prevX, entity.x);
            double e = MathHelper.m_4848186(f, entity.prevY, entity.y);
            double h = MathHelper.m_4848186(f, entity.prevZ, entity.z);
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
                    if (biome.getPrecipitation() != Biome.Precipitation.NONE) {
                        int u = world.getHeight(HeightMap.Type.MOTION_BLOCKING, mutable).getY();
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
                            if (y >= 0.15F) {
                                if (n != 0) {
                                    if (n >= 0) {
                                        tessellator.end();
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
                                        tessellator.end();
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
                tessellator.end();
            }

            bufferBuilder.offset(0.0, 0.0, 0.0);
            GlStateManager.enableCull();
            GlStateManager.disableBlend();
            GlStateManager.alphaFunc(516, 0.1F);
            this.disableLightMap();
        }
    }

    public void resetFogColor(boolean bl) {
        this.fogRenderer.resetColor(bl);
    }

    public void clearState() {
        this.f_7665741 = null;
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
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
        bufferBuilder.vertex(-l - 1, -1 + i, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
        bufferBuilder.vertex(-l - 1, 8 + i, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
        bufferBuilder.vertex(l + 1, 8 + i, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
        bufferBuilder.vertex(l + 1, -1 + i, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
        tessellator.end();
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

    public void m_1914539(ItemStack itemStack) {
        this.f_7665741 = itemStack;
        this.f_0019627 = 40;
        this.f_4946255 = this.random.nextFloat() * 2.0F - 1.0F;
        this.f_5994906 = this.random.nextFloat() * 2.0F - 1.0F;
    }

    private void renderHandsInInventory(int i, int j, float f) {
        if (this.f_7665741 != null && this.f_0019627 > 0) {
            int k = 40 - this.f_0019627;
            float g = (k + f) / 40.0F;
            float h = g * g;
            float l = g * h;
            float m = 10.25F * l * h - 24.95F * h * h + 25.5F * l - 13.8F * h + 4.0F * g;
            float n = m * (float) Math.PI;
            float o = this.f_4946255 * (i / 4);
            float p = this.f_5994906 * (j / 4);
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
            this.minecraft.getItemRenderer().renderItemInHand(this.f_7665741, ModelTransformations.Type.FIXED);
            GlStateManager.popAttributes();
            GlStateManager.popMatrix();
            Lighting.turnOff();
            GlStateManager.enableCull();
            GlStateManager.disableDepthTest();
        }
    }

    public Minecraft getMinecraft() {
        return this.minecraft;
    }

    public float getSkyDarkness(float f) {
        return MathHelper.m_0266501(f, this.lastSkyDarkness, this.skyDarkness);
    }

    public float getRenderDistance() {
        return this.renderDistance;
    }
}

