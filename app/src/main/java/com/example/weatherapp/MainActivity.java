package com.example.weatherapp;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.LocaleManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class MainActivity extends AppCompatActivity {
    RelativeLayout homeRL;
    ProgressBar loadPB;
    TextView cityNameTV,temperatureTV,conditionTV;
    RecyclerView weatherRV;
    TextInputEditText cityEDt;
    ImageView backTV,iconTV,searchV;
    ArrayList<WeatherRVModel> weatherlist ;
    WeatherRVAdapter weatherRVAdapter;
    LocationManager locationManager;
    int PERMISSION_CODE =1;
    String cityName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {


        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        homeRL = findViewById(R.id.idRLHome);
        loadPB = findViewById(R.id.idPBLoading);
        cityNameTV = findViewById(R.id.CityName);
        temperatureTV = findViewById(R.id.idTVTemperature);
        conditionTV = findViewById(R.id.idTVCondition);
        weatherRV = findViewById(R.id.idRVWeather);
        cityEDt = findViewById(R.id.idEdCity);
        backTV = findViewById(R.id.idTVBack);
        iconTV = findViewById(R.id.idTVIcon);
        searchV = findViewById(R.id.idTVSearch);
        weatherlist = new ArrayList<>();
        weatherRVAdapter = new WeatherRVAdapter(this, weatherlist);
        weatherRV.setAdapter(weatherRVAdapter);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(MainActivity.this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, PERMISSION_CODE);

        }
        Location location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        if (location != null) {
            Log.d("lOCATION","location" +location);
            cityName = getCityName(location.getLongitude(), location.getLatitude());
            getWeatherInfo(cityName);
        } else {

            Toast.makeText(this, "Invalid User's Location", Toast.LENGTH_SHORT).show();
        }
        searchV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String city = Objects.requireNonNull(cityEDt.getText()).toString();
                if(city.isEmpty()){
                    Toast.makeText(MainActivity.this,"Please enter cityname",Toast.LENGTH_LONG).show();
                }else{
                    cityNameTV.setText(city);
                    Log.d("TAG",city);
                    getWeatherInfo(city);
                }
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults, int deviceId) {
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==PERMISSION_CODE){
            if(grantResults.length>0 && grantResults[0]==PackageManager.PERMISSION_GRANTED){
                Toast.makeText(this,"Permission granted",Toast.LENGTH_LONG).show();
            }else{
                Toast.makeText(this,"",Toast.LENGTH_LONG).show();
                finish();
            }

        }
    }

    private String getCityName(double longitude , double latitude){
        String cityNmae = "Not found";
        Geocoder gcd = new Geocoder(getBaseContext(), Locale.getDefault());
        try{
            List<Address> addresses = gcd.getFromLocation(latitude,longitude,10);

            for(Address adr :addresses){
                if(adr!=null){
                    String city =adr.getLocality();
                    if(city!=null && !city.equals("")){
                        cityNmae = city;
                    }else{
                        Log.d("TAG","CITY NOT FOUND");
                        Toast.makeText(this,"User city not found",Toast.LENGTH_LONG).show();
                    }
                }
            }
        }catch(IOException e){
            e.printStackTrace();
        }
        return cityNmae;
    }

    private void getWeatherInfo(String Cityname){
        String url = "https://api.weatherapi.com/v1/forecast.json?key=74b515bb18ab40dc9d772912252111&q="+Cityname+"&days=1&aqi=yes&alerts=yes";
        cityNameTV.setText(cityName);
        RequestQueue requestQueue= Volley.newRequestQueue(MainActivity.this);


        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @SuppressLint("NotifyDataSetChanged")
            @Override
            public void onResponse(JSONObject response) {
                loadPB.setVisibility(View.GONE);
                homeRL.setVisibility(View.VISIBLE);
                weatherlist.clear();


                try {
                    String temperature = response.getJSONObject("current").getString("temp_c");
                    Log.d("TAG",temperature);
                    temperatureTV.setText(temperature+"°C");
                    int isday = response.getJSONObject("current").getInt("is_day");
                    String condition = response.getJSONObject("current").getJSONObject("condition").getString("text");
                    String conditionIcon = response.getJSONObject("current").getJSONObject("condition").getString("icon");
                    Log.d("TAG",conditionIcon);
                    Picasso.get().load("https:".concat(conditionIcon)).into(iconTV);

                    conditionTV.setText(condition);
                    Log.d("MYINT", "value: " + isday);
                    if(isday==1){
                        Picasso.get().load("https://images.unsplash.com/photo-1622396481328-9b1b78cdd9fd?q=80&w=3650&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D").into(backTV);

                    }else{
                        Log.d("isday","$isday");
                        Picasso.get().load("https://plus.unsplash.com/premium_photo-1661962607720-d23f056f56e6?q=80&w=3687&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D").into(backTV);
                    }

                    JSONObject forecastObj = response.getJSONObject("forecast");
                    JSONObject forecast0 = forecastObj.getJSONArray("forecastday").getJSONObject(0);
                    JSONArray hourArray = forecast0.getJSONArray("hour");
                    for(int i =0;i<hourArray.length();i++){
                        JSONObject hourObj  =hourArray.getJSONObject(i);
                        String time =hourObj.getString("time");
                        Log.d("TAG",time);
                        String img =hourObj.getJSONObject("condition").getString("icon");
                        String temp =hourObj.getString("temp_c");
                        String wind =hourObj.getString("wind_kph");
                        weatherlist.add(new WeatherRVModel(temp,time,img,wind));
                    }
                    weatherRVAdapter.notifyDataSetChanged();

                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }


            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError volleyError) {
                Toast.makeText(MainActivity.this,"Please entervalid city name",Toast.LENGTH_LONG).show();

            }
        });
        requestQueue.add(jsonObjectRequest);

    }
}