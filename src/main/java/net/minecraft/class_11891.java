package net.minecraft;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.client.util.Model;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class class_11891 extends class_11890 {
    protected static final TrackedData<Either<class_11892, ProfileComponent>> field_62516 = DataTracker.registerData(
        class_11891.class, TrackedDataHandlerRegistry.field_62501
    );
    private static final byte field_62517 = (byte)Arrays.stream(PlayerModelPart.values()).mapToInt(PlayerModelPart::getBitFlag).reduce(0, (i, j) -> i | j);
    private static final Codec<Byte> field_62518 = PlayerModelPart.field_62532
        .listOf()
        .xmap(
            list -> (byte)list.stream().mapToInt(PlayerModelPart::getBitFlag).reduce(field_62517, (i, j) -> i & ~j),
            byte_ -> Arrays.stream(PlayerModelPart.values()).filter(playerModelPart -> (byte_ & playerModelPart.getBitFlag()) == 0).toList()
        );
    private static final class_11892 field_62519 = new class_11892(
        Identifier.ofVanilla("entity/player/wide/steve"), Optional.empty(), Optional.empty(), Model.WIDE
    );
    private static final String field_62520 = "profile";
    private static final String field_62521 = "hidden_layers";
    private static final String field_62522 = "main_hand";

    public class_11891(EntityType<class_11891> entityType, World world) {
        super(entityType, world);
        this.dataTracker.set(field_62514, field_62517);
    }

    protected class_11891(World world) {
        this(EntityType.MANNEQUIN, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(field_62516, Either.left(field_62519));
    }

    protected Either<class_11892, ProfileComponent> method_74104() {
        return this.dataTracker.get(field_62516);
    }

    private void method_74098(Either<class_11892, ProfileComponent> either) {
        this.dataTracker.set(field_62516, either);
    }

    @Override
    protected void writeCustomData(WriteView view) {
        super.writeCustomData(view);
        view.put("profile", class_11892.field_62525, this.method_74104());
        view.put("hidden_layers", field_62518, this.dataTracker.get(field_62514));
        view.put("main_hand", Arm.CODEC, this.getMainArm());
    }

    @Override
    protected void readCustomData(ReadView view) {
        super.readCustomData(view);
        view.read("profile", class_11892.field_62525).ifPresent(this::method_74098);
        view.read("hidden_layers", field_62518).ifPresent(byte_ -> this.dataTracker.set(field_62514, byte_));
        view.read("main_hand", Arm.CODEC).ifPresent(this::method_74090);
    }
}

