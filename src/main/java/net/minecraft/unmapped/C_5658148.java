package net.minecraft.unmapped;

import net.minecraft.block.shape.VoxelShape;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class C_5658148 implements C_2273071 {
    protected static final C_2273071 f_1913510 = new C_5658148(false, -Double.MAX_VALUE, Items.AIR) {
        @Override
        public boolean m_1740452(VoxelShape voxelShape, BlockPos blockPos, boolean bl) {
            return bl;
        }
    };
    private final boolean f_2762248;
    private final double f_7908562;
    private final Item f_6559819;

    protected C_5658148(boolean bl, double d, Item item) {
        this.f_2762248 = bl;
        this.f_7908562 = d;
        this.f_6559819 = item;
    }

    @Deprecated
    protected C_5658148(Entity entity) {
        boolean var10001 = entity.isSneaking();
        Item var10003 = entity instanceof LivingEntity ? ((LivingEntity)entity).getItemInMainHand().getItem() : Items.AIR;
        this(var10001, entity.getShape().minY, var10003);
    }

    @Override
    public boolean m_0507565(Item item) {
        return this.f_6559819 == item;
    }

    @Override
    public boolean m_7993388() {
        return this.f_2762248;
    }

    @Override
    public boolean m_1740452(VoxelShape voxelShape, BlockPos blockPos, boolean bl) {
        return this.f_7908562 > blockPos.getY() + voxelShape.max(Direction.Axis.Y) - 1.0E-5F;
    }
}

