# ShuffleSet

A terminal based Java program that takes a CSV file of setlist data as input and optimizes the setlist for optimal song transitions.

## Video Walkthrough

Watch on YouTube: https://youtu.be/m8fh8uCQ00A

## The Problem

I got into DJ'ing  and mixing music near the start of my senior year, and I thought blending tracks was just a skill gap because of my beginner status. Even though I rapidly improved, choosing the perfect order for my set list was still a struggle because I had to juggle BPM, key, and energy for every neighboring pair all at once. This struggle is the problem that I am trying to solve for myself and other fellow DJ's.

## How It Works

- Creates a terminal based prompt asking user to input a CSV file of setlist information including BPM, Key, and energy levels.
- The program parses this CSV and uses Camelot Key Logic to create a key compatibility score for each pair.
- BPM, key compatability, and energy levels are used to give each pair of songs a transition score.
- The transition scores between songs are maximized to provide a setlist with the smoothest transitions.
- This optimized setlist is returned as a txt file in the terminal to the user.

![System diagram](docs/System-Diagram.png)

## MVP Scope

These are the features from the "Do" quadrant of my Eisenhower Matrix (`docs/Eisenhower-Matrix.pdf`), all part of this MVP:

- [x] Using the app through the terminal
- [x] Using a pre-made CSV through a 3rd party service (Exportify + Tunebat) with BPM, key, and energy
- [x] Returning a txt file of how the songs should be ordered (`output/<name>-setlist.txt`)
- [x] A simple, rule-based transition tip for each pair, based only on data already computed (BPM, Camelot key, energy)
- [x] Giving a summary of the set list: most used key, most used artist, average BPM and energy (with ranges), total set length and average song length, plus the transition score before vs. after

## Tech Stack

- **Language:** Java
- **External tools:** Exportify, Tunebat

## Setup

**Requires:** Java JDK 11 or newer (check with `java -version`). All libraries are already in `lib/`, so nothing else needs to be installed.

1. Clone the repo:
   ```bash
   git clone https://github.com/Arpit-Ahuja-293/ShuffleSet.git
   cd ShuffleSet
   ```
2. Compile:
   ```bash
   javac -cp "lib/*" -d out/production/ShuffleSet src/main/java/shuffleset/*.java
   ```

## Usage

1. **Make your CSV.** Export a Spotify playlist with [Exportify](https://exportify.net). Then add three columns at the end, using values from [Tunebat](https://tunebat.com):
    - `BPM`: tempo, a whole number greater than 0
    - `Camelot`: key in Camelot notation, `1A`–`12B`
    - `Energy`: 0–100

   See `data/samples/main.csv` for an example.

2. **Run:**
   ```bash
   java -cp "out/production/ShuffleSet:lib/*" shuffleset.Main
   ```
   When it asks for a filename, enter the path to your CSV, for example `data/samples/main.csv`.

3. **Read the output.** The terminal shows the new order and the score before and after. The full set list is saved to `output/<name>-setlist.txt`. It has:
    - the ordered track table
    - each transition with its score and a mixing tip
    - a summary: total score, before vs. after, average per transition, most used key and artist, average BPM and energy, and set length
    - weak spots: transitions scoring below 50
    - a fade plan for each transition: blend length in bars (or a quick cut), an EQ tip, and an effect tip

Rows with bad values (missing BPM, invalid key, energy out of range, duplicates) are skipped with a warning.

### Running tests
```bash
javac -cp "lib/*" -d out/test src/main/java/shuffleset/*.java src/test/java/shuffleset/*.java
java -jar lib/junit-platform-console-standalone-1.14.4.jar execute \
  -cp "out/test:lib/commons-csv-1.14.1.jar:lib/commons-io-2.20.0.jar:lib/commons-codec-1.19.0.jar" \
  --scan-classpath
```

## Future Plans (V2.0+)

These are the features from the "Schedule" quadrant of my Eisenhower Matrix.

- [ ] Cool GUI showing list getting reordered live
- [ ] Suggesting songs that the DJ could add
- [ ] Use voice commands to remix whenever and show the txt, as well as what song to play next
- [ ] Adding a search feature where the DJ can add songs to the CSV by putting the name of the song in and instantly re-optimizing the set list
- [x] Detailed fade instructions (timing in bars, EQ, effects)

## Author

Arpit Ahuja, https://github.com/Arpit-Ahuja-293
