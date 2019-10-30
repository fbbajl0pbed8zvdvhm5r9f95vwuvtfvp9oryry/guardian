package net.minecraft.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;

@Environment(EnvType.CLIENT)
public class LightmapTextureManager implements AutoCloseable {
    private final NativeImageBackedTexture texture;
    private final NativeImage image;
    private final Identifier textureIdentifier;
    private boolean isDirty;
    private float prevFlicker;
    private float flicker;
    private final GameRenderer worldRenderer;
    private final MinecraftClient client;

    public LightmapTextureManager(GameRenderer gameRenderer, MinecraftClient minecraftClient) {
        this.worldRenderer = gameRenderer;
        this.client = minecraftClient;
        this.texture = new NativeImageBackedTexture(16, 16, false);
        this.textureIdentifier = this.client.getTextureManager().registerDynamicTexture("light_map", this.texture);
        this.image = this.texture.getImage();

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                this.image.setPixelRgba(j, i, -1);
            }
        }

        this.texture.upload();
    }

    @Override
    public void close() {
        this.texture.close();
    }

    public void tick() {
        this.flicker = (float)(this.flicker + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.flicker = (float)(this.flicker * 0.9);
        this.prevFlicker = this.prevFlicker + (this.flicker - this.prevFlicker);
        this.isDirty = true;
    }

    public void disable() {
        RenderSystem.activeTexture(33986);
        RenderSystem.disableTexture();
        RenderSystem.activeTexture(33984);
    }

    public void enable() {
        RenderSystem.activeTexture(33986);
        RenderSystem.matrixMode(5890);
        RenderSystem.loadIdentity();
        float f = 0.00390625F;
        RenderSystem.scalef(0.00390625F, 0.00390625F, 0.00390625F);
        RenderSystem.translatef(8.0F, 8.0F, 8.0F);
        RenderSystem.matrixMode(5888);
        this.client.getTextureManager().bindTexture(this.textureIdentifier);
        RenderSystem.texParameter(3553, 10241, 9729);
        RenderSystem.texParameter(3553, 10240, 9729);
        RenderSystem.texParameter(3553, 10242, 10496);
        RenderSystem.texParameter(3553, 10243, 10496);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableTexture();
        RenderSystem.activeTexture(33984);
    }

    public void update(float delta) {
        if (this.isDirty) {
            this.client.getProfiler().push("lightTex");
            World world = this.client.world;
            if (world != null) {
                float f = world.getAmbientLight(1.0F);
                float g = f * 0.95F + 0.05F;
                float h = this.client.player.method_3140();
                float i;
                if (this.client.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                    i = GameRenderer.getNightVisionStrength(this.client.player, delta);
                } else if (h > 0.0F && this.client.player.hasStatusEffect(StatusEffects.CONDUIT_POWER)) {
                    i = h;
                } else {
                    i = 0.0F;
                }

                for (int l = 0; l < 16; l++) {
                    for (int m = 0; m < 16; m++) {
                        float n = this.method_23284(world, l) * g;
                        float o = this.method_23284(world, m) * (this.prevFlicker * 0.1F + 1.5F);
                        if (world.getTicksSinceLightning() > 0) {
                            n = this.method_23284(world, l);
                        }

                        float p = n * (f * 0.65F + 0.35F);
                        float q = n * (f * 0.65F + 0.35F);
                        float r = n;
                        float s = o;
                        float t = o * ((o * 0.6F + 0.4F) * 0.6F + 0.4F);
                        float u = o * (o * o * 0.6F + 0.4F);
                        float v = p + s;
                        float w = q + t;
                        float x = r + u;
                        v = v * 0.96F + 0.03F;
                        w = w * 0.96F + 0.03F;
                        x = x * 0.96F + 0.03F;
                        if (this.worldRenderer.getSkyDarkness(delta) > 0.0F) {
                            float y = this.worldRenderer.getSkyDarkness(delta);
                            v = v * (1.0F - y) + v * 0.7F * y;
                            w = w * (1.0F - y) + w * 0.6F * y;
                            x = x * (1.0F - y) + x * 0.6F * y;
                        }

                        if (world.dimension.getType() == DimensionType.THE_END) {
                            v = 0.22F + s * 0.75F;
                            w = 0.28F + t * 0.75F;
                            x = 0.25F + u * 0.75F;
                        }

                        if (i > 0.0F) {
                            float z = Math.min(1.0F / v, Math.min(1.0F / w, 1.0F / x));
                            v = v * (1.0F - i) + v * z * i;
                            w = w * (1.0F - i) + w * z * i;
                            x = x * (1.0F - i) + x * z * i;
                        }

                        v = MathHelper.clamp(v, 0.0F, 1.0F);
                        w = MathHelper.clamp(w, 0.0F, 1.0F);
                        x = MathHelper.clamp(x, 0.0F, 1.0F);
                        float ab = (float)this.client.options.gamma;
                        float bb = 1.0F - v;
                        float cb = 1.0F - w;
                        float db = 1.0F - x;
                        bb = 1.0F - bb * bb * bb * bb;
                        cb = 1.0F - cb * cb * cb * cb;
                        db = 1.0F - db * db * db * db;
                        v = v * (1.0F - ab) + bb * ab;
                        w = w * (1.0F - ab) + cb * ab;
                        x = x * (1.0F - ab) + db * ab;
                        v = v * 0.96F + 0.03F;
                        w = w * 0.96F + 0.03F;
                        x = x * 0.96F + 0.03F;
                        v = MathHelper.clamp(v, 0.0F, 1.0F);
                        w = MathHelper.clamp(w, 0.0F, 1.0F);
                        x = MathHelper.clamp(x, 0.0F, 1.0F);
                        int eb = 255;
                        int fb = (int)(v * 255.0F);
                        int gb = (int)(w * 255.0F);
                        int hb = (int)(x * 255.0F);
                        this.image.setPixelRgba(m, l, 0xFF000000 | hb << 16 | gb << 8 | fb);
                    }
                }

                this.texture.upload();
                this.isDirty = false;
                this.client.getProfiler().pop();
            }
        }
    }

    private float method_23284(World world, int i) {
        return world.dimension.getLightLevelToBrightness()[i];
    }

    public static int method_23687(int i, int j) {
        return i | j << 16;
    }

    public static int method_23686(int i) {
        return i & 65535;
    }

    public static int method_23688(int i) {
        return i >> 16 & 65535;
    }
}

