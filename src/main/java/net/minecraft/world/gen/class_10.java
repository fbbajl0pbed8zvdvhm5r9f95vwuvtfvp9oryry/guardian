package net.minecraft.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.structure.StrongholdPieces;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.class_27;
import net.minecraft.world.World;

public class class_10 extends GeneratorConfig {
    public class_10() {
    }

    public class_10(World var1, Random var2, int var3, int var4) {
        super(var3, var4);
        StrongholdPieces.init();
        class_27 var5 = new class_27(0, var2, (var3 << 4) + 2, (var4 << 4) + 2);
        this.children.add(var5);
        var5.fillOpenings(var5, this.children, var2);
        List var6 = var5.field_6235;

        while (!var6.isEmpty()) {
            int var7 = var2.nextInt(var6.size());
            StructurePiece var8 = (StructurePiece)var6.remove(var7);
            var8.fillOpenings(var5, this.children, var2);
        }

        this.setBoundingBoxFromChildren();
        this.method_80(var1, var2, 10);
    }
}

