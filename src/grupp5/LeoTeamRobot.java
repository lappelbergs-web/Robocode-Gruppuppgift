package grupp5;

import robocode.*;
import robocode.util.Utils;

import java.awt.Color;
import java.awt.geom.Line2D;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * LeoTeamRobot - lagets Livvakt.
 *
 * Håller sig nära ledaren (PeterTeamRobot), snett vid sidan av skottlinjen
 * mot hotet, och skjuter på motståndaren som är närmast ledaren.
 * Har Leo blivit träffad många gånger, eller är ledaren död, slutar han vakta
 * och slåss som en vanlig krigare i stället.
 * Alla vinklar är i grader (0 = norr).
 */
public class LeoTeamRobot extends TeamRobot {

    private static final String LEADER_NAME = "PeterTeamRobot"; // ingår i ledarens namn i striden
    private static final double WALL_MARGIN = 60;          // pixlar från väggen
    private static final double SAFETY_DISTANCE = 40;      // pixlar från skottlinjen
    private static final double TANK_RADIUS = 18;          // halva robotens storlek
    private static final int MAX_ENEMY_AGE = 30;           // turer
    private static final double GUARD_DISTANCE = 120;      // avstånd till ledaren
    private static final double GUARD_ANGLE = 45;          // hur långt vid sidan av skottlinjen vi står
    private static final int MAX_HITS_AS_GUARD = 4;        // sedan slutar vi vakta
    private static final double GUN_TOLERANCE = 10;        // max kanonfel när vi skjuter
    private static final double ARRIVED_DISTANCE = 40;     // så nära vaktpunkten räknas som framme
    private static final double FLIP_CHANCE = 0.05;        // chans att byta riktning varje tur
    private static final int DODGE_TURNS = 8;              // hur länge vi väjer efter en träff

    // ---------- Minne ----------
    private final ArrayList<EnemyInfo> enemies = new ArrayList<>();
    private final ArrayList<TeammateInfo> teammates = new ArrayList<>();
    private int moveDirection = 1;   // 1 = framåt/höger om ledaren, -1 = bakåt/vänster
    private int hitsTaken = 0;       // antal träffar denna runda, se isGuarding()
    private int dodgeTurnsLeft = 0;  // > 0 betyder att vi väjer just nu

    @Override
    public void run() {
        setUp();
        while (true) {
            setTurnRadarRight(Double.POSITIVE_INFINITY);
            shareWithTeam(new TeammateInfo(getName(), getX(), getY()));

            TeammateInfo leader = findLeader();
            EnemyInfo target = chooseTarget(leader);
            if (target != null) {
                aimAndFire(target);
            }
            move(leader, target);
            execute();
        }
    }

    // ---------- Händelser ----------

    @Override
    public void onScannedRobot(ScannedRobotEvent e) {
        if (isTeammate(e.getName())) {
            return;
        }
        EnemyInfo enemy = createEnemyInfo(e);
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
        hitsTaken++;
        dodgeTurnsLeft = DODGE_TURNS;  // och en stund framåt väjer vi i sidled
        reverseDirection();
    }

    @Override
    public void onHitRobot(HitRobotEvent e) {
        reverseDirection();            // byt sida om ledaren
        if (!isTeammate(e.getName())) {
            dodgeTurnsLeft = DODGE_TURNS;
        }
    }

    @Override
    public void onHitWall(HitWallEvent e) {
        reverseDirection();
    }

    @Override
    public void onRobotDeath(RobotDeathEvent e) {
        removeRobot(e.getName());
    }

    // ---------- Inställningar ----------

    private void setUp() {
        setColors(new Color(20, 50, 140), Color.CYAN, Color.WHITE);
        setAdjustGunForRobotTurn(true);
        setAdjustRadarForGunTurn(true);
        setAdjustRadarForRobotTurn(true);
    }

    // ---------- Minne: listor ----------

    private EnemyInfo createEnemyInfo(ScannedRobotEvent e) {
        double angle = Math.toRadians(getHeading() + e.getBearing());
        double x = getX() + e.getDistance() * Math.sin(angle);
        double y = getY() + e.getDistance() * Math.cos(angle);
        return new EnemyInfo(e.getName(), x, y, e.getHeading(),
                e.getVelocity(), e.getEnergy(), getTime());
    }

    private void updateEnemy(EnemyInfo enemy) {
        for (int i = 0; i < enemies.size(); i++) {
            if (enemies.get(i).getName().equals(enemy.getName())) {
                if (enemy.getLastSeen() > enemies.get(i).getLastSeen()) {
                    enemies.set(i, enemy);
                }
                return;
            }
        }
        enemies.add(enemy);
    }

    private void updateTeammate(TeammateInfo teammate) {
        if (teammate.getName().equals(getName())) {
            return;   // vår egen position: då skulle vi aldrig våga skjuta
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

    /** Motståndarna vi sett nyligen. Gamla uppgifter går inte att lita på. */
    private ArrayList<EnemyInfo> freshEnemies() {
        ArrayList<EnemyInfo> fresh = new ArrayList<>();
        for (EnemyInfo enemy : enemies) {
            if (!enemy.isOlderThan(getTime(), MAX_ENEMY_AGE)) {
                fresh.add(enemy);
            }
        }
        return fresh;
    }

    // ---------- Ledaren och målval ----------

    /** Ledaren i listan över lagkamrater, eller null om han är död. */
    private TeammateInfo findLeader() {
        for (TeammateInfo teammate : teammates) {
            if (teammate.getName().contains(LEADER_NAME)) {
                return teammate;
            }
        }
        return null;
    }

    /** Vaktar vi ledaren: hotet närmast honom. Annars: lagets gemensamma mål. */
    private EnemyInfo chooseTarget(TeammateInfo leader) {
        if (isGuarding(leader)) {
            return closestEnemyTo(leader.getX(), leader.getY());
        }
        return lowestEnergyEnemy();
    }

    /** Vaktar vi? Bara om ledaren lever och vi inte blivit träffade för många gånger. */
    private boolean isGuarding(TeammateInfo leader) {
        return leader != null && hitsTaken < MAX_HITS_AS_GUARD;
    }

    private EnemyInfo closestEnemyTo(double x, double y) {
        EnemyInfo closest = null;
        for (EnemyInfo enemy : freshEnemies()) {
            if (closest == null || enemy.distanceTo(x, y) < closest.distanceTo(x, y)) {
                closest = enemy;
            }
        }
        return closest;
    }

    /** Lagets gemensamma regel: motståndaren med lägst energi (vid lika energi: namnet). */
    private EnemyInfo lowestEnergyEnemy() {
        EnemyInfo best = null;
        for (EnemyInfo enemy : freshEnemies()) {
            if (best == null || enemy.getEnergy() < best.getEnergy()
                    || (enemy.getEnergy() == best.getEnergy()
                        && enemy.getName().compareTo(best.getName()) < 0)) {
                best = enemy;
            }
        }
        return best;
    }

    // ---------- Skjutning ----------

    /** Hårt på nära håll, svagt långt bort. Sparar energi när vi själva har lite kvar. */
    private double choosePower(double distance) {
        double power = Math.min(3.0, 500 / distance);
        power = Math.min(power, getEnergy() / 10);
        return Math.max(0.1, power);
    }

    private void aimAndFire(EnemyInfo target) {
        double distance = target.distanceTo(getX(), getY());
        double power = choosePower(distance);

        // Var är målet när kulan kommer fram? Kulans fart är 20 - 3 * styrkan.
        double flightTime = distance / (20 - 3 * power);
        double ticks = (getTime() - target.getLastSeen()) + flightTime;
        double aimX = predictX(target, ticks);
        double aimY = predictY(target, ticks);

        if (getGunHeat() == 0 && Math.abs(getGunTurnRemaining()) < GUN_TOLERANCE
                && !isTeammateInLineOfFire(aimX, aimY)) {
            setFire(power);
        }
        setTurnGunRight(Utils.normalRelativeAngleDegrees(angleTo(aimX, aimY) - getGunHeading()));
    }

    private double predictX(EnemyInfo enemy, double ticks) {
        double x = enemy.getX() + Math.sin(Math.toRadians(enemy.getHeading())) * enemy.getVelocity() * ticks;
        return clamp(x, TANK_RADIUS, getBattleFieldWidth() - TANK_RADIUS);
    }

    private double predictY(EnemyInfo enemy, double ticks) {
        double y = enemy.getY() + Math.cos(Math.toRadians(enemy.getHeading())) * enemy.getVelocity() * ticks;
        return clamp(y, TANK_RADIUS, getBattleFieldHeight() - TANK_RADIUS);
    }

    private boolean isTeammateInLineOfFire(double targetX, double targetY) {
        Line2D.Double lineOfFire = new Line2D.Double(getX(), getY(), targetX, targetY);
        for (TeammateInfo teammate : teammates) {
            if (lineOfFire.ptSegDist(teammate.getX(), teammate.getY()) < SAFETY_DISTANCE) {
                return true;
            }
        }
        return false;
    }

    // ---------- Rörelse ----------

    private void move(TeammateInfo leader, EnemyInfo target) {
        if (isNearWall()) {
            turnTowardCenter();
        } else if (dodgeTurnsLeft > 0 && target != null) {
            dodgeTurnsLeft--;
            circleAround(target);
        } else if (isGuarding(leader)) {
            guard(leader, target);
        } else if (target != null) {
            circleAround(target);
        } else {
            setTurnRight(20);
            setAhead(50);
        }
    }

    /**
     * Ställ dig GUARD_DISTANCE från ledaren, mellan honom och hotet men snett åt sidan,
     * så att vi inte står i ledarens skottlinje. moveDirection avgör vilken sida.
     * Finns inget hot kretsar vi runt ledaren.
     */
    private void guard(TeammateInfo leader, EnemyInfo threat) {
        double angle;   // från ledaren mot vaktpunkten
        if (threat != null) {
            angle = angleBetween(leader.getX(), leader.getY(), threat.getX(), threat.getY());
        } else {
            angle = angleBetween(leader.getX(), leader.getY(), getX(), getY());
        }
        angle += GUARD_ANGLE * moveDirection;

        double spotX = leader.getX() + Math.sin(Math.toRadians(angle)) * GUARD_DISTANCE;
        double spotY = leader.getY() + Math.cos(Math.toRadians(angle)) * GUARD_DISTANCE;
        // Vaktpunkten får inte ligga vid eller utanför väggen.
        spotX = clamp(spotX, WALL_MARGIN, getBattleFieldWidth() - WALL_MARGIN);
        spotY = clamp(spotY, WALL_MARGIN, getBattleFieldHeight() - WALL_MARGIN);
        goTo(spotX, spotY);
    }

    /**
     * Kör till en punkt. Ligger punkten bakom oss backar vi dit i stället för
     * att vända hela roboten, det går snabbare.
     */
    private void goTo(double x, double y) {
        double distance = Math.hypot(x - getX(), y - getY());
        if (distance < ARRIVED_DISTANCE) {
            // Framme: rör dig lite fram och tillbaka så att du inte står helt stilla.
            setAhead(ARRIVED_DISTANCE * moveDirection);
            return;
        }

        double turn = Utils.normalRelativeAngleDegrees(angleTo(x, y) - getHeading());
        if (Math.abs(turn) > 90) {
            turn = Utils.normalRelativeAngleDegrees(turn + 180);
            setAhead(-distance);
        } else {
            setAhead(distance);
        }
        setTurnRight(turn);
    }

    /** Kör i sidled runt målet som en vanlig krigare. */
    private void circleAround(EnemyInfo target) {
        if (Math.random() < FLIP_CHANCE) {
            reverseDirection();
        }
        double heading = angleTo(target.getX(), target.getY()) + 90;
        setTurnRight(Utils.normalRelativeAngleDegrees(heading - getHeading()));
        setAhead(120 * moveDirection);
    }

    private boolean isNearWall() {
        return getX() < WALL_MARGIN || getX() > getBattleFieldWidth() - WALL_MARGIN
                || getY() < WALL_MARGIN || getY() > getBattleFieldHeight() - WALL_MARGIN;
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

    // ---------- Hjälpmetoder ----------

    /** Vinkeln (grader, 0 = norr) från vår robot till en punkt. */
    private double angleTo(double x, double y) {
        return angleBetween(getX(), getY(), x, y);
    }

    /** Vinkeln (grader, 0 = norr) från punkt 1 till punkt 2. */
    private double angleBetween(double fromX, double fromY, double toX, double toY) {
        return Math.toDegrees(Math.atan2(toX - fromX, toY - fromY));
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private void shareWithTeam(Serializable message) {
        try {
            broadcastMessage(message);
        } catch (IOException ex) {
            out.println("Kunde inte skicka meddelande: " + ex.getMessage());
        }
    }
}
