package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Directions;
import net.minecraft.world.BlockSource;
import net.minecraft.world.World;

public class DropperBlock extends DispenserBlock {
    private final DispenseBehavior dispenseBehavior = new DispenseItemBehavior();

    protected DropperBlock(int var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("furnace_side");
        this.topSprite = var1.registerSprite("furnace_top");
        this.horizontalSprite = var1.registerSprite(this.getSpriteName() + "_front_horizontal");
        this.verticalSprite = var1.registerSprite(this.getSpriteName() + "_front_vertical");
    }

    @Override
    protected DispenseBehavior getDispenseBehavior(ItemStack var1) {
        return this.dispenseBehavior;
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new DropperBlockEntity();
    }

    @Override
    protected void dispense(World var1, int var2, int var3, int var4) {
        BlockSource var5 = new BlockSource(var1, var2, var3, var4);
        DispenserBlockEntity var6 = (DispenserBlockEntity)var5.getBlockEntity();
        if (var6 != null) {
            int var7 = var6.pickNonEmptySlot();
            if (var7 < 0) {
                var1.doEvent(1001, var2, var3, var4, 0);
            } else {
                ItemStack var8 = var6.getItem(var7);
                int var9 = var1.getBlockMetadata(var2, var3, var4) & 7;
                Inventory var10 = HopperBlockEntity.getInventoryAt(
                    var1, var2 + Directions.X_OFFSET[var9], var3 + Directions.Y_OFFSET[var9], var4 + Directions.Z_OFFSET[var9]
                );
                ItemStack var12;
                if (var10 != null) {
                    var12 = HopperBlockEntity.pushItem(var10, var8.copy().split(1), Directions.OPPOSITE[var9]);
                    if (var12 == null) {
                        var12 = var8.copy();
                        if (--var12.size == 0) {
                            var12 = null;
                        }
                    } else {
                        var12 = var8.copy();
                    }
                } else {
                    var12 = this.dispenseBehavior.dispense(var5, var8);
                    if (var12 != null && var12.size == 0) {
                        var12 = null;
                    }
                }

                var6.setItem(var7, var12);
            }
        }
    }
}

