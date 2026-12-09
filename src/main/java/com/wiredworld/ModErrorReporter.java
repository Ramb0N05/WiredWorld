package com.wiredworld;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
//? if >=26.1 {
import net.minecraft.server.permissions.Permissions;
//?}
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central error handling: every mod error is logged with a full stack trace and
 * reported in chat to admins (command permission tier and above). Errors never
 * propagate into the server tick loop or crash the game. Chat reports are
 * throttled per context so a persistent failure cannot spam the chat.
 */
public final class ModErrorReporter {

    private static final Logger LOGGER = LogManager.getLogger("WiredWorld");
    private static final long CHAT_THROTTLE_MS = 30_000L;
    private static final Map<String, Long> LAST_CHAT = new ConcurrentHashMap<>();

    private ModErrorReporter() {
    }

    /** Log the error and notify admins in chat (throttled per context). */
    public static void report(MinecraftServer server, String context, Throwable t) {
        LOGGER.error("[WiredWorld] {} failed: {}", context, t.toString(), t);
        ModLog.error("[WiredWorld] " + context + " failed: " + t, t);
        if (server == null) {
            return;
        }
        long now = System.currentTimeMillis();
        Long last = LAST_CHAT.get(context);
        if (last != null && now - last < CHAT_THROTTLE_MS) {
            return;
        }
        LAST_CHAT.put(context, now);
        Component message = Component.literal("[WiredWorld] " + context + ": " + t)
                .withStyle(ChatFormatting.RED);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            //? if >=26.1 {
            if (player.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            //?} else {
            /*if (player.hasPermissions(2)) {
            *///?}
                player.sendSystemMessage(message);
            }
        }
    }

    /** Log only (no server context available, e.g. during early startup). */
    public static void report(String context, Throwable t) {
        report(null, context, t);
    }
}
