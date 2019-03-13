package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.property.StructureBlockMode;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureProcessor;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_12705784 extends C_63984096 {
    protected final Identifier f_07842949;
    protected final ImmutableList<StructureProcessor> f_73075243;

    @Deprecated
    public C_12705784(String string, List<StructureProcessor> list) {
        this(string, list, C_79288707.C_47227365.RIGID);
    }

    public C_12705784(String string, List<StructureProcessor> list, C_79288707.C_47227365 c_47227365) {
        super(c_47227365);
        this.f_07842949 = new Identifier(string);
        this.f_73075243 = ImmutableList.copyOf(list);
    }

    @Deprecated
    public C_12705784(String string) {
        this(string, ImmutableList.of());
    }

    public C_12705784(Dynamic<?> dynamic) {
        super(dynamic);
        this.f_07842949 = new Identifier(dynamic.get("location").asString(""));
        this.f_73075243 = ImmutableList.copyOf(
            dynamic.get("processors")
                .asList(dynamicx -> C_70705804.m_66802779(dynamicx, Registry.STRUCTURE_PROCESSOR, "processor_type", C_21732297.f_40589825))
        );
    }

    public List<StructureTemplate.StructureBlock> m_17965998(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, boolean bl) {
        StructureTemplate structureTemplate = structureManager.getOrCreate(this.f_07842949);
        List<StructureTemplate.StructureBlock> list = structureTemplate.filterBlocks(
            blockPos, new StructurePlaceSettings().setRotation(blockRotation), Blocks.STRUCTURE_BLOCK, bl
        );
        List<StructureTemplate.StructureBlock> list2 = Lists.newArrayList();

        for (StructureTemplate.StructureBlock structureBlock : list) {
            if (structureBlock.nbt != null) {
                StructureBlockMode structureBlockMode = StructureBlockMode.valueOf(structureBlock.nbt.getString("mode"));
                if (structureBlockMode == StructureBlockMode.DATA) {
                    list2.add(structureBlock);
                }
            }
        }

        return list2;
    }

    @Override
    public List<StructureTemplate.StructureBlock> m_60532257(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random) {
        StructureTemplate structureTemplate = structureManager.getOrCreate(this.f_07842949);
        List<StructureTemplate.StructureBlock> list = structureTemplate.filterBlocks(
            blockPos, new StructurePlaceSettings().setRotation(blockRotation), Blocks.JIGSAW, true
        );
        Collections.shuffle(list, random);
        return list;
    }

    @Override
    public StructureBox m_66276247(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation) {
        StructureTemplate structureTemplate = structureManager.getOrCreate(this.f_07842949);
        return structureTemplate.m_66345204(new StructurePlaceSettings().setRotation(blockRotation), blockPos);
    }

    @Override
    public boolean m_61149808(
        StructureManager structureManager, WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random
    ) {
        StructureTemplate structureTemplate = structureManager.getOrCreate(this.f_07842949);
        StructurePlaceSettings structurePlaceSettings = this.m_22439257(blockRotation, structureBox);
        if (!structureTemplate.place(worldAccess, blockPos, structurePlaceSettings, 18)) {
            return false;
        }

        for (StructureTemplate.StructureBlock structureBlock : StructureTemplate.m_30298255(
            worldAccess, blockPos, structurePlaceSettings, this.m_17965998(structureManager, blockPos, blockRotation, false)
        )) {
            this.m_30512293(worldAccess, structureBlock, blockPos, blockRotation, random, structureBox);
        }

        return true;
    }

    protected StructurePlaceSettings m_22439257(BlockRotation blockRotation, StructureBox structureBox) {
        StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings();
        structurePlaceSettings.setBox(structureBox);
        structurePlaceSettings.setRotation(blockRotation);
        structurePlaceSettings.setKeepLiquids(true);
        structurePlaceSettings.setIgnoreEntities(false);
        structurePlaceSettings.m_70285938(C_53712645.f_50724789);
        structurePlaceSettings.m_70285938(C_95901371.f_92798144);
        this.f_73075243.forEach(structurePlaceSettings::m_70285938);
        this.m_16441734().m_50260950().forEach(structurePlaceSettings::m_70285938);
        return structurePlaceSettings;
    }

    @Override
    public C_83888515 m_88585108() {
        return C_83888515.f_40111254;
    }

    @Override
    public <T> Dynamic<T> m_35565132(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("location"),
                    dynamicOps.createString(this.f_07842949.toString()),
                    dynamicOps.createString("processors"),
                    dynamicOps.createList(this.f_73075243.stream().map(structureProcessor -> structureProcessor.m_24490983(dynamicOps).getValue()))
                )
            )
        );
    }

    @Override
    public String toString() {
        return "Single[" + this.f_07842949 + "]";
    }
}

