package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;
import com.battle.heroes.army.programs.UnitTargetPathFinder;
import com.battle.heroes.army.programs.computer.ComputerArcherProgram;
import com.battle.heroes.army.programs.computer.ComputerKnightProgram;
import com.battle.heroes.army.programs.user.UserArcherProgram;
import com.battle.heroes.army.programs.user.UserKnightProgram;
import com.battle.heroes.util.GameSpeedUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(5)
class SimulateBattleTest {

    @Test
    @DisplayName("Если армия игрока пуста, компьютер не атакует")
    void emptyArmyEndsBattleImmediately() throws InterruptedException {
        SimulateBattleImpl battle = new SimulateBattleImpl();
        Unit enemy = new Unit("C", "Archer", 10, 2, 20, "Ranged combat", Map.of(), Map.of(), 0, 0);
        Army players = new Army();
        Army computers = new Army(List.of(enemy));
        enemy.setProgram(new Program(enemy, computers, players, new GameSpeedUtil(0)) {
            @Override
            public Unit attack() {
                return fail("При пустой армии противника ход невозможен");
            }
        });

        battle.simulate(players, computers);

        assertEquals(10, enemy.getHealth());
    }

    @Test
    @DisplayName("Армии чередуют ходы по убыванию атаки и пропускают погибших")
    void alternatesArmiesInAttackOrder() throws Exception {
        SimulateBattleImpl battle = new SimulateBattleImpl();
        GameSpeedUtil speed = new GameSpeedUtil(0);
        Unit p1 = new Unit("P1", "Archer", 10, 4, 20, "Ranged combat", Map.of(), Map.of(), 24, 0);
        Unit p2 = new Unit("P2", "Archer", 10, 2, 20, "Ranged combat", Map.of(), Map.of(), 24, 1);
        Unit dead = new Unit("Dead", "Archer", 0, 9, 20, "Ranged combat", Map.of(), Map.of(), 24, 2);
        dead.setAlive(false);
        Unit c1 = new Unit("C1", "Archer", 10, 5, 20, "Ranged combat", Map.of(), Map.of(), 2, 0);
        Unit c2 = new Unit("C2", "Archer", 10, 3, 20, "Ranged combat", Map.of(), Map.of(), 2, 1);
        Army players = new Army(List.of(p2, dead, p1));
        Army computers = new Army(List.of(c2, c1));
        p1.setProgram(new UserArcherProgram(p1, players, computers, speed));
        p2.setProgram(new UserArcherProgram(p2, players, computers, speed));
        c1.setProgram(new ComputerArcherProgram(c1, computers, players, speed));
        c2.setProgram(new ComputerArcherProgram(c2, computers, players, speed));

        List<Unit> turns = new ArrayList<>();
        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, (PrintBattleLog) (attacker, target) -> turns.add(attacker));

        battle.simulate(players, computers);

        assertEquals(List.of(p1, c1, p2, c2), turns.subList(0, 4));
        assertFalse(turns.contains(dead));
    }

    @Test
    @DisplayName("Погибший теряет ход, а после последнего убийства бой сразу заканчивается")
    void skipsCasualtyAndStopsAfterLastKill() throws Exception {
        SimulateBattleImpl battle = new SimulateBattleImpl();
        GameSpeedUtil speed = new GameSpeedUtil(0);
        Unit player = new Unit("P", "Archer", 2, 3, 20, "Ranged combat", Map.of(), Map.of(), 24, 0);
        Unit first = new Unit("C1", "Archer", 3, 4, 20, "Ranged combat", Map.of(), Map.of(), 2, 0);
        Unit second = new Unit("C2", "Archer", 10, 2, 20, "Ranged combat", Map.of(), Map.of(), 2, 1);
        Unit reserve = new Unit("C3", "Archer", 10, 1, 20, "Ranged combat", Map.of(), Map.of(), 2, 2);
        Army players = new Army(List.of(player));
        Army computers = new Army(List.of(first, second, reserve));

        player.setProgram(new Program(player, players, computers, speed) {
            @Override
            public Unit attack() {
                first.setHealth(0);
                first.setAlive(false);
                return first;
            }
        });
        second.setProgram(new ComputerArcherProgram(second, computers, players, speed));
        first.setProgram(new ComputerArcherProgram(first, computers, players, speed));
        reserve.setProgram(new ComputerArcherProgram(reserve, computers, players, speed));

        List<Unit> turns = new ArrayList<>();
        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, (PrintBattleLog) (attacker, target) -> turns.add(attacker));

        battle.simulate(players, computers);

        assertEquals(List.of(player, second), turns);
        assertFalse(first.isAlive());
        assertFalse(player.isAlive());
        assertEquals(List.of(first, second, reserve), computers.getUnits());
    }

    @Test
    @DisplayName("Три лучника против одного завершают раунд в порядке армии при равной атаке")
    void largerArmyFinishesRound() throws Exception {
        SimulateBattleImpl battle = new SimulateBattleImpl();
        GameSpeedUtil speed = new GameSpeedUtil(0);
        Unit first = new Unit("P1", "Archer", 10, 2, 20, "Ranged combat", Map.of(), Map.of(), 24, 0);
        Unit second = new Unit("P2", "Archer", 10, 2, 20, "Ranged combat", Map.of(), Map.of(), 24, 1);
        Unit third = new Unit("P3", "Archer", 10, 2, 20, "Ranged combat", Map.of(), Map.of(), 24, 2);
        Unit enemy = new Unit("C", "Archer", 6, 2, 20, "Ranged combat", Map.of(), Map.of(), 2, 0);
        Army players = new Army(List.of(first, second, third));
        Army computers = new Army(List.of(enemy));
        for (Unit archer : players.getUnits()) {
            archer.setProgram(new UserArcherProgram(archer, players, computers, speed));
        }
        enemy.setProgram(new ComputerArcherProgram(enemy, computers, players, speed));

        List<Unit> turns = new ArrayList<>();
        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, (PrintBattleLog) (attacker, target) -> turns.add(attacker));

        battle.simulate(players, computers);

        assertEquals(List.of(first, enemy, second, third), turns);
        assertFalse(enemy.isAlive());
        assertEquals(0, enemy.getHealth());
    }

    @Test
    @DisplayName("В начале второго раунда учитывается изменившаяся атака")
    void recalculatesOrderEachRound() throws Exception {
        SimulateBattleImpl battle = new SimulateBattleImpl();
        GameSpeedUtil speed = new GameSpeedUtil(0);
        Unit first = new Unit("P1", "Archer", 10, 3, 20, "Ranged combat", Map.of(), Map.of(), 24, 0);
        Unit second = new Unit("P2", "Archer", 10, 2, 20, "Ranged combat", Map.of(), Map.of(), 24, 1);
        Unit enemy = new Unit("C", "Archer", 9, 1, 20, "Ranged combat", Map.of(), Map.of(), 2, 0);
        Army players = new Army(List.of(first, second));
        Army computers = new Army(List.of(enemy));
        first.setProgram(new UserArcherProgram(first, players, computers, speed));
        second.setProgram(new UserArcherProgram(second, players, computers, speed));
        enemy.setProgram(new ComputerArcherProgram(enemy, computers, players, speed));

        List<Unit> turns = new ArrayList<>();
        PrintBattleLog log = (attacker, target) -> {
            turns.add(attacker);
            if (attacker == second) {
                second.setBaseAttack(4);
            }
        };
        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, log);

        battle.simulate(players, computers);

        assertEquals(List.of(first, enemy, second, second), turns);
        assertEquals(0, enemy.getHealth());
    }

    @Test
    @DisplayName("Если пути нет у обеих сторон, журнал фиксирует два пропуска и бой завершается")
    void stopsAfterRoundWithoutTargets() throws Exception {
        SimulateBattleImpl battle = new SimulateBattleImpl();
        GameSpeedUtil speed = new GameSpeedUtil(0);
        Unit player = new Unit("P", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 24, 10);
        Unit enemy = new Unit("C", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 2, 10);
        Army players = new Army(List.of(player));
        Army computers = new Army(List.of(enemy));
        SuitableForAttackUnitsFinderImpl targets = new SuitableForAttackUnitsFinderImpl();
        UnitTargetPathFinder noPath = (attacker, target, units) -> List.of();
        player.setProgram(new UserKnightProgram(player, players, computers, speed, targets, noPath));
        enemy.setProgram(new ComputerKnightProgram(enemy, computers, players, speed, targets, noPath));

        List<Unit> turns = new ArrayList<>();
        PrintBattleLog log = (attacker, target) -> {
            assertTrue(turns.size() < 2, "После двух пропусков начался лишний раунд");
            if (attacker == player) {
                assertSame(player, target);
            } else {
                assertNull(target);
            }
            turns.add(attacker);
        };
        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, log);

        battle.simulate(players, computers);

        assertEquals(List.of(player, enemy), turns);
        assertEquals(30, player.getHealth());
        assertEquals(30, enemy.getHealth());
    }

    @DisplayName("За раунд гибнут бойцы обеих сторон, после третьего выстрела бой заканчивается")
    void handlesCasualtiesOnBothSidesInOneRound() throws Exception {
        SimulateBattleImpl battle = new SimulateBattleImpl();
        Army players = new Army();
        Army computers = new Army();
        GameSpeedUtil speed = new GameSpeedUtil(0);
        for (int i = 0; i < 4; i++) {
            Unit player = new Unit("P" + i, "Archer", 2, 2, 20, "Ranged combat", Map.of(), Map.of(), 24, i);
            player.setProgram(new UserArcherProgram(player, players, computers, speed));
            players.getUnits().add(player);
        }
        for (int i = 0; i < 2; i++) {
            Unit enemy = new Unit("C" + i, "Archer", 2, 2, 20, "Ranged combat", Map.of(), Map.of(), 2, i);
            enemy.setProgram(new ComputerArcherProgram(enemy, computers, players, speed));
            computers.getUnits().add(enemy);
        }

        List<Unit> turns = new ArrayList<>();
        List<Unit> casualties = new ArrayList<>();
        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, (PrintBattleLog) (attacker, target) -> {
            assertTrue(attacker.isAlive());
            assertFalse(casualties.contains(attacker), "Погибший боец получил ход");
            assertNotNull(target);
            assertFalse(target.isAlive());
            turns.add(attacker);
            casualties.add(target);
        });

        battle.simulate(players, computers);

        assertEquals(3, turns.size(), "После гибели последнего противника ходы прекращаются");
        assertSame(players.getUnits().get(0), turns.get(0));
        assertTrue(computers.getUnits().contains(turns.get(1)));
        assertTrue(players.getUnits().contains(turns.get(2)));
        assertNotSame(turns.get(0), turns.get(2), "Один боец не может ходить дважды за раунд");
        assertEquals(3, casualties.stream().distinct().count());
        assertEquals(3, players.getUnits().stream().filter(Unit::isAlive).count());
        assertTrue(computers.getUnits().stream().noneMatch(Unit::isAlive));
    }


    @Test
    @DisplayName("По 2000 бойцов с каждой стороны пропускают ход ровно один раз")
    void processesLargeRoundWithoutTargets() throws Exception {
        SimulateBattleImpl battle = new SimulateBattleImpl();
        Army players = new Army();
        Army computers = new Army();
        GameSpeedUtil speed = new GameSpeedUtil(0);
        // Проверяем очереди ходов независимо от размеров поля и поиска пути.
        for (Army army : List.of(players, computers)) {
            Army opponents = army == players ? computers : players;
            for (int i = 0; i < 2000; i++) {
                Unit unit = new Unit("U" + i, "Archer", 10, 1 + i % 17, 20,
                        "Ranged combat", Map.of(), Map.of(), 0, 0);
                unit.setProgram(new Program(unit, army, opponents, speed) {
                    @Override
                    public Unit attack() {
                        return null;
                    }
                });
                army.getUnits().add(unit);
            }
        }
        List<Unit> turns = new ArrayList<>();
        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, (PrintBattleLog) (attacker, target) -> turns.add(attacker));

        battle.simulate(players, computers);

        assertEquals(4000, turns.size());
        assertEquals(4000, turns.stream().distinct().count());
    }

    @Test
    @DisplayName("При прерывании атаки исключение передаётся вызывающему коду, а ход не записывается")
    void propagatesInterruption() throws Exception {
        SimulateBattleImpl battle = new SimulateBattleImpl();
        Unit player = new Unit("P", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 24, 10);
        Unit enemy = new Unit("C", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 2, 10);
        Army players = new Army(List.of(player));
        Army computers = new Army(List.of(enemy));
        InterruptedException stop = new InterruptedException("stop");
        player.setProgram(new Program(player, players, computers, new GameSpeedUtil(0)) {
            @Override
            public Unit attack() throws InterruptedException {
                throw stop;
            }
        });

        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, (PrintBattleLog) (attacker, target) -> fail("Незавершённый ход попал в журнал"));

        InterruptedException thrown = assertThrows(InterruptedException.class,
                () -> battle.simulate(players, computers));

        assertSame(stop, thrown);
    }

    @Test
    @DisplayName("В дуэли всадников каждая атака попадает в журнал один раз")
    void knightDuelLogsEveryAttack() throws Exception {
        SimulateBattleImpl battle = new SimulateBattleImpl();
        GameSpeedUtil speed = new GameSpeedUtil(0);
        Unit player = new Unit("P", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 24, 10);
        Unit enemy = new Unit("C", "Knight", 30, 5, 50, "Close combat", Map.of(), Map.of(), 2, 10);
        Army players = new Army(List.of(player));
        Army computers = new Army(List.of(enemy));
        SuitableForAttackUnitsFinderImpl targets = new SuitableForAttackUnitsFinderImpl();
        UnitTargetPathFinderImpl paths = new UnitTargetPathFinderImpl();
        player.setProgram(new UserKnightProgram(player, players, computers, speed, targets, paths));
        enemy.setProgram(new ComputerKnightProgram(enemy, computers, players, speed, targets, paths));

        List<String> log = new ArrayList<>();
        Field field = SimulateBattleImpl.class.getDeclaredField("printBattleLog");
        field.setAccessible(true);
        field.set(battle, (PrintBattleLog) (attacker, target) ->
                log.add(attacker.getName() + ">" + target.getName()));

        battle.simulate(players, computers);

        assertEquals(List.of("P>C", "C>P", "P>C", "C>P", "P>C", "C>P",
                "P>C", "C>P", "P>C", "C>P", "P>C"), log);
        assertEquals(5, player.getHealth());
        assertTrue(player.isAlive());
        assertFalse(enemy.isAlive());
        assertEquals(24, player.getxCoordinate());
        assertEquals(2, enemy.getxCoordinate());
    }
}
