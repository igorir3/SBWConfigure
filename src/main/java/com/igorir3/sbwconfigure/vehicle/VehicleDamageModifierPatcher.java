package com.igorir3.sbwconfigure.vehicle;

import com.igorir3.sbwconfigure.config;

import com.atsuishio.superbwarfare.entity.vehicle.damage.DamageModify;

import java.util.ArrayList;
import java.util.List;

public class VehicleDamageModifierPatcher
{
    public static List<DamageModify> patchList(List<DamageModify> original)
    {
        //System.out.println("[SBW Addon] Original modifiers:");
        //for (DamageModify modify : original) {
        //      System.out.println("[SBW Addon] " + modify.source + " " + modify.type + " " + modify.value);
        //}

        List<DamageModify> list = new ArrayList<>(original);

        for (String rawRule : config.VEHICLE_DAMAGE_MODIFIER_RULES.get())
        {
            //    System.out.println("[SBW Addon] Rule: " + rawRule);
            Rule rule = Rule.parse(rawRule);

            if (rule == null) {continue;}

            switch (rule.mode())
            {
                case "add" -> list.add(rule.modify());
                case "replace" -> {
                    removeBySource(list, rule.modify());
                    list.add(rule.modify());
                }
                case "remove" -> removeBySource(list, rule.modify());
                case "replace_exact" -> {
                    removeExact(list, rule.modify());
                    list.add(rule.modify());
                }
                case "remove_exact" -> removeExact(list, rule.modify());
            }
        }

        //System.out.println("[SBW Addon] Patched modifiers:");
        //for (DamageModify modify : list) {
        //    System.out.println("[SBW Addon] " + modify.source + " " + modify.type + " " + modify.value);
        //}

        return list;
    }

    private static void removeBySource(List<DamageModify> list, DamageModify target)
    {
        list.removeIf(modify -> sameSource(modify, target));
    }

    private static void removeExact(List<DamageModify> list, DamageModify target)
    {
        list.removeIf(modify ->
                modify.type == target.type &&
                        sameSource(modify, target));
    }

    private static boolean sameSource(DamageModify a, DamageModify b)
    {
        return normalizeSource(a.source).equals(normalizeSource(b.source));
    }

    private static String normalizeSource(String source)
    {
        return source == null ? "All" : source.trim();
    }

    private record Rule(String mode, DamageModify modify)
    {
        private static String normalizeModifyString(String raw)
        {
            if (raw.isEmpty()) {return "All 0";}

            boolean hasValue = raw.matches(".*\\s+[+-]?\\d+(\\.\\d*)?$");

            if (!hasValue) {return raw + " 0";}

            return raw;
        }
        static Rule parse(String raw)
        {
            String[] parts = raw.split("\\|", 2);

            if (parts.length != 2)
            {
                return null;
            }

            String mode = parts[0].trim();

            if (!mode.equals("add") && !mode.equals("replace") && !mode.equals("remove") &&
                    !mode.equals("replace_exact") && !mode.equals("remove_exact"))
            {
                return null;
            }

            String modifyRaw = normalizeModifyString(parts[1].trim());

            DamageModify modify = new DamageModify();
            modify.deserializeFromString(modifyRaw);

            //System.out.println("[SBW Addon] Parsed: " + modify.source + " " + modify.type + " " + modify.value);

            if (modify.type == DamageModify.ModifyType.INVALID)
            {
                return null;
            }

            return new Rule(mode, modify);
        }
    }
}