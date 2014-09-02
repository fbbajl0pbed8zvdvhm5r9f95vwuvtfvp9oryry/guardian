package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class TntBlock extends Block {
    public static final BooleanProperty EXPLODE = BooleanProperty.of("explode");

    public TntBlock() {
        super(Material.TNT);
        this.setDefaultState(this.stateManager.getDefaultState().with(EXPLODE, false));
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        super.onCreation(var1, var2, var3);
        if (var1.isReceivingRedstonePower(var2)) {
            this.onBreakByPlayer(var1, var2, var3.with(EXPLODE, true));
            var1.setAir(var2);
        }
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (var1.isReceivingRedstonePower(var2)) {
            this.onBreakByPlayer(var1, var2, var3.with(EXPLODE, true));
            var1.setAir(var2);
        }
    }

    @Override
    public void onDestroyedByExplosion(World var1, BlockPos var2, Explosion var3) {
        if (!var1.isClient) {
            TntEntity var4 = new TntEntity(var1, var2.getX() + 0.5F, var2.getY() + 0.5F, var2.getZ() + 0.5F, var3.getCausingEntity());
            var4.fuseTimer = var1.random.nextInt(var4.fuseTimer / 4) + var4.fuseTimer / 8;
            var1.spawnEntity(var4);
        }
    }

    @Override
    public void onBreakByPlayer(World var1, BlockPos var2, BlockState var3) {
        this.activateTnt(var1, var2, var3, null);
    }

    public void activateTnt(World var1, BlockPos var2, BlockState var3, LivingEntity var4) {
        if (!var1.isClient) {
            if ((Boolean)var3.get(EXPLODE)) {
                TntEntity var5 = new TntEntity(var1, var2.getX() + 0.5F, var2.getY() + 0.5F, var2.getZ() + 0.5F, var4);
                var1.spawnEntity(var5);
                var1.playSound(var5, "game.tnt.primed", 1.0F, 1.0F);
            }
        }
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var4.getMainHandStack() != null) {
            Item var9 = var4.getMainHandStack().getItem();
            if (var9 == Items.FLINT_AND_STEEL || var9 == Items.FIRE_CHARGE) {
                this.activateTnt(var1, var2, var3.with(EXPLODE, true), var4);
                var1.setAir(var2);
                if (var9 == Items.FLINT_AND_STEEL) {
                    var4.getMainHandStack().damage(1, var4);
                } else if (!var4.abilities.creativeMode) {
                    var4.getMainHandStack().count--;
                }

                return true;
            }
        }

        return super.onUse(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        if (!var1.isClient && var4 instanceof AbstractArrowEntity) {
            AbstractArrowEntity var5 = (AbstractArrowEntity)var4;
            if (var5.isOnFire()) {
                this.activateTnt(var1, var2, var1.getBlockState(var2).with(EXPLODE, true), var5.owner instanceof LivingEntity ? (LivingEntity)var5.owner : null);
                var1.setAir(var2);
            }
        }
    }

    @Override
    public boolean shouldDropItemsOnExplosion(Explosion var1) {
        return false;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(EXPLODE, (var1 & 1) > 0);
    }

    @Override
    public int getData(BlockState var1) {
        return var1.get(EXPLODE) ? 1 : 0;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, EXPLODE);
    }
}

