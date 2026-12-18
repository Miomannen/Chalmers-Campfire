# studentCommunicationApp

A Java game built with [raylib](https://www.raylib.com/) (through [jaylib](https://github.com/electronstudio/jaylib)), structured with the Model-View-Controller (MVC) pattern.

## Requirements

A JDK, version 25 or later. You don't need to install Maven: the included Maven wrapper (`mvnw`) downloads the right version the first time you run it.

On Windows, use `mvnw.cmd` instead of `./mvnw` in the commands below.

## Running

Run directly via Maven (recompiles only changed files):
```
./mvnw compile exec:java
```
Make sure you are in ```Chalmers-Campfire\app```


Build and run a jar file that includes all dependencies:
```
./mvnw package
java -jar target/studentcommunicationapp.jar
```

## Building an installer

Each script builds an installer that bundles its own Java runtime, so whoever installs Campfire doesn't need Java. The installer ends up in `dist/`. An installer only works on the operating system it was built on, so build it on the same kind of computer as the people who will install it.

| System | Command | Result | Extra requirement |
|---|---|---|---|
| Windows | `package-windows.bat` (or double-click it) | `dist\Campfire-1.0.0.exe`, adds Start menu and desktop shortcuts | WiX Toolset 3: `winget install WiXToolset.WiXToolset`, then open a new terminal |
| macOS | `./package-macos.sh` | `dist/Campfire-1.0.0.dmg`: open it and drag Campfire to Applications | none |
| Fedora | `./package-linux.sh` | `dist/campfire-1.0.0-1.x86_64.rpm`: install with `sudo dnf install ./dist/campfire-*.rpm` | `sudo dnf install java-25-openjdk-jmods rpm-build` |

All of them also need JDK 25 with `jpackage` on the `PATH`. If you can't install the extra requirement, pass `app-image` to the script for a version that runs without installing: `dist\Campfire\Campfire.exe` on Windows, `dist/Campfire.app` on macOS, `dist/Campfire/bin/Campfire` on Linux.

The installers take their version from `<version>` in `pom.xml`, which must be three numbers such as `1.2.0`. An installed Campfire doesn't update itself. To give people a new version, raise `<version>`, build the installer again and have them install it: it replaces the old version. With the same version number, the Windows and Fedora installers refuse to replace what is installed.

The logo is drawn in `packaging/campfire.svg`. After changing it, run `packaging/make-icons.sh` (needs ImageMagick and Python with Pillow) to update the icons of the installers and the app window, and commit the results.

The installers aren't signed. On Windows, SmartScreen may warn about an installer downloaded from the internet: choose **More info → Run anyway**. On macOS, a downloaded app is blocked the first time: open **System Settings → Privacy & Security** and choose **Open Anyway**. Neither happens when you build the installer on your own computer. A Mac installer runs only on Macs with the same processor type (Apple Silicon or Intel) as the Mac it was built on.

## Testing and formatting

Run the tests:
```
./mvnw test
```

Every Maven build first formats all Java files with [google-java-format](https://github.com/google/google-java-format), so you don't need to format them yourself. If your editor shows a file as changed on disk after a build, reload it.

## Project structure

```
src/main/java/cse/chalmers/grou05/studentcommunicationapp/
├── Main.java
├── model/
├── view/
└── controller/
src/test/java/cse/chalmers/grou05/studentcommunicationapp/
└── model/
```

`Main.java` creates the window, wires up the model, view and controller, and runs the game loop. The other packages are described in [MVC rules](#mvc-rules). Put new classes in the package of the part they belong to, and their tests in the matching package under `src/test`.

## MVC rules

Each frame, `Main` calls `model.update(dt)` to advance the game, `view.update()` to draw the model, and `controller.update()` to read input and set the velocity for the next frame.

- **Model** holds the game state and the rules for how it changes. It must not use raylib, so it can be tested without opening a window.
- **View** draws the model. It reads from the model but never changes it, and never reads input.
- **Controller** reads raw keyboard input and decides how to change the model. It never draws and does not depend on the view.

```
 keyboard ──► Controller ──changes──► Model
                                      │
               View ◄───── reads ─────┘
```

## NixOS

The included `flake.nix` provides the JDK, Maven, and the graphics libraries that raylib loads at runtime. With [direnv](https://direnv.net/) and nix-direnv, the `.envrc` loads it automatically; otherwise run `nix develop`.
