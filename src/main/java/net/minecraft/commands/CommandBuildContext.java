package net.minecraft.commands;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;

public interface CommandBuildContext {
    <T> HolderLookup<T> holderLookup(ResourceKey<? extends Registry<T>> var1);

    static CommandBuildContext simple(final HolderLookup.Provider provider, final FeatureFlagSet featureFlagSet) {
        return new CommandBuildContext() {
            public <T> HolderLookup<T> holderLookup(ResourceKey<? extends Registry<T>> resourceKey) {
                return provider.lookupOrThrow(resourceKey).filterFeatures(featureFlagSet);
            }
        };
    }

    static Configurable configurable(final RegistryAccess registryAccess, final FeatureFlagSet featureFlagSet) {
        return new Configurable() {
            MissingTagAccessPolicy missingTagAccessPolicy;

            {
                this.missingTagAccessPolicy = CommandBuildContext.MissingTagAccessPolicy.FAIL;
            }

            public void missingTagAccessPolicy(MissingTagAccessPolicy missingTagAccessPolicy) {
                this.missingTagAccessPolicy = missingTagAccessPolicy;
            }

            public <T> HolderLookup<T> holderLookup(ResourceKey<? extends Registry<T>> resourceKey) {
                Registry<T> registry = registryAccess.registryOrThrow(resourceKey);
                final HolderLookup.RegistryLookup<T> registryLookup = registry.asLookup();
                final HolderLookup.RegistryLookup<T> registryLookup2 = registry.asTagAddingLookup();
                HolderLookup.RegistryLookup<T> registryLookup3 = new HolderLookup.RegistryLookup.Delegate<T>() {
                    protected HolderLookup.RegistryLookup<T> parent() {
                        HolderLookup.RegistryLookup var10000;
                        switch (missingTagAccessPolicy) {
                            case FAIL:
                                var10000 = registryLookup;
                                break;
                            case CREATE_NEW:
                                var10000 = registryLookup2;
                                break;
                            default:
                                throw new IncompatibleClassChangeError();
                        }

                        return var10000;
                    }
                };
                return registryLookup3.filterFeatures(featureFlagSet);
            }
        };
    }

    public interface Configurable extends CommandBuildContext {
        void missingTagAccessPolicy(MissingTagAccessPolicy var1);
    }

    public static enum MissingTagAccessPolicy {
        CREATE_NEW,
        FAIL;
    }
}

