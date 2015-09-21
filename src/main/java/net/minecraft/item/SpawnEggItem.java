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
import net.minecraft.server.MinecraftServer;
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
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public String getName(ItemStack itemStack) {
        String string = ("" + I18n.translate(this.getTranslationKey() + ".name")).trim();
        String string2 = readTypeFromNbt(itemStack);
        if (string2 != null) {
            string = string + " " + I18n.translate("entity." + string2 + ".name");
        }

        return string;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        Entities.SpawnEggData spawnEggData = Entities.SPAWN_EGG_DATA.get(readTypeFromNbt(itemStack));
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
                mobSpawner.setType(readTypeFromNbt(itemStack));
                blockEntity.markDirty();
                world.notifyBlockChanged(blockPos, blockState, blockState, 3);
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

        Entity entity = spawnEntity(world, readTypeFromNbt(itemStack), blockPos.getX() + 0.5, blockPos.getY() + d, blockPos.getZ() + 0.5);
        if (entity != null) {
            if (entity instanceof LivingEntity && itemStack.hasCustomHoverName()) {
                entity.setCustomName(itemStack.getHoverName());
            }

            updateEntityNbt(world, playerEntity, itemStack, entity);
            if (!playerEntity.abilities.creativeMode) {
                itemStack.size--;
            }
        }

        return InteractionResult.SUCCESS;
    }

    public static void updateEntityNbt(World world, PlayerEntity playerEntity, ItemStack itemStack, Entity entity) {
        MinecraftServer minecraftServer = world.getServer();
        if (minecraftServer != null && entity != null) {
            NbtCompound nbtCompound = itemStack.getNbt();
            if (nbtCompound != null && nbtCompound.contains("EntityTag", 10)) {
                if (!world.isClient
                    && entity.requireOpForPlacingWithNbt()
                    && (playerEntity == null || !minecraftServer.getPlayerManager().isOp(playerEntity.getGameProfile()))) {
                    return;
                }

                NbtCompound nbtCompound2 = new NbtCompound();
                entity.writeNbtWithoutId(nbtCompound2);
                UUID uUID = entity.getUuid();
                nbtCompound2.merge(nbtCompound.getCompound("EntityTag"));
                entity.setUuid(uUID);
                entity.readNbt(nbtCompound2);
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> startUsing(ItemStack itemStack, World world, PlayerEntity playerEntity, InteractionHand interactionHand) {
        if (world.isClient) {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }

        HitResult hitResult = this.getUseTarget(world, playerEntity, true);
        if (hitResult != null && hitResult.type == HitResult.Type.BLOCK) {
            BlockPos blockPos = hitResult.getPos();
            if (!(world.getBlockState(blockPos).getBlock() instanceof LiquidBlock)) {
                return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
            }

            if (world.canModify(playerEntity, blockPos) && playerEntity.canUseItemOn(blockPos, hitResult.face, itemStack)) {
                Entity entity = spawnEntity(world, readTypeFromNbt(itemStack), blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
                if (entity == null) {
                    return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
                }

                if (entity instanceof LivingEntity && itemStack.hasCustomHoverName()) {
                    entity.setCustomName(itemStack.getHoverName());
                }

                updateEntityNbt(world, playerEntity, itemStack, entity);
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.size--;
                }

                playerEntity.incrementStat(Stats.itemUsed(Item.getId(this)));
                return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemStack);
            } else {
                return new InteractionResultHolder<>(InteractionResult.FAIL, itemStack);
            }
        } else {
            return new InteractionResultHolder<>(InteractionResult.PASS, itemStack);
        }
    }

    public static Entity spawnEntity(World world, String string, double d, double e, double f) {
        if (string != null && Entities.SPAWN_EGG_DATA.containsKey(string)) {
            Entity entity = null;

            for (int i = 0; i < 1; i++) {
                entity = Entities.m_81163779(string, world);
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
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (Entities.SpawnEggData spawnEggData : Entities.SPAWN_EGG_DATA.values()) {
            ItemStack itemStack = new ItemStack(item, 1);
            writeTypeToNbt(itemStack, spawnEggData.id);
            list.add(itemStack);
        }
    }

    @Environment(EnvType.CLIENT)
    public static void writeTypeToNbt(ItemStack itemStack, String string) {
        NbtCompound nbtCompound = itemStack.hasNbt() ? itemStack.getNbt() : new NbtCompound();
        NbtCompound nbtCompound2 = new NbtCompound();
        nbtCompound2.putString("id", string);
        nbtCompound.put("EntityTag", nbtCompound2);
        itemStack.setNbt(nbtCompound);
    }

    public static String readTypeFromNbt(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound == null) {
            return null;
        }

        if (!nbtCompound.contains("EntityTag", 10)) {
            return null;
        }

        NbtCompound nbtCompound2 = nbtCompound.getCompound("EntityTag");
        return !nbtCompound2.contains("id", 8) ? null : nbtCompound2.getString("id");
    }
}

