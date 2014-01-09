package net.minecraft.server.world;

import net.minecraft.util.math.BlockPos;

public class PortalForcer__PortalPos extends BlockPos {
    public long lastUseTime;

    public PortalForcer__PortalPos(PortalForcer var1, int var2, int var3, int var4, long var5) {
        super(var2, var3, var4);
        this.portalForcer = var1;
        this.lastUseTime = var5;
    }
}

