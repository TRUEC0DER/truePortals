package me.truec0der.trueportals.portal.preset;

import me.truec0der.trueportals.instruction.Instruction;
import me.truec0der.trueportals.instruction.InstructionAction.Bypass;
import me.truec0der.trueportals.portal.PortalTrigger;
import me.truec0der.trueportals.portal.PortalType;
import me.truec0der.trueportals.portal.region.PortalRegion;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public record PortalPreset(String id, PortalType type, PortalRegion region, int tickInterval,
                           Map<PortalTrigger, List<PortalPresetGroup>> groups) {
    private static final Pattern GROUP_NUMBER = Pattern.compile("#[1-9][0-9]*");

    public PortalPreset {
        groups = Map.copyOf(groups);
    }

    public List<PortalPresetGroup> groups(PortalTrigger trigger) {
        return groups.getOrDefault(trigger, List.of());
    }

    public List<Instruction> instructions(PortalTrigger trigger, boolean bypassPortal, boolean bypassDestination) {
        return groups(trigger).stream()
                .filter(PortalPresetGroup::enabled)
                .filter(group -> !bypassPortal || !group.restrictsPortal())
                .flatMap(group -> group.instructions().stream())
                .filter(instruction -> !bypassDestination || instruction.getAction().getBypass() != Bypass.DESTINATION)
                .toList();
    }

    public List<String> groupSelectors(PortalTrigger trigger) {
        List<PortalPresetGroup> groups = groups(trigger);
        var seen = new HashSet<String>();
        var duplicates = new HashSet<String>();
        for (PortalPresetGroup group : groups) {
            if (!seen.add(group.id())) duplicates.add(group.id());
        }

        List<String> selectors = new ArrayList<>();
        for (int i = 0; i < groups.size(); i++) {
            String id = groups.get(i).id();
            boolean useNumber = id.isBlank() || GROUP_NUMBER.matcher(id).matches()
                    || id.chars().anyMatch(Character::isWhitespace) || duplicates.contains(id);
            selectors.add(useNumber ? "#" + (i + 1) : id);
        }
        return selectors;
    }

    public int groupIndex(PortalTrigger trigger, String selector) {
        List<PortalPresetGroup> groups = groups(trigger);
        boolean numbered = GROUP_NUMBER.matcher(selector).matches();
        int found = -1;
        for (int i = 0; i < groups.size(); i++) {
            String id = numbered ? "#" + (i + 1) : groups.get(i).id();
            if (!id.equals(selector)) continue;
            if (found >= 0) {
                throw new IllegalArgumentException("Duplicate group ID '" + id + "'. Use its number from /tportals info.");
            }
            found = i;
        }
        if (found >= 0) return found;
        throw new IllegalArgumentException("Unknown group '" + selector + "' in " + trigger.key());
    }
}
