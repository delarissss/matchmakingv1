package edu.rutmiit.demo.events;

public final class RoutingKeys {

    private RoutingKeys() {}

    public static final String EXCHANGE = "domain.events";

    public static final String PLAYER_JOINED   = "player.joined";
    public static final String PLAYER_LEFT     = "player.left";
    public static final String PLAYER_ENRICHED = "player.enriched";
    public static final String PLAYER_MMR_CHANGED = "player.mmr_changed";

    public static final String ROOM_CREATED        = "room.created";
    public static final String ROOM_STATUS_CHANGED = "room.status_changed";
    public static final String ROOM_DISBANDED      = "room.disbanded";
    public static final String ROOM_MATCH_STARTED  = "room.match_started";
    public static final String ROOM_FINISHED = "room.finished";

    public static final String ALL_PLAYER_EVENTS = "player.*";
    public static final String ALL_ROOM_EVENTS   = "room.*";
    public static final String ALL_EVENTS        = "#";
}
