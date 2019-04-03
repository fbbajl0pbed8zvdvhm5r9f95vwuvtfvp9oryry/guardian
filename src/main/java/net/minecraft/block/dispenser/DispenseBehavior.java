package net.minecraft.block.dispenser;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.Bucketable;
import net.minecraft.block.CarvedPumpkinBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.FloorSkullBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.block.WitherFloorSkullBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.living.mob.passive.animal.SheepEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.projectile.SpectralArrowEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.fluid.FlowingFluid;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.BucketItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.FlintAndSteelItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.unmapped.C_0992237;
import net.minecraft.unmapped.C_1885843;
import net.minecraft.unmapped.C_4210274;
import net.minecraft.unmapped.C_6558498;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public interface DispenseBehavior {
    DispenseBehavior NONE = (iBlockSource, itemStack) -> itemStack;

    ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack);

    static void m_8080296() {
        DispenserBlock.registerDispenseBehavior(Items.ARROW, new DispenseProjectileBehavior() {
            @Override
            protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack) {
                ArrowEntity arrowEntity = new ArrowEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
                arrowEntity.pickup = AbstractArrowEntity.Pickup.ALLOWED;
                return arrowEntity;
            }
        });
        DispenserBlock.registerDispenseBehavior(Items.TIPPED_ARROW, new DispenseProjectileBehavior() {
            @Override
            protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack) {
                ArrowEntity arrowEntity = new ArrowEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
                arrowEntity.setEffects(itemStack);
                arrowEntity.pickup = AbstractArrowEntity.Pickup.ALLOWED;
                return arrowEntity;
            }
        });
        DispenserBlock.registerDispenseBehavior(Items.SPECTRAL_ARROW, new DispenseProjectileBehavior() {
            @Override
            protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack) {
                AbstractArrowEntity abstractArrowEntity = new SpectralArrowEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
                abstractArrowEntity.pickup = AbstractArrowEntity.Pickup.ALLOWED;
                return abstractArrowEntity;
            }
        });
        DispenserBlock.registerDispenseBehavior(Items.EGG, new DispenseProjectileBehavior() {
            @Override
            protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack) {
                return Utils.make(new EggEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ()), eggEntity -> eggEntity.m_1542175(itemStack));
            }
        });
        DispenserBlock.registerDispenseBehavior(
            Items.SNOWBALL,
            new DispenseProjectileBehavior() {
                @Override
                protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack) {
                    return Utils.make(
                        new SnowballEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ()), snowballEntity -> snowballEntity.m_1542175(itemStack)
                    );
                }
            }
        );
        DispenserBlock.registerDispenseBehavior(
            Items.EXPERIENCE_BOTTLE,
            new DispenseProjectileBehavior() {
                @Override
                protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack) {
                    return Utils.make(
                        new ExperienceBottleEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ()),
                        experienceBottleEntity -> experienceBottleEntity.m_1542175(itemStack)
                    );
                }

                @Override
                protected float getVariation() {
                    return super.getVariation() * 0.5F;
                }

                @Override
                protected float getForce() {
                    return super.getForce() * 1.25F;
                }
            }
        );
        DispenserBlock.registerDispenseBehavior(
            Items.SPLASH_POTION,
            new DispenseBehavior() {
                @Override
                public ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack) {
                    return (new DispenseProjectileBehavior() {
                            @Override
                            protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStackx) {
                                return Utils.make(
                                    new PotionEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ()),
                                    potionEntity -> potionEntity.setItem(itemStack)
                                );
                            }

                            @Override
                            protected float getVariation() {
                                return super.getVariation() * 0.5F;
                            }

                            @Override
                            protected float getForce() {
                                return super.getForce() * 1.25F;
                            }
                        })
                        .dispense(iBlockSource, itemStack);
                }
            }
        );
        DispenserBlock.registerDispenseBehavior(
            Items.LINGERING_POTION,
            new DispenseBehavior() {
                @Override
                public ItemStack dispense(IBlockSource iBlockSource, ItemStack itemStack) {
                    return (new DispenseProjectileBehavior() {
                            @Override
                            protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStackx) {
                                return Utils.make(
                                    new PotionEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ()),
                                    potionEntity -> potionEntity.setItem(itemStack)
                                );
                            }

                            @Override
                            protected float getVariation() {
                                return super.getVariation() * 0.5F;
                            }

                            @Override
                            protected float getForce() {
                                return super.getForce() * 1.25F;
                            }
                        })
                        .dispense(iBlockSource, itemStack);
                }
            }
        );
        DispenseItemBehavior dispenseItemBehavior = new DispenseItemBehavior() {
            @Override
            public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
                EntityType<?> entityType = ((SpawnEggItem)itemStack.getItem()).getType(itemStack.getNbt());
                entityType.spawn(
                    iBlockSource.getWorld(), itemStack, null, iBlockSource.getPos().offset(direction), C_6558498.f_2365953, direction != Direction.UP, false
                );
                itemStack.decrease(1);
                return itemStack;
            }
        };

        for (SpawnEggItem spawnEggItem : SpawnEggItem.getAll()) {
            DispenserBlock.registerDispenseBehavior(spawnEggItem, dispenseItemBehavior);
        }

        DispenserBlock.registerDispenseBehavior(Items.FIREWORKS, new DispenseItemBehavior() {
            @Override
            public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
                double d = iBlockSource.getX() + direction.getOffsetX();
                double e = iBlockSource.getPos().getY() + 0.2F;
                double f = iBlockSource.getZ() + direction.getOffsetZ();
                iBlockSource.getWorld().addEntity(new FireworksEntity(iBlockSource.getWorld(), d, e, f, itemStack));
                itemStack.decrease(1);
                return itemStack;
            }

            @Override
            protected void playSound(IBlockSource iBlockSource) {
                iBlockSource.getWorld().m_5097261(1004, iBlockSource.getPos(), 0);
            }
        });
        DispenserBlock.registerDispenseBehavior(Items.FIRE_CHARGE, new DispenseItemBehavior() {
            @Override
            public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
                IPosition iPosition = DispenserBlock.getDispensePos(iBlockSource);
                double d = iPosition.getX() + direction.getOffsetX() * 0.3F;
                double e = iPosition.getY() + direction.getOffsetY() * 0.3F;
                double f = iPosition.getZ() + direction.getOffsetZ() * 0.3F;
                World world = iBlockSource.getWorld();
                Random random = world.random;
                double g = random.nextGaussian() * 0.05 + direction.getOffsetX();
                double h = random.nextGaussian() * 0.05 + direction.getOffsetY();
                double i = random.nextGaussian() * 0.05 + direction.getOffsetZ();
                world.addEntity(Utils.make(new SmallFireballEntity(world, d, e, f, g, h, i), smallFireballEntity -> smallFireballEntity.m_5531214(itemStack)));
                itemStack.decrease(1);
                return itemStack;
            }

            @Override
            protected void playSound(IBlockSource iBlockSource) {
                iBlockSource.getWorld().m_5097261(1018, iBlockSource.getPos(), 0);
            }
        });
        DispenserBlock.registerDispenseBehavior(Items.OAK_BOAT, new C_1885843(BoatEntity.Type.OAK));
        DispenserBlock.registerDispenseBehavior(Items.SPRUCE_BOAT, new C_1885843(BoatEntity.Type.SPRUCE));
        DispenserBlock.registerDispenseBehavior(Items.BIRCH_BOAT, new C_1885843(BoatEntity.Type.BIRCH));
        DispenserBlock.registerDispenseBehavior(Items.JUNGLE_BOAT, new C_1885843(BoatEntity.Type.JUNGLE));
        DispenserBlock.registerDispenseBehavior(Items.DARK_OAK_BOAT, new C_1885843(BoatEntity.Type.DARK_OAK));
        DispenserBlock.registerDispenseBehavior(Items.ACACIA_BOAT, new C_1885843(BoatEntity.Type.ACACIA));
        DispenseBehavior dispenseBehavior = new DispenseItemBehavior() {
            private final DispenseItemBehavior f_0065883 = new DispenseItemBehavior();

            @Override
            public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                BucketItem bucketItem = (BucketItem)itemStack.getItem();
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                World world = iBlockSource.getWorld();
                if (bucketItem.place(null, world, blockPos, null)) {
                    bucketItem.afterPlacement(world, itemStack, blockPos);
                    return new ItemStack(Items.BUCKET);
                } else {
                    return this.f_0065883.dispense(iBlockSource, itemStack);
                }
            }
        };
        DispenserBlock.registerDispenseBehavior(Items.LAVA_BUCKET, dispenseBehavior);
        DispenserBlock.registerDispenseBehavior(Items.WATER_BUCKET, dispenseBehavior);
        DispenserBlock.registerDispenseBehavior(Items.SALMON_BUCKET, dispenseBehavior);
        DispenserBlock.registerDispenseBehavior(Items.COD_BUCKET, dispenseBehavior);
        DispenserBlock.registerDispenseBehavior(Items.PUFFERFISH_BUCKET, dispenseBehavior);
        DispenserBlock.registerDispenseBehavior(Items.TROPICAL_FISH_BUCKET, dispenseBehavior);
        DispenserBlock.registerDispenseBehavior(Items.BUCKET, new DispenseItemBehavior() {
            private final DispenseItemBehavior f_5781542 = new DispenseItemBehavior();

            @Override
            public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                WorldAccess worldAccess = iBlockSource.getWorld();
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                BlockState blockState = worldAccess.getBlockState(blockPos);
                Block block = blockState.getBlock();
                if (block instanceof Bucketable) {
                    Fluid fluid = ((Bucketable)block).takeLiquid(worldAccess, blockPos, blockState);
                    if (!(fluid instanceof FlowingFluid)) {
                        return super.dispenseItem(iBlockSource, itemStack);
                    }

                    Item item = fluid.asItem();
                    itemStack.decrease(1);
                    if (itemStack.isEmpty()) {
                        return new ItemStack(item);
                    }

                    if (iBlockSource.<DispenserBlockEntity>getBlockEntity().insertItem(new ItemStack(item)) < 0) {
                        this.f_5781542.dispense(iBlockSource, new ItemStack(item));
                    }

                    return itemStack;
                } else {
                    return super.dispenseItem(iBlockSource, itemStack);
                }
            }
        });
        DispenserBlock.registerDispenseBehavior(Items.FLINT_AND_STEEL, new C_4210274() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                this.f_5195164 = true;
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                BlockState blockState = world.getBlockState(blockPos);
                if (FlintAndSteelItem.canLightFire(blockState, world, blockPos)) {
                    world.setBlockState(blockPos, Blocks.FIRE.defaultState());
                } else if (FlintAndSteelItem.m_8637199(blockState)) {
                    world.setBlockState(blockPos, blockState.set(Properties.LIT, true));
                } else if (blockState.getBlock() instanceof TntBlock) {
                    TntBlock.ignite(world, blockPos);
                    world.removeBlock(blockPos, false);
                } else {
                    this.f_5195164 = false;
                }

                if (this.f_5195164 && itemStack.takeDamage(1, world.random, null)) {
                    itemStack.setSize(0);
                }

                return itemStack;
            }
        });
        DispenserBlock.registerDispenseBehavior(Items.BONE_MEAL, new C_4210274() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                this.f_5195164 = true;
                World world = iBlockSource.getWorld();
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                if (!BoneMealItem.growPlant(itemStack, world, blockPos) && !BoneMealItem.growUnderwaterPlant(itemStack, world, blockPos, null)) {
                    this.f_5195164 = false;
                } else if (!world.isClient) {
                    world.m_5097261(2005, blockPos, 0);
                }

                return itemStack;
            }
        });
        DispenserBlock.registerDispenseBehavior(Blocks.TNT, new DispenseItemBehavior() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                PrimedTntEntity primedTntEntity = new PrimedTntEntity(world, blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, null);
                world.addEntity(primedTntEntity);
                world.playSound(null, primedTntEntity.x, primedTntEntity.y, primedTntEntity.z, SoundEvents.ENTITY_TNT_PRIMED, SoundCategory.BLOCKS, 1.0F, 1.0F);
                itemStack.decrease(1);
                return itemStack;
            }
        });
        DispenseBehavior dispenseBehavior2 = new C_4210274() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                this.f_5195164 = !ArmorItem.dispense(iBlockSource, itemStack).isEmpty();
                return itemStack;
            }
        };
        DispenserBlock.registerDispenseBehavior(Items.CREEPER_HEAD, dispenseBehavior2);
        DispenserBlock.registerDispenseBehavior(Items.ZOMBIE_HEAD, dispenseBehavior2);
        DispenserBlock.registerDispenseBehavior(Items.DRAGON_HEAD, dispenseBehavior2);
        DispenserBlock.registerDispenseBehavior(Items.SKELETON_SKULL, dispenseBehavior2);
        DispenserBlock.registerDispenseBehavior(Items.PLAYER_HEAD, dispenseBehavior2);
        DispenserBlock.registerDispenseBehavior(
            Items.WITHER_SKELETON_SKULL,
            new C_4210274() {
                @Override
                protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                    World world = iBlockSource.getWorld();
                    Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
                    BlockPos blockPos = iBlockSource.getPos().offset(direction);
                    this.f_5195164 = true;
                    if (world.isAir(blockPos) && WitherFloorSkullBlock.canSpawn(world, blockPos, itemStack)) {
                        world.setBlockState(
                            blockPos,
                            Blocks.WITHER_SKELETON_SKULL
                                .defaultState()
                                .set(FloorSkullBlock.ROTATION, direction.getAxis() == Direction.Axis.Y ? 0 : direction.getOpposite().getIdHorizontal() * 4),
                            3
                        );
                        BlockEntity blockEntity = world.getBlockEntity(blockPos);
                        if (blockEntity instanceof SkullBlockEntity) {
                            WitherFloorSkullBlock.trySpawn(world, blockPos, (SkullBlockEntity)blockEntity);
                        }

                        itemStack.decrease(1);
                    } else if (ArmorItem.dispense(iBlockSource, itemStack).isEmpty()) {
                        this.f_5195164 = false;
                    }

                    return itemStack;
                }
            }
        );
        DispenserBlock.registerDispenseBehavior(Blocks.CARVED_PUMPKIN, new C_4210274() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                CarvedPumpkinBlock carvedPumpkinBlock = (CarvedPumpkinBlock)Blocks.CARVED_PUMPKIN;
                this.f_5195164 = true;
                if (world.isAir(blockPos) && carvedPumpkinBlock.canSpawnGolem(world, blockPos)) {
                    if (!world.isClient) {
                        world.setBlockState(blockPos, carvedPumpkinBlock.defaultState(), 3);
                    }

                    itemStack.decrease(1);
                } else {
                    ItemStack itemStack2 = ArmorItem.dispense(iBlockSource, itemStack);
                    if (itemStack2.isEmpty()) {
                        this.f_5195164 = false;
                    }
                }

                return itemStack;
            }
        });
        DispenserBlock.registerDispenseBehavior(Blocks.SHULKER_BOX.asItem(), new C_0992237());

        for (DyeColor dyeColor : DyeColor.values()) {
            DispenserBlock.registerDispenseBehavior(ShulkerBoxBlock.byColor(dyeColor).asItem(), new C_0992237());
        }

        DispenserBlock.registerDispenseBehavior(Items.SHEARS.asItem(), new C_4210274() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                if (!world.isClient()) {
                    this.f_5195164 = false;
                    BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));

                    for (SheepEntity sheepEntity : world.m_8025410(SheepEntity.class, new Box(blockPos))) {
                        if (sheepEntity.isAlive() && !sheepEntity.isSheared() && !sheepEntity.isBaby()) {
                            sheepEntity.m_0733586();
                            if (itemStack.takeDamage(1, world.random, null)) {
                                itemStack.setSize(0);
                            }

                            this.f_5195164 = true;
                            break;
                        }
                    }
                }

                return itemStack;
            }
        });
    }
}

