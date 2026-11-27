# Amazon T-Shirt Automation (Selenium + Java)

A Selenium WebDriver automation script that searches Amazon.in for a t-shirt,
picks a product, selects the **largest available size**, adds it to the cart,
and then **compares what was captured on the product page against what
actually shows up in the cart** — to verify the title, size, colour, quantity,
and price all carried through correctly.

## What it does

1. Opens [amazon.in](https://www.amazon.in) and searches for `tshirt`.
2. Clicks the 5th search result (handles sponsored tiles and new tabs opening).
3. Finds all available sizes and selects the **largest one automatically** —
   no hardcoded size list. It reads each size option's `aria-posinset`
   attribute (its position in the list) and picks whichever has the highest
   value.
4. Waits for the page to finish updating for the new size before continuing
   (some products silently rebuild their whole buy-box — price, quantity,
   Add to Cart button — after a size change, and clicking too early can add
   the wrong size).
5. Captures the product's **title**, **colour**, **size**, and **price**.
6. Sets quantity to **2** and clicks **Add to Cart** (done as a single
   JavaScript call to avoid a race condition where Amazon can silently reset
   the quantity back to 1 in between two separate actions).
7. Clicks **Go to Cart**.
8. Finds the matching item in the cart (in case other items are already
   sitting there) and reads its title, size, colour, quantity, and price —
   some of which are hidden from normal page-reading and have to be read
   with JavaScript instead.
9. Prints a side-by-side comparison and a `true`/`false` match result for
   each of the 5 fields.

## Tech stack

- Java 11
- [Selenium WebDriver](https://www.selenium.dev/) 4.21.0
- [WebDriverManager](https://github.com/bonigarcia/webdrivermanager) (auto
  downloads/matches the correct ChromeDriver version — no manual driver
  setup needed)
- Maven

## Prerequisites

- JDK 11+
- Maven
- Google Chrome installed

## How to run

1. Clone the repo:
   ```bash
   git clone https://github.com/prathameshsoftwaretester/amazon-tshirt-automation
   cd amazon-tshirt-automation
   ```
2. Import it as a Maven project in your IDE (e.g. Eclipse: File → Import →
   Existing Maven Projects), or just run:
   ```bash
   mvn compile
   ```
3. Run `AmazonTshirtTest.java` as a Java application — it has a plain
   `public static void main` method, so no test runner is needed.

Chrome will open automatically, run through the flow above, and print the
captured values and comparison results to the console.

## Sample output

```
Captured size variable (maximum size selected): 3XL
Captured product title variable: TURMS Men's Modal Solid Polo T-Shirt, ...
Captured colour variable: Lavender
Captured price variable: 2,049
Captured quantity variable: 2

Cart title: TURMS Men's Modal Solid Polo T-Shirt, ... Lavender
Cart size: 3XL
Cart colour: Lavender
Cart quantity: 2
Cart price: 2049

Title match: true
Size match: true
Colour match: true
Quantity match: true
Price match: true
```

## Notes

- Since this is amazon.in's live, ever-changing catalog, product titles and
  layouts vary — the code is written to use generic, attribute-based
  locators (e.g. `aria-posinset` for size ranking) rather than hardcoded
  values, so it keeps working across different products.
- `Title match` checks that the cart title **starts with** the captured
  product title rather than an exact match, since Amazon sometimes appends
  the colour name to the title shown in the cart.
