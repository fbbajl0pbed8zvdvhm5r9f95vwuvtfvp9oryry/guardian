package net.minecraft.world.gen;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.Random;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.world.World;

public abstract class GeneratorConfig {
    protected LinkedList children = new LinkedList();
    protected BlockBox boundingBox;

    protected GeneratorConfig() {
    }

    public BlockBox getBoundingBox() {
        return this.boundingBox;
    }

    public LinkedList getChildren() {
        return this.children;
    }

    public void generateStructure(World var1, Random var2, BlockBox var3) {
        Iterator var4 = this.children.iterator();

        while (var4.hasNext()) {
            StructurePiece var5 = (StructurePiece)var4.next();
            if (var5.getBoundingBox().intersects(var3) && !var5.generate(var1, var2, var3)) {
                var4.remove();
            }
        }
    }

    protected void setBoundingBoxFromChildren() {
        this.boundingBox = BlockBox.empty();

        for (StructurePiece var2 : this.children) {
            this.boundingBox.encompass(var2.getBoundingBox());
        }
    }

    protected void method_80(World var1, Random var2, int var3) {
        int var4 = 63 - var3;
        int var5 = this.boundingBox.getBlockCountY() + 1;
        if (var5 < var4) {
            var5 += var2.nextInt(var4 - var5);
        }

        int var6 = var5 - this.boundingBox.maxY;
        this.boundingBox.move(0, var6, 0);

        for (StructurePiece var8 : this.children) {
            var8.getBoundingBox().move(0, var6, 0);
        }
    }

    protected void method_81(World var1, Random var2, int var3, int var4) {
        int var5 = var4 - var3 + 1 - this.boundingBox.getBlockCountY();
        int var6 = 1;
        if (var5 > 1) {
            var6 = var3 + var2.nextInt(var5);
        } else {
            var6 = var3;
        }

        int var7 = var6 - this.boundingBox.minY;
        this.boundingBox.move(0, var7, 0);

        for (StructurePiece var9 : this.children) {
            var9.getBoundingBox().move(0, var7, 0);
        }
    }

    public boolean isValid() {
        return true;
    }
}

