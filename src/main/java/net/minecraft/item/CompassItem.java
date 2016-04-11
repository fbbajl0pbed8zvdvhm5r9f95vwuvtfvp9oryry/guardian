package net.minecraft.item;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class CompassItem extends Item {
    public CompassItem() {
        this.addProperty(new Identifier("angle"), new ItemProperty() {
            @Environment(EnvType.CLIENT)
            double rotation;
            @Environment(EnvType.CLIENT)
            double rotationStep;
            @Environment(EnvType.CLIENT)
            long time;

            @Environment(EnvType.CLIENT)
            @Override
            public float apply(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity) {
                if (livingEntity == null && !itemStack.isInItemFrame()) {
                    return 0.0F;
                }

                boolean bl = livingEntity != null;
                Entity entity = bl ? livingEntity : itemStack.getItemFrame();
                if (world == null) {
                    world = entity.world;
                }

                double f;
                if (world.dimension.isNatural()) {
                    double d = bl ? entity.yaw : this.getRotation((ItemFrameEntity)entity);
                    d %= 360.0;
                    double e = this.getAngleToSpawnPoint(world, entity);
                    f = (float) Math.PI - ((d - 90.0) * (float) (Math.PI / 180.0) - e);
                } else {
                    f = Math.random() * (float) (Math.PI * 2);
                }

                if (bl) {
                    f = this.wobble(world, f);
                }

                float h = (float)(f / (float) (Math.PI * 2));
                return MathHelper.positiveModulo(h, 1.0F);
            }

            @Environment(EnvType.CLIENT)
            private double wobble(World world, double d) {
                if (world.getTime() != this.time) {
                    this.time = world.getTime();
                    double e = d - this.rotation;
                    e %= (float) (Math.PI * 2);
                    e = MathHelper.clamp(e, -1.0, 1.0);
                    this.rotationStep += e * 0.1;
                    this.rotationStep *= 0.8;
                    this.rotation = this.rotation + this.rotationStep;
                }

                return this.rotation;
            }

            @Environment(EnvType.CLIENT)
            private double getRotation(ItemFrameEntity itemFrameEntity) {
                return MathHelper.wrapDegrees(180 + itemFrameEntity.dir.getIdHorizontal() * 90);
            }

            @Environment(EnvType.CLIENT)
            private double getAngleToSpawnPoint(World world, Entity entity) {
                BlockPos blockPos = world.getSpawnPoint();
                return Math.atan2(blockPos.getZ() - entity.z, blockPos.getX() - entity.x);
            }
        });
    }
}

