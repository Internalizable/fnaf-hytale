package me.internalizable.fnaf.command;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.SoundCategory;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.soundevent.config.SoundEvent;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.CommandSender;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractAsyncCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.CustomUIPage;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.SoundUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import me.internalizable.fnaf.FnafGui;

import java.awt.Color;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nonnull;

public class FnafCommand extends AbstractAsyncCommand {
    private final RequiredArg<PlayerRef> targetArgument;

    public FnafCommand() {
        super("fnaf", "Start a fnaf game.");
        setPermissionGroups("OP");
        this.targetArgument = withRequiredArg("player", "The player to start the FNAF game to", (ArgumentType)ArgTypes.PLAYER_REF);
    }

    @Nonnull
    protected CompletableFuture<Void> executeAsync(@Nonnull CommandContext commandContext) {
        CommandSender sender = commandContext.sender();
        PlayerRef targetRef = this.targetArgument.get(commandContext);

        if (targetRef != null) {
            Ref<EntityStore> entityRef = targetRef.getReference();
            if (entityRef != null && entityRef.isValid()) {
                Store<EntityStore> store = entityRef.getStore();
                World world = store.getExternalData().getWorld();

                world.execute(() -> {
                    Player playerComponent = (Player)store.getComponent(entityRef, Player.getComponentType());
                    if (playerComponent != null) {
                        if (sender != playerComponent)
                            sender.sendMessage(Message.raw("Starting FNAF game" + targetRef.getUsername()).color(Color.GREEN));
                        playSound(targetRef, "SFX_Narrator_Night1");
                        playerComponent.getPageManager().openCustomPage(entityRef, store, new FnafGui(targetRef, CustomPageLifetime.CantClose));
                    }
                });
            }
        }

        return CompletableFuture.completedFuture(null);
    }

    private static void playSound(PlayerRef targetRef, String sound) {
        int soundEventIndex = SoundEvent.getAssetMap().getIndex(sound);
        if (soundEventIndex != 0)
            SoundUtil.playSoundEvent2dToPlayer(targetRef, soundEventIndex, SoundCategory.SFX, 1.0F, 1.0F);
    }

    @Nonnull
    public Message getUsageShort(@Nonnull CommandSender sender, boolean fullyQualify) {
        return Message.raw("/fnaf ").insert(Message.raw("<player>").color("#C1E0FF"));
    }
}
