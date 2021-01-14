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
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class ItemProperties {
    private static final Map<ResourceLocation, ItemPropertyFunction> GENERIC_PROPERTIES = Maps.newHashMap();
    private static final ResourceLocation DAMAGED = new ResourceLocation("damaged");
    private static final ResourceLocation DAMAGE = new ResourceLocation("damage");
    private static final ItemPropertyFunction PROPERTY_DAMAGED = (stack, world, entity) -> stack.isDamaged() ? 1.0F : 0.0F;
    private static final ItemPropertyFunction PROPERTY_DAMAGE = (stack, world, entity) -> Mth.clamp(
        (float)stack.getDamageValue() / stack.getMaxDamage(), 0.0F, 1.0F
    );
    private static final Map<Item, Map<ResourceLocation, ItemPropertyFunction>> PROPERTIES = Maps.newHashMap();

    private static ItemPropertyFunction registerGeneric(ResourceLocation name, ItemPropertyFunction property) {
        GENERIC_PROPERTIES.put(name, property);
        return property;
    }

    /**
     * Registers an {@link net.minecraft.client.renderer.item.ItemPropertyFunction} (used by models) to the item.
     */
    private static void register(Item item, ResourceLocation name, ItemPropertyFunction property) {
        PROPERTIES.computeIfAbsent(item, function -> Maps.newHashMap()).put(name, property);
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
        registerGeneric(new ResourceLocation("lefthanded"), (stack, level, entity) -> entity != null && entity.getMainArm() != HumanoidArm.RIGHT ? 1.0F : 0.0F);
        registerGeneric(
            new ResourceLocation("cooldown"),
            (stack, level, entity) -> entity instanceof Player ? ((Player)entity).getCooldowns().getCooldownPercent(stack.getItem(), 0.0F) : 0.0F
        );
        registerGeneric(new ResourceLocation("custom_model_data"), (stack, level, entity) -> stack.hasTag() ? stack.getTag().getInt("CustomModelData") : 0.0F);
        register(Items.BOW, new ResourceLocation("pull"), (stack, level, entity) -> {
            if (entity == null) {
                return 0.0F;
            } else {
                return entity.getUseItem() != stack ? 0.0F : (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
            }
        });
        register(
            Items.BOW,
            new ResourceLocation("pulling"),
            (stack, level, entity) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );
        register(Items.CLOCK, new ResourceLocation("time"), new ItemPropertyFunction() {
            private double rotation;
            private double rota;
            private long lastUpdateTick;

            @Override
            public float call(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
                Entity entity2 = entity != null ? entity : stack.getEntityRepresentation();
                if (entity2 == null) {
                    return 0.0F;
                }

                if (level == null && entity2.level instanceof ClientLevel) {
                    level = (ClientLevel)entity2.level;
                }

                if (level == null) {
                    return 0.0F;
                }

                double d;
                if (level.dimensionType().natural()) {
                    d = level.getTimeOfDay(1.0F);
                } else {
                    d = Math.random();
                }

                d = this.wobble(level, d);
                return (float)d;
            }

            private double wobble(Level level, double d) {
                if (level.getGameTime() != this.lastUpdateTick) {
                    this.lastUpdateTick = level.getGameTime();
                    double e = d - this.rotation;
                    e = Mth.positiveModulo(e + 0.5, 1.0) - 0.5;
                    this.rota += e * 0.1;
                    this.rota *= 0.9;
                    this.rotation = Mth.positiveModulo(this.rotation + this.rota, 1.0);
                }

                return this.rotation;
            }
        });
        register(
            Items.COMPASS,
            new ResourceLocation("angle"),
            new ItemPropertyFunction() {
                private final ItemProperties.CompassWobble wobble = new ItemProperties.CompassWobble();
                private final ItemProperties.CompassWobble wobbleRandom = new ItemProperties.CompassWobble();

                @Override
                public float call(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
                    Entity entity2 = entity != null ? entity : stack.getEntityRepresentation();
                    if (entity2 == null) {
                        return 0.0F;
                    }

                    if (level == null && entity2.level instanceof ClientLevel) {
                        level = (ClientLevel)entity2.level;
                    }

                    BlockPos blockPos = CompassItem.isLodestoneCompass(stack)
                        ? this.getLodestonePosition(level, stack.getOrCreateTag())
                        : this.getSpawnPosition(level);
                    long l = level.getGameTime();
                    if (blockPos != null && !(entity2.position().distanceToSqr(blockPos.getX() + 0.5, entity2.position().y(), blockPos.getZ() + 0.5) < 1.0E-5F)
                        )
                     {
                        boolean bl = entity instanceof Player && ((Player)entity).isLocalPlayer();
                        double e = 0.0;
                        if (bl) {
                            e = entity.yRot;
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

                        double d = this.wobbleRandom.rotation + stack.hashCode() / 2.1474836E9F;
                        return Mth.positiveModulo((float)d, 1.0F);
                    }
                }

                @Nullable
                private BlockPos getSpawnPosition(ClientLevel level) {
                    return level.dimensionType().natural() ? level.getSharedSpawnPos() : null;
                }

                @Nullable
                private BlockPos getLodestonePosition(Level level, CompoundTag nbt) {
                    boolean bl = nbt.contains("LodestonePos");
                    boolean bl2 = nbt.contains("LodestoneDimension");
                    if (bl && bl2) {
                        Optional<ResourceKey<Level>> optional = CompassItem.getLodestoneDimension(nbt);
                        if (optional.isPresent() && level.dimension() == optional.get()) {
                            return NbtUtils.readBlockPos(nbt.getCompound("LodestonePos"));
                        }
                    }

                    return null;
                }

                private double getFrameRotation(ItemFrame frame) {
                    Direction direction = frame.getDirection();
                    int i = direction.getAxis().isVertical() ? 90 * direction.getAxisDirection().getStep() : 0;
                    return Mth.wrapDegrees(180 + direction.get2DDataValue() * 90 + frame.getRotation() * 45 + i);
                }

                private double getAngleTo(Vec3 pos, Entity entity) {
                    return Math.atan2(pos.z() - entity.getZ(), pos.x() - entity.getX());
                }
            }
        );
        register(
            Items.CROSSBOW,
            new ResourceLocation("pull"),
            (stack, level, entity) -> {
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
            (stack, level, entity) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack && !CrossbowItem.isCharged(stack) ? 1.0F : 0.0F
        );
        register(Items.CROSSBOW, new ResourceLocation("charged"), (stack, level, entity) -> entity != null && CrossbowItem.isCharged(stack) ? 1.0F : 0.0F);
        register(
            Items.CROSSBOW,
            new ResourceLocation("firework"),
            (stack, level, entity) -> entity != null && CrossbowItem.isCharged(stack) && CrossbowItem.containsChargedProjectile(stack, Items.FIREWORK_ROCKET)
                ? 1.0F
                : 0.0F
        );
        register(Items.ELYTRA, new ResourceLocation("broken"), (stack, level, entity) -> ElytraItem.isFlyEnabled(stack) ? 0.0F : 1.0F);
        register(Items.FISHING_ROD, new ResourceLocation("cast"), (stack, level, entity) -> {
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
            (stack, level, entity) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );
        register(
            Items.TRIDENT,
            new ResourceLocation("throwing"),
            (stack, level, entity) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );
    }

    @Environment(EnvType.CLIENT)
    static class CompassWobble {
        private double rotation;
        private double deltaRotation;
        private long lastUpdateTick;

        private CompassWobble() {
        }

        private boolean shouldUpdate(long l) {
            return this.lastUpdateTick != l;
        }

        private void update(long lastUpdateTick, double d) {
            this.lastUpdateTick = lastUpdateTick;
            double e = d - this.rotation;
            e = Mth.positiveModulo(e + 0.5, 1.0) - 0.5;
            this.deltaRotation += e * 0.1;
            this.deltaRotation *= 0.8;
            this.rotation = Mth.positiveModulo(this.rotation + this.deltaRotation, 1.0);
        }
    }
}

