package com.chaos.eki_lib.event;

import com.chaos.eki_lib.station.data.Station;
import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;

import java.util.List;

/**
 * Upstream posted this on the Forge event bus. Here (Architectury event): listen with
 * {@code EventStationChanged.EVENT.register(...)}.
 * As upstream, only {@link Client} is posted (by {@link com.chaos.eki_lib.api.EkiLibApi#markDirty()}).
 */
public class EventStationChanged {
    public static final Event<Listener> EVENT = EventFactory.createLoop(Listener.class);

    @FunctionalInterface
    public interface Listener {
        void onStationChanged(EventStationChanged event);
    }

    public static void post(EventStationChanged event) {
        EVENT.invoker().onStationChanged(event);
    }

    protected List<Station> newStations;

    private EventStationChanged(List<Station> newStations) {
        this.newStations = newStations;
    }

    public List<Station> getNewStations() {
        return newStations;
    }

    public static class Client extends EventStationChanged {
        public Client(List<Station> newStations) {
            super(newStations);
        }
    }

    public static class Server extends EventStationChanged {
        public Server(List<Station> newStations) {
            super(newStations);
        }
    }

    public static class Both extends EventStationChanged {
        public Both(List<Station> newStations) {
            super(newStations);
        }
    }
}
