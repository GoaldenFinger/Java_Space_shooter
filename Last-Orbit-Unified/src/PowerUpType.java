import java.awt.Color;

public enum PowerUpType {
    LASER("LASER", "Laser Beam attack", new Color(0, 255, 200), 400),
    RAPID_FIRE("RAPID", "Greatly increases fire rate", new Color(255, 200, 0), 400),
    PIERCE_THROUGH("PIERCE", "Bullets pierce through enemies", new Color(180, 80, 255), 400),
    TRIPLE_SHOT("TRIPLE", "Fires 3 spread shots", new Color(50, 180, 255), 400),
    TEMPORARY_SHIELD("SHIELD", "Invulnerability shield", new Color(0, 220, 255), 300),
    REVIVE("REVIVE", "Restores 1 heart (max 5)", new Color(255, 60, 100), 0);

    private final String code;
    private final String description;
    private final Color color;
    private final int durationTicks; // 50 ticks = 1 second

    PowerUpType(String code, String description, Color color, int durationTicks) {
        this.code = code;
        this.description = description;
        this.color = color;
        this.durationTicks = durationTicks;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public Color getColor() {
        return color;
    }

    public int getDurationTicks() {
        return durationTicks;
    }
}
