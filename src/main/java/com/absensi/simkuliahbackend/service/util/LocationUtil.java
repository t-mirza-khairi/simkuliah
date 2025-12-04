package com.absensi.simkuliahbackend.service.util;

public final class LocationUtil {

    private static final int EARTH_RADIUS_METERS = 6371000;

    /**
     * Menghitung jarak antara dua titik GPS dalam meter menggunakan formula Haversine.
     *
     * @param lat1 Lintang titik pertama (dari request mahasiswa)
     * @param lon1 Bujur titik pertama (dari request mahasiswa)
     * @param lat2 Lintang titik kedua (dari jadwal kelas)
     * @param lon2 Bujur titik kedua (dari jadwal kelas)
     * @return Jarak dalam meter.
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2){
        var dLat = Math.toRadians(lat2-lat1);
        var dLon = Math.toRadians(lon2-lon1);

        lat1 = Math.toRadians(lat1);
        lat2 = Math.toRadians(lat2);

        var a = Math.pow(Math.sin(dLat / 2), 2) +
            Math.pow(Math.sin(dLon / 2), 2) * Math.cos(lat1) * Math.cos(lat2);

        var c = 2 * Math.asin(Math.sqrt(a));

        return EARTH_RADIUS_METERS * c;
    }
}
