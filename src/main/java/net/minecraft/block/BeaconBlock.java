package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4619;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.NetworkUtils;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class BeaconBlock extends BlockWithEntity {
    public BeaconBlock() {
        super(Material.GLASS, MaterialColor.DIAMOND);
        this.setStrength(3.0F);
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new BeaconBlockEntity();
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        BlockEntity var9 = var1.getBlockEntity(var2);
        if (var9 instanceof BeaconBlockEntity) {
            var4.openInventory((BeaconBlockEntity)var9);
            var4.incrementStat(Stats.INTERACTIONS_WITH_BEACON);
        }

        return true;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 3;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        super.onPlaced(var1, var2, var3, var4, var5);
        if (var5.hasCustomName()) {
            BlockEntity var6 = var1.getBlockEntity(var2);
            if (var6 instanceof BeaconBlockEntity) {
                ((BeaconBlockEntity)var6).setCustomName(var5.getCustomName());
            }
        }
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        BlockEntity var5 = var1.getBlockEntity(var2);
        if (var5 instanceof BeaconBlockEntity) {
            ((BeaconBlockEntity)var5).tickBeacon();
            var1.addBlockAction(var2, this, 1, 0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }

    public static void updateState(World var0, BlockPos var1) {
        NetworkUtils.downloadExecutor.submit(new class_4619(var0, var1));
    }
}

