package net.minecraft.data.structures;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class StructureUpdater implements SnbtToNbt.Filter {
    private static final Logger LOGGER = LogManager.getLogger();

    @Override
    public CompoundTag apply(String structureLocationPath, CompoundTag tag) {
        return structureLocationPath.startsWith("data/minecraft/structures/") ? updateStructure(structureLocationPath, patchVersion(tag)) : tag;
    }

    private static CompoundTag patchVersion(CompoundTag tag) {
        if (!tag.contains("DataVersion", 99)) {
            tag.putInt("DataVersion", 500);
        }

        return tag;
    }

    private static CompoundTag updateStructure(String structureLocationPath, CompoundTag tag) {
        StructureTemplate structureTemplate = new StructureTemplate();
        int i = tag.getInt("DataVersion");
        int j = 2532;
        if (i < 2532) {
            LOGGER.warn("SNBT Too old, do not forget to update: " + i + " < " + 2532 + ": " + structureLocationPath);
        }

        CompoundTag compoundTag = NbtUtils.update(DataFixers.getDataFixer(), DataFixTypes.STRUCTURE, tag, i);
        structureTemplate.load(compoundTag);
        return structureTemplate.save(new CompoundTag());
    }
}

