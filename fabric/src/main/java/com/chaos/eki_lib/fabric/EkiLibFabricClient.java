package com.chaos.eki_lib.fabric;

import com.chaos.eki_lib.client.EkiLibClient;
import net.fabricmc.api.ClientModInitializer;

/** Fabric "client" entrypoint. */
public class EkiLibFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EkiLibClient.init();
    }
}
