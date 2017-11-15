package net.minecraft;

import com.mojang.authlib.GameProfile;
import java.io.PrintStream;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.PumpkinBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.dispenser.DispenseProjectileBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.argument.EntitySelectorOptions;
import net.minecraft.command.serdes.ArgumentSerializers;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Dispensable;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.projectile.SpectralArrowEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BucketItem;
import net.minecraft.item.DyeColor;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.potion.BrewingRecipes;
import net.minecraft.potion.Potion;
import net.minecraft.resource.manager.SimpleReloadableResourceManager;
import net.minecraft.resource.pack.BuiltInPack;
import net.minecraft.resource.pack.PackType;
import net.minecraft.server.AdvancementManager;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.StringUtils;
import net.minecraft.util.DebugPrintStreamLogger;
import net.minecraft.util.PrintStreamLogger;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.IPosition;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Bootstrap {
    public static final PrintStream SYSOUT = System.out;
    private static boolean initialized;
    public static boolean error;
    private static final Logger LOGGER = LogManager.getLogger();

    public static boolean isInitialized() {
        return initialized;
    }

    static void registerDispenseBehaviors() {
        DispenserBlock.BEHAVIORS.put(Items.ARROW, new DispenseProjectileBehavior() {
            @Override
            protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack) {
                ArrowEntity arrowEntity = new ArrowEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
                arrowEntity.pickup = AbstractArrowEntity.Pickup.ALLOWED;
                return arrowEntity;
            }
        });
        DispenserBlock.BEHAVIORS.put(Items.TIPPED_ARROW, new DispenseProjectileBehavior() {
            @Override
            protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack) {
                ArrowEntity arrowEntity = new ArrowEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
                arrowEntity.setEffects(itemStack);
                arrowEntity.pickup = AbstractArrowEntity.Pickup.ALLOWED;
                return arrowEntity;
            }
        });
        DispenserBlock.BEHAVIORS.put(Items.SPECTRAL_ARROW, new DispenseProjectileBehavior() {
            @Override
            protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack) {
                AbstractArrowEntity abstractArrowEntity = new SpectralArrowEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
                abstractArrowEntity.pickup = AbstractArrowEntity.Pickup.ALLOWED;
                return abstractArrowEntity;
            }
        });
        DispenserBlock.BEHAVIORS.put(Items.EGG, new DispenseProjectileBehavior() {
            @Override
            protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack) {
                return new EggEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
            }
        });
        DispenserBlock.BEHAVIORS.put(Items.SNOWBALL, new DispenseProjectileBehavior() {
            @Override
            protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack) {
                return new SnowballEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
            }
        });
        DispenserBlock.BEHAVIORS.put(Items.EXPERIENCE_BOTTLE, new DispenseProjectileBehavior() {
            @Override
            protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStack) {
                return new ExperienceBottleEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ());
            }

            @Override
            protected float getVariation() {
                return super.getVariation() * 0.5F;
            }

            @Override
            protected float getForce() {
                return super.getForce() * 1.25F;
            }
        });
        DispenserBlock.BEHAVIORS.put(Items.SPLASH_POTION, new DispenseBehavior() {
            @Override
            public ItemStack dispense(IBlockSource iBlockSource, final ItemStack itemStack) {
                return (new DispenseProjectileBehavior() {
                    @Override
                    protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStackx) {
                        return new PotionEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ(), itemStack.copy());
                    }

                    @Override
                    protected float getVariation() {
                        return super.getVariation() * 0.5F;
                    }

                    @Override
                    protected float getForce() {
                        return super.getForce() * 1.25F;
                    }
                }).dispense(iBlockSource, itemStack);
            }
        });
        DispenserBlock.BEHAVIORS.put(Items.LINGERING_POTION, new DispenseBehavior() {
            @Override
            public ItemStack dispense(IBlockSource iBlockSource, final ItemStack itemStack) {
                return (new DispenseProjectileBehavior() {
                    @Override
                    protected Dispensable createProjectile(World world, IPosition iPosition, ItemStack itemStackx) {
                        return new PotionEntity(world, iPosition.getX(), iPosition.getY(), iPosition.getZ(), itemStack.copy());
                    }

                    @Override
                    protected float getVariation() {
                        return super.getVariation() * 0.5F;
                    }

                    @Override
                    protected float getForce() {
                        return super.getForce() * 1.25F;
                    }
                }).dispense(iBlockSource, itemStack);
            }
        });
        DispenserBlock.BEHAVIORS.put(Items.SPAWN_EGG, new DispenseItemBehavior() {
            @Override
            public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
                double d = iBlockSource.getX() + direction.getOffsetX();
                double e = iBlockSource.getPos().getY() + direction.getOffsetY() + 0.2F;
                double f = iBlockSource.getZ() + direction.getOffsetZ();
                Entity entity = SpawnEggItem.spawnEntity(iBlockSource.getWorld(), SpawnEggItem.readTypeFromNbt(itemStack), d, e, f);
                if (entity instanceof LivingEntity && itemStack.hasCustomHoverName()) {
                    entity.setCustomName(itemStack.getHoverName());
                }

                SpawnEggItem.updateEntityNbt(iBlockSource.getWorld(), null, itemStack, entity);
                itemStack.decrease(1);
                return itemStack;
            }
        });
        DispenserBlock.BEHAVIORS.put(Items.FIREWORKS, new DispenseItemBehavior() {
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
        DispenserBlock.BEHAVIORS.put(Items.FIRE_CHARGE, new DispenseItemBehavior() {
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
                world.addEntity(new SmallFireballEntity(world, d, e, f, g, h, i));
                itemStack.decrease(1);
                return itemStack;
            }

            @Override
            protected void playSound(IBlockSource iBlockSource) {
                iBlockSource.getWorld().doEvent(1018, iBlockSource.getPos(), 0);
            }
        });
        DispenserBlock.BEHAVIORS.put(Items.BOAT, new Bootstrap.DispenseBoatBehavior(BoatEntity.Type.OAK));
        DispenserBlock.BEHAVIORS.put(Items.SPRUCE_BOAT, new Bootstrap.DispenseBoatBehavior(BoatEntity.Type.SPRUCE));
        DispenserBlock.BEHAVIORS.put(Items.BIRCH_BOAT, new Bootstrap.DispenseBoatBehavior(BoatEntity.Type.BIRCH));
        DispenserBlock.BEHAVIORS.put(Items.JUNGLE_BOAT, new Bootstrap.DispenseBoatBehavior(BoatEntity.Type.JUNGLE));
        DispenserBlock.BEHAVIORS.put(Items.DARK_OAK_BOAT, new Bootstrap.DispenseBoatBehavior(BoatEntity.Type.DARK_OAK));
        DispenserBlock.BEHAVIORS.put(Items.ACACIA_BOAT, new Bootstrap.DispenseBoatBehavior(BoatEntity.Type.ACACIA));
        DispenseBehavior dispenseBehavior = new DispenseItemBehavior() {
            private final DispenseItemBehavior fallback = new DispenseItemBehavior();

            @Override
            public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                BucketItem bucketItem = (BucketItem)itemStack.getItem();
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                return bucketItem.place(null, iBlockSource.getWorld(), blockPos)
                    ? new ItemStack(Items.BUCKET)
                    : this.fallback.dispense(iBlockSource, itemStack);
            }
        };
        DispenserBlock.BEHAVIORS.put(Items.LAVA_BUCKET, dispenseBehavior);
        DispenserBlock.BEHAVIORS.put(Items.WATER_BUCKET, dispenseBehavior);
        DispenserBlock.BEHAVIORS.put(Items.BUCKET, new DispenseItemBehavior() {
            private final DispenseItemBehavior fallback = new DispenseItemBehavior();

            @Override
            public ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                BlockState blockState = world.getBlockState(blockPos);
                Block block = blockState.getBlock();
                Material material = blockState.getMaterial();
                Item item;
                if (Material.WATER.equals(material) && block instanceof LiquidBlock && blockState.get(LiquidBlock.LEVEL) == 0) {
                    item = Items.WATER_BUCKET;
                } else {
                    if (!Material.LAVA.equals(material) || !(block instanceof LiquidBlock) || blockState.get(LiquidBlock.LEVEL) != 0) {
                        return super.dispenseItem(iBlockSource, itemStack);
                    }

                    item = Items.LAVA_BUCKET;
                }

                world.removeBlock(blockPos);
                itemStack.decrease(1);
                if (itemStack.isEmpty()) {
                    return new ItemStack(item);
                }

                if (iBlockSource.<DispenserBlockEntity>getBlockEntity().insertItem(new ItemStack(item)) < 0) {
                    this.fallback.dispense(iBlockSource, new ItemStack(item));
                }

                return itemStack;
            }
        });
        DispenserBlock.BEHAVIORS.put(Items.FLINT_AND_STEEL, new Bootstrap.OptionalDispenseBehavior() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                this.success = true;
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                if (world.isAir(blockPos)) {
                    world.setBlockState(blockPos, Blocks.FIRE.defaultState());
                    if (itemStack.takeDamage(1, world.random, null)) {
                        itemStack.setSize(0);
                    }
                } else if (world.getBlockState(blockPos).getBlock() == Blocks.TNT) {
                    Blocks.TNT.onBroken(world, blockPos, Blocks.TNT.defaultState().set(TntBlock.EXPLODE, true));
                    world.removeBlock(blockPos);
                } else {
                    this.success = false;
                }

                return itemStack;
            }
        });
        DispenserBlock.BEHAVIORS.put(Items.DYE, new Bootstrap.OptionalDispenseBehavior() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                this.success = true;
                if (DyeColor.WHITE == DyeColor.byMetadata(itemStack.getMetadata())) {
                    World world = iBlockSource.getWorld();
                    BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                    if (DyeItem.fertilize(itemStack, world, blockPos)) {
                        if (!world.isClient) {
                            world.doEvent(2005, blockPos, 0);
                        }
                    } else {
                        this.success = false;
                    }

                    return itemStack;
                } else {
                    return super.dispenseItem(iBlockSource, itemStack);
                }
            }
        });
        DispenserBlock.BEHAVIORS.put(Item.byBlock(Blocks.TNT), new DispenseItemBehavior() {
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
        DispenserBlock.BEHAVIORS.put(Items.SKULL, new Bootstrap.OptionalDispenseBehavior() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
                BlockPos blockPos = iBlockSource.getPos().offset(direction);
                SkullBlock skullBlock = Blocks.SKULL;
                this.success = true;
                if (world.isAir(blockPos) && skullBlock.canSpawn(world, blockPos, itemStack)) {
                    if (!world.isClient) {
                        world.setBlockState(blockPos, skullBlock.defaultState().set(SkullBlock.FACING, Direction.UP), 3);
                        BlockEntity blockEntity = world.getBlockEntity(blockPos);
                        if (blockEntity instanceof SkullBlockEntity) {
                            if (itemStack.getMetadata() == 3) {
                                GameProfile gameProfile = null;
                                if (itemStack.hasNbt()) {
                                    NbtCompound nbtCompound = itemStack.getNbt();
                                    if (nbtCompound.contains("SkullOwner", 10)) {
                                        gameProfile = NbtUtils.readProfile(nbtCompound.getCompound("SkullOwner"));
                                    } else if (nbtCompound.contains("SkullOwner", 8)) {
                                        String string = nbtCompound.getString("SkullOwner");
                                        if (!StringUtils.isStringEmpty(string)) {
                                            gameProfile = new GameProfile(null, string);
                                        }
                                    }
                                }

                                ((SkullBlockEntity)blockEntity).setProfile(gameProfile);
                            } else {
                                ((SkullBlockEntity)blockEntity).setSkullType(itemStack.getMetadata());
                            }

                            ((SkullBlockEntity)blockEntity).setRotation(direction.getOpposite().getIdHorizontal() * 4);
                            Blocks.SKULL.trySpawn(world, blockPos, (SkullBlockEntity)blockEntity);
                        }

                        itemStack.decrease(1);
                    }
                } else if (ArmorItem.dispense(iBlockSource, itemStack).isEmpty()) {
                    this.success = false;
                }

                return itemStack;
            }
        });
        DispenserBlock.BEHAVIORS.put(Item.byBlock(Blocks.PUMPKIN), new Bootstrap.OptionalDispenseBehavior() {
            @Override
            protected ItemStack dispenseItem(IBlockSource iBlockSource, ItemStack itemStack) {
                World world = iBlockSource.getWorld();
                BlockPos blockPos = iBlockSource.getPos().offset(iBlockSource.getBlockState().get(DispenserBlock.FACING));
                PumpkinBlock pumpkinBlock = (PumpkinBlock)Blocks.PUMPKIN;
                this.success = true;
                if (world.isAir(blockPos) && pumpkinBlock.canSpawnGolem(world, blockPos)) {
                    if (!world.isClient) {
                        world.setBlockState(blockPos, pumpkinBlock.defaultState(), 3);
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

        for (DyeColor dyeColor : DyeColor.values()) {
            DispenserBlock.BEHAVIORS.put(Item.byBlock(ShulkerBoxBlock.byColor(dyeColor)), new Bootstrap.DispenseShulkerBoxBehavior());
        }
    }

    public static void init() {
        if (!initialized) {
            initialized = true;
            wrapPrintStreams();
            SoundEvent.init();
            Block.init();
            FireBlock.init();
            StatusEffect.init();
            Enchantment.init();
            Item.init();
            Potion.init();
            BrewingRecipes.init();
            Entities.init();
            Biome.init();
            EntitySelectorOptions.init();
            ParticleType.init();
            registerDispenseBehaviors();
            if (!CraftingManager.init()) {
                error = true;
                LOGGER.error("Errors with built-in recipes!");
            }

            Stats.init();
            ArgumentSerializers.init();
            if (LOGGER.isDebugEnabled()) {
                SimpleReloadableResourceManager simpleReloadableResourceManager = new SimpleReloadableResourceManager(PackType.SERVER_DATA);
                simpleReloadableResourceManager.add(new BuiltInPack());
                AdvancementManager advancementManager = new AdvancementManager(simpleReloadableResourceManager);
                if (advancementManager.hasError()) {
                    error = true;
                    LOGGER.error("Errors with built-in advancements!");
                }

                if (!advancementManager.getAll().iterator().hasNext()) {
                    error = true;
                    LOGGER.error("Built-in advancements do not exist!");
                }

                if (!BuiltInLootTables.validate(simpleReloadableResourceManager)) {
                    error = true;
                    LOGGER.error("Errors with built-in loot tables");
                }
            }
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
            Material material = world.getBlockState(blockPos).getMaterial();
            double g;
            if (Material.WATER.equals(material)) {
                g = 1.0;
            } else {
                if (!Material.AIR.equals(material) || !Material.WATER.equals(world.getBlockState(blockPos.down()).getMaterial())) {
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
            Block block = Block.byItem(itemStack.getItem());
            World world = iBlockSource.getWorld();
            Direction direction = iBlockSource.getBlockState().get(DispenserBlock.FACING);
            BlockPos blockPos = iBlockSource.getPos().offset(direction);
            this.success = world.canPlace(block, blockPos, false, Direction.DOWN, null);
            if (this.success) {
                Direction direction2 = world.isAir(blockPos.down()) ? direction : Direction.UP;
                BlockState blockState = block.defaultState().set(ShulkerBoxBlock.FACING, direction2);
                world.setBlockState(blockPos, blockState);
                BlockEntity blockEntity = world.getBlockEntity(blockPos);
                ItemStack itemStack2 = itemStack.split(1);
                if (itemStack2.hasNbt()) {
                    ((ShulkerBoxBlockEntity)blockEntity).loadNbt(itemStack2.getNbt().getCompound("BlockEntityTag"));
                }

                if (itemStack2.hasCustomHoverName()) {
                    ((ShulkerBoxBlockEntity)blockEntity).setCustomName(itemStack2.getHoverName());
                }

                world.updateNeighborComparators(blockPos, blockState.getBlock());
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
}

