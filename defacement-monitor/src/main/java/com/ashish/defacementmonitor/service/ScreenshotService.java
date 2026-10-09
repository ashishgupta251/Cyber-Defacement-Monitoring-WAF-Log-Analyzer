package com.ashish.defacementmonitor.service;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;

@Service
public class ScreenshotService {

    private static final String SCREENSHOT_DIR = "screenshots/";

    public ScreenshotService() {
        new File(SCREENSHOT_DIR).mkdirs();
        WebDriverManager.chromedriver().setup();
    }

    public byte[] captureScreenshot(String url) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,800", "--disable-gpu");

        ChromeDriver driver = new ChromeDriver(options);
        try {
            driver.get(url);
            Thread.sleep(1500); // page load ka wait
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            throw new RuntimeException("Screenshot failed: " + e.getMessage());
        } finally {
            driver.quit();
        }
    }

    public void saveBaseline(Long websiteId, byte[] imageBytes) throws IOException {
        File file = new File(SCREENSHOT_DIR + "baseline_" + websiteId + ".png");
        try (var out = new java.io.FileOutputStream(file)) {
            out.write(imageBytes);
        }
    }

    public byte[] getBaseline(Long websiteId) throws IOException {
        File file = new File(SCREENSHOT_DIR + "baseline_" + websiteId + ".png");
        if (!file.exists()) return null;
        return java.nio.file.Files.readAllBytes(file.toPath());
    }

    // Simple pixel-difference percentage between two images
    public double compareImages(byte[] img1Bytes, byte[] img2Bytes) throws IOException {
        BufferedImage img1 = ImageIO.read(new ByteArrayInputStream(img1Bytes));
        BufferedImage img2 = ImageIO.read(new ByteArrayInputStream(img2Bytes));

        if (img1.getWidth() != img2.getWidth() || img1.getHeight() != img2.getHeight()) {
            return 100.0; // Different dimensions = treat as fully different
        }

        int width = img1.getWidth();
        int height = img1.getHeight();
        long diffPixels = 0;
        long totalPixels = (long) width * height;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (img1.getRGB(x, y) != img2.getRGB(x, y)) {
                    diffPixels++;
                }
            }
        }

        return (diffPixels * 100.0) / totalPixels;
    }
}