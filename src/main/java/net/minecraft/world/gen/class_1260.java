package net.minecraft.world.gen;

import java.util.ArrayList;
import java.util.Random;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.class_1278;
import net.minecraft.world.World;

public class class_1260 extends GeneratorConfig {
    public class_1260() {
    }

    public class_1260(World var1, Random var2, int var3, int var4) {
        super(var3, var4);
        class_1278 var5 = new class_1278(var2, (var3 << 4) + 2, (var4 << 4) + 2);
        this.children.add(var5);
        var5.fillOpenings(var5, this.children, var2);
        ArrayList var6 = var5.field_4931;

        while (!var6.isEmpty()) {
            int var7 = var2.nextInt(var6.size());
            StructurePiece var8 = (StructurePiece)var6.remove(var7);
            var8.fillOpenings(var5, this.children, var2);
        }

        this.setBoundingBoxFromChildren();
        this.method_81(var1, var2, 48, 70);
    }
}

