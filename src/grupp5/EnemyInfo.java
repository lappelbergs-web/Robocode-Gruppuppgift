package grupp5;

import java.io.Serializable;

/**
 * En motståndare som någon i laget har sett. Skickas med broadcastMessage,
 * därför måste klassen vara Serializable.
 * Positionen är i pixlar på slagfältet. Alla vinklar är i grader (0 = norr).
 */
public class EnemyInfo implements Serializable {

    private final String name;
    private final double x;
    private final double y;
    private final double heading;   // riktning fienden körde när den sågs
    private final double velocity;  // pixlar per tur, negativt betyder att den backar
    private final double energy;
    private final long lastSeen;    // turen då informationen samlades in

    public EnemyInfo(String name, double x, double y, double heading,
                     double velocity, double energy, long lastSeen) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.heading = heading;
        this.velocity = velocity;
        this.energy = energy;
        this.lastSeen = lastSeen;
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

    public double getHeading() {
        return heading;
    }

    public double getVelocity() {
        return velocity;
    }

    public double getEnergy() {
        return energy;
    }

    public long getLastSeen() {
        return lastSeen;
    }

    /** Avstånd i pixlar från en punkt till motståndaren. */
    public double distanceTo(double fromX, double fromY) {
        return Math.hypot(x - fromX, y - fromY);
    }

    /** Sant när uppgiften är äldre än maxAge turer och inte längre går att lita på. */
    public boolean isOlderThan(long now, int maxAge) {
        return now - lastSeen > maxAge;
    }
}
