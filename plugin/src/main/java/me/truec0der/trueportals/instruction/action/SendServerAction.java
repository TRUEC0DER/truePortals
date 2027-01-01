package me.truec0der.trueportals.instruction.action;

import com.google.common.io.ByteStreams;
import me.truec0der.trueportals.api.instruction.Instruction;
import me.truec0der.trueportals.api.instruction.InstructionAction;
import me.truec0der.trueportals.api.instruction.InstructionBehaviour;
import me.truec0der.trueportals.api.instruction.InstructionContext;
import me.truec0der.trueportals.api.instruction.argument.InstructionArgument;
import me.truec0der.trueportals.api.portal.PortalTrigger;
import me.truec0der.trueportals.api.portal.PortalType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.List;
import java.util.Set;

import static me.truec0der.trueportals.api.instruction.argument.InstructionArgumentType.STRING;

public final class SendServerAction extends InstructionAction {
    public static final String CHANNEL = "BungeeCord";
    private static final InstructionArgument<String> SERVER = STRING.required("server");

    public SendServerAction(Plugin plugin) {
        super("send_server", List.of(SERVER), Set.of(InstructionBehaviour.CANCEL_EVENT),
                (instruction, context) -> {
                    Player player = context.getPlayer();
                    if (player == null || !player.isOnline()) return;

                    var message = ByteStreams.newDataOutput();
                    message.writeUTF("Connect");
                    message.writeUTF(instruction.get(SERVER));
                    player.sendPluginMessage(plugin, CHANNEL, message.toByteArray());
                });
    }

    @Override
    public boolean appliesTo(InstructionContext context) {
        return context.trigger() == PortalTrigger.ENTER && context.getPlayer() != null;
    }

    @Override
    public void validate(Instruction instruction, PortalType type) {
        String server = instruction.get(SERVER);
        if (server.isBlank() || server.length() > 255) {
            throw new IllegalArgumentException("Expected a proxy server name (1-255 characters)");
        }
    }
}
