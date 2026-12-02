package manager;

import java.util.*;

public class SuguruGenerator {
    private static final Random random = new Random();

    public static SuguruPuzzle generateForLevel(int level){
        int rows, cols, maxClusterSize;
        double clueRatio;

        if(level <= 3){
            rows = 5; cols = 5; maxClusterSize = 4; clueRatio = 0.48;
        }else if(level<= 6){
            rows = 6; cols = 6; maxClusterSize = 5; clueRatio = 0.36;            
        }else if(level <=9){
            rows = 7; cols = 7; maxClusterSize = 6; clueRatio = 0.28;
        }else{
            rows = 8; cols = 8; maxClusterSize = 7; clueRatio = 0.24;
        }

        return generatePuzzle(rows, cols, maxClusterSize, clueRatio);
    }

    public static SuguruPuzzle generatePuzzle(int rows, int cols, int maxClusterSize, double clueRatio){
        while(true){
            int[][] regions = createRandomRegions(rows, cols, maxClusterSize);
            int[][] solution = new int[rows][cols];
            int[] regionSizes = computeRegionSizes(regions);

            if(!fillSolution(solution, regions, regionSizes, 0, 0)) continue;

            int[][] initialGrid = new int[rows][cols];
            List<int[]> allCells = new ArrayList<>();
            for(int r = 0; r < rows; r++){
                for(int c =0; c<cols; c++){
                    initialGrid[r][c] = solution[r][c];
                    allCells.add(new int[]{r, c});
                }
            }

            Collections.shuffle(allCells, random);
            int totalCells = rows * cols;
            int hiddenCells = totalCells - (int) Math.round(totalCells * clueRatio);

            for(int i = 0; i < hiddenCells; i++){
                initialGrid[allCells.get(i)[0]][allCells.get(i)[1]] = 0;
            }
            return new SuguruPuzzle(regions, initialGrid);
        }
    }

    private static int[][] createRandomRegions(int rows, int cols, int maxClusterSize){
        int[][] regions = new int[rows][cols];
        for(int r = 0; r< rows; r++){
            for(int c = 0; c< cols; c++){
                regions[r][c] = -1;
            }
        }

        List<int[]> cells = new ArrayList<>();
        for(int r = 0; r<rows; r++){
            for( int c = 0; c< cols; c++){
                cells.add(new int[]{r, c});
            }
        }

        Collections.shuffle(cells, random);

        int regionID = 0;
        int[][] dirs = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

        for(int[] start : cells){
            int sr = start[0], sc = start[1];
            if(regions[sr][sc] != -1) continue;

            int targetSize = (random.nextDouble() < 0.12) ? 1 : (2 + random.nextInt(maxClusterSize -1));
            List<int[]> cluster = new ArrayList<>();
            cluster.add(new int[]{sr, sc});
            regions[sr][sc] = regionID;

            while(cluster.size() < targetSize){
                List<int[]>  candidates = new ArrayList<>();
                for(int[] cell: cluster){
                    for(int[] d : dirs){
                        int nr = cell[0] + d[0], nc = cell[1] + d[1];
                        if(nr >= 0 && nr< rows&& nc >= 0 && nc < cols && regions[nr][nc] == -1){
                            candidates.add(new int[]{nr, nc});
                        }
                    }
                }
                if(candidates.isEmpty()) break;
                int[] chosen = candidates.get(random.nextInt(candidates.size()));
                regions[chosen[0]][chosen[1]] = regionID;
                cluster.add(chosen);
            }
            regionID++;
        }
        return regions;
    }

    private static int[] computeRegionSizes(int[][] regions){
        int maxID = 0;
        for(int[] row : regions){
            for(int id: row){
                if(id>maxID){
                    maxID = id;
                }
            }
        }

        int[] sizes = new int[maxID +1];
        for(int[] rows: regions){
            for(int id: rows){
                sizes[id]++;
            }
        }
        return sizes;
    }

    private static boolean fillSolution(int[][] grid, int[][] regions, int[] regionSizes, int r, int c){
        int rows = grid.length, cols = grid[0].length;
        if(r == rows) return true;

        int nextR = (c+1 == cols) ? r+1 : r;
        int nextC = (c+1 == cols) ? 0 : c+1;

        int maxVal = regionSizes[regions[r][c]];
        List<Integer> nums = new ArrayList<>();
        for(int n =1 ; n<= maxVal; n++){
            nums.add(n);
        }
        Collections.shuffle(nums, random);

        for(int num: nums){
            if(isSafe(grid, regions, r, c, num)){
                grid[r][c] = num;
                if(fillSolution(grid, regions, regionSizes, nextR, nextC))return true;
                grid[r][c] = 0;
            }
        }
        return false;
    }

    private static boolean isSafe(int[][] grid, int[][] regions, int r, int c , int num ){
        int rows = grid.length, cols = grid[0].length, reg = regions[r][c];
        for(int i = 0; i<rows; i++){
            for(int j = 0; j<cols; j++){
                if(regions[i][j] == reg && grid[i][j] == num) return false;
            }
        }

        for(int dr = -1; dr<= 1; dr++){
            for(int dc = -1; dc<=1; dc++){
                if(dr == 0 && dc == 0) continue;
                int nr = dr + r , nc = dc + c;
                if(nr >= 0 && nr < rows && nc >= 0 && nc < cols && grid[nr][nc] == num)return false;
            }
        }
        return true;
    }   

}
