package net.minecraft.entity.vehicle;

import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.Item;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class ChestMinecartEntity extends InventoryMinecartEntity {
    public ChestMinecartEntity(World var1) {
        super(var1);
    }

    public ChestMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public void dropItems(DamageSource var1) {
        super.dropItems(var1);
        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
            this.dropItem(Item.byBlock(Blocks.CHEST), 1, 0.0F);
        }
    }

    @Override
    public int getSize() {
        return 27;
    }

    @Override
    public MinecartEntity__Type getMinecartType() {
        return MinecartEntity__Type.CHEST;
    }

    @Override
    public BlockState getDefaultDisplayBlock() {
        return Blocks.CHEST.defaultState().set(ChestBlock.FACING, Direction.NORTH);
    }

    @Override
    public int getDefaultDisplayBlockOffset() {
        return 8;
    }

    @Override
    public String getMenuType() {
        return "minecraft:chest";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory var1, PlayerEntity var2) {
        return new ChestMenu(var1, this, var2);
    }
}

