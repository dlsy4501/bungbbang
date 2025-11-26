package com.example.bungbang;

public class Store {
    // 가게 정보 필드
    private String name; // 여기에 세미콜론(;)을 추가했습니다.
    private String typeName; // 예: "붕어빵"
    private double latitude;
    private double longitude;
    private String description;
    private String openHours;
    private String priceInfo;
    private StoreType type; // Enum 타입

    // Enum: 가게 종류를 상수로 관리 (public으로 선언해야 외부에서 접근 가능)
    public enum StoreType {
        BUNGBANG, TAKOYAKI, HODDUK, FLOWERBANG
    }

    // 생성자
    public Store(String name, String typeName, double latitude, double longitude, String description, String openHours, String priceInfo, StoreType type) {
        this.name = name;
        this.typeName = typeName;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
        this.openHours = openHours;
        this.priceInfo = priceInfo;
        this.type = type;
    }

    // Getter 메소드들
    public String getName() { return name; }
    public String getTypeName() { return typeName; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getDescription() { return description; }
    public String getOpenHours() { return openHours; }
    public String getPriceInfo() { return priceInfo; }
    public StoreType getType() { return type; }
}
