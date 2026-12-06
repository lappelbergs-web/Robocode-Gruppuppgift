package grupp5;

import java.io.Serializable;

/**
 * En lagkamrats namn och position. Skickas varje tur med broadcastMessage,
 * därför måste klassen vara Serializable.
 * Robotarna använder positionen för att hålla elden när en lagkamrat
 * står nära skottlinjen. Positionen är i pixlar på slagfältet.
 */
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
