package net.minecraft.advancements.critereon;

import com.mojang.datafixers.util.Function6;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.Items;

public record EntityEquipmentPredicate(Optional<ItemPredicate> head, Optional<ItemPredicate> chest, Optional<ItemPredicate> legs, Optional<ItemPredicate> feet, Optional<ItemPredicate> mainhand, Optional<ItemPredicate> offhand) {
    public static final Codec<EntityEquipmentPredicate> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ExtraCodecs.strictOptionalField(ItemPredicate.CODEC, "head").forGetter(EntityEquipmentPredicate::head), ExtraCodecs.strictOptionalField(ItemPredicate.CODEC, "chest").forGetter(EntityEquipmentPredicate::chest), ExtraCodecs.strictOptionalField(ItemPredicate.CODEC, "legs").forGetter(EntityEquipmentPredicate::legs), ExtraCodecs.strictOptionalField(ItemPredicate.CODEC, "feet").forGetter(EntityEquipmentPredicate::feet), ExtraCodecs.strictOptionalField(ItemPredicate.CODEC, "mainhand").forGetter(EntityEquipmentPredicate::mainhand), ExtraCodecs.strictOptionalField(ItemPredicate.CODEC, "offhand").forGetter(EntityEquipmentPredicate::offhand)).apply(instance, (Function6)(EntityEquipmentPredicate::new));
    });
    public static final EntityEquipmentPredicate CAPTAIN;

    public EntityEquipmentPredicate(Optional<ItemPredicate> optional, Optional<ItemPredicate> optional2, Optional<ItemPredicate> optional3, Optional<ItemPredicate> optional4, Optional<ItemPredicate> optional5, Optional<ItemPredicate> optional6) {
        this.head = optional;
        this.chest = optional2;
        this.legs = optional3;
        this.feet = optional4;
        this.mainhand = optional5;
        this.offhand = optional6;
    }

    static Optional<EntityEquipmentPredicate> of(Optional<ItemPredicate> optional, Optional<ItemPredicate> optional2, Optional<ItemPredicate> optional3, Optional<ItemPredicate> optional4, Optional<ItemPredicate> optional5, Optional<ItemPredicate> optional6) {
        return optional.isEmpty() && optional2.isEmpty() && optional3.isEmpty() && optional4.isEmpty() && optional5.isEmpty() && optional6.isEmpty() ? Optional.empty() : Optional.of(new EntityEquipmentPredicate(optional, optional2, optional3, optional4, optional5, optional6));
    }

    public boolean matches(@Nullable Entity entity) {
        if (entity instanceof LivingEntity livingEntity2) {
            if (this.head.isPresent() && !((ItemPredicate)this.head.get()).matches(livingEntity2.getItemBySlot(EquipmentSlot.HEAD))) {
                return false;
            } else if (this.chest.isPresent() && !((ItemPredicate)this.chest.get()).matches(livingEntity2.getItemBySlot(EquipmentSlot.CHEST))) {
                return false;
            } else if (this.legs.isPresent() && !((ItemPredicate)this.legs.get()).matches(livingEntity2.getItemBySlot(EquipmentSlot.LEGS))) {
                return false;
            } else if (this.feet.isPresent() && !((ItemPredicate)this.feet.get()).matches(livingEntity2.getItemBySlot(EquipmentSlot.FEET))) {
                return false;
            } else if (this.mainhand.isPresent() && !((ItemPredicate)this.mainhand.get()).matches(livingEntity2.getItemBySlot(EquipmentSlot.MAINHAND))) {
                return false;
            } else {
                return !this.offhand.isPresent() || ((ItemPredicate)this.offhand.get()).matches(livingEntity2.getItemBySlot(EquipmentSlot.OFFHAND));
            }
        } else {
            return false;
        }
    }

    public Optional<ItemPredicate> head() {
        return this.head;
    }

    public Optional<ItemPredicate> chest() {
        return this.chest;
    }

    public Optional<ItemPredicate> legs() {
        return this.legs;
    }

    public Optional<ItemPredicate> feet() {
        return this.feet;
    }

    public Optional<ItemPredicate> mainhand() {
        return this.mainhand;
    }

    public Optional<ItemPredicate> offhand() {
        return this.offhand;
    }

    static {
        CAPTAIN = new EntityEquipmentPredicate(ItemPredicate.Builder.item().of(Items.WHITE_BANNER).hasNbt(Raid.getLeaderBannerInstance().getTag()).build(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }

    public static class Builder {
        private Optional<ItemPredicate> head = Optional.empty();
        private Optional<ItemPredicate> chest = Optional.empty();
        private Optional<ItemPredicate> legs = Optional.empty();
        private Optional<ItemPredicate> feet = Optional.empty();
        private Optional<ItemPredicate> mainhand = Optional.empty();
        private Optional<ItemPredicate> offhand = Optional.empty();

        public static Builder equipment() {
            return new Builder();
        }

        public Builder head(ItemPredicate.Builder builder) {
            this.head = builder.build();
            return this;
        }

        public Builder chest(ItemPredicate.Builder builder) {
            this.chest = builder.build();
            return this;
        }

        public Builder legs(ItemPredicate.Builder builder) {
            this.legs = builder.build();
            return this;
        }

        public Builder feet(ItemPredicate.Builder builder) {
            this.feet = builder.build();
            return this;
        }

        public Builder mainhand(ItemPredicate.Builder builder) {
            this.mainhand = builder.build();
            return this;
        }

        public Builder offhand(ItemPredicate.Builder builder) {
            this.offhand = builder.build();
            return this;
        }

        public Optional<EntityEquipmentPredicate> build() {
            return EntityEquipmentPredicate.of(this.head, this.chest, this.legs, this.feet, this.mainhand, this.offhand);
        }
    }
}

