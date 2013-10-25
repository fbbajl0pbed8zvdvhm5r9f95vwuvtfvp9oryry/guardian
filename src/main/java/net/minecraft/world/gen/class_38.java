package net.minecraft.world.gen;

import java.util.List;
import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.VillagePieces;
import net.minecraft.structure.class_50;
import net.minecraft.structure.class_54;
import net.minecraft.world.World;

public class class_38 extends GeneratorConfig {
    private boolean field_73;

    public class_38() {
    }

    public class_38(World var1, Random var2, int var3, int var4, int var5) {
        super(var3, var4);
        List var6 = VillagePieces.getPieceData(var2, var5);
        class_50 var7 = new class_50(var1.getBiomeSource(), 0, var2, (var3 << 4) + 2, (var4 << 4) + 2, var6, var5);
        this.children.add(var7);
        var7.fillOpenings(var7, this.children, var2);
        List var8 = var7.field_6247;
        List var9 = var7.field_6246;

        while (!var8.isEmpty() || !var9.isEmpty()) {
            if (var8.isEmpty()) {
                int var10 = var2.nextInt(var9.size());
                StructurePiece var11 = (StructurePiece)var9.remove(var10);
                var11.fillOpenings(var7, this.children, var2);
            } else {
                int var13 = var2.nextInt(var8.size());
                StructurePiece var15 = (StructurePiece)var8.remove(var13);
                var15.fillOpenings(var7, this.children, var2);
            }
        }

        this.setBoundingBoxFromChildren();
        int var14 = 0;

        for (StructurePiece var12 : this.children) {
            if (!(var12 instanceof class_54)) {
                var14++;
            }
        }

        this.field_73 = var14 > 2;
    }

    @Override
    public boolean isValid() {
        return this.field_73;
    }

    @Override
    public void serialize(NbtCompound var1) {
        super.serialize(var1);
        var1.putBoolean("Valid", this.field_73);
    }

    @Override
    public void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        this.field_73 = var1.getBoolean("Valid");
    }
}

