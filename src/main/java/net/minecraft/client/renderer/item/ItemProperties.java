package net.minecraft.client.renderer.item;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ItemProperties {
    private static final Map<ResourceLocation, ItemPropertyFunction> GENERIC_PROPERTIES = Maps.newHashMap();
    private static final String TAG_CUSTOM_MODEL_DATA = "CustomModelData";
    private static final ResourceLocation DAMAGED = new ResourceLocation("damaged");
    private static final ResourceLocation DAMAGE = new ResourceLocation("damage");
    private static final ClampedItemPropertyFunction PROPERTY_DAMAGED = (stack, level, entity, seed) -> stack.isDamaged() ? 1.0F : 0.0F;
    private static final ClampedItemPropertyFunction PROPERTY_DAMAGE = (stack, level, entity, seed) -> Mth.clamp(
        (float)stack.getDamageValue() / stack.getMaxDamage(), 0.0F, 1.0F
    );
    private static final Map<Item, Map<ResourceLocation, ItemPropertyFunction>> PROPERTIES = Maps.newHashMap();

    private static ClampedItemPropertyFunction registerGeneric(ResourceLocation name, ClampedItemPropertyFunction property) {
        GENERIC_PROPERTIES.put(name, property);
        return property;
    }

    private static void registerCustomModelData(ItemPropertyFunction property) {
        GENERIC_PROPERTIES.put(new ResourceLocation("custom_model_data"), property);
    }

    private static void register(Item item, ResourceLocation name, ClampedItemPropertyFunction property) {
        PROPERTIES.computeIfAbsent(item, k -> Maps.newHashMap()).put(name, property);
    }

    @Nullable
    public static ItemPropertyFunction getProperty(Item item, ResourceLocation name) {
        if (item.getMaxDamage() > 0) {
            if (DAMAGE.equals(name)) {
                return PROPERTY_DAMAGE;
            }

            if (DAMAGED.equals(name)) {
                return PROPERTY_DAMAGED;
            }
        }

        ItemPropertyFunction itemPropertyFunction = GENERIC_PROPERTIES.get(name);
        if (itemPropertyFunction != null) {
            return itemPropertyFunction;
        }

        Map<ResourceLocation, ItemPropertyFunction> map = PROPERTIES.get(item);
        return map == null ? null : map.get(name);
    }

    static {
        registerGeneric(
            new ResourceLocation("lefthanded"), (stack, level, entity, seed) -> entity != null && entity.getMainArm() != HumanoidArm.RIGHT ? 1.0F : 0.0F
        );
        registerGeneric(
            new ResourceLocation("cooldown"),
            (stack, level, entity, seed) -> entity instanceof Player ? ((Player)entity).getCooldowns().getCooldownPercent(stack.getItem(), 0.0F) : 0.0F
        );
        registerCustomModelData((stack, level, entity, seed) -> stack.hasTag() ? stack.getTag().getInt("CustomModelData") : 0.0F);
        register(Items.BOW, new ResourceLocation("pull"), (stack, level, entity, seed) -> {
            if (entity == null) {
                return 0.0F;
            } else {
                return entity.getUseItem() != stack ? 0.0F : (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
            }
        });
        register(
            Items.BOW,
            new ResourceLocation("pulling"),
            (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );
        register(Items.BUNDLE, new ResourceLocation("filled"), (stack, level, entity, seed) -> BundleItem.getFullnessDisplay(stack));
        register(Items.CLOCK, new ResourceLocation("time"), new ClampedItemPropertyFunction() {
            private double rotation;
            private double rota;
            private long lastUpdateTick;

            @Override
            public float unclampedCall(ItemStack stack, @Nullable ClientLevel levelx, @Nullable LivingEntity entity, int seed) {
                Entity entity2 = entity != null ? entity : stack.getEntityRepresentation();
                if (entity2 == null) {
                    return 0.0F;
                }

                if (levelx == null && entity2.level instanceof ClientLevel levelx) {
                    ;
                }

                if (levelx == null) {
                    return 0.0F;
                }

                double d;
                if (levelx.dimensionType().natural()) {
                    d = levelx.getTimeOfDay(1.0F);
                } else {
                    d = Math.random();
                }

                d = this.wobble(levelx, d);
                return (float)d;
            }

            private double wobble(Level level, double amount) {
                if (level.getGameTime() != this.lastUpdateTick) {
                    this.lastUpdateTick = level.getGameTime();
                    double d = amount - this.rotation;
                    d = Mth.positiveModulo(d + 0.5, 1.0) - 0.5;
                    this.rota += d * 0.1;
                    this.rota *= 0.9;
                    this.rotation = Mth.positiveModulo(this.rotation + this.rota, 1.0);
                }

                return this.rotation;
            }
        });
        register(
            Items.COMPASS,
            new ResourceLocation("angle"),
            new ClampedItemPropertyFunction() {
                private final ItemProperties.CompassWobble wobble = new ItemProperties.CompassWobble();
                private final ItemProperties.CompassWobble wobbleRandom = new ItemProperties.CompassWobble();

                @Override
                public float unclampedCall(ItemStack stack, @Nullable ClientLevel levelx, @Nullable LivingEntity entity, int seed) {
                    Entity entity2 = entity != null ? entity : stack.getEntityRepresentation();
                    if (entity2 == null) {
                        return 0.0F;
                    }

                    if (levelx == null && entity2.level instanceof ClientLevel levelx) {
                        ;
                    }

                    BlockPos blockPos = CompassItem.isLodestoneCompass(stack)
                        ? this.getLodestonePosition(levelx, stack.getOrCreateTag())
                        : this.getSpawnPosition(levelx);
                    long l = levelx.getGameTime();
                    if (blockPos != null && !(entity2.position().distanceToSqr(blockPos.getX() + 0.5, entity2.position().y(), blockPos.getZ() + 0.5) < 1.0E-5F)
                        )
                     {
                        boolean bl = entity instanceof Player && ((Player)entity).isLocalPlayer();
                        double e = 0.0;
                        if (bl) {
                            e = entity.getYRot();
                        } else if (entity2 instanceof ItemFrame) {
                            e = this.getFrameRotation((ItemFrame)entity2);
                        } else if (entity2 instanceof ItemEntity) {
                            e = 180.0F - ((ItemEntity)entity2).getSpin(0.5F) / (float) (Math.PI * 2) * 360.0F;
                        } else if (entity != null) {
                            e = entity.yBodyRot;
                        }

                        e = Mth.positiveModulo(e / 360.0, 1.0);
                        double f = this.getAngleTo(Vec3.atCenterOf(blockPos), entity2) / (float) (Math.PI * 2);
                        double g;
                        if (bl) {
                            if (this.wobble.shouldUpdate(l)) {
                                this.wobble.update(l, 0.5 - (e - 0.25));
                            }

                            g = f + this.wobble.rotation;
                        } else {
                            g = 0.5 - (e - 0.25 - f);
                        }

                        return Mth.positiveModulo((float)g, 1.0F);
                    } else {
                        if (this.wobbleRandom.shouldUpdate(l)) {
                            this.wobbleRandom.update(l, Math.random());
                        }

                        double d = this.wobbleRandom.rotation + this.hash(seed) / 2.1474836E9F;
                        return Mth.positiveModulo((float)d, 1.0F);
                    }
                }

                private int hash(int seed) {
                    return seed * 1327217883;
                }

                @Nullable
                private BlockPos getSpawnPosition(ClientLevel level) {
                    return level.dimensionType().natural() ? level.getSharedSpawnPos() : null;
                }

                @Nullable
                private BlockPos getLodestonePosition(Level level, CompoundTag tag) {
                    boolean bl = tag.contains("LodestonePos");
                    boolean bl2 = tag.contains("LodestoneDimension");
                    if (bl && bl2) {
                        Optional<ResourceKey<Level>> optional = CompassItem.getLodestoneDimension(tag);
                        if (optional.isPresent() && level.dimension() == optional.get()) {
                            return NbtUtils.readBlockPos(tag.getCompound("LodestonePos"));
                        }
                    }

                    return null;
                }

                private double getFrameRotation(ItemFrame frame) {
                    Direction direction = frame.getDirection();
                    int i = direction.getAxis().isVertical() ? 90 * direction.getAxisDirection().getStep() : 0;
                    return Mth.wrapDegrees(180 + direction.get2DDataValue() * 90 + frame.getRotation() * 45 + i);
                }

                /**
                 * @param position the position the compass is pointing to
                 */
                private double getAngleTo(Vec3 position, Entity entity) {
                    return Math.atan2(position.z() - entity.getZ(), position.x() - entity.getX());
                }
            }
        );
        register(
            Items.CROSSBOW,
            new ResourceLocation("pull"),
            (stack, level, entity, seed) -> {
                if (entity == null) {
                    return 0.0F;
                } else {
                    return CrossbowItem.isCharged(stack)
                        ? 0.0F
                        : (float)(stack.getUseDuration() - entity.getUseItemRemainingTicks()) / CrossbowItem.getChargeDuration(stack);
                }
            }
        );
        register(
            Items.CROSSBOW,
            new ResourceLocation("pulling"),
            (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack && !CrossbowItem.isCharged(stack)
                ? 1.0F
                : 0.0F
        );
        register(Items.CROSSBOW, new ResourceLocation("charged"), (stack, level, entity, seed) -> entity != null && CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
        register(
            Items.CROSSBOW,
            new ResourceLocation("firework"),
            (stack, level, entity, seed) -> entity != null
                    && CrossbowItem.isCharged(stack)
                    && CrossbowItem.containsChargedProjectile(stack, Items.FIREWORK_ROCKET)
                ? 1.0F
                : 0.0F
        );
        register(Items.ELYTRA, new ResourceLocation("broken"), (stack, level, entity, seed) -> ElytraItem.isFlyEnabled(stack) ? 0.0F : 1.0F);
        register(Items.FISHING_ROD, new ResourceLocation("cast"), (stack, level, entity, seed) -> {
            if (entity == null) {
                return 0.0F;
            }

            boolean bl = entity.getMainHandItem() == stack;
            boolean bl2 = entity.getOffhandItem() == stack;
            if (entity.getMainHandItem().getItem() instanceof FishingRodItem) {
                bl2 = false;
            }

            return (bl || bl2) && entity instanceof Player && ((Player)entity).fishing != null ? 1.0F : 0.0F;
        });
        register(
            Items.SHIELD,
            new ResourceLocation("blocking"),
            (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );
        register(
            Items.TRIDENT,
            new ResourceLocation("throwing"),
            (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );
        register(Items.LIGHT, new ResourceLocation("level"), (stack, level, entity, seed) -> {
            CompoundTag compoundTag = stack.getTagElement("BlockStateTag");

            try {
                if (compoundTag != null) {
                    Tag tag = compoundTag.get(LightBlock.LEVEL.getName());
                    if (tag != null) {
                        return Integer.parseInt(tag.getAsString()) / 16.0F;
                    }
                }
            } catch (NumberFormatException var6) {
            }

            return 1.0F;
        });
    }

    @Environment(EnvType.CLIENT)
    static class CompassWobble {
        double rotation;
        private double deltaRotation;
        private long lastUpdateTick;

        boolean shouldUpdate(long gameTime) {
            return this.lastUpdateTick != gameTime;
        }

        void update(long gameTime, double wobbleAmount) {
            this.lastUpdateTick = gameTime;
            double d = wobbleAmount - this.rotation;
            d = Mth.positiveModulo(d + 0.5, 1.0) - 0.5;
            this.deltaRotation += d * 0.1;
            this.deltaRotation *= 0.8;
            this.rotation = Mth.positiveModulo(this.rotation + this.deltaRotation, 1.0);
        }
    }
}

