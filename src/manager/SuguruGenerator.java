package manager;

import java.awt.Point;
import java.util.*;

//generates a randomized puzzle that scale in grid size, and difficulty
public class SuguruGenerator {
    private static final Random random = new Random();
    private static int backtrackSteps; //Tracks recursive steps 

    //Checks what level you are and creates difficulty accordigly
    public static SuguruPuzzle generateForLevel(int level) {
        int rows, cols, maxClusterSize;
        double clueRatio;

        if (level <= 3) {
            rows = 5; cols = 5; maxClusterSize = 4; clueRatio = 0.48;
        } else if (level <= 6) {
            rows = 6; cols = 6; maxClusterSize = 5; clueRatio = 0.36;
        } else{
            rows = 7; cols = 7; maxClusterSize = 5; clueRatio = 0.28;
        }

        return generatePuzzle(rows, cols, maxClusterSize, clueRatio);
    }

    //main puzzle generator
    public static SuguruPuzzle generatePuzzle(int rows, int cols, int maxClusterSize, double clueRatio) {
        while (true) {
            int[][] regions = createRandomRegions(rows, cols, maxClusterSize);
            int[][] solution = new int[rows][cols];

            //Build cluster lookup lists so isSafe runs in O(|Cluster|) time
            int maxID = 0;
            for (int[] row : regions) {
                for (int id : row) if (id > maxID) maxID = id;
            }
            List<List<Point>> regionCells = new ArrayList<>(maxID + 1);
            for (int i = 0; i <= maxID; i++) regionCells.add(new ArrayList<>());
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    regionCells.get(regions[r][c]).add(new Point(r, c));
                }
            }
            
            //if a random cluster layout takes more than 1500 steps discard and will then try a fresh new layout
            backtrackSteps = 0;
            if (!fillSolutionMRV(solution, regions, regionCells, rows * cols)) {
                continue;
            }

            //copy solved board and collect all coordinates to create random clue hiding
            int[][] initialGrid = new int[rows][cols];
            List<int[]> allCells = new ArrayList<>();
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    initialGrid[r][c] = solution[r][c];
                    allCells.add(new int[]{r, c});
                }
            }

            //suffle to pick random cells to hide
            Collections.shuffle(allCells, random);
            int totalCells = rows * cols;
            int hiddenCells = totalCells - (int) Math.round(totalCells * clueRatio);

            for (int i = 0; i < hiddenCells; i++) {
                initialGrid[allCells.get(i)[0]][allCells.get(i)[1]] = 0;
            }
            return new SuguruPuzzle(regions, initialGrid);
        }
    }

    //Shuffles all cells, picks an unassigned seed cell, and randomly absorbs adjacent
    // 4 directional neighbors until the cluster reaches its random target size (1..maxClusterSize).
    private static int[][] createRandomRegions(int rows, int cols, int maxClusterSize) {
        int[][] regions = new int[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                regions[r][c] = -1; //-1 = unassigned cell
            }
        }

        List<int[]> cells = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells.add(new int[]{r, c});
            }
        }
        Collections.shuffle(cells, random);

        int regionID = 0;
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for (int[] start : cells) {
            int sr = start[0], sc = start[1];
            if (regions[sr][sc] != -1) continue;

            int targetSize = (random.nextDouble() < 0.12) ? 1 : (2 + random.nextInt(maxClusterSize - 1));
            List<int[]> cluster = new ArrayList<>();
            cluster.add(new int[]{sr, sc});
            regions[sr][sc] = regionID;

            while (cluster.size() < targetSize) {
                List<int[]> candidates = new ArrayList<>();
                for (int[] cell : cluster) {
                    for (int[] d : dirs) {
                        int nr = cell[0] + d[0], nc = cell[1] + d[1];
                        if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && regions[nr][nc] == -1) {
                            candidates.add(new int[]{nr, nc});
                        }
                    }
                }
                if (candidates.isEmpty()) break;
                int[] chosen = candidates.get(random.nextInt(candidates.size()));
                regions[chosen[0]][chosen[1]] = regionID;
                cluster.add(chosen);
            }
            regionID++;
        }
        return regions;
    }

    //instead of ells left to right, always selects the empty
    private static boolean fillSolutionMRV(int[][] grid, int[][] regions, List<List<Point>> regionCells, int emptyLeft) {
        if (emptyLeft == 0) return true;    // base case is all cells are filled
        if (++backtrackSteps > 1500) return false; 

        int rows = grid.length, cols = grid[0].length;
        int bestR = -1, bestC = -1;
        List<Integer> bestCandidates = null;

        //scan for empty cells to find the most constrained cell
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] == 0) {
                    List<Point> cluster = regionCells.get(regions[r][c]);
                    int maxVal = cluster.size();
                    List<Integer> valid = new ArrayList<>(maxVal);

                    for (int num = 1; num <= maxVal; num++) {
                        if (isSafe(grid, cluster, r, c, num)) {
                            valid.add(num);
                        }
                    }

                    if (valid.isEmpty()) return false;

                    if (bestCandidates == null || valid.size() < bestCandidates.size()) {
                        bestCandidates = valid;
                        bestR = r;
                        bestC = c;
                        if (valid.size() == 1) break;
                    }
                }
            }
            if (bestCandidates != null && bestCandidates.size() == 1) break;
        }

        Collections.shuffle(bestCandidates, random);
        for (int num : bestCandidates) {
            grid[bestR][bestC] = num;
            if (fillSolutionMRV(grid, regions, regionCells, emptyLeft - 1)) {
                return true;
            }
            grid[bestR][bestC] = 0;
        }
        return false;
    }

    //checks if num is not yet in the cluster and not in any of the 8 sorrounding cells
    private static boolean isSafe(int[][] grid, List<Point> cluster, int r, int c, int num) {
        int rows = grid.length, cols = grid[0].length;

        for (Point cell : cluster) {
            if (grid[cell.x][cell.y] == num) return false;
        }

        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int nr = dr + r, nc = dc + c;
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc] == num) return false;
            }
        }
        return true;
    }
}
