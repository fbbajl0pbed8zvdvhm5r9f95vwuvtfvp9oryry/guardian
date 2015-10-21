package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.MobEntityPlayerTargetGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.FlyingMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class GhastEntity extends FlyingMobEntity implements Monster {
    private static final DataAttribute<Boolean> CHARGING = SyncedData.registerSerializer(GhastEntity.class, DataSerializers.BOOLEAN);
    private int fireballStrength = 1;

    public GhastEntity(World world) {
        super(world);
        this.setSize(4.0F, 4.0F);
        this.immuneToFire = true;
        this.xpDrop = 5;
        this.movementControl = new GhastEntity.MovementControl(this);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(5, new GhastEntity.MoveAroundGoal(this));
        this.goalSelector.addGoal(7, new GhastEntity.LookAroundGoal(this));
        this.goalSelector.addGoal(7, new GhastEntity.ShootFireballGoal(this));
        this.targetSelector.addGoal(1, new MobEntityPlayerTargetGoal(this));
    }

    @Environment(EnvType.CLIENT)
    public boolean isCharging() {
        return this.syncedData.get(CHARGING);
    }

    public void setCharging(boolean bl) {
        this.syncedData.set(CHARGING, bl);
    }

    public int getFireballStrength() {
        return this.fireballStrength;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient && this.world.getDifficulty() == Difficulty.PEACEFUL) {
            this.remove();
        }
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        } else if ("fireball".equals(damageSource.getName()) && damageSource.getAttacker() instanceof PlayerEntity) {
            super.takeDamage(damageSource, 1000.0F);
            ((PlayerEntity)damageSource.getAttacker()).incrementStat(Achievements.KILL_GHAST_WITH_FIREBALL);
            return true;
        } else {
            return super.takeDamage(damageSource, f);
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(CHARGING, false);
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(100.0);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_GHAST_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound() {
        return SoundEvents.ENTITY_GHAST_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_GHAST_DEATH;
    }

    @Override
    protected Item getDropItem() {
        return Items.GUNPOWDER;
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.GHAST;
    }

    @Override
    protected void dropItems(boolean bl, int i) {
        int j = this.random.nextInt(2) + this.random.nextInt(1 + i);

        for (int k = 0; k < j; k++) {
            this.dropItem(Items.GHAST_TEAR, 1);
        }

        j = this.random.nextInt(3) + this.random.nextInt(1 + i);

        for (int l = 0; l < j; l++) {
            this.dropItem(Items.GUNPOWDER, 1);
        }
    }

    @Override
    protected float getSoundVolume() {
        return 10.0F;
    }

    @Override
    public boolean canSpawn() {
        return this.random.nextInt(20) == 0 && super.canSpawn() && this.world.getDifficulty() != Difficulty.PEACEFUL;
    }

    @Override
    public int getLimitPerChunk() {
        return 1;
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("ExplosionPower", this.fireballStrength);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("ExplosionPower", 99)) {
            this.fireballStrength = nbtCompound.getInt("ExplosionPower");
        }
    }

    @Override
    public float getEyeHeight() {
        return 2.6F;
    }

    static class LookAroundGoal extends Goal {
        private GhastEntity ghast;

        public LookAroundGoal(GhastEntity ghastEntity) {
            this.ghast = ghastEntity;
            this.setControls(2);
        }

        @Override
        public boolean canStart() {
            return true;
        }

        @Override
        public void tick() {
            if (this.ghast.getAttackTarget() == null) {
                this.ghast.bodyYaw = this.ghast.yaw = -((float)MathHelper.fastAtan2(this.ghast.velocityX, this.ghast.velocityZ)) * 180.0F / (float) Math.PI;
            } else {
                LivingEntity livingEntity = this.ghast.getAttackTarget();
                double d = 64.0;
                if (livingEntity.squaredDistanceTo(this.ghast) < d * d) {
                    double e = livingEntity.x - this.ghast.x;
                    double f = livingEntity.z - this.ghast.z;
                    this.ghast.bodyYaw = this.ghast.yaw = -((float)MathHelper.fastAtan2(e, f)) * 180.0F / (float) Math.PI;
                }
            }
        }
    }

    static class MoveAroundGoal extends Goal {
        private GhastEntity ghast;

        public MoveAroundGoal(GhastEntity ghastEntity) {
            this.ghast = ghastEntity;
            this.setControls(1);
        }

        @Override
        public boolean canStart() {
            net.minecraft.entity.ai.control.MovementControl movementControl = this.ghast.getMovementControl();
            if (!movementControl.isMoving()) {
                return true;
            }

            double d = movementControl.getX() - this.ghast.x;
            double e = movementControl.getY() - this.ghast.y;
            double f = movementControl.getZ() - this.ghast.z;
            double g = d * d + e * e + f * f;
            return g < 1.0 || g > 3600.0;
        }

        @Override
        public boolean shouldContinue() {
            return false;
        }

        @Override
        public void start() {
            Random random = this.ghast.getRandom();
            double d = this.ghast.x + (random.nextFloat() * 2.0F - 1.0F) * 16.0F;
            double e = this.ghast.y + (random.nextFloat() * 2.0F - 1.0F) * 16.0F;
            double f = this.ghast.z + (random.nextFloat() * 2.0F - 1.0F) * 16.0F;
            this.ghast.getMovementControl().update(d, e, f, 1.0);
        }
    }

    static class MovementControl extends net.minecraft.entity.ai.control.MovementControl {
        private GhastEntity ghast;
        private int cooldown;

        public MovementControl(GhastEntity ghastEntity) {
            super(ghastEntity);
            this.ghast = ghastEntity;
        }

        @Override
        public void tick() {
            if (this.operation == net.minecraft.entity.ai.control.MovementControl.Operation.MOVE_TO) {
                double d = this.x - this.ghast.x;
                double e = this.y - this.ghast.y;
                double f = this.z - this.ghast.z;
                double g = d * d + e * e + f * f;
                if (this.cooldown-- <= 0) {
                    this.cooldown = this.cooldown + this.ghast.getRandom().nextInt(5) + 2;
                    g = MathHelper.sqrt(g);
                    if (this.hasLineOfSight(this.x, this.y, this.z, g)) {
                        this.ghast.velocityX += d / g * 0.1;
                        this.ghast.velocityY += e / g * 0.1;
                        this.ghast.velocityZ += f / g * 0.1;
                    } else {
                        this.operation = net.minecraft.entity.ai.control.MovementControl.Operation.WAIT;
                    }
                }
            }
        }

        private boolean hasLineOfSight(double d, double e, double f, double g) {
            double h = (d - this.ghast.x) / g;
            double i = (e - this.ghast.y) / g;
            double j = (f - this.ghast.z) / g;
            Box box = this.ghast.getShape();

            for (int k = 1; k < g; k++) {
                box = box.moved(h, i, j);
                if (!this.ghast.world.getCollisions(this.ghast, box).isEmpty()) {
                    return false;
                }
            }

            return true;
        }
    }

    static class ShootFireballGoal extends Goal {
        private GhastEntity ghast;
        public int chargeTicks;

        public ShootFireballGoal(GhastEntity ghastEntity) {
            this.ghast = ghastEntity;
        }

        @Override
        public boolean canStart() {
            return this.ghast.getAttackTarget() != null;
        }

        @Override
        public void start() {
            this.chargeTicks = 0;
        }

        @Override
        public void stop() {
            this.ghast.setCharging(false);
        }

        @Override
        public void tick() {
            LivingEntity livingEntity = this.ghast.getAttackTarget();
            double d = 64.0;
            if (livingEntity.squaredDistanceTo(this.ghast) < d * d && this.ghast.canSee(livingEntity)) {
                World world = this.ghast.world;
                this.chargeTicks++;
                if (this.chargeTicks == 10) {
                    world.doEvent(null, 1015, new BlockPos(this.ghast), 0);
                }

                if (this.chargeTicks == 20) {
                    double e = 4.0;
                    Vec3d vec3d = this.ghast.getRotationVec(1.0F);
                    double f = livingEntity.x - (this.ghast.x + vec3d.x * e);
                    double g = livingEntity.getShape().minY + livingEntity.height / 2.0F - (0.5 + this.ghast.y + this.ghast.height / 2.0F);
                    double h = livingEntity.z - (this.ghast.z + vec3d.z * e);
                    world.doEvent(null, 1016, new BlockPos(this.ghast), 0);
                    FireballEntity fireballEntity = new FireballEntity(world, this.ghast, f, g, h);
                    fireballEntity.explosionPower = this.ghast.getFireballStrength();
                    fireballEntity.x = this.ghast.x + vec3d.x * e;
                    fireballEntity.y = this.ghast.y + this.ghast.height / 2.0F + 0.5;
                    fireballEntity.z = this.ghast.z + vec3d.z * e;
                    world.addEntity(fireballEntity);
                    this.chargeTicks = -40;
                }
            } else if (this.chargeTicks > 0) {
                this.chargeTicks--;
            }

            this.ghast.setCharging(this.chargeTicks > 10);
        }
    }
}

