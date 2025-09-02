package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11944;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

/**
 * A {@link Particle} which renders a camera-facing sprite with a target texture scale.
 */
@Environment(EnvType.CLIENT)
public abstract class BillboardParticle extends Particle {
    protected float scale;
    protected float field_62633 = 1.0F;
    protected float field_62634 = 1.0F;
    protected float field_62635 = 1.0F;
    protected float field_62636 = 1.0F;
    protected float field_62637;
    protected float field_62638;
    protected Sprite field_62632;

    protected BillboardParticle(ClientWorld clientWorld, double d, double e, double f, Sprite sprite) {
        super(clientWorld, d, e, f);
        this.field_62632 = sprite;
        this.scale = 0.1F * (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;
    }

    protected BillboardParticle(ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Sprite sprite) {
        super(clientWorld, d, e, f, g, h, i);
        this.field_62632 = sprite;
        this.scale = 0.1F * (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;
    }

    public BillboardParticle.Rotator getRotator() {
        return BillboardParticle.Rotator.ALL_AXIS;
    }

    public void render(class_11944 lvt1, Camera camera, float f) {
        Quaternionf quaternionf = new Quaternionf();
        this.getRotator().setRotation(quaternionf, camera, f);
        if (this.field_62637 != 0.0F) {
            quaternionf.rotateZ(MathHelper.lerp(f, this.field_62638, this.field_62637));
        }

        this.render(lvt1, camera, quaternionf, f);
    }

    protected void render(class_11944 lvt1, Camera camera, Quaternionf quaternionf, float tickProgress) {
        Vec3d vec3d = camera.getPos();
        float f = (float)(MathHelper.lerp(tickProgress, this.lastX, this.x) - vec3d.getX());
        float g = (float)(MathHelper.lerp(tickProgress, this.lastY, this.y) - vec3d.getY());
        float h = (float)(MathHelper.lerp(tickProgress, this.lastZ, this.z) - vec3d.getZ());
        this.renderVertex(lvt1, quaternionf, f, g, h, tickProgress);
    }

    protected void renderVertex(class_11944 lvt1, Quaternionf quaternionf, float x, float y, float z, float f) {
        lvt1.method_74323(
            this.method_74255(),
            x,
            y,
            z,
            quaternionf.x,
            quaternionf.y,
            quaternionf.z,
            quaternionf.w,
            this.getSize(f),
            this.getMinU(),
            this.getMaxU(),
            this.getMinV(),
            this.getMaxV(),
            ColorHelper.fromFloats(this.field_62636, this.field_62633, this.field_62634, this.field_62635),
            this.getBrightness(f)
        );
    }

    /**
     * {@return the draw scale of this particle, which is used while rendering in {@link #buildGeometry}}
     */
    public float getSize(float tickProgress) {
        return this.scale;
    }

    @Override
    public Particle scale(float scale) {
        this.scale *= scale;
        return super.scale(scale);
    }

    @Override
    public ParticleTextureSheet method_74274() {
        return ParticleTextureSheet.SINGLE_QUADS;
    }

    public void method_74306(SpriteProvider spriteProvider) {
        if (!this.dead) {
            this.method_74307(spriteProvider.getSprite(this.age, this.maxAge));
        }
    }

    protected void method_74307(Sprite sprite) {
        this.field_62632 = sprite;
    }

    /**
     * {@return the lower U coordinate of the UV coordinates used to draw this particle}
     */
    protected float getMinU() {
        return this.field_62632.getMinU();
    }

    /**
     * {@return the upper U coordinate of the UV coordinates used to draw this particle}
     */
    protected float getMaxU() {
        return this.field_62632.getMaxU();
    }

    /**
     * {@return the lower V coordinate of the UV coordinates used to draw this particle}
     */
    protected float getMinV() {
        return this.field_62632.getMinV();
    }

    /**
     * {@return the upper V coordinate of the UV coordinates used to draw this particle}
     */
    protected float getMaxV() {
        return this.field_62632.getMaxV();
    }

    protected abstract BillboardParticle.class_11941 method_74255();

    public void method_74305(float f, float g, float h) {
        this.field_62633 = f;
        this.field_62634 = g;
        this.field_62635 = h;
    }

    protected void method_74308(float f) {
        this.field_62636 = f;
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName()
            + ", Pos ("
            + this.x
            + ","
            + this.y
            + ","
            + this.z
            + "), RGBA ("
            + this.field_62633
            + ","
            + this.field_62634
            + ","
            + this.field_62635
            + ","
            + this.field_62636
            + "), Age "
            + this.age;
    }

    @Environment(EnvType.CLIENT)
    public interface Rotator {
        BillboardParticle.Rotator ALL_AXIS = (quaternion, camera, tickProgress) -> quaternion.set(camera.getRotation());
        BillboardParticle.Rotator Y_AND_W_ONLY = (quaternion, camera, tickProgress) -> quaternion.set(
            0.0F, camera.getRotation().y, 0.0F, camera.getRotation().w
        );

        void setRotation(Quaternionf quaternion, Camera camera, float tickProgress);
    }

    @Environment(EnvType.CLIENT)
    public enum class_11941 {
        TERRAIN(RenderLayer.getTranslucentParticle(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE)),
        OPAQUE(RenderLayer.getOpaqueParticle(SpriteAtlasTexture.PARTICLE_ATLAS_TEXTURE)),
        TRANSLUCENT(RenderLayer.getTranslucentParticle(SpriteAtlasTexture.PARTICLE_ATLAS_TEXTURE));

        private final RenderLayer field_62642;

        class_11941(final RenderLayer renderLayer) {
            this.field_62642 = renderLayer;
        }

        public RenderLayer method_74309() {
            return this.field_62642;
        }
    }
}

