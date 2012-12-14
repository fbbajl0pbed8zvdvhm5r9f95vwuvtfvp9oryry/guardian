package net.minecraft.block;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RedstoneWireBlock extends Block {
    private boolean shouldSignal = true;
    private Set neighborsToUpdate = new HashSet();

    public RedstoneWireBlock(int var1, int var2) {
        super(var1, var2, Material.DECORATION);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
    }

    @Override
    public int getSprite(int var1, int var2) {
        return this.sprite;
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 5;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, int var2, int var3, int var4) {
        return 8388608;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return var1.hasSolidTop(var2, var3 - 1, var4) || var1.getBlock(var2, var3 - 1, var4) == Block.GLOWSTONE.id;
    }

    private void updatePower(World var1, int var2, int var3, int var4) {
        this.doUpdatePower(var1, var2, var3, var4, var2, var3, var4);
        ArrayList var5 = new ArrayList(this.neighborsToUpdate);
        this.neighborsToUpdate.clear();

        for (int var6 = 0; var6 < var5.size(); var6++) {
            BlockPos var7 = (BlockPos)var5.get(var6);
            var1.updateNeighbors(var7.x, var7.y, var7.z, this.id);
        }
    }

    private void doUpdatePower(World var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        int var8 = var1.getBlockMetadata(var2, var3, var4);
        int var9 = 0;
        this.shouldSignal = false;
        boolean var10 = var1.hasNeighborSignal(var2, var3, var4);
        this.shouldSignal = true;
        if (var10) {
            var9 = 15;
        } else {
            for (int var11 = 0; var11 < 4; var11++) {
                int var12 = var2;
                int var13 = var4;
                if (var11 == 0) {
                    var12--;
                }

                if (var11 == 1) {
                    var12++;
                }

                if (var11 == 2) {
                    var13--;
                }

                if (var11 == 3) {
                    var13++;
                }

                if (var12 != var5 || var3 != var6 || var13 != var7) {
                    var9 = this.getHighestWirePower(var1, var12, var3, var13, var9);
                }

                if (var1.isSolidBlock(var12, var3, var13) && !var1.isSolidBlock(var2, var3 + 1, var4)) {
                    if (var12 != var5 || var3 + 1 != var6 || var13 != var7) {
                        var9 = this.getHighestWirePower(var1, var12, var3 + 1, var13, var9);
                    }
                } else if (!var1.isSolidBlock(var12, var3, var13) && (var12 != var5 || var3 - 1 != var6 || var13 != var7)) {
                    var9 = this.getHighestWirePower(var1, var12, var3 - 1, var13, var9);
                }
            }

            if (var9 > 0) {
                var9--;
            } else {
                var9 = 0;
            }
        }

        if (var8 != var9) {
            var1.suppressNeighborChangedUpdates = true;
            var1.setBlockMetadata(var2, var3, var4, var9);
            var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
            var1.suppressNeighborChangedUpdates = false;

            for (int var18 = 0; var18 < 4; var18++) {
                int var19 = var2;
                int var20 = var4;
                int var14 = var3 - 1;
                if (var18 == 0) {
                    var19--;
                }

                if (var18 == 1) {
                    var19++;
                }

                if (var18 == 2) {
                    var20--;
                }

                if (var18 == 3) {
                    var20++;
                }

                if (var1.isSolidBlock(var19, var3, var20)) {
                    var14 += 2;
                }

                int var15 = 0;
                var15 = this.getHighestWirePower(var1, var19, var3, var20, -1);
                var9 = var1.getBlockMetadata(var2, var3, var4);
                if (var9 > 0) {
                    var9--;
                }

                if (var15 >= 0 && var15 != var9) {
                    this.doUpdatePower(var1, var19, var3, var20, var2, var3, var4);
                }

                var15 = this.getHighestWirePower(var1, var19, var14, var20, -1);
                var9 = var1.getBlockMetadata(var2, var3, var4);
                if (var9 > 0) {
                    var9--;
                }

                if (var15 >= 0 && var15 != var9) {
                    this.doUpdatePower(var1, var19, var14, var20, var2, var3, var4);
                }
            }

            if (var8 < var9 || var9 == 0) {
                this.neighborsToUpdate.add(new BlockPos(var2, var3, var4));
                this.neighborsToUpdate.add(new BlockPos(var2 - 1, var3, var4));
                this.neighborsToUpdate.add(new BlockPos(var2 + 1, var3, var4));
                this.neighborsToUpdate.add(new BlockPos(var2, var3 - 1, var4));
                this.neighborsToUpdate.add(new BlockPos(var2, var3 + 1, var4));
                this.neighborsToUpdate.add(new BlockPos(var2, var3, var4 - 1));
                this.neighborsToUpdate.add(new BlockPos(var2, var3, var4 + 1));
            }
        }
    }

    private void updateNeighborsOfWire(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2, var3, var4) == this.id) {
            var1.updateNeighbors(var2, var3, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
        }
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        if (!var1.isMultiplayer) {
            this.updatePower(var1, var2, var3, var4);
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            this.updateNeighborsOfWire(var1, var2 - 1, var3, var4);
            this.updateNeighborsOfWire(var1, var2 + 1, var3, var4);
            this.updateNeighborsOfWire(var1, var2, var3, var4 - 1);
            this.updateNeighborsOfWire(var1, var2, var3, var4 + 1);
            if (var1.isSolidBlock(var2 - 1, var3, var4)) {
                this.updateNeighborsOfWire(var1, var2 - 1, var3 + 1, var4);
            } else {
                this.updateNeighborsOfWire(var1, var2 - 1, var3 - 1, var4);
            }

            if (var1.isSolidBlock(var2 + 1, var3, var4)) {
                this.updateNeighborsOfWire(var1, var2 + 1, var3 + 1, var4);
            } else {
                this.updateNeighborsOfWire(var1, var2 + 1, var3 - 1, var4);
            }

            if (var1.isSolidBlock(var2, var3, var4 - 1)) {
                this.updateNeighborsOfWire(var1, var2, var3 + 1, var4 - 1);
            } else {
                this.updateNeighborsOfWire(var1, var2, var3 - 1, var4 - 1);
            }

            if (var1.isSolidBlock(var2, var3, var4 + 1)) {
                this.updateNeighborsOfWire(var1, var2, var3 + 1, var4 + 1);
            } else {
                this.updateNeighborsOfWire(var1, var2, var3 - 1, var4 + 1);
            }
        }
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        super.onRemoved(var1, var2, var3, var4, var5, var6);
        if (!var1.isMultiplayer) {
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            this.updatePower(var1, var2, var3, var4);
            this.updateNeighborsOfWire(var1, var2 - 1, var3, var4);
            this.updateNeighborsOfWire(var1, var2 + 1, var3, var4);
            this.updateNeighborsOfWire(var1, var2, var3, var4 - 1);
            this.updateNeighborsOfWire(var1, var2, var3, var4 + 1);
            if (var1.isSolidBlock(var2 - 1, var3, var4)) {
                this.updateNeighborsOfWire(var1, var2 - 1, var3 + 1, var4);
            } else {
                this.updateNeighborsOfWire(var1, var2 - 1, var3 - 1, var4);
            }

            if (var1.isSolidBlock(var2 + 1, var3, var4)) {
                this.updateNeighborsOfWire(var1, var2 + 1, var3 + 1, var4);
            } else {
                this.updateNeighborsOfWire(var1, var2 + 1, var3 - 1, var4);
            }

            if (var1.isSolidBlock(var2, var3, var4 - 1)) {
                this.updateNeighborsOfWire(var1, var2, var3 + 1, var4 - 1);
            } else {
                this.updateNeighborsOfWire(var1, var2, var3 - 1, var4 - 1);
            }

            if (var1.isSolidBlock(var2, var3, var4 + 1)) {
                this.updateNeighborsOfWire(var1, var2, var3 + 1, var4 + 1);
            } else {
                this.updateNeighborsOfWire(var1, var2, var3 - 1, var4 + 1);
            }
        }
    }

    private int getHighestWirePower(World var1, int var2, int var3, int var4, int var5) {
        if (var1.getBlock(var2, var3, var4) != this.id) {
            return var5;
        }

        int var6 = var1.getBlockMetadata(var2, var3, var4);
        return var6 > var5 ? var6 : var5;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isMultiplayer) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            boolean var7 = this.canBePlaced(var1, var2, var3, var4);
            if (var7) {
                this.updatePower(var1, var2, var3, var4);
            } else {
                this.dropItems(var1, var2, var3, var4, var6, 0);
                var1.setBlock(var2, var3, var4, 0);
            }

            super.neighborChanged(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Item.REDSTONE.id;
    }

    @Override
    public boolean hasDirectSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return !this.shouldSignal ? false : this.hasSignal(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean hasSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        if (!this.shouldSignal) {
            return false;
        }

        if (var1.getBlockMetadata(var2, var3, var4) == 0) {
            return false;
        }

        if (var5 == 1) {
            return true;
        }

        boolean var6 = connectsTo(var1, var2 - 1, var3, var4, 1) || !var1.isSolidBlock(var2 - 1, var3, var4) && connectsTo(var1, var2 - 1, var3 - 1, var4, -1);
        boolean var7 = connectsTo(var1, var2 + 1, var3, var4, 3) || !var1.isSolidBlock(var2 + 1, var3, var4) && connectsTo(var1, var2 + 1, var3 - 1, var4, -1);
        boolean var8 = connectsTo(var1, var2, var3, var4 - 1, 2) || !var1.isSolidBlock(var2, var3, var4 - 1) && connectsTo(var1, var2, var3 - 1, var4 - 1, -1);
        boolean var9 = connectsTo(var1, var2, var3, var4 + 1, 0) || !var1.isSolidBlock(var2, var3, var4 + 1) && connectsTo(var1, var2, var3 - 1, var4 + 1, -1);
        if (!var1.isSolidBlock(var2, var3 + 1, var4)) {
            if (var1.isSolidBlock(var2 - 1, var3, var4) && connectsTo(var1, var2 - 1, var3 + 1, var4, -1)) {
                var6 = true;
            }

            if (var1.isSolidBlock(var2 + 1, var3, var4) && connectsTo(var1, var2 + 1, var3 + 1, var4, -1)) {
                var7 = true;
            }

            if (var1.isSolidBlock(var2, var3, var4 - 1) && connectsTo(var1, var2, var3 + 1, var4 - 1, -1)) {
                var8 = true;
            }

            if (var1.isSolidBlock(var2, var3, var4 + 1) && connectsTo(var1, var2, var3 + 1, var4 + 1, -1)) {
                var9 = true;
            }
        }

        if (!var8 && !var7 && !var6 && !var9 && var5 >= 2 && var5 <= 5) {
            return true;
        } else if (var5 == 2 && var8 && !var6 && !var7) {
            return true;
        } else if (var5 == 3 && var9 && !var6 && !var7) {
            return true;
        } else {
            return var5 == 4 && var6 && !var8 && !var9 ? true : var5 == 5 && var7 && !var8 && !var9;
        }
    }

    @Override
    public boolean isSignalSource() {
        return this.shouldSignal;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        if (var6 > 0) {
            double var7 = var2 + 0.5 + (var5.nextFloat() - 0.5) * 0.2;
            double var9 = var3 + 0.0625F;
            double var11 = var4 + 0.5 + (var5.nextFloat() - 0.5) * 0.2;
            float var13 = var6 / 15.0F;
            float var14 = var13 * 0.6F + 0.4F;
            if (var6 == 0) {
                var14 = 0.0F;
            }

            float var15 = var13 * var13 * 0.7F - 0.5F;
            float var16 = var13 * var13 * 0.6F - 0.7F;
            if (var15 < 0.0F) {
                var15 = 0.0F;
            }

            if (var16 < 0.0F) {
                var16 = 0.0F;
            }

            var1.addParticle("reddust", var7, var9, var11, var14, var15, var16);
        }
    }

    public static boolean shouldConnectTo(WorldView var0, int var1, int var2, int var3, int var4) {
        int var5 = var0.getBlock(var1, var2, var3);
        if (var5 == Block.REDSTONE_WIRE.id) {
            return true;
        } else if (var5 == 0) {
            return false;
        } else if (var5 == Block.REPEATER.id || var5 == Block.POWERED_REPEATER.id) {
            int var6 = var0.getBlockMetadata(var1, var2, var3);
            return var4 == (var6 & 3) || var4 == Facings.OPPOSITE[var6 & 3];
        } else {
            return Block.BY_ID[var5].isSignalSource() && var4 != -1;
        }
    }

    public static boolean connectsTo(WorldView var0, int var1, int var2, int var3, int var4) {
        if (shouldConnectTo(var0, var1, var2, var3, var4)) {
            return true;
        } else {
            int var5 = var0.getBlock(var1, var2, var3);
            if (var5 == Block.POWERED_REPEATER.id) {
                int var6 = var0.getBlockMetadata(var1, var2, var3);
                return var4 == (var6 & 3);
            } else {
                return false;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return Item.REDSTONE.id;
    }
}

