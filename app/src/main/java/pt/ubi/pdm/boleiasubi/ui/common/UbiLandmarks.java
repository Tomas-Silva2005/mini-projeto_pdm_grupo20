package pt.ubi.pdm.boleiasubi.ui.common;

import java.util.ArrayList;
import java.util.List;
import pt.ubi.pdm.boleiasubi.data.remote.LocationSearchResult;

public class UbiLandmarks {

    public static class LandmarkInfo {
        private final String name;
        private final String officialQuery;
        private final double lat;
        private final double lon;

        public LandmarkInfo(String name, String officialQuery, double lat, double lon) {
            this.name = name;
            this.officialQuery = officialQuery;
            this.lat = lat;
            this.lon = lon;
        }

        public String getName() { return name; }
        public String getOfficialQuery() { return officialQuery; }
        public double getLat() { return lat; }
        public double getLon() { return lon; }

        public LocationSearchResult toSearchResult() {
            return new LocationSearchResult(name + " (" + officialQuery + ")", lat, lon);
        }
    }

    private static final List<LandmarkInfo> ORDERED_LANDMARKS = new ArrayList<>();

    static {
        ORDERED_LANDMARKS.add(new LandmarkInfo("Pólo I – Goldra (Reitoria / Edifício Principal)", "Rua Marquês d'Ávila e Bolama, 6201-001 Covilhã", 40.27891, -7.50570));
        ORDERED_LANDMARKS.add(new LandmarkInfo("Faculdade de Engenharia (Pólo I)", "Calçada Fonte do Lameiro, 6200-358 Covilhã", 40.27982, -7.50854));
        ORDERED_LANDMARKS.add(new LandmarkInfo("Pólo II – Santo António (Reitoria e SAS)", "Convento de Santo António, 6201-001 Covilhã", 40.28475, -7.50280));
        ORDERED_LANDMARKS.add(new LandmarkInfo("Pólo III – Ciências da Saúde", "Avenida Infante D. Henrique, 6200-506 Covilhã", 40.26620, -7.51350));
        ORDERED_LANDMARKS.add(new LandmarkInfo("Pólo IV – Ciências Sociais e Humanas", "Estrada do Sineiro, 6200-209 Covilhã", 40.27250, -7.51100));

        ORDERED_LANDMARKS.add(new LandmarkInfo("Serra Shopping", "Avenida da Anil, 6200-502 Covilhã", 40.27650, -7.51800));
        ORDERED_LANDMARKS.add(new LandmarkInfo("Jardim do Lago", "Alameda Europa, 6200-001 Covilhã", 40.28420, -7.50250));
        ORDERED_LANDMARKS.add(new LandmarkInfo("Centro Hospitalar da Cova da Beira", "Quinta do Alvito, 6200-251 Covilhã", 40.26500, -7.51000));
        ORDERED_LANDMARKS.add(new LandmarkInfo("Estação Ferroviária da Covilhã", "Largo da Estação, 6200-001 Covilhã", 40.27900, -7.49500));
        ORDERED_LANDMARKS.add(new LandmarkInfo("Torre (Serra da Estrela)", "Torre, 6200-000 Serra da Estrela", 40.32000, -7.61000));
        ORDERED_LANDMARKS.add(new LandmarkInfo("Fundão (Centro)", "Praça do Município, 6230-338 Fundão", 40.14000, -7.49000));
        ORDERED_LANDMARKS.add(new LandmarkInfo("Guarda (Centro / ESTG)", "Guarda, Portugal", 40.53640, -7.26830));
    }

    public static List<LandmarkInfo> getAllLandmarks() {
        return new ArrayList<>(ORDERED_LANDMARKS);
    }

    public static List<LandmarkInfo> searchLandmarks(String query) {
        List<LandmarkInfo> matches = new ArrayList<>();
        if (query == null || query.trim().isEmpty()) {
            return getAllLandmarks();
        }

        String q = query.toLowerCase().trim();
        for (LandmarkInfo info : ORDERED_LANDMARKS) {
            String nameLower = info.getName().toLowerCase();
            String queryLower = info.getOfficialQuery().toLowerCase();
            if (nameLower.contains(q) || queryLower.contains(q)) {
                matches.add(info);
            }
        }
        return matches;
    }

    public static LandmarkInfo findExactMatch(String nameOrQuery) {
        if (nameOrQuery == null) return null;
        String q = nameOrQuery.toLowerCase().trim();
        for (LandmarkInfo info : ORDERED_LANDMARKS) {
            if (info.getName().equalsIgnoreCase(nameOrQuery) ||
                info.getOfficialQuery().equalsIgnoreCase(nameOrQuery) ||
                info.getName().toLowerCase().startsWith(q)) {
                return info;
            }
        }
        return null;
    }

    public static List<LocationSearchResult> getLocalLandmarksAsResults(String query) {
        List<LocationSearchResult> results = new ArrayList<>();
        List<LandmarkInfo> matches = searchLandmarks(query);
        for (LandmarkInfo info : matches) {
            results.add(info.toSearchResult());
        }
        return results;
    }

    public static List<LocationSearchResult> getLocalLandmarks(String query) {
        return getLocalLandmarksAsResults(query);
    }

    public static String getOfficialQuery(String landmarkName) {
        LandmarkInfo info = findExactMatch(landmarkName);
        return info != null ? info.getOfficialQuery() : (landmarkName != null ? landmarkName : "");
    }
}
