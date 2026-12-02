package manager;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class SuguruPuzzle {
    public static class Move {
        public final int row, col, oldValue, newValue;
        public Move(int row, int col, int oldValue, int newValue) {
            this.row = row;
            this.col = col;
            this.oldValue = oldValue;
            this.newValue = newValue;
        }
    }

    public static class MoveResult {
        public final boolean allowed;
        public final String message;
        public MoveResult(boolean allowed, String message) {
            this.allowed = allowed;
            this.message = message;
        }
    }
    

    private final int rows;
    private final int cols;
    private final int[][] regionMap;
    private final int[][] grid;
    private final boolean[][] fixedClues;
    private final List<List<Point>> regionCells;
    private final Deque<Move> moveHistory;


    
    public SuguruPuzzle(int[][] regions, int[][] initialGrid){
        this.rows = regions.length;
        this.cols = regions[0].length;
        this.regionMap = new int[rows][cols];
        this.grid = new int[rows][cols];
        this.fixedClues = new boolean[rows][cols];
        this.moveHistory = new ArrayDeque<>();

        int maxRegionID = 0;

        for(int r = 0; r < rows; r++){
            for(int c = 0; c< cols; c++){
                this.regionMap[r][c] = regions[r][c];
                this.grid[r][c] = initialGrid[r][c];
                this.fixedClues[r][c] = (initialGrid[r][c] != 0);
                if(regions[r][c] > maxRegionID){
                    maxRegionID = regions[r][c];
                }
            }
        }

    this.regionCells = new ArrayList<>(maxRegionID + 1);
        for (int i = 0; i <= maxRegionID; i++) {
            this.regionCells.add(new ArrayList<>());
        }
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                this.regionCells.get(regions[r][c]).add(new Point(r, c));
            }
        }
    }

        public MoveResult tryPlaceNumber(int r, int c, int num){
            if(!inBounds(r, c)){
                return new MoveResult(false, "ERROR!! Please select a cell on the grid first.");
            }
            if(fixedClues[r][c]){
                return new MoveResult(false, "ERROR!! Cannot modify a pre-filled cell.");
            }

            int maxVal = getRegionSize(r, c);
            if(num < 1 || num > maxVal){
                return new MoveResult(false, "ERROR!! Please input numbers 1 to "+ maxVal + ".");
            }

            int regID = regionMap[r][c];
            for(Point cell : regionCells.get(regID)){
                if((cell.x != r || cell.y != c) && grid[cell.x][cell.y] == num){
                    return new MoveResult(false, "ERROR!! number "+ num +" already exist in this cell.");
                }
            }

            for(int dr = -1; dr <= 1; dr++){
                for(int dc = -1; dc<= 1; dc++){
                    if(dr ==0 && dc == 0)continue;
                    int nr = r+ dr , nc = c+ dc;
                    if(inBounds(nr, nc) && grid[nr][nc] == num){
                        return new MoveResult(false, "ERROR!! Number " + num + " touches an adjacent " + num + ".");
                    }
                }
            }

            int oldVal = grid[r][c];
            moveHistory.push(new Move(r, c, oldVal, num));
            grid[r][c] = num;
            return new MoveResult(true, "VALID!! "+ num + " Placed  at ("+ (r+1) +"," + (c+1) +").");
        
        }
    
    public MoveResult clearCell(int r, int c){
        if(!inBounds(r, c)){
            return new MoveResult(false, "Select acell to clear.");
        }
        if(fixedClues[r][c]){
            return new MoveResult(false, "ERROR!! Cannot clear a pre-filled clue cell.");
        }
        if(grid[r][c] == 0){
            return new MoveResult(false, "Cell is already empty.");
        }

        int oldVal = grid[r][c];
        moveHistory.push(new Move(r, c, oldVal, 0));
        grid[r][c] = 0;
        return new MoveResult(true, "SUCCESS!! Cleard cell (" + (r+1) + "," + (c+1) +").");
    }

    public MoveResult undoLastMove(){
        if(moveHistory.isEmpty()){
            return new MoveResult(false, "Failed!! No moves to undo");
        }
            Move last = moveHistory.pop();
            grid[last.row][last.col] = last.oldValue;
            return new MoveResult(true, "SUCCESS!! Undid last action");
    }

    public boolean solveFromCurrentState(){
        for(int r = 0; r< rows; r++){
            for(int c = 0; c< cols; c++){
                if(grid[r][c] == 0){
                    int maxVal = getRegionSize(r, c);
                    for(int num =1; num<= maxVal; num++){
                        if(isSafeForSolver(r, c, num)){
                            grid[r][c] = num;
                            if(solveFromCurrentState()){
                                return true;
                            }
                            grid[r][c] = 0;
                            
                        }
                    }
                    
                    return false;
                }
            }
        }
        return true;
    }

    public MoveResult applyHintFromCurrentState(){
        int[][] backup = new int[rows][cols];
        for(int r =0; r < rows; r++){
            System.arraycopy(grid[r], 0, backup[r], 0, cols);
        }

        if(!solveFromCurrentState()){
            for(int r = 0; r<rows; r++){
                System.arraycopy(backup[r], 0, grid[r], 0, cols);
            }
            return new MoveResult(false, "ERROR!! No valid solutions exist from your current placemnets! Try undo or clear");

        }

        int hintR = -1, hintC = -1, hintVal = 0;
        for(int r =0; r<rows; r++){
            for(int c = 0; c< cols; c++){
                if(backup[r][c] == 0 && hintR == -1){
                    hintR = r;
                    hintC = c;
                    hintVal = grid[r][c];
                }
                grid[r][c] = backup[r][c];
            }
        }

        if(hintR != -1){
            return tryPlaceNumber(hintR, hintC, hintVal);    
        }
        return new MoveResult(false, "Board is already complete");
    }

    private boolean isSafeForSolver(int r, int c, int num){
        int regID = regionMap[r][c];
        for(Point cell:regionCells.get(regID)){
            if((cell.x != r || cell.y != c)  && grid[cell.x][cell.y] == num) return false;
        }
        for(int dr = -1; dr<= 1; dr++){
            for(int dc = -1; dc <= 1; dc++){
                if(dr == 0 && dc == 0) continue;
                int nr = r + dr, nc = c + dc;
                if(inBounds(nr, nc) && grid[nr][nc] == num) return false;
            }
        }

        return true;
    }

    public boolean isSolved(){
        for(int r = 0; r < rows; r++){
            for(int c = 0; c < cols; c++){
                int val = grid[r][c];
                if(val == 0 || !isSafeForSolver(r, c, val)) return false;
            }
        }
        return true;
    }


    //Methods
    public int getRows(){return rows;}
    public int getCols(){return cols;}
    public int getValue(int r, int c){return grid[r][c];}
    public int getRegion(int r, int c){return regionMap[r][c];}
    public int getRegionSize(int r, int c){return regionCells.get(regionMap[r][c]).size();}
    public boolean isFixed(int r, int c){return fixedClues[r][c];}
    public boolean inBounds(int r, int c){return r>= 0 && r < rows && c >= 0 && c < cols;}
}
