package me.internalizable.fnaf;

import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.io.adapter.PacketAdapters;
import com.hypixel.hytale.server.core.io.adapter.PacketWatcher;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import me.internalizable.fnaf.command.FnafCommand;
import org.checkerframework.checker.nullness.compatqual.NonNullDecl;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

public class FnafHytale extends JavaPlugin {

    private final ConcurrentHashMap<UUID, Boolean> CROUCH_MAP = new ConcurrentHashMap<UUID, Boolean>();

    public FnafHytale(@NonNullDecl JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        getLogger().at(Level.INFO).log("Setting up initial boostrap.");
        getCommandRegistry().registerCommand(new FnafCommand());

        PacketAdapters.registerInbound((PacketWatcher) (packetHandler, packet) -> {
            // Log all inbound packets
            String packetName = packet.getClass().getSimpleName();
            String packetSize = "N/A";

            try {
                String packetString = packet.toString();
                packetSize = String.valueOf(packetString.length()) + " chars (approx)";
            } catch (Exception e) {
                packetSize = "Unable to calculate";
            }

            System.out.println("[INBOUND] Packet: " + packetName + " | Size: " + packetSize);
        });

    }

}
