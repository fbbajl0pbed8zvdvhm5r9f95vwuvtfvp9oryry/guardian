package net.minecraft.unmapped;

import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureTemplate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class C_5182797 implements C_3694724 {
    private static final Logger f_1287735 = LogManager.getLogger();
    private C_6553606.C_2272876 f_9285572 = C_6553606.C_2272876.f_0822411;

    public void m_3544658(
        WorldAccess worldAccess,
        StructureTemplate.StructureBlock structureBlock,
        BlockPos blockPos,
        BlockRotation blockRotation,
        Random random,
        StructureBox structureBox
    ) {
    }

    @Override
    public C_3694724 m_6074327(C_6553606.C_2272876 c_2272876) {
        this.f_9285572 = c_2272876;
        return this;
    }

    @Override
    public C_6553606.C_2272876 m_9779435() {
        return this.f_9285572;
    }
}

