package me.internalizable.fnaf;

import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.EnumCodec;

/**
 * Event data class for deserializing UI events from the FNAF page.
 * Contains the action that was triggered by the user.
 */
public class FnafEventData {

    public static final BuilderCodec<FnafEventData> CODEC = BuilderCodec.builder(FnafEventData.class, FnafEventData::new)
        .append(
            new KeyedCodec<>("Action", new EnumCodec<>(FnafAction.class, EnumCodec.EnumStyle.LEGACY)),
            (data, action) -> data.action = action,
            data -> data.action
        ).add()
        .build();

    private FnafAction action;

    public FnafEventData() {
    }

    public FnafAction getAction() {
        return action;
    }

    @Override
    public String toString() {
        return "FnafEventData{action=" + action + "}";
    }
}

