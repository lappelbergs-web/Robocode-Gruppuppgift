package grupp5;

import java.io.Serializable;

public class TeammateInfo implements Serializable {

    private final String name;
    private final double x;
    private final double y;

    public TeammateInfo(String name, double x, double y) {
        this.name = name;
        this.x = x;
        this.y = y;
    }

    public String getName() {
        return name;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}
