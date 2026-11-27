package com.qa.tests;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class AmazonTshirtTest {

    public static void main(String[] args) {
        WebDriverManager.chromedriver().setup();

        WebDriver driver = new ChromeDriver();

        driver.manage().window().maximize(); //Open Chrome at maximum size

        // An explicit wait: instead of assuming the page is ready the instant get() returns,
        // this will keep checking for up to 15 seconds until the element actually shows up

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        driver.get("https://www.amazon.in");    // Go to Amazon

        // Wait until the search box is present AND clickable, then type "tshirt" into it
        WebElement searchBox = wait.until(ExpectedConditions.elementToBeClickable(By.id("twotabsearchtextbox")));
        searchBox.sendKeys("tshirt");       // Type tshirt

        // Find the search button and click it
        WebElement searchButton = driver.findElement(By.id("nav-search-submit-button"));
        searchButton.click();

        // ------Title -------------------------


        List<WebElement> productTitles = wait.until(driver1 -> {
            List<WebElement> titles = driver1.findElements(
                    By.cssSelector("h2.a-size-base-plus.a-spacing-none.a-color-base.a-text-normal"));
            return titles.size() >= 5 ? titles : null;
        });
        // wait until ateast 5 product title is loaded, then take and store the title in productTitles

        WebElement fifthTitle = productTitles.get(4); // take 5th title and store it

        ((org.openqa.selenium.JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block: 'center'});", fifthTitle);//scroll down

        fifthTitle.click();
        //Click 5th title


        if (driver.getWindowHandles().size() > 1) {
            String lastOpenedWindow = (String) driver.getWindowHandles().toArray()[driver.getWindowHandles().size() - 1];

            driver.switchTo().window(lastOpenedWindow);
            //Check how many tabs are open and pick the last one Selenium runs command on this tab
        }

        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("productTitle")));
        //wait for the product page to fully load before reading anything off it

        // ---------- SIZE --------------------------

        List<WebElement> sizeSwatches = driver.findElements(
                By.cssSelector("#inline-twister-row-size_name li.inline-twister-swatch"));
        //Finds all the tags with the given attributes and store it


        WebElement largestSizeSwatch = null;
        int bestPosition = -1;

        for (WebElement swatch : sizeSwatches) {  // loop through all size box

            List<WebElement> radioInputs = swatch.findElements(By.cssSelector("input[aria-posinset]"));
            // find and store the input tag info

            if (radioInputs.isEmpty()) {
                continue; // this sizebox has no position info so skip it
            }
            int position = Integer.parseInt(radioInputs.get(0).getAttribute("aria-posinset"));
            //Get the value from attribute aria-posinet and convert it into integer from string and store in position

            if (position > bestPosition) {
                bestPosition = position;
                largestSizeSwatch = swatch;
            }
        }// store the swatch to largest swatch

        String productSize;

        if (largestSizeSwatch != null) {

            List<WebElement> toggleButtons = largestSizeSwatch.findElements(
                    By.cssSelector(".a-button.a-button-toggle"));
           // get the tag whose element has the given attribute

            WebElement clickTarget = toggleButtons.isEmpty() ? largestSizeSwatch : toggleButtons.get(0);
            //If the tag is found use one if not then go with largest swatch

            //Performed both tag and finding the largest swatch
            //coz sometimes just largestswatch failed and incase the tag is not available the click can
            //be performed with largestswatch


            org.openqa.selenium.JavascriptExecutor js = (org.openqa.selenium.JavascriptExecutor) driver;
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", clickTarget);

           // Scroll down to view

            List<WebElement> oldAddToCartButtons = driver.findElements(By.id("add-to-cart-button"));
            WebElement oldAddToCartButton = oldAddToCartButtons.isEmpty() ? null : oldAddToCartButtons.get(0);
            //save the current add to cart button so we can tell later if the page rebuilds it

            try {
                wait.until(ExpectedConditions.elementToBeClickable(clickTarget)).click();
                //wait and perform click

            } catch (org.openqa.selenium.WebDriverException e) {
                js.executeScript("arguments[0].click();", clickTarget);
            }//if click fails it bypasses selenium and forces the click

            // Not every product rebuilds the button - so if it never goes stale, that's fine too,
            // we just move on without waiting the full timeout for nothing.
            if (oldAddToCartButton != null) {
                try {
                    wait.until(ExpectedConditions.stalenessOf(oldAddToCartButton));
                } catch (org.openqa.selenium.TimeoutException e) {
                    // no rebuild happened for this product - nothing to wait for
                }
            }

            // Now read the result back the simple way - same pattern as colour: this id just
            // holds the plain currently-selected size word, updated live after our click above.
            // Wrapped in a try/catch because not every product's page updates this in time (or
            // uses this exact id) - better to record "N/A" than crash the whole run over it.
            try {
                WebElement sizeHeader = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(By.id("inline-twister-expanded-dimension-text-size_name")));
                productSize = sizeHeader.getText().trim();

                // wait then store the selected size

            } catch (org.openqa.selenium.TimeoutException e) {
                productSize = "N/A";
            }// if the size does not show up send NA

        } else {
            // This product has no size swatches at all - not every t-shirt listing offers size
            // options, so this is a valid, normal outcome rather than an error.
            productSize = "N/A";
        }

        System.out.println("Captured size variable (maximum size selected): " + productSize);

        // ---------- TITLE & COLOUR ----------

        String productTitle = driver.findElement(By.id("productTitle")).getText().trim();
        System.out.println("Captured product title variable: " + productTitle);
        //find ,store and print the title

        List<WebElement> colourElements = driver.findElements(By.id("inline-twister-expanded-dimension-text-color_name"));
      //find the tag with the id and store it

        String productColour = colourElements.isEmpty() ? "N/A" : colourElements.get(0).getText().trim();
        System.out.println("Captured colour variable: " + productColour);

        // ---------- PRICE -----------------
        // Just grab the plain price number directly using class="a-price-whole" - no currency
        // symbol needed. Wait for it first, in case it takes a moment to load.
        WebElement sellingPriceSpan = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.className("a-price-whole")));

        String productPrice = sellingPriceSpan.getText().trim();
        //find the price using the locator and store it

        System.out.println("Captured price variable: " + productPrice);

        // ---------- QUANTITY (always set to 2) + ADD TO CART ----------

        wait.until(ExpectedConditions.elementToBeClickable(By.id("add-to-cart-button")));

        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript(
                "var quantityDropdown = document.getElementById('quantity');" +
                "quantityDropdown.value = '2';" +
                "quantityDropdown.dispatchEvent(new Event('change', {bubbles: true}));" +
                "document.getElementById('add-to-cart-button').click();"
        );

        String productQuantity = "2";

        System.out.println("Captured quantity variable: " + productQuantity);

        //find quantity dropdrown and select 2 and then click add to cart

        System.out.println(); // blank line to separate product-page output from cart-page output

        // ---------- GO TO CART ----------
        // "a-button-text" is used on practically every button across Amazon, so matching the
        // class alone would risk clicking the wrong thing. Instead, wait for at least one
        // element with this class to actually say "Go to cart", then click that specific one.
        WebElement goToCartButton = wait.until(d -> {
            List<WebElement> candidates = d.findElements(By.className("a-button-text"));
            for (WebElement candidate : candidates) {
                if (candidate.getText().trim().equalsIgnoreCase("Go to cart")) {
                    return candidate;
                }
            }
            return null;
        });

        goToCartButton.click();

        //find the go to cart button and click it

        // ---------- CART PAGE: CAPTURE & COMPARE ----------
        // Wait for at least one item row to show up on the cart page before reading anything
        wait.until(d -> !d.findElements(By.cssSelector(".sc-list-item[data-asin]")).isEmpty());
        //Wait for the cart to load

        List<WebElement> cartRows = driver.findElements(By.cssSelector(".sc-list-item[data-asin]"));
        //Get all cart items

        //cart title, quantity and price are hidden from view (screen-reader only), so read them
        //with JavaScript instead of getText()
        org.openqa.selenium.JavascriptExecutor jsCart = (org.openqa.selenium.JavascriptExecutor) driver;


        //find our row in the cart by matching the title - fallback to the first row if none match
        WebElement matchedRow = null;
        for (WebElement row : cartRows) {
            String rowTitle = ((String) jsCart.executeScript(
                    "var t = arguments[0].querySelector('h3.a-text-normal .a-truncate-full');"
                            + "return t ? t.textContent.trim() : '';",
                    row)).trim();



            if (rowTitle.startsWith(productTitle)) {
                matchedRow = row;
                break;

                // checks if the cart items title matches what we captured title
            }
        }
        if (matchedRow == null) {
            matchedRow = cartRows.get(0);
        }

        String cartTitle = ((String) jsCart.executeScript(
                "var t = arguments[0].querySelector('h3.a-text-normal .a-truncate-full');"
                        + "return t ? t.textContent.trim() : '';",
                matchedRow)).trim();

        String cartSize = "N/A";
        String cartColour = "N/A";
        List<WebElement> variationRows = matchedRow.findElements(By.cssSelector("li.sc-product-variation"));
        for (WebElement variation : variationRows) {
            String text = variation.getText().replaceAll("\\s+", " ").trim();
            if (text.startsWith("Size:")) {
                cartSize = text.replace("Size:", "").trim();
            } else if (text.startsWith("Colour:")) {
                cartColour = text.replace("Colour:", "").trim();
            }
        }
        //finds the cart size and colour and store it in the same

        String cartQuantity = ((String) jsCart.executeScript(
                "var q = arguments[0].querySelector('.a-stepper-value-live');"
                        + "return q ? q.textContent.trim() : '';",
                matchedRow)).trim();

        //find and store the quantity


        String cartPriceRaw = ((String) jsCart.executeScript(
                "var p = arguments[0].querySelector('.apex-price-to-pay-value .a-offscreen');"
                        + "return p ? p.textContent.trim() : '';",
                matchedRow)).trim();
        //find and store the price


        String cartPriceDigits = cartPriceRaw.split("\\.")[0].replaceAll("[^0-9]", "");
        String productPriceDigits = productPrice.split("\\.")[0].replaceAll("[^0-9]", "");

        //Remove symbols,decimals to compare


        System.out.println("Cart title: " + cartTitle);
        System.out.println("Cart size: " + cartSize);
        System.out.println("Cart colour: " + cartColour);
        System.out.println("Cart quantity: " + cartQuantity);
        System.out.println("Cart price: " + cartPriceDigits);
        System.out.println();
        //print the cart variables


        System.out.println("Title match: " + cartTitle.startsWith(productTitle));
        System.out.println("Size match: " + cartSize.equalsIgnoreCase(productSize));
        System.out.println("Colour match: " + cartColour.equalsIgnoreCase(productColour));
        System.out.println("Quantity match: " + cartQuantity.equals(productQuantity));
        System.out.println("Price match: " + cartPriceDigits.equals(productPriceDigits));

        //compare and print

        driver.quit(); //close the browser
    }
}
