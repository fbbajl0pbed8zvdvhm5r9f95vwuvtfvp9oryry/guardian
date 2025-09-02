package net.minecraft;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.PlayerSkinCache;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class class_11903 extends class_11891 implements class_11901 {
    private static final Logger field_62579 = LogUtils.getLogger();
    private static final Text field_62580 = Text.translatable("entity.minecraft.mannequin.label");
    private final class_11902 field_62581 = new class_11902();
    @Nullable
    private CompletableFuture<Optional<SkinTextures>> field_62582;
    private SkinTextures field_62583;
    private final PlayerSkinCache field_62584;

    public class_11903(World world, PlayerSkinCache playerSkinCache) {
        super(world);
        this.field_62584 = playerSkinCache;
        this.field_62583 = DefaultSkinHelper.getSteve();
    }

    @Override
    public void tick() {
        super.tick();
        this.field_62581.method_74198(this.getPos(), this.getVelocity());
        if (this.field_62582 != null && this.field_62582.isDone()) {
            try {
                this.field_62582.get().ifPresent(skinTextures -> this.field_62583 = skinTextures);
                this.field_62582 = null;
            } catch (Exception exception) {
                field_62579.error("Error when trying to look up skin", exception);
            }
        }
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (data == field_62516) {
            this.method_74104()
                .ifRight(
                    profileComponent -> this.field_62582 = this.field_62584
                        .method_74320(profileComponent)
                        .thenApply(optional -> optional.map(PlayerSkinCache.Entry::getTextures))
                )
                .ifLeft(record -> this.field_62583 = method_74208(record));
        }
    }

    private static SkinTextures method_74208(class_11892 record) {
        return new SkinTextures(
            method_74207(record.texture()),
            null,
            record.capeTexture().map(class_11903::method_74207).orElse(null),
            record.elytraTexture().map(class_11903::method_74207).orElse(null),
            record.model(),
            false
        );
    }

    private static Identifier method_74207(Identifier identifier) {
        return identifier.withPath(string -> "textures/" + string + ".png");
    }

    @Override
    public class_11902 method_74192() {
        return this.field_62581;
    }

    @Override
    public SkinTextures getSkinTextures() {
        return this.field_62583;
    }

    @Nullable
    @Override
    public Text method_74193() {
        return field_62580;
    }

    @Nullable
    @Override
    public ParrotEntity.Variant method_74191(boolean bl) {
        return null;
    }

    @Override
    public boolean method_74194() {
        return false;
    }
}

