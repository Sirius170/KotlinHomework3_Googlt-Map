
package com.example.lab14

import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    // 定位權限請求編號
    private val REQUEST_LOCATION = 0

    // 台北101座標
    private val taipei101 = LatLng(25.033611, 121.565000)

    // 台北車站座標
    private val taipeiStation = LatLng(25.047924, 121.517081)

    // 路線中間點
    private val middlePoint = LatLng(25.032435, 121.534905)

    // 地圖初始中心
    private val mapCenter = LatLng(25.035, 121.54)

    // 權限要求結果
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        // 確認是否為定位權限的請求
        if (requestCode == REQUEST_LOCATION) {

            // 判斷是否至少取得一種定位權限
            val hasPermission = grantResults.any {
                it == PackageManager.PERMISSION_GRANTED
            }

            if (hasPermission) {
                // 取得權限後重新載入地圖
                loadMap()
            } else {
                // 拒絕權限則關閉 App
                finish()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 啟用 Edge-to-Edge
        enableEdgeToEdge()

        // 載入畫面
        setContentView(R.layout.activity_main)

        // 處理系統狀態列與導覽列
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        // 載入地圖
        loadMap()
    }

    // 地圖準備完成時執行
    override fun onMapReady(map: GoogleMap) {

        // 檢查精確定位權限
        val hasFineLocation = ActivityCompat.checkSelfPermission(
            this,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        // 檢查粗略定位權限
        val hasCoarseLocation = ActivityCompat.checkSelfPermission(
            this,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        // 只要取得其中一種定位權限即可
        if (hasFineLocation || hasCoarseLocation) {

            // 顯示目前位置及定位按鈕
            map.isMyLocationEnabled = true

            // 加入台北101標記
            map.addMarker(
                MarkerOptions()
                    .position(taipei101)
                    .title("台北101")
                    .draggable(true)
            )

            // 加入台北車站標記
            map.addMarker(
                MarkerOptions()
                    .position(taipeiStation)
                    .title("台北車站")
                    .draggable(true)
            )

            // 繪製路線
            val polylineOptions = PolylineOptions()
                .add(taipei101)
                .add(middlePoint)
                .add(taipeiStation)
                .color(Color.BLUE)
                .width(10f)

            map.addPolyline(polylineOptions)

            // 設定地圖初始中心及縮放倍率
            map.moveCamera(
                CameraUpdateFactory.newLatLngZoom(
                    mapCenter,
                    13f
                )
            )

        } else {

            // 尚未取得權限，要求定位權限
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                REQUEST_LOCATION
            )
        }
    }

    // 載入地圖
    private fun loadMap() {

        // 取得 SupportMapFragment
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment

        // 非同步取得 GoogleMap
        mapFragment.getMapAsync(this)
    }
}
