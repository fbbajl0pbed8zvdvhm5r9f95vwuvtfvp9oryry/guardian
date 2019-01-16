package net.minecraft.item;

import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.Stats;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class SpawnEggItem extends Item {
    private static final Map<EntityType<?>, SpawnEggItem> BY_TYPE = Maps.newIdentityHashMap();
    private final int color1;
    private final int color2;
    private final EntityType<?> type;

    public SpawnEggItem(EntityType<?> entityType, int i, int j, Item.Properties properties) {
        super(properties);
        this.type = entityType;
        this.color1 = i;
        this.color2 = j;
        BY_TYPE.put(entityType, this);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        if (world.isClient) {
            return InteractionResult.SUCCESS;
        }

        ItemStack itemStack = itemUseContext.getItem();
        BlockPos blockPos = itemUseContext.getPos();
        Direction direction = itemUseContext.getFace();
        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (block == Blocks.MOB_SPAWNER) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof MobSpawnerBlockEntity) {
                MobSpawner mobSpawner = ((MobSpawnerBlockEntity)blockEntity).getSpawner();
                EntityType<?> entityType = this.getType(itemStack.getNbt());
                if (entityType != null) {
                    mobSpawner.setEntityId(entityType);
                    blockEntity.markDirty();
                    world.notifyBlockChanged(blockPos, blockState, blockState, 3);
                }

                itemStack.decrease(1);
                return InteractionResult.SUCCESS;
            }
        }

        BlockPos blockPos2;
        if (blockState.getCollisionShape(world, blockPos).isEmpty()) {
            blockPos2 = blockPos;
        } else {
            blockPos2 = blockPos.offset(direction);
        }

        EntityType<?> entityType2 = this.getType(itemStack.getNbt());
        if (entityType2 == null
            || entityType2.spawn(
                    world,
                    itemStack,
                    itemUseContext.getPlayer(),
                    blockPos2,
                    C_31453009.SPAWN_EGG,
                    true,
                    !Objects.equals(blockPos, blockPos2) && direction == Direction.UP
                )
                != null) {
            itemStack.decrease(1);
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (world.isClient) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        HitResult hitResult = getUseTarget(world, playerEntity, C_17247191.C_33598565.SOURCE_ONLY);
        if (hitResult.getType() != HitResult.Type.BLOCK) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        BlockHitResult blockHitResult = (BlockHitResult)hitResult;
        BlockPos blockPos = blockHitResult.getPos();
        if (!(world.getBlockState(blockPos).getBlock() instanceof LiquidBlock)) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        if (world.canModify(playerEntity, blockPos) && playerEntity.canUseItemOn(blockPos, blockHitResult.getFace(), itemStack)) {
            EntityType<?> entityType = this.getType(itemStack.getNbt());
            if (entityType != null && entityType.spawn(world, itemStack, playerEntity, blockPos, C_31453009.SPAWN_EGG, false, false) != null) {
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.decrease(1);
                }

                playerEntity.incrementStat(Stats.USED.get(this));
                return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
            } else {
                return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
            }
        } else {
            return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
        }
    }

    public boolean isType(@Nullable NbtCompound nbtCompound, EntityType<?> entityType) {
        return Objects.equals(this.getType(nbtCompound), entityType);
    }

    @Environment(EnvType.CLIENT)
    public int getColor(int i) {
        return i == 0 ? this.color1 : this.color2;
    }

    @Environment(EnvType.CLIENT)
    public static SpawnEggItem byType(@Nullable EntityType<?> entityType) {
        return BY_TYPE.get(entityType);
    }

    public static Iterable<SpawnEggItem> getAll() {
        return Iterables.unmodifiableIterable(BY_TYPE.values());
    }

    @Nullable
    public EntityType<?> getType(@Nullable NbtCompound nbtCompound) {
        if (nbtCompound != null && nbtCompound.contains("EntityTag", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("EntityTag");
            if (nbtCompound2.contains("id", 8)) {
                return EntityType.getType(nbtCompound2.getString("id"));
            }
        }

        return this.type;
    }
}

