package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerEntity__SleepAllowedStatus;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;

public class BedBlock extends HorizontalFacingBlock {
    public static final EnumProperty PART = EnumProperty.of("part", BedBlock__Part.class);
    public static final BooleanProperty OCCUPIED = BooleanProperty.of("occupied");

    public BedBlock() {
        super(Material.WOOL);
        this.setDefaultShape();
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(PART, BedBlock__Part.FOOT).set(OCCUPIED, false);
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        if (var3.get(PART) != BedBlock__Part.HEAD) {
            var2 = var2.offset((Direction)var3.get(FACING));
            var3 = var1.getBlockState(var2);
            if (var3.getBlock() != this) {
                return true;
            }
        }

        if (var1.dimension.hasSpawnPoint() && var1.getBiome(var2) != Biome.HELL) {
            if ((Boolean)var3.get(OCCUPIED)) {
                PlayerEntity var11 = this.getOccupant(var1, var2);
                if (var11 != null) {
                    var4.addMessage(new TranslatableText("tile.bed.occupied"));
                    return true;
                }

                var3 = var3.set(OCCUPIED, false);
                var1.setBlockState(var2, var3, 4);
            }

            PlayerEntity__SleepAllowedStatus var12 = var4.trySleep(var2);
            if (var12 == PlayerEntity__SleepAllowedStatus.OK) {
                var3 = var3.set(OCCUPIED, true);
                var1.setBlockState(var2, var3, 4);
                return true;
            }

            if (var12 == PlayerEntity__SleepAllowedStatus.NOT_POSSIBLE_NOW) {
                var4.addMessage(new TranslatableText("tile.bed.noSleep"));
            } else if (var12 == PlayerEntity__SleepAllowedStatus.NOT_SAFE) {
                var4.addMessage(new TranslatableText("tile.bed.notSafe"));
            }

            return true;
        } else {
            var1.removeBlock(var2);
            BlockPos var9 = var2.offset(((Direction)var3.get(FACING)).getOpposite());
            if (var1.getBlockState(var9).getBlock() == this) {
                var1.removeBlock(var9);
            }

            var1.explode(null, var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, 5.0F, true, true);
            return true;
        }
    }

    private PlayerEntity getOccupant(World var1, BlockPos var2) {
        for (PlayerEntity var4 : var1.players) {
            if (var4.isSleeping() && var4.sleepingPos.equals(var2)) {
                return var4;
            }
        }

        return null;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.setDefaultShape();
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        Direction var5 = (Direction)var3.get(FACING);
        if (var3.get(PART) == BedBlock__Part.HEAD) {
            if (var1.getBlockState(var2.offset(var5.getOpposite())).getBlock() != this) {
                var1.removeBlock(var2);
            }
        } else if (var1.getBlockState(var2.offset(var5)).getBlock() != this) {
            var1.removeBlock(var2);
            if (!var1.isClient) {
                this.dropItems(var1, var2, var3, 0);
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return var1.get(PART) == BedBlock__Part.HEAD ? null : Items.BED;
    }

    private void setDefaultShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5625F, 1.0F);
    }

    public static BlockPos getSpawnPoint(World var0, BlockPos var1, int var2) {
        Direction var3 = (Direction)var0.getBlockState(var1).get(FACING);
        int var4 = var1.getX();
        int var5 = var1.getY();
        int var6 = var1.getZ();

        for (int var7 = 0; var7 <= 1; var7++) {
            int var8 = var4 - var3.getOffsetX() * var7 - 1;
            int var9 = var6 - var3.getOffsetZ() * var7 - 1;
            int var10 = var8 + 2;
            int var11 = var9 + 2;

            for (int var12 = var8; var12 <= var10; var12++) {
                for (int var13 = var9; var13 <= var11; var13++) {
                    BlockPos var14 = new BlockPos(var12, var5, var13);
                    if (isValidSpawnPos(var0, var14)) {
                        if (var2 <= 0) {
                            return var14;
                        }

                        var2--;
                    }
                }
            }
        }

        return null;
    }

    protected static boolean isValidSpawnPos(World var0, BlockPos var1) {
        return World.hasSolidTop(var0, var1.down())
            && !var0.getBlockState(var1).getBlock().getMaterial().isSolid()
            && !var0.getBlockState(var1.up()).getBlock().getMaterial().isSolid();
    }

    @Override
    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        if (var3.get(PART) == BedBlock__Part.FOOT) {
            super.dropItems(var1, var2, var3, var4, 0);
        }
    }

    @Override
    public int getPistonMoveBehavior() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.BED;
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        if (var4.abilities.creativeMode && var3.get(PART) == BedBlock__Part.HEAD) {
            BlockPos var5 = var2.offset(((Direction)var3.get(FACING)).getOpposite());
            if (var1.getBlockState(var5).getBlock() == this) {
                var1.removeBlock(var5);
            }
        }
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        Direction var2 = Direction.byIdHorizontal(var1);
        return (var1 & 8) > 0
            ? this.defaultState().set(PART, BedBlock__Part.HEAD).set(FACING, var2).set(OCCUPIED, (var1 & 4) > 0)
            : this.defaultState().set(PART, BedBlock__Part.FOOT).set(FACING, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        if (var1.get(PART) == BedBlock__Part.FOOT) {
            BlockState var4 = var2.getBlockState(var3.offset((Direction)var1.get(FACING)));
            if (var4.getBlock() == this) {
                var1 = var1.set(OCCUPIED, var4.get(OCCUPIED));
            }
        }

        return var1;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        if (var1.get(PART) == BedBlock__Part.HEAD) {
            var2 |= 8;
            if ((Boolean)var1.get(OCCUPIED)) {
                var2 |= 4;
            }
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, PART, OCCUPIED);
    }
}

