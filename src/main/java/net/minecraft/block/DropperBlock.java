package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockSource;
import net.minecraft.world.World;

public class DropperBlock extends DispenserBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList("down", "up", "north", "south", "west", "east");
    private final DispenseBehavior dispenseBehavior = new DispenseItemBehavior();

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
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new DropperBlockEntity();
    }

    @Override
    protected void dispense(World var1, BlockPos var2) {
        BlockSource var3 = new BlockSource(var1, var2);
        DispenserBlockEntity var4 = (DispenserBlockEntity)var3.getBlockEntity();
        if (var4 != null) {
            int var5 = var4.pickNonEmptySlot();
            if (var5 < 0) {
                var1.doEvent(1001, var2, 0);
            } else {
                ItemStack var6 = var4.getItem(var5);
                Direction var7 = Direction.byId(var1.getBlockMetadata(var2) & 7);
                BlockPos var8 = var2.offset(var7);
                Inventory var9 = HopperBlockEntity.getInventoryAt(var1, var8.getX(), var8.getY(), var8.getZ());
                ItemStack var11;
                if (var9 != null) {
                    var11 = HopperBlockEntity.pushItem(var9, var6.copy().split(1), var7.getOpposite());
                    if (var11 == null) {
                        var11 = var6.copy();
                        if (--var11.size == 0) {
                            var11 = null;
                        }
                    } else {
                        var11 = var6.copy();
                    }
                } else {
                    var11 = this.dispenseBehavior.dispense(var3, var6);
                    if (var11 != null && var11.size == 0) {
                        var11 = null;
                    }
                }

                var4.setItem(var5, var11);
            }
        }
    }

    @Override
    public int getRenderType() {
        return 43;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataForRendering() {
        return Direction.SOUTH.getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }
}

