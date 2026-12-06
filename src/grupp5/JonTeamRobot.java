package grupp5;

import robocode.*;
import robocode.util.Utils;

import java.awt.Color;
import java.awt.geom.Line2D;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * JonTeamRobot - lagets Jägare.
 *
 * Jagar lagets gemensamma mål på cirka 300 pixlars avstånd.
 * Skjuter bara när kanonen pekar nästan exakt rätt, och byter riktning
 * när fienden skjuter så att den är svår att träffa.
 * Alla vinklar är i grader (0 = norr).
 */
public class JonTeamRobot extends TeamRobot {

    private static final double BASE_WALL_MARGIN = 60;  // pixlar, växer efter väggträffar
    private static final double SAFETY_DISTANCE = 40;   // pixlar från skottlinjen
    private static final int MAX_ENEMY_AGE = 30;        // turer
    private static final double PREFERRED_DISTANCE = 300;
    private static final double AIM_TOLERANCE = 3;      // max kanonfel när vi skjuter
    private static final double ROBOT_HALF_SIZE = 18;   // så att siktet inte hamnar i väggen

    private final ArrayList<EnemyInfo> enemies = new ArrayList<>();
    private final ArrayList<TeammateInfo> teammates = new ArrayList<>();
    private int moveDirection = 1;  // 1 = framåt, -1 = bakåt
    private int hitsTaken = 0;      // träffar denna runda, se dodgeChance()
    private int wallsHit = 0;       // väggträffar denna runda, se getWallMargin()

    @Override
    public void run() {
        setUp();
        while (true) {
            setTurnRadarRight(Double.POSITIVE_INFINITY);
            shareWithTeam(new TeammateInfo(getName(), getX(), getY()));

            EnemyInfo target = chooseTarget();
            if (target != null) {
                aimAndFire(target);
            }
            move(target);
            execute();
        }
    }

    @Override
    public void onScannedRobot(ScannedRobotEvent e) {
        if (isTeammate(e.getName())) {
            return;
        }
        EnemyInfo enemy = createEnemyInfo(e);
        // Fienden sänkte energin med en kulas styrka: den sköt just, så vik av direkt.
        if (hasEnemyFired(enemy)) {
            reverseDirection();
        }
        updateEnemy(enemy);
        shareWithTeam(enemy);
    }

    @Override
    public void onMessageReceived(MessageEvent e) {
        if (e.getMessage() instanceof EnemyInfo) {
            updateEnemy((EnemyInfo) e.getMessage());
        } else if (e.getMessage() instanceof TeammateInfo) {
            updateTeammate((TeammateInfo) e.getMessage());
        }
    }

    @Override
    public void onHitByBullet(HitByBulletEvent e) {
        hitsTaken++;          // påverkar dodgeChance() längre fram i rundan
        reverseDirection();
    }

    @Override
    public void onHitRobot(HitRobotEvent e) {
        reverseDirection();
        if (!isTeammate(e.getName())) {
            fireAtRammer(e);
        }
    }

    @Override
    public void onHitWall(HitWallEvent e) {
        wallsHit++;
        turnTowardCenter();
    }

    @Override
    public void onRobotDeath(RobotDeathEvent e) {
        removeRobot(e.getName());
    }

    private void setUp() {
        setColors(new Color(30, 100, 40), Color.GREEN, Color.YELLOW);
        setAdjustGunForRobotTurn(true);
        setAdjustRadarForGunTurn(true);
        setAdjustRadarForRobotTurn(true);
    }

    private EnemyInfo createEnemyInfo(ScannedRobotEvent e) {
        double angle = Math.toRadians(getHeading() + e.getBearing());
        double x = getX() + e.getDistance() * Math.sin(angle);
        double y = getY() + e.getDistance() * Math.cos(angle);
        return new EnemyInfo(e.getName(), x, y, e.getHeading(),
                e.getVelocity(), e.getEnergy(), getTime());
    }

    private EnemyInfo findEnemy(String name) {
        for (EnemyInfo enemy : enemies) {
            if (enemy.getName().equals(name)) {
                return enemy;
            }
        }
        return null;
    }

    private void updateEnemy(EnemyInfo enemy) {
        EnemyInfo old = findEnemy(enemy.getName());
        if (old == null) {
            enemies.add(enemy);
        } else if (enemy.getLastSeen() > old.getLastSeen()) {
            enemies.set(enemies.indexOf(old), enemy);
        }
    }

    /**
     * Att skjuta kostar lika mycket energi som kulans styrka, 0.1–3.
     * Ett fall i det intervallet sedan förra gången vi såg fienden
     * räknas därför som att den sköt.
     */
    private boolean hasEnemyFired(EnemyInfo fresh) {
        EnemyInfo old = findEnemy(fresh.getName());
        if (old == null) {
            return false;
        }
        double energyDrop = old.getEnergy() - fresh.getEnergy();
        return energyDrop >= 0.1 && energyDrop <= 3.0;
    }

    private void updateTeammate(TeammateInfo teammate) {
        if (teammate.getName().equals(getName())) {
            return;
        }
        for (int i = 0; i < teammates.size(); i++) {
            if (teammates.get(i).getName().equals(teammate.getName())) {
                teammates.set(i, teammate);
                return;
            }
        }
        teammates.add(teammate);
    }

    private void removeRobot(String name) {
        for (int i = enemies.size() - 1; i >= 0; i--) {
            if (enemies.get(i).getName().equals(name)) {
                enemies.remove(i);
            }
        }
        for (int i = teammates.size() - 1; i >= 0; i--) {
            if (teammates.get(i).getName().equals(name)) {
                teammates.remove(i);
            }
        }
    }

    /**
     * Lagets gemensamma regel: motståndaren med lägst energi.
     * Vid lika energi avgör namnet, så att alla robotar väljer samma mål.
     */
    private EnemyInfo chooseTarget() {
        EnemyInfo best = null;
        for (EnemyInfo enemy : enemies) {
            if (enemy.isOlderThan(getTime(), MAX_ENEMY_AGE)) {
                continue;
            }
            if (best == null || enemy.getEnergy() < best.getEnergy()
                    || (enemy.getEnergy() == best.getEnergy()
                        && enemy.getName().compareTo(best.getName()) < 0)) {
                best = enemy;
            }
        }
        return best;
    }

    /** Hårt på nära håll, svagare långt bort (svag kula är snabbare). Sparar energi när vi har lite kvar. */
    private double choosePower(double distance) {
        double power;
        if (getEnergy() < 15) {
            power = 1;
        } else if (distance < 150) {
            power = 3;
        } else if (distance < 400) {
            power = 2;
        } else {
            power = 1;
        }
        return Math.min(power, getEnergy() / 10);
    }

    private void aimAndFire(EnemyInfo target) {
        if (isTeammate(target.getName())) {
            return;
        }

        double distance = target.distanceTo(getX(), getY());
        double power = choosePower(distance);

        // Var är målet när kulan kommer fram? Räkna även med turerna sedan vi såg det.
        double flightTime = distance / Rules.getBulletSpeed(power);
        double ticks = (getTime() - target.getLastSeen()) + flightTime;
        double aimX = predictX(target, ticks);
        double aimY = predictY(target, ticks);

        double gunTurn = Utils.normalRelativeAngleDegrees(angleTo(aimX, aimY) - getGunHeading());
        setTurnGunRight(gunTurn);

        // Skjut bara när kanonen redan pekar inom 3 grader och ingen lagkamrat är i vägen.
        if (power >= Rules.MIN_BULLET_POWER && getGunHeat() == 0
                && Math.abs(gunTurn) < AIM_TOLERANCE
                && !isTeammateInLineOfFire(aimX, aimY)) {
            setFire(power);
        }
    }

    private void fireAtRammer(HitRobotEvent e) {
        double gunTurn = Utils.normalRelativeAngleDegrees(
                getHeading() + e.getBearing() - getGunHeading());
        setTurnGunRight(gunTurn);
        if (Math.abs(gunTurn) < 20 && getEnergy() > 15) {
            setFire(3);
        }
    }

    /** x-position om fienden fortsätter rakt fram i 'ticks' turer, stoppad vid väggen. */
    private double predictX(EnemyInfo enemy, double ticks) {
        double x = enemy.getX() + Math.sin(Math.toRadians(enemy.getHeading())) * enemy.getVelocity() * ticks;
        return Math.max(ROBOT_HALF_SIZE, Math.min(getBattleFieldWidth() - ROBOT_HALF_SIZE, x));
    }

    /** y-position om fienden fortsätter rakt fram i 'ticks' turer, stoppad vid väggen. */
    private double predictY(EnemyInfo enemy, double ticks) {
        double y = enemy.getY() + Math.cos(Math.toRadians(enemy.getHeading())) * enemy.getVelocity() * ticks;
        return Math.max(ROBOT_HALF_SIZE, Math.min(getBattleFieldHeight() - ROBOT_HALF_SIZE, y));
    }

    /** Står någon lagkamrat inom SAFETY_DISTANCE från linjen mellan oss och siktpunkten? */
    private boolean isTeammateInLineOfFire(double targetX, double targetY) {
        Line2D.Double lineOfFire = new Line2D.Double(getX(), getY(), targetX, targetY);
        for (TeammateInfo teammate : teammates) {
            if (lineOfFire.ptSegDist(teammate.getX(), teammate.getY()) < SAFETY_DISTANCE) {
                return true;
            }
        }
        return false;
    }

    private void move(EnemyInfo target) {
        if (isNearWall()) {
            turnTowardCenter();
        } else if (target != null) {
            circleAround(target);
        } else {
            setTurnRight(30);
            setAhead(100 * moveDirection);
        }
    }

    private void circleAround(EnemyInfo target) {
        if (Math.random() < dodgeChance()) {
            reverseDirection();
        }

        double distance = target.distanceTo(getX(), getY());
        double closeIn = 0;
        if (distance > PREFERRED_DISTANCE + 50) {
            closeIn = 30;
        } else if (distance < PREFERRED_DISTANCE - 50) {
            closeIn = -30;
        }

        double heading = angleTo(target.getX(), target.getY()) + 90 - closeIn * moveDirection;
        setTurnRight(Utils.normalRelativeAngleDegrees(heading - getHeading()));
        setAhead(120 * moveDirection);
    }

    /** Minnet påverkar rörelsen: efter två träffar byter vi riktning dubbelt så ofta. */
    private double dodgeChance() {
        if (hitsTaken >= 2) {
            return 0.20;
        }
        return 0.10;
    }

    /** Varje väggträff ökar marginalen med 10 pixlar, som mest fyra gånger. */
    private double getWallMargin() {
        return BASE_WALL_MARGIN + 10 * Math.min(wallsHit, 4);
    }

    /** Sant innan vi nuddar väggen, så move() hinner svänga mot mitten. */
    private boolean isNearWall() {
        double margin = getWallMargin();
        return getX() < margin || getX() > getBattleFieldWidth() - margin
                || getY() < margin || getY() > getBattleFieldHeight() - margin;
    }

    private void turnTowardCenter() {
        double center = angleTo(getBattleFieldWidth() / 2, getBattleFieldHeight() / 2);
        setTurnRight(Utils.normalRelativeAngleDegrees(center - getHeading()));
        moveDirection = 1;
        setAhead(100);
    }

    private void reverseDirection() {
        moveDirection = -moveDirection;
    }

    private double angleTo(double x, double y) {
        return Math.toDegrees(Math.atan2(x - getX(), y - getY()));
    }

    private void shareWithTeam(Serializable message) {
        try {
            broadcastMessage(message);
        } catch (IOException ex) {
            out.println("Could not send message: " + ex.getMessage());
        }
    }
}
