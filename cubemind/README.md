# CubeMind

Rubik's Cube engine + BFS / DFS / IDDFS / IDA* solvers in Java 21, a Spring Boot REST API,
MySQL persistence, and a plain HTML/CSS/JavaScript front end (no frameworks, no build step).

## Folder structure

```
cubemind\
  pom.xml
  src\main\java\com\cubemind\
    engine\    Moves, Cube, Cubies, Scrambler        <- cube engine (pure Java, no Spring)
    solver\    Bfs/Dfs/Iddfs/IdaStar solvers, CornerPdb (IDA* heuristic)
    domain\    JPA entities + repositories (SolveSession, BenchmarkRun)
    service\   business logic
    web\       REST controllers
  src\main\resources\application.properties
  src\main\resources\static\    index.html, css\, js\  (served by Spring Boot at /)
  src\test\java\com\cubemind\   CubeEngineTest, SolverTest
```

## 1. Install prerequisites (Windows, PowerShell)

```powershell
winget install EclipseAdoptium.Temurin.21.JDK
winget install Oracle.MySQL
```
Maven: download the binary zip from https://maven.apache.org/download.cgi, extract it
(e.g. `C:\tools\apache-maven-3.9.9`) and add its `bin` folder to PATH (or `choco install maven`).
Open a NEW terminal and verify:

```powershell
java -version      # must say 21
mvn -v
mysql --version
```
If `mysql` is not found, add `C:\Program Files\MySQL\MySQL Server 8.x\bin` to PATH, and make sure the
MySQL service is running (`Get-Service MySQL*`).

## 2. Create the database

```powershell
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS cubemind CHARACTER SET utf8mb4;"
```
Tables (`solve_session`, `benchmark_run`) are created automatically by Hibernate on first start.

## 3. Run the tests (no database needed)

```powershell
cd C:\path\to\cubemind
mvn test
```
The first run builds the IDA* corner table (about 10-60 s) and caches it in `data\corner-pdb.bin` (44 MB).

## 4. Start the application

PowerShell:
```powershell
$env:CUBEMIND_DB_USER = "root"
$env:CUBEMIND_DB_PASSWORD = "your-mysql-password"
mvn spring-boot:run
```
cmd.exe:
```cmd
set CUBEMIND_DB_USER=root
set CUBEMIND_DB_PASSWORD=your-mysql-password
mvn spring-boot:run
```
Open http://localhost:8080

Or build a jar (give BFS more memory if you raise its limits):
```powershell
mvn -q package
java -Xmx2g -jar target\cubemind-1.0.0.jar
```

## REST API (JSON)

| Method | Path | Body | Purpose |
|---|---|---|---|
| GET | /api/cube/solved | | solved state |
| POST | /api/cube/apply | `{"state":"...54 chars...","moves":"R U R'"}` | apply moves |
| POST | /api/cube/scramble | `{"length":8,"seed":123}` | random scramble from solved |
| POST | /api/solve | `{"state":"...","scramble":"R U","solver":"IDA_STAR","maxDepth":12,"timeoutMs":20000}` | solve + save session |
| GET | /api/sessions | | last 50 solve sessions |
| POST | /api/benchmarks | `{"solvers":["BFS","IDA_STAR"],"depth":5,"count":5,"timeoutMs":10000,"seed":1}` | run + save benchmark |
| GET | /api/benchmarks | | last 500 benchmark runs |
| GET | /api/status | | `{"pdbReady":true}` |

State string = 54 letters, faces in order U R F D L B, each face row by row as seen from outside.
Solved: `UUUUUUUUURRRRRRRRRFFFFFFFFFDDDDDDDDDLLLLLLLLLBBBBBBBBB`.

## Solver notes (honest limits)

All four search the full 18-move (half-turn metric) cube; nothing is mocked.

* **BFS**: optimal, stores every visited state (capped at 3 million). Practical to about 5-6 moves.
* **DFS**: depth-bounded, returns the first solution found, not necessarily shortest. Weakest.
* **IDDFS**: optimal, tiny memory, no heuristic. Practical to about 7 moves.
* **IDA\***: optimal; heuristic = exact corner-only distance from a 88,179,840-state pattern database.
  Handles scrambles around 10-12 moves in seconds. Random full-depth (20+ move) scrambles are beyond it.

A solver that hits its limit reports TIMEOUT / DEPTH_LIMIT / STATE_LIMIT and is stored that way.
