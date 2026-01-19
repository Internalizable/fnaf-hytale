package me.internalizable.fnaf.component;

import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;

import javax.annotation.Nonnull;

/**
 * Component responsible for the office background lighting in the FNAF office.
 * Manages the visibility of the office light overlays (left and right hallway lights).
 *
 * The base "no light" background is always visible, and this component
 * controls the light overlays that show when the player activates the lights.
 */
public final class OfficeLightingComponent implements OfficeComponent {

    private static final String LIGHT_LEFT_ID = "#OfficeLightLeft";
    private static final String LIGHT_RIGHT_ID = "#OfficeLightRight";

    private boolean leftLightOn = false;
    private boolean rightLightOn = false;
    private boolean leftNeedsUpdate = false;
    private boolean rightNeedsUpdate = false;

    @Override
    public void build(@Nonnull UICommandBuilder commands, @Nonnull UIEventBuilder events) {
        // Initial state is set in the .ui file (both lights off)
        // No event bindings needed - lights are controlled via LightButtonComponent
    }

    @Override
    public boolean update(@Nonnull UICommandBuilder commands) {
        boolean updated = false;

        if (leftNeedsUpdate) {
            commands.set(LIGHT_LEFT_ID + ".Visible", leftLightOn);
            leftNeedsUpdate = false;
            updated = true;
        }

        if (rightNeedsUpdate) {
            commands.set(LIGHT_RIGHT_ID + ".Visible", rightLightOn);
            rightNeedsUpdate = false;
            updated = true;
        }

        return updated;
    }

    /**
     * Sets the left hallway light state.
     *
     * @param on true to turn the light on, false to turn it off
     */
    public void setLeftLight(boolean on) {
        if (this.leftLightOn != on) {
            this.leftLightOn = on;
            this.leftNeedsUpdate = true;
        }
    }

    /**
     * Sets the right hallway light state.
     *
     * @param on true to turn the light on, false to turn it off
     */
    public void setRightLight(boolean on) {
        if (this.rightLightOn != on) {
            this.rightLightOn = on;
            this.rightNeedsUpdate = true;
        }
    }

    /**
     * Toggles the left hallway light.
     */
    public void toggleLeftLight() {
        setLeftLight(!leftLightOn);
    }

    /**
     * Toggles the right hallway light.
     */
    public void toggleRightLight() {
        setRightLight(!rightLightOn);
    }

    /**
     * Forces an update to be written to the given command builder.
     * Used for immediate updates outside the normal animation tick.
     *
     * @param commands the command builder to write to
     */
    public void forceUpdate(@Nonnull UICommandBuilder commands) {
        commands.set(LIGHT_LEFT_ID + ".Visible", leftLightOn);
        commands.set(LIGHT_RIGHT_ID + ".Visible", rightLightOn);
    }

    /**
     * @return true if the left hallway light is on
     */
    public boolean isLeftLightOn() {
        return leftLightOn;
    }

    /**
     * @return true if the right hallway light is on
     */
    public boolean isRightLightOn() {
        return rightLightOn;
    }
}

