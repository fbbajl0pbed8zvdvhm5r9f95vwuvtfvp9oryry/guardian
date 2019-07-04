package net.minecraft.unmapped;

import net.minecraft.data.structure.SnbtToNbt;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_9515196 implements SnbtToNbt.C_5724941 {
    @Override
    public NbtCompound m_6632966(String string, NbtCompound nbtCompound) {
        return string.startsWith("data/minecraft/structures/") ? m_6255621(m_0043212(nbtCompound)) : nbtCompound;
    }

    private static NbtCompound m_0043212(NbtCompound nbtCompound) {
        if (!nbtCompound.contains("DataVersion", 99)) {
            nbtCompound.putInt("DataVersion", 500);
        }

        return nbtCompound;
    }

    private static NbtCompound m_6255621(NbtCompound nbtCompound) {
        StructureTemplate structureTemplate = new StructureTemplate();
        structureTemplate.readNbt(NbtUtils.fix(DataFixes.getDataFixer(), C_2536913.f_9621534, nbtCompound, nbtCompound.getInt("DataVersion")));
        return structureTemplate.writeNbt(new NbtCompound());
    }
}

