/*
 * MatrixBC MOTD core component.
 *
 * This component customizes the server list MOTD based on the MatrixBC
 * configuration (matrix/motd/matrix.config).
 */

package com.velocitypowered.proxy.matrix.motd;

import com.velocitypowered.api.proxy.server.ServerPing;
import com.velocitypowered.proxy.VelocityServer;
import com.velocitypowered.proxy.component.PingComponent;
import com.velocitypowered.proxy.connection.util.VelocityInboundConnection;
import com.velocitypowered.proxy.matrix.config.MatrixConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class MatrixMotdComponent implements PingComponent {

  private static final Logger LOGGER = LogManager.getLogger(MatrixMotdComponent.class);
  private static final MiniMessage MINI = MiniMessage.miniMessage();

  private final VelocityServer server;
  private final MatrixConfig config;

  public MatrixMotdComponent(VelocityServer server, MatrixConfig config) {
    this.server = server;
    this.config = config;
  }

  @Override
  public ServerPing apply(ServerPing original, VelocityInboundConnection connection) {
    if (!config.isMotdEnabled()) {
      return original;
    }

    Component description = original.getDescriptionComponent();

    // If a custom MOTD text is configured, prefer that over the existing one.
    String motdText = config.getMotdText();
    if (motdText != null && !motdText.isEmpty()) {
      try {
        description = MINI.deserialize(motdText);
      } catch (Exception e) {
        // Don't break the ping if there is a formatting error; log and fall back.
        LOGGER.error("Failed to parse MatrixBC MOTD from configuration, using original MOTD", e);
      }
    }

    if (description == null) {
      // Fall back to the proxy's configured MOTD if everything else failed.
      description = server.getConfiguration().getMotd();
    }

    if (config.isMotdAppendOnlineCount()) {
      int online = server.getPlayerCount();
      int max = server.getConfiguration().getShowMaxPlayers();
      Component suffix = MINI.deserialize(
          "<gray> [" + online + "/" + max + "]</gray>");
      description = description.append(suffix);
    }

    return original.asBuilder()
        .description(description)
        .build();
  }
}

