package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.structure.class_1256;
import net.minecraft.world.World;

public class MineshaftGeneratorConfig extends GeneratorConfig {
    public MineshaftGeneratorConfig() {
    }

    public MineshaftGeneratorConfig(World var1, Random var2, int var3, int var4) {
        super(var3, var4);
        class_1256 var5 = new class_1256(0, var2, (var3 << 4) + 2, (var4 << 4) + 2);
        this.children.add(var5);
        var5.fillOpenings(var5, this.children, var2);
        this.setBoundingBoxFromChildren();
        this.method_80(var1, var2, 10);
    }
}

