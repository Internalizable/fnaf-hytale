package me.internalizable.fnaf;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.Page;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import me.internalizable.fnaf.animation.AnimationScheduler;
import me.internalizable.fnaf.audio.OfficeSoundManager;
import me.internalizable.fnaf.component.DoorComponent;
import me.internalizable.fnaf.component.FanComponent;
import me.internalizable.fnaf.component.LightButtonComponent;
import me.internalizable.fnaf.component.OfficeLightingComponent;

import javax.annotation.Nonnull;

/**
 * Main FNAF office UI page coordinator.
 *
 * This class orchestrates all the office components (fan, doors, lights)
 * and handles user interactions. Each visual element is delegated to
 * a specialized component following single responsibility principle.
 *
 * Architecture:
 * - FanComponent: Animated fan overlay
 * - DoorComponent: Left/right door animations
 * - LightButtonComponent: Left/right light button panels
 * - OfficeLightingComponent: Office background light overlays
 * - OfficeSoundManager: Sound playback
 * - AnimationScheduler: Manages animation timing
 */
public class FnafGui extends InteractiveCustomUIPage<FnafEventData> {

    private static final String UI_LAYOUT = "Pages/FNAFPage.ui";

    // Animation intervals
    private static final long FAN_ANIMATION_INTERVAL_MS = 100L;
    private static final long DOOR_ANIMATION_INTERVAL_MS = 50L;

    // Interaction cooldown to prevent UI update conflicts
    private static final long INTERACTION_COOLDOWN_MS = 300L;
    private volatile long lastInteractionTime = 0;

    // Components
    private final FanComponent fanComponent;
    private final DoorComponent leftDoorComponent;
    private final DoorComponent rightDoorComponent;
    private final LightButtonComponent leftLightButton;
    private final LightButtonComponent rightLightButton;
    private final OfficeLightingComponent officeLighting;
    private final OfficeSoundManager soundManager;

    // Animation schedulers
    private final AnimationScheduler fanScheduler;
    private final AnimationScheduler doorScheduler;

    /**
     * Creates a new FNAF office UI page.
     *
     * @param playerRef the player to show the UI to
     * @param lifetime the page lifetime control
     */
    public FnafGui(@Nonnull PlayerRef playerRef, @Nonnull CustomPageLifetime lifetime) {
        super(playerRef, lifetime, FnafEventData.CODEC);

        // Initialize components
        this.fanComponent = new FanComponent();
        this.officeLighting = new OfficeLightingComponent();
        this.soundManager = new OfficeSoundManager(playerRef);

        // Initialize door components with callbacks to update light button states
        this.leftDoorComponent = new DoorComponent(
            DoorComponent.Side.LEFT,
            this::onLeftDoorStateChanged
        );
        this.rightDoorComponent = new DoorComponent(
            DoorComponent.Side.RIGHT,
            this::onRightDoorStateChanged
        );

        // Initialize light button components with door state suppliers
        this.leftLightButton = new LightButtonComponent(
            LightButtonComponent.Side.LEFT,
            () -> !leftDoorComponent.isAnimating() && leftDoorComponent.isOpen()
        );
        this.rightLightButton = new LightButtonComponent(
            LightButtonComponent.Side.RIGHT,
            () -> !rightDoorComponent.isAnimating() && rightDoorComponent.isOpen()
        );

        // Initialize animation schedulers
        this.fanScheduler = new AnimationScheduler("Fan");
        this.doorScheduler = new AnimationScheduler("Door");

        // Start animations
        startAnimations();
    }

    private void startAnimations() {
        fanScheduler.start(this::tickFanAnimation, FAN_ANIMATION_INTERVAL_MS);
        doorScheduler.start(this::tickDoorAnimation, DOOR_ANIMATION_INTERVAL_MS);
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref, @Nonnull UICommandBuilder commands,
                      @Nonnull UIEventBuilder events, @Nonnull Store<EntityStore> store) {
        commands.append(UI_LAYOUT);

        System.out.println("[FNAF] Building UI - initializing components");

        // Build all components
        fanComponent.build(commands, events);
        leftDoorComponent.build(commands, events);
        rightDoorComponent.build(commands, events);
        leftLightButton.build(commands, events);
        rightLightButton.build(commands, events);
        officeLighting.build(commands, events);

        System.out.println("[FNAF] UI build complete");
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store,
                                @Nonnull FnafEventData data) {
        System.out.println("[FNAF] Event received: " + data);

        if (data == null || data.getAction() == null) {
            System.err.println("[FNAF] ERROR: Invalid event data received");
            return;
        }

        // Mark interaction time to pause fan updates briefly
        lastInteractionTime = System.currentTimeMillis();

        switch (data.getAction()) {
            case ToggleLeftDoor -> handleToggleLeftDoor();
            case ToggleLeftLight -> handleToggleLeftLight();
            case ToggleRightDoor -> handleToggleRightDoor();
            case ToggleRightLight -> handleToggleRightLight();
        }
    }

    // === Event Handlers ===

    private void handleToggleLeftDoor() {
        System.out.println("[FNAF] Toggle left door requested");
        leftDoorComponent.toggle();
    }

    private void handleToggleRightDoor() {
        System.out.println("[FNAF] Toggle right door requested");
        rightDoorComponent.toggle();
    }

    private void handleToggleLeftLight() {
        System.out.println("[FNAF] Toggle left light requested");
        leftLightButton.toggleLight();
        officeLighting.toggleLeftLight();

        // Send immediate update for light changes
        UICommandBuilder update = new UICommandBuilder();
        leftLightButton.forceUpdate(update);
        officeLighting.forceUpdate(update);
        sendUpdate(update, false);
    }

    private void handleToggleRightLight() {
        System.out.println("[FNAF] Toggle right light requested");
        rightLightButton.toggleLight();
        officeLighting.toggleRightLight();

        // Send immediate update for light changes
        UICommandBuilder update = new UICommandBuilder();
        rightLightButton.forceUpdate(update);
        officeLighting.forceUpdate(update);
        sendUpdate(update, false);
    }

    // === Door State Callbacks ===

    private void onLeftDoorStateChanged(boolean isOpen) {
        System.out.println("[FNAF] Left door state changed: " + (isOpen ? "OPEN" : "CLOSED"));
        leftLightButton.onDoorStateChanged(isOpen);
    }

    private void onRightDoorStateChanged(boolean isOpen) {
        System.out.println("[FNAF] Right door state changed: " + (isOpen ? "OPEN" : "CLOSED"));
        rightLightButton.onDoorStateChanged(isOpen);
    }

    // === Animation Ticks ===

    private void tickFanAnimation() {
        try {
            // Play narrator sound on first tick
            soundManager.playNarratorIfNeeded();

            // Skip fan update if there was a recent user interaction
            if (System.currentTimeMillis() - lastInteractionTime < INTERACTION_COOLDOWN_MS) {
                return;
            }

            UICommandBuilder update = new UICommandBuilder();
            if (fanComponent.update(update)) {
                sendUpdate(update, false);
            }
        } catch (Exception e) {
            System.err.println("[FNAF] Error in fan animation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void tickDoorAnimation() {
        try {
            UICommandBuilder update = new UICommandBuilder();
            boolean hasUpdates = false;

            // Update left door
            if (leftDoorComponent.update(update)) {
                hasUpdates = true;
                // Also update left light button state if door finished animating
                leftLightButton.update(update);
            }

            // Update right door
            if (rightDoorComponent.update(update)) {
                hasUpdates = true;
                // Also update right light button state if door finished animating
                rightLightButton.update(update);
            }

            if (hasUpdates) {
                sendUpdate(update, false);
            }
        } catch (Exception e) {
            System.err.println("[FNAF] Error in door animation: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // === Lifecycle ===

    /**
     * Safely closes the UI and cleans up resources.
     */
    public void safeClose() {
        Ref<EntityStore> ref = this.playerRef.getReference();
        if (ref == null || !ref.isValid()) {
            return;
        }

        Store<EntityStore> store = ref.getStore();
        World world = ((EntityStore) store.getExternalData()).getWorld();

        world.execute(() -> {
            Player playerComponent = store.getComponent(ref, Player.getComponentType());
            if (playerComponent != null) {
                shutdown();
                setLifetime(CustomPageLifetime.CanDismiss);
                playerComponent.getPageManager().setPage(ref, store, Page.None);
            }
        });
    }

    /**
     * Shuts down all animation schedulers and releases resources.
     */
    public void shutdown() {
        System.out.println("[FNAF] Shutting down FNAF UI");
        fanScheduler.shutdown();
        doorScheduler.shutdown();

        // Dispose components
        fanComponent.dispose();
        leftDoorComponent.dispose();
        rightDoorComponent.dispose();
        leftLightButton.dispose();
        rightLightButton.dispose();
        officeLighting.dispose();
    }

    // === Accessors (for testing/debugging) ===

    public FanComponent getFanComponent() {
        return fanComponent;
    }

    public DoorComponent getLeftDoorComponent() {
        return leftDoorComponent;
    }

    public DoorComponent getRightDoorComponent() {
        return rightDoorComponent;
    }

    public LightButtonComponent getLeftLightButton() {
        return leftLightButton;
    }

    public LightButtonComponent getRightLightButton() {
        return rightLightButton;
    }

    public OfficeLightingComponent getOfficeLighting() {
        return officeLighting;
    }
}
