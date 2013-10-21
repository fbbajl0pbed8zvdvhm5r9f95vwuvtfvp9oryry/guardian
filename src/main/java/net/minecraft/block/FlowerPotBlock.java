package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FlowerPotBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class FlowerPotBlock extends BlockWithBlockEntity {
    public FlowerPotBlock() {
        super(Material.DECORATION);
        this.resetShape();
    }

    @Override
    public void resetShape() {
        float var1 = 0.375F;
        float var2 = var1 / 2.0F;
        this.setShape(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var1, 0.5F + var2);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 33;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        ItemStack var10 = var5.inventory.getSelectedItem();
        if (var10 == null || !(var10.getItem() instanceof BlockItem)) {
            return false;
        }

        if (var1.getBlockMetadata(var2, var3, var4) != 0) {
            return false;
        }

        FlowerPotBlockEntity var11 = this.getFlowerPotBlockEntity(var1, var2, var3, var4);
        if (var11 != null) {
            Block var12 = Block.byItem(var10.getItem());
            if (!this.isPottablePlant(var12, var10.getMetadata())) {
                return false;
            }

            var11.setPlant(var10.getItem(), var10.getMetadata());
            var11.markDirty();
            if (!var1.setBlockMetadata(var2, var3, var4, var10.getMetadata(), 2)) {
                var1.notifyBlockChanged(var2, var3, var4);
            }

            if (!var5.abilities.creativeMode && --var10.size <= 0) {
                var5.inventory.setItem(var5.inventory.selectedSlot, null);
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean isPottablePlant(Block var1, int var2) {
        return var1 == Blocks.YELLOW_FLOWER
                || var1 == Blocks.RED_FLOWER
                || var1 == Blocks.CACTUS
                || var1 == Blocks.BROWN_MUSHROOM
                || var1 == Blocks.RED_MUSHROOM
                || var1 == Blocks.SAPLING
                || var1 == Blocks.DEADBUSH
            ? true
            : var1 == Blocks.TALLGRASS && var2 == 2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        FlowerPotBlockEntity var5 = this.getFlowerPotBlockEntity(var1, var2, var3, var4);
        return var5 != null && var5.getPlant() != null ? var5.getPlant() : Items.FLOWER_POT;
    }

    @Override
    public int getPickItemMetadata(World var1, int var2, int var3, int var4) {
        FlowerPotBlockEntity var5 = this.getFlowerPotBlockEntity(var1, var2, var3, var4);
        return var5 != null && var5.getPlant() != null ? var5.getMetadata() : 0;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return super.canBePlaced(var1, var2, var3, var4) && World.hasSolidTop(var1, var2, var3 - 1, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasPickItemMetadata() {
        return true;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        if (!World.hasSolidTop(var1, var2, var3 - 1, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.removeBlock(var2, var3, var4);
        }
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.dropItems(var1, var2, var3, var4, var5, var6, var7);
        FlowerPotBlockEntity var8 = this.getFlowerPotBlockEntity(var1, var2, var3, var4);
        if (var8 != null && var8.getPlant() != null) {
            this.dropItem(var1, var2, var3, var4, new ItemStack(var8.getPlant(), 1, var8.getMetadata()));
        }
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        FlowerPotBlockEntity var7 = this.getFlowerPotBlockEntity(var1, var2, var3, var4);
        if (var7 != null && var7.getPlant() != null) {
            this.dropItem(var1, var2, var3, var4, new ItemStack(var7.getPlant(), 1, var7.getMetadata()));
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void beforeMinedByPlayer(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        super.beforeMinedByPlayer(var1, var2, var3, var4, var5, var6);
        if (var6.abilities.creativeMode) {
            FlowerPotBlockEntity var7 = this.getFlowerPotBlockEntity(var1, var2, var3, var4);
            if (var7 != null) {
                var7.setPlant(Item.byId(0), 0);
            }
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.FLOWER_POT;
    }

    private FlowerPotBlockEntity getFlowerPotBlockEntity(World var1, int var2, int var3, int var4) {
        BlockEntity var5 = var1.getBlockEntity(var2, var3, var4);
        return var5 != null && var5 instanceof FlowerPotBlockEntity ? (FlowerPotBlockEntity)var5 : null;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        Block var3 = null;
        byte var4 = 0;
        switch (var2) {
            case 1:
                var3 = Blocks.RED_FLOWER;
                var4 = 0;
                break;
            case 2:
                var3 = Blocks.YELLOW_FLOWER;
                break;
            case 3:
                var3 = Blocks.SAPLING;
                var4 = 0;
                break;
            case 4:
                var3 = Blocks.SAPLING;
                var4 = 1;
                break;
            case 5:
                var3 = Blocks.SAPLING;
                var4 = 2;
                break;
            case 6:
                var3 = Blocks.SAPLING;
                var4 = 3;
                break;
            case 7:
                var3 = Blocks.RED_MUSHROOM;
                break;
            case 8:
                var3 = Blocks.BROWN_MUSHROOM;
                break;
            case 9:
                var3 = Blocks.CACTUS;
                break;
            case 10:
                var3 = Blocks.DEADBUSH;
                break;
            case 11:
                var3 = Blocks.TALLGRASS;
                var4 = 2;
                break;
            case 12:
                var3 = Blocks.SAPLING;
                var4 = 4;
                break;
            case 13:
                var3 = Blocks.SAPLING;
                var4 = 5;
        }

        return new FlowerPotBlockEntity(Item.byBlock(var3), var4);
    }
}

