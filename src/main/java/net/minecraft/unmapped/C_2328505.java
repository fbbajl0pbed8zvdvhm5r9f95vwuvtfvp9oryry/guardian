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

public class C_2328505 extends C_5182797 {
    public static final Identifier f_6561730 = new Identifier("single_pool_element");
    protected final Identifier f_6438712;
    protected final ImmutableList<StructureProcessor> f_7975652;

    public C_2328505(String string, ImmutableList<StructureProcessor> immutableList) {
        this.f_6438712 = new Identifier(string);
        this.f_7975652 = immutableList;
    }

    public C_2328505(String string) {
        this(string, ImmutableList.of());
    }

    public List<StructureTemplate.StructureBlock> m_1577643(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, boolean bl) {
        StructureTemplate structureTemplate = structureManager.getOrCreate(this.f_6438712);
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
    public List<StructureTemplate.StructureBlock> m_3037341(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation, Random random) {
        StructureTemplate structureTemplate = structureManager.getOrCreate(this.f_6438712);
        List<StructureTemplate.StructureBlock> list = structureTemplate.filterBlocks(
            blockPos, new StructurePlaceSettings().setRotation(blockRotation), Blocks.JIGSAW, true
        );
        Collections.shuffle(list, random);
        return list;
    }

    @Override
    public StructureBox m_6175559(StructureManager structureManager, BlockPos blockPos, BlockRotation blockRotation) {
        StructureTemplate structureTemplate = structureManager.getOrCreate(this.f_6438712);
        return structureTemplate.m_8139708(new StructurePlaceSettings().setRotation(blockRotation), blockPos);
    }

    @Override
    public boolean m_1463148(WorldAccess worldAccess, BlockPos blockPos, BlockRotation blockRotation, StructureBox structureBox, Random random) {
        StructureManager structureManager = worldAccess.getStorage().getStructureManager();
        StructureTemplate structureTemplate = structureManager.getOrCreate(this.f_6438712);
        StructurePlaceSettings structurePlaceSettings = this.m_2764612(blockRotation, structureBox);
        if (!structureTemplate.place(worldAccess, blockPos, structurePlaceSettings, 18)) {
            return false;
        }

        for (StructureTemplate.StructureBlock structureBlock : StructureTemplate.m_7610966(
            worldAccess, blockPos, structurePlaceSettings, this.m_1577643(structureManager, blockPos, blockRotation, false)
        )) {
            this.m_3544658(worldAccess, structureBlock, blockPos, blockRotation, random, structureBox);
        }

        return true;
    }

    protected StructurePlaceSettings m_2764612(BlockRotation blockRotation, StructureBox structureBox) {
        StructurePlaceSettings structurePlaceSettings = new StructurePlaceSettings();
        structurePlaceSettings.setBox(structureBox);
        structurePlaceSettings.setRotation(blockRotation);
        structurePlaceSettings.setKeepLiquids(true);
        structurePlaceSettings.setIgnoreEntities(false);
        structurePlaceSettings.m_7252936(C_5922123.f_6656145);
        structurePlaceSettings.m_7252936(new C_7692294());
        this.f_7975652.forEach(structurePlaceSettings::m_7252936);
        this.m_9779435().m_9485483().forEach(structurePlaceSettings::m_7252936);
        return structurePlaceSettings;
    }

    @Override
    public Identifier m_8816793() {
        return f_6561730;
    }

    @Override
    public <T> Dynamic<T> m_8115780(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("location"),
                    dynamicOps.createString(this.f_6438712.toString()),
                    dynamicOps.createString("projection"),
                    dynamicOps.createString(this.m_9779435().m_4152710()),
                    dynamicOps.createString("processors"),
                    dynamicOps.createList(
                        this.f_7975652
                            .stream()
                            .map(
                                structureProcessor -> {
                                    T object = structureProcessor.m_9690836(dynamicOps).getValue();
                                    return dynamicOps.mergeInto(
                                        object, dynamicOps.createString("processor_type"), dynamicOps.createString(structureProcessor.m_8707162().toString())
                                    );
                                }
                            )
                    )
                )
            )
        );
    }

    public static <T> C_2328505 m_7573704(Dynamic<T> dynamic) {
        ImmutableList<StructureProcessor> immutableList = dynamic.get("processors")
            .flatMap(Dynamic::getStream)
            .orElse(Stream.empty())
            .map(C_8307205::m_4083903)
            .collect(ImmutableList.toImmutableList());
        C_2328505 c_2328505 = new C_2328505(dynamic.getString("location"), immutableList);
        c_2328505.m_6074327(C_6553606.C_2272876.m_3308986(dynamic.getString("projection")));
        return c_2328505;
    }
}

