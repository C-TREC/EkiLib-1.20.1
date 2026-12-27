package com.chaos.eki_lib.fabric;

import com.chaos.eki_lib.EkiLib;
import net.fabricmc.api.ModInitializer;

/** Fabric "main" entrypoint. */
public class EkiLibFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        EkiLib.init();
    }
}
