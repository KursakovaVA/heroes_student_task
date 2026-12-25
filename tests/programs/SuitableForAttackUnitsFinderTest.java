package programs;

import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SuitableForAttackUnitsFinderTest {

    @Test
    @DisplayName("В пустом строю нет целей")
    void emptyFormation() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        List<List<Unit>> columns = List.of(List.of(), List.of(), List.of());

        List<Unit> targets = finder.getSuitableUnits(columns, true);

        assertTrue(targets.isEmpty());
    }

    @Test
    @DisplayName("В левой армии из трёх бойцов подряд доступен только правый")
    void leftArmyIsAttackedFromTheRight() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        Unit rear = new Unit("Rear", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 0, 5);
        Unit middle = new Unit("Middle", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 1, 5);
        Unit front = new Unit("Front", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 2, 5);
        List<List<Unit>> columns = List.of(List.of(rear), List.of(middle), List.of(front));

        List<Unit> targets = finder.getSuitableUnits(columns, true);

        assertEquals(List.of(front), targets);
    }

    @Test
    @DisplayName("В правой армии из трёх бойцов подряд доступен только левый")
    void rightArmyIsAttackedFromTheLeft() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        Unit front = new Unit("Front", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 24, 5);
        Unit middle = new Unit("Middle", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 25, 5);
        Unit rear = new Unit("Rear", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 26, 5);
        List<List<Unit>> columns = List.of(List.of(front), List.of(middle), List.of(rear));

        List<Unit> targets = finder.getSuitableUnits(columns, false);

        assertEquals(List.of(front), targets);
    }

    @Test
    @DisplayName("Если между бойцами пустая клетка, доступны оба")
    void gapLeavesBothUnitsExposed() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        Unit front = new Unit("Front", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 24, 10);
        Unit rear = new Unit("Rear", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 26, 10);
        List<List<Unit>> columns = List.of(List.of(front), List.of(), List.of(rear));

        List<Unit> targets = finder.getSuitableUnits(columns, false);

        assertEquals(2, targets.size());
        assertTrue(targets.containsAll(List.of(front, rear)));
    }

    @Test
    @DisplayName("Боец прикрывает соседа только на той же горизонтали")
    void coverAppliesOnlyToTheSameRow() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        Unit front = new Unit("Front", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 2, 0);
        Unit covered = new Unit("Covered", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 1, 0);
        Unit exposed = new Unit("Exposed", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 1, 20);
        List<List<Unit>> columns = List.of(List.of(), List.of(covered, exposed), List.of(front));

        List<Unit> targets = finder.getSuitableUnits(columns, true);

        assertEquals(2, targets.size());
        assertTrue(targets.containsAll(List.of(front, exposed)));
    }

    @Test
    @DisplayName("После гибели переднего бойца доступен средний, а задний остаётся прикрыт")
    void deadFrontUnitExposesMiddleUnit() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        Unit front = new Unit("Front", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 24, 8);
        Unit middle = new Unit("Middle", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 25, 8);
        Unit rear = new Unit("Rear", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 26, 8);
        front.setAlive(false);
        List<List<Unit>> columns = List.of(List.of(front), List.of(middle), List.of(rear));

        List<Unit> targets = finder.getSuitableUnits(columns, false);

        assertEquals(List.of(middle), targets);
    }

    @Test
    @DisplayName("Если все бойцы погибли, список целей пуст")
    void allUnitsDead() {
        SuitableForAttackUnitsFinderImpl finder = new SuitableForAttackUnitsFinderImpl();
        Unit rear = new Unit("Rear", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 0, 3);
        Unit front = new Unit("Front", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 2, 3);
        rear.setAlive(false);
        front.setAlive(false);
        List<List<Unit>> columns = List.of(List.of(rear), List.of(), List.of(front));

        List<Unit> targets = finder.getSuitableUnits(columns, true);

        assertTrue(targets.isEmpty());
    }
}
