package com.chaos.eki_lib.forge;

import com.chaos.eki_lib.client.EkiLibClient;

/** client part of {@link EkiLibForge#init()} (Fabric: the "client" entrypoint) */
final class EkiLibForgeClient {
    private EkiLibForgeClient() {
    }

    static void init() {
        EkiLibClient.init();
    }
}
