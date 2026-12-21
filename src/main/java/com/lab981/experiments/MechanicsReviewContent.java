package com.lab981.experiments;

import com.lab981.model.*;
import com.lab981.model.MechanicsReviewSession.Question;
import com.lab981.ui.Text;

final class MechanicsReviewContent {
    private MechanicsReviewContent() {}

    static String asset(Question question) {
        return switch (question) {
            case FORCE, IMPULSE, COLLISION -> "cart-blue.png";
            case FRICTION, LEVER, WORK, FLOAT, PRESSURE -> "wood-block.png";
            case GRAVITY -> "earth.png";
        };
    }

    static String background(Question question) {
        return switch (question) {
            case GRAVITY, FLOAT, PRESSURE -> "science-room.png";
            default -> "court.png";
        };
    }

    static String explanation(Question question) {
        String key = "mechanicsReview." + question.key() + ".explain";
        return switch (question) {
            case FORCE -> Text.get(key, Text.number(new CartDynamics(2, 10, 0, 0, 3).acceleration()));
            case FRICTION -> {
                var ramp = new RampMotion(2, 0, 5, .5, .3, 0, 3);
                yield Text.get(key, Text.number(ramp.staticLimit()), Text.number(ramp.at(3).friction()));
            }
            case LEVER -> {
                var lever = new LeverBalance(2, 2, 4, 1);
                yield Text.get(key, Text.number(lever.leftTorque()), Text.number(lever.rightTorque()));
            }
            case WORK -> {
                double end = Math.sqrt(1.2);
                var energy = new RampEnergy(new RampMotion(2, 0, 10, 0, 0, 0, end));
                yield Text.get(key, Text.number(energy.appliedWork(end)));
            }
            case IMPULSE -> {
                var cart = new CartDynamics(2, 10, 0, 0, 2);
                yield Text.get(key, Text.number(cart.netForce() * cart.duration()));
            }
            case COLLISION -> {
                var carts = new Collision1D(2, 2, 2, 0, 4, 4, false);
                yield Text.get(key, Text.number(carts.at(4).vA()), Text.number(carts.momentum(4)),
                        Text.number(carts.kinetic(4)));
            }
            case GRAVITY -> {
                var a = new Gravitation.Orbit(Gravitation.EARTH_MASS, 7e6, 100);
                var b = new Gravitation.Orbit(Gravitation.EARTH_MASS, 14e6, 100);
                yield Text.get(key, Text.number(b.gravity() / a.gravity()));
            }
            case FLOAT -> {
                var fluid = new Hydrostatics(500, 1000, .02, 1);
                yield Text.get(key, Text.number(fluid.submergedFraction() * 100));
            }
            case PRESSURE -> {
                var fluid = new Hydrostatics(500, 1000, .02, 1);
                yield Text.get(key, Text.number(fluid.gaugePressure()));
            }
        };
    }
}
