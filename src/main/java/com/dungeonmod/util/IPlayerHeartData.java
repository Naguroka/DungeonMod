package com.dungeonmod.util;

public interface IPlayerHeartData {
    int getPermanentHearts();

    void setPermanentHearts(int amount);

    void addPermanentHearts(int amount);

    int getMaxPermanentHearts();

    void setMaxPermanentHearts(int amount);
}
