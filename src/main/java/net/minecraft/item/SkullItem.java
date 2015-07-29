package net.minecraft.item;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class SkullItem extends Item {
    private static final String[] SKULL_TYPES = new String[]{"skeleton", "wither", "zombie", "char", "creeper", "dragon"};

    public SkullItem() {
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setMaxDamage(0);
        this.setHasCustomData(true);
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
        if (direction == Direction.DOWN) {
            return InteractionResult.CANT_USE;
        }

        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        boolean bl = block.canBeReplaced(world, blockPos);
        if (!bl) {
            if (!world.getBlockState(blockPos).getBlock().getMaterial().isSolid()) {
                return InteractionResult.CANT_USE;
            }

            blockPos = blockPos.offset(direction);
        }

        if (!playerEntity.canUseItemOn(blockPos, direction, itemStack)) {
            return InteractionResult.CANT_USE;
        }

        if (!Blocks.SKULL.canBePlaced(world, blockPos)) {
            return InteractionResult.CANT_USE;
        }

        if (!world.isClient) {
            world.setBlockState(blockPos, Blocks.SKULL.defaultState().set(SkullBlock.FACING, direction), 3);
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
                        } else if (nbtCompound.contains("SkullOwner", 8) && !nbtCompound.getString("SkullOwner").isEmpty()) {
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

            itemStack.size--;
        }

        return InteractionResult.SUCCESS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (int i = 0; i < SKULL_TYPES.length; i++) {
            list.add(new ItemStack(item, 1, i));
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
        if (nbtCompound.contains("SkullOwner", 8) && !nbtCompound.getString("SkullOwner").isEmpty()) {
            GameProfile gameProfile = new GameProfile(null, nbtCompound.getString("SkullOwner"));
            gameProfile = SkullBlockEntity.updateProfile(gameProfile);
            nbtCompound.put("SkullOwner", NbtUtils.writeProfile(new NbtCompound(), gameProfile));
            return true;
        } else {
            return false;
        }
    }
}

