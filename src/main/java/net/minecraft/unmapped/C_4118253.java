package net.minecraft.unmapped;

import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.text.Formatting;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.HeightMap;
import org.apache.commons.lang3.tuple.Pair;

public abstract class C_4118253 extends MonsterEntity {
    private BlockPos f_9618377;
    private boolean f_1713474;
    private boolean f_8209375;

    protected C_4118253(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(4, new C_4118253.C_5269810<>(this, 0.7));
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

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_6558498 c_6558498, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        if (this.m_5702226()) {
            this.setEquipment(EquipmentSlot.HEAD, m_2938851());
            this.setInventoryDropChances(EquipmentSlot.HEAD, 2.0F);
        }

        return super.initialize(worldAccess, localDifficulty, c_6558498, entityData, nbtCompound);
    }

    @Override
    public boolean canDespawn() {
        return !this.f_8209375;
    }

    private void m_9822580(BlockPos blockPos) {
        this.f_9618377 = blockPos;
    }

    public BlockPos m_2967308() {
        return this.f_9618377;
    }

    public boolean m_9493832() {
        return this.f_9618377 != null;
    }

    public void m_4373755(boolean bl) {
        this.f_1713474 = bl;
    }

    public boolean m_5702226() {
        return this.f_1713474;
    }

    public void m_4906657() {
        this.f_9618377 = new BlockPos(this).add(-500 + this.random.nextInt(1000), 0, -500 + this.random.nextInt(1000));
        this.f_8209375 = true;
    }

    private static ItemStack m_2938851() {
        ItemStack itemStack = new ItemStack(Items.WHITE_BANNER);
        NbtCompound nbtCompound = itemStack.getOrCreateNbt("BlockEntityTag");
        NbtList nbtList = new NbtList();
        nbtCompound.put("Patterns", nbtList);
        List<Pair<String, Integer>> list = new LinkedList<>();
        list.add(Pair.of("mr", 9));
        list.add(Pair.of("bs", 8));
        list.add(Pair.of("cs", 7));
        list.add(Pair.of("bo", 8));
        list.add(Pair.of("ms", 15));
        list.add(Pair.of("hh", 8));
        list.add(Pair.of("mc", 8));

        for (Pair<String, Integer> pair : list) {
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.putString("Pattern", pair.getLeft());
            nbtCompound2.putInt("Color", pair.getRight());
            nbtList.add(nbtCompound2);
        }

        itemStack.setHoverName(new TranslatableText("block.minecraft.illager_banner").setFormatting(Formatting.GOLD));
        return itemStack;
    }

    public static class C_5269810<T extends C_4118253> extends Goal {
        private final T f_3451983;
        private final double f_4485779;

        public C_5269810(T c_4118253, double d) {
            this.f_3451983 = c_4118253;
            this.f_4485779 = d;
            this.setControls(1);
        }

        @Override
        public boolean canStart() {
            return this.f_3451983.getAttackTarget() == null && !this.f_3451983.hasPassengers() && this.f_3451983.m_9493832();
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
            if (bl && this.f_3451983.getRandom().nextInt(500) == 0) {
                this.m_3189485();
            }

            if (!this.f_3451983.isNavigating()) {
                double d = this.f_3451983.getSquaredDistanceTo(this.f_3451983.m_2967308());
                if (bl && !(d >= 100.0)) {
                    this.f_3451983.m_4906657();
                } else {
                    Vec3d vec3d = new Vec3d(this.f_3451983.m_2967308());
                    Vec3d vec3d2 = new Vec3d(this.f_3451983.x, this.f_3451983.y, this.f_3451983.z);
                    Vec3d vec3d3 = vec3d2.subtract(vec3d);
                    vec3d = vec3d3.rotateY(90.0F).scale(0.4).add(vec3d);
                    Vec3d vec3d4 = vec3d.subtract(vec3d2).normalize().scale(10.0).add(vec3d2);
                    BlockPos blockPos = new BlockPos((int)vec3d4.x, (int)vec3d4.y, (int)vec3d4.z);
                    blockPos = this.f_3451983.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, blockPos);
                    if (!this.f_3451983.getNavigation().moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.f_4485779)) {
                        this.m_3189485();
                    } else if (bl) {
                        for (PathFinderMobEntity pathFinderMobEntity : this.f_3451983
                            .world
                            .getEntities(
                                PathFinderMobEntity.class,
                                this.f_3451983.getShape().expand(16.0),
                                pathFinderMobEntityx -> pathFinderMobEntityx instanceof C_4118253 && !((C_4118253)pathFinderMobEntityx).m_5702226()
                            )) {
                            ((C_4118253)pathFinderMobEntity).m_9822580(blockPos);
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

