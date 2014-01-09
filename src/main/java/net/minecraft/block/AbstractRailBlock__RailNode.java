package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AbstractRailBlock__RailNode {
    private World world;
    private BlockPos pos;
    private final boolean alwaysStraight;
    private List connections;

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
        if (AbstractRailBlock.isRail(this.world, var1)) {
            return true;
        } else {
            return AbstractRailBlock.isRail(this.world, var1.up()) ? true : AbstractRailBlock.isRail(this.world, var1.down());
        }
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
        for (int var2 = 0; var2 < this.connections.size(); var2++) {
            BlockPos var3 = (BlockPos)this.connections.get(var2);
            if (var3.getX() == var1.pos.getX() && var3.getZ() == var1.pos.getZ()) {
                return true;
            }
        }

        return false;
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
        if (this.connectsTo(var1)) {
            return true;
        } else if (this.connections.size() == 2) {
            return false;
        } else {
            return this.connections.isEmpty() ? true : true;
        }
    }

    private void addConnection(AbstractRailBlock__RailNode var1) {
        this.connections.add(var1.pos);
        boolean var2 = this.hasConnection(this.pos.north());
        boolean var3 = this.hasConnection(this.pos.south());
        boolean var4 = this.hasConnection(this.pos.west());
        boolean var5 = this.hasConnection(this.pos.east());
        byte var6 = -1;
        if (var2 || var3) {
            var6 = 0;
        }

        if (var4 || var5) {
            var6 = 1;
        }

        if (!this.alwaysStraight) {
            if (var3 && var5 && !var2 && !var4) {
                var6 = 6;
            }

            if (var3 && var4 && !var2 && !var5) {
                var6 = 7;
            }

            if (var2 && var4 && !var3 && !var5) {
                var6 = 8;
            }

            if (var2 && var5 && !var3 && !var4) {
                var6 = 9;
            }
        }

        if (var6 == 0) {
            if (AbstractRailBlock.isRail(this.world, this.pos.north().up())) {
                var6 = 4;
            }

            if (AbstractRailBlock.isRail(this.world, this.pos.south().up())) {
                var6 = 5;
            }
        }

        if (var6 == 1) {
            if (AbstractRailBlock.isRail(this.world, this.pos.east().up())) {
                var6 = 2;
            }

            if (AbstractRailBlock.isRail(this.world, this.pos.west().up())) {
                var6 = 3;
            }
        }

        if (var6 < 0) {
            var6 = 0;
        }

        int var7 = var6;
        if (this.alwaysStraight) {
            var7 = this.world.getBlockMetadata(this.pos) & 8 | var6;
        }

        this.world.setBlockMetadata(this.pos, var7, 3);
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
        boolean var3 = this.hasNeighborRail(this.pos.north());
        boolean var4 = this.hasNeighborRail(this.pos.south());
        boolean var5 = this.hasNeighborRail(this.pos.west());
        boolean var6 = this.hasNeighborRail(this.pos.east());
        byte var7 = -1;
        if ((var3 || var4) && !var5 && !var6) {
            var7 = 0;
        }

        if ((var5 || var6) && !var3 && !var4) {
            var7 = 1;
        }

        if (!this.alwaysStraight) {
            if (var4 && var6 && !var3 && !var5) {
                var7 = 6;
            }

            if (var4 && var5 && !var3 && !var6) {
                var7 = 7;
            }

            if (var3 && var5 && !var4 && !var6) {
                var7 = 8;
            }

            if (var3 && var6 && !var4 && !var5) {
                var7 = 9;
            }
        }

        if (var7 == -1) {
            if (var3 || var4) {
                var7 = 0;
            }

            if (var5 || var6) {
                var7 = 1;
            }

            if (!this.alwaysStraight) {
                if (var1) {
                    if (var4 && var6) {
                        var7 = 6;
                    }

                    if (var5 && var4) {
                        var7 = 7;
                    }

                    if (var6 && var3) {
                        var7 = 9;
                    }

                    if (var3 && var5) {
                        var7 = 8;
                    }
                } else {
                    if (var3 && var5) {
                        var7 = 8;
                    }

                    if (var6 && var3) {
                        var7 = 9;
                    }

                    if (var5 && var4) {
                        var7 = 7;
                    }

                    if (var4 && var6) {
                        var7 = 6;
                    }
                }
            }
        }

        if (var7 == 0) {
            if (AbstractRailBlock.isRail(this.world, this.pos.north().up())) {
                var7 = 4;
            }

            if (AbstractRailBlock.isRail(this.world, this.pos.south().up())) {
                var7 = 5;
            }
        }

        if (var7 == 1) {
            if (AbstractRailBlock.isRail(this.world, this.pos.east().up())) {
                var7 = 2;
            }

            if (AbstractRailBlock.isRail(this.world, this.pos.west().up())) {
                var7 = 3;
            }
        }

        if (var7 < 0) {
            var7 = 0;
        }

        this.updateConnections(var7);
        int var8 = var7;
        if (this.alwaysStraight) {
            var8 = this.world.getBlockMetadata(this.pos) & 8 | var7;
        }

        if (var2 || this.world.getBlockMetadata(this.pos) != var8) {
            this.world.setBlockMetadata(this.pos, var8, 3);

            for (int var9 = 0; var9 < this.connections.size(); var9++) {
                AbstractRailBlock__RailNode var10 = this.getNeighborRail((BlockPos)this.connections.get(var9));
                if (var10 != null) {
                    var10.removeSoftConnections();
                    if (var10.canConnectTo(this)) {
                        var10.addConnection(this);
                    }
                }
            }
        }
    }
}

