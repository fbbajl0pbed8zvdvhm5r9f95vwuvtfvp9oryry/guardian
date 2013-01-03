package net.minecraft.block;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

class AbstractRailBlock__RailNode {
    private World world;
    private int x;
    private int y;
    private int z;
    private final boolean alwaysStraight;
    private List connections;

    public AbstractRailBlock__RailNode(AbstractRailBlock var1, World var2, int var3, int var4, int var5) {
        this.f_43951729 = var1;
        this.connections = new ArrayList();
        this.world = var2;
        this.x = var3;
        this.y = var4;
        this.z = var5;
        int var6 = var2.getBlock(var3, var4, var5);
        int var7 = var2.getBlockMetadata(var3, var4, var5);
        if (AbstractRailBlock.m_05047278((AbstractRailBlock)Block.BY_ID[var6])) {
            this.alwaysStraight = true;
            var7 &= -9;
        } else {
            this.alwaysStraight = false;
        }

        this.updateConnections(var7);
    }

    private void updateConnections(int var1) {
        this.connections.clear();
        if (var1 == 0) {
            this.connections.add(new BlockPos(this.x, this.y, this.z - 1));
            this.connections.add(new BlockPos(this.x, this.y, this.z + 1));
        } else if (var1 == 1) {
            this.connections.add(new BlockPos(this.x - 1, this.y, this.z));
            this.connections.add(new BlockPos(this.x + 1, this.y, this.z));
        } else if (var1 == 2) {
            this.connections.add(new BlockPos(this.x - 1, this.y, this.z));
            this.connections.add(new BlockPos(this.x + 1, this.y + 1, this.z));
        } else if (var1 == 3) {
            this.connections.add(new BlockPos(this.x - 1, this.y + 1, this.z));
            this.connections.add(new BlockPos(this.x + 1, this.y, this.z));
        } else if (var1 == 4) {
            this.connections.add(new BlockPos(this.x, this.y + 1, this.z - 1));
            this.connections.add(new BlockPos(this.x, this.y, this.z + 1));
        } else if (var1 == 5) {
            this.connections.add(new BlockPos(this.x, this.y, this.z - 1));
            this.connections.add(new BlockPos(this.x, this.y + 1, this.z + 1));
        } else if (var1 == 6) {
            this.connections.add(new BlockPos(this.x + 1, this.y, this.z));
            this.connections.add(new BlockPos(this.x, this.y, this.z + 1));
        } else if (var1 == 7) {
            this.connections.add(new BlockPos(this.x - 1, this.y, this.z));
            this.connections.add(new BlockPos(this.x, this.y, this.z + 1));
        } else if (var1 == 8) {
            this.connections.add(new BlockPos(this.x - 1, this.y, this.z));
            this.connections.add(new BlockPos(this.x, this.y, this.z - 1));
        } else if (var1 == 9) {
            this.connections.add(new BlockPos(this.x + 1, this.y, this.z));
            this.connections.add(new BlockPos(this.x, this.y, this.z - 1));
        }
    }

    private void removeSoftConnections() {
        for (int var1 = 0; var1 < this.connections.size(); var1++) {
            AbstractRailBlock__RailNode var2 = this.getNeighborRail((BlockPos)this.connections.get(var1));
            if (var2 != null && var2.connectsTo(this)) {
                this.connections.set(var1, new BlockPos(var2.x, var2.y, var2.z));
            } else {
                this.connections.remove(var1--);
            }
        }
    }

    private boolean couldConnectTo(int var1, int var2, int var3) {
        if (AbstractRailBlock.isRail(this.world, var1, var2, var3)) {
            return true;
        } else {
            return AbstractRailBlock.isRail(this.world, var1, var2 + 1, var3) ? true : AbstractRailBlock.isRail(this.world, var1, var2 - 1, var3);
        }
    }

    private AbstractRailBlock__RailNode getNeighborRail(BlockPos var1) {
        if (AbstractRailBlock.isRail(this.world, var1.x, var1.y, var1.z)) {
            return new AbstractRailBlock__RailNode(this.f_43951729, this.world, var1.x, var1.y, var1.z);
        } else if (AbstractRailBlock.isRail(this.world, var1.x, var1.y + 1, var1.z)) {
            return new AbstractRailBlock__RailNode(this.f_43951729, this.world, var1.x, var1.y + 1, var1.z);
        } else {
            return AbstractRailBlock.isRail(this.world, var1.x, var1.y - 1, var1.z)
                ? new AbstractRailBlock__RailNode(this.f_43951729, this.world, var1.x, var1.y - 1, var1.z)
                : null;
        }
    }

    private boolean connectsTo(AbstractRailBlock__RailNode var1) {
        for (int var2 = 0; var2 < this.connections.size(); var2++) {
            BlockPos var3 = (BlockPos)this.connections.get(var2);
            if (var3.x == var1.x && var3.z == var1.z) {
                return true;
            }
        }

        return false;
    }

    private boolean hasConnection(int var1, int var2, int var3) {
        for (int var4 = 0; var4 < this.connections.size(); var4++) {
            BlockPos var5 = (BlockPos)this.connections.get(var4);
            if (var5.x == var1 && var5.z == var3) {
                return true;
            }
        }

        return false;
    }

    private int countConnections() {
        int var1 = 0;
        if (this.couldConnectTo(this.x, this.y, this.z - 1)) {
            var1++;
        }

        if (this.couldConnectTo(this.x, this.y, this.z + 1)) {
            var1++;
        }

        if (this.couldConnectTo(this.x - 1, this.y, this.z)) {
            var1++;
        }

        if (this.couldConnectTo(this.x + 1, this.y, this.z)) {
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
        this.connections.add(new BlockPos(var1.x, var1.y, var1.z));
        boolean var2 = this.hasConnection(this.x, this.y, this.z - 1);
        boolean var3 = this.hasConnection(this.x, this.y, this.z + 1);
        boolean var4 = this.hasConnection(this.x - 1, this.y, this.z);
        boolean var5 = this.hasConnection(this.x + 1, this.y, this.z);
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
            if (AbstractRailBlock.isRail(this.world, this.x, this.y + 1, this.z - 1)) {
                var6 = 4;
            }

            if (AbstractRailBlock.isRail(this.world, this.x, this.y + 1, this.z + 1)) {
                var6 = 5;
            }
        }

        if (var6 == 1) {
            if (AbstractRailBlock.isRail(this.world, this.x + 1, this.y + 1, this.z)) {
                var6 = 2;
            }

            if (AbstractRailBlock.isRail(this.world, this.x - 1, this.y + 1, this.z)) {
                var6 = 3;
            }
        }

        if (var6 < 0) {
            var6 = 0;
        }

        int var7 = var6;
        if (this.alwaysStraight) {
            var7 = this.world.getBlockMetadata(this.x, this.y, this.z) & 8 | var6;
        }

        this.world.setBlockMetadata(this.x, this.y, this.z, var7, 3);
    }

    private boolean hasNeighborRail(int var1, int var2, int var3) {
        AbstractRailBlock__RailNode var4 = this.getNeighborRail(new BlockPos(var1, var2, var3));
        if (var4 == null) {
            return false;
        }

        var4.removeSoftConnections();
        return var4.canConnectTo(this);
    }

    public void updateState(boolean var1, boolean var2) {
        boolean var3 = this.hasNeighborRail(this.x, this.y, this.z - 1);
        boolean var4 = this.hasNeighborRail(this.x, this.y, this.z + 1);
        boolean var5 = this.hasNeighborRail(this.x - 1, this.y, this.z);
        boolean var6 = this.hasNeighborRail(this.x + 1, this.y, this.z);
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
            if (AbstractRailBlock.isRail(this.world, this.x, this.y + 1, this.z - 1)) {
                var7 = 4;
            }

            if (AbstractRailBlock.isRail(this.world, this.x, this.y + 1, this.z + 1)) {
                var7 = 5;
            }
        }

        if (var7 == 1) {
            if (AbstractRailBlock.isRail(this.world, this.x + 1, this.y + 1, this.z)) {
                var7 = 2;
            }

            if (AbstractRailBlock.isRail(this.world, this.x - 1, this.y + 1, this.z)) {
                var7 = 3;
            }
        }

        if (var7 < 0) {
            var7 = 0;
        }

        this.updateConnections(var7);
        int var8 = var7;
        if (this.alwaysStraight) {
            var8 = this.world.getBlockMetadata(this.x, this.y, this.z) & 8 | var7;
        }

        if (var2 || this.world.getBlockMetadata(this.x, this.y, this.z) != var8) {
            this.world.setBlockMetadata(this.x, this.y, this.z, var8, 3);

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

