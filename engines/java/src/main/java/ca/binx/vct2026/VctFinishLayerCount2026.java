package ca.binx.vct2026;

import java.util.HashMap;
import java.util.Map;

/**
 * VCT Finish Layer Count 2026 — Java Engine
 *
 * <p>Burnishing response, repairability, and COF/slip compliance calculator
 * for commercial VCT floor maintenance programs.
 *
 * <p>Reference: https://www.binx.ca/guides/vct-finish-layer-count-optimization-2026.pdf
 */
public final class VctFinishLayerCount2026 {

    public static final String VERSION = "0.1.0";

    // -------------------------------------------------------------------------
    // Data tables
    // -------------------------------------------------------------------------

    /** [glossInitial, gloss1pass, gloss3pass, heatRiskIndex] keyed by (finishType, coatCount) */
    private static final Map<String, Map<Integer, int[]>> BURNISH_DATA = new HashMap<>();

    /** [min, max, stripTrigger] keyed by "finishType_trafficLevel" */
    private static final Map<String, int[]> OPTIMAL_RANGES = new HashMap<>();

    /** [score, spotViable(1/0), stripRequired(1/0), difficulty, stripTime] keyed by coatCount */
    private static final Map<Integer, Object[]> REPAIR_SCORES = new HashMap<>();

    private static final String[] HEAT_RISK_LABELS = {"low", "medium", "high", "very_high"};

    /** [staticDry, staticWet] keyed by (finishType, coatCount) */
    private static final Map<String, Map<Integer, double[]>> COF_DATA = new HashMap<>();

    static {
        // Burnish data — acrylic_zinc
        Map<Integer, int[]> az = new HashMap<>();
        az.put(1,  new int[]{12, 18, 22, 0}); az.put(2,  new int[]{22, 30, 34, 0});
        az.put(3,  new int[]{34, 52, 60, 0}); az.put(4,  new int[]{42, 64, 74, 0});
        az.put(5,  new int[]{48, 72, 82, 0}); az.put(6,  new int[]{52, 78, 88, 0});
        az.put(7,  new int[]{54, 80, 90, 0}); az.put(8,  new int[]{54, 80, 89, 1});
        az.put(9,  new int[]{53, 79, 87, 1}); az.put(10, new int[]{51, 75, 82, 2});
        az.put(11, new int[]{48, 68, 74, 2}); az.put(12, new int[]{44, 60, 66, 2});
        az.put(13, new int[]{40, 54, 59, 3}); az.put(14, new int[]{38, 50, 55, 3});
        BURNISH_DATA.put("acrylic_zinc", az);

        // Burnish data — acrylic_no_metal
        Map<Integer, int[]> anm = new HashMap<>();
        anm.put(1,  new int[]{10, 15, 18, 0}); anm.put(2,  new int[]{18, 26, 30, 0});
        anm.put(3,  new int[]{28, 44, 52, 0}); anm.put(4,  new int[]{36, 56, 66, 0});
        anm.put(5,  new int[]{42, 64, 74, 0}); anm.put(6,  new int[]{44, 68, 78, 0});
        anm.put(7,  new int[]{46, 70, 80, 0}); anm.put(8,  new int[]{44, 68, 76, 1});
        anm.put(9,  new int[]{42, 64, 72, 1}); anm.put(10, new int[]{40, 60, 66, 2});
        anm.put(11, new int[]{36, 54, 58, 2}); anm.put(12, new int[]{32, 46, 50, 3});
        BURNISH_DATA.put("acrylic_no_metal", anm);

        // Burnish data — high_solids
        Map<Integer, int[]> hs = new HashMap<>();
        hs.put(1,  new int[]{18, 26, 30, 0}); hs.put(2,  new int[]{30, 48, 58, 0});
        hs.put(3,  new int[]{46, 70, 82, 0}); hs.put(4,  new int[]{54, 82, 92, 0});
        hs.put(5,  new int[]{56, 84, 94, 1}); hs.put(6,  new int[]{54, 80, 88, 1});
        hs.put(7,  new int[]{50, 72, 80, 2}); hs.put(8,  new int[]{46, 66, 72, 2});
        hs.put(9,  new int[]{40, 56, 62, 3}); hs.put(10, new int[]{34, 48, 52, 3});
        BURNISH_DATA.put("high_solids", hs);

        // Optimal ranges
        OPTIMAL_RANGES.put("acrylic_zinc_low",          new int[]{3, 5,  8});
        OPTIMAL_RANGES.put("acrylic_zinc_medium",        new int[]{5, 6,  9});
        OPTIMAL_RANGES.put("acrylic_zinc_high",          new int[]{6, 7, 10});
        OPTIMAL_RANGES.put("acrylic_zinc_extreme",       new int[]{7, 7, 10});
        OPTIMAL_RANGES.put("acrylic_no_metal_low",       new int[]{3, 4,  8});
        OPTIMAL_RANGES.put("acrylic_no_metal_medium",    new int[]{5, 6,  9});
        OPTIMAL_RANGES.put("acrylic_no_metal_high",      new int[]{6, 7, 10});
        OPTIMAL_RANGES.put("acrylic_no_metal_extreme",   new int[]{6, 7, 10});
        OPTIMAL_RANGES.put("high_solids_low",            new int[]{2, 3,  6});
        OPTIMAL_RANGES.put("high_solids_medium",         new int[]{3, 4,  7});
        OPTIMAL_RANGES.put("high_solids_high",           new int[]{4, 5,  8});
        OPTIMAL_RANGES.put("high_solids_extreme",        new int[]{4, 5,  8});

        // Repair scores: [score, spotViable, stripRequired, difficulty, stripTime]
        REPAIR_SCORES.put(1,  new Object[]{1,  false, true,  "easy",      18});
        REPAIR_SCORES.put(2,  new Object[]{3,  false, true,  "easy",      20});
        REPAIR_SCORES.put(3,  new Object[]{6,  true,  false, "easy",      22});
        REPAIR_SCORES.put(4,  new Object[]{8,  true,  false, "easy",      24});
        REPAIR_SCORES.put(5,  new Object[]{9,  true,  false, "easy",      26});
        REPAIR_SCORES.put(6,  new Object[]{9,  true,  false, "moderate",  30});
        REPAIR_SCORES.put(7,  new Object[]{8,  true,  false, "moderate",  34});
        REPAIR_SCORES.put(8,  new Object[]{6,  true,  false, "moderate",  38});
        REPAIR_SCORES.put(9,  new Object[]{4,  false, true,  "hard",      45});
        REPAIR_SCORES.put(10, new Object[]{2,  false, true,  "hard",      52});
        REPAIR_SCORES.put(11, new Object[]{2,  false, true,  "very_hard", 60});
        REPAIR_SCORES.put(12, new Object[]{1,  false, true,  "very_hard", 65});
        REPAIR_SCORES.put(13, new Object[]{1,  false, true,  "extreme",   78});
        REPAIR_SCORES.put(14, new Object[]{1,  false, true,  "extreme",   85});
        REPAIR_SCORES.put(15, new Object[]{1,  false, true,  "extreme",  100});

        // COF data — acrylic_zinc
        Map<Integer, double[]> caz = new HashMap<>();
        caz.put(0, new double[]{0.62, 0.55}); caz.put(1, new double[]{0.58, 0.50});
        caz.put(2, new double[]{0.56, 0.47}); caz.put(3, new double[]{0.55, 0.45});
        caz.put(4, new double[]{0.54, 0.44}); caz.put(5, new double[]{0.52, 0.42});
        caz.put(6, new double[]{0.51, 0.40}); caz.put(7, new double[]{0.50, 0.39});
        caz.put(8, new double[]{0.49, 0.37}); caz.put(9, new double[]{0.48, 0.36});
        caz.put(10, new double[]{0.47, 0.35});
        COF_DATA.put("acrylic_zinc", caz);

        // COF data — acrylic_no_metal
        Map<Integer, double[]> canm = new HashMap<>();
        canm.put(0, new double[]{0.63, 0.56}); canm.put(1, new double[]{0.60, 0.52});
        canm.put(2, new double[]{0.58, 0.50}); canm.put(3, new double[]{0.57, 0.48});
        canm.put(4, new double[]{0.56, 0.47}); canm.put(5, new double[]{0.54, 0.45});
        canm.put(6, new double[]{0.53, 0.43}); canm.put(7, new double[]{0.51, 0.41});
        canm.put(8, new double[]{0.50, 0.39}); canm.put(9, new double[]{0.49, 0.38});
        canm.put(10, new double[]{0.48, 0.37});
        COF_DATA.put("acrylic_no_metal", canm);

        // COF data — high_solids
        Map<Integer, double[]> chs = new HashMap<>();
        chs.put(0, new double[]{0.62, 0.55}); chs.put(1, new double[]{0.57, 0.49});
        chs.put(2, new double[]{0.55, 0.46}); chs.put(3, new double[]{0.53, 0.43});
        chs.put(4, new double[]{0.51, 0.41}); chs.put(5, new double[]{0.50, 0.39});
        chs.put(6, new double[]{0.49, 0.37}); chs.put(7, new double[]{0.47, 0.35});
        chs.put(8, new double[]{0.46, 0.34});
        COF_DATA.put("high_solids", chs);
    }

    private VctFinishLayerCount2026() {}

    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    private static int clampKey(Map<Integer, ?> map, int n) {
        int best = -1;
        int bestDist = Integer.MAX_VALUE;
        for (int k : map.keySet()) {
            int d = Math.abs(k - n);
            if (d < bestDist) { bestDist = d; best = k; }
        }
        return best;
    }

    private static String burnishRating(int g3) {
        if (g3 >= 85) return "excellent";
        if (g3 >= 70) return "good";
        if (g3 >= 55) return "fair";
        return "poor";
    }

    // -------------------------------------------------------------------------
    // Public API — result records
    // -------------------------------------------------------------------------

    public record BurnishResponse(int glossInitial, int gloss1pass, int gloss3pass,
                                   String rating, String heatRisk) {}

    public record RepairabilityResult(int score, boolean spotRepairViable, boolean stripRequired,
                                       String stripDifficulty, int stripTimePer1000sqft) {}

    public record Recommendation(String action, int optimalRangeMin, int optimalRangeMax,
                                   int coatsToStripTrigger, String notes) {}

    public record CoatCountResult(String finishType, String trafficLevel, int coatCount,
                                   BurnishResponse burnishResponse,
                                   RepairabilityResult repairability,
                                   Recommendation recommendation) {}

    public record CofResult(String finishType, int coatCount, String zoneType,
                             double staticCofDry, double staticCofWet,
                             boolean passesOshaDry, boolean passesNfpaWet,
                             boolean passesCsaAccessible, boolean passesObcHealthcare,
                             String slipRiskRating, String actionRequired) {}

    // -------------------------------------------------------------------------
    // Public API — calculator methods
    // -------------------------------------------------------------------------

    /**
     * Assess a VCT finish coat count program.
     *
     * @param finishType   "acrylic_zinc" | "acrylic_no_metal" | "high_solids"
     * @param trafficLevel "low" | "medium" | "high" | "extreme"
     * @param coatCount    current number of finish coats
     * @return CoatCountResult
     */
    public static CoatCountResult assessCoatCount(String finishType, String trafficLevel, int coatCount) {
        int cc = coatCount;

        Map<Integer, int[]> ftData = BURNISH_DATA.get(finishType);
        if (ftData == null) throw new IllegalArgumentException("Unknown finishType: " + finishType);
        int bkey = clampKey(ftData, cc);
        int[] bd = ftData.get(bkey);
        int gi = bd[0], g1 = bd[1], g3 = bd[2], hri = bd[3];

        int repCc = Math.max(1, Math.min(cc, 15));
        int rkey = clampKey(REPAIR_SCORES, repCc);
        Object[] rs = REPAIR_SCORES.get(rkey);
        int score          = (int)    rs[0];
        boolean spotViable = (boolean) rs[1];
        boolean stripReq   = (boolean) rs[2];
        String stripDiff   = (String)  rs[3];
        int stripTime      = (int)    rs[4];

        int[] opt = OPTIMAL_RANGES.getOrDefault(finishType + "_" + trafficLevel, new int[]{4, 7, 10});
        int mn = opt[0], mx = opt[1], trigger = opt[2];
        int toTrigger = Math.max(trigger - cc, 0);

        String action, notes;
        if (cc < mn) {
            action = "add_coats";
            notes  = "Floor is under-coated. Optimal range for " + trafficLevel + " traffic (" + finishType + ") is " + mn + "–" + mx + " coats. Add " + (mn - cc) + " coat(s) before next burnish.";
        } else if (cc <= mx) {
            action = "maintain";
            notes  = "Coat count is within optimal range (" + mn + "–" + mx + ") for " + trafficLevel + " traffic. Strip cycle triggered at " + trigger + " coats (" + toTrigger + " remaining). Continue scheduled program.";
        } else if (cc < trigger) {
            action = "plan_strip";
            notes  = "Coat count exceeds optimal range. Schedule strip-and-refinish within next maintenance cycle. " + toTrigger + " coats remaining before strip trigger.";
        } else {
            action = "strip_now";
            notes  = "Strip trigger reached (" + cc + " coats). Full strip cycle required. Expect " + stripDiff + " strip (" + stripTime + " min/1,000 sq ft).";
        }

        return new CoatCountResult(
            finishType, trafficLevel, cc,
            new BurnishResponse(gi, g1, g3, burnishRating(g3), HEAT_RISK_LABELS[hri]),
            new RepairabilityResult(score, spotViable, stripReq, stripDiff, stripTime),
            new Recommendation(action, mn, mx, toTrigger, notes)
        );
    }

    /**
     * Assess COF compliance for a finished VCT floor.
     *
     * @param finishType "acrylic_zinc" | "acrylic_no_metal" | "high_solids"
     * @param coatCount  current coat count
     * @param zoneType   "dry_general" | "wet_general" | "accessible_route" | "healthcare_wet"
     * @return CofResult
     */
    public static CofResult assessCof(String finishType, int coatCount, String zoneType) {
        int cc = coatCount;

        Map<Integer, double[]> ftData = COF_DATA.get(finishType);
        if (ftData == null) throw new IllegalArgumentException("Unknown finishType: " + finishType);
        int ckey = clampKey(ftData, cc);
        double[] cd = ftData.get(ckey);
        double dry = cd[0], wet = cd[1];

        boolean highZone  = zoneType.equals("accessible_route") || zoneType.equals("healthcare_wet");
        double wetThresh  = highZone ? 0.60 : 0.50;
        double diff       = wet - wetThresh;

        String slipRisk;
        if      (diff >= 0.08)  slipRisk = "low";
        else if (diff >= 0.02)  slipRisk = "medium";
        else if (diff >= -0.02) slipRisk = "medium_high";
        else if (diff >= -0.08) slipRisk = "high";
        else                     slipRisk = "very_high";

        boolean thresholdMet = highZone ? wet >= 0.60 : wet >= 0.50;
        String actionRequired;
        if      (thresholdMet && dry >= 0.50) actionRequired = "none";
        else if (dry >= 0.50 && wet >= 0.44)  actionRequired = "monitor";
        else if (cc >= 9)                      actionRequired = "strip_and_retreat";
        else                                   actionRequired = "anti_slip_treatment_required";

        return new CofResult(
            finishType, cc, zoneType,
            Math.round(dry * 100.0) / 100.0,
            Math.round(wet * 100.0) / 100.0,
            dry >= 0.50, wet >= 0.50, dry >= 0.60, wet >= 0.60,
            slipRisk, actionRequired
        );
    }

    /** Overload with default zoneType = "dry_general" */
    public static CofResult assessCof(String finishType, int coatCount) {
        return assessCof(finishType, coatCount, "dry_general");
    }
}
