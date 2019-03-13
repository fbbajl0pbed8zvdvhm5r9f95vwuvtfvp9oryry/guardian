package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.StructurePiece;
import net.minecraft.world.gen.structure.template.StructureManager;

public abstract class C_5110042 extends StructurePiece {
    protected final C_3694724 f_0436317;
    protected BlockPos f_7751522;
    private final int f_1504184;
    protected final BlockRotation f_2203899;
    private final List<C_6425454> f_3056413 = Lists.newArrayList();
    private final StructureManager f_3044585;

    public C_5110042(
        C_5169260 c_5169260,
        StructureManager structureManager,
        C_3694724 c_3694724,
        BlockPos blockPos,
        int i,
        BlockRotation blockRotation,
        StructureBox structureBox
    ) {
        super(c_5169260, 0);
        this.f_3044585 = structureManager;
        this.f_0436317 = c_3694724;
        this.f_7751522 = blockPos;
        this.f_1504184 = i;
        this.f_2203899 = blockRotation;
        this.bounds = structureBox;
    }

    public C_5110042(StructureManager structureManager, NbtCompound nbtCompound, C_5169260 c_5169260) {
        super(c_5169260, nbtCompound);
        this.f_3044585 = structureManager;
        this.f_7751522 = new BlockPos(nbtCompound.getInt("PosX"), nbtCompound.getInt("PosY"), nbtCompound.getInt("PosZ"));
        this.f_1504184 = nbtCompound.getInt("ground_level_delta");
        this.f_0436317 = C_6023402.m_4300857(
            new Dynamic<>(NbtOps.INSTANCE, nbtCompound.getCompound("pool_element")), Registry.f_4129840, "element_type", C_2181907.f_7456984
        );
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
        nbtCompound.put("pool_element", this.f_0436317.m_1494537(NbtOps.INSTANCE).getValue());
        nbtCompound.putString("rotation", this.f_2203899.name());
        NbtList nbtList = new NbtList();

        for (C_6425454 c_6425454 : this.f_3056413) {
            nbtList.add(c_6425454.m_8225857(NbtOps.INSTANCE).getValue());
        }

        nbtCompound.put("junctions", nbtList);
    }

    @Override
    public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
        return this.f_0436317.m_1463148(this.f_3044585, worldAccess, this.f_7751522, this.f_2203899, structureBox, random);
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
        return String.format("<%s | %s | %s | %s>", this.getClass().getSimpleName(), this.f_7751522, this.f_2203899, this.f_0436317);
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

