package net.minecraft.world.gen.structure;

import com.google.common.collect.Sets;
import java.util.Random;
import java.util.Set;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;

public class OceanMonumentStructure__Start extends StructureStart {
    private Set placedMonuments = Sets.newHashSet();
    private boolean initialized;

    public OceanMonumentStructure__Start() {
    }

    public OceanMonumentStructure__Start(World var1, Random var2, int var3, int var4) {
        super(var3, var4);
        this.init(var1, var2, var3, var4);
    }

    private void init(World var1, Random var2, int var3, int var4) {
        var2.setSeed(var1.getSeed());
        long var5 = var2.nextLong();
        long var7 = var2.nextLong();
        long var9 = var3 * var5;
        long var11 = var4 * var7;
        var2.setSeed(var9 ^ var11 ^ var1.getSeed());
        int var13 = var3 * 16 + 8 - 29;
        int var14 = var4 * 16 + 8 - 29;
        Direction var15 = Direction__Plane.HORIZONTAL.pick(var2);
        this.pieces.add(new OceanMonumentPieces__OceanMonument(var2, var13, var14, var15));
        this.findBounds();
        this.initialized = true;
    }

    @Override
    public void postProcess(World var1, Random var2, StructureBox var3) {
        if (!this.initialized) {
            this.pieces.clear();
            this.init(var1, var2, this.getChunkX(), this.getChunkZ());
        }

        super.postProcess(var1, var2, var3);
    }

    @Override
    public boolean isValid(ChunkPos var1) {
        return this.placedMonuments.contains(var1) ? false : super.isValid(var1);
    }

    @Override
    public void postPlacement(ChunkPos var1) {
        super.postPlacement(var1);
        this.placedMonuments.add(var1);
    }

    @Override
    public void writeValidityNbt(NbtCompound var1) {
        super.writeValidityNbt(var1);
        NbtList var2 = new NbtList();

        for (ChunkPos var4 : this.placedMonuments) {
            NbtCompound var5 = new NbtCompound();
            var5.putInt("X", var4.x);
            var5.putInt("Z", var4.z);
            var2.addElement(var5);
        }

        var1.put("Processed", var2);
    }

    @Override
    public void readValidityNbt(NbtCompound var1) {
        super.readValidityNbt(var1);
        if (var1.contains("Processed", 9)) {
            NbtList var2 = var1.getList("Processed", 10);

            for (int var3 = 0; var3 < var2.size(); var3++) {
                NbtCompound var4 = var2.getCompound(var3);
                this.placedMonuments.add(new ChunkPos(var4.getInt("X"), var4.getInt("Z")));
            }
        }
    }
}

