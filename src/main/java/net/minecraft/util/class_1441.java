package net.minecraft.util;

import net.minecraft.entity.PortalTeleporter;
import net.minecraft.util.math.BlockPos;

public class class_1441 extends BlockPos {
    public long field_5474;

    public class_1441(PortalTeleporter var1, int var2, int var3, int var4, long var5) {
        super(var2, var3, var4);
        this.portalTeleporter = var1;
        this.field_5474 = var5;
    }
}

