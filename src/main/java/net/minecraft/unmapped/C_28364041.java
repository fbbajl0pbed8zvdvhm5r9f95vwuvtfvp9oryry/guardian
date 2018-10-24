package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.world.BlockView;
import net.minecraft.world.gen.structure.StructureStart;

public interface C_28364041 extends BlockView {
    @Nullable
    StructureStart getStructureStart(String string);

    void setStructureStart(String string, StructureStart structureStart);

    LongSet getStructureReferences(String string);

    void addStructureReference(String string, long l);

    Map<String, LongSet> getStructureReferences();

    void setStructureReferences(Map<String, LongSet> map);
}

