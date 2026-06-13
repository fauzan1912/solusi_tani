package com.example.solusitani

import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import android.view.ViewGroup
import android.widget.TextView

class DataAdapter(
    val datas: ArrayList<DataModel.Data>) : RecyclerView.Adapter<DataAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        LayoutInflater.from(parent.context)
            .inflate(R.layout.adapter_data, parent, false )
    )

    override fun getItemCount() = datas.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = datas[position]
        holder.textNama.text = data.nama
        holder.textGejala.text = data.gejala
        holder.textHayati.text = data.pengendalian_hayati
        holder.textKimiawi.text = data.pengendalian_kimiawi
    }

    class ViewHolder(view: View): RecyclerView.ViewHolder(view) {
        val textNama = view.findViewById<TextView>(R.id.text_nama)
        val textGejala = view.findViewById<TextView>(R.id.text_gejala)
        val textHayati = view.findViewById<TextView>(R.id.text_Pen_hatayi)
        val textKimiawi = view.findViewById<TextView>(R.id.text_Pen_kimiawi)
    }

    fun setData(data: List<DataModel.Data>) {
        datas.clear()
        datas.addAll(data)
        notifyDataSetChanged()
    }
}