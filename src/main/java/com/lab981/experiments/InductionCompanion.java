package com.lab981.experiments;

import com.lab981.ui.Controls;
import com.lab981.ui.MotionWorkbench;
import com.lab981.ui.ReadingPanel;
import com.lab981.ui.Text;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiPredicate;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

final class InductionCompanion implements MotionWorkbench.Companion {
    private final Button open = Controls.button("pilot.open", "secondary", this::launch);
    private final Label status = Controls.label("", "muted");
    private final Label feedback = Controls.label("", "muted");
    private InductionViewer viewer;
    private BiPredicate<String, Double> edit;
    private Map<String, Double> settings;
    private double selected;
    private boolean playing;
    private long sequence;

    @Override public Node toolbar(BiPredicate<String, Double> edit) {
        this.edit = edit;
        var question = Controls.label(Text.get("pilot.question"), "muted");
        question.setWrapText(true);
        feedback.setWrapText(true);
        var answers = new FlowPane(8, 4,
                Controls.button("pilot.reverse", "secondary", () -> predict(true)),
                Controls.button("pilot.same", "secondary", () -> predict(false)));
        var guide = ReadingPanel.details("pilot.compare", new VBox(5, question, answers, feedback));
        return new VBox(4, new FlowPane(10, 4, Controls.label(Text.get("pilot.diagram"), "muted"), open, status), guide);
    }

    private void predict(boolean reverse) {
        var inputs = new HashMap<>(settings);
        inputs.put("induction.angle", 0d);
        var aligned = InductionExperiment.model(inputs);
        inputs.put("induction.angle", 90d);
        var across = InductionExperiment.model(inputs);
        inputs.put("induction.angle", 0d);
        inputs.put("induction.speed", -aligned.speed());
        var back = InductionExperiment.model(inputs);
        String answer = aligned.emf(0) == 0 ? "pilot.try" : reverse ? "pilot.yes" : "pilot.no";
        feedback.setText(Text.get(answer) + " " + Text.get("pilot.result", Text.number(aligned.initialPosition()),
                Text.number(aligned.speed()), Text.number(aligned.flux(0)*1000), Text.number(aligned.emf(0)),
                Text.number(across.flux(0)*1000), Text.number(across.emf(0)), Text.number(back.emf(0)))
                + " " + Text.get(InductionFrame.status(back, 0)));
    }

    private void launch() {
        if (viewer != null) return;
        open.setDisable(true);
        status.setText(Text.get("pilot.wait"));
        viewer = new InductionViewer(e -> edit.test(e.parameter(), e.value()), this::changed);
        publish();
        var labels = new StringBuilder("L\t1");
        for (String key : "title home front axis drag locked ok rejected angle field normal cue closed openLoop".split(" "))
            labels.append('\t').append(key).append('=').append(Text.get("pilot." + key));
        viewer.start(labels.toString());
    }

    private void changed(InductionViewer.Status state) {
        if (viewer == null) return;
        if (state == InductionViewer.Status.READY) {
            status.setText(Text.get("pilot.ready"));
            return;
        }
        viewer = null;
        open.setDisable(false);
        status.setText(state == InductionViewer.Status.CLOSED ? "" : Text.get("pilot.unavailable"));
    }

    @Override public void render(Map<String, Double> settings, double selected, boolean playing) {
        if (!settings.equals(this.settings)) feedback.setText("");
        this.settings = settings;
        this.selected = selected;
        this.playing = playing;
        if (viewer != null) publish();
    }

    private void publish() {
        viewer.publish(InductionFrame.sample(++sequence, InductionExperiment.model(settings), selected,
                settings.get("motion.duration"), playing));
    }

    @Override public void close() {
        if (viewer != null) viewer.close();
        viewer = null;
    }
}
