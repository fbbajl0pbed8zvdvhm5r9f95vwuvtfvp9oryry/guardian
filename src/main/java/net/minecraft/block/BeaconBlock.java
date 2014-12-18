package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.Stats;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class BeaconBlock extends BlockWithBlockEntity {
    public BeaconBlock() {
        super(Material.GLASS, MapColor.DIAMOND);
        this.setStrength(3.0F);
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new BeaconBlockEntity();
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        BlockEntity var9 = var1.getBlockEntity(var2);
        if (var9 instanceof BeaconBlockEntity) {
            var4.openChestMenu((BeaconBlockEntity)var9);
            var4.incrementStat(Stats.BEACON_INTERACTIONS);
        }

        return true;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        super.onPlaced(var1, var2, var3, var4, var5);
        if (var5.hasCustomHoverName()) {
            BlockEntity var6 = var1.getBlockEntity(var2);
            if (var6 instanceof BeaconBlockEntity) {
                ((BeaconBlockEntity)var6).setCustomName(var5.getHoverName());
            }
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        BlockEntity var5 = var1.getBlockEntity(var2);
        if (var5 instanceof BeaconBlockEntity) {
            ((BeaconBlockEntity)var5).update();
            var1.addBlockEvent(var2, this, 1, 0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    public static void updateBeam(World var0, BlockPos var1) {
        HttpUtil.DOWNLOAD_THREAD_FACTORY.submit(new BeaconBlock__83737086(var0, var1));
    }
}

