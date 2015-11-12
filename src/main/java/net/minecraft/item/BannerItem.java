package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class BannerItem extends BlockItem {
    public BannerItem() {
        super(Blocks.STANDING_BANNER);
        this.maxStackSize = 16;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setHasCustomData(true);
        this.setMaxDamage(0);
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
        BlockState blockState = world.getBlockState(blockPos);
        boolean bl = blockState.getBlock().canBeReplaced(world, blockPos);
        if (direction != Direction.DOWN && (blockState.getMaterial().isSolid() || bl) && (!bl || direction == Direction.UP)) {
            blockPos = blockPos.offset(direction);
            if (!playerEntity.canUseItemOn(blockPos, direction, itemStack) || !Blocks.STANDING_BANNER.canBePlaced(world, blockPos)) {
                return InteractionResult.FAIL;
            }

            if (world.isClient) {
                return InteractionResult.SUCCESS;
            }

            blockPos = bl ? blockPos.down() : blockPos;
            if (direction == Direction.UP) {
                int i = MathHelper.floor((playerEntity.yaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
                world.setBlockState(blockPos, Blocks.STANDING_BANNER.defaultState().set(StandingSignBlock.ROTATION, i), 3);
            } else {
                world.setBlockState(blockPos, Blocks.WALL_BANNER.defaultState().set(WallSignBlock.FACING, direction), 3);
            }

            itemStack.size--;
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof BannerBlockEntity) {
                ((BannerBlockEntity)blockEntity).set(itemStack);
            }

            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }

    @Override
    public String getName(ItemStack itemStack) {
        String string = "item.banner.";
        DyeColor dyeColor = getBaseColor(itemStack);
        string = string + dyeColor.getName() + ".name";
        return I18n.translate(string);
    }

    @Environment(EnvType.CLIENT)
    public static void addHoverText(ItemStack itemStack, List<String> list) {
        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag", false);
        if (nbtCompound != null && nbtCompound.contains("Patterns")) {
            NbtList nbtList = nbtCompound.getList("Patterns", 10);

            for (int i = 0; i < nbtList.size() && i < 6; i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                DyeColor dyeColor = DyeColor.byMetadata(nbtCompound2.getInt("Color"));
                BannerBlockEntity.Pattern pattern = BannerBlockEntity.Pattern.byHash(nbtCompound2.getString("Pattern"));
                if (pattern != null) {
                    list.add(I18n.translate("item.banner." + pattern.getKey() + "." + dyeColor.getName()));
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, PlayerEntity playerEntity, List<String> list, boolean bl) {
        addHoverText(itemStack, list);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        if (i == 0) {
            return 16777215;
        }

        DyeColor dyeColor = getBaseColor(itemStack);
        return dyeColor.getMapColor().color;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item item, CreativeModeTab creativeModeTab, List<ItemStack> list) {
        for (DyeColor dyeColor : DyeColor.values()) {
            NbtCompound nbtCompound = new NbtCompound();
            BannerBlockEntity.writeNbt(nbtCompound, dyeColor.getMetadata(), null);
            NbtCompound nbtCompound2 = new NbtCompound();
            nbtCompound2.put("BlockEntityTag", nbtCompound);
            ItemStack itemStack = new ItemStack(item, 1, dyeColor.getMetadata());
            itemStack.setNbt(nbtCompound2);
            list.add(itemStack);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public CreativeModeTab getCreativeModeTab() {
        return CreativeModeTab.DECORATIONS;
    }

    public static DyeColor getBaseColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag", false);
        DyeColor dyeColor = null;
        if (nbtCompound != null && nbtCompound.contains("Base")) {
            dyeColor = DyeColor.byMetadata(nbtCompound.getInt("Base"));
        } else {
            dyeColor = DyeColor.byMetadata(itemStack.getMetadata());
        }

        return dyeColor;
    }
}

