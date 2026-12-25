package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {

    private static final int FIELD_WIDTH = 27;
    private static final int FIELD_HEIGHT = 21;

    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        boolean[][] occupied = new boolean[FIELD_WIDTH][FIELD_HEIGHT];
        for (List<Unit> column : unitsByRow) {
            for (Unit unit : column) {
                if (unit.isAlive()) {
                    occupied[unit.getxCoordinate()][unit.getyCoordinate()] = true;
                }
            }
        }

        int towardAttacker = isLeftArmyTarget ? 1 : -1;
        List<Unit> targets = new ArrayList<>();
        for (List<Unit> column : unitsByRow) {
            for (Unit unit : column) {
                if (!unit.isAlive()) {
                    continue;
                }
                int frontX = unit.getxCoordinate() + towardAttacker;
                if (frontX < 0 || frontX >= FIELD_WIDTH || !occupied[frontX][unit.getyCoordinate()]) {
                    targets.add(unit);
                }
            }
        }
        return targets;
    }
}
