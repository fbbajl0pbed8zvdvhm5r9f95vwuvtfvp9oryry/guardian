package net.minecraft.item;

import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.spawner.MobSpawner;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.World;

public class SpawnEggItem extends Item {
    public SpawnEggItem() {
        this.setHasCustomData(true);
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public String getName(ItemStack itemStack) {
        String string = ("" + I18n.translate(this.getTranslationKey() + ".name")).trim();
        String string2 = Entities.getKey(itemStack.getMetadata());
        if (string2 != null) {
            string = string + " " + I18n.translate("entity." + string2 + ".name");
        }

        return string;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        Entities.SpawnEggData spawnEggData = Entities.SPAWN_EGG_DATA.get(itemStack.getMetadata());
        if (spawnEggData != null) {
            return i == 0 ? spawnEggData.baseColor : spawnEggData.spotsColor;
        } else {
            return 16777215;
        }
    }

    @Override
    public InteractionResult useOn(
        ItemStack itemStack,
        PlayerEntity playerEntity,
        World world,
        BlockPos blockPos,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        if (world.isClient) {
            return InteractionResult.SUCCESS;
        }

        if (!playerEntity.canUseItemOn(blockPos.offset(direction), direction, itemStack)) {
            return InteractionResult.FAIL;
        }

        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == Blocks.MOB_SPAWNER) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof MobSpawnerBlockEntity) {
                MobSpawner mobSpawner = ((MobSpawnerBlockEntity)blockEntity).getSpawner();
                mobSpawner.setType(Entities.getKey(itemStack.getMetadata()));
                blockEntity.markDirty();
                world.notifyBlockChanged(blockPos);
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.size--;
                }

                return InteractionResult.SUCCESS;
            }
        }

        blockPos = blockPos.offset(direction);
        double d = 0.0;
        if (direction == Direction.UP && blockState instanceof FenceBlock) {
            d = 0.5;
        }

        Entity entity = spawnEntity(world, itemStack.getMetadata(), blockPos.getX() + 0.5, blockPos.getY() + d, blockPos.getZ() + 0.5);
        if (entity != null) {
            if (entity instanceof LivingEntity && itemStack.hasCustomHoverName()) {
                entity.setCustomName(itemStack.getHoverName());
            }

            NbtCompound nbtCompound = itemStack.getNbt();
            if (nbtCompound != null && nbtCompound.contains("EntityTag", 10)) {
                NbtCompound nbtCompound2 = new NbtCompound();
                entity.writeNbtWithoutId(nbtCompound2);
                nbtCompound2.merge(nbtCompound.getCompound("EntityTag"));
                entity.readNbt(nbtCompound2);
            }

            if (!playerEntity.abilities.creativeMode) {
                itemStack.size--;
            }

            entity.setUuid(UUID.randomUUID());
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        if (world.isClient) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        HitResult hitResult = this.getUseTarget(world, playerEntity, true);
        BlockPos blockPos = hitResult.getPos();
        if (hitResult == null || hitResult.type != HitResult.Type.BLOCK || !(world.getBlockState(blockPos).getBlock() instanceof LiquidBlock)) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        if (world.canModify(playerEntity, blockPos) && playerEntity.canUseItemOn(blockPos, hitResult.face, itemStack)) {
            Entity entity = spawnEntity(world, itemStack.getMetadata(), blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
            if (entity == null) {
                return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
            }

            if (entity instanceof LivingEntity && itemStack.hasCustomHoverName()) {
                entity.setCustomName(itemStack.getHoverName());
            }

            if (!playerEntity.abilities.creativeMode) {
                itemStack.size--;
            }

            playerEntity.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
        } else {
            return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
        }
    }

    public static Entity spawnEntity(World world, int i, double d, double e, double f) {
        if (!Entities.SPAWN_EGG_DATA.containsKey(i)) {
            return null;
        }

        Entity entity = null;

        for (int j = 0; j < 1; j++) {
            entity = Entities.create(i, world);
            if (entity instanceof LivingEntity) {
                MobEntity mobEntity = (MobEntity)entity;
                entity.setPositionAndAngles(d, e, f, MathHelper.wrapDegrees(world.random.nextFloat() * 360.0F), 0.0F);
                mobEntity.headYaw = mobEntity.yaw;
                mobEntity.bodyYaw = mobEntity.yaw;
                mobEntity.initialize(world.getLocalDifficulty(new BlockPos(mobEntity)), null);
                world.addEntity(entity);
                mobEntity.playAmbientSound();
            }
        }

        return entity;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (Entities.SpawnEggData spawnEggData : Entities.SPAWN_EGG_DATA.values()) {
            list.add(new ItemStack(item, 1, spawnEggData.id));
        }
    }
}

