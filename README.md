# Java console version

Compile and run (Java 8 or newer):
```
cd java
javac *.java
java Main
```
Tasks are saved to `tasks.dat` (Java serialization, no database). Delete that file to restore the sample tasks.
Same scheduling steps as `js/scheduler.js`: PriorityQueue ordered by TaskComparator, first free gap, deadline check, overlap check.
