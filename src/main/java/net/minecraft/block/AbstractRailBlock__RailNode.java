package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AbstractRailBlock__RailNode {
    private final World world;
    private final BlockPos pos;
    private final boolean alwaysStraight;
    private final List connections;

    public AbstractRailBlock__RailNode(AbstractRailBlock var1, World var2, BlockPos var3) {
        this.f_43951729 = var1;
        this.connections = Lists.newArrayList();
        this.world = var2;
        this.pos = var3;
        Block var4 = var2.getBlock(var3);
        int var5 = var2.getBlockMetadata(var3);
        if (((AbstractRailBlock)var4).alwaysStraight) {
            this.alwaysStraight = true;
            var5 &= -9;
        } else {
            this.alwaysStraight = false;
        }

        this.updateConnections(var5);
    }

    private void updateConnections(int var1) {
        this.connections.clear();
        if (var1 == 0) {
            this.connections.add(this.pos.north());
            this.connections.add(this.pos.south());
        } else if (var1 == 1) {
            this.connections.add(this.pos.west());
            this.connections.add(this.pos.east());
        } else if (var1 == 2) {
            this.connections.add(this.pos.west());
            this.connections.add(this.pos.east().up());
        } else if (var1 == 3) {
            this.connections.add(this.pos.west().up());
            this.connections.add(this.pos.east());
        } else if (var1 == 4) {
            this.connections.add(this.pos.north().up());
            this.connections.add(this.pos.south());
        } else if (var1 == 5) {
            this.connections.add(this.pos.north());
            this.connections.add(this.pos.south().up());
        } else if (var1 == 6) {
            this.connections.add(this.pos.east());
            this.connections.add(this.pos.south());
        } else if (var1 == 7) {
            this.connections.add(this.pos.west());
            this.connections.add(this.pos.south());
        } else if (var1 == 8) {
            this.connections.add(this.pos.west());
            this.connections.add(this.pos.north());
        } else if (var1 == 9) {
            this.connections.add(this.pos.east());
            this.connections.add(this.pos.north());
        }
    }

    private void removeSoftConnections() {
        for (int var1 = 0; var1 < this.connections.size(); var1++) {
            AbstractRailBlock__RailNode var2 = this.getNeighborRail((BlockPos)this.connections.get(var1));
            if (var2 != null && var2.connectsTo(this)) {
                this.connections.set(var1, var2.pos);
            } else {
                this.connections.remove(var1--);
            }
        }
    }

    private boolean couldConnectTo(BlockPos var1) {
        return AbstractRailBlock.isRail(this.world, var1)
            || AbstractRailBlock.isRail(this.world, var1.up())
            || AbstractRailBlock.isRail(this.world, var1.down());
    }

    private AbstractRailBlock__RailNode getNeighborRail(BlockPos var1) {
        if (AbstractRailBlock.isRail(this.world, var1)) {
            return new AbstractRailBlock__RailNode(this.f_43951729, this.world, var1);
        } else if (AbstractRailBlock.isRail(this.world, var1.up())) {
            return new AbstractRailBlock__RailNode(this.f_43951729, this.world, var1.up());
        } else {
            return AbstractRailBlock.isRail(this.world, var1.down()) ? new AbstractRailBlock__RailNode(this.f_43951729, this.world, var1.down()) : null;
        }
    }

    private boolean connectsTo(AbstractRailBlock__RailNode var1) {
        return this.hasConnection(var1.pos);
    }

    private boolean hasConnection(BlockPos var1) {
        for (int var2 = 0; var2 < this.connections.size(); var2++) {
            BlockPos var3 = (BlockPos)this.connections.get(var2);
            if (var3.getX() == var1.getX() && var3.getZ() == var1.getZ()) {
                return true;
            }
        }

        return false;
    }

    protected int countConnections() {
        int var1 = 0;
        if (this.couldConnectTo(this.pos.north())) {
            var1++;
        }

        if (this.couldConnectTo(this.pos.south())) {
            var1++;
        }

        if (this.couldConnectTo(this.pos.west())) {
            var1++;
        }

        if (this.couldConnectTo(this.pos.east())) {
            var1++;
        }

        return var1;
    }

    private boolean canConnectTo(AbstractRailBlock__RailNode var1) {
        return this.connectsTo(var1) ? true : this.connections.size() != 2;
    }

    private void addConnection(AbstractRailBlock__RailNode var1) {
        this.connections.add(var1.pos);
        BlockPos var2 = this.pos.north();
        BlockPos var3 = this.pos.south();
        BlockPos var4 = this.pos.west();
        BlockPos var5 = this.pos.east();
        boolean var6 = this.hasConnection(var2);
        boolean var7 = this.hasConnection(var3);
        boolean var8 = this.hasConnection(var4);
        boolean var9 = this.hasConnection(var5);
        byte var10 = -1;
        if (var6 || var7) {
            var10 = 0;
        }

        if (var8 || var9) {
            var10 = 1;
        }

        if (!this.alwaysStraight) {
            if (var7 && var9 && !var6 && !var8) {
                var10 = 6;
            }

            if (var7 && var8 && !var6 && !var9) {
                var10 = 7;
            }

            if (var6 && var8 && !var7 && !var9) {
                var10 = 8;
            }

            if (var6 && var9 && !var7 && !var8) {
                var10 = 9;
            }
        }

        if (var10 == 0) {
            if (AbstractRailBlock.isRail(this.world, var2.up())) {
                var10 = 4;
            }

            if (AbstractRailBlock.isRail(this.world, var3.up())) {
                var10 = 5;
            }
        }

        if (var10 == 1) {
            if (AbstractRailBlock.isRail(this.world, var5.up())) {
                var10 = 2;
            }

            if (AbstractRailBlock.isRail(this.world, var4.up())) {
                var10 = 3;
            }
        }

        if (var10 == -1) {
            var10 = 0;
        }

        int var11 = var10;
        if (this.alwaysStraight) {
            var11 = this.world.getBlockMetadata(this.pos) & 8 | var10;
        }

        this.world.setBlockMetadata(this.pos, var11, 3);
    }

    private boolean hasNeighborRail(BlockPos var1) {
        AbstractRailBlock__RailNode var2 = this.getNeighborRail(var1);
        if (var2 == null) {
            return false;
        }

        var2.removeSoftConnections();
        return var2.canConnectTo(this);
    }

    public void updateState(boolean var1, boolean var2) {
        BlockPos var3 = this.pos.north();
        BlockPos var4 = this.pos.south();
        BlockPos var5 = this.pos.west();
        BlockPos var6 = this.pos.east();
        boolean var7 = this.hasNeighborRail(var3);
        boolean var8 = this.hasNeighborRail(var4);
        boolean var9 = this.hasNeighborRail(var5);
        boolean var10 = this.hasNeighborRail(var6);
        byte var11 = -1;
        if ((var7 || var8) && !var9 && !var10) {
            var11 = 0;
        }

        if ((var9 || var10) && !var7 && !var8) {
            var11 = 1;
        }

        if (!this.alwaysStraight) {
            if (var8 && var10 && !var7 && !var9) {
                var11 = 6;
            }

            if (var8 && var9 && !var7 && !var10) {
                var11 = 7;
            }

            if (var7 && var9 && !var8 && !var10) {
                var11 = 8;
            }

            if (var7 && var10 && !var8 && !var9) {
                var11 = 9;
            }
        }

        if (var11 == -1) {
            if (var7 || var8) {
                var11 = 0;
            }

            if (var9 || var10) {
                var11 = 1;
            }

            if (!this.alwaysStraight) {
                if (var1) {
                    if (var8 && var10) {
                        var11 = 6;
                    }

                    if (var9 && var8) {
                        var11 = 7;
                    }

                    if (var10 && var7) {
                        var11 = 9;
                    }

                    if (var7 && var9) {
                        var11 = 8;
                    }
                } else {
                    if (var7 && var9) {
                        var11 = 8;
                    }

                    if (var10 && var7) {
                        var11 = 9;
                    }

                    if (var9 && var8) {
                        var11 = 7;
                    }

                    if (var8 && var10) {
                        var11 = 6;
                    }
                }
            }
        }

        if (var11 == 0) {
            if (AbstractRailBlock.isRail(this.world, var3.up())) {
                var11 = 4;
            }

            if (AbstractRailBlock.isRail(this.world, var4.up())) {
                var11 = 5;
            }
        }

        if (var11 == 1) {
            if (AbstractRailBlock.isRail(this.world, var6.up())) {
                var11 = 2;
            }

            if (AbstractRailBlock.isRail(this.world, var5.up())) {
                var11 = 3;
            }
        }

        if (var11 < 0) {
            var11 = 0;
        }

        this.updateConnections(var11);
        int var12 = var11;
        if (this.alwaysStraight) {
            var12 = this.world.getBlockMetadata(this.pos) & 8 | var11;
        }

        if (var2 || this.world.getBlockMetadata(this.pos) != var12) {
            this.world.setBlockMetadata(this.pos, var12, 3);

            for (int var13 = 0; var13 < this.connections.size(); var13++) {
                AbstractRailBlock__RailNode var14 = this.getNeighborRail((BlockPos)this.connections.get(var13));
                if (var14 != null) {
                    var14.removeSoftConnections();
                    if (var14.canConnectTo(this)) {
                        var14.addConnection(this);
                    }
                }
            }
        }
    }
}

