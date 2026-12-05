package grupp5;

import java.io.Serializable;

public class EnemyInfo implements Serializable {

    private final String name;
    private final double x;
    private final double y;
    private final double heading;
    private final double velocity;
    private final double energy;
    private final long lastSeen;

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

    public double distanceTo(double fromX, double fromY) {
        return Math.hypot(x - fromX, y - fromY);
    }

    public boolean isOlderThan(long now, int maxAge) {
        return now - lastSeen > maxAge;
    }
}
