package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class BeaconBlock extends BlockWithBlockEntity {
    public BeaconBlock() {
        super(Material.GLASS);
        this.setStrength(3.0F);
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new BeaconBlockEntity();
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.isClient) {
            return true;
        }

        BeaconBlockEntity var8 = (BeaconBlockEntity)var1.getBlockEntity(var2);
        if (var8 != null) {
            var3.openChestMenu(var8);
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
        return 43;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.UP) {
            return Blocks.GLASS.getSprite(var1);
        } else {
            return var1 == Direction.DOWN ? Blocks.OBSIDIAN.getSprite(var1) : this.sprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        super.onPlaced(var1, var2, var3, var4);
        if (var4.hasCustomHoverName()) {
            BeaconBlockEntity var5 = (BeaconBlockEntity)var1.getBlockEntity(var2);
            if (var5 != null) {
                var5.setCustomName(var4.getHoverName());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }
}

