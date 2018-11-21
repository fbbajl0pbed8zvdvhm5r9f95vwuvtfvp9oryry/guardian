package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.JigsawBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_27734795 extends C_92240005 {
    public static final Identifier f_58587853 = new Identifier("feature_pool_element");
    private final C_62232938<?> f_55672445;
    private final NbtCompound f_46979592;

    public C_27734795(C_62232938<?> c_62232938) {
        this.f_55672445 = c_62232938;
        this.f_46979592 = new NbtCompound();
        this.f_46979592.putString("target_pool", "minecraft:empty");
        this.f_46979592.putString("attachement_type", "minecraft:bottom");
        this.f_46979592.putString("final_state", "minecraft:air");
        this.f_46979592.putString("uuid", UUID.randomUUID().toString());
    }

    public BlockPos m_49703991(StructureManager structureManager, BlockRotation blockRotation) {
        return new BlockPos(0, 0, 0);
    }

    @Override
    public List<StructureTemplate.StructureBlock> m_60532257(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random) {
        ArrayList<StructureTemplate.StructureBlock> arrayList = Lists.newArrayList();
        arrayList.add(new StructureTemplate.StructureBlock(blockPos, Blocks.JIGSAW.defaultState().set(JigsawBlock.FACING, Direction.DOWN), this.f_46979592));
        return arrayList;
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
    public boolean m_61149808(WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random) {
        AbstractChunkGenerator<?> abstractChunkGenerator = worldAccess.getChunkSource().getGenerator();
        return this.f_55672445.m_81244591(worldAccess, (AbstractChunkGenerator<? extends BaseChunkGeneratorSettings>)abstractChunkGenerator, random, blockPos);
    }

    @Override
    public <T> Dynamic<T> m_35565132(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("feature"), this.f_55672445.m_45611155(dynamicOps).getValue()))
        );
    }

    public static <T> C_63984096 m_29245937(Dynamic<T> dynamic) {
        C_62232938<?> c_62232938 = C_62232938.m_87897846(dynamic.get("feature").orElseGet(dynamic::emptyMap));
        return new C_27734795(c_62232938);
    }

    @Override
    public Identifier m_01367857() {
        return f_58587853;
    }
}

