package me.internalizable.fnaf.component;

import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;

import javax.annotation.Nonnull;

/**
 * Component responsible for the animated fan in the FNAF office.
 * Cycles through fan frames to create a spinning animation.
 */
public final class FanComponent implements OfficeComponent {

    private static final String[] FRAME_IDS = {
        "#Fan1",
        "#Fan2",
        "#Fan3"
    };

    private int currentFrame = 0;
    private boolean needsUpdate = true;

    @Override
    public void build(@Nonnull UICommandBuilder commands, @Nonnull UIEventBuilder events) {
        // Initial state is set in the .ui file (Fan1 visible, others hidden)
        // No event bindings needed for the fan
    }

    @Override
    public boolean update(@Nonnull UICommandBuilder commands) {
        if (!needsUpdate) {
            return false;
        }

        // Hide current frame
        commands.set(FRAME_IDS[currentFrame] + ".Visible", false);

        // Advance to next frame
        currentFrame = (currentFrame + 1) % FRAME_IDS.length;

        // Show new frame
        commands.set(FRAME_IDS[currentFrame] + ".Visible", true);

        return true;
    }

    /**
     * Pauses the fan animation temporarily.
     * Useful during user interactions to prevent UI update conflicts.
     */
    public void pause() {
        needsUpdate = false;
    }

    /**
     * Resumes the fan animation after being paused.
     */
    public void resume() {
        needsUpdate = true;
    }

    /**
     * @return true if the fan animation is currently running
     */
    public boolean isRunning() {
        return needsUpdate;
    }

    /**
     * @return the current frame index (0-based)
     */
    public int getCurrentFrame() {
        return currentFrame;
    }
}

