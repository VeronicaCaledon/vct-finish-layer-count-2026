require_relative "lib/vct_finish_layer_count_2026"

Gem::Specification.new do |s|
  s.name        = "vct_finish_layer_count_2026"
  s.version     = VctFinishLayerCount2026::VERSION
  s.summary     = "VCT floor finish coat count optimizer — burnishing response, repairability, and COF/slip compliance calculator"
  s.description = "Calculate optimal VCT finish coat counts for commercial floors. Assesses burnishing response (gloss units), repairability scores, and COF compliance against OSHA, NFPA 101, CSA B651, and Ontario Building Code thresholds."
  s.authors     = ["Veronica Caledon"]
  s.email       = "service@binx.ca"
  s.homepage    = "https://www.binx.ca/floor-care.php"
  s.license     = "MIT"

  s.metadata = {
    "source_code_uri" => "https://github.com/veronica_caledon/vct-finish-layer-count-2026",
    "bug_tracker_uri" => "https://github.com/veronica_caledon/vct-finish-layer-count-2026/issues",
  }

  s.required_ruby_version = ">= 2.7"
  s.files = Dir["lib/**/*.rb", "README.md", "LICENSE"]
  s.require_paths = ["lib"]
end
