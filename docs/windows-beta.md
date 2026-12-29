# Windows x64 beta pilot

The installer is for one Windows account. It places **Lab 981** in the user's local application folder and creates a Start menu shortcut. The app uses packaged Java, JavaFX and local resources. No JDK or Maven setup is required for students. The pilot is **unsigned**. Use only files supplied through a trusted project channel and follow school installation policy.

## Verify the download

Extract the workflow artifact first. In PowerShell, in the folder containing the two files:

```powershell
$file = 'Lab-981-0.1.0-beta.1-windows-x64.msi'
$actual = (Get-FileHash -LiteralPath $file -Algorithm SHA256).Hash
if ((Get-Content -Raw "$file.sha256").TrimEnd() -ne "$actual  $file") {
    throw 'Checksum or filename mismatch. Stop installation.'
}
Get-Item $file | Select-Object Name,Length
Get-AuthenticodeSignature $file | Select-Object Status
```

The checksum detects a mismatched or damaged transfer. It does not authenticate an unsigned publisher. Confirm the digest with the maintainer independently. Each build generates its own digest because MSI metadata can vary.

## Build on Windows

Use a Windows x64 desktop, PowerShell 7.2+, Git, Maven 3.9+, and an x64 JDK 21 including `jpackage` and `jmods`. Set `JAVA_HOME` to that JDK. The first build needs network access for Maven, the [OpenJFX JMODs](https://gluonhq.com/products/javafx/) and [WiX binaries](https://github.com/wixtoolset/wix3/releases/tag/wix3141rtm). The script checks the SHA-256 of both ZIPs before extraction. It adds WiX to the process path temporarily. No global WiX installation is needed.

From the repository root, on the commit to test:

```powershell
git rev-parse HEAD
mvn -v
./packaging/windows/build.ps1 -UiSmoke
```

The script builds an isolated archive of the committed Maven sources, POM and MIT license. Commit source changes before testing. The optional `-UiSmoke` enables the Maven JavaFX regression (`mvn verify '-Dlab981.uiSmoke=true'`). Without that switch, Maven verification skips the opt-in desktop suite. Both modes require a graphical Windows session to validate the packaged launcher.

The [JDK 21 jpackage process](https://docs.oracle.com/en/java/javase/21/jpackage/packaging-overview.html) builds an app image before the MSI. Maven's JavaFX entry point remains `com.lab981.LabApplication`. Only the application JAR and MIT license enter the input folder. JavaFX controls, graphics, base and native Windows DLLs are linked into the private Java runtime with locale data. See `app/LICENSE.txt` for Lab 981 and `runtime/legal/` for module licenses, exceptions and third-party notices. The launcher and MSI use a multi-resolution ICO derived from the approved `src/main/resources/com/lab981/branding/lab-981-icon.png`.

The image test starts `Lab 981.exe` outside the checkout with Java and Maven removed from the child search path. It requires a responsive window and checks that the process loaded the bundled JVM and JavaFX Glass DLL. Only then does jpackage build the per-user MSI. The numeric product version is `0.1.0`; the proposed external pilot label is `v0.1.0-beta.1`. Keep the upgrade UUID stable and advance the numeric version for future upgrades. Uninstall this build before testing another MSI with the same version.

**Build output:** `target/windows-beta/Lab-981-0.1.0-beta.1-windows-x64.msi` and its `.msi.sha256` sidecar. The size and digest appear in the build log. The GUID-named workspace contains the app image, test reports and intermediate files. Distribute only the two files at the output root.

On a disposable test profile without Lab 981 installed, the following command checks the digest, silently installs the MSI, verifies the per-user shortcut target, starts the installed executable and uninstalls it in a finally block. It writes verbose MSI logs alongside the input. Use only a locally built or trusted MSI.

```powershell
./packaging/windows/test-msi.ps1 -Msi (Get-Item target/windows-beta/*.msi).FullName
```

## Manual GitHub Actions build

Once the workflow is on the default branch, go to [Actions → Windows beta](https://github.com/tavinhoo/lab981/actions/workflows/windows-beta.yml), select **Run workflow**, choose the reviewed ref, and run. The Windows Server 2022 x64 job sets up Temurin 21, runs the build with the desktop regression and tests the installer lifecycle. Download **Lab-981-0.1.0-beta.1-windows-x64** from the successful run's **Artifacts** section within 14 days. The workflow has read-only repository access. It neither signs nor publishes a release or a tag.

## Pilot checks and remaining validation

Local validation used Windows 11 x64, PowerShell 7, Temurin 21.0.13.1+2, Maven 3.9.11, JavaFX 21.0.5 and WiX 3.14.1. Maven verification with the UI smoke test passed all 60 tests. The app image and installed executable opened successfully. The local MSI was 53,945,450 bytes. Installation and removal returned 0. The Start menu shortcut opened the installed app; the catalog exposed 37 activities. The installed UI was checked in Portuguese and English, including photoelectric frequency controls, and language and trajectory choices persisted across a restart. Existing development tools were installed on this computer. Network isolation and a developer-tool-free machine remain pending. JDK warnings about native access, deprecated APIs and JavaFX classpath loading appeared during the Maven test run.

### Clean, offline acceptance run

1. Start a fresh Windows 11 x64 VM with a standard student account, no JDK, JavaFX SDK, Maven or checkout. Confirm `where.exe java`, `where.exe javac` and `where.exe mvn` find nothing. Copy the MSI and matching digest to Downloads, verify them as above, then disconnect the VM network adapter.
2. Double-click the MSI as that student. Record any SmartScreen or policy restriction. Check **Start → Lab 981 → Lab 981** and confirm the shortcut points to `%LOCALAPPDATA%\Lab 981\Lab 981.exe`. Launch from Start and check the icon, catalog banner, Portuguese labels and local illustrations.
3. In each module open one activity, return to the catalog and continue: **Meça a quadra**, **Empurre um carrinho**, **Misture a água**, **Mova as cargas**, **Efeito fotoelétrico**. For the 2 eV target, try 362.7 THz and raise irradiance: expect no emission. At 725.4 THz, increase irradiance from 2 to 4 W/m²: expect roughly double the rate at about 1 eV maximum kinetic energy. Use a decimal comma in Portuguese.
4. Switch to **English** in the catalog, revisit Photoelectric Effect with a decimal point, and select **Static** path in an animated bench. Close and reopen from Start. Confirm the saved language and trajectory. Preferences are stored under `%USERPROFILE%\.lab981`.
5. With networking still disabled, close the app and uninstall through **Settings → Apps → Installed apps**. Check removal of the shortcut and launcher and retention of user preferences. Record the OS build, account permissions, digest, observed behavior and any warnings in the PR before approving distribution.
