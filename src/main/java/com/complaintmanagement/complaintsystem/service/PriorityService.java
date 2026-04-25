package com.complaintmanagement.complaintsystem.service;

import com.complaintmanagement.complaintsystem.enums.Priority;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PriorityService {

    // Keyword scoring map — loaded once when app starts
    private static final Map<String, Integer> KEYWORD_SCORES = new LinkedHashMap<>();

    static {
        // ── HIGH priority keywords — score +3 each ──────────────────
        String[] highKeywords = {
                "corruption", "bribe", "bribery", "murder", "rape",
                "kidnap", "kidnapping", "fraud", "scam", "abuse",
                "violence", "terrorist", "terrorism", "blackmail",
                "poison", "weapon", "extortion", "trafficking"
        };
        for (String keyword : highKeywords) {
            KEYWORD_SCORES.put(keyword, 3);
        }

        // ── MEDIUM priority keywords — score +2 each ─────────────────
        String[] mediumKeywords = {
                "theft", "harassment", "threat", "assault", "robbery",
                "cheat", "cheating", "steal", "stalking", "domestic",
                "accident", "injury", "attack", "stolen", "missing"
        };
        for (String keyword : mediumKeywords) {
            KEYWORD_SCORES.put(keyword, 2);
        }

        // ── LOW priority keywords — score +1 each ────────────────────
        String[] lowKeywords = {
                "noise", "garbage", "pothole", "stray", "parking",
                "complaint", "issue", "problem", "delay", "service",
                "water", "electricity", "road", "light", "dirty"
        };
        for (String keyword : lowKeywords) {
            KEYWORD_SCORES.put(keyword, 1);
        }
    }

    /**
     * Scans title + description for keywords
     * Adds up scores and assigns priority
     */
    public Priority assignPriority(String title, String description) {

        String combinedText = (title + " " + description).toLowerCase();

        int totalScore = 0;

        // Check each keyword only ONCE — even if it appears multiple times
        for (Map.Entry<String, Integer> entry : KEYWORD_SCORES.entrySet()) {
            if (combinedText.contains(entry.getKey())) {
                totalScore += entry.getValue();
            }
        }

        // Assign priority based on total score
        if (totalScore >= 5) {
            return Priority.HIGH;
        } else if (totalScore >= 2) {
            return Priority.MEDIUM;
        } else {
            return Priority.LOW;
        }
    }
}