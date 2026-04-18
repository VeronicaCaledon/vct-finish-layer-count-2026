defmodule VctFinishLayerCount2026 do
  @moduledoc """
  VCT Finish Layer Count 2026 — Elixir Engine

  Burnishing response, repairability, and COF/slip compliance calculator
  for commercial VCT floor maintenance programs.

  Reference: https://www.binx.ca/guides/vct-finish-layer-count-optimization-2026.pdf
  """

  @burnish_data %{
    "acrylic_zinc" => %{
      1  => {12, 18, 22, 0},  2  => {22, 30, 34, 0},  3  => {34, 52, 60, 0},
      4  => {42, 64, 74, 0},  5  => {48, 72, 82, 0},  6  => {52, 78, 88, 0},
      7  => {54, 80, 90, 0},  8  => {54, 80, 89, 1},  9  => {53, 79, 87, 1},
      10 => {51, 75, 82, 2}, 11  => {48, 68, 74, 2}, 12  => {44, 60, 66, 2},
      13 => {40, 54, 59, 3}, 14  => {38, 50, 55, 3}
    },
    "acrylic_no_metal" => %{
      1  => {10, 15, 18, 0},  2  => {18, 26, 30, 0},  3  => {28, 44, 52, 0},
      4  => {36, 56, 66, 0},  5  => {42, 64, 74, 0},  6  => {44, 68, 78, 0},
      7  => {46, 70, 80, 0},  8  => {44, 68, 76, 1},  9  => {42, 64, 72, 1},
      10 => {40, 60, 66, 2}, 11  => {36, 54, 58, 2}, 12  => {32, 46, 50, 3}
    },
    "high_solids" => %{
      1  => {18, 26, 30, 0},  2  => {30, 48, 58, 0},  3  => {46, 70, 82, 0},
      4  => {54, 82, 92, 0},  5  => {56, 84, 94, 1},  6  => {54, 80, 88, 1},
      7  => {50, 72, 80, 2},  8  => {46, 66, 72, 2},  9  => {40, 56, 62, 3},
      10 => {34, 48, 52, 3}
    }
  }

  @optimal_ranges %{
    {"acrylic_zinc",     "low"}     => {3, 5,  8},
    {"acrylic_zinc",     "medium"}  => {5, 6,  9},
    {"acrylic_zinc",     "high"}    => {6, 7, 10},
    {"acrylic_zinc",     "extreme"} => {7, 7, 10},
    {"acrylic_no_metal", "low"}     => {3, 4,  8},
    {"acrylic_no_metal", "medium"}  => {5, 6,  9},
    {"acrylic_no_metal", "high"}    => {6, 7, 10},
    {"acrylic_no_metal", "extreme"} => {6, 7, 10},
    {"high_solids",      "low"}     => {2, 3,  6},
    {"high_solids",      "medium"}  => {3, 4,  7},
    {"high_solids",      "high"}    => {4, 5,  8},
    {"high_solids",      "extreme"} => {4, 5,  8}
  }

  @repair_scores %{
    1  => {1,  false, true,  "easy",      18},
    2  => {3,  false, true,  "easy",      20},
    3  => {6,  true,  false, "easy",      22},
    4  => {8,  true,  false, "easy",      24},
    5  => {9,  true,  false, "easy",      26},
    6  => {9,  true,  false, "moderate",  30},
    7  => {8,  true,  false, "moderate",  34},
    8  => {6,  true,  false, "moderate",  38},
    9  => {4,  false, true,  "hard",      45},
    10 => {2,  false, true,  "hard",      52},
    11 => {2,  false, true,  "very_hard", 60},
    12 => {1,  false, true,  "very_hard", 65},
    13 => {1,  false, true,  "extreme",   78},
    14 => {1,  false, true,  "extreme",   85},
    15 => {1,  false, true,  "extreme",  100}
  }

  @heat_risk_labels ~w[low medium high very_high]

  @cof_data %{
    "acrylic_zinc" => %{
      0  => {0.62, 0.55}, 1  => {0.58, 0.50}, 2  => {0.56, 0.47}, 3  => {0.55, 0.45},
      4  => {0.54, 0.44}, 5  => {0.52, 0.42}, 6  => {0.51, 0.40}, 7  => {0.50, 0.39},
      8  => {0.49, 0.37}, 9  => {0.48, 0.36}, 10 => {0.47, 0.35}
    },
    "acrylic_no_metal" => %{
      0  => {0.63, 0.56}, 1  => {0.60, 0.52}, 2  => {0.58, 0.50}, 3  => {0.57, 0.48},
      4  => {0.56, 0.47}, 5  => {0.54, 0.45}, 6  => {0.53, 0.43}, 7  => {0.51, 0.41},
      8  => {0.50, 0.39}, 9  => {0.49, 0.38}, 10 => {0.48, 0.37}
    },
    "high_solids" => %{
      0  => {0.62, 0.55}, 1  => {0.57, 0.49}, 2  => {0.55, 0.46}, 3  => {0.53, 0.43},
      4  => {0.51, 0.41}, 5  => {0.50, 0.39}, 6  => {0.49, 0.37}, 7  => {0.47, 0.35},
      8  => {0.46, 0.34}
    }
  }

  defp clamp_key(map, n) do
    map
    |> Map.keys()
    |> Enum.min_by(fn k -> abs(k - n) end)
  end

  defp burnish_rating(g3) when g3 >= 85, do: "excellent"
  defp burnish_rating(g3) when g3 >= 70, do: "good"
  defp burnish_rating(g3) when g3 >= 55, do: "fair"
  defp burnish_rating(_), do: "poor"

  @doc """
  Assess a VCT finish coat count program.

  ## Parameters
    - finish_type: "acrylic_zinc" | "acrylic_no_metal" | "high_solids"
    - traffic_level: "low" | "medium" | "high" | "extreme"
    - coat_count: integer

  ## Returns map with :burnish_response, :repairability, :recommendation keys
  """
  def assess_coat_count(finish_type, traffic_level, coat_count) do
    cc = round(coat_count)

    ft_data = Map.fetch!(@burnish_data, finish_type)
    bkey = clamp_key(ft_data, cc)
    {gi, g1, g3, hri} = ft_data[bkey]

    rep_cc = cc |> max(1) |> min(15)
    rkey = clamp_key(@repair_scores, rep_cc)
    {score, spot_viable, strip_required, strip_diff, strip_time} = @repair_scores[rkey]

    {mn, mx, trigger} = Map.get(@optimal_ranges, {finish_type, traffic_level}, {4, 7, 10})
    to_trigger = max(trigger - cc, 0)

    {action, notes} = cond do
      cc < mn ->
        {"add_coats",
         "Floor is under-coated. Optimal range for #{traffic_level} traffic (#{finish_type}) is #{mn}–#{mx} coats. Add #{mn - cc} coat(s) before next burnish."}
      cc <= mx ->
        {"maintain",
         "Coat count is within optimal range (#{mn}–#{mx}) for #{traffic_level} traffic. Strip cycle triggered at #{trigger} coats (#{to_trigger} remaining). Continue scheduled program."}
      cc < trigger ->
        {"plan_strip",
         "Coat count exceeds optimal range. Schedule strip-and-refinish within next maintenance cycle. #{to_trigger} coats remaining before strip trigger."}
      true ->
        {"strip_now",
         "Strip trigger reached (#{cc} coats). Full strip cycle required. Expect #{strip_diff} strip (#{strip_time} min/1,000 sq ft)."}
    end

    %{
      finish_type: finish_type,
      traffic_level: traffic_level,
      coat_count: cc,
      burnish_response: %{
        gloss_initial: gi,
        gloss_1pass: g1,
        gloss_3pass: g3,
        rating: burnish_rating(g3),
        heat_risk: Enum.at(@heat_risk_labels, hri)
      },
      repairability: %{
        score: score,
        spot_repair_viable: spot_viable,
        strip_required: strip_required,
        strip_difficulty: strip_diff,
        strip_time_per_1000sqft: strip_time
      },
      recommendation: %{
        action: action,
        optimal_range: {mn, mx},
        coats_to_strip_trigger: to_trigger,
        notes: notes
      }
    }
  end

  @doc """
  Assess COF compliance for a finished VCT floor.

  ## Parameters
    - finish_type: "acrylic_zinc" | "acrylic_no_metal" | "high_solids"
    - coat_count: integer
    - zone_type: "dry_general" | "wet_general" | "accessible_route" | "healthcare_wet" (default: "dry_general")
  """
  def assess_cof(finish_type, coat_count, zone_type \\ "dry_general") do
    cc = round(coat_count)

    ft_data = Map.fetch!(@cof_data, finish_type)
    ckey = clamp_key(ft_data, cc)
    {dry, wet} = ft_data[ckey]

    high_zone  = zone_type in ~w[accessible_route healthcare_wet]
    wet_thresh = if high_zone, do: 0.60, else: 0.50
    diff = wet - wet_thresh

    slip_risk = cond do
      diff >= 0.08  -> "low"
      diff >= 0.02  -> "medium"
      diff >= -0.02 -> "medium_high"
      diff >= -0.08 -> "high"
      true          -> "very_high"
    end

    threshold_met = if high_zone, do: wet >= 0.60, else: wet >= 0.50
    action_required = cond do
      threshold_met and dry >= 0.50 -> "none"
      dry >= 0.50 and wet >= 0.44   -> "monitor"
      cc >= 9                        -> "strip_and_retreat"
      true                           -> "anti_slip_treatment_required"
    end

    %{
      finish_type: finish_type,
      coat_count: cc,
      zone_type: zone_type,
      static_cof_dry: Float.round(dry, 2),
      static_cof_wet: Float.round(wet, 2),
      passes_osha_dry: dry >= 0.50,
      passes_nfpa_wet: wet >= 0.50,
      passes_csa_accessible: dry >= 0.60,
      passes_obc_healthcare: wet >= 0.60,
      slip_risk_rating: slip_risk,
      action_required: action_required
    }
  end
end
