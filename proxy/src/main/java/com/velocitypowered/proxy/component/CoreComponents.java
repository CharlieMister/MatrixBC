/*
 * MatrixBC extension: central registry for core components.
 *
 * This keeps lightweight, built-in "components" that extend proxy behaviour
 * without going through the public plugin system. It is intentionally minimal
 * so that MatrixBC-specific features can hook into hot paths in a controlled
 * way.
 */

package com.velocitypowered.proxy.component;

import com.velocitypowered.api.proxy.server.ServerPing;
import com.velocitypowered.proxy.VelocityServer;
import com.velocitypowered.proxy.connection.util.VelocityInboundConnection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Registry and dispatch point for MatrixBC core components.
 */
public final class CoreComponents {

  private final VelocityServer server;
  private final List<PingComponent> pingComponents = new ArrayList<>();

  public CoreComponents(VelocityServer server) {
    this.server = server;
  }

  /**
   * Returns the backing {@link VelocityServer} instance.
   */
  public VelocityServer getServer() {
    return server;
  }

  /**
   * Register a ping component. Components are invoked in registration order.
   */
  public void addPingComponent(PingComponent component) {
    this.pingComponents.add(component);
  }

  /**
   * Returns an immutable snapshot of registered ping components.
   */
  public List<PingComponent> getPingComponents() {
    return Collections.unmodifiableList(pingComponents);
  }

  /**
   * Applies all registered ping components to the given {@link ServerPing}.
   */
  public ServerPing applyPingComponents(ServerPing original, VelocityInboundConnection connection) {
    ServerPing current = original;
    for (PingComponent component : pingComponents) {
      current = component.apply(current, connection);
    }
    return current;
  }
}

