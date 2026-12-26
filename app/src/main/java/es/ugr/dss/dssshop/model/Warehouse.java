package es.ugr.dss.dssshop.model;

/**
 * Almacén de la tienda con su posición, tal como lo devuelve el servidor en api/warehouses.
 * Gson rellena los campos por su nombre, así que deben coincidir con el JSON.
 */
public final class Warehouse {

    private final String name;
    private final String city;
    private final double latitude;
    private final double longitude;

    public Warehouse(String name, String city, double latitude, double longitude) {
        this.name = name;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public String getName() { return name; }

    public String getCity() { return city; }

    public double getLatitude() { return latitude; }

    public double getLongitude() { return longitude; }
}
