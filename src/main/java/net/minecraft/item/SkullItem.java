package net.minecraft.item;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;
import org.apache.commons.lang3.StringUtils;

public class SkullItem extends Item {
    private static final String[] SKULL_TYPES = new String[]{"skeleton", "wither", "zombie", "char", "creeper", "dragon"};

    public SkullItem() {
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Override
    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        if (direction == Direction.DOWN) {
            return InteractionResult.FAIL;
        }

        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        boolean bl = block.canBeReplaced(world, blockPos);
        if (!bl) {
            if (!world.getBlockState(blockPos).getMaterial().isSolid()) {
                return InteractionResult.FAIL;
            }

            blockPos = blockPos.offset(direction);
        }

        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!playerEntity.canUseItemOn(blockPos, direction, itemStack) || !Blocks.SKULL.canBePlaced(world, blockPos)) {
            return InteractionResult.FAIL;
        }

        if (world.isClient) {
            return InteractionResult.SUCCESS;
        }

        world.setBlockState(blockPos, Blocks.SKULL.defaultState().set(SkullBlock.FACING, direction), 11);
        int i = 0;
        if (direction == Direction.UP) {
            i = MathHelper.floor(playerEntity.yaw * 16.0F / 360.0F + 0.5) & 15;
        }

        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof SkullBlockEntity) {
            SkullBlockEntity skullBlockEntity = (SkullBlockEntity)blockEntity;
            if (itemStack.getMetadata() == 3) {
                GameProfile gameProfile = null;
                if (itemStack.hasNbt()) {
                    NbtCompound nbtCompound = itemStack.getNbt();
                    if (nbtCompound.contains("SkullOwner", 10)) {
                        gameProfile = NbtUtils.readProfile(nbtCompound.getCompound("SkullOwner"));
                    } else if (nbtCompound.contains("SkullOwner", 8) && !StringUtils.isBlank(nbtCompound.getString("SkullOwner"))) {
                        gameProfile = new GameProfile(null, nbtCompound.getString("SkullOwner"));
                    }
                }

                skullBlockEntity.setProfile(gameProfile);
            } else {
                skullBlockEntity.setSkullType(itemStack.getMetadata());
            }

            skullBlockEntity.setRotation(i);
            Blocks.SKULL.trySpawn(world, blockPos, skullBlockEntity);
        }

        if (playerEntity instanceof ServerPlayerEntity) {
            CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
        }

        itemStack.decrease(1);
        return InteractionResult.SUCCESS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (this.isInCreativeModeTab(creativeModeTab)) {
            for (int i = 0; i < SKULL_TYPES.length; i++) {
                defaultedList.add(new ItemStack(this, 1, i));
            }
        }
    }

    @Override
    public int getBlockMetadata(int i) {
        return i;
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        int i = itemStack.getMetadata();
        if (i < 0 || i >= SKULL_TYPES.length) {
            i = 0;
        }

        return super.getTranslationKey() + "." + SKULL_TYPES[i];
    }

    @Override
    public String getName(ItemStack itemStack) {
        if (itemStack.getMetadata() == 3 && itemStack.hasNbt()) {
            if (itemStack.getNbt().contains("SkullOwner", 8)) {
                return I18n.translate("item.skull.player.name", itemStack.getNbt().getString("SkullOwner"));
            }

            if (itemStack.getNbt().contains("SkullOwner", 10)) {
                NbtCompound nbtCompound = itemStack.getNbt().getCompound("SkullOwner");
                if (nbtCompound.contains("Name", 8)) {
                    return I18n.translate("item.skull.player.name", nbtCompound.getString("Name"));
                }
            }
        }

        return super.getName(itemStack);
    }

    @Override
    public boolean validateNbt(NbtCompound nbtCompound) {
        super.validateNbt(nbtCompound);
        if (nbtCompound.contains("SkullOwner", 8) && !StringUtils.isBlank(nbtCompound.getString("SkullOwner"))) {
            GameProfile gameProfile = new GameProfile(null, nbtCompound.getString("SkullOwner"));
            gameProfile = SkullBlockEntity.updateProfile(gameProfile);
            nbtCompound.put("SkullOwner", NbtUtils.writeProfile(new NbtCompound(), gameProfile));
            return true;
        } else {
            return false;
        }
    }
}

