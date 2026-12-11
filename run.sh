#!/bin/sh
# Works with any JDK that includes JavaFX (Liberica JDK "Full", Azul Zulu FX).
javac src/*.java -d out && java -cp out MainApp
