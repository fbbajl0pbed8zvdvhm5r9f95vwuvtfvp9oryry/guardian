package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.CanSleepEnum;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class BedBlock extends FacingBlock {
    public static final EnumProperty BED_TYPE = EnumProperty.of("part", BedPart.class);
    public static final BooleanProperty OCCUPIED = BooleanProperty.of("occupied");

    public BedBlock() {
        super(Material.WOOL);
        this.setDefaultState(this.stateManager.getDefaultState().with(BED_TYPE, BedPart.FOOT).with(OCCUPIED, false));
        this.setBoundingBox();
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        if (var3.get(BED_TYPE) != BedPart.HEAD) {
            var2 = var2.offset((Direction)var3.get(FACING));
            var3 = var1.getBlockState(var2);
            if (var3.getBlock() != this) {
                return true;
            }
        }

        if (var1.dimension.containsWorldSpawn() && var1.getBiome(var2) != Biome.HELL) {
            if ((Boolean)var3.get(OCCUPIED)) {
                PlayerEntity var11 = this.getPlayer(var1, var2);
                if (var11 != null) {
                    var4.addMessage(new TranslatableText("tile.bed.occupied"));
                    return true;
                }

                var3 = var3.with(OCCUPIED, false);
                var1.setBlockState(var2, var3, 4);
            }

            CanSleepEnum var12 = var4.method_11235(var2);
            if (var12 == CanSleepEnum.OK) {
                var3 = var3.with(OCCUPIED, true);
                var1.setBlockState(var2, var3, 4);
                return true;
            }

            if (var12 == CanSleepEnum.NOT_POSSIBLE_NOW) {
                var4.addMessage(new TranslatableText("tile.bed.noSleep"));
            } else if (var12 == CanSleepEnum.NOT_SAFE) {
                var4.addMessage(new TranslatableText("tile.bed.notSafe"));
            }

            return true;
        } else {
            var1.setAir(var2);
            BlockPos var9 = var2.offset(((Direction)var3.get(FACING)).getOpposite());
            if (var1.getBlockState(var9).getBlock() == this) {
                var1.setAir(var9);
            }

            var1.createExplosion(null, var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, 5.0F, true, true);
            return true;
        }
    }

    private PlayerEntity getPlayer(World var1, BlockPos var2) {
        for (PlayerEntity var4 : var1.playerEntities) {
            if (var4.isSleeping() && var4.pos.equals(var2)) {
                return var4;
            }
        }

        return null;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        this.setBoundingBox();
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        Direction var5 = (Direction)var3.get(FACING);
        if (var3.get(BED_TYPE) == BedPart.HEAD) {
            if (var1.getBlockState(var2.offset(var5.getOpposite())).getBlock() != this) {
                var1.setAir(var2);
            }
        } else if (var1.getBlockState(var2.offset(var5)).getBlock() != this) {
            var1.setAir(var2);
            if (!var1.isClient) {
                this.dropAsItem(var1, var2, var3, 0);
            }
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return var1.get(BED_TYPE) == BedPart.HEAD ? null : Items.BED;
    }

    private void setBoundingBox() {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.5625F, 1.0F);
    }

    public static BlockPos findSpawnablePos(World var0, BlockPos var1, int var2) {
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
                    if (canPlayerSpawnAt(var0, var14)) {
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

    protected static boolean canPlayerSpawnAt(World var0, BlockPos var1) {
        return World.isOpaque(var0, var1.down())
            && !var0.getBlockState(var1).getBlock().getMaterial().isSolid()
            && !var0.getBlockState(var1.up()).getBlock().getMaterial().isSolid();
    }

    @Override
    public void randomDropAsItem(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        if (var3.get(BED_TYPE) == BedPart.FOOT) {
            super.randomDropAsItem(var1, var2, var3, var4, 0);
        }
    }

    @Override
    public int getPistonInteractionType() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.BED;
    }

    @Override
    public void onBreakByPlayer(World var1, BlockPos var2, BlockState var3, PlayerEntity var4) {
        if (var4.abilities.creativeMode && var3.get(BED_TYPE) == BedPart.HEAD) {
            BlockPos var5 = var2.offset(((Direction)var3.get(FACING)).getOpposite());
            if (var1.getBlockState(var5).getBlock() == this) {
                var1.setAir(var5);
            }
        }
    }

    @Override
    public BlockState stateFromData(int var1) {
        Direction var2 = Direction.fromHorizontal(var1);
        return (var1 & 8) > 0
            ? this.getDefaultState().with(BED_TYPE, BedPart.HEAD).with(FACING, var2).with(OCCUPIED, (var1 & 4) > 0)
            : this.getDefaultState().with(BED_TYPE, BedPart.FOOT).with(FACING, var2);
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        if (var1.get(BED_TYPE) == BedPart.FOOT) {
            BlockState var4 = var2.getBlockState(var3.offset((Direction)var1.get(FACING)));
            if (var4.getBlock() == this) {
                var1 = var1.with(OCCUPIED, var4.get(OCCUPIED));
            }
        }

        return var1;
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getHorizontal();
        if (var1.get(BED_TYPE) == BedPart.HEAD) {
            var2 |= 8;
            if ((Boolean)var1.get(OCCUPIED)) {
                var2 |= 4;
            }
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, BED_TYPE, OCCUPIED);
    }
}

