package net.minecraft.util;

import net.minecraft.entity.PortalTeleporter;
import net.minecraft.util.math.BlockPos;

public class class_1441 extends BlockPos {
    public long field_5474;

    public class_1441(PortalTeleporter var1, BlockPos var2, long var3) {
        super(var2.getX(), var2.getY(), var2.getZ());
        this.portalTeleporter = var1;
        this.field_5474 = var3;
    }
}

