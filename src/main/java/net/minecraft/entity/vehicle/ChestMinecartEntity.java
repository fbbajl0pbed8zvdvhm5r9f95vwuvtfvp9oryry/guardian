package net.minecraft.entity.vehicle;

import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

public class ChestMinecartEntity extends InventoryMinecartEntity {
    public ChestMinecartEntity(EntityType<? extends ChestMinecartEntity> entityType, World world) {
        super(entityType, world);
    }

    public ChestMinecartEntity(World world, double d, double e, double f) {
        super(EntityType.CHEST_MINECART, d, e, f, world);
    }

    @Override
    public void dropItems(DamageSource damageSource) {
        super.dropItems(damageSource);
        if (this.world.getGameRules().getBoolean(GameRules.DO_ENTITY_DROPS)) {
            this.dropItem(Blocks.CHEST);
        }
    }

    @Override
    public int getSize() {
        return 27;
    }

    @Override
    public MinecartEntity.Type getMinecartType() {
        return MinecartEntity.Type.CHEST;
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
    public InventoryMenu m_19594566(int i, PlayerInventory playerInventory) {
        return ChestMenu.m_65819724(i, playerInventory, this);
    }
}

