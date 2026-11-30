import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

public class MidBoss {

    private final int stage;
    private final String name;
    private double x;
    private double y;
    private int width;
    private int height;

    private final int maxHealth;
    private int currentHealth;
    private final int scoreReward;

    // Movement state
    private double vx;
    private double hoverAngle = 0.0;
    private boolean entering = true;
    private final double targetY = 48.0;
    private double targetX;

    // Attack state
    private int attackCooldown;
    private int attackCycle = 0;
    private int hitFlashTicks = 0;

    private static final Font BOSS_NAME_FONT = new Font("Monospaced", Font.BOLD, 12);

    public MidBoss(int stage, int panelWidth) {
        this.stage = stage;
        this.name = resolveBossName(stage);

        // Stage-based dimensions and silhouettes
        int sType = ((stage - 1) % 4) + 1;
        switch (sType) {
            case 1: // Astro Leviathan
                this.width = 140;
                this.height = 76;
                break;
            case 2: // Void Destroyer (Wider battleship)
                this.width = 160;
                this.height = 84;
                break;
            case 3: // Inferno Wraith (Aggressive angular forward-swept delta)
                this.width = 136;
                this.height = 88;
                break;
            case 4: // Cosmic Tyrant (Massive symmetrical dreadnought)
            default:
                this.width = 170;
                this.height = 92;
                break;
        }

        // Progressive Health: Scales cumulatively with stage
        this.maxHealth = 25 + stage * 16 + (stage >= 4 ? 8 : 0);
        this.currentHealth = maxHealth;

        // Progressive Score Reward
        this.scoreReward = 2000 + stage * 1000;

        int effectiveWidth = panelWidth > width ? panelWidth : 800;
        this.targetX = (effectiveWidth - width) / 2.0;

        // Unique entrance animations per stage
        switch (sType) {
            case 1:
                // Descends straight down from top center
                this.x = targetX;
                this.y = -95.0;
                break;
            case 2:
                // Glides in diagonally from top left
                this.x = -60.0;
                this.y = -85.0;
                break;
            case 3:
                // Fast angled sweep from top right
                this.x = effectiveWidth + 20.0;
                this.y = -90.0;
                break;
            case 4:
            default:
                // Massive slow descent from high orbit
                this.x = targetX;
                this.y = -110.0;
                break;
        }

        // Difficulty scaling for speed and cooldowns
        this.vx = 2.0 + Math.min(stage * 0.35, 3.2);
        this.attackCooldown = Math.max(30, 60 - stage * 4);
    }

    private String resolveBossName(int stg) {
        int sType = ((stg - 1) % 4) + 1;
        switch (sType) {
            case 1:
                return "ASTRO LEVIATHAN";
            case 2:
                return "VOID DESTROYER";
            case 3:
                return "INFERNO WRAITH";
            case 4:
                return "COSMIC TYRANT";
            default:
                return "GALAXY OMEGA MK-" + stg;
        }
    }

    public void move(int panelWidth) {
        if (hitFlashTicks > 0) {
            hitFlashTicks--;
        }

        int sType = ((stage - 1) % 4) + 1;

        // Stage-based unique entrance animation
        if (entering) {
            double dy = (targetY - y);
            double dx = (targetX - x);

            if (sType == 2) {
                x += Math.max(1.5, dx * 0.05);
                y += 2.0;
            } else if (sType == 3) {
                x -= Math.max(1.8, -dx * 0.06);
                y += 2.4;
            } else {
                y += (sType == 4) ? 1.6 : 2.2;
            }

            if (y >= targetY && Math.abs(x - targetX) < 10) {
                y = targetY;
                x = targetX;
                entering = false;
            }
            return;
        }

        // Active Horizontal Patrol
        x += vx;
        int minX = 20;
        int maxX = (panelWidth > 0 ? panelWidth : 800) - width - 20;

        if (x < minX) {
            x = minX;
            vx = Math.abs(vx);
        } else if (x > maxX) {
            x = maxX;
            vx = -Math.abs(vx);
        }

        // Smooth sinusoidal hover bobbing
        hoverAngle += 0.04;
        y = targetY + Math.sin(hoverAngle) * 16.0;
    }

    // Stage-specific attack patterns
    public List<EnemyBullet> updateAttacks(double playerX, double playerY) {
        List<EnemyBullet> firedBullets = new ArrayList<>();
        if (entering) {
            return firedBullets;
        }

        attackCooldown--;
        if (attackCooldown <= 0) {
            int sType = ((stage - 1) % 4) + 1;
            attackCooldown = Math.max(28, 70 - stage * 4);
            attackCycle++;

            double cx = x + width / 2.0;
            double cy = y + height - 8;
            double bSpeed = 5.2 + Math.min(stage * 0.35, 3.5);

            switch (sType) {
                case 1:
                    // STAGE 1 (ASTRO LEVIATHAN): Heavy Targeted Projectile Attack
                    firedBullets.add(new EnemyBullet(cx - 4, cy, playerX, playerY, bSpeed));
                    if (attackCycle % 2 == 0) {
                        firedBullets.add(new EnemyBullet(cx - 20, cy - 10, playerX - 30, playerY, bSpeed * 0.95));
                        firedBullets.add(new EnemyBullet(cx + 12, cy - 10, playerX + 30, playerY, bSpeed * 0.95));
                    }
                    break;

                case 2:
                    // STAGE 2 (VOID DESTROYER): Twin Cannon Attacks & Side Projectile Salvos
                    firedBullets.add(new EnemyBullet(x + 22, y + height - 20, 0, bSpeed));
                    firedBullets.add(new EnemyBullet(x + width - 30, y + height - 20, 0, bSpeed));
                    if (attackCycle % 2 == 1) {
                        // Side salvos
                        firedBullets.add(new EnemyBullet(x + 8, y + height - 35, -2.5, bSpeed * 0.8));
                        firedBullets.add(new EnemyBullet(x + width - 16, y + height - 35, 2.5, bSpeed * 0.8));
                    }
                    break;

                case 3:
                    // STAGE 3 (INFERNO WRAITH): Fast Multi-Directional Attacks
                    double fastSpeed = bSpeed * 1.15;
                    firedBullets.add(new EnemyBullet(cx - 4, cy, -3.2, fastSpeed * 0.85));
                    firedBullets.add(new EnemyBullet(cx - 4, cy, -1.6, fastSpeed * 0.95));
                    firedBullets.add(new EnemyBullet(cx - 4, cy, playerX, playerY, fastSpeed));
                    firedBullets.add(new EnemyBullet(cx - 4, cy, 1.6, fastSpeed * 0.95));
                    firedBullets.add(new EnemyBullet(cx - 4, cy, 3.2, fastSpeed * 0.85));
                    break;

                case 4:
                default:
                    // STAGE 4 (COSMIC TYRANT): Heavy 3-Way Projectile Patterns + Central Cannon
                    firedBullets.add(new EnemyBullet(cx - 4, cy, -2.5, bSpeed));
                    firedBullets.add(new EnemyBullet(cx - 4, cy, 0, bSpeed * 1.1));
                    firedBullets.add(new EnemyBullet(cx - 4, cy, 2.5, bSpeed));
                    if (attackCycle % 2 == 0) {
                        firedBullets.add(new EnemyBullet(x + 25, y + height - 25, playerX, playerY, bSpeed * 1.05));
                        firedBullets.add(new EnemyBullet(x + width - 33, y + height - 25, playerX, playerY, bSpeed * 1.05));
                    }
                    break;
            }
        }

        return firedBullets;
    }

    public void takeDamage(int damage) {
        this.currentHealth = Math.max(0, currentHealth - damage);
        this.hitFlashTicks = 4;
    }

    public boolean isDefeated() {
        return currentHealth <= 0;
    }

    // Unique Vector Graphics Rendering per Stage
    public void draw(Graphics g) {
        int ix = (int) Math.round(x);
        int iy = (int) Math.round(y);
        int cx = ix + width / 2;
        boolean flashing = hitFlashTicks > 0;

        int sType = ((stage - 1) % 4) + 1;
        switch (sType) {
            case 1:
                drawAstroLeviathan(g, ix, iy, cx, flashing);
                break;
            case 2:
                drawVoidDestroyer(g, ix, iy, cx, flashing);
                break;
            case 3:
                drawInfernoWraith(g, ix, iy, cx, flashing);
                break;
            case 4:
            default:
                drawCosmicTyrant(g, ix, iy, cx, flashing);
                break;
        }
    }

    // STAGE 1: ASTRO LEVIATHAN (Purple & Crimson armor, Large glowing core, Swept-back wings)
    private void drawAstroLeviathan(Graphics g, int ix, int iy, int cx, boolean flashing) {
        // Rear Thrusters (Violet flares)
        g.setColor(new Color(170, 60, 255));
        int[] exX = { cx - 30, cx - 15, cx + 15, cx + 30 };
        for (int tx : exX) {
            g.fillPolygon(new int[]{ tx - 3, tx + 3, tx }, new int[]{ iy + 6, iy + 6, iy - 6 }, 3);
        }

        // Swept-Back Wings (Distinct swept silhouette)
        g.setColor(flashing ? Color.WHITE : new Color(90, 35, 115));
        int[] leftWingX = { cx - 20, ix, ix + 25, cx - 12 };
        int[] leftWingY = { iy + 12, iy + 45, iy + 65, iy + 45 };
        g.fillPolygon(leftWingX, leftWingY, 4);

        int[] rightWingX = { cx + 20, ix + width, ix + width - 25, cx + 12 };
        int[] rightWingY = { iy + 12, iy + 45, iy + 65, iy + 45 };
        g.fillPolygon(rightWingX, rightWingY, 4);

        // Crimson Wing Armor Plates
        g.setColor(flashing ? Color.WHITE : new Color(175, 25, 60));
        g.fillPolygon(new int[]{ cx - 15, ix + 10, cx - 20 }, new int[]{ iy + 15, iy + 45, iy + 40 }, 3);
        g.fillPolygon(new int[]{ cx + 15, ix + width - 10, cx + 20 }, new int[]{ iy + 15, iy + 45, iy + 40 }, 3);

        // Central Fuselage
        g.setColor(flashing ? Color.WHITE : new Color(32, 26, 46));
        int[] bodyX = { cx - 30, cx + 30, cx + 20, cx, cx - 20 };
        int[] bodyY = { iy + 6, iy + 6, iy + height - 16, iy + height, iy + height - 16 };
        g.fillPolygon(bodyX, bodyY, 5);

        // Large Central Glowing Core (Crimson/Yellow eye)
        g.setColor(new Color(255, 30, 65));
        g.fillOval(cx - 16, iy + 25, 32, 24);
        g.setColor(new Color(255, 190, 40));
        g.fillOval(cx - 9, iy + 29, 18, 16);
        g.setColor(Color.WHITE);
        g.fillOval(cx - 4, iy + 33, 8, 8);
    }

    // STAGE 2: VOID DESTROYER (Dark Gunmetal & Green armor, Wider silhouette, Large Green reactor)
    private void drawVoidDestroyer(Graphics g, int ix, int iy, int cx, boolean flashing) {
        // Emerald Thruster Jets
        g.setColor(new Color(0, 255, 150));
        int[] exX = { cx - 50, cx - 25, cx + 25, cx + 50 };
        for (int tx : exX) {
            g.fillPolygon(new int[]{ tx - 4, tx + 4, tx }, new int[]{ iy + 8, iy + 8, iy - 6 }, 3);
        }

        // Wide Broad Battleship Outriggers
        g.setColor(flashing ? Color.WHITE : new Color(36, 42, 48));
        int[] leftOutX = { cx - 35, ix, ix + 15, cx - 20 };
        int[] leftOutY = { iy + 15, iy + 20, iy + height - 20, iy + height - 25 };
        g.fillPolygon(leftOutX, leftOutY, 4);

        int[] rightOutX = { cx + 35, ix + width, ix + width - 15, cx + 20 };
        int[] rightOutY = { iy + 15, iy + 20, iy + height - 20, iy + height - 25 };
        g.fillPolygon(rightOutX, rightOutY, 4);

        // Green Armor Shell Plating
        g.setColor(flashing ? Color.WHITE : new Color(30, 145, 75));
        g.fillRect(ix + 20, iy + 25, 22, height - 45);
        g.fillRect(ix + width - 42, iy + 25, 22, height - 45);

        // Twin Forward Railgun Cannons
        g.setColor(new Color(65, 75, 85));
        g.fillRect(ix + 24, iy + height - 25, 12, 24);
        g.fillRect(ix + width - 36, iy + height - 25, 12, 24);
        g.setColor(new Color(40, 255, 120));
        g.fillRect(ix + 27, iy + height - 3, 6, 4);
        g.fillRect(ix + width - 33, iy + height - 3, 6, 4);

        // Central Heavy Armored Wedge Hull
        g.setColor(flashing ? Color.WHITE : new Color(24, 28, 34));
        int[] midX = { cx - 38, cx + 38, cx + 28, cx - 28 };
        int[] midY = { iy + 8, iy + 8, iy + height - 12, iy + height - 12 };
        g.fillPolygon(midX, midY, 4);

        // Large Green Reactor Core
        g.setColor(new Color(20, 190, 80));
        g.fillRoundRect(cx - 18, iy + 26, 36, 28, 8, 8);
        g.setColor(new Color(80, 255, 150));
        g.fillRoundRect(cx - 11, iy + 31, 22, 18, 6, 6);
        g.setColor(Color.WHITE);
        g.fillOval(cx - 5, iy + 36, 10, 8);
    }

    // STAGE 3: INFERNO WRAITH (Red & Orange armor, Angular aggressive silhouette, Orange reactor)
    private void drawInfernoWraith(Graphics g, int ix, int iy, int cx, boolean flashing) {
        // Fiery Thrusters
        g.setColor(new Color(255, 120, 0));
        g.fillPolygon(new int[]{ cx - 18, cx - 8, cx - 13 }, new int[]{ iy + 4, iy + 4, iy - 8 }, 3);
        g.fillPolygon(new int[]{ cx + 8, cx + 18, cx + 13 }, new int[]{ iy + 4, iy + 4, iy - 8 }, 3);

        // Aggressive Forward-Swept Razor Wings (Sharp delta blades pointing downward)
        g.setColor(flashing ? Color.WHITE : new Color(175, 20, 20));
        int[] leftBladeX = { cx - 15, ix, ix + 18, cx - 8 };
        int[] leftBladeY = { iy + 10, iy + height - 6, iy + height, iy + 35 };
        g.fillPolygon(leftBladeX, leftBladeY, 4);

        int[] rightBladeX = { cx + 15, ix + width, ix + width - 18, cx + 8 };
        int[] rightBladeY = { iy + 10, iy + height - 6, iy + height, iy + 35 };
        g.fillPolygon(rightBladeX, rightBladeY, 4);

        // Fiery Orange Wing Inlays
        g.setColor(flashing ? Color.WHITE : new Color(245, 95, 20));
        int[] lTrimX = { cx - 12, ix + 12, cx - 6 };
        int[] lTrimY = { iy + 18, iy + height - 16, iy + 40 };
        g.fillPolygon(lTrimX, lTrimY, 3);

        int[] rTrimX = { cx + 12, ix + width - 12, cx + 6 };
        int[] rTrimY = { iy + 18, iy + height - 16, iy + 40 };
        g.fillPolygon(rTrimX, rTrimY, 3);

        // Stiletto Center Fuselage (Sharp needle nose)
        g.setColor(flashing ? Color.WHITE : new Color(38, 14, 18));
        int[] needleX = { cx - 18, cx + 18, cx + 10, cx, cx - 10 };
        int[] needleY = { iy + 4, iy + 4, iy + height - 20, iy + height, iy + height - 20 };
        g.fillPolygon(needleX, needleY, 5);

        // Glowing Orange Fusion Reactor
        g.setColor(new Color(255, 60, 0));
        int[] coreX = { cx, cx + 14, cx, cx - 14 };
        int[] coreY = { iy + 24, iy + 38, iy + 52, iy + 38 };
        g.fillPolygon(coreX, coreY, 4);

        g.setColor(new Color(255, 180, 0));
        g.fillOval(cx - 7, iy + 32, 14, 14);
        g.setColor(Color.WHITE);
        g.fillOval(cx - 3, iy + 36, 6, 6);
    }

    // STAGE 4: COSMIC TYRANT (Blue & Silver armor, Massive symmetrical dreadnought, Blue core)
    private void drawCosmicTyrant(Graphics g, int ix, int iy, int cx, boolean flashing) {
        // Powerful Cyan/Blue Thruster Array (5 engine flares)
        g.setColor(new Color(0, 220, 255));
        int[] engines = { -55, -30, 0, 30, 55 };
        for (int off : engines) {
            int tx = cx + off;
            g.fillPolygon(new int[]{ tx - 4, tx + 4, tx }, new int[]{ iy + 8, iy + 8, iy - 6 }, 3);
        }

        // Heavy Dreadnought Outer Bastions (Massive symmetrical battleship hull)
        g.setColor(flashing ? Color.WHITE : new Color(20, 34, 72));
        int[] leftBastionX = { cx - 40, ix, ix + 30, cx - 25 };
        int[] leftBastionY = { iy + 14, iy + 30, iy + height - 15, iy + height - 20 };
        g.fillPolygon(leftBastionX, leftBastionY, 4);

        int[] rightBastionX = { cx + 40, ix + width, ix + width - 30, cx + 25 };
        int[] rightBastionY = { iy + 14, iy + 30, iy + height - 15, iy + height - 20 };
        g.fillPolygon(rightBastionX, rightBastionY, 4);

        // Silver / Platinum Layered Armor Plating
        g.setColor(flashing ? Color.WHITE : new Color(185, 198, 220));
        g.fillRect(ix + 28, iy + 26, 18, height - 48);
        g.fillRect(ix + width - 46, iy + 26, 18, height - 48);

        // Tiered Command Bridge Tower & Central Armored Prow
        g.setColor(flashing ? Color.WHITE : new Color(14, 20, 42));
        int[] prowX = { cx - 45, cx + 45, cx + 32, cx, cx - 32 };
        int[] prowY = { iy + 10, iy + 10, iy + height - 24, iy + height, iy + height - 24 };
        g.fillPolygon(prowX, prowY, 5);

        // Heavy Forward Bombardment Turret Array
        g.setColor(new Color(60, 75, 105));
        g.fillRect(cx - 18, iy + height - 20, 10, 18);
        g.fillRect(cx + 8, iy + height - 20, 10, 18);
        g.setColor(new Color(0, 240, 255));
        g.fillRect(cx - 16, iy + height - 4, 6, 4);
        g.fillRect(cx + 10, iy + height - 4, 6, 4);

        // Brilliant Blue Energy Core
        g.setColor(new Color(0, 140, 255));
        g.fillOval(cx - 16, iy + 28, 32, 26);
        g.setColor(new Color(0, 235, 255));
        g.fillOval(cx - 10, iy + 33, 20, 16);
        g.setColor(Color.WHITE);
        g.fillOval(cx - 4, iy + 37, 8, 8);
    }

    // Prominent Boss Health Bar HUD Renderer
    public void drawHealthBar(Graphics g, int panelWidth) {
        int barWidth = Math.min(420, panelWidth - 80);
        int barHeight = 16;
        int barX = (panelWidth - barWidth) / 2;
        int barY = 52;

        // Health bar background
        g.setColor(new Color(30, 10, 15));
        g.fillRect(barX, barY, barWidth, barHeight);

        // Current health fill
        double hpPercent = (double) currentHealth / maxHealth;
        int fillWidth = (int) Math.round(barWidth * hpPercent);
        g.setColor(new Color(230, 30, 50));
        g.fillRect(barX, barY, fillWidth, barHeight);

        // Top highlight line on health bar
        g.setColor(new Color(255, 120, 130));
        g.fillRect(barX, barY, fillWidth, 2);

        // Health bar border (Gold/Crimson)
        g.setColor(new Color(255, 200, 50));
        g.drawRect(barX, barY, barWidth, barHeight);

        // Title and HP text over the bar
        g.setFont(BOSS_NAME_FONT);
        g.setColor(Color.WHITE);
        String label = "STAGE " + stage + ": " + name + " [" + currentHealth + "/" + maxHealth + " HP]";
        FontMetrics fm = g.getFontMetrics();
        int tx = (panelWidth - fm.stringWidth(label)) / 2;
        int ty = barY + barHeight - 4;
        g.drawString(label, tx, ty);
    }

    public Rectangle getBounds() {
        return new Rectangle((int) Math.round(x), (int) Math.round(y), width, height);
    }

    public int getStage() {
        return stage;
    }

    public String getName() {
        return name;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getCurrentHealth() {
        return currentHealth;
    }

    public void setCurrentHealth(int hp) {
        this.currentHealth = Math.max(0, Math.min(maxHealth, hp));
    }

    public int getScoreReward() {
        return scoreReward;
    }

    public int getX() {
        return (int) Math.round(x);
    }

    public int getY() {
        return (int) Math.round(y);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public boolean isEntering() {
        return entering;
    }

    public int getSilhouetteType() {
        return ((stage - 1) % 4) + 1;
    }
}
