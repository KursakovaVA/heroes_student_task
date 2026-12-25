package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog;

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        while (true) {
            TurnOrder current = new TurnOrder(playerArmy);
            TurnOrder opponent = new TurnOrder(computerArmy);
            if (current.alive == 0 || opponent.alive == 0) {
                return;
            }

            boolean hadAttack = false;
            while (!current.pending.isEmpty()) {
                Unit attacker = current.takeNext();
                Unit target = attacker.getProgram().attack();
                if (printBattleLog != null) {
                    printBattleLog.printBattleLog(attacker, target);
                }

                if (target != null && target != attacker) {
                    hadAttack = true;
                    if (!target.isAlive()) {
                        opponent.removeCasualty(target);
                        if (opponent.alive == 0) {
                            return;
                        }
                    }
                }

                if (!opponent.pending.isEmpty()) {
                    TurnOrder previous = current;
                    current = opponent;
                    opponent = previous;
                }
            }

            if (!hadAttack) {
                return;
            }
        }
    }

    private static final class TurnOrder {
        private final LinkedHashSet<Unit> pending;
        private int alive;

        private TurnOrder(Army army) {
            pending = army.getUnits().stream()
                    .filter(Unit::isAlive)
                    .sorted(Comparator.comparingInt(Unit::getBaseAttack).reversed())
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            alive = pending.size();
        }

        private Unit takeNext() {
            Unit next = pending.iterator().next();
            pending.remove(next);
            return next;
        }

        private void removeCasualty(Unit unit) {
            pending.remove(unit);
            alive--;
        }
    }
}