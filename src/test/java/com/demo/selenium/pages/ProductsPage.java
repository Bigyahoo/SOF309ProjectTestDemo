package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ProductsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeUser = By.id("welcome-user");
    private final By logoutButton = By.id("btn-logout");
    private final By errorMsg = By.id("error-msg");
    private final By successMsg = By.id("success-msg");

    private final By codeInput = By.id("product-code");
    private final By nameInput = By.id("product-name");
    private final By priceInput = By.id("product-price");
    private final By quantityInput = By.id("product-quantity");
    private final By categoryInput = By.id("product-category");
    private final By saveButton = By.id("btn-save");

    private final By searchInput = By.id("search-input");
    private final By searchButton = By.id("btn-search");
    private final By tableRows = By.cssSelector("#product-table tbody tr");

    public ProductsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    public String getWelcomeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).getText();
    }

    public void createProduct(String code, String name, String price, String quantity, String category) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(codeInput)).clear();
        driver.findElement(codeInput).sendKeys(code);
        driver.findElement(nameInput).clear();
        driver.findElement(nameInput).sendKeys(name);
        driver.findElement(priceInput).clear();
        driver.findElement(priceInput).sendKeys(price);
        driver.findElement(quantityInput).clear();
        driver.findElement(quantityInput).sendKeys(quantity);
        driver.findElement(categoryInput).clear();
        driver.findElement(categoryInput).sendKeys(category);
        driver.findElement(saveButton).click();
    }

    public void search(String keyword) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput)).clear();
        driver.findElement(searchInput).sendKeys(keyword);
        driver.findElement(searchButton).click();
    }

    public void deleteProductByCode(String code) {
        By deleteBtn = By.cssSelector("tr[data-product-code='" + code + "'] .btn-delete");
        wait.until(ExpectedConditions.elementToBeClickable(deleteBtn)).click();
    }

    public boolean hasProductCode(String code) {
        return !driver.findElements(By.cssSelector("tr[data-product-code='" + code + "']")).isEmpty();
    }

    public List<WebElement> getTableRows() {
        return driver.findElements(tableRows);
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMsg)).getText();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText();
    }

    public void logout() {
        wait.until(ExpectedConditions.elementToBeClickable(logoutButton)).click();
    }
}
