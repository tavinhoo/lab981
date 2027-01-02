# Induction · Windows x64 pilot

Open **Move the Magnet → Open 3D view** (PT-BR **Mova o ímã → Abrir vista 3D**). Keep the 2D chart beside it. Close the player to return to a single window. The usual Windows beta and the default Maven build still support the entire 2D lesson.

## Run from source

Use PowerShell 7.2+, a Windows x64 JDK 21 and Maven. Get the [Godot 4.5.1 stable standard Windows editor and matching export templates](https://godotengine.org/download/archive/4.5.1-stable/). Check the downloads against the release checksums. Extract the editor ZIP into `target/godot-tools/editor`. From the TPZ (ZIP format) extract `templates/version.txt` and `templates/windows_release_x86_64.exe` directly into `target/godot-tools`. Keep the editor and template at the same version. No global template install is needed.

```powershell
./packaging/windows/export-induction.ps1
mvn javafx:run
```

The script checks the scene script, writes the [Godot and third-party notices](https://docs.godotengine.org/en/stable/about/complying_with_licenses.html), exports the pack and pairs it with the standard x64 release runner. The [Windows export](https://docs.godotengine.org/en/stable/tutorials/export/exporting_for_windows.html) uses Compatibility / OpenGL 3.3, procedural meshes and a 900 × 600 canvas. The editor is a build tool. For offline use distribute the whole app image or installer. In a Maven checkout keep the three files together in `target/induction-3d`. The Java property `lab981.inductionViewer` can select another trusted executable.

## Optional package

Use the [beta build prerequisites](windows-beta.md) and the editor/template layout above. Build after committing the sources. The script archives HEAD and stages only the release player, pack and notices alongside the application. The pilot uses its own product name, upgrade ID and output directory.

```powershell
./packaging/windows/build.ps1 -Induction3D
Get-FileHash target/windows-induction/*.msi
```

On a clean Windows x64 test account, verify the supplied digest and install the unsigned pilot. Start **Lab 981 Induction** from Start while offline. Use the checks below with Java, Maven and Godot absent from PATH. Check that leaving the bench stops the companion, then uninstall via Windows Settings. The standard beta command and workflow omit the player.

## Lesson and checks

1. Reset. At rest on the timeline (paused at 0 s), drag the magnet along the track and release. The hint previews x₀. Verify the field in JavaFX. Try beyond ±1 m, then check that the last valid value survives. Edit the angle with the spin box or the 0°/90° buttons. JavaFX fields support keyboard entry.
2. Keep x₀ = −0.4 m, v = +0.2 m/s and the other defaults. At 0° the flux per turn is 0.556075 mWb and emf is −0.071178 V. At 90° both vanish. B lies in the coil plane. Return to 0° and predict the effect of reversing velocity in the expandable comparison. At −0.2 m/s emf is +0.071178 V. At zero speed emf vanishes. The setup holds the angle fixed throughout each run.
3. Restore defaults. Play, pause and seek to 3 s, 1 s and 3 s again. Compare the graph cursor, current sense, position and readings. Opening the loop leaves emf available with zero current. Reset and reopen. Try orbiting, scrolling, resetting the camera and looking from +n. Camera actions must leave time and readings untouched.
4. Close the player, reopen it and navigate to the catalog. Also try a missing executable and terminating the player. Check the localized fallback and 2D controls in both languages.

Gold denotes the schematic axial field, cyan the positive coil normal, and mint the current viewed from that normal. The current arrow disappears for an open loop or effectively zero current. The winding count is illustrative (up to nine rings). The coil can intersect the magnet at some angles. This is a spatial diagram of an idealized field, with no collision mechanics or rotational emf. The ruler rescales to the run extent.

## Evidence

Default configuration at **3 s**. The graph cursor, magnet center at +0.2 m, positive current and readings agree to the display precision of the 2D tiles.

| 2D and flux cursor | 3D and current direction |
| --- | --- |
| [![2D at 3 seconds](visual-evidence/induction/diagram.png)](visual-evidence/induction/diagram.png) | [![3D at 3 seconds](visual-evidence/induction/bench.png)](visual-evidence/induction/bench.png) |

| Looking from the positive normal at 3 s | Fixed 90° at the initial position |
| --- | --- |
| [![Positive current](visual-evidence/induction/normal.png)](visual-evidence/induction/normal.png) | [![Zero flux and emf](visual-evidence/induction/across.png)](visual-evidence/induction/across.png) |

## Reproduce the desktop checks

```powershell
mvn verify
$env:LAB981_LOCALE = 'pt-BR'
mvn verify '-Dlab981.uiSmoke=true' '-Dlab981.pilot=true' '-Dlab981.capture=true'
./packaging/windows/export-induction.ps1 -Probe
$viewer = (Resolve-Path target/induction-results/Lab981Induction.exe).Path
$env:LAB981_LOCALE = 'en-US'
mvn verify '-Dlab981.uiSmoke=true' '-Dlab981.pilot=true' "-Dlab981.inductionViewer=$viewer"
```

Use a graphical session. The optional smoke deliberately tries a missing path and kills its own child to exercise recovery. Expect two viewer I/O diagnostics. The probe injects a test driver into a target-only copy. It sends a rejected 1.2 m edit, changes the angle to 90° and back, orbits, samples frame intervals and captures the viewport. Inspect the first process log in `target/induction-results/*-data.txt` and the PNGs there. The reopened player logs a second session. JavaFX captures go to `target/visual-evidence`. The probe is excluded from the MSI.

## Local protocol v1

Java starts one child with a random per-launch environment token and ephemeral 127.0.0.1 TCP port after `--`. LF ends each UTF-8 frame. Fields use tabs, numbers use a decimal point, booleans use 1/0. There is no external endpoint. A new connection starts a fresh sequence namespace.

- Player → Java **HELLO 1 token** within 15 s. Java replies **L 1 key=value …** with localized labels.
- Java → player **S 1 sequence t_s x_m angle_deg closed flux_Wb emf_V current_A sense editable extent_m speed_m/s area_m² turns peak_T result localized-position-line localized-values-line localized-status**. The current sense is −1, 0 or +1. Each sample is complete. The 2D bench and the player use the same Java model and current threshold.
- Player → Java **A 1 sequence** after applying the sample. One sample in flight, latest pending sample wins, at most 30 sends/s and a one-second idle heartbeat. A ten-second missing acknowledgement ends the session. The first acknowledgement enables the connected status.
- Player → Java **E 1 sequence position|angle value**. The worker validates the envelope and the FX thread checks the latest sequence, paused start, allowed parameter and bounds. An accepted edit uses the same workbench update as a numeric input. The next sample carries **ok**, **rejected** or **-**. The renderer never advances simulation time.
- A worker owns process and socket I/O. Detaching the bench closes the connection. The player exits on disconnect, with forced cleanup after a grace period. A missing or failed player leaves the JavaFX bench available for retry.

## Evaluation

Windows x64, AMD Ryzen 5 7600X 6-Core Processor, AMD Radeon RX 7700 XT, 32 GB RAM, JDK 21, Godot 4.5.1. Short development runs with the graphical smoke suite:

| Observation | Result |
| --- | --- |
| Open button to first acknowledged sample, polled every 100 ms | 3.8 s with the English probe, 5.9 s using the packaged player in PT-BR |
| Working set after opening 2D, then sampled combined peak | 591 MiB JavaFX alone, 939 MiB JavaFX + player. Sampled roughly every 85 ms during the PT-BR probe, including startup and capture. |
| Godot process frame intervals, median / p95 | 16 / 29 ms during scripted orbit (41 intervals), 16 / 29 ms during Java playback (55 intervals) |
| Offline companion files | 96,725,504 B executable + 16,104 B pack + 84,160 B notices |
| Installer | 87,885,686 B pilot, 53,945,450 B existing 2D beta artifact. Approximately 32.4 MiB additional compressed payload. |

The measurements describe the incremental cost of opening a second window on this machine. Working sets can double-count shared pages. The probe measures render-loop intervals, while Java publishes at most 30 samples per second. The runs cannot rank 3D engines.

The +normal view removes the ambiguity of a nearly edge-on loop. Switching back to the oblique view shows why the normal and field become perpendicular. At 90° the arrow disappears while the readings explain why. This is a design assessment. Classroom comprehension, integrated graphics, physical mouse dragging, long sessions and install/uninstall on a clean PC still need testing. The extra process, startup time, graphics driver requirement, second window and installer size favor keeping this opt-in until those checks are complete.
