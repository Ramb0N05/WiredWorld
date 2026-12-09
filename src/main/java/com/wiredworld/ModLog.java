package com.wiredworld;

import com.wiredworld.config.WiredWorldConfig;
import net.neoforged.fml.loading.FMLPaths;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Mod-specific log file (REQ-LOG-01): logs/wiredworld/wiredworld.log inside the
 * game directory, written with plain java.nio so it never duplicates into the
 * vanilla logs/latest.log. Additional debug output is gated behind
 * [logging] debugLogging (REQ-LOG-02).
 */
public final class ModLog {

    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static volatile BufferedWriter writer;
    private static volatile Path logFile;

    private ModLog() {
    }

    /** Opens the mod log file once; safe to call on both dists. */
    public static synchronized void init() {
        if (writer != null) {
            return;
        }
        try {
            Path dir = FMLPaths.GAMEDIR.get().resolve("logs").resolve("wiredworld");
            Files.createDirectories(dir);
            logFile = dir.resolve("wiredworld.log");
            writer = Files.newBufferedWriter(logFile, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            info("mod log initialized at " + logFile.toAbsolutePath());
        } catch (Throwable t) {
            org.apache.logging.log4j.LogManager.getLogger("WiredWorld")
                    .error("[WiredWorld] failed to initialize mod log file", t);
        }
    }

    public static void info(String message) {
        write("INFO", message, null);
    }

    public static void warn(String message) {
        write("WARN", message, null);
    }

    public static void error(String message, Throwable t) {
        write("ERROR", message, t);
    }

    /** Debug output, only while [logging] debugLogging is enabled (REQ-LOG-02). */
    public static void debug(String message) {
        if (debugEnabled()) {
            write("DEBUG", message, null);
        }
    }

    public static boolean debugEnabled() {
        try {
            return WiredWorldConfig.common != null && WiredWorldConfig.common.debugLogging.get();
        } catch (IllegalStateException configNotLoaded) {
            return false;
        }
    }

    private static synchronized void write(String level, String message, Throwable t) {
        BufferedWriter w = writer;
        if (w == null) {
            return;
        }
        try {
            w.write("[" + LocalDateTime.now().format(TIMESTAMP) + "] [" + level + "] " + message);
            w.newLine();
            if (t != null) {
                java.io.StringWriter sw = new java.io.StringWriter();
                t.printStackTrace(new java.io.PrintWriter(sw));
                for (String line : sw.toString().split("\n")) {
                    w.write("    " + line);
                    w.newLine();
                }
            }
            w.flush();
        } catch (IOException e) {
            // Never let logging break the game.
        }
    }
}
