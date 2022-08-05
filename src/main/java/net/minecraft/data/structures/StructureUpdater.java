package net.minecraft.data.structures;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.slf4j.Logger;

public class StructureUpdater implements SnbtToNbt.Filter {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public CompoundTag apply(String structureLocationPath, CompoundTag tag) {
        return structureLocationPath.startsWith("data/minecraft/structures/") ? update(structureLocationPath, tag) : tag;
    }

    public static CompoundTag update(String structureLocationPath, CompoundTag tag) {
        return updateStructure(structureLocationPath, patchVersion(tag));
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
        int j = 3075;
        if (i < 3075) {
            LOGGER.warn("SNBT Too old, do not forget to update: {} < {}: {}", i, 3075, structureLocationPath);
        }

        CompoundTag compoundTag = NbtUtils.update(DataFixers.getDataFixer(), DataFixTypes.STRUCTURE, tag, i);
        structureTemplate.load(compoundTag);
        return structureTemplate.save(new CompoundTag());
    }
}

