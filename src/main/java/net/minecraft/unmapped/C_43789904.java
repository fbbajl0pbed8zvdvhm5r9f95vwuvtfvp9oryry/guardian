package net.minecraft.unmapped;

import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.world.IBlockSource;

public abstract class C_43789904 extends DispenseItemBehavior {
    protected boolean f_18468345 = true;

    @Override
    protected void playSound(IBlockSource iBlockSource) {
        iBlockSource.getWorld().m_19194712(this.f_18468345 ? 1000 : 1001, iBlockSource.getPos(), 0);
    }
}

