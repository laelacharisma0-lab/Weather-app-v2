package com.example.weatherappv2.ui.view

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.weatherappv2.R

// Model data tetap sama
data class ForecastDisplayData(
    val dayTitle: String,
    val dateText: String,
    val temp: String,
    val desc: String,
    val iconCode: String
)

class ForecastAdapter(private val forecastList: List<ForecastDisplayData>) :
    RecyclerView.Adapter<ForecastAdapter.ForecastViewHolder>() {

    // SINKRON: ID di bawah ini sudah disesuaikan dengan XML punyamu (itemTvDay, itemTvDate, dll)
    class ForecastViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDayTitle: TextView = view.findViewById(R.id.itemTvDay)
        val tvDateText: TextView = view.findViewById(R.id.itemTvDate)
        val imgWeather: ImageView = view.findViewById(R.id.itemImgWeather)
        val tvTemp: TextView = view.findViewById(R.id.itemTvTemp)
        val tvDesc: TextView = view.findViewById(R.id.itemTvDesc)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ForecastViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_forecast_card, parent, false)
        return ForecastViewHolder(view)
    }

    override fun onBindViewHolder(holder: ForecastViewHolder, position: Int) {
        val item = forecastList[position]

        holder.tvDayTitle.text = item.dayTitle
        holder.tvDateText.text = item.dateText

        // Format temperatur agar rapi
        val cleanTemp = item.temp.toDoubleOrNull()?.toInt() ?: item.temp
        holder.tvTemp.text = "$cleanTemp°C"

        holder.tvDesc.text = item.desc

        // Load Icon dari OpenWeather pakai Glide
        val iconUrl = "https://openweathermap.org/img/wn/${item.iconCode}@2x.png"
        Glide.with(holder.itemView.context)
            .load(iconUrl)
            .into(holder.imgWeather)
    }

    override fun getItemCount(): Int = forecastList.size
}