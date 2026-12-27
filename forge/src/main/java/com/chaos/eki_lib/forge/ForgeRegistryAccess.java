package com.chaos.eki_lib.forge;

/**
 * Opens the registries for the Eki Lib init (and the init of mods built on it, through
 * com.chaos.eki_lib.platform.EkiLibPlatform#openRegistries) and closes them again, as
 * RealTrainMod:Reborn's Forge glue does for its own init: the Forge registry and the
 * vanilla wrapper are unfrozen when they are frozen now, and frozen again afterwards.
 */
final class ForgeRegistryAccess {
    private ForgeRegistryAccess() {
    }

    private static int depth;
    private static Runnable closeAll;

    /**
     * unfreezes the vanilla registries (Forge registry + vanilla wrapper); the result freezes them again. Re-entrant:
     * a nested call only counts, the outermost close freezes. Main thread only (FMLConstructModEvent work).
     */
    static synchronized Runnable openRegistries() {
        if (depth++ == 0) {
            closeAll = unfreeze();
        }
        boolean[] closed = {false};
        return () -> {
            synchronized (ForgeRegistryAccess.class) {
                if (closed[0]) return;
                closed[0] = true;
                if (--depth == 0) {
                    Runnable c = closeAll;
                    closeAll = null;
                    c.run();
                }
            }
        };
    }

    /** true while {@link #openRegistries()} holds the registries open */
    static synchronized boolean isOpen() {
        return depth > 0;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Runnable unfreeze() {
        java.util.List<Runnable> close = new java.util.ArrayList<>();
        for (net.minecraft.core.Registry<?> r : net.minecraft.core.registries.BuiltInRegistries.REGISTRY) {
            net.minecraft.resources.ResourceLocation key = ((net.minecraft.core.Registry) net.minecraft.core.registries.BuiltInRegistries.REGISTRY).getKey(r);
            net.minecraftforge.registries.ForgeRegistry<?> fr = key == null ? null : net.minecraftforge.registries.RegistryManager.ACTIVE.getRegistry(key);
            if (fr != null && fr.isLocked()) {
                fr.unfreeze();
                close.add(fr::freeze);
            }
            // only a registry that is frozen now is unfrozen and frozen again: during mod construction Forge has the
            // vanilla registries open already, and other mods (AE2, ...) hold intrusive holders of blocks they register
            // later in RegisterEvent, so freezing such a registry here fails ("Some intrusive holders were not registered")
            if (r instanceof net.minecraft.core.MappedRegistry<?> m && isFrozen(m)) {
                m.unfreeze();
                close.add(() -> {
                    try {
                        m.freeze();
                    } catch (IllegalStateException e) {
                        com.chaos.eki_lib.EkiLib.LOGGER.error("[forge] {}: unregistered intrusive holders {}", key, unregisteredHolders(m));
                        throw e;
                    }
                });
            }
        }
        return () -> close.forEach(Runnable::run);
    }

    private static java.lang.reflect.Field frozenField;

    private static java.lang.reflect.Method wrapperIsFrozen;

    /**
     * MappedRegistry#frozen (the only boolean instance field; no getter, SRG name in production), or for Forge's
     * NamespacedWrapper (the vanilla registries under Forge) its own frozen flag as well: the wrapper checks only its own
     * flag when a holder is made. In the dev run (Architectury transformer) the wrappers are frozen while the vanilla flag
     * is not during mod construction ("Registry is already frozen" on register); a production Forge game has both
     * open at that point, so nothing changes there. Unreadable: true = as before.
     */
    private static boolean isFrozen(net.minecraft.core.MappedRegistry<?> m) {
        return vanillaFrozen(m) || wrapperFrozen(m);
    }

    /**
     * NamespacedWrapper#isFrozen (package private, Forge's own name in production too) for NamespacedWrapper and its
     * subclass NamespacedDefaultedWrapper (block, item, entity type, ...); false for other registries
     */
    private static boolean wrapperFrozen(net.minecraft.core.MappedRegistry<?> m) {
        Class<?> w = m.getClass();
        while (w != null && !w.getName().equals("net.minecraftforge.registries.NamespacedWrapper")) {
            w = w.getSuperclass();
        }
        if (w == null) {
            return false;
        }
        try {
            java.lang.reflect.Method im = wrapperIsFrozen;
            if (im == null) {
                im = w.getDeclaredMethod("isFrozen");
                im.setAccessible(true);
                wrapperIsFrozen = im;
            }
            return (Boolean) im.invoke(m);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return true;
        }
    }

    private static boolean vanillaFrozen(net.minecraft.core.MappedRegistry<?> m) {
        try {
            java.lang.reflect.Field f = frozenField;
            if (f == null) {
                for (java.lang.reflect.Field c : net.minecraft.core.MappedRegistry.class.getDeclaredFields()) {
                    if (c.getType() == boolean.class && !java.lang.reflect.Modifier.isStatic(c.getModifiers())) {
                        c.setAccessible(true);
                        f = c;
                        break;
                    }
                }
                if (f == null) {
                    return true;
                }
                frozenField = f;
            }
            return f.getBoolean(m);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return true;
        }
    }

    private static String unregisteredHolders(net.minecraft.core.MappedRegistry<?> m) {
        try {
            for (Class<?> c = m.getClass(); c != null; c = c.getSuperclass()) {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    if (f.getName().equals("unregisteredIntrusiveHolders")) {
                        f.setAccessible(true);
                        Object map = f.get(m);
                        if (map instanceof java.util.Map<?, ?> mm) {
                            StringBuilder sb = new StringBuilder();
                            mm.keySet().forEach(k -> sb.append(k.getClass().getName()).append(' '));
                            return sb.toString();
                        }
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            return e.toString();
        }
        return "?";
    }
}
