package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.function.Consumer;

import manager.SoundManager;
import manager.SuguruPuzzle;
import manager.SuguruPuzzle.MoveResult;;

public class SuguruBoardPanel extends JPanel{
    private SuguruPuzzle puzzle;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private final Consumer<MoveResult> onStatusUpdate;

    private static final Color Player = new Color(115, 45, 195);
    private static final Color Teal = new Color(0, 165, 165);
    private static final Color Fill = new Color(0, 180, 180, 35);

    public SuguruBoardPanel(SuguruPuzzle puzzle, Consumer<MoveResult> onStatusUpdate){
        this.puzzle = puzzle;
        this.onStatusUpdate = onStatusUpdate;
        setBackground(Color.WHITE);
        setFocusable(true);

        addMouseListener(new MouseAdapter(){
            @Override 
            public void mousePressed(MouseEvent e){
                requestFocusInWindow();
                if(SuguruBoardPanel.this.puzzle == null) return;

                int rows = SuguruBoardPanel.this.puzzle.getRows();
                int cols = SuguruBoardPanel.this.puzzle.getCols();
                int cellSize = Math.min(getWidth() / cols, getHeight() / rows);
                int offsetX = (getWidth() - cellSize * cols) / 2;
                int offsetY = (getHeight() - cellSize * rows) / 2;

                int col = (e.getX() - offsetX) / cellSize;
                int row = (e.getY() - offsetY) / cellSize;

                if(SuguruBoardPanel.this.puzzle.inBounds(row, col)){
                    selectedRow = row;
                    selectedCol = col;
                    repaint();
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override 
            public void keyPressed(KeyEvent e){
                if(SuguruBoardPanel.this.puzzle == null || selectedRow == -1 || selectedCol == -1)return;

                int code = e.getKeyCode();
                if(code >= KeyEvent.VK_1 && code <= KeyEvent.VK_9){
                    placeNumber(code - KeyEvent.VK_0);
                } else if (code >= KeyEvent.VK_NUMPAD1 && code <= KeyEvent.VK_NUMPAD9) {
                    placeNumber(code - KeyEvent.VK_NUMPAD0);
                } else if (code == KeyEvent.VK_BACK_SPACE || code == KeyEvent.VK_DELETE || code == KeyEvent.VK_0) {
                    clearSelectedCell();
                } else if (code == KeyEvent.VK_UP && selectedRow > 0) {
                    selectedRow--;
                    repaint();
                } else if (code == KeyEvent.VK_DOWN && selectedRow < SuguruBoardPanel.this.puzzle.getRows() - 1) {
                    selectedRow++;
                    repaint();
                } else if (code == KeyEvent.VK_LEFT && selectedCol > 0) {
                    selectedCol--;
                    repaint();
                } else if (code == KeyEvent.VK_RIGHT && selectedCol < SuguruBoardPanel.this.puzzle.getCols() - 1) {
                    selectedCol++;
                    repaint();
                }
            }
        });
    }

    public void setPuzzle(SuguruPuzzle puzzle){
        this.puzzle = puzzle;
        this.selectedRow = -1;
        this.selectedCol = -1;
        repaint();
    }

    public SuguruPuzzle getPuzzle(){
        return puzzle;
    }

    public void placeNumber(int num){
        if(puzzle == null) return;
        notifyStatus(puzzle.tryPlaceNumber(selectedRow, selectedCol, num));
        repaint();
        requestFocusInWindow();
    }

    public void clearSelectedCell(){
        if(puzzle == null) return;
        notifyStatus(puzzle.clearCell(selectedRow, selectedCol));
        repaint();
        requestFocusInWindow();
    }

    public void undoMove(){
        if(puzzle == null) return;
        notifyStatus(puzzle.undoLastMove());
        repaint();
        requestFocusInWindow();
    }

    public void useHint(){
        if(puzzle == null) return;
        notifyStatus(puzzle.applyHintFromCurrentState());
        repaint();
        requestFocusInWindow();
    }

    public void solveFromCurrentState(){
        if(puzzle == null)return;
        boolean solved = puzzle.solveFromCurrentState();
        if(solved){
            notifyStatus(new MoveResult(true, "Solved from your latest board configuration"));
            SoundManager.playSFX("autoSolve.wav"); 

        }else{
            notifyStatus(new MoveResult(false, "DEAD END: Unsolvable state. Undo or Clear!"));
        }
        repaint();
        requestFocusInWindow();
    }

    public boolean submitBoard() {
        if (puzzle == null) return false;
        if (puzzle.isSolved()) {
            notifyStatus(new MoveResult(true, "SOLVED!! Advancing to the next level!"));
            return true;
        } else {
            notifyStatus(new MoveResult(false, "ERROR!! Fill all empty cells validly before submitting."));
            return false;
        }
    }
    
    public void notifyStatus(MoveResult result){
        if(onStatusUpdate != null && result != null){
            onStatusUpdate.accept(result);
        }
    }

    @Override 
    public void paintComponent(Graphics g){
        super.paintComponent(g);
        if(puzzle == null)return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int rows = puzzle.getRows();
        int cols = puzzle.getCols();
        int cellSize = Math.min(getWidth()/ cols, getHeight() / rows);
        int offsetX = (getWidth() - cellSize * cols) / 2;
        int offsetY = (getHeight() - cellSize * rows) / 2;
        
        for(int r = 0; r<= rows; r++){
            for(int c = 0; c<= cols; c++){
                int x = offsetX + c * cellSize;
                int y = offsetY + r * cellSize;
                g2.setColor(Color.WHITE);
                g2.fillRect(x, y, cellSize, cellSize);

                if(r == selectedRow && c == selectedCol){
                    g2.setColor(Fill);
                    g2.fillRect(x, y, cellSize, cellSize);
                }

            }
        }

        g2.setColor(new Color(205, 210, 215));
        g2.setStroke(new BasicStroke(1.2f));
        for(int r = 0; r< rows; r++){
            int y = offsetY + r * cellSize;
            g2.drawLine(offsetX, y, offsetX + cols * cellSize, y);
        }
        for(int c =0; c< cols; c++){
            int x = offsetX + c * cellSize;
            g2.drawLine(x, offsetY, x, offsetY + rows * cellSize);
        }

        g2.setColor(new Color(25, 28, 32));
        g2.setStroke(new BasicStroke(4.0f, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));
        for(int r = 0; r< rows; r++){
            for(int c = 0; c< cols; c++){
                int x = offsetX + c * cellSize;
                int y = offsetY + r * cellSize;
                int reg = puzzle.getRegion(r, c);

                if (r == 0 || puzzle.getRegion(r - 1, c) != reg) g2.drawLine(x, y, x + cellSize, y);
                if (r == rows - 1 || puzzle.getRegion(r + 1, c) != reg) g2.drawLine(x, y + cellSize, x + cellSize, y + cellSize);
                if (c == 0 || puzzle.getRegion(r, c - 1) != reg) g2.drawLine(x, y, x, y + cellSize);
                if (c == cols - 1 || puzzle.getRegion(r, c + 1) != reg) g2.drawLine(x + cellSize, y, x + cellSize, y + cellSize);
            }
        }

        if (selectedRow != -1 && selectedCol != -1) {
        int sx = offsetX + selectedCol * cellSize;
        int sy = offsetY + selectedRow * cellSize;
        g2.setColor(Teal);
        g2.setStroke(new BasicStroke(3.0f));
        g2.drawRect(sx + 2, sy + 2, cellSize - 4, cellSize - 4);
        }

               g2.setFont(new Font("SansSerif", Font.BOLD, (int) (cellSize * 0.48)));
        FontMetrics fm = g2.getFontMetrics();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int val = puzzle.getValue(r, c);
                if (val != 0) {
                    String text = String.valueOf(val);
                    int x = offsetX + c * cellSize + (cellSize - fm.stringWidth(text)) / 2;
                    int y = offsetY + r * cellSize + ((cellSize - fm.getHeight()) / 2) + fm.getAscent();
                    g2.setColor(puzzle.isFixed(r, c) ? Color.BLACK : Player);
                    g2.drawString(text, x, y);
                }
            }
        }

        g2.dispose();
    }
}
