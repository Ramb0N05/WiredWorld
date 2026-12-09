package com.wiredworld;

import com.wiredworld.config.WiredWorldConfig;
import net.neoforged.fml.loading.FMLPaths;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LoggerContext;
import org.apache.logging.log4j.core.appender.FileAppender;
import org.apache.logging.log4j.core.config.AppenderRef;
import org.apache.logging.log4j.core.config.Configuration;
import org.apache.logging.log4j.core.config.LoggerConfig;
import org.apache.logging.log4j.core.layout.PatternLayout;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Mod-specific log file (REQ-LOG-01): logs/wiredworld/wiredworld.log inside the
 * game directory. A dedicated log4j logger with additivity=false writes there,
 * so mod entries never duplicate into the vanilla logs/latest.log. Additional
 * debug output is gated behind [logging] debugLogging (REQ-LOG-02).
 */
public final class ModLog {

    public static final String FILE_LOGGER_NAME = "WiredWorldFile";
    private static final Logger FILE_LOGGER = LogManager.getLogger(FILE_LOGGER_NAME);
    private static final Logger FALLBACK = LogManager.getLogger("WiredWorld");
    private static volatile boolean initialized;

    private ModLog() {
    }

    /** Installs the file appender once; safe to call on both dists. */
    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        try {
            Path dir = FMLPaths.GAMEDIR.get().resolve("logs").resolve("wiredworld");
            Files.createDirectories(dir);
            Path file = dir.resolve("wiredworld.log");
            LoggerContext context = (LoggerContext) LogManager.getContext(false);
            Configuration configuration = context.getConfiguration();
            PatternLayout layout = PatternLayout.newBuilder()
                    .setConfiguration(configuration)
                    .withPattern("[%d{yyyy-MM-dd HH:mm:ss}] [%t/%level] %msg%n")
                    .build();
            FileAppender appender = FileAppender.newBuilder()
                    .setConfiguration(configuration)
                    .setName("WiredWorldFileAppender")
                    .withFileName(file.toString())
                    .withAppend(true)
                    .setLayout(layout)
                    .build();
            appender.start();
            configuration.addAppender(appender);
            AppenderRef ref = AppenderRef.createByName("WiredWorldFileAppender", Level.ALL, null);
            LoggerConfig loggerConfig = LoggerConfig.createLogger(false, Level.ALL, FILE_LOGGER_NAME,
                    "true", new AppenderRef[]{ref}, null, configuration, null);
            loggerConfig.addAppender(appender, Level.ALL, null);
            configuration.addLogger(FILE_LOGGER_NAME, loggerConfig);
            context.updateLoggers();
            info("mod log initialized at " + file.toAbsolutePath());
        } catch (Throwable t) {
            FALLBACK.error("[WiredWorld] failed to initialize mod log file", t);
        }
    }

    public static void info(String message) {
        FILE_LOGGER.info(message);
    }

    public static void warn(String message) {
        FILE_LOGGER.warn(message);
    }

    public static void error(String message, Throwable t) {
        FILE_LOGGER.error(message, t);
    }

    /** Debug output, only while [logging] debugLogging is enabled (REQ-LOG-02). */
    public static void debug(String message) {
        if (debugEnabled()) {
            FILE_LOGGER.info("[DEBUG] " + message);
        }
    }

    public static boolean debugEnabled() {
        try {
            return WiredWorldConfig.common != null && WiredWorldConfig.common.debugLogging.get();
        } catch (IllegalStateException configNotLoaded) {
            return false;
        }
    }
}
