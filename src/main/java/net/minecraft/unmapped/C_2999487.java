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

public class C_2999487 extends C_5182797 {
    public static final Identifier f_3563361 = new Identifier("feature_pool_element");
    private final C_3152949<?> f_5087922;
    private final NbtCompound f_4669078;

    public C_2999487(C_3152949<?> c_3152949) {
        this.f_5087922 = c_3152949;
        this.f_4669078 = new NbtCompound();
        this.f_4669078.putString("target_pool", "minecraft:empty");
        this.f_4669078.putString("attachement_type", "minecraft:bottom");
        this.f_4669078.putString("final_state", "minecraft:air");
        this.f_4669078.putString("uuid", UUID.randomUUID().toString());
    }

    public BlockPos m_0153161(StructureManager structureManager, BlockRotation blockRotation) {
        return new BlockPos(0, 0, 0);
    }

    @Override
    public List<StructureTemplate.StructureBlock> m_3037341(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random) {
        ArrayList<StructureTemplate.StructureBlock> arrayList = Lists.newArrayList();
        arrayList.add(new StructureTemplate.StructureBlock(blockPos, Blocks.JIGSAW.defaultState().set(JigsawBlock.FACING, Direction.DOWN), this.f_4669078));
        return arrayList;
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
    public boolean m_1463148(WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random) {
        AbstractChunkGenerator<?> abstractChunkGenerator = worldAccess.getChunkSource().getGenerator();
        return this.f_5087922.m_4136252(worldAccess, (AbstractChunkGenerator<? extends BaseChunkGeneratorSettings>)abstractChunkGenerator, random, blockPos);
    }

    @Override
    public <T> Dynamic<T> m_8115780(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("feature"), this.f_5087922.m_4772523(dynamicOps).getValue()))
        );
    }

    public static <T> C_3694724 m_0116070(Dynamic<T> dynamic) {
        C_3152949<?> c_3152949 = C_3152949.m_3680612(dynamic.get("feature").orElseGet(dynamic::emptyMap));
        return new C_2999487(c_3152949);
    }

    @Override
    public Identifier m_8816793() {
        return f_3563361;
    }
}

