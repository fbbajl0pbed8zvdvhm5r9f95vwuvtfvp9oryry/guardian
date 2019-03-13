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

public abstract class C_11783614 extends StructurePiece {
    protected final C_63984096 f_80070690;
    protected BlockPos f_37914176;
    private final int f_92228016;
    protected final BlockRotation f_38996438;
    private final List<C_68695494> f_77081851 = Lists.newArrayList();
    private final StructureManager f_67116701;

    public C_11783614(
        C_16447690 c_16447690,
        StructureManager structureManager,
        C_63984096 c_63984096,
        BlockPos blockPos,
        int i,
        BlockRotation blockRotation,
        StructureBox structureBox
    ) {
        super(c_16447690, 0);
        this.f_67116701 = structureManager;
        this.f_80070690 = c_63984096;
        this.f_37914176 = blockPos;
        this.f_92228016 = i;
        this.f_38996438 = blockRotation;
        this.bounds = structureBox;
    }

    public C_11783614(StructureManager structureManager, NbtCompound nbtCompound, C_16447690 c_16447690) {
        super(c_16447690, nbtCompound);
        this.f_67116701 = structureManager;
        this.f_37914176 = new BlockPos(nbtCompound.getInt("PosX"), nbtCompound.getInt("PosY"), nbtCompound.getInt("PosZ"));
        this.f_92228016 = nbtCompound.getInt("ground_level_delta");
        this.f_80070690 = C_70705804.m_66802779(
            new Dynamic<>(NbtOps.INSTANCE, nbtCompound.getCompound("pool_element")), Registry.STRUCTURE_POOL_ELEMENT, "element_type", C_81259507.f_31301275
        );
        this.f_38996438 = BlockRotation.valueOf(nbtCompound.getString("rotation"));
        this.bounds = this.f_80070690.m_66276247(structureManager, this.f_37914176, this.f_38996438);
        NbtList nbtList = nbtCompound.getList("junctions", 10);
        this.f_77081851.clear();
        nbtList.forEach(nbtElement -> this.f_77081851.add(C_68695494.m_87273790(new Dynamic<>(NbtOps.INSTANCE, nbtElement))));
    }

    @Override
    protected void writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("PosX", this.f_37914176.getX());
        nbtCompound.putInt("PosY", this.f_37914176.getY());
        nbtCompound.putInt("PosZ", this.f_37914176.getZ());
        nbtCompound.putInt("ground_level_delta", this.f_92228016);
        nbtCompound.put("pool_element", this.f_80070690.m_00885649(NbtOps.INSTANCE).getValue());
        nbtCompound.putString("rotation", this.f_38996438.name());
        NbtList nbtList = new NbtList();

        for (C_68695494 c_68695494 : this.f_77081851) {
            nbtList.add(c_68695494.m_92610335(NbtOps.INSTANCE).getValue());
        }

        nbtCompound.put("junctions", nbtList);
    }

    @Override
    public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
        return this.f_80070690.m_61149808(this.f_67116701, worldAccess, this.f_37914176, this.f_38996438, structureBox, random);
    }

    @Override
    public void move(int i, int j, int k) {
        super.move(i, j, k);
        this.f_37914176 = this.f_37914176.add(i, j, k);
    }

    @Override
    public BlockRotation m_03338396() {
        return this.f_38996438;
    }

    @Override
    public String toString() {
        return String.format("<%s | %s | %s | %s>", this.getClass().getSimpleName(), this.f_37914176, this.f_38996438, this.f_80070690);
    }

    public C_63984096 m_21767219() {
        return this.f_80070690;
    }

    public BlockPos m_80792917() {
        return this.f_37914176;
    }

    public int m_30064379() {
        return this.f_92228016;
    }

    public void m_78668960(C_68695494 c_68695494) {
        this.f_77081851.add(c_68695494);
    }

    public List<C_68695494> m_83775841() {
        return this.f_77081851;
    }
}

