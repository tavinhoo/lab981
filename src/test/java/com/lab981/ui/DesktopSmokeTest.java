package com.lab981.ui;

import com.lab981.LabApplication;
import com.lab981.model.Unit;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.TextField;
import javafx.scene.control.Slider;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.GridPane;
import com.lab981.model.ReviewSession;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfSystemProperty(named = "lab981.uiSmoke", matches = "true")
class DesktopSmokeTest {
    @org.junit.jupiter.api.io.TempDir
    java.nio.file.Path temporary;

    @Test void opensAndOperatesBothBenches() throws Exception {
        System.setProperty("lab981.languageFile", temporary.resolve("language").toString());
        System.setProperty("lab981.trajectoryFile", temporary.resolve("trajectory").toString());
        Platform.startup(() -> Platform.setImplicitExit(false));
        FutureTask<Void> check = new FutureTask<>(() -> {
            Stage stage = new Stage();
            try {
                new LabApplication().start(stage);
                Parent root = stage.getScene().getRoot();
                layout(root);
                assertLabel(root, Text.get("catalog.title"));
                assertEquals(37, buttons(root, "catalog.open").size());
                verifyLanguageSelection(root);
                layout(root);
                capture(root, "catalog");
                buttons(root, "catalog.open").getFirst().fire();
                layout(root);
                assertLabel(root, Text.get("measure.title"));
                assertImages(root, 3);
                List<TextField> fields = nodes(root, TextField.class);
                enter(fields.get(0), "3.5");
                assertLabel(root, "0 m");
                enter(fields.get(0), "bad");
                assertLabel(root, Text.get("error.number"));
                assertLabel(root, "0 m");
                enter(fields.get(0), "7");
                assertLabel(root, Text.decimalInput("3.5 m"));
                buttons(root, "action.reset").getFirst().fire();
                assertLabel(root, Text.decimalInput("2.5 m"));
                CourtView court = nodes(root, CourtView.class).getFirst();
                ImageView marker = nodes(court, ImageView.class).get(1);
                Point2D point = court.localToScene(court.getWidth() / 2, court.trackY());
                marker.getOnMouseDragged().handle(new MouseEvent(MouseEvent.MOUSE_DRAGGED,
                        point.getX(), point.getY(), point.getX(), point.getY(), MouseButton.PRIMARY, 1,
                        false, false, false, false, true, false, false, false, false, false, null));
                assertLabel(root, Text.decimalInput("1.5 m"));
                @SuppressWarnings("unchecked")
                ComboBox<Unit> unit = nodes(root, ComboBox.class).getFirst();
                unit.setValue(Unit.MILLIMETERS);
                assertLabel(root, "1500 mm");
                enter(fields.get(3), "250");
                assertLabel(root, Text.get("measure.correct"));
                assertLabel(root, "250 cm");
                capture(root, "measure");
                enter(fields.get(1), "3.537");
                assertLabel(root, Text.get("measure.rulerReading", Text.number(2.5), Text.number(0.05),
                        Text.number(2.54), Text.number(0.005)));
                nodes(root, ScrollPane.class).getFirst().setVvalue(0.4);
                capture(root, "measure-resolutions");
                buttons(root, "nav.back").getFirst().fire();
                layout(root);
                assertLabel(root, Text.get("catalog.title"));
                buttons(root, "catalog.open").get(1).fire();
                layout(root);
                assertLabel(root, Text.get("walk.title"));
                assertImages(root, 2);
                fields = nodes(root, TextField.class);
                enter(fields.get(1), "3");
                assertLabel(root, "0 m");
                enter(fields.get(1), "-3");
                assertLabel(root, Text.get("walk.pending"));
                Slider route = nodes(root, Slider.class).getFirst();
                assertEquals(0, route.getValue());
                route.setValue(0.25);
                assertLabel(root, Text.meters(new java.math.BigDecimal("1.5")));
                capture(root, "walk-outbound");
                route.setValue(0.75);
                assertLabel(root, Text.meters(new java.math.BigDecimal("4.5")));
                capture(root, "walk-return");
                route.setValue(1);
                assertLabel(root, Text.get("walk.success"));
                capture(root, "walk-arrival");
                buttons(root, "motion.play").getFirst().fire();
                assertEquals(0, route.getValue());
                buttons(root, "motion.pause").getFirst().fire();
                route.setValue(1);
                enter(fields.get(1), "20");
                assertLabel(root, Text.get("error.move"));
                assertLabel(root, "6 m");
                buttons(root, "action.reset").getFirst().fire();
                assertLabel(root, "0 m");
                assertLabel(root, Text.get("walk.pending"));
                capture(root, "walk");
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                assertLabel(root, Text.get("catalog.title"));
                buttons(root, "catalog.open").get(2).fire();
                layout(root);
                assertLabel(root, Text.get("uniform.title"));
                assertFalse(readingDetails(root).isExpanded());
                assertImages(root, 3);
                Slider slider = nodes(root, Slider.class).getFirst();
                slider.setValue(6);
                assertReading(root, "uniform.positionA", "18 m");
                MotionScene motionScene = nodes(root, MotionScene.class).getFirst();
                ImageView runner = nodes(motionScene, ImageView.class).get(1);
                double expectedX = 50 + (motionScene.getWidth() - 100) * (18.9 / 19.8);
                assertEquals(expectedX, runner.getBoundsInParent().getCenterX(), 1e-3);
                assertReading(root, "uniform.positionB", "12 m");
                fields = nodes(root, TextField.class);
                enter(fields.get(5), "3");
                slider.setValue(6);
                assertReading(root, "uniform.velocityA", "0 m/s");
                buttons(root, "action.reset").getFirst().fire();
                slider.setValue(6);
                assertReading(root, "uniform.positionA", "18 m");
                capture(root, "uniform");
                enter(fields.get(6), "0");
                assertEquals(0, slider.getMax());
                assertTrue(buttons(root, "motion.play").getFirst().isDisabled());
                assertReading(root, "uniform.positionA", "0 m");
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(3).fire();
                layout(root);
                assertLabel(root, Text.get("accelerated.title"));
                assertFalse(readingDetails(root).isExpanded());
                slider = nodes(root, Slider.class).getFirst();
                slider.setValue(3);
                assertReading(root, "accelerated.velocity", "0 m/s");
                slider.setValue(6);
                assertReading(root, "motion.distance", "18 m");
                assertReading(root, "motion.displacement", "0 m");
                @SuppressWarnings("unchecked")
                ComboBox<MotionGraph.Chart> chart = nodes(root, ComboBox.class).getFirst();
                chart.getSelectionModel().select(1);
                capture(root, "accelerated");
                fields = nodes(root, TextField.class);
                enter(fields.get(2), "0");
                slider.setValue(6);
                assertReading(root, "motion.distance", "36 m");
                buttons(root, "action.reset").getFirst().fire();
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(4).fire();
                layout(root);
                assertLabel(root, Text.get("vertical.title"));
                assertFalse(readingDetails(root).isExpanded());
                buttons(root, "vertical.apexButton").getFirst().fire();
                assertReading(root, "vertical.velocity", "0 m/s");
                assertReading(root, "accelerated.acceleration", "-9.81 m/s²");
                readingDetails(root).setExpanded(false);
                capture(root, "vertical");
                readingDetails(root).setExpanded(true);
                capture(root, "vertical-details");
                readingDetails(root).setExpanded(false);
                @SuppressWarnings("unchecked")
                ComboBox<MotionWorkbench.Choice> planet = nodes(root, ComboBox.class).stream()
                        .filter(box -> box.getValue() instanceof MotionWorkbench.Choice).map(box -> (ComboBox<MotionWorkbench.Choice>) box)
                        .findFirst().orElseThrow();
                planet.getSelectionModel().select(1);
                buttons(root, "vertical.apexButton").getFirst().fire();
                assertReading(root, "accelerated.acceleration", "-1.62 m/s²");
                buttons(root, "vertical.impactButton").getFirst().fire();
                assertReading(root, "vertical.heightNow", "0 m");
                assertLabelContains(root, Text.get("vertical.impact"));
                fields = nodes(root, TextField.class);
                enter(fields.get(1), "0");
                buttons(root, "vertical.impactButton").getFirst().fire();
                assertReading(root, "vertical.heightNow", "0 m");
                enter(fields.get(1), "-4");
                slider = nodes(root, Slider.class).getFirst();
                slider.setValue(slider.getMax() / 2);
                assertTrue(slider.getValue() > 0);
                buttons(root, "vertical.impactButton").getFirst().fire();
                assertReading(root, "vertical.heightNow", "0 m");
                buttons(root, "action.reset").getFirst().fire();
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(5).fire();
                layout(root);
                assertLabel(root, Text.get("projectile.title"));
                assertFalse(readingDetails(root).isExpanded());
                fields = nodes(root, TextField.class);
                enter(fields.getFirst(), "0");
                slider = nodes(root, Slider.class).getFirst();
                assertEquals(0, slider.getValue());
                assertFocus(root, "readings.x", "0 m");
                MotionGraph projectileGraph = nodes(root, MotionGraph.class).getFirst();
                MotionScene projectileScene = nodes(root, MotionScene.class).getFirst();
                MenuButton trajectory = nodes(root, MenuButton.class).stream()
                        .filter(menu -> "trajectory-display".equals(menu.getId())).findFirst().orElseThrow();
                layout(root);
                long initialGraph = imageHash(projectileGraph);
                long initialScene = imageHash(projectileScene);
                capture(root, "trajectory-initial");
                trajectory.getItems().get(1).fire();
                assertEquals(TrajectoryDisplay.STATIC, TrajectoryDisplay.load());
                assertNotEquals(initialGraph, imageHash(projectileGraph));
                assertNotEquals(initialScene, imageHash(projectileScene));
                trajectory.getItems().get(0).fire();
                assertEquals(TrajectoryDisplay.ANIMATED, TrajectoryDisplay.load());
                assertEquals(initialGraph, imageHash(projectileGraph));
                assertEquals(initialScene, imageHash(projectileScene));
                slider.setValue(slider.getMax() * 0.413);
                double selected = slider.getValue();
                capture(root, "trajectory-mid");
                long midGraph = imageHash(projectileGraph);
                trajectory.getItems().get(1).fire();
                assertEquals(selected, slider.getValue());
                trajectory.getItems().get(0).fire();
                assertEquals(selected, slider.getValue());
                assertEquals(midGraph, imageHash(projectileGraph));
                slider.setValue(0);
                assertEquals(initialGraph, imageHash(projectileGraph));
                slider.setValue(slider.getMax());
                assertFocus(root, "projectile.range", "8.83 m");
                double range = new com.lab981.model.ProjectileMotion(0, 10, 30, 9.81).range();
                assertReading(root, "projectile.range", Text.number(range) + " m");
                buttons(root, "vertical.apexButton").getFirst().fire();
                assertReading(root, "readings.vy", "0 m/s");
                readingDetails(root).setExpanded(false);
                capture(root, "projectile");
                buttons(root, "vertical.impactButton").getFirst().fire();
                assertReading(root, "readings.y", "0 m");
                fields = nodes(root, TextField.class);
                enter(fields.get(2), "0");
                assertReading(root, "readings.vy", "0 m/s");
                buttons(root, "action.reset").getFirst().fire();
                trajectory.getItems().get(1).fire();
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(6).fire();
                layout(root);
                assertLabel(root, Text.get("circular.title"));
                assertFalse(readingDetails(root).isExpanded());
                MenuButton circleMode = nodes(root, MenuButton.class).stream()
                        .filter(menu -> "trajectory-display".equals(menu.getId())).findFirst().orElseThrow();
                assertEquals(Text.get("trajectory.label", Text.get("trajectory.static")), circleMode.getText());
                circleMode.getItems().get(0).fire();
                slider = nodes(root, Slider.class).getFirst();
                slider.setValue(1);
                assertReading(root, "circular.period", "4 s");
                assertReading(root, "circular.frequency", "0.25 Hz");
                readingDetails(root).setExpanded(false);
                capture(root, "circular");
                readingDetails(root).setExpanded(true);
                fields = nodes(root, TextField.class);
                enter(fields.get(1), "0");
                assertLabelContains(root, Text.get("circular.noPeriod"));
                enter(fields.get(0), "1e309");
                assertLabel(root, Text.get("error.number"));
                assertLabelContains(root, Text.get("circular.noPeriod"));
                buttons(root, "action.reset").getFirst().fire();
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(7).fire();
                layout(root);
                assertLabel(root, Text.get("review.title"));
                assertImages(root, 2);
                for (ReviewSession.Question question : ReviewSession.Question.values()) {
                    List<RadioButton> options = nodes(root, RadioButton.class);
                    int answer = question == ReviewSession.Question.MEASUREMENT ? 0 : question.correctOption();
                    options.get(answer).fire();
                    buttons(root, "action.check").getFirst().fire();
                    assertLabelContains(root, question == ReviewSession.Question.MEASUREMENT
                            ? Text.get("review.incorrect", "", "").split(":")[0] : Text.get("review.correct", "", "").strip());
                    if (question == ReviewSession.Question.ACCELERATION) capture(root, "review");
                    buttons(root, question == ReviewSession.Question.CIRCULAR ? "review.finish" : "review.next").getFirst().fire();
                    layout(root);
                }
                assertLabel(root, Text.get("review.completed"));
                assertLabel(root, Text.get("review.score", 7, 8));
                capture(root, "review-complete");
                buttons(root, "action.reset").getFirst().fire();
                assertLabel(root, Text.get("review.progress", 1, 8));
                assertLabel(root, Text.get("review.score", 0, 8));
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(8).fire();
                layout(root);
                assertLabel(root, Text.get("force.title"));
                assertFocus(root, "force.net", "10 N");
                assertFocus(root, "accelerated.acceleration", "5 m/s²");
                capture(root, "module2-force");
                fields = nodes(root, TextField.class);
                enter(fields.get(1), "0");
                enter(fields.get(3), "2");
                slider = nodes(root, Slider.class).getFirst();
                slider.setValue(3);
                assertFocus(root, "accelerated.velocity", "2 m/s");
                assertFocus(root, "force.net", "0 N");
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(9).fire();
                layout(root);
                assertLabel(root, Text.get("ramp.title"));
                assertFocus(root, "ramp.friction", "-5 N");
                slider = nodes(root, Slider.class).getFirst();
                slider.setValue(3);
                assertFocus(root, "accelerated.velocity", "0 m/s");
                fields = nodes(root, TextField.class);
                enter(fields.get(1), "15");
                enter(fields.get(2), "20");
                slider.setValue(1);
                capture(root, "module2-ramp");
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(10).fire();
                layout(root);
                assertLabel(root, Text.get("lever.title"));
                assertFocus(root, "lever.netTorque", "0 N·m");
                capture(root, "module2-lever");
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(11).fire();
                layout(root);
                assertLabel(root, Text.get("energy.title"));
                slider = nodes(root, Slider.class).getFirst();
                slider.setValue(slider.getMax());
                assertFocus(root, "energy.appliedWork", "30 J");
                assertFocus(root, "energy.kinetic", "30 J");
                assertReading(root, "energy.comparisonPower", "15 W");
                readingDetails(root).setExpanded(false);
                capture(root, "module2-energy");
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(12).fire();
                layout(root);
                slider = nodes(root, Slider.class).getFirst();
                slider.setValue(2);
                assertFocus(root, "impulse.impulse", "20 N·s");
                assertFocus(root, "impulse.deltaP", "20 kg·m/s");
                capture(root, "module2-impulse");
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(13).fire();
                layout(root);
                buttons(root, "collision.contact").getFirst().fire();
                assertFocus(root, "uniform.velocityA", "0 m/s");
                assertFocus(root, "uniform.velocityB", "2 m/s");
                capture(root, "module2-collision");
                @SuppressWarnings("unchecked")
                ComboBox<MotionWorkbench.Choice> collisionType = nodes(root, ComboBox.class).stream()
                        .filter(box -> box.getValue() instanceof MotionWorkbench.Choice)
                        .map(box -> (ComboBox<MotionWorkbench.Choice>) box).findFirst().orElseThrow();
                collisionType.getSelectionModel().select(1);
                buttons(root, "collision.contact").getFirst().fire();
                assertFocus(root, "uniform.velocityA", "1 m/s");
                assertFocus(root, "uniform.velocityB", "1 m/s");
                assertReading(root, "impulse.totalP", "4 kg·m/s");
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(14).fire();
                layout(root);
                assertLabel(root, Text.get("gravity.title"));
                assertFocus(root, "gravity.gA", "8.13 m/s²");
                assertFocus(root, "gravity.gB", "2.03 m/s²");
                slider = nodes(root, Slider.class).getFirst();
                slider.setValue(slider.getMax() * .35);
                capture(root, "module2-gravity");
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(15).fire();
                layout(root);
                assertLabel(root, Text.get("fluid.title"));
                assertFocus(root, "fluid.submerged", "50 %");
                assertFocus(root, "fluid.pressure", "9810 Pa");
                assertReading(root, "fluid.pressureA", "9810 Pa");
                assertReading(root, "fluid.pressureB", "9810 Pa");
                readingDetails(root).setExpanded(false);
                capture(root, "module2-fluid");
                fields = nodes(root, TextField.class);
                enter(fields.get(2), "0.03");
                assertFocus(root, "fluid.buoyancy", "147.15 N");
                enter(fields.get(2), "1e309");
                assertLabel(root, Text.get("error.number"));
                assertFocus(root, "fluid.buoyancy", "147.15 N");
                enter(fields.getFirst(), "1500");
                assertFocus(root, "fluid.submerged", "100 %");
                assertLabel(root, Text.get("fluid.sinks"));
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(16).fire();
                layout(root);
                assertLabel(root, Text.get("mechanicsReview.title"));
                for (var question : com.lab981.model.MechanicsReviewSession.Question.values()) {
                    int option = question == com.lab981.model.MechanicsReviewSession.Question.FORCE ? 0 : question.correctOption();
                    nodes(root, RadioButton.class).get(option).fire();
                    buttons(root, "action.check").getFirst().fire();
                    if (question == com.lab981.model.MechanicsReviewSession.Question.WORK) capture(root, "module2-review");
                    buttons(root, question == com.lab981.model.MechanicsReviewSession.Question.PRESSURE
                            ? "review.finish" : "review.next").getFirst().fire();
                    layout(root);
                }
                assertLabel(root, Text.get("review.completed"));
                assertLabel(root, Text.get("review.score", 8, 9));
                capture(root, "module2-review-complete");
                buttons(root, "action.reset").getFirst().fire();
                assertLabel(root, Text.get("review.progress", 1, 9));
                assertLabel(root, Text.get("review.score", 0, 9));
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(17).fire();
                layout(root);
                assertLabel(root, Text.get("calorimetry.title"));
                assertFocus(root, "calorimetry.equilibrium", "40 °C");
                fields = nodes(root, TextField.class);
                enter(fields.get(1), "60");
                assertFocus(root, "calorimetry.equilibrium", "60 °C");
                enter(fields.get(1), "101");
                assertFocus(root, "calorimetry.equilibrium", "60 °C");
                buttons(root, "action.reset").getFirst().fire();
                assertFocus(root, "calorimetry.equilibrium", "40 °C");
                enter(fields.get(4), "40");
                assertLabel(root,Text.get("motion.correct",Text.number(40),Text.get("calorimetry.reason",Text.number(40))));
                capture(root, "module3-calorimetry");
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(18).fire();
                layout(root);
                assertFocus(root, "heating.temperature", "0 °C");
                assertFocus(root, "heating.liquid", "50 %");
                fields=nodes(root,TextField.class);
                enter(fields.get(1),"376");
                assertFocus(root,"heating.liquid","100 %");
                buttons(root,"action.reset").getFirst().fire();
                assertFocus(root,"heating.liquid","50 %");
                capture(root, "module3-heating");
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(19).fire();
                layout(root);
                assertFocus(root, "gas.efficiency", "50 %");
                assertReading(root, "gas.isochoric.work", "0 J");
                fields=nodes(root,TextField.class);
                enter(fields.get(2),"1");
                assertFocus(root,"gas.isothermal.pressure","99.77 kPa");
                buttons(root,"action.reset").getFirst().fire();
                assertFocus(root,"gas.isothermal.pressure","199.55 kPa");
                capture(root, "module3-gas");
                buttons(root, "nav.catalog").getFirst().fire();
                layout(root);
                buttons(root, "catalog.open").get(20).fire();
                layout(root);
                assertLabel(root,Text.get("oscillation.title"));
                nodes(root,Slider.class).getFirst().setValue(1);
                capture(root,"module3-oscillation");
                buttons(root,"action.reset").getFirst().fire();
                assertEquals(0,nodes(root,Slider.class).getFirst().getValue());
                assertFocus(root,"oscillation.pendulumPeriod","2.01 s");
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(21).fire();
                layout(root);
                assertFocus(root,"wave.speed","6 m/s");
                nodes(root,Slider.class).getFirst().setValue(.125);
                assertReading(root,"wave.point","0.4 m");
                capture(root,"module3-wave");
                buttons(root,"action.reset").getFirst().fire();
                assertEquals(0,nodes(root,Slider.class).getFirst().getValue());
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(22).fire();
                layout(root);
                assertFocus(root,"light.refracted",Text.decimalInput("19.47 °"));
                capture(root,"module3-light");
                fields=nodes(root,TextField.class);
                enter(fields.get(1),"2");
                enter(fields.get(2),"1");
                enter(fields.get(0),"50");
                assertLabel(root,Text.get("light.tir"));
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(23).fire();
                layout(root);
                assertFocus(root,"imaging.imageDistance",Text.decimalInput("0.2 m"));
                capture(root,"module3-imaging");
                fields=nodes(root,TextField.class);
                enter(fields.get(0),Text.decimalInput("0.1"));
                assertLabel(root,Text.get("imaging.infinity"));
                capture(root,"module3-imaging-focal");
                buttons(root,"action.reset").getFirst().fire();
                assertFocus(root,"imaging.imageDistance",Text.decimalInput("0.2 m"));
                nodes(root,ComboBox.class).getFirst().getSelectionModel().select(1);
                assertLabel(root,Text.get("imaging.virtual",Text.get("imaging.upright")));
                nodes(root,ComboBox.class).getFirst().getSelectionModel().select(2);
                assertLabel(root,Text.get("imaging.real",Text.get("imaging.inverted")));
                nodes(root,ComboBox.class).getFirst().getSelectionModel().select(3);
                assertLabel(root,Text.get("imaging.virtual",Text.get("imaging.upright")));
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(24).fire();
                layout(root);
                assertLabel(root,Text.get("thermalReview.title"));
                for(var question:com.lab981.model.ThermalReviewSession.Question.values()) {
                    int option=question==com.lab981.model.ThermalReviewSession.Question.MIX?0:question.correctOption();
                    nodes(root,RadioButton.class).get(option).fire();
                    buttons(root,"action.check").getFirst().fire();
                    if(question==com.lab981.model.ThermalReviewSession.Question.REFRACTION)capture(root,"module3-review");
                    buttons(root,question==com.lab981.model.ThermalReviewSession.Question.LENS?"review.finish":"review.next").getFirst().fire();
                    layout(root);
                }
                assertLabel(root,Text.get("review.completed"));
                assertLabel(root,Text.get("review.score",8,9));
                buttons(root,"action.reset").getFirst().fire();
                assertLabel(root,Text.get("review.score",0,9));
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(25).fire();
                layout(root);
                assertLabel(root,Text.get("charges.attraction"));
                fields=nodes(root,TextField.class);
                enter(fields.get(1),"2");
                assertLabel(root,Text.get("charges.repulsion"));
                enter(fields.get(2),"0");
                assertLabel(root,Text.get("charges.repulsion"));
                buttons(root,"action.reset").getFirst().fire();
                assertLabel(root,Text.get("charges.attraction"));
                capture(root,"module4-charges");
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(26).fire();
                layout(root);
                assertFocus(root,"bulb.current","2 A");
                assertFocus(root,"bulb.power","12 W");
                nodes(root,ComboBox.class).getFirst().getSelectionModel().select(1);
                assertFocus(root,"bulb.current","0 A");
                assertLabel(root,Text.get("bulb.openStatus"));
                buttons(root,"action.reset").getFirst().fire();
                assertFocus(root,"bulb.current","2 A");
                fields=nodes(root,TextField.class);
                enter(fields.get(2),"2");
                assertLabel(root,Text.get("motion.correct",Text.number(2),Text.get("bulb.reason",Text.number(2))));
                capture(root,"module4-bulb");
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(27).fire();
                layout(root);
                assertFocus(root,"network.equivalent","6 Ω");
                nodes(root,ComboBox.class).get(0).getSelectionModel().select(1);
                assertFocus(root,"network.equivalent","1.5 Ω");
                assertFocus(root,"network.totalCurrent","4 A");
                assertReading(root,"network.energy","240 J");
                capture(root,"module4-network");
                nodes(root,ComboBox.class).get(1).getSelectionModel().select(1);
                assertFocus(root,"network.totalCurrent","2 A");
                nodes(root,ComboBox.class).get(0).getSelectionModel().select(0);
                assertFocus(root,"network.totalCurrent","0 A");
                buttons(root,"action.reset").getFirst().fire();
                assertFocus(root,"network.equivalent","6 Ω");
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(28).fire();
                layout(root);
                assertLabel(root,Text.get("magnet.out"));
                fields=nodes(root,TextField.class);
                enter(fields.get(3),"-5");
                assertLabel(root,Text.get("magnet.in"));
                enter(fields.get(6),"0");
                assertFocus(root,"magnet.force","0 nN");
                buttons(root,"action.reset").getFirst().fire();
                capture(root,"module4-magnet");
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(29).fire();
                layout(root);
                assertLabel(root,Text.get("induction.cw"));
                if (Boolean.getBoolean("lab981.pilot")) {
                    var openViewer = buttons(root,"pilot.open").getFirst();
                    String previous = System.setProperty("lab981.inductionViewer", temporary.resolve("missing.exe").toString());
                    try {
                        openViewer.fire();
                        for (int i=0; i<50 && openViewer.isDisabled(); i++) waitForViewer(100);
                        assertLabel(root,Text.get("pilot.unavailable"));
                        assertLabel(root,Text.get("induction.cw"));
                    } finally {
                        if (previous == null) System.clearProperty("lab981.inductionViewer");
                        else System.setProperty("lab981.inductionViewer", previous);
                    }
                    System.out.println("pilot baseline " + ProcessHandle.current().pid());
                    waitForViewer(1200);
                    long start = System.nanoTime();
                    openViewer.fire();
                    for (int attempt=0; attempt<150 && !viewerReady(root); attempt++) waitForViewer(100);
                    assertLabel(root,Text.get("pilot.ready"));
                    System.out.println("pilot ready ms " + (System.nanoTime()-start)/1_000_000);
                    waitForViewer(1600);
                    assertLabel(root, Text.get("induction.cw"));
                    buttons(root,"motion.play").getFirst().fire();
                    waitForViewer(1900);
                    buttons(root,"motion.pause").getFirst().fire();
                    nodes(root,Slider.class).getFirst().setValue(1);
                    waitForViewer(300);
                    assertLabel(root, Text.get("induction.cw"));
                }
                nodes(root,Slider.class).getFirst().setValue(3);
                assertLabel(root,Text.get("induction.ccw"));
                assertFocus(root,"induction.emf","0.09 V");
                capture(root,"module4-induction");
                if (Boolean.getBoolean("lab981.pilot")) waitForViewer(2500);
                fields=nodes(root,TextField.class);
                enter(fields.get(2),"100.5");
                assertLabel(root,Text.get("error.integer"));
                assertFocus(root,"induction.emf","0.09 V");
                nodes(root,ComboBox.class).stream().filter(box->box.getValue() instanceof MotionWorkbench.Choice)
                        .findFirst().orElseThrow().getSelectionModel().select(1);
                assertFocus(root,"induction.current","0 A");
                assertLabel(root,Text.get("induction.openStatus"));
                if (Boolean.getBoolean("lab981.pilot")) {
                    waitForViewer(500);
                    var child = ProcessHandle.current().children()
                            .filter(p -> p.info().command().orElse("").endsWith("Lab981Induction.exe"))
                            .findFirst().orElseThrow();
                    child.destroyForcibly();
                    var reopen = buttons(root,"pilot.open").getFirst();
                    for (int i=0; i<50 && reopen.isDisabled(); i++) waitForViewer(100);
                    assertFalse(reopen.isDisabled());
                    reopen.fire();
                    for (int i=0; i<150 && !viewerReady(root); i++) waitForViewer(100);
                    assertLabel(root,Text.get("pilot.ready"));
                }
                buttons(root,"action.reset").getFirst().fire();
                assertLabel(root,Text.get("induction.cw"));
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(30).fire();
                layout(root);
                assertFocus(root,"generator.output","12 V");
                nodes(root,Slider.class).getFirst().setValue(.25);
                assertReading(root,"induction.emf","1.256637 V");
                capture(root,"module4-generator");
                nodes(root,ComboBox.class).stream().filter(box->box.getValue() instanceof MotionWorkbench.Choice)
                        .findFirst().orElseThrow().getSelectionModel().select(1);
                assertFocus(root,"generator.output","0 V");
                assertLabel(root,Text.get("generator.dcStatus"));
                buttons(root,"action.reset").getFirst().fire();
                assertFocus(root,"generator.output","12 V");
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(31).fire();
                layout(root);
                assertLabel(root,Text.get("electricReview.title"));
                for(var question:com.lab981.model.ElectromagnetismReviewSession.Question.values()){
                    int option=question==com.lab981.model.ElectromagnetismReviewSession.Question.COULOMB?0:question.correctOption();
                    nodes(root,RadioButton.class).get(option).fire();
                    buttons(root,"action.check").getFirst().fire();
                    if(question==com.lab981.model.ElectromagnetismReviewSession.Question.PARALLEL)capture(root,"module4-review");
                    buttons(root,question==com.lab981.model.ElectromagnetismReviewSession.Question.TRANSFORMER?"review.finish":"review.next").getFirst().fire();
                    layout(root);
                }
                assertLabel(root,Text.get("review.completed"));
                assertLabel(root,Text.get("review.score",8,9));
                buttons(root,"action.reset").getFirst().fire();
                assertLabel(root,Text.get("review.score",0,9));
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(32).fire();
                layout(root);
                assertLabel(root,Text.get("photoelectric.above"));
                assertFocus(root,"photoelectric.kinetic","1 eV");
                assertFocus(root,"photoelectric.electrons","0.42 10¹⁸/(m²·s)");
                nodes(root,Slider.class).getFirst().setValue(2);
                capture(root,"module5-photoelectric");
                fields=nodes(root,TextField.class);
                enter(fields.get(1),"4");
                assertFocus(root,"photoelectric.electrons","0.83 10¹⁸/(m²·s)");
                assertFocus(root,"photoelectric.kinetic","1 eV");
                enter(fields.get(0),Text.number(com.lab981.model.PhotoelectricEffect.joules(2)/com.lab981.model.PhotoelectricEffect.H/1e12));
                assertLabel(root,Text.get("photoelectric.boundary"));
                assertFocus(root,"photoelectric.kinetic","0 eV");
                enter(fields.get(0),"362.7");
                enter(fields.get(1),"10");
                assertLabel(root,Text.get("photoelectric.below"));
                assertFocus(root,"photoelectric.electrons","0 10¹⁸/(m²·s)");
                enter(fields.get(0),"725.4");
                enter(fields.get(1),"0");
                assertLabel(root,Text.get("photoelectric.dark"));
                enter(fields.get(1),"2");
                nodes(root,ComboBox.class).stream().filter(box->box.getValue() instanceof MotionWorkbench.Choice)
                        .findFirst().orElseThrow().getSelectionModel().select(2);
                assertLabel(root,Text.get("photoelectric.below"));
                buttons(root,"action.reset").getFirst().fire();
                buttons(root,"photoelectric.guideNo").getFirst().fire();
                buttons(root,"photoelectric.guideNext").getFirst().fire();
                buttons(root,"photoelectric.guideSame").getFirst().fire();
                assertFalse(buttons(root,"photoelectric.guideRestart").getFirst().isDisabled());
                buttons(root,"action.reset").getFirst().fire();
                assertLabel(root,Text.get("photoelectric.above"));
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(33).fire();
                layout(root);
                assertLabel(root,Text.get("spectrum.emission"));
                assertFocus(root,"spectrum.photon","1.888889 eV");
                capture(root,"module5-spectrum");
                nodes(root,ComboBox.class).get(0).getSelectionModel().select(2);
                assertLabel(root,Text.get("spectrum.none"));
                nodes(root,ComboBox.class).get(1).getSelectionModel().select(2);
                assertLabel(root,Text.get("spectrum.absorption"));
                assertFocus(root,"spectrum.photon","1.888889 eV");
                buttons(root,"action.reset").getFirst().fire();
                assertLabel(root,Text.get("spectrum.emission"));
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(34).fire();
                layout(root);
                assertFocus(root,"relativity.gamma","1.25 ×");
                nodes(root,Slider.class).getFirst().setValue(10);
                assertFocus(root,"relativity.proper","8 s");
                assertFocus(root,"relativity.frame","10 s");
                capture(root,"module5-relativity");
                fields=nodes(root,TextField.class);
                enter(fields.get(0),"0");
                assertFocus(root,"relativity.gamma","1 ×");
                enter(fields.get(0),"1");
                assertFocus(root,"relativity.gamma","1 ×");
                enter(fields.get(0),"0.999");
                assertFocus(root,"relativity.gamma","22.37 ×");
                buttons(root,"action.reset").getFirst().fire();
                assertFocus(root,"relativity.gamma","1.25 ×");
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(35).fire();
                layout(root);
                assertFocus(root,"decay.expected","100");
                buttons(root,"decay.oneHalf").getFirst().fire();
                assertFocus(root,"decay.expected","50");
                assertFocus(root,"decay.fraction","50 %");
                capture(root,"module5-decay");
                buttons(root,"decay.twoHalves").getFirst().fire();
                assertFocus(root,"decay.expected","25");
                fields=nodes(root,TextField.class);
                enter(fields.get(0),"100.5");
                assertLabel(root,Text.get("error.wholeNumber"));
                assertFocus(root,"decay.expected","25");
                buttons(root,"action.reset").getFirst().fire();
                assertFocus(root,"decay.observed","100");
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
                buttons(root,"catalog.open").get(36).fire();
                layout(root);
                assertLabel(root,Text.get("modernReview.title"));
                for(var question:com.lab981.model.ModernReviewSession.Question.values()){
                    int option=question==com.lab981.model.ModernReviewSession.Question.THRESHOLD?0:question.correctOption();
                    nodes(root,RadioButton.class).get(option).fire();
                    buttons(root,"action.check").getFirst().fire();
                    if(question==com.lab981.model.ModernReviewSession.Question.CLOCK)capture(root,"module5-review");
                    buttons(root,question==com.lab981.model.ModernReviewSession.Question.RANDOM?"review.finish":"review.next").getFirst().fire();
                    layout(root);
                }
                assertLabel(root,Text.get("review.completed"));
                assertLabel(root,Text.get("review.score",7,8));
                buttons(root,"action.reset").getFirst().fire();
                assertLabel(root,Text.get("review.score",0,8));
                buttons(root,"nav.catalog").getFirst().fire();
                layout(root);
            } finally {
                stage.close();
            }
            return null;
        });
        Platform.runLater(check);
        try {
            check.get(Boolean.getBoolean("lab981.pilot") ? 80 : 30, TimeUnit.SECONDS);
            checkPlayback();
        } finally {
            Platform.exit();
        }
    }

    private static boolean viewerReady(Parent root) {
        return nodes(root, Label.class).stream().anyMatch(label -> Text.get("pilot.ready").equals(label.getText()));
    }

    private static void waitForViewer(int millis) {
        var delay = new javafx.animation.PauseTransition(javafx.util.Duration.millis(millis));
        delay.setOnFinished(event -> Platform.exitNestedEventLoop(delay, null));
        delay.play();
        Platform.enterNestedEventLoop(delay);
    }

    private static void checkPlayback() throws Exception {
        java.util.concurrent.CompletableFuture<Void> outcome = new java.util.concurrent.CompletableFuture<>();
        Platform.runLater(() -> {
            Stage stage = new Stage();
            try {
                new LabApplication().start(stage);
                Parent root = stage.getScene().getRoot();
                layout(root);
                buttons(root, "catalog.open").get(2).fire();
                layout(root);
                List<TextField> fields = nodes(root, TextField.class);
                enter(fields.get(6), "0.05");
                Slider slider = nodes(root, Slider.class).getFirst();
                buttons(root, "motion.play").getFirst().fire();
                MenuButton mode = nodes(root, MenuButton.class).stream()
                        .filter(menu -> "trajectory-display".equals(menu.getId())).findFirst().orElseThrow();
                mode.getItems().get(1).fire();
                assertFalse(buttons(root, "motion.pause").isEmpty());
                mode.getItems().get(0).fire();
                assertFalse(buttons(root, "motion.pause").isEmpty());
                var wait = new javafx.animation.PauseTransition(javafx.util.Duration.millis(400));
                wait.setOnFinished(event -> {
                    try {
                        assertEquals(0.05, slider.getValue(), 1e-12);
                        assertFalse(buttons(root, "motion.play").getFirst().isDisabled());
                        assertReading(root, "uniform.positionA", "0.15 m");
                        outcome.complete(null);
                    } catch (Throwable error) {
                        outcome.completeExceptionally(error);
                    } finally {
                        stage.close();
                    }
                });
                wait.play();
            } catch (Throwable error) {
                stage.close();
                outcome.completeExceptionally(error);
            }
        });
        outcome.get(10, TimeUnit.SECONDS);
    }

    private static void layout(Parent root) {
        root.applyCss();
        root.layout();
    }

    private void verifyLanguageSelection(Parent root) throws Exception {
        var file = temporary.resolve("language");
        String initial = Text.locale().toLanguageTag();
        MenuButton language = nodes(root, MenuButton.class).getFirst();
        try {
            language.getItems().get(1).fire();
            layout(root);
            assertLabel(root, "Physics in everyday life");
            assertEquals("Language · English", language.getText());
            assertEquals("en", java.nio.file.Files.readString(file));
            assertEquals("2.5", Text.number(2.5));
            assertEquals("2.5e-1", Text.canonicalInput("2.5e-1"));
            language.getItems().get(0).fire();
            layout(root);
            assertLabel(root, "A física no dia a dia");
            assertEquals("Idioma · Português", language.getText());
            assertEquals("pt-BR", java.nio.file.Files.readString(file));
            assertEquals("2,5", Text.number(2.5));
            assertEquals("2.5e-1", Text.canonicalInput("2,5e-1"));
            assertThrows(IllegalArgumentException.class, () -> Text.canonicalInput("2.5"));
        } finally {
            language.getItems().get(initial.equals("en") ? 1 : 0).fire();
        }
    }

    private static void enter(TextField input, String value) {
        input.setText(Text.decimalInput(value));
        input.fireEvent(new ActionEvent());
    }

    private static TitledPane readingDetails(Parent root) {
        return nodes(root, TitledPane.class).stream()
                .filter(pane -> pane.getText().equals(Text.get("readings.details"))).findFirst().orElseThrow();
    }

    private static void assertReading(Parent root, String key, String expected) {
        TitledPane details = readingDetails(root);
        details.setExpanded(true);
        Parent content = (Parent) details.getContent();
        String name = Text.get(key);
        String valueText = Text.decimalInput(expected);
        boolean match = nodes(content, GridPane.class).stream().anyMatch(table ->
                table.getChildren().stream().filter(Label.class::isInstance).map(Label.class::cast)
                        .filter(label -> label.getText().equals(name)).anyMatch(label ->
                                table.getChildren().stream().filter(Label.class::isInstance).map(Label.class::cast)
                                        .anyMatch(value -> value != label
                                                && java.util.Objects.equals(GridPane.getRowIndex(label), GridPane.getRowIndex(value))
                                                && value.getText().equals(valueText))));
        assertTrue(match, () -> "Missing reading: " + name + " = " + valueText);
    }

    private static void assertFocus(Parent root, String key, String expected) {
        assertTrue(nodes(root, javafx.scene.layout.VBox.class).stream()
                .filter(tile -> tile.getStyleClass().contains("reading-tile"))
                .anyMatch(tile -> {
                    var labels = nodes(tile, Label.class);
                    return labels.size() == 2 && labels.getFirst().getText().equals(Text.get(key))
                            && labels.getLast().getText().equals(Text.decimalInput(expected));
                }), () -> "Missing highlighted reading: " + key);
    }

    private static void assertLabel(Parent root, String expected) {
        assertTrue(nodes(root, Label.class).stream().anyMatch(label -> label.getText().equals(expected)),
                () -> "Missing label: " + expected);
    }

    private static void assertLabelContains(Parent root, String expected) {
        assertTrue(nodes(root, Label.class).stream().anyMatch(label -> label.getText().contains(expected)),
                () -> "Missing reading: " + expected);
    }

    private static long imageHash(Node node) {
        var image = node.snapshot(null, null);
        var pixels = image.getPixelReader();
        long hash = 1;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) hash = 31 * hash + pixels.getArgb(x, y);
        }
        return hash;
    }

    private static void capture(Parent root, String name) throws java.io.IOException {
        if (!Boolean.getBoolean("lab981.capture")) return;
        layout(root);
        var snapshot = root.snapshot(null, null);
        int width = (int) snapshot.getWidth(), height = (int) snapshot.getHeight();
        var image = new java.awt.image.BufferedImage(width, height, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        var reader = snapshot.getPixelReader();
        int[] pixels = new int[width * height];
        reader.getPixels(0, 0, width, height, javafx.scene.image.PixelFormat.getIntArgbInstance(), pixels, 0, width);
        image.setRGB(0, 0, width, height, pixels, 0, width);
        var directory = java.nio.file.Path.of("target", "visual-evidence");
        java.nio.file.Files.createDirectories(directory);
        javax.imageio.ImageIO.write(image, "png", directory.resolve(name + ".png").toFile());
    }

    private static void assertImages(Parent root, int minimum) {
        List<ImageView> images = nodes(root, ImageView.class);
        assertTrue(images.size() >= minimum);
        assertTrue(images.stream().allMatch(view -> view.getImage() != null && !view.getImage().isError()));
        assertTrue(root.snapshot(null, null).getWidth() > 0);
    }

    private static List<Button> buttons(Parent root, String key) {
        return nodes(root, Button.class).stream().filter(button -> button.getText().equals(Text.get(key))).toList();
    }

    private static <T extends Node> List<T> nodes(Parent root, Class<T> type) {
        return descendants(root).filter(type::isInstance).map(type::cast).toList();
    }

    private static Stream<Node> descendants(Node node) {
        if (node instanceof Parent parent) {
            return Stream.concat(Stream.of(node), parent.getChildrenUnmodifiable().stream().flatMap(DesktopSmokeTest::descendants));
        }
        return Stream.of(node);
    }
}
