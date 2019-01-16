package net.minecraft.unmapped;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class C_46310931 implements C_76113457 {
    protected static final C_76113457 f_40910103 = new C_46310931(false, -Double.MAX_VALUE, Items.AIR) {
        @Override
        public boolean m_99764769(VoxelShape voxelShape, BlockPos blockPos, boolean bl) {
            return bl;
        }
    };
    private final boolean f_44757416;
    private final double f_78190950;
    private final Item f_26543532;

    protected C_46310931(boolean bl, double d, Item item) {
        this.f_44757416 = bl;
        this.f_78190950 = d;
        this.f_26543532 = item;
    }

    @Deprecated
    protected C_46310931(Entity entity) {
        boolean var10001 = entity.isSneaking();
        Item var10003 = entity instanceof LivingEntity ? ((LivingEntity)entity).getItemInMainHand().getItem() : Items.AIR;
        this(var10001, entity.getShape().minY, var10003);
    }

    @Override
    public boolean m_55214857(Item item) {
        return this.f_26543532 == item;
    }

    @Override
    public boolean m_88543284() {
        return this.f_44757416;
    }

    @Override
    public boolean m_99764769(VoxelShape voxelShape, BlockPos blockPos, boolean bl) {
        return this.f_78190950 > blockPos.getY() + voxelShape.max(Direction.Axis.Y) - 1.0E-5F;
    }
}

