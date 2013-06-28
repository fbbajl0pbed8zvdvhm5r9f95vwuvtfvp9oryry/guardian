package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.client.TextureRegistry;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.class_830;
import net.minecraft.util.math.BlockPointerImpl;
import net.minecraft.world.World;

public class DropperBlock extends DispenserBlock {
    private final DispenserBehavior BEHAVIOR = new ItemDispenserBehavior();

    protected DropperBlock(int var1) {
        super(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture("furnace_side");
        this.field_5540 = var1.registerTexture("furnace_top");
        this.field_5541 = var1.registerTexture(this.getTextureName() + "_front_horizontal");
        this.field_5542 = var1.registerTexture(this.getTextureName() + "_front_vertical");
    }

    @Override
    protected DispenserBehavior getBehaviorForItem(ItemStack var1) {
        return this.BEHAVIOR;
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new DropperBlockEntity();
    }

    @Override
    protected void method_4170(World var1, int var2, int var3, int var4) {
        BlockPointerImpl var5 = new BlockPointerImpl(var1, var2, var3, var4);
        DispenserBlockEntity var6 = (DispenserBlockEntity)var5.getBlockEntity();
        if (var6 != null) {
            int var7 = var6.chooseNonEmptySlot();
            if (var7 < 0) {
                var1.dispatchEvent(1001, var2, var3, var4, 0);
            } else {
                ItemStack var8 = var6.getInvStack(var7);
                int var9 = var1.getBlockData(var2, var3, var4) & 7;
                Inventory var10 = HopperBlockEntity.getInventoryAt(
                    var1, var2 + class_830.field_3062[var9], var3 + class_830.field_3063[var9], var4 + class_830.field_3064[var9]
                );
                ItemStack var12;
                if (var10 != null) {
                    var12 = HopperBlockEntity.method_4825(var10, var8.copy().split(1), class_830.field_3061[var9]);
                    if (var12 == null) {
                        var12 = var8.copy();
                        if (--var12.count == 0) {
                            var12 = null;
                        }
                    } else {
                        var12 = var8.copy();
                    }
                } else {
                    var12 = this.BEHAVIOR.dispense(var5, var8);
                    if (var12 != null && var12.count == 0) {
                        var12 = null;
                    }
                }

                var6.setInvStack(var7, var12);
            }
        }
    }
}

