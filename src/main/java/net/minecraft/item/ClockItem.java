package net.minecraft.item;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ClockItem extends Item {
    public ClockItem() {
        this.addProperty(new Identifier("time"), new ItemPropertyGetter() {
            @Environment(EnvType.CLIENT)
            double field_12286;
            @Environment(EnvType.CLIENT)
            double field_12287;
            @Environment(EnvType.CLIENT)
            long field_12288;

            @Environment(EnvType.CLIENT)
            @Override
            public float method_11398(ItemStack stack, @Nullable World world, @Nullable LivingEntity entity) {
                boolean bl = entity != null;
                Entity entity2 = bl ? entity : stack.getItemFrame();
                if (world == null && entity2 != null) {
                    world = entity2.world;
                }

                if (world == null) {
                    return 0.0F;
                }

                double d;
                if (world.dimension.canPlayersSleep()) {
                    d = world.getSkyAngle(1.0F);
                } else {
                    d = Math.random();
                }

                d = this.method_11366(world, d);
                return MathHelper.floorMod((float)d, 1.0F);
            }

            @Environment(EnvType.CLIENT)
            private double method_11366(World world, double d) {
                if (world.getLastUpdateTime() != this.field_12288) {
                    this.field_12288 = world.getLastUpdateTime();
                    double e = d - this.field_12286;
                    if (e < -0.5) {
                        e++;
                    }

                    this.field_12287 += e * 0.1;
                    this.field_12287 *= 0.9;
                    this.field_12286 = this.field_12286 + this.field_12287;
                }

                return this.field_12286;
            }
        });
    }
}

