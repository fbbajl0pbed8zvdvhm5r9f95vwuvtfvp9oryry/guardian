package net.minecraft.entity.decoration;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class MannequinEntity extends PlayerLikeEntity {
    protected static final TrackedData<Either<MannequinInfo, ProfileComponent>> PROFILE = DataTracker.registerData(
        MannequinEntity.class, TrackedDataHandlerRegistry.MANNEQUIN_PROFILE
    );
    private static final byte ALL_MODEL_PARTS = (byte)Arrays.stream(PlayerModelPart.values())
        .mapToInt(PlayerModelPart::getBitFlag)
        .reduce(0, (flagL, flagR) -> flagL | flagR);
    private static final Codec<Byte> MODEL_PARTS_CODEC = PlayerModelPart.CODEC
        .listOf()
        .xmap(
            parts -> (byte)parts.stream().mapToInt(PlayerModelPart::getBitFlag).reduce(ALL_MODEL_PARTS, (flagL, flagR) -> flagL & ~flagR),
            bitFlag -> Arrays.stream(PlayerModelPart.values()).filter(part -> (bitFlag & part.getBitFlag()) == 0).toList()
        );
    public static final MannequinInfo DEFAULT_INFO = new MannequinInfo(
        Identifier.ofVanilla("entity/player/wide/steve"), Optional.empty(), Optional.empty(), PlayerSkinType.WIDE
    );
    protected static EntityType.EntityFactory<MannequinEntity> FACTORY = MannequinEntity::new;
    private static final String PROFILE_KEY = "profile";
    private static final String HIDDEN_LAYERS_KEY = "hidden_layers";
    private static final String MAIN_HAND_KEY = "main_hand";

    public MannequinEntity(EntityType<MannequinEntity> entityType, World world) {
        super(entityType, world);
        this.dataTracker.set(PLAYER_MODE_CUSTOMIZATION_ID, ALL_MODEL_PARTS);
    }

    protected MannequinEntity(World world) {
        this(EntityType.MANNEQUIN, world);
    }

    @Nullable
    public static MannequinEntity create(EntityType<MannequinEntity> type, World world) {
        return FACTORY.create(type, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(PROFILE, Either.left(DEFAULT_INFO));
    }

    protected Either<MannequinInfo, ProfileComponent> getMannequinProfile() {
        return this.dataTracker.get(PROFILE);
    }

    private void setMannequinProfile(Either<MannequinInfo, ProfileComponent> profile) {
        this.dataTracker.set(PROFILE, profile);
    }

    @Override
    protected void writeCustomData(WriteView view) {
        super.writeCustomData(view);
        view.put("profile", MannequinInfo.OR_PROFILE_CODEC, this.getMannequinProfile());
        view.put("hidden_layers", MODEL_PARTS_CODEC, this.dataTracker.get(PLAYER_MODE_CUSTOMIZATION_ID));
        view.put("main_hand", Arm.CODEC, this.getMainArm());
    }

    @Override
    protected void readCustomData(ReadView view) {
        super.readCustomData(view);
        view.read("profile", MannequinInfo.OR_PROFILE_CODEC).ifPresent(this::setMannequinProfile);
        view.read("hidden_layers", MODEL_PARTS_CODEC).ifPresent(id -> this.dataTracker.set(PLAYER_MODE_CUSTOMIZATION_ID, id));
        view.read("main_hand", Arm.CODEC).ifPresent(this::setMainArm);
    }
}

