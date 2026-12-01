package awesomegarn.presentation.core;

import awesomegarn.domain.Statistics;
import awesomegarn.domain.Yarn;
import awesomegarn.domain.Material;

import java.util.List;
import java.util.EnumMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.Comparator;
import java.text.Collator;
import java.util.Locale;

/** Udregner statistikken (FK-12) ud fra beholdningen. Beregnes på ny, hver gang statistikfanen åbnes. */
public class StatisticsCalculator {

    /**
     * Antal garntyper (= antal Yarn-poster), samlet antal nøgler, samlet vægt og pr. materiale:
     * antal typer, antal nøgler og procent af typer. Kun materialer med mindst én type tages med,
     * sorteret med flest typer først. Procenterne skal udregnes, ikke hardcodes.
     */
    public Statistics calculate(List<Yarn> yarns) {
        int types = yarns.size();
        int skeins = 0;
        double weight = 0;
        Map<Material, int[]> counts = new EnumMap<>(Material.class);
        for (Yarn yarn : yarns) {
            skeins += yarn.getNumberOfSkeins();
            weight += yarn.getWeight();
            counts.computeIfAbsent(yarn.getMaterial(), key -> new int[2])[0]++;
            counts.get(yarn.getMaterial())[1] += yarn.getNumberOfSkeins();
        }
        List<Statistics.MaterialStat> materialStats = new ArrayList<>();
        for (Map.Entry<Material, int[]> entry : counts.entrySet()) {
            double percent = types == 0 ? 0 : entry.getValue()[0] * 100.0 / types;
            materialStats.add(new Statistics.MaterialStat(entry.getKey(), entry.getValue()[0], entry.getValue()[1], percent));
        }
        materialStats.sort(Comparator
                .comparingInt(Statistics.MaterialStat::getYarnTypes).reversed()
                .thenComparing(stat -> stat.getMaterial().getLabel(), Collator.getInstance(Locale.forLanguageTag("da-DK"))));
        return new Statistics(types, skeins, weight, materialStats);
    }
}
