package net.minecraft.item;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ClockItem extends Item {
    public ClockItem(Item.Properties properties) {
        super(properties);
        this.addProperty(new Identifier("time"), new ItemProperty() {
            @Environment(EnvType.CLIENT)
            private double rotation;
            @Environment(EnvType.CLIENT)
            private double rotationStep;
            @Environment(EnvType.CLIENT)
            private long time;

            @Environment(EnvType.CLIENT)
            @Override
            public float apply(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
                boolean bl = livingEntity != null;
                Entity entity = bl ? livingEntity : itemStack.getItemFrame();
                if (world == null && entity != null) {
                    world = entity.world;
                }

                if (world == null) {
                    return 0.0F;
                }

                double d;
                if (world.dimension.isNatural()) {
                    d = world.getTimeOfDay(1.0F);
                } else {
                    d = Math.random();
                }

                d = this.wobble(world, d);
                return (float)d;
            }

            @Environment(EnvType.CLIENT)
            private double wobble(World world, double d) {
                if (world.getTime() != this.time) {
                    this.time = world.getTime();
                    double e = d - this.rotation;
                    e = MathHelper.positiveModulo(e + 0.5, 1.0) - 0.5;
                    this.rotationStep += e * 0.1;
                    this.rotationStep *= 0.9;
                    this.rotation = MathHelper.positiveModulo(this.rotation + this.rotationStep, 1.0);
                }

                return this.rotation;
            }
        });
    }
}

