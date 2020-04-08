package net.minecraft;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.block.Block;
import net.minecraft.structure.Structure;

public final class class_3499$class_5162 {
    private final List<Structure.StructureBlockInfo> field_23913;
    private final Map<Block, List<Structure.StructureBlockInfo>> field_23914 = Maps.newHashMap();

    private class_3499$class_5162(List<Structure.StructureBlockInfo> list) {
        this.field_23913 = list;
    }

    public List<Structure.StructureBlockInfo> method_27125() {
        return this.field_23913;
    }

    public List<Structure.StructureBlockInfo> method_27126(Block block) {
        return this.field_23914
            .computeIfAbsent(
                block,
                blockx -> this.field_23913.stream().filter(structureBlockInfo -> structureBlockInfo.state.getBlock() == blockx).collect(Collectors.toList())
            );
    }
}

