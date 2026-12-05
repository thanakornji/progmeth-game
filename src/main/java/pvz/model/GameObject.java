package pvz.model;

/** Base class of everything on the field. Positions are measured in grid cells. */
public abstract class GameObject implements Updatable {
    private double x;
    private final int row;

    protected GameObject(double x, int row) {
        this.x = x;
        this.row = row;
    }

    public double getX() { return x; }
    public int getRow() { return row; }
    protected void setX(double x) { this.x = x; }

    /** Name used by the view to decide how to draw this object. */
    public abstract String getName();
}
