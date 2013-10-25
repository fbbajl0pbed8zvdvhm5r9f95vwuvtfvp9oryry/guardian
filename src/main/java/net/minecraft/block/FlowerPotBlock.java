package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FlowerPotBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class FlowerPotBlock extends BlockWithEntity {
    public FlowerPotBlock() {
        super(Material.DECORATION);
        this.setBlockItemBounds();
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.375F;
        float var2 = var1 / 2.0F;
        this.setBoundingBox(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var1, 0.5F + var2);
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 33;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        ItemStack var10 = var5.inventory.getMainHandStack();
        if (var10 == null || !(var10.getItem() instanceof BlockItem)) {
            return false;
        }

        if (var1.getBlockData(var2, var3, var4) != 0) {
            return false;
        }

        FlowerPotBlockEntity var11 = this.method_6489(var1, var2, var3, var4);
        if (var11 != null) {
            Block var12 = Block.getBlockFromItem(var10.getItem());
            if (!this.isPottable(var12, var10.getData())) {
                return false;
            }

            var11.setFlower(var10.getItem(), var10.getData());
            var11.markDirty();
            if (!var1.method_4718(var2, var3, var4, var10.getData(), 2)) {
                var1.method_3709(var2, var3, var4);
            }

            if (!var5.abilities.creativeMode && --var10.count <= 0) {
                var5.inventory.setInvStack(var5.inventory.selectedSlot, null);
            }

            return true;
        } else {
            return false;
        }
    }

    private boolean isPottable(Block var1, int var2) {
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
    public Item method_407(World var1, int var2, int var3, int var4) {
        FlowerPotBlockEntity var5 = this.method_6489(var1, var2, var3, var4);
        return var5 != null && var5.getItem() != null ? var5.getItem() : Items.FLOWER_POT;
    }

    @Override
    public int method_463(World var1, int var2, int var3, int var4) {
        FlowerPotBlockEntity var5 = this.method_6489(var1, var2, var3, var4);
        return var5 != null && var5.getItem() != null ? var5.getData() : 0;
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return super.canPlaceBlockAt(var1, var2, var3, var4) && World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isFlowerPot() {
        return true;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        if (!World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_4722(var2, var3, var4);
        }
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        super.method_410(var1, var2, var3, var4, var5, var6, var7);
        FlowerPotBlockEntity var8 = this.method_6489(var1, var2, var3, var4);
        if (var8 != null && var8.getItem() != null) {
            this.method_422(var1, var2, var3, var4, new ItemStack(var8.getItem(), 1, var8.getData()));
        }
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        FlowerPotBlockEntity var7 = this.method_6489(var1, var2, var3, var4);
        if (var7 != null && var7.getItem() != null) {
            this.method_422(var1, var2, var3, var4, new ItemStack(var7.getItem(), 1, var7.getData()));
        }

        super.method_411(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void method_412(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        super.method_412(var1, var2, var3, var4, var5, var6);
        if (var6.abilities.creativeMode) {
            FlowerPotBlockEntity var7 = this.method_6489(var1, var2, var3, var4);
            if (var7 != null) {
                var7.setFlower(Item.byRawId(0), 0);
            }
        }
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Items.FLOWER_POT;
    }

    private FlowerPotBlockEntity method_6489(World var1, int var2, int var3, int var4) {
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

        return new FlowerPotBlockEntity(Item.fromBlock(var3), var4);
    }
}

