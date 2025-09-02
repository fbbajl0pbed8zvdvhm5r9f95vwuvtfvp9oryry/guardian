package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.atlas.Atlases;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class CrackParticle extends BillboardParticle {
    private final float sampleU;
    private final float sampleV;

    CrackParticle(ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Sprite sprite) {
        this(clientWorld, d, e, f, sprite);
        this.velocityX *= 0.1F;
        this.velocityY *= 0.1F;
        this.velocityZ *= 0.1F;
        this.velocityX += g;
        this.velocityY += h;
        this.velocityZ += i;
    }

    @Override
    public BillboardParticle.class_11941 method_74255() {
        return BillboardParticle.class_11941.TERRAIN;
    }

    protected CrackParticle(ClientWorld clientWorld, double d, double e, double f, Sprite sprite) {
        super(clientWorld, d, e, f, 0.0, 0.0, 0.0, sprite);
        this.gravityStrength = 1.0F;
        this.scale /= 2.0F;
        this.sampleU = this.random.nextFloat() * 3.0F;
        this.sampleV = this.random.nextFloat() * 3.0F;
    }

    @Override
    protected float getMinU() {
        return this.field_62632.getFrameU((this.sampleU + 1.0F) / 4.0F);
    }

    @Override
    protected float getMaxU() {
        return this.field_62632.getFrameU(this.sampleU / 4.0F);
    }

    @Override
    protected float getMinV() {
        return this.field_62632.getFrameV(this.sampleV / 4.0F);
    }

    @Override
    protected float getMaxV() {
        return this.field_62632.getFrameV((this.sampleV + 1.0F) / 4.0F);
    }

    @Environment(EnvType.CLIENT)
    public static class CobwebFactory extends CrackParticle.Factory<SimpleParticleType> {
        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            return new CrackParticle(clientWorld, d, e, f, this.method_74256(new ItemStack(Items.COBWEB), clientWorld, random));
        }
    }

    @Environment(EnvType.CLIENT)
    public abstract static class Factory<T extends ParticleEffect> implements ParticleFactory<T> {
        private final ItemRenderState itemRenderState = new ItemRenderState();

        protected Sprite method_74256(ItemStack itemStack, ClientWorld clientWorld, Random random) {
            MinecraftClient.getInstance()
                .getItemModelManager()
                .clearAndUpdate(this.itemRenderState, itemStack, ItemDisplayContext.GROUND, clientWorld, null, 0);
            Sprite sprite = this.itemRenderState.getParticleSprite(random);
            return sprite != null ? sprite : MinecraftClient.getInstance().getAtlasManager().getAtlasTexture(Atlases.BLOCKS).getMissingSprite();
        }
    }

    @Environment(EnvType.CLIENT)
    public static class ItemFactory extends CrackParticle.Factory<ItemStackParticleEffect> {
        public Particle createParticle(
            ItemStackParticleEffect itemStackParticleEffect, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            return new CrackParticle(clientWorld, d, e, f, g, h, i, this.method_74256(itemStackParticleEffect.getItemStack(), clientWorld, random));
        }
    }

    @Environment(EnvType.CLIENT)
    public static class SlimeballFactory extends CrackParticle.Factory<SimpleParticleType> {
        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            return new CrackParticle(clientWorld, d, e, f, this.method_74256(new ItemStack(Items.SLIME_BALL), clientWorld, random));
        }
    }

    @Environment(EnvType.CLIENT)
    public static class SnowballFactory extends CrackParticle.Factory<SimpleParticleType> {
        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            return new CrackParticle(clientWorld, d, e, f, this.method_74256(new ItemStack(Items.SNOWBALL), clientWorld, random));
        }
    }
}

