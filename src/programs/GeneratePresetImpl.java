package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeneratePresetImpl implements GeneratePreset {

    private static final int MAX_PER_TYPE = 11;
    private static final int MAX_ARMY_SIZE = 3 * 21;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        Army army = new Army();
        if (maxPoints <= 0) {
            return army;
        }

        List<Unit> templates = new ArrayList<>();
        for (Unit unit : unitList) {
            if (unit.getCost() > 0 && unit.getCost() <= maxPoints) {
                templates.add(unit);
            }
        }
        templates.sort(GeneratePresetImpl::compareEfficiency);

        int remaining = maxPoints;
        for (Unit template : templates) {
            int freeCells = MAX_ARMY_SIZE - army.getUnits().size();

            if (remaining == 0 || freeCells == 0) {
                break;
            }
            if (template.getCost() > remaining) {
                continue;
            }

            int count = Math.min(MAX_PER_TYPE, remaining / template.getCost());
            count = Math.min(count, freeCells);
            for (int number = 1; number <= count; number++) {
                army.getUnits().add(createUnit(template, number));
            }
            remaining -= count * template.getCost();
        }
        army.setPoints(maxPoints - remaining);
        return army;
    }

    private static int compareEfficiency(Unit first, Unit second) {
        int byAttack = Long.compare((long) second.getBaseAttack() * first.getCost(),
                (long) first.getBaseAttack() * second.getCost());
        if (byAttack != 0) {
            return byAttack;
        }
        int byHealth = Long.compare((long) second.getHealth() * first.getCost(),
                (long) first.getHealth() * second.getCost());
        return byHealth != 0 ? byHealth : Integer.compare(first.getCost(), second.getCost());
    }

    private static Unit createUnit(Unit template, int number) {
        return new Unit(template.getUnitType() + " " + number, template.getUnitType(),
                template.getHealth(), template.getBaseAttack(), template.getCost(),
                template.getAttackType(), copyBonuses(template.getAttackBonuses()),
                copyBonuses(template.getDefenceBonuses()),
                template.getxCoordinate(), template.getyCoordinate());
    }

    private static Map<String, Double> copyBonuses(Map<String, Double> bonuses) {
        return bonuses == null ? new HashMap<>() : new HashMap<>(bonuses);
    }
}