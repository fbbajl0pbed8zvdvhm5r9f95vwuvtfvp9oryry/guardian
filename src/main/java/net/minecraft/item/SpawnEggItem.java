package net.minecraft.item;

import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.entity.Spawner;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.TypedEntityData;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public class SpawnEggItem extends Item {
    private static final Map<EntityType<?>, SpawnEggItem> SPAWN_EGGS = Maps.newIdentityHashMap();

    public SpawnEggItem(Item.Settings settings) {
        super(settings);
        TypedEntityData<EntityType<?>> typedEntityData = this.getComponents().get(DataComponentTypes.ENTITY_DATA);
        if (typedEntityData != null) {
            SPAWN_EGGS.put(typedEntityData.getType(), this);
        }
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();
        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }

        ItemStack itemStack = context.getStack();
        BlockPos blockPos = context.getBlockPos();
        Direction direction = context.getSide();
        BlockState blockState = world.getBlockState(blockPos);
        if (world.getBlockEntity(blockPos) instanceof Spawner spawner) {
            EntityType<?> entityType = this.getEntityType(itemStack);
            if (entityType == null) {
                return ActionResult.FAIL;
            }

            spawner.setEntityType(entityType, world.getRandom());
            world.updateListeners(blockPos, blockState, blockState, Block.NOTIFY_ALL);
            world.emitGameEvent(context.getPlayer(), GameEvent.BLOCK_CHANGE, blockPos);
            itemStack.decrement(1);
            return ActionResult.SUCCESS;
        } else {
            BlockPos blockPos2;
            if (blockState.getCollisionShape(world, blockPos).isEmpty()) {
                blockPos2 = blockPos;
            } else {
                blockPos2 = blockPos.offset(direction);
            }

            EntityType<?> entityType2 = this.getEntityType(itemStack);
            if (entityType2 == null) {
                return ActionResult.FAIL;
            }

            if (entityType2.spawnFromItemStack(
                    (ServerWorld)world,
                    itemStack,
                    context.getPlayer(),
                    blockPos2,
                    SpawnReason.SPAWN_ITEM_USE,
                    true,
                    !Objects.equals(blockPos, blockPos2) && direction == Direction.UP
                )
                != null) {
                itemStack.decrement(1);
                world.emitGameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, blockPos);
            }

            return ActionResult.SUCCESS;
        }
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack itemStack = user.getStackInHand(hand);
        BlockHitResult blockHitResult = raycast(world, user, RaycastContext.FluidHandling.SOURCE_ONLY);
        if (blockHitResult.getType() != HitResult.Type.BLOCK) {
            return ActionResult.PASS;
        }

        if (world instanceof ServerWorld serverWorld) {
            BlockPos blockPos = blockHitResult.getBlockPos();
            if (!(world.getBlockState(blockPos).getBlock() instanceof FluidBlock)) {
                return ActionResult.PASS;
            }

            if (world.canEntityModifyAt(user, blockPos) && user.canPlaceOn(blockPos, blockHitResult.getSide(), itemStack)) {
                EntityType<?> entityType = this.getEntityType(itemStack);
                if (entityType == null) {
                    return ActionResult.FAIL;
                }

                if (!entityType.isAllowedInPeaceful() && world.getDifficulty() == Difficulty.PEACEFUL) {
                    return ActionResult.FAIL;
                }

                Entity entity = entityType.spawnFromItemStack(serverWorld, itemStack, user, blockPos, SpawnReason.SPAWN_ITEM_USE, false, false);
                if (entity == null) {
                    return ActionResult.PASS;
                }

                itemStack.decrementUnlessCreative(1, user);
                user.incrementStat(Stats.USED.getOrCreateStat(this));
                world.emitGameEvent(user, GameEvent.ENTITY_PLACE, entity.comp_4424());
                return ActionResult.SUCCESS;
            } else {
                return ActionResult.FAIL;
            }
        } else {
            return ActionResult.SUCCESS;
        }
    }

    public boolean isOfSameEntityType(ItemStack itemStack, EntityType<?> entityType) {
        return Objects.equals(this.getEntityType(itemStack), entityType);
    }

    @Nullable
    public static SpawnEggItem forEntity(@Nullable EntityType<?> type) {
        return SPAWN_EGGS.get(type);
    }

    public static Iterable<SpawnEggItem> getAll() {
        return Iterables.unmodifiableIterable(SPAWN_EGGS.values());
    }

    @Nullable
    public EntityType<?> getEntityType(ItemStack itemStack) {
        TypedEntityData<EntityType<?>> typedEntityData = itemStack.get(DataComponentTypes.ENTITY_DATA);
        return typedEntityData != null ? typedEntityData.getType() : null;
    }

    @Override
    public FeatureSet getRequiredFeatures() {
        return Optional.ofNullable(this.getComponents().get(DataComponentTypes.ENTITY_DATA))
            .map(TypedEntityData::getType)
            .map(EntityType::getRequiredFeatures)
            .orElseGet(FeatureSet::empty);
    }

    public Optional<MobEntity> spawnBaby(
        PlayerEntity user, MobEntity entity, EntityType<? extends MobEntity> entityType, ServerWorld world, Vec3d pos, ItemStack stack
    ) {
        if (!this.isOfSameEntityType(stack, entityType)) {
            return Optional.empty();
        }

        MobEntity mobEntity;
        if (entity instanceof PassiveEntity) {
            mobEntity = ((PassiveEntity)entity).createChild(world, (PassiveEntity)entity);
        } else {
            mobEntity = entityType.create(world, SpawnReason.SPAWN_ITEM_USE);
        }

        if (mobEntity == null) {
            return Optional.empty();
        }

        mobEntity.setBaby(true);
        if (!mobEntity.isBaby()) {
            return Optional.empty();
        }

        mobEntity.refreshPositionAndAngles(pos.getX(), pos.getY(), pos.getZ(), 0.0F, 0.0F);
        mobEntity.copyComponentsFrom(stack);
        world.spawnEntityAndPassengers(mobEntity);
        stack.decrementUnlessCreative(1, user);
        return Optional.of(mobEntity);
    }

    @Override
    public boolean shouldShowOperatorBlockWarnings(ItemStack stack, @Nullable PlayerEntity player) {
        if (player != null && player.getPermissionLevel() >= 2) {
            TypedEntityData<EntityType<?>> typedEntityData = stack.get(DataComponentTypes.ENTITY_DATA);
            if (typedEntityData != null) {
                return typedEntityData.getType().canPotentiallyExecuteCommands();
            }
        }

        return false;
    }
}

