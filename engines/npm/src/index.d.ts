export type FinishTypeValue = 'acrylic_zinc' | 'acrylic_no_metal' | 'high_solids';
export type TrafficLevelValue = 'low' | 'medium' | 'high' | 'extreme';
export type ZoneTypeValue = 'dry_general' | 'wet_general' | 'accessible_route' | 'healthcare_wet';
export type BurnishRating = 'poor' | 'fair' | 'good' | 'excellent';
export type HeatRisk = 'low' | 'medium' | 'high' | 'very_high';
export type StripDifficulty = 'easy' | 'moderate' | 'hard' | 'very_hard' | 'extreme';
export type RecommendedAction = 'add_coats' | 'maintain' | 'plan_strip' | 'strip_now';
export type SlipRisk = 'low' | 'medium' | 'medium_high' | 'high' | 'very_high';
export type CofAction = 'none' | 'monitor' | 'anti_slip_treatment_required' | 'strip_and_retreat';

export interface BurnishResponse { glossInitial: number; gloss1pass: number; gloss3pass: number; rating: BurnishRating; heatRisk: HeatRisk; }
export interface RepairabilityResult { score: number; spotRepairViable: boolean; stripRequired: boolean; stripDifficulty: StripDifficulty; stripTimePer1000sqft: number; }
export interface Recommendation { action: RecommendedAction; optimalRange: [number, number]; coatsToStripTrigger: number; notes: string; }
export interface CoatCountResult { finishType: FinishTypeValue; trafficLevel: TrafficLevelValue; coatCount: number; burnishResponse: BurnishResponse; repairability: RepairabilityResult; recommendation: Recommendation; }
export interface CofResult { finishType: FinishTypeValue; coatCount: number; zoneType: ZoneTypeValue; staticCofDry: number; staticCofWet: number; passesOshaDry: boolean; passesNfpaWet: boolean; passesCsaAccessible: boolean; passesObcHealthcare: boolean; slipRiskRating: SlipRisk; actionRequired: CofAction; }

export declare function assessCoatCount(opts: { finishType: FinishTypeValue; trafficLevel: TrafficLevelValue; coatCount: number }): CoatCountResult;
export declare function assessCof(opts: { finishType: FinishTypeValue; coatCount: number; zoneType?: ZoneTypeValue }): CofResult;
export declare const FinishType: { ACRYLIC_ZINC: 'acrylic_zinc'; ACRYLIC_NO_METAL: 'acrylic_no_metal'; HIGH_SOLIDS: 'high_solids' };
export declare const TrafficLevel: { LOW: 'low'; MEDIUM: 'medium'; HIGH: 'high'; EXTREME: 'extreme' };
export declare const ZoneType: { DRY_GENERAL: 'dry_general'; WET_GENERAL: 'wet_general'; ACCESSIBLE_ROUTE: 'accessible_route'; HEALTHCARE_WET: 'healthcare_wet' };
