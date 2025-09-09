package net.minecraft.world.entity.decoration;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class Mannequin extends Avatar {
    protected static final EntityDataAccessor<Either<MannequinProfile, ResolvableProfile>> DATA_PROFILE = SynchedEntityData.defineId(
        Mannequin.class, EntityDataSerializers.MANNEQUIN_PROFILE
    );
    private static final byte ALL_LAYERS = (byte)Arrays.stream(PlayerModelPart.values()).mapToInt(PlayerModelPart::getMask).reduce(0, (i, j) -> i | j);
    private static final Codec<Byte> LAYERS_CODEC = PlayerModelPart.CODEC
        .listOf()
        .xmap(
            list -> (byte)list.stream().mapToInt(PlayerModelPart::getMask).reduce(ALL_LAYERS, (i, j) -> i & ~j),
            byte_ -> Arrays.stream(PlayerModelPart.values()).filter(playerModelPart -> (byte_ & playerModelPart.getMask()) == 0).toList()
        );
    public static final MannequinProfile DEFAULT_PROFILE = new MannequinProfile(
        ResourceLocation.withDefaultNamespace("entity/player/wide/steve"), Optional.empty(), Optional.empty(), PlayerModelType.WIDE
    );
    protected static EntityType.EntityFactory<Mannequin> constructor = Mannequin::new;
    private static final String PROFILE_FIELD = "profile";
    private static final String HIDDEN_LAYERS_FIELD = "hidden_layers";
    private static final String MAIN_HAND_FIELD = "main_hand";

    public Mannequin(EntityType<Mannequin> entityType, Level level) {
        super(entityType, level);
        this.entityData.set(DATA_PLAYER_MODE_CUSTOMISATION, ALL_LAYERS);
    }

    protected Mannequin(Level level) {
        this(EntityType.MANNEQUIN, level);
    }

    @Nullable
    public static Mannequin create(EntityType<Mannequin> entityType, Level level) {
        return constructor.create(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PROFILE, Either.left(DEFAULT_PROFILE));
    }

    protected Either<MannequinProfile, ResolvableProfile> getProfile() {
        return this.entityData.get(DATA_PROFILE);
    }

    private void setProfile(Either<MannequinProfile, ResolvableProfile> either) {
        this.entityData.set(DATA_PROFILE, either);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput) {
        super.addAdditionalSaveData(valueOutput);
        valueOutput.store("profile", MannequinProfile.PLAYER_OR_MANNEQUIN_CODEC, this.getProfile());
        valueOutput.store("hidden_layers", LAYERS_CODEC, this.entityData.get(DATA_PLAYER_MODE_CUSTOMISATION));
        valueOutput.store("main_hand", HumanoidArm.CODEC, this.getMainArm());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput valueInput) {
        super.readAdditionalSaveData(valueInput);
        valueInput.read("profile", MannequinProfile.PLAYER_OR_MANNEQUIN_CODEC).ifPresent(this::setProfile);
        valueInput.read("hidden_layers", LAYERS_CODEC).ifPresent(byte_ -> this.entityData.set(DATA_PLAYER_MODE_CUSTOMISATION, byte_));
        valueInput.read("main_hand", HumanoidArm.CODEC).ifPresent(this::setMainArm);
    }
}

