package com.ashish.defacementmonitor.controller;

import com.ashish.defacementmonitor.service.ScreenshotService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/screenshot")
public class ScreenshotController {

    @Autowired
    private ScreenshotService screenshotService;

    // Baseline set karo pehli baar
    @PostMapping("/{websiteId}/baseline")
    public String setBaseline(@PathVariable Long websiteId, @RequestParam String url) throws Exception {
        byte[] screenshot = screenshotService.captureScreenshot(url);
        screenshotService.saveBaseline(websiteId, screenshot);
        return "Baseline screenshot saved for website " + websiteId;
    }

    // Current vs baseline compare karo
    @GetMapping("/{websiteId}/compare")
    public Map<String, Object> compare(@PathVariable Long websiteId, @RequestParam String url) throws Exception {
        byte[] baseline = screenshotService.getBaseline(websiteId);
        Map<String, Object> result = new HashMap<>();

        if (baseline == null) {
            result.put("error", "No baseline found. Set one first via POST /api/screenshot/{id}/baseline");
            return result;
        }

        byte[] current = screenshotService.captureScreenshot(url);
        double diffPercent = screenshotService.compareImages(baseline, current);

        result.put("websiteId", websiteId);
        result.put("differencePercent", Math.round(diffPercent * 100.0) / 100.0);
        result.put("visuallyChanged", diffPercent > 5.0); // 5% threshold

        return result;
    }

    // Current screenshot directly image ke roop mein dekhne ke liye
    @GetMapping(value = "/{websiteId}/current", produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getCurrentScreenshot(@RequestParam String url) {
        byte[] screenshot = screenshotService.captureScreenshot(url);
        return ResponseEntity.ok(screenshot);
    }
}