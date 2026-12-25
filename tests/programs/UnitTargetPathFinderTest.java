package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnitTargetPathFinderTest {

    @Test
    @DisplayName("При совпадении старта и цели путь состоит из одной клетки")
    void sameCell() {
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        Unit attacker = new Unit("A", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 5, 7);
        Unit target = new Unit("B", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 5, 7);

        List<Edge> path = finder.getTargetPath(attacker, target, List.of(attacker, target));

        assertEquals(1, path.size());
        assertEquals(5, path.get(0).getX());
        assertEquals(7, path.get(0).getY());
    }

    @Test
    @DisplayName("Путь из (1, 2) в (0, 0) включает старт, промежуточную клетку и цель")
    void pathIncludesBothEndpoints() {
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        Unit attacker = new Unit("A", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 1, 2);
        Unit target = new Unit("B", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 0, 0);

        List<Edge> path = finder.getTargetPath(attacker, target, List.of(attacker, target));

        assertEquals(3, path.size());
        assertEquals(1, path.get(0).getX());
        assertEquals(2, path.get(0).getY());
        assertTrue(path.get(1).getX() == 0 || path.get(1).getX() == 1);
        assertEquals(1, path.get(1).getY());
        assertEquals(0, path.get(2).getX());
        assertEquals(0, path.get(2).getY());
    }

    @Test
    @DisplayName("До соседней цели можно дойти по диагонали между двумя бойцами")
    void diagonalStepBetweenUnits() {
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        Unit attacker = new Unit("A", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 0, 0);
        Unit target = new Unit("B", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 1, 1);
        Unit right = new Unit("C", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 1, 0);
        Unit above = new Unit("D", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 0, 1);

        List<Edge> path = finder.getTargetPath(attacker, target, List.of(attacker, target, right, above));

        assertEquals(2, path.size());
        assertEquals(0, path.get(0).getX());
        assertEquals(0, path.get(0).getY());
        assertEquals(1, path.get(1).getX());
        assertEquals(1, path.get(1).getY());
    }

    @Test
    @DisplayName("Между противоположными углами свободного поля требуется 26 шагов")
    void shortestPathAcrossField() {
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        Unit attacker = new Unit("A", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 26, 20);
        Unit target = new Unit("B", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 0, 0);

        List<Edge> path = finder.getTargetPath(attacker, target, List.of(attacker, target));

        assertEquals(27, path.size());
        assertEquals(20, path.get(0).getY());
        assertEquals(0, path.get(26).getY());
        for (int i = 0; i < path.size(); i++) {
            Edge point = path.get(i);
            assertEquals(26 - i, point.getX());
            assertTrue(point.getY() >= 0 && point.getY() <= 20);
            if (i > 0) {
                assertTrue(Math.abs(point.getY() - path.get(i - 1).getY()) <= 1);
            }
        }
        assertEquals(26, attacker.getxCoordinate());
        assertEquals(20, attacker.getyCoordinate());
        assertEquals(0, target.getxCoordinate());
        assertEquals(0, target.getyCoordinate());
    }

    @Test
    @DisplayName("Кратчайший путь обходит стену из живых бойцов")
    void shortestDetourAroundLivingUnits() {
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        Unit attacker = new Unit("A", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 0, 0);
        Unit target = new Unit("B", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 2, 0);
        Unit first = new Unit("C", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 1, 0);
        Unit second = new Unit("D", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 1, 1);
        List<Unit> units = List.of(attacker, target, first, second);

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertEquals(5, path.size());
        assertEquals(0, path.get(0).getX());
        assertEquals(0, path.get(0).getY());
        assertEquals(0, path.get(1).getX());
        assertEquals(1, path.get(1).getY());
        assertEquals(1, path.get(2).getX());
        assertEquals(2, path.get(2).getY());
        assertEquals(2, path.get(3).getX());
        assertEquals(1, path.get(3).getY());
        assertEquals(2, path.get(4).getX());
        assertEquals(0, path.get(4).getY());
    }

    @Test
    @DisplayName("Клетка погибшего бойца доступна для движения")
    void deadUnitDoesNotBlockPath() {
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        Unit attacker = new Unit("A", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 0, 0);
        Unit target = new Unit("B", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 2, 2);
        Unit dead = new Unit("C", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 1, 1);
        dead.setAlive(false);

        List<Edge> path = finder.getTargetPath(attacker, target, List.of(attacker, target, dead));

        assertEquals(3, path.size());
        assertEquals(1, path.get(1).getX());
        assertEquals(1, path.get(1).getY());
    }

    @Test
    @DisplayName("Если все подходы к цели перекрыты, маршрут пуст")
    void unreachableTarget() {
        UnitTargetPathFinderImpl finder = new UnitTargetPathFinderImpl();
        Unit attacker = new Unit("A", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 2, 0);
        Unit target = new Unit("B", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 26, 20);
        Unit left = new Unit("C", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 25, 20);
        Unit below = new Unit("D", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 26, 19);
        Unit diagonal = new Unit("E", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 25, 19);
        List<Unit> units = List.of(attacker, target, left, below, diagonal);

        List<Edge> path = finder.getTargetPath(attacker, target, units);

        assertTrue(path.isEmpty());
    }
}
