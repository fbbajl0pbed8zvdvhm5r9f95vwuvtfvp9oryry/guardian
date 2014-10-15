package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2558;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class SpongeBlock extends Block {
    public static final BooleanProperty WET = BooleanProperty.of("wet");

    protected SpongeBlock() {
        super(Material.SPONGE);
        this.setDefaultState(this.stateManager.getDefaultState().with(WET, false));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public String getTranslatedName() {
        return CommonI18n.translate(this.getTranslationKey() + ".dry.name");
    }

    @Override
    public int getMeta(BlockState var1) {
        return var1.get(WET) ? 1 : 0;
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        this.attemptAbsorbWater(var1, var2, var3);
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        this.attemptAbsorbWater(var1, var2, var3);
        super.neighborUpdate(var1, var2, var3, var4);
    }

    protected void attemptAbsorbWater(World var1, BlockPos var2, BlockState var3) {
        if (!(Boolean)var3.get(WET) && this.absorbWater(var1, var2)) {
            var1.setBlockState(var2, var3.with(WET, true), 2);
            var1.syncGlobalEvent(2001, var2, Block.getIdByBlock(Blocks.WATER));
        }
    }

    private boolean absorbWater(World var1, BlockPos var2) {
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
                    var1.setBlockState(var13, Blocks.AIR.getDefaultState(), 2);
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
            var1.updateNeighborsAlways(var15, Blocks.AIR);
        }

        return var5 > 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(WET, (var1 & 1) == 1);
    }

    @Override
    public int getData(BlockState var1) {
        return var1.get(WET) ? 1 : 0;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, WET);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if ((Boolean)var3.get(WET)) {
            Direction var5 = Direction.random(var4);
            if (var5 != Direction.UP && !World.isOpaque(var1, var2.offset(var5))) {
                double var6 = var2.getX();
                double var8 = var2.getY();
                double var10 = var2.getZ();
                if (var5 == Direction.DOWN) {
                    var8 -= 0.05;
                    var6 += var4.nextDouble();
                    var10 += var4.nextDouble();
                } else {
                    var8 += var4.nextDouble() * 0.8;
                    if (var5.method_10538() == class_2558.X) {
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

                var1.addParticle(ParticleType.WATER_DRIP, var6, var8, var10, 0.0, 0.0, 0.0);
            }
        }
    }
}

