package model;

public class City {
    public final String name; // raw file name e.g. "Khan_Younis"
    public final double lat, lon;

    public City(String name, double lat, double lon) {
        this.name = name;
        this.lat = lat;
        this.lon = lon;
    }

    // Haversine distance in km — computed at runtime, never pre-stored
    public double distanceTo(City other) {
        double R = 6371.0;
        double dLat = Math.toRadians(other.lat - this.lat);
        double dLon = Math.toRadians(other.lon - this.lon);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(this.lat)) * Math.cos(Math.toRadians(other.lat))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    // display label: strip INT_ prefix for intersections, replace _ with space
    public String displayName() {
        if (name.startsWith("INT_")) return name.substring(4).replace("_", " ");
        return name.replace("_", " ");
    }

    @Override
    public String toString() { return displayName(); }
}
