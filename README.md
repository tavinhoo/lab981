# Lab 981

Lab 981 is an offline desktop physics laboratory for Brazilian high-school students. Modules 1 and 2 use illustrated school-court and classroom experiments to teach prediction, measurement, observation, and explanation.

## Requirements

- Windows desktop (first target)
- JDK 21
- Maven 3.9 or later

Set JAVA_HOME to your JDK installation and include its bin directory on PATH. Maven downloads JavaFX and other build dependencies on the first build. Once cached, the application and its assets work offline.

## Build and run

From the project root:

```powershell
mvn verify
mvn javafx:run
```

With cached dependencies:

```powershell
mvn -o verify
mvn -o javafx:run
```

## Tests and visual evidence

```powershell
mvn test
mvn verify '-Dlab981.uiSmoke=true'
mvn -o verify '-Dlab981.uiSmoke=true' '-Dlab981.capture=true'
```

The first command runs the model tests and skips the optional desktop smoke test. Enable the smoke test on a graphical desktop to exercise navigation, experiments, graphs, resets, playback, and the complete review. The capture flag writes JavaFX snapshots to target/visual-evidence. Review screenshots are available under docs/visual-evidence.

## Module 1 study order

| Slice | Activities | Try it |
| --- | --- | --- |
| 01 — Foundations | Measure the Court | Enter positions 1 and 3.537 m. The ideal distance is 2.537 m; compare 0.1 m and 0.01 m ruler readings and half-tick uncertainty. Set time to 2.5 s to see 2500 ms. |
| 02 — Rectilinear motion | Walk the Court; Race Across the Court | Walk +3 and −3 m for 6 m distance and zero displacement. In the race, set observer velocity to 3 m/s to see A at rest in that frame. |
| 03 — Accelerated motion | Turn Around on the Court | With 6 m/s and −2 m/s² for 6 s, stop at 3 s, return to the start, and compare the signed velocity areas. |
| 04 — Vertical motion | Toss a Ball Upward | Compare Earth, Moon and Mars. Jump to the highest point to inspect velocity and acceleration, then to impact. Set launch velocity to zero for a drop. |
| 05 — Motion in a plane | Kick a Ball; Circle the Court | For a horizontal launch, double the initial speed with height fixed and compare impact times and range. With radius 4 m and angular velocity π/2 rad/s, scrub to 1 s in circular motion. |
| 06 — Review | Kinematics Challenge | Complete eight prediction and interpretation questions. Check each answer to reveal an explanation, advance, and see the score at the end. Reset to try again. |

Open activities directly from Explore. The catalog follows prerequisite order.

## Module 2 study order — Dynamics and Mechanical Interactions

| Slice | Activities | Try it |
| --- | --- | --- |
| 01 — Forces | Push a Cart | With 10 N net force and 2 kg, acceleration is 5 m/s². Zero resultant preserves initial velocity. Purple arrows show forces on their separate bodies. |
| 02 — Friction and equilibrium | Ramp Test; Balance the Seesaw | A 5 N horizontal push on 2 kg with static coefficient 0.5 cannot start motion. Increase the push above 9.81 N. Balance loads of 2 kg at 2 m and 4 kg at 1 m. |
| 03 — Work and energy | Energy on the Ramp | With defaults, 10 N over 3 m does 30 J of work; kinetic energy equals net work plus initial kinetic energy. Compare power using another hypothetical duration. |
| 04 — Momentum | Impulse on a Cart; Collide Two Carts | 10 N for 2 s changes momentum by 20 kg·m/s. Equal carts at 2 and 0 m/s exchange velocities elastically or stick at 1 m/s. |
| 05 — Gravitation | Orbit the Earth | Compare 7000 and 14000 km from Earth's center. Gravity is quartered; the period ratio is about 2.828. Playback represents 2000 simulated seconds per real second. |
| 06 — Hydrostatics | Float or Sink | With densities 500 and 1000 kg/m³, half the object volume is submerged. Probes at 1 m depth each read 9810 Pa gauge. |
| 07 — Review | Mechanics Challenge | Answer nine questions with model-based explanations and first-attempt scoring. Reset to repeat. |

The dynamic benches retain the existing trajectory preference and analytic time sampling. The ramp uses an infinite straight incline and Coulomb friction (kinetic coefficient cannot exceed static). The collision model uses one instantaneous contact with a one-meter center separation; graph samples approximate the velocity jump between exact model states. The orbital model uses a fixed spherical Earth and circular coplanar paths; the illustrations are schematic. The lever and hydrostatic benches show immediate reference configurations rather than simulate a time history.

## Controls and conventions

- Measurement markers can be dragged or entered precisely. Each static bench has reset and challenge feedback.
- Dynamic experiments use Apply or Enter for parameter changes, Play/Pause, a time slider, a chart selector, and reset. Terminal time is included in the graph sample series. Some benches offer labeled time milestones.
- The Path / Trajeto control selects Animated (default) or Static trajectories. Animated reveals only the traversed path and chart up to the current time, while Static displays the planned trajectory. Switching keeps the selected time and playback state; the choice persists across workbenches and launches. Walk the Court starts replay at the beginning whenever the planned route is edited.
- Numeric fields accept locale-specific decimal and scientific notation, signed values where meaningful, and small finite values. Invalid text and values outside accepted ranges show inline errors and retain the last valid state. Dynamic predictions allow 0.5% relative error (with a small absolute tolerance near zero).
- SI values are used internally. The positive x direction is right. Vertical positive y is up, with ground at zero; gravity is constant and air resistance is ignored. Circular positive rotation is counterclockwise and uses an overhead view.
- Position/velocity/acceleration charts display SI units. Position slope is velocity; velocity slope is acceleration. Signed velocity area gives displacement, and signed acceleration area gives change in velocity. Average speed and velocity are undefined at zero duration. Zero angular velocity has no finite period.
- Measurement marker positions range from 0 to 10 m; walking positions range from −10 to +10 m. Uniform and accelerated initial position is limited to ±100 m, velocity to ±30 m/s, acceleration to ±10 m/s², and duration to 0–30 s. Vertical and projectile initial height is 0–100 m. Projectile launch speed is 0–30 m/s and angle −90° to +90°. Circular radius is 0.1–20 m and angular velocity is ±6 rad/s. Each bench explains its model and accepted input range.
- Scenery is decorative; calibrated axes, graph series and projections use the analytic model. Vector arrows indicate direction and live numerical readings give magnitudes. The graph range adjusts to the trajectory.

## Structure

- model — Pure Java models, validation, SI conversions, bounded graph sampling, and review progression.
- experiments — Activity-specific controls, model configuration, and explanations.
- ui — Shared workbench, scene, playback, graph, localization, and image loading.
- LabApplication — Ordered catalog and navigation.
- src/main/resources/com/lab981 — English and Brazilian Portuguese resource bundles, shared JavaFX CSS, and local illustrated assets.

The local artwork was generated for this project: school court, overhead court, science classroom, marker cones, students, balls, carts, wooden block, Earth and satellite. No network service is needed during a lesson.

## Curriculum references

Both modules use the inquiry and evidence-oriented learning approach in BNCC skill EM13CNT301 and the mechanics content coverage of the Paraná high-school physics curriculum. The sequence above is Lab 981's teaching plan.

- [BNCC — Ensino Médio](https://basenacionalcomum.mec.gov.br/images/historico/BNCC_EnsinoMedio_embaixa_site_110518.pdf#page=121)
- [Paraná state high-school curriculum](https://professor.escoladigital.pr.gov.br/sites/professores/arquivos_restritos/files/documento/2022-11/ensino_medio_curriculo_formacao_geral_basica.pdf#page=175)

Later modules will address thermal physics, waves, optics and electricity.

## Language

Brazilian Portuguese is the default, including decimal commas (2,5 and 2,5e-3). Choose **Idioma / Language** in the catalog navigation to switch immediately between Portuguese and English. The selection is saved for future launches. Return to the catalog before switching languages. To override the saved language at startup, set LAB981_LOCALE to en for English and decimal points, or pt-BR for Portuguese. Unsupported locale tags fall back to English. In PowerShell use `$env:LAB981_LOCALE = 'en'` and then `mvn javafx:run`.
