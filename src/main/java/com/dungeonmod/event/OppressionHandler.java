package com.dungeonmod.event;

import com.dungeonmod.state.DungeonState;
import com.dungeonmod.util.IPlayerHeartData;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class OppressionHandler {

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(OppressionHandler::onServerTick);
    }

    private static void onServerTick(MinecraftServer server) {
        DungeonState state = DungeonState.getServerState(server);
        if (!state.heartAlive)
            return;

        long time = server.getOverworld().getTimeOfDay() % 24000;
        boolean isNight = time >= 13000 && time <= 23000;

        if (isNight && !state.nightlyEffectTriggered) {
            applyOppression(server, state);
            state.nightlyEffectTriggered = true;
            state.markDirty();
        } else if (!isNight && state.nightlyEffectTriggered) {
            state.nightlyEffectTriggered = false;
            state.markDirty();
        }
    }

    private static void applyOppression(MinecraftServer server, DungeonState state) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            double distance = Math.sqrt(player.squaredDistanceTo(state.anchorX, player.getY(), state.anchorZ));

            // Logic: Closest lose the most (e.g., 2 hearts / 4 health), furthest lose at
            // least something.
            // Decay scales from 4 health at 0 distance to 1 health at 10000 distance.
            int decay = 1;
            if (distance < 1000)
                decay = 4;
            else if (distance < 5000)
                decay = 2;

            IPlayerHeartData data = (IPlayerHeartData) player;
            data.addPermanentHearts(-decay);
            player.sendMessage(Text.literal("The Dungeon's oppression drains your life..."), true);

            if (data.getPermanentHearts() <= 0) {
                // TODO: Send to Purgatory
                player.sendMessage(Text.literal("You have succumbed to the oppression."), false);
            }
        }
    }
}
