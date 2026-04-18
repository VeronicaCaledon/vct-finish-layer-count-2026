'use strict';

/**
 * VCT Finish Layer Count 2026 — JavaScript Engine
 * Burnishing response, repairability, and COF/slip compliance calculator.
 *
 * Reference: https://www.binx.ca/guides/vct-finish-layer-count-optimization-2026.pdf
 * Published by Binx Professional Cleaning, North Bay and Sudbury, Ontario.
 */

const BURNISH_DATA = {
  acrylic_zinc: {
    1:  [12, 18, 22, 0],  2:  [22, 30, 34, 0],  3:  [34, 52, 60, 0],
    4:  [42, 64, 74, 0],  5:  [48, 72, 82, 0],  6:  [52, 78, 88, 0],
    7:  [54, 80, 90, 0],  8:  [54, 80, 89, 1],  9:  [53, 79, 87, 1],
    10: [51, 75, 82, 2], 11:  [48, 68, 74, 2], 12:  [44, 60, 66, 2],
    13: [40, 54, 59, 3], 14:  [38, 50, 55, 3],
  },
  acrylic_no_metal: {
    1:  [10, 15, 18, 0],  2:  [18, 26, 30, 0],  3:  [28, 44, 52, 0],
    4:  [36, 56, 66, 0],  5:  [42, 64, 74, 0],  6:  [44, 68, 78, 0],
    7:  [46, 70, 80, 0],  8:  [44, 68, 76, 1],  9:  [42, 64, 72, 1],
    10: [40, 60, 66, 2], 11:  [36, 54, 58, 2], 12:  [32, 46, 50, 3],
  },
  high_solids: {
    1:  [18, 26, 30, 0],  2:  [30, 48, 58, 0],  3:  [46, 70, 82, 0],
    4:  [54, 82, 92, 0],  5:  [56, 84, 94, 1],  6:  [54, 80, 88, 1],
    7:  [50, 72, 80, 2],  8:  [46, 66, 72, 2],  9:  [40, 56, 62, 3],
    10: [34, 48, 52, 3],
  },
};

const OPTIMAL_RANGES = {
  acrylic_zinc_low:      [3, 5,  8],
  acrylic_zinc_medium:   [5, 6,  9],
  acrylic_zinc_high:     [6, 7, 10],
  acrylic_zinc_extreme:  [7, 7, 10],
  acrylic_no_metal_low:  [3, 4,  8],
  acrylic_no_metal_medium:[5, 6, 9],
  acrylic_no_metal_high: [6, 7, 10],
  acrylic_no_metal_extreme:[6, 7, 10],
  high_solids_low:       [2, 3,  6],
  high_solids_medium:    [3, 4,  7],
  high_solids_high:      [4, 5,  8],
  high_solids_extreme:   [4, 5,  8],
};

const REPAIR_SCORES = {
  1:  [1,  false, true,  'easy',      18],
  2:  [3,  false, true,  'easy',      20],
  3:  [6,  true,  false, 'easy',      22],
  4:  [8,  true,  false, 'easy',      24],
  5:  [9,  true,  false, 'easy',      26],
  6:  [9,  true,  false, 'moderate',  30],
  7:  [8,  true,  false, 'moderate',  34],
  8:  [6,  true,  false, 'moderate',  38],
  9:  [4,  false, true,  'hard',      45],
  10: [2,  false, true,  'hard',      52],
  11: [2,  false, true,  'very_hard', 60],
  12: [1,  false, true,  'very_hard', 65],
  13: [1,  false, true,  'extreme',   78],
  14: [1,  false, true,  'extreme',   85],
  15: [1,  false, true,  'extreme',  100],
};

const COF_DATA = {
  acrylic_zinc: {
    0: [0.62, 0.55], 1: [0.58, 0.50], 2: [0.56, 0.47], 3: [0.55, 0.45],
    4: [0.54, 0.44], 5: [0.52, 0.42], 6: [0.51, 0.40], 7: [0.50, 0.39],
    8: [0.49, 0.37], 9: [0.48, 0.36], 10:[0.47, 0.35],
  },
  acrylic_no_metal: {
    0: [0.63, 0.56], 1: [0.60, 0.52], 2: [0.58, 0.50], 3: [0.57, 0.48],
    4: [0.56, 0.47], 5: [0.54, 0.45], 6: [0.53, 0.43], 7: [0.51, 0.41],
    8: [0.50, 0.39], 9: [0.49, 0.38], 10:[0.48, 0.37],
  },
  high_solids: {
    0: [0.62, 0.55], 1: [0.57, 0.49], 2: [0.55, 0.46], 3: [0.53, 0.43],
    4: [0.51, 0.41], 5: [0.50, 0.39], 6: [0.49, 0.37], 7: [0.47, 0.35],
    8: [0.46, 0.34],
  },
};

const HEAT_RISK_LABELS = ['low', 'medium', 'high', 'very_high'];

function _clampKey(obj, n) {
  const keys = Object.keys(obj).map(Number).sort((a, b) => a - b);
  return keys.reduce((prev, curr) =>
    Math.abs(curr - n) < Math.abs(prev - n) ? curr : prev
  );
}

function _burnishRating(g3) {
  if (g3 >= 85) return 'excellent';
  if (g3 >= 70) return 'good';
  if (g3 >= 55) return 'fair';
  return 'poor';
}

/**
 * Assess a VCT finish coat count program.
 * @param {Object} opts
 * @param {string} opts.finishType - 'acrylic_zinc' | 'acrylic_no_metal' | 'high_solids'
 * @param {string} opts.trafficLevel - 'low' | 'medium' | 'high' | 'extreme'
 * @param {number} opts.coatCount - current number of finish coats
 * @returns {Object} result with burnishResponse, repairability, recommendation
 */
function assessCoatCount({ finishType, trafficLevel, coatCount }) {
  const ft = finishType;
  const tl = trafficLevel;
  const cc = Math.round(coatCount);

  const ftData = BURNISH_DATA[ft];
  if (!ftData) throw new Error(`Unknown finishType: ${ft}`);
  const bKey = _clampKey(ftData, cc);
  const [gi, g1, g3, hri] = ftData[bKey];

  const repKey = Math.min(Math.max(cc, 1), 15);
  const rKey = _clampKey(REPAIR_SCORES, repKey);
  const [score, spotViable, stripRequired, stripDiff, stripTime] = REPAIR_SCORES[rKey];

  const optKey = `${ft}_${tl}`;
  const [mn, mx, trigger] = OPTIMAL_RANGES[optKey] || [4, 7, 10];
  const toTrigger = Math.max(0, trigger - cc);

  let action, notes;
  if (cc < mn) {
    action = 'add_coats';
    notes = `Floor is under-coated. Optimal range for ${tl} traffic (${ft.replace(/_/g,' ')}) is ${mn}–${mx} coats. Add ${mn - cc} coat(s) before next burnish. Apply anti-slip treatment in all wet zones after recoating.`;
  } else if (cc <= mx) {
    action = 'maintain';
    notes = `Coat count is within optimal range (${mn}–${mx}) for ${tl} traffic. Strip cycle triggered at ${trigger} coats (${toTrigger} coats remaining). Continue scheduled recoat and burnish program.`;
  } else if (cc < trigger) {
    action = 'plan_strip';
    notes = `Coat count exceeds optimal range. Schedule strip-and-refinish within next maintenance cycle. Strip trigger is ${trigger} coats (${toTrigger} coats remaining). Scuff-sand before any recoat.`;
  } else {
    action = 'strip_now';
    notes = `Strip trigger reached or exceeded (${cc} coats). Full strip cycle required before any further coats. Expect ${stripDiff} strip (${stripTime} min/1,000 sq ft). Post-strip pH check and tile inspection mandatory.`;
  }

  return {
    finishType: ft,
    trafficLevel: tl,
    coatCount: cc,
    burnishResponse: {
      glossInitial: gi,
      gloss1pass: g1,
      gloss3pass: g3,
      rating: _burnishRating(g3),
      heatRisk: HEAT_RISK_LABELS[hri],
    },
    repairability: {
      score,
      spotRepairViable: spotViable,
      stripRequired,
      stripDifficulty: stripDiff,
      stripTimePer1000sqft: stripTime,
    },
    recommendation: {
      action,
      optimalRange: [mn, mx],
      coatsToStripTrigger: toTrigger,
      notes,
    },
  };
}

/**
 * Assess COF compliance for a finished VCT floor.
 * @param {Object} opts
 * @param {string} opts.finishType - finish formulation
 * @param {number} opts.coatCount - current coat count
 * @param {string} [opts.zoneType='dry_general'] - zone type for threshold selection
 * @returns {Object} COF values and compliance status
 */
function assessCof({ finishType, coatCount, zoneType = 'dry_general' }) {
  const ft = finishType;
  const cc = Math.round(coatCount);
  const zt = zoneType;

  const ftData = COF_DATA[ft];
  if (!ftData) throw new Error(`Unknown finishType: ${ft}`);
  const cKey = _clampKey(ftData, cc);
  const [dry, wet] = ftData[cKey];

  const passesOshaDry    = dry >= 0.50;
  const passesNfpaWet    = wet >= 0.50;
  const passesCsa        = dry >= 0.60;
  const passesObc        = wet >= 0.60;

  const wetThresh = ['accessible_route', 'healthcare_wet'].includes(zt) ? 0.60 : 0.50;
  const diff = wet - wetThresh;
  let slipRisk;
  if (diff >= 0.08)       slipRisk = 'low';
  else if (diff >= 0.02)  slipRisk = 'medium';
  else if (diff >= -0.02) slipRisk = 'medium_high';
  else if (diff >= -0.08) slipRisk = 'high';
  else                    slipRisk = 'very_high';

  let actionRequired;
  const thresholdMet = ['accessible_route', 'healthcare_wet'].includes(zt) ? wet >= 0.60 : wet >= 0.50;
  if (thresholdMet && dry >= 0.50)          actionRequired = 'none';
  else if (dry >= 0.50 && wet >= 0.44)      actionRequired = 'monitor';
  else if (cc >= 9)                         actionRequired = 'strip_and_retreat';
  else                                      actionRequired = 'anti_slip_treatment_required';

  return {
    finishType: ft,
    coatCount: cc,
    zoneType: zt,
    staticCofDry: Math.round(dry * 100) / 100,
    staticCofWet: Math.round(wet * 100) / 100,
    passesOshaDry,
    passesNfpaWet,
    passesCsaAccessible: passesCsa,
    passesObcHealthcare: passesObc,
    slipRiskRating: slipRisk,
    actionRequired,
  };
}

module.exports = {
  assessCoatCount,
  assessCof,
  FinishType: { ACRYLIC_ZINC: 'acrylic_zinc', ACRYLIC_NO_METAL: 'acrylic_no_metal', HIGH_SOLIDS: 'high_solids' },
  TrafficLevel: { LOW: 'low', MEDIUM: 'medium', HIGH: 'high', EXTREME: 'extreme' },
  ZoneType: { DRY_GENERAL: 'dry_general', WET_GENERAL: 'wet_general', ACCESSIBLE_ROUTE: 'accessible_route', HEALTHCARE_WET: 'healthcare_wet' },
};
