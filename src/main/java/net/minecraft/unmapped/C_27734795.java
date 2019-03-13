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

public class C_27734795 extends C_63984096 {
    private final C_62232938<?> f_55672445;
    private final NbtCompound f_46979592;

    @Deprecated
    public C_27734795(C_62232938<?> c_62232938) {
        this(c_62232938, C_79288707.C_47227365.RIGID);
    }

    public C_27734795(C_62232938<?> c_62232938, C_79288707.C_47227365 c_47227365) {
        super(c_47227365);
        this.f_55672445 = c_62232938;
        this.f_46979592 = this.m_55041854();
    }

    public <T> C_27734795(Dynamic<T> dynamic) {
        super(dynamic);
        this.f_55672445 = C_62232938.m_87897846(dynamic.get("feature").orElseEmptyMap());
        this.f_46979592 = this.m_55041854();
    }

    public NbtCompound m_55041854() {
        NbtCompound nbtCompound = new NbtCompound();
        nbtCompound.putString("target_pool", "minecraft:empty");
        nbtCompound.putString("attachement_type", "minecraft:bottom");
        nbtCompound.putString("final_state", "minecraft:air");
        return nbtCompound;
    }

    public BlockPos m_49703991(StructureManager structureManager, BlockRotation blockRotation) {
        return BlockPos.ORIGIN;
    }

    @Override
    public List<StructureTemplate.StructureBlock> m_60532257(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random) {
        List<StructureTemplate.StructureBlock> list = Lists.newArrayList();
        list.add(new StructureTemplate.StructureBlock(blockPos, Blocks.JIGSAW.defaultState().set(JigsawBlock.FACING, Direction.DOWN), this.f_46979592));
        return list;
    }

    @Override
    public StructureBox m_66276247(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation) {
        BlockPos blockPos2 = this.m_49703991(structureManager, blockRotation);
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
    public boolean m_61149808(
        StructureManager structureManager, WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random
    ) {
        AbstractChunkGenerator<?> abstractChunkGenerator = worldAccess.getChunkSource().getGenerator();
        return this.f_55672445.m_81244591(worldAccess, (AbstractChunkGenerator<? extends BaseChunkGeneratorSettings>)abstractChunkGenerator, random, blockPos);
    }

    @Override
    public <T> Dynamic<T> m_35565132(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("feature"), this.f_55672445.m_45611155(dynamicOps).getValue()))
        );
    }

    @Override
    public C_83888515 m_88585108() {
        return C_83888515.f_85062386;
    }

    @Override
    public String toString() {
        return "Feature[" + Registry.FEATURE.getKey(this.f_55672445.f_72759072) + "]";
    }
}

