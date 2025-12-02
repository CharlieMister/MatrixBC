/*
 * MatrixBC root configuration.
 *
 * This configuration is intended to coordinate MatrixBC-specific extensions
 * (such as the MOTD module) without going through the standard Velocity
 * plugin configuration paths.
 *
 * The file is stored at: matrix/motd/matrix.config
 * and uses a simple Java properties-style format:
 *
 *   motd.enabled=true
 *   motd.text=<#09add3>MatrixBC Proxy
 *   motd.appendOnlineCount=false
 */

package com.velocitypowered.proxy.matrix.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class MatrixConfig {

  private static final Logger LOGGER = LogManager.getLogger(MatrixConfig.class);

  private static final String MOTD_ENABLED_KEY = "motd.enabled";
  private static final String MOTD_TEXT_KEY = "motd.text";
  private static final String MOTD_APPEND_ONLINE_KEY = "motd.appendOnlineCount";

  private final boolean motdEnabled;
  private final String motdText;
  private final boolean motdAppendOnlineCount;

  private final Path directory;
  private final Path configPath;

  private MatrixConfig(boolean motdEnabled, String motdText, boolean motdAppendOnlineCount,
      Path directory, Path configPath) {
    this.motdEnabled = motdEnabled;
    this.motdText = motdText;
    this.motdAppendOnlineCount = motdAppendOnlineCount;
    this.directory = directory;
    this.configPath = configPath;
  }

  /**
   * Load the Matrix configuration from disk, creating it with defaults if it
   * does not yet exist.
   */
  public static MatrixConfig load() {
    Path dir = Path.of("matrix", "motd");
    Path file = dir.resolve("matrix.config");

    Properties props = new Properties();

    try {
      if (Files.notExists(dir)) {
        Files.createDirectories(dir);
      }

      if (Files.exists(file)) {
        try (InputStream in = Files.newInputStream(file)) {
          props.load(in);
        }
      } else {
        // Initialize with sensible defaults for first startup.
        props.setProperty(MOTD_ENABLED_KEY, "true");
        props.setProperty(MOTD_TEXT_KEY, "<#09add3>MatrixBC Proxy");
        props.setProperty(MOTD_APPEND_ONLINE_KEY, "false");

        try (OutputStream out = Files.newOutputStream(file)) {
          props.store(out, "MatrixBC configuration");
        }
      }
    } catch (IOException e) {
      LOGGER.error("Unable to load or create MatrixBC configuration at {}", file, e);
    }

    boolean motdEnabled = Boolean.parseBoolean(
        props.getProperty(MOTD_ENABLED_KEY, "true"));
    String motdText = Objects.requireNonNullElse(
        props.getProperty(MOTD_TEXT_KEY, "<#09add3>MatrixBC Proxy"),
        "<#09add3>MatrixBC Proxy");
    boolean motdAppendOnlineCount = Boolean.parseBoolean(
        props.getProperty(MOTD_APPEND_ONLINE_KEY, "false"));

    return new MatrixConfig(motdEnabled, motdText, motdAppendOnlineCount, dir, file);
  }

  public boolean isMotdEnabled() {
    return motdEnabled;
  }

  public String getMotdText() {
    return motdText;
  }

  public boolean isMotdAppendOnlineCount() {
    return motdAppendOnlineCount;
  }

  public Path getDirectory() {
    return directory;
  }

  public Path getConfigPath() {
    return configPath;
  }
}

