# QuizArena - Online Multiplayer Quiz Competition System (Java Swing GUI, demo mode)

A complete, runnable Java Swing desktop application with two interfaces that share one
simulated quiz:

* **Participant client** - Login/Join, Waiting Room, Active Quiz, Final Result, Full Leaderboard
* **Admin / server dashboard** - Overview, Quiz Management, Participants, Quiz Control, Leaderboard, Results

No external libraries, images or fonts are required: logo, icons and styling are drawn with Java2D.

## Requirements
* **JDK 11 or newer** (tested with JDK 21). A JRE alone cannot compile; install a JDK
  (e.g. Eclipse Temurin from https://adoptium.net).
* Nothing else. No Maven/Gradle and no dependencies.

## Run (command line)
```bash
# macOS / Linux
./run.sh            # Admin dashboard + participant client together
./run.sh admin      # Admin only
./run.sh client     # Participant only

# Windows
run.bat
```
Or by hand:
```bash
mkdir out
javac --release 11 -encoding UTF-8 -d out $(find src -name "*.java")   # Windows: see run.bat
java -cp out Main
```
Build a single runnable jar: `./build.sh` then `java -jar dist/QuizArena.jar`.

## Run (IDE)
* **IntelliJ IDEA**: File > Open the `QuizArena` folder, mark `src` as *Sources Root*
  (right-click > Mark Directory as), open `src/Main.java` and press Run.
* **VS Code**: install the *Extension Pack for Java*, open the `QuizArena` folder, open
  `src/Main.java` and click *Run*.

## Demo walkthrough
* Access code: **`QUIZ123`**; participant name: any (2-24 characters).
1. In the participant window enter a name + `QUIZ123`, press **Join Quiz** -> Waiting Room.
2. In the Admin window go to **Quiz Control** and press **Start Quiz** (or use the
   *Demo: simulate Admin start* button in the Waiting Room).
3. Answer the questions: select an option, **Submit Answer**, **Next Question**.
   Timer expiry or **Finish Quiz** (Admin) ends the quiz for everybody.
4. See your result, rank, leaderboard preview, and the full leaderboard.
5. In Admin check Participants, Leaderboard and Results; add/edit/delete questions in
   **Quiz Management**; **Reset Demo** in Quiz Control starts over.
Other things to try: wrong code / empty fields, stopping the server (Overview) to see the
connection-lost states, shortening the duration in Quiz Management (1 minute) to see time expiry.

## Simulated vs real
| Real (implemented) | Simulated (demo) |
|---|---|
| All Swing screens, navigation, dialogs, validation | **No TCP networking.** Both windows run in one JVM sharing `DemoQuizService` |
| Question CRUD, access-code generation, timer, scoring, ranking, results statistics | 9 demo participants answer automatically while the quiz runs; one disconnects mid-quiz |
| Correct answers are only held by the service; the participant API (`getQuestionForParticipant`) never exposes them | Join "latency" (0.9 s) is a fake delay; the server port 5000 is only a label |
| Scores are calculated by the service, never by the client UI | Sample participants, questions and scores |

## Architecture
```
src/
  Main.java                 launcher
  common/   AppTheme, AppConstants, DemoData      centralised colors/fonts/spacing, sample data
  model/    Question, Player, PlayerResult
  service/  QuizService (interface), DemoQuizService (simulation)
  client/   ClientApplication, LoginFrame, WaitingRoomFrame, QuizFrame, ResultFrame, LeaderboardPanel
  admin/    AdminDashboard, OverviewPanel, QuizManagementPanel, ParticipantsPanel,
            QuizControlPanel, AdminLeaderboardPanel, ResultsPanel
  components/ Sidebar, HeaderPanel, StatCard, StyledButton, StatusBadge, CardPanel,
            StyledTextField, StyledPasswordField, ToastBar, NavIcon, LogoPanel
```
The GUI only talks to the `QuizService` interface. To add real networking, implement
`QuizService` over TCP sockets (client side: send join/answer messages and update listeners
when the server pushes state; server side: keep the quiz logic) and construct it in `Main`
instead of `DemoQuizService`. No screen needs to change. All service calls and listener
callbacks are expected on the Swing Event Dispatch Thread - marshal socket events with
`SwingUtilities.invokeLater`.

## Can it be hosted online?
**No - this is a desktop application and must be installed/run locally.** Users need a Java
runtime (or a packaged installer). **GitHub Pages cannot run a Java Swing application**; it only
serves static web files. What GitHub *can* do:
* host the source code (public repository),
* build `QuizArena.jar` automatically (`.github/workflows/build.yml`) and publish it under
  *Releases* so teammates download and run `java -jar QuizArena.jar`,
* optionally create native installers (Windows `.exe/.msi`, macOS `.dmg`, Linux `.deb`) with the
  JDK's `jpackage` tool.
A real multiplayer deployment would run the server application on a reachable machine and let
participants run the client on their own computers; that needs the TCP layer, which is future work.

## Publish to GitHub
```bash
git init && git add . && git commit -m "QuizArena Swing GUI"
git branch -M main
git remote add origin https://github.com/<you>/QuizArena.git
git push -u origin main
```
