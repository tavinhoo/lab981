<p align="center">
  <img src="docs/readme/lab-981-readme-banner.webp" alt="Lab 981, a virtual physics laboratory. Diagrams of an orbit, a wave, and refraction appear next to the logo." width="100%">
</p>

# Lab 981

**A hands-on laboratory for learning physics.**

[Português (Brasil)](README.md) · [English (US)](README.en-US.md)

Lab 981 is an open-source project that helps high-school physics students test concepts through interactive experiments. It runs on desktop computers and features illustrated workbenches inspired by everyday life in Brazil.

**Make a prediction, change a variable, and see what happens.** Readings and graphs follow the experiment. You can reveal a trajectory as the object moves or display the full path.

## What you can explore

| Module | Topics |
| --- | --- |
| **1. Foundations and Kinematics** | Measurements, units, distance and displacement, uniform and accelerated motion, free fall, projectile motion, and circular motion. |
| **2. Dynamics and Mechanical Interactions** | Newton's laws, friction, equilibrium, work and energy, impulse and collisions, gravitation, pressure, and buoyancy. |
| **3. Thermal Physics, Waves, and Optics** | Temperature, calorimetry, phase changes, heat transfer, thermal expansion, gases, thermodynamics, oscillations, waves, sound, reflection, refraction, mirrors, and lenses. |
| **4. Electricity and Magnetism** | Charges, electric field, potential, series and parallel DC circuits, power, energy, magnetic fields and forces, induction, generators, and transformers. |
| **5. Modern Physics** | Photoelectric effect, atomic transitions and spectra, special relativity, and nuclear decay with half-life. |

All five modules end with an interactive review. The [experiment guide](docs/experiment-guide.md) provides the suggested study order, examples to try, and the physics conventions used in the app.

## Inside the lab

| Projectile motion | Pressure and buoyancy |
| --- | --- |
| <img src="docs/readme/projectile-en-US.png" alt="The projectile experiment shows a ball in flight and the path revealed up to its current position." width="520"> | <img src="docs/readme/buoyancy-en-US.png" alt="A partially submerged object with weight and buoyancy vectors and live pressure readings." width="520"> |

[Browse more workbench screenshots](docs/visual-evidence)

## Install for students · Windows x64

The first beta is being validated. The project team will provide pilot participants with the installer. There is no public beta download yet.

1. Obtain `Lab-981-0.1.0-beta.1-windows-x64.msi` and its matching `.msi.sha256` file. [Check the SHA-256 digest](docs/windows-beta.md#verify-the-download) before installation. The beta is **unsigned** and Windows may show an unknown publisher warning.
2. Open the MSI and follow the steps under your own Windows account. The installer includes Java and JavaFX. All five modules work offline without installing Java or Maven separately.
3. Open **Start → Lab 981 → Lab 981**. Use **Idioma / Language** in the catalog to switch languages. To remove the app, use **Settings → Apps → Installed apps → Lab 981 → Uninstall**.

## Run locally for contributors

**Requirements:** JDK 21 and Maven 3.9 or later. Windows is the first desktop target. Set `JAVA_HOME` to your JDK and add its `bin` directory to `PATH`.

Clone the [repository](https://github.com/tavinhoo/lab981) and run from the project root:

```powershell
mvn javafx:run
```

Maven downloads dependencies on the first run. Once cached, use `mvn -o javafx:run` to run the app and its illustrations offline. Brazilian Portuguese is the default language. Use **Idioma / Language** in the catalog to switch to English.

### Build the Windows beta

With PowerShell 7.2+, Windows x64 and JDK 21 configured, run `./packaging/windows/build.ps1 -UiSmoke` from the root. Find the MSI and checksum in `target/windows-beta/`. Once the workflow is available on the default branch, use **Actions → Windows beta → Run workflow** and download **Lab-981-0.1.0-beta.1-windows-x64** from the approved run. See the [packaging and validation guide](docs/windows-beta.md).

### Optional 3D induction pilot

In **Move the Magnet**, select **Open 3D view** to look along the positive coil normal and compare current direction with the chart. The [Windows x64 pilot guide](docs/induction-3d.md) includes setup, screenshots and measurements. The 2D bench also runs on its own.

## License

Lab 981 is available under the [MIT License](LICENSE).

## Contributing

Contributions are welcome, including bug fixes, translations, accessibility improvements, new experiments, and clearer explanations. To suggest an idea or report a problem, [open an issue](https://github.com/tavinhoo/lab981/issues/new). To propose a change, open a pull request with some context and steps to verify it. Include a screenshot for visual changes when possible.

```powershell
mvn test
mvn verify '-Dlab981.uiSmoke=true'
```

The second command also runs the desktop UI smoke test and requires a graphical environment. To save screenshots to `target/visual-evidence`, add `'-Dlab981.capture=true'`.

If you use Lab 981 to study, teach, or build something else, **I'd love to hear from you**. It would mean a lot to know where the project is helping. [Luiz Otávio on GitHub](https://github.com/tavinhoo)
