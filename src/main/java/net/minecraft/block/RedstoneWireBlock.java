package net.minecraft.block;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RedstoneWireBlock extends Block {
    private boolean shouldSignal = true;
    private Set<BlockPos> neighborsToUpdate = new HashSet<>();
    @Environment(EnvType.CLIENT)
    private Sprite crossSprite;
    @Environment(EnvType.CLIENT)
    private Sprite lineSprite;
    @Environment(EnvType.CLIENT)
    private Sprite crossOverlaySprite;
    @Environment(EnvType.CLIENT)
    private Sprite lineOverlaySprite;

    public RedstoneWireBlock(int var1) {
        super(var1, Material.DECORATION);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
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
        ArrayList var5 = new ArrayList<>(this.neighborsToUpdate);
        this.neighborsToUpdate.clear();

        for (int var6 = 0; var6 < var5.size(); var6++) {
            BlockPos var7 = (BlockPos)var5.get(var6);
            var1.updateNeighbors(var7.x, var7.y, var7.z, this.id);
        }
    }

    private void doUpdatePower(World var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        int var8 = var1.getBlockMetadata(var2, var3, var4);
        int var9 = 0;
        var9 = this.getHighestWirePower(var1, var5, var6, var7, var9);
        this.shouldSignal = false;
        int var10 = var1.getNeighborSignal(var2, var3, var4);
        this.shouldSignal = true;
        if (var10 > 0 && var10 > var9 - 1) {
            var9 = var10;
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
            var1.setBlockMetadata(var2, var3, var4, var9, 2);
            int var19 = var9;
            if (var19 > 0) {
                var19--;
            }

            for (int var20 = 0; var20 < 4; var20++) {
                int var21 = var2;
                int var14 = var4;
                int var15 = var3 - 1;
                if (var20 == 0) {
                    var21--;
                }

                if (var20 == 1) {
                    var21++;
                }

                if (var20 == 2) {
                    var14--;
                }

                if (var20 == 3) {
                    var14++;
                }

                if (var1.isSolidBlock(var21, var3, var14)) {
                    var15 += 2;
                }

                int var16 = 0;
                var16 = this.getHighestWirePower(var1, var21, var3, var14, -1);
                if (var16 >= 0 && var16 != var19) {
                    this.doUpdatePower(var1, var21, var3, var14, var2, var3, var4);
                }

                var16 = this.getHighestWirePower(var1, var21, var15, var14, -1);
                if (var16 >= 0 && var16 != var19) {
                    this.doUpdatePower(var1, var21, var15, var14, var2, var3, var4);
                }
            }

            this.neighborsToUpdate.add(new BlockPos(var2, var3, var4));
            this.neighborsToUpdate.add(new BlockPos(var2 - 1, var3, var4));
            this.neighborsToUpdate.add(new BlockPos(var2 + 1, var3, var4));
            this.neighborsToUpdate.add(new BlockPos(var2, var3 - 1, var4));
            this.neighborsToUpdate.add(new BlockPos(var2, var3 + 1, var4));
            this.neighborsToUpdate.add(new BlockPos(var2, var3, var4 - 1));
            this.neighborsToUpdate.add(new BlockPos(var2, var3, var4 + 1));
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
                var1.removeBlock(var2, var3, var4);
            }

            super.neighborChanged(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Item.REDSTONE.id;
    }

    @Override
    public int getDirectSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return !this.shouldSignal ? 0 : this.getSignal(var1, var2, var3, var4, var5);
    }

    @Override
    public int getSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        if (!this.shouldSignal) {
            return 0;
        }

        int var6 = var1.getBlockMetadata(var2, var3, var4);
        if (var6 == 0) {
            return 0;
        }

        if (var5 == 1) {
            return var6;
        }

        boolean var7 = connectsTo(var1, var2 - 1, var3, var4, 1) || !var1.isSolidBlock(var2 - 1, var3, var4) && connectsTo(var1, var2 - 1, var3 - 1, var4, -1);
        boolean var8 = connectsTo(var1, var2 + 1, var3, var4, 3) || !var1.isSolidBlock(var2 + 1, var3, var4) && connectsTo(var1, var2 + 1, var3 - 1, var4, -1);
        boolean var9 = connectsTo(var1, var2, var3, var4 - 1, 2) || !var1.isSolidBlock(var2, var3, var4 - 1) && connectsTo(var1, var2, var3 - 1, var4 - 1, -1);
        boolean var10 = connectsTo(var1, var2, var3, var4 + 1, 0) || !var1.isSolidBlock(var2, var3, var4 + 1) && connectsTo(var1, var2, var3 - 1, var4 + 1, -1);
        if (!var1.isSolidBlock(var2, var3 + 1, var4)) {
            if (var1.isSolidBlock(var2 - 1, var3, var4) && connectsTo(var1, var2 - 1, var3 + 1, var4, -1)) {
                var7 = true;
            }

            if (var1.isSolidBlock(var2 + 1, var3, var4) && connectsTo(var1, var2 + 1, var3 + 1, var4, -1)) {
                var8 = true;
            }

            if (var1.isSolidBlock(var2, var3, var4 - 1) && connectsTo(var1, var2, var3 + 1, var4 - 1, -1)) {
                var9 = true;
            }

            if (var1.isSolidBlock(var2, var3, var4 + 1) && connectsTo(var1, var2, var3 + 1, var4 + 1, -1)) {
                var10 = true;
            }
        }

        if (!var9 && !var8 && !var7 && !var10 && var5 >= 2 && var5 <= 5) {
            return var6;
        } else if (var5 == 2 && var9 && !var7 && !var8) {
            return var6;
        } else if (var5 == 3 && var10 && !var7 && !var8) {
            return var6;
        } else if (var5 == 4 && var7 && !var9 && !var10) {
            return var6;
        } else {
            return var5 == 5 && var8 && !var9 && !var10 ? var6 : 0;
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
        }

        if (var5 == 0) {
            return false;
        }

        if (!Block.REPEATER.isSameDiode(var5)) {
            return Block.BY_ID[var5].isSignalSource() && var4 != -1;
        }

        int var6 = var0.getBlockMetadata(var1, var2, var3);
        return var4 == (var6 & 3) || var4 == Facings.OPPOSITE[var6 & 3];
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

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.crossSprite = var1.registerSprite("redstoneDust_cross");
        this.lineSprite = var1.registerSprite("redstoneDust_line");
        this.crossOverlaySprite = var1.registerSprite("redstoneDust_cross_overlay");
        this.lineOverlaySprite = var1.registerSprite("redstoneDust_line_overlay");
        this.sprite = this.crossSprite;
    }

    @Environment(EnvType.CLIENT)
    public static Sprite getSprite(String var0) {
        if (var0 == "redstoneDust_cross") {
            return Block.REDSTONE_WIRE.crossSprite;
        } else if (var0 == "redstoneDust_line") {
            return Block.REDSTONE_WIRE.lineSprite;
        } else if (var0 == "redstoneDust_cross_overlay") {
            return Block.REDSTONE_WIRE.crossOverlaySprite;
        } else {
            return var0 == "redstoneDust_line_overlay" ? Block.REDSTONE_WIRE.lineOverlaySprite : null;
        }
    }
}

