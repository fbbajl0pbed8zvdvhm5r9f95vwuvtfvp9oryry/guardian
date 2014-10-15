package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.world.World;

public class SpongeBlock extends Block {
    public static final BooleanProperty WET = BooleanProperty.of("wet");

    protected SpongeBlock() {
        super(Material.SPONGE);
        this.setDefaultState(this.stateDefinition.any().set(WET, false));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public String getName() {
        return I18n.translate(this.getTranslationKey() + ".dry.name");
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return var1.get(WET) ? 1 : 0;
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        this.getWet(var1, var2, var3);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        this.getWet(var1, var2, var3);
        super.neighborChanged(var1, var2, var3, var4);
    }

    protected void getWet(World var1, BlockPos var2, BlockState var3) {
        if (!(Boolean)var3.get(WET) && this.removeWater(var1, var2)) {
            var1.setBlockState(var2, var3.set(WET, true), 2);
            var1.doEvent(2001, var2, Block.getId(Blocks.WATER));
        }
    }

    private boolean removeWater(World var1, BlockPos var2) {
        LinkedList var3 = Lists.newLinkedList();
        ArrayList var4 = Lists.newArrayList();
        var3.add(new Pair(var2, 0));
        int var5 = 0;

        while (!var3.isEmpty()) {
            Pair var6 = (Pair)var3.poll();
            BlockPos var7 = (BlockPos)var6.getLeft();
            int var8 = (Integer)var6.getRight();

            for (Direction var12 : Direction.values()) {
                BlockPos var13 = var7.offset(var12);
                if (var1.getBlockState(var13).getBlock().getMaterial() == Material.WATER) {
                    var1.setBlockState(var13, Blocks.AIR.defaultState(), 2);
                    var4.add(var13);
                    var5++;
                    if (var8 < 6) {
                        var3.add(new Pair(var13, var8 + 1));
                    }
                }
            }

            if (var5 > 64) {
                break;
            }
        }

        for (BlockPos var15 : var4) {
            var1.updateNeighbors(var15, Blocks.AIR);
        }

        return var5 > 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(WET, (var1 & 1) == 1);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return var1.get(WET) ? 1 : 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, WET);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if ((Boolean)var3.get(WET)) {
            Direction var5 = Direction.pick(var4);
            if (var5 != Direction.UP && !World.hasSolidTop(var1, var2.offset(var5))) {
                double var6 = var2.getX();
                double var8 = var2.getY();
                double var10 = var2.getZ();
                if (var5 == Direction.DOWN) {
                    var8 -= 0.05;
                    var6 += var4.nextDouble();
                    var10 += var4.nextDouble();
                } else {
                    var8 += var4.nextDouble() * 0.8;
                    if (var5.getAxis() == Direction__Axis.X) {
                        var10 += var4.nextDouble();
                        if (var5 == Direction.EAST) {
                            var6 += 1.1;
                        } else {
                            var6 += 0.05;
                        }
                    } else {
                        var6 += var4.nextDouble();
                        if (var5 == Direction.SOUTH) {
                            var10 += 1.1;
                        } else {
                            var10 += 0.05;
                        }
                    }
                }

                var1.addParticle(ParticleType.DRIP_WATER, var6, var8, var10, 0.0, 0.0, 0.0);
            }
        }
    }
}

