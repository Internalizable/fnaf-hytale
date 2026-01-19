package me.internalizable.fnaf.audio;

import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;

import javax.annotation.Nonnull;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Manages sound playback for the FNAF office.
 * Handles narrator audio and other sound effects.
 */
public final class OfficeSoundManager {

    private static final String NARRATOR_NIGHT1_SOUND = "SFX_Narrator_Night1";

    private final PlayerRef playerRef;
    private final AtomicBoolean narratorPlayed = new AtomicBoolean(false);

    /**
     * Creates a new sound manager for the given player.
     *
     * @param playerRef the player to play sounds to
     */
    public OfficeSoundManager(@Nonnull PlayerRef playerRef) {
        this.playerRef = playerRef;
    }

    /**
     * Plays the Night 1 narrator audio if it hasn't been played yet.
     * This is typically called when the office UI first loads.
     *
     * @return true if the sound was played, false if it was already played
     */
    public boolean playNarratorIfNeeded() {
        if (narratorPlayed.compareAndSet(false, true)) {
            playSoundEvent(NARRATOR_NIGHT1_SOUND);
            return true;
        }
        return false;
    }

    /**
     * Plays a sound event to the player.
     *
     * @param soundEventName the name of the sound event to play
     */
    public void playSoundEvent(@Nonnull String soundEventName) {
        int soundEventIndex = SoundEvent.getAssetMap().getIndex(soundEventName);
        if (soundEventIndex != 0) {
            SoundUtil.playSoundEvent2dToPlayer(playerRef, soundEventIndex, SoundCategory.SFX, 1.0F, 1.0F);
            System.out.println("[FNAF] Played sound: " + soundEventName);
        } else {
            System.err.println("[FNAF] Sound not found: " + soundEventName);
        }
    }

    /**
     * Plays a sound event with custom volume and pitch.
     *
     * @param soundEventName the name of the sound event to play
     * @param volume the volume (0.0 to 1.0)
     * @param pitch the pitch multiplier (1.0 is normal)
     */
    public void playSoundEvent(@Nonnull String soundEventName, float volume, float pitch) {
        int soundEventIndex = SoundEvent.getAssetMap().getIndex(soundEventName);
        if (soundEventIndex != 0) {
            SoundUtil.playSoundEvent2dToPlayer(playerRef, soundEventIndex, SoundCategory.SFX, volume, pitch);
        }
    }

    /**
     * Resets the sound manager state. Allows narrator to be played again.
     */
    public void reset() {
        narratorPlayed.set(false);
    }
}

