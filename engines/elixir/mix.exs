defmodule VctFinishLayerCount2026.MixProject do
  use Mix.Project

  def project do
    [
      app: :vct_finish_layer_count_2026,
      version: "0.1.0",
      elixir: "~> 1.12",
      start_permanent: Mix.env() == :prod,
      description: description(),
      package: package(),
      deps: deps(),
      name: "VctFinishLayerCount2026",
      source_url: "https://github.com/veronica_caledon/vct-finish-layer-count-2026",
      homepage_url: "https://www.binx.ca/floor-care.php",
      docs: [main: "VctFinishLayerCount2026"]
    ]
  end

  def application, do: [extra_applications: [:logger]]

  defp deps do
    [
      {:ex_doc, ">= 0.0.0", only: :dev, runtime: false}
    ]
  end

  defp description do
    "VCT floor finish coat count optimizer — burnishing response, repairability, and COF/slip compliance calculator for commercial VCT maintenance programs."
  end

  defp package do
    [
      name: "vct_finish_layer_count_2026",
      maintainers: ["Veronica Caledon"],
      licenses: ["MIT"],
      links: %{
        "Homepage" => "https://www.binx.ca/floor-care.php",
        "GitHub"   => "https://github.com/veronica_caledon/vct-finish-layer-count-2026"
      },
      files: ~w(lib mix.exs README.md LICENSE)
    ]
  end
end
