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

public abstract class C_83927892 extends MonsterEntity {
    private BlockPos f_29283287;
    private boolean f_54051829;
    private boolean f_05199531;

    protected C_83927892(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(4, new C_83927892.C_97246172<>(this, 0.7));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.f_29283287 != null) {
            nbtCompound.put("PatrolTarget", NbtUtils.writeBlockPos(this.f_29283287));
        }

        nbtCompound.putBoolean("PatrolLeader", this.f_54051829);
        nbtCompound.putBoolean("Patrolling", this.f_05199531);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("PatrolTarget")) {
            this.f_29283287 = NbtUtils.readBlockPos(nbtCompound.getCompound("PatrolTarget"));
        }

        this.f_54051829 = nbtCompound.getBoolean("PatrolLeader");
        this.f_05199531 = nbtCompound.getBoolean("Patrolling");
    }

    @Override
    public double getRideHeight() {
        return -0.45;
    }

    @Nullable
    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        if (this.m_02004831()) {
            this.setEquipment(EquipmentSlot.HEAD, m_96820195());
            this.setInventoryDropChances(EquipmentSlot.HEAD, 2.0F);
        }

        return super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
    }

    @Override
    public boolean canDespawn() {
        return !this.f_05199531;
    }

    private void m_84937317(BlockPos blockPos) {
        this.f_29283287 = blockPos;
    }

    public BlockPos m_07892902() {
        return this.f_29283287;
    }

    public boolean m_21469609() {
        return this.f_29283287 != null;
    }

    public void m_03458285(boolean bl) {
        this.f_54051829 = bl;
    }

    public boolean m_02004831() {
        return this.f_54051829;
    }

    public void m_42342149() {
        this.f_29283287 = new BlockPos(this).add(-500 + this.random.nextInt(1000), 0, -500 + this.random.nextInt(1000));
        this.f_05199531 = true;
    }

    private static ItemStack m_96820195() {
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

    public static class C_97246172<T extends C_83927892> extends Goal {
        private final T f_92459570;
        private final double f_28202251;

        public C_97246172(T c_83927892, double d) {
            this.f_92459570 = c_83927892;
            this.f_28202251 = d;
            this.setControls(1);
        }

        @Override
        public boolean canStart() {
            return this.f_92459570.getAttackTarget() == null && !this.f_92459570.hasPassengers() && this.f_92459570.m_21469609();
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public void tick() {
            boolean bl = this.f_92459570.m_02004831();
            if (bl && this.f_92459570.getRandom().nextInt(500) == 0) {
                this.m_09422960();
            }

            if (!this.f_92459570.isNavigating()) {
                double d = this.f_92459570.getSquaredDistanceTo(this.f_92459570.m_07892902());
                if (bl && !(d >= 100.0)) {
                    this.f_92459570.m_42342149();
                } else {
                    Vec3d vec3d = new Vec3d(this.f_92459570.m_07892902());
                    Vec3d vec3d2 = new Vec3d(this.f_92459570.x, this.f_92459570.y, this.f_92459570.z);
                    Vec3d vec3d3 = vec3d2.subtract(vec3d);
                    vec3d = vec3d3.rotateY(90.0F).scale(0.4).add(vec3d);
                    Vec3d vec3d4 = vec3d.subtract(vec3d2).normalize().scale(10.0).add(vec3d2);
                    BlockPos blockPos = new BlockPos((int)vec3d4.x, (int)vec3d4.y, (int)vec3d4.z);
                    blockPos = this.f_92459570.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, blockPos);
                    if (!this.f_92459570.getNavigation().moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.f_28202251)) {
                        this.m_09422960();
                    } else if (bl) {
                        for (PathFinderMobEntity pathFinderMobEntity : this.f_92459570
                            .world
                            .getEntities(
                                PathFinderMobEntity.class,
                                this.f_92459570.getShape().expand(16.0),
                                pathFinderMobEntityx -> pathFinderMobEntityx instanceof C_83927892 && !((C_83927892)pathFinderMobEntityx).m_02004831()
                            )) {
                            ((C_83927892)pathFinderMobEntity).m_84937317(blockPos);
                        }
                    }
                }
            }
        }

        private void m_09422960() {
            Random random = this.f_92459570.getRandom();
            BlockPos blockPos = this.f_92459570
                .world
                .getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(this.f_92459570).add(-8 + random.nextInt(16), 0, -8 + random.nextInt(16)));
            this.f_92459570.getNavigation().moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), this.f_28202251);
        }
    }
}

