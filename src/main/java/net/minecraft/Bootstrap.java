package net.minecraft;

import java.io.PrintStream;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.Bucketable;
import net.minecraft.block.CarvedPumpkinBlock;
import net.minecraft.block.ComposterBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.FloorSkullBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.block.WitherFloorSkullBlock;
import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.dispenser.DispenseProjectileBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.argument.EntitySelectorOptions;
import net.minecraft.command.serdes.ArgumentSerializers;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.living.effect.StatusEffect;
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
import net.minecraft.item.BlockItem;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.BucketItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.FlintAndSteelItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.locale.Language;
import net.minecraft.potion.BrewingRecipes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.DebugPrintStreamLogger;
import net.minecraft.util.PrintStreamLogger;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.IPosition;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Bootstrap {
    public static final PrintStream SYSOUT = System.out;
    private static boolean initialized;
    private static final Logger LOGGER = LogManager.getLogger();

    static void registerDispenseBehaviors() {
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
                return Utils.make(new EggEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ()), eggEntity -> eggEntity.m_49164479(itemStack));
            }
        });
        DispenserBlock.registerDispenseBehavior(
            Items.SNOWBALL,
            new DispenseProjectileBehavior() {
                @Override
                protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack) {
                    return Utils.make(
                        new SnowballEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ()), snowballEntity -> snowballEntity.m_49164479(itemStack)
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
                        experienceBottleEntity -> experienceBottleEntity.m_49164479(itemStack)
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
                if (entityType != null) {
                    entityType.spawn(
                        iBlockSource.getWorld(),
                        itemStack,
                        null,
                        iBlockSource.getPos().offset(direction),
                        C_31453009.DISPENSER,
                        direction != Direction.UP,
                        false
                    );
                }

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
                FireworksEntity fireworksEntity = new FireworksEntity(iBlockSource.getWorld(), d, e, f, itemStack);
                iBlockSource.getWorld().addEntity(fireworksEntity);
                itemStack.decrease(1);
                return itemStack;
            }

            @Override
            protected void playSound(IBlockSource iBlockSource) {
                iBlockSource.getWorld().doEvent(1004, iBlockSource.getPos(), 0);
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
                world.addEntity(Utils.make(new SmallFireballEntity(world, d, e, f, g, h, i), smallFireballEntity -> smallFireballEntity.m_95906756(itemStack)));
                itemStack.decrease(1);
                return itemStack;
            }

            @Override
            protected void playSound(IBlockSource iBlockSource) {
                iBlockSource.getWorld().doEvent(1018, iBlockSource.getPos(), 0);
            }
        });
        DispenserBlock.registerDispenseBehavior(Items.OAK_BOAT, new Bootstrap.DispenseBoatBehavior(BoatEntity.Type.OAK));
        DispenserBlock.registerDispenseBehavior(Items.SPRUCE_BOAT, new Bootstrap.DispenseBoatBehavior(BoatEntity.Type.SPRUCE));
        DispenserBlock.registerDispenseBehavior(Items.BIRCH_BOAT, new Bootstrap.DispenseBoatBehavior(BoatEntity.Type.BIRCH));
        DispenserBlock.registerDispenseBehavior(Items.JUNGLE_BOAT, new Bootstrap.DispenseBoatBehavior(BoatEntity.Type.JUNGLE));
        DispenserBlock.registerDispenseBehavior(Items.DARK_OAK_BOAT, new Bootstrap.DispenseBoatBehavior(BoatEntity.Type.DARK_OAK));
        DispenserBlock.registerDispenseBehavior(Items.ACACIA_BOAT, new Bootstrap.DispenseBoatBehavior(BoatEntity.Type.ACACIA));
        DispenseBehavior dispenseBehavior = new DispenseItemBehavior() {
            private final DispenseItemBehavior fallback = new DispenseItemBehavior();

            @Override
            public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                BucketItem bucketItem = (BucketItem)itemStack.getItem();
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                World world = iBlockSource.getWorld();
                if (bucketItem.place(null, world, blockPos, null)) {
                    bucketItem.afterPlacement(world, itemStack, blockPos);
                    return new ItemStack(Items.BUCKET);
                } else {
                    return this.fallback.dispense(iBlockSource, itemStack);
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
            private final DispenseItemBehavior fallback = new DispenseItemBehavior();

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
                        this.fallback.dispense(iBlockSource, new ItemStack(item));
                    }

                    return itemStack;
                } else {
                    return super.dispenseItem(iBlockSource, itemStack);
                }
            }
        });
        DispenserBlock.registerDispenseBehavior(Items.FLINT_AND_STEEL, new Bootstrap.OptionalDispenseBehavior() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                this.success = true;
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                BlockState blockState = world.getBlockState(blockPos);
                if (FlintAndSteelItem.canLightFire(blockState, world, blockPos)) {
                    world.setBlockState(blockPos, Blocks.FIRE.defaultState());
                } else if (FlintAndSteelItem.m_35527381(blockState)) {
                    world.setBlockState(blockPos, blockState.set(Properties.LIT, true));
                } else if (blockState.getBlock() instanceof TntBlock) {
                    TntBlock.ignite(world, blockPos);
                    world.removeBlock(blockPos);
                } else {
                    this.success = false;
                }

                if (this.success && itemStack.takeDamage(1, world.random, null)) {
                    itemStack.setSize(0);
                }

                return itemStack;
            }
        });
        DispenserBlock.registerDispenseBehavior(Items.BONE_MEAL, new Bootstrap.OptionalDispenseBehavior() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                this.success = true;
                World world = iBlockSource.getWorld();
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                if (!BoneMealItem.growPlant(itemStack, world, blockPos) && !BoneMealItem.growUnderwaterPlant(itemStack, world, blockPos, null)) {
                    this.success = false;
                } else if (!world.isClient) {
                    world.doEvent(2005, blockPos, 0);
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
        Bootstrap.OptionalDispenseBehavior optionalDispenseBehavior = new Bootstrap.OptionalDispenseBehavior() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                this.success = !ArmorItem.dispense(iBlockSource, itemStack).isEmpty();
                return itemStack;
            }
        };
        DispenserBlock.registerDispenseBehavior(Items.CREEPER_HEAD, optionalDispenseBehavior);
        DispenserBlock.registerDispenseBehavior(Items.ZOMBIE_HEAD, optionalDispenseBehavior);
        DispenserBlock.registerDispenseBehavior(Items.DRAGON_HEAD, optionalDispenseBehavior);
        DispenserBlock.registerDispenseBehavior(Items.SKELETON_SKULL, optionalDispenseBehavior);
        DispenserBlock.registerDispenseBehavior(Items.PLAYER_HEAD, optionalDispenseBehavior);
        DispenserBlock.registerDispenseBehavior(
            Items.WITHER_SKELETON_SKULL,
            new Bootstrap.OptionalDispenseBehavior() {
                @Override
                protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                    World world = iBlockSource.getWorld();
                    Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
                    BlockPos blockPos = iBlockSource.getPos().offset(direction);
                    this.success = true;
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
                        this.success = false;
                    }

                    return itemStack;
                }
            }
        );
        DispenserBlock.registerDispenseBehavior(Blocks.CARVED_PUMPKIN, new Bootstrap.OptionalDispenseBehavior() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                CarvedPumpkinBlock carvedPumpkinBlock = (CarvedPumpkinBlock)Blocks.CARVED_PUMPKIN;
                this.success = true;
                if (world.isAir(blockPos) && carvedPumpkinBlock.canSpawnGolem(world, blockPos)) {
                    if (!world.isClient) {
                        world.setBlockState(blockPos, carvedPumpkinBlock.defaultState(), 3);
                    }

                    itemStack.decrease(1);
                } else {
                    ItemStack itemStack2 = ArmorItem.dispense(iBlockSource, itemStack);
                    if (itemStack2.isEmpty()) {
                        this.success = false;
                    }
                }

                return itemStack;
            }
        });
        DispenserBlock.registerDispenseBehavior(Blocks.SHULKER_BOX.asItem(), new Bootstrap.DispenseShulkerBoxBehavior());

        for (DyeColor dyeColor : DyeColor.values()) {
            DispenserBlock.registerDispenseBehavior(ShulkerBoxBlock.byColor(dyeColor).asItem(), new Bootstrap.DispenseShulkerBoxBehavior());
        }

        DispenserBlock.registerDispenseBehavior(Items.SHEARS.asItem(), new Bootstrap.OptionalDispenseBehavior() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                if (!world.isClient()) {
                    this.success = false;
                    BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));

                    for (SheepEntity sheepEntity : world.getEntities(SheepEntity.class, new Box(blockPos))) {
                        if (sheepEntity.isAlive() && !sheepEntity.isSheared() && !sheepEntity.isBaby()) {
                            sheepEntity.m_74443117();
                            if (itemStack.takeDamage(1, world.random, null)) {
                                itemStack.setSize(0);
                            }

                            this.success = true;
                            break;
                        }
                    }
                }

                return itemStack;
            }
        });
    }

    public static void init() {
        if (!initialized) {
            initialized = true;
            if (Registry.REGISTRY.m_59869255()) {
                throw new IllegalStateException("Unable to load registries");
            }

            FireBlock.init();
            ComposterBlock.init();
            if (EntityType.getKey(EntityType.PLAYER) == null) {
                throw new IllegalStateException("Failed loading EntityTypes");
            }

            BrewingRecipes.init();
            EntitySelectorOptions.init();
            registerDispenseBehaviors();
            ArgumentSerializers.init();
            wrapPrintStreams();
        }
    }

    private static <T> void validate(Registry<T> registry, Function<T, String> function, Set<String> set) {
        Language language = Language.getInstance();
        registry.iterator().forEachRemaining(object -> {
            String string = function.apply((T)object);
            if (!language.contains(string)) {
                set.add(string);
            }
        });
    }

    public static Set<String> m_47895462() {
        Set<String> set = new TreeSet<>();
        validate(Registry.ENTITY_TYPE, EntityType::getTranslationKey, set);
        validate(Registry.STATUS_EFFECT, StatusEffect::getTranslationKey, set);
        validate(Registry.ITEM, Item::getTranslationKey, set);
        validate(Registry.ENCHANTMENT, Enchantment::getTranslationKey, set);
        validate(Registry.BIOME, Biome::getTranslationKey, set);
        validate(Registry.BLOCK, Block::getTranslationKey, set);
        validate(Registry.CUSTOM_STAT, identifier -> "stat." + identifier.toString().replace(':', '.'), set);
        return set;
    }

    public static void m_55361936() {
        if (!initialized) {
            throw new IllegalArgumentException("Not bootstrapped");
        }

        if (!SharedConstants.isDevelopment) {
            m_47895462().forEach(string -> LOGGER.error("Missing translations: " + string));
        }
    }

    private static void wrapPrintStreams() {
        if (LOGGER.isDebugEnabled()) {
            System.setErr(new DebugPrintStreamLogger("STDERR", System.err));
            System.setOut(new DebugPrintStreamLogger("STDOUT", SYSOUT));
        } else {
            System.setErr(new PrintStreamLogger("STDERR", System.err));
            System.setOut(new PrintStreamLogger("STDOUT", SYSOUT));
        }
    }

    @Environment(EnvType.CLIENT)
    public static void sysout(String string) {
        SYSOUT.println(string);
    }

    public static class DispenseBoatBehavior extends DispenseItemBehavior {
        private final DispenseItemBehavior fallback = new DispenseItemBehavior();
        private final BoatEntity.Type type;

        public DispenseBoatBehavior(BoatEntity.Type type) {
            this.type = type;
        }

        @Override
        public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
            Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
            World world = iBlockSource.getWorld();
            double d = iBlockSource.getX() + direction.getOffsetX() * 1.125F;
            double e = iBlockSource.getY() + direction.getOffsetY() * 1.125F;
            double f = iBlockSource.getZ() + direction.getOffsetZ() * 1.125F;
            BlockPos blockPos = iBlockSource.getPos().offset(direction);
            double g;
            if (world.getFluidState(blockPos).is(FluidTags.WATER)) {
                g = 1.0;
            } else {
                if (!world.getBlockState(blockPos).isAir() || !world.getFluidState(blockPos.down()).is(FluidTags.WATER)) {
                    return this.fallback.dispense(iBlockSource, itemStack);
                }

                g = 0.0;
            }

            BoatEntity boatEntity = new BoatEntity(world, d, e + g, f);
            boatEntity.setType(this.type);
            boatEntity.yaw = direction.getRotation();
            world.addEntity(boatEntity);
            itemStack.decrease(1);
            return itemStack;
        }

        @Override
        protected void playSound(IBlockSource iBlockSource) {
            iBlockSource.getWorld().doEvent(1000, iBlockSource.getPos(), 0);
        }
    }

    static class DispenseShulkerBoxBehavior extends Bootstrap.OptionalDispenseBehavior {
        private DispenseShulkerBoxBehavior() {
        }

        @Override
        protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
            this.success = false;
            Item item = itemStack.getItem();
            if (item instanceof BlockItem) {
                Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
                BlockPos blockPos = iBlockSource.getPos().offset(direction);
                Direction direction2 = iBlockSource.getWorld().isAir(blockPos.down()) ? direction : Direction.UP;
                this.success = ((BlockItem)item)
                        .place(new Bootstrap.ShulkerBoxPlaceContext(iBlockSource.getWorld(), blockPos, direction, itemStack, direction2))
                    == InteractionResult.SUCCESS;
                if (this.success) {
                    itemStack.decrease(1);
                }
            }

            return itemStack;
        }
    }

    public abstract static class OptionalDispenseBehavior extends DispenseItemBehavior {
        protected boolean success = true;

        @Override
        protected void playSound(IBlockSource iBlockSource) {
            iBlockSource.getWorld().doEvent(this.success ? 1000 : 1001, iBlockSource.getPos(), 0);
        }
    }

    static class ShulkerBoxPlaceContext extends BlockPlaceContext {
        private final Direction facing;

        public ShulkerBoxPlaceContext(World world, BlockPos blockPos, Direction direction, ItemStack itemStack, Direction direction2) {
            super(
                world,
                null,
                itemStack,
                new BlockHitResult(new Vec3d(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5), direction2, blockPos, false)
            );
            this.facing = direction;
        }

        @Override
        public BlockPos getPos() {
            return this.f_45692984.getPos();
        }

        @Override
        public boolean canPlace() {
            return this.world.getBlockState(this.f_45692984.getPos()).canBeReplaced(this);
        }

        @Override
        public boolean canReplace() {
            return this.canPlace();
        }

        @Override
        public Direction getNearestLookingDirection() {
            return Direction.DOWN;
        }

        @Override
        public Direction[] getNearestLookingDirections() {
            switch (this.facing) {
                case DOWN:
                default:
                    return new Direction[]{Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP};
                case UP:
                    return new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
                case NORTH:
                    return new Direction[]{Direction.DOWN, Direction.NORTH, Direction.EAST, Direction.WEST, Direction.UP, Direction.SOUTH};
                case SOUTH:
                    return new Direction[]{Direction.DOWN, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.UP, Direction.NORTH};
                case WEST:
                    return new Direction[]{Direction.DOWN, Direction.WEST, Direction.SOUTH, Direction.UP, Direction.NORTH, Direction.EAST};
                case EAST:
                    return new Direction[]{Direction.DOWN, Direction.EAST, Direction.SOUTH, Direction.UP, Direction.NORTH, Direction.WEST};
            }
        }

        @Override
        public Direction getFacing() {
            return this.facing.getAxis() == Direction.Axis.Y ? Direction.NORTH : this.facing;
        }

        @Override
        public boolean isSneaking() {
            return false;
        }

        @Override
        public float getRotation() {
            return this.facing.getIdHorizontal() * 90;
        }
    }
}

