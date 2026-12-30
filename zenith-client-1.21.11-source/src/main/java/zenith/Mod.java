package zenith;

public enum Mod {
    CPS("CPS Display", "Show your clicks per second.", "Combat", "play", false),
    KEYS("Keystrokes", "Show your keystrokes.", "Combat", "cube", false),
    ARMOR("Armor Status", "Show your armor durability.", "Combat", "swords", true),
    SPRINT("Sprint", "Automatically sprint.", "Movement", "run", true),
    SNEAK("Toggle Sneak", "Tap sneak to stay crouched.", "Movement", "run", false),
    FULLBRIGHT("Fullbright", "Brighten up your world.", "Render", "eye", true),
    ZOOM("Zoom", "Hold C to zoom smoothly.", "Render", "eye", true),
    LOWFIRE("Low Fire", "Small or invisible fire overlay.", "Render", "eye", true),
    FOV("Custom FOV", "Wide view, up to 130.", "Render", "globe", true),
    CAPE("Zenith Cape", "Seen by Zenith users only.", "Player", "user", true),
    COORDS("Coordinates", "Show your position.", "World", "globe", true),
    FPS("FPS Display", "Show your frame rate.", "Misc", "gear", true),
    CULL("Entity Culling", "Skip far-away entities.", "Misc", "cube", true),
    PARTICLES("Particle Limiter", "Skip far-away particles.", "Misc", "cube", true);

    public final String title, desc, category, icon;
    private final boolean def;

    Mod(String title, String desc, String category, String icon, boolean def) {
        this.title = title; this.desc = desc; this.category = category; this.icon = icon; this.def = def;
    }

    public boolean on() { return Zenith.config.on.getOrDefault(name(), def); }

    public void toggle() {
        boolean now = !on();
        Zenith.config.on.put(name(), now);
        Zenith.changed(this, now);
        Zenith.config.save();
    }
}
