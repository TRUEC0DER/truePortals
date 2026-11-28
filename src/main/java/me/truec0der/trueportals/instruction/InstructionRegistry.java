package me.truec0der.trueportals.instruction;

import me.truec0der.trueportals.util.MessageUtil;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class InstructionRegistry {
    private List<InstructionAction> actions = new ArrayList<>();

    public InstructionRegistry() {
        init();
    }

    public List<InstructionAction> getActions() {
        return new ArrayList<>(actions);
    }

    public InstructionAction getAction(String key) {
        return getActions().stream().filter(action -> action.getKey().equals(key)).findFirst().orElse(null);
    }

    public void init() {
        actions.add(
                new InstructionAction(
                        "cancel",
                        List.of(),
                        List.of(
                                InstructionBehaviour.CANCEL_EVENT,
                                InstructionBehaviour.STOP_CHAIN
                        )
                )
        );

        actions.add(
                new InstructionAction(
                        "stop",
                        List.of(),
                        List.of(InstructionBehaviour.STOP_CHAIN)
                )
        );

        actions.add(
                new InstructionAction(
                        "cancel-event",
                        List.of(),
                        List.of(InstructionBehaviour.CANCEL_EVENT)
                )
        );

        actions.add(
                new InstructionAction(
                        "command",
                        List.of(
                                new InstructionArgument("line", InstructionArgumentType.STRING),
                                InstructionArgument.optional("as", InstructionArgumentType.COMMAND_SENDER)
                        ),
                        List.of(InstructionBehaviour.NONE),
                        InstructionRegistry::dispatchCommand
                )
        );

        actions.add(
                new InstructionAction(
                        "destination",
                        List.of(
                                new InstructionArgument("x", InstructionArgumentType.DOUBLE),
                                new InstructionArgument("y", InstructionArgumentType.DOUBLE),
                                new InstructionArgument("z", InstructionArgumentType.DOUBLE),
                                InstructionArgument.optional("world", InstructionArgumentType.STRING),
                                InstructionArgument.optional("yaw", InstructionArgumentType.FLOAT),
                                InstructionArgument.optional("pitch", InstructionArgumentType.FLOAT)
                        ),
                        List.of(InstructionBehaviour.CANCEL_EVENT),
                        InstructionRegistry::teleport
                )
        );

        actions.add(
                new InstructionAction(
                        "message",
                        List.of(
                                new InstructionArgument("text", InstructionArgumentType.STRING)
                        ),
                        List.of(InstructionBehaviour.NONE),
                        (instruction, context) -> {
                            Player player = context.getPlayer();
                            if (player != null) {
                                String text = context.resolvePlaceholders(instruction.get("text", String.class));
                                player.sendMessage(MessageUtil.create(text));
                            }
                        }
                )
        );

        actions.add(
                new InstructionAction(
                        "title",
                        List.of(
                                InstructionArgument.optional("title", InstructionArgumentType.STRING),
                                InstructionArgument.optional("subtitle", InstructionArgumentType.STRING)
                        ),
                        List.of(InstructionBehaviour.NONE),
                        InstructionRegistry::showTitle
                )
        );
    }

    private static void dispatchCommand(Instruction instruction, InstructionContext context) {
        String line = context.resolvePlaceholders(instruction.get("line", String.class)).strip();
        if (line.startsWith("/")) line = line.substring(1).strip();
        if (line.isEmpty()) return;

        CommandSender sender = "player".equals(instruction.get("as", String.class))
                ? context.getPlayer()
                : Bukkit.getConsoleSender();
        if (sender != null) Bukkit.dispatchCommand(sender, line);
    }

    private static void showTitle(Instruction instruction, InstructionContext context) {
        Player player = context.getPlayer();
        if (player == null) return;

        String title = instruction.getOptional("title", String.class).orElse("");
        String subtitle = instruction.getOptional("subtitle", String.class).orElse("");

        player.showTitle(
                Title.title(
                        MessageUtil.create(context.resolvePlaceholders(title)),
                        MessageUtil.create(context.resolvePlaceholders(subtitle))
                )
        );
    }

    private static void teleport(Instruction instruction, InstructionContext context) {
        Entity entity = context.getEntity();
        if (entity == null) return;
        String name = instruction.get("world", String.class);
        World world = name == null ? entity.getWorld() : Bukkit.getWorld(name);
        if (world == null) return;
        Location current = entity.getLocation();
        entity.teleport(
                new Location(
                        world,
                        instruction.get("x", Double.class),
                        instruction.get("y", Double.class),
                        instruction.get("z", Double.class),
                        instruction.getOptional("yaw", Float.class).orElse(current.getYaw()),
                        instruction.getOptional("pitch", Float.class).orElse(current.getPitch())
                )
        );
    }
}
