Contributors:
Justin Salinas
Amir Ismail
Noah Kim
Tara Perez
Zane Smith


Tasks in Hand is an android app developed to make an attempt at "gamifying" the general busywork day to day that people have to do. We attempted to make it functional yet give a few small dopamine hits for doing the various tasks users would put in. We attempted to give task lengths and priority levels for any variety of todo's that people would input.


Setting up & running the app

1. Install the Android plugin

File → Settings (Ctrl+Alt+S) → Plugins
Marketplace tab → search Android → Install → Restart IDE
2. Open the project & install the Android SDK

File → Open → select the project folder → let Gradle sync
If it warns "Android SDK not found": Tools → Android → SDK Manager → SDK Platforms tab → check Android 14 (API 34) → Apply to download. This auto-creates your local.properties with your SDK path.
3. Set the Gradle JDK to 17 (avoids a jlink build error)

File → Settings → Build, Execution, Deployment → Build Tools → Gradle
Gradle JDK dropdown → pick Temurin/Adoptium 17 (or "Download JDK" → Temurin 17) → OK
4. Create a phone emulator

Tools → Device Manager (right-side panel)
+ / Create Device → pick Pixel 6 → Next
Choose system image API 34 ("UpsideDownCake") → Download (one-time) → Next → Finish
5. Run it

Pick your emulator in the device dropdown at the top → press the green ▶ Run
First boot takes a minute; the app installs and launches automatically.