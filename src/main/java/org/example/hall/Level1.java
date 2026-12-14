package org.example.hall;

import org.example.game.core.GameFactory;
import java.util.List;

public class Level1 extends Level {
    public Level1(GameFactory factory) {
        super(factory);
    }

    @Override public int number() { return 1; }
    @Override public int threshold() { return 0; }

    @Override
    public List<String> ids() {
        return List.of("bones", "slots");
    }
}