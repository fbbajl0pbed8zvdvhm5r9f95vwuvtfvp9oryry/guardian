package net.minecraft.item;

import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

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
        BY_TYPE.put(this.type, this);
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
                mobSpawner.setEntityId(this.type);
                blockEntity.markDirty();
                world.notifyBlockChanged(blockPos, blockState, blockState, 3);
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

        if (this.spawnEntity(world, itemStack, itemUseContext.getPlayer(), blockPos2, true, !Objects.equals(blockPos, blockPos2) && direction == Direction.UP)
            != null) {
            itemStack.decrease(1);
        }

        return InteractionResult.SUCCESS;
    }

    @Nullable
    public Entity spawnEntity(World world, @Nullable ItemStack itemStack, @Nullable PlayerEntity playerEntity, BlockPos blockPos, boolean bl, boolean bl2) {
        Entity entity = this.type.create(world);
        if (entity == null) {
            return entity;
        }

        double d;
        if (bl) {
            entity.setPosition(blockPos.getX() + 0.5, blockPos.getY() + 1, blockPos.getZ() + 0.5);
            d = this.getSpawnOffset(world, blockPos, bl2, entity.getShape());
        } else {
            d = 0.0;
        }

        entity.setPositionAndAngles(
            blockPos.getX() + 0.5, blockPos.getY() + 1 + d, blockPos.getZ() + 0.5, MathHelper.wrapDegrees(world.random.nextFloat() * 360.0F), 0.0F
        );
        if (entity instanceof MobEntity) {
            MobEntity mobEntity = (MobEntity)entity;
            mobEntity.headYaw = mobEntity.yaw;
            mobEntity.bodyYaw = mobEntity.yaw;
            mobEntity.initialize(world.getLocalDifficulty(new BlockPos(mobEntity)), null, itemStack);
            mobEntity.playAmbientSound();
        }

        if (itemStack != null) {
            if (entity instanceof LivingEntity && itemStack.hasCustomHoverName()) {
                entity.setCustomName(itemStack.getHoverName());
            }

            updateEntityNbt(world, playerEntity, itemStack, entity);
        }

        world.addEntity(entity);
        return entity;
    }

    protected double getSpawnOffset(WorldView worldView, BlockPos blockPos, boolean bl, Box box) {
        Box box2 = new Box(blockPos);
        if (bl) {
            box2 = box2.expanded(0.0, -1.0, 0.0);
        }

        VoxelShape voxelShape = worldView.getCollisions(null, box2);
        return !bl && voxelShape.isEmpty() ? -1.0 : VoxelShapes.m_84966497(Direction.Axis.Y, box, voxelShape, bl ? -2.0 : -1.0);
    }

    public static void updateEntityNbt(World world, @Nullable PlayerEntity playerEntity, ItemStack itemStack, @Nullable Entity entity) {
        MinecraftServer minecraftServer = world.getServer();
        if (minecraftServer != null && entity != null) {
            NbtCompound nbtCompound = itemStack.getNbt();
            if (nbtCompound != null && nbtCompound.contains("EntityTag", 10)) {
                if (!world.isClient
                    && entity.requireOpForPlacingWithNbt()
                    && (playerEntity == null || !minecraftServer.getPlayerManager().isOp(playerEntity.getGameProfile()))) {
                    return;
                }

                NbtCompound nbtCompound2 = entity.writeNbtWithoutId(new NbtCompound());
                UUID uUID = entity.getUuid();
                nbtCompound2.merge(nbtCompound.getCompound("EntityTag"));
                entity.setUuid(uUID);
                entity.readNbt(nbtCompound2);
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (world.isClient) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        HitResult hitResult = this.getUseTarget(world, playerEntity, true);
        if (hitResult != null && hitResult.type == HitResult.Type.BLOCK) {
            BlockPos blockPos = hitResult.getPos();
            if (!(world.getBlockState(blockPos).getBlock() instanceof LiquidBlock)) {
                return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
            }

            if (!world.canModify(playerEntity, blockPos) || !playerEntity.canUseItemOn(blockPos, hitResult.face, itemStack)) {
                return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
            }

            if (this.spawnEntity(world, itemStack, playerEntity, blockPos, false, false) == null) {
                return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
            }

            if (!playerEntity.abilities.creativeMode) {
                itemStack.decrease(1);
            }

            playerEntity.incrementStat(Stats.USED.get(this));
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }
    }

    public boolean isType(EntityType<?> entityType) {
        return Objects.equals(this.type, entityType);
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
}

