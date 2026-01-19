package me.internalizable.fnaf.component;

import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import me.internalizable.fnaf.FnafAction;

import javax.annotation.Nonnull;
import java.util.function.Supplier;

/**
 * Component responsible for the light button panel in the FNAF office.
 * Manages the visual state of the door/light button panel which changes based on:
 * - Whether the door is open or closed
 * - Whether the light is on or off
 *
 * This component is reusable for both left and right sides.
 */
public final class LightButtonComponent implements OfficeComponent {

    /**
     * Represents which side of the office this light button is on.
     */
    public enum Side {
        LEFT("Left", FnafAction.ToggleLeftLight),
        RIGHT("Right", FnafAction.ToggleRightLight);

        private final String prefix;
        private final FnafAction toggleAction;

        Side(String prefix, FnafAction toggleAction) {
            this.prefix = prefix;
            this.toggleAction = toggleAction;
        }

        public String getPrefix() {
            return prefix;
        }

        public FnafAction getToggleAction() {
            return toggleAction;
        }
    }

    private final Side side;
    private final String buttonId;
    private final Supplier<Boolean> doorOpenSupplier;

    // State IDs for the 4 combinations
    private final String doorOpenLightOff;
    private final String doorOpenLightOn;
    private final String doorClosedLightOff;
    private final String doorClosedLightOn;

    private boolean lightOn = false;
    private boolean doorOpen = true;
    private String currentStateId;
    private boolean needsUpdate = false;

    /**
     * Creates a new light button component.
     *
     * @param side which side of the office (LEFT or RIGHT)
     * @param doorOpenSupplier supplier that returns true if the door is currently open
     */
    public LightButtonComponent(@Nonnull Side side, @Nonnull Supplier<Boolean> doorOpenSupplier) {
        this.side = side;
        this.doorOpenSupplier = doorOpenSupplier;
        this.buttonId = "#" + side.getPrefix() + "LightButton";

        String prefix = "#" + side.getPrefix() + "Light";
        this.doorOpenLightOff = prefix + "DoorOpenLightOff";
        this.doorOpenLightOn = prefix + "DoorOpenLightOn";
        this.doorClosedLightOff = prefix + "DoorClosedLightOff";
        this.doorClosedLightOn = prefix + "DoorClosedLightOn";

        // Initial state
        this.currentStateId = doorOpenLightOff;
    }

    @Override
    public void build(@Nonnull UICommandBuilder commands, @Nonnull UIEventBuilder events) {
        // Bind light button click event
        events.addEventBinding(
            CustomUIEventBindingType.Activating,
            buttonId,
            new EventData().append("Action", side.getToggleAction().name())
        );
    }

    @Override
    public boolean update(@Nonnull UICommandBuilder commands) {
        if (!needsUpdate) {
            return false;
        }

        // Hide current state
        commands.set(currentStateId + ".Visible", false);

        // Determine new state
        currentStateId = determineStateId();

        // Show new state
        commands.set(currentStateId + ".Visible", true);

        needsUpdate = false;
        return true;
    }

    private String determineStateId() {
        boolean isDoorOpen = doorOpenSupplier.get();

        if (isDoorOpen) {
            return lightOn ? doorOpenLightOn : doorOpenLightOff;
        } else {
            return lightOn ? doorClosedLightOn : doorClosedLightOff;
        }
    }

    /**
     * Toggles the light state and marks for update.
     */
    public void toggleLight() {
        lightOn = !lightOn;
        needsUpdate = true;
        System.out.println("[FNAF] " + side + " light toggled to: " + (lightOn ? "ON" : "OFF"));
    }

    /**
     * Called when the door state changes. Updates the visual state accordingly.
     *
     * @param isOpen true if the door is now open
     */
    public void onDoorStateChanged(boolean isOpen) {
        if (this.doorOpen != isOpen) {
            this.doorOpen = isOpen;
            needsUpdate = true;
        }
    }

    /**
     * Forces an update to be written to the given command builder.
     * Used for immediate updates outside the normal animation tick.
     *
     * @param commands the command builder to write to
     */
    public void forceUpdate(@Nonnull UICommandBuilder commands) {
        needsUpdate = true;
        update(commands);
    }

    /**
     * @return true if the light is currently on
     */
    public boolean isLightOn() {
        return lightOn;
    }

    /**
     * @return the side of the office this light button is on
     */
    public Side getSide() {
        return side;
    }
}

