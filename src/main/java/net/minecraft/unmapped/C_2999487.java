package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.JigsawBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_2999487 extends C_3694724 {
    private final C_3152949<?> f_5087922;
    private final NbtCompound f_4669078;

    @Deprecated
    public C_2999487(C_3152949<?> c_3152949) {
        this(c_3152949, C_6553606.C_2272876.f_0822411);
    }

    public C_2999487(C_3152949<?> c_3152949, C_6553606.C_2272876 c_2272876) {
        super(c_2272876);
        this.f_5087922 = c_3152949;
        this.f_4669078 = this.m_2429262();
    }

    public <T> C_2999487(Dynamic<T> dynamic) {
        super(dynamic);
        this.f_5087922 = C_3152949.m_3680612(dynamic.get("feature").orElseEmptyMap());
        this.f_4669078 = this.m_2429262();
    }

    public NbtCompound m_2429262() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("target_pool", "minecraft:empty");
        nbtCompound.putString("attachement_type", "minecraft:bottom");
        nbtCompound.putString("final_state", "minecraft:air");
        return nbtCompound;
    }

    public BlockPos m_0153161(StructureManager structureManager, BlockRotation blockRotation) {
        return BlockPos.ORIGIN;
    }

    @Override
    public List<StructureTemplate.StructureBlock> m_3037341(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random) {
        List<StructureTemplate.StructureBlock> list = Lists.newArrayList();
        list.add(new StructureTemplate.StructureBlock(blockPos, Blocks.JIGSAW.defaultState().set(JigsawBlock.FACING, Direction.DOWN), this.f_4669078));
        return list;
    }

    @Override
    public StructureBox m_6175559(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation) {
        BlockPos blockPos2 = this.m_0153161(structureManager, blockRotation);
        return new StructureBox(
            blockPos.getX(),
            blockPos.getY(),
            blockPos.getZ(),
            blockPos.getX() + blockPos2.getX(),
            blockPos.getY() + blockPos2.getY(),
            blockPos.getZ() + blockPos2.getZ()
        );
    }

    @Override
    public boolean m_1463148(
        StructureManager structureManager, WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random
    ) {
        AbstractChunkGenerator<?> abstractChunkGenerator = worldAccess.getChunkSource().getGenerator();
        return this.f_5087922.m_4136252(worldAccess, (AbstractChunkGenerator<? extends BaseChunkGeneratorSettings>)abstractChunkGenerator, random, blockPos);
    }

    @Override
    public <T> Dynamic<T> m_8115780(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("feature"), this.f_5087922.m_4772523(dynamicOps).getValue()))
        );
    }

    @Override
    public C_3914457 m_5490993() {
        return C_3914457.f_2959514;
    }

    @Override
    public String toString() {
        return "Feature[" + Registry.f_3193097.getKey(this.f_5087922.f_9334621) + "]";
    }
}

