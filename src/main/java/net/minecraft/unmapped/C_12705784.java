package net.minecraft.unmapped;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.property.StructureBlockMode;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureManager;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureProcessor;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_12705784 extends C_92240005 {
    public static final Identifier f_96824520 = new Identifier("single_pool_element");
    protected final Identifier f_07842949;
    protected final ImmutableList<StructureProcessor> f_73075243;

    public C_12705784(String string, ImmutableList<StructureProcessor> immutableList) {
        this.f_07842949 = new Identifier(string);
        this.f_73075243 = immutableList;
    }

    public C_12705784(String string) {
        this(string, ImmutableList.of());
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
    public boolean m_61149808(WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random) {
        StructureManager structureManager = worldAccess.getStorage().getStructureManager();
        StructureTemplate structureTemplate = structureManager.getOrCreate(this.f_07842949);
        StructurePlaceSettings structurePlaceSettings = this.m_22439257(blockRotation, structureBox);
        if (!structureTemplate.place(worldAccess, blockPos, structurePlaceSettings, 18)) {
            return false;
        }

        for (StructureTemplate.StructureBlock structureBlock : StructureTemplate.m_30298255(
            worldAccess, blockPos, structurePlaceSettings, this.m_17965998(structureManager, blockPos, blockRotation, false)
        )) {
            this.m_44288338(worldAccess, structureBlock, blockPos, blockRotation, random, structureBox);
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
        structurePlaceSettings.m_70285938(new C_95901371());
        this.f_73075243.forEach(structurePlaceSettings::m_70285938);
        this.m_16441734().m_50260950().forEach(structurePlaceSettings::m_70285938);
        return structurePlaceSettings;
    }

    @Override
    public Identifier m_01367857() {
        return f_96824520;
    }

    @Override
    public <T> Dynamic<T> m_35565132(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("location"),
                    dynamicOps.createString(this.f_07842949.toString()),
                    dynamicOps.createString("projection"),
                    dynamicOps.createString(this.m_16441734().m_44738987()),
                    dynamicOps.createString("processors"),
                    dynamicOps.createList(
                        this.f_73075243
                            .stream()
                            .map(
                                structureProcessor -> {
                                    T object = structureProcessor.m_07504851(dynamicOps).getValue();
                                    return dynamicOps.mergeInto(
                                        object, dynamicOps.createString("processor_type"), dynamicOps.createString(structureProcessor.m_20390895().toString())
                                    );
                                }
                            )
                    )
                )
            )
        );
    }

    public static <T> C_12705784 m_62908842(Dynamic<T> dynamic) {
        ImmutableList<StructureProcessor> immutableList = dynamic.get("processors")
            .flatMap(Dynamic::getStream)
            .orElse(Stream.empty())
            .map(C_07513939::m_21215787)
            .collect(ImmutableList.toImmutableList());
        C_12705784 c_12705784 = new C_12705784(dynamic.getString("location"), immutableList);
        c_12705784.m_59702951(C_79288707.C_47227365.m_40613316(dynamic.getString("projection")));
        return c_12705784;
    }
}

