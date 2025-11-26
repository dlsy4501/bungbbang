package com.example.bungbang;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.naver.maps.geometry.LatLng;
import com.naver.maps.map.CameraUpdate;
import com.naver.maps.map.MapFragment;
import com.naver.maps.map.NaverMap;
import com.naver.maps.map.OnMapReadyCallback;
import com.naver.maps.map.overlay.Marker;
import com.naver.maps.map.overlay.OverlayImage;
import com.naver.maps.map.util.FusedLocationSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    // --- 상수 ---
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1000;
    // 고정된 현재 위치 (위도, 경도)
    private static final double CURRENT_LATITUDE = 37.496884;
    private static final double CURRENT_LONGITUDE = 126.954413;

    // --- UI 뷰 ---
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private TextView tvTitle, tvType, tvHours, tvPrice, tvDesc, tvDistance;
    private View btnClose;
    private Chip cbBung, cbTako, cbHodduk, cbFlower;

    // --- 지도 관련 ---
    private FusedLocationSource locationSource;
    private NaverMap naverMap;

    // --- 데이터 및 마커 리스트 ---
    private final List<Marker> bungMarkers = new ArrayList<>();
    private final List<Marker> takoMarkers = new ArrayList<>();
    private final List<Marker> hoddukMarkers = new ArrayList<>();
    private final List<Marker> flowerMarkers = new ArrayList<>();

    // --- 가게 데이터 목록 ---
    private final List<Store> bungStores = Arrays.asList(
            new Store("숭실대 정문 붕어빵", "붕어빵", 37.496311, 126.957459,
                    "슈크림 / 팥", "영업시간 : 14:00 ~ 22:00", "가격: 3개 2,000원", Store.StoreType.BUNGBANG),
            new Store("중앙도서관 앞 붕어빵", "붕어빵", 37.495912, 126.956950,
                    "도서관 앞 인기 간식", "영업시간 : 14:00 ~ 22:00", "가격: 3개 2,000원", Store.StoreType.BUNGBANG)
    );
    private final List<Store> takoyakiStores = Arrays.asList(
            new Store("숭실대 후문 타코야끼", "타코야끼", 37.495480, 126.958700,
                    "따끈한 타코야끼", "영업시간 : 14:00 ~ 22:00", "가격: 3개 2,000원", Store.StoreType.TAKOYAKI),
            new Store("형남공학관 옆 타코야끼", "타코야끼", 37.495850, 126.957900,
                    "공대생 단골", "영업시간 : 14:00 ~ 22:00", "가격: 3개 2,000원", Store.StoreType.TAKOYAKI)
    );
    private final List<Store> hotteokStores = Arrays.asList(
            new Store("학생회관 앞 호떡", "호떡", 37.496000, 126.957900,
                    "겨울철 필수 간식", "영업시간 : 14:00 ~ 22:00", "가격: 3개 2,000원", Store.StoreType.HODDUK),
            new Store("조만식기념관 뒤 호떡", "호떡", 37.496450, 126.956800,
                    "바삭바삭 호떡", "영업시간 : 14:00 ~ 22:00", "가격: 3개 2,000원", Store.StoreType.HODDUK)
    );
    private final List<Store> kukhwaStores = Arrays.asList(
            new Store("문화관 앞 국화빵", "국화빵", 37.495650, 126.956500,
                    "달콤한 국화빵", "영업시간 : 14:00 ~ 22:00", "가격: 3개 2,000원", Store.StoreType.FLOWERBANG),
            new Store("공학관 계단 옆 국화빵", "국화빵", 37.495200, 126.957200,
                    "학생들 휴식 스팟", "영업시간 : 14:00 ~ 22:00", "가격: 3개 2,000원", Store.StoreType.FLOWERBANG)
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // --- 뷰 초기화 ---
        View bottomSheetDetail = findViewById(R.id.bottomSheetDetail);
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheetDetail);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);

        tvTitle = findViewById(R.id.tvTitle);
        tvType  = findViewById(R.id.tvType);
        tvHours = findViewById(R.id.tvHours);
        tvPrice = findViewById(R.id.tvPrice);
        tvDesc  = findViewById(R.id.tvDesc);
        tvDistance = findViewById(R.id.tvDistance);

        btnClose = findViewById(R.id.btnClose);
        btnClose.setOnClickListener(v -> hideDetailPanel());

        cbBung = findViewById(R.id.cb_bung);
        cbTako = findViewById(R.id.cb_tako);
        cbHodduk = findViewById(R.id.cb_hodduk);
        cbFlower = findViewById(R.id.cb_flower);

        FloatingActionButton fabAddVendor = findViewById(R.id.fab_add_vendor);
        fabAddVendor.setOnClickListener(v -> showAddVendorDialog());

        CompoundButton.OnCheckedChangeListener listener = (buttonView, isChecked) -> updateMarkerVisibility();
        cbBung.setOnCheckedChangeListener(listener);
        cbTako.setOnCheckedChangeListener(listener);
        cbHodduk.setOnCheckedChangeListener(listener);
        cbFlower.setOnCheckedChangeListener(listener);

        locationSource = new FusedLocationSource(this, LOCATION_PERMISSION_REQUEST_CODE);

        FragmentManager fm = getSupportFragmentManager();
        MapFragment mapFragment = (MapFragment) fm.findFragmentById(R.id.map_fragment);
        if (mapFragment == null) {
            mapFragment = MapFragment.newInstance();
            fm.beginTransaction().add(R.id.map_fragment, mapFragment).commit();
        }
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull NaverMap map) {
        naverMap = map;

        addMarkers(bungStores);
        addMarkers(takoyakiStores);
        addMarkers(hotteokStores);
        addMarkers(kukhwaStores);

        if (!bungStores.isEmpty()) {
            Store firstStore = bungStores.get(0);
            LatLng target = new LatLng(firstStore.getLatitude(), firstStore.getLongitude());
            naverMap.moveCamera(CameraUpdate.scrollTo(target));
            naverMap.moveCamera(CameraUpdate.zoomTo(15.0));
        }
        updateMarkerVisibility();
    }

    private void addMarkers(List<Store> stores) {
        for (Store store : stores) {
            Marker marker = new Marker();
            marker.setPosition(new LatLng(store.getLatitude(), store.getLongitude()));
            marker.setCaptionText(store.getName());
            marker.setTag(store);

            // --- 마커 아이콘 및 크기 설정 (수정된 최종 방식) ---
            // 1. 아이콘 이미지를 가져옵니다.
            marker.setIcon(getMarkerIcon(store.getType()));

            // 2. 마커 객체에 직접 너비와 높이를 픽셀 단위로 지정합니다.
            // 이 값을 조절하여 원하는 크기를 찾으세요.
            marker.setWidth(96);
            marker.setHeight(96);
            // --------------------------------------------------

            // 마커 클릭 리스너 설정
            marker.setOnClickListener(overlay -> {
                Store clickedStore = (Store) marker.getTag();
                if (clickedStore != null) {
                    showDetailPanel(clickedStore);
                }
                return true;
            });

            switch (store.getType()) {
                case BUNGBANG: bungMarkers.add(marker); break;
                case TAKOYAKI: takoMarkers.add(marker); break;
                case HODDUK: hoddukMarkers.add(marker); break;
                case FLOWERBANG: flowerMarkers.add(marker); break;
            }
            marker.setMap(naverMap);
        }
    }

    private void updateMarkerVisibility() {
        if (naverMap == null) return;
        setMarkersVisibility(bungMarkers, cbBung.isChecked());
        setMarkersVisibility(takoMarkers, cbTako.isChecked());
        setMarkersVisibility(hoddukMarkers, cbHodduk.isChecked());
        setMarkersVisibility(flowerMarkers, cbFlower.isChecked());
    }

    private void setMarkersVisibility(List<Marker> markers, boolean visible) {
        for (Marker marker : markers) {
            marker.setMap(visible ? naverMap : null);
        }
    }

    private void showDetailPanel(Store store) {
        tvTitle.setText(store.getName());
        tvType.setText(store.getTypeName());
        tvHours.setText(store.getOpenHours());
        tvPrice.setText(store.getPriceInfo());
        tvDesc.setText(store.getDescription());

        float distance = LocationUtils.calculateDistanceInMeters(
                CURRENT_LATITUDE,
                CURRENT_LONGITUDE,
                store.getLatitude(),
                store.getLongitude()
        );
        tvDistance.setText(LocationUtils.formatDistance(distance));

        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
    }

    private void hideDetailPanel() {
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
    }

    // 크기 조절 기능이 제거된, 가장 단순하고 올바른 getMarkerIcon 메소드
    private OverlayImage getMarkerIcon(Store.StoreType type) {
        int resId;
        switch (type) {
            case BUNGBANG: resId = R.drawable.bungbang; break;
            case TAKOYAKI: resId = R.drawable.taco; break;
            case HODDUK: resId = R.drawable.hodduk; break;
            case FLOWERBANG: resId = R.drawable.flowerbang; break;
            default: resId = R.drawable.bungbang; break;
        }
        return OverlayImage.fromResource(resId);
    }

    private void showAddVendorDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_vendor, null);
        builder.setView(dialogView);
        builder.setTitle("신규 노점 추가");
        builder.setPositiveButton("추가", (dialog, which) -> {
            Toast.makeText(this, "노점이 추가되었습니다.", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("취소", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (locationSource.onRequestPermissionsResult(requestCode, permissions, grantResults)) {
            // (권한 처리 로직은 생략)
            return;
        }
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }
}
