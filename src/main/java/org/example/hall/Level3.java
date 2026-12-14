package org.example.hall;

import org.example.game.core.GameFactory;
import java.util.List;

public class Level3 extends Level {
    public static final int THRESHOLD = 5000;

    public Level3(GameFactory factory) {
        super(factory);
    }

    @Override public int number() { return 3; }
    @Override public int threshold() { return THRESHOLD; }
    @Override public List<String> ids() { return List.of("upgrader", "blackjack"); }
}