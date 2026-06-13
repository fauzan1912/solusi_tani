package com.example.solusitani

data class DataModel (
    val datas : List<Data>
){
    data class Data (val id: Int?, val nama : String?, val tanaman : String?, val gejala: String?, val pengendalian_hayati: String?, val pengendalian_kimiawi: String?)
}


