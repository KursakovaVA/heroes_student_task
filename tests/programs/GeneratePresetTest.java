package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GeneratePresetTest {

    @Test
    @DisplayName("При пустом списке типов армия пуста")
    void emptyUnitList() {
        GeneratePresetImpl generator = new GeneratePresetImpl();

        Army army = generator.generate(List.of(), 1500);

        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    @DisplayName("19 очков не хватает даже на лучника за 20")
    void insufficientBudget() {
        GeneratePresetImpl generator = new GeneratePresetImpl();
        Unit archer = new Unit("Archer", "Archer", 10, 2, 20, "Ranged combat", Map.of(), Map.of(), 0, 0);

        Army army = generator.generate(List.of(archer), 19);

        assertTrue(army.getUnits().isEmpty());
        assertEquals(0, army.getPoints());
    }

    @Test
    @DisplayName("При бюджете 1500 стоимость армии равна сумме цен бойцов")
    void standardArmy() {
        GeneratePresetImpl generator = new GeneratePresetImpl();
        Unit knight = new Unit("Knight", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 0, 0);
        Unit swordsman = new Unit("Swordsman", "Swordsman", 20, 4, 40, "Close combat", Map.of(), Map.of(), 0, 0);
        Unit pikeman = new Unit("Pikeman", "Pikeman", 15, 3, 30, "Close combat", Map.of(), Map.of(), 0, 0);
        Unit archer = new Unit("Archer", "Archer", 10, 2, 20, "Ranged combat", Map.of(), Map.of(), 0, 0);

        Army army = generator.generate(List.of(knight, swordsman, pikeman, archer), 1500);
        List<Unit> units = army.getUnits();

        assertEquals(1500, army.getPoints());
        assertEquals(army.getPoints(), units.stream().mapToInt(Unit::getCost).sum());
        assertEquals(150, units.stream().mapToInt(Unit::getBaseAttack).sum());
        assertEquals(805, units.stream().mapToInt(Unit::getHealth).sum());
        assertEquals(units.size(), units.stream().map(Unit::getName).distinct().count());
        assertTrue(units.stream().allMatch(Unit::isAlive));
    }

    @Test
    @DisplayName("Даже при бюджете на 12 всадников можно купить только 11")
    void limitsEachType() {
        GeneratePresetImpl generator = new GeneratePresetImpl();
        Unit knight = new Unit("Knight", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 0, 0);

        Army army = generator.generate(List.of(knight), 600);

        assertEquals(11, army.getUnits().size());
        assertEquals(550, army.getPoints());
    }

    @Test
    @DisplayName("Сначала выбирается лучшая атака на очко стоимости")
    void prioritizesAttackPerPoint() {
        GeneratePresetImpl generator = new GeneratePresetImpl();
        Unit knight = new Unit("Knight", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 0, 0);
        Unit fighter = new Unit("Fighter", "Fighter", 10, 4, 30, "Close combat", Map.of(), Map.of(), 0, 0);

        Army army = generator.generate(List.of(knight, fighter), 50);

        assertEquals(1, army.getUnits().size());
        assertEquals("Fighter", army.getUnits().get(0).getUnitType());
        assertEquals(30, army.getPoints());
    }

    @Test
    @DisplayName("При равной атаке на очко решает здоровье на очко")
    void breaksAttackTieByHealthPerPoint() {
        GeneratePresetImpl generator = new GeneratePresetImpl();
        Unit swordsman = new Unit("Swordsman", "Swordsman", 20, 4, 40, "Close combat", Map.of(), Map.of(), 0, 0);
        Unit archer = new Unit("Archer", "Archer", 10, 2, 20, "Ranged combat", Map.of(), Map.of(), 0, 0);
        Unit fighter = new Unit("Fighter", "Fighter", 18, 3, 30, "Close combat", Map.of(), Map.of(), 0, 0);

        Army army = generator.generate(List.of(swordsman, archer, fighter), 40);

        assertEquals(1, army.getUnits().size());
        assertEquals("Fighter", army.getUnits().get(0).getUnitType());
    }

    @Test
    @DisplayName("Армия занимает максимум 63 места")
    void limitsArmyToDeploymentCapacity() {
        GeneratePresetImpl generator = new GeneratePresetImpl();
        List<Unit> types = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            String type = "Type" + i;
            types.add(new Unit(type, type, 10, 1, 1, "Close combat", Map.of(), Map.of(), 0, 0));
        }

        Army army = generator.generate(types, 100);

        assertEquals(63, army.getUnits().size());
        assertEquals(63, army.getPoints());
    }

    @Test
    @DisplayName("Бойцы независимы и сохраняют координаты образца до расстановки")
    void copiesUnitsWithoutDeployingThem() {
        GeneratePresetImpl generator = new GeneratePresetImpl();
        Unit knight = new Unit("Knight", "Knight", 30, 5, 50, "Close combat",
                Map.of("attack", 1.0), Map.of("defence", 2.0), 1, 7);

        List<Unit> units = generator.generate(List.of(knight), 100).getUnits();

        assertEquals(2, units.size());
        for (Unit unit : units) {
            assertNotSame(knight, unit);
            assertEquals(1, unit.getxCoordinate());
            assertEquals(7, unit.getyCoordinate());
        }
        Unit first = units.get(0);
        first.setHealth(1);
        first.getAttackBonuses().clear();
        first.getDefenceBonuses().clear();
        for (Unit other : List.of(knight, units.get(1))) {
            assertEquals(30, other.getHealth());
            assertEquals(Map.of("attack", 1.0), other.getAttackBonuses());
            assertEquals(Map.of("defence", 2.0), other.getDefenceBonuses());
        }
    }

}
