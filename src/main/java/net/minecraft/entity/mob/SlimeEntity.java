package net.minecraft.entity.mob;

import net.minecraft.class_2656;
import net.minecraft.class_2657;
import net.minecraft.class_2658;
import net.minecraft.class_2659;
import net.minecraft.class_2660;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.FindNearestEntityGoal;
import net.minecraft.entity.ai.goal.FindPlayerGoal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.level.LevelGeneratorType;

public class SlimeEntity extends MobEntity implements Monster {
    public float targetStretch;
    public float stretch;
    public float lastStretch;
    private boolean wasOnGround;

    public SlimeEntity(World var1) {
        super(var1);
        this.entityMotionHelper = new class_2659(this);
        this.goals.add(1, new class_2657(this));
        this.goals.add(2, new class_2656(this));
        this.goals.add(3, new class_2660(this));
        this.goals.add(5, new class_2658(this));
        this.attackGoals.add(1, new FindPlayerGoal(this));
        this.attackGoals.add(3, new FindNearestEntityGoal(this, IronGolemEntity.class));
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, (byte)1);
    }

    protected void setSize(int var1) {
        this.dataTracker.setProperty(16, (byte)var1);
        this.setBounds(0.51000005F * var1, 0.51000005F * var1);
        this.updatePosition(this.x, this.y, this.z);
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(var1 * var1);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.2F + 0.1F * var1);
        this.setHealth(this.getMaxHealth());
        this.experiencePoints = var1;
    }

    public int getSize() {
        return this.dataTracker.getByte(16);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putInt("Size", this.getSize() - 1);
        var1.putBoolean("wasOnGround", this.wasOnGround);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        int var2 = var1.getInt("Size");
        if (var2 < 0) {
            var2 = 0;
        }

        this.setSize(var2 + 1);
        this.wasOnGround = var1.getBoolean("wasOnGround");
    }

    protected ParticleType getParticles() {
        return ParticleType.SLIME;
    }

    protected String getSound() {
        return "mob.slime." + (this.getSize() > 1 ? "big" : "small");
    }

    @Override
    public void tick() {
        if (!this.world.isClient && this.world.getGlobalDifficulty() == Difficulty.PEACEFUL && this.getSize() > 0) {
            this.removed = true;
        }

        this.stretch = this.stretch + (this.targetStretch - this.stretch) * 0.5F;
        this.lastStretch = this.stretch;
        super.tick();
        if (this.onGround && !this.wasOnGround) {
            int var1 = this.getSize();

            for (int var2 = 0; var2 < var1 * 8; var2++) {
                float var3 = this.random.nextFloat() * (float) Math.PI * 2.0F;
                float var4 = this.random.nextFloat() * 0.5F + 0.5F;
                float var5 = MathHelper.sin(var3) * var1 * 0.5F * var4;
                float var6 = MathHelper.cos(var3) * var1 * 0.5F * var4;
                World var10000 = this.world;
                ParticleType var10001 = this.getParticles();
                double var10002 = this.x + var5;
                double var10004 = this.z + var6;
                var10000.addParticle(var10001, var10002, this.getBoundingBox().minY, var10004, 0.0, 0.0, 0.0);
            }

            if (this.method_3097()) {
                this.playSound(this.getSound(), this.getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) / 0.8F);
            }

            this.targetStretch = -0.5F;
        } else if (!this.onGround && this.wasOnGround) {
            this.targetStretch = 1.0F;
        }

        this.wasOnGround = this.onGround;
        this.updateStretch();
    }

    protected void updateStretch() {
        this.targetStretch *= 0.6F;
    }

    protected int getTicksUntilNextJump() {
        return this.random.nextInt(20) + 10;
    }

    protected SlimeEntity method_3091() {
        return new SlimeEntity(this.world);
    }

    @Override
    public void method_8364(int var1) {
        if (var1 == 16) {
            int var2 = this.getSize();
            this.setBounds(0.51000005F * var2, 0.51000005F * var2);
            this.yaw = this.headYaw;
            this.bodyYaw = this.headYaw;
            if (this.isTouchingWater() && this.random.nextInt(20) == 0) {
                this.onSwimmingStart();
            }
        }

        super.method_8364(var1);
    }

    @Override
    public void remove() {
        int var1 = this.getSize();
        if (!this.world.isClient && var1 > 1 && this.getHealth() <= 0.0F) {
            int var2 = 2 + this.random.nextInt(3);

            for (int var3 = 0; var3 < var2; var3++) {
                float var4 = (var3 % 2 - 0.5F) * var1 / 4.0F;
                float var5 = (var3 / 2 - 0.5F) * var1 / 4.0F;
                SlimeEntity var6 = this.method_3091();
                if (this.hasCustomName()) {
                    var6.setCustomName(this.getCustomName());
                }

                if (this.isPersistent()) {
                    var6.setPersistent();
                }

                var6.setSize(var1 / 2);
                var6.refreshPositionAndAngles(this.x + var4, this.y + 0.5, this.z + var5, this.random.nextFloat() * 360.0F, 0.0F);
                this.world.spawnEntity(var6);
            }
        }

        super.remove();
    }

    @Override
    public void pushAwayFrom(Entity var1) {
        super.pushAwayFrom(var1);
        if (var1 instanceof IronGolemEntity && this.isBig()) {
            this.method_11213((LivingEntity)var1);
        }
    }

    @Override
    public void onPlayerCollision(PlayerEntity var1) {
        if (this.isBig()) {
            this.method_11213(var1);
        }
    }

    protected void method_11213(LivingEntity var1) {
        int var2 = this.getSize();
        if (this.canSee(var1) && this.squaredDistanceTo(var1) < 0.6 * var2 * (0.6 * var2) && var1.damage(DamageSource.mob(this), this.getDamageAmount())) {
            this.playSound("mob.attack", 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.dealDamage(this, var1);
        }
    }

    @Override
    public float getEyeHeight() {
        return 0.625F * this.height;
    }

    protected boolean isBig() {
        return this.getSize() > 1;
    }

    protected int getDamageAmount() {
        return this.getSize();
    }

    @Override
    protected String getHurtSound() {
        return "mob.slime." + (this.getSize() > 1 ? "big" : "small");
    }

    @Override
    protected String getDeathSound() {
        return "mob.slime." + (this.getSize() > 1 ? "big" : "small");
    }

    @Override
    protected Item getDefaultDrop() {
        return this.getSize() == 1 ? Items.SLIME_BALL : null;
    }

    @Override
    public boolean canSpawn() {
        Chunk var1 = this.world.getChunk(new BlockPos(MathHelper.floor(this.x), 0, MathHelper.floor(this.z)));
        if (this.world.getLevelProperties().getGeneratorType() == LevelGeneratorType.FLAT && this.random.nextInt(4) != 1) {
            return false;
        }

        if (this.world.getGlobalDifficulty() != Difficulty.PEACEFUL) {
            Biome var2 = this.world.getBiome(new BlockPos(MathHelper.floor(this.x), 0, MathHelper.floor(this.z)));
            if (var2 == Biome.SWAMPLAND
                && this.y > 50.0
                && this.y < 70.0
                && this.random.nextFloat() < 0.5F
                && this.random.nextFloat() < this.world.getMoonSize()
                && this.world.getLightLevelWithNeighbours(new BlockPos(this)) <= this.random.nextInt(8)) {
                return super.canSpawn();
            }

            if (this.random.nextInt(10) == 0 && var1.getRandom(987234911L).nextInt(10) == 0 && this.y < 40.0) {
                return super.canSpawn();
            }
        }

        return false;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F * this.getSize();
    }

    @Override
    public int getLookPitchSpeed() {
        return 0;
    }

    protected boolean makesJumpSound() {
        return this.getSize() > 0;
    }

    protected boolean method_3097() {
        return this.getSize() > 2;
    }

    @Override
    protected void jump() {
        this.velocityY = 0.42F;
        this.velocityDirty = true;
    }

    @Override
    public EntityData initialize(LocalDifficulty var1, EntityData var2) {
        int var3 = this.random.nextInt(3);
        if (var3 < 2 && this.random.nextFloat() < 0.5F * var1.getClampedLocalDifficulty()) {
            var3++;
        }

        int var4 = 1 << var3;
        this.setSize(var4);
        return super.initialize(var1, var2);
    }
}

