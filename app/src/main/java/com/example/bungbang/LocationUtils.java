package com.example.bungbang; // 본인의 패키지 이름에 맞게 설정됩니다.

import android.location.Location;
import java.util.Locale;

public class LocationUtils {

    /**
     * 두 지점 간의 거리를 미터(m) 단위로 계산합니다.
     * @param lat1 지점 1의 위도
     * @param lon1 지점 1의 경도
     * @param lat2 지점 2의 위도
     * @param lon2 지점 2의 경도
     * @return 두 지점 간의 거리(미터)
     */
    public static float calculateDistanceInMeters(double lat1, double lon1, double lat2, double lon2) {
        Location startPoint = new Location("point A");
        startPoint.setLatitude(lat1);
        startPoint.setLongitude(lon1);

        Location endPoint = new Location("point B");
        endPoint.setLatitude(lat2);
        endPoint.setLongitude(lon2);

        return startPoint.distanceTo(endPoint);
    }

    /**
     * 거리를 "---m" 또는 "---km" 형식의 문자열로 변환합니다.
     * 1000m 미만은 m 단위로, 1000m 이상은 km 단위(소수점 한 자리)로 표시합니다.
     * @param distanceInMeters 미터 단위의 거리
     * @return 형식화된 거리 문자열
     */
    public static String formatDistance(float distanceInMeters) {
        if (distanceInMeters < 1000) {
            return String.format(Locale.getDefault(), "%dm", (int) distanceInMeters);
        } else {
            float distanceInKm = distanceInMeters / 1000;
            return String.format(Locale.getDefault(), "%.1fkm", distanceInKm);
        }
    }
}
    