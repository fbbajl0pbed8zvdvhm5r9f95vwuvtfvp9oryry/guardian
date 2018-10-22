package net.minecraft.item;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;

public class CompassItem extends Item {
    public CompassItem(Item.Settings settings) {
        super(settings);
        this.addProperty(new Identifier("angle"), new ItemPropertyGetter() {
            @Environment(EnvType.CLIENT)
            private double field_12290;
            @Environment(EnvType.CLIENT)
            private double field_12291;
            @Environment(EnvType.CLIENT)
            private long field_12292;

            @Environment(EnvType.CLIENT)
            @Override
            public float call(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
                if (livingEntity == null && !itemStack.isInItemFrame()) {
                    return 0.0F;
                }

                boolean bl = livingEntity != null;
                Entity entity = bl ? livingEntity : itemStack.getItemFrame();
                if (world == null) {
                    world = entity.world;
                }

                double f;
                if (world.dimension.canPlayersSleep()) {
                    double d = bl ? entity.yaw : this.method_11369((ItemFrameEntity)entity);
                    d = MathHelper.floorMod(d / 360.0, 1.0);
                    double e = this.method_11368(world, entity) / (float) (Math.PI * 2);
                    f = 0.5 - (d - 0.25 - e);
                } else {
                    f = Math.random();
                }

                if (bl) {
                    f = this.method_11367(world, f);
                }

                return MathHelper.floorMod((float)f, 1.0F);
            }

            @Environment(EnvType.CLIENT)
            private double method_11367(World world, double d) {
                if (world.getLastUpdateTime() != this.field_12292) {
                    this.field_12292 = world.getLastUpdateTime();
                    double e = d - this.field_12290;
                    e = MathHelper.floorMod(e + 0.5, 1.0) - 0.5;
                    this.field_12291 += e * 0.1;
                    this.field_12291 *= 0.8;
                    this.field_12290 = MathHelper.floorMod(this.field_12290 + this.field_12291, 1.0);
                }

                return this.field_12290;
            }

            @Environment(EnvType.CLIENT)
            private double method_11369(ItemFrameEntity itemFrameEntity) {
                return MathHelper.wrapDegrees(180 + itemFrameEntity.direction.getHorizontal() * 90);
            }

            @Environment(EnvType.CLIENT)
            private double method_11368(IWorld iWorld, Entity entity) {
                BlockPos blockPos = iWorld.method_3585();
                return Math.atan2(blockPos.getZ() - entity.z, blockPos.getX() - entity.x);
            }
        });
    }
}

