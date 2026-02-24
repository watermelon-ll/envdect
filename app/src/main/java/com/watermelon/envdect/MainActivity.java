package com.watermelon.envdect;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.watermelon.envdect.adapter.DetectionResultAdapter;
import com.watermelon.envdect.detector.DetectionManager;
import com.watermelon.envdect.detector.DetectionResult;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final int PERMISSION_REQUEST_CODE = 1001;
    
    private RecyclerView recyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private FloatingActionButton fabRefresh;
    private DetectionResultAdapter adapter;
    private DetectionManager detectionManager;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initViews();
        initDetectionManager();
        checkPermissions();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        fabRefresh = findViewById(R.id.fabRefresh);
        
        // 设置RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DetectionResultAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);
        
        // 设置下拉刷新
        swipeRefreshLayout.setOnRefreshListener(this::runDetection);
        swipeRefreshLayout.setColorSchemeResources(
            R.color.colorPrimary,
            R.color.colorAccent
        );
        
        // 设置悬浮按钮
        fabRefresh.setOnClickListener(v -> runDetection());
        
        mainHandler = new Handler(Looper.getMainLooper());
    }

    private void initDetectionManager() {
        detectionManager = new DetectionManager(this);
    }

    private void checkPermissions() {
        String[] permissions = {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.ACCESS_WIFI_STATE,
            Manifest.permission.ACCESS_NETWORK_STATE
        };
        
        List<String> permissionsToRequest = new ArrayList<>();
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) 
                != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(permission);
            }
        }
        
        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(this, 
                permissionsToRequest.toArray(new String[0]), 
                PERMISSION_REQUEST_CODE);
        } else {
            // 权限已授予，开始检测
            runDetection();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            
            if (allGranted) {
                Toast.makeText(this, "权限已授予", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "部分权限未授予，可能影响检测结果", Toast.LENGTH_LONG).show();
            }
            
            // 无论权限是否完全授予，都开始检测
            runDetection();
        }
    }

    private void runDetection() {
        swipeRefreshLayout.setRefreshing(true);
        fabRefresh.setVisibility(View.GONE);
        
        detectionManager.runAllDetections(results -> {
            mainHandler.post(() -> {
                swipeRefreshLayout.setRefreshing(false);
                fabRefresh.setVisibility(View.VISIBLE);
                
                if (results != null && !results.isEmpty()) {
                    adapter.updateResults(results);
                    
                    // 统计异常数量
                    int abnormalCount = 0;
                    for (DetectionResult result : results) {
                        if (result.isAbnormal()) {
                            abnormalCount++;
                        }
                    }
                    
                    String message = abnormalCount > 0 ? 
                        String.format("检测完成，发现 %d 项异常", abnormalCount) : 
                        "检测完成，环境正常";
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this, "检测失败", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (detectionManager != null) {
            detectionManager.destroy();
        }
    }
}
