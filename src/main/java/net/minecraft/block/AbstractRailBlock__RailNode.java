package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;

public class AbstractRailBlock__RailNode {
    private final World world;
    private final BlockPos pos;
    private final AbstractRailBlock block;
    private BlockState state;
    private final boolean alwaysStraight;
    private final List connections;

    public AbstractRailBlock__RailNode(AbstractRailBlock var1, World var2, BlockPos var3, BlockState var4) {
        this.f_43951729 = var1;
        this.connections = Lists.newArrayList();
        this.world = var2;
        this.pos = var3;
        this.state = var4;
        this.block = (AbstractRailBlock)var4.getBlock();
        AbstractRailBlock__Shape var5 = (AbstractRailBlock__Shape)var4.get(var1.getShapeProperty());
        this.alwaysStraight = this.block.alwaysStraight;
        this.updateConnections(var5);
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    private void updateConnections(AbstractRailBlock__Shape var1) {
        this.connections.clear();
        switch (var1) {
            case NORTH_SOUTH:
                this.connections.add(this.pos.north());
                this.connections.add(this.pos.south());
                break;
            case EAST_WEST:
                this.connections.add(this.pos.west());
                this.connections.add(this.pos.east());
                break;
            case ASCENDING_EAST:
                this.connections.add(this.pos.west());
                this.connections.add(this.pos.east().up());
                break;
            case ASCENDING_WEST:
                this.connections.add(this.pos.west().up());
                this.connections.add(this.pos.east());
                break;
            case ASCENDING_NORTH:
                this.connections.add(this.pos.north().up());
                this.connections.add(this.pos.south());
                break;
            case ASCENDING_SOUTH:
                this.connections.add(this.pos.north());
                this.connections.add(this.pos.south().up());
                break;
            case SOUTH_EAST:
                this.connections.add(this.pos.east());
                this.connections.add(this.pos.south());
                break;
            case SOUTH_WEST:
                this.connections.add(this.pos.west());
                this.connections.add(this.pos.south());
                break;
            case NORTH_WEST:
                this.connections.add(this.pos.west());
                this.connections.add(this.pos.north());
                break;
            case NORTH_EAST:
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
        BlockPos var2 = var1;
        BlockState var3 = this.world.getBlockState(var2);
        if (AbstractRailBlock.isRail(var3)) {
            return new AbstractRailBlock__RailNode(this.f_43951729, this.world, var2, var3);
        }

        var2 = var1.up();
        var3 = this.world.getBlockState(var2);
        if (AbstractRailBlock.isRail(var3)) {
            return new AbstractRailBlock__RailNode(this.f_43951729, this.world, var2, var3);
        }

        var2 = var1.down();
        var3 = this.world.getBlockState(var2);
        return AbstractRailBlock.isRail(var3) ? new AbstractRailBlock__RailNode(this.f_43951729, this.world, var2, var3) : null;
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

        for (Direction var5 : Direction__Plane.HORIZONTAL.get()) {
            if (this.couldConnectTo(this.pos.offset(var5))) {
                var1++;
            }
        }

        return var1;
    }

    private boolean canConnectTo(AbstractRailBlock__RailNode var1) {
        return this.connectsTo(var1) || this.connections.size() != 2;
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
        AbstractRailBlock__Shape var10 = null;
        if (var6 || var7) {
            var10 = AbstractRailBlock__Shape.NORTH_SOUTH;
        }

        if (var8 || var9) {
            var10 = AbstractRailBlock__Shape.EAST_WEST;
        }

        if (!this.alwaysStraight) {
            if (var7 && var9 && !var6 && !var8) {
                var10 = AbstractRailBlock__Shape.SOUTH_EAST;
            }

            if (var7 && var8 && !var6 && !var9) {
                var10 = AbstractRailBlock__Shape.SOUTH_WEST;
            }

            if (var6 && var8 && !var7 && !var9) {
                var10 = AbstractRailBlock__Shape.NORTH_WEST;
            }

            if (var6 && var9 && !var7 && !var8) {
                var10 = AbstractRailBlock__Shape.NORTH_EAST;
            }
        }

        if (var10 == AbstractRailBlock__Shape.NORTH_SOUTH) {
            if (AbstractRailBlock.isRail(this.world, var2.up())) {
                var10 = AbstractRailBlock__Shape.ASCENDING_NORTH;
            }

            if (AbstractRailBlock.isRail(this.world, var3.up())) {
                var10 = AbstractRailBlock__Shape.ASCENDING_SOUTH;
            }
        }

        if (var10 == AbstractRailBlock__Shape.EAST_WEST) {
            if (AbstractRailBlock.isRail(this.world, var5.up())) {
                var10 = AbstractRailBlock__Shape.ASCENDING_EAST;
            }

            if (AbstractRailBlock.isRail(this.world, var4.up())) {
                var10 = AbstractRailBlock__Shape.ASCENDING_WEST;
            }
        }

        if (var10 == null) {
            var10 = AbstractRailBlock__Shape.NORTH_SOUTH;
        }

        this.state = this.state.set(this.block.getShapeProperty(), var10);
        this.world.setBlockState(this.pos, this.state, 3);
    }

    private boolean hasNeighborRail(BlockPos var1) {
        AbstractRailBlock__RailNode var2 = this.getNeighborRail(var1);
        if (var2 == null) {
            return false;
        }

        var2.removeSoftConnections();
        return var2.canConnectTo(this);
    }

    public AbstractRailBlock__RailNode updateState(boolean var1, boolean var2) {
        BlockPos var3 = this.pos.north();
        BlockPos var4 = this.pos.south();
        BlockPos var5 = this.pos.west();
        BlockPos var6 = this.pos.east();
        boolean var7 = this.hasNeighborRail(var3);
        boolean var8 = this.hasNeighborRail(var4);
        boolean var9 = this.hasNeighborRail(var5);
        boolean var10 = this.hasNeighborRail(var6);
        AbstractRailBlock__Shape var11 = null;
        if ((var7 || var8) && !var9 && !var10) {
            var11 = AbstractRailBlock__Shape.NORTH_SOUTH;
        }

        if ((var9 || var10) && !var7 && !var8) {
            var11 = AbstractRailBlock__Shape.EAST_WEST;
        }

        if (!this.alwaysStraight) {
            if (var8 && var10 && !var7 && !var9) {
                var11 = AbstractRailBlock__Shape.SOUTH_EAST;
            }

            if (var8 && var9 && !var7 && !var10) {
                var11 = AbstractRailBlock__Shape.SOUTH_WEST;
            }

            if (var7 && var9 && !var8 && !var10) {
                var11 = AbstractRailBlock__Shape.NORTH_WEST;
            }

            if (var7 && var10 && !var8 && !var9) {
                var11 = AbstractRailBlock__Shape.NORTH_EAST;
            }
        }

        if (var11 == null) {
            if (var7 || var8) {
                var11 = AbstractRailBlock__Shape.NORTH_SOUTH;
            }

            if (var9 || var10) {
                var11 = AbstractRailBlock__Shape.EAST_WEST;
            }

            if (!this.alwaysStraight) {
                if (var1) {
                    if (var8 && var10) {
                        var11 = AbstractRailBlock__Shape.SOUTH_EAST;
                    }

                    if (var9 && var8) {
                        var11 = AbstractRailBlock__Shape.SOUTH_WEST;
                    }

                    if (var10 && var7) {
                        var11 = AbstractRailBlock__Shape.NORTH_EAST;
                    }

                    if (var7 && var9) {
                        var11 = AbstractRailBlock__Shape.NORTH_WEST;
                    }
                } else {
                    if (var7 && var9) {
                        var11 = AbstractRailBlock__Shape.NORTH_WEST;
                    }

                    if (var10 && var7) {
                        var11 = AbstractRailBlock__Shape.NORTH_EAST;
                    }

                    if (var9 && var8) {
                        var11 = AbstractRailBlock__Shape.SOUTH_WEST;
                    }

                    if (var8 && var10) {
                        var11 = AbstractRailBlock__Shape.SOUTH_EAST;
                    }
                }
            }
        }

        if (var11 == AbstractRailBlock__Shape.NORTH_SOUTH) {
            if (AbstractRailBlock.isRail(this.world, var3.up())) {
                var11 = AbstractRailBlock__Shape.ASCENDING_NORTH;
            }

            if (AbstractRailBlock.isRail(this.world, var4.up())) {
                var11 = AbstractRailBlock__Shape.ASCENDING_SOUTH;
            }
        }

        if (var11 == AbstractRailBlock__Shape.EAST_WEST) {
            if (AbstractRailBlock.isRail(this.world, var6.up())) {
                var11 = AbstractRailBlock__Shape.ASCENDING_EAST;
            }

            if (AbstractRailBlock.isRail(this.world, var5.up())) {
                var11 = AbstractRailBlock__Shape.ASCENDING_WEST;
            }
        }

        if (var11 == null) {
            var11 = AbstractRailBlock__Shape.NORTH_SOUTH;
        }

        this.updateConnections(var11);
        this.state = this.state.set(this.block.getShapeProperty(), var11);
        if (var2 || !this.world.getBlockState(this.pos).equals(this.state)) {
            this.world.setBlockState(this.pos, this.state, 3);

            for (int var12 = 0; var12 < this.connections.size(); var12++) {
                AbstractRailBlock__RailNode var13 = this.getNeighborRail((BlockPos)this.connections.get(var12));
                if (var13 != null) {
                    var13.removeSoftConnections();
                    if (var13.canConnectTo(this)) {
                        var13.addConnection(this);
                    }
                }
            }
        }

        return this;
    }

    public BlockState getState() {
        return this.state;
    }
}

