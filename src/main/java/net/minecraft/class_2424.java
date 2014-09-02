package net.minecraft;

import java.util.EnumSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.world.BuiltChunk;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
class class_2424 {
    final BuiltChunk field_10830;
    final Direction field_10831;
    final Set field_10832;
    final int field_10833;

    private class_2424(WorldRenderer var1, BuiltChunk var2, Direction var3, int var4) {
        this.field_10834 = var1;
        this.field_10832 = EnumSet.noneOf(Direction.class);
        this.field_10830 = var2;
        this.field_10831 = var3;
        this.field_10833 = var4;
    }
}

