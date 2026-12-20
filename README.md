# Lab 981

An offline desktop physics laboratory for Brazilian high-school students in Years 1–3. The first version introduces measurement and one-dimensional motion through prediction, interaction, observation, and explanation.

## Requirements

- Windows desktop (first target)
- JDK 21
- Maven 3.9 or later

Set JAVA_HOME to your JDK installation and include its bin directory on PATH. Maven downloads the JavaFX and testing dependencies on the first build. Once the dependencies are cached, the application and experiments work offline.

## Run

From the project root:

```powershell
mvn javafx:run
```

With cached dependencies:

```powershell
mvn -o javafx:run
```

## Tests

```powershell
mvn test
```

Run the desktop smoke test on a machine with a graphical desktop:

```powershell
mvn test '-Dlab981.uiSmoke=true'
```

## Experiments

The experiments are available directly from the Year 1 Foundations and motion catalog.

- **Measure the Court** — Drag two markers or enter positions from 0 to 10 m. Compare the same distance in meters, centimeters, and millimeters. Compare 0.1 m and 0.01 m ruler readings, their half-tick uncertainties, order of magnitude, and time in seconds, milliseconds, and minutes. Check a conversion prediction and reset the interval.
- **Walk the Court** — Set a starting position between −10 and +10 m and add signed moves of up to 20 m, within the track. Compare current position, cumulative distance, and signed displacement. Try traveling 6 m and returning to the start, then reset.

Numeric fields accept English decimal notation (for example, 2.5), signed values where applicable, and scientific notation (for example, 1e-6). Apply or press Enter to commit. Invalid input shows an inline message and retains the last valid measurement.

- **Race Across the Court** — Set two initial positions and constant velocities, then play or scrub the time slider. Change the observer's initial position and velocity to compare frames. Switch between position and velocity graphs. At zero duration, average speed and velocity are undefined.

- **Turn Around on the Court** — Set initial velocity, signed acceleration and duration. The defaults (6 m/s, −2 m/s², 6 s) stop at 3 s and travel 18 m with zero net displacement. Switch graphs to compare slopes and signed areas.

- **Toss a Ball Upward** — Choose Earth, Moon or Mars, height (0–100 m), and vertical velocity (−30 to +30 m/s). Zero launch velocity models a drop. Use Initial, Apex and Impact controls; the run terminates at ground level. Positive height is upward and acceleration is constant and downward. Air resistance is ignored.

- **Kick a Ball** — Set launch height, speed (0–30 m/s) and angle (−90° to +90°). The dots and dashed projection lines share the same time as the projectile. Try 0° and change speed: the time of flight stays the same for a fixed height. Earth gravity is constant; no air resistance.
- **Circle the Court** — Choose radius (0.1–20 m), signed angular velocity (±6 rad/s) and duration (0–30 s). Positive rotation is counterclockwise. Compare position, velocity and acceleration components. Zero angular velocity is stationary, with no finite period.

## Structure

- model — Pure Java measurement and motion rules, validation, and SI unit conversion. Decimal arithmetic preserves small accepted changes. Values outside finite nonzero double representability are rejected at input.
- experiments — Experiment-specific interaction and scene overlays.
- ui — Shared workbench, calibrated track, controls, formatting, and resource loading.
- LabApplication — Catalog and navigation.
- src/main/resources/com/lab981 — English resource bundle, CSS, and local image assets.

The court illustration and separately stored marker and student images were generated for this project. Measurements use a calibrated straight track over the illustration. The visual-reference brief supplied in the kickoff document guided the artwork.

## Scope

This release includes the first two experiments in the Year 1 sequence. Later curriculum areas and Portuguese localization are planned for subsequent releases.
