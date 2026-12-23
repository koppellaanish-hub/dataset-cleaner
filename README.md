# Dataset Cleaner

Finds and fixes common problems in a CSV file, written in plain Java with no libraries.

## What it does

- Removes duplicate rows, and rows with the wrong number of columns
- Fills missing numbers with the median, and missing text with the most common value
- Points out numbers that look wrong, without deleting them

## Run it

You need Java 11 or newer.

    java Cleaner.java

It reads `messy.csv`, a small made-up sample of house data, and prints:

    Rows at the start: 16
    Duplicates removed: 2
    Broken rows removed: 0

    city: filled 1 missing with Boston
    sqft: 99999 looks wrong
    sqft: filled 1 missing with 1700
    bedrooms: filled 2 missing with 3
    price: filled 1 missing with 360000

## Limits

- Values can't contain commas
- It prints the clean rows but doesn't save them to a file

## Credits

The first version of the code was written with help from Claude (AI).
