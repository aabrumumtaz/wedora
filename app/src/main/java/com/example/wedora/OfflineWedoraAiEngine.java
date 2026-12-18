package com.example.wedora;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OfflineWedoraAiEngine {

    public static class AiVendorSuggestion {
        public final String name;
        public final String category;
        public final String specialty;
        public final String estimatedPrice;

        public AiVendorSuggestion(String name, String category, String specialty, String estimatedPrice) {
            this.name = name;
            this.category = category;
            this.specialty = specialty;
            this.estimatedPrice = estimatedPrice;
            // Offline AI planning helper for wedding suggestions and checklists.
        }
    }

    public static class AiTaskSuggestion {
        public final String title;
        public final String phase;

        public AiTaskSuggestion(String title, String phase) {
            this.title = title;
            this.phase = phase;
        }
    }

    public static class AiBudgetAllocation {
        public final String category;
        public final int percentage;
        public final double amountPkr;

        public AiBudgetAllocation(String category, int percentage, double amountPkr) {
            this.category = category;
            this.percentage = percentage;
            this.amountPkr = amountPkr;
        }
    }

    public static String generateRoyalAdvice(String eventType, String paletteOrTheme, String userNotes) {
        String event = eventType != null ? eventType.trim() : "Barat";
        String theme = paletteOrTheme != null ? paletteOrTheme.trim() : "Burgundy & Antique Gold";
        String notes = (userNotes != null && !userNotes.trim().isEmpty())
                ? "\n• Custom Preference: " + userNotes.trim()
                : "";

        String lowerEvent = event.toLowerCase(Locale.ROOT);

        if (lowerEvent.contains("mehndi") || lowerEvent.contains("dholki")) {
            return "ROYAL ATELIER ADVICE — " + event.toUpperCase(Locale.ROOT) + "\n\n"
                    + "• Color Palette: Marigold Yellow, Emerald Green & Burnished Gold (" + theme + ")\n"
                    + "• Bridal Couture: Heavily gota-worked raw silk lehnga or sharara with contrasting organza dupatta.\n"
                    + "• Makeup & Hair: Dewy golden glow, kohl-rimmed eyes, and a braided floral paranda or fresh jasmine gajra.\n"
                    + "• Decor & Lighting: Hanging marigold strings, brass lanterns, mirror-work cushions, and warm fairy lights.\n"
                    + "• Photography Tip: Schedule golden-hour portraits 45 minutes before sunset for rich warm tones."
                    + notes;
        } else if (lowerEvent.contains("walima")) {
            return "ROYAL ATELIER ADVICE — WALIMA RECEPTION\n\n"
                    + "• Color Palette: Champagne Ivory, Dusty Rose & Soft Gold (" + theme + ")\n"
                    + "• Bridal Couture: Intricately embellished tissue or net pishwas/gown with subtle zardozi and pearl borders.\n"
                    + "• Makeup & Hair: Soft luminous glam, rose-nude lip, and classic Hollywood waves or a low sculpted bun.\n"
                    + "• Decor & Lighting: White hydrangeas, crystal candelabras, ivory drapes, and soft warm pin-spot lighting.\n"
                    + "• Photography Tip: Capture wide-angle couple portraits near the floral arch and table candle reflections."
                    + notes;
        } else {
            return "ROYAL ATELIER ADVICE — " + event.toUpperCase(Locale.ROOT) + "\n\n"
                    + "• Color Palette: Deep Royal Burgundy, Crimson & Heritage Gold (" + theme + ")\n"
                    + "• Bridal Couture: Velvet or raw-silk bridal lehnga with dabka, naqshi, and double-dupatta draping.\n"
                    + "• Makeup & Hair: Signature royal bridal glam with defined eyes, classic crimson/berry lip, and matha patti.\n"
                    + "• Decor & Lighting: Velvet stage backdrop, red rose pillars, brass urli bowls, and warm chandelier ambience.\n"
                    + "• Photography Tip: Prioritize close-up jewelry & dupatta veil shots before the main entrance."
                    + notes;
        }
    }

    // CITY-AWARE OFFLINE AI VENDORS (Bridal Dresses, Makeup Artist, Photographer)
    public static List<AiVendorSuggestion> generateOfflineVendorsByCity(String cityInput) {
        String city = (cityInput != null && !cityInput.trim().isEmpty())
                ? cityInput.trim()
                : "Lahore";
        String cleanCity = capitalizeWords(city);
        String lower = city.toLowerCase(Locale.ROOT);

        String dressArea = "Main Couture Market";
        String makeupArea = "Bridal Studio Hub";
        String photoArea = "Central Studio";

        if (lower.contains("lahore")) {
            dressArea = "MM Alam / Gulberg Couture";
            makeupArea = "DHA & Gulberg Salon";
            photoArea = "Model Town & Gulberg";
        } else if (lower.contains("islamabad") || lower.contains("rawalpindi") || lower.contains("kahuta")) {
            dressArea = "F-7 / Saddar & Blue Area";
            makeupArea = "F-6 / Bahria & Saddar";
            photoArea = "Islamabad & Rawalpindi Belt";
        } else if (lower.contains("karachi")) {
            dressArea = "Tariq Road & Clifton";
            makeupArea = "Clifton & PECHS";
            photoArea = "Clifton & DHA Karachi";
        } else if (lower.contains("faisalabad")) {
            dressArea = "D-Ground & Susan Road";
            makeupArea = "Peoples Colony & Susan Rd";
            photoArea = "Canal Road & D-Ground";
        } else if (lower.contains("multan")) {
            dressArea = "Gulgasht & Cantt";
            makeupArea = "Bosan Road & Gulgasht";
            photoArea = "Cantt & Gulgasht Multan";
        }

        List<AiVendorSuggestion> list = new ArrayList<>();
        list.add(new AiVendorSuggestion(
                cleanCity + " Bridal Couture Atelier",
                "Bridal Dresses",
                "Near " + dressArea + " • Barat Lehnga, Mehndi Sharara & Fittings",
                "PKR 165,000"));
        list.add(new AiVendorSuggestion(
                cleanCity + " Royal Makeup & Hair Studio",
                "Makeup Artist",
                "Near " + makeupArea + " • Bridal Glam, Party Makeup & Hair Styling",
                "PKR 65,000"));
        list.add(new AiVendorSuggestion(
                cleanCity + " Candid & Cinema Studio",
                "Photographer",
                "Near " + photoArea + " • Photo + Highlight Film & Wedding Album",
                "PKR 95,000"));

        return list;
    }

    public static List<AiVendorSuggestion> generateOfflineVendors(String tierPreference) {
        return generateOfflineVendorsByCity(tierPreference);
    }

    public static List<AiTaskSuggestion> generateOfflineAutoPlan(long daysUntilWedding) {
        List<AiTaskSuggestion> tasks = new ArrayList<>();

        tasks.add(new AiTaskSuggestion("Shortlist & book Bridal Dress designer (finalize embroidery & measurements)", "Bridal Dresses"));
        tasks.add(new AiTaskSuggestion("Schedule first Bridal Dress trial & dupatta draping check", "Bridal Dresses"));
        tasks.add(new AiTaskSuggestion("Book Bridal Makeup Artist for Barat & Walima slots", "Makeup Artist"));
        tasks.add(new AiTaskSuggestion("Confirm Makeup & Hairstyle trial session with jewelry pieces", "Makeup Artist"));
        tasks.add(new AiTaskSuggestion("Lock Wedding Photographer & share shot-list for Dholki, Mehndi, Barat & Walima", "Photographer"));
        tasks.add(new AiTaskSuggestion("Finalize Venue decor theme, stage lighting & floral palette", "Venue & Decor"));
        tasks.add(new AiTaskSuggestion("Send digital E-Cards & confirm final guest RSVP headcount", "Guests & Invites"));

        if (daysUntilWedding > 0 && daysUntilWedding <= 30) {
            tasks.add(0, new AiTaskSuggestion("URGENT: Finalize bridal dress alteration pickup & beauty prep kit", "Final Month"));
        }
        return tasks;
    }

    public static List<AiBudgetAllocation> generateOfflineBudgetPlan(double totalBudgetPkr) {
        double budget = totalBudgetPkr > 0 ? totalBudgetPkr : 1500000.0;
        List<AiBudgetAllocation> allocations = new ArrayList<>();

        allocations.add(new AiBudgetAllocation("Bridal Dresses & Couture", 22, Math.round(budget * 0.22)));
        allocations.add(new AiBudgetAllocation("Makeup Artist & Styling", 8, Math.round(budget * 0.08)));
        allocations.add(new AiBudgetAllocation("Photographer & Cinema", 12, Math.round(budget * 0.12)));
        allocations.add(new AiBudgetAllocation("Venue & Floral Decor", 28, Math.round(budget * 0.28)));
        allocations.add(new AiBudgetAllocation("Catering & Hospitality", 22, Math.round(budget * 0.22)));
        allocations.add(new AiBudgetAllocation("Invites, Favors & Buffer", 8, Math.round(budget * 0.08)));

        return allocations;
    }

    private static String capitalizeWords(String input) {
        String[] parts = input.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            sb.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) {
                sb.append(part.substring(1).toLowerCase(Locale.ROOT));
            }
            sb.append(" ");
        }
        return sb.toString().trim();
    }
}