package net.minecraft.item;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.banner.BannerPattern;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.DefaultedList;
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
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        BlockState blockState = world.getBlockState(blockPos);
        boolean bl = blockState.getBlock().canBeReplaced(world, blockPos);
        if (direction != Direction.DOWN && (blockState.getMaterial().isSolid() || bl) && (!bl || direction == Direction.UP)) {
            blockPos = blockPos.offset(direction);
            ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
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

            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof BannerBlockEntity) {
                ((BannerBlockEntity)blockEntity).set(itemStack, false);
            }

            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
            }

            itemStack.decrease(1);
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
        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
        if (nbtCompound != null && nbtCompound.contains("Patterns")) {
            NbtList nbtList = nbtCompound.getList("Patterns", 10);

            for (int i = 0; i < nbtList.size() && i < 6; i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                DyeColor dyeColor = DyeColor.byMetadata(nbtCompound2.getInt("Color"));
                BannerPattern bannerPattern = BannerPattern.byId(nbtCompound2.getString("Pattern"));
                if (bannerPattern != null) {
                    list.add(I18n.translate("item.banner." + bannerPattern.getName() + "." + dyeColor.getName()));
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<String> list, TooltipFlag tooltipFlag) {
        addHoverText(itemStack, list);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (this.isInCreativeModeTab(creativeModeTab)) {
            for (DyeColor dyeColor : DyeColor.values()) {
                defaultedList.add(forColor(dyeColor, null));
            }
        }
    }

    public static ItemStack forColor(DyeColor dyeColor, @Nullable NbtList nbtList) {
        ItemStack itemStack = new ItemStack(Items.BANNER, 1, dyeColor.getMetadata());
        if (nbtList != null && !nbtList.isEmpty()) {
            itemStack.getOrCreateNbt("BlockEntityTag").put("Patterns", nbtList.copy());
        }

        return itemStack;
    }

    public static DyeColor getBaseColor(ItemStack itemStack) {
        return DyeColor.byMetadata(itemStack.getMetadata() & 15);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public CreativeModeTab getCreativeModeTab() {
        return CreativeModeTab.DECORATIONS;
    }
}

