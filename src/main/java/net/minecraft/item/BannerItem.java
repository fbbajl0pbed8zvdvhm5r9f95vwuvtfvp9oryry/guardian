package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BannerPattern;
import net.minecraft.block.Blocks;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class BannerItem extends BlockItem {
    public BannerItem() {
        super(Blocks.STANDING_BANNER);
        this.maxCount = 16;
        this.setItemGroup(ItemGroup.DECORATIONS);
        this.setUnbreakable(true);
        this.setMaxDamage(0);
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var5 == Direction.DOWN) {
            return false;
        }

        if (!var3.getBlockState(var4).getBlock().getMaterial().isSolid()) {
            return false;
        }

        var4 = var4.offset(var5);
        if (!var2.canModify(var4, var5, var1)) {
            return false;
        }

        if (!Blocks.STANDING_BANNER.canBePlacedAtPos(var3, var4)) {
            return false;
        }

        if (var3.isClient) {
            return true;
        }

        if (var5 == Direction.UP) {
            int var9 = MathHelper.floor((var2.yaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
            var3.setBlockState(var4, Blocks.STANDING_BANNER.getDefaultState().with(StandingSignBlock.ROTATION, var9), 3);
        } else {
            var3.setBlockState(var4, Blocks.WALL_BANNER.getDefaultState().with(WallSignBlock.FACING, var5), 3);
        }

        var1.count--;
        BlockEntity var11 = var3.getBlockEntity(var4);
        if (var11 instanceof BannerBlockEntity) {
            ((BannerBlockEntity)var11).fromItemStack(var1);
        }

        return true;
    }

    @Override
    public String getDisplayName(ItemStack var1) {
        String var2 = "item.banner.";
        DyeColor var3 = this.getDyeColor(var1);
        var2 = var2 + var3.getTranslationKey() + ".name";
        return CommonI18n.translate(var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendTooltip(ItemStack var1, PlayerEntity var2, List var3, boolean var4) {
        NbtCompound var5 = var1.getSubNbt("BlockEntityTag", false);
        if (var5 != null && var5.contains("Patterns")) {
            NbtList var6 = var5.getList("Patterns", 10);

            for (int var7 = 0; var7 < var6.size() && var7 < 6; var7++) {
                NbtCompound var8 = var6.getCompound(var7);
                DyeColor var9 = DyeColor.getById(var8.getInt("Color"));
                BannerPattern var10 = BannerPattern.getById(var8.getString("Pattern"));
                if (var10 != null) {
                    var3.add(CommonI18n.translate("item.banner." + var10.getName() + "." + var9.getTranslationKey()));
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        if (var2 == 0) {
            return 16777215;
        }

        DyeColor var3 = this.getDyeColor(var1);
        return var3.getMaterialColor().color;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (DyeColor var7 : DyeColor.values()) {
            NbtCompound var8 = new NbtCompound();
            BannerBlockEntity.toNbt(var8, var7.getSwappedId(), null);
            NbtCompound var9 = new NbtCompound();
            var9.put("BlockEntityTag", var8);
            ItemStack var10 = new ItemStack(var1, 1, var7.getSwappedId());
            var10.setNbt(var9);
            var3.add(var10);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemGroup getItemGroup() {
        return ItemGroup.DECORATIONS;
    }

    private DyeColor getDyeColor(ItemStack var1) {
        NbtCompound var2 = var1.getSubNbt("BlockEntityTag", false);
        DyeColor var3 = null;
        if (var2 != null && var2.contains("Base")) {
            var3 = DyeColor.getById(var2.getInt("Base"));
        } else {
            var3 = DyeColor.getById(var1.getData());
        }

        return var3;
    }
}

