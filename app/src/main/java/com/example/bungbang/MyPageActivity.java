package com.example.bungbang;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class MyPageActivity extends AppCompatActivity {

    private TextView tvPrediction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_page);

        tvPrediction = findViewById(R.id.tv_prediction);

        showPredictionFromJson("prediction_store1_20251126.json");
    }

    private String loadJSONFromAsset(String filename) {
        try {
            InputStream is = getAssets().open(filename);
            int size = is.available();
            byte[] buffer = new byte[size];
            int read = is.read(buffer);
            is.close();
            return new String(buffer, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            Log.e("PRED", "JSON 파일 로드 실패: " + filename, ex);
            return null;
        }
    }

    private void showPredictionFromJson(String filename) {
        String jsonStr = loadJSONFromAsset(filename);
        if (jsonStr == null) {
            tvPrediction.setText("예측 데이터를 불러오지 못했습니다.");
            return;
        }

        try {
            Gson gson = new Gson();
            Type listType = new TypeToken<List<PredictionItem>>(){}.getType();
            List<PredictionItem> predictions = gson.fromJson(jsonStr, listType);

            StringBuilder sb = new StringBuilder();
            sb.append("시간대별 예상 매출\n\n");

            for (PredictionItem p : predictions) {
                String time = p.datetime;   // "2025-11-26T00:00:00.000" 형태

                if (time != null) {
                    // "날짜T시간" 구조에서 시간 부분만 떼기
                    if (time.contains("T")) {
                        String[] parts = time.split("T");
                        if (parts.length > 1) {
                            time = parts[1];             // "00:00:00.000"
                        }
                    }
                    // "HH:mm" 까지만 사용
                    if (time.length() >= 5) {
                        time = time.substring(0, 5);     // "00:00"
                    }
                }

                sb.append(time)
                        .append("  :  ")
                        .append((int) p.pred_sales)
                        .append("원\n");
            }


            tvPrediction.setText(sb.toString());
        } catch (Exception e) {
            Log.e("PRED", "JSON 파싱 중 오류", e);
            tvPrediction.setText("예측 데이터 파싱 중 오류가 발생했습니다.");
        }
    }
}
