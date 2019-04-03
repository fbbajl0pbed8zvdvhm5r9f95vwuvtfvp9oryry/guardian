package net.minecraft.unmapped;

import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.world.IBlockSource;

public abstract class C_4210274 extends DispenseItemBehavior {
    protected boolean f_5195164 = true;

    @Override
    protected void playSound(IBlockSource iBlockSource) {
        iBlockSource.getWorld().m_5097261(this.f_5195164 ? 1000 : 1001, iBlockSource.getPos(), 0);
    }
}

