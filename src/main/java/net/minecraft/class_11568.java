package net.minecraft;

import com.google.common.collect.ImmutableMap;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.brain.BlockPosLookTarget;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.task.MultiTickTask;
import net.minecraft.entity.ai.brain.task.TargetUtil;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.apache.commons.lang3.function.TriConsumer;

public class class_11568 extends MultiTickTask<PathAwareEntity> {
    public static final int field_61225 = 60;
    private static final int field_61226 = 6000;
    private static final int field_61227 = 16;
    private static final int field_61228 = 10;
    private static final int field_61229 = 140;
    private static final double field_61230 = 3.0;
    private static final double field_61231 = 0.2;
    private static final double field_61232 = 0.5;
    private final float field_61233;
    private final int field_61234;
    private final int field_61235;
    private final Predicate<BlockState> field_61236;
    private final Predicate<BlockState> field_61237;
    private final Predicate<class_11568.class_11572> field_61238;
    private final Consumer<PathAwareEntity> field_61239;
    private final Map<class_11568.class_11569, class_11568.class_11570> field_61240;
    @Nullable
    private class_11568.class_11572 field_61241 = null;
    private class_11568.class_11571 field_61242;
    @Nullable
    private class_11568.class_11569 field_61243;
    private int field_61244;

    public class_11568(
        float f,
        Predicate<BlockState> predicate,
        Predicate<BlockState> predicate2,
        int i,
        int j,
        Map<class_11568.class_11569, class_11568.class_11570> map,
        Consumer<PathAwareEntity> consumer,
        Predicate<class_11568.class_11572> predicate3
    ) {
        super(
            ImmutableMap.of(
                MemoryModuleType.VISITED_BLOCK_POSITIONS,
                MemoryModuleState.REGISTERED,
                MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS,
                MemoryModuleState.VALUE_ABSENT,
                MemoryModuleType.IS_PANICKING,
                MemoryModuleState.VALUE_ABSENT
            )
        );
        this.field_61233 = f;
        this.field_61236 = predicate;
        this.field_61237 = predicate2;
        this.field_61234 = i;
        this.field_61235 = j;
        this.field_61239 = consumer;
        this.field_61238 = predicate3;
        this.field_61240 = map;
        this.field_61242 = class_11568.class_11571.TRAVELLING;
    }

    protected boolean shouldKeepRunning(ServerWorld serverWorld, PathAwareEntity pathAwareEntity, long l) {
        return pathAwareEntity.getBrain().getOptionalRegisteredMemory(MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS).isEmpty()
            && !pathAwareEntity.isPanicking();
    }

    @Override
    protected boolean isTimeLimitExceeded(long time) {
        return false;
    }

    protected void keepRunning(ServerWorld serverWorld, PathAwareEntity pathAwareEntity, long l) {
        this.method_72399(serverWorld, pathAwareEntity);
        if (this.field_61241 == null) {
            this.finishRunning(serverWorld, pathAwareEntity, l);
        } else {
            if (this.field_61242.equals(class_11568.class_11571.QUEUING)) {
                this.method_72432(this.field_61241, serverWorld, pathAwareEntity);
            }

            if (this.field_61242.equals(class_11568.class_11571.TRAVELLING)) {
                this.method_72419(this.field_61241, serverWorld, pathAwareEntity);
            }

            if (this.field_61242.equals(class_11568.class_11571.INTERACTING)) {
                this.method_72416(this.field_61241, pathAwareEntity);
            }
        }
    }

    private void method_72399(ServerWorld serverWorld, PathAwareEntity pathAwareEntity) {
        if (!this.method_72420(serverWorld, pathAwareEntity)) {
            this.method_72434();
            Optional<class_11568.class_11572> optional = this.method_72424(serverWorld, pathAwareEntity);
            if (optional.isPresent()) {
                this.field_61241 = optional.get();
                this.method_72442(pathAwareEntity);
                this.method_72408(pathAwareEntity, serverWorld, this.field_61241.pos);
                this.method_72440(pathAwareEntity);
            } else {
                this.method_72449(pathAwareEntity);
            }
        }
    }

    private void method_72432(class_11568.class_11572 record, World world, PathAwareEntity pathAwareEntity) {
        if (!this.method_72431(record, world)) {
            this.method_72436(pathAwareEntity);
        }
    }

    protected void method_72419(class_11568.class_11572 record, World world, PathAwareEntity pathAwareEntity) {
        if (this.method_72398(3.0, record, world, pathAwareEntity, false) && this.method_72431(record, world)) {
            this.method_72427(pathAwareEntity);
        } else if (this.method_72398(0.2, record, world, pathAwareEntity, false)) {
            this.method_72430(record, pathAwareEntity);
        } else if (this.method_72439(record, world, pathAwareEntity)) {
            this.method_72434();
        } else {
            this.method_72440(pathAwareEntity);
        }
    }

    protected void method_72416(class_11568.class_11572 record, PathAwareEntity pathAwareEntity) {
        this.field_61244++;
        this.method_72438(record, pathAwareEntity);
        if (this.field_61244 >= 60) {
            this.method_72406(
                pathAwareEntity,
                record.container,
                this::method_72437,
                (pathAwareEntityx, inventory) -> this.method_72434(),
                this::method_72441,
                (pathAwareEntityx, inventory) -> this.method_72434()
            );
            this.method_72442(pathAwareEntity);
        }
    }

    private void method_72427(PathAwareEntity pathAwareEntity) {
        this.method_72450(pathAwareEntity);
        this.method_72414(class_11568.class_11571.QUEUING);
    }

    private void method_72436(PathAwareEntity pathAwareEntity) {
        this.method_72414(class_11568.class_11571.TRAVELLING);
        this.method_72440(pathAwareEntity);
    }

    private void method_72440(PathAwareEntity pathAwareEntity) {
        if (this.field_61241 != null) {
            TargetUtil.walkTowards(pathAwareEntity, this.field_61241.pos, this.field_61233, 0);
        }
    }

    private void method_72430(class_11568.class_11572 record, PathAwareEntity pathAwareEntity) {
        this.method_72406(
            pathAwareEntity,
            record.container,
            this.method_72412(class_11568.class_11569.PICKUP_ITEM),
            this.method_72412(class_11568.class_11569.PICKUP_NO_ITEM),
            this.method_72412(class_11568.class_11569.PLACE_ITEM),
            this.method_72412(class_11568.class_11569.PLACE_NO_ITEM)
        );
        this.method_72414(class_11568.class_11571.INTERACTING);
    }

    private void method_72442(PathAwareEntity pathAwareEntity) {
        this.field_61239.accept(pathAwareEntity);
        this.method_72414(class_11568.class_11571.TRAVELLING);
        this.field_61243 = null;
    }

    private BiConsumer<PathAwareEntity, Inventory> method_72412(class_11568.class_11569 enum_) {
        return (pathAwareEntity, inventory) -> this.method_72429(enum_);
    }

    private void method_72414(class_11568.class_11571 enum_) {
        this.field_61242 = enum_;
    }

    private void method_72429(class_11568.class_11569 enum_) {
        this.field_61243 = enum_;
    }

    private void method_72438(class_11568.class_11572 record, PathAwareEntity pathAwareEntity) {
        pathAwareEntity.getBrain().remember(MemoryModuleType.LOOK_TARGET, new BlockPosLookTarget(record.pos));
        this.method_72450(pathAwareEntity);
        if (this.field_61243 != null) {
            Optional.ofNullable(this.field_61240.get(this.field_61243)).ifPresent(triConsumer -> triConsumer.accept(pathAwareEntity, record, this.field_61244));
        }
    }

    private void method_72406(
        PathAwareEntity pathAwareEntity,
        Inventory inventory,
        BiConsumer<PathAwareEntity, Inventory> biConsumer,
        BiConsumer<PathAwareEntity, Inventory> biConsumer2,
        BiConsumer<PathAwareEntity, Inventory> biConsumer3,
        BiConsumer<PathAwareEntity, Inventory> biConsumer4
    ) {
        if (method_72448(pathAwareEntity)) {
            if (method_72402(inventory)) {
                biConsumer.accept(pathAwareEntity, inventory);
            } else {
                biConsumer2.accept(pathAwareEntity, inventory);
            }
        } else if (method_72405(pathAwareEntity, inventory)) {
            biConsumer3.accept(pathAwareEntity, inventory);
        } else {
            biConsumer4.accept(pathAwareEntity, inventory);
        }
    }

    private Optional<class_11568.class_11572> method_72424(ServerWorld serverWorld, PathAwareEntity pathAwareEntity) {
        Box box = this.method_72444(pathAwareEntity);
        Set<GlobalPos> set = method_72446(pathAwareEntity);
        BlockPos blockPos = pathAwareEntity.getBlockPos();
        return ChunkPos.stream(new ChunkPos(blockPos), Math.floorDiv(this.field_61234, 16) + 1)
            .flatMap(chunkPos -> serverWorld.getChunk(chunkPos.x, chunkPos.z).getBlockEntities().entrySet().stream())
            .flatMap(entry -> this.method_72409(pathAwareEntity, serverWorld, entry.getKey(), entry.getValue(), set, box).stream())
            .min(Comparator.comparing(record -> record.pos.getSquaredDistanceFromCenter(blockPos.getX(), blockPos.getY(), blockPos.getZ())));
    }

    private Optional<class_11568.class_11572> method_72409(
        PathAwareEntity pathAwareEntity, World world, BlockPos blockPos, BlockEntity blockEntity, Set<GlobalPos> set, Box box
    ) {
        return class_11568.class_11572.method_72455(blockPos, blockEntity, world)
            .filter(
                record -> this.method_72410(pathAwareEntity, record.state)
                    && !this.method_72422(set, record, world)
                    && box.contains(record.pos.getX(), record.pos.getY(), record.pos.getZ())
            );
    }

    private boolean method_72420(World world, PathAwareEntity pathAwareEntity) {
        return this.field_61241 != null && this.method_72410(pathAwareEntity, this.field_61241.state) && this.method_72421(world, this.field_61241);
    }

    private boolean method_72421(World world, class_11568.class_11572 record) {
        return record.blockEntity.equals(world.getBlockEntity(record.pos)) && record.state.getBlock().equals(world.getBlockState(record.pos).getBlock());
    }

    private List<class_11568.class_11572> method_72418(class_11568.class_11572 record, World world) {
        if (record.state.contains(ChestBlock.CHEST_TYPE) && record.state.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE) {
            Optional<class_11568.class_11572> optional = class_11568.class_11572.method_72454(ChestBlock.getPosInFrontOf(record.pos, record.state), world);
            return optional.<List<class_11568.class_11572>>map(record2 -> List.of(record, record2)).orElseGet(() -> List.of(record));
        } else {
            return List.of(record);
        }
    }

    private Box method_72444(PathAwareEntity pathAwareEntity) {
        return new Box(pathAwareEntity.getBlockPos()).expand(this.field_61234, this.field_61235, this.field_61234);
    }

    private static Set<GlobalPos> method_72446(PathAwareEntity pathAwareEntity) {
        return (Set<GlobalPos>)pathAwareEntity.getBrain()
            .getOptionalRegisteredMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS)
            .map(HashSet::new)
            .orElseGet(HashSet::new);
    }

    private boolean method_72422(Set<GlobalPos> set, class_11568.class_11572 record, World world) {
        return this.method_72418(record, world).stream().map(recordx -> new GlobalPos(world.getRegistryKey(), recordx.pos)).anyMatch(set::contains);
    }

    protected void method_72408(PathAwareEntity pathAwareEntity, World world, BlockPos blockPos) {
        Set<GlobalPos> set = method_72446(pathAwareEntity);
        set.add(new GlobalPos(world.getRegistryKey(), blockPos));
        if (set.size() > 10) {
            this.method_72449(pathAwareEntity);
        } else {
            pathAwareEntity.getBrain().remember(MemoryModuleType.VISITED_BLOCK_POSITIONS, set, 6000L);
        }
    }

    private boolean method_72410(PathAwareEntity pathAwareEntity, BlockState blockState) {
        return method_72448(pathAwareEntity) ? this.field_61236.test(blockState) : this.field_61237.test(blockState);
    }

    private boolean method_72398(double d, class_11568.class_11572 record, World world, PathAwareEntity pathAwareEntity, boolean bl) {
        return record.state
            .getCollisionShape(world, record.pos)
            .getBoundingBox()
            .expand(d, 0.0, d)
            .offset(new Vec3d(0.0, bl ? -1.0 : 0.5, 0.0))
            .offset(record.pos)
            .intersects(pathAwareEntity.getBoundingBox());
    }

    private boolean method_72439(class_11568.class_11572 record, World world, PathAwareEntity pathAwareEntity) {
        Path path = pathAwareEntity.getNavigation().getCurrentPath();
        boolean bl = path != null && path.isFinished() && !path.reachesTarget();
        return bl || this.method_72398(0.5, record, world, pathAwareEntity, true);
    }

    private boolean method_72431(class_11568.class_11572 record, World world) {
        return this.method_72418(record, world).stream().anyMatch(this.field_61238);
    }

    private static boolean method_72448(PathAwareEntity pathAwareEntity) {
        return pathAwareEntity.getMainHandStack().isEmpty();
    }

    private static boolean method_72402(Inventory inventory) {
        return !inventory.isEmpty();
    }

    private static boolean method_72405(PathAwareEntity pathAwareEntity, Inventory inventory) {
        return inventory.isEmpty() || method_72428(pathAwareEntity, inventory);
    }

    private static boolean method_72428(PathAwareEntity pathAwareEntity, Inventory inventory) {
        ItemStack itemStack = pathAwareEntity.getMainHandStack();

        for (ItemStack itemStack2 : inventory) {
            if (ItemStack.areItemsEqual(itemStack2, itemStack)) {
                return true;
            }
        }

        return false;
    }

    private void method_72437(PathAwareEntity pathAwareEntity, Inventory inventory) {
        pathAwareEntity.equipStack(EquipmentSlot.MAINHAND, method_72426(inventory));
        pathAwareEntity.setDropGuaranteed(EquipmentSlot.MAINHAND);
        this.method_72403(pathAwareEntity);
    }

    private void method_72441(PathAwareEntity pathAwareEntity, Inventory inventory) {
        ItemStack itemStack = method_72443(pathAwareEntity, inventory);
        pathAwareEntity.equipStack(EquipmentSlot.MAINHAND, itemStack);
        if (itemStack.isEmpty()) {
            this.method_72403(pathAwareEntity);
        } else {
            this.method_72434();
        }
    }

    private static ItemStack method_72426(Inventory inventory) {
        int i = 0;

        for (ItemStack itemStack : inventory) {
            if (!itemStack.isEmpty()) {
                int j = Math.min(itemStack.getCount(), 16);
                return inventory.removeStack(i, j);
            }

            i++;
        }

        return ItemStack.EMPTY;
    }

    private static ItemStack method_72443(PathAwareEntity pathAwareEntity, Inventory inventory) {
        int i = 0;
        ItemStack itemStack = pathAwareEntity.getMainHandStack();

        for (ItemStack itemStack2 : inventory) {
            if (itemStack2.isEmpty()) {
                inventory.setStack(i, itemStack);
                return ItemStack.EMPTY;
            }

            if (ItemStack.areItemsAndComponentsEqual(itemStack2, itemStack) && itemStack2.getCount() < itemStack2.getMaxCount()) {
                int j = itemStack2.getMaxCount() - itemStack2.getCount();
                int k = Math.min(j, itemStack.getCount());
                itemStack2.setCount(itemStack2.getCount() + k);
                itemStack.setCount(itemStack.getCount() - j);
                inventory.setStack(i, itemStack2);
                if (itemStack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }

            i++;
        }

        return itemStack;
    }

    protected void method_72434() {
        this.field_61244 = 0;
        this.field_61241 = null;
    }

    protected void method_72403(PathAwareEntity pathAwareEntity) {
        pathAwareEntity.getBrain().forget(MemoryModuleType.VISITED_BLOCK_POSITIONS);
        this.method_72434();
    }

    private void method_72449(PathAwareEntity pathAwareEntity) {
        this.method_72434();
        pathAwareEntity.getBrain().forget(MemoryModuleType.VISITED_BLOCK_POSITIONS);
        pathAwareEntity.getBrain().remember(MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS, 140);
    }

    protected void finishRunning(ServerWorld serverWorld, PathAwareEntity pathAwareEntity, long l) {
        this.method_72442(pathAwareEntity);
    }

    private void method_72450(PathAwareEntity pathAwareEntity) {
        pathAwareEntity.getNavigation().stop();
        pathAwareEntity.setSidewaysSpeed(0.0F);
        pathAwareEntity.setUpwardSpeed(0.0F);
        pathAwareEntity.setMovementSpeed(0.0F);
        pathAwareEntity.setVelocity(0.0, 0.0, 0.0);
    }

    public enum class_11569 {
        PICKUP_ITEM,
        PICKUP_NO_ITEM,
        PLACE_ITEM,
        PLACE_NO_ITEM;
    }

    @FunctionalInterface
    public interface class_11570 extends TriConsumer<PathAwareEntity, class_11568.class_11572, Integer> {
    }

    public enum class_11571 {
        TRAVELLING,
        QUEUING,
        INTERACTING;
    }

    public record class_11572(BlockPos pos, Inventory container, BlockEntity blockEntity, BlockState state) {
        public static Optional<class_11568.class_11572> method_72455(BlockPos blockPos, BlockEntity blockEntity, World world) {
            BlockState blockState = world.getBlockState(blockPos);
            Inventory inventory = method_72453(blockEntity, blockState, world, blockPos);
            return inventory != null ? Optional.of(new class_11568.class_11572(blockPos, inventory, blockEntity, blockState)) : Optional.empty();
        }

        public static Optional<class_11568.class_11572> method_72454(BlockPos blockPos, World world) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            return blockEntity == null ? Optional.empty() : method_72455(blockPos, blockEntity, world);
        }

        @Nullable
        private static Inventory method_72453(BlockEntity blockEntity, BlockState blockState, World world, BlockPos blockPos) {
            if (blockState.getBlock() instanceof ChestBlock chestBlock) {
                return ChestBlock.getInventory(chestBlock, blockState, world, blockPos, false);
            } else {
                return blockEntity instanceof Inventory inventory ? inventory : null;
            }
        }
    }
}

