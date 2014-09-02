package net.minecraft;

import com.google.common.collect.Sets;
import java.util.Random;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.gen.GeneratorConfig;

public class class_2260 extends GeneratorConfig {
    private Set field_10192 = Sets.newHashSet();
    private boolean field_10193;

    public class_2260() {
    }

    public class_2260(World var1, Random var2, int var3, int var4) {
        super(var3, var4);
        this.method_9241(var1, var2, var3, var4);
    }

    private void method_9241(World var1, Random var2, int var3, int var4) {
        var2.setSeed(var1.getSeed());
        long var5 = var2.nextLong();
        long var7 = var2.nextLong();
        long var9 = var3 * var5;
        long var11 = var4 * var7;
        var2.setSeed(var9 ^ var11 ^ var1.getSeed());
        int var13 = var3 * 16 + 8 - 29;
        int var14 = var4 * 16 + 8 - 29;
        Direction var15 = class_2560.HORIZONTAL.method_10551(var2);
        this.children.add(new class_2269(var2, var13, var14, var15));
        this.setBoundingBoxFromChildren();
        this.field_10193 = true;
    }

    @Override
    public void generateStructure(World var1, Random var2, BlockBox var3) {
        if (!this.field_10193) {
            this.children.clear();
            this.method_9241(var1, var2, this.getChunkX(), this.getChunkZ());
        }

        super.generateStructure(var1, var2, var3);
    }

    @Override
    public boolean method_9277(ChunkPos var1) {
        return this.field_10192.contains(var1) ? false : super.method_9277(var1);
    }

    @Override
    public void method_9278(ChunkPos var1) {
        super.method_9278(var1);
        this.field_10192.add(var1);
    }

    @Override
    public void serialize(NbtCompound var1) {
        super.serialize(var1);
        NbtList var2 = new NbtList();

        for (ChunkPos var4 : this.field_10192) {
            NbtCompound var5 = new NbtCompound();
            var5.putInt("X", var4.x);
            var5.putInt("Z", var4.z);
            var2.add(var5);
        }

        var1.put("Processed", var2);
    }

    @Override
    public void deserialize(NbtCompound var1) {
        super.deserialize(var1);
        if (var1.contains("Processed", 9)) {
            NbtList var2 = var1.getList("Processed", 10);

            for (int var3 = 0; var3 < var2.size(); var3++) {
                NbtCompound var4 = var2.getCompound(var3);
                this.field_10192.add(new ChunkPos(var4.getInt("X"), var4.getInt("Z")));
            }
        }
    }
}

