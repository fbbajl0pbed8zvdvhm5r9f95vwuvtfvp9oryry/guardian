package net.minecraft.entity.vehicle;

import net.minecraft.class_2638;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.screen.ChestScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class ChestMinecartEntity extends StorageMinecartEntity {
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
            this.dropItem(Item.fromBlock(Blocks.CHEST), 1, 0.0F);
        }
    }

    @Override
    public int getInvSize() {
        return 27;
    }

    @Override
    public class_2638 method_11169() {
        return class_2638.CHEST;
    }

    @Override
    public BlockState getDefaultContainedBlock() {
        return Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, Direction.NORTH);
    }

    @Override
    public int getDefaultBlockOffset() {
        return 8;
    }

    @Override
    public String getId() {
        return "minecraft:chest";
    }

    @Override
    public ScreenHandler createScreenHandler(PlayerInventory var1, PlayerEntity var2) {
        return new ChestScreenHandler(var1, this, var2);
    }
}

