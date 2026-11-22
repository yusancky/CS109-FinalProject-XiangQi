package app.model.piece;

public class MoveRecord {
    public int fromCol,fromRow;
    public int toCol,toRow;
    public Piece movedPiece;
    public Piece eatenPiece;
    public MoveRecord(int fromCol, int fromRow, int toCol, int toRow, Piece movedPiece, Piece eatenPiece) {
        this.fromCol = fromCol;
        this.fromRow = fromRow;
        this.toCol = toCol;
        this.toRow = toRow;
        this.movedPiece = movedPiece;
        this.eatenPiece = eatenPiece;
    }
}
