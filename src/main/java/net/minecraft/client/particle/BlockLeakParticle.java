package net.minecraft.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.random.Random;

@Environment(EnvType.CLIENT)
public class BlockLeakParticle extends BillboardParticle {
    private final Fluid fluid;
    protected boolean obsidianTear;

    BlockLeakParticle(ClientWorld world, double x, double y, double z, Fluid fluid, Sprite sprite) {
        super(world, x, y, z, sprite);
        this.setBoundingBoxSpacing(0.01F, 0.01F);
        this.gravityStrength = 0.06F;
        this.fluid = fluid;
    }

    protected Fluid getFluid() {
        return this.fluid;
    }

    @Override
    public BillboardParticle.class_11941 method_74255() {
        return BillboardParticle.class_11941.OPAQUE;
    }

    @Override
    public int getBrightness(float tint) {
        return this.obsidianTear ? 240 : super.getBrightness(tint);
    }

    @Override
    public void tick() {
        this.lastX = this.x;
        this.lastY = this.y;
        this.lastZ = this.z;
        this.updateAge();
        if (!this.dead) {
            this.velocityY = this.velocityY - this.gravityStrength;
            this.move(this.velocityX, this.velocityY, this.velocityZ);
            this.updateVelocity();
            if (!this.dead) {
                this.velocityX *= 0.98F;
                this.velocityY *= 0.98F;
                this.velocityZ *= 0.98F;
                if (this.fluid != Fluids.EMPTY) {
                    BlockPos blockPos = BlockPos.ofFloored(this.x, this.y, this.z);
                    FluidState fluidState = this.world.getFluidState(blockPos);
                    if (fluidState.getFluid() == this.fluid && this.y < blockPos.getY() + fluidState.getHeight(this.world, blockPos)) {
                        this.markDead();
                    }
                }
            }
        }
    }

    protected void updateAge() {
        if (this.maxAge-- <= 0) {
            this.markDead();
        }
    }

    protected void updateVelocity() {
    }

    @Environment(EnvType.CLIENT)
    static class ContinuousFalling extends BlockLeakParticle.Falling {
        protected final ParticleEffect nextParticle;

        ContinuousFalling(ClientWorld world, double x, double y, double z, Fluid fluid, ParticleEffect nextParticle, Sprite sprite) {
            super(world, x, y, z, fluid, sprite);
            this.nextParticle = nextParticle;
        }

        @Override
        protected void updateVelocity() {
            if (this.onGround) {
                this.markDead();
                this.world.addParticleClient(this.nextParticle, this.x, this.y, this.z, 0.0, 0.0, 0.0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class Dripping extends BlockLeakParticle {
        private final ParticleEffect nextParticle;

        Dripping(ClientWorld world, double x, double y, double z, Fluid fluid, ParticleEffect nextParticle, Sprite sprite) {
            super(world, x, y, z, fluid, sprite);
            this.nextParticle = nextParticle;
            this.gravityStrength *= 0.02F;
            this.maxAge = 40;
        }

        @Override
        protected void updateAge() {
            if (this.maxAge-- <= 0) {
                this.markDead();
                this.world.addParticleClient(this.nextParticle, this.x, this.y, this.z, this.velocityX, this.velocityY, this.velocityZ);
            }
        }

        @Override
        protected void updateVelocity() {
            this.velocityX *= 0.02;
            this.velocityY *= 0.02;
            this.velocityZ *= 0.02;
        }
    }

    @Environment(EnvType.CLIENT)
    static class DrippingLava extends BlockLeakParticle.Dripping {
        DrippingLava(ClientWorld clientWorld, double d, double e, double f, Fluid fluid, ParticleEffect particleEffect, Sprite sprite) {
            super(clientWorld, d, e, f, fluid, particleEffect, sprite);
        }

        @Override
        protected void updateAge() {
            this.field_62633 = 1.0F;
            this.field_62634 = 16.0F / (40 - this.maxAge + 16);
            this.field_62635 = 4.0F / (40 - this.maxAge + 8);
            super.updateAge();
        }
    }

    @Environment(EnvType.CLIENT)
    static class DripstoneLavaDrip extends BlockLeakParticle.ContinuousFalling {
        DripstoneLavaDrip(ClientWorld clientWorld, double d, double e, double f, Fluid fluid, ParticleEffect particleEffect, Sprite sprite) {
            super(clientWorld, d, e, f, fluid, particleEffect, sprite);
        }

        @Override
        protected void updateVelocity() {
            if (this.onGround) {
                this.markDead();
                this.world.addParticleClient(this.nextParticle, this.x, this.y, this.z, 0.0, 0.0, 0.0);
                SoundEvent soundEvent = this.getFluid() == Fluids.LAVA
                    ? SoundEvents.BLOCK_POINTED_DRIPSTONE_DRIP_LAVA
                    : SoundEvents.BLOCK_POINTED_DRIPSTONE_DRIP_WATER;
                float f = MathHelper.nextBetween(this.random, 0.3F, 1.0F);
                this.world.playSoundClient(this.x, this.y, this.z, soundEvent, SoundCategory.BLOCKS, f, 1.0F, false);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class Falling extends BlockLeakParticle {
        Falling(ClientWorld clientWorld, double d, double e, double f, Fluid fluid, Sprite sprite) {
            this(clientWorld, d, e, f, fluid, (int)(64.0 / (Math.random() * 0.8 + 0.2)), sprite);
        }

        Falling(ClientWorld world, double x, double y, double z, Fluid fluid, int maxAge, Sprite sprite) {
            super(world, x, y, z, fluid, sprite);
            this.maxAge = maxAge;
        }

        @Override
        protected void updateVelocity() {
            if (this.onGround) {
                this.markDead();
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class FallingHoney extends BlockLeakParticle.ContinuousFalling {
        FallingHoney(ClientWorld clientWorld, double d, double e, double f, Fluid fluid, ParticleEffect particleEffect, Sprite sprite) {
            super(clientWorld, d, e, f, fluid, particleEffect, sprite);
        }

        @Override
        protected void updateVelocity() {
            if (this.onGround) {
                this.markDead();
                this.world.addParticleClient(this.nextParticle, this.x, this.y, this.z, 0.0, 0.0, 0.0);
                float f = MathHelper.nextBetween(this.random, 0.3F, 1.0F);
                this.world.playSoundClient(this.x, this.y, this.z, SoundEvents.BLOCK_BEEHIVE_DRIP, SoundCategory.BLOCKS, f, 1.0F, false);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class Landing extends BlockLeakParticle {
        Landing(ClientWorld clientWorld, double d, double e, double f, Fluid fluid, Sprite sprite) {
            super(clientWorld, d, e, f, fluid, sprite);
            this.maxAge = (int)(16.0 / (Math.random() * 0.8 + 0.2));
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11913 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62597;

        public class_11913(SpriteProvider spriteProvider) {
            this.field_62597 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle blockLeakParticle = new BlockLeakParticle.DripstoneLavaDrip(
                clientWorld, d, e, f, Fluids.LAVA, ParticleTypes.LANDING_LAVA, this.field_62597.getSprite(random)
            );
            blockLeakParticle.method_74305(1.0F, 0.2857143F, 0.083333336F);
            return blockLeakParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11914 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62598;

        public class_11914(SpriteProvider spriteProvider) {
            this.field_62598 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            return new BlockLeakParticle.DrippingLava(
                clientWorld, d, e, f, Fluids.LAVA, ParticleTypes.FALLING_DRIPSTONE_LAVA, this.field_62598.getSprite(random)
            );
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11915 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62599;

        public class_11915(SpriteProvider spriteProvider) {
            this.field_62599 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle blockLeakParticle = new BlockLeakParticle.DripstoneLavaDrip(
                clientWorld, d, e, f, Fluids.WATER, ParticleTypes.SPLASH, this.field_62599.getSprite(random)
            );
            blockLeakParticle.method_74305(0.2F, 0.3F, 1.0F);
            return blockLeakParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11916 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62600;

        public class_11916(SpriteProvider spriteProvider) {
            this.field_62600 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle blockLeakParticle = new BlockLeakParticle.Dripping(
                clientWorld, d, e, f, Fluids.WATER, ParticleTypes.FALLING_DRIPSTONE_WATER, this.field_62600.getSprite(random)
            );
            blockLeakParticle.method_74305(0.2F, 0.3F, 1.0F);
            return blockLeakParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11917 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62601;

        public class_11917(SpriteProvider spriteProvider) {
            this.field_62601 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle blockLeakParticle = new BlockLeakParticle.FallingHoney(
                clientWorld, d, e, f, Fluids.EMPTY, ParticleTypes.LANDING_HONEY, this.field_62601.getSprite(random)
            );
            blockLeakParticle.gravityStrength = 0.01F;
            blockLeakParticle.method_74305(0.582F, 0.448F, 0.082F);
            return blockLeakParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11918 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62602;

        public class_11918(SpriteProvider spriteProvider) {
            this.field_62602 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle.Dripping dripping = new BlockLeakParticle.Dripping(
                clientWorld, d, e, f, Fluids.EMPTY, ParticleTypes.FALLING_HONEY, this.field_62602.getSprite(random)
            );
            dripping.gravityStrength *= 0.01F;
            dripping.maxAge = 100;
            dripping.method_74305(0.622F, 0.508F, 0.082F);
            return dripping;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11919 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62603;

        public class_11919(SpriteProvider spriteProvider) {
            this.field_62603 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle blockLeakParticle = new BlockLeakParticle.Landing(clientWorld, d, e, f, Fluids.EMPTY, this.field_62603.getSprite(random));
            blockLeakParticle.maxAge = (int)(128.0 / (Math.random() * 0.8 + 0.2));
            blockLeakParticle.method_74305(0.522F, 0.408F, 0.082F);
            return blockLeakParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11920 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62604;

        public class_11920(SpriteProvider spriteProvider) {
            this.field_62604 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle blockLeakParticle = new BlockLeakParticle.ContinuousFalling(
                clientWorld, d, e, f, Fluids.LAVA, ParticleTypes.LANDING_LAVA, this.field_62604.getSprite(random)
            );
            blockLeakParticle.method_74305(1.0F, 0.2857143F, 0.083333336F);
            return blockLeakParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11921 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62605;

        public class_11921(SpriteProvider spriteProvider) {
            this.field_62605 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            return new BlockLeakParticle.DrippingLava(clientWorld, d, e, f, Fluids.LAVA, ParticleTypes.FALLING_LAVA, this.field_62605.getSprite(random));
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11922 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62606;

        public class_11922(SpriteProvider spriteProvider) {
            this.field_62606 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle blockLeakParticle = new BlockLeakParticle.Landing(clientWorld, d, e, f, Fluids.LAVA, this.field_62606.getSprite(random));
            blockLeakParticle.method_74305(1.0F, 0.2857143F, 0.083333336F);
            return blockLeakParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11923 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62607;

        public class_11923(SpriteProvider spriteProvider) {
            this.field_62607 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle blockLeakParticle = new BlockLeakParticle.Falling(clientWorld, d, e, f, Fluids.EMPTY, this.field_62607.getSprite(random));
            blockLeakParticle.maxAge = (int)(16.0 / (Math.random() * 0.8 + 0.2));
            blockLeakParticle.gravityStrength = 0.007F;
            blockLeakParticle.method_74305(0.92F, 0.782F, 0.72F);
            return blockLeakParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11924 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62608;

        public class_11924(SpriteProvider spriteProvider) {
            this.field_62608 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle blockLeakParticle = new BlockLeakParticle.ContinuousFalling(
                clientWorld, d, e, f, Fluids.EMPTY, ParticleTypes.LANDING_OBSIDIAN_TEAR, this.field_62608.getSprite(random)
            );
            blockLeakParticle.obsidianTear = true;
            blockLeakParticle.gravityStrength = 0.01F;
            blockLeakParticle.method_74305(0.51171875F, 0.03125F, 0.890625F);
            return blockLeakParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11925 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62609;

        public class_11925(SpriteProvider spriteProvider) {
            this.field_62609 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle.Dripping dripping = new BlockLeakParticle.Dripping(
                clientWorld, d, e, f, Fluids.EMPTY, ParticleTypes.FALLING_OBSIDIAN_TEAR, this.field_62609.getSprite(random)
            );
            dripping.obsidianTear = true;
            dripping.gravityStrength *= 0.01F;
            dripping.maxAge = 100;
            dripping.method_74305(0.51171875F, 0.03125F, 0.890625F);
            return dripping;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11926 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62610;

        public class_11926(SpriteProvider spriteProvider) {
            this.field_62610 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle blockLeakParticle = new BlockLeakParticle.Landing(clientWorld, d, e, f, Fluids.EMPTY, this.field_62610.getSprite(random));
            blockLeakParticle.obsidianTear = true;
            blockLeakParticle.maxAge = (int)(28.0 / (Math.random() * 0.8 + 0.2));
            blockLeakParticle.method_74305(0.51171875F, 0.03125F, 0.890625F);
            return blockLeakParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11927 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62611;

        public class_11927(SpriteProvider spriteProvider) {
            this.field_62611 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            int j = (int)(64.0F / MathHelper.nextBetween(clientWorld.getRandom(), 0.1F, 0.9F));
            BlockLeakParticle blockLeakParticle = new BlockLeakParticle.Falling(clientWorld, d, e, f, Fluids.EMPTY, j, this.field_62611.getSprite(random));
            blockLeakParticle.gravityStrength = 0.005F;
            blockLeakParticle.method_74305(0.32F, 0.5F, 0.22F);
            return blockLeakParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11928 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62612;

        public class_11928(SpriteProvider spriteProvider) {
            this.field_62612 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle blockLeakParticle = new BlockLeakParticle.ContinuousFalling(
                clientWorld, d, e, f, Fluids.WATER, ParticleTypes.SPLASH, this.field_62612.getSprite(random)
            );
            blockLeakParticle.method_74305(0.2F, 0.3F, 1.0F);
            return blockLeakParticle;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_11929 implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider field_62613;

        public class_11929(SpriteProvider spriteProvider) {
            this.field_62613 = spriteProvider;
        }

        public Particle createParticle(
            SimpleParticleType simpleParticleType, ClientWorld clientWorld, double d, double e, double f, double g, double h, double i, Random random
        ) {
            BlockLeakParticle blockLeakParticle = new BlockLeakParticle.Dripping(
                clientWorld, d, e, f, Fluids.WATER, ParticleTypes.FALLING_WATER, this.field_62613.getSprite(random)
            );
            blockLeakParticle.method_74305(0.2F, 0.3F, 1.0F);
            return blockLeakParticle;
        }
    }
}

