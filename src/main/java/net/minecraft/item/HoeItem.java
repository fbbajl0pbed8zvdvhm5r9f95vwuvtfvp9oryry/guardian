package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2180;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class HoeItem extends Item {
    protected ToolMaterial material;

    public HoeItem(ToolMaterial var1) {
        this.material = var1;
        this.maxCount = 1;
        this.setMaxDamage(var1.method_3399());
        this.setItemGroup(ItemGroup.TOOLS);
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (!var2.canModify(var4.offset(var5), var5, var1)) {
            return false;
        }

        BlockState var9 = var3.getBlockState(var4);
        Block var10 = var9.getBlock();
        if (var5 != Direction.DOWN && var3.getBlockState(var4.up()).getBlock().getMaterial() == Material.AIR) {
            if (var10 == Blocks.GRASS) {
                return this.use(var1, var2, var3, var4, Blocks.FARMLAND.getDefaultState());
            }

            if (var10 == Blocks.DIRT) {
                switch ((class_2180)var9.get(DirtBlock.VARIANT)) {
                    case DIRT:
                        return this.use(var1, var2, var3, var4, Blocks.FARMLAND.getDefaultState());
                    case COARSE_DIRT:
                        return this.use(var1, var2, var3, var4, Blocks.DIRT.getDefaultState().with(DirtBlock.VARIANT, class_2180.DIRT));
                }
            }
        }

        return false;
    }

    protected boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, BlockState var5) {
        var3.playSound(
            var4.getX() + 0.5F,
            var4.getY() + 0.5F,
            var4.getZ() + 0.5F,
            var5.getBlock().soundGroup.getStepId(),
            (var5.getBlock().soundGroup.getVolume() + 1.0F) / 2.0F,
            var5.getBlock().soundGroup.getPitch() * 0.8F
        );
        if (var3.isClient) {
            return true;
        }

        var3.setBlockState(var4, var5);
        var1.damage(1, var2);
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    public String getAsString() {
        return this.material.toString();
    }
}

