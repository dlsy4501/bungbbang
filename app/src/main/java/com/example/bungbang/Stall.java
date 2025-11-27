package com.example.bungbang;

import com.naver.maps.geometry.LatLng;
import com.naver.maps.map.overlay.Marker;

public class Stall {

    public String id;
    public String name;       // 노점 이름
    public String category;   // 붕어빵 / 타코야끼 / 호떡 / 국화빵 등

    // UGC 상태값들
    public boolean isOpen = true;          // 영업 중 / 휴업
    public String stockStatus = "정보 없음"; // 재고 상태
    public String crowdLevel = "정보 없음";  // 혼잡도

    public LatLng position;
    public Marker marker;    // 이 노점과 연결된 지도 마커
}
