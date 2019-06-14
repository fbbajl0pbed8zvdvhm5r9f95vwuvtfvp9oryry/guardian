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
import net.minecraft.world.WorldAccess;

public class CompassItem extends Item {
    public CompassItem(Item.Properties properties) {
        super(properties);
        this.addProperty(new Identifier("angle"), new ItemProperty() {
            @Environment(EnvType.CLIENT)
            private double rotation;
            @Environment(EnvType.CLIENT)
            private double rotationStep;
            @Environment(EnvType.CLIENT)
            private long time;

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
                    d = MathHelper.positiveModulo(d / 360.0, 1.0);
                    double e = this.getAngleToSpawnPoint(world, entity) / (float) (Math.PI * 2);
                    f = 0.5 - (d - 0.25 - e);
                } else {
                    f = Math.random();
                }

                if (bl) {
                    f = this.wobble(world, f);
                }

                return MathHelper.positiveModulo((float)f, 1.0F);
            }

            @Environment(EnvType.CLIENT)
            private double wobble(World world, double d) {
                if (world.getTime() != this.time) {
                    this.time = world.getTime();
                    double e = d - this.rotation;
                    e = MathHelper.positiveModulo(e + 0.5, 1.0) - 0.5;
                    this.rotationStep += e * 0.1;
                    this.rotationStep *= 0.8;
                    this.rotation = MathHelper.positiveModulo(this.rotation + this.rotationStep, 1.0);
                }

                return this.rotation;
            }

            @Environment(EnvType.CLIENT)
            private double getRotation(ItemFrameEntity itemFrameEntity) {
                return MathHelper.wrapDegrees(180 + itemFrameEntity.getHorizontalFacing().getIdHorizontal() * 90);
            }

            @Environment(EnvType.CLIENT)
            private double getAngleToSpawnPoint(WorldAccess worldAccess, Entity entity) {
                BlockPos blockPos = worldAccess.getSpawnPoint();
                return Math.atan2(blockPos.getZ() - entity.z, blockPos.getX() - entity.x);
            }
        });
    }
}

