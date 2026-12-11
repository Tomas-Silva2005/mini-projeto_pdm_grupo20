package pt.ubi.pdm.boleiasubi.ui.common;

import java.util.ArrayList;
import java.util.List;
import pt.ubi.pdm.boleiasubi.data.remote.LocationSearchResult;

public class UbiLandmarks {

    public static List<LocationSearchResult> getLocalLandmarks(String query) {
        List<LocationSearchResult> list = new ArrayList<>();
        String q = query != null ? query.toLowerCase().trim() : "";

        addLandmark(list, "UBI - Pólo I (Engenharia e Artes, Covilhã)", 40.2804021, -7.5041910);
        addLandmark(list, "UBI - Pólo II (Ciências Sociais e Humanas, Covilhã)", 40.2750000, -7.5080000);
        addLandmark(list, "UBI - Pólo IV (Ciências da Saúde, Covilhã)", 40.2670000, -7.5120000);
        addLandmark(list, "Serra Shopping (Covilhã)", 40.2785000, -7.5150000);
        addLandmark(list, "Jardim do Lago (Covilhã)", 40.2830000, -7.5010000);
        addLandmark(list, "Centro Hospitalar da Cova da Beira (Hospital da Covilhã)", 40.2650000, -7.5100000);
        addLandmark(list, "Estação de Caminhos de Ferro da Covilhã", 40.2790000, -7.4950000);
        addLandmark(list, "Torre / Estância de Ski (Serra da Estrela)", 40.3200000, -7.6100000);
        addLandmark(list, "Fundão (Centro)", 40.1400000, -7.4900000);
        addLandmark(list, "Guarda (Centro / ESTG)", 40.5364000, -7.2683000);

        if (q.isEmpty()) return list;

        List<LocationSearchResult> filtered = new ArrayList<>();
        for (LocationSearchResult item : list) {
            if (item.getDisplayName().toLowerCase().contains(q)) {
                filtered.add(item);
            }
        }
        return filtered.isEmpty() ? list : filtered;
    }

    private static void addLandmark(List<LocationSearchResult> list, String name, double lat, double lon) {
        list.add(new LocationSearchResult(name, lat, lon));
    }
}
