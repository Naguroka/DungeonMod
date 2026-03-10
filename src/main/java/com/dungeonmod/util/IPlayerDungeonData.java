package com.dungeonmod.util;

public interface IPlayerDungeonData {
    int getCurrentFloor();

    void setCurrentFloor(int floor);

    int getMaxUnlockedFloor();

    void setMaxUnlockedFloor(int floor);
}
