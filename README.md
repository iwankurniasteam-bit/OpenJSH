# OpenJSH
a Java-based alternative shell for Windows, macOS, and Linux. Java 17 is required. Not newer nor older

OpenJSH is a lightweight bash-like shell for macOS, Windows, and Linux (all distros). This java 17-based shell runs perfectly alongside bash/zsh as an operating environment.

Like Windows 1.0-3.1, it's a seperate app/jar. not a bash replacement.

This is a project  that is in early access. so don’t expect much from me.

* this project is just for hobbies, not gonna be planning to become a giant like linux or bash. This project is made by me on my free time so don't mind if there is so much bugs

* DISCLAIMER!!!!! The jarfile included in the repository is a really early build from 20th September 2026, so it's not going to have the newest version and newest feature unless you compile it from source

# Recommended Requirements
 Windows 10 or macOS 10.14 or Linux Kernel 5.10,
 256 GiB free storage,
 8192 MiB RAM or more,
 Intel Core i5-5350U or AMD Ryzen 3 3300X.
 NVIDIA GeForce GTX 680,

# Manual

To first compile OpenJSH from source, apply this command on Powershell/bash/macOS Terminal

```bash
javac -encoding UTF-8 --release 17 Main.java
```
Then, you want to turn Main.java file to an executable jarfile

```bash
jar cfe OpenJSH.jar Main Main*.class
```
To execute the jarfile itself, run

```bash
java -jar OpenJSH.jar
```
Note: execute these where the .java file resides

# Changelogs
 * v0.1.4, Added ls, cd, and cd to ~
 * v0.1.5, Added cat, pwd and Python support (you'd need to install python first)
 * v0.1.6, Added version check commands and java runtime check commands
 * v0.1.7, Removed version check commands and java runtime check commands
 * v0.2.0, Added the command 'fixplz' it fixes the previous typo in the previous line and adds sudo if it requires root

# Upcoming
* v0.2.1(currently in beta) Adding the command 'Ultrafetch' to fetch your hardware and systems
* v0.2.2 (currently an idea/prototype) Adding piping in OpenJSH
