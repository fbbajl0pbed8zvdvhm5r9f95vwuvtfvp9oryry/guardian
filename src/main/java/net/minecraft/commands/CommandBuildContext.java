package net.minecraft.commands;

import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.flag.FeatureFlagSet;

public final class CommandBuildContext {
    private final RegistryAccess registryAccess;
    private final FeatureFlagSet enabledFeatures;
    MissingTagAccessPolicy missingTagAccessPolicy;

    public CommandBuildContext(RegistryAccess registryAccess, FeatureFlagSet featureFlagSet) {
        this.missingTagAccessPolicy = CommandBuildContext.MissingTagAccessPolicy.FAIL;
        this.registryAccess = registryAccess;
        this.enabledFeatures = featureFlagSet;
    }

    public void missingTagAccessPolicy(MissingTagAccessPolicy missingTagAccessPolicy) {
        this.missingTagAccessPolicy = missingTagAccessPolicy;
    }

    public <T> HolderLookup<T> holderLookup(ResourceKey<? extends Registry<T>> resourceKey) {
        HolderLookup.RegistryLookup<T> registryLookup = new HolderLookup.RegistryLookup<T>(this.registryAccess.registryOrThrow(resourceKey)) {
            public Optional<HolderSet.Named<T>> get(TagKey<T> tagKey) {
                Optional var10000;
                switch (CommandBuildContext.this.missingTagAccessPolicy) {
                    case FAIL:
                        var10000 = this.registry.getTag(tagKey);
                        break;
                    case CREATE_NEW:
                        var10000 = Optional.of(this.registry.getOrCreateTag(tagKey));
                        break;
                    case RETURN_EMPTY:
                        Optional<HolderSet.Named<T>> optional = this.registry.getTag(tagKey);
                        var10000 = Optional.of((HolderSet.Named)optional.orElseGet(() -> {
                            return HolderSet.emptyNamed(this.registry, tagKey);
                        }));
                        break;
                    default:
                        throw new IncompatibleClassChangeError();
                }

                return var10000;
            }
        };
        return registryLookup.filterFeatures(this.enabledFeatures);
    }

    public static enum MissingTagAccessPolicy {
        CREATE_NEW,
        RETURN_EMPTY,
        FAIL;
    }
}

