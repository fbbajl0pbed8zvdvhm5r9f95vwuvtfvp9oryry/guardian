package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.dimension.DimensionType;
import org.joml.Vector3f;

/**
 * The lightmap texture manager maintains a texture containing the RGBA overlay for each of the 16&times;16 sky and block light combinations.
 * <p>
 * Also contains some utilities to pack and unpack lightmap coordinates from sky and block light values,
 * and some lightmap coordinates constants.
 */
@Environment(EnvType.CLIENT)
public class LightmapTextureManager implements AutoCloseable {
    /**
     * Represents the maximum lightmap coordinate, where both sky light and block light equals {@code 15}.
     * The value of this maximum lightmap coordinate is {@value}.
     */
    public static final int MAX_LIGHT_COORDINATE = 15728880;
    /**
     * Represents the maximum sky-light-wise lightmap coordinate whose value is {@value}.
     * This is equivalent to a {@code 15} sky light and {@code 0} block light.
     */
    public static final int MAX_SKY_LIGHT_COORDINATE = 15728640;
    /**
     * Represents the maximum block-light-wise lightmap coordinate whose value is {@value}.
     * This is equivalent to a {@code 0} sky light and {@code 15} block light.
     */
    public static final int MAX_BLOCK_LIGHT_COORDINATE = 240;
    private final NativeImageBackedTexture texture;
    private final NativeImage image;
    private final Identifier textureIdentifier;
    private boolean dirty;
    private float flickerIntensity;
    private final GameRenderer renderer;
    private final MinecraftClient client;

    public LightmapTextureManager(GameRenderer renderer, MinecraftClient client) {
        this.renderer = renderer;
        this.client = client;
        this.texture = new NativeImageBackedTexture(16, 16, false);
        this.textureIdentifier = this.client.getTextureManager().registerDynamicTexture("light_map", this.texture);
        this.image = this.texture.getImage();

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                this.image.setColor(j, i, -1);
            }
        }

        this.texture.upload();
    }

    @Override
    public void close() {
        this.texture.close();
    }

    public void tick() {
        this.flickerIntensity = this.flickerIntensity + (float)((Math.random() - Math.random()) * Math.random() * Math.random() * 0.1);
        this.flickerIntensity *= 0.9F;
        this.dirty = true;
    }

    public void disable() {
        RenderSystem.setShaderTexture(2, 0);
    }

    public void enable() {
        RenderSystem.setShaderTexture(2, this.textureIdentifier);
        this.client.getTextureManager().bindTexture(this.textureIdentifier);
        RenderSystem.texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MIN_FILTER, GlConst.GL_LINEAR);
        RenderSystem.texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MAG_FILTER, GlConst.GL_LINEAR);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private float getDarknessFactor(float delta) {
        if (this.client.player.hasStatusEffect(StatusEffects.DARKNESS)) {
            StatusEffectInstance statusEffectInstance = this.client.player.getStatusEffect(StatusEffects.DARKNESS);
            if (statusEffectInstance != null && statusEffectInstance.getFactorCalculationData().isPresent()) {
                return statusEffectInstance.getFactorCalculationData().get().lerp(this.client.player, delta);
            }
        }

        return 0.0F;
    }

    private float getDarkness(LivingEntity entity, float factor, float delta) {
        float f = 0.45F * factor;
        return Math.max(0.0F, MathHelper.cos((entity.age - delta) * (float) Math.PI * 0.025F) * f);
    }

    public void update(float delta) {
        if (this.dirty) {
            this.dirty = false;
            this.client.getProfiler().push("lightTex");
            ClientWorld clientWorld = this.client.world;
            if (clientWorld != null) {
                float f = clientWorld.getStarBrightness(1.0F);
                float g;
                if (clientWorld.getLightningTicksLeft() > 0) {
                    g = 1.0F;
                } else {
                    g = f * 0.95F + 0.05F;
                }

                float i = this.client.options.getDarknessEffectScale().getValue().floatValue();
                float j = this.getDarknessFactor(delta) * i;
                float k = this.getDarkness(this.client.player, j, delta) * i;
                float l = this.client.player.getUnderwaterVisibility();
                float m;
                if (this.client.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                    m = GameRenderer.getNightVisionStrength(this.client.player, delta);
                } else if (l > 0.0F && this.client.player.hasStatusEffect(StatusEffects.CONDUIT_POWER)) {
                    m = l;
                } else {
                    m = 0.0F;
                }

                Vector3f vector3f = new Vector3f(f, f, 1.0F).lerp(new Vector3f(1.0F, 1.0F, 1.0F), 0.35F);
                float p = this.flickerIntensity + 1.5F;
                Vector3f vector3f2 = new Vector3f();

                for (int q = 0; q < 16; q++) {
                    for (int r = 0; r < 16; r++) {
                        float s = getBrightness(clientWorld.getDimension(), q) * g;
                        float t = getBrightness(clientWorld.getDimension(), r) * p;
                        float u = t;
                        float v = t * ((t * 0.6F + 0.4F) * 0.6F + 0.4F);
                        float w = t * (t * t * 0.6F + 0.4F);
                        vector3f2.set(u, v, w);
                        boolean bl = clientWorld.getDimensionEffects().shouldBrightenLighting();
                        if (bl) {
                            vector3f2.lerp(new Vector3f(0.99F, 1.12F, 1.0F), 0.25F);
                            clamp(vector3f2);
                        } else {
                            Vector3f vector3f3 = new Vector3f(vector3f).mul(s);
                            vector3f2.add(vector3f3);
                            vector3f2.lerp(new Vector3f(0.75F, 0.75F, 0.75F), 0.04F);
                            if (this.renderer.getSkyDarkness(delta) > 0.0F) {
                                float x = this.renderer.getSkyDarkness(delta);
                                Vector3f vector3f4 = new Vector3f(vector3f2).mul(0.7F, 0.6F, 0.6F);
                                vector3f2.lerp(vector3f4, x);
                            }
                        }

                        if (m > 0.0F) {
                            float y = Math.max(vector3f2.x(), Math.max(vector3f2.y(), vector3f2.z()));
                            if (y < 1.0F) {
                                float z = 1.0F / y;
                                Vector3f vector3f5 = new Vector3f(vector3f2).mul(z);
                                vector3f2.lerp(vector3f5, m);
                            }
                        }

                        if (!bl) {
                            if (k > 0.0F) {
                                vector3f2.add(-k, -k, -k);
                            }

                            clamp(vector3f2);
                        }

                        float ab = this.client.options.getGamma().getValue().floatValue();
                        Vector3f vector3f6 = new Vector3f(this.easeOutQuart(vector3f2.x), this.easeOutQuart(vector3f2.y), this.easeOutQuart(vector3f2.z));
                        vector3f2.lerp(vector3f6, Math.max(0.0F, ab - j));
                        vector3f2.lerp(new Vector3f(0.75F, 0.75F, 0.75F), 0.04F);
                        clamp(vector3f2);
                        vector3f2.mul(255.0F);
                        int bb = 255;
                        int cb = (int)vector3f2.x();
                        int db = (int)vector3f2.y();
                        int eb = (int)vector3f2.z();
                        this.image.setColor(r, q, 0xFF000000 | eb << 16 | db << 8 | cb);
                    }
                }

                this.texture.upload();
                this.client.getProfiler().pop();
            }
        }
    }

    /**
     * Clamps each component of {@code vec} between {@code 0.0f} and {@code 1.0f}.
     */
    private static void clamp(Vector3f vec) {
        vec.set(MathHelper.clamp(vec.x, 0.0F, 1.0F), MathHelper.clamp(vec.y, 0.0F, 1.0F), MathHelper.clamp(vec.z, 0.0F, 1.0F));
    }

    /**
     * Represents an easing function.
     * <p>
     * In this class, it's also used to brighten colors,
     * then the result is used to lerp between the normal and brightened color
     * with the gamma value.
     * 
     * @see <a href="https://easings.net/#easeOutQuart">https://easings.net/#easeOutQuart</a>
     * 
     * @param x represents the absolute progress of the animation in the bounds of 0 (beginning of the animation) and 1 (end of animation)
     */
    private float easeOutQuart(float x) {
        float f = 1.0F - x;
        return 1.0F - f * f * f * f;
    }

    public static float getBrightness(DimensionType type, int lightLevel) {
        float f = lightLevel / 15.0F;
        float g = f / (4.0F - 3.0F * f);
        return MathHelper.lerp(type.ambientLight(), g, 1.0F);
    }

    public static int pack(int block, int sky) {
        return block << 4 | sky << 20;
    }

    public static int getBlockLightCoordinates(int light) {
        return light >> 4 & (MAX_BLOCK_LIGHT_COORDINATE | 65295);
    }

    public static int getSkyLightCoordinates(int light) {
        return light >> 20 & (MAX_BLOCK_LIGHT_COORDINATE | 65295);
    }
}

