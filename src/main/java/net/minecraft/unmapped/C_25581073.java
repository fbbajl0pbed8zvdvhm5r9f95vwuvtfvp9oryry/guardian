package net.minecraft.unmapped;

import net.minecraft.data.structure.SnbtToNbt;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_25581073 implements SnbtToNbt.C_95634190 {
    @Override
    public NbtCompound m_25007563(String string, NbtCompound nbtCompound) {
        return string.startsWith("data/minecraft/structures/") ? m_88023977(m_50345298(nbtCompound)) : nbtCompound;
    }

    private static NbtCompound m_50345298(NbtCompound nbtCompound) {
        if (!nbtCompound.contains("DataVersion", 99)) {
            nbtCompound.putInt("DataVersion", 500);
        }

        return nbtCompound;
    }

    private static NbtCompound m_88023977(NbtCompound nbtCompound) {
        StructureTemplate structureTemplate = new StructureTemplate();
        structureTemplate.readNbt(NbtUtils.fix(DataFixes.getDataFixer(), C_49339849.STRUCTURE, nbtCompound, nbtCompound.getInt("DataVersion")));
        return structureTemplate.writeNbt(new NbtCompound());
    }
}

