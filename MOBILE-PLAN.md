# Making patience mobile-friendly: plan and what to take from riskfx

Written in the riskfx session (2026-12-11) so that a new session in this repo can take over. Nothing in this repo has been changed yet.
The reference project is **riskfx**, which was made mobile-friendly in the same way: `~/git/riskfx` locally, `github.com/hallvard/riskfx`
(JavaFX Risk game with an AI; Quarkus on the desktop, a native Android app with Gluon, and a browser version with JPro).

## 1. Goal

- Run the card games of this repo on a phone: a native Android app (Gluon, GraalVM native image), installed from a stable link, updated over the old one.
- Reuse the build structure of riskfx (modules, profiles, GitHub workflow). **No FXML**: build the screens in code.
- Explore touch interaction for card games (drag and drop alone is not enough on a small screen).

The user's preferences: lean code, a fast loop on a real phone, and "suggest before changing" when they only make an observation.
They are testing on a dev phone and an iPad (the iPad only through a browser, see JPro below).

## 2. What is in this repo today

`patience/` is a Maven project (release 14, JUnit 5.7), `old/` holds earlier non-generic versions of six games.

- `core`: `Card`, `CardKind`, `SuitKind`, `ColorKind`, `Pile`, `Patience<P extends Enum<P>>` (a game declares its categories of piles),
  `MoveCardsOperation` (with `canApply()` and `apply()`, **no undo**), rules `MoveCardsOperationRule` and `PilesOperationRule`, small predicates in `util`.
- `fx`: `PatienceApp`, `PatienceController<T, P>` (all input: mouse pressed, dragged and released on the parent of the piles),
  `PileView`, `PilesView`, `CardView`, `CardImageProvider` (150 pixel PNGs, `/images/<suit>-<face>-150.png`, placeholders and a back).
- Seven games, each a module with a `core` and an `fx` package and an FXML file: `solitaire`, `freecell`, `idiot`, `allaces`, `allonboard`,
  `twodownoneup`, `fourxfour`. Each game's controller extends `PatienceController` and says which piles can be dragged from and dropped on.
- Interaction today: press picks up the stack from the pressed card down (`startDragging(..., -1)`), drag moves it and highlights the pile
  under the pointer if a drop is legal (`updateDragStatus`), release applies the operation if it is valid.

## 3. What to copy from riskfx, and where to find it

Read these files in `~/git/riskfx`:

| What | File |
|---|---|
| Modules and the `mobile` and `web` profiles, versions | `pom.xml` |
| Plain JavaFX module with the whole UI, no Quarkus | `ui/pom.xml` |
| Native app: Gluon plugin, resources list, reflection list, signing profile, android profile | `mobile/pom.xml` |
| Starter class for the native app | `mobile/src/main/java/no/hal/risk/mobile/MobileApp.java` |
| Launcher icon | `mobile/src/android/res/mipmap-*/ic_launcher.png` (also `ui/src/main/resources/app-icon.png`) |
| Browser version with JPro (fast phone tests, no native build) | `web/pom.xml`, `web/src/main/java/no/hal/risk/web/WebApp.java` |
| Desktop launcher with Quarkus (optional for patience) | `app/` |
| The GitHub workflow | `.github/workflows/android.yml` |
| Fonts and icons that work in a native app | `ui/src/main/java/no/hal/risk/fx/Icons.java` |
| Touch: a menu centered on the press, scroll/zoom/pan viewport | `PieMenu.java`, `NumberMenuController.java`, `MapViewport.java`, `WorldView.java` (release/hold handling) |
| Settings kept between runs | `Settings.java`, `ui/src/main/resources/defaults.properties` |
| Rendering the UI to PNGs for checking without a device | `ui/src/test/java/no/hal/risk/fx/PlaySnapshot.java` |

### Module structure

`core` (rules, no JavaFX) / `ui` (JavaFX, plain, started by every launcher) / `mobile` (Gluon, profile `mobile`) / `web` (JPro, profile `web`).
Here: keep `core` and `fx` as they are, move the games' `fx` packages into modules that don't need FXML, and add `mobile` (and `web`).
`mobile` and `web` are in profiles in the parent pom, because the JPro and Gluon repositories and versions are not wanted in a normal build:

```
mvn -Pmobile -pl mobile -am install            # core and ui compiled for Java 23, JavaFX 24
mvn -Pmobile -pl mobile gluonfx:run            # on the desktop, on a JVM, to try it
mvn -Pmobile -Pandroid -pl mobile gluonfx:build gluonfx:package   # the apk, ONLY ON LINUX
mvn -Pweb -pl web -am install && mvn -Pweb -pl web jpro:run        # a browser on http://<mac>:8080, also from a phone
```

## 4. Versions and constraints that were found the hard way

- **Java 23 and JavaFX 24.0.2** for the native build (Gluon's newest GraalVM is `23+25.1-dev-2409082136`). Compile everything with release 23 in the `mobile`
  profile and pass `-Dmaven.compiler.release=23` in CI as well. This repo is at release 14, so the code must be built for 23: check that it compiles
  (an old `module`-less project with Jackson/FXML; Jackson was a problem-free tree-model use in riskfx, but here it is probably better to drop it).
- **`gluonfx-maven-plugin` 1.0.25** (Substrate 0.0.65). Plugin 1.0.26 and later pass `-H:+ForceNoROSectionRelocations`, which that GraalVM doesn't have
  ("Could not find option 'ForceNoROSectionRelocations'").
- **Android can only be built on Linux** (or WSL2): use GitHub Actions on `ubuntu-latest`. The Mac can run `gluonfx:run` on a JVM (it works with Maven 4).
  The plugin is documented for Maven <= 3.8.8, so CI uses Maven 3.8.8.
- `gluonfx:run` needs `org.openjfx:javafx-maven-plugin` (0.0.8) declared in the module, with `mainClass`.
- **Resources in a native image**: only what is listed is included. The plugin includes some extensions itself (json, css, ttf, png), so list only the rest
  (riskfx: `.*[.]weights$`, `.*defaults[.]properties$`). **A pattern must not contain a backslash** (it is written into a JSON file as it is: use `[.]` for a dot).
  Here the card images are PNG, which is probably covered, but check.
- **Reflection**: JavaFX node classes have helper classes that do `Class.forName` with a computed name, so a class Gluon doesn't register fails with
  `ClassNotFoundException` (riskfx: `javafx.scene.shape.Polyline`) and the app starts with a **black screen**. Add such a class to `<reflectionList>`.
  FXML would need reflection configuration for the controller and every `@FXML` member, which is the reason to build in code. `gluonfx:runagent` can record it.
- **Fonts and icons**: a symbol written as a character (a cog, a skip sign) is drawn with a font of the device, and a phone may have none. Use an icon font
  in the app (riskfx: Ikonli with Material Design Icons 2, see `Icons.java`) or draw shapes. Ikonli's own font loading fails in the native app, so the font file is
  read as bytes and loaded from a stream, with a file in the temp directory as the fallback.
- **A startup error is a black screen** on a phone with nowhere to read it. riskfx catches `Throwable` in `show()` and shows the stack trace in the window
  (`PlayApp.failureContent`). Do the same. Anything optional (thumbnails, extras) is created lazily and in a try/catch.
- The window should have **no fixed scene size** on a phone: `new Scene(root)` fills the screen and follows rotation.
- The home directory is the private directory of the app on Android: settings can be kept there.
- A stylesheet is a resource too; if it is missing the app only gets a plainer look.

## 5. Build and release workflow (copy `.github/workflows/android.yml`)

What it does, in order: Java 23 + Maven 3.8.8 (`s4u/setup-maven-action`, which also checks out), restore caches (`~/.m2`, `~/.gluon`, `~/.gradle`; saved at the
end even on failure), `mvn -Pmobile ... install -DskipTests`, Gluon's GraalVM (`gluonhq/setup-graalvm`, `23+25.1-dev-2409082136`, `java23`), Linux libraries
(`apt install ...`, probably not needed for Android: untested), the signing key from secrets, `gluonfx:build gluonfx:package`, the apk is uploaded as an artifact and
as the file `riskfx.apk` of the release **`latest`** (replaced each time), and a notification is sent with ntfy.sh. Triggers: `workflow_dispatch`, and a push to main that
changes the workflow file itself (the user changes the timestamp in the first line, `name: "Android, changed <time>"`, to start a build).

Per repository, the user has to set up once (the session can't add secrets):
- Keystore (the file must end in `.keystore` or `.jks`): `keytool -genkeypair -v -keystore patience.keystore -alias patience -keyalg RSA -keysize 2048 -validity 10000`.
  Without a fixed key each build is signed with a different debug key and the old app must be uninstalled first. The version code is the run number, so it rises.
- Secrets: `ANDROID_KEYSTORE_BASE64` (`base64 -i patience.keystore`), `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`, and `NTFY_TOPIC`
  (a long name nobody can guess, subscribed to in the ntfy app) for a message with the download link.
- In the repository settings, workflow permissions must allow writing (the release is created and edited by the workflow).
- New app identifier in the plugin config (e.g. `no.hal.patience`), app label, launcher icons under `mobile/src/android/res/`.
- Stable download link: `https://github.com/hallvard/patience/releases/download/latest/<name>.apk`.

## 6. Touch interaction: what riskfx learned, and ideas for cards

riskfx (a map game) found:
- Mouse events are synthesized from touch, so press/drag/release code works, but the finger hides what it touches and small targets are hard to hit.
- Selection on **release**; a short press does the default action, a **press held 350 ms** opens a menu (`WorldView.TerritoryRelease`).
- A **pie menu centered on the press** (default in the middle, the other choices as sectors) worked well (`PieMenu`); the list menu before it did not.
- **A button for an action with no target** (end attack, skip) beat a menu item; icon-only round buttons, 44 px.
- **Pinch zoom works in the native app** (not in the JPro browser version), plus a viewport that fits the content, centers it and limits panning
  (`MapViewport`). Text and line widths are kept at a constant size on screen when zooming.
- A short hint next to the current player's card instead of a long instruction text; one slim bar on top.

Ideas for card games (to be decided with the user before building):
1. Keep **drag and drop**, but draw the dragged stack above and offset from the finger, drop on the **nearest legal pile** within a generous distance, and treat a small
   movement as a tap.
2. **Tap a card to move it** to its only legal destination (foundations first); when there are several, show them in the pie menu (best in the middle).
   This needs a query "legal destinations for this stack" on top of the rule objects (`canApply()` exists).
3. **Tap, then tap**: select a stack, highlight its legal targets, tap one.
4. **Undo** and **hint** buttons: essential on a phone. `MoveCardsOperation` is not reversible now, so operations need an undo (or the game state a history).
5. A layout that follows the screen: scale the cards to the width (`PileView.cardScaling` exists), compress the vertical offset when a column gets long,
   portrait and landscape, built in code instead of the FXML positions. 150 px PNGs may look soft on a high-density phone screen: consider larger images or drawn cards.
6. One app with a **game picker** for the seven games is simpler to ship than seven apps.

## 7. Suggested order of work

1. Get the project to build and run on the desktop with Java 23 / JavaFX 24 (parent pom like riskfx's, drop or replace what is old), tests green.
2. Replace the FXML of one game (start with `solitaire`) by code, with a layout that follows the window size.
3. Add `mobile` (profile, `MobileApp`, plugin config, icons) and run it with `gluonfx:run`; add `web` (JPro) to try touch from a phone without a native build.
4. Touch interaction for that game: tap-to-move with the legal-destination query, drag improvements, undo, hint.
5. The workflow, secrets and keystore; first native build; fix resource/reflection problems (the black-screen fallback helps); then the remaining games and the picker.

## 8. Open questions for the user

- First step: modernize the build and structure, or start with touch in `solitaire` and let the structure follow? (The user's idea was to reuse riskfx's build structure.)
- One app with a game picker, or one per game?
- Is Android the only target for now? (iOS with Gluon is possible but needs Xcode and signing; the iPad is only tested through a browser.)
- Should the repo's `old/` folder be removed?
