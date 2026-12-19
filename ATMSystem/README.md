# ATM Management System (initial version)
Java 11+ / Swing / CSV files. Packages: atm.model, atm.service, atm.repository, atm.gui, atm.util.

## Run in NetBeans
New Project > Java with Ant > Java Application (untick "Create Main Class"), then copy the `src/atm` folder
into the project's `src`, set main class to `atm.Main`, and Run. The `data/` folder is created next to the project.

## Run from terminal
    javac -d out $(find src -name '*.java')
    java -cp out atm.Main

## Tests
    javac -cp out -d out test/SmokeTest.java && java -cp out SmokeTest
