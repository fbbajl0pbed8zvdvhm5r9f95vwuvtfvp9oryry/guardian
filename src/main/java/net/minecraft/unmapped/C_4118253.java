package net.minecraft.unmapped;

import java.util.EnumSet;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.HeightMap;

public abstract class C_4118253 extends MonsterEntity {
    private BlockPos f_9618377;
    private boolean f_1713474;
    private boolean f_8209375;

    protected C_4118253(EntityType<? extends C_4118253> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(4, new C_4118253.C_5269810<>(this, 0.7, 0.595));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.f_9618377 != null) {
            nbtCompound.put("PatrolTarget", NbtUtils.writeBlockPos(this.f_9618377));
        }

        nbtCompound.putBoolean("PatrolLeader", this.f_1713474);
        nbtCompound.putBoolean("Patrolling", this.f_8209375);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("PatrolTarget")) {
            this.f_9618377 = NbtUtils.readBlockPos(nbtCompound.getCompound("PatrolTarget"));
        }

        this.f_1713474 = nbtCompound.getBoolean("PatrolLeader");
        this.f_8209375 = nbtCompound.getBoolean("Patrolling");
    }

    @Override
    public double getRideHeight() {
        return -0.45;
    }

    public boolean m_2709692() {
        return true;
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_6558498 c_6558498, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        if (c_6558498 != C_6558498.f_7572657
            && c_6558498 != C_6558498.f_4367401
            && c_6558498 != C_6558498.f_9632671
            && this.random.nextFloat() < 0.06F
            && this.m_2709692()) {
            this.f_1713474 = true;
        }

        if (this.m_5702226()) {
            this.setEquipment(EquipmentSlot.HEAD, C_1227692.m_6291517());
            this.setInventoryDropChances(EquipmentSlot.HEAD, 2.0F);
        }

        if (c_6558498 == C_6558498.f_7572657) {
            this.f_8209375 = true;
        }

        return super.initialize(worldAccess, localDifficulty, c_6558498, entityData, nbtCompound);
    }

    public static boolean m_5289930(EntityType<? extends C_4118253> entityType, WorldAccess worldAccess, C_6558498 c_6558498, BlockPos blockPos, Random random) {
        return worldAccess.getLight(LightType.BLOCK, blockPos) > 8 ? false : m_9077110(entityType, worldAccess, c_6558498, blockPos, random);
    }

    @Override
    public boolean canDespawn(double d) {
        return !this.f_8209375 || d > 16384.0;
    }

    public void m_9822580(BlockPos blockPos) {
        this.f_9618377 = blockPos;
        this.f_8209375 = true;
    }

    public BlockPos m_2967308() {
        return this.f_9618377;
    }

    public boolean m_9493832() {
        return this.f_9618377 != null;
    }

    public void m_4373755(boolean bl) {
        this.f_1713474 = bl;
        this.f_8209375 = true;
    }

    public boolean m_5702226() {
        return this.f_1713474;
    }

    public boolean m_5378526() {
        return true;
    }

    public void m_4906657() {
        this.f_9618377 = new BlockPos(this).add(-500 + this.random.nextInt(1000), 0, -500 + this.random.nextInt(1000));
        this.f_8209375 = true;
    }

    protected boolean m_5436218() {
        return this.f_8209375;
    }

    public static class C_5269810<T extends C_4118253> extends Goal {
        private final T f_3451983;
        private final double f_4485779;
        private final double f_0239242;

        public C_5269810(T c_4118253, double d, double e) {
            this.f_3451983 = c_4118253;
            this.f_4485779 = d;
            this.f_0239242 = e;
            this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
        }

        @Override
        public boolean canStart() {
            return this.f_3451983.m_5436218() && this.f_3451983.getAttackTarget() == null && !this.f_3451983.hasPassengers() && this.f_3451983.m_9493832();
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public void tick() {
            boolean bl = this.f_3451983.m_5702226();
            PathNavigation pathNavigation = this.f_3451983.getNavigation();
            if (pathNavigation.isDone()) {
                if (bl && this.f_3451983.m_2967308().m_6350174(this.f_3451983.m_1784731(), 10.0)) {
                    this.f_3451983.m_4906657();
                } else {
                    Vec3d vec3d = new Vec3d(this.f_3451983.m_2967308());
                    Vec3d vec3d2 = new Vec3d(this.f_3451983.x, this.f_3451983.y, this.f_3451983.z);
                    Vec3d vec3d3 = vec3d2.subtract(vec3d);
                    vec3d = vec3d3.rotateY(90.0F).scale(0.4).add(vec3d);
                    Vec3d vec3d4 = vec3d.subtract(vec3d2).normalize().scale(10.0).add(vec3d2);
                    BlockPos blockPos = new BlockPos(vec3d4);
                    blockPos = this.f_3451983.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, blockPos);
                    if (!pathNavigation.moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), bl ? this.f_0239242 : this.f_4485779)) {
                        this.m_3189485();
                    } else if (bl) {
                        for (C_4118253 c_4118253 : this.f_3451983
                            .world
                            .m_1263396(C_4118253.class, this.f_3451983.getShape().expand(16.0), c_4118253x -> !c_4118253x.m_5702226() && c_4118253x.m_5378526())) {
                            c_4118253.m_9822580(blockPos);
                        }
                    }
                }
            }
        }

        private void m_3189485() {
            Random random = this.f_3451983.getRandom();
            BlockPos blockPos = this.f_3451983
                .world
                .getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(this.f_3451983).add(-8 + random.nextInt(16), 0, -8 + random.nextInt(16)));
            this.f_3451983.getNavigation().moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.f_4485779);
        }
    }
}

