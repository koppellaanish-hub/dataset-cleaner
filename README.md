# Dataset Cleaner

A Java program that finds and fixes common problems in CSV files. It removes duplicate and broken rows, fills in missing values, and points out numbers that look wrong.

It's plain Java with no libraries, all in one file.

## Contents

- [What it fixes](#what-it-fixes)
- [Run it](#run-it)
- [How it works](#how-it-works)
- [Why it works this way](#why-it-works-this-way)
- [Use your own file](#use-your-own-file)
- [Inside the code](#inside-the-code)
- [Limits](#limits)
- [Ideas for later](#ideas-for-later)

## What it fixes

| Problem | What the program does |
|---|---|
| Duplicate rows | Keeps the first one and removes the rest |
| Rows with the wrong number of columns | Removes them |
| Missing numbers | Fills them with the column's median |
| Missing text | Fills it with the column's most common value |
| Numbers that look wrong | Points them out, but leaves them in |

These all count as missing: an empty value, `?`, `NA`, `N/A` and `null`.

## Run it

You need Java 11 or newer. Check with `java -version`.

```bash
git clone https://github.com/koppellaanish-hub/dataset-cleaner.git
cd dataset-cleaner
java Cleaner.java
```

It reads `messy.csv`, a small made-up sample of house data, and prints:

```text
Rows at the start: 16
Duplicates removed: 2
Broken rows removed: 0

city: filled 1 missing with Boston
sqft: 99999 looks wrong
sqft: filled 1 missing with 1700
bedrooms: filled 2 missing with 3
price: filled 1 missing with 360000

Clean rows: 14. The first few:
city,sqft,bedrooms,price
Boston,1850,3,410000
Salem,1400,2,325000
Boston,1700,3,398000
Lowell,1600,3,340000
Boston,2100,4,465000
```

In the third clean row, the size used to be `N/A` and is now `1700`.

## How it works

**1. Read the file.** Each row is split at the commas and checked against the number of columns. Extra spaces are trimmed, and every kind of missing value is turned into an empty one. Rows that were already seen are skipped.

**2. Check each column.** If every value is a number, it's treated as a number column. Otherwise, it's treated as text. Number columns are checked for values that look wrong, and then the gaps are filled.

**3. Show the result.** It prints how many clean rows are left, and the first few of them.

### Finding numbers that look wrong

The program sorts the column and finds the range that holds the middle half of the values. A number is pointed out if it's more than three times the width of that range below or above it.

For `sqft` in the sample:

| Step | Value |
|---|---|
| Middle half | 1550 to 1950 |
| Width | 400 |
| Allowed range | 350 to 3150 |
| Pointed out | 99999 |

## Why it works this way

- **Median instead of average:** one bad number can ruin an average. In the sample, the average `sqft` is about 9,269 because of the 99999, while the median is 1700, which is a normal house size.
- **Pointing out instead of deleting:** a strange number might be real, so a person should decide.
- **Handling missing values before duplicates:** two rows that are the same except for `NA` and `?` count as duplicates.

## Use your own file

1. Put your CSV file in this folder.
2. In `Cleaner.java`, change `"messy.csv"` to your file's name.
3. To see more clean rows, make `ROWS_TO_SHOW` bigger.

The first line of the file needs to be the column names.

## Inside the code

Everything is in `Cleaner.java`:

| Part | What it does |
|---|---|
| `isMissing` | Checks for empty values, `?`, `NA`, `N/A` and `null` |
| `isNumber` | Checks whether text is a number |
| `tidy` | Shows `3` instead of `3.0` |
| `mostCommon` | Finds the most common value with a `HashMap` |
| `joinRow` | Puts a row back together with commas |
| `main` | Reads the file, cleans each column and prints the result |

Duplicates are found with a `HashSet`, which can tell right away whether a row was already seen, without comparing it to every other row.

## Limits

- Values can't contain commas, even inside quotes.
- It prints the clean rows but doesn't save them to a file.
- One word in a number column makes the whole column count as text.
- When a column has an even number of values, it uses the higher of the two middle ones as the median.
- Filled values are guesses, so they aren't as good as real data.

## Ideas for later

- Save the clean rows to a new CSV file
- Take the file name when you run it
- Support commas inside quotes
- Fix text that's written in different ways, like `boston` and `Boston`
