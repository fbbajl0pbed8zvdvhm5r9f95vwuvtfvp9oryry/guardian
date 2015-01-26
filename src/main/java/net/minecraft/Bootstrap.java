package net.minecraft;

import com.mojang.authlib.GameProfile;
import java.io.PrintStream;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CommandBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.PumpkinBlock;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.block.dispenser.ProjectileDispenserBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FireworkRocketEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.Projectile;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.thrown.EggEntity;
import net.minecraft.entity.thrown.ExperienceBottleEntity;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.entity.thrown.SnowballEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BucketItem;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.stat.Stats;
import net.minecraft.util.DyeColor;
import net.minecraft.util.PrintStreamLogger;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Bootstrap {
    private static final PrintStream SYSOUT = System.out;
    private static boolean initialized = false;
    private static final Logger LOGGER = LogManager.getLogger();

    public static boolean isInitialized() {
        return initialized;
    }

    static void setupDispenserBehavior() {
        DispenserBlock.SPECIAL_ITEMS.put(Items.ARROW, new ProjectileDispenserBehavior() {
            @Override
            protected Projectile getProjectile(World world, Position pos) {
                AbstractArrowEntity abstractArrowEntity = new AbstractArrowEntity(world, pos.getX(), pos.getY(), pos.getZ());
                abstractArrowEntity.pickup = 1;
                return abstractArrowEntity;
            }
        });
        DispenserBlock.SPECIAL_ITEMS.put(Items.EGG, new ProjectileDispenserBehavior() {
            @Override
            protected Projectile getProjectile(World world, Position pos) {
                return new EggEntity(world, pos.getX(), pos.getY(), pos.getZ());
            }
        });
        DispenserBlock.SPECIAL_ITEMS.put(Items.SNOWBALL, new ProjectileDispenserBehavior() {
            @Override
            protected Projectile getProjectile(World world, Position pos) {
                return new SnowballEntity(world, pos.getX(), pos.getY(), pos.getZ());
            }
        });
        DispenserBlock.SPECIAL_ITEMS.put(Items.EXPERIENCE_BOTTLE, new ProjectileDispenserBehavior() {
            @Override
            protected Projectile getProjectile(World world, Position pos) {
                return new ExperienceBottleEntity(world, pos.getX(), pos.getY(), pos.getZ());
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
        DispenserBlock.SPECIAL_ITEMS.put(Items.POTION, new DispenserBehavior() {
            private final ItemDispenserBehavior field_11739 = new ItemDispenserBehavior();

            @Override
            public ItemStack dispense(BlockPointer pointer, final ItemStack stack) {
                return PotionItem.isThrowable(stack.getData()) ? (new ProjectileDispenserBehavior() {
                    @Override
                    protected Projectile getProjectile(World world, Position pos) {
                        return new PotionEntity(world, pos.getX(), pos.getY(), pos.getZ(), stack.copy());
                    }

                    @Override
                    protected float getVariation() {
                        return super.getVariation() * 0.5F;
                    }

                    @Override
                    protected float getForce() {
                        return super.getForce() * 1.25F;
                    }
                }).dispense(pointer, stack) : this.field_11739.dispense(pointer, stack);
            }
        });
        DispenserBlock.SPECIAL_ITEMS.put(Items.SPAWN_EGG, new ItemDispenserBehavior() {
            @Override
            public ItemStack dispenseSilently(BlockPointer pointer, ItemStack stack) {
                Direction direction = DispenserBlock.getDirection(pointer.getBlockStateData());
                double d = pointer.getX() + direction.getOffsetX();
                double e = pointer.getBlockPos().getY() + 0.2F;
                double f = pointer.getZ() + direction.getOffsetZ();
                Entity entity = SpawnEggItem.spawnEntity(pointer.getWorld(), stack.getData(), d, e, f);
                if (entity instanceof LivingEntity && stack.hasCustomName()) {
                    ((MobEntity)entity).setCustomName(stack.getCustomName());
                }

                stack.split(1);
                return stack;
            }
        });
        DispenserBlock.SPECIAL_ITEMS.put(Items.FIREWORKS, new ItemDispenserBehavior() {
            @Override
            public ItemStack dispenseSilently(BlockPointer pointer, ItemStack stack) {
                Direction direction = DispenserBlock.getDirection(pointer.getBlockStateData());
                double d = pointer.getX() + direction.getOffsetX();
                double e = pointer.getBlockPos().getY() + 0.2F;
                double f = pointer.getZ() + direction.getOffsetZ();
                FireworkRocketEntity fireworkRocketEntity = new FireworkRocketEntity(pointer.getWorld(), d, e, f, stack);
                pointer.getWorld().spawnEntity(fireworkRocketEntity);
                stack.split(1);
                return stack;
            }

            @Override
            protected void playSound(BlockPointer pointer) {
                pointer.getWorld().syncGlobalEvent(1002, pointer.getBlockPos(), 0);
            }
        });
        DispenserBlock.SPECIAL_ITEMS.put(Items.FIRE_CHARGE, new ItemDispenserBehavior() {
            @Override
            public ItemStack dispenseSilently(BlockPointer pointer, ItemStack stack) {
                Direction direction = DispenserBlock.getDirection(pointer.getBlockStateData());
                Position position = DispenserBlock.getPosition(pointer);
                double d = position.getX() + direction.getOffsetX() * 0.3F;
                double e = position.getY() + direction.getOffsetY() * 0.3F;
                double f = position.getZ() + direction.getOffsetZ() * 0.3F;
                World world = pointer.getWorld();
                Random random = world.random;
                double g = random.nextGaussian() * 0.05 + direction.getOffsetX();
                double h = random.nextGaussian() * 0.05 + direction.getOffsetY();
                double i = random.nextGaussian() * 0.05 + direction.getOffsetZ();
                world.spawnEntity(new SmallFireballEntity(world, d, e, f, g, h, i));
                stack.split(1);
                return stack;
            }

            @Override
            protected void playSound(BlockPointer pointer) {
                pointer.getWorld().syncGlobalEvent(1009, pointer.getBlockPos(), 0);
            }
        });
        DispenserBlock.SPECIAL_ITEMS.put(Items.BOAT, new ItemDispenserBehavior() {
            private final ItemDispenserBehavior field_11742 = new ItemDispenserBehavior();

            @Override
            public ItemStack dispenseSilently(BlockPointer pointer, ItemStack stack) {
                Direction direction = DispenserBlock.getDirection(pointer.getBlockStateData());
                World world = pointer.getWorld();
                double d = pointer.getX() + direction.getOffsetX() * 1.125F;
                double e = pointer.getY() + direction.getOffsetY() * 1.125F;
                double f = pointer.getZ() + direction.getOffsetZ() * 1.125F;
                BlockPos blockPos = pointer.getBlockPos().offset(direction);
                Material material = world.getBlockState(blockPos).getBlock().getMaterial();
                double g;
                if (Material.WATER.equals(material)) {
                    g = 1.0;
                } else {
                    if (!Material.AIR.equals(material) || !Material.WATER.equals(world.getBlockState(blockPos.down()).getBlock().getMaterial())) {
                        return this.field_11742.dispense(pointer, stack);
                    }

                    g = 0.0;
                }

                BoatEntity boatEntity = new BoatEntity(world, d, e + g, f);
                world.spawnEntity(boatEntity);
                stack.split(1);
                return stack;
            }

            @Override
            protected void playSound(BlockPointer pointer) {
                pointer.getWorld().syncGlobalEvent(1000, pointer.getBlockPos(), 0);
            }
        });
        DispenserBehavior dispenserBehavior = new ItemDispenserBehavior() {
            private final ItemDispenserBehavior behavior = new ItemDispenserBehavior();

            @Override
            public ItemStack dispenseSilently(BlockPointer pointer, ItemStack stack) {
                BucketItem bucketItem = (BucketItem)stack.getItem();
                BlockPos blockPos = pointer.getBlockPos().offset(DispenserBlock.getDirection(pointer.getBlockStateData()));
                if (bucketItem.empty(pointer.getWorld(), blockPos)) {
                    stack.setItem(Items.BUCKET);
                    stack.count = 1;
                    return stack;
                } else {
                    return this.behavior.dispense(pointer, stack);
                }
            }
        };
        DispenserBlock.SPECIAL_ITEMS.put(Items.LAVA_BUCKET, dispenserBehavior);
        DispenserBlock.SPECIAL_ITEMS.put(Items.WATER_BUCKET, dispenserBehavior);
        DispenserBlock.SPECIAL_ITEMS.put(Items.BUCKET, new ItemDispenserBehavior() {
            private final ItemDispenserBehavior behavior = new ItemDispenserBehavior();

            @Override
            public ItemStack dispenseSilently(BlockPointer pointer, ItemStack stack) {
                World world = pointer.getWorld();
                BlockPos blockPos = pointer.getBlockPos().offset(DispenserBlock.getDirection(pointer.getBlockStateData()));
                BlockState blockState = world.getBlockState(blockPos);
                Block block = blockState.getBlock();
                Material material = block.getMaterial();
                Item item;
                if (Material.WATER.equals(material) && block instanceof AbstractFluidBlock && blockState.get(AbstractFluidBlock.LEVEL) == 0) {
                    item = Items.WATER_BUCKET;
                } else {
                    if (!Material.LAVA.equals(material) || !(block instanceof AbstractFluidBlock) || blockState.get(AbstractFluidBlock.LEVEL) != 0) {
                        return super.dispenseSilently(pointer, stack);
                    }

                    item = Items.LAVA_BUCKET;
                }

                world.setAir(blockPos);
                if (--stack.count == 0) {
                    stack.setItem(item);
                    stack.count = 1;
                } else if (pointer.<DispenserBlockEntity>getBlockEntity().addToFirstFreeSlot(new ItemStack(item)) < 0) {
                    this.behavior.dispense(pointer, new ItemStack(item));
                }

                return stack;
            }
        });
        DispenserBlock.SPECIAL_ITEMS.put(Items.FLINT_AND_STEEL, new ItemDispenserBehavior() {
            private boolean success = true;

            @Override
            protected ItemStack dispenseSilently(BlockPointer pointer, ItemStack stack) {
                World world = pointer.getWorld();
                BlockPos blockPos = pointer.getBlockPos().offset(DispenserBlock.getDirection(pointer.getBlockStateData()));
                if (world.isAir(blockPos)) {
                    world.setBlockState(blockPos, Blocks.FIRE.getDefaultState());
                    if (stack.damage(1, world.random)) {
                        stack.count = 0;
                    }
                } else if (world.getBlockState(blockPos).getBlock() == Blocks.TNT) {
                    Blocks.TNT.onBreakByPlayer(world, blockPos, Blocks.TNT.getDefaultState().with(TntBlock.EXPLODE, true));
                    world.setAir(blockPos);
                } else {
                    this.success = false;
                }

                return stack;
            }

            @Override
            protected void playSound(BlockPointer pointer) {
                if (this.success) {
                    pointer.getWorld().syncGlobalEvent(1000, pointer.getBlockPos(), 0);
                } else {
                    pointer.getWorld().syncGlobalEvent(1001, pointer.getBlockPos(), 0);
                }
            }
        });
        DispenserBlock.SPECIAL_ITEMS.put(Items.DYE, new ItemDispenserBehavior() {
            private boolean success = true;

            @Override
            protected ItemStack dispenseSilently(BlockPointer pointer, ItemStack stack) {
                if (DyeColor.WHITE == DyeColor.getById(stack.getData())) {
                    World world = pointer.getWorld();
                    BlockPos blockPos = pointer.getBlockPos().offset(DispenserBlock.getDirection(pointer.getBlockStateData()));
                    if (DyeItem.fertilize(stack, world, blockPos)) {
                        if (!world.isClient) {
                            world.syncGlobalEvent(2005, blockPos, 0);
                        }
                    } else {
                        this.success = false;
                    }

                    return stack;
                } else {
                    return super.dispenseSilently(pointer, stack);
                }
            }

            @Override
            protected void playSound(BlockPointer pointer) {
                if (this.success) {
                    pointer.getWorld().syncGlobalEvent(1000, pointer.getBlockPos(), 0);
                } else {
                    pointer.getWorld().syncGlobalEvent(1001, pointer.getBlockPos(), 0);
                }
            }
        });
        DispenserBlock.SPECIAL_ITEMS.put(Item.fromBlock(Blocks.TNT), new ItemDispenserBehavior() {
            @Override
            protected ItemStack dispenseSilently(BlockPointer pointer, ItemStack stack) {
                World world = pointer.getWorld();
                BlockPos blockPos = pointer.getBlockPos().offset(DispenserBlock.getDirection(pointer.getBlockStateData()));
                TntEntity tntEntity = new TntEntity(world, blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, null);
                world.spawnEntity(tntEntity);
                world.playSound(tntEntity, "game.tnt.primed", 1.0F, 1.0F);
                stack.count--;
                return stack;
            }
        });
        DispenserBlock.SPECIAL_ITEMS.put(Items.SKULL, new ItemDispenserBehavior() {
            private boolean success = true;

            @Override
            protected ItemStack dispenseSilently(BlockPointer pointer, ItemStack stack) {
                World world = pointer.getWorld();
                Direction direction = DispenserBlock.getDirection(pointer.getBlockStateData());
                BlockPos blockPos = pointer.getBlockPos().offset(direction);
                SkullBlock skullBlock = Blocks.SKULL;
                if (!world.isAir(blockPos) || !skullBlock.canDispense(world, blockPos, stack)) {
                    this.success = false;
                } else if (!world.isClient) {
                    world.setBlockState(blockPos, skullBlock.getDefaultState().with(SkullBlock.FACING, Direction.UP), 3);
                    BlockEntity blockEntity = world.getBlockEntity(blockPos);
                    if (blockEntity instanceof SkullBlockEntity) {
                        if (stack.getData() == 3) {
                            GameProfile gameProfile = null;
                            if (stack.hasNbt()) {
                                NbtCompound nbtCompound = stack.getNbt();
                                if (nbtCompound.contains("SkullOwner", 10)) {
                                    gameProfile = NbtHelper.toGameProfile(nbtCompound.getCompound("SkullOwner"));
                                } else if (nbtCompound.contains("SkullOwner", 8)) {
                                    gameProfile = new GameProfile(null, nbtCompound.getString("SkullOwner"));
                                }
                            }

                            ((SkullBlockEntity)blockEntity).setOwnerAndType(gameProfile);
                        } else {
                            ((SkullBlockEntity)blockEntity).setSkullType(stack.getData());
                        }

                        ((SkullBlockEntity)blockEntity).setRotation(direction.getOpposite().getHorizontal() * 4);
                        Blocks.SKULL.trySpawnEntity(world, blockPos, (SkullBlockEntity)blockEntity);
                    }

                    stack.count--;
                }

                return stack;
            }

            @Override
            protected void playSound(BlockPointer pointer) {
                if (this.success) {
                    pointer.getWorld().syncGlobalEvent(1000, pointer.getBlockPos(), 0);
                } else {
                    pointer.getWorld().syncGlobalEvent(1001, pointer.getBlockPos(), 0);
                }
            }
        });
        DispenserBlock.SPECIAL_ITEMS.put(Item.fromBlock(Blocks.PUMPKIN), new ItemDispenserBehavior() {
            private boolean success = true;

            @Override
            protected ItemStack dispenseSilently(BlockPointer pointer, ItemStack stack) {
                World world = pointer.getWorld();
                BlockPos blockPos = pointer.getBlockPos().offset(DispenserBlock.getDirection(pointer.getBlockStateData()));
                PumpkinBlock pumpkinBlock = (PumpkinBlock)Blocks.PUMPKIN;
                if (world.isAir(blockPos) && pumpkinBlock.canDispense(world, blockPos)) {
                    if (!world.isClient) {
                        world.setBlockState(blockPos, pumpkinBlock.getDefaultState(), 3);
                    }

                    stack.count--;
                } else {
                    this.success = false;
                }

                return stack;
            }

            @Override
            protected void playSound(BlockPointer pointer) {
                if (this.success) {
                    pointer.getWorld().syncGlobalEvent(1000, pointer.getBlockPos(), 0);
                } else {
                    pointer.getWorld().syncGlobalEvent(1001, pointer.getBlockPos(), 0);
                }
            }
        });
        DispenserBlock.SPECIAL_ITEMS.put(Item.fromBlock(Blocks.COMMAND_BLOCK), new ItemDispenserBehavior() {
            @Override
            protected ItemStack dispenseSilently(BlockPointer pointer, ItemStack stack) {
                World world = pointer.getWorld();
                BlockPos blockPos = pointer.getBlockPos().offset(DispenserBlock.getDirection(pointer.getBlockStateData()));
                if (world.isAir(blockPos)) {
                    if (!world.isClient) {
                        BlockState blockState = Blocks.COMMAND_BLOCK.getDefaultState().with(CommandBlock.TRIGGERED, false);
                        world.setBlockState(blockPos, blockState, 3);
                        BlockItem.method_11270(world, blockPos, stack);
                        world.updateNeighborsAlways(pointer.getBlockPos(), pointer.method_21796());
                    }

                    stack.count--;
                }

                return stack;
            }

            @Override
            protected void playSound(BlockPointer pointer) {
            }

            @Override
            protected void spawnParticles(BlockPointer pointer, Direction side) {
            }
        });
    }

    public static void initialize() {
        if (!initialized) {
            initialized = true;
            if (LOGGER.isDebugEnabled()) {
                setOutputStreams();
            }

            Block.setup();
            FireBlock.registerDefaultFlammables();
            Item.setup();
            Stats.setup();
            setupDispenserBehavior();
        }
    }

    private static void setOutputStreams() {
        System.setErr(new PrintStreamLogger("STDERR", System.err));
        System.setOut(new PrintStreamLogger("STDOUT", SYSOUT));
    }

    @Environment(EnvType.CLIENT)
    public static void println(String str) {
        SYSOUT.println(str);
    }
}

