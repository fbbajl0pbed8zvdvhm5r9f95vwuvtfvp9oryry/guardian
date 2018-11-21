package net.minecraft.unmapped;

import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.template.StructureTemplate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class C_92240005 implements C_63984096 {
    private static final Logger f_92037171 = LogManager.getLogger();
    private C_79288707.C_47227365 f_45004066 = C_79288707.C_47227365.RIGID;

    public void m_44288338(
        WorldAccess worldAccess,
        StructureTemplate.StructureBlock structureBlock,
        BlockPos blockPos,
        BlockRotation blockRotation,
        Random random,
        StructureBox structureBox
    ) {
    }

    @Override
    public C_63984096 m_59702951(C_79288707.C_47227365 c_47227365) {
        this.f_45004066 = c_47227365;
        return this;
    }

    @Override
    public C_79288707.C_47227365 m_16441734() {
        return this.f_45004066;
    }
}

