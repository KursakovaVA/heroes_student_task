package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;
    private static final int[][] DIRECTIONS = {
            {1, 0}, {-1, 0}, {0, 1}, {0, -1},
            {1, 1}, {1, -1}, {-1, 1}, {-1, -1}
    };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();
        if (!insideField(startX, startY) || !insideField(targetX, targetY)) {
            return List.of();
        }

        boolean[][] closed = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            int x = unit.getxCoordinate();
            int y = unit.getyCoordinate();
            if (unit.isAlive() && insideField(x, y)) {
                closed[x][y] = true;
            }
        }
        closed[targetX][targetY] = false;
        closed[startX][startY] = true;

        Edge[][] previous = new Edge[WIDTH][HEIGHT];
        ArrayDeque<Edge> queue = new ArrayDeque<>();
        queue.addLast(new Edge(startX, startY));
        while (!queue.isEmpty()) {
            Edge current = queue.removeFirst();
            if (current.getX() == targetX && current.getY() == targetY) {
                return restorePath(current, previous);
            }

            for (int[] direction : DIRECTIONS) {
                int x = current.getX() + direction[0];
                int y = current.getY() + direction[1];
                if (!insideField(x, y) || closed[x][y]) {
                    continue;
                }
                closed[x][y] = true;
                previous[x][y] = current;
                queue.addLast(new Edge(x, y));
            }
        }
        return List.of();
    }

    private static boolean insideField(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }

    private static List<Edge> restorePath(Edge current, Edge[][] previous) {
        List<Edge> path = new ArrayList<>();
        while (current != null) {
            path.add(current);
            current = previous[current.getX()][current.getY()];
        }
        Collections.reverse(path);
        return path;
    }
}