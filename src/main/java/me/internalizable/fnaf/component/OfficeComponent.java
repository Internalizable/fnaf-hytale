package me.internalizable.fnaf.component;

import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;

import javax.annotation.Nonnull;

/**
 * Base interface for all FNAF office UI components.
 * Each component is responsible for a single aspect of the office UI.
 */
public interface OfficeComponent {

    /**
     * Builds the initial state of this component.
     * Called once when the UI is first created.
     *
     * @param commands the command builder for setting initial UI state
     * @param events the event builder for binding UI events
     */
    void build(@Nonnull UICommandBuilder commands, @Nonnull UIEventBuilder events);

    /**
     * Updates this component's state in the UI.
     * Called each animation tick if the component has changes.
     *
     * @param commands the command builder for updating UI state
     * @return true if there were changes to send, false otherwise
     */
    boolean update(@Nonnull UICommandBuilder commands);

    /**
     * Disposes of any resources held by this component.
     * Called when the UI is closed.
     */
    default void dispose() {
        // Default no-op implementation
    }
}

