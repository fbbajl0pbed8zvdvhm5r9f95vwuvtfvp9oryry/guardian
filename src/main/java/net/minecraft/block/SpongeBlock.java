package net.minecraft.block;

import com.google.common.collect.Lists;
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
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class SpongeBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("dry", "wet");
    private static final BooleanProperty WET = BooleanProperty.of("wet");

    protected SpongeBlock() {
        super(Material.SPONGE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        return Lists.newArrayList(var1, var1 + "_wet");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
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
        LinkedList var3 = new LinkedList();
        var3.add(new Pair(var2, 0));
        int var4 = 0;

        while (!var3.isEmpty()) {
            Pair var5 = (Pair)var3.poll();
            BlockPos var6 = (BlockPos)var5.getLeft();
            int var7 = (Integer)var5.getRight();

            for (Direction var11 : Direction.values()) {
                BlockPos var12 = var6.offset(var11);
                if (var1.getBlock(var12).getMaterial() == Material.WATER) {
                    var1.removeBlock(var12);
                    var4++;
                    if (var7 < 6) {
                        var3.add(new Pair(var12, var7 + 1));
                    }
                }
            }

            if (var4 > 64) {
                break;
            }
        }

        return var4 > 0;
    }

    public static boolean isWet(int var0) {
        return (var0 & 1) == 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(WET, (var3 & 1) == 1);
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

