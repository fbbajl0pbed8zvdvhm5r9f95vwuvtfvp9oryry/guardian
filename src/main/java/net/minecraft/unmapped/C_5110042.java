package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.StructurePiece;
import net.minecraft.world.gen.structure.template.StructureManager;

public class C_5110042 extends StructurePiece {
    protected C_3694724 f_0436317;
    protected BlockPos f_7751522;
    private int f_1504184;
    protected BlockRotation f_2203899;
    private final List<C_6425454> f_3056413 = Lists.newArrayList();

    public C_5110042(StructureManager structureManager, C_3694724 c_3694724, BlockPos blockPos, int i, BlockRotation blockRotation) {
        super(C_5169260.POOL_ELEMENT, 0);
        this.f_0436317 = c_3694724;
        this.f_7751522 = blockPos;
        this.f_1504184 = i;
        this.f_2203899 = blockRotation;
        this.bounds = c_3694724.m_6175559(structureManager, blockPos, blockRotation);
    }

    public C_5110042(StructureManager structureManager, NbtCompound nbtCompound) {
        super(C_5169260.POOL_ELEMENT, nbtCompound);
        this.f_7751522 = new BlockPos(nbtCompound.getInt("PosX"), nbtCompound.getInt("PosY"), nbtCompound.getInt("PosZ"));
        this.f_1504184 = nbtCompound.getInt("ground_level_delta");
        NbtCompound nbtCompound2 = nbtCompound.getCompound("pool_element");
        this.f_0436317 = C_9319469.m_6293788(new Dynamic<>(NbtOps.INSTANCE, nbtCompound2));
        this.f_2203899 = BlockRotation.valueOf(nbtCompound.getString("rotation"));
        this.bounds = this.f_0436317.m_6175559(structureManager, this.f_7751522, this.f_2203899);
        NbtList nbtList = nbtCompound.getList("junctions", 10);
        this.f_3056413.clear();
        nbtList.forEach(nbtElement -> this.f_3056413.add(C_6425454.m_1664420(new Dynamic<>(NbtOps.INSTANCE, nbtElement))));
    }

    @Override
    protected void writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("PosX", this.f_7751522.getX());
        nbtCompound.putInt("PosY", this.f_7751522.getY());
        nbtCompound.putInt("PosZ", this.f_7751522.getZ());
        nbtCompound.putInt("ground_level_delta", this.f_1504184);
        NbtElement nbtElement = this.f_0436317.m_8115780(NbtOps.INSTANCE).getValue();
        nbtCompound.put(
            "pool_element",
            NbtOps.INSTANCE
                .mergeInto(nbtElement, NbtOps.INSTANCE.createString("element_type"), NbtOps.INSTANCE.createString(this.f_0436317.m_8816793().toString()))
        );
        nbtCompound.putString("rotation", this.f_2203899.name());
        NbtList nbtList = new NbtList();

        for (C_6425454 c_6425454 : this.f_3056413) {
            nbtList.add(c_6425454.m_8225857(NbtOps.INSTANCE).getValue());
        }

        nbtCompound.put("junctions", nbtList);
    }

    @Override
    public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
        return this.f_0436317.m_1463148(worldAccess, this.f_7751522, this.f_2203899, structureBox, random);
    }

    @Override
    public void move(int i, int j, int k) {
        super.move(i, j, k);
        this.f_7751522 = this.f_7751522.add(i, j, k);
    }

    @Override
    public BlockRotation m_1599826() {
        return this.f_2203899;
    }

    @Override
    public String toString() {
        return String.format("<%s | %s | %s>", this.getClass().getSimpleName(), this.f_7751522, this.f_2203899);
    }

    public C_3694724 m_8508731() {
        return this.f_0436317;
    }

    public BlockPos m_5958703() {
        return this.f_7751522;
    }

    public int m_1922508() {
        return this.f_1504184;
    }

    public void m_1536792(C_6425454 c_6425454) {
        this.f_3056413.add(c_6425454);
    }

    public List<C_6425454> m_2092457() {
        return this.f_3056413;
    }
}

