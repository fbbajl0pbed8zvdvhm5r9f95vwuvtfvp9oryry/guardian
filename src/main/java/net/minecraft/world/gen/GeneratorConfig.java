package net.minecraft.world.gen;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.Random;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePieceManager;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;

public abstract class GeneratorConfig {
    protected LinkedList children = new LinkedList();
    protected BlockBox boundingBox;
    private int chunkX;
    private int chunkZ;

    public GeneratorConfig() {
    }

    public GeneratorConfig(int var1, int var2) {
        this.chunkX = var1;
        this.chunkZ = var2;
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

    public NbtCompound toNbt(int var1, int var2) {
        NbtCompound var3 = new NbtCompound();
        var3.putString("id", StructurePieceManager.getId(this));
        var3.putInt("ChunkX", var1);
        var3.putInt("ChunkZ", var2);
        var3.put("BB", this.boundingBox.toNbt());
        NbtList var4 = new NbtList();

        for (StructurePiece var6 : this.children) {
            var4.add(var6.toNbt());
        }

        var3.put("Children", var4);
        this.serialize(var3);
        return var3;
    }

    public void serialize(NbtCompound var1) {
    }

    public void fromNbt(World var1, NbtCompound var2) {
        this.chunkX = var2.getInt("ChunkX");
        this.chunkZ = var2.getInt("ChunkZ");
        if (var2.contains("BB")) {
            this.boundingBox = new BlockBox(var2.getIntArray("BB"));
        }

        NbtList var3 = var2.getList("Children", 10);

        for (int var4 = 0; var4 < var3.size(); var4++) {
            this.children.add(StructurePieceManager.getStructurePieceFromNbt(var3.getCompound(var4), var1));
        }

        this.deserialize(var2);
    }

    public void deserialize(NbtCompound var1) {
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

    public boolean method_9277(ChunkPos var1) {
        return true;
    }

    public void method_9278(ChunkPos var1) {
    }

    public int getChunkX() {
        return this.chunkX;
    }

    public int getChunkZ() {
        return this.chunkZ;
    }
}

