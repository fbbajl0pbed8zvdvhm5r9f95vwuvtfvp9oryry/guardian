package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ai.goal.MobEntityActiveTargetGoal;
import net.minecraft.entity.ai.goal.MobEntityPlayerTargetGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.WorldGeneratorType;

public class SlimeEntity extends MobEntity implements Monster {
    public float targetStretch;
    public float stretch;
    public float lastStretch;
    private boolean wasOnGround;

    public SlimeEntity(World var1) {
        super(var1);
        this.movementControl = new SlimeEntity__MovementControl(this);
        this.goalSelector.addGoal(1, new SlimeEntity__SwimAroundGoal(this));
        this.goalSelector.addGoal(2, new SlimeEntity__AttackGoal(this));
        this.goalSelector.addGoal(3, new SlimeEntity__RandomDirectionGoal(this));
        this.goalSelector.addGoal(5, new SlimeEntity__JumpAroundGoal(this));
        this.targetSelector.addGoal(1, new MobEntityPlayerTargetGoal(this));
        this.targetSelector.addGoal(3, new MobEntityActiveTargetGoal(this, IronGolemEntity.class));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, (byte)1);
    }

    protected void setSize(int var1) {
        this.syncedData.update(16, (byte)var1);
        this.setSize(0.51000005F * var1, 0.51000005F * var1);
        this.setPosition(this.x, this.y, this.z);
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(var1 * var1);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.2F + 0.1F * var1);
        this.setHealth(this.getMaxHealth());
        this.xpDrop = var1;
    }

    public int getSize() {
        return this.syncedData.getByte(16);
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("Size", this.getSize() - 1);
        var1.putBoolean("wasOnGround", this.wasOnGround);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        int var2 = var1.getInt("Size");
        if (var2 < 0) {
            var2 = 0;
        }

        this.setSize(var2 + 1);
        this.wasOnGround = var1.getBoolean("wasOnGround");
    }

    protected ParticleType getParticleType() {
        return ParticleType.SLIME;
    }

    protected String getSoundName() {
        return "mob.slime." + (this.getSize() > 1 ? "big" : "small");
    }

    @Override
    public void tick() {
        if (!this.world.isClient && this.world.getDifficulty() == Difficulty.PEACEFUL && this.getSize() > 0) {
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
                ParticleType var10001 = this.getParticleType();
                double var10002 = this.x + var5;
                double var10004 = this.z + var6;
                var10000.addParticle(var10001, var10002, this.getShape().minY, var10004, 0.0, 0.0, 0.0);
            }

            if (this.makesLandSound()) {
                this.playSound(this.getSoundName(), this.getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) / 0.8F);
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

    protected SlimeEntity getInstance() {
        return new SlimeEntity(this.world);
    }

    @Override
    public void onDataValueChanged(int var1) {
        if (var1 == 16) {
            int var2 = this.getSize();
            this.setSize(0.51000005F * var2, 0.51000005F * var2);
            this.yaw = this.headYaw;
            this.bodyYaw = this.headYaw;
            if (this.isInWater() && this.random.nextInt(20) == 0) {
                this.doSplashEffect();
            }
        }

        super.onDataValueChanged(var1);
    }

    @Override
    public void remove() {
        int var1 = this.getSize();
        if (!this.world.isClient && var1 > 1 && this.getHealth() <= 0.0F) {
            int var2 = 2 + this.random.nextInt(3);

            for (int var3 = 0; var3 < var2; var3++) {
                float var4 = (var3 % 2 - 0.5F) * var1 / 4.0F;
                float var5 = (var3 / 2 - 0.5F) * var1 / 4.0F;
                SlimeEntity var6 = this.getInstance();
                if (this.hasCustomName()) {
                    var6.setCustomName(this.getCustomName());
                }

                if (this.isPersistent()) {
                    var6.setPersistent();
                }

                var6.setSize(var1 / 2);
                var6.setPositionAndAngles(this.x + var4, this.y + 0.5, this.z + var5, this.random.nextFloat() * 360.0F, 0.0F);
                this.world.addEntity(var6);
            }
        }

        super.remove();
    }

    @Override
    public void push(Entity var1) {
        super.push(var1);
        if (var1 instanceof IronGolemEntity && this.isBig()) {
            this.damageTargetEntity((LivingEntity)var1);
        }
    }

    @Override
    public void onPlayerCollision(PlayerEntity var1) {
        if (this.isBig()) {
            this.damageTargetEntity(var1);
        }
    }

    protected void damageTargetEntity(LivingEntity var1) {
        int var2 = this.getSize();
        if (this.canSee(var1) && this.squaredDistanceTo(var1) < 0.6 * var2 * (0.6 * var2) && var1.takeDamage(DamageSource.mob(this), this.getDamageAmount())) {
            this.playSound("mob.attack", 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            this.damageEntity(this, var1);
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
    protected Item getDropItem() {
        return this.getSize() == 1 ? Items.SLIME_BALL : null;
    }

    @Override
    public boolean canSpawn() {
        WorldChunk var1 = this.world.getChunk(new BlockPos(MathHelper.floor(this.x), 0, MathHelper.floor(this.z)));
        if (this.world.getData().getGeneratorType() == WorldGeneratorType.FLAT && this.random.nextInt(4) != 1) {
            return false;
        }

        if (this.world.getDifficulty() != Difficulty.PEACEFUL) {
            Biome var2 = this.world.getBiome(new BlockPos(MathHelper.floor(this.x), 0, MathHelper.floor(this.z)));
            if (var2 == Biome.SWAMPLAND
                && this.y > 50.0
                && this.y < 70.0
                && this.random.nextFloat() < 0.5F
                && this.random.nextFloat() < this.world.getMoonSize()
                && this.world.getRawBrightness(new BlockPos(this)) <= this.random.nextInt(8)) {
                return super.canSpawn();
            }

            if (this.random.nextInt(10) == 0 && var1.getRandomForSlime(987234911L).nextInt(10) == 0 && this.y < 40.0) {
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

    protected boolean makesLandSound() {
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
        if (var3 < 2 && this.random.nextFloat() < 0.5F * var1.getMultiplier()) {
            var3++;
        }

        int var4 = 1 << var3;
        this.setSize(var4);
        return super.initialize(var1, var2);
    }
}

