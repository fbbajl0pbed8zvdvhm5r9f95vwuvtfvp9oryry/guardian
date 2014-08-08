package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class TntBlock extends Block {
    public static final BooleanProperty EXPLODE = BooleanProperty.of("explode");

    public TntBlock() {
        super(Material.TNT);
        this.setDefaultState(this.stateDefinition.any().set(EXPLODE, false));
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        super.onAdded(var1, var2, var3);
        if (var1.hasNeighborSignal(var2)) {
            this.onBroken(var1, var2, var3.set(EXPLODE, true));
            var1.removeBlock(var2);
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (var1.hasNeighborSignal(var2)) {
            this.onBroken(var1, var2, var3.set(EXPLODE, true));
            var1.removeBlock(var2);
        }
    }

    @Override
    public void onExploded(World var1, BlockPos var2, Explosion var3) {
        if (!var1.isClient) {
            PrimedTntEntity var4 = new PrimedTntEntity(var1, var2.getX() + 0.5F, var2.getY() + 0.5F, var2.getZ() + 0.5F, var3.getSource());
            var4.fuseTimer = var1.random.nextInt(var4.fuseTimer / 4) + var4.fuseTimer / 8;
            var1.addEntity(var4);
        }
    }

    @Override
    public void onBroken(World var1, BlockPos var2, BlockState var3) {
        this.ignite(var1, var2, var3, null);
    }

    public void ignite(World var1, BlockPos var2, BlockState var3, LivingEntity var4) {
        if (!var1.isClient) {
            if ((Boolean)var3.get(EXPLODE)) {
                PrimedTntEntity var5 = new PrimedTntEntity(var1, var2.getX() + 0.5F, var2.getY() + 0.5F, var2.getZ() + 0.5F, var4);
                var1.addEntity(var5);
                var1.playSound(var5, "game.tnt.primed", 1.0F, 1.0F);
            }
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var4.getItemInHand() != null) {
            Item var9 = var4.getItemInHand().getItem();
            if (var9 == Items.FLINT_AND_STEEL || var9 == Items.FIRE_CHARGE) {
                this.ignite(var1, var2, var3.set(EXPLODE, true), var4);
                var1.removeBlock(var2);
                if (var9 == Items.FLINT_AND_STEEL) {
                    var4.getItemInHand().takeDamageAndBreak(1, var4);
                } else if (!var4.abilities.creativeMode) {
                    var4.getItemInHand().size--;
                }

                return true;
            }
        }

        return super.use(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        if (!var1.isClient && var4 instanceof ArrowEntity) {
            ArrowEntity var5 = (ArrowEntity)var4;
            if (var5.isOnFire()) {
                this.ignite(var1, var2, var1.getBlockState(var2).set(EXPLODE, true), var5.shooter instanceof LivingEntity ? (LivingEntity)var5.shooter : null);
                var1.removeBlock(var2);
            }
        }
    }

    @Override
    public boolean shouldDropItemsOnExplosion(Explosion var1) {
        return false;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(EXPLODE, (var1 & 1) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return var1.get(EXPLODE) ? 1 : 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, EXPLODE);
    }
}

