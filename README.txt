PROJECT 2 - Luigi Fernandez

Environment:
- OS and version: Fedora Workstation (Fedora Linux 44)
- JDK Version: openjdk version "25.0.5.1" 2026-11-17
OpenJDK Runtime Environment (Red_Hat-25.0.5.1.2-1) (build 25.0.5.1+2)
OpenJDK 64-Bit Server VM (Red_Hat-25.0.5.1.2-1) (build 25.0.5.1+2, mixed mode, sharing)
- Current seed: 7

Build and run commands:
```
# start from project root
mkdir -p out/src
javac -d out/src src/*.java
```

Smoke test + race:
```
java -cp out/src SmokeTest
java -cp out/src RaceForced
java -cp out/src RaceRepaired
```
- the output is saved

Running the job queues:
```
java -cp out/src Main --mode cv --config config/public.txt --out results/cv/public
java -cp out/src Main --mode sem --config config/public.txt --out results/sem/public
```
- each run writes events.csv and summary.txt to its "--out" arg directory

Reproducing test evidence:

Development evidence:
- the .git history should be in this zip file, so run `git log --oneline`
- you can find my debugging of SemQueue.java there, or specifically use `git show 8c00cdc`
- mode selection fix here as well: `git show 3c511e2`


