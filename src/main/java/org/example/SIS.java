package org.example;



import org.apache.sis.referencing.CommonCRS;
import org.apache.sis.referencing.GeodeticCalculator;
import org.opengis.referencing.crs.GeographicCRS;

public class SIS {
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        GeographicCRS crs = CommonCRS.WGS84.geographic();
        GeodeticCalculator calculator = GeodeticCalculator.create(crs);
        calculator.setStartGeographicPoint(lat1, lon1);
        calculator.setEndGeographicPoint(lat2, lon2);
        return calculator.getGeodesicDistance();
    }
}
