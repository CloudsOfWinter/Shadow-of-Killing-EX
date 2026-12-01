package com.clouds_of_winter.shadow_of_killing_ex.handlers;

public enum Faction {
    MONSTERS,
    PLAYERS,
    WITHER;

    public boolean isEnemy(Faction other) {
        return switch (this) {
            case MONSTERS -> other == PLAYERS;
            case WITHER -> true;
            default -> false;
        };
    }
}
