package com.example.weatherapp;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class WeatherRVAdapter extends RecyclerView.Adapter<WeatherRVAdapter.ViewHolder> {
    private Context context;
    private ArrayList<WeatherRVModel> weatherRVModels;;

    public WeatherRVAdapter(Context context, ArrayList<WeatherRVModel> weatherRVModels) {
        this.context = context;
        this.weatherRVModels = weatherRVModels;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.weather_rv_item,parent,false);
        return new ViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull WeatherRVAdapter.ViewHolder holder, int position) {
        WeatherRVModel model = weatherRVModels.get(position);
        Log.d("adapter", model.getTemperature());
        holder.temperaturetV.setText(model.getTemperature() +"°C");
        holder.windTV.setText(model.getWindSpeed() + "Km/hr");
        Picasso.get().load("https://".concat(model.getIcon())).into(holder.conditionTv);
        SimpleDateFormat date = new SimpleDateFormat("yyyy-MM-dd hh:mm");
        SimpleDateFormat output = new SimpleDateFormat("hh:mm aa");

        try{
            Date t =date.parse(model.getTime());
            Log.d("Adapter1","time" + t);
            holder.timeTV.setText(output.format(t));

        }
        catch(ParseException e){
            e.printStackTrace();
        }

    }

    @Override
    public int getItemCount() {
        return weatherRVModels.size();
    }

    public class ViewHolder  extends RecyclerView.ViewHolder{
        private TextView windTV,temperaturetV,timeTV;
        private ImageView conditionTv;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            windTV=itemView.findViewById(R.id.idTVwind);
            temperaturetV=itemView.findViewById(R.id.idTVtemp);
            timeTV=itemView.findViewById(R.id.idTVtIME);
            conditionTv=itemView.findViewById(R.id.idTVCond);
        }
    }
}
