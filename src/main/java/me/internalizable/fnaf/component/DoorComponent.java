package me.internalizable.fnaf.component;

import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import me.internalizable.fnaf.FnafAction;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

/**
 * Component responsible for a door in the FNAF office.
 * Handles door animation (opening/closing) and state management.
 *
 * This component is reusable for both left and right doors.
 */
public final class DoorComponent implements OfficeComponent {

    /**
     * Represents which side of the office this door is on.
     */
    public enum Side {
        LEFT("Left", FnafAction.ToggleLeftDoor),
        RIGHT("Right", FnafAction.ToggleRightDoor);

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

    // Frame indices: 0 = Open, 1-13 = animation frames, 14 = Closed
    private static final int OPEN_INDEX = 0;
    private static final int CLOSED_INDEX = 14;
    private static final int TOTAL_FRAMES = 15;

    private final Side side;
    private final String[] frameIds;
    private final String buttonId;
    private final Consumer<Boolean> onDoorStateChanged;

    private int currentFrame = OPEN_INDEX;
    private boolean isAnimating = false;
    private boolean isClosing = true; // Next animation direction: true = will close, false = will open
    private boolean isOpen = true;

    /**
     * Creates a new door component.
     *
     * @param side which side of the office (LEFT or RIGHT)
     * @param onDoorStateChanged callback invoked when door finishes opening/closing (receives true if now open)
     */
    public DoorComponent(@Nonnull Side side, @Nonnull Consumer<Boolean> onDoorStateChanged) {
        this.side = side;
        this.onDoorStateChanged = onDoorStateChanged;
        this.buttonId = "#" + side.getPrefix() + "DoorButton";
        this.frameIds = buildFrameIds(side.getPrefix());
    }

    private static String[] buildFrameIds(String prefix) {
        String[] ids = new String[TOTAL_FRAMES];
        ids[OPEN_INDEX] = "#" + prefix + "DoorOpen";
        ids[CLOSED_INDEX] = "#" + prefix + "DoorClosed";
        for (int i = 1; i <= 12; i++) {
            ids[i] = String.format("#%sDoor%02d", prefix, i - 1);
        }
        ids[13] = String.format("#%sDoor12", prefix);
        return ids;
    }

    @Override
    public void build(@Nonnull UICommandBuilder commands, @Nonnull UIEventBuilder events) {
        // Bind door button click event
        events.addEventBinding(
            CustomUIEventBindingType.Activating,
            buttonId,
            new EventData().append("Action", side.getToggleAction().name())
        );
    }

    @Override
    public boolean update(@Nonnull UICommandBuilder commands) {
        if (!isAnimating) {
            return false;
        }

        // Hide current frame
        commands.set(frameIds[currentFrame] + ".Visible", false);

        // Advance one frame in the appropriate direction
        if (isClosing) {
            currentFrame++;
            // Check if animation completed
            if (currentFrame >= CLOSED_INDEX) {
                currentFrame = CLOSED_INDEX;
                commands.set(frameIds[currentFrame] + ".Visible", true);
                finishAnimation(false);
                return true;
            }
        } else {
            currentFrame--;
            // Check if animation completed
            if (currentFrame <= OPEN_INDEX) {
                currentFrame = OPEN_INDEX;
                // Open frame stays invisible
                finishAnimation(true);
                return true;
            }
        }

        // Show new frame (intermediate animation frames)
        commands.set(frameIds[currentFrame] + ".Visible", true);
        return true;
    }

    private void finishAnimation(boolean nowOpen) {
        isAnimating = false;
        isClosing = nowOpen; // If now open, next toggle will close. If now closed, next toggle will open.
        isOpen = nowOpen;
        onDoorStateChanged.accept(nowOpen);
    }

    /**
     * Toggles the door state. If open, starts closing animation.
     * If closed, starts opening animation. Ignored if already animating.
     */
    public void toggle() {
        if (isAnimating) {
            System.out.println("[FNAF] " + side + " door already animating, ignoring toggle");
            return;
        }

        isAnimating = true;
        System.out.println("[FNAF] " + side + " door started " + (isClosing ? "closing" : "opening") + " animation");
    }

    /**
     * @return true if the door is currently animating
     */
    public boolean isAnimating() {
        return isAnimating;
    }

    /**
     * @return true if the door is fully open (not animating and at open position)
     */
    public boolean isOpen() {
        return isOpen && !isAnimating;
    }

    /**
     * @return true if the door is fully closed (not animating and at closed position)
     */
    public boolean isClosed() {
        return !isOpen && !isAnimating;
    }

    /**
     * @return the side of the office this door is on
     */
    public Side getSide() {
        return side;
    }
}

