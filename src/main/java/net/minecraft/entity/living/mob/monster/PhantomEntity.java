package net.minecraft.entity.living.mob.monster;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.control.BodyControl;
import net.minecraft.entity.ai.control.LookControl;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.FlyingMobEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.HeightMap;

public class PhantomEntity extends FlyingMobEntity implements Monster {
    private static final DataAttribute<Integer> SIZE = SyncedData.registerSerializer(PhantomEntity.class, DataSerializers.INTEGER);
    private Vec3d targetPosition = Vec3d.ZERO;
    private BlockPos circlingCenter = BlockPos.ORIGIN;
    private PhantomEntity.PhantomMovementType movementType = PhantomEntity.PhantomMovementType.CIRCLE;

    public PhantomEntity(EntityType<? extends PhantomEntity> entityType, World world) {
        super(entityType, world);
        this.xpDrop = 5;
        this.movementControl = new PhantomEntity.PhantomMoveControl(this);
        this.lookControl = new PhantomEntity.PhantomLookControl(this);
    }

    @Override
    protected BodyControl createBodyControl() {
        return new PhantomEntity.PhantomBodyControl(this);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(1, new PhantomEntity.StartAttackGoal());
        this.goalSelector.addGoal(2, new PhantomEntity.SwoopMovementGoal());
        this.goalSelector.addGoal(3, new PhantomEntity.CircleMovementGoal());
        this.targetSelector.addGoal(1, new PhantomEntity.FindTargetGoal());
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(SIZE, 0);
    }

    public void setPhantomSize(int i) {
        this.syncedData.set(SIZE, MathHelper.clamp(i, 0, 64));
    }

    private void onSizeChanged() {
        this.m_84943753();
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(6 + this.getPhantomSize());
    }

    public int getPhantomSize() {
        return this.syncedData.get(SIZE);
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
        return c_40419101.f_84971353 * 0.35F;
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (SIZE.equals(dataAttribute)) {
            this.onSizeChanged();
        }

        super.onDataValueChanged(dataAttribute);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.world.isClient) {
            float f = MathHelper.cos((this.getNetworkId() * 3 + this.ticks) * 0.13F + (float) Math.PI);
            float g = MathHelper.cos((this.getNetworkId() * 3 + this.ticks + 1) * 0.13F + (float) Math.PI);
            if (f > 0.0F && g <= 0.0F) {
                this.world
                    .playSound(
                        this.x,
                        this.y,
                        this.z,
                        SoundEvents.ENTITY_PHANTOM_FLAP,
                        this.getSoundCategory(),
                        0.95F + this.random.nextFloat() * 0.05F,
                        0.95F + this.random.nextFloat() * 0.05F,
                        false
                    );
            }

            int i = this.getPhantomSize();
            float h = MathHelper.cos(this.yaw * (float) (Math.PI / 180.0)) * (1.3F + 0.21F * i);
            float j = MathHelper.sin(this.yaw * (float) (Math.PI / 180.0)) * (1.3F + 0.21F * i);
            float k = (0.3F + f * 0.45F) * (i * 0.2F + 1.0F);
            this.world.addParticle(ParticleTypes.MYCELIUM, this.x + h, this.y + k, this.z + j, 0.0, 0.0, 0.0);
            this.world.addParticle(ParticleTypes.MYCELIUM, this.x - h, this.y + k, this.z - j, 0.0, 0.0, 0.0);
        }

        if (!this.world.isClient && this.world.getDifficulty() == Difficulty.PEACEFUL) {
            this.remove();
        }
    }

    @Override
    public void mobTick() {
        if (this.isAffectedByDaylight()) {
            this.setOnFireFor(8);
        }

        super.mobTick();
    }

    @Override
    protected void mobAiTick() {
        super.mobAiTick();
    }

    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        this.circlingCenter = new BlockPos(this).up(5);
        this.setPhantomSize(0);
        return super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("AX")) {
            this.circlingCenter = new BlockPos(nbtCompound.getInt("AX"), nbtCompound.getInt("AY"), nbtCompound.getInt("AZ"));
        }

        this.setPhantomSize(nbtCompound.getInt("Size"));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("AX", this.circlingCenter.getX());
        nbtCompound.putInt("AY", this.circlingCenter.getY());
        nbtCompound.putInt("AZ", this.circlingCenter.getZ());
        nbtCompound.putInt("Size", this.getPhantomSize());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double d) {
        return true;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.MOBS;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_PHANTOM_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_PHANTOM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_PHANTOM_DEATH;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    protected float getSoundVolume() {
        return 1.0F;
    }

    @Override
    public boolean m_33497769(EntityType<?> entityType) {
        return true;
    }

    @Override
    public C_40419101 m_60586373(C_76709098 c_76709098) {
        int i = this.getPhantomSize();
        C_40419101 c_40419101 = super.m_60586373(c_76709098);
        float f = (c_40419101.f_94317505 + 0.2F * i) / c_40419101.f_94317505;
        return c_40419101.m_49182340(f);
    }

    class CircleMovementGoal extends PhantomEntity.MovementGoal {
        private float angle;
        private float radius;
        private float yOffset;
        private float circlingDirection;

        private CircleMovementGoal() {
        }

        @Override
        public boolean canStart() {
            return PhantomEntity.this.getAttackTarget() == null || PhantomEntity.this.movementType == PhantomEntity.PhantomMovementType.CIRCLE;
        }

        @Override
        public void start() {
            this.radius = 5.0F + PhantomEntity.this.random.nextFloat() * 10.0F;
            this.yOffset = -4.0F + PhantomEntity.this.random.nextFloat() * 9.0F;
            this.circlingDirection = PhantomEntity.this.random.nextBoolean() ? 1.0F : -1.0F;
            this.adjustDirection();
        }

        @Override
        public void tick() {
            if (PhantomEntity.this.random.nextInt(350) == 0) {
                this.yOffset = -4.0F + PhantomEntity.this.random.nextFloat() * 9.0F;
            }

            if (PhantomEntity.this.random.nextInt(250) == 0) {
                this.radius++;
                if (this.radius > 15.0F) {
                    this.radius = 5.0F;
                    this.circlingDirection = -this.circlingDirection;
                }
            }

            if (PhantomEntity.this.random.nextInt(450) == 0) {
                this.angle = PhantomEntity.this.random.nextFloat() * 2.0F * (float) Math.PI;
                this.adjustDirection();
            }

            if (this.isNearTarget()) {
                this.adjustDirection();
            }

            if (PhantomEntity.this.targetPosition.y < PhantomEntity.this.y && !PhantomEntity.this.world.isAir(new BlockPos(PhantomEntity.this).down(1))) {
                this.yOffset = Math.max(1.0F, this.yOffset);
                this.adjustDirection();
            }

            if (PhantomEntity.this.targetPosition.y > PhantomEntity.this.y && !PhantomEntity.this.world.isAir(new BlockPos(PhantomEntity.this).up(1))) {
                this.yOffset = Math.min(-1.0F, this.yOffset);
                this.adjustDirection();
            }
        }

        private void adjustDirection() {
            if (BlockPos.ORIGIN.equals(PhantomEntity.this.circlingCenter)) {
                PhantomEntity.this.circlingCenter = new BlockPos(PhantomEntity.this);
            }

            this.angle = this.angle + this.circlingDirection * 15.0F * (float) (Math.PI / 180.0);
            PhantomEntity.this.targetPosition = new Vec3d(PhantomEntity.this.circlingCenter)
                .add(this.radius * MathHelper.cos(this.angle), -4.0F + this.yOffset, this.radius * MathHelper.sin(this.angle));
        }
    }

    class FindTargetGoal extends Goal {
        private final C_33411697 f_58664904 = new C_33411697().m_19840068(64.0);
        private int delay = 20;

        private FindTargetGoal() {
        }

        @Override
        public boolean canStart() {
            if (this.delay > 0) {
                this.delay--;
                return false;
            }

            this.delay = 60;
            List<PlayerEntity> list = PhantomEntity.this.world
                .m_78124974(this.f_58664904, PhantomEntity.this, PhantomEntity.this.getShape().grown(16.0, 64.0, 16.0));
            if (!list.isEmpty()) {
                list.sort((playerEntityx, playerEntity2) -> playerEntityx.y > playerEntity2.y ? -1 : 1);

                for (PlayerEntity playerEntity : list) {
                    if (PhantomEntity.this.m_42581783(playerEntity, C_33411697.f_36661685)) {
                        PhantomEntity.this.setAttackTarget(playerEntity);
                        return true;
                    }
                }
            }

            return false;
        }

        @Override
        public boolean shouldContinue() {
            LivingEntity livingEntity = PhantomEntity.this.getAttackTarget();
            return livingEntity != null ? PhantomEntity.this.m_42581783(livingEntity, C_33411697.f_36661685) : false;
        }
    }

    abstract class MovementGoal extends Goal {
        public MovementGoal() {
            this.setControls(1);
        }

        protected boolean isNearTarget() {
            return PhantomEntity.this.targetPosition.squaredDistanceTo(PhantomEntity.this.x, PhantomEntity.this.y, PhantomEntity.this.z) < 4.0;
        }
    }

    class PhantomBodyControl extends BodyControl {
        public PhantomBodyControl(LivingEntity livingEntity) {
            super(livingEntity);
        }

        @Override
        public void tick() {
            PhantomEntity.this.headYaw = PhantomEntity.this.bodyYaw;
            PhantomEntity.this.bodyYaw = PhantomEntity.this.yaw;
        }
    }

    class PhantomLookControl extends LookControl {
        public PhantomLookControl(MobEntity mobEntity) {
            super(mobEntity);
        }

        @Override
        public void tick() {
        }
    }

    class PhantomMoveControl extends MovementControl {
        private float targetSpeed = 0.1F;

        public PhantomMoveControl(MobEntity mobEntity) {
            super(mobEntity);
        }

        @Override
        public void tick() {
            if (PhantomEntity.this.collidingHorizontally) {
                PhantomEntity.this.yaw += 180.0F;
                this.targetSpeed = 0.1F;
            }

            float f = (float)(PhantomEntity.this.targetPosition.x - PhantomEntity.this.x);
            float g = (float)(PhantomEntity.this.targetPosition.y - PhantomEntity.this.y);
            float h = (float)(PhantomEntity.this.targetPosition.z - PhantomEntity.this.z);
            double d = MathHelper.sqrt(f * f + h * h);
            double e = 1.0 - MathHelper.abs(g * 0.7F) / d;
            f = (float)(f * e);
            h = (float)(h * e);
            d = MathHelper.sqrt(f * f + h * h);
            double i = MathHelper.sqrt(f * f + h * h + g * g);
            float j = PhantomEntity.this.yaw;
            float k = (float)MathHelper.fastAtan2(h, f);
            float l = MathHelper.wrapDegrees(PhantomEntity.this.yaw + 90.0F);
            float m = MathHelper.wrapDegrees(k * (180.0F / (float)Math.PI));
            PhantomEntity.this.yaw = MathHelper.stepUnwrappedAngleTowards(l, m, 4.0F) - 90.0F;
            PhantomEntity.this.bodyYaw = PhantomEntity.this.yaw;
            if (MathHelper.angleBetween(j, PhantomEntity.this.yaw) < 3.0F) {
                this.targetSpeed = MathHelper.stepTowards(this.targetSpeed, 1.8F, 0.005F * (1.8F / this.targetSpeed));
            } else {
                this.targetSpeed = MathHelper.stepTowards(this.targetSpeed, 0.2F, 0.025F);
            }

            float n = (float)(-(MathHelper.fastAtan2(-g, d) * 180.0F / (float)Math.PI));
            PhantomEntity.this.pitch = n;
            float o = PhantomEntity.this.yaw + 90.0F;
            double p = this.targetSpeed * MathHelper.cos(o * (float) (Math.PI / 180.0)) * Math.abs(f / i);
            double q = this.targetSpeed * MathHelper.sin(o * (float) (Math.PI / 180.0)) * Math.abs(h / i);
            double r = this.targetSpeed * MathHelper.sin(n * (float) (Math.PI / 180.0)) * Math.abs(g / i);
            PhantomEntity.this.velocityX = PhantomEntity.this.velocityX + (p - PhantomEntity.this.velocityX) * 0.2;
            PhantomEntity.this.velocityY = PhantomEntity.this.velocityY + (r - PhantomEntity.this.velocityY) * 0.2;
            PhantomEntity.this.velocityZ = PhantomEntity.this.velocityZ + (q - PhantomEntity.this.velocityZ) * 0.2;
        }
    }

    enum PhantomMovementType {
        CIRCLE,
        SWOOP;
    }

    class StartAttackGoal extends Goal {
        private int cooldown;

        private StartAttackGoal() {
        }

        @Override
        public boolean canStart() {
            LivingEntity livingEntity = PhantomEntity.this.getAttackTarget();
            return livingEntity != null ? PhantomEntity.this.m_42581783(PhantomEntity.this.getAttackTarget(), C_33411697.f_36661685) : false;
        }

        @Override
        public void start() {
            this.cooldown = 10;
            PhantomEntity.this.movementType = PhantomEntity.PhantomMovementType.CIRCLE;
            this.startSwoop();
        }

        @Override
        public void stop() {
            PhantomEntity.this.circlingCenter = PhantomEntity.this.world
                .getHeight(HeightMap.Type.MOTION_BLOCKING, PhantomEntity.this.circlingCenter)
                .up(10 + PhantomEntity.this.random.nextInt(20));
        }

        @Override
        public void tick() {
            if (PhantomEntity.this.movementType == PhantomEntity.PhantomMovementType.CIRCLE) {
                this.cooldown--;
                if (this.cooldown <= 0) {
                    PhantomEntity.this.movementType = PhantomEntity.PhantomMovementType.SWOOP;
                    this.startSwoop();
                    this.cooldown = (8 + PhantomEntity.this.random.nextInt(4)) * 20;
                    PhantomEntity.this.playSound(SoundEvents.ENTITY_PHANTOM_SWOOP, 10.0F, 0.95F + PhantomEntity.this.random.nextFloat() * 0.1F);
                }
            }
        }

        private void startSwoop() {
            PhantomEntity.this.circlingCenter = new BlockPos(PhantomEntity.this.getAttackTarget()).up(20 + PhantomEntity.this.random.nextInt(20));
            if (PhantomEntity.this.circlingCenter.getY() < PhantomEntity.this.world.getSeaLevel()) {
                PhantomEntity.this.circlingCenter = new BlockPos(
                    PhantomEntity.this.circlingCenter.getX(), PhantomEntity.this.world.getSeaLevel() + 1, PhantomEntity.this.circlingCenter.getZ()
                );
            }
        }
    }

    class SwoopMovementGoal extends PhantomEntity.MovementGoal {
        private SwoopMovementGoal() {
        }

        @Override
        public boolean canStart() {
            return PhantomEntity.this.getAttackTarget() != null && PhantomEntity.this.movementType == PhantomEntity.PhantomMovementType.SWOOP;
        }

        @Override
        public boolean shouldContinue() {
            LivingEntity livingEntity = PhantomEntity.this.getAttackTarget();
            if (livingEntity == null) {
                return false;
            }

            if (!livingEntity.isAlive()) {
                return false;
            }

            if (!(livingEntity instanceof PlayerEntity) || !((PlayerEntity)livingEntity).isSpectator() && !((PlayerEntity)livingEntity).isCreative()) {
                if (!this.canStart()) {
                    return false;
                }

                if (PhantomEntity.this.ticks % 20 == 0) {
                    List<OcelotEntity> list = PhantomEntity.this.world
                        .m_07436051(OcelotEntity.class, PhantomEntity.this.getShape().expand(16.0), EntityFilter.ALIVE);
                    if (!list.isEmpty()) {
                        for (OcelotEntity ocelotEntity : list) {
                            ocelotEntity.m_10574102();
                        }

                        return false;
                    }
                }

                return true;
            } else {
                return false;
            }
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
            PhantomEntity.this.setAttackTarget(null);
            PhantomEntity.this.movementType = PhantomEntity.PhantomMovementType.CIRCLE;
        }

        @Override
        public void tick() {
            LivingEntity livingEntity = PhantomEntity.this.getAttackTarget();
            PhantomEntity.this.targetPosition = new Vec3d(livingEntity.x, livingEntity.y + livingEntity.m_94915055() * 0.5, livingEntity.z);
            if (PhantomEntity.this.getShape().expand(0.2F).intersects(livingEntity.getShape())) {
                PhantomEntity.this.tryDamage(livingEntity);
                PhantomEntity.this.movementType = PhantomEntity.PhantomMovementType.CIRCLE;
                PhantomEntity.this.world.doEvent(1039, new BlockPos(PhantomEntity.this), 0);
            } else if (PhantomEntity.this.collidingHorizontally || PhantomEntity.this.damagedTimer > 0) {
                PhantomEntity.this.movementType = PhantomEntity.PhantomMovementType.CIRCLE;
            }
        }
    }
}

