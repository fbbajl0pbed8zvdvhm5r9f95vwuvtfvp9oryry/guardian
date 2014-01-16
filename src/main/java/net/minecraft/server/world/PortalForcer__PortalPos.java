package net.minecraft.server.world;

import net.minecraft.util.math.BlockPos;

public class PortalForcer__PortalPos extends BlockPos {
    public long lastUseTime;

    public PortalForcer__PortalPos(PortalForcer var1, BlockPos var2, long var3) {
        super(var2.getX(), var2.getY(), var2.getZ());
        this.portalForcer = var1;
        this.lastUseTime = var3;
    }
}

